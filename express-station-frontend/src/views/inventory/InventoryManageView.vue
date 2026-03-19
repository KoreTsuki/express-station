<template>
  <div id="inventoryManageView">
    <a-row :gutter="20" style="margin-bottom: 20px">
      <a-col :span="8">
        <a-card>
          <a-statistic
              title="在库快件数"
              :value="Number(inStockCount) || 0"
              :precision="0"
              show-group-separator
          >
            <template #suffix>件</template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="8">
        <a-card>
          <a-statistic
              title="滞留快件数"
              :value="Number(overdueCount) || 0"
              :precision="0"
              show-group-separator
          >
            <template #suffix>件</template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="8">
        <a-card>
          <a-space direction="vertical" fill>
            <a-typography-text>向超过 3 天未取件的用户发送提醒</a-typography-text>
            <a-button type="primary" status="warning" @click="handleRemind">一键催办</a-button>
          </a-space>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="20">
      <a-col :span="8">
        <a-card title="快件 入库 / 出库">
          <a-tabs default-active-key="in">
            <a-tab-pane key="in" title="入库">
              <a-form :model="inboundForm" layout="vertical">
                <a-form-item label="快递单号"><a-input v-model="inboundForm.trackingNo" /></a-form-item>
                <a-form-item label="货架编号"><a-input v-model="inboundForm.shelfCode" /></a-form-item>
                <a-form-item label="入库照片">
                  <div class="upload-row">
                    <input type="file" @change="handleInboundFileSelect" />
                    <a-button :loading="inboundUploadLoading" @click="uploadInboundImage">上传图片</a-button>
                  </div>
                  <a-image
                    v-if="isImageUrl(inboundForm.inboundImageUrl)"
                    class="inventory-proof"
                    :src="resolveFileUrl(inboundForm.inboundImageUrl)"
                    width="88"
                    height="88"
                    fit="cover"
                    preview
                  />
                </a-form-item>
                <a-button type="primary" long :loading="loading" @click="handleInbound">确认入库</a-button>
              </a-form>
            </a-tab-pane>
            <a-tab-pane key="out" title="出库">
              <a-form :model="outboundForm" layout="vertical">
                <a-form-item label="快递单号"><a-input v-model="outboundForm.trackingNo" /></a-form-item>
                <a-form-item label="出库照片">
                  <div class="upload-row">
                    <input type="file" @change="handleOutboundFileSelect" />
                    <a-button :loading="outboundUploadLoading" @click="uploadOutboundImage">上传图片</a-button>
                  </div>
                  <a-image
                    v-if="isImageUrl(outboundForm.outboundImageUrl)"
                    class="inventory-proof"
                    :src="resolveFileUrl(outboundForm.outboundImageUrl)"
                    width="88"
                    height="88"
                    fit="cover"
                    preview
                  />
                </a-form-item>
                <a-button type="primary" status="success" long :loading="loading" @click="handleOutbound">确认出库</a-button>
              </a-form>
            </a-tab-pane>
          </a-tabs>
        </a-card>
      </a-col>
      <a-col :span="16">
        <a-card title="快件列表">
          <a-form :model="searchParams" layout="inline" style="margin-bottom: 16px">
            <a-form-item label="快递单号"><a-input v-model="searchParams.trackingNo" allow-clear /></a-form-item>
            <a-form-item label="状态">
              <a-select v-model="searchParams.status" allow-clear style="width: 160px">
                <a-option :value="1">在库</a-option>
                <a-option :value="2">已出库</a-option>
              </a-select>
            </a-form-item>
            <a-form-item>
              <a-button type="primary" @click="loadData">查询</a-button>
              <a-button style="margin-left: 8px" @click="loadOverdue">查看滞留件</a-button>
            </a-form-item>
          </a-form>

          <a-table :data="dataList" :loading="tableLoading" :pagination="pagination" @page-change="onPageChange">
            <template #columns>
              <a-table-column title="快递单号" data-index="trackingNo" />
              <a-table-column title="货架编号" data-index="shelfCode" />
              <a-table-column title="状态">
                <template #cell="{ record }">
                  <a-tag v-if="record.status === 2" color="gray">已出库</a-tag>
                  <a-tag v-else-if="isOverdue(record.inboundTime)" color="red">已滞留</a-tag>
                  <a-tag v-else color="green">在库</a-tag>
                </template>
              </a-table-column>
              <a-table-column title="入库时间" data-index="inboundTime" />
              <a-table-column title="入库照片">
                <template #cell="{ record }">
                  <a-image
                    v-if="isImageUrl(record.inboundImageUrl)"
                    :src="resolveFileUrl(record.inboundImageUrl)"
                    width="56"
                    height="56"
                    fit="cover"
                    preview
                  />
                  <a-link v-else-if="record.inboundImageUrl" :href="resolveFileUrl(record.inboundImageUrl)" target="_blank">
                    查看文件
                  </a-link>
                  <span v-else>--</span>
                </template>
              </a-table-column>
              <a-table-column title="出库照片">
                <template #cell="{ record }">
                  <a-image
                    v-if="isImageUrl(record.outboundImageUrl)"
                    :src="resolveFileUrl(record.outboundImageUrl)"
                    width="56"
                    height="56"
                    fit="cover"
                    preview
                  />
                  <a-link v-else-if="record.outboundImageUrl" :href="resolveFileUrl(record.outboundImageUrl)" target="_blank">
                    查看文件
                  </a-link>
                  <span v-else>--</span>
                </template>
              </a-table-column>
              <a-table-column title="催办时间" data-index="reminderTime">
                <template #cell="{ record }">{{ record.reminderTime || '--' }}</template>
              </a-table-column>
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { Message } from "@arco-design/web-vue";
import API from "@/api";
import { isImageUrl, resolveFileUrl } from "@/utils/file";

