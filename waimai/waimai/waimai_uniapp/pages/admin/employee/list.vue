<template>
  <view class="employee-page">
    <view class="top-actions">
      <button class="add-btn" @click="goAddEmployee">添加员工</button>
    </view>

    <view v-if="loading" class="state-wrap">
      <text class="state-text">员工数据加载中...</text>
    </view>

    <view v-else-if="employeeList.length === 0" class="state-wrap">
      <uni-icons type="staff" size="54" color="#c9c9c9"></uni-icons>
      <text class="state-text">当前店铺暂无员工</text>
    </view>

    <view v-else class="list-wrap">
      <view v-for="employee in employeeList" :key="getEmployeeId(employee)" class="employee-card">
        <view class="avatar-wrap">
          <image
            v-if="getAvatar(employee)"
            :src="getAvatar(employee)"
            class="avatar"
            mode="aspectFill"
          ></image>
          <view v-else class="avatar-fallback">
            <text class="avatar-text">{{ getName(employee).slice(0, 1) }}</text>
          </view>
        </view>

        <view class="employee-main">
          <view class="name-row">
            <text class="name">{{ getName(employee) }}</text>
            <text class="role">{{ getRole(employee) }}</text>
          </view>
          <text class="phone">手机号：{{ getPhone(employee) }}</text>
        </view>
        <view class="actions">
          <text class="action edit" @click.stop="goEditEmployee(employee)">编辑</text>
          <text class="action delete" @click.stop="handleDelete(employee)">删除</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { del, get } from '../../../utils/request';
import { useStore } from '../../../store';
import { resolveAssetUrl } from '../../../utils/config';

const store = useStore();
const loading = ref(false);
const employeeList = ref([]);

const normalizeResponseList = (data) => {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.records)) return data.records;
  if (Array.isArray(data?.list)) return data.list;
  if (Array.isArray(data?.rows)) return data.rows;
  return [];
};

const loadEmployees = async () => {
  const sellerId = store.user?.id;
  if (!sellerId) {
    employeeList.value = [];
    return;
  }

  loading.value = true;
  try {
    const res = await get(`/admin/employee/list/${sellerId}`);
    employeeList.value = normalizeResponseList(res?.data);
  } catch (error) {
    employeeList.value = [];
    uni.showToast({
      title: '员工数据加载失败',
      icon: 'none'
    });
  } finally {
    loading.value = false;
  }
};

onShow(() => {
  loadEmployees();
});

const goAddEmployee = () => {
  uni.navigateTo({
    url: '/pages/admin/employee/edit'
  });
};

const goEditEmployee = (employee) => {
  const id = getEmployeeId(employee);
  if (!id) {
    return;
  }
  uni.navigateTo({
    url: `/pages/admin/employee/edit?id=${id}`
  });
};

const handleDelete = (employee) => {
  const id = getEmployeeId(employee);
  if (!id) {
    return;
  }
  const sellerId = store.user?.id;
  uni.showModal({
    title: '提示',
    content: `确认删除员工「${getName(employee)}」吗？`,
    success: async ({ confirm }) => {
      if (!confirm) {
        return;
      }
      try {
        await del(`/admin/employee/delete/${id}`, null, { params: { sellerId } });
        uni.showToast({ title: '删除成功', icon: 'success' });
        loadEmployees();
      } catch (error) {
        uni.showToast({ title: '删除失败', icon: 'none' });
      }
    }
  });
};

const getEmployeeId = (employee) => employee?.id ?? employee?.employeeId ?? employee?.userId ?? Math.random();
const getName = (employee) => employee?.name ?? employee?.nickname ?? '未命名员工';
const getPhone = (employee) => employee?.phone ?? employee?.mobile ?? '-';
const getRole = (employee) => employee?.roleName ?? employee?.position ?? '员工';
const getAvatar = (employee) => {
  const avatar = employee?.avatar || employee?.image || '';
  if (!avatar) return '';
  return resolveAssetUrl(avatar);
};
</script>

<style scoped>
.employee-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 24rpx;
}

.top-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16rpx;
}

.add-btn {
  height: 64rpx;
  line-height: 64rpx;
  padding: 0 28rpx;
  margin: 0;
  font-size: 24rpx;
  color: #fff;
  background: #ff6b6b;
  border-radius: 999rpx;
}

.state-wrap {
  height: 60vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.state-text {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #999;
}

.employee-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  display: flex;
  align-items: center;
  margin-bottom: 14rpx;
}

.avatar-wrap {
  margin-right: 16rpx;
}

.avatar,
.avatar-fallback {
  width: 88rpx;
  height: 88rpx;
  border-radius: 44rpx;
  background: #ffe5e5;
}

.avatar-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-text {
  font-size: 30rpx;
  color: #ff6b6b;
  font-weight: 700;
}

.employee-main {
  flex: 1;
}

.name-row {
  display: flex;
  align-items: center;
}

.name {
  font-size: 30rpx;
  color: #333;
  font-weight: 600;
}

.role {
  margin-left: 10rpx;
  font-size: 22rpx;
  color: #ff6b6b;
  background: #fff1f1;
  padding: 2rpx 10rpx;
  border-radius: 999rpx;
}

.phone {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #888;
}

.actions {
  display: flex;
  align-items: center;
}

.action {
  font-size: 24rpx;
  padding: 6rpx 10rpx;
}

.action.edit {
  color: #409eff;
}

.action.delete {
  color: #ff4d4f;
}
</style>