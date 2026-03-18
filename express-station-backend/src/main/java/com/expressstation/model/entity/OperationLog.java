package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName(value = "operation_log")
@Data
public class OperationLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String requestId;
    private String requestPath;
    private String requestMethod;
    private String requestIp;
    private Long operatorId;
    private String operatorName;
    private String requestParams;
    private Integer responseCode;
    private String responseMsg;
    private Long costMillis;
    private Integer success;
    private Date createTime;
    private Date updateTime;

    @TableLogic
    private Integer isDelete;
}
