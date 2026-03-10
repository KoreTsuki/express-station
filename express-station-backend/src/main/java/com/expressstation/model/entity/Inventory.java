package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import lombok.Data;

/**
 * 网点暂存库存
 * @TableName inventory
 */
@TableName(value ="inventory")
@Data
public class Inventory {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 运单号
     */
    private String trackingNo;

    /**
     * 货架/库位号
     */
    private String shelfCode;

    /**
     * 库存状态：1-在库，2-已出库，3-超期滞留
     */
    private Integer status;

    /**
     * 入库时间
     */
    private Date inboundTime;

    /**
     * 出库时间
     */
    private Date outboundTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否删除
     */
    @TableLogic
private Integer isDelete;
}