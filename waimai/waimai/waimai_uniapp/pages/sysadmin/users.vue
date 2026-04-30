<template>
  <view class="page">
    <view class="bar">
      <input v-model="keyword" class="search" placeholder="搜索用户名/手机号" />
      <text class="count">共 {{ filtered.length }} 人</text>
    </view>

    <view v-for="u in filtered" :key="u.id" class="card">
      <text class="name">{{ u.username }}</text>
      <text class="meta">手机：{{ u.phone || '—' }}</text>
      <text class="meta">角色：{{ (u.roles || []).join(', ') || '—' }}</text>
      <text class="meta">状态：{{ u.status === 1 ? '启用' : '禁用' }}</text>
      <text v-if="(u.roles || []).includes('RIDER')" class="meta">
        骑手审核：{{ riderAuditText(u.riderAuditStatus) }}
      </text>
      <button class="edit" size="mini" @click="openEdit(u)">编辑</button>
    </view>

    <view v-if="!filtered.length && !loading" class="empty">暂无用户</view>

    <view v-if="editing" class="mask" @click="closeEdit">
      <view class="dialog" @click.stop>
        <text class="title">编辑用户</text>
        <input v-model="form.username" class="ipt" placeholder="用户名" />
        <input v-model="form.phone" class="ipt" placeholder="手机号（可空）" />
        <input v-model="form.address" class="ipt" placeholder="地址（可空）" />
        <input v-model="form.hometown" class="ipt" placeholder="家乡（可空）" />
        <input v-model="form.tastePreference" class="ipt" placeholder="口味偏好（可空）" />

        <view class="row">
          <text>账号状态</text>
          <switch :checked="form.status === 1" @change="onStatusChange" />
        </view>
        <picker
          v-if="isEditingRider"
          :range="riderAuditOptions"
          range-key="label"
          :value="riderAuditIndex"
          @change="onRiderAuditChange"
        >
          <view class="picker">骑手审核：{{ riderAuditOptions[riderAuditIndex]?.label }}</view>
        </picker>

        <view class="act">
          <button class="btn plain" @click="closeEdit">取消</button>
          <button class="btn" :disabled="saving" @click="submitEdit">保存</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { sysadminManageUsers, sysadminUpdateUser } from '../../api';
import { useStore } from '../../store';

const store = useStore();
const loading = ref(false);
const saving = ref(false);
const users = ref([]);
const keyword = ref('');
const editing = ref(null);

const form = ref({
  username: '',
  phone: '',
  status: 1,
  riderAuditStatus: null,
  address: '',
  hometown: '',
  tastePreference: ''
});

const riderAuditOptions = [
  { value: 0, label: '待审' },
  { value: 1, label: '通过' },
  { value: 2, label: '拒绝' }
];

const riderAuditText = (st) => {
  if (st === 0) return '待审';
  if (st === 1) return '通过';
  if (st === 2) return '拒绝';
  return '—';
};

const filtered = computed(() => {
  const k = keyword.value.trim().toLowerCase();
  if (!k) return users.value;
  return users.value.filter((u) =>
    [u.username, u.phone].some((x) => String(x || '').toLowerCase().includes(k))
  );
});

const isEditingRider = computed(() => (editing.value?.roles || []).includes('RIDER'));
const riderAuditIndex = computed(() => {
  const idx = riderAuditOptions.findIndex((x) => x.value === form.value.riderAuditStatus);
  return idx >= 0 ? idx : 0;
});

const load = async () => {
  const adminId = store.user?.id;
  if (!adminId) return;
  loading.value = true;
  try {
    const res = await sysadminManageUsers(adminId);
    users.value = res.code === 200 ? (res.data || []) : [];
  } catch {
    users.value = [];
  } finally {
    loading.value = false;
  }
};

const openEdit = (u) => {
  const isRider = (u.roles || []).includes('RIDER');
  editing.value = u;
  form.value = {
    username: u.username || '',
    phone: u.phone || '',
    status: u.status == null ? 1 : u.status,
    riderAuditStatus: isRider ? (u.riderAuditStatus == null ? 1 : u.riderAuditStatus) : null,
    address: u.address || '',
    hometown: u.hometown || '',
    tastePreference: u.tastePreference || ''
  };
};

const closeEdit = () => {
  editing.value = null;
};

const onStatusChange = (e) => {
  form.value.status = e.detail.value ? 1 : 0;
};

const onRiderAuditChange = (e) => {
  const idx = Number(e.detail.value || 0);
  form.value.riderAuditStatus = riderAuditOptions[idx].value;
};

const submitEdit = async () => {
  if (!editing.value) return;
  if (!form.value.username.trim()) {
    uni.showToast({ title: '用户名不能为空', icon: 'none' });
    return;
  }
  saving.value = true;
  try {
    const payload = {
      username: form.value.username.trim(),
      phone: form.value.phone.trim(),
      status: form.value.status,
      address: form.value.address.trim(),
      hometown: form.value.hometown.trim(),
      tastePreference: form.value.tastePreference.trim()
    };
    if (isEditingRider.value) {
      payload.riderAuditStatus = form.value.riderAuditStatus;
    }
    const res = await sysadminUpdateUser(editing.value.id, store.user.id, payload);
    if (res.code === 200) {
      uni.showToast({ title: '保存成功', icon: 'success' });
      closeEdit();
      await load();
    } else {
      uni.showToast({ title: res.message || '保存失败', icon: 'none' });
    }
  } catch (e) {
    uni.showToast({ title: e?.message || '保存失败', icon: 'none' });
  } finally {
    saving.value = false;
  }
};

onShow(() => load());
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f5f5; padding: 20rpx; }
.bar { display: flex; align-items: center; gap: 14rpx; margin-bottom: 16rpx; }
.search { flex: 1; background: #fff; border-radius: 12rpx; padding: 16rpx 20rpx; font-size: 26rpx; }
.count { color: #666; font-size: 24rpx; }
.card { background: #fff; border-radius: 12rpx; padding: 20rpx; margin-bottom: 14rpx; }
.name { display: block; font-size: 30rpx; font-weight: 600; color: #333; }
.meta { display: block; margin-top: 8rpx; color: #666; font-size: 24rpx; }
.edit { margin-top: 12rpx; color: #1677ff; border: 1rpx solid #91caff; background: #fff; }
.empty { text-align: center; color: #999; margin-top: 80rpx; }
.mask { position: fixed; inset: 0; background: rgba(0, 0, 0, 0.45); display: flex; align-items: flex-end; }
.dialog { width: 100%; background: #fff; border-radius: 20rpx 20rpx 0 0; padding: 24rpx; }
.title { display: block; font-size: 32rpx; font-weight: 700; margin-bottom: 12rpx; }
.ipt { background: #f7f7f7; border-radius: 10rpx; padding: 16rpx; margin-top: 10rpx; font-size: 26rpx; }
.row { display: flex; justify-content: space-between; align-items: center; margin-top: 16rpx; font-size: 26rpx; color: #444; }
.picker { margin-top: 10rpx; background: #f7f7f7; border-radius: 10rpx; padding: 16rpx; font-size: 26rpx; color: #444; }
.act { display: flex; gap: 12rpx; margin-top: 20rpx; }
.btn { flex: 1; background: #1677ff; color: #fff; font-size: 28rpx; }
.btn.plain { background: #fff; color: #666; border: 1rpx solid #ddd; }
</style>

