<template>
  <div id="customerServiceView">
    <a-card title="客服与工单中心" class="shadow-card" :bordered="false">
      <a-row style="margin-bottom: 20px" justify="space-between">
        <a-col :span="18">
          <a-form :model="searchParams" layout="inline">
            <a-form-item field="bizType" label="工单类型">
              <a-select v-model="searchParams.bizType" placeholder="全部类型" allow-clear style="width: 150px">
                <a-option :value="1">投诉</a-option>
                <a-option :value="2">评价</a-option>
                <a-option :value="3">留言/预约</a-option>
              </a-select>
            </a-form-item>
            <a-form-item field="status" label="处理状态">
              <a-select v-model="searchParams.status" placeholder="全部状态" allow-clear style="width: 120px">
                <a-option :value="0">待处理</a-option>
                <a-option :value="1">已处理</a-option>
              </a-select>
            </a-form-item>
            <a-form-item field="trackingNo" label="关联运单">
              <a-input v-model="searchParams.trackingNo" placeholder="输入运单号" allow-clear style="width: 200px" />
            </a-form-item>
            <a-form-item>
              <a-button type="primary" @click="loadData">查询</a-button>
            </a-form-item>
          </a-form>
        </a-col>
        <a-col :span="6" style="text-align: right">
          <a-button type="primary" status="success" @click="openAddModal">
            <template #icon><icon-plus /></template> 提交新工单
          </a-button>
        </a-col>
      </a-row>

      <a-table :data="dataList" :loading="loading" :pagination="pagination" @page-change="onPageChange">
        <template #columns>
          <a-table-column title="类型" data-index="bizType" width="120">
            <template #cell="{ record }">
              <a-tag :color="getBizTypeColor(record.bizType)">{{ getBizTypeText(record.bizType) }}</a-tag>
            </template>
          </a-table-column>
          <a-table-column title="关联运单" data-index="trackingNo" width="180">
            <template #cell="{ record }">
              {{ record.trackingNo || '--' }}
            </template>
          </a-table-column>
          <a-table-column title="星级评分" width="150">
            <template #cell="{ record }">
              <a-rate v-if="record.bizType === 2" :model-value="record.rating" readonly disabled size="small" />
              <span v-else style="color: #c9cdd4">--</span>
            </template>
          </a-table-column>
          <a-table-column title="提交内容" data-index="content" ellipsis tooltip />
          <a-table-column title="提交时间" data-index="createTime" width="180" />
          <a-table-column title="状态" data-index="status" width="100">
            <template #cell="{ record }">
              <a-tag :color="record.status === 1 ? 'green' : 'orange'">
                {{ record.status === 1 ? '已处理' : '待处理' }}
              </a-tag>
            </template>
          </a-table-column>
          <a-table-column title="操作" align="center" fixed="right" width="200">
            <template #cell="{ record }">
              <a-space>
                <a-button type="text" @click="openDetailModal(record)">查看详情</a-button>
                <a-button
                    v-if="checkAccess(loginUser, ACCESS_ENUM.ADMIN) && record.status === 0"
                    type="text"
                    status="warning"
                    @click="openReplyModal(record)"
                >
                  去回复
                </a-button>
              </a-space>
            </template>
          </a-table-column>
        </template>
      </a-table>
    </a-card>

    <a-modal v-model:visible="addModalVisible" title="提交新工单" @ok="handleAddSubmit" :ok-loading="submitLoading">
      <a-form :model="addForm" layout="vertical">
        <a-form-item field="bizType" label="工单类型" required>
          <a-select v-model="addForm.bizType" placeholder="请选择类型">
            <a-option :value="1">投诉</a-option>
            <a-option :value="2">评价</a-option>
            <a-option :value="3">留言/预约</a-option>
          </a-select>
        </a-form-item>

        <a-form-item v-if="addForm.bizType === 2" field="rating" label="星级打分" required>
          <a-rate v-model="addForm.rating" :allow-half="false" />
        </a-form-item>

        <a-form-item field="trackingNo" label="关联运单号 (选填)">
          <a-input v-model="addForm.trackingNo" placeholder="如有相关运单，请填写运单号" />
        </a-form-item>
        <a-form-item field="content" label="详情描述" required>
          <a-textarea v-model="addForm.content" placeholder="请详细描述您的问题、建议或评价内容..." :auto-size="{ minRows: 4 }" />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal v-model:visible="detailModalVisible" title="工单详情" :footer="false">
      <div v-if="currentTicket">
        <h4 style="margin-top: 0">【客户提交】</h4>
        <div style="background: #f2f3f5; padding: 12px; border-radius: 4px; color: #4e5969">
          <div v-if="currentTicket.bizType === 2" style="margin-bottom: 8px">
            <strong>客户评分：</strong> <a-rate :model-value="currentTicket.rating" readonly size="small" />
          </div>
          <div>{{ currentTicket.content }}</div>
        </div>
        <div style="text-align: right; font-size: 12px; color: #86909c; margin-top: 8px;">
          提交于：{{ currentTicket.createTime }}
        </div>

        <a-divider />

        <h4>【客服回复】</h4>
        <div v-if="currentTicket.status === 1" style="background: #e8f3ff; padding: 12px; border-radius: 4px; color: #165dff">
          {{ currentTicket.replyContent }}
        </div>
        <a-empty v-else description="客服正在处理中，请耐心等待..." />
      </div>
    </a-modal>

    <a-modal v-model:visible="replyModalVisible" title="回复客户工单" @ok="handleReplySubmit" :ok-loading="submitLoading">
      <a-form :model="replyForm" layout="vertical">
        <a-form-item label="客户问题">
          <div style="background: #f2f3f5; padding: 10px; border-radius: 4px; width: 100%">
            <div v-if="currentTicket?.bizType === 2" style="margin-bottom: 8px">
              <strong>客户评分：</strong> <a-rate :model-value="currentTicket?.rating" readonly size="small" />
            </div>
            <div>{{ currentTicket?.content }}</div>
          </div>
        </a-form-item>
        <a-form-item field="replyContent" label="回复内容" required>
          <a-textarea v-model="replyForm.replyContent" placeholder="请输入回复客户的内容..." :auto-size="{ minRows: 4 }" />
        </a-form-item>
      </a-form>
    </a-modal>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useStore } from 'vuex';
