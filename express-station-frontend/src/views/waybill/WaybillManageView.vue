<template>
  <div id="waybillManageView">
    <a-card title="运单管理">
      <a-form :model="searchParams" layout="inline" style="margin-bottom: 20px">
        <a-form-item field="trackingNo" label="运单号">
          <a-input v-model="searchParams.trackingNo" allow-clear placeholder="请输入运单号" />
        </a-form-item>
        <a-form-item field="status" label="状态">
          <a-select v-model="searchParams.status" allow-clear style="width: 160px">
            <a-option v-for="item in statusOptions" :key="item.value" :value="item.value">{{ item.label }}</a-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="loadData">查询</a-button>
        </a-form-item>
      </a-form>

      <a-table :data="dataList" :loading="loading" :pagination="pagination" @page-change="onPageChange">
        <template #columns>
          <a-table-column title="运单号" data-index="trackingNo" />
          <a-table-column title="收件人" data-index="receiverName" />
          <a-table-column title="收件电话" data-index="receiverPhone" />
          <a-table-column title="运费">
            <template #cell="{ record }">￥{{ formatAmount(record.freightFee) }}</template>
          </a-table-column>
          <a-table-column title="状态">
            <template #cell="{ record }">
              <a-tag :color="statusColor(record.status)">{{ statusText(record.status) }}</a-tag>
            </template>
          </a-table-column>
          <a-table-column title="揽件凭证">
            <template #cell="{ record }">
              <a-image
                v-if="isImageUrl(record.pickupProofUrl)"
                :src="resolveFileUrl(record.pickupProofUrl)"
                width="56"
                height="56"
                fit="cover"
                preview
              />
              <a-link v-else-if="record.pickupProofUrl" :href="resolveFileUrl(record.pickupProofUrl)" target="_blank">
                查看文件
              </a-link>
              <span v-else>--</span>
            </template>
          </a-table-column>
          <a-table-column title="签收凭证">
            <template #cell="{ record }">
              <a-image
                v-if="isImageUrl(record.deliveryProofUrl)"
                :src="resolveFileUrl(record.deliveryProofUrl)"
                width="56"
                height="56"
                fit="cover"
                preview
              />
              <a-link v-else-if="record.deliveryProofUrl" :href="resolveFileUrl(record.deliveryProofUrl)" target="_blank">
                查看文件
              </a-link>
              <span v-else>--</span>
            </template>
          </a-table-column>
          <a-table-column title="操作" :width="260">
            <template #cell="{ record }">
              <a-space>
                <a-button type="text" @click="showLogistics(record)">查看物流</a-button>
                <a-button v-if="isAdmin" type="text" status="warning" @click="openAssignModal(record)">指派任务</a-button>
              </a-space>
            </template>
          </a-table-column>
        </template>
      </a-table>
    </a-card>

    <a-modal v-model:visible="logisticsVisible" title="物流轨迹详情" :footer="false" width="760px">
      <a-space direction="vertical" fill>
        <a-alert type="info">此处展示当前运单的完整物流流转节点信息。</a-alert>
        <a-table :data="logisticsList" :pagination="false">
          <template #columns>
            <a-table-column title="节点状态">
              <template #cell="{ record }">{{ statusText(record.nodeStatus) }}</template>
            </a-table-column>
            <a-table-column title="物流描述" data-index="description" />
            <a-table-column title="推送内容" data-index="pushContent" />
            <a-table-column title="更新时间" data-index="pushTime" />
            <a-table-column v-if="isAdmin" title="操作" :width="100">
              <template #cell="{ record }">
                <a-button type="text" size="small" @click="openEditLogistics(record)">编辑</a-button>
              </template>
            </a-table-column>
          </template>
        </a-table>
      </a-space>
    </a-modal>

    <a-modal v-model:visible="assignVisible" title="指派任务" @ok="handleAssignSubmit">
      <a-form :model="assignForm" layout="vertical">
        <a-form-item label="运单号">
          <a-input v-model="assignForm.trackingNo" readonly />
        </a-form-item>
        <a-form-item label="任务类型">
          <a-select v-model="assignForm.taskType">
            <a-option :value="1">揽件任务</a-option>
            <a-option :value="2">派件任务</a-option>
          </a-select>
        </a-form-item>
        <a-form-item label="快递员">
          <a-select v-model="assignForm.courierId">
            <a-option v-for="user in courierList" :key="user.id" :value="user.id">
              {{ user.realName || user.userAccount }} / {{ user.branchName || '暂无网点' }}
            </a-option>
          </a-select>
        </a-form-item>
        <a-form-item label="备注">
          <a-textarea v-model="assignForm.remark" />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal v-model:visible="editLogisticsVisible" title="编辑物流信息" @ok="handleUpdateLogistics">
      <a-form :model="editLogisticsForm" layout="vertical">
        <a-form-item label="节点状态">
          <a-select v-model="editLogisticsForm.nodeStatus">
            <a-option v-for="item in statusOptions" :key="item.value" :value="item.value">{{ item.label }}</a-option>
          </a-select>
        </a-form-item>
        <a-form-item label="物流描述">
          <a-textarea v-model="editLogisticsForm.description" />
        </a-form-item>
        <a-form-item label="推送内容">
          <a-textarea v-model="editLogisticsForm.pushContent" />
        </a-form-item>
        <a-form-item label="修改备注">
          <a-input v-model="editLogisticsForm.editRemark" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useStore } from "vuex";
