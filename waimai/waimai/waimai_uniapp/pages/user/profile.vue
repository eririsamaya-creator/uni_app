<template>
  <view class="profile-page">
    <view class="user-card">
      <image
        v-if="avatarUrl && !avatarLoadFailed"
        :src="avatarUrl"
        class="avatar"
        @error="handleAvatarError"
      ></image>
      <view v-else class="avatar-fallback">
        <text class="avatar-text">{{ avatarText }}</text>
      </view>
      <view class="user-info">
        <text class="user-name">{{ displayName }}</text>
        <text class="user-sub">欢迎回来</text>
      </view>
    </view>

    <view class="section-card">
      <view class="section-title-row">
        <text class="section-title">我的订单</text>
      </view>
      <view class="order-nav">
        <view class="order-item" @click="goOrder('pending')">
          <uni-icons type="help" size="22" color="#ff9800"></uni-icons>
          <text class="order-label">待完成</text>
        </view>
        <view class="order-item" @click="goOrder('shipping')">
          <uni-icons type="paperplane" size="22" color="#409eff"></uni-icons>
          <text class="order-label">待送达</text>
        </view>
        <view class="order-item" @click="goOrder('confirm')">
          <uni-icons type="checkbox" size="22" color="#9c27b0"></uni-icons>
          <text class="order-label">待确认</text>
        </view>
        <view class="order-item" @click="goOrder('completed')">
          <uni-icons type="checkbox-filled" size="22" color="#67c23a"></uni-icons>
          <text class="order-label">已确认</text>
        </view>
      </view>
    </view>

    <view class="section-card">
      <view class="menu-item" @click="goAddress">
        <view class="menu-left">
          <uni-icons type="location" size="20" color="#333"></uni-icons>
          <text class="menu-text">地址管理</text>
        </view>
        <uni-icons type="right" size="16" color="#999"></uni-icons>
      </view>

      <view class="divider"></view>

      <view class="menu-item" @click="goSettings">
        <view class="menu-left">
          <uni-icons type="gear" size="20" color="#333"></uni-icons>
          <text class="menu-text">设置</text>
        </view>
        <uni-icons type="right" size="16" color="#999"></uni-icons>
      </view>
    </view>

    <button class="logout-btn" @click="handleLogout">退出登录</button>
  </view>
</template>

<script setup>
import { computed, ref, watch } from 'vue';
import { onPullDownRefresh } from '@dcloudio/uni-app';
import { useStore } from '../../store';
import { getUserInfo } from '../../api';
import { resolveAssetUrl } from '../../utils/config';

const store = useStore();

const displayName = computed(() => {
  const user = store.user || {};
  return user.nickname || user.name || user.phone || '未登录用户';
});

const avatarUrl = computed(() => {
  const user = store.user || {};
  const avatar = user.avatar || '';
  if (!avatar) {
    return '';
  }
  return resolveAssetUrl(avatar);
});

const avatarLoadFailed = ref(false);

watch(avatarUrl, () => {
  avatarLoadFailed.value = false;
});

const avatarText = computed(() => {
  const name = displayName.value || '';
  return name.slice(0, 1).toUpperCase();
});

const handleAvatarError = () => {
  avatarLoadFailed.value = true;
};

const goOrder = (status) => {
  uni.navigateTo({
    url: `/pages/order/list?status=${status}`
  });
};

const goAddress = () => {
  uni.navigateTo({
    url: '/pages/address/list'
  });
};

const goSettings = () => {
  uni.navigateTo({
    url: '/pages/user/settings'
  });
};

const handleLogout = () => {
  store.logout();
  uni.showToast({
    title: '已退出登录',
    icon: 'success'
  });
  setTimeout(() => {
    uni.reLaunch({
      url: '/pages/auth/login'
    });
  }, 300);
};

// 下拉刷新：从服务端同步最新用户信息（头像、昵称等）
onPullDownRefresh(async () => {
  if (!store.user?.id) {
    uni.stopPullDownRefresh();
    return;
  }
  try {
    const res = await getUserInfo(store.user.id);
    if (res.code === 200 && res.data) {
      const u = res.data;
      store.setUser({
        id: u.id !== undefined && u.id !== null ? u.id : store.user.id,
        username: u.username || store.user.username || '',
        nickname: u.nickname || u.username || store.user.nickname || '用户',
        phone: u.phone || store.user.phone || '',
        avatar: u.avatar || store.user.avatar || '',
        role: u.role || store.user.role || 'BUYER'
      });
    }
  } catch (e) {
    console.error('刷新用户信息失败:', e);
    uni.showToast({ title: '刷新失败', icon: 'none' });
  } finally {
    uni.stopPullDownRefresh();
  }
});
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 24rpx;
}

.user-card {
  background: linear-gradient(135deg, #ff8a65 0%, #ff6b6b 100%);
  border-radius: 20rpx;
  padding: 30rpx;
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
}

.avatar,
.avatar-fallback {
  width: 120rpx;
  height: 120rpx;
  border-radius: 60rpx;
  background: rgba(255, 255, 255, 0.3);
}

.avatar-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-text {
  font-size: 42rpx;
  color: #fff;
  font-weight: 700;
}

.user-info {
  margin-left: 24rpx;
}

.user-name {
  display: block;
  font-size: 36rpx;
  color: #fff;
  font-weight: 600;
}

.user-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.9);
}

.section-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
}

.section-title-row {
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 30rpx;
  color: #333;
  font-weight: 600;
}

.order-nav {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  row-gap: 16rpx;
}

.order-item {
  width: 25%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12rpx 0;
  box-sizing: border-box;
}

.order-label {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #333;
  text-align: center;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10rpx 0;
}

.menu-left {
  display: flex;
  align-items: center;
}

.menu-text {
  margin-left: 14rpx;
  font-size: 28rpx;
  color: #333;
}

.divider {
  height: 1rpx;
  background: #f0f0f0;
  margin: 18rpx 0;
}

.logout-btn {
  margin-top: 40rpx;
  background: #fff;
  color: #ff4d4f;
  border: 1rpx solid #ffd6d6;
  border-radius: 16rpx;
  font-size: 30rpx;
  height: 88rpx;
  line-height: 88rpx;
}
</style>