// API接口封装
import { get, post, put, del } from '../utils/request';

// 用户相关API
export const login = (username, password) => {
  return post('/user/login', { username, password });
};

export const register = (user) => {
  return post('/user/register', user);
};

export const getUserInfo = (userId) => {
  return get('/user/info', { userId });
};

// 用户设置相关API
export const updateUserProfile = (user) => {
  return put('/user/update', user);
};

export const changePassword = (userId, oldPassword, newPassword) => {
  return post('/user/changePassword', null, { params: { userId, oldPassword, newPassword } });
};

export const updateUsername = (userId, username) => {
  return post('/user/update/username', null, { params: { userId, username } });
};

export const updateAvatar = (userId, avatar) => {
  return post('/user/update/avatar', null, { params: { userId, avatar } });
};

export const uploadFile = (filePath) => {
  return post('/common/upload', {}, { filePath });
};

// 店铺设置相关API
export const getShopSetting = (sellerId) => {
  return get('/admin/shop/info', { sellerId });
};

export const updateShopSetting = (shopSetting) => {
  return post('/admin/shop/update', shopSetting);
};

// 分类相关API
export const getCategoryByType = (type, sellerId) => {
  return get(`/admin/category/list/${type}`, { sellerId });
};

export const getCategoryById = (id, sellerId) => {
  return get(`/admin/category/get/${id}`, { sellerId });
};

export const addCategory = (category, operatorId, sellerId) => {
  return post('/admin/category/add', category, { params: { operatorId, sellerId } });
};

export const updateCategory = (category, operatorId, sellerId) => {
  return put('/admin/category/update', category, { params: { operatorId, sellerId } });
};

export const deleteCategory = (id, sellerId) => {
  return del(`/admin/category/delete/${id}`, null, { params: { sellerId } });
};

export const updateCategoryStatus = (id, status, operatorId, sellerId) => {
  return put(`/admin/category/status/${id}`, null, { params: { status, operatorId, sellerId } });
};

export const getAllCategories = (sellerId) => {
  return get('/admin/category/all', { sellerId });
};

/** 已通过平台审核的分类（菜品 type=1，套餐 type=2） */
export const getApprovedCategories = (sellerId, type, status = 1) => {
  return get('/admin/category/approved', { sellerId, type, status });
};

// 菜品相关API
export const getDishByCategoryId = (categoryId, sellerId) => {
  return get(`/admin/dish/list/${categoryId}`, { sellerId });
};

export const getDishById = (id, sellerId) => {
  return get(`/admin/dish/get/${id}`, { sellerId });
};

export const searchDishByName = (name, sellerId) => {
  return get('/admin/dish/search', { name, sellerId });
};

export const addDish = (dish, flavors, operatorId, sellerId) => {
  return post('/admin/dish/add', { dish, flavors, operatorId }, { params: { sellerId } });
};

export const updateDish = (dish, flavors, operatorId, sellerId) => {
  return put('/admin/dish/update', { dish, flavors, operatorId }, { params: { sellerId } });
};

export const deleteDish = (id, sellerId) => {
  return del(`/admin/dish/delete/${id}`, null, { params: { sellerId } });
};

export const batchDeleteDish = (ids, sellerId) => {
  return del('/admin/dish/batchDelete', null, { params: { ids, sellerId } });
};

export const updateDishStatus = (id, status, operatorId, sellerId) => {
  return put(`/admin/dish/status/${id}`, null, { params: { status, operatorId, sellerId } });
};

export const batchUpdateDishStatus = (ids, status, operatorId, sellerId) => {
  return put('/admin/dish/batchStatus', null, { params: { ids, status, operatorId, sellerId } });
};

export const getAllDishes = (sellerId) => {
  return get('/admin/dish/all', { sellerId });
};

// 套餐相关API
export const getSetmealByCategoryId = (categoryId, sellerId) => {
  return get(`/admin/setmeal/list/${categoryId}`, { sellerId });
};

export const getSetmealById = (id, sellerId) => {
  return get(`/admin/setmeal/get/${id}`, { sellerId });
};

export const addSetmeal = (setmeal, setmealDishes, operatorId, sellerId) => {
  return post('/admin/setmeal/add', { setmeal, setmealDishes }, { params: { operatorId, sellerId } });
};

