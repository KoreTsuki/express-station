package com.expressstation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.common.ErrorCode;
import com.expressstation.exception.BusinessException;
import com.expressstation.mapper.TaskMapper;
import com.expressstation.model.dto.task.TaskAddRequest;
import com.expressstation.model.dto.task.TaskCompleteRequest;
import com.expressstation.model.dto.task.TaskProblemHandleRequest;
import com.expressstation.model.entity.Inventory;
import com.expressstation.model.entity.LogisticsRecord;
import com.expressstation.model.entity.Task;
import com.expressstation.model.entity.User;
import com.expressstation.model.entity.Waybill;
import com.expressstation.model.enums.UserRoleEnum;
import com.expressstation.service.InventoryService;
import com.expressstation.service.LogisticsRecordService;
import com.expressstation.service.SysConfigService;
import com.expressstation.service.TaskService;
import com.expressstation.service.UserService;
import com.expressstation.service.WaybillService;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    @Resource
    private UserService userService;
    @Resource
    private WaybillService waybillService;
    @Resource
    private LogisticsRecordService logisticsRecordService;
    @Resource
    @Lazy
    private InventoryService inventoryService;
    @Resource
    private SysConfigService sysConfigService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long assignTask(TaskAddRequest taskAddRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return createTask(taskAddRequest, loginUser.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long autoAssignDeliveryTask(Waybill waybill, Long operatorId) {
        TaskAddRequest addRequest = new TaskAddRequest();
        addRequest.setTrackingNo(waybill.getTrackingNo());
        addRequest.setTaskType(2);
        addRequest.setAutoAssigned(1);
        // 修改为中文描述
        addRequest.setRemark("系统自动分配");
        addRequest.setCourierId(chooseCourierId(waybill));
        if (addRequest.getCourierId() == null) {
            return null;
        }
        return createTask(addRequest, operatorId);
    }

    private Long createTask(TaskAddRequest taskAddRequest, Long operatorId) {
        Waybill waybill = waybillService.getOne(new QueryWrapper<Waybill>().eq("trackingNo", taskAddRequest.getTrackingNo()));
        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "未找到对应的运单信息");
        }
        User courier = userService.getById(taskAddRequest.getCourierId());
        if (courier == null || !UserRoleEnum.COURIER.getValue().equals(courier.getRoleType()) || !Integer.valueOf(0).equals(courier.getAccountStatus())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "无效的快递员信息或该用户已被禁用");
        }
        if (taskAddRequest.getTaskType() == 1 && waybill.getStatus() != 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "当前运单状态不支持分配取件任务");
        }
        if (taskAddRequest.getTaskType() == 2 && waybill.getStatus() != 3) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "当前运单状态不支持分配派件任务");
        }
        if (this.count(new QueryWrapper<Task>().eq("trackingNo", taskAddRequest.getTrackingNo()).eq("taskType", taskAddRequest.getTaskType()).eq("status", 0)) > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该运单已有待处理的同类任务，请勿重复分配");
        }

        Task task = new Task();
        BeanUtils.copyProperties(taskAddRequest, task);
        task.setStatus(0);
        task.setProblemStatus(0);
        task.setAutoAssigned(taskAddRequest.getAutoAssigned() == null ? 0 : taskAddRequest.getAutoAssigned());

        if (task.getTaskType() == 2) {
            double timeoutHours = sysConfigService.getDoubleConfig("DISPATCH_TIMEOUT_HOURS", 4D);
            long timeoutMillis = Math.max(1L, Math.round(timeoutHours * 60D * 60D * 1000D));
            task.setExpectCompleteTime(new Date(System.currentTimeMillis() + timeoutMillis));
            waybill.setStatus(4);
            waybill.setAssignedCourierId(task.getCourierId());
            waybillService.updateById(waybill);
        }
        this.save(task);

        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(task.getTrackingNo());
        record.setNodeStatus(waybill.getStatus());
        record.setOperatorId(operatorId);

        // 修改：将任务类型数字转换为中文，并汉化描述
        String taskTypeName = task.getTaskType() == 1 ? "取件" : "派件";
        record.setDescription(String.format("任务已分配给快递员 %s，任务类型：%s",
                StringUtils.defaultIfBlank(courier.getRealName(), courier.getUserAccount()), taskTypeName));
        logisticsRecordService.saveWithPush(record, "任务分配通知已推送");

        return task.getId();
    }

    private Long chooseCourierId(Waybill waybill) {
        QueryWrapper<User> courierQuery = new QueryWrapper<User>()
                .eq("roleType", 1)
                .eq("accountStatus", 0);
        if (waybill.getReceiverAreaId() != null) {
            courierQuery.eq("areaId", waybill.getReceiverAreaId());
        }
        List<User> couriers = userService.list(courierQuery);
        if (couriers.isEmpty()) {
            return null;
        }
        return couriers.stream()
                .min(Comparator.comparingLong(item -> this.count(new QueryWrapper<Task>().eq("courierId", item.getId()).eq("status", 0))))
                .map(User::getId)
                .orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeTask(TaskCompleteRequest taskCompleteRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Task task = this.getById(taskCompleteRequest.getId());
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "未找到对应任务");
        }
        if (!task.getCourierId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "暂无权限执行此操作");
        }
        Waybill waybill = waybillService.getOne(new QueryWrapper<Waybill>().eq("trackingNo", task.getTrackingNo()));
        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "未找到对应的运单信息");
        }

        task.setStatus(taskCompleteRequest.getStatus());
        task.setRemark(taskCompleteRequest.getRemark());
        task.setProofUrl(taskCompleteRequest.getProofUrl());
        task.setProofRemark(taskCompleteRequest.getProofRemark());
        task.setCompleteTime(new Date());

        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(task.getTrackingNo());
        record.setOperatorId(loginUser.getId());

        if (Integer.valueOf(1).equals(taskCompleteRequest.getStatus())) {
            if (Integer.valueOf(1).equals(task.getTaskType())) {
                waybill.setStatus(1);
                waybill.setPickupProofUrl(taskCompleteRequest.getProofUrl());
                waybill.setPickupTime(new Date());
                record.setNodeStatus(1);
                // 修改为中文描述
                record.setDescription("取件已完成，取件凭证已存档");
            } else {
                waybill.setStatus(5);
                waybill.setDeliveryProofUrl(taskCompleteRequest.getProofUrl());
                waybill.setDeliveryTime(new Date());
                record.setNodeStatus(5);
                // 修改为中文描述
                record.setDescription("派件已完成，派件凭证已存档");
                Inventory inventory = inventoryService.getOne(new QueryWrapper<Inventory>().eq("trackingNo", waybill.getTrackingNo()).eq("status", 1));
                if (inventory != null) {
                    inventory.setStatus(2);
                    inventory.setOutboundTime(new Date());
                    inventoryService.updateById(inventory);
                }
            }
            task.setProblemStatus(0);
        } else {
            waybill.setStatus(6);
            task.setProblemType(taskCompleteRequest.getProblemType());
            task.setProblemDescription(StringUtils.defaultIfBlank(taskCompleteRequest.getProblemDescription(), taskCompleteRequest.getRemark()));
            task.setProblemStatus(1);
            record.setNodeStatus(6);
            // 修改为中文描述，并处理空值默认文案
            record.setDescription("标记为异常任务，原因：" + StringUtils.defaultIfBlank(task.getProblemDescription(), "未知原因"));
        }

        this.updateById(task);
        waybillService.updateById(waybill);
        return logisticsRecordService.saveWithPush(record, "任务状态更新已推送");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleProblem(TaskProblemHandleRequest handleRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (!userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "仅管理员可执行处理问题件操作");
        }
        Task task = this.getById(handleRequest.getId());
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "未找到对应任务");
        }

        task.setProblemStatus(handleRequest.getProblemStatus());
        task.setProblemHandleRemark(handleRequest.getProblemHandleRemark());
        task.setProblemHandleTime(new Date());
        this.updateById(task);

        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(task.getTrackingNo());
        record.setNodeStatus(6);
        record.setOperatorId(loginUser.getId());
        // 修改为中文描述
        record.setDescription("问题件已处理，处理结果：" + StringUtils.defaultIfBlank(handleRequest.getProblemHandleRemark(), "已处理完毕"));

        logisticsRecordService.saveWithPush(record, "问题件处理结果已推送");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markTimeoutReminded(Long taskId, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Task task = this.getById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "未找到对应任务");
        }
        if (!task.getCourierId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "暂无权限执行此操作");
        }
        Task updateTask = new Task();
        updateTask.setId(taskId);
        updateTask.setTimeoutReminded(1);
        updateTask.setTimeoutRemindTime(new Date());
        return this.updateById(updateTask);
    }
}
