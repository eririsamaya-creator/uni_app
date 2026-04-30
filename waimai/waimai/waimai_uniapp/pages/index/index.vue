<template>
  <view class="index-container">
    <!-- 推荐菜品板块 -->
    <view class="recommend-section">
      <view class="recommend-header">
        <text class="recommend-title">推荐菜品</text>
        <view class="recommend-more" @click="goToRecommendPage">
          <text class="recommend-more-text">更多</text>
          <uni-icons type="right" size="16" color="#ff6b6b"></uni-icons>
        </view>
      </view>
      <view class="recommend-content">
        <template v-if="recommendedDishes.length > 0">
          <view 
            v-for="dish in recommendedDishes.slice(0, 2)" 
            :key="dish.id" 
            class="recommend-dish-item"
            @click="handleDishDetail(dish.id, dish.type, dish.sellerId)"
          >
            <image :src="getImageUrl(dish.image)" mode="aspectFill" class="recommend-dish-image"></image>
            <text class="recommend-dish-name">{{ dish.name }}</text>
            <text class="recommend-dish-price">¥{{ dish.price }}</text>
          </view>
        </template>
        <view v-else class="recommend-dish-item">
          <text class="no-data-text">暂无推荐</text>
        </view>
        <view class="recommend-more-btn" @click="goToRecommendPage">
          <uni-icons type="shop" size="40" color="#ff6b6b"></uni-icons>
          <text class="recommend-more-btn-text">进入推荐</text>
        </view>
      </view>
    </view>
    
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-bar__input">
        <uni-icons type="search" size="16" color="#999"></uni-icons>
        <input 
          v-model="searchKeyword" 
          type="text" 
          class="search-input"
          placeholder="搜索商家、菜品"
          placeholder-style="color: #999"
          @input="handleSearch"
          @confirm="handleSearch"
        />
      </view>
      <text v-if="searchKeyword" class="search-clear" @click="clearSearch">✕</text>
    </view>
    
    <!-- 商家列表 -->
    <view class="merchants-list">
      <view 
        v-for="merchant in filteredMerchants" 
        :key="merchant.id" 
        class="merchant-item"
      >
        <!-- 商家头部信息 -->
        <view class="merchant-header">
          <image :src="getImageUrl(merchant.image)" mode="aspectFill" class="merchant-logo"></image>
          <text class="merchant-name">{{ merchant.name }}</text>
        </view>
        
        <!-- 商家菜品 -->
        <view class="merchant-dishes">
          <!-- 前三个商品 -->
          <view 
            v-for="dish in merchant.dishes.slice(0, 3)" 
            :key="dish.id" 
            class="dish-item" 
            @click.stop="handleDishDetail(dish.id, dish.type, merchant.sellerId)"
          >
            <image :src="getImageUrl(dish.image)" mode="aspectFill" class="dish-image"></image>
            <text class="dish-name">{{ dish.name }}</text>
            <text class="dish-price">¥{{ dish.price }}</text>
          </view>
        </view>
        <!-- 进店图标 -->
        <view class="enter-shop-container">
          <view class="enter-shop-item" @click="enterShop(merchant.id)">
            <uni-icons type="shop" size="40" color="#999"></uni-icons>
            <text class="enter-shop-text">进店</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 空商家提示 -->
    <view v-if="filteredMerchants.length === 0" class="empty-merchants">
      <uni-icons type="shop" size="100" color="#ccc"></uni-icons>
      <text class="empty-text">暂无商家</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { onPullDownRefresh } from '@dcloudio/uni-app';
import { useStore } from '../../store';
import { getShopList, getOnSaleDishes, getOnSaleSetmeals, getRecommendedDishes } from '../../api';
import { resolveAssetUrl } from '../../utils/config';

const store = useStore();

// 搜索关键词
const searchKeyword = ref('');

// 推荐菜品
const recommendedDishes = ref([]);

// 商家数据
const merchants = ref([]);

// 过滤后的商家列表（只显示有在售商品的店铺）
const filteredMerchants = computed(() => {
  let result = merchants.value.filter(merchant => merchant.dishes && merchant.dishes.length > 0);
  
  // 如果有搜索关键词，进行模糊搜索
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.trim().toLowerCase();
    result = result.filter(merchant => {
      // 搜索店铺名称
      const shopNameMatch = merchant.name.toLowerCase().includes(keyword);
      
      // 搜索店铺菜品
      const dishMatch = merchant.dishes.some(dish => 
        dish.name.toLowerCase().includes(keyword)
      );
      
      // 店铺名称或菜品匹配都显示
      return shopNameMatch || dishMatch;
    });
  }
  
  return result;
});

