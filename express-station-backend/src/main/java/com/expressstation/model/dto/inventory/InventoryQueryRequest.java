package com.expressstation.model.dto.inventory;

import com.expressstation.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

/**
 * 库存查询请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class InventoryQueryRequest extends PageRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String trackingNo;
    private String shelfCode;
    
    /** 库存状态：1-在库，2-已出库，3-超期滞留 */
    private Integer status;
}