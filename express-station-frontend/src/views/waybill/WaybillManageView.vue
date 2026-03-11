<template>
  <div id="waybillManageView">
    <a-card title="运单管理">
      <a-form :model="searchParams" layout="inline" style="margin-bottom: 20px">
        <a-form-item field="trackingNo" label="运单号">
          <a-input
              v-model="searchParams.trackingNo"
              placeholder="请输入运单号"
              allow-clear
          />
        </a-form-item>
        <a-form-item field="status" label="状态">
          <a-select
              v-model="searchParams.status"
              placeholder="筛选状态"
              style="width: 150px"
              allow-clear
          >
            <a-option :value="0">待取件</a-option>
            <a-option :value="1">已揽收</a-option>
            <a-option :value="2">运输中</a-option>
            <a-option :value="3">已到站</a-option>
            <a-option :value="4">派件中</a-option>
            <a-option :value="5">已签收</a-option>
            <a-option :value="6">异常</a-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="loadData">查询</a-button>
        </a-form-item>
      </a-form>

      <a-table
          :data="dataList"
          :pagination="pagination"
          @page-change="onPageChange"
          :loading="loading"
      >
        <template #columns>
          <a-table-column title="运单号" data-index="trackingNo" />
          <a-table-column title="收件人" data-index="receiverName" />
          <a-table-column title="电话" data-index="receiverPhone" />
          <a-table-column title="重量(kg)" data-index="weight" />
          <a-table-column title="运费(元)" data-index="freightFee" />
          <a-table-column title="状态">
            <template #cell="{ record }">
              <a-tag :color="getStatusColor(record.status)">
                {{ getStatusText(record.status) }}
              </a-tag>
            </template>
          </a-table-column>

          <a-table-column title="下单时间">
            <template #cell="{ record }">
              {{ formatDateTime(record.createTime) }}
            </template>
          </a-table-column>

          <a-table-column title="操作">
            <template #cell="{ record }">
              <a-space>
                <a-button type="text" @click="showLogistics(record.trackingNo)">
                  查看轨迹
                </a-button>
                <a-button
                    v-if="checkAccess(loginUser, ACCESS_ENUM.ADMIN)"
                    type="text"
                    status="warning"
                    @click="doAssignTask(record)"
                >
                  指派任务
                </a-button>
              </a-space>
            </template>
          </a-table-column>
        </template>
      </a-table>

      <a-modal
          v-model:visible="logisticsVisible"
          title="物流轨迹追踪"
          :footer="false"
          width="600px"
      >
        <div v-if="logisticsList.length > 0" style="padding: 10px">
          <a-steps direction="vertical" :current="0" line-less>
            <a-step
                v-for="(item, index) in [...logisticsList].reverse()"
                :key="index"
                :title="getStatusText(item.nodeStatus)"
            >
              <template #title>
                <span style="font-weight: bold; font-size: 14px">
                  {{ getStatusText(item.nodeStatus) }}
                </span>
              </template>

              <template #description>
                <div style="margin-top: 4px; color: #4E5969">
                  <div class="logistics-content">{{ item.description }}</div>
                  <div class="logistics-time" style="font-size: 12px; margin-top: 4px; color: #86909C">
                    <icon-clock-circle style="margin-right: 4px" />
                    {{ formatDateTime(item.createTime) }}
                  </div>
                </div>
              </template>
            </a-step>
          </a-steps>
        </div>
        <a-empty v-else description="暂无轨迹记录" />
      </a-modal>

      <a-modal v-model:visible="assignVisible" title="指派快递员" @ok="handleAssignSubmit">
        <a-form :model="assignForm">
          <a-form-item label="运单号">
            <a-input v-model="assignForm.trackingNo" readonly />
          </a-form-item>
          <a-form-item label="选择快递员" required>
            <a-select v-model="assignForm.courierId" placeholder="请选择负责该单的快递员">
              <a-option
                  v-for="user in courierList"
                  :key="user.id"
                  :value="user.id"
              >
                {{ user.realName || user.userAccount }} ({{ user.phone || '无电话' }})
              </a-option>
            </a-select>
          </a-form-item>
          <a-form-item label="任务备注">
            <a-textarea v-model="assignForm.remark" placeholder="例如：请于下午2点前取件" />
          </a-form-item>
        </a-form>
      </a-modal>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, computed } from "vue";
