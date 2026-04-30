"use strict";
const common_vendor = require("../common/vendor.js");
const utils_request = require("../utils/request.js");
const login = (username, password) => {
  return utils_request.post("/user/login", { username, password });
};
const register = (user) => {
  return utils_request.post("/user/register", user);
};
const getUserInfo = (userId) => {
  return utils_request.get("/user/info", { userId });
};
const updateUserProfile = (user) => {
  return utils_request.put("/user/update", user);
};
const changePassword = (userId, oldPassword, newPassword) => {
  return utils_request.post("/user/changePassword", null, { params: { userId, oldPassword, newPassword } });
};
const updateUsername = (userId, username) => {
  return utils_request.post("/user/update/username", null, { params: { userId, username } });
};
const getShopSetting = (sellerId) => {
  return utils_request.get("/admin/shop/info", { sellerId });
};
const updateShopSetting = (shopSetting) => {
  return utils_request.post("/admin/shop/update", shopSetting);
};
const getCategoryById = (id, sellerId) => {
  return utils_request.get(`/admin/category/get/${id}`, { sellerId });
};
const addCategory = (category, operatorId, sellerId) => {
  return utils_request.post("/admin/category/add", category, { params: { operatorId, sellerId } });
};
const updateCategory = (category, operatorId, sellerId) => {
  return utils_request.put("/admin/category/update", category, { params: { operatorId, sellerId } });
};
const deleteCategory = (id, sellerId) => {
  return utils_request.del(`/admin/category/delete/${id}`, null, { params: { sellerId } });
};
const getAllCategories = (sellerId) => {
  return utils_request.get("/admin/category/all", { sellerId });
};
const getDishById = (id, sellerId) => {
  return utils_request.get(`/admin/dish/get/${id}`, { sellerId });
};
const batchDeleteDish = (ids, sellerId) => {
  return utils_request.del("/admin/dish/batchDelete", null, { params: { ids, sellerId } });
};
const batchUpdateDishStatus = (ids, status, operatorId, sellerId) => {
  return utils_request.put("/admin/dish/batchStatus", null, { params: { ids, status, operatorId, sellerId } });
};
const getSetmealById = (id, sellerId) => {
  return utils_request.get(`/admin/setmeal/get/${id}`, { sellerId });
};
const deleteSetmeal = (id, sellerId) => {
  return utils_request.del(`/admin/setmeal/delete/${id}`, null, { params: { sellerId } });
};
const batchDeleteSetmeal = (ids, sellerId) => {
  return utils_request.del("/admin/setmeal/batchDelete", null, { params: { ids, sellerId } });
};
const getAllSetmeals = (sellerId) => {
  return utils_request.get("/admin/setmeal/all", { sellerId });
};
const getOnSaleDishes = (sellerId) => {
  return utils_request.get("/api/dish/onsale", { sellerId });
};
const getOnSaleSetmeals = (sellerId) => {
  return utils_request.get("/api/setmeal/onsale", { sellerId });
};
const createOrder = (orderData) => {
  return utils_request.post("/order/create", orderData);
};
const getOrderList = (userId, status = null, page = 1, size = 10, orderNumber = null) => {
  const params = { userId, page, size };
  if (status !== null && status !== void 0) {
    params.status = status;
  }
  const kw = orderNumber != null ? String(orderNumber).trim() : "";
  if (kw) {
    params.orderNumber = kw;
  }
  return utils_request.get("/order/list", params);
};
const getOrderDetail = (id, userId) => {
  const params = {};
  if (userId != null && userId !== "") {
    params.userId = userId;
  }
  return utils_request.get(`/order/get/${id}`, params);
};
const payOrder = (orderId, userId) => {
  return utils_request.post(`/order/pay/${orderId}`, null, { params: { userId } });
};
const submitOrderFeedback = (body) => utils_request.post("/order/feedback", body);
const getRiderOrderView = (orderId, riderId) => {
  return utils_request.get(`/order/rider-view/${orderId}`, { riderId });
};
const confirmReceipt = (orderId, userId) => {
  return utils_request.put(`/order/confirm/${orderId}`, null, { params: { userId } });
};
const getSellerOrderList = (sellerId, status = null, page = 1, size = 10) => {
  const params = { sellerId, page, size };
  if (status !== null && status !== void 0) {
    params.status = status;
  }
  return utils_request.get("/order/seller/list", params);
};
const searchSellerOrders = (sellerId, keyword, page = 1, size = 10) => {
  return utils_request.get("/order/seller/search", { sellerId, keyword, page, size });
};
const merchantMealReady = (orderId, sellerId) => {
  return utils_request.put(`/order/merchant/${orderId}/meal-ready`, null, { params: { sellerId } });
};
const getRiderAvailableOrders = (riderId, page = 1, size = 10) => {
  return utils_request.get("/rider/orders/available", { riderId, page, size });
};
const getRiderMyOrders = (riderId, page = 1, size = 10) => {
  return utils_request.get("/rider/orders/mine", { riderId, page, size });
};
const riderAcceptOrder = (orderId, riderId) => {
  return utils_request.post(`/rider/orders/${orderId}/accept`, null, { params: { riderId } });
};
const riderDeliverOrder = (orderId, riderId) => {
  return utils_request.post(`/rider/orders/${orderId}/deliver`, null, { params: { riderId } });
};
const riderReportLocation = (riderId, lat, lng) => {
  return utils_request.post("/rider/location", null, { params: { riderId, lat, lng } });
};
const sysadminPendingShops = (adminId) => {
  return utils_request.get("/sysadmin/shops/pending", { adminId });
};
const sysadminManageShops = (adminId) => {
  return utils_request.get("/sysadmin/shops/manage", { adminId });
};
const sysadminPendingSellerUsers = (adminId) => {
  return utils_request.get("/sysadmin/users/pending-sellers", { adminId });
};
const sysadminPendingRiderUsers = (adminId) => {
  return utils_request.get("/sysadmin/users/pending-riders", { adminId });
};
const sysadminManageUsers = (adminId) => {
  return utils_request.get("/sysadmin/users/manage", { adminId });
};
const sysadminUpdateUser = (userId, adminId, payload) => {
  return utils_request.put(`/sysadmin/users/${userId}/manage`, payload, { params: { adminId } });
};
const sysadminAuditRiderUser = (userId, adminId, auditStatus) => {
  return utils_request.put(`/sysadmin/users/riders/${userId}/audit`, null, { params: { adminId, auditStatus } });
};
const sysadminAuditShop = (shopId, adminId, auditStatus, rejectReason) => {
  const params = { adminId, auditStatus };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return utils_request.put(`/sysadmin/shops/${shopId}/audit`, null, { params });
};
const sysadminPendingDishes = (adminId) => {
  return utils_request.get("/sysadmin/dishes/pending", { adminId });
};
const sysadminPendingSetmeals = (adminId) => {
  return utils_request.get("/sysadmin/setmeals/pending", { adminId });
};
const sysadminSetmealAdminDetail = (setmealId, sellerId, adminId, sellerAuditItemId = null) => {
  const params = { sellerId, adminId };
  if (sellerAuditItemId != null && sellerAuditItemId !== void 0 && !Number.isNaN(Number(sellerAuditItemId))) {
    params.sellerAuditItemId = Number(sellerAuditItemId);
  }
  return utils_request.get(`/sysadmin/setmeals/${setmealId}/admin-detail`, params);
};
const sysadminAuditDish = (dishId, adminId, reviewStatus, rejectReason) => {
  const params = { adminId, reviewStatus };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return utils_request.put(`/sysadmin/dishes/${dishId}/audit`, null, { params });
};
const sysadminAuditSetmeal = (setmealId, adminId, reviewStatus, rejectReason) => {
  const params = { adminId, reviewStatus };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return utils_request.put(`/sysadmin/setmeals/${setmealId}/audit`, null, { params });
};
const sysadminPendingCategories = (adminId) => {
  return utils_request.get("/sysadmin/categories/pending", { adminId });
};
const sysadminPendingSortCategories = (adminId) => {
  return utils_request.get("/sysadmin/sort-categories/pending", { adminId });
};
const sysadminAuditCategory = (categoryId, adminId, reviewStatus, rejectReason) => {
  const params = { adminId, reviewStatus };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return utils_request.put(`/sysadmin/categories/${categoryId}/audit`, null, { params });
};
const sysadminAuditSortCategory = (sortCategoryId, adminId, reviewStatus, rejectReason) => {
  const params = { adminId, reviewStatus };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return utils_request.put(`/sysadmin/sort-categories/${sortCategoryId}/audit`, null, { params });
};
const sysadminOrders = (adminId, page = 1, size = 20, status = null) => {
  const params = { adminId, page, size };
  if (status !== null && status !== void 0) {
    params.status = status;
  }
  return utils_request.get("/sysadmin/orders", params);
};
const sysadminFeedbacks = (adminId) => utils_request.get("/sysadmin/feedbacks", { adminId });
const sysadminFeedbackDetail = (adminId, feedbackId) => utils_request.get(`/sysadmin/feedbacks/${feedbackId}`, { adminId });
const sysadminSellerAuditApprove = (adminId, itemId) => utils_request.put(`/sysadmin/seller-audit/${itemId}/approve`, null, { params: { adminId } });
const sysadminSellerAuditReject = (adminId, itemId, rejectReason) => {
  const params = { adminId };
  if (rejectReason != null && String(rejectReason).trim()) {
    params.rejectReason = String(rejectReason).trim();
  }
  return utils_request.put(`/sysadmin/seller-audit/${itemId}/reject`, null, { params });
};
const getSellerAuditItems = (sellerId) => utils_request.get("/seller/audit/items", { sellerId });
const getAddressList = (userId) => {
  common_vendor.index.__f__("log", "at api/index.js:387", "getAddressList called with userId:", userId);
  return utils_request.get(`/address/list/${userId}`);
};
const getShopList = () => {
  return utils_request.get("/shop/list");
};
const getShopDetail = (shopId) => {
  return utils_request.get(`/shop/detail/${shopId}`);
};
const getSortCategories = (sellerId) => {
  return utils_request.get("/sortCategory/list", { sellerId });
};
const addAddress = (address) => {
  return utils_request.post("/address/add", address);
};
const updateAddress = (address) => {
  return utils_request.put("/address/update", address);
};
const deleteAddress = (id, userId) => {
  return utils_request.del(`/address/delete/${id}`, null, { params: { userId } });
};
const setDefaultAddress = (id, userId) => {
  return utils_request.put(`/address/default/${id}`, null, { params: { userId } });
};
const addToCart = (cartItem) => {
  return utils_request.post("/shoppingCart/add", cartItem);
};
const updateCartItem = (params) => {
  return utils_request.put("/shoppingCart/update", params);
};
const getCartList = (userId, shopId) => {
  return utils_request.get("/shoppingCart/list", { userId, shopId });
};
const clearCart = (userId, shopId) => {
  return utils_request.del("/shoppingCart/clean", null, { params: { userId, shopId } });
};
const deleteCartItem = (id) => {
  return utils_request.del(`/shoppingCart/${id}`);
};
const getRecommendedDishes = (userId, limit = 10) => {
  return utils_request.get(`/recommend/user/${userId}`, { limit });
};
exports.addAddress = addAddress;
exports.addCategory = addCategory;
exports.addToCart = addToCart;
exports.batchDeleteDish = batchDeleteDish;
exports.batchDeleteSetmeal = batchDeleteSetmeal;
exports.batchUpdateDishStatus = batchUpdateDishStatus;
exports.changePassword = changePassword;
exports.clearCart = clearCart;
exports.confirmReceipt = confirmReceipt;
exports.createOrder = createOrder;
exports.deleteAddress = deleteAddress;
exports.deleteCartItem = deleteCartItem;
exports.deleteCategory = deleteCategory;
exports.deleteSetmeal = deleteSetmeal;
exports.getAddressList = getAddressList;
exports.getAllCategories = getAllCategories;
exports.getAllSetmeals = getAllSetmeals;
exports.getCartList = getCartList;
exports.getCategoryById = getCategoryById;
exports.getDishById = getDishById;
exports.getOnSaleDishes = getOnSaleDishes;
exports.getOnSaleSetmeals = getOnSaleSetmeals;
exports.getOrderDetail = getOrderDetail;
exports.getOrderList = getOrderList;
exports.getRecommendedDishes = getRecommendedDishes;
exports.getRiderAvailableOrders = getRiderAvailableOrders;
exports.getRiderMyOrders = getRiderMyOrders;
exports.getRiderOrderView = getRiderOrderView;
exports.getSellerAuditItems = getSellerAuditItems;
exports.getSellerOrderList = getSellerOrderList;
exports.getSetmealById = getSetmealById;
exports.getShopDetail = getShopDetail;
exports.getShopList = getShopList;
exports.getShopSetting = getShopSetting;
exports.getSortCategories = getSortCategories;
exports.getUserInfo = getUserInfo;
exports.login = login;
exports.merchantMealReady = merchantMealReady;
exports.payOrder = payOrder;
exports.register = register;
exports.riderAcceptOrder = riderAcceptOrder;
exports.riderDeliverOrder = riderDeliverOrder;
exports.riderReportLocation = riderReportLocation;
exports.searchSellerOrders = searchSellerOrders;
exports.setDefaultAddress = setDefaultAddress;
exports.submitOrderFeedback = submitOrderFeedback;
exports.sysadminAuditCategory = sysadminAuditCategory;
exports.sysadminAuditDish = sysadminAuditDish;
exports.sysadminAuditRiderUser = sysadminAuditRiderUser;
exports.sysadminAuditSetmeal = sysadminAuditSetmeal;
exports.sysadminAuditShop = sysadminAuditShop;
exports.sysadminAuditSortCategory = sysadminAuditSortCategory;
exports.sysadminFeedbackDetail = sysadminFeedbackDetail;
exports.sysadminFeedbacks = sysadminFeedbacks;
exports.sysadminManageShops = sysadminManageShops;
exports.sysadminManageUsers = sysadminManageUsers;
exports.sysadminOrders = sysadminOrders;
exports.sysadminPendingCategories = sysadminPendingCategories;
exports.sysadminPendingDishes = sysadminPendingDishes;
exports.sysadminPendingRiderUsers = sysadminPendingRiderUsers;
exports.sysadminPendingSellerUsers = sysadminPendingSellerUsers;
exports.sysadminPendingSetmeals = sysadminPendingSetmeals;
exports.sysadminPendingShops = sysadminPendingShops;
exports.sysadminPendingSortCategories = sysadminPendingSortCategories;
exports.sysadminSellerAuditApprove = sysadminSellerAuditApprove;
exports.sysadminSellerAuditReject = sysadminSellerAuditReject;
exports.sysadminSetmealAdminDetail = sysadminSetmealAdminDetail;
exports.sysadminUpdateUser = sysadminUpdateUser;
exports.updateAddress = updateAddress;
exports.updateCartItem = updateCartItem;
exports.updateCategory = updateCategory;
exports.updateShopSetting = updateShopSetting;
exports.updateUserProfile = updateUserProfile;
exports.updateUsername = updateUsername;
//# sourceMappingURL=../../.sourcemap/mp-weixin/api/index.js.map
