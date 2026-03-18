package com.expressstation.model.vo;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
public class DashboardVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long todayWaybills;
    private Long monthReceived;
    private Long inInventory;
    private Long todayDelivered;
    private Long exceptionCount;
    private Long status0;
    private Long status1;
    private Long status2;
    private Long status3;
    private Long status4;
    private List<Map<String, Object>> courierRankList;
}
