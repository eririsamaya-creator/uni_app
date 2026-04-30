"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const utils_config = require("../../utils/config.js");
const _sfc_main = {
  setup() {
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "/static/uploads/默认.png";
      return utils_config.resolveAssetUrl(imagePath);
    };
    const store = store_index.useStore();
    let id, type, shopId, merchantId;
    common_vendor.onLoad((options) => {
      common_vendor.index.__f__("log", "at pages/dish/detail.vue:96", "onLoad options:", options);
      id = options == null ? void 0 : options.id;
      type = (options == null ? void 0 : options.type) || "dish";
      shopId = (options == null ? void 0 : options.shopId) || (options == null ? void 0 : options.sellerId);
      merchantId = (options == null ? void 0 : options.merchantId) || null;
      common_vendor.index.__f__("log", "at pages/dish/detail.vue:102", "商品详情页参数:", {
        id,
        type,
        shopId,
        merchantId
      });
      common_vendor.index.setNavigationBarTitle({
        title: type === "dish" ? "菜品详情" : "套餐详情"
      });
      if (!id) {
        common_vendor.index.__f__("error", "at pages/dish/detail.vue:116", "缺少 id 参数！options:", options);
        common_vendor.index.showToast({
          title: "参数错误，无法加载详情",
          icon: "none",
          duration: 2e3
        });
        setTimeout(() => {
          common_vendor.index.navigateBack();
        }, 1500);
        return;
      }
      if (shopId && store.user && store.user.id) {
        store.loadCartFromStorage(shopId).then(() => {
          cartCount.value = store.getCartCountByShopId(shopId);
        });
      }
      loadDishDetail();
    });
    const dish = common_vendor.ref({
      id: "",
      name: "",
      price: 0,
      description: "",
      image: "",
      flavors: [],
      setmealDishes: []
    });
    const quantity = common_vendor.ref(1);
    const cartCount = common_vendor.ref(shopId ? store.getCartCountByShopId(shopId) : 0);
    common_vendor.onMounted(() => {
      if (id) {
        loadDishDetail();
      }
    });
    const loadDishDetail = async () => {
      if (!id) {
        common_vendor.index.showToast({
          title: "参数错误，无法加载详情",
          icon: "none"
        });
        return;
      }
      common_vendor.index.__f__("log", "at pages/dish/detail.vue:174", "开始加载详情:", { id, type, shopId });
      const cacheKey = `${type}_${id}_${shopId || "none"}`;
      try {
        const cachedData = common_vendor.index.getStorageSync(cacheKey);
        if (cachedData) {
          common_vendor.index.__f__("log", "at pages/dish/detail.vue:183", "从缓存加载数据");
          dish.value = cachedData;
          if (!dish.value.description) {
            dish.value.description = "无";
          }
          return;
        }
        common_vendor.index.__f__("log", "at pages/dish/detail.vue:193", "从 API 加载数据，type:", type);
        if (type === "dish") {
          common_vendor.index.__f__("log", "at pages/dish/detail.vue:196", "调用 getDishById, id:", id, "shopId:", shopId);
          const dishDetail = await api_index.getDishById(id, shopId);
          common_vendor.index.__f__("log", "at pages/dish/detail.vue:198", "菜品详情响应:", dishDetail);
          if (dishDetail && dishDetail.data) {
            dish.value = dishDetail.data;
            if (!dish.value.description) {
              dish.value.description = "无";
            }
            common_vendor.index.setStorageSync(cacheKey, dish.value);
          } else {
            common_vendor.index.showToast({
              title: "获取菜品信息失败",
              icon: "none"
            });
          }
        } else if (type === "setmeal") {
          if (!shopId) {
            common_vendor.index.__f__("error", "at pages/dish/detail.vue:216", "缺少 shopId 参数");
            common_vendor.index.showToast({
              title: "缺少商家 ID",
              icon: "none"
            });
            return;
          }
          common_vendor.index.__f__("log", "at pages/dish/detail.vue:223", "调用 getSetmealById, id:", id, "shopId:", shopId);
          const setmealDetail = await api_index.getSetmealById(id, shopId);
          common_vendor.index.__f__("log", "at pages/dish/detail.vue:225", "套餐详情响应:", setmealDetail);
          if (setmealDetail && setmealDetail.data) {
            dish.value = setmealDetail.data;
            if (!dish.value.description) {
              dish.value.description = "无";
            }
            common_vendor.index.setStorageSync(cacheKey, dish.value);
          } else {
            common_vendor.index.__f__("error", "at pages/dish/detail.vue:235", "获取套餐信息失败:", setmealDetail);
            common_vendor.index.showToast({
              title: "获取套餐信息失败",
              icon: "none"
            });
          }
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/dish/detail.vue:243", "加载详情失败:", error);
        common_vendor.index.showToast({
          title: "加载失败，请重试",
          icon: "none"
        });
      }
    };
    const handleIncrease = () => {
      quantity.value++;
    };
    const handleDecrease = () => {
      if (quantity.value > 1) {
        quantity.value--;
      }
    };
    const handleAddToCart = async () => {
      const item = {
        id: dish.value.id,
        name: dish.value.name,
        price: dish.value.price,
        image: dish.value.image,
        quantity: quantity.value,
        type
      };
      await store.addToCart(item, shopId);
      cartCount.value = store.getCartCountByShopId(shopId);
      common_vendor.index.showToast({
        title: "添加成功",
        icon: "success"
      });
    };
    const handleBuyNow = () => {
      if (!store.user || !store.user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        common_vendor.index.navigateTo({ url: "/pages/auth/login" });
        return;
      }
      if (!shopId) {
        common_vendor.index.showToast({ title: "缺少商家信息", icon: "none" });
        return;
      }
      const displayName = dish.value.name;
      const items = [
        {
          id: `buynow_${dish.value.id}_${Date.now()}`,
          name: displayName,
          price: dish.value.price,
          image: dish.value.image,
          quantity: quantity.value,
          dishId: type === "dish" ? dish.value.id : null,
          setmealId: type === "setmeal" ? dish.value.id : null
        }
      ];
      try {
        common_vendor.index.setStorageSync("__waimai_confirm_buy_now", JSON.stringify({ items }));
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/dish/detail.vue:308", e);
        common_vendor.index.showToast({ title: "无法跳转，请重试", icon: "none" });
        return;
      }
      const mid = merchantId ? `&merchantId=${encodeURIComponent(merchantId)}` : "";
      common_vendor.index.navigateTo({
        url: `/pages/order/confirm?shopId=${encodeURIComponent(shopId)}&buyNow=1${mid}`
      });
    };
    const handleCart = () => {
      common_vendor.index.__f__("log", "at pages/dish/detail.vue:320", "查看购物车，shopId:", shopId);
      if (!shopId) {
        common_vendor.index.showToast({
          title: "缺少商家 ID",
          icon: "none"
        });
        return;
      }
      const mid = merchantId ? "&merchantId=" + encodeURIComponent(merchantId) : "";
      const url = "/pages/cart/cart?shopId=" + encodeURIComponent(shopId) + mid;
      common_vendor.index.__f__("log", "at pages/dish/detail.vue:331", "跳转 URL:", url);
      common_vendor.index.navigateTo({
        url,
        fail: (err) => {
          common_vendor.index.__f__("error", "at pages/dish/detail.vue:335", "navigateTo 失败:", err);
        }
      });
    };
    const navigateToDishDetail = (dishId) => {
      const mid = merchantId ? `&merchantId=${encodeURIComponent(merchantId)}` : "";
      common_vendor.index.navigateTo({
        url: `/pages/dish/detail?id=${dishId}&type=dish&shopId=${encodeURIComponent(shopId)}${mid}`
      });
    };
    common_vendor.onShow(() => {
      if (shopId && store.user && store.user.id) {
        store.loadCartFromStorage(shopId).then(() => {
          cartCount.value = store.getCartCountByShopId(shopId);
        });
      }
    });
    return {
      getImageUrl,
      dish,
      quantity,
      cartCount,
      type,
      shopId,
      handleIncrease,
      handleDecrease,
      handleAddToCart,
      handleBuyNow,
      handleCart,
      navigateToDishDetail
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
    a: !$setup.dish.id
  }, !$setup.dish.id ? {} : {
    b: $setup.getImageUrl($setup.dish.image)
  }, {
    c: $setup.dish.id
  }, $setup.dish.id ? common_vendor.e({
    d: common_vendor.t($setup.dish.name),
    e: common_vendor.t($setup.dish.price),
    f: common_vendor.t($setup.dish.description || "无"),
    g: $setup.dish.flavors && $setup.dish.flavors.length > 0
  }, $setup.dish.flavors && $setup.dish.flavors.length > 0 ? {
    h: common_vendor.f($setup.dish.flavors, (flavor, k0, i0) => {
      return {
        a: common_vendor.f(flavor.value.split(","), (raw, index, i1) => {
          return {
            a: common_vendor.t(raw.trim()),
            b: String(flavor.id) + "-" + index
          };
        }),
        b: flavor.id
      };
    })
  } : {}, {
    i: $setup.dish.setmealDishes && $setup.dish.setmealDishes.length > 0
  }, $setup.dish.setmealDishes && $setup.dish.setmealDishes.length > 0 ? {
    j: common_vendor.f($setup.dish.setmealDishes, (setmealDish, index, i0) => {
      return common_vendor.e({
        a: setmealDish.image
      }, setmealDish.image ? {
        b: $setup.getImageUrl(setmealDish.image)
      } : {}, {
        c: common_vendor.t(setmealDish.name || setmealDish.dishName),
        d: common_vendor.t(setmealDish.price),
        e: common_vendor.t(setmealDish.copies),
        f: index,
        g: common_vendor.o(($event) => $setup.navigateToDishDetail(setmealDish.dishId), index)
      });
    })
  } : {}) : {}, {
    k: common_vendor.p({
      type: "shop-filled",
      size: "24",
      color: "#333"
    }),
    l: $setup.cartCount > 0
  }, $setup.cartCount > 0 ? {
    m: common_vendor.t($setup.cartCount)
  } : {}, {
    n: common_vendor.o((...args) => $setup.handleCart && $setup.handleCart(...args)),
    o: common_vendor.o($setup.handleDecrease),
    p: common_vendor.p({
      type: "minus",
      size: "20",
      color: "#333"
    }),
    q: common_vendor.t($setup.quantity),
    r: common_vendor.o($setup.handleIncrease),
    s: common_vendor.p({
      type: "plus",
      size: "20",
      color: "#333"
    }),
    t: common_vendor.o((...args) => $setup.handleAddToCart && $setup.handleAddToCart(...args)),
    v: common_vendor.o((...args) => $setup.handleBuyNow && $setup.handleBuyNow(...args))
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-de90b20a"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/dish/detail.js.map
