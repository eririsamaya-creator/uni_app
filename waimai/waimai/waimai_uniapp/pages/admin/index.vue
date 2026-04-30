<template>
  <view class="admin-page">
    <view class="header">
      <view class="header-row">
        <view class="header-texts">
          <text class="title">{{ headerTitle }}</text>
          <text class="subtitle">{{ headerSubtitle }}</text>
        </view>
        <button class="logout-btn" size="mini" @click="handleLogout">退出登录</button>
      </view>
    </view>

    <view class="grid">
      <view
        v-for="item in menuList"
        :key="item.path"
        class="grid-item"
        @click="goPage(item.path)"
      >
        <uni-icons :type="item.icon" size="28" color="#ff6b6b"></uni-icons>
        <text class="item-text">{{ item.label }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue';
import { useStore } from '../../store';

const store = useStore();

const sellerMenu = [
  { label: '员工管理', path: '/pages/admin/employee/list', icon: 'staff' },
  { label: '分类管理', path: '/pages/admin/category/list', icon: 'list' },
  { label: '菜品管理', path: '/pages/admin/dish/list', icon: 'shop' },
  { label: '套餐管理', path: '/pages/admin/setmeal/list', icon: 'gift' },
  { label: '订单管理', path: '/pages/admin/order/list', icon: 'wallet' },
  { label: '店铺管理', path: '/pages/admin/shop/settings', icon: 'settings' },
  { label: '商品排序管理', path: '/pages/admin/sort/index', icon: 'bars' },
  { label: '审核详情', path: '/pages/seller/audit', icon: 'chat' }
];

/** 管理员与商家共用本页：管理员仅展示审核与平台订单入口，无需单独「系统管理」应用 */
const adminMenu = [
  { label: '商家与骑手审核', path: '/pages/sysadmin/user-audit', icon: 'contact' },
  { label: '店铺管理', path: '/pages/sysadmin/shop-manage', icon: 'settings' },
  { label: '用户管理', path: '/pages/sysadmin/users', icon: 'person' },
  { label: '店铺审核', path: '/pages/sysadmin/shops', icon: 'home' },
  { label: '商品审核', path: '/pages/sysadmin/goods-audit', icon: 'shop' },
  { label: '分类与排序审核', path: '/pages/sysadmin/catalog-audit', icon: 'list' },
  { label: '平台订单', path: '/pages/sysadmin/orders', icon: 'wallet' },
  { label: '订单反馈', path: '/pages/sysadmin/feedbacks', icon: 'chat' }
];

const menuList = computed(() => {
  return store.user?.role === 'ADMIN' ? adminMenu : sellerMenu;
});

const headerTitle = computed(() => (store.user?.role === 'ADMIN' ? '管理后台' : '商家后台'));

const headerSubtitle = computed(() =>
  store.user?.role === 'ADMIN' ? '审核与平台订单' : '请选择要管理的模块'
);

const goPage = (path) => {
  uni.navigateTo({ url: path });
};

const handleLogout = () => {
  uni.showModal({
    title: '退出登录',
    content: '确定要退出当前账号吗？',
    success: (res) => {
      if (!res.confirm) return;
      store.logout();
      uni.reLaunch({ url: '/pages/auth/login' });
    }
  });
};
</script>

<style scoped>
.admin-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 28rpx;
}

.header {
  background: linear-gradient(135deg, #ff9a76 0%, #ff6b6b 100%);
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 22rpx;
}

.header-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.header-texts {
  flex: 1;
  min-width: 0;
}

.logout-btn {
  flex-shrink: 0;
  margin: 0;
  padding: 0 22rpx;
  height: 56rpx;
  line-height: 56rpx;
  font-size: 24rpx;
  color: #ff6b6b;
  background: #fff;
  border: none;
  border-radius: 28rpx;
}

.title {
  display: block;
  color: #fff;
  font-size: 38rpx;
  font-weight: 700;
}

.subtitle {
  display: block;
  margin-top: 10rpx;
  color: rgba(255, 255, 255, 0.9);
  font-size: 24rpx;
}

.grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18rpx;
}

.grid-item {
  background: #fff;
  border-radius: 16rpx;
  min-height: 150rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.item-text {
  margin-top: 14rpx;
  font-size: 26rpx;
  color: #333;
}
</style>
