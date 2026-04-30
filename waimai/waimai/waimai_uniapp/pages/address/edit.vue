<template>
  <view class="edit-page">
    <view class="campus-tip">
      <text class="tip-text">收货地址固定为「黄冈师范学院」，请填写校内宿舍楼与宿舍号。</text>
    </view>

    <view class="form-wrap">
      <view class="form-item">
        <text class="form-label">收货人</text>
        <input v-model="form.name" class="form-input" placeholder="请输入收货人姓名" maxlength="20" />
      </view>
      <view class="form-item">
        <text class="form-label">手机号</text>
        <input v-model="form.phone" class="form-input" type="number" placeholder="请输入手机号" maxlength="11" />
      </view>

      <view class="form-item" @click="openDormPicker">
        <text class="form-label">宿舍楼</text>
        <view class="form-value-wrap">
          <text class="form-value" :class="{ placeholder: !selectedDormName }">
            {{ selectedDormName || '请选择宿舍楼（仅校内）' }}
          </text>
          <text class="form-arrow">&#8250;</text>
        </view>
      </view>

      <view class="loc-row">
        <button class="loc-btn" type="default" @click="handleGetLocation">获取定位</button>
        <text class="loc-hint">使用高德逆地理与周边 POI 解析位置，自动匹配宿舍楼名称</text>
      </view>

      <view class="form-item">
        <text class="form-label">宿舍号</text>
        <input v-model="roomNo" class="form-input" placeholder="例：301、B602" maxlength="20" />
      </view>

      <view class="form-item default-item">
        <text class="form-label">设为默认地址</text>
        <switch :checked="isDefault" color="#ff6b6b" @change="onDefaultChange" />
      </view>
    </view>

    <view class="btn-wrap">
      <button class="save-btn" :disabled="saving" @click="handleSave">
        {{ saving ? '保存中...' : '保存' }}
      </button>
    </view>

    <view v-if="dormPickerVisible" class="dorm-overlay" @click="closeDormPicker">
      <view class="picker-popup" @click.stop>
        <view class="picker-toolbar">
          <text class="picker-cancel" @click="closeDormPicker">取消</text>
          <text class="picker-title">选择宿舍楼</text>
          <text class="picker-confirm" @click="confirmDorm">确定</text>
        </view>
        <picker-view :value="dormPickerIndex" class="dorm-picker" @change="onDormPickerChange">
          <picker-view-column>
            <view v-for="(d, i) in dormBuildings" :key="i" class="picker-item">{{ d.name }}</view>
          </picker-view-column>
        </picker-view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { addAddress, updateAddress, getAddressList } from '../../api';
import { useStore } from '../../store';
import { regeoByLngLat } from '../../utils/amap';
import {
  DORM_BUILDINGS,
  matchDormNameFromAmapPayload,
  parseDetailToBuildingRoom,
  getDormLngLatFromDetail,
  findNearestDorm
} from '../../utils/dorms';

/** 与后端必填字段一致：固定为黄冈师范学院所在行政区 */
const FIXED_PROVINCE = '湖北省';
const FIXED_CITY = '黄冈市';
const FIXED_DISTRICT = '黄州区';

const store = useStore();
const isEdit = ref(false);
const addressId = ref(null);
const form = ref({ name: '', phone: '' });
const roomNo = ref('');
const selectedDormName = ref('');
const isDefault = ref(false);
const saving = ref(false);
const dormPickerVisible = ref(false);
const dormPickerIndex = ref([0]);

const dormBuildings = computed(() => DORM_BUILDINGS);

const onDefaultChange = (e) => {
  isDefault.value = e.detail.value;
};

onLoad(async (options) => {
  uni.setNavigationBarTitle({ title: options?.id ? '编辑地址' : '新增地址' });
  if (options?.id) {
    isEdit.value = true;
    addressId.value = Number(options.id);
    await loadAddressDetail();
  }
});

const loadAddressDetail = async () => {
  try {
    const userId = store.user?.id;
    const res = await getAddressList(userId);
    if (res.code === 200) {
      const list = res.data || [];
      const addr = list.find((a) => String(a.id) === String(addressId.value));
      if (addr) {
        form.value.name = addr.name || '';
        form.value.phone = addr.phone || '';
        isDefault.value = addr.isDefault === 1;
        const { building, room } = parseDetailToBuildingRoom(addr.detail || '');
        selectedDormName.value = building;
        roomNo.value = room;
      }
    }
  } catch (error) {
    console.error('加载地址详情失败:', error);
  }
};

