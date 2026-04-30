<template>
  <view class="page">
    <view v-if="loading" class="state">加载中…</view>
    <view v-else-if="!list.length" class="state">暂无反馈</view>
    <view v-else>
      <view v-for="f in list" :key="f.id" class="card" @click="goDetail(f)">
        <text class="meta">订单编号 {{ f.orderNumber || ('#' + f.orderId) }} · 买家 {{ f.buyerUsername || '—' }}</text>
        <text class="time">{{ formatTime(f.createTime) }}</text>
        <text class="content">{{ f.content }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { sysadminFeedbacks } from '../../api';
import { useStore } from '../../store';

const store = useStore();
const list = ref([]);
const loading = ref(false);

const formatTime = (raw) => {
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

const load = async () => {
  if (!store.user?.id) return;
  loading.value = true;
  try {
    const r = await sysadminFeedbacks(store.user.id);
    if (r.code === 200) {
      list.value = Array.isArray(r.data) ? r.data : [];
    }
  } catch {
    list.value = [];
  } finally {
    loading.value = false;
  }
};

onShow(() => load());

const goDetail = (f) => {
  if (!f?.id) return;
  uni.navigateTo({ url: `/pages/sysadmin/feedback-detail?id=${f.id}` });
};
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
  font-size: 28rpx;
}
.card {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}
.meta {
  display: block;
  font-size: 24rpx;
  color: #888;
}
.time {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #bbb;
}
.content {
  display: block;
  margin-top: 16rpx;
  font-size: 28rpx;
  color: #333;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
