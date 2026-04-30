<template>
  <view class="page">
    <view class="bar">
      <text :class="{ on: tab === 'pool' }" @click="tab = 'pool'">待接单</text>
      <text :class="{ on: tab === 'mine' }" @click="tab = 'mine'">我的配送</text>
    </view>

    <view v-if="tab === 'pool'" class="list">
      <view v-for="o in pool" :key="o.id" class="card" @click="openDetail(o)">
        <text class="no">{{ o.orderNumber }}</text>
        <text class="amt">¥{{ o.amount }} · 点击查看详情</text>
        <button class="go" @click.stop="accept(o)">接单</button>
      </view>
      <view v-if="!pool.length" class="empty">暂无待接订单</view>
    </view>

    <view v-else class="list">
      <view v-for="o in mine" :key="o.id" class="card" @click="openDetail(o)">
        <text class="no">{{ o.orderNumber }}</text>
        <text class="meta">实付 ¥{{ o.amount }} · 点击查看详情</text>
        <button v-if="o.status === 2 || o.status === 6" class="go" @click.stop="deliver(o)">确认送达</button>
      </view>
      <view v-if="!mine.length" class="empty">暂无配送中订单</view>
    </view>

    <text class="tip">定位将定期上报，用于调度（需授权位置信息）</text>
  </view>
</template>

<script setup>
import { ref, watch } from 'vue';
import { onShow, onHide, onUnload } from '@dcloudio/uni-app';
import {
  getRiderAvailableOrders,
  getRiderMyOrders,
  riderAcceptOrder,
  riderDeliverOrder,
  riderReportLocation
} from '../../api';
import { useStore } from '../../store';

const store = useStore();
const tab = ref('pool');
const pool = ref([]);
const mine = ref([]);
let locTimer = null;

const reportLoc = () => {
  uni.getLocation({
    type: 'gcj02',
    success: async (res) => {
      try {
        await riderReportLocation(store.user.id, res.latitude, res.longitude);
      } catch (e) {
        /* ignore */
      }
    },
    fail: () => {}
  });
};

const loadPool = async () => {
  if (store.user?.id == null) return;
  try {
    const r = await getRiderAvailableOrders(store.user.id, 1, 20);
    if (r.code === 200) {
      const d = r.data;
      pool.value = d?.records || d?.list || [];
    }
  } catch {
    pool.value = [];
  }
};

const loadMine = async () => {
  if (store.user?.id == null) return;
  try {
    const r = await getRiderMyOrders(store.user.id, 1, 20);
    if (r.code === 200) {
      const d = r.data;
      mine.value = d?.records || d?.list || [];
    }
  } catch {
    mine.value = [];
  }
};

const refresh = () => {
  if (tab.value === 'pool') loadPool();
  else loadMine();
};

const accept = async (o) => {
  try {
    const r = await riderAcceptOrder(o.id, store.user.id);
    if (r.code === 200) {
      uni.showToast({ title: '接单成功', icon: 'success' });
      loadPool();
      loadMine();
    }
  } catch {
    /* request 已 toast */
  }
};

const deliver = async (o) => {
  try {
    const r = await riderDeliverOrder(o.id, store.user.id);
    if (r.code === 200) {
      uni.showToast({ title: '已标记送达', icon: 'success' });
      loadMine();
    }
  } catch {
    /* request 已 toast */
  }
};

const openDetail = (o) => {
  if (!o?.id) return;
  uni.navigateTo({ url: `/pages/rider/order-detail?id=${o.id}` });
};

watch(tab, () => refresh());

onShow(() => {
  refresh();
  reportLoc();
  if (locTimer) clearInterval(locTimer);
  locTimer = setInterval(reportLoc, 15000);
});

onHide(() => {
  if (locTimer) {
    clearInterval(locTimer);
    locTimer = null;
  }
});

onUnload(() => {
  if (locTimer) {
    clearInterval(locTimer);
    locTimer = null;
  }
});
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 40rpx;
}
.bar {
  display: flex;
  background: #fff;
  padding: 20rpx;
  gap: 40rpx;
}
.bar text {
  font-size: 30rpx;
  color: #888;
}
.bar text.on {
  color: #ff6b6b;
  font-weight: 700;
  border-bottom: 4rpx solid #ff6b6b;
}
.list {
  padding: 20rpx;
}
.card {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}
.no {
  font-size: 28rpx;
  color: #333;
}
.amt,
.meta {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #666;
}
.go {
  margin-top: 16rpx;
  background: linear-gradient(135deg, #ff8a7a, #ff6b6b);
  color: #fff;
  font-size: 28rpx;
}
.empty {
  text-align: center;
  color: #999;
  margin-top: 80rpx;
}
.tip {
  display: block;
  text-align: center;
  font-size: 22rpx;
  color: #aaa;
  margin-top: 24rpx;
  padding: 0 24rpx;
}
</style>
