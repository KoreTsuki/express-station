<template>
  <div id="sysConfigView">
    <a-card title="系统配置" :bordered="false">
      <a-tabs default-active-key="config" @change="handleTabChange">
        <a-tab-pane key="config" title="参数配置">
          <a-table :data="configList" :loading="loading" :pagination="false">
            <template #columns>
              <a-table-column title="参数名称" data-index="configName" />
              <a-table-column title="参数键名" data-index="configKey" />
              <a-table-column title="参数键值" data-index="configValue" />
              <a-table-column title="备注" data-index="remark" />
              <a-table-column title="操作">
                <template #cell="{ record }">
                  <a-button type="text" @click="openEditModal(record)">编辑</a-button>
                </template>
              </a-table-column>
            </template>
          </a-table>
        </a-tab-pane>

        <a-tab-pane key="area" title="派送区域管理">
          <div style="margin-bottom: 16px; display: flex; justify-content: flex-end">
            <a-button type="primary" @click="openAreaModal()">新增区域</a-button>
          </div>
          <a-table :data="areaList" :loading="loading" :pagination="false">
            <template #columns>
              <a-table-column title="区域编号" data-index="areaCode" />
              <a-table-column title="区域名称" data-index="areaName" />
              <a-table-column title="备注" data-index="remark" />
              <a-table-column title="操作">
                <template #cell="{ record }">
                  <a-space>
                    <a-button type="text" @click="openAreaModal(record)">编辑</a-button>
                    <a-popconfirm content="确定要删除该派送区域吗？" @ok="handleDeleteArea(record)">
                      <a-button type="text" status="danger">删除</a-button>
                    </a-popconfirm>
                  </a-space>
                </template>
              </a-table-column>
            </template>
          </a-table>
        </a-tab-pane>

        <a-tab-pane key="log" title="操作日志">
          <a-table :data="logList" :loading="loading" :pagination="logPagination" @page-change="onLogPageChange">
            <template #columns>
              <a-table-column title="操作时间" data-index="createTime" />
              <a-table-column title="操作人" data-index="operatorName" />
              <a-table-column title="请求路径" data-index="requestPath" />
              <a-table-column title="请求方法" data-index="requestMethod" />
              <a-table-column title="耗时(ms)" data-index="costMillis" />
              <a-table-column title="状态">
                <template #cell="{ record }">
                  <a-tag :color="record.success === 1 ? 'green' : 'red'">{{ record.success === 1 ? '成功' : '失败' }}</a-tag>
                </template>
              </a-table-column>
            </template>
          </a-table>
        </a-tab-pane>

        <a-tab-pane key="backup" title="数据备份">
          <a-space style="margin-bottom: 16px">
            <a-button type="primary" @click="handleCreateBackup">创建备份</a-button>
            <a-button @click="loadBackups">刷新列表</a-button>
          </a-space>
          <a-table :data="backupList" :loading="loading" :pagination="false">
            <template #columns>
              <a-table-column title="备份名称" data-index="backupName" />
              <a-table-column title="文件路径" data-index="filePath" />
              <a-table-column title="文件大小" data-index="backupSize" />
              <a-table-column title="恢复时间" data-index="restoreTime" />
              <a-table-column title="操作">
                <template #cell="{ record }">
                  <a-popconfirm content="确定要恢复到该备份版本吗？" @ok="handleRestore(record)">
                    <a-button type="text" status="warning">恢复</a-button>
                  </a-popconfirm>
                </template>
              </a-table-column>
            </template>
          </a-table>
        </a-tab-pane>
      </a-tabs>
    </a-card>

    <a-modal v-model:visible="modalVisible" title="编辑配置" @ok="handleUpdate" :ok-loading="submitLoading">
      <a-form :model="editForm" layout="vertical">
        <a-form-item label="参数名称"><a-input v-model="editForm.configName" disabled /></a-form-item>
        <a-form-item label="参数键名"><a-input v-model="editForm.configKey" disabled /></a-form-item>
        <a-form-item label="参数键值"><a-input v-model="editForm.configValue" /></a-form-item>
        <a-form-item label="备注"><a-textarea v-model="editForm.remark" /></a-form-item>
      </a-form>
    </a-modal>

    <a-modal v-model:visible="areaModalVisible" :title="areaForm.id ? '编辑区域' : '新增区域'" @ok="handleSaveArea">
      <a-form :model="areaForm" layout="vertical">
        <a-form-item label="区域编号" required><a-input v-model="areaForm.areaCode" :disabled="!!areaForm.id" placeholder="请输入区域编号" /></a-form-item>
        <a-form-item label="区域名称" required><a-input v-model="areaForm.areaName" placeholder="请输入区域名称" /></a-form-item>
        <a-form-item label="备注"><a-textarea v-model="areaForm.remark" placeholder="请输入备注信息" /></a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { Message } from "@arco-design/web-vue";
