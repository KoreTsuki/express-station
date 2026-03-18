<template>
  <div id="waybillAddView">
    <a-card title="创建运单" :bordered="false">
      <a-form :model="form" layout="vertical" style="max-width: 860px; margin: 0 auto">
        <a-row :gutter="24">
          <a-col :span="12">
            <a-divider orientation="left">发件人信息</a-divider>
            <a-form-item field="senderName" label="姓名">
              <a-input v-model="form.senderName" placeholder="请输入发件人姓名" />
            </a-form-item>
            <a-form-item field="senderPhone" label="电话">
              <a-input v-model="form.senderPhone" placeholder="请输入发件人电话" />
            </a-form-item>
            <a-form-item field="senderAddress" label="详细地址">
              <a-textarea v-model="form.senderAddress" placeholder="请输入发件人详细地址" />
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
            <a-form-item field="receiverAreaId" label="派送区域" required>
              <a-select v-model="form.receiverAreaId" placeholder="请选择派送区域" @change="handleAreaChange">
                <a-option v-for="item in areaList" :key="item.id" :value="item.id">{{ item.areaName }}</a-option>
              </a-select>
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
const areaList = ref<any[]>([]);

const form = reactive({
  senderName: "",
  senderPhone: "",
  senderAddress: "",
  receiverName: "",
  receiverPhone: "",
  receiverAddress: "",
  receiverAreaId: undefined as number | undefined,
  receiverAreaName: "",
  weight: 1.0,
  pickupProofUrl: "",
});

onMounted(async () => {
  areaList.value = await API.listDispatchAreas();
  const loginUser = store.state.user.loginUser;
  if (loginUser && loginUser.roleType !== -1) {
    form.senderName = loginUser.realName || loginUser.userAccount;
    form.senderPhone = loginUser.phone || "";
    form.senderAddress = loginUser.branchName || "";
  }
});

const handleAreaChange = (value: number) => {
  const target = areaList.value.find((item) => item.id === value);
  form.receiverAreaName = target?.areaName || "";
};

const handleSubmit = async () => {
  if (!form.receiverName || !form.receiverPhone || !form.receiverAddress || !form.receiverAreaId) {
    Message.warning("请完整填写标红的必填收件人信息及区域");
    return;
  }
  loading.value = true;
  try {
    const trackingNo = await API.addWaybill(form);
    Modal.success({
      title: "创建成功",
      content: `运单创建成功！运单号为：${trackingNo}`,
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
</style>