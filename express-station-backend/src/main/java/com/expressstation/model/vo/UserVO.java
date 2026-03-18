package com.expressstation.model.vo;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@Data
public class UserVO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String userAccount;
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
}
