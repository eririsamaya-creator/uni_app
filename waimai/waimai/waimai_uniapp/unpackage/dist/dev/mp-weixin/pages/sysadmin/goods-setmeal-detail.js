"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const utils_config = require("../../utils/config.js");
const _sfc_main = {
  __name: "goods-setmeal-detail",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(true);
    const sm = common_vendor.ref(null);
    const auditItemId = common_vendor.ref(null);
    const pendingHint = common_vendor.computed(() => {
      if (auditItemId.value != null) {
        return "以下为卖家本次修改待审内容（含描述），通过前线上仍为旧版。";
      }
      return "";
    });
    const descText = common_vendor.computed(() => {
      var _a;
      const d = (_a = sm.value) == null ? void 0 : _a.description;
      if (d != null && String(d).trim() !== "")
        return String(d);
      return "—";
    });
    const dishLineName = (line) => (line == null ? void 0 : line.dishName) || (line == null ? void 0 : line.name) || "—";
    common_vendor.onLoad(async (options) => {
      var _a;
      const id = (options == null ? void 0 : options.id) ? Number(options.id) : null;
      const sellerId = (options == null ? void 0 : options.sellerId) ? Number(options.sellerId) : null;
      const aid = (options == null ? void 0 : options.auditItemId) ? Number(options.auditItemId) : null;
      auditItemId.value = aid != null && !Number.isNaN(aid) ? aid : null;
      const adminId = (_a = store.user) == null ? void 0 : _a.id;
      if (!id || !sellerId || !adminId) {
        loading.value = false;
        return;
      }
      try {
        const r = await api_index.sysadminSetmealAdminDetail(id, sellerId, adminId, auditItemId.value);
        if (r.code === 200)
          sm.value = r.data;
      } catch {
        sm.value = null;
      } finally {
        loading.value = false;
      }
    });
    return (_ctx, _cache) => {
      var _a, _b;
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : !sm.value ? {} : common_vendor.e({
        c: pendingHint.value
      }, pendingHint.value ? {
        d: common_vendor.t(pendingHint.value)
      } : {}, {
        e: common_vendor.t(sm.value.name),
        f: common_vendor.t(sm.value.price),
        g: common_vendor.t(sm.value.categoryName ? " · " + sm.value.categoryName : ""),
        h: common_vendor.t(descText.value),
        i: sm.value.image
      }, sm.value.image ? {
        j: common_vendor.unref(utils_config.resolveAssetUrl)(sm.value.image)
      } : {}, {
        k: (_a = sm.value.setmealDishes) == null ? void 0 : _a.length
      }, ((_b = sm.value.setmealDishes) == null ? void 0 : _b.length) ? {} : {}, {
        l: common_vendor.f(sm.value.setmealDishes || [], (line, i, i0) => {
          return {
            a: common_vendor.t(dishLineName(line)),
            b: common_vendor.t(line.copies),
            c: common_vendor.t(line.price),
            d: i
          };
        })
      }), {
        b: !sm.value
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-f12f55d8"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/goods-setmeal-detail.js.map
