<template>
  <div id="userManageView">
    <a-card title="用户管理" :bordered="false" class="shadow-card">
      <a-form :model="searchParams" layout="inline" style="margin-bottom: 16px">
        <a-form-item field="userAccount" label="账号">
          <a-input v-model="searchParams.userAccount" allow-clear placeholder="请输入账号" />
        </a-form-item>
        <a-form-item field="realName" label="姓名">
          <a-input v-model="searchParams.realName" allow-clear placeholder="请输入姓名" />
        </a-form-item>
        <a-form-item field="branchName" label="所属网点">
          <a-input v-model="searchParams.branchName" allow-clear placeholder="请输入网点" />
        </a-form-item>
        <a-form-item field="areaId" label="派送区域">
          <a-select v-model="searchParams.areaId" allow-clear placeholder="请选择区域" style="width: 160px">
            <a-option v-for="item in areaList" :key="item.id" :value="item.id">{{ item.areaName }}</a-option>
          </a-select>
        </a-form-item>
        <a-form-item field="roleType" label="角色">
          <a-select v-model="searchParams.roleType" allow-clear placeholder="请选择角色" style="width: 140px">
            <a-option :value="0">普通用户</a-option>
            <a-option :value="1">快递员</a-option>
            <a-option :value="2">管理员</a-option>
          </a-select>
        </a-form-item>
        <a-form-item field="accountStatus" label="状态">
          <a-select v-model="searchParams.accountStatus" allow-clear placeholder="请选择状态" style="width: 140px">
            <a-option :value="0">正常</a-option>
            <a-option :value="1">锁定</a-option>
            <a-option :value="2">禁用</a-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="loadData">查询</a-button>
            <a-button @click="resetSearch">重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>

      <div class="toolbar">
        <a-button type="primary" @click="openAddModal">新增用户</a-button>
      </div>

      <a-table :data="dataList" :loading="loading" :pagination="pagination" @page-change="onPageChange">
        <template #columns>
          <a-table-column title="账号" data-index="userAccount" />
          <a-table-column title="姓名" data-index="realName" />
          <a-table-column title="手机号" data-index="phone" />
          <a-table-column title="所属网点" data-index="branchName">
            <template #cell="{ record }">{{ record.branchName || '--' }}</template>
          </a-table-column>
          <a-table-column title="负责区域">
            <template #cell="{ record }">{{ areaNameMap[record.areaId] || '--' }}</template>
          </a-table-column>
          <a-table-column title="角色">
            <template #cell="{ record }">{{ roleMap[record.roleType] }}</template>
          </a-table-column>
          <a-table-column title="账号状态">
            <template #cell="{ record }">
              <a-tag :color="statusColorMap[record.accountStatus]">{{ statusMap[record.accountStatus] }}</a-tag>
            </template>
          </a-table-column>
          <a-table-column title="密码错误次数" data-index="passwordErrorCount" />
          <a-table-column title="最后登录时间" data-index="lastLoginTime" />
          <a-table-column title="操作" :width="220">
            <template #cell="{ record }">
              <a-space>
                <a-button type="text" size="small" @click="openEditModal(record)">编辑</a-button>
                <a-button v-if="record.accountStatus === 1" type="text" size="small" status="warning" @click="handleUnlock(record)">解锁</a-button>
                <a-popconfirm content="确定要删除该用户吗？" @ok="handleDelete(record)">
                  <a-button type="text" size="small" status="danger">删除</a-button>
                </a-popconfirm>
              </a-space>
            </template>
          </a-table-column>
        </template>
      </a-table>
    </a-card>

    <a-modal v-model:visible="modalVisible" :title="modalTitle" @ok="handleSubmit" :ok-loading="submitLoading">
      <a-alert v-if="!form.id" type="info" style="margin-bottom: 16px">
        新增用户默认初始密码为 12345678，用户登录后可自行修改。
      </a-alert>
      <a-form :model="form" layout="vertical">
        <a-form-item field="userAccount" label="账号" required>
          <a-input v-model="form.userAccount" :disabled="!!form.id" />
        </a-form-item>
        <a-form-item field="realName" label="姓名">
          <a-input v-model="form.realName" />
        </a-form-item>
        <a-form-item field="phone" label="手机号" required>
          <a-input v-model="form.phone" />
        </a-form-item>
        <a-form-item field="branchName" label="所属网点">
          <a-input v-model="form.branchName" placeholder="请输入所属网点名称" />
        </a-form-item>
        <a-form-item field="areaId" label="派送区域">
          <a-select v-model="form.areaId" allow-clear placeholder="请选择负责的派送区域（快递员适用）">
            <a-option v-for="item in areaList" :key="item.id" :value="item.id">{{ item.areaName }}</a-option>
          </a-select>
        </a-form-item>
        <a-form-item field="roleType" label="角色" required>
          <a-select v-model="form.roleType">
            <a-option :value="0">普通用户</a-option>
            <a-option :value="1">快递员</a-option>
            <a-option :value="2">管理员</a-option>
          </a-select>
        </a-form-item>
        <a-form-item field="accountStatus" label="账号状态">
          <a-select v-model="form.accountStatus">
            <a-option :value="0">正常</a-option>
            <a-option :value="1">锁定</a-option>
            <a-option :value="2">禁用</a-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { Message } from "@arco-design/web-vue";