// 页面加载时
onMounted(() => {
  // 检查登录状态
  if (!store.user.id) {
    uni.navigateTo({
      url: '/pages/auth/login'
    });
    return;
  }
  
  // 加载数据
  loadData();
});

// 下拉刷新：重新加载推荐与商家列表
onPullDownRefresh(async () => {
  if (!store.user?.id) {
    uni.stopPullDownRefresh();
    return;
  }
  try {
    await loadData();
  } catch (e) {
    console.error('下拉刷新失败:', e);
  } finally {
    uni.stopPullDownRefresh();
  }
});

// 加载推荐菜品
const loadRecommendedDishes = async () => {
  try {
    if (!store.user || !store.user.id) {
      return;
    }
    
    const response = await getRecommendedDishes(store.user.id, 10);
    if (response.code === 200 && response.data) {
      // 为每个菜品添加 sellerId 信息，确保都是菜品类型
      recommendedDishes.value = response.data.map(dish => ({
        ...dish,
        type: 'dish', // 固定为菜品类型
        sellerId: dish.sellerId || 1
      }));
    }
  } catch (error) {
    console.error('加载推荐菜品失败:', error);
  }
};

// 跳转到推荐菜品页面
const goToRecommendPage = () => {
  uni.navigateTo({
    url: '/pages/recommend/recommend'
  });
};

// 加载数据
const loadData = async () => {
  try {
    // 加载推荐菜品
    await loadRecommendedDishes();
    
    // 获取所有店铺列表
    const shopResponse = await getShopList();
    if (shopResponse.code === 200 && shopResponse.data) {
      const shops = shopResponse.data;
      
      // 为每个店铺获取菜品和套餐数据
      const merchantsData = [];
      for (const shop of shops) {
        // 获取店铺的在售菜品数据
        const dishResponse = await getOnSaleDishes(shop.sellerId);
        const dishes = dishResponse.code === 200 ? dishResponse.data : [];
        
        // 获取店铺的在售套餐数据
        const setmealResponse = await getOnSaleSetmeals(shop.sellerId);
        const setmeals = setmealResponse.code === 200 ? setmealResponse.data : [];
        
        // 合并菜品和套餐数据，并按sort字段排序，过滤掉未分类商品
        const allItems = [
          ...dishes.map(dish => ({
            id: dish.id,
            name: dish.name,
            price: dish.price,
            image: dish.image,
            type: 'dish',
            sort: dish.sort !== null && dish.sort !== undefined ? dish.sort : 9999,
            sortCategory: dish.sortCategory
          })),
          ...setmeals.map(setmeal => ({
            id: setmeal.id,
            name: setmeal.name,
            price: setmeal.price,
            image: setmeal.image,
            type: 'setmeal',
            sort: setmeal.sort !== null && setmeal.sort !== undefined ? setmeal.sort : 9999,
            sortCategory: setmeal.sortCategory
          }))
        ].filter(item => item.sortCategory != null && item.sortCategory !== undefined)
         .sort((a, b) => a.sort - b.sort);
        
        // 添加店铺数据
        merchantsData.push({
          id: shop.id,
          name: shop.name,
          image: shop.image,
          dishes: allItems,
          sellerId: shop.sellerId
        });
      }
      
      merchants.value = merchantsData;
    }
  } catch (error) {
    console.error('加载数据失败:', error);
  }
};

// 处理菜品详情
const handleDishDetail = (dishId, type, shopId) => {
  console.log('首页点击菜品:', dishId, type, shopId);
  // 跳转到菜品详情页面
  uni.navigateTo({
    url: `/pages/dish/detail?id=${dishId}&type=${type}&shopId=${shopId}`
  });
};

// 进店
const enterShop = (merchantId) => {
  // 跳转到店铺详情页
  uni.navigateTo({
    url: `/pages/shop/detail?merchantId=${merchantId}`
  });
};

// 处理搜索
const handleSearch = () => {
  console.log('搜索关键词:', searchKeyword.value);
  // computed 会自动响应 searchKeyword 的变化并重新计算
};

// 清空搜索
const clearSearch = () => {
  searchKeyword.value = '';
  console.log('清空搜索');
};

// 获取图片URL
const getImageUrl = (imagePath) => {
  if (!imagePath) return 'https://via.placeholder.com/200x200?text=Dish';
  return resolveAssetUrl(imagePath);
};
</script>

<style lang="scss" scoped>
.index-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 60px;
}

