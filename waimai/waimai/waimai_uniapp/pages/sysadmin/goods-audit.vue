<template>

  <view class="page">

    <view class="sec-title">待审菜品</view>

    <view v-for="d in dishes" :key="d.rowKey || 'd' + d.id" class="card" @click="goDish(d)">

      <text v-if="d.pendingType === 'MODIFY'" class="tag">修改待审</text>

      <text v-else class="tag new">新菜品</text>

      <text class="name">{{ d.name }}</text>

      <text class="meta">商家 {{ d.sellerId }} · ¥{{ d.price }}</text>

      <text class="hint">点击查看详情</text>

      <view class="row" @click.stop>

        <button class="btn ok" size="mini" @click="auditDishRow(d, 1)">通过</button>

        <button class="btn no" size="mini" @click="auditDishRow(d, 2)">拒绝</button>

      </view>

    </view>

    <view class="sec-title">待审套餐</view>

    <view v-for="s in setmeals" :key="s.rowKey || 's' + s.id" class="card" @click="goSetmeal(s)">

      <text v-if="s.pendingType === 'MODIFY'" class="tag">修改待审</text>

      <text v-else class="tag new">新套餐</text>

      <text class="name">{{ s.name }}</text>

      <text class="meta">商家 {{ s.sellerId }} · ¥{{ s.price }}</text>

      <text class="hint">点击查看详情</text>

      <view class="row" @click.stop>

        <button class="btn ok" size="mini" @click="auditSetmealRow(s, 1)">通过</button>

        <button class="btn no" size="mini" @click="auditSetmealRow(s, 2)">拒绝</button>

      </view>

    </view>

    <view v-if="!dishes.length && !setmeals.length" class="empty">暂无待审商品</view>

  </view>

</template>



<script setup>

import { ref } from 'vue';

import { onShow } from '@dcloudio/uni-app';

import {

  sysadminPendingDishes,

  sysadminPendingSetmeals,

  sysadminAuditDish,

  sysadminAuditSetmeal,

  sysadminSellerAuditApprove,

  sysadminSellerAuditReject

} from '../../api';

import { useStore } from '../../store';

import { promptRejectReason } from '../../utils/adminRejectReason';



const store = useStore();

const dishes = ref([]);

const setmeals = ref([]);



const load = async () => {

  const aid = store.user.id;

  const [d, sm] = await Promise.all([sysadminPendingDishes(aid), sysadminPendingSetmeals(aid)]);

  if (d.code === 200) dishes.value = d.data || [];

  if (sm.code === 200) setmeals.value = sm.data || [];

};



const sameGoodsRow = (x, row) => {
  if (row.rowKey && x.rowKey) return x.rowKey === row.rowKey;
  return x.id === row.id && (x.sellerAuditItemId || null) === (row.sellerAuditItemId || null);
};

const removeDishRow = (row) => {
  dishes.value = dishes.value.filter((x) => !sameGoodsRow(x, row));
};

const removeSetmealRow = (row) => {
  setmeals.value = setmeals.value.filter((x) => !sameGoodsRow(x, row));
};



const auditDishRow = async (row, st) => {

  let reason;

  if (st === 2) {

    reason = await promptRejectReason();

    if (reason == null) return;

  }

  const aid = store.user.id;

  let res;

  if (row.sellerAuditItemId != null) {

    if (st === 1) {

      res = await sysadminSellerAuditApprove(aid, row.sellerAuditItemId);

    } else {

      res = await sysadminSellerAuditReject(aid, row.sellerAuditItemId, reason);

    }

  } else {

    res = await sysadminAuditDish(row.id, aid, st, reason);

  }

  if (res.code === 200) {

    uni.showToast({ title: '已处理', icon: 'success' });

    removeDishRow(row);

  }

};



const auditSetmealRow = async (row, st) => {

  let reason;

  if (st === 2) {

    reason = await promptRejectReason();

    if (reason == null) return;

  }

  const aid = store.user.id;

  let res;

  if (row.sellerAuditItemId != null) {

    if (st === 1) {

      res = await sysadminSellerAuditApprove(aid, row.sellerAuditItemId);

    } else {

      res = await sysadminSellerAuditReject(aid, row.sellerAuditItemId, reason);

    }

  } else {

    res = await sysadminAuditSetmeal(row.id, aid, st, reason);

  }

  if (res.code === 200) {

    uni.showToast({ title: '已处理', icon: 'success' });

    removeSetmealRow(row);

  }

};



const goDish = (d) => {

  if (!d || d.id == null || d.sellerId == null) return;

  uni.navigateTo({ url: `/pages/sysadmin/goods-dish-detail?id=${d.id}&sellerId=${d.sellerId}` });

};



const goSetmeal = (s) => {

  if (!s || s.id == null || s.sellerId == null) return;

  const q =
    s.sellerAuditItemId != null
      ? `&auditItemId=${s.sellerAuditItemId}`
      : '';
  uni.navigateTo({ url: `/pages/sysadmin/goods-setmeal-detail?id=${s.id}&sellerId=${s.sellerId}${q}` });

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

  color: #333;

}

.meta {

  display: block;

  margin-top: 8rpx;

  font-size: 24rpx;

  color: #888;

}

.hint {

  display: block;

  margin-top: 6rpx;

  font-size: 22rpx;

  color: #1976d2;

}

.row {

  margin-top: 12rpx;

  display: flex;

  gap: 16rpx;

}

.btn.ok {

  background: #4caf50;

  color: #fff;

}

.btn.no {

  background: #f44336;

  color: #fff;

}

.empty {

  text-align: center;

  color: #999;

  margin-top: 60rpx;

}

</style>