const openDormPicker = () => {
  const idx = Math.max(
    0,
    DORM_BUILDINGS.findIndex((d) => d.name === selectedDormName.value)
  );
  dormPickerIndex.value = [idx < 0 ? 0 : idx];
  dormPickerVisible.value = true;
};

const closeDormPicker = () => {
  dormPickerVisible.value = false;
};

const onDormPickerChange = (e) => {
  dormPickerIndex.value = e.detail.value;
};

const confirmDorm = () => {
  const i = dormPickerIndex.value[0] || 0;
  const d = DORM_BUILDINGS[i];
  if (d) selectedDormName.value = d.name;
  closeDormPicker();
};

const handleGetLocation = () => {
  uni.authorize({
    scope: 'scope.userLocation',
    success: () => runGetLocation(),
    fail: () => {
      uni.showModal({
        title: '需要位置权限',
        content: '开启位置权限后，将通过高德地图解析并匹配宿舍楼。',
        confirmText: '去设置',
        success: (r) => {
          if (r.confirm) uni.openSetting();
        }
      });
    }
  });
};

const prettifyRegeoError = (e) => {
  const raw = String(e?.message || e?.errMsg || '').toUpperCase();
  if (raw.includes('USERKEY_PLAT_NOMATCH')) {
    return '高德服务配置异常（Key 与平台不匹配），已按定位匹配最近宿舍楼';
  }
  if (raw.includes('INVALID_USER_KEY')) {
    return '高德服务配置异常（Key 无效），已按定位匹配最近宿舍楼';
  }
  return '位置解析失败，已按定位匹配最近宿舍楼';
};

const runGetLocation = () => {
  uni.getLocation({
    type: 'gcj02',
    isHighAccuracy: true,
    success: async (res) => {
      const { latitude, longitude } = res;
      let geo = null;
      try {
        geo = await regeoByLngLat(longitude, latitude, { extensions: 'all', radius: 1200 });
      } catch (e) {
        // 逆地理失败不阻断：按原始定位匹配最近宿舍楼，避免“获取定位不可用”
        const nearest = findNearestDorm(latitude, longitude);
        if (nearest?.name) {
          selectedDormName.value = nearest.name;
          uni.showToast({
            title: prettifyRegeoError(e),
            icon: 'none',
            duration: 3200
          });
        } else {
          uni.showToast({
            title: '位置解析失败，请手动选择宿舍楼',
            icon: 'none',
            duration: 2800
          });
        }
        return;
      }
      const dormName = matchDormNameFromAmapPayload(geo);
      if (dormName) {
        selectedDormName.value = dormName;
        uni.showToast({ title: `宿舍楼：${dormName}`, icon: 'success' });
      } else {
        const nearest = findNearestDorm(latitude, longitude);
        if (nearest?.name) {
          selectedDormName.value = nearest.name;
          uni.showToast({
            title: `未识别宿舍楼，已匹配最近：${nearest.name}`,
            icon: 'none',
            duration: 3000
          });
        } else {
          uni.showToast({
            title: '未从高德结果中识别到宿舍楼，请手动选择',
            icon: 'none',
            duration: 2800
          });
        }
      }
    },
    fail: () => {
      uni.showToast({ title: '定位失败，请手动选择宿舍楼', icon: 'none' });
    }
  });
};

const validateForm = () => {
  if (!form.value.name.trim()) {
    uni.showToast({ title: '请输入收货人姓名', icon: 'none' });
    return false;
  }
  if (!/^1[3-9]\d{9}$/.test(String(form.value.phone).trim())) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' });
    return false;
  }
  if (!selectedDormName.value) {
    uni.showToast({ title: '请选择宿舍楼或使用「获取定位」', icon: 'none' });
    return false;
  }
  if (!roomNo.value.trim()) {
    uni.showToast({ title: '请输入宿舍号', icon: 'none' });
    return false;
  }
  return true;
};

const buildDetail = () => `${selectedDormName.value} ${roomNo.value.trim()}`.trim();