export const updateSetmeal = (setmeal, setmealDishes, operatorId, sellerId) => {
  return put('/admin/setmeal/update', { setmeal, setmealDishes }, { params: { operatorId, sellerId } });
};

export const deleteSetmeal = (id, sellerId) => {
  return del(`/admin/setmeal/delete/${id}`, null, { params: { sellerId } });
};

export const batchDeleteSetmeal = (ids, sellerId) => {
  return del('/admin/setmeal/batchDelete', null, { params: { ids, sellerId } });
};

export const updateSetmealStatus = (id, status, operatorId, sellerId) => {
  return put(`/admin/setmeal/status/${id}`, null, { params: { status, operatorId, sellerId } });
};

export const batchUpdateSetmealStatus = (ids, status, operatorId, sellerId) => {
  return put('/admin/setmeal/batchStatus', null, { params: { ids, status, operatorId, sellerId } });
};

export const searchSetmealByName = (name, sellerId) => {
  return get('/admin/setmeal/search', { name, sellerId });
};

export const getAllSetmeals = (sellerId) => {
  return get('/admin/setmeal/all', { sellerId });
};

// 公开接口 - 获取在售商品
export const getOnSaleDishes = (sellerId) => {
  return get('/api/dish/onsale', { sellerId });
};

export const getOnSaleSetmeals = (sellerId) => {
  return get('/api/setmeal/onsale', { sellerId });
};

// 订单相关API
export const createOrder = (orderData) => {
  return post('/order/create', orderData);
};

export const getOrderList = (userId, status = null, page = 1, size = 10, orderNumber = null) => {
  const params = { userId, page, size };
  if (status !== null && status !== undefined) {
    params.status = status;
  }
  const kw = orderNumber != null ? String(orderNumber).trim() : '';
  if (kw) {
    params.orderNumber = kw;
  }
  return get('/order/list', params);
};

export const getOrderDetail = (id, userId) => {
  const params = {};
  if (userId != null && userId !== '') {
    params.userId = userId;
  }
  return get(`/order/get/${id}`, params);
};

export const payOrder = (orderId, userId) => {
  return post(`/order/pay/${orderId}`, null, { params: { userId } });
};

export const submitOrderFeedback = (body) => post('/order/feedback', body);

export const getRiderOrderView = (orderId, riderId) => {
  return get(`/order/rider-view/${orderId}`, { riderId });
};

/** 按商家用户 ID 查店铺（含食堂地址等，骑手/地图用） */
export const getShopBySeller = (sellerId) => get(`/shop/by-seller/${sellerId}`);

export const confirmReceipt = (orderId, userId) => {
  return put(`/order/confirm/${orderId}`, null, { params: { userId } });
};

// 商家订单相关API
export const getSellerOrderList = (sellerId, status = null, page = 1, size = 10) => {
  const params = { sellerId, page, size };
  if (status !== null && status !== undefined) {
    params.status = status;
  }
  return get('/order/seller/list', params);
};

export const searchSellerOrders = (sellerId, keyword, page = 1, size = 10) => {
  return get('/order/seller/search', { sellerId, keyword, page, size });
};

export const updateOrderStatus = (orderId, status) => {
  return put(`/order/status/${orderId}`, null, { params: { status } });
};

export const merchantMealReady = (orderId, sellerId) => {
  return put(`/order/merchant/${orderId}/meal-ready`, null, { params: { sellerId } });
};

/** 骑手 */
export const getRiderAvailableOrders = (riderId, page = 1, size = 10) => {
  return get('/rider/orders/available', { riderId, page, size });
};

export const getRiderMyOrders = (riderId, page = 1, size = 10) => {
  return get('/rider/orders/mine', { riderId, page, size });
};

export const riderAcceptOrder = (orderId, riderId) => {
  return post(`/rider/orders/${orderId}/accept`, null, { params: { riderId } });
};

export const riderDeliverOrder = (orderId, riderId) => {
  return post(`/rider/orders/${orderId}/deliver`, null, { params: { riderId } });
};

export const riderReportLocation = (riderId, lat, lng) => {
  return post('/rider/location', null, { params: { riderId, lat, lng } });
};

/** 系统管理员 */
export const sysadminPendingShops = (adminId) => {
  return get('/sysadmin/shops/pending', { adminId });
};

