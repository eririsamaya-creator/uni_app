<template>
  <view class="recommend-container">
    <view v-if="loading" class="loading-container">
      <text>加载中...</text>
    </view>

    <view v-else-if="recommendedProducts.length === 0" class="empty-state">
      <uni-icons type="star" size="60" color="#ccc"></uni-icons>
      <text class="empty-text">{{ emptyText }}</text>
    </view>

    <view v-else class="product-grid">
      <view
        v-for="product in recommendedProducts"
        :key="product.id"
        class="product-item"
        @click="goToProductDetail(product)"
      >
        <image :src="getImageUrl(product.image)" mode="aspectFill" class="product-image" />
        <view class="product-info">
          <text class="product-name">{{ product.name }}</text>
          <text class="product-price">¥{{ product.price }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { getRecommendedDishes } from '../../api';
import { useStore } from '../../store';
import { resolveAssetUrl } from '../../utils/config';

export default {
  setup() {
    const store = useStore();

    const loading = ref(false);
    const recommendedProducts = ref([]);
    const emptyText = ref('暂无推荐菜品');

    const getImageUrl = (imagePath) => {
      if (!imagePath) return '/static/uploads/默认.png';
      return resolveAssetUrl(imagePath);
    };

    /** 仅使用后端推荐算法（口味偏好 + 省份普遍口味），不再拉取全平台在售商品 */
    const loadRecommendedProducts = async () => {
      if (!store.user || !store.user.id) {
        recommendedProducts.value = [];
        emptyText.value = '请先登录后查看推荐';
        return;
      }

      loading.value = true;
      emptyText.value = '暂无推荐菜品';

      try {
        const response = await getRecommendedDishes(store.user.id, 30);
        if (response.code === 200 && Array.isArray(response.data)) {
          recommendedProducts.value = response.data
            .filter((d) => d != null && d.sellerId != null && d.id != null)
            .map((d) => ({
              id: d.id,
              name: d.name,
              price: d.price,
              image: d.image,
              type: 'dish',
              sellerId: d.sellerId
            }));
          if (recommendedProducts.value.length === 0) {
            emptyText.value = '暂无可推荐菜品，请稍后再试';
          }
        } else {
          recommendedProducts.value = [];
          emptyText.value = response.message || '加载推荐失败';
        }
      } catch (error) {
        console.error('加载推荐商品失败:', error);
        recommendedProducts.value = [];
        emptyText.value = '加载失败，请检查网络';
      } finally {
        loading.value = false;
      }
    };

    const goToProductDetail = (product) => {
      uni.navigateTo({
        url: `/pages/dish/detail?id=${product.id}&type=dish&shopId=${encodeURIComponent(product.sellerId)}`
      });
    };

    onShow(() => {
      loadRecommendedProducts();
    });

    return {
      loading,
      recommendedProducts,
      emptyText,
      getImageUrl,
      goToProductDetail
    };
  }
};
</script>

<style lang="scss" scoped>
.recommend-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 20rpx;
  padding-bottom: 40rpx;
}

.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 50vh;
  color: #666;
  font-size: 28rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 50vh;

  .empty-text {
    font-size: 28rpx;
    color: #999;
    margin-top: 20rpx;
    text-align: center;
    padding: 0 40rpx;
  }
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
}

.product-item {
  background-color: #fff;
  border-radius: 12rpx;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 200rpx;
  display: block;
}

.product-info {
  padding: 12rpx;
}

.product-name {
  display: block;
  font-size: 26rpx;
  color: #333;
  margin-bottom: 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #ff6b6b;
}
</style>

<style lang="scss">
page {
  background-color: #f5f5f5;
}
</style>
