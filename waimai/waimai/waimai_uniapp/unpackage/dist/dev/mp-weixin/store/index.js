"use strict";
const common_vendor = require("../common/vendor.js");
const utils_storage = require("../utils/storage.js");
const api_index = require("../api/index.js");
const state = common_vendor.reactive({
  // 用户信息
  user: utils_storage.storage.getUserInfo() || {
    id: null,
    username: "",
    nickname: "",
    phone: "",
    avatar: "",
    role: "BUYER"
  },
  // 购物车商品 - 按 shopId 分组 (使用数据库后，初始化为空)
  cartItems: {},
  // 地址列表
  addresses: [],
  // 订单列表
  orders: []
});
const methods = {
  // 用户相关
  setUser(userInfo) {
    state.user = userInfo;
    utils_storage.storage.saveUserInfo(userInfo);
  },
  logout() {
    state.user = {
      id: null,
      username: "",
      nickname: "",
      phone: "",
      avatar: "",
      role: "BUYER"
    };
    utils_storage.storage.removeUserInfo();
  },
  // 购物车相关
  async addToCart(item, shopId) {
    if (!shopId) {
      common_vendor.index.__f__("error", "at store/index.js:51", "shopId is required for addToCart");
      return;
    }
    if (!state.user || !state.user.id) {
      common_vendor.index.__f__("error", "at store/index.js:56", "用户未登录");
      common_vendor.index.showToast({
        title: "请先登录",
        icon: "none"
      });
      return;
    }
    try {
      const cartItem = {
        userId: state.user.id,
        shopId,
        name: item.name,
        image: item.image,
        price: item.price,
        number: item.quantity || 1
      };
      if (item.type === "dish" || !item.type) {
        cartItem.dishId = item.id;
      } else if (item.type === "setmeal") {
        cartItem.setmealId = item.id;
      }
      common_vendor.index.__f__("log", "at store/index.js:82", "添加到购物车:", cartItem);
      const response = await api_index.addToCart(cartItem);
      common_vendor.index.__f__("log", "at store/index.js:86", "添加到购物车响应:", response);
      if (response.code === 200) {
        await methods.loadCartFromStorage(shopId);
      } else {
        common_vendor.index.showToast({
          title: response.message || "添加失败",
          icon: "none"
        });
      }
    } catch (error) {
      common_vendor.index.__f__("error", "at store/index.js:98", "添加到购物车失败:", error);
      common_vendor.index.showToast({
        title: "添加失败",
        icon: "none"
      });
    }
  },
  async removeFromCart(itemId, shopId) {
    if (!state.user || !state.user.id) {
      common_vendor.index.__f__("error", "at store/index.js:108", "用户未登录");
      return;
    }
    try {
      const response = await api_index.deleteCartItem(itemId);
      common_vendor.index.__f__("log", "at store/index.js:115", "删除购物车响应:", response);
      if (response.code === 200) {
        await methods.loadCartFromStorage(shopId);
      }
    } catch (error) {
      common_vendor.index.__f__("error", "at store/index.js:122", "删除购物车失败:", error);
    }
  },
  async updateCartItemQuantity(itemId, quantity, shopId) {
    if (!state.user || !state.user.id) {
      common_vendor.index.__f__("error", "at store/index.js:128", "用户未登录");
      return;
    }
    try {
      const cartItems = state.cartItems[shopId] || [];
      const item = cartItems.find((item2) => item2.id === itemId);
      if (!item) {
        common_vendor.index.__f__("error", "at store/index.js:138", "购物车项不存在");
        return;
      }
      const response = await api_index.updateCartItem({
        userId: state.user.id,
        shopId,
        dishId: item.dishId,
        setmealId: item.setmealId,
        number: quantity
      });
      common_vendor.index.__f__("log", "at store/index.js:150", "更新购物车响应:", response);
      if (response.code === 200) {
        await methods.loadCartFromStorage(shopId);
      }
    } catch (error) {
      common_vendor.index.__f__("error", "at store/index.js:157", "更新购物车失败:", error);
    }
  },
  async clearCart(shopId) {
    if (!state.user || !state.user.id) {
      common_vendor.index.__f__("error", "at store/index.js:163", "用户未登录");
      return;
    }
    try {
      const response = await api_index.clearCart(state.user.id, shopId);
      common_vendor.index.__f__("log", "at store/index.js:170", "清空购物车响应:", response);
      if (response.code === 200) {
        state.cartItems = {};
      }
    } catch (error) {
      common_vendor.index.__f__("error", "at store/index.js:176", "清空购物车失败:", error);
    }
  },
  async loadCartFromStorage(shopId) {
    if (!state.user || !state.user.id || !shopId) {
      state.cartItems = {};
      return;
    }
    try {
      const response = await api_index.getCartList(state.user.id, shopId);
      common_vendor.index.__f__("log", "at store/index.js:189", "获取购物车响应:", response);
      if (response.code === 200 && response.data) {
        const key = String(shopId);
        const cartItemsMap = {};
        cartItemsMap[key] = response.data.map((item) => ({
          id: item.id,
          name: item.name,
          price: item.price,
          image: item.image,
          quantity: item.number,
          dishId: item.dishId,
          setmealId: item.setmealId
        }));
        state.cartItems = cartItemsMap;
        common_vendor.index.__f__("log", "at store/index.js:205", "加载购物车成功:", state.cartItems);
      } else {
        state.cartItems = {};
      }
    } catch (error) {
      common_vendor.index.__f__("error", "at store/index.js:210", "加载购物车失败:", error);
      state.cartItems = {};
    }
  },
  getCartItemsByShopId(shopId) {
    if (shopId == null || shopId === "")
      return [];
    const s = String(shopId);
    const map = state.cartItems;
    return map[s] || map[shopId] || (Number.isFinite(Number(s)) ? map[Number(s)] : null) || [];
  },
  getCartCountByShopId(shopId) {
    const items = methods.getCartItemsByShopId(shopId);
    return items.reduce((total, item) => total + item.quantity, 0);
  },
  // 地址相关
  setAddresses(addresses) {
    state.addresses = addresses;
  },
  getAddressById(id) {
    const idStr = String(id);
    return state.addresses.find((address) => String(address.id) === idStr);
  },
  removeAddress(id) {
    const idStr = String(id);
    state.addresses = state.addresses.filter((address) => String(address.id) !== idStr);
  },
  setDefaultAddress(id) {
    const idStr = String(id);
    state.addresses.forEach((address) => {
      address.isDefault = String(address.id) === idStr ? 1 : 0;
    });
  },
  async loadAddresses() {
    try {
      const response = await api_index.getAddressList(state.user.id);
      if (response.code === 200) {
        state.addresses = response.data;
      }
    } catch (error) {
      common_vendor.index.__f__("error", "at store/index.js:260", "加载地址列表失败:", error);
    }
  },
  // 订单相关
  setOrders(orders) {
    state.orders = orders;
  },
  addOrder(order) {
    state.orders.unshift(order);
    common_vendor.index.__f__("log", "at store/index.js:271", "添加订单:", order);
  },
  updateOrderStatus(orderId, newStatus) {
    const order = state.orders.find((o) => o.id === orderId);
    if (order) {
      order.status = newStatus;
      common_vendor.index.__f__("log", "at store/index.js:278", "更新订单状态:", orderId, newStatus);
    }
  }
};
function useStore() {
  return {
    get user() {
      return state.user;
    },
    get cartItems() {
      return state.cartItems;
    },
    get addresses() {
      return state.addresses;
    },
    get orders() {
      return state.orders;
    },
    ...methods
  };
}
exports.useStore = useStore;
//# sourceMappingURL=../../.sourcemap/mp-weixin/store/index.js.map
