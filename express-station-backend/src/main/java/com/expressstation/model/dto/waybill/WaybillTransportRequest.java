package com.expressstation.model.dto.waybill;

import lombok.Data;
import java.io.Serializable;

/**
 * 运单发车运输请求体
 */
@Data
public class WaybillTransportRequest implements Serializable {

    /**
     * 运单号
     */
    private String trackingNo;

    /**
     * 运输备注（可选，例如：发往北京分拨中心）
     */
    private String remark;

    private static final long serialVersionUID = 1L;
}