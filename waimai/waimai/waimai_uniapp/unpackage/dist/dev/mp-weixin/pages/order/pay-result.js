"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const _sfc_main = {
  __name: "pay-result",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(true);
    const error = common_vendor.ref("");
    const paidAmount = common_vendor.ref("");
    const displayAmount = common_vendor.computed(() => {
      const n = Number(paidAmount.value);
      return Number.isFinite(n) ? n.toFixed(2) : paidAmount.value || "0.00";
    });
    common_vendor.onLoad(async (options) => {
      var _a, _b;
      const oid = options == null ? void 0 : options.orderId;
      const amt = (options == null ? void 0 : options.amount) != null ? decodeURIComponent(String(options.amount)) : "";
      paidAmount.value = amt;
      if (!oid || !((_a = store.user) == null ? void 0 : _a.id)) {
        error.value = "参数错误或未登录";
        loading.value = false;
        return;
      }
      try {
        const res = await api_index.payOrder(Number(oid), store.user.id);
        if (res.code === 200 && ((_b = res.data) == null ? void 0 : _b.amount) != null) {
          paidAmount.value = String(res.data.amount);
        } else if (res.code !== 200) {
          throw new Error(res.message || "支付失败");
        }
      } catch (e) {
        error.value = (e == null ? void 0 : e.message) || "支付失败";
      } finally {
        loading.value = false;
      }
    });
    const goOrders = () => {
      common_vendor.index.redirectTo({ url: "/pages/order/list" });
    };
    const goHome = () => {
      common_vendor.index.switchTab({ url: "/pages/index/index" });
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : error.value ? {
        c: common_vendor.t(error.value)
      } : {
        d: common_vendor.t(displayAmount.value),
        e: common_vendor.o(goOrders),
        f: common_vendor.o(goHome)
      }, {
        b: error.value
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-045a41fe"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/order/pay-result.js.map
