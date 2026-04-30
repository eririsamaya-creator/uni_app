<template>
  <view class="dish-detail-container">
    <!-- 加载中 -->
    <view v-if="!dish.id" class="loading-container">
      <text>加载中...</text>
    </view>
    
    <!-- 菜品/套餐图片 -->
    <view v-else class="dish-image">
      <image :src="getImageUrl(dish.image)" mode="aspectFill" class="dish-image__img"></image>
    </view>
    
    <!-- 菜品/套餐信息 -->
    <view v-if="dish.id" class="dish-info">
      <text class="dish-info__name">{{ dish.name }}</text>
      <text class="dish-info__price">¥{{ dish.price }}</text>
      <text class="dish-info__description">{{ dish.description || '无' }}</text>
      
      <!-- 口味：直接展示，无需用户选择 -->
      <view v-if="dish.flavors && dish.flavors.length > 0" class="dish-flavors">
        <text class="dish-flavors__title">口味</text>
        <view class="dish-flavors__chips">
          <block v-for="flavor in dish.flavors" :key="flavor.id">
            <view
              v-for="(raw, index) in flavor.value.split(',')"
              :key="String(flavor.id) + '-' + index"
              class="dish-flavors__chip"
            >
              {{ raw.trim() }}
            </view>
          </block>
        </view>
      </view>
      
      <!-- 套餐包含菜品 -->
      <view v-if="dish.setmealDishes && dish.setmealDishes.length > 0" class="setmeal-dishes">
        <text class="setmeal-dishes__title">套餐包含</text>
        <view class="setmeal-dishes__list">
          <view 
            v-for="(setmealDish, index) in dish.setmealDishes" 
            :key="index" 
            class="setmeal-dishes__item"
            @click="navigateToDishDetail(setmealDish.dishId)"
          >
            <image v-if="setmealDish.image" :src="getImageUrl(setmealDish.image)" mode="aspectFill" class="setmeal-dishes__item-image"></image>
            <text class="setmeal-dishes__item-name">{{ setmealDish.name || setmealDish.dishName }}</text>
            <text class="setmeal-dishes__item-price">¥{{ setmealDish.price }} × {{ setmealDish.copies }}</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 底部操作栏 -->
    <view class="dish-action">
      <view class="dish-action__cart" @click="handleCart">
        <uni-icons type="shop-filled" size="24" color="#333"></uni-icons>
        <view v-if="cartCount > 0" class="dish-action__cart-badge">{{ cartCount }}</view>
      </view>
      <view class="dish-action__quantity">
        <uni-icons type="minus" size="20" color="#333" @click="handleDecrease"></uni-icons>
        <text class="dish-action__quantity-text">{{ quantity }}</text>
        <uni-icons type="plus" size="20" color="#333" @click="handleIncrease"></uni-icons>
      </view>
      <view class="dish-action__add" @click="handleAddToCart">
        <text class="dish-action__add-text">加入购物车</text>
      </view>
      <view class="dish-action__buy" @click="handleBuyNow">
        <text class="dish-action__buy-text">立即购买</text>
      </view>
    </view>
  </view>
</template>

<script>
import { ref, onMounted } from 'vue';
import { onLoad, onShow } from '@dcloudio/uni-app';
import { getDishById, getSetmealById } from '../../api';
import { useStore } from '../../store';
import { resolveAssetUrl } from '../../utils/config';

