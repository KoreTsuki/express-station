package com.expressstation.model.vo;

import lombok.Data;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class DashboardVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 今日新增运单 */
    private Long todayWaybills;

    /** 当前在库快件 */
    private Long inInventory;

    /** 今日派送成功 (今日签收) */
    private Long todayDelivered;

    /** 异常件报警 */
    private Long exceptionCount;

    // --- 各状态运单分布 ---
    private Long status0; // 待取件
    private Long status1; // 已揽收
    private Long status2; // 运输中
    private Long status3; // 已到站
    private Long status4; // 派送中

    /** 快递员今日业绩排行 */
    private List<Map<String, Object>> courierRankList;
}