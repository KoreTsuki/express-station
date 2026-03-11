<template>
  <div id="userManageView">
    <a-card title="用户与权限管理" class="shadow-card" :bordered="false">
      <a-row style="margin-bottom: 20px" justify="space-between">
        <a-col :span="20">
          <a-form :model="searchParams" layout="inline">
            <a-form-item field="userAccount" label="账号">
              <a-input v-model="searchParams.userAccount" placeholder="搜索系统账号" allow-clear />
            </a-form-item>
            <a-form-item field="realName" label="姓名">
              <a-input v-model="searchParams.realName" placeholder="搜索真实姓名" allow-clear />
            </a-form-item>
            <a-form-item field="phone" label="手机号">
              <a-input v-model="searchParams.phone" placeholder="搜索手机号" allow-clear />
            </a-form-item>
            <a-form-item field="roleType" label="角色">
              <a-select v-model="searchParams.roleType" placeholder="全部角色" allow-clear style="width: 120px">
                <a-option :value="0">普通客户</a-option>
                <a-option :value="1">快递员</a-option>
                <a-option :value="2">管理员</a-option>
              </a-select>
            </a-form-item>
            <a-form-item>
              <a-space>
                <a-button type="primary" @click="loadData">
                  <template #icon><icon-search /></template> 查询
                </a-button>
                <a-button @click="resetSearch">重置</a-button>
              </a-space>
            </a-form-item>
          </a-form>
        </a-col>
        <a-col :span="4" style="text-align: right">
          <a-button type="primary" status="success" @click="openAddModal">
            <template #icon><icon-plus /></template> 新增用户
          </a-button>
        </a-col>
      </a-row>

      <a-table
          :data="dataList"
          :loading="loading"
          :pagination="pagination"
          @page-change="onPageChange"
      >
        <template #columns>
          <a-table-column title="ID" data-index="id" width="180" ellipsis tooltip />
          <a-table-column title="系统账号" data-index="userAccount" />
          <a-table-column title="姓名" data-index="realName">
            <template #cell="{ record }">
              {{ record.realName || '--' }}
            </template>
          </a-table-column>
          <a-table-column title="手机号" data-index="phone">
            <template #cell="{ record }">
              {{ record.phone || '--' }}
            </template>
          </a-table-column>
          <a-table-column title="系统角色" data-index="roleType">
            <template #cell="{ record }">
              <a-tag :color="getRoleColor(record.roleType)">
                {{ getRoleText(record.roleType) }}
              </a-tag>
            </template>
          </a-table-column>
          <a-table-column title="创建时间" data-index="createTime" width="180" />
          <a-table-column title="操作" align="center" fixed="right" width="150">
            <template #cell="{ record }">
              <a-space>
                <a-button type="text" size="small" @click="openEditModal(record)">
                  编辑
                </a-button>
                <a-popconfirm content="确定要删除该用户吗？此操作不可恢复！" type="error" @ok="handleDelete(record)">
                  <a-button type="text" status="danger" size="small" :disabled="record.roleType === 2">
                    删除
                  </a-button>
                </a-popconfirm>
              </a-space>
            </template>
          </a-table-column>
        </template>
      </a-table>
    </a-card>

    <a-modal v-model:visible="modalVisible" :title="modalTitle" @ok="handleSubmit" :ok-loading="submitLoading">
      <a-alert type="info" style="margin-bottom: 20px" v-if="!form.id">
        提示：新创建的用户默认初始登录密码为 <strong>12345678</strong>，请提醒用户登录后及时修改。
      </a-alert>

      <a-form :model="form" layout="vertical">
        <a-form-item field="userAccount" label="系统账号" required tooltip="登录使用的账号名，建议使用英文或拼音">
          <a-input v-model="form.userAccount" placeholder="请输入系统账号" :disabled="!!form.id" />
        </a-form-item>
        <a-form-item field="realName" label="真实姓名">
          <a-input v-model="form.realName" placeholder="请输入用户真实姓名" />
        </a-form-item>
        <a-form-item field="phone" label="联系手机号">
          <a-input v-model="form.phone" placeholder="请输入11位手机号" />
        </a-form-item>
        <a-form-item field="roleType" label="用户角色" required>
          <a-select v-model="form.roleType" placeholder="请分配系统角色">
            <a-option :value="0">普通客户</a-option>
            <a-option :value="1">快递员</a-option>
            <a-option :value="2">管理员</a-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { Message } from '@arco-design/web-vue';
