package com.expressstation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.DeleteRequest;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.entity.DispatchArea;
import com.expressstation.service.DispatchAreaService;
import java.util.List;
import javax.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dispatchArea")
@CrossOrigin
public class DispatchAreaController {

    @Resource
    private DispatchAreaService dispatchAreaService;

    @GetMapping("/list")
    public BaseResponse<List<DispatchArea>> listAreas() {
        return ResultUtils.success(dispatchAreaService.list(new QueryWrapper<DispatchArea>().orderByAsc("areaCode").orderByAsc("areaName")));
    }

    @PostMapping("/add")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Long> addArea(@RequestBody DispatchArea dispatchArea) {
        if (dispatchArea == null || StringUtils.isAnyBlank(dispatchArea.getAreaCode(), dispatchArea.getAreaName())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean exists = dispatchAreaService.count(new QueryWrapper<DispatchArea>().eq("areaCode", dispatchArea.getAreaCode())) > 0;
        if (exists) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "area code exists");
        }
        dispatchAreaService.save(dispatchArea);
        return ResultUtils.success(dispatchArea.getId());
    }

    @PostMapping("/update")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> updateArea(@RequestBody DispatchArea dispatchArea) {
        if (dispatchArea == null || dispatchArea.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(dispatchAreaService.updateById(dispatchArea));
    }

    @PostMapping("/delete")
    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<Boolean> deleteArea(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(dispatchAreaService.removeById(deleteRequest.getId()));
    }
}
