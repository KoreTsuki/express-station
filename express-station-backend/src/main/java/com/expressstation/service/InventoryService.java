package com.expressstation.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.expressstation.model.dto.inventory.InventoryAddRequest;
import com.expressstation.model.dto.inventory.InventoryOutRequest;
import com.expressstation.model.dto.inventory.InventoryQueryRequest;
import com.expressstation.model.entity.Inventory;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

public interface InventoryService extends IService<Inventory> {
    boolean inbound(InventoryAddRequest addRequest, HttpServletRequest request);
    boolean outbound(InventoryOutRequest outRequest, HttpServletRequest request);
    QueryWrapper<Inventory> getQueryWrapper(InventoryQueryRequest queryRequest);
    List<Inventory> listOverdueInventory();
    int remindOverdueInventory(HttpServletRequest request);
}
