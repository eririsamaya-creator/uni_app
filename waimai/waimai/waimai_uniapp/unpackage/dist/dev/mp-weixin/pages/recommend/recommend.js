"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const utils_config = require("../../utils/config.js");
const _sfc_main = {
  setup() {
    const store = store_index.useStore();
    const loading = common_vendor.ref(false);
    const recommendedProducts = common_vendor.ref([]);
    const emptyText = common_vendor.ref("暂无推荐菜品");
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "/static/uploads/默认.png";
      return utils_config.resolveAssetUrl(imagePath);
    };
    const loadRecommendedProducts = async () => {
      if (!store.user || !store.user.id) {
        recommendedProducts.value = [];
        emptyText.value = "请先登录后查看推荐";
        return;
      }
      loading.value = true;
      emptyText.value = "暂无推荐菜品";
      try {
        const response = await api_index.getRecommendedDishes(store.user.id, 30);
        if (response.code === 200 && Array.isArray(response.data)) {
          recommendedProducts.value = response.data.filter((d) => d != null && d.sellerId != null && d.id != null).map((d) => ({
            id: d.id,
            name: d.name,
            price: d.price,
            image: d.image,
            type: "dish",
            sellerId: d.sellerId
          }));
          if (recommendedProducts.value.length === 0) {
            emptyText.value = "暂无可推荐菜品，请稍后再试";
          }
        } else {
          recommendedProducts.value = [];
          emptyText.value = response.message || "加载推荐失败";
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/recommend/recommend.vue:81", "加载推荐商品失败:", error);
        recommendedProducts.value = [];
        emptyText.value = "加载失败，请检查网络";
      } finally {
        loading.value = false;
      }
    };
    const goToProductDetail = (product) => {
      common_vendor.index.navigateTo({
        url: `/pages/dish/detail?id=${product.id}&type=dish&shopId=${encodeURIComponent(product.sellerId)}`
      });
    };
    common_vendor.onShow(() => {
      loadRecommendedProducts();
    });
    return {
      loading,
      recommendedProducts,
      emptyText,
      getImageUrl,
      goToProductDetail
    };
  }
};
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: $setup.loading
  }, $setup.loading ? {} : $setup.recommendedProducts.length === 0 ? {
    c: common_vendor.p({
      type: "star",
      size: "60",
      color: "#ccc"
    }),
    d: common_vendor.t($setup.emptyText)
  } : {
    e: common_vendor.f($setup.recommendedProducts, (product, k0, i0) => {
      return {
        a: $setup.getImageUrl(product.image),
        b: common_vendor.t(product.name),
        c: common_vendor.t(product.price),
        d: product.id,
        e: common_vendor.o(($event) => $setup.goToProductDetail(product), product.id)
      };
    })
  }, {
    b: $setup.recommendedProducts.length === 0
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-bdb82532"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/recommend/recommend.js.map
