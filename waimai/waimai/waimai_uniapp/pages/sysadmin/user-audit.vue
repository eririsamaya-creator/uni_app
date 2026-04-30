<template>
  <view class="page">
    <view class="tabs">
      <text :class="{ on: tab === 'seller' }" @click="tab = 'seller'">商家用户</text>
      <text :class="{ on: tab === 'rider' }" @click="tab = 'rider'">骑手用户</text>
    </view>

    <view v-if="tab === 'seller'" class="panel">
      <view v-for="s in sellers" :key="s.shopId" class="card">
        <text class="title">{{ s.shopName || '店铺' }}</text>
        <text class="meta">账号：{{ s.username || '—' }}</text>
        <text class="meta">手机：{{ s.phone || '—' }}</text>
        <text class="meta">昵称：{{ s.nickname || '—' }}</text>
        <text class="addr">{{ s.geoAddress || '—' }}</text>
        <view class="row">
          <button class="btn ok" @click="auditShop(s.shopId, 1)">通过店铺</button>
          <button class="btn no" @click="auditShop(s.shopId, 2)">拒绝</button>
        </view>
      </view>
      <view v-if="!sellers.length && !loading" class="empty">暂无待审核商家</view>
    </view>

    <view v-else class="panel">
      <view v-for="r in riders" :key="r.userId" class="card">
        <text class="title">{{ r.username }}</text>
        <text class="meta">手机：{{ r.phone || '—' }}</text>
        <text class="meta">昵称：{{ r.nickname || '—' }}</text>
        <view class="row">
          <button class="btn ok" @click="auditRider(r.userId, 1)">通过</button>
          <button class="btn no" @click="auditRider(r.userId, 2)">拒绝</button>
        </view>
      </view>
      <view v-if="!riders.length && !loading" class="empty">暂无待审核骑手</view>
    </view>
  </view>
</template>

<script setup>
import { ref, watch } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import {
  sysadminPendingSellerUsers,
  sysadminPendingRiderUsers,
  sysadminAuditShop,
  sysadminAuditRiderUser
} from '../../api';
import { useStore } from '../../store';
import { promptRejectReason } from '../../utils/adminRejectReason';

const store = useStore();
const tab = ref('seller');
const sellers = ref([]);
const riders = ref([]);
const loading = ref(false);

const aid = () => store.user?.id;

const loadSellers = async () => {
  if (aid() == null) return;
  loading.value = true;
  try {
    const res = await sysadminPendingSellerUsers(aid());
    if (res.code === 200) sellers.value = res.data || [];
  } catch {
    sellers.value = [];
  } finally {
    loading.value = false;
  }
};

const loadRiders = async () => {
  if (aid() == null) return;
  loading.value = true;
  try {
    const res = await sysadminPendingRiderUsers(aid());
    if (res.code === 200) riders.value = res.data || [];
  } catch {
    riders.value = [];
  } finally {
    loading.value = false;
  }
};

const refresh = () => {
  if (tab.value === 'seller') loadSellers();
  else loadRiders();
};

const auditShop = async (shopId, st) => {
  let reason;
  if (st === 2) {
    reason = await promptRejectReason();
    if (reason == null) return;
  }
  try {
    const res = await sysadminAuditShop(shopId, aid(), st, reason);
    if (res.code === 200) {
      uni.showToast({ title: '已处理', icon: 'success' });
      sellers.value = sellers.value.filter((x) => x.shopId !== shopId);
    }
  } catch {
    /* request 已 toast */
  }
};

const auditRider = async (userId, st) => {
  try {
    const res = await sysadminAuditRiderUser(userId, aid(), st);
    if (res.code === 200) {
      uni.showToast({ title: '已处理', icon: 'success' });
      riders.value = riders.value.filter((x) => x.userId !== userId);
    }
  } catch {
    /* request 已 toast */
  }
};

watch(tab, () => refresh());

onShow(() => {
  refresh();
});
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f5f5;
}
.tabs {
  display: flex;
  background: #fff;
  padding: 20rpx;
  gap: 40rpx;
  border-bottom: 1rpx solid #eee;
}
.tabs text {
  font-size: 30rpx;
  color: #888;
}
.tabs text.on {
  color: #ff6b6b;
  font-weight: 700;
  border-bottom: 4rpx solid #ff6b6b;
}
.panel {
  padding: 20rpx;
}
.card {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}
.title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}
.meta {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #666;
}
.addr {
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #999;
}
.row {
  display: flex;
  gap: 20rpx;
  margin-top: 20rpx;
}
.btn {
  flex: 1;
  font-size: 26rpx;
}
.btn.ok {
  background: linear-gradient(135deg, #52c41a, #389e0d);
  color: #fff;
}
.btn.no {
  background: #fff;
  color: #ff4d4f;
  border: 1rpx solid #ffccc7;
}
.empty {
  text-align: center;
  color: #999;
  margin-top: 80rpx;
  font-size: 28rpx;
}
</style>