// 推荐菜品板块
.recommend-section {
  background-color: #fff;
  margin-bottom: 20rpx;
  padding: 32rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
  
  .recommend-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24rpx;
    
    .recommend-title {
      font-size: 32rpx;
      font-weight: 600;
      color: #333;
    }
    
    .recommend-more {
      display: flex;
      align-items: center;
      
      .recommend-more-text {
        font-size: 24rpx;
        color: #ff6b6b;
        margin-right: 8rpx;
      }
    }
  }
  
  .recommend-content {
    display: flex;
    gap: 20rpx;
    align-items: stretch;
    
    .recommend-dish-item {
      flex: 1;
      background-color: #f9f9f9;
      border-radius: 16rpx;
      padding: 20rpx;
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .recommend-dish-image {
        width: 100%;
        height: 200rpx;
        border-radius: 12rpx;
        margin-bottom: 12rpx;
        object-fit: cover;
      }
      
      .recommend-dish-name {
        font-size: 26rpx;
        color: #333;
        margin-bottom: 8rpx;
        text-align: center;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 1;
        -webkit-box-orient: vertical;
      }
      
      .recommend-dish-price {
        font-size: 28rpx;
        color: #ff6b6b;
        font-weight: 600;
      }
    }
    
    .recommend-more-btn {
      width: 160rpx;
      background-color: #fff5f5;
      border-radius: 16rpx;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 20rpx;
      
      .recommend-more-btn-text {
        font-size: 24rpx;
        color: #ff6b6b;
        margin-top: 12rpx;
        text-align: center;
      }
    }
    
    .no-data-text {
      font-size: 26rpx;
      color: #999;
      text-align: center;
      padding: 40rpx 0;
    }
  }
}

.search-bar {
  padding: 12px 16px;
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  
  &__input {
    flex: 1;
    display: flex;
    align-items: center;
    height: 36px;
    background-color: #f0f0f0;
    border-radius: 36rpx;
    padding: 0 24rpx;
    
    .search-input {
      flex: 1;
      font-size: 28rpx;
      color: #333;
      margin-left: 16rpx;
    }
  }
  
  .search-clear {
    font-size: 32rpx;
    color: #999;
    margin-left: 16rpx;
    padding: 8rpx;
  }
}

.quick-nav {
  display: flex;
  background-color: #fff;
  padding: 24rpx 0;
  margin-bottom: 16rpx;
}

.merchants-list {
  padding: 0 32rpx 32rpx;
}

.merchant-item {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.merchant-header {
  margin-bottom: 24rpx;
  padding-bottom: 16rpx;
  border-bottom: 1rpx solid #f0f0f0;
  display: flex;
  align-items: center;
}

.merchant-logo {
  width: 28rpx;
  height: 28rpx;
  border-radius: 4rpx;
  margin-right: 12rpx;
  object-fit: cover;
}

.merchant-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.merchant-dishes {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10rpx;
  width: 100%;
  box-sizing: border-box;
  padding: 0 8rpx;
  margin-bottom: 16rpx;
}

/* 进店图标容器 */
.enter-shop-container {
  display: flex;
  justify-content: center;
  padding: 0 8rpx;
}

/* 进店图标 */
.enter-shop-item {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 1rpx solid #e0e0e0;
  border-radius: 8rpx;
  background-color: #f9f9f9;
  cursor: pointer;
  padding: 20rpx 0;
  
  &:hover {
    background-color: #f0f0f0;
  }
}

.enter-shop-text {
  font-size: 20rpx;
  color: #666;
  margin-top: 8rpx;
}

.dish-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.dish-image {
  width: 100%;
  max-height: 120rpx;
  object-fit: cover;
  border-radius: 8rpx;
  margin-bottom: 4rpx;
}

.dish-name {
  font-size: 18rpx;
  color: #333;
  margin-bottom: 2rpx;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-clamp: 1;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  width: 100%;
}

.dish-price {
  font-size: 20rpx;
  font-weight: 600;
  color: #ff6b6b;
}

.enter-shop-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 1rpx solid #e0e0e0;
  border-radius: 8rpx;
  background-color: #f9f9f9;
  cursor: pointer;
  
  &:hover {
    background-color: #f0f0f0;
  }
}

.enter-shop-text {
  font-size: 20rpx;
  color: #666;
  margin-top: 8rpx;
}

.empty-merchants {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 80vh;
  
  .empty-text {
    font-size: 32rpx;
    color: #999;
    margin: 40rpx 0;
  }
}
</style>