import { Message } from '@arco-design/web-vue';
import { IconPlus } from '@arco-design/web-vue/es/icon';
import API from '@/api';
import ACCESS_ENUM from "@/access/accessEnum";
import checkAccess from "@/access/checkAccess";

const store = useStore();
const loginUser = computed(() => store.state.user.loginUser);

// 表格与查询状态
const loading = ref(false);
const submitLoading = ref(false);
const dataList = ref([]);
const pagination = reactive({ total: 0, current: 1, pageSize: 10, showTotal: true });
const searchParams = reactive({ bizType: undefined, status: undefined, trackingNo: '', current: 1, pageSize: 10 });

// 弹窗状态控制
const addModalVisible = ref(false);
const detailModalVisible = ref(false);
const replyModalVisible = ref(false);
const currentTicket = ref<any>(null);

// 表单数据 (包含后端的 rating 参数)
const addForm = reactive({ bizType: undefined, trackingNo: '', content: '', rating: 5 });
const replyForm = reactive({ id: undefined, replyContent: '' });

// --- 字典映射 ---
const getBizTypeText = (type: number) => {
  const map: Record<number, string> = { 1: '投诉', 2: '评价', 3: '留言/预约' };
  return map[type] || '未知';
};
const getBizTypeColor = (type: number) => {
  const map: Record<number, string> = { 1: 'red', 2: 'orange', 3: 'blue' };
  return map[type] || 'gray';
};

// --- 核心方法 ---

/** 加载数据 */
const loadData = async () => {
  loading.value = true;
  try {
    const res: any = await API.listTicketByPage(searchParams);
    dataList.value = res.records;
    pagination.total = res.total;
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

const onPageChange = (current: number) => {
  searchParams.current = current;
  loadData();
};

/** 提交新工单 */
const openAddModal = () => {
  addForm.bizType = undefined;
  addForm.trackingNo = '';
  addForm.content = '';
  addForm.rating = 5; // 默认给5星
  addModalVisible.value = true;
};

const handleAddSubmit = async () => {
  if (!addForm.bizType || !addForm.content) {
    Message.warning("请填写工单类型和详细内容");
    return;
  }
  // 校验如果是评价类型，必须有评分
  if (addForm.bizType === 2 && !addForm.rating) {
    Message.warning("请为本次服务打分");
    return;
  }

  submitLoading.value = true;
  try {
    // 构造请求体，只有评价类型才传 rating
    const requestData = {
      ...addForm,
      rating: addForm.bizType === 2 ? addForm.rating : undefined
    };
    await API.addTicket(requestData);
    Message.success("提交成功，请耐心等待回复");
    addModalVisible.value = false;
    loadData();
  } catch (e) {
    //
  } finally {
    submitLoading.value = false;
  }
};

/** 查看详情 */
const openDetailModal = (record: any) => {
  currentTicket.value = record;
  detailModalVisible.value = true;
};

/** 管理员回复工单 */
const openReplyModal = (record: any) => {
  currentTicket.value = record;
  replyForm.id = record.id;
  replyForm.replyContent = '';
  replyModalVisible.value = true;
};

const handleReplySubmit = async () => {
  if (!replyForm.replyContent) {
    Message.warning("请输入回复内容");
    return;
  }
  submitLoading.value = true;
  try {
    await API.replyTicket(replyForm);
    Message.success("回复成功");
    replyModalVisible.value = false;
    loadData();
  } catch (e) {
    //
  } finally {
    submitLoading.value = false;
  }
};

onMounted(() => loadData());
</script>

<style scoped>
#customerServiceView {
  padding: 24px;
  background-color: #f2f3f5;
  min-height: calc(100vh - 64px);
}
.shadow-card {
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
  border-radius: 8px;
}
</style>