export default {
  setup() {
    // 获取图片 URL
    const getImageUrl = (imagePath) => {
      if (!imagePath) return '/static/uploads/默认.png';
      return resolveAssetUrl(imagePath);
    };

    const store = useStore();

    // 路由参数：shopId 为商家 sellerId；merchantId 为店铺表 id（用于返回店铺详情）
    let id, type, shopId, merchantId;
    
    // 在 onLoad 中接收参数
    onLoad((options) => {
      console.log('onLoad options:', options);
      id = options?.id;
      type = options?.type || 'dish';
      shopId = options?.shopId || options?.sellerId;
      merchantId = options?.merchantId || null;
      
      console.log('商品详情页参数:', {
        id: id,
        type: type,
        shopId: shopId,
        merchantId: merchantId
      });
      
      // 设置导航栏标题
      uni.setNavigationBarTitle({
        title: type === 'dish' ? '菜品详情' : '套餐详情'
      });
      
      // 检查 id 参数是否存在
      if (!id) {
        console.error('缺少 id 参数！options:', options);
        uni.showToast({
          title: '参数错误，无法加载详情',
          icon: 'none',
          duration: 2000
        });
        setTimeout(() => {
          uni.navigateBack();
        }, 1500);
        return;
      }
      
      // 加载购物车数量
      if (shopId && store.user && store.user.id) {
        store.loadCartFromStorage(shopId).then(() => {
          cartCount.value = store.getCartCountByShopId(shopId);
        });
      }
      
      // 加载详情
      loadDishDetail();
    });

    // 菜品信息
    const dish = ref({
      id: '',
      name: '',
      price: 0,
      description: '',
      image: '',
      flavors: [],
      setmealDishes: []
    });

    // 数量
    const quantity = ref(1);

    // 购物车数量
    const cartCount = ref(shopId ? store.getCartCountByShopId(shopId) : 0);

    // 页面加载时
    onMounted(() => {
      if (id) {
        loadDishDetail();
      }
    });

    // 加载菜品详情
    const loadDishDetail = async () => {
      // 检查参数是否存在
      if (!id) {
        uni.showToast({
          title: '参数错误，无法加载详情',
          icon: 'none'
        });
        return;
      }
      
      console.log('开始加载详情:', { id, type, shopId });
      
      // 生成缓存键
      const cacheKey = `${type}_${id}_${shopId || 'none'}`;
      
      try {
        // 尝试从本地存储获取缓存数据
        const cachedData = uni.getStorageSync(cacheKey);
        if (cachedData) {
          console.log('从缓存加载数据');
          dish.value = cachedData;
          // 处理描述为空的情况
          if (!dish.value.description) {
            dish.value.description = '无';
          }
          return;
        }
        
        // 缓存中没有，从 API 获取
        console.log('从 API 加载数据，type:', type);
        if (type === 'dish') {
          // 加载菜品详情
          console.log('调用 getDishById, id:', id, 'shopId:', shopId);
          const dishDetail = await getDishById(id, shopId);
          console.log('菜品详情响应:', dishDetail);
          if (dishDetail && dishDetail.data) {
            dish.value = dishDetail.data;
            // 处理描述为空的情况
            if (!dish.value.description) {
              dish.value.description = '无';
            }
            // 缓存数据
            uni.setStorageSync(cacheKey, dish.value);
          } else {
            uni.showToast({
              title: '获取菜品信息失败',
              icon: 'none'
            });
          }
        } else if (type === 'setmeal') {
          // 加载套餐详情
          if (!shopId) {
            console.error('缺少 shopId 参数');
            uni.showToast({
              title: '缺少商家 ID',
              icon: 'none'
            });
            return;
          }
          console.log('调用 getSetmealById, id:', id, 'shopId:', shopId);
          const setmealDetail = await getSetmealById(id, shopId);
          console.log('套餐详情响应:', setmealDetail);
          if (setmealDetail && setmealDetail.data) {
            dish.value = setmealDetail.data;
            // 处理描述为空的情况
            if (!dish.value.description) {
              dish.value.description = '无';
            }
            // 缓存数据
            uni.setStorageSync(cacheKey, dish.value);
          } else {
            console.error('获取套餐信息失败:', setmealDetail);
            uni.showToast({
              title: '获取套餐信息失败',
              icon: 'none'
            });
          }
        }
      } catch (error) {
        console.error('加载详情失败:', error);
        uni.showToast({
          title: '加载失败，请重试',
          icon: 'none'
        });
      }
    };

    // 增加数量
    const handleIncrease = () => {
      quantity.value++;
    };

    // 减少数量
    const handleDecrease = () => {
      if (quantity.value > 1) {
        quantity.value--;
      }
    };

    // 添加到购物车
    const handleAddToCart = async () => {
      const item = {
        id: dish.value.id,
        name: dish.value.name,
        price: dish.value.price,
        image: dish.value.image,
        quantity: quantity.value,
        type: type
      };
      await store.addToCart(item, shopId);
      // 更新购物车数量
      cartCount.value = store.getCartCountByShopId(shopId);
      uni.showToast({
        title: '添加成功',
        icon: 'success'
      });
    };

    // 立即购买：不经过购物车，仅本商品进入确认订单
    const handleBuyNow = () => {
      if (!store.user || !store.user.id) {
        uni.showToast({ title: '请先登录', icon: 'none' });
        uni.navigateTo({ url: '/pages/auth/login' });
        return;
      }
      if (!shopId) {
        uni.showToast({ title: '缺少商家信息', icon: 'none' });
        return;
      }
      const displayName = dish.value.name;
      const items = [
        {
          id: `buynow_${dish.value.id}_${Date.now()}`,
          name: displayName,
          price: dish.value.price,
          image: dish.value.image,
          quantity: quantity.value,
          dishId: type === 'dish' ? dish.value.id : null,
          setmealId: type === 'setmeal' ? dish.value.id : null
        }
      ];
      try {
        uni.setStorageSync('__waimai_confirm_buy_now', JSON.stringify({ items }));
      } catch (e) {
        console.error(e);
        uni.showToast({ title: '无法跳转，请重试', icon: 'none' });
        return;
      }
      const mid = merchantId ? `&merchantId=${encodeURIComponent(merchantId)}` : '';
      uni.navigateTo({
        url: `/pages/order/confirm?shopId=${encodeURIComponent(shopId)}&buyNow=1${mid}`
      });
    };

    // 查看购物车
    const handleCart = () => {
      console.log('查看购物车，shopId:', shopId);
      if (!shopId) {
        uni.showToast({
          title: '缺少商家 ID',
          icon: 'none'
        });
        return;
      }
      // 使用编码后的 URL
      const mid = merchantId ? '&merchantId=' + encodeURIComponent(merchantId) : '';
      const url = '/pages/cart/cart?shopId=' + encodeURIComponent(shopId) + mid;
      console.log('跳转 URL:', url);
      uni.navigateTo({
        url: url,
        fail: (err) => {
          console.error('navigateTo 失败:', err);
        }
      });
    };

    // 跳转到菜品详情
    const navigateToDishDetail = (dishId) => {
      const mid = merchantId ? `&merchantId=${encodeURIComponent(merchantId)}` : '';
      uni.navigateTo({
        url: `/pages/dish/detail?id=${dishId}&type=dish&shopId=${encodeURIComponent(shopId)}${mid}`
      });
    };

    // 页面显示时刷新购物车数量
    onShow(() => {
      if (shopId && store.user && store.user.id) {
        store.loadCartFromStorage(shopId).then(() => {
          cartCount.value = store.getCartCountByShopId(shopId);
        });
      }
    });

    return {
      getImageUrl,
      dish,
      quantity,
      cartCount,
      type,
      shopId,
      handleIncrease,
      handleDecrease,
      handleAddToCart,
      handleBuyNow,
      handleCart,
      navigateToDishDetail
    };
  }
};
</script>

