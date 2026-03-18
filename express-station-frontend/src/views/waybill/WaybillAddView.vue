<template>
  <div id="waybillAddView">
    <a-card title="创建运单" :bordered="false">
      <a-form :model="form" layout="vertical" style="max-width: 860px; margin: 0 auto">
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
              <a-textarea v-model="form.senderAddress" placeholder="请输入寄件人详细地址" />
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
              <a-textarea v-model="form.receiverAddress" placeholder="请输入收件人详细地址" />
            </a-form-item>
          </a-col>
        </a-row>

        <a-divider orientation="left">包裹信息</a-divider>
        <a-form-item field="weight" label="重量 (kg)">
          <a-input-number v-model="form.weight" :min="0.1" :step="0.1" style="width: 200px" />
        </a-form-item>
        <a-form-item label="揽件凭证">
          <div class="upload-row">
            <input type="file" @change="handleFileChange" />
            <a-button type="outline" :loading="uploading" @click="uploadProof">点击上传</a-button>
          </div>
          <a-typography-text v-if="form.pickupProofUrl" type="success">已上传凭证：{{ form.pickupProofUrl }}</a-typography-text>
        </a-form-item>

        <a-form-item>
          <a-button type="primary" size="large" :loading="loading" @click="handleSubmit">提交运单</a-button>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { useStore } from "vuex";
import { Message, Modal } from "@arco-design/web-vue";
import API from "@/api";

const store = useStore();
const loading = ref(false);
const uploading = ref(false);
const selectedFile = ref<File | null>(null);

const form = reactive({
  senderName: "",
  senderPhone: "",
  senderAddress: "",
  receiverName: "",
  receiverPhone: "",
  receiverAddress: "",
  weight: 1.0,
  pickupProofUrl: "",
});

onMounted(() => {
  const loginUser = store.state.user.loginUser;
  if (loginUser && loginUser.roleType !== -1) {
    // 默认将当前登录快递员/网点人员的信息填入寄件人
    form.senderName = loginUser.realName || loginUser.userAccount;
    form.senderPhone = loginUser.phone || "";
    form.senderAddress = loginUser.branchName || "";
  }
});

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  selectedFile.value = target.files?.[0] || null;
};

const uploadProof = async () => {
  if (!selectedFile.value) {
    Message.warning("请先选择要上传的文件");
    return;
  }
  uploading.value = true;
  try {
    form.pickupProofUrl = await API.uploadFile(selectedFile.value, "waybill_proof");
    Message.success("凭证上传成功");
  } finally {
    uploading.value = false;
  }
};

const handleSubmit = async () => {
  if (!form.receiverName || !form.receiverPhone || !form.receiverAddress) {
    Message.warning("请完整填写收件人必填信息");
    return;
  }
  loading.value = true;
  try {
    const trackingNo = await API.addWaybill(form);
    Modal.success({
      title: "提交成功",
      content: `成功创建运单，系统生成的运单号为：${trackingNo}`,
    });
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
#waybillAddView {
  padding: 24px;
}

.upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}
</style>