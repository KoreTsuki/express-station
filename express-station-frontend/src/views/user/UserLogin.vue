<template>
  <div class="login-container">
    <h2 style="margin-bottom: 24px; text-align: center">用户登录</h2>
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
        <a-input-password v-model="form.userPassword" placeholder="请输入密码" size="large" />
      </a-form-item>

      <a-form-item>
        <a-button type="primary" html-type="submit" size="large" long>
          登录
        </a-button>
      </a-form-item>

      <div style="text-align: right">
        没有账号？<a-link @click="router.push('/user/register')">立即注册</a-link>
      </div>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { reactive } from "vue";
import { useRouter } from "vue-router";
import { Message } from "@arco-design/web-vue";
import API from "@/api"; // 引入你封装的 Axios 文件

const router = useRouter();
const form = reactive({
  userAccount: "",
  userPassword: "",
});

const handleSubmit = async () => {
  if (!form.userAccount || !form.userPassword) {
    Message.warning("请填写完整的账号和密码");
    return;
  }

  try {
    const res = await API.userLogin(form);
    Message.success("登录成功，欢迎回来 " + (res.realName || res.userAccount));

    localStorage.setItem("loginUser", JSON.stringify(res));

    router.push({ path: "/", replace: true });
  } catch (error) {
    console.error("登录异常", error);
  }
};
</script>

<style scoped>
.login-container {
  background: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}
</style>