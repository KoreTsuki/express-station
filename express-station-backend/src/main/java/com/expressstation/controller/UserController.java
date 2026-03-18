package com.expressstation.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.DeleteRequest;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.exception.ThrowUtils;
import com.expressstation.model.dto.user.UserAddRequest;
import com.expressstation.model.dto.user.UserLoginRequest;
import com.expressstation.model.dto.user.UserQueryRequest;
import com.expressstation.model.dto.user.UserRegisterRequest;
import com.expressstation.model.dto.user.UserUpdateMyRequest;
import com.expressstation.model.dto.user.UserUpdateRequest;
import com.expressstation.model.entity.User;
import com.expressstation.model.vo.LoginUserVO;
import com.expressstation.model.vo.UserVO;
import com.expressstation.service.UserService;
import java.util.Date;
import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.expressstation.service.impl.UserServiceImpl.SALT;

@RestController
@RequestMapping("/user")
@Slf4j
@CrossOrigin
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/register")
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest) {
        if (userRegisterRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long result = userService.userRegister(userRegisterRequest.getUserAccount(), userRegisterRequest.getUserPassword(),
                userRegisterRequest.getCheckPassword(), userRegisterRequest.getPhone(), userRegisterRequest.getRoleType());
        return ResultUtils.success(result);
    }

    @PostMapping("/login")
    public BaseResponse<LoginUserVO> userLogin(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        if (userLoginRequest == null || StringUtils.isAnyBlank(userLoginRequest.getUserAccount(), userLoginRequest.getUserPassword())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(userService.userLogin(userLoginRequest.getUserAccount(), userLoginRequest.getUserPassword(), request));
    }

    @PostMapping("/logout")
    public BaseResponse<Boolean> userLogout(HttpServletRequest request) {
        return ResultUtils.success(userService.userLogout(request));
    }

    @GetMapping("/get/login")
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request) {
        return ResultUtils.success(userService.getLoginUserVO(userService.getLoginUser(request)));
    }

    @PostMapping("/add")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Long> addUser(@RequestBody UserAddRequest userAddRequest) {
        if (userAddRequest == null || StringUtils.isAnyBlank(userAddRequest.getUserAccount(), userAddRequest.getPhone())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = new User();
        BeanUtils.copyProperties(userAddRequest, user);
        user.setUserPassword(DigestUtils.md5DigestAsHex((SALT + "12345678").getBytes()));
        user.setPasswordUpdateTime(new Date());
        user.setPasswordErrorCount(0);
        if (user.getAccountStatus() == null) {
            user.setAccountStatus(0);
        }
        boolean result = userService.save(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(user.getId());
    }

    @PostMapping("/delete")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> deleteUser(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(userService.removeById(deleteRequest.getId()));
    }

    @PostMapping("/update")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> updateUser(@RequestBody UserUpdateRequest userUpdateRequest) {
        if (userUpdateRequest == null || userUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = new User();
        BeanUtils.copyProperties(userUpdateRequest, user);
        return ResultUtils.success(userService.updateById(user));
    }

    @PostMapping("/unlock")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> unlockUser(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(userService.unlockUser(deleteRequest.getId()));
    }

    @GetMapping("/get")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<User> getUserById(@RequestParam long id) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(userService.getById(id));
    }

    @GetMapping("/get/vo")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<UserVO> getUserVOById(@RequestParam long id) {
        return ResultUtils.success(userService.getUserVO(userService.getById(id)));
    }

    @PostMapping("/list/page")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Page<User>> listUserByPage(@RequestBody UserQueryRequest userQueryRequest) {
        return ResultUtils.success(userService.page(new Page<>(userQueryRequest.getCurrent(), userQueryRequest.getPageSize()), userService.getQueryWrapper(userQueryRequest)));
    }

    @PostMapping("/list/page/vo")
    public BaseResponse<Page<UserVO>> listUserVOByPage(@RequestBody UserQueryRequest userQueryRequest) {
        Page<User> userPage = userService.page(new Page<>(userQueryRequest.getCurrent(), userQueryRequest.getPageSize()), userService.getQueryWrapper(userQueryRequest));
        Page<UserVO> userVOPage = new Page<>(userQueryRequest.getCurrent(), userQueryRequest.getPageSize(), userPage.getTotal());
        List<UserVO> userVOList = userService.getUserVO(userPage.getRecords());
        userVOPage.setRecords(userVOList);
        return ResultUtils.success(userVOPage);
    }

    @PostMapping("/update/my")
    public BaseResponse<Boolean> updateMyUser(@RequestBody UserUpdateMyRequest userUpdateMyRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        User user = new User();
        BeanUtils.copyProperties(userUpdateMyRequest, user);
        user.setId(loginUser.getId());
        user.setAccountStatus(null);
        user.setPasswordErrorCount(null);
        user.setRoleType(null);
        return ResultUtils.success(userService.updateById(user));
    }
}
