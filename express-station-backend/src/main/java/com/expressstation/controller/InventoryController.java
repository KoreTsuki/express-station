package com.expressstation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import com.expressstation.model.entity.SysConfig;
import com.expressstation.service.InventoryService;
import com.expressstation.service.SysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 网点库存管理接口
 */
@RestController
@RequestMapping("/inventory")
@Slf4j
@CrossOrigin
public class InventoryController {

    @Resource
    private InventoryService inventoryService;

    @Resource
    private SysConfigService sysConfigService;

    /**
     * 包裹扫码入库上架
     */
    @PostMapping("/inbound")
    @AuthCheck(mustRole = "COURIER") // 快递员和管理员可操作
    public BaseResponse<Boolean> inbound(@RequestBody InventoryAddRequest addRequest, HttpServletRequest request) {
        if (addRequest == null || StringUtils.isAnyBlank(addRequest.getTrackingNo(), addRequest.getShelfCode())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = inventoryService.inbound(addRequest, request);
        return ResultUtils.success(result);
    }

    /**
     * 包裹扫码出库
     */
    @PostMapping("/outbound")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Boolean> outbound(@RequestBody InventoryOutRequest outRequest, HttpServletRequest request) {
        if (outRequest == null || StringUtils.isBlank(outRequest.getTrackingNo())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = inventoryService.outbound(outRequest, request);
        return ResultUtils.success(result);
    }

    /**
     * 分页查询库存列表
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Page<Inventory>> listInventoryByPage(@RequestBody InventoryQueryRequest queryRequest) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long current = queryRequest.getCurrent();
        long size = queryRequest.getPageSize();
        
        Page<Inventory> inventoryPage = inventoryService.page(
                new Page<>(current, size), 
                inventoryService.getQueryWrapper(queryRequest)
        );
        return ResultUtils.success(inventoryPage);
    }

    /**
     * 查询超期滞留件 (在库超过3天)
     * 站长查房必备功能
     */
    @GetMapping("/overdue/list")
    @AuthCheck(mustRole = "COURIER")
    public BaseResponse<Page<Inventory>> listOverdueInventory(long current, long size) {
        QueryWrapper<Inventory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1); // 必须是在库状态

        // 计算3天前的时间点
        int overdueDays = 3;
        // 1. 获取系统配置
        QueryWrapper<SysConfig> overdueQw = new QueryWrapper<>();
        overdueQw.eq("configKey", "INVENTORY_OVERDUE_DAYS");
        SysConfig sysConfig = sysConfigService.getOne(overdueQw);
        if (sysConfig != null && StringUtils.isNotBlank(sysConfig.getConfigValue())) {
            overdueDays = Integer.parseInt(sysConfig.getConfigValue());
        }

        // 2. 动态计算时间点
        long overdueMillis = System.currentTimeMillis() - (overdueDays * 24L * 60 * 60 * 1000);
        Date overdueDate = new Date(overdueMillis);

        // 3. 传入 MyBatis-Plus 查询
        queryWrapper.lt("inboundTime", overdueDate);
        queryWrapper.orderByAsc("inboundTime"); // 滞留最久的排在最前面

        Page<Inventory> overduePage = inventoryService.page(new Page<>(current, size), queryWrapper);
        return ResultUtils.success(overduePage);
    }
}