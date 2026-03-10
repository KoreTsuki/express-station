package com.expressstation.model.dto.inventory;

import lombok.Data;
import java.io.Serializable;

/**
 * 快递出库请求
 */
@Data
public class InventoryOutRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 运单号 */
    private String trackingNo;
}