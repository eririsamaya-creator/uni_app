<template>
  <view class="order-detail-page">
    <view v-if="loading" class="state-wrap">
      <text class="state-text">加载中...</text>
    </view>

    <view v-else-if="!order" class="state-wrap">
      <text class="state-text">订单不存在或无法查看</text>
    </view>

    <view v-else class="order-body">
      <view class="status-card" :class="'status-' + order.status">
        <uni-icons type="info" size="30" color="#fff"></uni-icons>
        <view class="status-info">
          <text class="status-text">{{ getStatusName(order.status) }}</text>
          <text class="status-desc">{{ getStatusDesc(order.status) }}</text>
        </view>
      </view>

      <view class="card">
        <view class="row row-top">
          <text class="order-no-label">订单编号</text>
          <text class="order-no-value">{{ order.orderNumber || ('#' + order.id) }}</text>
        </view>
        <view class="row">
          <text class="shop-label">店铺</text>
          <text class="shop-value">{{ displayShopName }}</text>
        </view>
        <view class="row muted">
          <text>下单时间</text>
          <text>{{ formatTime(order.orderTime) }}</text>
        </view>
      </view>

      <view class="card">
        <view class="section-title">收货信息</view>
        <view class="info-row">
          <text class="label">收货人</text>
          <text class="value">{{ order.address?.name || '—' }}</text>
        </view>
        <view class="info-row">
          <text class="label">手机号</text>
          <text class="value">{{ order.address?.phone || '—' }}</text>
        </view>
        <view class="info-row">
          <text class="label">地址</text>
          <text class="value">{{ formatAddress(order.address) }}</text>
        </view>
      </view>

      <view class="card">
        <view class="section-title">商品明细</view>
        <view
          v-for="(item, index) in (order.orderDetails || [])"
          :key="index"
          class="dish-row"
        >
          <image :src="getImageUrl(item.image)" class="dish-img" mode="aspectFill" />
          <view class="dish-mid">
            <text class="dish-name">{{ item.name }}</text>
            <text class="dish-meta">x{{ item.number }}</text>
          </view>
          <text class="dish-price">¥{{ lineAmount(item).toFixed(2) }}</text>
        </view>
        <view class="total-row">
          <text>实付金额</text>
          <text class="total-amt">¥{{ formatAmount(order.amount) }}</text>
        </view>
      </view>

      <view v-if="order.remark" class="card">
        <view class="section-title">备注</view>
        <text class="remark-text">{{ order.remark }}</text>
      </view>

      <view v-if="mapMarkers.length" class="card map-card">
        <view class="section-title">配送地图</view>
        <map
          class="map-view"
          :latitude="mapCenterLat"
          :longitude="mapCenterLng"
          :markers="mapMarkers"
          :show-location="false"
        />
        <text class="map-legend">蓝色「收货」为收货地址；橙色「骑手」为骑手位置（若有）。不显示您当前定位。</text>
      </view>

      <view v-if="order && feedbackVisible" class="card">
        <view class="section-title">问题反馈</view>
        <textarea
          v-model="feedbackText"
          class="fb-input"
          placeholder="请描述配送、餐品等问题，将提交给平台管理员"
          maxlength="500"
        />
        <button class="fb-btn" @click="submitFeedback">提交反馈</button>
      </view>
    </view>

    <view v-if="order && order.status === 3 && !order.completeTime" class="footer safe-bottom">
      <button class="confirm-btn" @click="onConfirmReceipt">确认收货</button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue';
import { onLoad, onShow, onHide, onUnload } from '@dcloudio/uni-app';
import { useStore } from '../../store';
import { getOrderDetail, confirmReceipt, submitOrderFeedback } from '../../api';
import { resolveAssetUrl } from '../../utils/config';
import { getDormLngLatFromDetail } from '../../utils/dorms';

const store = useStore();
const orderId = ref(null);
const order = ref(null);
const loading = ref(false);
const mapMarkers = ref([]);
const mapCenterLat = ref(30.45);
const mapCenterLng = ref(114.92);
const feedbackText = ref('');
let pollTimer = null;

const feedbackVisible = computed(() => {
  const s = order.value?.status;
  return s != null && s !== 4 && s !== 5;
});

const displayShopName = computed(() => {
  const o = order.value;
  if (!o) return '—';
  return (
    o.shopName ||
    o.seller?.nickname ||
    o.seller?.username ||
    '商家'
  );
});

onLoad((options) => {
  if (options?.id) {
    orderId.value = options.id;
    loadDetail();
  }
});

