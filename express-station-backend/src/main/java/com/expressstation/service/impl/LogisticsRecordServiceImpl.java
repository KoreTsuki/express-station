package com.expressstation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.mapper.LogisticsRecordMapper;
import com.expressstation.model.dto.logistics.LogisticsRecordQueryRequest;
import com.expressstation.model.entity.LogisticsRecord;
import com.expressstation.service.LogisticsRecordService;
import java.util.Date;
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
        queryWrapper.eq(StringUtils.isNotBlank(queryRequest.getTrackingNo()), "trackingNo", queryRequest.getTrackingNo());
        queryWrapper.eq(queryRequest.getNodeStatus() != null, "nodeStatus", queryRequest.getNodeStatus());
        queryWrapper.eq(queryRequest.getOperatorId() != null, "operatorId", queryRequest.getOperatorId());
        queryWrapper.eq(queryRequest.getPushStatus() != null, "pushStatus", queryRequest.getPushStatus());
        queryWrapper.orderByDesc("createTime");
        return queryWrapper;
    }

    @Override
    public boolean saveWithPush(LogisticsRecord record, String pushContent) {
        record.setPushStatus(1);
        record.setPushContent(StringUtils.isNotBlank(pushContent) ? pushContent : record.getDescription());
        record.setPushTime(new Date());
        return this.save(record);
    }
}
