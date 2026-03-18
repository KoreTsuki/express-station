package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

@TableName(value = "waybill")
@Data
public class Waybill {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String trackingNo;
    private Long senderId;
    private String senderName;
    private String senderPhone;
    private String senderAddress;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private Long receiverAreaId;
    private String receiverAreaName;
    private BigDecimal weight;
    private BigDecimal freightFee;
    private Integer status;
    private Long assignedCourierId;
    private String pickupProofUrl;
    private String deliveryProofUrl;
    private Date pickupTime;
    private Date deliveryTime;
    private Date createTime;
    private Date updateTime;

    @TableLogic
    private Integer isDelete;
}
