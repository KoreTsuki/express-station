package com.expressstation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.common.ErrorCode;
import com.expressstation.exception.BusinessException;
import com.expressstation.mapper.TaskMapper;
import com.expressstation.model.dto.task.TaskAddRequest;
import com.expressstation.model.dto.task.TaskCompleteRequest;
import com.expressstation.model.entity.*;
import com.expressstation.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    @Resource
    private UserService userService;
    @Resource
    private WaybillService waybillService;
    @Resource
    private LogisticsRecordService logisticsRecordService;
    @Resource
    private InventoryService inventoryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long assignTask(TaskAddRequest taskAddRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        String trackingNo = taskAddRequest.getTrackingNo();

        // 1. 校验运单是否存在
        QueryWrapper<Waybill> waybillQw = new QueryWrapper<>();
        waybillQw.eq("trackingNo", trackingNo);
        Waybill waybill = waybillService.getOne(waybillQw);
        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "运单不存在");
        }

        // 指派派件任务的前置校验
        if (taskAddRequest.getTaskType() == 2 && waybill.getStatus() != 3) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "操作失败：只有【已到站】的快递才能指派派送任务！");
        }
        // 指派揽收任务的前置校验
        if (taskAddRequest.getTaskType() == 1 && waybill.getStatus() != 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "操作失败：该运单当前状态不可指派揽收任务！");
        }

        // 2. 校验快递员是否存在
        User courier = userService.getById(taskAddRequest.getCourierId());
        if (courier == null || courier.getRoleType() != 1) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "指定的快递员无效");
        }

        // 3. 创建任务
        Task task = new Task();
        BeanUtils.copyProperties(taskAddRequest, task);
        task.setStatus(0); // 待处理
        this.save(task);

        // 4. 更新运单状态 (如果是派件任务，状态变更为 4-派件中)
        if (task.getTaskType() == 2) {
            waybill.setStatus(4); // 派件中是 4
            waybillService.updateById(waybill);
        }

        // 5. 写入物流轨迹记录
        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(trackingNo);
        record.setNodeStatus(waybill.getStatus());
        record.setOperatorId(loginUser.getId());
        String action = task.getTaskType() == 1 ? "上门揽件" : "派送";
        record.setDescription(String.format("【网点分配】已将任务指派给快递员 %s 进行%s，联系电话：%s", courier.getRealName(), action, courier.getPhone()));
        logisticsRecordService.save(record);

        return task.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeTask(TaskCompleteRequest taskCompleteRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Task task = this.getById(taskCompleteRequest.getId());
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "任务不存在");
        }

        // 只能完成自己的任务（管理员除外）
        if (!task.getCourierId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权操作他人的任务");
        }

        // 1. 获取运单
        QueryWrapper<Waybill> waybillQw = new QueryWrapper<>();
        waybillQw.eq("trackingNo", task.getTrackingNo());
        Waybill waybill = waybillService.getOne(waybillQw);

        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "关联的运单不存在");
        }

        // 完成任务的前置状态严格校验
        if (task.getStatus() == 1) { // 如果是成功完成
            if (task.getTaskType() == 1 && waybill.getStatus() != 0) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "运单当前不是【待取件】状态，无法确认揽收");
            }
            if (task.getTaskType() == 2 && waybill.getStatus() != 4) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "运单当前不是【派件中】状态，无法确认签收");
            }
        }

        // 2. 更新任务状态
        task.setStatus(taskCompleteRequest.getStatus());
        if (StringUtils.isNotBlank(taskCompleteRequest.getRemark())) {
            task.setRemark(taskCompleteRequest.getRemark());
        }
        task.setCompleteTime(new Date());
        this.updateById(task);

        // 3. 联动更新运单状态和写入轨迹
        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(waybill.getTrackingNo());
        record.setOperatorId(loginUser.getId());

        // 任务成功完成
        if (task.getStatus() == 1) {
            if (task.getTaskType() == 1) { // 收件完成 -> 变为 已揽收(1)
                waybill.setStatus(1);
                record.setDescription(String.format("【已揽收】快递员 %s 已揽收成功", loginUser.getRealName()));
            } else if (task.getTaskType() == 2) { // 派件完成 -> 变为 已签收(5)
                waybill.setStatus(5);
                record.setDescription(String.format("【已签收】快递已由收件人签收，派件员 %s", loginUser.getRealName()));
                // 仓库自动出库
                Inventory inventory = inventoryService.getOne(new QueryWrapper<Inventory>().eq("trackingNo", waybill.getTrackingNo()));
                if (inventory != null) {
                    inventory.setStatus(2);
                    inventoryService.updateById(inventory);
                }
            }
        }
        // 任务异常
        else if (task.getStatus() == 2) {
            waybill.setStatus(6); // 异常状态 (6)
            record.setDescription(String.format("【异常】处理异常，原因：%s", task.getRemark()));
        }

        waybillService.updateById(waybill);
        record.setNodeStatus(waybill.getStatus());
        logisticsRecordService.save(record);

        return true;
    }
}