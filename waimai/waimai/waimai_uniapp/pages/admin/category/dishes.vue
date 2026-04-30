<template>
  <view class="page">
    <view class="header">
      <text class="title">{{ categoryName || '分类菜品' }}</text>
      <text class="sub">该分类下的菜品列表</text>
    </view>

    <view v-if="loading" class="state-wrap">
      <text class="state-text">菜品加载中...</text>
    </view>

    <view v-else-if="dishes.length === 0" class="state-wrap">
      <uni-icons type="shop" size="54" color="#c9c9c9"></uni-icons>
      <text class="state-text">该分类下暂无菜品</text>
    </view>

    <view v-else class="list-wrap">
      <view v-for="dish in dishes" :key="dish.id" class="dish-card">
        <image :src="getImageUrl(dish.image)" class="dish-image" mode="aspectFill"></image>
        <view class="dish-main">
          <text class="dish-name">{{ dish.name }}</text>
          <text class="dish-price">¥{{ formatPrice(dish.price) }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onLoad, onShow } from '@dcloudio/uni-app';
import { get } from '../../../utils/request';
import { useStore } from '../../../store';
import { resolveAssetUrl } from '../../../utils/config';

const store = useStore();
const loading = ref(false);
const categoryId = ref(null);
const categoryName = ref('');
const dishes = ref([]);

onLoad((options) => {
  if (options?.categoryId) {
    categoryId.value = Number(options.categoryId);
  }
  if (options?.categoryName) {
    categoryName.value = decodeURIComponent(options.categoryName);
  }
});

const loadDishes = async () => {
  const sellerId = store.user?.id;
  if (!sellerId || !categoryId.value) {
    dishes.value = [];
    return;
  }
  loading.value = true;
  try {
    const res = await get('/admin/dish/all', { sellerId });
    const all = Array.isArray(res?.data) ? res.data : [];
    dishes.value = all.filter(item => Number(item?.categoryId) === Number(categoryId.value));
  } catch (error) {
    dishes.value = [];
    uni.showToast({ title: '加载菜品失败', icon: 'none' });
  } finally {
    loading.value = false;
  }
};

onShow(() => {
  loadDishes();
});

const formatPrice = (price) => {
  const num = Number(price || 0);
  return Number.isNaN(num) ? '0.00' : num.toFixed(2);
};

const getImageUrl = (imagePath) => {
  if (!imagePath) return '';
  return resolveAssetUrl(imagePath);
};
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f5f5; padding: 24rpx; }
.header {
  background: #fff;
  border-radius: 16rpx;
  padding: 22rpx;
  margin-bottom: 14rpx;
}
.title { display: block; font-size: 32rpx; color: #333; font-weight: 700; }
.sub { display: block; margin-top: 8rpx; color: #999; font-size: 24rpx; }
.state-wrap {
  height: 60vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.state-text { margin-top: 12rpx; color: #999; font-size: 26rpx; }
.dish-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 18rpx;
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}
.dish-image {
  width: 110rpx;
  height: 110rpx;
  border-radius: 12rpx;
  background: #f2f2f2;
  margin-right: 16rpx;
}
.dish-main { flex: 1; }
.dish-name { display: block; font-size: 30rpx; color: #333; font-weight: 600; }
.dish-price { display: block; margin-top: 8rpx; font-size: 28rpx; color: #ff6b6b; }
</style>
