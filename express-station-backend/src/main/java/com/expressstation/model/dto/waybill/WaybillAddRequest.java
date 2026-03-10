package com.expressstation.model.dto.waybill;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 客户下单请求体
 */
@Data
public class WaybillAddRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 寄件人姓名 */
    private String senderName;
    /** 寄件人电话 */
    private String senderPhone;
    /** 寄件详细地址 */
    private String senderAddress;

    /** 收件人姓名 */
    private String receiverName;
    /** 收件人电话 */
    private String receiverPhone;
    /** 收件详细地址 */
    private String receiverAddress;

    /** 物品重量(kg) - 客户可预估填写，后续快递员收件时可修改 */
    private BigDecimal weight;
}