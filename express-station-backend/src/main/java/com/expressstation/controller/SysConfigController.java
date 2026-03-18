package com.expressstation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.DeleteRequest;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.PageRequest;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.entity.DataBackup;
import com.expressstation.model.entity.OperationLog;
import com.expressstation.model.entity.SysConfig;
import com.expressstation.service.DataBackupService;
import com.expressstation.service.OperationLogService;
import com.expressstation.service.SysConfigService;
import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sysConfig")
@CrossOrigin
public class SysConfigController {

    @Resource
    private SysConfigService sysConfigService;
    @Resource
    private OperationLogService operationLogService;
    @Resource
    private DataBackupService dataBackupService;

    @GetMapping("/list")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<List<SysConfig>> listConfigs() {
        return ResultUtils.success(sysConfigService.list());
    }

    @GetMapping("/get/value")
    public BaseResponse<String> getConfigValueByKey(@RequestParam String configKey) {
        if (StringUtils.isBlank(configKey)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(sysConfigService.getStringConfig(configKey, null));
    }

    @PostMapping("/update")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> updateConfig(@RequestBody SysConfig sysConfig) {
        if (sysConfig == null || sysConfig.getId() == null || StringUtils.isBlank(sysConfig.getConfigValue())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(sysConfigService.updateById(sysConfig));
    }

    @PostMapping("/log/list/page")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Page<OperationLog>> listLogs(@RequestBody PageRequest pageRequest) {
        return ResultUtils.success(operationLogService.page(new Page<>(pageRequest.getCurrent(), pageRequest.getPageSize()), new QueryWrapper<OperationLog>().orderByDesc("createTime")));
    }

    @PostMapping("/backup/create")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Long> createBackup(HttpServletRequest request) {
        return ResultUtils.success(dataBackupService.createBackup(request));
    }

    @GetMapping("/backup/list")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<List<DataBackup>> listBackups() {
        return ResultUtils.success(dataBackupService.list(new QueryWrapper<DataBackup>().orderByDesc("createTime")));
    }

    @PostMapping("/backup/restore")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> restoreBackup(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(dataBackupService.restoreBackup(deleteRequest.getId(), request));
    }
}
