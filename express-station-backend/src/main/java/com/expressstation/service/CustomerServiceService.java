package com.expressstation.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.expressstation.model.dto.customerservice.CustomerServiceAddRequest;
import com.expressstation.model.dto.customerservice.CustomerServiceQueryRequest;
import com.expressstation.model.dto.customerservice.CustomerServiceReplyRequest;
import com.expressstation.model.entity.CustomerService;

import javax.servlet.http.HttpServletRequest;

public interface CustomerServiceService extends IService<CustomerService> {

    /** 客户提交工单 */
    Long addTicket(CustomerServiceAddRequest addRequest, HttpServletRequest request);

    /** 管理员回复工单 */
    boolean replyTicket(CustomerServiceReplyRequest replyRequest, HttpServletRequest request);

    /** 构造查询条件 */
    QueryWrapper<CustomerService> getQueryWrapper(CustomerServiceQueryRequest queryRequest);
}