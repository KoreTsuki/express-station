package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import lombok.Data;

/**
 * 物流轨迹记录
 * @TableName logistics_record
 */
@TableName(value ="logistics_record")
@Data
public class LogisticsRecord {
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
     * 节点状态代码(对应运单状态)
     */
    private Integer nodeStatus;

    /**
     * 轨迹描述
     */
    private String description;

    /**
     * 操作员/快递员id
     */
    private Long operatorId;

    /**
     * 创建时间(轨迹发生时间)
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