<template>
  <view class="page">
    <view v-for="s in shops" :key="s.id" class="card">
      <view class="card-head">
        <text class="badge" :class="s.auditKind === 'SETTING_UPDATE' ? 'upd' : 'new'">
          {{ s.auditKind === 'SETTING_UPDATE' ? '信息修改待审' : '新店待审' }}
        </text>
      </view>
      <text class="hint" v-if="s.auditKind === 'SETTING_UPDATE'">以下为卖家本次提交的店铺设置（审核通过前线上仍为旧信息）</text>
      <image v-if="s.image" class="cover" :src="coverUrl(s.image)" mode="aspectFill" />
      <text class="name">{{ s.name }}</text>
      <text class="meta">商家ID：{{ s.sellerId }}</text>
      <text v-if="s.canteenAddress" class="addr">取餐点：{{ s.canteenAddress }}</text>
      <text class="meta">坐标：{{ coordText(s) }}</text>
      <text class="addr">地图地址：{{ s.geoAddress || '—' }}</text>
      <text v-if="s.description" class="desc">{{ s.description }}</text>
      <view class="row">
        <button class="btn ok" @click="audit(s.id, 1)">通过</button>
        <button class="btn no" @click="audit(s.id, 2)">拒绝</button>
      </view>
    </view>
    <view v-if="!shops.length && !loading" class="empty">暂无待审核店铺</view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { sysadminPendingShops, sysadminAuditShop } from '../../api';
import { useStore } from '../../store';
import { promptRejectReason } from '../../utils/adminRejectReason';
import { resolveAssetUrl } from '../../utils/config';

const coverUrl = (p) => resolveAssetUrl(p);
const coordText = (s) => {
  const lo = s.longitude;
  const la = s.latitude;
  if (lo == null && la == null) return '—';
  return `${lo ?? '—'}, ${la ?? '—'}`;
};

const store = useStore();
const shops = ref([]);
const loading = ref(false);

const load = async () => {
  loading.value = true;
  try {
    const res = await sysadminPendingShops(store.user.id);
    if (res.code === 200) shops.value = res.data || [];
  } catch {
    shops.value = [];
  } finally {
    loading.value = false;
  }
};

const audit = async (shopId, st) => {
  let reason;
  if (st === 2) {
    reason = await promptRejectReason();
    if (reason == null) return;
  }
  try {
    const res = await sysadminAuditShop(shopId, store.user.id, st, reason);
    if (res.code === 200) {
      uni.showToast({ title: '已处理', icon: 'success' });
      shops.value = shops.value.filter((x) => x.id !== shopId);
    }
  } catch (e) {
    /* */
  }
};

onShow(() => {
  load();
});
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 24rpx;
  background: #f5f5f5;
}
.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}
.card-head {
  margin-bottom: 12rpx;
}
.badge {
  display: inline-block;
  font-size: 22rpx;
  padding: 4rpx 14rpx;
  border-radius: 8rpx;
  color: #fff;
}
.badge.new {
  background: #2196f3;
}
.badge.upd {
  background: #ff9800;
}
.hint {
  display: block;
  font-size: 24rpx;
  color: #888;
  line-height: 1.5;
  margin-bottom: 16rpx;
}
.cover {
  width: 100%;
  height: 200rpx;
  border-radius: 12rpx;
  margin-bottom: 16rpx;
  background: #eee;
}
.desc {
  display: block;
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #555;
  line-height: 1.45;
}
.name {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}
.meta,
.addr {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #666;
}
.row {
  display: flex;
  gap: 20rpx;
  margin-top: 20rpx;
}
.btn {
  flex: 1;
  font-size: 28rpx;
}
.ok {
  background: #4caf50;
  color: #fff;
}
.no {
  background: #f44336;
  color: #fff;
}
.empty {
  text-align: center;
  color: #999;
  margin-top: 80rpx;
}
</style>
