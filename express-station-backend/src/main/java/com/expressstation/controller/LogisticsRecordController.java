package com.expressstation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.dto.logistics.LogisticsRecordAddRequest;
import com.expressstation.model.dto.logistics.LogisticsRecordQueryRequest;
import com.expressstation.model.entity.LogisticsRecord;
import com.expressstation.model.entity.User;
import com.expressstation.model.entity.Waybill;
import com.expressstation.service.LogisticsRecordService;
import com.expressstation.service.UserService;
import com.expressstation.service.WaybillService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 物流轨迹接口
 */
@RestController
@RequestMapping("/logistics")
@Slf4j
@CrossOrigin
public class LogisticsRecordController {

    @Resource
    private LogisticsRecordService logisticsRecordService;

    @Resource
    private WaybillService waybillService;

    @Resource
    private UserService userService;

    /**
     * 客户/公开查询：获取指定运单号的完整物流轨迹 (时间轴)
     * 注意：查快递通常不需要登录（或者只需要简单的手机号后四位校验，这里做简化的全公开查询）
     * * @param trackingNo 运单号
     */
    @GetMapping("/track")
    public BaseResponse<List<LogisticsRecord>> getLogisticsTimeline(@RequestParam String trackingNo) {
        if (StringUtils.isBlank(trackingNo)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请输入运单号");
        }
        
        // 查询轨迹并按时间倒序（最新的在上面）
        QueryWrapper<LogisticsRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("trackingNo", trackingNo);
        queryWrapper.orderByDesc("createTime");
        
        List<LogisticsRecord> recordList = logisticsRecordService.list(queryWrapper);
        return ResultUtils.success(recordList);
    }

    /**
     * 管理员/快递员手动录入物流节点 (如：到达集散中心、发往下一站)
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = "COURIER") // 快递员及以上权限(ADMIN)可操作
    public BaseResponse<Long> addLogisticsRecord(@RequestBody LogisticsRecordAddRequest addRequest, HttpServletRequest request) {
        if (addRequest == null || StringUtils.isBlank(addRequest.getTrackingNo())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        
        // 校验运单是否存在
        QueryWrapper<Waybill> waybillQw = new QueryWrapper<>();
        waybillQw.eq("trackingNo", addRequest.getTrackingNo());
        Waybill waybill = waybillService.getOne(waybillQw);
        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "运单号不存在");
        }

        User loginUser = userService.getLoginUser(request);

        // 插入轨迹记录
        LogisticsRecord record = new LogisticsRecord();
        BeanUtils.copyProperties(addRequest, record);
        record.setOperatorId(loginUser.getId());
        
        boolean result = logisticsRecordService.save(record);
        if (!result) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "录入轨迹失败");
        }

        // 同步更新运单的主状态 (可选逻辑，如果录入的节点能代表当前最新状态的话)
        if (addRequest.getNodeStatus() != null && !addRequest.getNodeStatus().equals(waybill.getStatus())) {
            waybill.setStatus(addRequest.getNodeStatus());
            waybillService.updateById(waybill);
        }

        return ResultUtils.success(record.getId());
    }

    /**
     * 分页查询轨迹记录 (供后台管理系统使用)
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Page<LogisticsRecord>> listLogisticsRecordByPage(@RequestBody LogisticsRecordQueryRequest queryRequest) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long current = queryRequest.getCurrent();
        long size = queryRequest.getPageSize();
        
        Page<LogisticsRecord> recordPage = logisticsRecordService.page(
                new Page<>(current, size), 
                logisticsRecordService.getQueryWrapper(queryRequest)
        );
        return ResultUtils.success(recordPage);
    }
}