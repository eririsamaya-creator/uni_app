<template>
  <view class="page">
    <text class="tip">展示您对已上线内容修改的审核进度；拒绝时会显示平台说明。</text>
    <view v-if="loading" class="state">加载中…</view>
    <view v-else-if="!list.length" class="state">暂无审核记录</view>
    <view v-else>
      <view v-for="it in list" :key="it.id" class="card">
        <text class="sum">{{ it.summary }}</text>
        <text class="st" :class="'s' + it.status">{{ it.statusLabel }}</text>
        <text v-if="it.status === 2 && it.rejectReason" class="reason">原因：{{ it.rejectReason }}</text>
        <text class="time">{{ formatTime(it.createTime) }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { getSellerAuditItems } from '../../api';
import { useStore } from '../../store';

const store = useStore();
const list = ref([]);
const loading = ref(false);

const formatTime = (raw) => {
  if (!raw) return '';
  const d = new Date(raw);
  if (Number.isNaN(d.getTime())) return String(raw);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
};

const load = async () => {
  if (!store.user?.id) return;
  loading.value = true;
  try {
    const r = await getSellerAuditItems(store.user.id);
    if (r.code === 200) list.value = Array.isArray(r.data) ? r.data : [];
  } catch {
    list.value = [];
  } finally {
    loading.value = false;
  }
};

onShow(() => load());
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20rpx;
}
.tip {
  display: block;
  font-size: 24rpx;
  color: #888;
  margin-bottom: 20rpx;
  line-height: 1.5;
}
.state {
  text-align: center;
  color: #999;
  padding-top: 60rpx;
}
.card {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}
.sum {
  font-size: 28rpx;
  color: #333;
  font-weight: 600;
}
.st {
  display: block;
  margin-top: 10rpx;
  font-size: 26rpx;
}
.st.s0 {
  color: #ff9800;
}
.st.s1 {
  color: #4caf50;
}
.st.s2 {
  color: #f44336;
}
.reason {
  display: block;
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #666;
  line-height: 1.4;
}
.time {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #bbb;
}
</style>
