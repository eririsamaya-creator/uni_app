<template>
  <view class="page">
    <view class="title">系统管理</view>
    <text class="sub">默认管理员账号见项目说明（用户名 sysadmin）</text>
    <view class="quick-actions">
      <button class="quick-btn" @click="go('/pages/sysadmin/users')">用户管理</button>
    </view>
    <view class="grid">
      <view class="card" @click="go('/pages/sysadmin/user-audit')">
        <text class="card-t">商家与骑手审核</text>
        <text class="card-d">按类型审核待入驻账号</text>
      </view>
      <view class="card" @click="go('/pages/sysadmin/users')">
        <text class="card-t">用户管理</text>
        <text class="card-d">维护用户资料与状态</text>
      </view>
      <view class="card" @click="go('/pages/sysadmin/shops')">
        <text class="card-t">店铺审核</text>
        <text class="card-d">商家定位与资质</text>
      </view>
      <view class="card" @click="go('/pages/sysadmin/goods-audit')">
        <text class="card-t">商品审核</text>
        <text class="card-d">待审菜品/套餐</text>
      </view>
      <view class="card" @click="go('/pages/sysadmin/orders')">
        <text class="card-t">订单管理</text>
        <text class="card-d">全平台订单</text>
      </view>
      <view class="card" @click="go('/pages/sysadmin/feedbacks')">
        <text class="card-t">订单反馈</text>
        <text class="card-d">用户提交的配送与餐品问题</text>
      </view>
    </view>
  </view>
</template>

<script setup>
const go = (url) => {
  uni.navigateTo({ url });
};
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 32rpx;
  background: #f5f5f5;
}
.title {
  font-size: 40rpx;
  font-weight: 700;
  color: #333;
}
.sub {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #999;
}
.quick-actions {
  margin-top: 20rpx;
}
.quick-btn {
  height: 72rpx;
  line-height: 72rpx;
  border-radius: 999rpx;
  background: #1677ff;
  color: #fff;
  font-size: 28rpx;
}
.grid {
  margin-top: 40rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}
.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
}
.card-t {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}
.card-d {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #888;
}
</style>
