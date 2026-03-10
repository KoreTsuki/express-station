package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import lombok.Data;

/**
 * 派件区域配置
 * @TableName dispatch_area
 */
@TableName(value ="dispatch_area")
@Data
public class DispatchArea {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 区域名称(如：高新区A栋、清华大学紫荆公寓)
     */
    private String areaName;

    /**
     * 负责该区域的快递员ID
     */
    private Long courierId;

    /**
     * 备注说明
     */
    private String remark;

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