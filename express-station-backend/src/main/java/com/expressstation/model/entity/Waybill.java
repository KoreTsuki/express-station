package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 运单信息
 * @TableName waybill
 */
@TableName(value ="waybill")
@Data
public class Waybill {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 运单号
     */
    private String trackingNo;

    /**
     * 寄件人用户id
     */
    private Long senderId;

    /**
     * 寄件人姓名
     */
    private String senderName;

    /**
     * 寄件人电话
     */
    private String senderPhone;

    /**
     * 寄件详细地址
     */
    private String senderAddress;

    /**
     * 收件人姓名
     */
    private String receiverName;

    /**
     * 收件人电话
     */
    private String receiverPhone;

    /**
     * 收件详细地址
     */
    private String receiverAddress;

    /**
     * 物品重量(kg)
     */
    private BigDecimal weight;

    /**
     * 运费金额(元)
     */
    private BigDecimal freightFee;

    /**
     * 运单状态：0-待取件, 1-已揽收, 2-已到站, 3-派件中, 4-已签收, 5-异常
     */
    private Integer status;

    /**
     * 创建时间(下单时间)
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否删除
     */
    @TableLogic
private Integer isDelete;
}