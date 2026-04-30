"use strict";
const common_vendor = require("../../common/vendor.js");
const store_index = require("../../store/index.js");
const utils_config = require("../../utils/config.js");
const _sfc_main = {
  setup() {
    const store = store_index.useStore();
    let shopId = null;
    let merchantId = null;
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "/static/uploads/默认.png";
      return utils_config.resolveAssetUrl(imagePath);
    };
    common_vendor.onLoad((options) => {
      common_vendor.index.__f__("log", "at pages/cart/cart.vue:64", "onLoad options:", options);
      shopId = (options == null ? void 0 : options.shopId) || null;
      merchantId = (options == null ? void 0 : options.merchantId) || null;
      common_vendor.index.__f__("log", "at pages/cart/cart.vue:67", "购物车页面 - shopId:", shopId, "merchantId:", merchantId);
    });
    const cartItems = common_vendor.ref([]);
    const loadCartItems = () => {
      if (!shopId) {
        common_vendor.index.__f__("log", "at pages/cart/cart.vue:76", "shopId 为空，返回空数组");
        cartItems.value = [];
        return;
      }
      const shopIdStr = String(shopId);
      const items = store.getCartItemsByShopId(shopIdStr);
      common_vendor.index.__f__("log", "at pages/cart/cart.vue:83", "购物车商品:", items, "shopId:", shopIdStr);
      cartItems.value = items;
    };
    const totalPrice = common_vendor.computed(() => {
      return cartItems.value.reduce((total, item) => {
        return total + item.price * item.quantity;
      }, 0);
    });
    const increaseCount = async (item) => {
      await store.updateCartItemQuantity(item.id, item.quantity + 1, shopId);
      loadCartItems();
    };
    const decreaseCount = async (item) => {
      if (item.quantity > 1) {
        await store.updateCartItemQuantity(item.id, item.quantity - 1, shopId);
        loadCartItems();
      }
    };
    const removeFromCart = async (id) => {
      await store.removeFromCart(id, shopId);
      loadCartItems();
    };
    const goShopping = () => {
      if (merchantId) {
        common_vendor.index.redirectTo({
          url: `/pages/shop/detail?merchantId=${encodeURIComponent(merchantId)}`
        });
        return;
      }
      const pages = getCurrentPages();
      if (pages.length > 1) {
        common_vendor.index.navigateBack();
        return;
      }
      common_vendor.index.switchTab({
        url: "/pages/index/index"
      });
    };
    const goToCheckout = () => {
      if (!store.user || !store.user.id) {
        common_vendor.index.__f__("log", "at pages/cart/cart.vue:139", "用户未登录:", store.user);
        common_vendor.index.showToast({
          title: "请先登录",
          icon: "none"
        });
        common_vendor.index.navigateTo({
          url: "/pages/auth/login"
        });
        return;
      }
      common_vendor.index.__f__("log", "at pages/cart/cart.vue:150", "去结算，shopId:", shopId);
      common_vendor.index.navigateTo({
        url: `/pages/order/confirm?shopId=${shopId}`
      });
    };
    const refreshCart = async () => {
      if (shopId && store.user && store.user.id) {
        await store.loadCartFromStorage(shopId);
        loadCartItems();
      }
    };
    common_vendor.onMounted(async () => {
      common_vendor.index.__f__("log", "at pages/cart/cart.vue:165", "购物车页面加载，shopId:", shopId);
      await refreshCart();
    });
    common_vendor.onShow(() => {
      refreshCart();
    });
    return {
      getImageUrl,
      cartItems,
      totalPrice,
      increaseCount,
      decreaseCount,
      removeFromCart,
      goShopping,
      goToCheckout
    };
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: $setup.cartItems.length === 0
  }, $setup.cartItems.length === 0 ? {
    b: common_vendor.o((...args) => $setup.goShopping && $setup.goShopping(...args))
  } : {
    c: common_vendor.f($setup.cartItems, (item, k0, i0) => {
      return {
        a: $setup.getImageUrl(item.image),
        b: common_vendor.t(item.name),
        c: common_vendor.t(item.price.toFixed(2)),
        d: common_vendor.o(($event) => $setup.decreaseCount(item), item.id),
        e: item.quantity <= 1,
        f: common_vendor.t(item.quantity),
        g: common_vendor.o(($event) => $setup.increaseCount(item), item.id),
        h: common_vendor.o(($event) => $setup.removeFromCart(item.id), item.id),
        i: item.id
      };
    })
  }, {
    d: $setup.cartItems.length > 0
  }, $setup.cartItems.length > 0 ? {
    e: common_vendor.t($setup.totalPrice.toFixed(2)),
    f: common_vendor.o((...args) => $setup.goToCheckout && $setup.goToCheckout(...args))
  } : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-c91e7611"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/cart/cart.js.map
