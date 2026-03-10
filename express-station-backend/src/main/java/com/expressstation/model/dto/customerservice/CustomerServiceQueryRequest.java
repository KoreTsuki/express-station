package com.expressstation.model.dto.customerservice;

import com.expressstation.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

/**
 * 客服工单查询请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomerServiceQueryRequest extends PageRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String trackingNo;
    private Long userId;
    private Integer bizType;
    /** 处理状态：0-待处理，1-已处理 */
    private Integer status;
}