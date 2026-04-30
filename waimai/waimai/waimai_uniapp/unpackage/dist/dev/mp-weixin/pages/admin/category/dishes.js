"use strict";
const common_vendor = require("../../../common/vendor.js");
const utils_request = require("../../../utils/request.js");
const store_index = require("../../../store/index.js");
const utils_config = require("../../../utils/config.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const _sfc_main = {
  __name: "dishes",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(false);
    const categoryId = common_vendor.ref(null);
    const categoryName = common_vendor.ref("");
    const dishes = common_vendor.ref([]);
    common_vendor.onLoad((options) => {
      if (options == null ? void 0 : options.categoryId) {
        categoryId.value = Number(options.categoryId);
      }
      if (options == null ? void 0 : options.categoryName) {
        categoryName.value = decodeURIComponent(options.categoryName);
      }
    });
    const loadDishes = async () => {
      var _a;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      if (!sellerId || !categoryId.value) {
        dishes.value = [];
        return;
      }
      loading.value = true;
      try {
        const res = await utils_request.get("/admin/dish/all", { sellerId });
        const all = Array.isArray(res == null ? void 0 : res.data) ? res.data : [];
        dishes.value = all.filter((item) => Number(item == null ? void 0 : item.categoryId) === Number(categoryId.value));
      } catch (error) {
        dishes.value = [];
        common_vendor.index.showToast({ title: "加载菜品失败", icon: "none" });
      } finally {
        loading.value = false;
      }
    };
    common_vendor.onShow(() => {
      loadDishes();
    });
    const formatPrice = (price) => {
      const num = Number(price || 0);
      return Number.isNaN(num) ? "0.00" : num.toFixed(2);
    };
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "";
      return utils_config.resolveAssetUrl(imagePath);
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.t(categoryName.value || "分类菜品"),
        b: loading.value
      }, loading.value ? {} : dishes.value.length === 0 ? {
        d: common_vendor.p({
          type: "shop",
          size: "54",
          color: "#c9c9c9"
        })
      } : {
        e: common_vendor.f(dishes.value, (dish, k0, i0) => {
          return {
            a: getImageUrl(dish.image),
            b: common_vendor.t(dish.name),
            c: common_vendor.t(formatPrice(dish.price)),
            d: dish.id
          };
        })
      }, {
        c: dishes.value.length === 0
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-a6d70f7a"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/category/dishes.js.map
