package com.expressstation.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.expressstation.model.dto.logistics.LogisticsRecordQueryRequest;
import com.expressstation.model.entity.LogisticsRecord;
import com.baomidou.mybatisplus.extension.service.IService;

public interface LogisticsRecordService extends IService<LogisticsRecord> {

    /**
     * 获取查询条件
     */
    QueryWrapper<LogisticsRecord> getQueryWrapper(LogisticsRecordQueryRequest queryRequest);
}