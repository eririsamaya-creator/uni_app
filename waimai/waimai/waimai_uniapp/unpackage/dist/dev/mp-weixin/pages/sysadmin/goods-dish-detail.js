"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const utils_config = require("../../utils/config.js");
const _sfc_main = {
  __name: "goods-dish-detail",
  setup(__props) {
    const loading = common_vendor.ref(true);
    const dish = common_vendor.ref(null);
    const flavorLine = (f) => {
      if (!f)
        return "";
      const n = String(f.name ?? "").trim();
      const v = String(f.value ?? "").trim();
      if (!v || n === v)
        return n || v;
      return `${n}：${v}`;
    };
    common_vendor.onLoad(async (options) => {
      const id = (options == null ? void 0 : options.id) ? Number(options.id) : null;
      const sellerId = (options == null ? void 0 : options.sellerId) ? Number(options.sellerId) : null;
      if (!id || !sellerId) {
        loading.value = false;
        return;
      }
      try {
        const r = await api_index.getDishById(id, sellerId);
        if (r.code === 200)
          dish.value = r.data;
      } catch {
        dish.value = null;
      } finally {
        loading.value = false;
      }
    });
    return (_ctx, _cache) => {
      var _a, _b;
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : !dish.value ? {} : common_vendor.e({
        c: common_vendor.t(dish.value.name),
        d: common_vendor.t(dish.value.price),
        e: common_vendor.t(dish.value.categoryName || dish.value.categoryId),
        f: dish.value.description
      }, dish.value.description ? {
        g: common_vendor.t(dish.value.description)
      } : {}, {
        h: dish.value.image
      }, dish.value.image ? {
        i: common_vendor.unref(utils_config.resolveAssetUrl)(dish.value.image)
      } : {}, {
        j: (_a = dish.value.flavors) == null ? void 0 : _a.length
      }, ((_b = dish.value.flavors) == null ? void 0 : _b.length) ? {} : {}, {
        k: common_vendor.f(dish.value.flavors || [], (f, i, i0) => {
          return {
            a: common_vendor.t(flavorLine(f)),
            b: i
          };
        })
      }), {
        b: !dish.value
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-a091415c"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/goods-dish-detail.js.map
