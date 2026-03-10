package com.expressstation.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.expressstation.model.dto.user.UserQueryRequest;
import com.expressstation.model.entity.User;
import com.expressstation.model.vo.LoginUserVO;
import com.expressstation.model.vo.UserVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @description 针对表【user(用户信息)】的数据库操作Service
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @param phone         手机号码
     * @param roleType      角色类型 (可选填，通常注册默认为普通客户)
     * @return 新用户 id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword, String phone, Integer roleType);

    /**
     * 用户登录
     *
     * @param userAccount  用户账户
     * @param userPassword 用户密码
     * @param request      HTTP请求
     * @return 脱敏后的已登录用户信息
     */
    LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**
     * 获取当前登录用户
     *
     * @param request HTTP请求
     * @return 当前用户实体
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 获取当前登录用户（允许未登录）
     *
     * @param request HTTP请求
     * @return 当前用户实体或null
     */
    User getLoginUserPermitNull(HttpServletRequest request);

    /**
     * 是否为管理员
     *
     * @param request HTTP请求
     * @return true如果是管理员
     */
    boolean isAdmin(HttpServletRequest request);

    /**
     * 是否为管理员
     *
     * @param user 用户实体
     * @return true如果是管理员
     */
    boolean isAdmin(User user);

    /**
     * 用户注销
     *
     * @param request HTTP请求
     * @return 注销结果
     */
    boolean userLogout(HttpServletRequest request);

    /**
     * 获取脱敏的已登录用户信息
     *
     * @param user 用户实体
     * @return 脱敏VO
     */
    LoginUserVO getLoginUserVO(User user);

    /**
     * 获取脱敏的用户信息
     *
     * @param user 用户实体
     * @return 脱敏VO
     */
    UserVO getUserVO(User user);

    /**
     * 获取脱敏的用户信息列表
     *
     * @param userList 用户实体列表
     * @return 脱敏VO列表
     */
    List<UserVO> getUserVO(List<User> userList);

    /**
     * 获取查询条件
     *
     * @param userQueryRequest 查询请求参数
     * @return MybatisPlus 查询封装
     */
    QueryWrapper<User> getQueryWrapper(UserQueryRequest userQueryRequest);

}