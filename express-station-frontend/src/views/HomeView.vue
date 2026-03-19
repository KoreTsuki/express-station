<template>
  <div id="homeView">
    <!-- 欢迎头部：所有角色可见 -->
    <div class="welcome-header">
      <h2 style="margin-top: 0">欢迎您，{{ loginUser.realName || loginUser.userAccount }} ！</h2>
      <p style="color: #86909c">今天是 {{ currentDate }}，祝您工作愉快！</p>
    </div>

    <!-- 数据统计部分：仅 ADMIN 和 COURIER 可见 -->
    <div v-if="canViewDashboard">
      <a-row :gutter="20" style="margin-bottom: 20px">
        <a-col :span="6">
          <a-card class="data-card" :bordered="false">
            <a-statistic title="今日新增运单" :value="dashboardData.todayWaybills" show-group-separator animation>
              <template #suffix><icon-arrow-rise style="color: #f53f3f" /></template>
            </a-statistic>
          </a-card>
        </a-col>
        <a-col :span="6">
          <a-card class="data-card" :bordered="false">
            <a-statistic title="本月累计收件" :value="dashboardData.monthReceived" show-group-separator animation>
              <template #prefix><icon-inbox style="color: #722ed1" /></template>
            </a-statistic>
          </a-card>
        </a-col>
        <a-col :span="6">
          <a-card class="data-card" :bordered="false">
            <a-statistic title="当前在库件数" :value="dashboardData.inInventory" show-group-separator animation>
              <template #prefix><icon-storage style="color: #165dff" /></template>
            </a-statistic>
          </a-card>
        </a-col>
        <a-col :span="6">
          <a-card class="data-card" :bordered="false">
            <a-statistic title="今日派送成功" :value="dashboardData.todayDelivered" show-group-separator animation>
              <template #prefix><icon-check-circle style="color: #00b42a" /></template>
            </a-statistic>
          </a-card>
        </a-col>
      </a-row>

      <a-row :gutter="20" style="margin-bottom: 20px">
        <a-col :span="6">
          <a-card class="data-card" :bordered="false">
            <a-statistic title="异常问题件数" :value="dashboardData.exceptionCount" show-group-separator animation>
              <template #prefix><icon-exclamation-circle style="color: #ff7d00" /></template>
            </a-statistic>
          </a-card>
        </a-col>
        <a-col :span="18">
          <a-card title="全局运单状态总览" :bordered="false" class="shadow-card">
            <a-steps type="arrow" :current="6" style="margin-top: 20px">
              <a-step title="待揽收" :description="`${dashboardData.status0} 件`" />
              <a-step title="已揽收" :description="`${dashboardData.status1} 件`" />
              <a-step title="运输中" :description="`${dashboardData.status2} 件`" />
              <a-step title="网点暂存" :description="`${dashboardData.status3} 件`" />
              <a-step title="已签收" :description="`${dashboardData.status4} 件`" />
            </a-steps>
          </a-card>
        </a-col>
      </a-row>

      <a-row :gutter="20" style="margin-bottom: 20px">
        <a-col :span="8">
          <a-card title="快捷操作" :bordered="false" class="shadow-card">
            <a-space direction="vertical" fill style="margin-top: 5px; width: 100%">
              <a-button type="primary" long @click="router.push('/waybill/add')">
                <template #icon><icon-plus /></template> 新建运单
              </a-button>
              <a-button type="outline" long @click="router.push('/inventory/manage')">
                <template #icon><icon-scan /></template> 快件入库/出库
              </a-button>
              <a-button type="secondary" status="warning" long @click="router.push('/waybill/manage')">
                <template #icon><icon-send /></template> 运单管理
              </a-button>
            </a-space>
          </a-card>
        </a-col>
        <a-col :span="8">
          <a-card title="运单状态分布" :bordered="false" class="shadow-card">
            <div ref="pieChartRef" style="height: 300px; width: 100%"></div>
          </a-card>
        </a-col>
        <a-col :span="8">
          <a-card title="快递员派件榜 (Top 5)" :bordered="false" class="shadow-card">
            <div ref="barChartRef" style="height: 300px; width: 100%"></div>
          </a-card>
        </a-col>
      </a-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, ref } from "vue";
import { useStore } from "vuex";
import { useRouter } from "vue-router";
import * as echarts from "echarts";
import {
  IconArrowRise,
  IconStorage,
  IconCheckCircle,
  IconExclamationCircle,
  IconPlus,
  IconScan,
  IconSend,
} from "@arco-design/web-vue/es/icon";
import API from "@/api";
import ACCESS_ENUM from "@/access/accessEnum";

