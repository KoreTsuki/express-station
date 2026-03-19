package com.expressstation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.expressstation.model.entity.SysConfig;

public interface SysConfigService extends IService<SysConfig> {
    int getIntConfig(String key, int defaultValue);
    double getDoubleConfig(String key, double defaultValue);
    String getStringConfig(String key, String defaultValue);
}
