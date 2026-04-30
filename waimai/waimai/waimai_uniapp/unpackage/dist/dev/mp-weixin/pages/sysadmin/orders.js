"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const _sfc_main = {
  __name: "orders",
  setup(__props) {
    const store = store_index.useStore();
    const list = common_vendor.ref([]);
    const loading = common_vendor.ref(false);
    const filter = common_vendor.ref(null);
    const tabOpts = [
      { label: "全部", v: null },
      { label: "待完成", v: 1 },
      { label: "待送达", v: 2 },
      { label: "待确认", v: 3 },
      { label: "已确认", v: 4 },
      { label: "配送超时", v: 6 }
    ];
    const setTab = (v) => {
      filter.value = v;
      load();
    };
    const load = async () => {
      loading.value = true;
      try {
        const res = await api_index.sysadminOrders(store.user.id, 1, 30, filter.value);
        if (res.code === 200) {
          const data = res.data;
          list.value = (data == null ? void 0 : data.records) || (data == null ? void 0 : data.list) || data || [];
        }
      } finally {
        loading.value = false;
      }
    };
    const open = (id) => {
      common_vendor.index.navigateTo({ url: `/pages/admin/order/detail?id=${id}` });
    };
    common_vendor.onShow(() => load());
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(tabOpts, (t, k0, i0) => {
          return {
            a: common_vendor.t(t.label),
            b: t.v == null ? "all" : t.v,
            c: filter.value === t.v ? 1 : "",
            d: common_vendor.o(($event) => setTab(t.v), t.v == null ? "all" : t.v)
          };
        }),
        b: common_vendor.f(list.value, (o, k0, i0) => {
          return {
            a: common_vendor.t(o.orderNumber),
            b: common_vendor.t(o.status),
            c: common_vendor.t(o.amount),
            d: o.id,
            e: common_vendor.o(($event) => open(o.id), o.id)
          };
        }),
        c: !list.value.length && !loading.value
      }, !list.value.length && !loading.value ? {} : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-3baa0be0"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/orders.js.map
