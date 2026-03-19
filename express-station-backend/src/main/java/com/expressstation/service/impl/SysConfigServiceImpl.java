package com.expressstation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.mapper.SysConfigMapper;
import com.expressstation.model.entity.SysConfig;
import com.expressstation.service.SysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements SysConfigService {

    @Override
    public int getIntConfig(String key, int defaultValue) {
        String value = getStringConfig(key, String.valueOf(defaultValue));
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    @Override
    public double getDoubleConfig(String key, double defaultValue) {
        String value = getStringConfig(key, String.valueOf(defaultValue));
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    @Override
    public String getStringConfig(String key, String defaultValue) {
        SysConfig config = this.getOne(new QueryWrapper<SysConfig>().eq("configKey", key));
        if (config == null || StringUtils.isBlank(config.getConfigValue())) {
            return defaultValue;
        }
        return config.getConfigValue();
    }
}
