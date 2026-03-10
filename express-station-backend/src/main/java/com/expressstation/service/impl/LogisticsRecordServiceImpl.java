package com.expressstation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.model.dto.logistics.LogisticsRecordQueryRequest;
import com.expressstation.model.entity.LogisticsRecord;
import com.expressstation.service.LogisticsRecordService;
import com.expressstation.mapper.LogisticsRecordMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class LogisticsRecordServiceImpl extends ServiceImpl<LogisticsRecordMapper, LogisticsRecord>
        implements LogisticsRecordService {

    @Override
    public QueryWrapper<LogisticsRecord> getQueryWrapper(LogisticsRecordQueryRequest queryRequest) {
        QueryWrapper<LogisticsRecord> queryWrapper = new QueryWrapper<>();
        if (queryRequest == null) {
            return queryWrapper;
        }

        String trackingNo = queryRequest.getTrackingNo();
        Integer nodeStatus = queryRequest.getNodeStatus();
        Long operatorId = queryRequest.getOperatorId();

        // 核心过滤条件
        queryWrapper.eq(StringUtils.isNotBlank(trackingNo), "trackingNo", trackingNo);
        queryWrapper.eq(nodeStatus != null, "nodeStatus", nodeStatus);
        queryWrapper.eq(operatorId != null, "operatorId", operatorId);

        // 物流轨迹默认按时间倒序排列（最新的状态在最上面）
        queryWrapper.orderByDesc("createTime");

        return queryWrapper;
    }
}