const store = useStore();
const router = useRouter();
const loginUser = computed(() => store.state.user.loginUser);

const canViewDashboard = computed(() => {
  const role = loginUser.value?.roleType;
  return role === ACCESS_ENUM.ADMIN || role === ACCESS_ENUM.COURIER;
});

const currentDate = new Date().toLocaleDateString("zh-CN", {
  year: "numeric",
  month: "long",
  day: "numeric",
  weekday: "long",
});

const pieChartRef = ref<any>(null);
const barChartRef = ref<any>(null);

const dashboardData = ref({
  todayWaybills: 0,
  monthReceived: 0,
  inInventory: 0,
  todayDelivered: 0,
  exceptionCount: 0,
  status0: 0,
  status1: 0,
  status2: 0,
  status3: 0,
  status4: 0,
  courierRankList: [] as any[],
});

const loadDashboardData = async () => {

  if (!canViewDashboard.value) return;

  try {
    const data: any = await API.getDashboardData();
    dashboardData.value = {
      todayWaybills: Number(data.todayWaybills || 0),
      monthReceived: Number(data.monthReceived || 0),
      inInventory: Number(data.inInventory || 0),
      todayDelivered: Number(data.todayDelivered || 0),
      exceptionCount: Number(data.exceptionCount || 0),
      status0: Number(data.status0 || 0),
      status1: Number(data.status1 || 0),
      status2: Number(data.status2 || 0),
      status3: Number(data.status3 || 0),
      status4: Number(data.status4 || 0),
      courierRankList: data.courierRankList || [],
    };
    nextTick(() => {
      initCharts();
    });
  } catch (e) {
    console.error("获取仪表盘数据失败", e);
  }
};

const initCharts = () => {
  if (pieChartRef.value) {
    const pieChart = echarts.init(pieChartRef.value);
    pieChart.setOption({
      tooltip: { trigger: "item", formatter: "{b}: {c}件 ({d}%)" },
      legend: { bottom: 0, left: "center" },
      color: ["#ff7d00", "#165dff", "#722ed1", "#00b42a", "#14c9c9"],
      series: [
        {
          type: "pie",
          radius: ["40%", "70%"],
          itemStyle: { borderRadius: 10, borderColor: "#fff", borderWidth: 2 },
          label: { show: false, position: "center" },
          labelLine: { show: false },
          data: [
            { value: dashboardData.value.status0, name: "待揽收" },
            { value: dashboardData.value.status1, name: "已揽收" },
            { value: dashboardData.value.status2, name: "运输中" },
            { value: dashboardData.value.status3, name: "网点暂存" },
            { value: dashboardData.value.status4, name: "已签收" },
          ],
        },
      ],
    });
  }

  if (barChartRef.value) {
    const barChart = echarts.init(barChartRef.value);
    const rankData = dashboardData.value.courierRankList;
    const xAxisData = rankData.map((item: any) => item.name);
    const seriesData = rankData.map((item: any) => item.value);
    barChart.setOption({
      tooltip: { trigger: "axis", axisPointer: { type: "shadow" } },
      grid: { left: "3%", right: "4%", bottom: "3%", containLabel: true },
      xAxis: {
        type: "category",
        data: xAxisData.length ? xAxisData : ["暂无数据"],
        axisTick: { alignWithLabel: true },
      },
      yAxis: { type: "value", minInterval: 1 },
      series: [
        {
          name: "派件量",
          type: "bar",
          barWidth: "40%",
          data: seriesData.length ? seriesData : [0],
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: "#83bff6" },
              { offset: 0.5, color: "#188df0" },
              { offset: 1, color: "#188df0" },
            ]),
            borderRadius: [4, 4, 0, 0],
          },
        },
      ],
    });
  }
};

onMounted(() => {

  if (canViewDashboard.value) {
    loadDashboardData();
  }

  window.addEventListener("resize", () => {
    if (pieChartRef.value) echarts.getInstanceByDom(pieChartRef.value)?.resize();
    if (barChartRef.value) echarts.getInstanceByDom(barChartRef.value)?.resize();
  });
});
</script>

<style scoped>
/* 样式保持不变 */
#homeView {
  padding: 10px;
}
.welcome-header {
  margin-bottom: 24px;
  background: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
}
.data-card {
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
  border-radius: 8px;
  transition: all 0.3s;
}
.data-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}
.shadow-card {
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
  border-radius: 8px;
  min-height: 200px;
}
</style>