const loading = ref(false);
const tableLoading = ref(false);
const dataList = ref<any[]>([]);
const inStockCount = ref(0);
const overdueCount = ref(0);
const overdueMode = ref(false);
const inboundUploadLoading = ref(false);
const outboundUploadLoading = ref(false);
const inboundFile = ref<File | null>(null);
const outboundFile = ref<File | null>(null);

const inboundForm = reactive({ trackingNo: "", shelfCode: "", inboundImageUrl: "" });
const outboundForm = reactive({ trackingNo: "", outboundImageUrl: "" });
const searchParams = reactive({ trackingNo: "", status: undefined as number | undefined, current: 1, pageSize: 10 });
const pagination = reactive({ total: 0, current: 1, pageSize: 10, showTotal: true });

const isOverdue = (inboundTime: string) => {
  if (!inboundTime) return false;
  return new Date(inboundTime).getTime() < Date.now() - 3 * 24 * 60 * 60 * 1000;
};

const loadStats = async () => {
  const inStockRes: any = await API.listInventoryByPage({ status: 1, current: 1, pageSize: 1 });
  inStockCount.value = inStockRes.total || 0;
  const overdueRes: any = await API.listOverdueInventory({ current: 1, size: 1 });
  overdueCount.value = overdueRes.total || 0;
};

const loadData = async () => {
  overdueMode.value = false;
  tableLoading.value = true;
  try {
    const res: any = await API.listInventoryByPage(searchParams);
    dataList.value = res.records || [];
    pagination.total = res.total || 0;
  } finally {
    tableLoading.value = false;
  }
};

const loadOverdue = async () => {
  overdueMode.value = true;
  tableLoading.value = true;
  try {
    const res: any = await API.listOverdueInventory({ current: searchParams.current, size: searchParams.pageSize });
    dataList.value = res.records || [];
    pagination.total = res.total || 0;
  } finally {
    tableLoading.value = false;
  }
};

const onPageChange = (current: number) => {
  searchParams.current = current;
  pagination.current = current;
  if (overdueMode.value) {
    loadOverdue();
  } else {
    loadData();
  }
};

const handleInboundFileSelect = (event: Event) => {
  const target = event.target as HTMLInputElement;
  inboundFile.value = target.files?.[0] || null;
};

const handleOutboundFileSelect = (event: Event) => {
  const target = event.target as HTMLInputElement;
  outboundFile.value = target.files?.[0] || null;
};

const uploadInboundImage = async () => {
  if (!inboundFile.value) {
    Message.warning("请先选择入库照片");
    return;
  }
  inboundUploadLoading.value = true;
  try {
    inboundForm.inboundImageUrl = await API.uploadFile(inboundFile.value, "inventory_proof");
    Message.success("入库照片上传成功");
  } finally {
    inboundUploadLoading.value = false;
  }
};

const uploadOutboundImage = async () => {
  if (!outboundFile.value) {
    Message.warning("请先选择出库照片");
    return;
  }
  outboundUploadLoading.value = true;
  try {
    outboundForm.outboundImageUrl = await API.uploadFile(outboundFile.value, "inventory_proof");
    Message.success("出库照片上传成功");
  } finally {
    outboundUploadLoading.value = false;
  }
};

const handleInbound = async () => {
  await API.inbound(inboundForm);
  Message.success("入库成功");
  inboundForm.trackingNo = "";
  inboundForm.shelfCode = "";
  inboundForm.inboundImageUrl = "";
  inboundFile.value = null;
  loadStats();
  loadData();
};

const handleOutbound = async () => {
  await API.outbound(outboundForm);
  Message.success("出库成功");
  outboundForm.trackingNo = "";
  outboundForm.outboundImageUrl = "";
  outboundFile.value = null;
  loadStats();
  loadData();
};

const handleRemind = async () => {
  const count = await API.remindOverdueInventory();
  Message.success(`成功发送 ${count} 条催办提醒`);
  loadStats();
  loadOverdue();
};

onMounted(async () => {
  await loadStats();
  await loadData();
});
</script>

<style scoped>
#inventoryManageView {
  padding: 24px;
}

.upload-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.inventory-proof {
  margin-top: 12px;
}
</style>
