<template>
  <div class="register-container">
    <h2 style="margin-bottom: 24px; text-align: center">账号注册</h2>
    <a-form
        :model="form"
        @submit="handleSubmit"
        layout="vertical"
        style="width: 360px;"
    >
      <a-form-item field="userAccount" label="账号">
        <a-input v-model="form.userAccount" placeholder="请输入至少4位账号" size="large" />
      </a-form-item>
      <a-form-item field="userPassword" label="密码">
        <a-input-password v-model="form.userPassword" placeholder="请输入至少8位密码" size="large" />
      </a-form-item>
      <a-form-item field="checkPassword" label="确认密码">
        <a-input-password v-model="form.checkPassword" placeholder="请再次输入密码" size="large" />
      </a-form-item>
      <a-form-item field="phone" label="手机号码">
        <a-input v-model="form.phone" placeholder="请输入11位手机号码" size="large" />
      </a-form-item>
      <a-form-item field="roleType" label="注册身份">
        <a-radio-group v-model="form.roleType">
          <a-radio :value="0">普通客户</a-radio>
          <a-radio :value="1">快递员</a-radio>
        </a-radio-group>
      </a-form-item>

      <a-form-item>
        <a-button type="primary" html-type="submit" size="large" long>
          注册
        </a-button>
      </a-form-item>

      <div style="text-align: right">
        已有账号？<a-link @click="router.push('/user/login')">返回登录</a-link>
      </div>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { reactive } from "vue";
import { useRouter } from "vue-router";
import { Message } from "@arco-design/web-vue";
import API from "@/api";

const router = useRouter();
const form = reactive({
  userAccount: "",
  userPassword: "",
  checkPassword: "",
  phone: "",
  roleType: 0, // 默认客户
});

const handleSubmit = async () => {
  if (form.userPassword !== form.checkPassword) {
    Message.error("两次输入的密码不一致");
    return;
  }

  try {
    await API.userRegister(form);
    Message.success("注册成功！请登录");
    router.push({ path: "/user/login", replace: true });
  } catch (error) {
    console.error("注册异常", error);
  }
};
</script>

<style scoped>
.register-container {
  background: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}
</style>