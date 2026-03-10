package com.expressstation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.expressstation.model.dto.task.TaskAddRequest;
import com.expressstation.model.dto.task.TaskCompleteRequest;
import com.expressstation.model.entity.Task;
import javax.servlet.http.HttpServletRequest;

public interface TaskService extends IService<Task> {

    /**
     * 管理员指派收派件任务
     */
    Long assignTask(TaskAddRequest taskAddRequest, HttpServletRequest request);

    /**
     * 快递员完成任务
     */
    boolean completeTask(TaskCompleteRequest taskCompleteRequest, HttpServletRequest request);
}