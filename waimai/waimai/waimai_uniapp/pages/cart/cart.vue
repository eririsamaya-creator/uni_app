<template>
  <view class="cart-container">
    <!-- 购物车为空时的提示 -->
    <view v-if="cartItems.length === 0" class="empty-cart">
      <view class="empty-icon">🛒</view>
      <text class="empty-text">购物车是空的</text>
      <button class="go-shopping-btn" @click="goShopping">去逛逛</button>
    </view>
    
    <!-- 购物车商品列表 -->
    <view v-else class="cart-list">
      <view v-for="item in cartItems" :key="item.id" class="cart-item">
        <view class="item-info">
          <image :src="getImageUrl(item.image)" class="item-image" />
          <view class="item-details">
            <text class="item-name">{{ item.name }}</text>
            <view class="item-bottom">
              <text class="item-price">¥{{ item.price.toFixed(2) }}</text>
              <view class="item-count">
                <button class="count-btn" @click="decreaseCount(item)" :disabled="item.quantity <= 1">-</button>
                <text class="count">{{ item.quantity }}</text>
                <button class="count-btn" @click="increaseCount(item)">+</button>
              </view>
            </view>
          </view>
        </view>
        <button class="delete-btn" @click="removeFromCart(item.id)">删除</button>
      </view>
    </view>
    
    <!-- 底部结算栏 -->
    <view v-if="cartItems.length > 0" class="checkout-bar">
      <view class="total-price">
        <text class="total-label">合计：</text>
        <text class="total-value">¥{{ totalPrice.toFixed(2) }}</text>
      </view>
      <button class="checkout-btn" @click="goToCheckout">去结算</button>
    </view>
  </view>
</template>

<script>
import { ref, computed, onMounted } from 'vue';
import { onLoad, onShow } from '@dcloudio/uni-app';
import { useStore } from '../../store';
import { resolveAssetUrl } from '../../utils/config';

export default {
  setup() {
    const store = useStore();
    
    // 路由参数：shopId 为 sellerId；merchantId 为店铺 id，用于无历史栈时回到店铺详情
    let shopId = null;
    let merchantId = null;
    
    // 获取图片 URL
    const getImageUrl = (imagePath) => {
      if (!imagePath) return '/static/uploads/默认.png';
      return resolveAssetUrl(imagePath);
    };
    
    // 在 onLoad 中接收参数
    onLoad((options) => {
      console.log('onLoad options:', options);
      shopId = options?.shopId || null;
      merchantId = options?.merchantId || null;
      console.log('购物车页面 - shopId:', shopId, 'merchantId:', merchantId);
    });
    
    // 计算购物车商品
    const cartItems = ref([]);
    
    // 加载购物车商品
    const loadCartItems = () => {
      if (!shopId) {
        console.log('shopId 为空，返回空数组');
        cartItems.value = [];
        return;
      }
      // 确保 shopId 是字符串类型
      const shopIdStr = String(shopId);
      const items = store.getCartItemsByShopId(shopIdStr);
      console.log('购物车商品:', items, 'shopId:', shopIdStr);
      cartItems.value = items;
    };
    
    // 计算总价
    const totalPrice = computed(() => {
      return cartItems.value.reduce((total, item) => {
        return total + item.price * item.quantity;
      }, 0);
    });
    
    // 增加商品数量
    const increaseCount = async (item) => {
      await store.updateCartItemQuantity(item.id, item.quantity + 1, shopId);
      // 重新加载购物车
      loadCartItems();
    };
    
    // 减少商品数量
    const decreaseCount = async (item) => {
      if (item.quantity > 1) {
        await store.updateCartItemQuantity(item.id, item.quantity - 1, shopId);
        // 重新加载购物车
        loadCartItems();
      }
    };
    
    // 从购物车中移除商品
    const removeFromCart = async (id) => {
      await store.removeFromCart(id, shopId);
      // 重新加载购物车
      loadCartItems();
    };
    
    // 有店铺 id 时直接回到该店铺详情（含从店铺→商品→购物车的路径）；否则返回上一页；再否则进首页 tab
    const goShopping = () => {
      if (merchantId) {
        uni.redirectTo({
          url: `/pages/shop/detail?merchantId=${encodeURIComponent(merchantId)}`
        });
        return;
      }
      const pages = getCurrentPages();
      if (pages.length > 1) {
        uni.navigateBack();
        return;
      }
      uni.switchTab({
        url: '/pages/index/index'
      });
    };
    
    // 去结算
    const goToCheckout = () => {
      // 检查用户是否登录
      if (!store.user || !store.user.id) {
        console.log('用户未登录:', store.user);
        uni.showToast({
          title: '请先登录',
          icon: 'none'
        });
        uni.navigateTo({
          url: '/pages/auth/login'
        });
        return;
      }
      
      console.log('去结算，shopId:', shopId);
      // 跳转到订单确认页面
      uni.navigateTo({
        url: `/pages/order/confirm?shopId=${shopId}`
      });
    };
    
    const refreshCart = async () => {
      if (shopId && store.user && store.user.id) {
        await store.loadCartFromStorage(shopId);
        loadCartItems();
      }
    };

    onMounted(async () => {
      console.log('购物车页面加载，shopId:', shopId);
      await refreshCart();
    });

    onShow(() => {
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
</script>

<style lang="scss" scoped>
.cart-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 100rpx;
}

.empty-cart {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 80vh;
  
  .empty-icon {
    font-size: 100rpx;
    margin-bottom: 40rpx;
  }
  
  .empty-text {
    font-size: 32rpx;
    color: #999;
    margin-bottom: 40rpx;
  }
  
  .go-shopping-btn {
    width: 200rpx;
    height: 80rpx;
    background-color: #ff6b6b;
    color: #fff;
    border-radius: 40rpx;
    font-size: 28rpx;
    line-height: 80rpx;
  }
}

.cart-list {
  padding: 20rpx;
}

.cart-item {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
  
  .item-info {
    display: flex;
    align-items: flex-start;
    
    .item-image {
      width: 160rpx;
      height: 160rpx;
      border-radius: 8rpx;
      margin-right: 20rpx;
    }
    
    .item-details {
      flex: 1;
      
      .item-name {
        font-size: 32rpx;
        font-weight: 500;
        margin-bottom: 20rpx;
        display: block;
      }
      
      .item-bottom {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .item-price {
          font-size: 32rpx;
          font-weight: 500;
          color: #ff6b6b;
        }
        
        .item-count {
          display: flex;
          align-items: center;
          
          .count-btn {
            width: 56rpx;
            height: 56rpx;
            line-height: 56rpx;
            border: 1rpx solid #ddd;
            border-radius: 8rpx;
            font-size: 32rpx;
            display: flex;
            align-items: center;
            justify-content: center;
          }
          
          .count {
            width: 80rpx;
            text-align: center;
            font-size: 28rpx;
          }
        }
      }
    }
  }
  
  .delete-btn {
    margin-top: 20rpx;
    font-size: 24rpx;
    color: #999;
  }
}

.checkout-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  padding: 20rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .total-price {
    display: flex;
    align-items: baseline;
    
    .total-label {
      font-size: 28rpx;
      color: #333;
    }
    
    .total-value {
      font-size: 36rpx;
      font-weight: 500;
      color: #ff6b6b;
      margin-left: 8rpx;
    }
  }
  
  .checkout-btn {
    width: 200rpx;
    height: 80rpx;
    line-height: 80rpx;
    background-color: #ff6b6b;
    color: #fff;
    font-size: 28rpx;
    border-radius: 40rpx;
  }
}
</style>