<style lang="scss" scoped>
.dish-detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 60px;
}

.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  font-size: 16px;
  color: #666;
}

.dish-image {
  height: 200px;
  
  &__img {
    width: 100%;
    height: 100%;
  }
}

.dish-info {
  background-color: #fff;
  padding: 16px;
  margin-bottom: 16px;
  
  &__name {
    display: block;
    font-size: 18px;
    font-weight: 600;
    color: #333;
    margin-bottom: 8px;
  }
  
  &__price {
    display: block;
    font-size: 16px;
    font-weight: 600;
    color: #ff6b6b;
    margin-bottom: 12px;
  }
  
  &__description {
    display: block;
    font-size: 14px;
    color: #666;
    line-height: 1.5;
  }
}

.dish-flavors {
  margin-bottom: 16px;
  
  &__title {
    font-size: 14px;
    color: #333;
    margin-bottom: 12px;
    display: block;
  }
  
  &__chips {
    display: flex;
    flex-direction: row;
    flex-wrap: wrap;
    align-items: center;
    gap: 10px;
  }
  
  &__chip {
    padding: 6px 12px;
    background-color: #f0f0f0;
    border-radius: 16px;
    font-size: 12px;
    color: #333;
  }
}

.setmeal-dishes {
  
  &__title {
    font-size: 14px;
    color: #333;
    margin-bottom: 12px;
  }
  
  &__list {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  
  &__item {
    display: flex;
    align-items: center;
    padding: 8px 0;
    border-top: 1px solid #f0f0f0;
  }
  
  &__item-image {
    width: 40px;
    height: 40px;
    border-radius: 4px;
    margin-right: 12px;
  }
  
  &__item-name {
    flex: 1;
    font-size: 14px;
    color: #333;
  }
  
  &__item-price {
    font-size: 14px;
    color: #666;
  }
}

.dish-action {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 50px;
  background-color: #fff;
  display: flex;
  align-items: center;
  padding: 0 16px;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  
  &__cart {
    position: relative;
    margin-right: 16px;
  }
  
  &__cart-badge {
    position: absolute;
    top: -8px;
    right: -8px;
    min-width: 16px;
    height: 16px;
    background-color: #ff6b6b;
    color: #fff;
    font-size: 10px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 4px;
  }
  
  &__quantity {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-right: 16px;
    
    &-text {
      font-size: 14px;
      color: #333;
    }
  }
  
  &__add {
    flex: 1;
    height: 36px;
    background-color: #ffd93d;
    border-radius: 18px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 12px;
    
    &-text {
      font-size: 14px;
      color: #333;
      font-weight: 600;
    }
  }
  
  &__buy {
    width: 100px;
    height: 36px;
    background-color: #ff6b6b;
    border-radius: 18px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    &-text {
      font-size: 14px;
      color: #fff;
      font-weight: 600;
    }
  }
}
</style>

<style lang="scss">
/* 全局样式 */
page {
  background-color: #f5f5f5;
}
</style>