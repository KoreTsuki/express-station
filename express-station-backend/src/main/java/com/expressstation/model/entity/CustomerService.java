package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import lombok.Data;

/**
 * 客服与评价
 * @TableName customer_service
 */
@TableName(value ="customer_service")
@Data
public class CustomerService {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 相关运单号
     */
    private String trackingNo;

    /**
     * 客户id
     */
    private Long userId;

    /**
     * 业务类型：1-投诉，2-评价，3-留言
     */
    private Integer bizType;

    /**
     * 具体内容
     */
    private String content;

    /**
     * 评分(1-5星)
     */
    private Integer rating;

    /**
     * 管理员回复内容
     */
    private String replyContent;

    /**
     * 处理状态：0-待处理，1-已处理
     */
    private Integer status;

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