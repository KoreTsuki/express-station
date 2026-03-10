<template>
  <div id="sysConfigView">
    <a-card title="系统参数配置" class="shadow-card" :bordered="false">
      <template #extra>
        <a-tag color="red">
          <template #icon><icon-safe /></template>
          核心配置，仅限管理员操作
        </a-tag>
      </template>

      <a-alert type="warning" style="margin-bottom: 20px;">
        修改全局参数会立即影响线上所有新产生的业务数据（如运费计算、超时判定等），请谨慎操作！
      </a-alert>

      <a-table :data="dataList" :loading="loading" :pagination="false">
        <template #columns>
          <a-table-column title="参数名称" data-index="configName">
            <template #cell="{ record }">
              <span style="font-weight: bold; color: #1D2129">{{ record.configName }}</span>
            </template>
          </a-table-column>
          <a-table-column title="参数键名 (Key)" data-index="configKey">
            <template #cell="{ record }">
              <a-tag color="arcoblue">{{ record.configKey }}</a-tag>
            </template>
          </a-table-column>
          <a-table-column title="当前参数值" data-index="configValue">
            <template #cell="{ record }">
              <a-typography-text type="success" style="font-size: 16px; font-weight: bold;">
                {{ record.configValue }}
              </a-typography-text>
            </template>
          </a-table-column>
          <a-table-column title="备注说明" data-index="remark" />
          <a-table-column title="最后修改时间" data-index="updateTime" />
          <a-table-column title="操作" align="center">
            <template #cell="{ record }">
              <a-button type="primary" size="small" @click="openEditModal(record)">
                <template #icon><icon-edit /></template> 修改
              </a-button>
            </template>
          </a-table-column>
        </template>
      </a-table>
    </a-card>

    <a-modal v-model:visible="modalVisible" title="修改系统参数" @ok="handleUpdate" :ok-loading="submitLoading">
      <a-form :model="editForm" layout="vertical">
        <a-form-item label="参数名称">
          <a-input v-model="editForm.configName" disabled />
        </a-form-item>
        <a-form-item label="参数键名">
          <a-input v-model="editForm.configKey" disabled />
        </a-form-item>
        <a-form-item label="参数值" required tooltip="请严格按照原有数据格式填写（如数字、字符串等）">
          <a-input v-model="editForm.configValue" placeholder="请输入新的参数值" />
        </a-form-item>
        <a-form-item label="备注说明">
          <a-textarea v-model="editForm.remark" placeholder="可补充修改原因或规则说明" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { Message } from '@arco-design/web-vue';
import { IconSafe, IconEdit } from '@arco-design/web-vue/es/icon';
import API from '@/api';

// 页面状态
const loading = ref(false);
const submitLoading = ref(false);
const dataList = ref([]);
const modalVisible = ref(false);

// 编辑表单
const editForm = reactive({
  id: undefined,
  configName: '',
  configKey: '',
  configValue: '',
  remark: ''
});

/**
 * 加载全部参数列表
 */
const loadData = async () => {
  loading.value = true;
  try {
    const res: any = await API.listConfigs();
    dataList.value = res || [];
  } catch (e) {
    console.error("加载参数失败", e);
  } finally {
    loading.value = false;
  }
};

/**
 * 打开修改弹窗并回显数据
 */
const openEditModal = (record: any) => {
  editForm.id = record.id;
  editForm.configName = record.configName;
  editForm.configKey = record.configKey;
  editForm.configValue = record.configValue;
  editForm.remark = record.remark;
  modalVisible.value = true;
};

/**
 * 提交修改
 */
const handleUpdate = async () => {
  if (!editForm.configValue) {
    Message.warning("参数值不能为空");
    return;
  }
  submitLoading.value = true;
  try {
    await API.updateConfig({
      id: editForm.id,
      configValue: editForm.configValue,
      remark: editForm.remark
    });
    Message.success("参数修改成功，全局业务已生效");
    modalVisible.value = false;
    loadData(); // 刷新列表
  } catch (e) {
    // 报错已被全局拦截
  } finally {
    submitLoading.value = false;
  }
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
#sysConfigView {
  padding: 24px;
  background-color: #f2f3f5;
  min-height: calc(100vh - 64px);
}
.shadow-card {
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
  border-radius: 8px;
}
</style>