<template>
  <view class="page">
    <view class="tabs">
      <text
        v-for="t in tabOpts"
        :key="t.v == null ? 'all' : t.v"
        class="tab"
        :class="{ on: filter === t.v }"
        @click="setTab(t.v)"
      >{{ t.label }}</text>
    </view>
    <view v-for="o in list" :key="o.id" class="card" @click="open(o.id)">
      <text class="no">{{ o.orderNumber }}</text>
      <text class="st">状态 {{ o.status }} · ¥{{ o.amount }}</text>
    </view>
    <view v-if="!list.length && !loading" class="empty">暂无数据</view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { sysadminOrders } from '../../api';
import { useStore } from '../../store';

const store = useStore();
const list = ref([]);
const loading = ref(false);
const filter = ref(null);

const tabOpts = [
  { label: '全部', v: null },
  { label: '待完成', v: 1 },
  { label: '待送达', v: 2 },
  { label: '待确认', v: 3 },
  { label: '已确认', v: 4 },
  { label: '配送超时', v: 6 }
];

const setTab = (v) => {
  filter.value = v;
  load();
};

const load = async () => {
  loading.value = true;
  try {
    const res = await sysadminOrders(store.user.id, 1, 30, filter.value);
    if (res.code === 200) {
      const data = res.data;
      list.value = data?.records || data?.list || data || [];
    }
  } finally {
    loading.value = false;
  }
};

const open = (id) => {
  uni.navigateTo({ url: `/pages/admin/order/detail?id=${id}` });
};

onShow(() => load());
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 16rpx;
}
.tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-bottom: 16rpx;
}
.tab {
  padding: 8rpx 16rpx;
  background: #fff;
  border-radius: 8rpx;
  font-size: 24rpx;
  color: #666;
}
.tab.on {
  background: #ff6b6b;
  color: #fff;
}
.card {
  background: #fff;
  padding: 20rpx;
  border-radius: 12rpx;
  margin-bottom: 12rpx;
}
.no {
  font-size: 28rpx;
  color: #333;
}
.st {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #888;
}
.empty {
  text-align: center;
  color: #999;
  margin-top: 80rpx;
}
</style>