const handleSave = async () => {
  if (!validateForm()) return;
  saving.value = true;
  try {
    const detailStr = buildDetail();
    const dormGeo = getDormLngLatFromDetail(detailStr);
    const payload = {
      userId: store.user?.id,
      name: form.value.name.trim(),
      phone: String(form.value.phone).trim(),
      province: FIXED_PROVINCE,
      city: FIXED_CITY,
      district: FIXED_DISTRICT,
      detail: detailStr,
      postalCode: null,
      isDefault: isDefault.value ? 1 : 0,
      status: 1
    };
    if (dormGeo) {
      payload.latitude = dormGeo.lat;
      payload.longitude = dormGeo.lng;
    }
    let res;
    if (isEdit.value) {
      payload.id = addressId.value;
      res = await updateAddress(payload);
    } else {
      res = await addAddress(payload);
    }
    if (res.code === 200) {
      uni.showToast({ title: isEdit.value ? '修改成功' : '添加成功', icon: 'success' });
      setTimeout(() => uni.navigateBack(), 1500);
    }
  } catch (error) {
    uni.showToast({ title: '保存失败，请重试', icon: 'none' });
  } finally {
    saving.value = false;
  }
};
</script>

<style lang="scss" scoped>
.edit-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 40rpx;
}

.campus-tip {
  margin: 24rpx 24rpx 0;
  padding: 20rpx 24rpx;
  background: #fff7f5;
  border-radius: 12rpx;
  border: 1rpx solid #ffe0d8;
}

.tip-text {
  font-size: 24rpx;
  color: #c45c4a;
  line-height: 1.5;
}

.form-wrap {
  background-color: #fff;
  margin: 24rpx;
  border-radius: 16rpx;
  overflow: hidden;
}

.form-item {
  display: flex;
  align-items: center;
  padding: 28rpx 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
  &:last-child {
    border-bottom: none;
  }
  .form-label {
    width: 160rpx;
    font-size: 28rpx;
    color: #333;
    flex-shrink: 0;
  }
  .form-input {
    flex: 1;
    font-size: 28rpx;
    color: #333;
  }
  .form-value-wrap {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .form-value {
    font-size: 28rpx;
    color: #333;
    flex: 1;
    &.placeholder {
      color: #bbb;
    }
  }
  .form-arrow {
    font-size: 28rpx;
    color: #bbb;
    margin-left: 16rpx;
  }
  &.default-item .form-label {
    width: auto;
  }
}

.loc-row {
  padding: 16rpx 24rpx 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.loc-btn {
  width: 100%;
  height: 72rpx;
  line-height: 72rpx;
  font-size: 28rpx;
  color: #ff6b6b;
  background: #fff;
  border: 1rpx solid #ff6b6b;
  border-radius: 12rpx;
  margin: 0;
  &::after {
    border: none;
  }
}

.loc-hint {
  display: block;
  margin-top: 12rpx;
  font-size: 22rpx;
  color: #999;
  line-height: 1.4;
}

.btn-wrap {
  padding: 32rpx 24rpx;
  .save-btn {
    width: 100%;
    height: 88rpx;
    background-color: #ff6b6b;
    color: #fff;
    font-size: 30rpx;
    font-weight: 500;
    border-radius: 44rpx;
    border: none;
    display: flex;
    align-items: center;
    justify-content: center;
    line-height: 1;
    &:active {
      opacity: 0.85;
    }
    &::after {
      border: none;
    }
    &[disabled] {
      background-color: #ffc0c0;
    }
  }
}

.dorm-overlay {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  z-index: 999;
  display: flex;
  align-items: flex-end;
  justify-content: center;
}

.picker-popup {
  width: 100%;
  background-color: #fff;
  border-radius: 24rpx 24rpx 0 0;
  overflow: hidden;
}
.picker-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
  .picker-cancel {
    font-size: 28rpx;
    color: #999;
  }
  .picker-title {
    font-size: 30rpx;
    font-weight: 600;
    color: #333;
  }
  .picker-confirm {
    font-size: 28rpx;
    color: #ff6b6b;
    font-weight: 500;
  }
}
.dorm-picker {
  height: 400rpx;
}
.picker-item {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: #333;
}
</style>
