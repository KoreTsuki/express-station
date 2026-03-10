package com.expressstation.model.dto.inventory;

import lombok.Data;
import java.io.Serializable;

/**
 * 快递入库/上架请求
 */
@Data
public class InventoryAddRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 运单号 */
    private String trackingNo;

    /** 货架/库位号 (如：A区-01-05) */
    private String shelfCode;
}