import { Message } from "@arco-design/web-vue";
import ACCESS_ENUM from "@/access/accessEnum";
import API from "@/api";
import { isImageUrl, resolveFileUrl } from "@/utils/file";

const store = useStore();
const isAdmin = computed(() => store.state.user.loginUser?.roleType === ACCESS_ENUM.ADMIN);

// 根据常见的物流状态进行了还原
const statusOptions = [
  { label: "待揽收", value: 0 },
  { label: "已揽收", value: 1 },
  { label: "运输中", value: 2 },
  { label: "派送中", value: 3 },
  { label: "待签收", value: 4 },
  { label: "已签收", value: 5 },
  { label: "异常", value: 6 },
];

const loading = ref(false);
const dataList = ref<any[]>([]);
const logisticsVisible = ref(false);
const logisticsList = ref<any[]>([]);
const assignVisible = ref(false);
const courierList = ref<any[]>([]);
const editLogisticsVisible = ref(false);
const currentTrackingNo = ref("");

const searchParams = reactive({ trackingNo: "", status: undefined as number | undefined, current: 1, pageSize: 10 });
const pagination = reactive({ total: 0, current: 1, pageSize: 10, showTotal: true });
const assignForm = reactive<any>({ trackingNo: "", courierId: undefined, taskType: 1, remark: "" });
const editLogisticsForm = reactive<any>({ id: undefined, nodeStatus: 0, description: "", pushContent: "", editRemark: "" });

const statusText = (status: number) => statusOptions.find((item) => item.value === status)?.label || "未知";
const statusColor = (status: number) => ["orange", "gold", "arcoblue", "cyan", "purple", "green", "red"][status] || "gray";
const formatAmount = (value?: number | string) => {
  const amount = Number(value ?? 0);
  return Number.isFinite(amount) ? amount.toFixed(2) : "0.00";
};

const loadData = async () => {
  loading.value = true;
  try {
    const res: any = await API.listWaybillByPage(searchParams);
    dataList.value = res.records || [];
    pagination.total = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const onPageChange = (current: number) => {
  searchParams.current = current;
  pagination.current = current;
  loadData();
};

const showLogistics = async (record: any) => {
  currentTrackingNo.value = record.trackingNo;
  logisticsList.value = await API.getLogisticsTimeline(record.trackingNo);
  logisticsVisible.value = true;
};

const loadCourierList = async () => {
  const res: any = await API.listUserVOByPage({ roleType: 1, pageSize: 100, current: 1 });
  courierList.value = res.records || [];
};

const openAssignModal = async (record: any) => {
  if (!courierList.value.length) {
    await loadCourierList();
  }
  assignForm.trackingNo = record.trackingNo;
  assignForm.courierId = record.assignedCourierId;
  assignForm.taskType = record.status === 0 ? 1 : 2;
  assignForm.remark = "";
  assignVisible.value = true;
};

const handleAssignSubmit = async () => {
  await API.assignTask(assignForm);
  Message.success("任务指派成功");
  assignVisible.value = false;
  loadData();
};

const openEditLogistics = (record: any) => {
  Object.assign(editLogisticsForm, record);
  editLogisticsVisible.value = true;
};

const handleUpdateLogistics = async () => {
  await API.updateLogisticsRecord(editLogisticsForm);
  Message.success("物流信息更新成功");
  editLogisticsVisible.value = false;
  logisticsList.value = await API.getLogisticsTimeline(currentTrackingNo.value);
  loadData();
};

onMounted(loadData);
</script>

<style scoped>
#waybillManageView {
  padding: 24px;
}
</style>
