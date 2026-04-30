<template>
  <view class="dish-list-container">
    <view class="toolbar">
      <button class="toolbar-btn" @click="toggleBatchMode">
        {{ batchMode ? '退出批量' : '批量操作' }}
      </button>
      <view v-if="batchMode" class="batch-actions">
        <button class="batch-btn danger" :disabled="!selectedCount" @click="batchDelete">删除</button>
        <button class="batch-btn warn" :disabled="!selectedCount" @click="batchSetStatus(0)">停售</button>
        <button class="batch-btn ok" :disabled="!selectedCount" @click="batchSetStatus(1)">起售</button>
        <button class="batch-btn link" @click="selectAllFiltered">全选当页</button>
      </view>
    </view>

    <!-- 搜索栏 -->
    <view class="search-bar">
      <input 
        v-model="searchKeyword" 
        type="text" 
        class="search-input" 
        placeholder="搜索菜品名称"
        placeholder-style="color: #999"
        @input="handleSearch"
      />
      <uni-icons type="search" size="24" color="#999" class="search-icon"></uni-icons>
    </view>
    
    <!-- 菜品列表 -->
    <view class="dish-list">
      <view 
        v-for="dish in filteredDishes" 
        :key="dish.id" 
        class="dish-item"
        :class="{ selected: batchMode && isSelected(dish.id) }"
        @click="onDishRowTap(dish.id)"
      >
        <view v-if="batchMode" class="check-wrap" @click.stop="toggleSelect(dish.id)">
          <view :class="['check-box', isSelected(dish.id) ? 'on' : '']">
            <text v-if="isSelected(dish.id)" class="check-mark">✓</text>
          </view>
        </view>
        <view class="dish-image">
          <image :src="getImageUrl(dish.image)" mode="aspectFill"></image>
        </view>
        <view class="dish-info">
          <text class="dish-name">{{ dish.name }}</text>
          <text class="dish-price">¥{{ dish.price.toFixed(2) }}</text>
          <text class="dish-audit">{{ reviewStatusLabel(dish.reviewStatus) }}</text>
          <text :class="['dish-status', dish.status === 1 ? 'status-on' : 'status-off']">
            {{ dish.status === 1 ? '在售' : '停售' }}
          </text>
        </view>
        <view v-if="!batchMode" class="dish-actions">
          <button class="action-btn edit-btn" @click="goToEditDish(dish.id)">
            <uni-icons type="compose" size="24" color="#666"></uni-icons>
          </button>
          <button class="action-btn delete-btn" @click="deleteDish(dish.id)">
            <uni-icons type="trash" size="24" color="#ff6b6b"></uni-icons>
          </button>
        </view>
      </view>
    </view>
    
    <!-- 空菜品提示 -->
    <view v-if="filteredDishes.length === 0" class="empty-dish">
      <uni-icons type="grid" size="100" color="#ccc"></uni-icons>
      <text class="empty-text">暂无菜品</text>
      <button class="add-first-btn" @click="goToAddDish">添加菜品</button>
    </view>

    <view v-if="batchMode && selectedCount" class="batch-bar">
      <text class="batch-count">已选 {{ selectedCount }} 项</text>
    </view>

    <view class="fab-add" @click="goToAddDish">
      <uni-icons type="plus-filled" size="40" color="#fff"></uni-icons>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { onLoad, onShow } from '@dcloudio/uni-app';
import { get, del } from '../../../utils/request';
import { batchDeleteDish, batchUpdateDishStatus } from '../../../api';
import { useStore } from '../../../store';
import { resolveAssetUrl } from '../../../utils/config';
import { reviewStatusLabel } from '../../../utils/reviewStatus';

const store = useStore();

const categoryId = ref(null);
const categoryName = ref('');

onLoad((options) => {
  if (options?.categoryId) {
    categoryId.value = parseInt(options.categoryId);
    categoryName.value = options.categoryName ? decodeURIComponent(options.categoryName) : '';
    const sub = categoryName.value ? `${categoryName.value} · 菜品` : '菜品管理';
    uni.setNavigationBarTitle({ title: sub });
  }
});

const dishes = ref([]);
const searchKeyword = ref('');
const batchMode = ref(false);
const selectedIds = ref([]);

