package com.expressstation.model.dto.customerservice;

import lombok.Data;
import java.io.Serializable;

/**
 * 管理员回复客服工单请求
 */
@Data
public class CustomerServiceReplyRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 工单ID */
    private Long id;

    /** 管理员回复内容 */
    private String replyContent;
}