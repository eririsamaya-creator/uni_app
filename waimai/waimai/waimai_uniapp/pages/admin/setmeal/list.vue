<template>
  <view class="setmeal-page">
    <view class="top-bar">
      <button class="mode-btn" @click="toggleBatch">{{ batchMode ? '退出批量' : '批量操作' }}</button>
      <input
        v-model="keyword"
        class="search-input"
        type="text"
        placeholder="搜索套餐名称"
        placeholder-style="color:#999"
      />
      <button class="add-btn" @click="goAdd">添加套餐</button>
    </view>

    <view v-if="batchMode" class="batch-bar">
      <button class="batch-del" :disabled="!selectedIds.length" @click="batchDelete">批量删除</button>
      <text class="batch-tip" v-if="selectedIds.length">已选 {{ selectedIds.length }}</text>
    </view>

    <view v-if="loading" class="state-wrap">
      <text class="state-text">套餐加载中...</text>
    </view>

    <view v-else-if="filteredList.length === 0" class="state-wrap">
      <uni-icons type="gift" size="54" color="#c9c9c9"></uni-icons>
      <text class="state-text">当前店铺暂无套餐</text>
    </view>

    <view v-else class="list-wrap">
      <view
        v-for="item in filteredList"
        :key="item.id"
        class="setmeal-card"
        :class="{ sel: batchMode && isSelected(item.id) }"
        @click="batchMode && toggleSelect(item.id)"
      >
        <view v-if="batchMode" class="check-cell" @click.stop="toggleSelect(item.id)">
          <view :class="['check-box', isSelected(item.id) ? 'on' : '']">
            <text v-if="isSelected(item.id)" class="check-mark">✓</text>
          </view>
        </view>
        <image :src="getImageUrl(item.image)" class="setmeal-image" mode="aspectFill"></image>
        <view class="main">
          <text class="name">{{ item.name }}</text>
          <text class="price">¥{{ formatPrice(item.price) }}</text>
          <text class="audit-tag">{{ reviewStatusLabel(item.reviewStatus) }}</text>
          <text class="status" :class="{ off: Number(item.status) !== 1 }">
            {{ Number(item.status) === 1 ? '在售' : '停售' }}
          </text>
        </view>
        <view v-if="!batchMode" class="actions">
          <text class="action edit" @click.stop="goEdit(item.id)">编辑</text>
          <text class="action delete" @click.stop="handleDelete(item)">删除</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { batchDeleteSetmeal, deleteSetmeal, getAllSetmeals } from '../../../api';
import { useStore } from '../../../store';
import { resolveAssetUrl } from '../../../utils/config';
import { reviewStatusLabel } from '../../../utils/reviewStatus';

const store = useStore();
const loading = ref(false);
const list = ref([]);
const keyword = ref('');
const batchMode = ref(false);
const selectedIds = ref([]);

const filteredList = computed(() => {
  const k = keyword.value.trim().toLowerCase();
  if (!k) return list.value;
  return list.value.filter(item => String(item.name || '').toLowerCase().includes(k));
});

const isSelected = (id) => selectedIds.value.includes(id);

const toggleSelect = (id) => {
  const arr = [...selectedIds.value];
  const i = arr.indexOf(id);
  if (i >= 0) arr.splice(i, 1);
  else arr.push(id);
  selectedIds.value = arr;
};

const toggleBatch = () => {
  batchMode.value = !batchMode.value;
  selectedIds.value = [];
};

const loadData = async () => {
  const sellerId = store.user?.id;
  if (!sellerId) {
    list.value = [];
    return;
  }
  loading.value = true;
  try {
    const res = await getAllSetmeals(sellerId);
    list.value = Array.isArray(res?.data) ? res.data : [];
  } catch (error) {
    list.value = [];
    uni.showToast({ title: '加载套餐失败', icon: 'none' });
  } finally {
    loading.value = false;
  }
};

onShow(() => {
  loadData();
});

const goAdd = () => {
  uni.navigateTo({ url: '/pages/admin/setmeal/edit' });
};

