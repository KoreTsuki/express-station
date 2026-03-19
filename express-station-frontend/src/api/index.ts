import axios, { AxiosResponse } from "axios";
import { Message } from "@arco-design/web-vue";

const request = axios.create({
  baseURL: "/api",
  timeout: 10000,
});

request.interceptors.response.use(
  (res: AxiosResponse) => {
    const { code, data, message } = res.data;
    if (code === 0) {
      return data;
    }
    if (!res.config?.headers?.["X-Silent-Error"]) {
      Message.error(message || "Error");
    }
    return Promise.reject(new Error(message || "Error"));
  },
  (err: any) => {
    if (!err?.config?.headers?.["X-Silent-Error"]) {
      Message.error(err.message || "Request failed");
    }
    return Promise.reject(err);
  }
);

const uploadFile = (file: File, biz: string) => {
  const formData = new FormData();
  formData.append("file", file);
  formData.append("biz", biz);
  return request.post("/file/upload", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });
};

export default {
  userRegister: (data: any) => request.post("/user/register", data),
  userLogin: (data: any) => request.post("/user/login", data),
  userLogout: () => request.post("/user/logout"),
  getLoginUser: (silent = false) =>
    request.get("/user/get/login", {
      headers: silent ? { "X-Silent-Error": "1" } : undefined,
    }),
  updateMyUser: (data: any) => request.post("/user/update/my", data),
  addUser: (data: any) => request.post("/user/add", data),
  deleteUser: (data: any) => request.post("/user/delete", data),
  updateUser: (data: any) => request.post("/user/update", data),
  unlockUser: (data: any) => request.post("/user/unlock", data),
  getUserById: (id: number | string) => request.get("/user/get", { params: { id } }),
  listUserByPage: (data: any) => request.post("/user/list/page", data),
  listUserVOByPage: (data: any) => request.post("/user/list/page/vo", data),
  listUserByPageAdmin: (data: any) => request.post("/user/list/page", data),
  listDispatchAreas: () => request.get("/dispatchArea/list"),
  addDispatchArea: (data: any) => request.post("/dispatchArea/add", data),
  updateDispatchArea: (data: any) => request.post("/dispatchArea/update", data),
  deleteDispatchArea: (data: any) => request.post("/dispatchArea/delete", data),

  addWaybill: (data: any) => request.post("/waybill/add", data),
  listWaybillByPage: (data: any) => request.post("/waybill/list/page", data),
  transportWaybill: (data: any) => request.post("/waybill/transport", data),

  assignTask: (data: any) => request.post("/task/assign", data),
  completeTask: (data: any) => request.post("/task/complete", data),
  handleTaskProblem: (data: any) => request.post("/task/problem/handle", data),
  markTaskTimeoutReminded: (data: any) => request.post("/task/timeout/remind", data),
  listTaskByPage: (data: any) => request.post("/task/list/page", data),

  getLogisticsTimeline: (trackingNo: string) => request.get("/logistics/track", { params: { trackingNo } }),
  addLogisticsRecord: (data: any) => request.post("/logistics/add", data),
  updateLogisticsRecord: (data: any) => request.post("/logistics/update", data),
  listLogisticsRecordByPage: (data: any) => request.post("/logistics/list/page", data),

  inbound: (data: any) => request.post("/inventory/inbound", data),
  outbound: (data: any) => request.post("/inventory/outbound", data),
  listInventoryByPage: (data: any) => request.post("/inventory/list/page", data),
  listOverdueInventory: (params: any) => request.get("/inventory/overdue/list", { params }),
  remindOverdueInventory: () => request.post("/inventory/overdue/remind"),

  getDashboardData: () => request.get("/statistic/dashboard"),

  addTicket: (data: any) => request.post("/customerService/add", data),
  replyTicket: (data: any) => request.post("/customerService/reply", data),
  listTicketByPage: (data: any) => request.post("/customerService/list/page", data),

  listConfigs: () => request.get("/sysConfig/list"),
  getConfigValueByKey: (configKey: string) => request.get("/sysConfig/get/value", { params: { configKey } }),
  updateConfig: (data: any) => request.post("/sysConfig/update", data),
  listLogs: (data: any) => request.post("/sysConfig/log/list/page", data),
  createBackup: () => request.post("/sysConfig/backup/create"),
  listBackups: () => request.get("/sysConfig/backup/list"),
  restoreBackup: (data: any) => request.post("/sysConfig/backup/restore", data),

  uploadFile,
};
