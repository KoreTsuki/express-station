package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import lombok.Data;

/**
 * 收派件任务
 * @TableName task
 */
@TableName(value ="task")
@Data
public class Task {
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
     * 分配的快递员id
     */
    private Long courierId;

    /**
     * 任务类型：1-上门收件，2-网点派件
     */
    private Integer taskType;

    /**
     * 任务状态：0-待处理，1-已完成，2-异常
     */
    private Integer status;

    /**
     * 任务备注
     */
    private String remark;

    /**
     * 任务完成时间
     */
    private Date completeTime;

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