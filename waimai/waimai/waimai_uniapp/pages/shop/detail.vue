<template>
  <view class="shop-detail-page">
    <!-- 自定义顶栏：安全区 + 返回 / 首页 -->
    <view class="custom-nav" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="custom-nav__inner">
        <view class="custom-nav__left">
          <view class="nav-icon-btn" @click="handleNavBack">
            <uni-icons type="back" size="22" color="#333"></uni-icons>
          </view>
          <view class="nav-icon-btn" @click="goHome">
            <uni-icons type="home" size="22" color="#333"></uni-icons>
          </view>
        </view>
        <text class="custom-nav__title">{{ shopInfo?.name || '店铺详情' }}</text>
        <view class="custom-nav__right"></view>
      </view>
    </view>

    <!-- 店铺头图与简介：固定在导航下方，不参与商品列表滚动 -->
    <view class="shop-banner" :style="{ top: navTotalHeight + 'px' }">
      <view class="shop-banner__media">
        <image
          :src="getImageUrl(shopInfo?.image)"
          mode="aspectFill"
          class="shop-banner__img"
          :show-menu-by-long-press="false"
        />
      </view>
      <view class="shop-banner__info">
        <text class="shop-banner__name">{{ shopInfo?.name || '店铺' }}</text>
        <text class="shop-banner__desc">{{ shopInfo?.description || '欢迎光临' }}</text>
      </view>
    </view>

    <!-- 仅商品区域滚动 -->
    <scroll-view
      scroll-y
      class="product-scroll"
      :style="{ top: contentTop + 'px' }"
      :enable-back-to-top="true"
    >
      <view v-if="loading" class="loading-container">
        <text>加载中...</text>
      </view>

      <template v-else>
        <!-- 仅展示「当前有买家可见在售商品」的分类，避免空分类或仅审核中商品时出现白框 -->
        <view
          v-for="category in categoriesWithProducts"
          :key="category.id"
          class="category-section"
        >
          <view class="category-title">
            <text class="category-title-text">{{ category.name }}</text>
          </view>
          <view class="product-grid">
            <view
              v-for="product in groupedProducts[category.id]"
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

        <view v-if="categorizedProducts.length === 0" class="empty-state">
          <uni-icons type="shop" size="60" color="#ccc"></uni-icons>
          <text class="empty-text">该店铺暂无在售商品</text>
        </view>
      </template>

      <view class="scroll-bottom-spacer"></view>
    </scroll-view>

    <!-- 底部购物车栏 -->
    <view class="cart-bar" v-if="cartCount > 0">
      <view class="cart-icon-container" @click="goToCart">
        <uni-icons type="shop-filled" size="28" color="#fff"></uni-icons>
        <view class="cart-badge">{{ cartCount }}</view>
      </view>
      <view class="cart-info">
        <text class="cart-total">合计: ¥{{ totalPrice.toFixed(2) }}</text>
      </view>
      <view class="cart-checkout" @click="goToCheckout">
        <text class="cart-checkout-text">去结算</text>
      </view>
    </view>

    <view v-else class="cart-float" @click="goToCart">
      <uni-icons type="shop" size="28" color="#999"></uni-icons>
    </view>
  </view>
</template>

<script>
import { ref, computed } from 'vue';
import { onLoad, onShow } from '@dcloudio/uni-app';
import { getShopDetail, getSortCategories, getOnSaleDishes, getOnSaleSetmeals } from '../../api';
import { useStore } from '../../store';
import { resolveAssetUrl } from '../../utils/config';

const NAV_INNER_PX = 44;
const BANNER_HEIGHT_PX = 120;

