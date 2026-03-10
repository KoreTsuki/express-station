<template>
  <div id="userProfileView">
    <a-card title="个人中心" class="profile-card">
      <template #extra>
        <a-button type="primary" @click="toggleEdit" v-if="!isEditing">
          <template #icon><icon-edit /></template>
          修改信息
        </a-button>
        <a-space v-else>
          <a-button @click="cancelEdit">取消</a-button>
          <a-button type="primary" status="success" @click="saveProfile" :loading="loading">
            保存修改
          </a-button>
        </a-space>
      </template>

      <a-form :model="form" layout="vertical" style="max-width: 500px; margin: 0 auto; padding-top: 20px;">
        <a-form-item label="系统账号" tooltip="账号不可修改">
          <a-input v-model="form.userAccount" disabled />
        </a-form-item>

        <a-form-item label="角色身份">
          <a-tag :color="getRoleColor(form.roleType)" size="large">
            {{ getRoleText(form.roleType) }}
          </a-tag>
        </a-form-item>

        <a-form-item field="realName" label="真实姓名">
          <a-input
              v-model="form.realName"
              :disabled="!isEditing"
              placeholder="请输入您的姓名"
              allow-clear
          />
        </a-form-item>

        <a-form-item field="phone" label="联系电话">
          <a-input
              v-model="form.phone"
              :disabled="!isEditing"
              placeholder="请输入您的手机号码"
              allow-clear
          />
        </a-form-item>

      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useStore } from 'vuex';
import { Message } from '@arco-design/web-vue';
import { IconEdit } from '@arco-design/web-vue/es/icon';
import API from '@/api';

const store = useStore();
const isEditing = ref(false);
const loading = ref(false);

// 表单数据
const form = reactive({
  id: undefined,
  userAccount: '',
  roleType: -1,
  realName: '',
  phone: '',
});

/**
 * 初始化表单数据（从 Vuex 状态中读取当前登录用户）
 */
const initForm = () => {
  const loginUser = store.state.user.loginUser;
  if (loginUser) {
    form.id = loginUser.id;
    form.userAccount = loginUser.userAccount;
    form.roleType = loginUser.roleType;
    form.realName = loginUser.realName || '';
    form.phone = loginUser.phone || '';
  }
};

/**
 * 角色枚举转文字
 */
const getRoleText = (roleType: number) => {
  if (roleType === 0) return '普通客户';
  if (roleType === 1) return '快递员';
  if (roleType === 2) return '系统管理员';
  return '未登录/未知';
};

/**
 * 角色枚举转标签颜色
 */
const getRoleColor = (roleType: number) => {
  if (roleType === 0) return 'blue';
  if (roleType === 1) return 'orange';
  if (roleType === 2) return 'red';
  return 'gray';
};

/**
 * 开启编辑模式
 */
const toggleEdit = () => {
  isEditing.value = true;
};

/**
 * 取消编辑，还原数据
 */
const cancelEdit = () => {
  initForm();
  isEditing.value = false;
};

/**
 * 保存修改
 */
const saveProfile = async () => {
  loading.value = true;
  try {
    // 调用更新自身信息的接口
    await API.updateMyUser({
      id: form.id,
      realName: form.realName,
      phone: form.phone,
    });

    Message.success('个人信息更新成功');
    isEditing.value = false;

    await store.dispatch('user/getLoginUser');

  } catch (e) {
    // 错误在 API 拦截器已处理
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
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