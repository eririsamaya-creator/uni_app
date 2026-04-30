<template>
  <view class="register-container">
    <!-- 自定义导航栏 -->
    <view class="register-header">
      <view class="register-header__back" @click="handleBack">
        <uni-icons type="back" size="24" color="#333"></uni-icons>
      </view>
      <view class="register-header__title">注册</view>
      <view class="register-header__right"></view>
    </view>
    
    <!-- 注册表单 -->
    <view class="register-form">
      <view class="form-item">
        <view class="form-item__label">用户名</view>
        <input 
          v-model="form.username" 
          type="text" 
          class="form-item__input" 
          placeholder="请输入用户名"
          placeholder-style="color: #999"
        />
      </view>
      
      <view class="form-item">
        <view class="form-item__label">密码</view>
        <input 
          v-model="form.password" 
          type="password" 
          class="form-item__input" 
          placeholder="请输入密码"
          placeholder-style="color: #999"
        />
      </view>
      
      <view class="form-item">
        <view class="form-item__label">确认密码</view>
        <input 
          v-model="form.confirmPassword" 
          type="password" 
          class="form-item__input" 
          placeholder="请确认密码"
          placeholder-style="color: #999"
        />
      </view>
      
      <view class="form-item">
        <view class="form-item__label">手机号</view>
        <input 
          v-model="form.phone" 
          type="number" 
          class="form-item__input" 
          placeholder="请输入手机号"
          placeholder-style="color: #999"
        />
      </view>
      
      <view class="form-item">
        <view class="form-item__label">用户角色</view>
        <view class="role-selector">
          <view 
            class="role-option" 
            :class="{ active: form.role === 'BUYER' }"
            @click="form.role = 'BUYER'"
          >
            <view class="role-label">普通用户</view>
          </view>
          <view 
            class="role-option" 
            :class="{ active: form.role === 'SELLER' }"
            @click="form.role = 'SELLER'"
          >
            <view class="role-label">商家</view>
          </view>
          <view 
            class="role-option" 
            :class="{ active: form.role === 'RIDER' }"
            @click="form.role = 'RIDER'"
          >
            <view class="role-label">骑手</view>
          </view>
        </view>
      </view>

      <view v-if="form.role === 'SELLER'" class="form-item">
        <view class="form-item__label">店铺位置<text class="req">*</text></view>
        <text class="loc-tip">请使用当前定位（须在校内）。系统将调用高德逆地理与周边 POI，优先将店铺坐标对齐到附近食堂，展示名称用于平台审核</text>
        <view class="loc-actions">
          <button class="loc-btn" type="default" @click="pickLocationGps">当前定位</button>
        </view>
        <view v-if="form.shopLatitude != null && form.shopAddress" class="loc-summary">
          <text class="loc-summary-label">当前位置：</text>{{ form.shopAddress }}
        </view>
      </view>
      
      <view v-if="form.role === 'BUYER'" class="form-item">
        <view class="form-item__label">口味偏好（多选）<text class="req">*</text></view>
        <view class="taste-selector">
          <view 
            v-for="taste in tasteOptions" 
            :key="taste"
            class="taste-option"
            :class="{ active: form.tastePreference.includes(taste) }"
            @click="selectTaste(taste)"
          >
            <view class="taste-label">{{ taste }}</view>
          </view>
        </view>
      </view>
      
      <view v-if="form.role === 'BUYER'" class="form-item">
        <view class="form-item__label">来自省份<text class="req">*</text></view>
        <view class="province-input-container">
          <input 
            v-model="form.hometown" 
            type="text" 
            class="form-item__input" 
            placeholder="请输入或选择省份" 
            placeholder-style="color: #999"
          />
          <view v-if="form.hometown && searchProvinces(form.hometown).length > 0 && !provinces.includes(form.hometown)" class="province-suggestions">
            <view 
              v-for="province in searchProvinces(form.hometown)" 
              :key="province"
              class="province-suggestion-item"
              @click="selectProvince(province)"
            >
              {{ province }}
            </view>
          </view>
        </view>
      </view>
      
      <view class="form-item">
        <view class="form-item__label">头像（可选）</view>
        <view class="avatar-uploader">
          <view class="avatar-preview" @click="chooseAvatar">
            <image v-if="form.avatar" :src="resolveAssetUrl(form.avatar)" class="avatar-image" />
            <view v-else class="avatar-placeholder">
              <text class="avatar-placeholder-text">点击上传</text>
            </view>
          </view>
        </view>
      </view>
      
      <button 
        class="register-btn" 
        :loading="loading" 
        :disabled="loading" 
        @click="handleRegister"
      >
        注册
      </button>
      
      <view class="register-footer">
        <text class="register-footer__login" @click="handleLogin">已有账号？去登录</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { register } from '../../api';
