// 封装本地存储
export const storage = {
  // 存储数据
  set(key, value) {
    uni.setStorageSync(key, value);
  },
  
  // 获取数据
  get(key) {
    return uni.getStorageSync(key);
  },
  
  // 删除数据
  remove(key) {
    uni.removeStorageSync(key);
  },
  
  // 清空所有数据
  clear() {
    uni.clearStorageSync();
  },
  
  // 保存用户信息
  saveUserInfo(userInfo) {
    this.set('userInfo', userInfo);
  },
  
  // 获取用户信息
  getUserInfo() {
    return this.get('userInfo');
  },
  
  // 删除用户信息
  removeUserInfo() {
    this.remove('userInfo');
  },
  
  // 保存购物车数据
  saveCart(cartData) {
    this.set('cart', cartData);
  },
  
  // 获取购物车数据
  getCart() {
    return this.get('cart') || [];
  },
  
  // 清空购物车
  clearCart() {
    this.remove('cart');
  }
};

export default storage;