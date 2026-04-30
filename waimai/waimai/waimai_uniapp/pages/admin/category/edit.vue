<template>
  <view class="category-edit-page">
    <view class="form-card">
      <view class="form-item">
        <text class="label">分类名称</text>
        <input
          v-model="form.name"
          class="input"
          type="text"
          maxlength="20"
          placeholder="请输入分类名称"
          placeholder-style="color:#bbb"
        />
      </view>
    </view>

    <button class="save-btn" :disabled="submitting" @click="handleSubmit">
      {{ submitting ? '保存中...' : '保存' }}
    </button>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { addCategory, getAllCategories, getCategoryById, updateCategory } from '../../../api';
import { useStore } from '../../../store';

const store = useStore();
const categoryId = ref(null);
const submitting = ref(false);
const form = ref({
  name: '',
  type: 1,
  sort: '1',
  status: 1
});

const loadDefaultSort = async () => {
  const sellerId = store.user?.id;
  if (!sellerId) return;
  try {
    const res = await getAllCategories(sellerId);
    const list = Array.isArray(res?.data) ? res.data : [];
    const maxSort = list.reduce((max, item) => Math.max(max, Number(item?.sort || 0)), 0);
    form.value.sort = String(maxSort + 1);
  } catch (error) {
    form.value.sort = '1';
  }
};

const loadDetail = async (id) => {
  const sellerId = store.user?.id;
  try {
    const res = await getCategoryById(id, sellerId);
    const data = res?.data || {};
    form.value.name = data.name || '';
    form.value.type = Number(data.type || 1);
    form.value.sort = String(data.sort ?? 1);
    form.value.status = Number(data.status ?? 1);
  } catch (error) {
    uni.showToast({ title: '加载分类失败', icon: 'none' });
  }
};

onLoad((query) => {
  const t = query?.type != null ? Number(query.type) : null;
  if (t === 1 || t === 2) {
    form.value.type = t;
  }
  const id = query?.id;
  if (id) {
    categoryId.value = id;
    uni.setNavigationBarTitle({ title: '编辑分类' });
    loadDetail(id);
  } else {
    uni.setNavigationBarTitle({ title: '添加分类' });
    loadDefaultSort();
  }
});

const handleSubmit = async () => {
  const sellerId = store.user?.id;
  const operatorId = store.user?.id;
  const name = form.value.name.trim();
  if (!name) {
    uni.showToast({ title: '请输入分类名称', icon: 'none' });
    return;
  }
  if (!sellerId || !operatorId) {
    uni.showToast({ title: '登录信息失效，请重新登录', icon: 'none' });
    return;
  }

  submitting.value = true;
  try {
    const payload = {
      name,
      type: form.value.type,
      sort: Number(form.value.sort || 1),
      status: form.value.status
    };
    if (categoryId.value) {
      await updateCategory({ id: Number(categoryId.value), ...payload }, operatorId, sellerId);
    } else {
      await addCategory(payload, operatorId, sellerId);
    }
    uni.showToast({ title: '已保存，平台审核通过后对顾客生效', icon: 'success' });
    setTimeout(() => {
      uni.navigateBack();
    }, 300);
  } catch (error) {
    uni.showToast({ title: '保存失败', icon: 'none' });
  } finally {
    submitting.value = false;
  }
};
</script>

<style scoped>
.category-edit-page { min-height: 100vh; background: #f5f5f5; padding: 24rpx; }
.form-card { background: #fff; border-radius: 16rpx; padding: 8rpx 20rpx; }
.form-item { padding: 18rpx 0; border-bottom: 1rpx solid #f0f0f0; }
.form-item:last-child { border-bottom: none; }
.label { display: block; margin-bottom: 10rpx; font-size: 26rpx; color: #666; }
.input { height: 72rpx; font-size: 30rpx; color: #333; }
.save-btn {
  margin-top: 30rpx;
  height: 84rpx;
  line-height: 84rpx;
  border-radius: 14rpx;
  background: #ff6b6b;
  color: #fff;
  font-size: 30rpx;
}
.save-btn[disabled] { opacity: 0.65; }
</style>