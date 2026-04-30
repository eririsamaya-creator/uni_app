"use strict";
const common_vendor = require("../../common/vendor.js");
const store_index = require("../../store/index.js");
const api_index = require("../../api/index.js");
const utils_config = require("../../utils/config.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const _sfc_main = {
  __name: "profile",
  setup(__props) {
    const store = store_index.useStore();
    const displayName = common_vendor.computed(() => {
      const user = store.user || {};
      return user.nickname || user.name || user.phone || "未登录用户";
    });
    const avatarUrl = common_vendor.computed(() => {
      const user = store.user || {};
      const avatar = user.avatar || "";
      if (!avatar) {
        return "";
      }
      return utils_config.resolveAssetUrl(avatar);
    });
    const avatarLoadFailed = common_vendor.ref(false);
    common_vendor.watch(avatarUrl, () => {
      avatarLoadFailed.value = false;
    });
    const avatarText = common_vendor.computed(() => {
      const name = displayName.value || "";
      return name.slice(0, 1).toUpperCase();
    });
    const handleAvatarError = () => {
      avatarLoadFailed.value = true;
    };
    const goOrder = (status) => {
      common_vendor.index.navigateTo({
        url: `/pages/order/list?status=${status}`
      });
    };
    const goAddress = () => {
      common_vendor.index.navigateTo({
        url: "/pages/address/list"
      });
    };
    const goSettings = () => {
      common_vendor.index.navigateTo({
        url: "/pages/user/settings"
      });
    };
    const handleLogout = () => {
      store.logout();
      common_vendor.index.showToast({
        title: "已退出登录",
        icon: "success"
      });
      setTimeout(() => {
        common_vendor.index.reLaunch({
          url: "/pages/auth/login"
        });
      }, 300);
    };
    common_vendor.onPullDownRefresh(async () => {
      var _a;
      if (!((_a = store.user) == null ? void 0 : _a.id)) {
        common_vendor.index.stopPullDownRefresh();
        return;
      }
      try {
        const res = await api_index.getUserInfo(store.user.id);
        if (res.code === 200 && res.data) {
          const u = res.data;
          store.setUser({
            id: u.id !== void 0 && u.id !== null ? u.id : store.user.id,
            username: u.username || store.user.username || "",
            nickname: u.nickname || u.username || store.user.nickname || "用户",
            phone: u.phone || store.user.phone || "",
            avatar: u.avatar || store.user.avatar || "",
            role: u.role || store.user.role || "BUYER"
          });
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/user/profile.vue:156", "刷新用户信息失败:", e);
        common_vendor.index.showToast({ title: "刷新失败", icon: "none" });
      } finally {
        common_vendor.index.stopPullDownRefresh();
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: avatarUrl.value && !avatarLoadFailed.value
      }, avatarUrl.value && !avatarLoadFailed.value ? {
        b: avatarUrl.value,
        c: common_vendor.o(handleAvatarError)
      } : {
        d: common_vendor.t(avatarText.value)
      }, {
        e: common_vendor.t(displayName.value),
        f: common_vendor.p({
          type: "help",
          size: "22",
          color: "#ff9800"
        }),
        g: common_vendor.o(($event) => goOrder("pending")),
        h: common_vendor.p({
          type: "paperplane",
          size: "22",
          color: "#409eff"
        }),
        i: common_vendor.o(($event) => goOrder("shipping")),
        j: common_vendor.p({
          type: "checkbox",
          size: "22",
          color: "#9c27b0"
        }),
        k: common_vendor.o(($event) => goOrder("confirm")),
        l: common_vendor.p({
          type: "checkbox-filled",
          size: "22",
          color: "#67c23a"
        }),
        m: common_vendor.o(($event) => goOrder("completed")),
        n: common_vendor.p({
          type: "location",
          size: "20",
          color: "#333"
        }),
        o: common_vendor.p({
          type: "right",
          size: "16",
          color: "#999"
        }),
        p: common_vendor.o(goAddress),
        q: common_vendor.p({
          type: "gear",
          size: "20",
          color: "#333"
        }),
        r: common_vendor.p({
          type: "right",
          size: "16",
          color: "#999"
        }),
        s: common_vendor.o(goSettings),
        t: common_vendor.o(handleLogout)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-036958a5"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/user/profile.js.map
