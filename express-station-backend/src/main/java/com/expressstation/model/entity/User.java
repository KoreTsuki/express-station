package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName(value = "user")
@Data
public class User {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String userAccount;
    private String userPassword;
    private String realName;
    private String phone;
    private String userAvatar;
    private Integer roleType;
    private String branchName;
    private Long areaId;
    private Integer accountStatus;
    private Integer passwordErrorCount;
    private Date lockTime;
    private Date lastLoginTime;
    private Date passwordUpdateTime;
    private Date createTime;
    private Date updateTime;

    @TableLogic
    private Integer isDelete;
}
