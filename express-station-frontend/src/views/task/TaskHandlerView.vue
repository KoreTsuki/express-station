<template>
  <div id="taskHandlerView">
    <a-card title="我的工作台">
      <a-tabs default-active-key="0" @change="handleTabChange">
        <a-tab-pane key="0" title="待处理任务">
          <a-list :data="taskList" :loading="loading" :bordered="false">
            <template #item="{ item }">
              <a-list-item class="task-item">
                <a-list-item-meta
                    :title="`单号：${item.trackingNo}`"
                    :description="item.remark || '暂无备注'"
                >
                  <template #avatar>
                    <a-tag :color="item.taskType === 1 ? 'orange' : 'blue'">
                      {{ item.taskType === 1 ? '揽收任务' : '派送任务' }}
                    </a-tag>
                  </template>
                </a-list-item-meta>
                <template #actions>
                  <a-button type="primary" @click="openCompleteModal(item)">
                    确认完成
                  </a-button>
                  <a-button status="danger" @click="openAbnormalModal(item)">
                    异常上报
                  </a-button>
                </template>
              </a-list-item>
            </template>
          </a-list>
        </a-tab-pane>

        <a-tab-pane key="1" title="已完成历史">
          <a-table
              :data="completedTasks"
              :pagination="pagination"
              :loading="loading"
              @page-change="onPageChange"
          >
            <template #columns>
              <a-table-column title="运单号" data-index="trackingNo" />
              <a-table-column title="任务类型">
                <template #cell="{ record }">
                  <a-tag :color="record.taskType === 1 ? 'orange' : 'blue'">
                    {{ record.taskType === 1 ? '揽收' : '派送' }}
                  </a-tag>
                </template>
              </a-table-column>
              <a-table-column title="处理结果">
                <template #cell="{ record }">
                  <a-tag :color="record.status === 1 ? 'green' : 'red'">
                    {{ record.status === 1 ? '处理成功' : '异常上报' }}
                  </a-tag>
                </template>
              </a-table-column>
              <a-table-column title="处理备注" data-index="remark" />
              <a-table-column title="处理时间" data-index="completeTime" />
            </template>
          </a-table>
        </a-tab-pane>
      </a-tabs>

      <a-modal v-model:visible="modalVisible" :title="modalTitle" @ok="handleTaskAction">
        <a-form :model="actionForm">
          <a-form-item field="remark" label="备注/说明">
            <a-textarea v-model="actionForm.remark" placeholder="请输入操作说明（如：已放蜂巢、用户拒收原因等）" />
          </a-form-item>
        </a-form>
      </a-modal>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from "vue";
import { Message } from "@arco-design/web-vue";
import API from "@/api";

const loading = ref(false);
const taskList = ref([]);
const completedTasks = ref([]);
const modalVisible = ref(false);
const modalTitle = ref("");
const currentTask = ref<any>(null);

const actionForm = reactive({
  status: 1, // 1-成功，2-异常
  remark: "",
});

const searchParams = reactive({
  status: 0, // 默认查待处理
  current: 1,
  pageSize: 10,
});

// 完善分页参数
const pagination = reactive({
  total: 0,
  current: 1,
  pageSize: 10,
  showTotal: true,
});

/**
 * 加载任务数据
 */
const loadTasks = async () => {
  loading.value = true;
  try {
    const res: any = await API.listTaskByPage(searchParams);
    if (searchParams.status === 0) {
      taskList.value = res.records;
    } else {
      completedTasks.value = res.records;
      // 为已完成表格赋予总条数，使分页器生效
      pagination.total = res.total;
    }
  } finally {
    loading.value = false;
  }
};

/**
 * 切换标签页
 */
const handleTabChange = (key: any) => {
  searchParams.status = parseInt(key);
  searchParams.current = 1; // 切换 Tab 时重置页码
  pagination.current = 1;
  loadTasks();
};

/**
 * 💡 新增：处理分页切换
 */
const onPageChange = (current: number) => {
  searchParams.current = current;
  pagination.current = current;
  loadTasks();
};

const openCompleteModal = (task: any) => {
  currentTask.value = task;
  actionForm.status = 1;
  modalTitle.value = task.taskType === 1 ? "确认揽收成功" : "确认签收成功";
  modalVisible.value = true;
};

const openAbnormalModal = (task: any) => {
  currentTask.value = task;
  actionForm.status = 2;
  modalTitle.value = "异常情况上报";
  modalVisible.value = true;
};

/**
 * 提交任务处理
 */
const handleTaskAction = async () => {
  if (!currentTask.value) return;
  try {
    await API.completeTask({
      id: currentTask.value.id,
      status: actionForm.status,
      remark: actionForm.remark,
    });
    Message.success("操作成功");
    modalVisible.value = false;
    actionForm.remark = "";
    loadTasks();
  } catch (e) {
    console.error(e);
  }
};

onMounted(() => loadTasks());
</script>

<style scoped>
.task-item {
  border-bottom: 1px solid #f2f3f5;
  padding: 16px 0;
}
</style>