const filteredDishes = computed(() => {
  let result = dishes.value;
  if (categoryId.value) {
    result = result.filter(dish => dish.categoryId === categoryId.value);
  }
  const keyword = searchKeyword.value.trim().toLowerCase();
  if (keyword) {
    result = result.filter(dish => String(dish.name || '').toLowerCase().includes(keyword));
  }
  return result;
});

const selectedCount = computed(() => selectedIds.value.length);

const handleSearch = () => {};

const onDishRowTap = (id) => {
  if (batchMode.value) toggleSelect(id);
};

const toggleBatchMode = () => {
  batchMode.value = !batchMode.value;
  selectedIds.value = [];
};

const isSelected = (id) => selectedIds.value.includes(id);

const toggleSelect = (id) => {
  const arr = [...selectedIds.value];
  const i = arr.indexOf(id);
  if (i >= 0) arr.splice(i, 1);
  else arr.push(id);
  selectedIds.value = arr;
};

const selectAllFiltered = () => {
  const ids = new Set(selectedIds.value);
  filteredDishes.value.forEach((d) => ids.add(d.id));
  selectedIds.value = Array.from(ids);
};

const goToAddDish = () => {
  uni.navigateTo({ url: '/pages/admin/dish/edit' });
};

const goToEditDish = (dishId) => {
  uni.navigateTo({ url: `/pages/admin/dish/edit?id=${dishId}` });
};

const deleteDish = async (dishId) => {
  uni.showModal({
    title: '确认删除',
    content: '确定要删除这个菜品吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          const userId = store.user.id;
          const response = await del(`/admin/dish/delete/${dishId}`, null, { params: { sellerId: userId } });
          if (response.success || response.code === 200) {
            dishes.value = dishes.value.filter(dish => dish.id !== dishId);
            uni.showToast({ title: '删除成功', icon: 'success' });
          }
        } catch (error) {
          uni.showToast({ title: '删除失败', icon: 'none' });
        }
      }
    }
  });
};

const batchDelete = () => {
  const ids = [...selectedIds.value];
  if (!ids.length) return;
  uni.showModal({
    title: '批量删除',
    content: `确定删除选中的 ${ids.length} 个菜品？`,
    success: async (res) => {
      if (!res.confirm) return;
      try {
        const userId = store.user.id;
        await batchDeleteDish(ids, userId);
        dishes.value = dishes.value.filter((d) => !ids.includes(d.id));
        selectedIds.value = [];
        uni.showToast({ title: '已删除', icon: 'success' });
      } catch (e) {
        uni.showToast({ title: '删除失败', icon: 'none' });
      }
    }
  });
};

const batchSetStatus = (status) => {
  const ids = [...selectedIds.value];
  if (!ids.length) return;
  const label = status === 1 ? '起售' : '停售';
  uni.showModal({
    title: `批量${label}`,
    content: `将选中的 ${ids.length} 个菜品设为${label}？`,
    success: async (res) => {
      if (!res.confirm) return;
      try {
        const userId = store.user.id;
        await batchUpdateDishStatus(ids, status, userId, userId);
        dishes.value = dishes.value.map((d) =>
          ids.includes(d.id) ? { ...d, status } : d
        );
        selectedIds.value = [];
        uni.showToast({ title: '已更新', icon: 'success' });
      } catch (e) {
        uni.showToast({ title: '操作失败', icon: 'none' });
      }
    }
  });
};

const loadDishes = async () => {
  try {
    const userId = store.user.id;
    const response = await get('/admin/dish/all', { sellerId: userId });
    if (response.success || response.code === 200) {
      dishes.value = response.data;
    }
  } catch (error) {
    console.error('加载菜品列表失败:', error);
  }
};

onMounted(() => {
  loadDishes();
});

onShow(() => {
  loadDishes();
});

uni.$on('refreshDishes', () => {
  loadDishes();
});

const getImageUrl = (imagePath) => {
  if (!imagePath) return '';
  return resolveAssetUrl(imagePath);
};
</script>

<style lang="scss" scoped>
.dish-list-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: calc(200rpx + env(safe-area-inset-bottom));
}

