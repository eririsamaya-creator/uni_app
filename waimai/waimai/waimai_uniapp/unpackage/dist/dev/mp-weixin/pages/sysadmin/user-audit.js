"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const utils_adminRejectReason = require("../../utils/adminRejectReason.js");
const _sfc_main = {
  __name: "user-audit",
  setup(__props) {
    const store = store_index.useStore();
    const tab = common_vendor.ref("seller");
    const sellers = common_vendor.ref([]);
    const riders = common_vendor.ref([]);
    const loading = common_vendor.ref(false);
    const aid = () => {
      var _a;
      return (_a = store.user) == null ? void 0 : _a.id;
    };
    const loadSellers = async () => {
      if (aid() == null)
        return;
      loading.value = true;
      try {
        const res = await api_index.sysadminPendingSellerUsers(aid());
        if (res.code === 200)
          sellers.value = res.data || [];
      } catch {
        sellers.value = [];
      } finally {
        loading.value = false;
      }
    };
    const loadRiders = async () => {
      if (aid() == null)
        return;
      loading.value = true;
      try {
        const res = await api_index.sysadminPendingRiderUsers(aid());
        if (res.code === 200)
          riders.value = res.data || [];
      } catch {
        riders.value = [];
      } finally {
        loading.value = false;
      }
    };
    const refresh = () => {
      if (tab.value === "seller")
        loadSellers();
      else
        loadRiders();
    };
    const auditShop = async (shopId, st) => {
      let reason;
      if (st === 2) {
        reason = await utils_adminRejectReason.promptRejectReason();
        if (reason == null)
          return;
      }
      try {
        const res = await api_index.sysadminAuditShop(shopId, aid(), st, reason);
        if (res.code === 200) {
          common_vendor.index.showToast({ title: "已处理", icon: "success" });
          sellers.value = sellers.value.filter((x) => x.shopId !== shopId);
        }
      } catch {
      }
    };
    const auditRider = async (userId, st) => {
      try {
        const res = await api_index.sysadminAuditRiderUser(userId, aid(), st);
        if (res.code === 200) {
          common_vendor.index.showToast({ title: "已处理", icon: "success" });
          riders.value = riders.value.filter((x) => x.userId !== userId);
        }
      } catch {
      }
    };
    common_vendor.watch(tab, () => refresh());
    common_vendor.onShow(() => {
      refresh();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: tab.value === "seller" ? 1 : "",
        b: common_vendor.o(($event) => tab.value = "seller"),
        c: tab.value === "rider" ? 1 : "",
        d: common_vendor.o(($event) => tab.value = "rider"),
        e: tab.value === "seller"
      }, tab.value === "seller" ? common_vendor.e({
        f: common_vendor.f(sellers.value, (s, k0, i0) => {
          return {
            a: common_vendor.t(s.shopName || "店铺"),
            b: common_vendor.t(s.username || "—"),
            c: common_vendor.t(s.phone || "—"),
            d: common_vendor.t(s.nickname || "—"),
            e: common_vendor.t(s.geoAddress || "—"),
            f: common_vendor.o(($event) => auditShop(s.shopId, 1), s.shopId),
            g: common_vendor.o(($event) => auditShop(s.shopId, 2), s.shopId),
            h: s.shopId
          };
        }),
        g: !sellers.value.length && !loading.value
      }, !sellers.value.length && !loading.value ? {} : {}) : common_vendor.e({
        h: common_vendor.f(riders.value, (r, k0, i0) => {
          return {
            a: common_vendor.t(r.username),
            b: common_vendor.t(r.phone || "—"),
            c: common_vendor.t(r.nickname || "—"),
            d: common_vendor.o(($event) => auditRider(r.userId, 1), r.userId),
            e: common_vendor.o(($event) => auditRider(r.userId, 2), r.userId),
            f: r.userId
          };
        }),
        i: !riders.value.length && !loading.value
      }, !riders.value.length && !loading.value ? {} : {}));
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-4e9dd398"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/user-audit.js.map