import { getApiBaseUrl, resolveAssetUrl } from '../../utils/config';
import { regeoByLngLat, pickNearestCanteenPoi } from '../../utils/amap';
import { isInsideCampus } from '../../utils/campus';

const loading = ref(false);
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  role: 'BUYER',
  avatar: '',
  tastePreference: [],
  hometown: '',
  shopLatitude: null,
  shopLongitude: null,
  shopAddress: ''
});

// 省份列表
const provinces = [
  '北京', '天津', '河北', '山西', '内蒙古',
  '辽宁', '吉林', '黑龙江', '上海', '江苏',
  '浙江', '安徽', '福建', '江西', '山东',
  '河南', '湖北', '湖南', '广东', '广西',
  '海南', '重庆', '四川', '贵州', '云南',
  '西藏', '陕西', '甘肃', '青海', '宁夏',
  '新疆', '香港', '澳门', '台湾'
];

// 口味列表
const tasteOptions = [
  '辣', '甜', '咸', '酸', '苦',
  '清淡', '浓郁', '麻', '鲜', '香'
];

// 搜索省份
const searchProvinces = (keyword) => {
  if (!keyword) return [];
  // 过滤省份，确保不重复
  const filtered = provinces.filter(province => province.includes(keyword));
  // 去重
  return [...new Set(filtered)];
};

// 选中省份
const selectProvince = (province) => {
  form.hometown = province;
  // 选择省份后，推荐列表会自动隐藏，因为form.hometown已经是完整的省份名称
};

// 选中口味
const selectTaste = (taste) => {
  const index = form.tastePreference.indexOf(taste);
  if (index > -1) {
    // 已存在则移除
    form.tastePreference.splice(index, 1);
  } else {
    // 不存在则添加
    form.tastePreference.push(taste);
  }
};

const CAMPUS_REGISTER_MSG = '当前位置不在黄冈师范学院内，无法注册商家';

const applyLocationFromGps = async (longitude, latitude) => {
  if (!isInsideCampus(latitude, longitude)) {
    form.shopLongitude = null;
    form.shopLatitude = null;
    form.shopAddress = '';
    uni.showToast({ title: CAMPUS_REGISTER_MSG, icon: 'none' });
    return false;
  }
  try {
    const geo = await regeoByLngLat(longitude, latitude, { extensions: 'all', radius: 1500 });
    const poi = pickNearestCanteenPoi(geo.pois || [], longitude, latitude);
    if (poi && isInsideCampus(poi.lat, poi.lng)) {
      form.shopLongitude = poi.lng;
      form.shopLatitude = poi.lat;
      form.shopAddress = (poi.label || '').trim() || (geo.formattedAddress || '').trim();
    } else {
      form.shopLongitude = longitude;
      form.shopLatitude = latitude;
      const comp = geo.component || {};
      const nameParts = [
        comp.neighborhood,
        comp.township,
        comp.district,
        comp.city,
        comp.province
      ].filter(Boolean);
      const formatted = (geo.formattedAddress || '').trim();
      form.shopAddress =
        formatted ||
        (nameParts.length ? nameParts.join('') : '') ||
        '黄冈师范学院（高德定位）';
    }
  } catch (e) {
    form.shopLongitude = longitude;
    form.shopLatitude = latitude;
    form.shopAddress = '黄冈师范学院（高德定位）';
    console.warn('逆地理失败', e);
  }
  return true;
};

const pickLocationGps = () => {
  uni.getLocation({
    type: 'gcj02',
    success: async (res) => {
      const ok = await applyLocationFromGps(res.longitude, res.latitude);
      if (ok) {
        const snapped = /食堂|餐厅|餐饮/.test(form.shopAddress || '');
        uni.showToast({
          title: snapped ? '已对齐高德附近的食堂/餐饮点' : '已获取位置（高德解析）',
          icon: 'success'
        });
      }
    },
    fail: () => {
      uni.showToast({ title: '定位失败，请检查权限', icon: 'none' });
    }
  });
};

