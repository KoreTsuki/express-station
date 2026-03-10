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
import com.expressstation.model.entity.SysConfig;
import com.expressstation.model.entity.User;
import com.expressstation.model.entity.Waybill;
import com.expressstation.service.LogisticsRecordService;
import com.expressstation.service.SysConfigService;
import com.expressstation.service.UserService;
import com.expressstation.service.WaybillService;
import com.expressstation.utils.SqlUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
@Slf4j
public class WaybillServiceImpl extends ServiceImpl<WaybillMapper, Waybill> implements WaybillService {

    @Resource
    private UserService userService;

    // 注入系统参数配置服务
    @Resource
    private SysConfigService sysConfigService;
    @Resource
    private LogisticsRecordService logisticsRecordService;
    @Override
    public String addWaybill(WaybillAddRequest waybillAddRequest, HttpServletRequest request) {
        // 1. 获取当前登录用户（寄件人）
        User loginUser = userService.getLoginUser(request);

        // 2. 参数校验
        if (StringUtils.isAnyBlank(waybillAddRequest.getReceiverName(), waybillAddRequest.getReceiverPhone(), waybillAddRequest.getReceiverAddress())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "收件人信息不完整");
        }

        Waybill waybill = new Waybill();
        BeanUtils.copyProperties(waybillAddRequest, waybill);
        waybill.setSenderId(loginUser.getId());
        // 如果客户没填寄件人信息，默认用当前用户的注册信息
        if (StringUtils.isBlank(waybill.getSenderName())) {
            waybill.setSenderName(loginUser.getRealName() != null ? loginUser.getRealName() : loginUser.getUserAccount());
        }
        if (StringUtils.isBlank(waybill.getSenderPhone())) {
            waybill.setSenderPhone(loginUser.getPhone());
        }

        // 3. 生成唯一运单号 (规则: EXP + yyMMddHHmmss + 4位随机数)
        String timeStr = new SimpleDateFormat("yyMMddHHmmss").format(new Date());
        String trackingNo = "EXP" + timeStr + RandomUtil.randomNumbers(4);
        waybill.setTrackingNo(trackingNo);

        // 4. 计算运费 (动态读取数据库配置)
        BigDecimal weight = waybill.getWeight() != null ? waybill.getWeight() : BigDecimal.ONE;

        // --- 动态获取首重运费 ---
        BigDecimal freightFee = new BigDecimal("10.00"); // 默认兜底 10元
        QueryWrapper<SysConfig> baseFeeQw = new QueryWrapper<>();
        baseFeeQw.eq("configKey", "BASE_FREIGHT_FEE");
        SysConfig baseFeeConfig = sysConfigService.getOne(baseFeeQw);
        if (baseFeeConfig != null && StringUtils.isNotBlank(baseFeeConfig.getConfigValue())) {
            try {
                freightFee = new BigDecimal(baseFeeConfig.getConfigValue());
            } catch (Exception e) {
                log.error("读取首重基础运费参数异常，使用默认值", e);
            }
        }

        // --- 动态获取续重计算 ---
        if (weight.compareTo(BigDecimal.ONE) > 0) {
            // 向上取整计算续重费用，如 1.2kg 算作 2kg (代表有 1kg 的续重)
            BigDecimal extraWeight = weight.subtract(BigDecimal.ONE).setScale(0, BigDecimal.ROUND_UP);

            BigDecimal extraFeePrice = new BigDecimal("5.00"); // 默认续重兜底 5元/kg
            QueryWrapper<SysConfig> extraFeeQw = new QueryWrapper<>();
            extraFeeQw.eq("configKey", "EXTRA_FREIGHT_FEE");
            SysConfig extraFeeConfig = sysConfigService.getOne(extraFeeQw);
            if (extraFeeConfig != null && StringUtils.isNotBlank(extraFeeConfig.getConfigValue())) {
                try {
                    extraFeePrice = new BigDecimal(extraFeeConfig.getConfigValue());
                } catch (Exception e) {
                    log.error("读取续重附加费参数异常，使用默认值", e);
                }
            }
            // 累加计算总运费: 首重费用 + (续重公斤数 * 续重单价)
            freightFee = freightFee.add(extraWeight.multiply(extraFeePrice));
        }

        waybill.setFreightFee(freightFee);

        // 5. 设置初始状态：0-待取件
        waybill.setStatus(0);

        // 6. 保存入库
        boolean result = this.save(waybill);
        if (!result) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "下单失败，数据库错误");
        }

        return trackingNo;
    }

    @Override
    public QueryWrapper<Waybill> getQueryWrapper(WaybillQueryRequest queryRequest) {
        QueryWrapper<Waybill> queryWrapper = new QueryWrapper<>();
        if (queryRequest == null) {
            return queryWrapper;
        }
        Long id = queryRequest.getId();
        String trackingNo = queryRequest.getTrackingNo();
        Long senderId = queryRequest.getSenderId();
        String senderPhone = queryRequest.getSenderPhone();
        String receiverPhone = queryRequest.getReceiverPhone();
        Integer status = queryRequest.getStatus();
        String sortField = queryRequest.getSortField();
        String sortOrder = queryRequest.getSortOrder();

        queryWrapper.eq(id != null, "id", id);
        queryWrapper.eq(StringUtils.isNotBlank(trackingNo), "trackingNo", trackingNo);
        queryWrapper.eq(senderId != null, "senderId", senderId);
        queryWrapper.eq(status != null, "status", status);
        queryWrapper.like(StringUtils.isNotBlank(senderPhone), "senderPhone", senderPhone);
        queryWrapper.like(StringUtils.isNotBlank(receiverPhone), "receiverPhone", receiverPhone);

        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals("ascend"), sortField);
        return queryWrapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 保证运单更新和轨迹插入同时成功或失败
    public boolean transportWaybill(WaybillTransportRequest request, HttpServletRequest httpServletRequest) {
        String trackingNo = request.getTrackingNo();

        // 1. 查询运单是否存在
        Waybill waybill = this.getOne(new LambdaQueryWrapper<Waybill>().eq(Waybill::getTrackingNo, trackingNo));
        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "运单不存在");
        }

        // 2. 🚨 核心状态机校验：只有【1-已揽收】的快递才能发车！
        if (waybill.getStatus() != 1) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                    "状态流转异常：仅【已揽收】状态的运单可发车运输！当前状态为：" + waybill.getStatus());
        }

        // 3. 更新运单状态为 2 (运输中)
        Waybill updateWaybill = new Waybill();
        updateWaybill.setId(waybill.getId());
        updateWaybill.setStatus(2); // 状态更新为 2
        boolean updated = this.updateById(updateWaybill);

        if (!updated) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "运单状态更新失败");
        }

        // 4. 生成物流轨迹记录
        User loginUser = userService.getLoginUser(httpServletRequest);
        LogisticsRecord record = new LogisticsRecord();
        record.setTrackingNo(trackingNo);
        record.setNodeStatus(2); // 记录轨迹节点为运输中

        // 拼接轨迹描述
        String defaultRemark = "快件已发车，正在发往下一站";
        String description = StringUtils.isNotBlank(request.getRemark()) ? request.getRemark() : defaultRemark;
        description += " (操作人: " + (StringUtils.isNotBlank(loginUser.getRealName()) ? loginUser.getRealName() : loginUser.getUserAccount()) + ")";
        record.setDescription(description);

        boolean recordSaved = logisticsRecordService.save(record);
        if (!recordSaved) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "物流轨迹生成失败");
        }

        return true;
    }
}