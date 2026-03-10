<template>
  <a-row id="globalHeader" align="center" :wrap="false">
    <a-col flex="100px">
      <div class="title-bar">
        <img src="https://gw.alipayobjects.com/zos/rmsportal/KDpgvguMpGfqaHPjicRK.svg" alt="logo" class="logo"/>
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
            <a-menu-item
                v-for="child in item.children"
                :key="child.path"
            >
              {{ child.name }}
            </a-menu-item>
          </a-sub-menu>
          <a-menu-item v-else :key="item.path">
            {{ item.name }}
          </a-menu-item>
        </template>
      </a-menu>
    </a-col>

    <a-col flex="100px">
      <div class="user-info">
        <a-avatar :size="32" :style="{ backgroundColor: '#165dff' }">
          <icon-user />
        </a-avatar>
        <span class="username">
          {{ store.state.user?.loginUser?.userAccount ?? "未登录" }}
        </span>
      </div>
    </a-col>
  </a-row>
</template>

<style scoped>
#globalHeader {
  padding: 0 20px;
  background-color: #fff;
  border-bottom: 1px solid #f2f3f5;
}



/* 标题栏样式 */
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

/* 用户信息布局 */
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
<script lang="ts" setup>
import { routes } from "@/router/routes";
import { useRouter } from "vue-router";
import { computed, ref } from "vue";
import { useStore } from "vuex";
import checkAccess from "@/access/checkAccess";
import { Message, Modal } from "@arco-design/web-vue";
import API from "@/api";
const router = useRouter();
const store = useStore();

//展示在菜单的路由数组 动态计算属性
const visibleRoutes = computed(() => {
  return routes
    .filter((item) => {
      if (item.meta?.hideInMenu) {
        return false;
      }
      // 根据权限过滤菜单
      if (
        !checkAccess(store.state.user.loginUser, item?.meta?.access as string)
      ) {
        return false;
      }
      return true;
    })
    .map((item) => ({
      ...item,
      // 过滤子菜单
      children: item.children?.filter(
        (child) =>
          !child.meta?.hideInMenu &&
          checkAccess(store.state.user.loginUser, child?.meta?.access as string)
      ),
    }));
});

const doMenuClick = (key: string) => {
  if (key === "/user/logout") {
    Modal.confirm({
      title: '确认退出',
      content: '确定要退出登录并返回首页吗？',
      onOk: async () => {
        try {
          await API.userLogout();
          localStorage.removeItem("loginUser"); // 清理本地缓存
          await store.dispatch("user/getLoginUser"); // 重置全局状态
          Message.success("已成功退出");
          router.push("/user/login");
        } catch (e) {
          Message.error("退出失败");
        }
      }
    });
    return; // 阻止后续的默认路由跳转
  }

  // 正常的路由跳转
  router.push({
    path: key,
  });
};

// 默认主页
const selectedKeys = ref(["/"]);

// 路由跳转后，更新选中的菜单项
router.afterEach((to, from, failure) => {
  selectedKeys.value = [to.path];
});

</script>
