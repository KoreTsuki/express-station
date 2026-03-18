package com.expressstation.aop;

import com.expressstation.common.BaseResponse;
import com.expressstation.constant.UserConstant;
import com.expressstation.model.entity.OperationLog;
import com.expressstation.model.entity.User;
import com.expressstation.service.OperationLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.Date;
import java.util.UUID;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Slf4j
public class LogInterceptor {

    @Resource
    private OperationLogService operationLogService;

    @Resource
    private ObjectMapper objectMapper;

    @Around("execution(* com.expressstation.controller.*.*(..))")
    public Object doInterceptor(ProceedingJoinPoint point) throws Throwable {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        String requestId = UUID.randomUUID().toString();
        User loginUser = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        OperationLog operationLog = new OperationLog();
        operationLog.setRequestId(requestId);
        operationLog.setRequestPath(request.getRequestURI());
        operationLog.setRequestMethod(request.getMethod());
        operationLog.setRequestIp(request.getRemoteAddr());
        operationLog.setCreateTime(new Date());
        if (loginUser != null) {
            operationLog.setOperatorId(loginUser.getId());
            operationLog.setOperatorName(loginUser.getUserAccount());
        }
        operationLog.setRequestParams(safeSerialize(point.getArgs()));
        try {
            Object result = point.proceed();
            stopWatch.stop();
            operationLog.setCostMillis(stopWatch.getTotalTimeMillis());
            operationLog.setSuccess(1);
            if (result instanceof BaseResponse) {
                BaseResponse<?> baseResponse = (BaseResponse<?>) result;
                operationLog.setResponseCode(baseResponse.getCode());
                operationLog.setResponseMsg(baseResponse.getMessage());
            }
            operationLogService.save(operationLog);
            return result;
        } catch (Throwable e) {
            stopWatch.stop();
            operationLog.setCostMillis(stopWatch.getTotalTimeMillis());
            operationLog.setSuccess(0);
            operationLog.setResponseMsg(e.getMessage());
            operationLogService.save(operationLog);
            throw e;
        }
    }

    private String safeSerialize(Object[] args) {
        try {
            Object[] serializableArgs = Arrays.stream(args)
                    .filter(item -> !(item instanceof HttpServletRequest))
                    .toArray();
            return objectMapper.writeValueAsString(serializableArgs);
        } catch (Exception e) {
            return "[]";
        }
    }
}
