"use strict";
const common_vendor = require("../common/vendor.js");
const storage = {
  // 存储数据
  set(key, value) {
    common_vendor.index.setStorageSync(key, value);
  },
  // 获取数据
  get(key) {
    return common_vendor.index.getStorageSync(key);
  },
  // 删除数据
  remove(key) {
    common_vendor.index.removeStorageSync(key);
  },
  // 清空所有数据
  clear() {
    common_vendor.index.clearStorageSync();
  },
  // 保存用户信息
  saveUserInfo(userInfo) {
    this.set("userInfo", userInfo);
  },
  // 获取用户信息
  getUserInfo() {
    return this.get("userInfo");
  },
  // 删除用户信息
  removeUserInfo() {
    this.remove("userInfo");
  },
  // 保存购物车数据
  saveCart(cartData) {
    this.set("cart", cartData);
  },
  // 获取购物车数据
  getCart() {
    return this.get("cart") || [];
  },
  // 清空购物车
  clearCart() {
    this.remove("cart");
  }
};
exports.storage = storage;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/storage.js.map
