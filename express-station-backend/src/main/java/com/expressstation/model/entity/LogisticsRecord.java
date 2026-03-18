package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName(value = "logistics_record")
@Data
public class LogisticsRecord {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String trackingNo;
    private Integer nodeStatus;
    private String description;
    private Long operatorId;
    private Integer pushStatus;
    private String pushContent;
    private Date pushTime;
    private Integer editedFlag;
    private Long editedBy;
    private String editRemark;
    private Date createTime;
    private Date updateTime;

    @TableLogic
    private Integer isDelete;
}
