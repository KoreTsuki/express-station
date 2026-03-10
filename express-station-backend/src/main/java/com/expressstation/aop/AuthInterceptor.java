package com.expressstation.aop;

import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.ErrorCode;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.entity.User;
import com.expressstation.model.enums.UserRoleEnum;
import com.expressstation.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 权限校验 AOP
 */
@Aspect
@Component
public class AuthInterceptor {

    @Resource
    private UserService userService;

    /**
     * 执行拦截
     *
     * @param joinPoint 切入点
     * @param authCheck 权限校验注解
     * @return 执行结果
     */
    @Around("@annotation(authCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        String mustRole = authCheck.mustRole();
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();

        // 1. 获取当前登录用户（内部已经包含未登录抛出异常的逻辑）
        User loginUser = userService.getLoginUser(request);

        // 2. 如果注解中没有指定必须的角色，直接放行
        if (StringUtils.isBlank(mustRole)) {
            return joinPoint.proceed();
        }

        // 3. 获取当前用户的角色枚举对象
        UserRoleEnum currentUserRole = UserRoleEnum.getEnumByValue(loginUser.getRoleType());
        if (currentUserRole == null) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "用户角色异常");
        }

        // 4. 具体权限校验逻辑
        // 4.1 如果接口需要【管理员】权限
        if (UserRoleEnum.ADMIN.name().equals(mustRole)) {
            if (!UserRoleEnum.ADMIN.equals(currentUserRole)) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无管理员权限");
            }
        }
        // 4.2 如果接口需要【快递员】权限（例如接单、更新物流轨迹）
        else if (UserRoleEnum.COURIER.name().equals(mustRole)) {
            // 通常管理员也拥有快递员的操作权限（向下兼容），如果不希望管理员兼容，可以去掉对 ADMIN 的判断
            if (!UserRoleEnum.COURIER.equals(currentUserRole) && !UserRoleEnum.ADMIN.equals(currentUserRole)) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "仅快递员和管理员可操作");
            }
        }
        // 4.3 如果接口需要【客户】权限（如普通下单），通常只要登录了就行，或者做严谨判断
        else if (UserRoleEnum.CUSTOMER.name().equals(mustRole)) {
            // 根据业务需求，通常所有登录用户都可以算作"客户"，或者仅限纯客户
            if (!UserRoleEnum.CUSTOMER.equals(currentUserRole)) {
                // throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无客户权限");
            }
        }

        // 通过权限校验，放行
        return joinPoint.proceed();
    }
}