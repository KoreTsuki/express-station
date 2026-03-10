package com.expressstation.model.dto.user;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户注册请求体
 */
@Data
public class UserRegisterRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户账号
     */
    private String userAccount;

    /**
     * 用户密码
     */
    private String userPassword;

    /**
     * 校验密码
     */
    private String checkPassword;

    /**
     * 手机号码 (快递业务核心关联字段)
     */
    private String phone;

    /**
     * 角色类型：0-客户, 1-快递员, 2-管理员
     * (如果不传，后端 Service 默认会处理为 0)
     */
    private Integer roleType;
}