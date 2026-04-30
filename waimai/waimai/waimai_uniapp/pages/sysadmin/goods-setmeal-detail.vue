<template>
  <view class="page">
    <view v-if="loading" class="state">加载中…</view>
    <view v-else-if="!sm" class="state">无法加载套餐</view>
    <view v-else class="card">
      <text v-if="pendingHint" class="pending-hint">{{ pendingHint }}</text>
      <text class="name">{{ sm.name }}</text>
      <text class="meta">¥{{ sm.price }}{{ sm.categoryName ? ' · ' + sm.categoryName : '' }}</text>
      <view class="desc-block">
        <text class="desc-label">套餐描述</text>
        <text class="desc">{{ descText }}</text>
      </view>
      <image v-if="sm.image" class="img" :src="resolveAssetUrl(sm.image)" mode="aspectFill" />
      <view v-if="sm.setmealDishes?.length" class="sec">包含菜品</view>
      <view v-for="(line, i) in sm.setmealDishes || []" :key="i" class="line">
        <text>{{ dishLineName(line) }} ×{{ line.copies }}</text>
        <text class="p">¥{{ line.price }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { sysadminSetmealAdminDetail } from '../../api';
import { useStore } from '../../store';
import { resolveAssetUrl } from '../../utils/config';

const store = useStore();
const loading = ref(true);
const sm = ref(null);
const auditItemId = ref(null);

const pendingHint = computed(() => {
  if (auditItemId.value != null) {
    return '以下为卖家本次修改待审内容（含描述），通过前线上仍为旧版。';
  }
  return '';
});

const descText = computed(() => {
  const d = sm.value?.description;
  if (d != null && String(d).trim() !== '') return String(d);
  return '—';
});

const dishLineName = (line) => line?.dishName || line?.name || '—';

onLoad(async (options) => {
  const id = options?.id ? Number(options.id) : null;
  const sellerId = options?.sellerId ? Number(options.sellerId) : null;
  const aid = options?.auditItemId ? Number(options.auditItemId) : null;
  auditItemId.value = aid != null && !Number.isNaN(aid) ? aid : null;
  const adminId = store.user?.id;
  if (!id || !sellerId || !adminId) {
    loading.value = false;
    return;
  }
  try {
    const r = await sysadminSetmealAdminDetail(id, sellerId, adminId, auditItemId.value);
    if (r.code === 200) sm.value = r.data;
  } catch {
    sm.value = null;
  } finally {
    loading.value = false;
  }
});
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 24rpx;
}
.state {
  text-align: center;
  padding-top: 120rpx;
  color: #999;
}
.card {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
}
.pending-hint {
  display: block;
  font-size: 24rpx;
  color: #e65100;
  line-height: 1.5;
  margin-bottom: 16rpx;
}
.name {
  font-size: 34rpx;
  font-weight: 600;
  color: #333;
}
.meta {
  display: block;
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #888;
}
.desc-block {
  margin-top: 20rpx;
}
.desc-label {
  display: block;
  font-size: 24rpx;
  color: #999;
  margin-bottom: 8rpx;
}
.desc {
  display: block;
  font-size: 28rpx;
  color: #555;
  line-height: 1.5;
}
.img {
  width: 100%;
  height: 360rpx;
  margin-top: 20rpx;
  border-radius: 8rpx;
}
.sec {
  margin-top: 24rpx;
  font-size: 26rpx;
  color: #999;
}
.line {
  display: flex;
  justify-content: space-between;
  padding: 16rpx 0;
  font-size: 28rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.p {
  color: #666;
}
</style>
