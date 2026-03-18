package com.expressstation.model.dto.user;

import java.io.Serializable;
import lombok.Data;

@Data
public class UserUpdateRequest implements Serializable {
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
}
