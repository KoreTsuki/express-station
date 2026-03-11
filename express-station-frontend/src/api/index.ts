import axios, { AxiosResponse } from "axios";
import { Message } from "@arco-design/web-vue";

const request = axios.create({
  baseURL: "/api",
  timeout: 10000,
});

// 响应拦截器
request.interceptors.response.use(
    (res: AxiosResponse) => {
      // 我们的后端统一封装了 BaseResponse: { code, data, message }
      const { code, data, message } = res.data;
      if (code === 0) {
        return data; // 直接返回 data 核心业务数据
      } else {
        return Promise.reject(new Error(message || "Error"));
      }
    },
    (err: any) => {
      Message.error(err.message);
      return Promise.reject(err);
    }
);

export default {
  // --- 用户管理模块 ---
  userRegister: (data: any) => request.post("/user/register", data),
  userLogin: (data: any) => request.post("/user/login", data),
  userLogout: () => request.post("/user/logout"),
  getLoginUser: () => request.get("/user/get/login"),
  updateMyUser: (data: any) => request.post("/user/update/my", data),
  addUser: (data: any) => request.post("/user/add", data),
  deleteUser: (data: any) => request.post("/user/delete", data),
  updateUser: (data: any) => request.post("/user/update", data),
  getUserById: (id: number | string) => request.get("/user/get", { params: { id } }),
  listUserByPage: (data: any) => request.post("/user/list/page", data),
  listUserVOByPage: (data: any) => request.post("/user/list/page/vo", data),
  listUserByPageAdmin: (data: any) => request.post("/user/list/page", data),

  // --- 运单管理模块 ---
  addWaybill: (data: any) => request.post("/waybill/add", data),
  listWaybillByPage: (data: any) => request.post("/waybill/list/page", data),
  transportWaybill: (data: any) => request.post("/waybill/transport", data),

  // --- 收派件任务模块 ---
  assignTask: (data: any) => request.post("/task/assign", data),
  completeTask: (data: any) => request.post("/task/complete", data),
  listTaskByPage: (data: any) => request.post("/task/list/page", data),

  // --- 物流轨迹模块 ---
  getLogisticsTimeline: (trackingNo: string) => request.get("/logistics/track", { params: { trackingNo } }),
  addLogisticsRecord: (data: any) => request.post("/logistics/add", data),
  listLogisticsRecordByPage: (data: any) => request.post("/logistics/list/page", data),

  // --- 网点库存模块 ---
  inbound: (data: any) => request.post("/inventory/inbound", data),
  outbound: (data: any) => request.post("/inventory/outbound", data),
  listInventoryByPage: (data: any) => request.post("/inventory/list/page", data),
  listOverdueInventory: (params: any) => request.get("/inventory/overdue/list", { params }),

  // --- 数据统计模块 ---
  getDashboardData: () => request.get("/statistic/dashboard"),

  // --- 客户服务模块 ---
  addTicket: (data: any) => request.post("/customerService/add", data),
  replyTicket: (data: any) => request.post("/customerService/reply", data),
  listTicketByPage: (data: any) => request.post("/customerService/list/page", data),

  // --- 系统参数配置模块 ---
  listConfigs: () => request.get("/sysConfig/list"),
  getConfigValueByKey: (configKey: string) => request.get("/sysConfig/get/value", { params: { configKey } }),
  updateConfig: (data: any) => request.post("/sysConfig/update", data),
};