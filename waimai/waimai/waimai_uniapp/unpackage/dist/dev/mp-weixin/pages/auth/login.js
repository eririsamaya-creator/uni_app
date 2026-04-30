"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const _sfc_main = {
  __name: "login",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(false);
    const form = common_vendor.reactive({
      username: "",
      password: ""
    });
    const handleLogin = async () => {
      if (!form.username) {
        common_vendor.index.showToast({
          title: "请输入用户名",
          icon: "none"
        });
        return;
      }
      if (!form.password) {
        common_vendor.index.showToast({
          title: "请输入密码",
          icon: "none"
        });
        return;
      }
      loading.value = true;
      try {
        const response = await api_index.login(form.username, form.password);
        if (!response || response.code !== 200) {
          throw new Error(response.message || "登录失败");
        }
        const userInfo = response.data;
        const rawId = userInfo.id;
        const numericId = rawId !== void 0 && rawId !== null && rawId !== "" ? Number(rawId) : null;
        if (numericId == null || Number.isNaN(numericId)) {
          throw new Error("登录返回数据异常，请重试");
        }
        const processedUserInfo = {
          id: numericId,
          username: userInfo.username || "",
          nickname: userInfo.nickname || userInfo.username || "用户",
          phone: userInfo.phone || "",
          avatar: userInfo.avatar || "",
          role: userInfo.role || "BUYER"
        };
        store.setUser(processedUserInfo);
        if (userInfo.role === "SELLER") {
          common_vendor.index.navigateTo({
            url: "/pages/admin/index"
          });
        } else if (userInfo.role === "ADMIN") {
          common_vendor.index.navigateTo({
            url: "/pages/admin/index"
          });
        } else if (userInfo.role === "RIDER") {
          common_vendor.index.navigateTo({
            url: "/pages/rider/index"
          });
        } else {
          common_vendor.index.switchTab({
            url: "/pages/index/index"
          });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/auth/login.vue:131", "登录失败:", error);
        const msg = (error == null ? void 0 : error.message) || (error == null ? void 0 : error.msg) || (typeof error === "string" ? error : "") || "登录失败，请检查用户名和密码";
        common_vendor.index.showToast({
          title: msg,
          icon: "none"
        });
      } finally {
        loading.value = false;
      }
    };
    const handleRegister = () => {
      common_vendor.index.navigateTo({
        url: "/pages/auth/register"
      });
    };
    return (_ctx, _cache) => {
      return {
        a: form.username,
        b: common_vendor.o(($event) => form.username = $event.detail.value),
        c: form.password,
        d: common_vendor.o(($event) => form.password = $event.detail.value),
        e: loading.value,
        f: loading.value,
        g: common_vendor.o(handleLogin),
        h: common_vendor.o(handleRegister)
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-2cc9f8c3"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/auth/login.js.map
