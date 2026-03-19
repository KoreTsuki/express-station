package com.expressstation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.expressstation.model.dto.task.TaskAddRequest;
import com.expressstation.model.dto.task.TaskCompleteRequest;
import com.expressstation.model.dto.task.TaskProblemHandleRequest;
import com.expressstation.model.entity.Task;
import com.expressstation.model.entity.Waybill;
import javax.servlet.http.HttpServletRequest;

public interface TaskService extends IService<Task> {
    Long assignTask(TaskAddRequest taskAddRequest, HttpServletRequest request);
    boolean completeTask(TaskCompleteRequest taskCompleteRequest, HttpServletRequest request);
    Long autoAssignDeliveryTask(Waybill waybill, Long operatorId);
    boolean handleProblem(TaskProblemHandleRequest handleRequest, HttpServletRequest request);
    boolean markTimeoutReminded(Long taskId, HttpServletRequest request);
}
