<template>
  <view class="page">
    <view class="bar">
      <input v-model="keyword" class="search" placeholder="搜索店铺名/商家ID" />
    </view>

    <view v-for="s in filtered" :key="s.shopId" class="card">
      <image v-if="s.shopImage" class="cover" :src="img(s.shopImage)" mode="aspectFill" />
      <text class="title">{{ s.shopName || '未命名店铺' }}</text>
      <text class="meta">商家ID：{{ s.sellerId }}</text>

      <view class="sec">
        <text class="sec-t">商品（菜品）</text>
        <view v-for="d in s.dishes || []" :key="'d'+d.id" class="line">
          <text class="nm link" @click="goDish(d.id, s.sellerId)">{{ d.name }}</text>
          <text class="st">{{ reviewLabel(d.reviewStatus) }}</text>
          <button
            v-if="d.reviewStatus !== 2"
            class="btn no"
            size="mini"
            @click="rejectDish(d.id)"
          >置为不通过</button>
        </view>
      </view>

      <view class="sec">
        <text class="sec-t">商品（套餐）</text>
        <view v-for="m in s.setmeals || []" :key="'m'+m.id" class="line">
          <text class="nm link" @click="goSetmeal(m.id, s.sellerId)">{{ m.name }}</text>
          <text class="st">{{ reviewLabel(m.reviewStatus) }}</text>
          <button
            v-if="m.reviewStatus !== 2"
            class="btn no"
            size="mini"
            @click="rejectSetmeal(m.id)"
          >置为不通过</button>
        </view>
      </view>

      <view class="sec">
        <text class="sec-t">分类</text>
        <view v-for="c in s.categories || []" :key="'c'+c.id" class="line">
          <text class="nm">{{ c.name }}</text>
          <text class="st">{{ reviewLabel(c.reviewStatus) }}</text>
          <button
            v-if="c.reviewStatus !== 2"
            class="btn no"
            size="mini"
            @click="rejectCategory(c.id)"
          >置为不通过</button>
        </view>
      </view>

      <view class="sec">
        <text class="sec-t">排序分类</text>
        <view v-for="sc in s.sortCategories || []" :key="'sc'+sc.id" class="line">
          <text class="nm">{{ sc.name }}</text>
          <text class="st">{{ reviewLabel(sc.reviewStatus) }}</text>
          <button
            v-if="sc.reviewStatus !== 2"
            class="btn no"
            size="mini"
            @click="rejectSortCategory(sc.id)"
          >置为不通过</button>
        </view>
      </view>
    </view>

    <view v-if="!filtered.length && !loading" class="empty">暂无店铺数据</view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import {
  sysadminManageShops,
  sysadminAuditDish,
  sysadminAuditSetmeal,
  sysadminAuditCategory,
  sysadminAuditSortCategory
} from '../../api';
import { useStore } from '../../store';
import { promptRejectReason } from '../../utils/adminRejectReason';
import { resolveAssetUrl } from '../../utils/config';

const store = useStore();
const loading = ref(false);
const list = ref([]);
const keyword = ref('');
const img = (p) => resolveAssetUrl(p);

const reviewLabel = (rs) => {
  if (rs === 1) return '已通过';
  if (rs === 2) return '未通过';
  return '审核中';
};

const filtered = computed(() => {
  const k = keyword.value.trim().toLowerCase();
  if (!k) return list.value;
  return list.value.filter((s) => {
    const name = String(s.shopName || '').toLowerCase();
    const sid = String(s.sellerId || '');
    return name.includes(k) || sid.includes(k);
  });
});

const load = async () => {
  if (!store.user?.id) return;
  loading.value = true;
  try {
    const r = await sysadminManageShops(store.user.id);
    if (r.code === 200) list.value = r.data || [];
  } catch {
    list.value = [];
  } finally {
    loading.value = false;
  }
};

const runReject = async (fn) => {
  const reason = await promptRejectReason();
  if (reason == null) return;
  const res = await fn(reason);
  if (res.code === 200) {
    uni.showToast({ title: '已置为不通过', icon: 'success' });
    await load();
  }
};

const rejectDish = async (id) =>
  runReject((reason) => sysadminAuditDish(id, store.user.id, 2, reason));
const rejectSetmeal = async (id) =>
  runReject((reason) => sysadminAuditSetmeal(id, store.user.id, 2, reason));
const rejectCategory = async (id) =>
  runReject((reason) => sysadminAuditCategory(id, store.user.id, 2, reason));
const rejectSortCategory = async (id) =>
  runReject((reason) => sysadminAuditSortCategory(id, store.user.id, 2, reason));

const goDish = (id, sellerId) => {
  if (!id || !sellerId) return;
  uni.navigateTo({ url: `/pages/sysadmin/goods-dish-detail?id=${id}&sellerId=${sellerId}` });
};

const goSetmeal = (id, sellerId) => {
  if (!id || !sellerId) return;
  uni.navigateTo({ url: `/pages/sysadmin/goods-setmeal-detail?id=${id}&sellerId=${sellerId}` });
};

onShow(() => load());
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f5f5; padding: 20rpx; }
.bar { margin-bottom: 14rpx; }
.search { background: #fff; border-radius: 12rpx; padding: 16rpx 18rpx; font-size: 26rpx; }
.card { background: #fff; border-radius: 12rpx; padding: 18rpx; margin-bottom: 14rpx; }
.cover { width: 100%; height: 220rpx; border-radius: 10rpx; background: #eee; margin-bottom: 10rpx; }
.title { display: block; font-size: 30rpx; font-weight: 700; color: #333; }
.meta { display: block; margin-top: 6rpx; font-size: 24rpx; color: #666; }
.sec { margin-top: 12rpx; padding-top: 12rpx; border-top: 1rpx solid #f0f0f0; }
.sec-t { display: block; font-size: 24rpx; color: #999; margin-bottom: 8rpx; }
.line { display: flex; align-items: center; gap: 10rpx; margin-top: 8rpx; }
.nm { flex: 1; font-size: 26rpx; color: #333; }
.nm.link { color: #1677ff; text-decoration: underline; }
.st { font-size: 24rpx; color: #888; }
.btn.no { background: #fff; color: #ff4d4f; border: 1rpx solid #ffccc7; }
.empty { text-align: center; color: #999; margin-top: 80rpx; }
</style>

