<template>
  <view class="shop-settings-page">
    <view class="header">
      <button class="back-btn" @click="goBack">
        <uni-icons type="back" size="22" color="#333"></uni-icons>
      </button>
      <text class="title">店铺设置</text>
      <view class="header-right-placeholder"></view>
    </view>

    <view class="card">
      <view class="row">
        <text class="label">店铺图片 *</text>
        <view class="value">
          <view class="image-wrap" @click="chooseImage">
            <image
              v-if="form.image"
              :key="form.image + '_' + imageRenderKey"
              :src="getImageUrl(form.image)"
              class="shop-image"
              mode="aspectFill"
            ></image>
            <view v-else class="image-placeholder">
              <uni-icons type="camera-filled" size="32" color="#999"></uni-icons>
              <text class="placeholder-text">点击上传</text>
            </view>
          </view>
        </view>
      </view>

      <view class="row">
        <text class="label">店铺名称 *</text>
        <view class="value">
          <input class="input" v-model="form.name" placeholder="请输入店铺名称" />
        </view>
      </view>

      <view class="row row-block">
        <text class="label">食堂/取餐点</text>
        <view class="value">
          <textarea
            class="textarea"
            v-model="form.canteenAddress"
            placeholder="填写食堂档口或取餐精确位置，骑手将按此取餐"
            maxlength="500"
          />
        </view>
      </view>

      <view class="hint">修改后点击下方“保存”才会生效</view>
    </view>

    <view class="bottom-save-bar">
      <button class="bottom-save-btn" :disabled="saving" @click="handleSave">
        {{ saving ? '保存中…' : '保存' }}
      </button>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { useStore } from '../../../store';
import { getShopSetting, updateShopSetting } from '../../../api';
import { getApiBaseUrl, resolveAssetUrl } from '../../../utils/config';

const store = useStore();
const saving = ref(false);
/** 选图后强制刷新 image 节点，避免部分端缓存旧图 */
const imageRenderKey = ref(0);

const form = reactive({
  id: null,
  sellerId: null,
  name: '',
  image: '',
  description: '',
  canteenAddress: '',
  status: 1
});

const getImageUrl = (imagePath) => {
  if (!imagePath) return '';
  return resolveAssetUrl(imagePath);
};

const loadData = async () => {
  const sellerId = store.user?.id;
  if (!sellerId) return;
  try {
    const res = await getShopSetting(sellerId);
    if (res.code === 200 && res.data) {
      form.id = res.data.id || null;
      form.sellerId = res.data.sellerId || sellerId;
      form.name = res.data.name || '';
      form.image = res.data.image || '';
      form.description = res.data.description || '';
      form.canteenAddress = res.data.canteenAddress || '';
      form.status = res.data.status ?? 1;
    } else {
      form.id = null;
      form.sellerId = sellerId;
    }
  } catch (e) {
    uni.showToast({ title: '加载店铺设置失败', icon: 'none' });
  }
};

onShow(() => {
  loadData();
});

const parseUploadResponse = (uploadRes) => {
  if (uploadRes.statusCode !== 200) {
    return { ok: false, message: `上传失败(${uploadRes.statusCode})` };
  }
  const raw = uploadRes.data;
  let data;
  try {
    data = typeof raw === 'string' ? JSON.parse(raw) : raw;
  } catch (e) {
    return { ok: false, message: '服务器响应异常' };
  }
  if (data && data.code === 200 && data.data) {
    return { ok: true, path: data.data };
  }
  return { ok: false, message: data?.message || '上传失败' };
};

const chooseImage = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const tempFilePath = res.tempFilePaths[0];
      uni.showLoading({ title: '上传中…' });
      uni.uploadFile({
        url: `${getApiBaseUrl()}/upload/shop`,
        filePath: tempFilePath,
        name: 'file',
        success: (uploadRes) => {
          uni.hideLoading();
          const parsed = parseUploadResponse(uploadRes);
          if (parsed.ok) {
            form.image = parsed.path;
            imageRenderKey.value += 1;
            uni.showToast({ title: '上传成功，请保存', icon: 'none' });
          } else {
            uni.showToast({ title: parsed.message, icon: 'none' });
          }
        },
        fail: (err) => {
          uni.hideLoading();
          const msg = err?.errMsg || '上传失败';
          uni.showToast({ title: msg.includes('fail') ? '网络异常，请检查与电脑是否同网' : msg, icon: 'none' });
        }
      });
    }
  });
};

