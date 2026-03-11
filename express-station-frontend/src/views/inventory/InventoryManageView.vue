<template>
  <div id="inventoryManageView">

    <a-row :gutter="20" style="margin-bottom: 20px">
      <a-col :span="12">
        <a-card class="shadow-card" :bordered="false">
          <a-statistic title="当前网点在库总数" :value="inStockCount" show-group-separator animation>
            <template #prefix><icon-storage style="color: #165dff" /></template>
            <template #suffix>件</template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card class="shadow-card" :bordered="false" :style="overdueCount > 0 ? 'background: #fff0f0;' : ''">
          <a-statistic title="超期滞留件 (入库超3天)" :value="overdueCount" show-group-separator animation>
            <template #prefix><icon-alert :style="{ color: overdueCount > 0 ? '#f53f3f' : '#00b42a' }" /></template>
            <template #suffix>件</template>
            <template #extra v-if="overdueCount > 0">
              <a-button type="primary" status="danger" size="small" style="margin-top: 10px" @click="filterOverdue">
                立即处理
              </a-button>
            </template>
          </a-statistic>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="20">
      <a-col :span="8">
        <a-card title="扫码操作（模拟）" :bordered="false" class="shadow-card">
          <a-tabs default-active-key="in" type="rounded">
            <a-tab-pane key="in" title="快件入库">
              <div style="color: #86909c; font-size: 13px; margin-bottom: 12px;">注：仅【运输中】状态的快递可入库</div>
              <a-form :model="inboundForm" layout="vertical" @submit="handleInbound">
                <a-form-item field="trackingNo" label="运单号" required>
                  <a-input v-model="inboundForm.trackingNo" placeholder="请输入或扫描运单号" allow-clear />
                </a-form-item>
                <a-form-item field="shelfCode" label="货架/位置" required>
                  <a-input v-model="inboundForm.shelfCode" placeholder="例如：A-1-01" allow-clear />
                </a-form-item>
                <a-button type="primary" html-type="submit" long :loading="loading" size="large">确认入库</a-button>
              </a-form>
            </a-tab-pane>

            <a-tab-pane key="out" title="快件出库">
              <a-form :model="outboundForm" layout="vertical" @submit="handleOutbound">
                <a-form-item field="trackingNo" label="运单号" required>
                  <a-input v-model="outboundForm.trackingNo" placeholder="请输入或扫描运单号" allow-clear />
                </a-form-item>
                <a-button type="primary" status="success" html-type="submit" long :loading="loading" size="large">确认出库</a-button>
              </a-form>
            </a-tab-pane>
          </a-tabs>
        </a-card>
      </a-col>

      <a-col :span="16">
        <a-card title="网点库存列表" :bordered="false" class="shadow-card">
          <a-form :model="searchParams" layout="inline" style="margin-bottom: 16px">
            <a-form-item field="trackingNo" label="运单号">
              <a-input v-model="searchParams.trackingNo" placeholder="单号查询" allow-clear style="width: 180px" />
            </a-form-item>
            <a-form-item field="status" label="状态">
              <a-select v-model="searchParams.status" placeholder="全部" allow-clear style="width: 120px" @change="onStatusChange">
                <a-option value="all">全部</a-option>
                <a-option value="1">正常在库</a-option>
                <a-option value="overdue">超期滞留</a-option>
                <a-option value="2">已出库</a-option>
              </a-select>
            </a-form-item>
            <a-form-item>
              <a-button type="primary" @click="loadData">查询</a-button>
            </a-form-item>
          </a-form>

          <a-table :data="dataList" :pagination="pagination" :loading="tableLoading" @page-change="onPageChange">
            <template #columns>
              <a-table-column title="运单号" data-index="trackingNo" />
              <a-table-column title="存放位置">
                <template #cell="{ record }">
                  <a-tag color="arcoblue">{{ record.shelfCode }}</a-tag>
                </template>
              </a-table-column>
              <a-table-column title="状态">
                <template #cell="{ record }">
                  <a-tag v-if="record.status === 2" color="gray">已出库</a-tag>
                  <a-tag v-else-if="isOverdue(record.inboundTime)" color="red">超期滞留</a-tag>
                  <a-tag v-else color="green">在库</a-tag>
                </template>
              </a-table-column>
              <a-table-column title="入库时间">
                <template #cell="{ record }">
                  {{ formatDateTime(record.inboundTime) }}
                </template>
              </a-table-column>
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from "vue";
import { Message } from "@arco-design/web-vue";
import { IconStorage } from '@arco-design/web-vue/es/icon';
import API from "@/api";

