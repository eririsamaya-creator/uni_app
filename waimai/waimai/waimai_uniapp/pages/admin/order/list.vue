<template>
  <view class="order-manage-container">
    <!-- 头部搜索 -->
    <view class="header">
      <view class="search-bar">
        <uni-icons type="search" size="20" color="#999"></uni-icons>
        <input 
          v-model="keyword" 
          class="search-input" 
          placeholder="搜索订单号/收货人/手机号" 
          @confirm="handleSearch"
        />
        <text v-if="keyword" class="clear-icon" @click="clearSearch">×</text>
      </view>
    </view>

    <!-- 状态切换页签 -->
    <view class="tabs">
      <view 
        v-for="tab in tabs" 
        :key="tab.status" 
        class="tab-item" 
        :class="{ active: currentStatus === tab.status }"
        @click="switchTab(tab.status)"
      >
        <text class="tab-text">{{ tab.name }}</text>
        <view class="active-line"></view>
      </view>
    </view>

    <!-- 订单列表 -->
    <scroll-view 
      scroll-y 
      class="order-list" 
      @scrolltolower="loadMore"
      refresher-enabled
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
    >
      <view v-if="orders.length > 0">
        <view v-for="order in orders" :key="order.id" class="order-card">
          <view class="order-header">
            <text class="order-number">订单号: {{ order.orderNumber }}</text>
            <text class="order-status" :class="'status-' + order.status">
              {{ getStatusName(order.status) }}
            </text>
          </view>
          
          <view class="order-content">
            <view class="order-info">
              <view class="info-row">
                <text class="info-label">下单时间:</text>
                <text class="info-value">{{ formatTime(order.orderTime) }}</text>
              </view>
              <view class="info-row">
                <text class="info-label">收货人:</text>
                <text class="info-value">{{ order.address?.name }} ({{ order.address?.phone }})</text>
              </view>
              <view class="info-row">
                <text class="info-label">收货地址:</text>
                <text class="info-value">{{ formatAddress(order.address) }}</text>
              </view>
              <view class="info-row">
                <text class="info-label">订单金额:</text>
                <text class="info-value price">¥{{ order.amount.toFixed(2) }}</text>
              </view>
            </view>
            
            <!-- 订单菜品简要展示 -->
            <view class="order-items">
              <view v-for="(item, index) in order.orderDetails" :key="index" class="order-item">
                <text class="item-name">{{ item.name }}</text>
                <text class="item-count">x{{ item.number }}</text>
              </view>
            </view>
          </view>

          <view class="order-footer">
            <view class="actions">
              <button
                v-if="order.status === 2"
                class="action-btn primary"
                @click="markMealReady(order)"
              >
                标记已出餐
              </button>
              <button class="action-btn secondary" @click="goDetail(order.id)">
                查看详情
              </button>
            </view>
          </view>
        </view>
        
        <view class="load-more">
          <text v-if="loading">正在加载...</text>
          <text v-else-if="noMore">没有更多了</text>
        </view>
      </view>

      <view v-else class="empty-state">
        <uni-icons type="paperpiece" size="80" color="#ccc"></uni-icons>
        <text class="empty-text">暂无相关订单</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { getSellerOrderList, searchSellerOrders, merchantMealReady } from '../../../api';
import { useStore } from '../../../store';

const store = useStore();
const keyword = ref('');
const currentStatus = ref(null); // null 表示全部
const orders = ref([]);
const page = ref(1);
const size = 10;
const loading = ref(false);
const noMore = ref(false);
const isRefreshing = ref(false);

const tabs = [
  { name: '全部', status: null },
  { name: '待完成', status: 1 },
  { name: '待送达', status: 2 },
  { name: '待确认', status: 3 },
  { name: '已确认', status: 4 },
  { name: '配送超时', status: 6 }
];

// 与后端 Order.status 一致：1待完成 2待送达 3待确认 4已确认 5已取消 6配送超时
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

// 格式化时间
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

// 格式化地址
const formatAddress = (addr) => {
  if (!addr) return '';
  return `${addr.province || ''}${addr.city || ''}${addr.district || ''}${addr.detail || ''}`;
};

// 加载数据
const loadData = async (reset = false) => {
  if (loading.value || (noMore.value && !reset)) return;
  
  loading.value = true;
  if (reset) {
    page.value = 1;
    orders.value = [];
    noMore.value = false;
  }

  try {
    const sellerId = store.user.id;
    let res;
    
    if (keyword.value) {
      res = await searchSellerOrders(sellerId, keyword.value, page.value, size);
    } else {
      res = await getSellerOrderList(sellerId, currentStatus.value, page.value, size);
    }

    if (res.code === 200) {
      const data = res.data || {};
      // 后端 PageResult 使用 records，前端统一兼容 list
      const newList = (data.records || data.list || []);
      if (newList.length < size) {
        noMore.value = true;
      }
      orders.value = [...orders.value, ...newList];
      page.value++;
    }
  } catch (error) {
    console.error('加载订单失败:', error);
    uni.showToast({ title: '加载失败', icon: 'none' });
  } finally {
    loading.value = false;
    isRefreshing.value = false;
  }
};

