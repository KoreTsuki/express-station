package com.expressstation.model.dto.user;

import java.io.Serializable;
import lombok.Data;

@Data
public class UserUpdateMyRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String userPassword;
    private String realName;
    private String phone;
    private Long areaId;
}
