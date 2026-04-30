<template>
  <view class="page">
    <view class="sec-title">待审菜品/套餐分类</view>
    <view v-for="c in categories" :key="'c' + c.id" class="card">
      <text class="name">{{ c.name }}</text>
      <text class="meta">商家 {{ c.sellerId }} · 类型 {{ c.type === 2 ? '套餐' : '菜品' }}</text>
      <view class="row">
        <button class="btn ok" size="mini" @click="auditCat(c.id, 1)">通过</button>
        <button class="btn no" size="mini" @click="auditCat(c.id, 2)">拒绝</button>
      </view>
    </view>

    <view class="sec-title">待审商品排序分类</view>
    <view v-for="s in sortCategories" :key="'s' + s.id" class="card">
      <text v-if="s.pendingType === 'MODIFY'" class="tag">修改待审</text>
      <text v-else class="tag new">新分类</text>
      <text class="name">{{ s.name }}</text>
      <text class="meta">商家 {{ s.sellerId }}</text>
      <view class="row">
        <button class="btn ok" size="mini" @click="auditSort(s, 1)">通过</button>
        <button class="btn no" size="mini" @click="auditSort(s, 2)">拒绝</button>
      </view>
    </view>

    <view v-if="!categories.length && !sortCategories.length" class="empty">暂无待审分类</view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import {
  sysadminPendingCategories,
  sysadminPendingSortCategories,
  sysadminAuditCategory,
  sysadminAuditSortCategory,
  sysadminSellerAuditApprove,
  sysadminSellerAuditReject
} from '../../api';
import { useStore } from '../../store';
import { promptRejectReason } from '../../utils/adminRejectReason';

const store = useStore();
const categories = ref([]);
const sortCategories = ref([]);

const load = async () => {
  const aid = store.user.id;
  const [c, s] = await Promise.all([
    sysadminPendingCategories(aid),
    sysadminPendingSortCategories(aid)
  ]);
  if (c.code === 200) categories.value = c.data || [];
  if (s.code === 200) sortCategories.value = s.data || [];
};

const auditCat = async (id, st) => {
  let reason;
  if (st === 2) {
    reason = await promptRejectReason();
    if (reason == null) return;
  }
  const res = await sysadminAuditCategory(id, store.user.id, st, reason);
  if (res.code === 200) {
    uni.showToast({ title: '已处理', icon: 'success' });
    categories.value = categories.value.filter((x) => x.id !== id);
  }
};

const auditSort = async (row, st) => {
  let reason;
  if (st === 2) {
    reason = await promptRejectReason();
    if (reason == null) return;
  }
  let res;
  if (row.sellerAuditItemId != null) {
    if (st === 1) {
      res = await sysadminSellerAuditApprove(store.user.id, row.sellerAuditItemId);
    } else {
      res = await sysadminSellerAuditReject(store.user.id, row.sellerAuditItemId, reason);
    }
  } else {
    res = await sysadminAuditSortCategory(row.id, store.user.id, st, reason);
  }
  if (res.code === 200) {
    uni.showToast({ title: '已处理', icon: 'success' });
    sortCategories.value = sortCategories.value.filter(
      (x) => !(x.id === row.id && (x.sellerAuditItemId || null) === (row.sellerAuditItemId || null))
    );
  }
};

onShow(() => load());
</script>

<style scoped>
.page {
  padding: 24rpx;
  background: #f5f5f5;
  min-height: 100vh;
}
.sec-title {
  font-size: 30rpx;
  font-weight: 600;
  margin: 16rpx 0;
  color: #333;
}
.tag {
  display: inline-block;
  font-size: 22rpx;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  background: #fff3e0;
  color: #e65100;
  margin-bottom: 8rpx;
  margin-right: 8rpx;
}
.tag.new {
  background: #e3f2fd;
  color: #1565c0;
}
.card {
  background: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 16rpx;
}
.name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}
.meta {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #888;
}
.row {
  margin-top: 16rpx;
  display: flex;
  gap: 16rpx;
}
.btn.ok {
  background: #52c41a;
  color: #fff;
}
.btn.no {
  background: #ff4d4f;
  color: #fff;
}
.empty {
  text-align: center;
  color: #999;
  margin-top: 80rpx;
  font-size: 28rpx;
}
</style>