// 处理注册
const handleRegister = async () => {
  // 表单验证
  if (!form.username) {
    uni.showToast({
      title: '请输入用户名',
      icon: 'none'
    });
    return;
  }
  if (!form.password) {
    uni.showToast({
      title: '请输入密码',
      icon: 'none'
    });
    return;
  }
  if (form.password !== form.confirmPassword) {
    uni.showToast({
      title: '两次输入的密码不一致',
      icon: 'none'
    });
    return;
  }
  if (!form.phone) {
    uni.showToast({
      title: '请输入手机号',
      icon: 'none'
    });
    return;
  }
  // 验证手机号是否为 11 位数字
  const phoneRegex = /^1[3-9]\d{9}$/;
  if (!phoneRegex.test(form.phone)) {
    uni.showToast({
      title: '请输入正确的 11 位手机号',
      icon: 'none'
    });
    return;
  }
  if (!form.role) {
    uni.showToast({
      title: '请选择用户角色',
      icon: 'none'
    });
    return;
  }
  if (form.role === 'BUYER') {
    if (!form.tastePreference || form.tastePreference.length === 0) {
      uni.showToast({
        title: '请至少选择一种口味偏好',
        icon: 'none'
      });
      return;
    }
    if (!form.hometown || !form.hometown.trim()) {
      uni.showToast({
        title: '请填写来自省份',
        icon: 'none'
      });
      return;
    }
    if (!provinces.includes(form.hometown)) {
      uni.showToast({
        title: '请选择有效的国内省份',
        icon: 'none'
      });
      return;
    }
  }
  if (form.role === 'SELLER') {
    if (form.shopLatitude == null || form.shopLongitude == null) {
      uni.showToast({
        title: '商家注册请完成店铺定位',
        icon: 'none'
      });
      return;
    }
    if (!isInsideCampus(form.shopLatitude, form.shopLongitude)) {
      uni.showToast({ title: CAMPUS_REGISTER_MSG, icon: 'none' });
      return;
    }
    if (!form.shopAddress || !form.shopAddress.trim()) {
      uni.showToast({
        title: '请重新获取定位以解析位置名称',
        icon: 'none'
      });
      return;
    }
  }
  // 显示加载
  loading.value = true;
  
  try {
    // 调用注册 API
    const payload = {
      username: form.username,
      password: form.password,
      phone: form.phone,
      role: form.role,
      avatar: form.avatar,
      tastePreference:
        form.role === 'BUYER' && form.tastePreference && form.tastePreference.length
          ? form.tastePreference.join(',')
          : '',
      hometown: form.role === 'BUYER' ? form.hometown : ''
    };
    if (form.role === 'SELLER') {
      payload.shopLatitude = form.shopLatitude;
      payload.shopLongitude = form.shopLongitude;
      payload.shopAddress = form.shopAddress || '';
    }
    const response = await register(payload);
    
    // 检查响应是否成功
    if (!response || response.code !== 200) {
      throw new Error(response.message || '注册失败');
    }
    
    const pendingStaff = form.role === 'SELLER' || form.role === 'RIDER';
    uni.showToast({
      title: pendingStaff ? '已提交，管理员审核通过后即可登录' : '注册成功',
      icon: 'success'
    });
    
    // 跳转到登录页面
    setTimeout(() => {
      uni.navigateTo({
        url: '/pages/auth/login'
      });
    }, pendingStaff ? 2000 : 1500);
  } catch (error) {
    console.error('注册失败:', error);
    const msg = error?.message || error?.msg || (typeof error === 'string' ? error : '') || '注册失败，请重试';
    uni.showToast({
      title: msg,
      icon: 'none'
    });
  } finally {
    // 隐藏加载
    loading.value = false;
  }
};

// 处理返回
const handleBack = () => {
  uni.navigateBack();
};

// 处理登录
const handleLogin = () => {
  uni.navigateTo({
    url: '/pages/auth/login'
  });
};

// 选择头像
const chooseAvatar = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      // 上传图片到服务器
      uni.uploadFile({
        url: `${getApiBaseUrl()}/upload/avatar`,
        filePath: res.tempFilePaths[0],
        name: 'file',
        success: (uploadRes) => {
          try {
            const result = JSON.parse(uploadRes.data);
            if (result.code === 200) {
              form.avatar = result.data;
              uni.showToast({
                title: '上传成功',
                icon: 'success'
              });
            } else {
              uni.showToast({
                title: '上传失败: ' + result.message,
                icon: 'none'
              });
            }
          } catch (error) {
            console.error('解析上传结果失败:', error);
            uni.showToast({
              title: '上传失败，请重试',
              icon: 'none'
            });
          }
        },
        fail: (err) => {
          console.error('上传头像失败:', err);
          uni.showToast({
            title: '上传失败，请重试',
            icon: 'none'
          });
        }
      });
    },
    fail: (err) => {
      console.error('选择头像失败:', err);
    }
  });
};
</script>

