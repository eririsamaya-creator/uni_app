<template>
  <view class="page">
    <view v-if="loading" class="state">加载中…</view>
    <view v-else-if="!d" class="state">无法加载</view>
    <view v-else class="body">
      <view class="card">
        <text class="h">反馈内容</text>
        <text class="t">{{ d.feedbackContent }}</text>
        <text class="sub">{{ formatTime(d.feedbackTime) }}</text>
      </view>
      <view class="card">
        <text class="h">订单</text>
        <text class="row">编号：{{ d.orderNumber }}</text>
        <text class="row">状态：{{ d.orderStatus }} · 支付：{{ d.paymentStatus }}</text>
        <text class="row">金额：¥{{ fmt(d.amount) }}</text>
        <text class="row">下单：{{ formatTime(d.orderTime) }}</text>
        <text class="row">地址：{{ d.addressSummary || '—' }}</text>
      </view>
      <view class="card">
        <text class="h">买家</text>
        <text class="row">用户名：{{ d.buyerUsername || '—' }}</text>
        <text class="row">昵称：{{ d.buyerNickname || '—' }}</text>
        <text class="row">手机：{{ d.buyerPhone || '—' }}</text>
      </view>
      <view class="card">
        <text class="h">商家</text>
        <text class="row">店铺：{{ d.shopName || '—' }}</text>
        <text class="row">用户名：{{ d.sellerUsername || '—' }}</text>
        <text class="row">昵称：{{ d.sellerNickname || '—' }}</text>
        <text class="row">手机：{{ d.sellerPhone || '—' }}</text>
      </view>
      <view class="card">
        <text class="h">骑手</text>
        <view v-if="d.riderId">
          <text class="row">用户名：{{ d.riderUsername || '—' }}</text>
          <text class="row">昵称：{{ d.riderNickname || '—' }}</text>
          <text class="row">手机：{{ d.riderPhone || '—' }}</text>
        </view>
        <text v-else class="muted">暂无骑手接单</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { sysadminFeedbackDetail } from '../../api';
import { useStore } from '../../store';

const store = useStore();
const loading = ref(true);
const d = ref(null);

const fmt = (a) => {
  const n = Number(a);
  return Number.isFinite(n) ? n.toFixed(2) : '0.00';
};

const formatTime = (raw) => {
  if (!raw) return '';
  const t = new Date(raw);
  if (Number.isNaN(t.getTime())) return String(raw);
  const y = t.getFullYear();
  const m = String(t.getMonth() + 1).padStart(2, '0');
  const day = String(t.getDate()).padStart(2, '0');
  const h = String(t.getHours()).padStart(2, '0');
  const min = String(t.getMinutes()).padStart(2, '0');
  return `${y}-${m}-${day} ${h}:${min}`;
};

onLoad(async (opt) => {
  const id = opt?.id;
  if (!id || !store.user?.id) {
    loading.value = false;
    return;
  }
  try {
    const r = await sysadminFeedbackDetail(store.user.id, id);
    if (r.code === 200) d.value = r.data;
  } finally {
    loading.value = false;
  }
});
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20rpx;
}
.state {
  text-align: center;
  padding-top: 100rpx;
  color: #999;
}
.card {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}
.h {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
  margin-bottom: 12rpx;
  color: #333;
}
.t {
  font-size: 28rpx;
  color: #333;
  line-height: 1.5;
}
.sub {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #999;
}
.row {
  display: block;
  font-size: 26rpx;
  color: #555;
  margin-top: 8rpx;
}
.muted {
  font-size: 26rpx;
  color: #999;
}
</style>
