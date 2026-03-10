package com.expressstation.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.expressstation.model.dto.waybill.WaybillAddRequest;
import com.expressstation.model.dto.waybill.WaybillQueryRequest;
import com.expressstation.model.dto.waybill.WaybillTransportRequest;
import com.expressstation.model.entity.Waybill;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;

/**
* @description 针对表【waybill(运单信息)】的数据库操作Service
* @createDate 2026-03-03 10:46:47
*/
public interface WaybillService extends IService<Waybill> {

    /**
     * 客户下单
     * @return 运单号
     */
    String addWaybill(WaybillAddRequest waybillAddRequest, HttpServletRequest request);

    /**
     * 构造查询条件
     */
    QueryWrapper<Waybill> getQueryWrapper(WaybillQueryRequest waybillQueryRequest);

    /**
     * 快递发车运输
     *
     * @param request 发车请求
     * @param httpServletRequest request
     * @return 是否成功
     */
    boolean transportWaybill(WaybillTransportRequest request, HttpServletRequest httpServletRequest);
}