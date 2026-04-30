<template>
  <view class="page">
    <view v-if="loading" class="state">加载中…</view>
    <view v-else-if="!detail" class="state">无法查看该订单</view>
    <view v-else class="body">
      <view v-if="showMap" class="map-wrap">
        <map
          class="map"
          :latitude="mapCenter.lat"
          :longitude="mapCenter.lng"
          :scale="15"
          :markers="markers"
          :polyline="polyline"
          show-location
        />
        <text class="map-tip">蓝色标签为收货地址；绿色标签为您（骑手）上报位置；连线为导航参考。地图蓝点为手机实时定位。</text>
      </view>
      <view class="card">
        <text class="no">{{ detail.orderNumber }}</text>
      </view>
      <view class="card">
        <view class="sec">收货人</view>
        <text class="val">{{ detail.recipientName || '—' }}</text>
        <view class="sec mt">电话</view>
        <text class="val">{{ detail.recipientPhone || '—' }}</text>
        <view class="sec mt">地址</view>
        <text class="val">{{ detail.addressText || '—' }}</text>
      </view>
      <view class="card">
        <view class="sec">商家</view>
        <text class="val">{{ detail.shopName || '—' }}</text>
        <view class="sec mt">取餐点（食堂）</view>
        <text class="val">{{ detail.shopCanteenAddress || '—' }}</text>
      </view>
      <view class="card">
        <view class="sec">商品</view>
        <view v-for="(line, i) in detail.lines || []" :key="i" class="line">
          <text class="nm">{{ line.name }}</text>
          <text class="qt">×{{ line.number }}</text>
          <text v-if="line.type" class="tp">{{ typeLabel(line.type) }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue';
import { onLoad, onShow, onHide, onUnload } from '@dcloudio/uni-app';
import { getRiderOrderView } from '../../api';
import { useStore } from '../../store';

const store = useStore();
const loading = ref(true);
const detail = ref(null);
const orderId = ref(null);
let pollTimer = null;

const typeLabel = (t) => {
  if (t === 'dish') return '菜品';
  if (t === 'setmeal') return '套餐';
  return '';
};

const showMap = computed(() => {
  const d = detail.value;
  if (!d) return false;
  return (
    (d.deliveryLatitude != null && d.deliveryLongitude != null) ||
    (d.riderLatitude != null && d.riderLongitude != null)
  );
});

/** 与默认图钉区分：用标签底色区分点位类型 */
const markerLabel = (text, bgColor) => ({
  content: text,
  color: '#ffffff',
  fontSize: 11,
  borderRadius: 8,
  bgColor,
  padding: 5,
  textAlign: 'center'
});

const markers = computed(() => {
  const d = detail.value;
  if (!d) return [];
  const list = [];
  let nid = 1;
  if (d.deliveryLatitude != null && d.deliveryLongitude != null) {
    list.push({
      id: nid++,
      latitude: d.deliveryLatitude,
      longitude: d.deliveryLongitude,
      title: '收货',
      width: 32,
      height: 32,
      label: markerLabel('收货', '#1565C0'),
      callout: { content: '收货地址', display: 'BYCLICK' }
    });
  }
  if (d.riderLatitude != null && d.riderLongitude != null) {
    list.push({
      id: nid++,
      latitude: d.riderLatitude,
      longitude: d.riderLongitude,
      title: '我',
      width: 32,
      height: 32,
      label: markerLabel('我', '#2E7D32'),
      callout: { content: '我的位置（上报）', display: 'BYCLICK' }
    });
  }
  return list;
});

const mapCenter = computed(() => {
  const pts = markers.value;
  if (!pts.length) return { lat: 30.45, lng: 114.92 };
  let sLat = 0;
  let sLng = 0;
  for (const p of pts) {
    sLat += p.latitude;
    sLng += p.longitude;
  }
  return { lat: sLat / pts.length, lng: sLng / pts.length };
});

const polyline = computed(() => {
  const d = detail.value;
  if (!d) return [];
  if (
    d.riderLatitude == null ||
    d.riderLongitude == null ||
    d.deliveryLatitude == null ||
    d.deliveryLongitude == null
  ) {
    return [];
  }
  return [
    {
      points: [
        { latitude: d.riderLatitude, longitude: d.riderLongitude },
        { latitude: d.deliveryLatitude, longitude: d.deliveryLongitude }
      ],
      color: '#1565C0AA',
      width: 4
    }
  ];
});

const loadDetail = async () => {
  const id = orderId.value;
  if (!id || !store.user?.id) return;
  try {
    const r = await getRiderOrderView(Number(id), store.user.id);
    if (r.code === 200) detail.value = r.data;
  } catch {
    /* keep previous */
  }
};

onLoad(async (options) => {
  orderId.value = options?.id ? Number(options.id) : null;
  if (!orderId.value || !store.user?.id) {
    loading.value = false;
    return;
  }
  await loadDetail();
  loading.value = false;
});

onShow(() => {
  if (pollTimer) clearInterval(pollTimer);
  pollTimer = setInterval(() => {
    if (orderId.value && store.user?.id) loadDetail();
  }, 8000);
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
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 40rpx;
}
.state {
  text-align: center;
  padding-top: 120rpx;
  color: #999;
  font-size: 28rpx;
}
.map-wrap {
  margin: 20rpx;
  background: #fff;
  border-radius: 12rpx;
  overflow: hidden;
}
.map {
  width: 100%;
  height: 420rpx;
}
.map-tip {
  display: block;
  padding: 12rpx 16rpx 16rpx;
  font-size: 22rpx;
  color: #888;
  line-height: 1.4;
}
.body {
  padding: 0 0 20rpx;
}
.card {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin: 16rpx 20rpx;
}
.no {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}
.sec {
  font-size: 24rpx;
  color: #999;
}
.sec.mt {
  margin-top: 20rpx;
}
.val {
  display: block;
  margin-top: 8rpx;
  font-size: 28rpx;
  color: #333;
  line-height: 1.5;
}
.line {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
  font-size: 28rpx;
}
.line:last-child {
  border-bottom: none;
}
.nm {
  flex: 1;
  min-width: 0;
  color: #333;
}
.qt {
  color: #666;
}
.tp {
  font-size: 22rpx;
  color: #ff6b6b;
}
</style>
