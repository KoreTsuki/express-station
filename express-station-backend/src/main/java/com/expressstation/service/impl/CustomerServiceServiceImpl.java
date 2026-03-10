package com.expressstation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.common.ErrorCode;
import com.expressstation.exception.BusinessException;
import com.expressstation.mapper.CustomerServiceMapper;
import com.expressstation.model.dto.customerservice.CustomerServiceAddRequest;
import com.expressstation.model.dto.customerservice.CustomerServiceQueryRequest;
import com.expressstation.model.dto.customerservice.CustomerServiceReplyRequest;
import com.expressstation.model.entity.CustomerService;
import com.expressstation.model.entity.User;
import com.expressstation.model.entity.Waybill;
import com.expressstation.service.CustomerServiceService;
import com.expressstation.service.UserService;
import com.expressstation.service.WaybillService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Service
public class CustomerServiceServiceImpl extends ServiceImpl<CustomerServiceMapper, CustomerService> implements CustomerServiceService {

    @Resource
    private UserService userService;

    @Resource
    private WaybillService waybillService;

    @Override
    public Long addTicket(CustomerServiceAddRequest addRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);

        // 1. 如果有关联运单号，校验运单是否存在
        if (StringUtils.isNotBlank(addRequest.getTrackingNo())) {
            QueryWrapper<Waybill> waybillQw = new QueryWrapper<>();
            waybillQw.eq("trackingNo", addRequest.getTrackingNo());
            if (waybillService.count(waybillQw) == 0) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "关联的运单号不存在");
            }
        }

        // 2. 插入客服记录
        CustomerService customerService = new CustomerService();
        BeanUtils.copyProperties(addRequest, customerService);
        customerService.setUserId(loginUser.getId());
        customerService.setStatus(0); // 0-待处理

        boolean result = this.save(customerService);
        if (!result) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "提交失败，请重试");
        }

        return customerService.getId();
    }

    @Override
    public boolean replyTicket(CustomerServiceReplyRequest replyRequest, HttpServletRequest request) {
        // 校验记录是否存在
        CustomerService customerService = this.getById(replyRequest.getId());
        if (customerService == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "客服记录不存在");
        }

        // 更新回复内容和状态
        customerService.setReplyContent(replyRequest.getReplyContent());
        customerService.setStatus(1); // 1-已处理

        return this.updateById(customerService);
    }

    @Override
    public QueryWrapper<CustomerService> getQueryWrapper(CustomerServiceQueryRequest queryRequest) {
        QueryWrapper<CustomerService> queryWrapper = new QueryWrapper<>();
        if (queryRequest == null) {
            return queryWrapper;
        }

        String trackingNo = queryRequest.getTrackingNo();
        Long userId = queryRequest.getUserId();
        Integer bizType = queryRequest.getBizType();
        Integer status = queryRequest.getStatus();

        queryWrapper.eq(StringUtils.isNotBlank(trackingNo), "trackingNo", trackingNo);
        queryWrapper.eq(userId != null, "userId", userId);
        queryWrapper.eq(bizType != null, "bizType", bizType);
        queryWrapper.eq(status != null, "status", status);

        // 按创建时间倒序排，最新的诉求在最前面
        queryWrapper.orderByDesc("createTime");
        return queryWrapper;
    }
}