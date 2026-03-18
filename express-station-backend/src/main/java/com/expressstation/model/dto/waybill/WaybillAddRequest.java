package com.expressstation.model.dto.waybill;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class WaybillAddRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String senderName;
    private String senderPhone;
    private String senderAddress;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private Long receiverAreaId;
    private String receiverAreaName;
    private BigDecimal weight;
    private String pickupProofUrl;
}
