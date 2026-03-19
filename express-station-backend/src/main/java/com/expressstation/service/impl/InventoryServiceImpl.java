package com.expressstation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.common.ErrorCode;
import com.expressstation.exception.BusinessException;
import com.expressstation.mapper.InventoryMapper;
import com.expressstation.model.dto.inventory.InventoryAddRequest;
import com.expressstation.model.dto.inventory.InventoryOutRequest;
import com.expressstation.model.dto.inventory.InventoryQueryRequest;
import com.expressstation.model.entity.Inventory;
import com.expressstation.model.entity.LogisticsRecord;
import com.expressstation.model.entity.User;
import com.expressstation.model.entity.Waybill;
import com.expressstation.service.InventoryService;
import com.expressstation.service.LogisticsRecordService;
import com.expressstation.service.SysConfigService;
import com.expressstation.service.TaskService;
import com.expressstation.service.UserService;
import com.expressstation.service.WaybillService;
import java.util.Date;
import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    @Resource
    private WaybillService waybillService;
    @Resource
    private LogisticsRecordService logisticsRecordService;
    @Resource
    private UserService userService;
    @Resource
    private SysConfigService sysConfigService;
    @Resource
    private TaskService taskService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean inbound(InventoryAddRequest addRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Waybill waybill = waybillService.getOne(new QueryWrapper<Waybill>().eq("trackingNo", addRequest.getTrackingNo()));
        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "未找到对应的运单信息");
        }
        if (waybill.getStatus() != 2) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "仅运输中的快件支持入库操作");
        }
        if (this.count(new QueryWrapper<Inventory>().eq("trackingNo", addRequest.getTrackingNo()).eq("status", 1)) > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该快件已在库，请勿重复入库");
        }
        Inventory inventory = new Inventory();
        inventory.setTrackingNo(addRequest.getTrackingNo());
        inventory.setShelfCode(addRequest.getShelfCode());
        inventory.setStatus(1);
        inventory.setInboundTime(new Date());
        inventory.setInboundImageUrl(addRequest.getInboundImageUrl());
        inventory.setReminderStatus(0);
        this.save(inventory);
        waybill.setStatus(3);
        waybillService.updateById(waybill);

        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(addRequest.getTrackingNo());
        record.setNodeStatus(3);
        record.setOperatorId(loginUser.getId());
        // 汉化描述
        record.setDescription("快件已到达网点并入库，货架编号：" + addRequest.getShelfCode());
        // 汉化推送备注
        logisticsRecordService.saveWithPush(record, "入库通知已推送");

        taskService.autoAssignDeliveryTask(waybill, loginUser.getId());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean outbound(InventoryOutRequest outRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Inventory inventory = this.getOne(new QueryWrapper<Inventory>().eq("trackingNo", outRequest.getTrackingNo()).eq("status", 1));
        if (inventory == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "未找到在库的快件信息，或已出库");
        }
        inventory.setStatus(2);
        inventory.setOutboundTime(new Date());
        inventory.setOutboundImageUrl(outRequest.getOutboundImageUrl());
        this.updateById(inventory);

        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(outRequest.getTrackingNo());
        record.setNodeStatus(3);
        record.setOperatorId(loginUser.getId());
        // 汉化描述
        record.setDescription("快件已出库");
        // 汉化推送备注
        return logisticsRecordService.saveWithPush(record, "出库通知已推送");
    }

    @Override
    public QueryWrapper<Inventory> getQueryWrapper(InventoryQueryRequest queryRequest) {
        QueryWrapper<Inventory> queryWrapper = new QueryWrapper<>();
        if (queryRequest == null) {
            return queryWrapper;
        }
        queryWrapper.eq(StringUtils.isNotBlank(queryRequest.getTrackingNo()), "trackingNo", queryRequest.getTrackingNo());
        queryWrapper.like(StringUtils.isNotBlank(queryRequest.getShelfCode()), "shelfCode", queryRequest.getShelfCode());
        queryWrapper.eq(queryRequest.getStatus() != null, "status", queryRequest.getStatus());
        queryWrapper.orderByDesc("inboundTime");
        return queryWrapper;
    }

    @Override
    public List<Inventory> listOverdueInventory() {
        int overdueDays = sysConfigService.getIntConfig("INVENTORY_OVERDUE_DAYS", 3);
        Date overdueDate = new Date(System.currentTimeMillis() - overdueDays * 24L * 60 * 60 * 1000);
        QueryWrapper<Inventory> queryWrapper = new QueryWrapper<Inventory>()
                .eq("status", 1)
                .lt("inboundTime", overdueDate)
                .orderByAsc("inboundTime");
        return this.list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int remindOverdueInventory(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        List<Inventory> overdueList = listOverdueInventory();
        int count = 0;
        for (Inventory inventory : overdueList) {
            if (!Integer.valueOf(1).equals(inventory.getReminderStatus())) {
                inventory.setReminderStatus(1);
                inventory.setReminderTime(new Date());
                this.updateById(inventory);

                LogisticsRecord record = new LogisticsRecord();
                record.setTrackingNo(inventory.getTrackingNo());
                record.setNodeStatus(3);
                record.setOperatorId(loginUser.getId());
                // 汉化描述
                record.setDescription("已发送滞留件催办提醒");
                // 汉化推送备注
                logisticsRecordService.saveWithPush(record, "滞留提醒已推送");
                count++;
            }
        }
        return count;
    }
}
