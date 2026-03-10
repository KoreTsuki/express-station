import { StoreOptions } from "vuex";
import ACCESS_ENUM from "@/access/accessEnum";
import API from "@/api"; // 引入我们刚才写的 API 统一请求文件

export default {
  namespaced: true,
  state: () => ({
    loginUser: {
      userAccount: "未登录",
      roleType: ACCESS_ENUM.NOT_LOGIN, // 统一使用枚举替换 null
    },
  }),
  actions: {
    async getLoginUser({ commit }, payload) {
      try {
        const res: any = await API.getLoginUser();
        // 如果后端返回了有效的用户信息
        if (res && res.id) {
          commit("updateUser", res);
        } else {
          // 防止后端返回 200 但没有实际数据
          commit("updateUser", {
            userAccount: "未登录",
            roleType: ACCESS_ENUM.NOT_LOGIN,
          });
        }
      } catch (error) {
        // 获取失败（如未登录或 Token 过期），直接重置为一个纯净的未登录对象
        commit("updateUser", {
          userAccount: "未登录",
          roleType: ACCESS_ENUM.NOT_LOGIN,
        });
      }
    },
  },
  mutations: {
    // 强制完全替换用户信息，防止退出登录后产生脏数据残留
    updateUser(state, payload) {
      state.loginUser = payload;
    },
  },
} as StoreOptions<any>;