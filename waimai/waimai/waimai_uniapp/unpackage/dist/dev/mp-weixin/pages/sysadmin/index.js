"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const go = (url) => {
      common_vendor.index.navigateTo({ url });
    };
    return (_ctx, _cache) => {
      return {
        a: common_vendor.o(($event) => go("/pages/sysadmin/users")),
        b: common_vendor.o(($event) => go("/pages/sysadmin/user-audit")),
        c: common_vendor.o(($event) => go("/pages/sysadmin/users")),
        d: common_vendor.o(($event) => go("/pages/sysadmin/shops")),
        e: common_vendor.o(($event) => go("/pages/sysadmin/goods-audit")),
        f: common_vendor.o(($event) => go("/pages/sysadmin/orders")),
        g: common_vendor.o(($event) => go("/pages/sysadmin/feedbacks"))
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-d8f6912c"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/index.js.map
