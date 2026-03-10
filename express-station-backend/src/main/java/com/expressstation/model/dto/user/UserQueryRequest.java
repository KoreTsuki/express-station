package com.expressstation.model.dto.user;

import com.expressstation.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 用户查询请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 用户账号 (支持模糊查询)
     */
    private String userAccount;

    /**
     * 真实姓名 (支持模糊查询)
     */
    private String realName;

    /**
     * 手机号码 (支持模糊查询)
     */
    private String phone;

    /**
     * 角色类型：0-客户, 1-快递员, 2-管理员
     */
    private Integer roleType;

    private static final long serialVersionUID = 1L;
}