package com.expressstation.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.common.ErrorCode;
import com.expressstation.exception.BusinessException;
import com.expressstation.mapper.WaybillMapper;
import com.expressstation.model.dto.waybill.WaybillAddRequest;
import com.expressstation.model.dto.waybill.WaybillQueryRequest;
import com.expressstation.model.dto.waybill.WaybillTransportRequest;
import com.expressstation.model.entity.LogisticsRecord;
import com.expressstation.model.entity.User;
import com.expressstation.model.entity.Waybill;
import com.expressstation.service.LogisticsRecordService;
import com.expressstation.service.SysConfigService;
import com.expressstation.service.UserService;
import com.expressstation.service.WaybillService;
import com.expressstation.utils.SqlUtils;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class WaybillServiceImpl extends ServiceImpl<WaybillMapper, Waybill> implements WaybillService {

    @Resource
    private UserService userService;
    @Resource
    private SysConfigService sysConfigService;
    @Resource
    private LogisticsRecordService logisticsRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addWaybill(WaybillAddRequest waybillAddRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (StringUtils.isAnyBlank(waybillAddRequest.getReceiverName(), waybillAddRequest.getReceiverPhone(), waybillAddRequest.getReceiverAddress())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "receiver info incomplete");
        }
        Waybill waybill = new Waybill();
        BeanUtils.copyProperties(waybillAddRequest, waybill);
        waybill.setSenderId(loginUser.getId());
        if (StringUtils.isBlank(waybill.getSenderName())) {
            waybill.setSenderName(StringUtils.defaultIfBlank(loginUser.getRealName(), loginUser.getUserAccount()));
        }
        if (StringUtils.isBlank(waybill.getSenderPhone())) {
            waybill.setSenderPhone(loginUser.getPhone());
        }
        String trackingNo = "EXP" + new SimpleDateFormat("yyMMddHHmmss").format(new Date()) + RandomUtil.randomNumbers(4);
        waybill.setTrackingNo(trackingNo);
        BigDecimal weight = waybill.getWeight() == null ? BigDecimal.ONE : waybill.getWeight();
        BigDecimal freightFee = new BigDecimal(sysConfigService.getStringConfig("BASE_FREIGHT_FEE", "10.00"));
        if (weight.compareTo(BigDecimal.ONE) > 0) {
            BigDecimal extraWeight = weight.subtract(BigDecimal.ONE).setScale(0, BigDecimal.ROUND_UP);
            BigDecimal extraFeePrice = new BigDecimal(sysConfigService.getStringConfig("EXTRA_FREIGHT_FEE", "5.00"));
            freightFee = freightFee.add(extraWeight.multiply(extraFeePrice));
        }
        waybill.setFreightFee(freightFee);
        waybill.setStatus(0);
        if (!this.save(waybill)) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "save waybill failed");
        }
        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(trackingNo);
        record.setNodeStatus(0);
        record.setOperatorId(loginUser.getId());
        record.setDescription("waybill created, waiting for courier pickup");
        logisticsRecordService.saveWithPush(record, "new waybill node pushed");
        return trackingNo;
    }

    @Override
    public QueryWrapper<Waybill> getQueryWrapper(WaybillQueryRequest queryRequest) {
        QueryWrapper<Waybill> queryWrapper = new QueryWrapper<>();
        if (queryRequest == null) {
            return queryWrapper;
        }
        queryWrapper.eq(queryRequest.getId() != null, "id", queryRequest.getId());
        queryWrapper.eq(StringUtils.isNotBlank(queryRequest.getTrackingNo()), "trackingNo", queryRequest.getTrackingNo());
        queryWrapper.eq(queryRequest.getSenderId() != null, "senderId", queryRequest.getSenderId());
        queryWrapper.eq(queryRequest.getStatus() != null, "status", queryRequest.getStatus());
        queryWrapper.like(StringUtils.isNotBlank(queryRequest.getSenderPhone()), "senderPhone", queryRequest.getSenderPhone());
        queryWrapper.like(StringUtils.isNotBlank(queryRequest.getReceiverPhone()), "receiverPhone", queryRequest.getReceiverPhone());
        String sortField = queryRequest.getSortField();
        String sortOrder = queryRequest.getSortOrder();
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), "ascend".equals(sortOrder), sortField);
        queryWrapper.orderByDesc("createTime");
        return queryWrapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean transportWaybill(WaybillTransportRequest request, HttpServletRequest httpServletRequest) {
        Waybill waybill = this.getOne(new LambdaQueryWrapper<Waybill>().eq(Waybill::getTrackingNo, request.getTrackingNo()));
        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "waybill not found");
        }
        if (waybill.getStatus() != 1) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "only picked waybill can transport");
        }
        waybill.setStatus(2);
        if (!this.updateById(waybill)) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "update waybill failed");
        }
        User loginUser = userService.getLoginUser(httpServletRequest);
        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(request.getTrackingNo());
        record.setNodeStatus(2);
        record.setOperatorId(loginUser.getId());
        record.setDescription(StringUtils.defaultIfBlank(request.getRemark(), "package is on the way to next station"));
        return logisticsRecordService.saveWithPush(record, "transport node pushed");
    }
}
