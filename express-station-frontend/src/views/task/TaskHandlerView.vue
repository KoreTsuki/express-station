<template>
  <div id="taskHandlerView">
    <a-card title="任务处理">
      <a-tabs default-active-key="pending" @change="handleTabChange">
        <a-tab-pane key="pending" title="待处理任务">
          <a-list :data="pendingTasks" :loading="loading" :bordered="false">
            <template #item="{ item }">
                <a-list-item class="task-item">
                <a-list-item-meta :title="`${item.trackingNo} / ${item.taskType === 1 ? '取件' : '派件'}`" :description="item.remark || '暂无备注'" />
                <template #actions>
                  <div class="action-panel">
                    <a-tag v-if="isTaskTimeout(item)" color="red">已超时</a-tag>
                    <div class="upload-row">
                      <input type="file" @change="(event) => handleFileSelect(event, item.id)" />
                      <a-button size="small" :loading="uploadingTaskId === item.id" @click="uploadTaskProof(item.id)">上传凭证</a-button>
                    </div>
                    <a-image
                      v-if="isImageUrl(item.proofUrl)"
                      :src="resolveFileUrl(item.proofUrl)"
                      width="48"
                      height="48"
                      fit="cover"
                      preview
                    />
                    <a-button type="primary" size="small" @click="openCompleteModal(item)">完成任务</a-button>
                    <a-button size="small" status="danger" @click="openAbnormalModal(item)">标记异常</a-button>
                  </div>
                </template>
              </a-list-item>
            </template>
          </a-list>
        </a-tab-pane>

        <a-tab-pane key="history" title="历史任务">
          <a-table :data="historyTasks" :loading="loading" :pagination="pagination" @page-change="onPageChange">
            <template #columns>
              <a-table-column title="快递单号" data-index="trackingNo" />
              <a-table-column title="任务类型">
                <template #cell="{ record }">{{ record.taskType === 1 ? '取件' : '派件' }}</template>
              </a-table-column>
              <a-table-column title="状态">
                <template #cell="{ record }">
                  <a-tag :color="record.status === 1 ? 'green' : 'red'">{{ record.status === 1 ? '已完成' : '异常' }}</a-tag>
                </template>
              </a-table-column>
              <a-table-column title="凭证图片">
                <template #cell="{ record }">
                  <a-image
                    v-if="isImageUrl(record.proofUrl)"
                    :src="resolveFileUrl(record.proofUrl)"
                    width="56"
                    height="56"
                    fit="cover"
                    preview
                  />
                  <a-link v-else-if="record.proofUrl" :href="resolveFileUrl(record.proofUrl)" target="_blank">
                    查看文件
                  </a-link>
                  <span v-else>--</span>
                </template>
              </a-table-column>
              <a-table-column title="时效状态">
                <template #cell="{ record }">{{ isTaskTimeout(record) ? '已超时' : '正常' }}</template>
              </a-table-column>
            </template>
          </a-table>
        </a-tab-pane>

        <a-tab-pane v-if="isAdmin" key="problem" title="问题件管理">
          <a-table :data="problemTasks" :loading="loading" :pagination="false">
            <template #columns>
              <a-table-column title="快递单号" data-index="trackingNo" />
              <a-table-column title="问题类型" data-index="problemType" />
              <a-table-column title="问题描述" data-index="problemDescription" />
              <a-table-column title="处理状态">
                <template #cell="{ record }">
                  <a-tag>{{ problemStatusMap[record.problemStatus] || '未知' }}</a-tag>
                </template>
              </a-table-column>
              <a-table-column title="操作">
                <template #cell="{ record }">
                  <a-button type="text" @click="openHandleProblemModal(record)">处理</a-button>
                </template>
              </a-table-column>
            </template>
          </a-table>
        </a-tab-pane>
      </a-tabs>
    </a-card>

    <a-modal v-model:visible="modalVisible" :title="modalTitle" @ok="handleTaskAction">
      <a-form :model="actionForm" layout="vertical">
        <a-form-item label="凭证图片">
          <div class="proof-upload-panel">
            <input type="file" @change="handleActionFileSelect" />
            <a-button :loading="actionUploading" @click="uploadActionProof">上传凭证</a-button>
          </div>
          <a-image
            v-if="isImageUrl(actionForm.proofUrl)"
            class="proof-preview"
            :src="resolveFileUrl(actionForm.proofUrl)"
            width="88"
            height="88"
            fit="cover"
            preview
          />
          <a-link v-else-if="actionForm.proofUrl" :href="resolveFileUrl(actionForm.proofUrl)" target="_blank">
            查看已上传文件
          </a-link>
          <a-input v-model="actionForm.proofUrl" placeholder="也可直接粘贴凭证链接" style="margin-top: 8px" />
        </a-form-item>
        <a-form-item label="备注说明">
          <a-textarea v-model="actionForm.remark" />
        </a-form-item>
        <a-form-item v-if="actionForm.status === 2" label="问题类型">
          <a-input v-model="actionForm.problemType" placeholder="请输入问题类型，如：破损、丢失" />
        </a-form-item>
        <a-form-item v-if="actionForm.status === 2" label="问题描述">
          <a-textarea v-model="actionForm.problemDescription" />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal v-model:visible="problemVisible" title="处理问题件" @ok="handleProblemSubmit">
      <a-form :model="problemForm" layout="vertical">
        <a-form-item label="处理状态">
          <a-select v-model="problemForm.problemStatus">
            <a-option :value="2">处理中</a-option>
            <a-option :value="3">已解决</a-option>
          </a-select>
        </a-form-item>
        <a-form-item label="处理备注">
          <a-textarea v-model="problemForm.problemHandleRemark" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useStore } from "vuex";