// --- 状态与统计变量 ---
const loading = ref(false);
const tableLoading = ref(false);
const dataList = ref([]);
const inStockCount = ref(0);
const overdueCount = ref(0);

// 表单数据
const inboundForm = reactive({ trackingNo: "", shelfCode: "" });
const outboundForm = reactive({ trackingNo: "" });

// 查询参数，引入了自定义的 'overdue' 和 'all' 状态
const searchParams = reactive({
  trackingNo: "",
  status: "all" as string | number,
  current: 1,
  pageSize: 10
});
const pagination = reactive({ total: 0, current: 1, pageSize: 10, showTotal: true });

// --- 核心方法 ---
/**
 * 格式化时间为 YYYY-MM-DD HH:mm:ss
 */
const formatDateTime = (dateStr: string) => {
  if (!dateStr) return '--';
  const date = new Date(dateStr);
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  const h = String(date.getHours()).padStart(2, '0');
  const min = String(date.getMinutes()).padStart(2, '0');
  const s = String(date.getSeconds()).padStart(2, '0');
  return `${y}-${m}-${d} ${h}:${min}:${s}`;
};
/**
 * 判断入库时间是否超期 (大于3天)
 */
const isOverdue = (inboundTime: string) => {
  if (!inboundTime) return false;
  const inTime = new Date(inboundTime).getTime();
  const threeDaysAgo = Date.now() - (3 * 24 * 60 * 60 * 1000);
  return inTime < threeDaysAgo;
};

/**
 * 加载顶部统计数据
 */
const loadStats = async () => {
  try {
    // 1. 获取在库总数 (status=1)
    const resInStock: any = await API.listInventoryByPage({ status: 1, current: 1, pageSize: 1 });
    // 兼容外壳剥离
    const dataInStock = resInStock.data ? resInStock.data : resInStock;
    inStockCount.value = Number(dataInStock.total || 0);

    // 2. 获取超期总数
    const resOverdue: any = await API.listOverdueInventory({ current: 1, size: 1 });
    const dataOverdue = resOverdue.data ? resOverdue.data : resOverdue;
    overdueCount.value = Number(dataOverdue.total || 0);
  } catch (e) {
    console.error("加载统计失败", e);
  }
};

/**
 * 加载表格列表数据
 */
const loadData = async () => {
  tableLoading.value = true;
  try {
    let res: any;
    // 根据下拉框状态分流接口
    if (searchParams.status === 'overdue') {
      res = await API.listOverdueInventory({
        current: searchParams.current,
        size: searchParams.pageSize
      });
    } else {
      const queryStatus = searchParams.status === 'all' ? undefined : Number(searchParams.status);
      res = await API.listInventoryByPage({
        trackingNo: searchParams.trackingNo,
        status: queryStatus,
        current: searchParams.current,
        pageSize: searchParams.pageSize
      });
    }

    const actualData = res.data ? res.data : res;
    dataList.value = actualData.records || [];
    pagination.total = Number(actualData.total || 0);

  } catch (e) {
    console.error("加载列表失败", e);
  } finally {
    tableLoading.value = false;
  }
};

/** 一键筛选超期件 */
const filterOverdue = () => {
  searchParams.status = 'overdue';
  searchParams.current = 1;
  loadData();
};

const onStatusChange = () => {
  searchParams.current = 1;
  loadData();
};

const onPageChange = (current: number) => {
  searchParams.current = current;
  pagination.current = current;
  loadData();
};

/** 快件入库 */
const handleInbound = async () => {
  if (!inboundForm.trackingNo || !inboundForm.shelfCode) {
    Message.warning("请填写完整的运单号和货架位置");
    return;
  }
  loading.value = true;
  try {
    await API.inbound(inboundForm);
    Message.success("快件入库成功");
    inboundForm.trackingNo = "";
    loadData();
    loadStats(); // 刷新统计
  } catch (e) {
    //
  } finally {
    loading.value = false;
  }
};

/** 快件出库 */
const handleOutbound = async () => {
  if (!outboundForm.trackingNo) {
    Message.warning("请填写运单号");
    return;
  }
  loading.value = true;
  try {
    await API.outbound(outboundForm);
    Message.success("快件出库成功");
    outboundForm.trackingNo = "";
    loadData();
    loadStats(); // 刷新统计
  } catch (e) {
  //
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadStats();
  loadData();
});
</script>

<style scoped>
#inventoryManageView {
  padding: 24px;
  background-color: #f2f3f5;
  min-height: calc(100vh - 64px);
}
.shadow-card {
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
  border-radius: 8px;
}
</style>