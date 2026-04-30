<template>
  <view class="order-page">
    <view class="search-wrap">
      <view class="search-bar">
        <uni-icons type="search" size="18" color="#999"></uni-icons>
        <input
          v-model="orderNumberKeyword"
          class="search-input"
          type="text"
          placeholder="按订单编号模糊搜索"
          placeholder-style="color:#bbb"
          confirm-type="search"
          @confirm="onSearchConfirm"
        />
        <text v-if="orderNumberKeyword" class="clear" @click="clearSearch">清除</text>
      </view>
    </view>

    <view class="tabs">
      <view
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-item"
        :class="{ active: activeTab === tab.key }"
        @click="switchTab(tab.key)"
      >
        <text class="tab-text">{{ tab.label }}</text>
      </view>
    </view>

    <scroll-view
      scroll-y
      class="scroll"
      @scrolltolower="loadMore"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view v-if="loading && page === 1" class="loading-wrap">
        <text class="loading-text">订单加载中...</text>
      </view>

      <view v-else-if="orders.length === 0" class="empty-wrap">
        <uni-icons type="inbox" size="52" color="#c7c7c7"></uni-icons>
        <text class="empty-text">暂无相关订单</text>
      </view>

      <view v-else class="order-list">
        <view v-for="order in orders" :key="getOrderId(order)" class="order-card" @click="goDetail(order)">
          <view class="order-top">
            <text class="order-no">订单编号：{{ getOrderNo(order) }}</text>
            <text class="order-status">{{ getStatusLabel(order) }}</text>
          </view>

          <view class="order-mid">
            <text class="order-shop">{{ getShopName(order) }}</text>
            <text class="order-time">{{ formatOrderTime(order) }}</text>
          </view>

          <view class="order-bottom">
            <text class="order-count">共 {{ getItemCount(order) }} 件商品</text>
            <text class="order-amount">实付 ¥{{ formatAmount(getOrderAmount(order)) }}</text>
          </view>
        </view>

        <view class="load-more">
          <text v-if="loadingMore">加载中...</text>
          <text v-else-if="noMore && orders.length > 0">没有更多了</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onLoad, onShow } from '@dcloudio/uni-app';
import { useStore } from '../../store';
import { getOrderList } from '../../api';

const store = useStore();
const loading = ref(false);
const loadingMore = ref(false);
const refreshing = ref(false);
const orders = ref([]);
const activeTab = ref('pending');
const orderNumberKeyword = ref('');
const page = ref(1);
const pageSize = 10;
const noMore = ref(false);
const total = ref(0);

const tabs = [
  { key: 'pending', label: '待完成' },
  { key: 'shipping', label: '待送达' },
  { key: 'confirm', label: '待确认' },
  { key: 'completed', label: '已确认' },
  { key: 'timeout', label: '配送超时' }
];

const tabToStatus = {
  pending: 1,
  shipping: 2,
  confirm: 3,
  completed: 4,
  timeout: 6
};

const getStatusCode = (order) => {
  const raw = order?.status;
  const code = Number(raw);
  return Number.isNaN(code) ? null : code;
};

const getOrderId = (order) => order?.id ?? order?.orderId;
const getOrderNo = (order) =>
  order?.orderNumber || order?.number || order?.orderNo || `#${getOrderId(order)}`;
const getShopName = (order) =>
  order?.shopName ?? order?.seller?.nickname ?? order?.seller?.username ?? order?.sellerName ?? '商家';

const formatOrderTime = (order) => {
  const raw = order?.orderTime ?? order?.createTime ?? '';
  if (!raw) return '';
  const d = new Date(raw);
  if (Number.isNaN(d.getTime())) return String(raw);
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const h = String(d.getHours()).padStart(2, '0');
  const min = String(d.getMinutes()).padStart(2, '0');
  return `${y}-${m}-${day} ${h}:${min}`;
};

const getItemCount = (order) => {
  if (order?.itemCount !== undefined) return order.itemCount;
  if (order?.sumNum !== undefined) return order.sumNum;
  if (order?.numberOfItems !== undefined) return order.numberOfItems;
  if (Array.isArray(order?.orderDetails)) {
    return order.orderDetails.reduce((sum, item) => sum + Number(item?.number || item?.quantity || 0), 0);
  }
  return 0;
};

const getOrderAmount = (order) => order?.amount ?? order?.totalAmount ?? 0;

const formatAmount = (amount) => {
  const num = Number(amount || 0);
  return Number.isNaN(num) ? '0.00' : num.toFixed(2);
};

