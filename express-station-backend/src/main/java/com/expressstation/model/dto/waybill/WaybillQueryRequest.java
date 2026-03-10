package com.expressstation.model.dto.waybill;

import com.expressstation.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

/**
 * 运单查询请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class WaybillQueryRequest extends PageRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String trackingNo;
    private Long senderId;
    private String senderPhone;
    private String receiverPhone;
    private Integer status;
}