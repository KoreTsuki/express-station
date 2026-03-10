package com.expressstation.model.dto.user;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户更新请求体（管理员使用）
 */
@Data
public class UserUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id (必须，标识要更新哪个用户)
     */
    private Long id;

    /**
     * 用户账号
     */
    private String userAccount;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 角色类型：0-客户, 1-快递员, 2-管理员
     */
    private Integer roleType;
}