package com.expressstation.model.vo;

import com.expressstation.model.entity.Waybill;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import org.springframework.beans.BeanUtils;

@Data
public class WaybillVO implements Serializable {
    private static final long serialVersionUID = 1L;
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

    public static WaybillVO objToVo(Waybill waybill) {
        if (waybill == null) {
            return null;
        }
        WaybillVO waybillVO = new WaybillVO();
        BeanUtils.copyProperties(waybill, waybillVO);
        return waybillVO;
    }
}
