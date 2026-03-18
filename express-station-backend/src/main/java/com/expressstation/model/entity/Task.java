package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName(value = "task")
@Data
public class Task {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String trackingNo;
    private Long courierId;
    private Integer taskType;
    private Integer status;
    private String remark;
    private Date expectCompleteTime;
    private Date completeTime;
    private Integer autoAssigned;
    private String proofUrl;
    private String proofRemark;
    private Integer timeoutReminded;
    private Date timeoutRemindTime;
    private String problemType;
    private String problemDescription;
    private Integer problemStatus;
    private String problemHandleRemark;
    private Date problemHandleTime;
    private Date createTime;
    private Date updateTime;

    @TableLogic
    private Integer isDelete;
}
