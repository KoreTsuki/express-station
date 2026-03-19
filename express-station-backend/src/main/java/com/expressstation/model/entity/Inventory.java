package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName(value = "inventory")
@Data
public class Inventory {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String trackingNo;
    private String shelfCode;
    private Integer status;
    private Date inboundTime;
    private Date outboundTime;
    private String inboundImageUrl;
    private String outboundImageUrl;
    private Integer reminderStatus;
    private Date reminderTime;
    private Date createTime;
    private Date updateTime;

    @TableLogic
    private Integer isDelete;
}