onShow(() => {
  if (pollTimer) clearInterval(pollTimer);
  pollTimer = setInterval(() => {
    if (orderId.value && store.user?.id) loadDetail();
  }, 15000);
});

onHide(() => {
  if (pollTimer) {
    clearInterval(pollTimer);
    pollTimer = null;
  }
});

onUnload(() => {
  if (pollTimer) {
    clearInterval(pollTimer);
    pollTimer = null;
  }
});

const buyerMarkerLabel = (text, bgColor) => ({
  content: text,
  color: '#ffffff',
  fontSize: 11,
  borderRadius: 8,
  bgColor,
  padding: 5,
  textAlign: 'center'
});

const updateMap = () => {
  const o = order.value;
  if (!o) {
    mapMarkers.value = [];
    return;
  }
  const ms = [];
  let idx = 1;

  let recvLat = null;
  let recvLng = null;
  const addr = o.address;
  if (addr?.latitude != null && addr?.longitude != null) {
    recvLat = Number(addr.latitude);
    recvLng = Number(addr.longitude);
  }
  if ((recvLat == null || Number.isNaN(recvLat)) && addr?.detail) {
    const dorm = getDormLngLatFromDetail(addr.detail);
    if (dorm) {
      recvLat = dorm.lat;
      recvLng = dorm.lng;
    }
  }
  if (recvLat != null && recvLng != null && !Number.isNaN(recvLat) && !Number.isNaN(recvLng)) {
    ms.push({
      id: idx++,
      latitude: recvLat,
      longitude: recvLng,
      title: '收货',
      width: 32,
      height: 32,
      label: buyerMarkerLabel('收货', '#1565C0'),
      callout: { content: '收货地址', display: 'BYCLICK' }
    });
  }

  if (o.mapRiderLatitude != null && o.mapRiderLongitude != null) {
    ms.push({
      id: idx++,
      latitude: o.mapRiderLatitude,
      longitude: o.mapRiderLongitude,
      title: '骑手',
      width: 32,
      height: 32,
      label: buyerMarkerLabel('骑手', '#E65100'),
      callout: { content: '骑手位置', display: 'BYCLICK' }
    });
  }

  mapMarkers.value = ms;
  if (ms.length) {
    mapCenterLat.value = ms.reduce((s, m) => s + m.latitude, 0) / ms.length;
    mapCenterLng.value = ms.reduce((s, m) => s + m.longitude, 0) / ms.length;
  }
};

const loadDetail = async () => {
  if (!orderId.value) return;
  if (!store.user?.id) {
    uni.showToast({ title: '请先登录', icon: 'none' });
    return;
  }
  const first = !order.value;
  if (first) loading.value = true;
  try {
    const res = await getOrderDetail(orderId.value, store.user.id);
    if (res.code === 200) {
      order.value = res.data;
      updateMap();
    } else {
      order.value = null;
    }
  } catch (e) {
    order.value = null;
  } finally {
    if (first) loading.value = false;
  }
};

const getStatusName = (status) => {
  const s = Number(status);
  const names = { 1: '待完成', 2: '待送达', 3: '待确认', 4: '已确认', 5: '已取消', 6: '配送超时' };
  return names[s] || '未知状态';
};

const getStatusDesc = (status) => {
  const s = Number(status);
  const descs = {
    1: '等待骑手接单',
    2: '骑手正在为您配送',
    3: '请确认收到餐品',
    4: '订单已完成，感谢购买',
    5: '订单已取消',
    6: '骑手接单后超过规定时间未送达，您可提交反馈联系管理员'
  };
  return descs[s] || '';
};

const formatTime = (timeStr) => {
  if (!timeStr) return '—';
  const date = new Date(timeStr);
  if (Number.isNaN(date.getTime())) return String(timeStr);
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  const h = String(date.getHours()).padStart(2, '0');
  const min = String(date.getMinutes()).padStart(2, '0');
  return `${y}-${m}-${d} ${h}:${min}`;
};

const formatAddress = (addr) => {
  if (!addr) return '—';
  return `${addr.province || ''}${addr.city || ''}${addr.district || ''}${addr.detail || ''}` || '—';
};

const getImageUrl = (imagePath) => {
  if (!imagePath) return '';
  return resolveAssetUrl(imagePath);
};

const lineAmount = (item) => {
  const n = Number(item?.number || 0);
  const p = Number(item?.price || 0);
  return n * p;
};

