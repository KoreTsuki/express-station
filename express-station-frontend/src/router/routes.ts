import { RouteRecordRaw } from "vue-router";
import BasicLayout from "@/layout/BasicLayout.vue";
import UserLayout from "@/layout/UserLayout.vue";
import HomeView from "@/views/HomeView.vue";
import UserLogin from "@/views/user/UserLogin.vue";
import UserRegister from "@/views/user/UserRegister.vue";
import WaybillAddView from "@/views/waybill/WaybillAddView.vue";
import WaybillManageView from "@/views/waybill/WaybillManageView.vue";
import ACCESS_ENUM from "@/access/accessEnum";

export const routes: Array<RouteRecordRaw> = [
  {
    path: "/",
    name: "首页",
    component: HomeView,
    meta: { access: ACCESS_ENUM.CUSTOMER },
  },
  {
    path: "/waybill/add",
    name: "在线下单",
    component: WaybillAddView,
    meta: { access: ACCESS_ENUM.CUSTOMER },
  },
  {
    path: "/waybill/manage",
    name: "运单管理",
    component: WaybillManageView,
    meta: { access: ACCESS_ENUM.CUSTOMER },
  },
  {
    path: "/waybill/transport",
    name: "发车运输",
    component: () => import("@/views/waybill/TransportManageView.vue"),
    meta: { access: ACCESS_ENUM.ADMIN },
  },
  {
    path: "/task/my",
    name: "任务中心",
    component: () => import("@/views/task/TaskHandlerView.vue"),
    meta: { access: ACCESS_ENUM.COURIER },
  },
  {
    path: "/inventory/manage",
    name: "库存管理",
    component: () => import("@/views/inventory/InventoryManageView.vue"),
    meta: { access: ACCESS_ENUM.COURIER },
  },
  {
    path: "/sys/config",
    name: "后台管理",
    component: () => import("@/views/sys/SysConfigView.vue"),
    meta: { access: ACCESS_ENUM.ADMIN },
  },
  {
    path: "/customer/ticket",
    name: "客服工单",
    component: () => import("@/views/customerservice/CustomerServiceView.vue"),
    meta: { access: ACCESS_ENUM.CUSTOMER },
  },
  {
    path: "/user",
    name: "用户",
    component: UserLayout,
    children: [
      {
        path: "/user/login",
        name: "用户登录",
        component: UserLogin,
      },
      {
        path: "/user/register",
        name: "用户注册",
        component: UserRegister,
      },
      {
        path: "/profile/user",
        name: "个人信息",
        component: () => import("@/views/user/UserProfileView.vue"),
        meta: { access: ACCESS_ENUM.CUSTOMER },
      },
      {
        path: "/sys/user",
        name: "用户管理",
        component: () => import("@/views/user/UserManageView.vue"),
        meta: { access: ACCESS_ENUM.ADMIN },
      },
      {
        path: "/user/logout",
        name: "退出登录",
        component: BasicLayout,
        meta: { access: ACCESS_ENUM.CUSTOMER },
      },
    ],
  },
];
