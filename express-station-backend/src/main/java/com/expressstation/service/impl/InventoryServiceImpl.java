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
import com.expressstation.service.UserService;
import com.expressstation.service.WaybillService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    @Resource
    private WaybillService waybillService;
    @Resource
    private LogisticsRecordService logisticsRecordService;
    @Resource
    private UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean inbound(InventoryAddRequest addRequest, HttpServletRequest request) {
        String trackingNo = addRequest.getTrackingNo();
        User loginUser = userService.getLoginUser(request);

        // 1. 校验运单是否存在
        QueryWrapper<Waybill> waybillQw = new QueryWrapper<>();
        waybillQw.eq("trackingNo", trackingNo);
        Waybill waybill = waybillService.getOne(waybillQw);
        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "运单不存在");
        }

        // 🚨 前置校验：只有【运输中(2)】能入库
        if (waybill.getStatus() != 2) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "操作失败：只有【运输中】的快递才能进行入库操作！当前状态：" + waybill.getStatus());
        }

        // 2. 检查是否已经入库且未出库
        QueryWrapper<Inventory> invQw = new QueryWrapper<>();
        invQw.eq("trackingNo", trackingNo).eq("status", 1);
        if (this.count(invQw) > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该运单已在库中，请勿重复入库");
        }

        // 3. 记录库存表
        Inventory inventory = new Inventory();
        inventory.setTrackingNo(trackingNo);
        inventory.setShelfCode(addRequest.getShelfCode());
        inventory.setStatus(1); // 1-在库
        inventory.setInboundTime(new Date());
        this.save(inventory);

        // 4. 🚨 修正：更新运单状态为：3-已到站
        waybill.setStatus(3);
        waybillService.updateById(waybill);

        // 5. 写入物流轨迹
        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(trackingNo);
        record.setNodeStatus(3); // 🚨 修正：节点状态为已到站(3)
        record.setOperatorId(loginUser.getId());
        record.setDescription(String.format("【到达网点】包裹已到达网点并入库，存放位置：%s，操作员：%s", addRequest.getShelfCode(), loginUser.getRealName()));
        logisticsRecordService.save(record);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean outbound(InventoryOutRequest outRequest, HttpServletRequest request) {
        String trackingNo = outRequest.getTrackingNo();
        User loginUser = userService.getLoginUser(request);

        // 校验运单大状态
        QueryWrapper<Waybill> waybillQw = new QueryWrapper<>();
        waybillQw.eq("trackingNo", trackingNo);
        Waybill waybill = waybillService.getOne(waybillQw);
        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "运单不存在");
        }
        // 1. 查找在库记录
        QueryWrapper<Inventory> invQw = new QueryWrapper<>();
        invQw.eq("trackingNo", trackingNo).eq("status", 1);
        Inventory inventory = this.getOne(invQw);
        if (inventory == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "未找到该包裹的在库记录，或包裹已出库");
        }

        // 2. 更新库存表状态
        inventory.setStatus(2); // 2-已出库
        inventory.setOutboundTime(new Date());
        this.updateById(inventory);

        // 3. 写入出库轨迹记录
        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(trackingNo);
        record.setNodeStatus(3); // 维持到站大状态区间(3)
        record.setOperatorId(loginUser.getId());
        record.setDescription(String.format("【网点出库】包裹已从网点出库，准备派送。操作员：%s", loginUser.getRealName()));
        logisticsRecordService.save(record);

        return true;
    }

    @Override
    public QueryWrapper<Inventory> getQueryWrapper(InventoryQueryRequest queryRequest) {
        QueryWrapper<Inventory> queryWrapper = new QueryWrapper<>();
        if (queryRequest == null) {
            return queryWrapper;
        }

        String trackingNo = queryRequest.getTrackingNo();
        String shelfCode = queryRequest.getShelfCode();
        Integer status = queryRequest.getStatus();

        queryWrapper.eq(StringUtils.isNotBlank(trackingNo), "trackingNo", trackingNo);
        queryWrapper.like(StringUtils.isNotBlank(shelfCode), "shelfCode", shelfCode);
        queryWrapper.eq(status != null, "status", status);

        // 默认按入库时间倒序
        queryWrapper.orderByDesc("inboundTime");
        return queryWrapper;
    }
}