const formatAmount = (amount) => {
  const num = Number(amount || 0);
  return Number.isNaN(num) ? '0.00' : num.toFixed(2);
};

const submitFeedback = async () => {
  const t = (feedbackText.value || '').trim();
  if (!t) {
    uni.showToast({ title: '请填写反馈内容', icon: 'none' });
    return;
  }
  try {
    const r = await submitOrderFeedback({
      userId: store.user.id,
      orderId: order.value.id,
      content: t
    });
    if (r.code === 200) {
      feedbackText.value = '';
      uni.showToast({ title: '已提交', icon: 'success' });
    }
  } catch {
    /* request 已 toast */
  }
};

const onConfirmReceipt = () => {
  uni.showModal({
    title: '确认收货',
    content: '确认已收到餐品？确认后订单将变为已确认。',
    success: async (res) => {
      if (!res.confirm) return;
      try {
        const r = await confirmReceipt(order.value.id, store.user.id);
        if (r.code === 200) {
          uni.showToast({ title: '已确认收货', icon: 'success' });
          order.value = r.data;
        }
      } catch (e) {
        // request 已 toast
      }
    }
  });
};
</script>

<style scoped>
.order-detail-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: calc(140rpx + env(safe-area-inset-bottom));
}

.state-wrap {
  padding-top: 120rpx;
  display: flex;
  justify-content: center;
}

.state-text {
  font-size: 28rpx;
  color: #999;
}

.status-card {
  display: flex;
  align-items: center;
  padding: 40rpx 30rpx;
  background: linear-gradient(135deg, #ff9a76 0%, #ff6b6b 100%);
  color: #fff;
}

.status-info {
  margin-left: 20rpx;
}

.status-text {
  display: block;
  font-size: 36rpx;
  font-weight: 700;
  margin-bottom: 8rpx;
}

.status-desc {
  font-size: 24rpx;
  opacity: 0.92;
}

.card {
  background: #fff;
  margin: 20rpx 24rpx 0;
  border-radius: 16rpx;
  padding: 28rpx;
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16rpx;
  font-size: 28rpx;
  color: #333;
}

.row:last-child {
  margin-bottom: 0;
}

.row-top {
  padding-bottom: 16rpx;
  border-bottom: 1rpx solid #f0f0f0;
  margin-bottom: 20rpx;
}

.order-no-label {
  color: #999;
}

.order-no-value {
  font-weight: 600;
  max-width: 70%;
  text-align: right;
  word-break: break-all;
}

.shop-label {
  color: #999;
}

.shop-value {
  font-weight: 600;
  color: #333;
  max-width: 70%;
  text-align: right;
}

.row.muted {
  color: #999;
  font-size: 26rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #333;
  margin-bottom: 20rpx;
  padding-left: 12rpx;
  border-left: 8rpx solid #ff6b6b;
}

.info-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16rpx;
  font-size: 28rpx;
}

.info-row .label {
  color: #999;
  flex-shrink: 0;
  margin-right: 16rpx;
}

.info-row .value {
  color: #333;
  text-align: right;
  flex: 1;
}

.dish-row {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.dish-img {
  width: 100rpx;
  height: 100rpx;
  border-radius: 8rpx;
  background: #f9f9f9;
}

.dish-mid {
  flex: 1;
  margin-left: 20rpx;
}

.dish-name {
  display: block;
  font-size: 28rpx;
  color: #333;
}

.dish-meta {
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}

.dish-price {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 24rpx;
  font-size: 28rpx;
  color: #333;
}

.total-amt {
  font-size: 34rpx;
  font-weight: 700;
  color: #ff6b6b;
}

.remark-text {
  font-size: 28rpx;
  color: #666;
  line-height: 1.5;
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: #fff;
  padding: 16rpx 30rpx;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.safe-bottom {
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
}

.confirm-btn {
  width: 100%;
  height: 80rpx;
  line-height: 80rpx;
  background: #ff6b6b;
  color: #fff;
  font-size: 30rpx;
  border-radius: 40rpx;
  border: none;
}

.map-view {
  width: 100%;
  height: 360rpx;
  border-radius: 12rpx;
  overflow: hidden;
}
.map-legend {
  display: block;
  margin-top: 12rpx;
  font-size: 22rpx;
  color: #999;
}
.fb-input {
  width: 100%;
  min-height: 160rpx;
  border: 1rpx solid #eee;
  border-radius: 12rpx;
  padding: 16rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}
.fb-btn {
  margin-top: 20rpx;
  background: #333;
  color: #fff;
  font-size: 28rpx;
}
</style>
