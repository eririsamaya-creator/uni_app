<template>
  <view class="address-page">
    <view class="top-bar">
      <button class="add-btn" @click="goAddAddress">
        <uni-icons type="plus" size="16" color="#fff"></uni-icons>
        <text>新增地址</text>
      </button>
    </view>

    <view v-if="loading" class="state-wrap">
      <text class="state-text">加载中...</text>
    </view>

    <view v-else-if="addressList.length === 0" class="state-wrap">
      <uni-icons type="location" size="64" color="#c9c9c9"></uni-icons>
      <text class="state-text">您还没有添加收货地址</text>
      <button class="add-first-btn" @click="goAddAddress">添加收货地址</button>
    </view>

    <view v-else class="list-wrap">
      <view
        v-for="address in addressList"
        :key="address.id"
        class="address-card"
        :class="{ 'is-default': address.isDefault === 1 }"
      >
        <view v-if="address.isDefault === 1" class="default-tag">默认</view>
        <view class="address-main">
          <view class="name-phone">
            <text class="name">{{ address.name }}</text>
            <text class="phone">{{ address.phone }}</text>
          </view>
          <text class="detail">黄冈师范学院 {{ address.detail }}</text>
        </view>
        <view class="address-actions">
          <view class="default-switch">
            <text class="switch-label">默认</text>
            <switch
              :checked="address.isDefault === 1"
              color="#ff6b6b"
              @change="handleSetDefault(address)"
            />
          </view>
          <view class="action-btns">
            <text class="action edit" @click.stop="goEditAddress(address.id)">
              <uni-icons type="compose" size="14" color="#ff9800"></uni-icons>
              编辑
            </text>
            <text class="action delete" @click.stop="handleDelete(address)">
              <uni-icons type="trash" size="14" color="#f56c6c"></uni-icons>
              删除
            </text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { getAddressList, deleteAddress, setDefaultAddress } from '../../api';
import { useStore } from '../../store';

const store = useStore();
const loading = ref(false);
const addressList = ref([]);

onShow(() => {
  loadAddresses();
});

const loadAddresses = async () => {
  const userId = store.user?.id;
  if (!userId) {
    addressList.value = [];
    uni.showToast({ title: '请先登录', icon: 'none' });
    return;
  }
  loading.value = true;
  try {
    const res = await getAddressList(userId);
    if (res.code === 200) {
      addressList.value = res.data || [];
    } else {
      addressList.value = [];
    }
  } catch (error) {
    console.error('加载地址失败:', error);
    addressList.value = [];
  } finally {
    loading.value = false;
  }
};

const goAddAddress = () => {
  uni.navigateTo({ url: '/pages/address/edit' });
};

const goEditAddress = (id) => {
  uni.navigateTo({ url: '/pages/address/edit?id=' + id });
};

const handleSetDefault = async (address) => {
  if (address.isDefault === 1) return;
  try {
    const res = await setDefaultAddress(address.id, store.user.id);
    if (res.code === 200) {
      await loadAddresses();
    }
  } catch (error) {
    uni.showToast({ title: '设置默认失败', icon: 'none' });
    await loadAddresses();
  }
};

const handleDelete = (address) => {
  uni.showModal({
    title: '确认删除',
    content: '确定要删除该地址吗？',
    confirmColor: '#f56c6c',
    success: async (res) => {
      if (!res.confirm) return;
      try {
        const result = await deleteAddress(address.id, store.user.id);
        if (result.code === 200) {
          uni.showToast({ title: '删除成功', icon: 'success' });
          await loadAddresses();
        }
      } catch (error) {
        uni.showToast({ title: '删除失败', icon: 'none' });
      }
    }
  });
};
</script>

<style lang="scss" scoped>
.address-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 40rpx;
}

.top-bar {
  background-color: #fff;
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #f0f0f0;

  .add-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8rpx;
    width: 100%;
    height: 80rpx;
    background-color: #ff6b6b;
    color: #fff;
    font-size: 30rpx;
    border-radius: 40rpx;
    border: none;
    &::after { border: none; }
  }
}

.state-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 160rpx;

  .state-text {
    margin-top: 24rpx;
    font-size: 28rpx;
    color: #999;
  }

  .add-first-btn {
    margin-top: 40rpx;
    padding: 0 48rpx;
    height: 72rpx;
    line-height: 72rpx;
    background-color: #ff6b6b;
    color: #fff;
    font-size: 28rpx;
    border-radius: 36rpx;
    border: none;
    &::after { border: none; }
  }
}

.list-wrap {
  padding: 24rpx 32rpx;
}

.address-card {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
  position: relative;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);

  &.is-default {
    border: 2rpx solid #ff6b6b;
  }

  .default-tag {
    position: absolute;
    top: 0;
    right: 24rpx;
    background-color: #ff6b6b;
    color: #fff;
    font-size: 22rpx;
    padding: 4rpx 16rpx;
    border-radius: 0 0 16rpx 16rpx;
  }

  .address-main {
    padding-right: 100rpx;

    .name-phone {
      display: flex;
      align-items: center;
      gap: 16rpx;
      margin-bottom: 12rpx;

      .name {
        font-size: 32rpx;
        font-weight: 600;
        color: #333;
      }

      .phone {
        font-size: 28rpx;
        color: #666;
      }
    }

    .detail {
      font-size: 26rpx;
      color: #888;
      line-height: 1.5;
    }
  }

  .address-actions {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 24rpx;
    padding-top: 20rpx;
    border-top: 1rpx solid #f0f0f0;

    .default-switch {
      display: flex;
      align-items: center;
      gap: 8rpx;

      .switch-label {
        font-size: 26rpx;
        color: #666;
      }
    }

    .action-btns {
      display: flex;
      gap: 32rpx;
    }

    .action {
      display: flex;
      align-items: center;
      gap: 6rpx;
      font-size: 26rpx;
      padding: 8rpx 0;

      &.edit { color: #ff9800; }
      &.delete { color: #f56c6c; }
    }
  }
}
</style>
