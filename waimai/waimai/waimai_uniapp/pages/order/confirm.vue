<template>
  <view class="confirm-container">
    <!-- 收货地址 -->
    <view class="address-section" @click="selectAddress">
      <view v-if="selectedAddress" class="address-info">
        <view class="address-header">
          <text class="user-name">{{ selectedAddress.name }}</text>
          <text class="user-phone">{{ selectedAddress.phone }}</text>
          <text v-if="selectedAddress.isDefault === 1" class="default-tag">默认</text>
        </view>
        <text class="address-detail">黄冈师范学院 {{ selectedAddress.detail }}</text>
      </view>
      <view v-else class="no-address">
        <text class="no-address-text">请选择收货地址</text>
      </view>
      <uni-icons type="right" size="18" color="#999"></uni-icons>
    </view>

    <!-- 商品列表 -->
    <view class="goods-section">
      <text class="section-title">商品信息</text>
      <view v-if="cartItems.length === 0" class="goods-empty">
        <text class="goods-empty-text">{{ emptyGoodsHint }}</text>
      </view>
      <view v-else class="goods-list">
        <view v-for="item in cartItems" :key="item.id" class="goods-item">
          <image :src="getImageUrl(item.image)" class="goods-image" mode="aspectFill" />
          <view class="goods-details">
            <text class="goods-name">{{ item.name }}</text>
            <view class="goods-bottom">
              <text class="goods-price">¥{{ Number(item.price).toFixed(2) }}</text>
              <text class="goods-quantity">x{{ item.quantity }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 支付方式 -->
    <view class="payment-section">
      <text class="section-title">支付方式</text>
      <view class="payment-options">
        <view
          v-for="option in paymentOptions"
          :key="option.id"
          class="payment-option"
          :class="{ active: selectedPayment === option.id }"
          @click="selectedPayment = option.id"
        >
          <uni-icons :type="getPaymentIconType(option.id)" size="24" color="#333"></uni-icons>
          <text class="payment-name">{{ option.name }}</text>
          <uni-icons
            :type="selectedPayment === option.id ? 'checkbox-filled' : 'circle'"
            size="18"
            :color="selectedPayment === option.id ? '#ff6b6b' : '#bbb'"
          ></uni-icons>
        </view>
      </view>
    </view>

    <!-- 订单备注 -->
    <view class="remark-section">
      <text class="section-title">订单备注</text>
      <input type="text" class="remark-input" v-model="orderRemark" placeholder="请输入备注信息" />
    </view>

    <!-- 价格详情 -->
    <view class="price-section">
      <view class="price-item">
        <text class="price-label">商品金额</text>
        <text class="price-value">¥{{ goodsPrice.toFixed(2) }}</text>
      </view>
      <view class="price-item total">
        <text class="price-label">实付金额</text>
        <text class="price-value total-price">¥{{ totalPrice.toFixed(2) }}</text>
      </view>
    </view>

    <!-- 底部提交栏 -->
    <view class="submit-bar">
      <view class="total-info">
        <text class="total-label">合计：</text>
        <text class="total-amount">¥{{ totalPrice.toFixed(2) }}</text>
      </view>
      <button class="submit-btn" @click="submitOrder">提交订单</button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue';
import { onLoad, onShow } from '@dcloudio/uni-app';
import { useStore } from '../../store';
import { createOrder } from '../../api';
import { resolveAssetUrl } from '../../utils/config';

const store = useStore();

/** 必须用 ref：onLoad 赋值后普通变量不会触发 cartItems 的 computed 重新计算，会一直显示空列表 */
const shopIdRef = ref('');

/** 立即购买：商品来自本地缓存，不读购物车 */
const buyNowMode = ref(false);
const buyNowItems = ref([]);

const selectedAddress = ref(null);
const selectedPayment = ref('wechat');
const orderRemark = ref('');
const paymentOptions = [
  { id: 'wechat', name: '微信支付' },
  { id: 'alipay', name: '支付宝' }
];

const getPaymentIconType = (paymentId) => {
  return paymentId === 'wechat' ? 'weixin' : 'wallet';
};

const getImageUrl = (imagePath) => {
  if (!imagePath) return '/static/uploads/默认.png';
  return resolveAssetUrl(imagePath);
};

const cartItems = computed(() => {
  if (buyNowMode.value) {
    return buyNowItems.value;
  }
  const sid = shopIdRef.value;
  if (!sid) return [];
  return store.getCartItemsByShopId(sid);
});

const emptyGoodsHint = computed(() =>
  buyNowMode.value ? '未能加载商品，请返回商品页重试' : '暂无商品，请返回购物车添加'
);

const goodsPrice = computed(() =>
  cartItems.value.reduce((t, i) => t + Number(i.price) * Number(i.quantity), 0)
);

const totalPrice = computed(() => goodsPrice.value);

const selectAddress = () => {
  uni.navigateTo({
    url: '/pages/address/list'
  });
};

const submitOrder = async () => {
  if (!selectedAddress.value) {
    uni.showToast({ title: '请选择收货地址', icon: 'none' });
    return;
  }
  if (cartItems.value.length === 0) {
    uni.showToast({ title: '购物车为空', icon: 'none' });
    return;
  }
  const sid = shopIdRef.value ? Number(shopIdRef.value) : null;
  const orderData = {
    userId: store.user.id,
    sellerId: sid,
    addressId: selectedAddress.value.id,
    address: {
      id: selectedAddress.value.id,
      name: selectedAddress.value.name,
      phone: selectedAddress.value.phone,
      province: selectedAddress.value.province || '',
      city: selectedAddress.value.city || '',
      district: selectedAddress.value.district || '',
      detail: selectedAddress.value.detail || '',
      isDefault: selectedAddress.value.isDefault || 0
    },
    paymentMethod: selectedPayment.value === 'wechat' ? 1 : 2,
    remark: orderRemark.value,
    amount: totalPrice.value,
    orderDetails: cartItems.value.map((item) => ({
      dishId: item.dishId || null,
      setmealId: item.setmealId || null,
      name: item.name,
      number: item.quantity,
      price: item.price,
      image: item.image || null
    }))
  };
  try {
    const response = await createOrder(orderData);
    if (response.code === 200) {
      const created = response.data;
      const oid = created?.id;
      const amt = totalPrice.value;
      if (buyNowMode.value) {
        try {
          uni.removeStorageSync('__waimai_confirm_buy_now');
        } catch (e) {
          /* ignore */
        }
        buyNowItems.value = [];
        buyNowMode.value = false;
      } else if (shopIdRef.value) {
        await store.clearCart(shopIdRef.value);
      }
      if (oid != null) {
        uni.redirectTo({
          url: `/pages/order/pay-result?orderId=${encodeURIComponent(oid)}&amount=${encodeURIComponent(String(amt))}`
        });
      } else {
        uni.showToast({ title: '订单创建成功', icon: 'success' });
        setTimeout(() => uni.redirectTo({ url: '/pages/order/list' }), 1200);
      }
    } else {
      uni.showToast({ title: response.message || '订单创建失败', icon: 'none' });
    }
  } catch (e) {
    console.error(e);
    uni.showToast({ title: '网络错误，请重试', icon: 'none' });
  }
};

onLoad(async (options) => {
  const raw = options?.shopId;
  shopIdRef.value =
    raw != null && raw !== '' ? String(raw) : '';

  const isBuyNow = options?.buyNow === '1' || options?.buyNow === 1;
  buyNowMode.value = !!isBuyNow;
  buyNowItems.value = [];

  if (isBuyNow) {
    try {
      const stored = uni.getStorageSync('__waimai_confirm_buy_now');
      const parsed =
        typeof stored === 'string' && stored ? JSON.parse(stored) : stored;
      if (parsed && Array.isArray(parsed.items) && parsed.items.length > 0) {
        buyNowItems.value = parsed.items;
      }
    } catch (e) {
      console.error('读取立即购买数据失败', e);
    }
  } else if (store.user?.id && shopIdRef.value) {
    await store.loadCartFromStorage(shopIdRef.value);
  }
});

onShow(async () => {
  if (!store.user?.id) {
    return;
  }
  if (!buyNowMode.value && shopIdRef.value) {
    await store.loadCartFromStorage(shopIdRef.value);
  }
  await store.loadAddresses();
  const addresses = store.addresses;
  if (addresses.length === 0) {
    selectedAddress.value = null;
    return;
  }
  if (selectedAddress.value) {
    const found = addresses.find((a) => String(a.id) === String(selectedAddress.value.id));
    selectedAddress.value = found || addresses.find((a) => a.isDefault === 1) || addresses[0];
  } else {
    selectedAddress.value = addresses.find((a) => a.isDefault === 1) || addresses[0];
  }
});
</script>

<style lang="scss" scoped>
.confirm-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 120rpx;
}
.address-section {
  background-color: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
}
.address-info {
  flex: 1;
}
.address-header {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}
.user-name {
  font-size: 32rpx;
  font-weight: 500;
  margin-right: 20rpx;
}
.user-phone {
  font-size: 32rpx;
  color: #666;
  margin-right: 20rpx;
}
.default-tag {
  font-size: 24rpx;
  color: #ff6b6b;
  border: 1rpx solid #ff6b6b;
  border-radius: 12rpx;
  padding: 0 12rpx;
  line-height: 36rpx;
}
.address-detail {
  font-size: 28rpx;
  color: #666;
  line-height: 40rpx;
}
.no-address {
  flex: 1;
}
.no-address-text {
  font-size: 32rpx;
  color: #999;
}
.section-title {
  font-size: 32rpx;
  font-weight: 500;
  margin-bottom: 20rpx;
  color: #333;
}
.goods-section {
  background-color: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
}
.goods-empty {
  padding: 24rpx 0;
}
.goods-empty-text {
  font-size: 28rpx;
  color: #999;
}
.payment-section {
  background-color: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
}
.remark-section {
  background-color: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
}
.price-section {
  background-color: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
}
.goods-item {
  display: flex;
  align-items: center;
  padding-bottom: 20rpx;
  margin-bottom: 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.goods-item:last-child {
  padding-bottom: 0;
  margin-bottom: 0;
  border-bottom: none;
}
.goods-image {
  width: 120rpx;
  height: 120rpx;
  border-radius: 8rpx;
  margin-right: 20rpx;
}
.goods-details {
  flex: 1;
}
.goods-name {
  font-size: 28rpx;
  margin-bottom: 8rpx;
  display: block;
}
.goods-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.goods-price {
  font-size: 28rpx;
  font-weight: 500;
  color: #ff6b6b;
}
.goods-quantity {
  font-size: 28rpx;
  color: #666;
}
.payment-option {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
}
.payment-option .uni-icons {
  margin-right: 20rpx;
}
.payment-name {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}
.remark-input {
  width: 100%;
  height: 80rpx;
  border: 1rpx solid #e0e0e0;
  border-radius: 8rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  color: #333;
}
.price-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}
.price-item.total {
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #e0e0e0;
}
.price-label {
  font-size: 28rpx;
  color: #666;
}
.price-value {
  font-size: 28rpx;
  color: #333;
}
.total-price {
  font-size: 32rpx;
  font-weight: 500;
  color: #ff6b6b;
}
.submit-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  padding: 20rpx 30rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.total-info {
  display: flex;
  align-items: baseline;
}
.total-label {
  font-size: 28rpx;
  color: #333;
}
.total-amount {
  font-size: 36rpx;
  font-weight: 500;
  color: #ff6b6b;
  margin-left: 8rpx;
}
.submit-btn {
  width: 240rpx;
  height: 80rpx;
  line-height: 80rpx;
  background-color: #ff6b6b;
  color: #fff;
  font-size: 28rpx;
  border-radius: 40rpx;
}
</style>
