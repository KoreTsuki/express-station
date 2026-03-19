import { StoreOptions } from "vuex";
import ACCESS_ENUM from "@/access/accessEnum";
import API from "@/api";

const guestUser = {
  userAccount: "未登录",
  roleType: ACCESS_ENUM.NOT_LOGIN,
};

export default {
  namespaced: true,
  state: () => ({
    loginUser: guestUser,
  }),
  actions: {
    async getLoginUser({ commit }, silent = false) {
      try {
        const res: any = await API.getLoginUser(silent);
        commit("updateUser", res?.id ? res : guestUser);
      } catch (e) {
        commit("updateUser", guestUser);
      }
    },
  },
  mutations: {
    updateUser(state, payload) {
      state.loginUser = payload || guestUser;
    },
  },
} as StoreOptions<any>;