const goEdit = (id) => {
  uni.navigateTo({ url: `/pages/admin/setmeal/edit?id=${id}` });
};

const handleDelete = (item) => {
  const sellerId = store.user?.id;
  uni.showModal({
    title: '提示',
    content: `确认删除套餐「${item.name}」吗？`,
    success: async ({ confirm }) => {
      if (!confirm) return;
      try {
        await deleteSetmeal(item.id, sellerId);
        uni.showToast({ title: '删除成功', icon: 'success' });
        loadData();
      } catch (error) {
        uni.showToast({ title: '删除失败', icon: 'none' });
      }
    }
  });
};

const batchDelete = () => {
  const ids = [...selectedIds.value];
  if (!ids.length) return;
  const sellerId = store.user?.id;
  uni.showModal({
    title: '批量删除',
    content: `确定删除选中的 ${ids.length} 个套餐？`,
    success: async ({ confirm }) => {
      if (!confirm) return;
      try {
        await batchDeleteSetmeal(ids, sellerId);
        selectedIds.value = [];
        uni.showToast({ title: '已删除', icon: 'success' });
        loadData();
      } catch (e) {
        uni.showToast({ title: '删除失败', icon: 'none' });
      }
    }
  });
};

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
.setmeal-page { min-height: 100vh; background: #f5f5f5; padding: 24rpx; }
.top-bar { display: flex; gap: 12rpx; margin-bottom: 14rpx; align-items: center; flex-wrap: wrap; }
.mode-btn {
  margin: 0;
  height: 68rpx;
  line-height: 68rpx;
  padding: 0 20rpx;
  font-size: 24rpx;
  border-radius: 999rpx;
  background: #fff;
  color: #ff6b6b;
  border: 1rpx solid #ff6b6b;
}
.search-input {
  flex: 1;
  min-width: 200rpx;
  height: 68rpx;
  border-radius: 34rpx;
  background: #fff;
  padding: 0 24rpx;
  font-size: 26rpx;
}
.add-btn {
  margin: 0;
  height: 68rpx;
  line-height: 68rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  color: #fff;
  background: #ff6b6b;
  font-size: 24rpx;
}
.batch-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 12rpx;
}
.batch-del {
  margin: 0;
  height: 64rpx;
  line-height: 64rpx;
  padding: 0 28rpx;
  font-size: 26rpx;
  border-radius: 32rpx;
  background: #fff1f0;
  color: #ff4d4f;
}
.batch-tip { font-size: 26rpx; color: #666; }
.state-wrap {
  height: 60vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.state-text { margin-top: 12rpx; color: #999; font-size: 26rpx; }
.setmeal-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 16rpx;
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}
.setmeal-card.sel { border: 2rpx solid #ff6b6b; }
.check-cell { margin-right: 12rpx; }
.check-box {
  width: 40rpx;
  height: 40rpx;
  border-radius: 8rpx;
  border: 2rpx solid #ccc;
  display: flex;
  align-items: center;
  justify-content: center;
}
.check-box.on { background: #ff6b6b; border-color: #ff6b6b; }
.check-mark { color: #fff; font-size: 24rpx; line-height: 1; }
.setmeal-image {
  width: 110rpx;
  height: 110rpx;
  border-radius: 10rpx;
  background: #f2f2f2;
  margin-right: 16rpx;
}
.main { flex: 1; }
.name { display: block; font-size: 30rpx; color: #333; font-weight: 600; }
.price { display: block; margin-top: 6rpx; color: #ff6b6b; font-size: 28rpx; }
.audit-tag { display: block; margin-top: 4rpx; font-size: 22rpx; color: #e65100; }
.status { display: block; margin-top: 6rpx; color: #52c41a; font-size: 24rpx; }
.status.off { color: #999; }
.actions { display: flex; flex-direction: column; gap: 8rpx; }
.action { font-size: 24rpx; padding: 4rpx 8rpx; text-align: right; }
.action.edit { color: #409eff; }
.action.delete { color: #ff4d4f; }
</style>
