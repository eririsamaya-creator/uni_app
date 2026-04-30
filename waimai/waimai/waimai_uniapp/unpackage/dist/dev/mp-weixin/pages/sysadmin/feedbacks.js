"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const _sfc_main = {
  __name: "feedbacks",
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
      const y = d.getFullYear();
      const m = String(d.getMonth() + 1).padStart(2, "0");
      const day = String(d.getDate()).padStart(2, "0");
      const h = String(d.getHours()).padStart(2, "0");
      const min = String(d.getMinutes()).padStart(2, "0");
      return `${y}-${m}-${day} ${h}:${min}`;
    };
    const load = async () => {
      var _a;
      if (!((_a = store.user) == null ? void 0 : _a.id))
        return;
      loading.value = true;
      try {
        const r = await api_index.sysadminFeedbacks(store.user.id);
        if (r.code === 200) {
          list.value = Array.isArray(r.data) ? r.data : [];
        }
      } catch {
        list.value = [];
      } finally {
        loading.value = false;
      }
    };
    common_vendor.onShow(() => load());
    const goDetail = (f) => {
      if (!(f == null ? void 0 : f.id))
        return;
      common_vendor.index.navigateTo({ url: `/pages/sysadmin/feedback-detail?id=${f.id}` });
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : !list.value.length ? {} : {
        c: common_vendor.f(list.value, (f, k0, i0) => {
          return {
            a: common_vendor.t(f.orderNumber || "#" + f.orderId),
            b: common_vendor.t(f.buyerUsername || "—"),
            c: common_vendor.t(formatTime(f.createTime)),
            d: common_vendor.t(f.content),
            e: f.id,
            f: common_vendor.o(($event) => goDetail(f), f.id)
          };
        })
      }, {
        b: !list.value.length
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-f89e2903"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/feedbacks.js.map
