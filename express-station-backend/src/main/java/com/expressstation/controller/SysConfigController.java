package com.expressstation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.entity.SysConfig;
import com.expressstation.service.SysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 后台系统参数设置接口
 */
@RestController
@RequestMapping("/sysConfig")
@Slf4j
@CrossOrigin
public class SysConfigController {

    @Resource
    private SysConfigService sysConfigService;

    /**
     * 获取所有系统参数列表
     */
    @GetMapping("/list")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<List<SysConfig>> listConfigs() {
        List<SysConfig> list = sysConfigService.list();
        return ResultUtils.success(list);
    }

    /**
     * 根据键名获取单个参数值 (供其他业务逻辑调用，如算运费时查一下 BASE_FREIGHT_FEE)
     */
    @GetMapping("/get/value")
    public BaseResponse<String> getConfigValueByKey(@RequestParam String configKey) {
        if (StringUtils.isBlank(configKey)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        QueryWrapper<SysConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("configKey", configKey);
        SysConfig config = sysConfigService.getOne(queryWrapper);
        
        return ResultUtils.success(config != null ? config.getConfigValue() : null);
    }

    /**
     * 管理员修改系统参数
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> updateConfig(@RequestBody SysConfig sysConfig) {
        if (sysConfig == null || sysConfig.getId() == null || StringUtils.isBlank(sysConfig.getConfigValue())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数错误");
        }
        
        boolean result = sysConfigService.updateById(sysConfig);
        return ResultUtils.success(result);
    }
}