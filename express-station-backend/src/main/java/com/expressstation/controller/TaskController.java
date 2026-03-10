package com.expressstation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.dto.task.TaskAddRequest;
import com.expressstation.model.dto.task.TaskCompleteRequest;
import com.expressstation.model.dto.task.TaskQueryRequest;
import com.expressstation.model.entity.Task;
import com.expressstation.model.entity.User;
import com.expressstation.service.TaskService;
import com.expressstation.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 收派件任务接口
 */
@RestController
@RequestMapping("/task")
@Slf4j
@CrossOrigin
public class TaskController {

    @Resource
    private TaskService taskService;
    @Resource
    private UserService userService;

    /**
     * 站长/管理员指派任务
     */
    @PostMapping("/assign")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Long> assignTask(@RequestBody TaskAddRequest taskAddRequest, HttpServletRequest request) {
        if (taskAddRequest == null || StringUtils.isBlank(taskAddRequest.getTrackingNo()) || taskAddRequest.getCourierId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long taskId = taskService.assignTask(taskAddRequest, request);
        return ResultUtils.success(taskId);
    }

    /**
     * 快递员完成任务（标记揽收或签收）
     */
    @PostMapping("/complete")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Boolean> completeTask(@RequestBody TaskCompleteRequest taskCompleteRequest, HttpServletRequest request) {
        if (taskCompleteRequest == null || taskCompleteRequest.getId() == null || taskCompleteRequest.getStatus() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = taskService.completeTask(taskCompleteRequest, request);
        return ResultUtils.success(result);
    }

    /**
     * 分页查询任务列表
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = "COURIER") // 管理员和快递员均可查看
    public BaseResponse<Page<Task>> listTaskByPage(@RequestBody TaskQueryRequest queryRequest, HttpServletRequest request) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        
        QueryWrapper<Task> queryWrapper = new QueryWrapper<>();
        // 只能看自己的任务
        queryWrapper.eq("courierId", loginUser.getId());
        
        queryWrapper.eq(StringUtils.isNotBlank(queryRequest.getTrackingNo()), "trackingNo", queryRequest.getTrackingNo());
        queryWrapper.eq(queryRequest.getTaskType() != null, "taskType", queryRequest.getTaskType());
        if (queryRequest.getStatus() != null) {
            if (queryRequest.getStatus() == 1) {
                // 如果前端传1(代表已完成Tab)，则把成功的(1)和异常的(2)全查出来
                queryWrapper.in("status", 1, 2);
            } else {
                // 否则正常查询（比如 0-待处理）
                queryWrapper.eq("status", queryRequest.getStatus());
            }
        }
        queryWrapper.orderByDesc("createTime");

        Page<Task> taskPage = taskService.page(new Page<>(queryRequest.getCurrent(), queryRequest.getPageSize()), queryWrapper);
        return ResultUtils.success(taskPage);
    }
}