export default {
  setup() {
    const store = useStore();

    let merchantId = null;
    let sellerId = null;

    const statusBarHeight = ref(20);
    const navTotalHeight = ref(64);
    const contentTop = ref(184);

    const shopInfo = ref({
      id: '',
      name: '',
      description: '',
      image: ''
    });

    const categories = ref([]);
    const allProducts = ref([]);
    const loading = ref(false);

    const updateLayoutHeights = () => {
      try {
        const sys = uni.getSystemInfoSync();
        const sb = sys.statusBarHeight || 20;
        statusBarHeight.value = sb;
        navTotalHeight.value = sb + NAV_INNER_PX;
        contentTop.value = navTotalHeight.value + BANNER_HEIGHT_PX;
      } catch (e) {
        navTotalHeight.value = statusBarHeight.value + NAV_INNER_PX;
        contentTop.value = navTotalHeight.value + BANNER_HEIGHT_PX;
      }
    };

    const getImageUrl = (imagePath) => {
      if (!imagePath) return '/static/uploads/默认.png';
      return resolveAssetUrl(imagePath);
    };

    const cartCount = computed(() => {
      if (!sellerId) return 0;
      return store.getCartCountByShopId(sellerId);
    });

    const totalPrice = computed(() => {
      if (!sellerId) return 0;
      const items = store.getCartItemsByShopId(sellerId);
      return items.reduce((total, item) => total + item.price * item.quantity, 0);
    });

    // 未分类商品：sortCategory 为 null 或对应的 SortCategory 在当前分类列表中不存在
    const uncategorizedProducts = computed(() => {
      return allProducts.value.filter(
        (product) =>
          !product.sortCategory ||
          !categories.value.some((cat) => cat.id === product.sortCategory)
      );
    });

    // 已分类商品（过滤掉未分类的，只显示有 SortCategory 分类的商品）
    const categorizedProducts = computed(() => {
      return allProducts.value.filter(
        (product) =>
          product.sortCategory &&
          categories.value.some((cat) => cat.id === product.sortCategory)
      );
    });

    // 按 sortCategory 分组后的已分类商品
    const groupedProducts = computed(() => {
      const groups = {};
      categorizedProducts.value.forEach((product) => {
        if (!groups[product.sortCategory]) {
          groups[product.sortCategory] = [];
        }
        groups[product.sortCategory].push(product);
      });
      return groups;
    });

    /** 有至少一件买家可见在售商品的排序分类（与模板 v-for 一致） */
    const categoriesWithProducts = computed(() => {
      const g = groupedProducts.value;
      return categories.value.filter(
        (c) => c != null && Array.isArray(g[c.id]) && g[c.id].length > 0
      );
    });

    const getProductsByCategory = (categoryId) => {
      return allProducts.value.filter((product) => product.sortCategory === categoryId);
    };

    const loadShopInfo = async (id) => {
      try {
        const response = await getShopDetail(id);
        if (response.code === 200 && response.data) {
          shopInfo.value = {
            id: response.data.id,
            name: response.data.name,
            description: response.data.description,
            image: response.data.image
          };
          sellerId = response.data.sellerId;
          await Promise.all([loadCategories(), loadProducts()]);
        }
      } catch (error) {
        console.error('加载店铺信息失败:', error);
        uni.showToast({
          title: '加载店铺信息失败',
          icon: 'none'
        });
      }
    };

    const loadCategories = async () => {
      if (!sellerId) return;
      try {
        const response = await getSortCategories(sellerId);
        if (response.code === 200 && response.data) {
          categories.value = response.data.sort((a, b) => (a.sort || 0) - (b.sort || 0));
        }
      } catch (error) {
        console.error('加载分类失败:', error);
      }
    };

    const loadProducts = async () => {
      if (!sellerId) return;
      loading.value = true;
      try {
        const [dishResponse, setmealResponse] = await Promise.all([
          getOnSaleDishes(sellerId),
          getOnSaleSetmeals(sellerId)
        ]);

        const products = [];

        if (dishResponse.code === 200 && dishResponse.data) {
          dishResponse.data.forEach((dish) => {
            products.push({
              id: dish.id,
              name: dish.name,
              price: dish.price,
              image: dish.image,
              type: 'dish',
              sort: dish.sort || 0,
              sortCategory: dish.sortCategory
            });
          });
        }

        if (setmealResponse.code === 200 && setmealResponse.data) {
          setmealResponse.data.forEach((setmeal) => {
            products.push({
              id: setmeal.id,
              name: setmeal.name,
              price: setmeal.price,
              image: setmeal.image,
              type: 'setmeal',
              sort: setmeal.sort || 0,
              sortCategory: setmeal.sortCategory
            });
          });
        }

        const catOrder = new Map();
        categories.value.forEach((c, i) => catOrder.set(c.id, i));

        allProducts.value = products.sort((a, b) => {
          const inA = a.sortCategory && catOrder.has(a.sortCategory);
          const inB = b.sortCategory && catOrder.has(b.sortCategory);
          if (!inA && inB) return -1;
          if (inA && !inB) return 1;
          if (!inA && !inB) return a.sort - b.sort;
          const oa = catOrder.get(a.sortCategory);
          const ob = catOrder.get(b.sortCategory);
          if (oa !== ob) return oa - ob;
          return a.sort - b.sort;
        });
      } catch (error) {
        console.error('加载商品失败:', error);
        uni.showToast({
          title: '加载商品失败',
          icon: 'none'
        });
      } finally {
        loading.value = false;
      }
    };

    const goToProductDetail = (product) => {
      const mid = merchantId != null ? `&merchantId=${merchantId}` : '';
      uni.navigateTo({
        url: `/pages/dish/detail?id=${product.id}&type=${product.type}&shopId=${sellerId}${mid}`
      });
    };

    const goToCart = () => {
      if (!sellerId || !merchantId) return;
      uni.navigateTo({
        url: `/pages/cart/cart?shopId=${encodeURIComponent(sellerId)}&merchantId=${encodeURIComponent(merchantId)}`
      });
    };

    const goToCheckout = () => {
      if (!store.user || !store.user.id) {
        uni.showToast({
          title: '请先登录',
          icon: 'none'
        });
        uni.navigateTo({
          url: '/pages/auth/login'
        });
        return;
      }
      goToCart();
    };

    const handleNavBack = () => {
      const pages = getCurrentPages();
      if (pages.length > 1) {
        uni.navigateBack();
      } else {
        goHome();
      }
    };

    const goHome = () => {
      uni.switchTab({
        url: '/pages/index/index'
      });
    };

    onLoad((options) => {
      updateLayoutHeights();
      merchantId = options?.merchantId || options?.id || options?.shopId;

      if (!merchantId) {
        uni.showToast({
          title: '缺少店铺信息',
          icon: 'none'
        });
        setTimeout(() => {
          uni.navigateBack();
        }, 1500);
        return;
      }

      loadShopInfo(merchantId);
    });

    onShow(() => {
      if (sellerId && store.user && store.user.id) {
        store.loadCartFromStorage(sellerId);
      }
    });

    return {
      statusBarHeight,
      navTotalHeight,
      contentTop,
      getImageUrl,
      shopInfo,
      categories,
      allProducts,
      loading,
      cartCount,
      totalPrice,
      uncategorizedProducts,
      categorizedProducts,
      groupedProducts,
      categoriesWithProducts,
      getProductsByCategory,
      goToProductDetail,
      goToCart,
      goToCheckout,
      handleNavBack,
      goHome
    };
  }
};
</script>

