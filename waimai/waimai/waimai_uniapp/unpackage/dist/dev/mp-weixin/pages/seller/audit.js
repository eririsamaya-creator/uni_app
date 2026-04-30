"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const _sfc_main = {
  __name: "audit",
  setup(__props) {
    const store = store_index.useStore();
    const list = common_vendor.ref([]);
    const loading = common_vendor.ref(false);
    const formatTime = (raw) => {
      if (!raw)
        return "";
      const d = new Date(raw);
      if (Number.isNaN(d.getTime()))
        return String(raw);
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")} ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
    };
    const load = async () => {
      var _a;
      if (!((_a = store.user) == null ? void 0 : _a.id))
        return;
      loading.value = true;
      try {
        const r = await api_index.getSellerAuditItems(store.user.id);
        if (r.code === 200)
          list.value = Array.isArray(r.data) ? r.data : [];
      } catch {
        list.value = [];
      } finally {
        loading.value = false;
      }
    };
    common_vendor.onShow(() => load());
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : !list.value.length ? {} : {
        c: common_vendor.f(list.value, (it, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(it.summary),
            b: common_vendor.t(it.statusLabel),
            c: common_vendor.n("s" + it.status),
            d: it.status === 2 && it.rejectReason
          }, it.status === 2 && it.rejectReason ? {
            e: common_vendor.t(it.rejectReason)
          } : {}, {
            f: common_vendor.t(formatTime(it.createTime)),
            g: it.id
          });
        })
      }, {
        b: !list.value.length
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-3781d557"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/seller/audit.js.map