const getStatusLabel = (order) => {
  const code = getStatusCode(order);
  if (code === 1) return '待完成';
  if (code === 2) return '待送达';
  if (code === 3) {
    if (order?.completeTime) return '已确认';
    return '待确认';
  }
  if (code === 4) return '已确认';
  if (code === 5) return '已取消';
  if (code === 6) return '配送超时';
  return '未知状态';
};

const goDetail = (order) => {
  const id = getOrderId(order);
  if (!id) return;
  uni.navigateTo({
    url: `/pages/order/detail?id=${id}`
  });
};

const parseListResponse = (data) => {
  if (!data) return { list: [], total: 0 };
  if (Array.isArray(data)) return { list: data, total: data.length };
  const list = data.records || data.list || data.rows || [];
  const t = data.total != null ? Number(data.total) : list.length;
  return { list, total: t };
};

const fetchPage = async (reset) => {
  if (!store.user?.id) {
    orders.value = [];
    return;
  }
  const status = tabToStatus[activeTab.value];
  const kw = orderNumberKeyword.value.trim();

  if (reset) {
    page.value = 1;
    orders.value = [];
    noMore.value = false;
    total.value = 0;
    loading.value = true;
  } else {
    if (noMore.value || loadingMore.value) return;
    loadingMore.value = true;
  }

  try {
    const res = await getOrderList(store.user.id, status, page.value, pageSize, kw || null);
    const data = res?.data;
    const { list, total: t } = parseListResponse(data);
    total.value = t;
    if (reset) {
      orders.value = list;
    } else {
      orders.value = [...orders.value, ...list];
    }
    const reachedEnd = list.length < pageSize
      || (Number(total.value) > 0 && orders.value.length >= Number(total.value));
    if (reachedEnd) {
      noMore.value = true;
    } else {
      page.value += 1;
    }
  } catch (e) {
    if (reset) orders.value = [];
  } finally {
    loading.value = false;
    loadingMore.value = false;
    refreshing.value = false;
  }
};

const loadMore = () => {
  if (!noMore.value && !loading.value) {
    fetchPage(false);
  }
};

const onRefresh = () => {
  refreshing.value = true;
  fetchPage(true);
};

const switchTab = (key) => {
  activeTab.value = key;
  fetchPage(true);
};

const onSearchConfirm = () => {
  fetchPage(true);
};

const clearSearch = () => {
  orderNumberKeyword.value = '';
  fetchPage(true);
};

onLoad((query) => {
  const status = query?.status;
  if (status && tabs.some(tab => tab.key === status)) {
    activeTab.value = status;
  }
});

onShow(() => {
  fetchPage(true);
});
</script>

<style scoped>
.order-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f5f5f5;
}

.search-wrap {
  padding: 16rpx 24rpx 0;
  background: #fff;
}

.search-bar {
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 36rpx;
  padding: 0 20rpx;
  height: 72rpx;
}

.search-input {
  flex: 1;
  margin-left: 12rpx;
  font-size: 28rpx;
}

.clear {
  font-size: 26rpx;
  color: #ff6b6b;
  padding: 8rpx;
}

.tabs {
  display: flex;
  background: #fff;
  padding: 0 24rpx;
  border-radius: 0 0 16rpx 16rpx;
  margin-bottom: 16rpx;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 22rpx 0;
  border-bottom: 4rpx solid transparent;
}

.tab-item.active {
  border-bottom-color: #ff6b6b;
}

.tab-text {
  font-size: 28rpx;
  color: #666;
}

.tab-item.active .tab-text {
  color: #ff6b6b;
  font-weight: 600;
}

.scroll {
  flex: 1;
  padding: 0 24rpx 24rpx;
  box-sizing: border-box;
}

.loading-wrap,
.empty-wrap {
  height: 50vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.loading-text,
.empty-text {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #999;
}

.order-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.order-top,
.order-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-mid {
  margin: 14rpx 0 18rpx;
}

.order-no {
  font-size: 24rpx;
  color: #666;
}

.order-status {
  font-size: 26rpx;
  color: #ff6b6b;
}

.order-shop {
  display: block;
  font-size: 30rpx;
  color: #333;
  font-weight: 600;
}

.order-time {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #999;
}

.order-count {
  font-size: 24rpx;
  color: #666;
}

.order-amount {
  font-size: 28rpx;
  color: #333;
  font-weight: 600;
}

.load-more {
  text-align: center;
  padding: 24rpx 0 40rpx;
  font-size: 24rpx;
  color: #999;
}
</style>
