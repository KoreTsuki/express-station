package com.expressstation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.DeleteRequest;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.dto.task.TaskAddRequest;
import com.expressstation.model.dto.task.TaskCompleteRequest;
import com.expressstation.model.dto.task.TaskProblemHandleRequest;
import com.expressstation.model.dto.task.TaskQueryRequest;
import com.expressstation.model.entity.Task;
import com.expressstation.model.entity.User;
import com.expressstation.service.TaskService;
import com.expressstation.service.UserService;
import java.util.Date;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/task")
@CrossOrigin
public class TaskController {

    @Resource
    private TaskService taskService;
    @Resource
    private UserService userService;

    @PostMapping("/assign")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Long> assignTask(@RequestBody TaskAddRequest taskAddRequest, HttpServletRequest request) {
        if (taskAddRequest == null || StringUtils.isBlank(taskAddRequest.getTrackingNo()) || taskAddRequest.getCourierId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(taskService.assignTask(taskAddRequest, request));
    }

    @PostMapping("/complete")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Boolean> completeTask(@RequestBody TaskCompleteRequest taskCompleteRequest, HttpServletRequest request) {
        if (taskCompleteRequest == null || taskCompleteRequest.getId() == null || taskCompleteRequest.getStatus() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(taskService.completeTask(taskCompleteRequest, request));
    }

    @PostMapping("/problem/handle")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> handleProblem(@RequestBody TaskProblemHandleRequest handleRequest, HttpServletRequest request) {
        if (handleRequest == null || handleRequest.getId() == null || handleRequest.getProblemStatus() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(taskService.handleProblem(handleRequest, request));
    }

    @PostMapping("/timeout/remind")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Boolean> markTimeoutReminded(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(taskService.markTimeoutReminded(deleteRequest.getId(), request));
    }

    @PostMapping("/list/page")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Page<Task>> listTaskByPage(@RequestBody TaskQueryRequest queryRequest, HttpServletRequest request) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        QueryWrapper<Task> queryWrapper = new QueryWrapper<>();
        if (!userService.isAdmin(loginUser)) {
            queryWrapper.eq("courierId", loginUser.getId());
        } else if (queryRequest.getCourierId() != null) {
            queryWrapper.eq("courierId", queryRequest.getCourierId());
        }
        queryWrapper.eq(StringUtils.isNotBlank(queryRequest.getTrackingNo()), "trackingNo", queryRequest.getTrackingNo());
        queryWrapper.eq(queryRequest.getTaskType() != null, "taskType", queryRequest.getTaskType());
        queryWrapper.eq(queryRequest.getProblemStatus() != null, "problemStatus", queryRequest.getProblemStatus());
        if (queryRequest.getStatus() != null) {
            if (queryRequest.getStatus() == 1) {
                queryWrapper.in("status", 1, 2, 3);
            } else {
                queryWrapper.eq("status", queryRequest.getStatus());
            }
        }
        if (Boolean.TRUE.equals(queryRequest.getOnlyTimeout())) {
            queryWrapper.eq("status", 0).lt("expectCompleteTime", new Date());
        }
        queryWrapper.orderByDesc("createTime");
        return ResultUtils.success(taskService.page(new Page<>(queryRequest.getCurrent(), queryRequest.getPageSize()), queryWrapper));
    }
}