import { Message, Modal } from "@arco-design/web-vue";
import ACCESS_ENUM from "@/access/accessEnum";
import API from "@/api";
import { isImageUrl, resolveFileUrl } from "@/utils/file";

const store = useStore();
const isAdmin = computed(() => store.state.user.loginUser?.roleType === ACCESS_ENUM.ADMIN);

const loading = ref(false);
const pendingTasks = ref<any[]>([]);
const historyTasks = ref<any[]>([]);
const problemTasks = ref<any[]>([]);
const modalVisible = ref(false);
const problemVisible = ref(false);
const modalTitle = ref("");
const currentTask = ref<any>(null);
const selectedFiles = reactive<Record<number, File | null>>({});
const uploadingTaskId = ref<number | null>(null);
const currentTab = ref("pending");
const actionSelectedFile = ref<File | null>(null);
const actionUploading = ref(false);
const remindedTaskIds = ref<number[]>([]);

const pagination = reactive({ total: 0, current: 1, pageSize: 10, showTotal: true });
const actionForm = reactive<any>({ status: 1, remark: "", proofUrl: "", problemType: "", problemDescription: "" });
const problemForm = reactive<any>({ id: undefined, problemStatus: 2, problemHandleRemark: "" });
const problemStatusMap: Record<number, string> = { 1: "待处理", 2: "处理中", 3: "已解决" };
const isTaskTimeout = (task: any) =>
  task?.taskType === 2 &&
  task?.status === 0 &&
  !!task?.expectCompleteTime &&
  new Date(task.expectCompleteTime).getTime() < Date.now();

const remindTimeoutTasks = async (tasks: any[]) => {
  const timeoutTasks = tasks.filter(
    (task) => isTaskTimeout(task) && task.timeoutReminded !== 1 && !remindedTaskIds.value.includes(task.id)
  );
  if (!timeoutTasks.length) {
    return;
  }
  remindedTaskIds.value.push(...timeoutTasks.map((task) => task.id));
  const content = timeoutTasks
    .slice(0, 5)
    .map((task) => `运单 ${task.trackingNo} 已超时，请尽快处理`)
    .join("；");
  Modal.warning({
    title: "超时派件提醒",
    content: timeoutTasks.length > 5 ? `${content}；另有 ${timeoutTasks.length - 5} 条超时任务。` : content,
    hideCancel: true,
  });
  await Promise.all(timeoutTasks.map((task) => API.markTaskTimeoutReminded({ id: task.id })));
  timeoutTasks.forEach((task) => {
    task.timeoutReminded = 1;
  });
};

