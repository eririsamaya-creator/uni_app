<template>
  <view class="category-page">
    <view class="top-bar">
      <button class="add-btn" @click="goAdd">添加分类</button>
    </view>

    <view v-if="loading" class="state-wrap">
      <text class="state-text">分类加载中...</text>
    </view>

    <view v-else-if="categories.length === 0" class="state-wrap">
      <uni-icons type="list" size="54" color="#c9c9c9"></uni-icons>
      <text class="state-text">当前店铺暂无分类</text>
    </view>

    <view v-else class="list-wrap">
      <view v-for="item in categories" :key="item.id" class="category-card" @click="goDishPage(item)">
        <view class="left">
          <text class="name">{{ item.name }}</text>
          <text class="meta">点击查看该分类下菜品 · {{ reviewStatusLabel(item.reviewStatus) }}</text>
        </view>
        <view class="actions">
          <text class="action edit" @click.stop="goEdit(item.id)">编辑</text>
          <text class="action delete" @click.stop="handleDelete(item)">删除</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { deleteCategory, getAllCategories } from '../../../api';
import { useStore } from '../../../store';
import { reviewStatusLabel } from '../../../utils/reviewStatus';

const store = useStore();
const loading = ref(false);
const categories = ref([]);

const loadData = async () => {
  const sellerId = store.user?.id;
  if (!sellerId) {
    categories.value = [];
    return;
  }
  loading.value = true;
  try {
    const res = await getAllCategories(sellerId);
    categories.value = Array.isArray(res?.data) ? res.data : [];
  } catch (error) {
    categories.value = [];
    uni.showToast({ title: '加载分类失败', icon: 'none' });
  } finally {
    loading.value = false;
  }
};

onShow(() => {
  loadData();
});

const goAdd = () => {
  uni.navigateTo({ url: '/pages/admin/category/edit' });
};

const goEdit = (id) => {
  uni.navigateTo({ url: `/pages/admin/category/edit?id=${id}` });
};

const goDishPage = (item) => {
  if (item.reviewStatus == null || item.reviewStatus !== 1) {
    uni.showToast({ title: '分类通过审核后才能管理菜品', icon: 'none' });
    return;
  }
  uni.navigateTo({
    url: `/pages/admin/category/dishes?categoryId=${item.id}&categoryName=${encodeURIComponent(item.name || '')}`
  });
};

const handleDelete = (item) => {
  const sellerId = store.user?.id;
  uni.showModal({
    title: '提示',
    content: `确认删除分类「${item.name}」吗？`,
    success: async ({ confirm }) => {
      if (!confirm) return;
      try {
        await deleteCategory(item.id, sellerId);
        uni.showToast({ title: '删除成功', icon: 'success' });
        loadData();
      } catch (error) {
        uni.showToast({ title: '删除失败', icon: 'none' });
      }
    }
  });
};
</script>

<style scoped>
.category-page { min-height: 100vh; background: #f5f5f5; padding: 24rpx; }
.top-bar { display: flex; justify-content: flex-end; margin-bottom: 14rpx; }
.add-btn {
  margin: 0;
  height: 64rpx;
  line-height: 64rpx;
  padding: 0 28rpx;
  border-radius: 999rpx;
  font-size: 24rpx;
  color: #fff;
  background: #ff6b6b;
}
.state-wrap {
  height: 60vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.state-text { margin-top: 12rpx; color: #999; font-size: 26rpx; }
.category-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 14rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.left { flex: 1; }
.name { font-size: 30rpx; color: #333; font-weight: 600; }
.meta { display: block; margin-top: 8rpx; color: #888; font-size: 24rpx; }
.actions { display: flex; align-items: center; }
.action { font-size: 24rpx; padding: 6rpx 10rpx; }
.action.edit { color: #409eff; }
.action.delete { color: #ff4d4f; }
</style>