const handleSave = async () => {
  const sellerId = store.user?.id;
  if (!sellerId) {
    uni.showToast({ title: '请先登录', icon: 'none' });
    return;
  }
  if (!form.name.trim()) {
    uni.showToast({ title: '请输入店铺名称', icon: 'none' });
    return;
  }
  if (!form.image) {
    uni.showToast({ title: '请上传店铺图片', icon: 'none' });
    return;
  }

  saving.value = true;
  try {
    const payload = {
      id: form.id,
      sellerId: sellerId,
      name: form.name.trim(),
      image: form.image,
      description: form.description || '',
      canteenAddress: (form.canteenAddress || '').trim(),
      status: form.status ?? 1,
      updateUser: sellerId
    };
    const res = await updateShopSetting(payload);
    if (res.code === 200) {
      const msg = res.message && res.message !== '成功' ? res.message : '';
      if (msg && (msg.includes('平台审核') || msg.includes('审核'))) {
        uni.showModal({
          title: '已提交审核',
          content: msg,
          showCancel: false
        });
      } else {
        uni.showToast({ title: '保存成功', icon: 'success' });
      }
    } else {
      uni.showToast({ title: res.message || '保存失败', icon: 'none' });
    }
  } catch (e) {
    const m = e?.message || '';
    if (m && (m.includes('平台审核') || m.includes('审核'))) {
      uni.showModal({ title: '已提交审核', content: m, showCancel: false });
    } else {
      uni.showToast({ title: '保存失败', icon: 'none' });
    }
  } finally {
    saving.value = false;
  }
};

const goBack = () => {
  uni.navigateBack();
};
</script>

<style lang="scss" scoped>
.shop-settings-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: calc(140rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  padding-top: calc(var(--status-bar-height) + 12rpx);
  padding-right: 20rpx;
  padding-bottom: 16rpx;
  padding-left: 20rpx;
  min-height: 120rpx;
  box-sizing: border-box;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 10;
}
.back-btn {
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  padding: 0;
}
.title {
  flex: 1;
  text-align: center;
  font-size: 36rpx;
  color: #333;
  font-weight: 700;
}

.header-right-placeholder {
  width: 72rpx;
  height: 72rpx;
}
.card {
  margin: 24rpx;
  background: #fff;
  border-radius: 18rpx;
  padding: 24rpx;
}
.row {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  margin-bottom: 26rpx;
}
.label {
  font-size: 28rpx;
  color: #333;
  font-weight: 600;
}
.value { width: 100%; }
.image-wrap {
  width: 220rpx;
  height: 220rpx;
  border-radius: 14rpx;
  border: 1rpx dashed #e0e0e0;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}
.shop-image { width: 100%; height: 100%; }
.image-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
}
.placeholder-text { font-size: 24rpx; color: #999; }
.input {
  width: 100%;
  height: 80rpx;
  border: 1rpx solid #e0e0e0;
  border-radius: 12rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  color: #333;
  box-sizing: border-box;
}
.textarea {
  width: 100%;
  min-height: 160rpx;
  border: 1rpx solid #e0e0e0;
  border-radius: 12rpx;
  padding: 16rpx 20rpx;
  font-size: 28rpx;
  color: #333;
  box-sizing: border-box;
}
.hint { margin-top: 12rpx; font-size: 24rpx; color: #999; }

.bottom-save-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 16rpx 24rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.96);
  border-top: 1rpx solid #f0f0f0;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
  z-index: 20;
}

.bottom-save-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  border-radius: 44rpx;
  background: linear-gradient(135deg, #ff8a7a 0%, #ff6b6b 100%);
  color: #fff;
  font-size: 32rpx;
  font-weight: 600;
  border: none;
}

.bottom-save-btn[disabled] {
  opacity: 0.75;
}
</style>
