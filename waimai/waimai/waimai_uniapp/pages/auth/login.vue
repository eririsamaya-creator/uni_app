<template>
  <view class="login-container">
    <!-- 自定义导航栏 -->
    <view class="login-header">
      <view class="login-header__title">登录</view>
    </view>
    
    <!-- 登录表单 -->
    <view class="login-form">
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
      
      <button 
        class="login-btn" 
        :loading="loading" 
        :disabled="loading" 
        @click="handleLogin"
      >
        登录
      </button>
      
      <view class="login-footer">
        <text class="login-footer__register" @click="handleRegister">注册新账号</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { login } from '../../api';
import { useStore } from '../../store';

const store = useStore();
const loading = ref(false);
const form = reactive({
  username: '',
  password: ''
});

// 处理登录
const handleLogin = async () => {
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
  
  // 显示加载
  loading.value = true;
  
  try {
    // 调用登录API
    const response = await login(form.username, form.password);
    
    // 检查响应是否成功
    if (!response || response.code !== 200) {
      throw new Error(response.message || '登录失败');
    }
    
    const userInfo = response.data;
    const rawId = userInfo.id;
    const numericId =
      rawId !== undefined && rawId !== null && rawId !== ''
        ? Number(rawId)
        : null;
    if (numericId == null || Number.isNaN(numericId)) {
      throw new Error('登录返回数据异常，请重试');
    }

    const processedUserInfo = {
      id: numericId,
      username: userInfo.username || '',
      nickname: userInfo.nickname || userInfo.username || '用户',
      phone: userInfo.phone || '',
      avatar: userInfo.avatar || '',
      role: userInfo.role || 'BUYER'
    };
    
    // 保存用户信息
    store.setUser(processedUserInfo);
    
    // 根据用户角色跳转到不同页面
    if (userInfo.role === 'SELLER') {
      uni.navigateTo({
        url: '/pages/admin/index'
      });
    } else if (userInfo.role === 'ADMIN') {
      uni.navigateTo({
        url: '/pages/admin/index'
      });
    } else if (userInfo.role === 'RIDER') {
      uni.navigateTo({
        url: '/pages/rider/index'
      });
    } else {
      uni.switchTab({
        url: '/pages/index/index'
      });
    }
  } catch (error) {
    console.error('登录失败:', error);
    const msg =
      error?.message || error?.msg || (typeof error === 'string' ? error : '') || '登录失败，请检查用户名和密码';
    uni.showToast({
      title: msg,
      icon: 'none'
    });
  } finally {
    // 隐藏加载
    loading.value = false;
  }
};

// 处理注册
const handleRegister = () => {
  uni.navigateTo({
    url: '/pages/auth/register'
  });
};
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 0 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.login-header {
  padding: 120rpx 0 80rpx;
  text-align: center;
  width: 100%;
  
  &__title {
    font-size: 48rpx;
    font-weight: 600;
    color: #333;
  }
}

.login-form {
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

.login-btn {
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

.login-footer {
  display: flex;
  justify-content: flex-start;
  font-size: 28rpx;

  &__register {
    color: #ff6b6b;
  }
}
</style>