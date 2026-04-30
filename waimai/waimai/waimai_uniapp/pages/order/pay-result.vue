<template>
  <view class="page">
    <view v-if="loading" class="state">正在确认支付…</view>
    <view v-else-if="error" class="state err">{{ error }}</view>
    <view v-else class="ok">
      <text class="icon">✓</text>
      <text class="title">支付完成</text>
      <text class="amt">¥{{ displayAmount }}</text>
      <text class="hint">订单已提交，骑手将尽快为您配送</text>
      <button class="btn" @click="goOrders">查看订单</button>
      <button class="btn ghost" @click="goHome">返回首页</button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { payOrder } from '../../api';
import { useStore } from '../../store';

const store = useStore();
const loading = ref(true);
const error = ref('');
const paidAmount = ref('');

const displayAmount = computed(() => {
  const n = Number(paidAmount.value);
  return Number.isFinite(n) ? n.toFixed(2) : paidAmount.value || '0.00';
});

onLoad(async (options) => {
  const oid = options?.orderId;
  const amt = options?.amount != null ? decodeURIComponent(String(options.amount)) : '';
  paidAmount.value = amt;
  if (!oid || !store.user?.id) {
    error.value = '参数错误或未登录';
    loading.value = false;
    return;
  }
  try {
    const res = await payOrder(Number(oid), store.user.id);
    if (res.code === 200 && res.data?.amount != null) {
      paidAmount.value = String(res.data.amount);
    } else if (res.code !== 200) {
      throw new Error(res.message || '支付失败');
    }
  } catch (e) {
    error.value = e?.message || '支付失败';
  } finally {
    loading.value = false;
  }
});

const goOrders = () => {
  uni.redirectTo({ url: '/pages/order/list' });
};

const goHome = () => {
  uni.switchTab({ url: '/pages/index/index' });
};
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 60rpx 40rpx;
}
.state {
  text-align: center;
  font-size: 30rpx;
  color: #666;
  padding-top: 120rpx;
}
.err {
  color: #ff4d4f;
}
.ok {
  background: #fff;
  border-radius: 24rpx;
  padding: 60rpx 40rpx;
  text-align: center;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.06);
}
.icon {
  display: block;
  font-size: 88rpx;
  color: #52c41a;
  margin-bottom: 24rpx;
}
.title {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
  color: #333;
}
.amt {
  display: block;
  margin-top: 24rpx;
  font-size: 56rpx;
  font-weight: 700;
  color: #ff6b6b;
}
.hint {
  display: block;
  margin-top: 20rpx;
  font-size: 26rpx;
  color: #999;
}
.btn {
  margin-top: 48rpx;
  background: linear-gradient(135deg, #ff8a7a, #ff6b6b);
  color: #fff;
  font-size: 30rpx;
}
.btn.ghost {
  margin-top: 24rpx;
  background: #fff;
  color: #ff6b6b;
  border: 1rpx solid #ffccc7;
}
</style>
