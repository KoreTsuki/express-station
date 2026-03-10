package com.expressstation.model.dto.customerservice;

import lombok.Data;
import java.io.Serializable;

/**
 * 客户提交客服工单请求
 */
@Data
public class CustomerServiceAddRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 相关运单号 (如果是寄件预约或普通留言，可为空) */
    private String trackingNo;

    /** 业务类型：1-投诉，2-评价，3-留言/预约 */
    private Integer bizType;

    /** 具体内容 */
    private String content;

    /** 评分(1-5星)，仅评价类型时需要 */
    private Integer rating;
}