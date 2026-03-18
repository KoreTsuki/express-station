<template>
  <div id="userProfileView">
    <a-card title="个人资料" class="profile-card">
      <template #extra>
        <a-button v-if="!isEditing" type="primary" @click="toggleEdit">
          <template #icon><icon-edit /></template>
          编辑资料
        </a-button>
        <a-space v-else>
          <a-button @click="cancelEdit">取消</a-button>
          <a-button type="primary" status="success" @click="saveProfile" :loading="loading">
            保存修改
          </a-button>
        </a-space>
      </template>

      <a-form :model="form" layout="vertical" style="max-width: 500px; margin: 0 auto; padding-top: 20px;">
        <a-form-item label="登录账号" tooltip="账号不可修改">
          <a-input v-model="form.userAccount" disabled />
        </a-form-item>

        <a-form-item label="用户角色">
          <a-tag :color="getRoleColor(form.roleType)" size="large">
            {{ getRoleText(form.roleType) }}
          </a-tag>
        </a-form-item>

        <a-form-item field="realName" label="真实姓名">
          <a-input v-model="form.realName" :disabled="!isEditing" placeholder="请输入真实姓名" allow-clear />
        </a-form-item>

        <a-form-item field="phone" label="手机号码">
          <a-input v-model="form.phone" :disabled="!isEditing" placeholder="请输入手机号码" allow-clear />
        </a-form-item>

        <a-form-item v-if="form.roleType === 1" field="areaId" label="派送区域">
          <a-select v-model="form.areaId" :disabled="!isEditing" allow-clear placeholder="请选择派送区域">
            <a-option v-for="item in areaList" :key="item.id" :value="item.id">{{ item.areaName }}</a-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { useStore } from 'vuex';
import { Message } from '@arco-design/web-vue';
import { IconEdit } from '@arco-design/web-vue/es/icon';
import API from '@/api';

const store = useStore();
const isEditing = ref(false);
const loading = ref(false);
const areaList = ref<any[]>([]);

const form = reactive<any>({
  id: undefined,
  userAccount: '',
  roleType: -1,
  realName: '',
  phone: '',
  areaId: undefined,
});

const initForm = () => {
  const loginUser = store.state.user.loginUser;
  if (loginUser) {
    form.id = loginUser.id;
    form.userAccount = loginUser.userAccount;
    form.roleType = loginUser.roleType;
    form.realName = loginUser.realName || '';
    form.phone = loginUser.phone || '';
    form.areaId = loginUser.areaId;
  }
};

const getRoleText = (roleType: number) => {
  if (roleType === 0) return '普通用户';
  if (roleType === 1) return '快递员';
  if (roleType === 2) return '管理员';
  return '未知';
};

const getRoleColor = (roleType: number) => {
  if (roleType === 0) return 'blue';
  if (roleType === 1) return 'orange';
  if (roleType === 2) return 'red';
  return 'gray';
};

const toggleEdit = () => {
  isEditing.value = true;
};

const cancelEdit = () => {
  initForm();
  isEditing.value = false;
};

const saveProfile = async () => {
  loading.value = true;
  try {
    await API.updateMyUser({
      id: form.id,
      realName: form.realName,
      phone: form.phone,
      areaId: form.areaId,
    });
    Message.success('个人资料更新成功');
    isEditing.value = false;
    await store.dispatch('user/getLoginUser');
  } finally {
    loading.value = false;
  }
};

onMounted(async () => {
  areaList.value = await API.listDispatchAreas();
  initForm();
});
</script>

<style scoped>
#userProfileView {
  padding: 24px;
  background-color: #f2f3f5;
  min-height: calc(100vh - 64px);
}
.profile-card {
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
  border-radius: 8px;
  max-width: 800px;
  margin: 0 auto;
}
</style>