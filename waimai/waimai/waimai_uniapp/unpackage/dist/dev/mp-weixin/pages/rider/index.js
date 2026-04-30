"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const store = store_index.useStore();
    const tab = common_vendor.ref("pool");
    const pool = common_vendor.ref([]);
    const mine = common_vendor.ref([]);
    let locTimer = null;
    const reportLoc = () => {
      common_vendor.index.getLocation({
        type: "gcj02",
        success: async (res) => {
          try {
            await api_index.riderReportLocation(store.user.id, res.latitude, res.longitude);
          } catch (e) {
          }
        },
        fail: () => {
        }
      });
    };
    const loadPool = async () => {
      var _a;
      if (((_a = store.user) == null ? void 0 : _a.id) == null)
        return;
      try {
        const r = await api_index.getRiderAvailableOrders(store.user.id, 1, 20);
        if (r.code === 200) {
          const d = r.data;
          pool.value = (d == null ? void 0 : d.records) || (d == null ? void 0 : d.list) || [];
        }
      } catch {
        pool.value = [];
      }
    };
    const loadMine = async () => {
      var _a;
      if (((_a = store.user) == null ? void 0 : _a.id) == null)
        return;
      try {
        const r = await api_index.getRiderMyOrders(store.user.id, 1, 20);
        if (r.code === 200) {
          const d = r.data;
          mine.value = (d == null ? void 0 : d.records) || (d == null ? void 0 : d.list) || [];
        }
      } catch {
        mine.value = [];
      }
    };
    const refresh = () => {
      if (tab.value === "pool")
        loadPool();
      else
        loadMine();
    };
    const accept = async (o) => {
      try {
        const r = await api_index.riderAcceptOrder(o.id, store.user.id);
        if (r.code === 200) {
          common_vendor.index.showToast({ title: "接单成功", icon: "success" });
          loadPool();
          loadMine();
        }
      } catch {
      }
    };
    const deliver = async (o) => {
      try {
        const r = await api_index.riderDeliverOrder(o.id, store.user.id);
        if (r.code === 200) {
          common_vendor.index.showToast({ title: "已标记送达", icon: "success" });
          loadMine();
        }
      } catch {
      }
    };
    const openDetail = (o) => {
      if (!(o == null ? void 0 : o.id))
        return;
      common_vendor.index.navigateTo({ url: `/pages/rider/order-detail?id=${o.id}` });
    };
    common_vendor.watch(tab, () => refresh());
    common_vendor.onShow(() => {
      refresh();
      reportLoc();
      if (locTimer)
        clearInterval(locTimer);
      locTimer = setInterval(reportLoc, 15e3);
    });
    common_vendor.onHide(() => {
      if (locTimer) {
        clearInterval(locTimer);
        locTimer = null;
      }
    });
    common_vendor.onUnload(() => {
      if (locTimer) {
        clearInterval(locTimer);
        locTimer = null;
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: tab.value === "pool" ? 1 : "",
        b: common_vendor.o(($event) => tab.value = "pool"),
        c: tab.value === "mine" ? 1 : "",
        d: common_vendor.o(($event) => tab.value = "mine"),
        e: tab.value === "pool"
      }, tab.value === "pool" ? common_vendor.e({
        f: common_vendor.f(pool.value, (o, k0, i0) => {
          return {
            a: common_vendor.t(o.orderNumber),
            b: common_vendor.t(o.amount),
            c: common_vendor.o(($event) => accept(o), o.id),
            d: o.id,
            e: common_vendor.o(($event) => openDetail(o), o.id)
          };
        }),
        g: !pool.value.length
      }, !pool.value.length ? {} : {}) : common_vendor.e({
        h: common_vendor.f(mine.value, (o, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(o.orderNumber),
            b: common_vendor.t(o.amount),
            c: o.status === 2 || o.status === 6
          }, o.status === 2 || o.status === 6 ? {
            d: common_vendor.o(($event) => deliver(o), o.id)
          } : {}, {
            e: o.id,
            f: common_vendor.o(($event) => openDetail(o), o.id)
          });
        }),
        i: !mine.value.length
      }, !mine.value.length ? {} : {}));
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-4997d984"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/rider/index.js.map
