package com.expressstation.model.dto.inventory;

import java.io.Serializable;
import lombok.Data;

@Data
public class InventoryAddRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String trackingNo;
    private String shelfCode;
    private String inboundImageUrl;
}
