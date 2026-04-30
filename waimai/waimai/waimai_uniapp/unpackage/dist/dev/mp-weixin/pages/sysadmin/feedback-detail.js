"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const _sfc_main = {
  __name: "feedback-detail",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(true);
    const d = common_vendor.ref(null);
    const fmt = (a) => {
      const n = Number(a);
      return Number.isFinite(n) ? n.toFixed(2) : "0.00";
    };
    const formatTime = (raw) => {
      if (!raw)
        return "";
      const t = new Date(raw);
      if (Number.isNaN(t.getTime()))
        return String(raw);
      const y = t.getFullYear();
      const m = String(t.getMonth() + 1).padStart(2, "0");
      const day = String(t.getDate()).padStart(2, "0");
      const h = String(t.getHours()).padStart(2, "0");
      const min = String(t.getMinutes()).padStart(2, "0");
      return `${y}-${m}-${day} ${h}:${min}`;
    };
    common_vendor.onLoad(async (opt) => {
      var _a;
      const id = opt == null ? void 0 : opt.id;
      if (!id || !((_a = store.user) == null ? void 0 : _a.id)) {
        loading.value = false;
        return;
      }
      try {
        const r = await api_index.sysadminFeedbackDetail(store.user.id, id);
        if (r.code === 200)
          d.value = r.data;
      } finally {
        loading.value = false;
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : !d.value ? {} : common_vendor.e({
        c: common_vendor.t(d.value.feedbackContent),
        d: common_vendor.t(formatTime(d.value.feedbackTime)),
        e: common_vendor.t(d.value.orderNumber),
        f: common_vendor.t(d.value.orderStatus),
        g: common_vendor.t(d.value.paymentStatus),
        h: common_vendor.t(fmt(d.value.amount)),
        i: common_vendor.t(formatTime(d.value.orderTime)),
        j: common_vendor.t(d.value.addressSummary || "—"),
        k: common_vendor.t(d.value.buyerUsername || "—"),
        l: common_vendor.t(d.value.buyerNickname || "—"),
        m: common_vendor.t(d.value.buyerPhone || "—"),
        n: common_vendor.t(d.value.shopName || "—"),
        o: common_vendor.t(d.value.sellerUsername || "—"),
        p: common_vendor.t(d.value.sellerNickname || "—"),
        q: common_vendor.t(d.value.sellerPhone || "—"),
        r: d.value.riderId
      }, d.value.riderId ? {
        s: common_vendor.t(d.value.riderUsername || "—"),
        t: common_vendor.t(d.value.riderNickname || "—"),
        v: common_vendor.t(d.value.riderPhone || "—")
      } : {}), {
        b: !d.value
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-1fde0e1b"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/feedback-detail.js.map
