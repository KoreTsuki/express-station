<template>
  <a-row id="globalHeader" align="center" :wrap="false">
    <a-col flex="220px">
      <div class="title-bar" @click="router.push('/')">
        <img
          src="https://gw.alipayobjects.com/zos/rmsportal/KDpgvguMpGfqaHPjicRK.svg"
          alt="logo"
          class="logo"
        />
        <div class="title">快递网点管理系统</div>
      </div>
    </a-col>

    <a-col flex="auto">
      <a-menu
        :selected-keys="selectedKeys"
        mode="horizontal"
        @menu-item-click="doMenuClick"
        class="nav-menu"
      >
        <template v-for="item in visibleRoutes" :key="item.path">
          <a-sub-menu v-if="item.children?.length" :key="item.path">
            <template #title>{{ item.name }}</template>
            <a-menu-item v-for="child in item.children" :key="child.path">
              {{ child.name }}
            </a-menu-item>
          </a-sub-menu>
          <a-menu-item v-else :key="item.path">
            {{ item.name }}
          </a-menu-item>
        </template>
      </a-menu>
    </a-col>

    <a-col flex="220px">
      <div class="user-info">
        <a-avatar :size="32" :style="{ backgroundColor: '#165dff' }">
          <icon-user />
        </a-avatar>
        <span class="username">
          {{ store.state.user?.loginUser?.userAccount ?? '未登录' }}
        </span>
      </div>
    </a-col>
  </a-row>
</template>

<script lang="ts" setup>
import { computed, ref } from "vue";
import { useRouter } from "vue-router";
import { useStore } from "vuex";
import { Message, Modal } from "@arco-design/web-vue";
import { routes } from "@/router/routes";
import checkAccess from "@/access/checkAccess";
import API from "@/api";

const router = useRouter();
const store = useStore();
const selectedKeys = ref([router.currentRoute.value.path]);

const visibleRoutes = computed(() => {
  return routes
    .filter((item) => !item.meta?.hideInMenu)
    .map((item) => ({
      ...item,
      children: item.children?.filter(
        (child) =>
          !child.meta?.hideInMenu &&
          checkAccess(store.state.user.loginUser, child.meta?.access as number)
      ),
    }))
    .filter((item) => {
      const hasSelfAccess = checkAccess(
        store.state.user.loginUser,
        item.meta?.access as number
      );
      return hasSelfAccess || item.children?.length;
    });
});

const doMenuClick = (key: string) => {
  if (key === "/user/logout") {
    Modal.confirm({
      title: "确认退出",
      content: "确定要退出登录并返回首页吗",
      onOk: async () => {
        try {
          await API.userLogout();
          await store.dispatch("user/getLoginUser");
          Message.success("已成功退出");
          router.push("/user/login");
        } catch (e) {
          Message.error("退出失败");
        }
      },
    });
    return;
  }
  router.push({ path: key });
};

router.afterEach((to) => {
  selectedKeys.value = [to.path];
});
</script>

<style scoped>
#globalHeader {
  padding: 0 20px;
  background-color: #fff;
  border-bottom: 1px solid #f2f3f5;
}

.title-bar {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.logo {
  height: 30px;
}

.title {
  color: #1d2129;
  font-size: 16px;
  font-weight: 600;
  margin-left: 12px;
  white-space: nowrap;
}

:deep(.arco-menu-horizontal) {
  border-bottom: none;
}

.user-info {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
}

.username {
  color: #4e5969;
  font-size: 14px;
  white-space: nowrap;
}
</style>
