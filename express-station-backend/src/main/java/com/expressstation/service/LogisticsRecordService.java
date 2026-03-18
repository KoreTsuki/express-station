package com.expressstation.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.expressstation.model.dto.logistics.LogisticsRecordQueryRequest;
import com.expressstation.model.entity.LogisticsRecord;

public interface LogisticsRecordService extends IService<LogisticsRecord> {
    QueryWrapper<LogisticsRecord> getQueryWrapper(LogisticsRecordQueryRequest queryRequest);
    boolean saveWithPush(LogisticsRecord record, String pushContent);
}
