<template>
  <view class="order-detail-container">
    <view v-if="order" class="order-content">
      <!-- 状态栏 -->
      <view class="status-card" :class="'status-' + order.status">
        <uni-icons type="info" size="30" color="#fff"></uni-icons>
        <view class="status-info">
          <text class="status-text">{{ getStatusName(order.status) }}</text>
          <text class="status-desc">{{ getStatusDesc(order.status) }}</text>
        </view>
      </view>

      <!-- 订单信息 -->
      <view class="info-section">
        <view class="section-title">订单信息</view>
        <view class="info-item">
          <text class="label">订单编号</text>
          <text class="value">{{ order.orderNumber }}</text>
        </view>
        <view class="info-item">
          <text class="label">下单时间</text>
          <text class="value">{{ formatTime(order.orderTime) }}</text>
        </view>
        <view v-if="order.paymentTime" class="info-item">
          <text class="label">支付时间</text>
          <text class="value">{{ formatTime(order.paymentTime) }}</text>
        </view>
        <view class="info-item">
          <text class="label">备注</text>
          <text class="value">{{ order.remark || '无' }}</text>
        </view>
      </view>

      <!-- 收货信息 -->
      <view class="info-section">
        <view class="section-title">收货信息</view>
        <view class="info-item">
          <text class="label">收货人</text>
          <text class="value">{{ order.address?.name }}</text>
        </view>
        <view class="info-item">
          <text class="label">手机号</text>
          <text class="value">{{ order.address?.phone }}</text>
        </view>
        <view class="info-item">
          <text class="label">收货地址</text>
          <text class="value">{{ formatAddress(order.address) }}</text>
        </view>
      </view>

      <!-- 商品列表 -->
      <view class="info-section">
        <view class="section-title">商品列表</view>
        <view v-for="(item, index) in order.orderDetails" :key="index" class="dish-item">
          <image :src="getImageUrl(item.image)" class="dish-image" mode="aspectFill"></image>
          <view class="dish-info">
            <text class="dish-name">{{ item.name }}</text>
            <text class="dish-count">x{{ item.number }}</text>
          </view>
          <text class="dish-price">¥{{ (item.price * item.number).toFixed(2) }}</text>
        </view>
        <view class="total-row">
          <text class="label">合计金额</text>
          <text class="total-price">¥{{ order.amount.toFixed(2) }}</text>
        </view>
      </view>
    </view>

    <view v-else-if="!loading" class="empty-state">
      <text>加载中...</text>
    </view>

    <!-- 底部操作栏：待送达时标记出餐 -->
    <view v-if="order && order.status === 2" class="footer">
      <button class="confirm-btn" @click="markMealReady">标记已出餐</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { getOrderDetail, merchantMealReady } from '../../../api';
import { resolveAssetUrl } from '../../../utils/config';
import { useStore } from '../../../store';

const store = useStore();
const orderId = ref(null);
const order = ref(null);
const loading = ref(false);

onLoad((options) => {
  if (options.id) {
    orderId.value = options.id;
    loadDetail();
  }
});

const loadDetail = async () => {
  loading.value = true;
  try {
    const res = await getOrderDetail(orderId.value);
    if (res.code === 200) {
      order.value = res.data;
    }
  } catch (error) {
    console.error('加载详情失败:', error);
  } finally {
    loading.value = false;
  }
};

const getStatusName = (status) => {
  const s = Number(status);
  const names = {
    1: '待完成',
    2: '待送达',
    3: '待确认',
    4: '已确认',
    5: '已取消',
    6: '配送超时'
  };
  return names[s] || '未知状态';
};

const getStatusDesc = (status) => {
  const s = Number(status);
  const descs = {
    1: '等待骑手接单，请备货',
    2: '骑手配送中，请标记出餐',
    3: '等待用户确认收货',
    4: '订单已完成',
    5: '订单已取消',
    6: '系统判定配送超时，请关注用户反馈'
  };
  return descs[s] || '';
};

const formatTime = (timeStr) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  const h = String(date.getHours()).padStart(2, '0');
  const min = String(date.getMinutes()).padStart(2, '0');
  return `${y}-${m}-${d} ${h}:${min}`;
};

const formatAddress = (addr) => {
  if (!addr) return '';
  return `${addr.province || ''}${addr.city || ''}${addr.district || ''}${addr.detail || ''}`;
};

const getImageUrl = (imagePath) => {
  if (!imagePath) return '';
  return resolveAssetUrl(imagePath);
};

const markMealReady = () => {
  uni.showModal({
    title: '提示',
    content: '确认已出餐？',
    success: async (res) => {
      if (!res.confirm) return;
      try {
        const updateRes = await merchantMealReady(order.value.id, store.user.id);
        if (updateRes.code === 200) {
          uni.showToast({ title: '已记录出餐', icon: 'success' });
          loadDetail();
        }
      } catch (error) {
        uni.showToast({ title: '操作失败', icon: 'none' });
      }
    }
  });
};
</script>

<style lang="scss" scoped>
.order-detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 120rpx;
}

.status-card {
  display: flex;
  align-items: center;
  padding: 40rpx 30rpx;
  background: linear-gradient(135deg, #ff9a76 0%, #ff6b6b 100%);
  color: #fff;
  
  .status-info {
    margin-left: 20rpx;
    
    .status-text {
      display: block;
      font-size: 36rpx;
      font-weight: 700;
      margin-bottom: 8rpx;
    }
    
    .status-desc {
      font-size: 24rpx;
      opacity: 0.9;
    }
  }
}

.info-section {
  background-color: #fff;
  margin-top: 20rpx;
  padding: 30rpx;
  
  .section-title {
    font-size: 30rpx;
    font-weight: 700;
    color: #333;
    margin-bottom: 24rpx;
    padding-left: 16rpx;
    border-left: 8rpx solid #ff6b6b;
  }
  
  .info-item {
    display: flex;
    justify-content: space-between;
    margin-bottom: 20rpx;
    
    &:last-child { margin-bottom: 0; }
    
    .label {
      font-size: 28rpx;
      color: #999;
    }
    
    .value {
      font-size: 28rpx;
      color: #333;
      flex: 1;
      text-align: right;
      margin-left: 20rpx;
    }
  }
}

.dish-item {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
  
  .dish-image {
    width: 100rpx;
    height: 100rpx;
    border-radius: 8rpx;
    background-color: #f9f9f9;
  }
  
  .dish-info {
    flex: 1;
    margin-left: 20rpx;
    
    .dish-name {
      display: block;
      font-size: 28rpx;
      color: #333;
      margin-bottom: 8rpx;
    }
    
    .dish-count {
      font-size: 24rpx;
      color: #999;
    }
  }
  
  .dish-price {
    font-size: 28rpx;
    color: #333;
    font-weight: 500;
  }
}

.total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 30rpx;
  
  .label {
    font-size: 30rpx;
    color: #333;
  }
  
  .total-price {
    font-size: 36rpx;
    color: #ff6b6b;
    font-weight: 700;
  }
}

.footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background-color: #fff;
  display: flex;
  align-items: center;
  padding: 0 30rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.05);
  padding-bottom: env(safe-area-inset-bottom);
  
  .confirm-btn {
    width: 100%;
    height: 80rpx;
    line-height: 80rpx;
    background-color: #ff6b6b;
    color: #fff;
    font-size: 30rpx;
    border-radius: 40rpx;
    border: none;
  }
}

.empty-state {
  display: flex;
  justify-content: center;
  padding-top: 100rpx;
  color: #999;
  font-size: 28rpx;
}
</style>