import { useStore } from "vuex";
import API from "@/api"; // 引用统一 API 接口
import ACCESS_ENUM from "@/access/accessEnum"; // 引用权限枚举
import checkAccess from "@/access/checkAccess"; // 引用权限检查逻辑
import { Message } from "@arco-design/web-vue";
import { IconClockCircle } from '@arco-design/web-vue/es/icon'; // 💡 补全图标引入

const store = useStore();
const loginUser = computed(() => store.state.user.loginUser); // 获取登录用户信息

const loading = ref(false);
const dataList = ref([]);
const logisticsVisible = ref(false);
const logisticsList = ref([]);

// 分页与搜索参数
const searchParams = reactive({
  trackingNo: "",
  status: undefined,
  current: 1,
  pageSize: 10,
});

const pagination = reactive({
  total: 0,
  current: 1,
  pageSize: 10,
  showTotal: true,
});

/**
 * 💡 新增：格式化时间为 YYYY-MM-DD HH:mm:ss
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
 * 加载运单列表数据
 */
const loadData = async () => {
  loading.value = true;
  try {
    const res: any = await API.listWaybillByPage(searchParams);
    dataList.value = res.records;
    pagination.total = res.total;
  } catch (e) {
    console.error("加载列表失败", e);
  } finally {
    loading.value = false;
  }
};

/**
 * 分页切换回调
 */
const onPageChange = (current: number) => {
  searchParams.current = current;
  loadData();
};

/**
 * 查看物流轨迹
 */
const showLogistics = async (trackingNo: string) => {
  try {
    const res: any = await API.getLogisticsTimeline(trackingNo);
    logisticsList.value = res;
    logisticsVisible.value = true;
  } catch (e) {
    console.error("查询轨迹失败", e);
  }
};

/**
 * 状态码转换文本
 */
const getStatusText = (status: number) => {
  const map = ["待取件", "已揽收", "运输中", "已到站", "派送中", "已签收", "异常"];
  return map[status] || "未知";
};

/**
 * 状态颜色映射
 */
const getStatusColor = (status: number) => {
  const colors = ["orange", "arcoblue", "purple", "cyan", "blue", "green", "red"];
  return colors[status];
};

/**
 * 指派任务逻辑 (模拟跳转或弹出任务指派框)
 */
// 定义弹窗相关的响应式变量
const assignVisible = ref(false);
const courierList = ref<any[]>([]); // 快递员列表
const assignForm = reactive({
  trackingNo: "",
  courierId: undefined,
  remark: "",
  taskType: 1, // 默认为揽收任务
});

/**
 * 1. 点击“指派任务”按钮
 */
const doAssignTask = async (record: any) => {
  assignForm.trackingNo = record.trackingNo;
  assignForm.courierId = undefined;
  assignForm.remark = "";
  // 根据运单状态自动判断任务类型：0-待取件则设为揽收任务(1)，其他设为派送任务(2)
  assignForm.taskType = record.status === 0 ? 1 : 2;

  // 获取快递员列表（如果还没获取过）
  if (courierList.value.length === 0) {
    try {
      // 过滤角色为快递员(1)的用户
      const res: any = await API.listUserVOByPage({
        roleType: 1,
        pageSize: 100,
      });
      courierList.value = res.records;
    } catch (e) {
      Message.error("获取快递员列表失败");
      return;
    }
  }
  assignVisible.value = true;
};

/**
 * 2. 提交指派请求
 */
const handleAssignSubmit = async () => {
  if (!assignForm.courierId) {
    Message.warning("请选择快递员");
    return;
  }
  try {
    // 调用 API 接口提交任务
    await API.assignTask(assignForm);
    Message.success(`运单 ${assignForm.trackingNo} 已成功指派任务`);
    assignVisible.value = false;
    // 指派成功后刷新列表，运单状态可能已经发生变化
    loadData();
  } catch (e) {
    // 错误处理已在 API 拦截器完成
  }
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
#waybillManageView {
  max-width: 1200px;
  margin: 0 auto;
}
</style>