<style lang="scss" scoped>
.register-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 0 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.register-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding-top: 40rpx;
  margin-bottom: 60rpx;
  width: 100%;
  
  &__back {
    width: 88rpx;
    height: 88rpx;
    display: flex;
    align-items: center;
    justify-content: flex-start;
  }
  
  &__title {
    flex: 1;
    text-align: center;
    font-size: 32rpx;
    font-weight: 600;
    color: #333;
  }
  
  &__right {
    width: 88rpx;
  }
}

.register-form {
  background-color: #fff;
  border-radius: 24rpx;
  padding: 60rpx 40rpx;
  box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 600rpx;
}

.form-item {
  margin-bottom: 40rpx;
  
  &__label {
    font-size: 28rpx;
    color: #666;
    margin-bottom: 16rpx;
  }
  
  &__input {
    width: 100%;
    height: 88rpx;
    border: 2rpx solid #e5e5e5;
    border-radius: 16rpx;
    padding: 0 24rpx;
    font-size: 28rpx;
    color: #333;
    background-color: #f9f9f9;
    box-sizing: border-box;
  }
}

.register-btn {
  width: 100%;
  height: 88rpx;
  background-color: #ff6b6b;
  color: #fff;
  font-size: 32rpx;
  font-weight: 600;
  border-radius: 16rpx;
  margin-top: 60rpx;
  margin-bottom: 40rpx;
}

.register-footer {
  text-align: center;
  font-size: 28rpx;
  
  &__login {
    color: #ff6b6b;
  }
}

.role-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
  margin-top: 20rpx;
}

.role-option {
  flex: 1;
  min-width: 28%;
  height: 88rpx;
  border: 2rpx solid #e5e5e5;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f9f9f9;
  transition: all 0.3s ease;
  
  &.active {
    border-color: #ff6b6b;
    background-color: rgba(255, 107, 107, 0.1);
  }
  
  .role-label {
    font-size: 28rpx;
    color: #333;
  }
  
  &.active .role-label {
    color: #ff6b6b;
    font-weight: 500;
  }
}

.req {
  color: #ff4d4f;
}
.req-tip {
  font-size: 22rpx;
  color: #999;
  font-weight: normal;
}
.loc-tip {
  display: block;
  font-size: 24rpx;
  color: #999;
  margin-bottom: 16rpx;
}
.loc-actions {
  display: flex;
  gap: 20rpx;
}
.loc-btn {
  width: 100%;
  font-size: 26rpx;
}
.loc-summary-label {
  font-weight: 500;
  margin-right: 8rpx;
}
.loc-summary {
  margin-top: 16rpx;
  font-size: 24rpx;
  color: #333;
  line-height: 1.5;
}

.taste-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
  margin-top: 20rpx;
}

.taste-option {
  padding: 20rpx 30rpx;
  border: 2rpx solid #e5e5e5;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f9f9f9;
  transition: all 0.3s ease;
  
  &.active {
    border-color: #ff6b6b;
    background-color: rgba(255, 107, 107, 0.1);
  }
  
  .taste-label {
    font-size: 24rpx;
    color: #333;
  }
  
  &.active .taste-label {
    color: #ff6b6b;
    font-weight: 500;
  }
}

.province-input-container {
  position: relative;
  margin-top: 20rpx;
}

.province-suggestions {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background-color: #fff;
  border: 2rpx solid #e5e5e5;
  border-radius: 16rpx;
  margin-top: 10rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
  z-index: 100;
}

.province-suggestion-item {
  padding: 20rpx 24rpx;
  font-size: 28rpx;
  color: #333;
  transition: background-color 0.3s ease;
  
  &:hover {
    background-color: #f5f5f5;
  }
}

.avatar-uploader {
  margin-top: 20rpx;
}

.avatar-preview {
  width: 200rpx;
  height: 200rpx;
  border: 2rpx solid #e5e5e5;
  border-radius: 100rpx;
  overflow: hidden;
  cursor: pointer;
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f9f9f9;
  border: 2rpx dashed #e5e5e5;
  border-radius: 100rpx;
}

.avatar-placeholder-text {
  font-size: 24rpx;
  color: #999;
}
</style>