package com.expressstation.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.expressstation.model.dto.inventory.InventoryAddRequest;
import com.expressstation.model.dto.inventory.InventoryOutRequest;
import com.expressstation.model.dto.inventory.InventoryQueryRequest;
import com.expressstation.model.entity.Inventory;
import javax.servlet.http.HttpServletRequest;

public interface InventoryService extends IService<Inventory> {

    /** 包裹入库上架 */
    boolean inbound(InventoryAddRequest addRequest, HttpServletRequest request);

    /** 包裹扫码出库 */
    boolean outbound(InventoryOutRequest outRequest, HttpServletRequest request);

    /** 获取查询条件 */
    QueryWrapper<Inventory> getQueryWrapper(InventoryQueryRequest queryRequest);
}