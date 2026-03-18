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
import com.expressstation.model.entity.DispatchArea;
import com.expressstation.model.entity.LogisticsRecord;
import com.expressstation.model.entity.User;
import com.expressstation.model.entity.Waybill;
import com.expressstation.service.DispatchAreaService;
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
    @Resource
    private DispatchAreaService dispatchAreaService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addWaybill(WaybillAddRequest waybillAddRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (StringUtils.isAnyBlank(waybillAddRequest.getReceiverName(), waybillAddRequest.getReceiverPhone(), waybillAddRequest.getReceiverAddress())) {
            // 汉化异常提示
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "收件人信息不完整，请补充姓名、电话或地址");
        }
        if (waybillAddRequest.getReceiverAreaId() == null) {
            // 汉化异常提示
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择派送区域");
        }
        DispatchArea dispatchArea = dispatchAreaService.getById(waybillAddRequest.getReceiverAreaId());
        if (dispatchArea == null) {
            // 汉化异常提示
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "选择的派送区域不存在");
        }
        Waybill waybill = new Waybill();
        BeanUtils.copyProperties(waybillAddRequest, waybill);
        waybill.setReceiverAreaName(dispatchArea.getAreaName());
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
            // 汉化异常提示
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "保存运单失败，请稍后重试");
        }
        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(trackingNo);
        record.setNodeStatus(0);
        record.setOperatorId(loginUser.getId());
        // 汉化描述
        record.setDescription("运单已创建，等待快递员取件");
        // 汉化推送备注
        logisticsRecordService.saveWithPush(record, "运单创建通知已推送");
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
            // 汉化异常提示
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "未找到对应的运单信息");
        }
        if (waybill.getStatus() != 1) {
            // 汉化异常提示
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "仅已揽件的运单支持运输操作");
        }
        waybill.setStatus(2);
        if (!this.updateById(waybill)) {
            // 汉化异常提示
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "更新运单状态失败");
        }
        User loginUser = userService.getLoginUser(httpServletRequest);
        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(request.getTrackingNo());
        record.setNodeStatus(2);
        record.setOperatorId(loginUser.getId());
        // 汉化描述
        record.setDescription(StringUtils.defaultIfBlank(request.getRemark(), "包裹正在发往下一站"));
        // 汉化推送备注
        return logisticsRecordService.saveWithPush(record, "运输节点已推送");
    }
}