<template>
  <view class="employee-edit-page">
    <view class="form-card">
      <view class="form-item">
        <text class="label">员工姓名</text>
        <input
          v-model="form.name"
          class="input"
          type="text"
          maxlength="20"
          placeholder="请输入员工姓名"
          placeholder-style="color:#bbb"
        />
      </view>

      <view class="form-item">
        <text class="label">员工电话</text>
        <input
          v-model="form.phone"
          class="input"
          type="number"
          maxlength="11"
          placeholder="请输入员工电话号码"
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
import { get, post, put } from '../../../utils/request';
import { useStore } from '../../../store';

const store = useStore();
const employeeId = ref(null);
const submitting = ref(false);
const form = ref({
  name: '',
  phone: ''
});

const isValidPhone = (phone) => /^1\d{10}$/.test(phone);

const loadDetail = async (id) => {
  try {
    const res = await get(`/admin/employee/get/${id}`);
    const data = res?.data || {};
    form.value.name = data.name || '';
    form.value.phone = data.phone || '';
  } catch (error) {
    uni.showToast({
      title: '加载员工失败',
      icon: 'none'
    });
  }
};

onLoad((query) => {
  const id = query?.id;
  if (id) {
    employeeId.value = id;
    uni.setNavigationBarTitle({ title: '编辑员工' });
    loadDetail(id);
  } else {
    uni.setNavigationBarTitle({ title: '添加员工' });
  }
});

const handleSubmit = async () => {
  const sellerId = store.user?.id;
  const operatorId = store.user?.id;
  const name = form.value.name.trim();
  const phone = form.value.phone.trim();

  if (!name) {
    uni.showToast({ title: '请输入员工姓名', icon: 'none' });
    return;
  }
  if (!phone) {
    uni.showToast({ title: '请输入员工电话', icon: 'none' });
    return;
  }
  if (!isValidPhone(phone)) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' });
    return;
  }
  if (!sellerId || !operatorId) {
    uni.showToast({ title: '登录信息失效，请重新登录', icon: 'none' });
    return;
  }

  submitting.value = true;
  try {
    if (employeeId.value) {
      await put('/admin/employee/update', {
        id: employeeId.value,
        name,
        phone
      }, { params: { operatorId } });
    } else {
      await post('/admin/employee/add', {
        name,
        phone
      }, { params: { operatorId, sellerId } });
    }

    uni.showToast({
      title: '保存成功',
      icon: 'success'
    });
    setTimeout(() => {
      uni.navigateBack();
    }, 300);
  } catch (error) {
    uni.showToast({
      title: error?.message || '保存失败',
      icon: 'none'
    });
  } finally {
    submitting.value = false;
  }
};
</script>

<style scoped>
.employee-edit-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 24rpx;
}

.form-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 8rpx 20rpx;
}

.form-item {
  padding: 18rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.form-item:last-child {
  border-bottom: none;
}

.label {
  display: block;
  font-size: 26rpx;
  color: #666;
  margin-bottom: 10rpx;
}

.input {
  height: 72rpx;
  font-size: 30rpx;
  color: #333;
}

.save-btn {
  margin-top: 30rpx;
  height: 84rpx;
  line-height: 84rpx;
  border-radius: 14rpx;
  background: #ff6b6b;
  color: #fff;
  font-size: 30rpx;
}

.save-btn[disabled] {
  opacity: 0.65;
}
</style>