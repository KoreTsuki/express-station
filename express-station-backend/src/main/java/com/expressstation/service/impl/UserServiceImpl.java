package com.expressstation.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.common.ErrorCode;
import com.expressstation.constant.CommonConstant;
import com.expressstation.constant.UserConstant;
import com.expressstation.exception.BusinessException;
import com.expressstation.mapper.UserMapper;
import com.expressstation.model.dto.user.UserQueryRequest;
import com.expressstation.model.entity.User;
import com.expressstation.model.enums.UserRoleEnum;
import com.expressstation.model.vo.LoginUserVO;
import com.expressstation.model.vo.UserVO;
import com.expressstation.service.SysConfigService;
import com.expressstation.service.UserService;
import com.expressstation.utils.SqlUtils;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    public static final String SALT = "express_station";
    private static final int ACCOUNT_STATUS_ACTIVE = 0;
    private static final int ACCOUNT_STATUS_LOCKED = 1;
    private static final int ACCOUNT_STATUS_DISABLED = 2;

    @Resource
    private SysConfigService sysConfigService;

    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword, String phone, Integer roleType) {
        if (StringUtils.isAnyBlank(userAccount, userPassword, checkPassword, phone)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "params is blank");
        }
        if (userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "user account too short");
        }
        if (userPassword.length() < 8 || checkPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "password too short");
        }
        if (!userPassword.equals(checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "passwords are inconsistent");
        }
        if (roleType == null) {
            roleType = UserRoleEnum.CUSTOMER.getValue();
        }
        synchronized (userAccount.intern()) {
            if (this.count(new QueryWrapper<User>().eq("userAccount", userAccount)) > 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "account exists");
            }
            if (this.count(new QueryWrapper<User>().eq("phone", phone)) > 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "phone exists");
            }
            User user = new User();
            user.setUserAccount(userAccount);
            user.setUserPassword(DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes()));
            user.setPhone(phone);
            user.setRoleType(roleType);
            user.setAccountStatus(ACCOUNT_STATUS_ACTIVE);
            user.setPasswordErrorCount(0);
            user.setPasswordUpdateTime(new Date());
            boolean saveResult = this.save(user);
            if (!saveResult) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "register failed");
            }
            return user.getId();
        }
    }

    @Override
    public LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "params is blank");
        }
        User user = this.getOne(new QueryWrapper<User>().eq("userAccount", userAccount));
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "account or password error");
        }
        if (ACCOUNT_STATUS_DISABLED == user.getAccountStatus()) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "account disabled");
        }
        if (ACCOUNT_STATUS_LOCKED == user.getAccountStatus()) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "account locked");
        }
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
        if (!encryptPassword.equals(user.getUserPassword())) {
            int maxFailCount = sysConfigService.getIntConfig("ACCOUNT_MAX_FAIL_COUNT", 5);
            int currentErrorCount = user.getPasswordErrorCount() == null ? 0 : user.getPasswordErrorCount();
            user.setPasswordErrorCount(currentErrorCount + 1);
            if (user.getPasswordErrorCount() >= maxFailCount) {
                user.setAccountStatus(ACCOUNT_STATUS_LOCKED);
                user.setLockTime(new Date());
            }
            this.updateById(user);
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "account or password error");
        }
        user.setPasswordErrorCount(0);
        user.setLockTime(null);
        user.setLastLoginTime(new Date());
        user.setAccountStatus(ACCOUNT_STATUS_ACTIVE);
        this.updateById(user);
        request.getSession().setAttribute(UserConstant.USER_LOGIN_STATE, user);
        return this.getLoginUserVO(user);
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {
        Object userObj = request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null || currentUser.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        currentUser = this.getById(currentUser.getId());
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        if (ACCOUNT_STATUS_DISABLED == currentUser.getAccountStatus()) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "account disabled");
        }
        return currentUser;
    }

    @Override
    public User getLoginUserPermitNull(HttpServletRequest request) {
        Object userObj = request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null || currentUser.getId() == null) {
            return null;
        }
        return this.getById(currentUser.getId());
    }

    @Override
    public boolean isAdmin(HttpServletRequest request) {
        return isAdmin((User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE));
    }

    @Override
    public boolean isAdmin(User user) {
        return user != null && UserRoleEnum.ADMIN.getValue().equals(user.getRoleType());
    }

    @Override
    public boolean userLogout(HttpServletRequest request) {
        request.getSession().removeAttribute(UserConstant.USER_LOGIN_STATE);
        return true;
    }

    @Override
    public LoginUserVO getLoginUserVO(User user) {
        if (user == null) {
            return null;
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtils.copyProperties(user, loginUserVO);
        return loginUserVO;
    }

    @Override
    public UserVO getUserVO(User user) {
        if (user == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public List<UserVO> getUserVO(List<User> userList) {
        if (CollUtil.isEmpty(userList)) {
            return new ArrayList<>();
        }
        return userList.stream().map(this::getUserVO).collect(Collectors.toList());
    }

    @Override
    public QueryWrapper<User> getQueryWrapper(UserQueryRequest userQueryRequest) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (userQueryRequest == null) {
            return queryWrapper;
        }
        queryWrapper.eq(userQueryRequest.getId() != null, "id", userQueryRequest.getId());
        queryWrapper.eq(userQueryRequest.getRoleType() != null, "roleType", userQueryRequest.getRoleType());
        queryWrapper.eq(userQueryRequest.getAreaId() != null, "areaId", userQueryRequest.getAreaId());
        queryWrapper.eq(userQueryRequest.getAccountStatus() != null, "accountStatus", userQueryRequest.getAccountStatus());
        queryWrapper.like(StringUtils.isNotBlank(userQueryRequest.getUserAccount()), "userAccount", userQueryRequest.getUserAccount());
        queryWrapper.like(StringUtils.isNotBlank(userQueryRequest.getRealName()), "realName", userQueryRequest.getRealName());
        queryWrapper.like(StringUtils.isNotBlank(userQueryRequest.getPhone()), "phone", userQueryRequest.getPhone());
        queryWrapper.like(StringUtils.isNotBlank(userQueryRequest.getBranchName()), "branchName", userQueryRequest.getBranchName());
        String sortField = userQueryRequest.getSortField();
        String sortOrder = userQueryRequest.getSortOrder();
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), CommonConstant.SORT_ORDER_ASC.equals(sortOrder), sortField);
        queryWrapper.orderByDesc("createTime");
        return queryWrapper;
    }

    @Override
    public boolean unlockUser(Long userId) {
        User user = new User();
        user.setId(userId);
        user.setAccountStatus(ACCOUNT_STATUS_ACTIVE);
        user.setPasswordErrorCount(0);
        user.setLockTime(null);
        return this.updateById(user);
    }
}
