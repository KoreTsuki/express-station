package com.expressstation.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.dto.waybill.WaybillAddRequest;
import com.expressstation.model.dto.waybill.WaybillQueryRequest;
import com.expressstation.model.dto.waybill.WaybillTransportRequest;
import com.expressstation.model.entity.User;
import com.expressstation.model.entity.Waybill;
import com.expressstation.model.enums.UserRoleEnum;
import com.expressstation.model.vo.WaybillVO;
import com.expressstation.service.UserService;
import com.expressstation.service.WaybillService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 运单接口
 */
@RestController
@RequestMapping("/waybill")
@Slf4j
@CrossOrigin
public class WaybillController {

    @Resource
    private WaybillService waybillService;

    @Resource
    private UserService userService;

    /**
     * 客户下单
     */
    @PostMapping("/add")
    public BaseResponse<String> addWaybill(@RequestBody WaybillAddRequest waybillAddRequest, HttpServletRequest request) {
        if (waybillAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String trackingNo = waybillService.addWaybill(waybillAddRequest, request);
        return ResultUtils.success(trackingNo);
    }

    /**
     * 分页获取运单列表（动态权限）
     */
    @PostMapping("/list/page")
    public BaseResponse<Page<WaybillVO>> listWaybillByPage(@RequestBody WaybillQueryRequest waybillQueryRequest, HttpServletRequest request) {
        if (waybillQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        
        // 权限隔离逻辑：如果是普通客户，只能看到自己寄出（或收件电话是自己）的运单
        if (!userService.isAdmin(loginUser) && !UserRoleEnum.COURIER.getValue().equals(loginUser.getRoleType())) {
            waybillQueryRequest.setSenderId(loginUser.getId());
        }

        long current = waybillQueryRequest.getCurrent();
        long size = waybillQueryRequest.getPageSize();
        Page<Waybill> waybillPage = waybillService.page(new Page<>(current, size), waybillService.getQueryWrapper(waybillQueryRequest));
        
        // 转换为 VO 展示
        Page<WaybillVO> waybillVOPage = new Page<>(current, size, waybillPage.getTotal());
        List<WaybillVO> voList = waybillPage.getRecords().stream()
                .map(WaybillVO::objToVo)
                .collect(Collectors.toList());
        waybillVOPage.setRecords(voList);
        
        return ResultUtils.success(waybillVOPage);
    }
    /**
     * 快递发车 (状态：已揽收 -> 运输中)
     */
    @PostMapping("/transport")
    @AuthCheck(mustRole = "ADMIN") // 假设只有管理员/站长可以点击发车，如果是快递员也可以，改为 "COURIER"
    public BaseResponse<Boolean> transportWaybill(@RequestBody WaybillTransportRequest request, HttpServletRequest httpServletRequest) {
        if (request == null || StringUtils.isBlank(request.getTrackingNo())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "运单号不能为空");
        }
        boolean result = waybillService.transportWaybill(request, httpServletRequest);
        return ResultUtils.success(result);
    }
}