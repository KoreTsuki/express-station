package com.expressstation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.expressstation.annotation.AuthCheck;
import com.expressstation.common.BaseResponse;
import com.expressstation.common.ResultUtils;
import com.expressstation.model.entity.Inventory;
import com.expressstation.model.entity.Task;
import com.expressstation.model.entity.User;
import com.expressstation.model.entity.Waybill;
import com.expressstation.model.vo.DashboardVO;
import com.expressstation.service.InventoryService;
import com.expressstation.service.TaskService;
import com.expressstation.service.UserService;
import com.expressstation.service.WaybillService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

@RestController
@RequestMapping("/statistic")
@Slf4j
@CrossOrigin
public class StatisticController {

    @Resource
    private WaybillService waybillService;

    @Resource
    private InventoryService inventoryService;

    @Resource
    private TaskService taskService;

    @Resource
    private UserService userService;

    /**
     * 获取首页仪表盘核心数据 (适配前端漏斗视图)
     */
    @GetMapping("/dashboard")
//    @AuthCheck(mustRole = "ADMIN")
    public BaseResponse<DashboardVO> getDashboardData() {
        DashboardVO dashboardVO = new DashboardVO();

        LocalDateTime startOfDay = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.now().with(LocalTime.MAX);
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        Date startDate = Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
        Date monthStartDate = Date.from(startOfMonth.atZone(ZoneId.systemDefault()).toInstant());

        // 1~4 核心指标 (同原来一样)
        QueryWrapper<Waybill> todayWaybillQw = new QueryWrapper<>();
        todayWaybillQw.between("createTime", startDate, endDate);
        dashboardVO.setTodayWaybills(waybillService.count(todayWaybillQw));

        QueryWrapper<Waybill> monthReceivedQw = new QueryWrapper<>();
        monthReceivedQw.between("createTime", monthStartDate, endDate);
        dashboardVO.setMonthReceived(waybillService.count(monthReceivedQw));

        QueryWrapper<Inventory> inventoryQw = new QueryWrapper<>();
        inventoryQw.eq("status", 1);
        dashboardVO.setInInventory(inventoryService.count(inventoryQw));

        QueryWrapper<Waybill> deliveredQw = new QueryWrapper<>();
        deliveredQw.eq("status", 5).between("updateTime", startDate, endDate);
        dashboardVO.setTodayDelivered(waybillService.count(deliveredQw));

        QueryWrapper<Waybill> exceptionQw = new QueryWrapper<>();
        exceptionQw.eq("status", 6);
        dashboardVO.setExceptionCount(waybillService.count(exceptionQw));

        // 5. 运单状态分布统计
        QueryWrapper<Waybill> statusQw = new QueryWrapper<>();
        statusQw.select("status", "count(*) as count").groupBy("status");
        List<Map<String, Object>> statusCounts = waybillService.listMaps(statusQw);

        dashboardVO.setStatus0(0L); dashboardVO.setStatus1(0L); dashboardVO.setStatus2(0L);
        dashboardVO.setStatus3(0L); dashboardVO.setStatus4(0L);

        for (Map<String, Object> map : statusCounts) {
            Integer status = (Integer) map.get("status");
            Long count = ((Number) map.get("count")).longValue();
            if (status == null) continue;
            switch (status) {
                case 0: dashboardVO.setStatus0(count); break;
                case 1: dashboardVO.setStatus1(count); break;
                case 2: dashboardVO.setStatus2(count); break;
                case 3: dashboardVO.setStatus3(count); break;
                case 4: dashboardVO.setStatus4(count); break;
            }
        }

        // 6. 快递员今日业绩排行 (Top 5)
        QueryWrapper<Task> taskQw = new QueryWrapper<>();
        taskQw.select("courierId", "count(*) as count")
                .eq("status", 1) // 1-成功完成
                .between("updateTime", startDate, endDate) // 仅限今日完成的
                .groupBy("courierId")
                .orderByDesc("count")
                .last("limit 5"); // 取前5名

        List<Map<String, Object>> courierTasks = taskService.listMaps(taskQw);
        List<Map<String, Object>> courierRankList = new ArrayList<>();

        for (Map<String, Object> map : courierTasks) {
            Long courierId = ((Number) map.get("courierId")).longValue();
            Long count = ((Number) map.get("count")).longValue();

            // 查出快递员名字
            User courier = userService.getById(courierId);
            String courierName = (courier != null && StringUtils.isNotBlank(courier.getRealName())) ? courier.getRealName() : "快递员 " + courierId;

            Map<String, Object> rankMap = new HashMap<>();
            rankMap.put("name", courierName);
            rankMap.put("value", count); // ECharts 喜欢用 name 和 value
            courierRankList.add(rankMap);
        }
        dashboardVO.setCourierRankList(courierRankList);

        return ResultUtils.success(dashboardVO);
    }
}