.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx 30rpx;
  background: #fff;
  border-bottom: 1rpx solid #eee;
}

.toolbar-btn {
  margin: 0;
  height: 64rpx;
  line-height: 64rpx;
  padding: 0 28rpx;
  font-size: 26rpx;
  border-radius: 32rpx;
  background: #fff;
  color: #ff6b6b;
  border: 1rpx solid #ff6b6b;
}

.batch-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  flex: 1;
  justify-content: flex-end;
}

.batch-btn {
  margin: 0;
  height: 56rpx;
  line-height: 56rpx;
  padding: 0 20rpx;
  font-size: 24rpx;
  border-radius: 28rpx;
  background: #f5f5f5;
  color: #333;
}

.batch-btn.danger { color: #ff4d4f; background: #fff1f0; }
.batch-btn.warn { color: #fa8c16; background: #fff7e6; }
.batch-btn.ok { color: #52c41a; background: #f6ffed; }
.batch-btn.link { color: #409eff; background: #e6f4ff; }

.search-bar {
  position: relative;
  padding: 20rpx 30rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
  
  .search-input {
    width: 100%;
    height: 72rpx;
    background-color: #f9f9f9;
    border-radius: 36rpx;
    padding: 0 80rpx 0 40rpx;
    font-size: 28rpx;
    color: #333;
    box-sizing: border-box;
  }
  
  .search-icon {
    position: absolute;
    right: 50rpx;
    top: 50%;
    transform: translateY(-50%);
  }
}

.dish-list {
  padding: 0 30rpx 20rpx;
}

.dish-item {
  display: flex;
  align-items: center;
  background-color: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.dish-item.selected {
  border: 2rpx solid #ff6b6b;
}

.check-wrap {
  margin-right: 16rpx;
}

.check-box {
  width: 40rpx;
  height: 40rpx;
  border-radius: 8rpx;
  border: 2rpx solid #ccc;
  display: flex;
  align-items: center;
  justify-content: center;
}

.check-box.on {
  background: #ff6b6b;
  border-color: #ff6b6b;
}

.check-mark {
  color: #fff;
  font-size: 24rpx;
  line-height: 1;
}

.dish-image {
  width: 120rpx;
  height: 120rpx;
  border-radius: 8rpx;
  overflow: hidden;
  margin-right: 20rpx;
  
  image {
    width: 100%;
    height: 100%;
  }
}

.dish-info {
  flex: 1;
  
  .dish-name {
    font-size: 32rpx;
    font-weight: 500;
    color: #333;
    margin-bottom: 8rpx;
    display: block;
  }
  
  .dish-price {
    font-size: 32rpx;
    font-weight: 500;
    color: #ff6b6b;
    margin-right: 20rpx;
  }

  .dish-audit {
    display: block;
    font-size: 22rpx;
    color: #e65100;
    margin-top: 6rpx;
  }
  
  .dish-status {
    font-size: 24rpx;
    
    &.status-on {
      color: #52c41a;
    }
    
    &.status-off {
      color: #999;
    }
  }
}

.dish-actions {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
  
  .action-btn {
    width: 60rpx;
    height: 60rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: transparent;
    border: 1rpx solid #e0e0e0;
    border-radius: 30rpx;
  }
  
  .delete-btn {
    border-color: #ff6b6b;
  }
}

.empty-dish {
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
  
  .add-first-btn {
    width: 200rpx;
    height: 80rpx;
    line-height: 80rpx;
    background-color: #ff6b6b;
    color: #fff;
    font-size: 28rpx;
    border-radius: 40rpx;
  }
}

.batch-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: calc(140rpx + env(safe-area-inset-bottom));
  padding: 16rpx 30rpx;
  background: rgba(51, 51, 51, 0.9);
  z-index: 99;
}

.batch-count {
  color: #fff;
  font-size: 28rpx;
}

.fab-add {
  position: fixed;
  right: 32rpx;
  bottom: calc(32rpx + env(safe-area-inset-bottom));
  width: 112rpx;
  height: 112rpx;
  border-radius: 56rpx;
  background: linear-gradient(135deg, #ff8a7a 0%, #ff6b6b 100%);
  box-shadow: 0 12rpx 32rpx rgba(255, 107, 107, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}
</style>