import API from "@/api";

const loading = ref(false);
const submitLoading = ref(false);
const dataList = ref<any[]>([]);
const modalVisible = ref(false);
const modalTitle = ref("新增用户");
const areaList = ref<any[]>([]);
const areaNameMap = computed<Record<string, string>>(() => {
  const result: Record<string, string> = {};
  areaList.value.forEach((item) => {
    result[item.id] = item.areaName;
  });
  return result;
});

const roleMap: Record<number, string> = { 0: "普通用户", 1: "快递员", 2: "管理员" };
const statusMap: Record<number, string> = { 0: "正常", 1: "锁定", 2: "禁用" };
const statusColorMap: Record<number, string> = { 0: "green", 1: "orange", 2: "red" };

const searchParams = reactive({
  userAccount: "",
  realName: "",
  branchName: "",
  areaId: undefined as number | undefined,
  roleType: undefined as number | undefined,
  accountStatus: undefined as number | undefined,
  current: 1,
  pageSize: 10,
});

const pagination = reactive({ total: 0, current: 1, pageSize: 10, showTotal: true });

const form = reactive<any>({
  id: undefined,
  userAccount: "",
  realName: "",
  phone: "",
  branchName: "",
  areaId: undefined,
  roleType: 0,
  accountStatus: 0,
});

const loadAreas = async () => {
  areaList.value = await API.listDispatchAreas();
};

const loadData = async () => {
  loading.value = true;
  try {
    const res: any = await API.listUserByPageAdmin(searchParams);
    dataList.value = res.records || [];
    pagination.total = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const resetSearch = () => {
  searchParams.userAccount = "";
  searchParams.realName = "";
  searchParams.branchName = "";
  searchParams.areaId = undefined;
  searchParams.roleType = undefined;
  searchParams.accountStatus = undefined;
  searchParams.current = 1;
  pagination.current = 1;
  loadData();
};

const onPageChange = (current: number) => {
  searchParams.current = current;
  pagination.current = current;
  loadData();
};

const resetForm = () => {
  form.id = undefined;
  form.userAccount = "";
  form.realName = "";
  form.phone = "";
  form.branchName = "";
  form.areaId = undefined;
  form.roleType = 0;
  form.accountStatus = 0;
};

const openAddModal = () => {
  modalTitle.value = "新增用户";
  resetForm();
  modalVisible.value = true;
};

const openEditModal = (record: any) => {
  modalTitle.value = "编辑用户";
  Object.assign(form, record);
  modalVisible.value = true;
};

const handleSubmit = async () => {
  if (!form.userAccount || !form.phone) {
    Message.warning("账号和手机号不能为空");
    return;
  }
  submitLoading.value = true;
  try {
    if (form.id) {
      await API.updateUser(form);
      Message.success("用户信息更新成功");
    } else {
      await API.addUser(form);
      Message.success("用户添加成功");
    }
    modalVisible.value = false;
    loadData();
  } finally {
    submitLoading.value = false;
  }
};

const handleDelete = async (record: any) => {
  await API.deleteUser({ id: record.id });
  Message.success("删除成功");
  loadData();
};

const handleUnlock = async (record: any) => {
  await API.unlockUser({ id: record.id });
  Message.success("解锁成功");
  loadData();
};

onMounted(async () => {
  await loadAreas();
  await loadData();
});
</script>

<style scoped>
#userManageView {
  padding: 24px;
}

.shadow-card {
  border-radius: 12px;
}

.toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}
</style>