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
import com.expressstation.model.dto.logistics.LogisticsRecordUpdateRequest;
import com.expressstation.model.entity.LogisticsRecord;
import com.expressstation.model.entity.User;
import com.expressstation.model.entity.Waybill;
import com.expressstation.service.LogisticsRecordService;
import com.expressstation.service.UserService;
import com.expressstation.service.WaybillService;
import java.util.Date;
import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/logistics")
@CrossOrigin
public class LogisticsRecordController {

    @Resource
    private LogisticsRecordService logisticsRecordService;
    @Resource
    private WaybillService waybillService;
    @Resource
    private UserService userService;

    @GetMapping("/track")
    public BaseResponse<List<LogisticsRecord>> getLogisticsTimeline(@RequestParam String trackingNo) {
        if (StringUtils.isBlank(trackingNo)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(logisticsRecordService.list(new QueryWrapper<LogisticsRecord>().eq("trackingNo", trackingNo).orderByDesc("createTime")));
    }

    @PostMapping("/add")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Long> addLogisticsRecord(@RequestBody LogisticsRecordAddRequest addRequest, HttpServletRequest request) {
        if (addRequest == null || StringUtils.isBlank(addRequest.getTrackingNo())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Waybill waybill = waybillService.getOne(new QueryWrapper<Waybill>().eq("trackingNo", addRequest.getTrackingNo()));
        if (waybill == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "waybill not found");
        }
        User loginUser = userService.getLoginUser(request);
        LogisticsRecord record = new LogisticsRecord();
        BeanUtils.copyProperties(addRequest, record);
        record.setOperatorId(loginUser.getId());
        logisticsRecordService.saveWithPush(record, addRequest.getPushContent());
        if (addRequest.getNodeStatus() != null) {
            waybill.setStatus(addRequest.getNodeStatus());
            waybillService.updateById(waybill);
        }
        return ResultUtils.success(record.getId());
    }

    @PostMapping("/update")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> updateLogisticsRecord(@RequestBody LogisticsRecordUpdateRequest updateRequest, HttpServletRequest request) {
        if (updateRequest == null || updateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        LogisticsRecord record = logisticsRecordService.getById(updateRequest.getId());
        if (record == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "record not found");
        }
        User loginUser = userService.getLoginUser(request);
        record.setDescription(StringUtils.defaultIfBlank(updateRequest.getDescription(), record.getDescription()));
        if (updateRequest.getNodeStatus() != null) {
            record.setNodeStatus(updateRequest.getNodeStatus());
            Waybill waybill = waybillService.getOne(new QueryWrapper<Waybill>().eq("trackingNo", record.getTrackingNo()));
            if (waybill != null) {
                waybill.setStatus(updateRequest.getNodeStatus());
                waybillService.updateById(waybill);
            }
        }
        record.setEditedFlag(1);
        record.setEditedBy(loginUser.getId());
        record.setEditRemark(updateRequest.getEditRemark());
        record.setPushContent(StringUtils.defaultIfBlank(updateRequest.getPushContent(), record.getDescription()));
        record.setPushStatus(1);
        record.setPushTime(new Date());
        return ResultUtils.success(logisticsRecordService.updateById(record));
    }

    @PostMapping("/list/page")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Page<LogisticsRecord>> listLogisticsRecordByPage(@RequestBody LogisticsRecordQueryRequest queryRequest) {
        return ResultUtils.success(logisticsRecordService.page(new Page<>(queryRequest.getCurrent(), queryRequest.getPageSize()), logisticsRecordService.getQueryWrapper(queryRequest)));
    }
}