/** 管理员：店铺管理/监管（店铺+商品+分类+排序分类） */
export const sysadminManageShops = (adminId) => {
  return get('/sysadmin/shops/manage', { adminId });
};

/** 待审商家用户（含账号信息） */
export const sysadminPendingSellerUsers = (adminId) => {
  return get('/sysadmin/users/pending-sellers', { adminId });
};

/** 待审骑手用户 */
export const sysadminPendingRiderUsers = (adminId) => {
  return get('/sysadmin/users/pending-riders', { adminId });
};

/** 管理员：用户维护列表 */
export const sysadminManageUsers = (adminId) => {
  return get('/sysadmin/users/manage', { adminId });
};

/** 管理员：维护用户资料 */
export const sysadminUpdateUser = (userId, adminId, payload) => {
  return put(`/sysadmin/users/${userId}/manage`, payload, { params: { adminId } });
};

/** 审核骑手账号：auditStatus 1 通过 2 拒绝 */
export const sysadminAuditRiderUser = (userId, adminId, auditStatus) => {
  return put(`/sysadmin/users/riders/${userId}/audit`, null, { params: { adminId, auditStatus } });
};

export const sysadminAuditShop = (shopId, adminId, auditStatus, rejectReason) => {
  const params = { adminId, auditStatus };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return put(`/sysadmin/shops/${shopId}/audit`, null, { params });
};

export const sysadminPendingDishes = (adminId) => {
  return get('/sysadmin/dishes/pending', { adminId });
};

export const sysadminPendingSetmeals = (adminId) => {
  return get('/sysadmin/setmeals/pending', { adminId });
};

/** 管理端套餐详情；修改待审可传 sellerAuditItemId 查看卖家提交的描述等 */
export const sysadminSetmealAdminDetail = (setmealId, sellerId, adminId, sellerAuditItemId = null) => {
  const params = { sellerId, adminId };
  if (sellerAuditItemId != null && sellerAuditItemId !== undefined && !Number.isNaN(Number(sellerAuditItemId))) {
    params.sellerAuditItemId = Number(sellerAuditItemId);
  }
  return get(`/sysadmin/setmeals/${setmealId}/admin-detail`, params);
};

export const sysadminAuditDish = (dishId, adminId, reviewStatus, rejectReason) => {
  const params = { adminId, reviewStatus };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return put(`/sysadmin/dishes/${dishId}/audit`, null, { params });
};

export const sysadminAuditSetmeal = (setmealId, adminId, reviewStatus, rejectReason) => {
  const params = { adminId, reviewStatus };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return put(`/sysadmin/setmeals/${setmealId}/audit`, null, { params });
};

export const sysadminPendingCategories = (adminId) => {
  return get('/sysadmin/categories/pending', { adminId });
};

export const sysadminPendingSortCategories = (adminId) => {
  return get('/sysadmin/sort-categories/pending', { adminId });
};

export const sysadminAuditCategory = (categoryId, adminId, reviewStatus, rejectReason) => {
  const params = { adminId, reviewStatus };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return put(`/sysadmin/categories/${categoryId}/audit`, null, { params });
};

export const sysadminAuditSortCategory = (sortCategoryId, adminId, reviewStatus, rejectReason) => {
  const params = { adminId, reviewStatus };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return put(`/sysadmin/sort-categories/${sortCategoryId}/audit`, null, { params });
};

export const sysadminOrders = (adminId, page = 1, size = 20, status = null) => {
  const params = { adminId, page, size };
  if (status !== null && status !== undefined) {
    params.status = status;
  }
  return get('/sysadmin/orders', params);
};

export const sysadminFeedbacks = (adminId) => get('/sysadmin/feedbacks', { adminId });

export const sysadminFeedbackDetail = (adminId, feedbackId) =>
  get(`/sysadmin/feedbacks/${feedbackId}`, { adminId });

export const sysadminSellerAuditPending = (adminId) => get('/sysadmin/seller-audit/pending', { adminId });

export const sysadminSellerAuditApprove = (adminId, itemId) =>
  put(`/sysadmin/seller-audit/${itemId}/approve`, null, { params: { adminId } });

export const sysadminSellerAuditReject = (adminId, itemId, rejectReason) => {
  const params = { adminId };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return put(`/sysadmin/seller-audit/${itemId}/reject`, null, { params });
};