import { IconSearch, IconPlus } from '@arco-design/web-vue/es/icon';
import API from '@/api';

// --- 状态变量 ---
const loading = ref(false);
const submitLoading = ref(false);
const dataList = ref([]);

const searchParams = reactive({
  userAccount: '',
  realName: '',
  phone: '',
  roleType: undefined,
  current: 1,
  pageSize: 10
});

const pagination = reactive({
  total: 0,
  current: 1,
  pageSize: 10,
  showTotal: true
});

// 弹窗表单状态
const modalVisible = ref(false);
const modalTitle = ref('新增用户');
const form = reactive({
  id: undefined,
  userAccount: '',
  realName: '',
  phone: '',
  roleType: 0
});

// --- 字典映射 ---
const getRoleText = (roleType: number) => {
  const map: Record<number, string> = { 0: '普通客户', 1: '快递员', 2: '管理员' };
  return map[roleType] || '未知';
};
const getRoleColor = (roleType: number) => {
  const map: Record<number, string> = { 0: 'blue', 1: 'orange', 2: 'red' };
  return map[roleType] || 'gray';
};

// --- 核心方法 ---

/** 加载表格数据 */
const loadData = async () => {
  loading.value = true;
  try {
    // 调用后端的 /user/list/page 接口
    const res: any = await API.listUserByPageAdmin(searchParams);
    dataList.value = res.records;
    pagination.total = res.total;
  } catch (e) {
    console.error("加载用户列表失败", e);
  } finally {
    loading.value = false;
  }
};

/** 重置搜索 */
const resetSearch = () => {
  searchParams.userAccount = '';
  searchParams.realName = '';
  searchParams.phone = '';
  searchParams.roleType = undefined;
  searchParams.current = 1;
  loadData();
};

/** 分页切换 */
const onPageChange = (current: number) => {
  searchParams.current = current;
  pagination.current = current;
  loadData();
};

/** 打开新增弹窗 */
const openAddModal = () => {
  modalTitle.value = '新增用户';
  form.id = undefined;
  form.userAccount = '';
  form.realName = '';
  form.phone = '';
  form.roleType = 0;
  modalVisible.value = true;
};

/** 打开编辑弹窗 */
const openEditModal = (record: any) => {
  modalTitle.value = '编辑用户';
  form.id = record.id;
  form.userAccount = record.userAccount;
  form.realName = record.realName;
  form.phone = record.phone;
  form.roleType = record.roleType;
  modalVisible.value = true;
};

/** 提交表单 (新增或更新) */
const handleSubmit = async () => {
  if (!form.userAccount || form.roleType === undefined) {
    Message.warning("请填写完整的必填信息");
    return;
  }
  submitLoading.value = true;
  try {
    if (form.id) {
      // 更新操作
      await API.updateUser(form);
      Message.success("用户信息更新成功");
    } else {
      // 新增操作
      await API.addUser(form);
      Message.success("用户创建成功");
    }
    modalVisible.value = false;
    loadData(); // 刷新表格
  } catch (e) {
    // 错误在全局拦截器已处理
  } finally {
    submitLoading.value = false;
  }
};

/** 删除用户 */
const handleDelete = async (record: any) => {
  try {
    await API.deleteUser({ id: record.id });
    Message.success("用户已删除");
    loadData();
  } catch (e) {
    console.error(e);
  }
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
#userManageView {
  padding: 24px;
  background-color: #f2f3f5;
  min-height: calc(100vh - 64px);
}
.shadow-card {
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
  border-radius: 8px;
}
</style>