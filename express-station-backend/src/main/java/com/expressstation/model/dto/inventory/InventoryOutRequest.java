package com.expressstation.model.dto.inventory;

import java.io.Serializable;
import lombok.Data;

@Data
public class InventoryOutRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String trackingNo;
    private String outboundImageUrl;
}
