package com.expressstation.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.ErrorCode;
import com.expressstation.common.ResultUtils;
import com.expressstation.exception.BusinessException;
import com.expressstation.model.dto.inventory.InventoryAddRequest;
import com.expressstation.model.dto.inventory.InventoryOutRequest;
import com.expressstation.model.dto.inventory.InventoryQueryRequest;
import com.expressstation.model.entity.Inventory;
import com.expressstation.service.InventoryService;
import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
@CrossOrigin
public class InventoryController {

    @Resource
    private InventoryService inventoryService;

    @PostMapping("/inbound")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Boolean> inbound(@RequestBody InventoryAddRequest addRequest, HttpServletRequest request) {
        if (addRequest == null || StringUtils.isAnyBlank(addRequest.getTrackingNo(), addRequest.getShelfCode())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(inventoryService.inbound(addRequest, request));
    }

    @PostMapping("/outbound")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Boolean> outbound(@RequestBody InventoryOutRequest outRequest, HttpServletRequest request) {
        if (outRequest == null || StringUtils.isBlank(outRequest.getTrackingNo())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(inventoryService.outbound(outRequest, request));
    }

    @PostMapping("/list/page")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Page<Inventory>> listInventoryByPage(@RequestBody InventoryQueryRequest queryRequest) {
        return ResultUtils.success(inventoryService.page(new Page<>(queryRequest.getCurrent(), queryRequest.getPageSize()), inventoryService.getQueryWrapper(queryRequest)));
    }

    @GetMapping("/overdue/list")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Page<Inventory>> listOverdueInventory(@RequestParam long current, @RequestParam long size) {
        List<Inventory> overdueList = inventoryService.listOverdueInventory();
        Page<Inventory> page = new Page<>(current, size, overdueList.size());
        int fromIndex = (int) Math.min((current - 1) * size, overdueList.size());
        int toIndex = (int) Math.min(fromIndex + size, overdueList.size());
        page.setRecords(overdueList.subList(fromIndex, toIndex));
        return ResultUtils.success(page);
    }

    @PostMapping("/overdue/remind")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Integer> remindOverdueInventory(HttpServletRequest request) {
        return ResultUtils.success(inventoryService.remindOverdueInventory(request));
    }
}
