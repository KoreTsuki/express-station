<template>
  <div id="waybillAddView">
    <a-card title="在线下单" :bordered="false">
      <a-form :model="form" @submit="handleSubmit" layout="vertical" style="max-width: 800px; margin: 0 auto">
        <a-row :gutter="24">
          <a-col :span="12">
            <a-divider orientation="left">寄件人信息</a-divider>
            <a-form-item field="senderName" label="姓名">
              <a-input v-model="form.senderName" placeholder="请输入寄件人姓名" />
            </a-form-item>
            <a-form-item field="senderPhone" label="电话">
              <a-input v-model="form.senderPhone" placeholder="请输入寄件人电话" />
            </a-form-item>
            <a-form-item field="senderAddress" label="详细地址">
              <a-textarea v-model="form.senderAddress" placeholder="请输入寄件详细地址" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-divider orientation="left">收件人信息</a-divider>
            <a-form-item field="receiverName" label="姓名" required>
              <a-input v-model="form.receiverName" placeholder="请输入收件人姓名" />
            </a-form-item>
            <a-form-item field="receiverPhone" label="电话" required>
              <a-input v-model="form.receiverPhone" placeholder="请输入收件人电话" />
            </a-form-item>
            <a-form-item field="receiverAddress" label="详细地址" required>
              <a-textarea v-model="form.receiverAddress" placeholder="请输入收件详细地址" />
            </a-form-item>
          </a-col>
        </a-row>

        <a-divider orientation="left">物品信息</a-divider>
        <a-form-item field="weight" label="预估重量 (kg)">
          <a-input-number v-model="form.weight" :min="0.1" :step="0.1" style="width: 200px" />
        </a-form-item>

        <a-form-item>
          <a-button type="primary" html-type="submit" size="large" :loading="loading" style="width: 150px">
            立即下单
          </a-button>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from "vue";
import { useStore } from "vuex";
import { Message, Modal } from "@arco-design/web-vue";
import API from "@/api";

const store = useStore();
const loading = ref(false);

const form = reactive({
  senderName: "",
  senderPhone: "",
  senderAddress: "",
  receiverName: "",
  receiverPhone: "",
  receiverAddress: "",
  weight: 1.0,
});

// 初始化时自动填充当前登录用户信息
onMounted(() => {
  const loginUser = store.state.user.loginUser;
  if (loginUser && loginUser.userAccount !== "未登录") {
    form.senderName = loginUser.realName || loginUser.userAccount;
    form.senderPhone = loginUser.phone || "";
  }
});

const handleSubmit = async () => {
  loading.value = true;
  try {
    const trackingNo = await API.addWaybill(form);
    Modal.success({
      title: '下单成功',
      content: `您的单号为：${trackingNo}，请等待快递员揽收。`,
      onOk: () => { form.receiverName = ""; form.receiverPhone = ""; form.receiverAddress = ""; }
    });
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};
</script>