const loadTasks = async () => {
  loading.value = true;
  try {
    if (currentTab.value === "pending") {
      const res: any = await API.listTaskByPage({ status: 0, current: 1, pageSize: 100 });
      pendingTasks.value = res.records || [];
      await remindTimeoutTasks(pendingTasks.value);
    } else if (currentTab.value === "history") {
      const res: any = await API.listTaskByPage({ status: 1, current: pagination.current, pageSize: pagination.pageSize });
      historyTasks.value = res.records || [];
      pagination.total = res.total || 0;
    } else {
      const res: any = await API.listTaskByPage({ current: 1, pageSize: 100, problemStatus: 1 });
      problemTasks.value = res.records || [];
    }
  } finally {
    loading.value = false;
  }
};

const handleTabChange = (key: string) => {
  currentTab.value = key;
  if (key === "history") {
    pagination.current = 1;
  }
  loadTasks();
};

const onPageChange = (current: number) => {
  pagination.current = current;
  loadTasks();
};

const handleFileSelect = (event: Event, taskId: number) => {
  const target = event.target as HTMLInputElement;
  selectedFiles[taskId] = target.files?.[0] || null;
};

const uploadTaskProof = async (taskId: number) => {
  const file = selectedFiles[taskId];
  if (!file) {
    Message.warning("请先选择文件");
    return;
  }
  uploadingTaskId.value = taskId;
  try {
    const proofUrl = await API.uploadFile(file, "task_proof");
    const task = pendingTasks.value.find((item) => item.id === taskId);
    if (task) {
      task.proofUrl = proofUrl;
    }
    Message.success("凭证上传成功");
  } finally {
    uploadingTaskId.value = null;
  }
};

const handleActionFileSelect = (event: Event) => {
  const target = event.target as HTMLInputElement;
  actionSelectedFile.value = target.files?.[0] || null;
};

const uploadActionProof = async () => {
  if (!actionSelectedFile.value) {
    Message.warning("请先选择文件");
    return;
  }
  actionUploading.value = true;
  try {
    actionForm.proofUrl = await API.uploadFile(actionSelectedFile.value, "task_proof");
    Message.success("凭证上传成功");
  } finally {
    actionUploading.value = false;
  }
};

const openCompleteModal = (task: any) => {
  currentTask.value = task;
  modalTitle.value = task.taskType === 1 ? "确认取件" : "确认派件";
  actionForm.status = 1;
  actionForm.remark = "";
  actionForm.proofUrl = task.proofUrl || "";
  actionForm.problemType = "";
  actionForm.problemDescription = "";
  actionSelectedFile.value = null;
  modalVisible.value = true;
};

const openAbnormalModal = (task: any) => {
  currentTask.value = task;
  modalTitle.value = "上报异常";
  actionForm.status = 2;
  actionForm.remark = "";
  actionForm.proofUrl = task.proofUrl || "";
  actionForm.problemType = "";
  actionForm.problemDescription = "";
  actionSelectedFile.value = null;
  modalVisible.value = true;
};

const handleTaskAction = async () => {
  await API.completeTask({
    id: currentTask.value.id,
    status: actionForm.status,
    remark: actionForm.remark,
    proofUrl: actionForm.proofUrl,
    problemType: actionForm.problemType,
    problemDescription: actionForm.problemDescription,
  });
  Message.success("操作成功");
  modalVisible.value = false;
  loadTasks();
};

const openHandleProblemModal = (task: any) => {
  problemForm.id = task.id;
  problemForm.problemStatus = 2;
  problemForm.problemHandleRemark = "";
  problemVisible.value = true;
};

const handleProblemSubmit = async () => {
  await API.handleTaskProblem(problemForm);
  Message.success("问题件处理状态已更新");
  problemVisible.value = false;
  loadTasks();
};

onMounted(loadTasks);
</script>

<style scoped>
#taskHandlerView {
  padding: 24px;
}

.task-item {
  border-bottom: 1px solid #f2f3f5;
  padding: 16px 0;
}

.action-panel {
  display: flex;
  align-items: center;
  gap: 8px;
}

.upload-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.proof-upload-panel {
  display: flex;
  align-items: center;
  gap: 8px;
}

.proof-preview {
  margin-top: 12px;
}
</style>
