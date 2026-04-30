"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const utils_config = require("../../utils/config.js");
const NAV_INNER_PX = 44;
const BANNER_HEIGHT_PX = 120;
const _sfc_main = {
  setup() {
    const store = store_index.useStore();
    let merchantId = null;
    let sellerId = null;
    const statusBarHeight = common_vendor.ref(20);
    const navTotalHeight = common_vendor.ref(64);
    const contentTop = common_vendor.ref(184);
    const shopInfo = common_vendor.ref({
      id: "",
      name: "",
      description: "",
      image: ""
    });
    const categories = common_vendor.ref([]);
    const allProducts = common_vendor.ref([]);
    const loading = common_vendor.ref(false);
    const updateLayoutHeights = () => {
      try {
        const sys = common_vendor.index.getSystemInfoSync();
        const sb = sys.statusBarHeight || 20;
        statusBarHeight.value = sb;
        navTotalHeight.value = sb + NAV_INNER_PX;
        contentTop.value = navTotalHeight.value + BANNER_HEIGHT_PX;
      } catch (e) {
        navTotalHeight.value = statusBarHeight.value + NAV_INNER_PX;
        contentTop.value = navTotalHeight.value + BANNER_HEIGHT_PX;
      }
    };
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "/static/uploads/默认.png";
      return utils_config.resolveAssetUrl(imagePath);
    };
    const cartCount = common_vendor.computed(() => {
      if (!sellerId)
        return 0;
      return store.getCartCountByShopId(sellerId);
    });
    const totalPrice = common_vendor.computed(() => {
      if (!sellerId)
        return 0;
      const items = store.getCartItemsByShopId(sellerId);
      return items.reduce((total, item) => total + item.price * item.quantity, 0);
    });
    const uncategorizedProducts = common_vendor.computed(() => {
      return allProducts.value.filter(
        (product) => !product.sortCategory || !categories.value.some((cat) => cat.id === product.sortCategory)
      );
    });
    const categorizedProducts = common_vendor.computed(() => {
      return allProducts.value.filter(
        (product) => product.sortCategory && categories.value.some((cat) => cat.id === product.sortCategory)
      );
    });
    const groupedProducts = common_vendor.computed(() => {
      const groups = {};
      categorizedProducts.value.forEach((product) => {
        if (!groups[product.sortCategory]) {
          groups[product.sortCategory] = [];
        }
        groups[product.sortCategory].push(product);
      });
      return groups;
    });
    const categoriesWithProducts = common_vendor.computed(() => {
      const g = groupedProducts.value;
      return categories.value.filter(
        (c) => c != null && Array.isArray(g[c.id]) && g[c.id].length > 0
      );
    });
    const getProductsByCategory = (categoryId) => {
      return allProducts.value.filter((product) => product.sortCategory === categoryId);
    };
    const loadShopInfo = async (id) => {
      try {
        const response = await api_index.getShopDetail(id);
        if (response.code === 200 && response.data) {
          shopInfo.value = {
            id: response.data.id,
            name: response.data.name,
            description: response.data.description,
            image: response.data.image
          };
          sellerId = response.data.sellerId;
          await Promise.all([loadCategories(), loadProducts()]);
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/shop/detail.vue:218", "加载店铺信息失败:", error);
        common_vendor.index.showToast({
          title: "加载店铺信息失败",
          icon: "none"
        });
      }
    };
    const loadCategories = async () => {
      if (!sellerId)
        return;
      try {
        const response = await api_index.getSortCategories(sellerId);
        if (response.code === 200 && response.data) {
          categories.value = response.data.sort((a, b) => (a.sort || 0) - (b.sort || 0));
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/shop/detail.vue:234", "加载分类失败:", error);
      }
    };
    const loadProducts = async () => {
      if (!sellerId)
        return;
      loading.value = true;
      try {
        const [dishResponse, setmealResponse] = await Promise.all([
          api_index.getOnSaleDishes(sellerId),
          api_index.getOnSaleSetmeals(sellerId)
        ]);
        const products = [];
        if (dishResponse.code === 200 && dishResponse.data) {
          dishResponse.data.forEach((dish) => {
            products.push({
              id: dish.id,
              name: dish.name,
              price: dish.price,
              image: dish.image,
              type: "dish",
              sort: dish.sort || 0,
              sortCategory: dish.sortCategory
            });
          });
        }
        if (setmealResponse.code === 200 && setmealResponse.data) {
          setmealResponse.data.forEach((setmeal) => {
            products.push({
              id: setmeal.id,
              name: setmeal.name,
              price: setmeal.price,
              image: setmeal.image,
              type: "setmeal",
              sort: setmeal.sort || 0,
              sortCategory: setmeal.sortCategory
            });
          });
        }
        const catOrder = /* @__PURE__ */ new Map();
        categories.value.forEach((c, i) => catOrder.set(c.id, i));
        allProducts.value = products.sort((a, b) => {
          const inA = a.sortCategory && catOrder.has(a.sortCategory);
          const inB = b.sortCategory && catOrder.has(b.sortCategory);
          if (!inA && inB)
            return -1;
          if (inA && !inB)
            return 1;
          if (!inA && !inB)
            return a.sort - b.sort;
          const oa = catOrder.get(a.sortCategory);
          const ob = catOrder.get(b.sortCategory);
          if (oa !== ob)
            return oa - ob;
          return a.sort - b.sort;
        });
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/shop/detail.vue:292", "加载商品失败:", error);
        common_vendor.index.showToast({
          title: "加载商品失败",
          icon: "none"
        });
      } finally {
        loading.value = false;
      }
    };
    const goToProductDetail = (product) => {
      const mid = merchantId != null ? `&merchantId=${merchantId}` : "";
      common_vendor.index.navigateTo({
        url: `/pages/dish/detail?id=${product.id}&type=${product.type}&shopId=${sellerId}${mid}`
      });
    };
    const goToCart = () => {
      if (!sellerId || !merchantId)
        return;
      common_vendor.index.navigateTo({
        url: `/pages/cart/cart?shopId=${encodeURIComponent(sellerId)}&merchantId=${encodeURIComponent(merchantId)}`
      });
    };
    const goToCheckout = () => {
      if (!store.user || !store.user.id) {
        common_vendor.index.showToast({
          title: "请先登录",
          icon: "none"
        });
        common_vendor.index.navigateTo({
          url: "/pages/auth/login"
        });
        return;
      }
      goToCart();
    };
    const handleNavBack = () => {
      const pages = getCurrentPages();
      if (pages.length > 1) {
        common_vendor.index.navigateBack();
      } else {
        goHome();
      }
    };
    const goHome = () => {
      common_vendor.index.switchTab({
        url: "/pages/index/index"
      });
    };
    common_vendor.onLoad((options) => {
      updateLayoutHeights();
      merchantId = (options == null ? void 0 : options.merchantId) || (options == null ? void 0 : options.id) || (options == null ? void 0 : options.shopId);
      if (!merchantId) {
        common_vendor.index.showToast({
          title: "缺少店铺信息",
          icon: "none"
        });
        setTimeout(() => {
          common_vendor.index.navigateBack();
        }, 1500);
        return;
      }
      loadShopInfo(merchantId);
    });
    common_vendor.onShow(() => {
      if (sellerId && store.user && store.user.id) {
        store.loadCartFromStorage(sellerId);
      }
    });
    return {
      statusBarHeight,
      navTotalHeight,
      contentTop,
      getImageUrl,
      shopInfo,
      categories,
      allProducts,
      loading,
      cartCount,
      totalPrice,
      uncategorizedProducts,
      categorizedProducts,
      groupedProducts,
      categoriesWithProducts,
      getProductsByCategory,
      goToProductDetail,
      goToCart,
      goToCheckout,
      handleNavBack,
      goHome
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
  var _a, _b, _c, _d;
  return common_vendor.e({
    a: common_vendor.p({
      type: "back",
      size: "22",
      color: "#333"
    }),
    b: common_vendor.o((...args) => $setup.handleNavBack && $setup.handleNavBack(...args)),
    c: common_vendor.p({
      type: "home",
      size: "22",
      color: "#333"
    }),
    d: common_vendor.o((...args) => $setup.goHome && $setup.goHome(...args)),
    e: common_vendor.t(((_a = $setup.shopInfo) == null ? void 0 : _a.name) || "店铺详情"),
    f: $setup.statusBarHeight + "px",
    g: $setup.getImageUrl((_b = $setup.shopInfo) == null ? void 0 : _b.image),
    h: common_vendor.t(((_c = $setup.shopInfo) == null ? void 0 : _c.name) || "店铺"),
    i: common_vendor.t(((_d = $setup.shopInfo) == null ? void 0 : _d.description) || "欢迎光临"),
    j: $setup.navTotalHeight + "px",
    k: $setup.loading
  }, $setup.loading ? {} : common_vendor.e({
    l: common_vendor.f($setup.categoriesWithProducts, (category, k0, i0) => {
      return {
        a: common_vendor.t(category.name),
        b: common_vendor.f($setup.groupedProducts[category.id], (product, k1, i1) => {
          return {
            a: $setup.getImageUrl(product.image),
            b: common_vendor.t(product.name),
            c: common_vendor.t(product.price),
            d: product.id,
            e: common_vendor.o(($event) => $setup.goToProductDetail(product), product.id)
          };
        }),
        c: category.id
      };
    }),
    m: $setup.categorizedProducts.length === 0
  }, $setup.categorizedProducts.length === 0 ? {
    n: common_vendor.p({
      type: "shop",
      size: "60",
      color: "#ccc"
    })
  } : {}), {
    o: $setup.contentTop + "px",
    p: $setup.cartCount > 0
  }, $setup.cartCount > 0 ? {
    q: common_vendor.p({
      type: "shop-filled",
      size: "28",
      color: "#fff"
    }),
    r: common_vendor.t($setup.cartCount),
    s: common_vendor.o((...args) => $setup.goToCart && $setup.goToCart(...args)),
    t: common_vendor.t($setup.totalPrice.toFixed(2)),
    v: common_vendor.o((...args) => $setup.goToCheckout && $setup.goToCheckout(...args))
  } : {
    w: common_vendor.p({
      type: "shop",
      size: "28",
      color: "#999"
    }),
    x: common_vendor.o((...args) => $setup.goToCart && $setup.goToCart(...args))
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-e68d3657"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/shop/detail.js.map
