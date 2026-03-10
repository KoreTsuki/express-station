<template>
  <div id="transportManageView">
    <a-card title="发车运输管理">
      <a-alert type="info" style="margin-bottom: 20px">
        仅显示状态为【已揽收】的快递，请核对包裹后点击“发往下一站”开始运输。
      </a-alert>

      <a-form :model="searchParams" layout="inline" style="margin-bottom: 20px">
        <a-form-item field="trackingNo" label="运单号">
          <a-input v-model="searchParams.trackingNo" placeholder="扫码或输入运单号" allow-clear />
        </a-form-item>
        <a-button type="primary" @click="loadData">查询</a-button>
      </a-form>

      <a-table :data="dataList" :pagination="pagination" :loading="loading" @page-change="onPageChange">
        <template #columns>
          <a-table-column title="运单号" data-index="trackingNo" />
          <a-table-column title="当前状态">
            <template #cell>
              <a-tag color="arcoblue">已揽收</a-tag>
            </template>
          </a-table-column>
          <a-table-column title="揽收时间" data-index="updateTime" />
          <a-table-column title="操作">
            <template #cell="{ record }">
              <a-button type="primary" status="success" @click="handleTransport(record)">
                发往下一站 (开始运输)
              </a-button>
            </template>
          </a-table-column>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from "vue";
import { Message, Modal } from "@arco-design/web-vue";
import API from "@/api";

const loading = ref(false);
const dataList = ref([]);
const pagination = reactive({ total: 0, current: 1, pageSize: 10 });

// 默认只查询状态为 1 (已揽收) 的数据
const searchParams = reactive({ trackingNo: "", status: 1, current: 1, pageSize: 10 });

const loadData = async () => {
  loading.value = true;
  try {
    const res: any = await API.listWaybillByPage(searchParams);
    dataList.value = res.records;
    pagination.total = res.total;
  } finally {
    loading.value = false;
  }
};

const onPageChange = (current: number) => {
  searchParams.current = current;
  loadData();
};

/**
 * 点击运输操作
 */
const handleTransport = (record: any) => {
  Modal.confirm({
    title: '确认发车',
    content: `确认将运单 ${record.trackingNo} 发往下一站吗？`,
    onOk: async () => {
      try {
        // 调用后端新的运输接口
        await API.transportWaybill({ trackingNo: record.trackingNo });
        Message.success("快递已在运输中");
        loadData(); // 刷新列表，该数据会消失（因为状态变成了2）
      } catch (e) {
        //
      }
    }
  });
};

onMounted(() => loadData());
</script>