<style lang="scss" scoped>
.shop-detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 120rpx;
}

.custom-nav {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  z-index: 1000;
  background-color: #fff;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
}

.custom-nav__inner {
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12rpx;
}

.custom-nav__left {
  display: flex;
  align-items: center;
  gap: 8rpx;
  min-width: 160rpx;
}

.nav-icon-btn {
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background-color: rgba(0, 0, 0, 0.04);
}

.custom-nav__title {
  flex: 1;
  text-align: center;
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  padding: 0 16rpx;
}

.custom-nav__right {
  min-width: 160rpx;
}

.shop-banner {
  position: fixed;
  left: 0;
  right: 0;
  z-index: 900;
  height: 120px;
  background-color: #fff;
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx;
  box-sizing: border-box;
  border-bottom: 1rpx solid #f0f0f0;
  overflow: hidden;
}

.shop-banner__media {
  width: 88px;
  height: 88px;
  flex-shrink: 0;
  border-radius: 12rpx;
  overflow: hidden;
  background-color: #eee;
}

.shop-banner__img {
  width: 100%;
  height: 100%;
  display: block;
  pointer-events: none;
}

.shop-banner__info {
  flex: 1;
  margin-left: 20rpx;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.shop-banner__name {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 8rpx;
}

.shop-banner__desc {
  font-size: 24rpx;
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-scroll {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  box-sizing: border-box;
  background-color: #f5f5f5;
}

.loading-container {
  display: flex;
  justify-content: center;
  padding: 80rpx;
  color: #666;
  font-size: 28rpx;
}

.category-section {
  background-color: #fff;
  margin-bottom: 16rpx;
  padding: 20rpx;
}

.category-title {
  padding-bottom: 16rpx;
  border-bottom: 1rpx solid #f0f0f0;
  margin-bottom: 16rpx;
}

.category-title-text {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
}

.product-item {
  background-color: #fafafa;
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

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 100rpx 0;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
  margin-top: 20rpx;
}

.scroll-bottom-spacer {
  height: 200rpx;
}

.cart-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background-color: #333;
  display: flex;
  align-items: center;
  padding: 0 24rpx;
  z-index: 500;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.1);
}

.cart-icon-container {
  position: relative;
  width: 80rpx;
  height: 80rpx;
  background-color: #ff6b6b;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: -40rpx;
}

.cart-badge {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  min-width: 36rpx;
  height: 36rpx;
  background-color: #ff6b6b;
  color: #fff;
  font-size: 22rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 8rpx;
}

.cart-info {
  flex: 1;
  margin-left: 20rpx;
}

.cart-total {
  font-size: 32rpx;
  font-weight: 600;
  color: #fff;
}

.cart-checkout {
  background-color: #ff6b6b;
  padding: 20rpx 40rpx;
  border-radius: 40rpx;
}

.cart-checkout-text {
  font-size: 28rpx;
  font-weight: 600;
  color: #fff;
}

.cart-float {
  position: fixed;
  bottom: 40rpx;
  right: 40rpx;
  width: 100rpx;
  height: 100rpx;
  background-color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.15);
  z-index: 500;
}
</style>

<style lang="scss">
page {
  background-color: #f5f5f5;
  height: 100%;
  overflow: hidden;
}
</style>
