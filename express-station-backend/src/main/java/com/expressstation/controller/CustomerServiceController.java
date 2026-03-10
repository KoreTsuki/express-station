package com.expressstation.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.dto.customerservice.CustomerServiceAddRequest;
import com.expressstation.model.dto.customerservice.CustomerServiceQueryRequest;
import com.expressstation.model.dto.customerservice.CustomerServiceReplyRequest;
import com.expressstation.model.entity.CustomerService;
import com.expressstation.model.entity.User;
import com.expressstation.service.CustomerServiceService;
import com.expressstation.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 客户服务与投诉建议接口
 */
@RestController
@RequestMapping("/customerService")
@Slf4j
@CrossOrigin
public class CustomerServiceController {

    @Resource
    private CustomerServiceService customerServiceService;

    @Resource
    private UserService userService;

    /**
     * 客户提交评价/投诉/留言 (所有登录用户可用)
     */
    @PostMapping("/add")
    public BaseResponse<Long> addTicket(@RequestBody CustomerServiceAddRequest addRequest, HttpServletRequest request) {
        if (addRequest == null || addRequest.getBizType() == null || StringUtils.isBlank(addRequest.getContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "业务类型或内容不能为空");
        }
        Long ticketId = customerServiceService.addTicket(addRequest, request);
        return ResultUtils.success(ticketId);
    }

    /**
     * 网点管理员回复工单
     */
    @PostMapping("/reply")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> replyTicket(@RequestBody CustomerServiceReplyRequest replyRequest, HttpServletRequest request) {
        if (replyRequest == null || replyRequest.getId() == null || StringUtils.isBlank(replyRequest.getReplyContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "回复内容不能为空");
        }
        boolean result = customerServiceService.replyTicket(replyRequest, request);
        return ResultUtils.success(result);
    }

    /**
     * 分页查询客服记录列表 (动态权限)
     */
    @PostMapping("/list/page")
    public BaseResponse<Page<CustomerService>> listTicketByPage(@RequestBody CustomerServiceQueryRequest queryRequest, HttpServletRequest request) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        User loginUser = userService.getLoginUser(request);
        
        // 核心数据隔离：如果不是管理员，强制只能查询当前登录用户提交的工单
        if (!userService.isAdmin(loginUser)) {
            queryRequest.setUserId(loginUser.getId());
        }

        long current = queryRequest.getCurrent();
        long size = queryRequest.getPageSize();
        
        Page<CustomerService> ticketPage = customerServiceService.page(
                new Page<>(current, size), 
                customerServiceService.getQueryWrapper(queryRequest)
        );
        return ResultUtils.success(ticketPage);
    }
}