import API from "@/api";

const loading = ref(false);
const submitLoading = ref(false);
const modalVisible = ref(false);
const areaModalVisible = ref(false);
const configList = ref<any[]>([]);
const areaList = ref<any[]>([]);
const logList = ref<any[]>([]);
const backupList = ref<any[]>([]);
const logPagination = reactive({ total: 0, current: 1, pageSize: 10, showTotal: true });
const editForm = reactive<any>({ id: undefined, configName: "", configKey: "", configValue: "", remark: "" });
const areaForm = reactive<any>({ id: undefined, areaCode: "", areaName: "", remark: "" });

const loadConfigs = async () => {
  loading.value = true;
  try {
    configList.value = (await API.listConfigs()) || [];
  } finally {
    loading.value = false;
  }
};

const loadAreas = async () => {
  loading.value = true;
  try {
    areaList.value = (await API.listDispatchAreas()) || [];
  } finally {
    loading.value = false;
  }
};

const loadLogs = async () => {
  loading.value = true;
  try {
    const res: any = await API.listLogs({ current: logPagination.current, pageSize: logPagination.pageSize });
    logList.value = res.records || [];
    logPagination.total = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const loadBackups = async () => {
  loading.value = true;
  try {
    backupList.value = (await API.listBackups()) || [];
  } finally {
    loading.value = false;
  }
};

const handleTabChange = (key: string) => {
  if (key === "config") loadConfigs();
  if (key === "area") loadAreas();
  if (key === "log") loadLogs();
  if (key === "backup") loadBackups();
};

const onLogPageChange = (current: number) => {
  logPagination.current = current;
  loadLogs();
};

const openEditModal = (record: any) => {
  Object.assign(editForm, record);
  modalVisible.value = true;
};

const handleUpdate = async () => {
  submitLoading.value = true;
  try {
    await API.updateConfig(editForm);
    Message.success("修改成功");
    modalVisible.value = false;
    loadConfigs();
  } finally {
    submitLoading.value = false;
  }
};

const openAreaModal = (record?: any) => {
  Object.assign(areaForm, record || { id: undefined, areaCode: "", areaName: "", remark: "" });
  areaModalVisible.value = true;
};

const handleSaveArea = async () => {
  if (!areaForm.areaCode || !areaForm.areaName) {
    Message.warning("区域编号和区域名称不能为空");
    return;
  }
  if (areaForm.id) {
    await API.updateDispatchArea(areaForm);
    Message.success("修改成功");
  } else {
    await API.addDispatchArea(areaForm);
    Message.success("添加成功");
  }
  areaModalVisible.value = false;
  loadAreas();
};

const handleDeleteArea = async (record: any) => {
  await API.deleteDispatchArea({ id: record.id });
  Message.success("删除成功");
  loadAreas();
};

const handleCreateBackup = async () => {
  await API.createBackup();
  Message.success("备份成功");
  loadBackups();
};

const handleRestore = async (record: any) => {
  await API.restoreBackup({ id: record.id });
  Message.success("恢复成功");
  loadBackups();
};

onMounted(loadConfigs);
</script>

<style scoped>
#sysConfigView {
  padding: 24px;
}
</style>