/** 商家：审核详情列表 */
export const getSellerAuditItems = (sellerId) => get('/seller/audit/items', { sellerId });

// 地址相关API
export const getAddressList = (userId) => {
  console.log('getAddressList called with userId:', userId);
  return get(`/address/list/${userId}`);
};

// 店铺相关API
export const getShopList = () => {
  return get('/shop/list');
};

export const getShopDetail = (shopId) => {
  return get(`/shop/detail/${shopId}`);
};

// 排序分类相关API
export const getSortCategories = (sellerId) => {
  return get('/sortCategory/list', { sellerId });
};

export const addAddress = (address) => {
  return post('/address/add', address);
};

export const updateAddress = (address) => {
  return put('/address/update', address);
};

export const deleteAddress = (id, userId) => {
  return del(`/address/delete/${id}`, null, { params: { userId } });
};

export const setDefaultAddress = (id, userId) => {
  return put(`/address/default/${id}`, null, { params: { userId } });
};

// 购物车相关 API
export const addToCart = (cartItem) => {
  return post('/shoppingCart/add', cartItem);
};

export const updateCartItem = (params) => {
  return put('/shoppingCart/update', params);
};

export const getCartList = (userId, shopId) => {
  return get('/shoppingCart/list', { userId, shopId });
};

export const clearCart = (userId, shopId) => {
  return del('/shoppingCart/clean', null, { params: { userId, shopId } });
};

export const deleteCartItem = (id) => {
  return del(`/shoppingCart/${id}`);
};

export const batchDeleteCartItem = (ids) => {
  return del('/shoppingCart/batch', ids);
};

// 推荐菜品相关 API
export const getRecommendedDishes = (userId, limit = 10) => {
  return get(`/recommend/user/${userId}`, { limit });
};

export default {
  login,
  register,
  getUserInfo,
  updateUserProfile,
  changePassword,
  updateUsername,
  updateAvatar,
  uploadFile,
  // 分类相关
  getCategoryByType,
  getCategoryById,
  addCategory,
  updateCategory,
  deleteCategory,
  updateCategoryStatus,
  getAllCategories,
  // 菜品相关
  getDishByCategoryId,
  getDishById,
  searchDishByName,
  addDish,
  updateDish,
  deleteDish,
  batchDeleteDish,
  updateDishStatus,
  batchUpdateDishStatus,
  getAllDishes,
  // 套餐相关
  getSetmealByCategoryId,
  getSetmealById,
  addSetmeal,
  updateSetmeal,
  deleteSetmeal,
  batchDeleteSetmeal,
  updateSetmealStatus,
  batchUpdateSetmealStatus,
  searchSetmealByName,
  getAllSetmeals,
  // 公开接口 - 获取在售商品
  getOnSaleDishes,
  getOnSaleSetmeals,
  // 订单相关
  createOrder,
  getOrderList,
  getOrderDetail,
  payOrder,
  submitOrderFeedback,
  getRiderOrderView,
  getShopBySeller,
  confirmReceipt,
  getSellerOrderList,
  searchSellerOrders,
  updateOrderStatus,
  merchantMealReady,
  getRiderAvailableOrders,
  getRiderMyOrders,
  riderAcceptOrder,
  riderDeliverOrder,
  riderReportLocation,
  sysadminPendingShops,
  sysadminManageShops,
  sysadminPendingSellerUsers,
  sysadminPendingRiderUsers,
  sysadminManageUsers,
  sysadminUpdateUser,
  sysadminAuditRiderUser,
  sysadminAuditShop,
  sysadminPendingDishes,
  sysadminPendingSetmeals,
  sysadminSetmealAdminDetail,
  sysadminAuditDish,
  sysadminAuditSetmeal,
  sysadminOrders,
  sysadminFeedbacks,
  sysadminFeedbackDetail,
  sysadminSellerAuditPending,
  sysadminSellerAuditApprove,
  sysadminSellerAuditReject,
  getSellerAuditItems,
  // 地址相关
  getAddressList,
  addAddress,
  updateAddress,
  deleteAddress,
  setDefaultAddress,
  // 店铺相关
  getShopList,
  getShopDetail,
  // 排序分类相关
  getSortCategories,
  // 购物车相关
  addToCart,
  updateCartItem,
  getCartList,
  clearCart,
  deleteCartItem,
  batchDeleteCartItem
};
