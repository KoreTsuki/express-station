import router from "@/router";
import store from "@/store";
import ACCESS_ENUM from "@/access/accessEnum";
import checkAccess from "./checkAccess";
import { Message } from "@arco-design/web-vue";

router.beforeEach(async (to, from, next) => {
  let loginUser = store.state.user.loginUser;

  // 1. 自动登录逻辑
  // 如果当前 userAccount 还是 Vuex 初始化的 "未登录"，说明是刚刷新页面，需要去后端请求一次
  if (!loginUser || loginUser.userAccount === "未登录") {
    await store.dispatch("user/getLoginUser");
    loginUser = store.state.user.loginUser;
  }

  // 2. 获取要去的页面需要的权限 (如果没有配置 meta.access，默认不需要登录)
  const needAccess = (to.meta?.access as number) ?? ACCESS_ENUM.NOT_LOGIN;

  // 3. 权限校验拦截
  if (needAccess !== ACCESS_ENUM.NOT_LOGIN) {
    // 没登录，打回登录页，并带上原本想去的路由地址
    if (!loginUser || loginUser.roleType == null || loginUser.roleType === ACCESS_ENUM.NOT_LOGIN) {
      next(`/user/login?redirect=${to.fullPath}`);
      return;
    }

    // 登录了，但权限不足（比如客户想进快递员的管理页面）
    if (!checkAccess(loginUser, needAccess)) {
      // 如果你有 401/403 页面就跳过去，没有的话就送回主页
      next("/");
      return;
    }
  }

  // 全部通过，放行
  next();
});