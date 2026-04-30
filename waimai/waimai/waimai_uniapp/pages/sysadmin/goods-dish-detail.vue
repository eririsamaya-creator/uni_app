<template>
  <view class="page">
    <view v-if="loading" class="state">加载中…</view>
    <view v-else-if="!dish" class="state">无法加载菜品</view>
    <view v-else class="card">
      <text class="name">{{ dish.name }}</text>
      <text class="meta">¥{{ dish.price }} · 分类 {{ dish.categoryName || dish.categoryId }}</text>
      <text v-if="dish.description" class="desc">{{ dish.description }}</text>
      <image v-if="dish.image" class="img" :src="resolveAssetUrl(dish.image)" mode="aspectFill" />
      <view v-if="dish.flavors?.length" class="sec">口味</view>
      <view v-for="(f, i) in dish.flavors || []" :key="i" class="fl">
        <text>{{ flavorLine(f) }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { getDishById } from '../../api';
import { resolveAssetUrl } from '../../utils/config';

const loading = ref(true);
const dish = ref(null);

const flavorLine = (f) => {
  if (!f) return '';
  const n = String(f.name ?? '').trim();
  const v = String(f.value ?? '').trim();
  if (!v || n === v) return n || v;
  return `${n}：${v}`;
};

onLoad(async (options) => {
  const id = options?.id ? Number(options.id) : null;
  const sellerId = options?.sellerId ? Number(options.sellerId) : null;
  if (!id || !sellerId) {
    loading.value = false;
    return;
  }
  try {
    const r = await getDishById(id, sellerId);
    if (r.code === 200) dish.value = r.data;
  } catch {
    dish.value = null;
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
.desc {
  display: block;
  margin-top: 16rpx;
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
.fl {
  padding: 12rpx 0;
  font-size: 28rpx;
  color: #333;
  border-bottom: 1rpx solid #f0f0f0;
}
</style>