// 搜索
const handleSearch = () => {
  loadData(true);
};

// 清除搜索
const clearSearch = () => {
  keyword.value = '';
  loadData(true);
};

// 切换页签
const switchTab = (status) => {
  currentStatus.value = status;
  loadData(true);
};

// 下拉刷新
const onRefresh = () => {
  isRefreshing.value = true;
  loadData(true);
};

// 上拉加载更多
const loadMore = () => {
  loadData();
};

const markMealReady = (order) => {
  uni.showModal({
    title: '提示',
    content: '确认已出餐？（订单由骑手配送，请勿重复点击）',
    success: async (res) => {
      if (!res.confirm) return;
      try {
        const sellerId = store.user.id;
        const updateRes = await merchantMealReady(order.id, sellerId);
        if (updateRes.code === 200) {
          uni.showToast({ title: '已记录出餐', icon: 'success' });
          order.mealReadyTime = updateRes.data?.mealReadyTime;
        }
      } catch (error) {
        uni.showToast({ title: '操作失败', icon: 'none' });
      }
    }
  });
};

// 查看详情
const goDetail = (orderId) => {
  uni.navigateTo({
    url: `/pages/admin/order/detail?id=${orderId}`
  });
};

onMounted(() => {
  loadData(true);
});

onShow(() => {
  // 每次页面显示时刷新数据，确保状态同步
  loadData(true);
});
</script>

<style lang="scss" scoped>
.order-manage-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background-color: #fff;
  padding: 20rpx 30rpx;
  
  .search-bar {
    display: flex;
    align-items: center;
    background-color: #f5f5f5;
    border-radius: 36rpx;
    padding: 0 24rpx;
    height: 72rpx;
    
    .search-input {
      flex: 1;
      margin-left: 12rpx;
      font-size: 28rpx;
    }
    
    .clear-icon {
      padding: 10rpx;
      font-size: 32rpx;
      color: #999;
    }
  }
}

.tabs {
  display: flex;
  background-color: #fff;
  border-bottom: 1rpx solid #eee;
  
  .tab-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 24rpx 0;
    position: relative;
    
    .tab-text {
      font-size: 28rpx;
      color: #666;
    }
    
    &.active {
      .tab-text {
        color: #ff6b6b;
        font-weight: 500;
      }
      
      .active-line {
        position: absolute;
        bottom: 0;
        width: 40rpx;
        height: 6rpx;
        background-color: #ff6b6b;
        border-radius: 3rpx;
      }
    }
  }
}

.order-list {
  flex: 1;
  padding: 20rpx;
  box-sizing: border-box;
}

.order-card {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  
  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 20rpx;
    border-bottom: 1rpx solid #f0f0f0;
    margin-bottom: 20rpx;
    
    .order-number {
      font-size: 26rpx;
      color: #999;
    }
    
    .order-status {
      font-size: 26rpx;

      &.status-1 { color: #ff9800; }
      &.status-2 { color: #2196f3; }
      &.status-3 { color: #9c27b0; }
      &.status-4 { color: #4caf50; }
      &.status-5 { color: #9e9e9e; }
      &.status-6 { color: #d32f2f; }
    }
  }
  
  .order-content {
    .order-info {
      .info-row {
        display: flex;
        margin-bottom: 12rpx;
        
        .info-label {
          width: 140rpx;
          font-size: 26rpx;
          color: #999;
        }
        
        .info-value {
          flex: 1;
          font-size: 26rpx;
          color: #333;
          
          &.price {
            color: #ff6b6b;
            font-weight: 500;
            font-size: 32rpx;
          }
        }
      }
    }
    
    .order-items {
      background-color: #fafafa;
      padding: 16rpx;
      border-radius: 8rpx;
      margin-top: 16rpx;
      
      .order-item {
        display: flex;
        justify-content: space-between;
        margin-bottom: 8rpx;
        
        &:last-child { margin-bottom: 0; }
        
        .item-name {
          font-size: 24rpx;
          color: #666;
        }
        
        .item-count {
          font-size: 24rpx;
          color: #999;
        }
      }
    }
  }
  
  .order-footer {
    margin-top: 24rpx;
    padding-top: 24rpx;
    border-top: 1rpx solid #f0f0f0;
    
    .actions {
      display: flex;
      justify-content: flex-end;
      gap: 20rpx;
      
      .action-btn {
        margin: 0;
        height: 64rpx;
        line-height: 64rpx;
        padding: 0 32rpx;
        font-size: 26rpx;
        border-radius: 32rpx;
        
        &::after { border: none; }
        
        &.primary {
          background-color: #ff6b6b;
          color: #fff;
        }
        
        &.secondary {
          background-color: #fff;
          color: #666;
          border: 1rpx solid #ddd;
        }
      }
    }
  }
}

.load-more {
  text-align: center;
  padding: 20rpx 0;
  
  text {
    font-size: 24rpx;
    color: #999;
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 200rpx;
  
  .empty-text {
    margin-top: 20rpx;
    font-size: 28rpx;
    color: #999;
  }
}
</style>
