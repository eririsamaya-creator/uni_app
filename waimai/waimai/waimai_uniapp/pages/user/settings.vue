<template>
  <view class="page">
    <view class="avatar-section">
      <view class="avatar-wrap" @click="changeAvatar">
        <image v-if="form.avatar" :src="avatarFullUrl" class="avatar-img" mode="aspectFill"></image>
        <view v-else class="avatar-placeholder">
          <uni-icons type="camera-filled" size="32" color="#999"></uni-icons>
        </view>
        <view class="avatar-edit-icon">
          <uni-icons type="plus" size="12" color="#fff"></uni-icons>
        </view>
      </view>
      <text class="avatar-tip">点击更换头像</text>
    </view>

    <view class="form-card">
      <view class="form-item" @click="openUsernameModal">
        <text class="item-label">用户名</text>
        <view class="item-right">
          <text class="item-value">{{ form.username || '未设置' }}</text>
          <uni-icons type="right" size="14" color="#ccc"></uni-icons>
        </view>
      </view>

      <view class="form-item" @click="openProvinceModal">
        <text class="item-label">省份</text>
        <view class="item-right">
          <text class="item-value">{{ form.hometown || '未设置' }}</text>
          <uni-icons type="right" size="14" color="#ccc"></uni-icons>
        </view>
      </view>

      <view class="form-item" @click="openTasteModal">
        <text class="item-label">口味偏好</text>
        <view class="item-right">
          <text class="item-value">{{ tasteDisplayText || '未设置' }}</text>
          <uni-icons type="right" size="14" color="#ccc"></uni-icons>
        </view>
      </view>

      <view class="form-item" @click="showPasswordSection = !showPasswordSection">
        <text class="item-label">修改密码</text>
        <view class="item-right">
          <text class="item-value">{{ passwordConfirmed ? '已确认' : '未确认' }}</text>
          <uni-icons :type="showPasswordSection ? 'up' : 'right'" size="14" color="#ccc"></uni-icons>
        </view>
      </view>

      <view v-if="showPasswordSection" class="password-section">
        <view class="password-item">
          <text class="password-label">当前密码</text>
          <input v-model="pwdForm.oldPassword" type="password" class="password-input" placeholder="用于验证身份" @input="onPasswordInput" />
        </view>
        <view class="password-item">
          <text class="password-label">新密码</text>
          <input v-model="pwdForm.newPassword" type="password" class="password-input" placeholder="至少 6 位" @input="onPasswordInput" />
        </view>
        <view class="password-item">
          <text class="password-label">确认新密码</text>
          <input v-model="pwdForm.confirmPassword" type="password" class="password-input" placeholder="再次输入新密码" @input="onPasswordInput" />
        </view>
        <button class="confirm-change-btn" @click="confirmPasswordChange">确认</button>
        <text class="password-hint">确认后不会立即生效，需点击底部“保存修改”才会更新</text>
      </view>
    </view>

    <view class="btn-wrap">
      <button class="save-btn" :disabled="saving" @click="handleSave">
        {{ saving ? '保存中…' : '保存修改' }}
      </button>
    </view>

    <view v-if="showUsernameModalFlag" class="popup-mask popup-mask--center" @click="closeUsernameModal">
      <view class="popup-center-inner" @click.stop>
        <view class="modal-box">
          <text class="modal-title">修改用户名</text>
          <input class="modal-input" v-model="usernameForm.newUsername" placeholder="请输入新的用户名" />
          <view class="modal-btns">
            <button class="modal-btn cancel" @click="closeUsernameModal">取消</button>
            <button class="modal-btn confirm" @click="confirmUsernameEdit">确认</button>
          </view>
        </view>
      </view>
    </view>

    <view v-if="showTasteModal" class="popup-mask popup-mask--center" @click="showTasteModal = false">
      <view class="taste-modal" @click.stop>
        <view class="taste-modal__title">选择口味偏好（可多选）</view>
        <view class="taste-tags">
          <view
            v-for="t in tasteOptions"
            :key="t"
            :class="[tasteSelected.includes(t) ? 'taste-tag taste-tag--active' : 'taste-tag']"
            @click="toggleTaste(t)"
          >{{ t }}</view>
        </view>
        <view class="modal-btns">
          <button class="modal-btn cancel" @click="showTasteModal = false">取消</button>
          <button class="modal-btn confirm" @click="confirmTaste">确认</button>
        </view>
      </view>
    </view>

    <view v-if="showProvinceModal" class="popup-mask popup-mask--bottom" @click="showProvinceModal = false">
      <view class="picker-popup" @click.stop>
        <view class="picker-toolbar">
          <text class="picker-cancel" @click="showProvinceModal = false">取消</text>
          <text class="picker-title">选择省份</text>
          <text class="picker-confirm" @click="confirmProvince">确认</text>
        </view>
        <picker-view :value="[provinceIndex]" class="picker-view" @change="onProvinceChange">
          <picker-view-column>
            <view v-for="(h, i) in provinceOptions" :key="i" class="picker-item">{{ h }}</view>
          </picker-view-column>
        </picker-view>
      </view>
    </view>

    <view v-if="showVerifyModal" class="popup-mask popup-mask--center" @click="closeVerifyModal">
      <view class="popup-center-inner" @click.stop>
        <view class="modal-box">
          <text class="modal-title">验证当前密码</text>
          <input class="modal-input" v-model="verifyForm.password" type="password" placeholder="请输入当前密码" />
          <view class="modal-btns">
            <button class="modal-btn cancel" @click="closeVerifyModal">取消</button>
            <button class="modal-btn confirm" @click="confirmVerifyPassword">确认</button>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { getUserInfo, updateUserProfile, changePassword, updateUsername, login } from '../../api';
import { useStore } from '../../store';
import { getApiBaseUrl, resolveAssetUrl } from '../../utils/config';

const store = useStore();
const saving = ref(false);

const form = reactive({
  id: store.user?.id || null,
  username: store.user?.username || '',
  nickname: store.user?.nickname || '',
  avatar: store.user?.avatar || '',
  tastePreference: store.user?.tastePreference || '',
  hometown: store.user?.hometown || '',
  phone: store.user?.phone || '',
  address: store.user?.address || ''
});

const original = reactive({
  username: store.user?.username || '',
  nickname: store.user?.nickname || '',
  avatar: store.user?.avatar || '',
  tastePreference: store.user?.tastePreference || '',
  hometown: store.user?.hometown || '',
  phone: store.user?.phone || '',
  address: store.user?.address || ''
});

const showUsernameModalFlag = ref(false);
const showTasteModal = ref(false);
const showProvinceModal = ref(false);
const showPasswordSection = ref(false);
const showVerifyModal = ref(false);

const usernameForm = reactive({ newUsername: '' });
const verifyForm = reactive({ password: '' });
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' });
const passwordConfirmed = ref(false);
const passwordToUpdate = reactive({ oldPassword: '', newPassword: '' });
const passwordFieldsFilled = computed(() => {
  return !!(pwdForm.oldPassword || pwdForm.newPassword || pwdForm.confirmPassword);
});

const tasteOptions = ['不辣', '微辣', '中辣', '重辣', '清淡', '甜', '酸', '苦', '麻', '原味'];
const tasteSelected = ref([]);

const provinceOptions = [
  '北京市', '天津市', '上海市', '重庆市',
  '河北省', '山西省', '辽宁省', '吉林省', '黑龙江省',
  '江苏省', '浙江省', '安徽省', '福建省', '江西省', '山东省',
  '河南省', '湖北省', '湖南省', '广东省', '海南省',
  '四川省', '贵州省', '云南省', '陕西省', '甘肃省', '青海省', '台湾省',
  '内蒙古自治区', '广西壮族自治区', '西藏自治区', '宁夏回族自治区', '新疆维吾尔自治区',
  '香港特别行政区', '澳门特别行政区'
];
const provinceIndex = ref(0);

const avatarFullUrl = computed(() => {
  const a = String(form.avatar || '');
  if (!a) return '';
  return resolveAssetUrl(a);
});

const tasteDisplayText = computed(() => {
  if (!form.tastePreference) return '';
  const arr = String(form.tastePreference)
    .split(',')
    .map((s) => s.trim())
    .filter((s) => s);
  return arr.length ? arr.join('、') : '';
});

const hasProfileChanges = computed(() => {
  return (
    form.username !== original.username ||
    form.avatar !== original.avatar ||
    form.tastePreference !== original.tastePreference ||
    form.hometown !== original.hometown
  );
});

const isUsernameChanged = computed(() => form.username !== original.username);

const hasPendingChanges = computed(() => {
  return hasProfileChanges.value || passwordFieldsFilled.value || passwordConfirmed.value;
});

const syncFromServer = async () => {
  if (!store.user?.id) return;
  if (hasPendingChanges.value) return;
  try {
    const res = await getUserInfo(store.user.id);
    if (res.code !== 200 || !res.data) return;
    const u = res.data;
    form.id = u.id ?? form.id;
    form.username = u.username ?? '';
    form.nickname = u.nickname ?? '';
    form.avatar = u.avatar ?? '';
    form.tastePreference = u.tastePreference ?? '';
    form.hometown = u.hometown ?? '';
    form.phone = u.phone ?? '';
    form.address = u.address ?? '';

    original.username = form.username;
    original.nickname = form.nickname;
    original.avatar = form.avatar;
    original.tastePreference = form.tastePreference;
    original.hometown = form.hometown;
    original.phone = form.phone;
    original.address = form.address;
  } catch (e) {
  }
};

onShow(() => {
  syncFromServer();
});

const notifyNeedSave = (content) => {
  uni.showModal({
    title: '提示',
    content: content || '修改已暂存，点击底部“保存修改”后才会真正更新。',
    showCancel: false
  });
};

const openUsernameModal = () => {
  usernameForm.newUsername = form.username || '';
  showUsernameModalFlag.value = true;
};

const closeUsernameModal = () => {
  showUsernameModalFlag.value = false;
};

const confirmUsernameEdit = () => {
  const v = String(usernameForm.newUsername || '').trim();
  if (!v) {
    uni.showToast({ title: '请输入用户名', icon: 'none' });
    return;
  }
  form.username = v;
  showUsernameModalFlag.value = false;
  notifyNeedSave('用户名已修改，点击底部“保存修改”后才会生效。');
};

const openTasteModal = () => {
  tasteSelected.value = form.tastePreference
    ? String(form.tastePreference).split(',').map((s) => s.trim()).filter((s) => s)
    : [];
  showTasteModal.value = true;
};

const toggleTaste = (t) => {
  const idx = tasteSelected.value.indexOf(t);
  if (idx >= 0) {
    tasteSelected.value.splice(idx, 1);
  } else {
    tasteSelected.value.push(t);
  }
};

const confirmTaste = () => {
  form.tastePreference = tasteSelected.value.join(',');
  showTasteModal.value = false;
  notifyNeedSave('口味偏好已选择，点击底部“保存修改”后才会生效。');
};

const openProvinceModal = () => {
  const idx = provinceOptions.indexOf(form.hometown);
  provinceIndex.value = idx >= 0 ? idx : 0;
  showProvinceModal.value = true;
};

const onProvinceChange = (e) => {
  provinceIndex.value = e.detail.value[0];
};

const confirmProvince = () => {
  form.hometown = provinceOptions[provinceIndex.value];
  showProvinceModal.value = false;
  notifyNeedSave('省份已选择，点击底部“保存修改”后才会生效。');
};

const changeAvatar = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const tempFilePath = res.tempFilePaths[0];
      uni.showLoading({ title: '上传中…' });
      uni.uploadFile({
        url: `${getApiBaseUrl()}/upload/avatar`,
        filePath: tempFilePath,
        name: 'file',
        success: (uploadRes) => {
          uni.hideLoading();
          try {
            const data = JSON.parse(uploadRes.data);
            if (data.code === 200) {
              form.avatar = data.data;
              notifyNeedSave('头像已选择并上传，点击底部“保存修改”后才会更新到个人资料。');
            } else {
              uni.showToast({ title: data.message || '上传失败', icon: 'none' });
            }
          } catch (e) {
            uni.showToast({ title: '上传失败', icon: 'none' });
          }
        },
        fail: () => {
          uni.hideLoading();
          uni.showToast({ title: '上传失败', icon: 'none' });
        }
      });
    }
  });
};

const confirmPasswordChange = () => {
  if (!pwdForm.oldPassword) {
    uni.showToast({ title: '请输入当前密码', icon: 'none' });
    return;
  }
  if (!pwdForm.newPassword || String(pwdForm.newPassword).length < 6) {
    uni.showToast({ title: '新密码至少 6 位', icon: 'none' });
    return;
  }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' });
    return;
  }
  passwordConfirmed.value = true;
  passwordToUpdate.oldPassword = String(pwdForm.oldPassword || '');
  passwordToUpdate.newPassword = String(pwdForm.newPassword || '');
  notifyNeedSave('密码修改已确认，点击底部“保存修改”后才会生效。');
};

const onPasswordInput = () => {
  if (!passwordConfirmed.value) return;
  passwordConfirmed.value = false;
  passwordToUpdate.oldPassword = '';
  passwordToUpdate.newPassword = '';
};

const closeVerifyModal = () => {
  showVerifyModal.value = false;
};

const confirmVerifyPassword = () => {
  if (!verifyForm.password) {
    uni.showToast({ title: '请输入当前密码', icon: 'none' });
    return;
  }
  showVerifyModal.value = false;
  uni.showToast({ title: '请点击“保存修改”完成验证', icon: 'none' });
};

const verifyCurrentPassword = async () => {
  const loginName = original.username || form.username;
  const pwd = passwordConfirmed.value ? passwordToUpdate.oldPassword : (verifyForm.password || pwdForm.oldPassword);
  if (!loginName) {
    uni.showToast({ title: '缺少登录账号', icon: 'none' });
    return false;
  }
  if (!pwd) {
    showVerifyModal.value = true;
    return false;
  }
  try {
    const res = await login(loginName, pwd);
    if (res.code !== 200) {
      uni.showToast({ title: res.message || '密码错误，请重新验证', icon: 'none' });
      verifyForm.password = '';
      showVerifyModal.value = true;
      if (passwordConfirmed.value) {
        passwordConfirmed.value = false;
        passwordToUpdate.oldPassword = '';
        passwordToUpdate.newPassword = '';
      }
      return false;
    }
    return true;
  } catch (e) {
    uni.showToast({ title: '验证失败', icon: 'none' });
    verifyForm.password = '';
    showVerifyModal.value = true;
    return false;
  }
};

const handleSave = async () => {
  if (!form.id) {
    uni.showToast({ title: '用户未登录', icon: 'none' });
    return;
  }

  if (!passwordConfirmed.value && passwordFieldsFilled.value) {
    notifyNeedSave('你已填写密码修改内容，请先点击“确认”，再点击底部“保存修改”才会更新。');
    return;
  }

  if (!hasProfileChanges.value && !passwordConfirmed.value) {
    uni.showToast({ title: '暂无需要保存的修改', icon: 'none' });
    return;
  }

  const ok = await verifyCurrentPassword();
  if (!ok) return;

  saving.value = true;
  try {
    if (isUsernameChanged.value) {
      const res = await updateUsername(form.id, form.username);
      if (res.code !== 200) {
        uni.showToast({ title: res.message || '用户名保存失败', icon: 'none' });
        saving.value = false;
        return;
      }
    }

    if (passwordConfirmed.value) {
      const pwdRes = await changePassword(form.id, passwordToUpdate.oldPassword || verifyForm.password, passwordToUpdate.newPassword);
      if (pwdRes.code !== 200) {
        uni.showToast({ title: pwdRes.message || '密码修改失败', icon: 'none' });
        saving.value = false;
        return;
      }
    }

    const updateData = {
      id: form.id,
      nickname: original.nickname,
      avatar: form.avatar,
      tastePreference: form.tastePreference,
      hometown: form.hometown,
      phone: original.phone,
      address: original.address
    };

    const res = await updateUserProfile(updateData);
    if (res.code === 200) {
      store.setUser({
        ...store.user,
        username: form.username,
        nickname: updateData.nickname,
        avatar: form.avatar,
        tastePreference: form.tastePreference,
        hometown: form.hometown,
        phone: updateData.phone,
        address: updateData.address
      });

      uni.showModal({
        title: '保存成功',
        content: '资料已更新。为保证安全，需要重新登录后生效。',
        showCancel: false,
        success: () => {
          store.logout();
          uni.reLaunch({ url: '/pages/auth/login' });
        }
      });
    } else {
      uni.showToast({ title: res.message || '保存失败', icon: 'none' });
    }
  } catch (e) {
    uni.showToast({ title: '网络错误', icon: 'none' });
  } finally {
    saving.value = false;
  }
};
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 120rpx;
}
.avatar-section {
  background: linear-gradient(135deg, #ff8a65 0%, #ff6b6b 100%);
  padding: 60rpx 0 80rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.avatar-wrap { position: relative; width: 160rpx; height: 160rpx; }
.avatar-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 80rpx;
  border: 4rpx solid rgba(255, 255, 255, 0.8);
}
.avatar-placeholder {
  width: 160rpx;
  height: 160rpx;
  border-radius: 80rpx;
  background: rgba(255, 255, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 4rpx solid rgba(255, 255, 255, 0.8);
}
.avatar-edit-icon {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 44rpx;
  height: 44rpx;
  border-radius: 22rpx;
  background: #ff6b6b;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 3rpx solid #fff;
}
.avatar-tip { margin-top: 16rpx; font-size: 24rpx; color: rgba(255, 255, 255, 0.85); }
.form-card { margin: 24rpx; background: #fff; border-radius: 20rpx; overflow: hidden; }
.form-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.form-item:last-child { border-bottom: none; }
.item-label { font-size: 30rpx; color: #333; }
.item-right { display: flex; align-items: center; }
.item-value {
  font-size: 28rpx;
  color: #999;
  margin-right: 8rpx;
  max-width: 380rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.password-section {
  padding: 24rpx 32rpx;
  background: #fafafa;
  border-bottom: 1rpx solid #f0f0f0;
}
.password-item { margin-bottom: 16rpx; }
.password-label { display: block; font-size: 24rpx; color: #666; margin-bottom: 8rpx; }
.password-input {
  width: 100%;
  height: 72rpx;
  border: 1rpx solid #e5e5e5;
  border-radius: 10rpx;
  padding: 0 20rpx;
  font-size: 26rpx;
  color: #333;
  background: #fff;
  box-sizing: border-box;
}
.confirm-change-btn {
  width: 100%;
  height: 76rpx;
  line-height: 76rpx;
  border-radius: 38rpx;
  background: #fff;
  color: #ff6b6b;
  border: 1rpx solid #ff6b6b;
  font-size: 28rpx;
  margin: 10rpx 0 0;
}
.password-hint { font-size: 22rpx; color: #ff6b6b; margin-top: 10rpx; }
.btn-wrap { padding: 0 40rpx; }
.save-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  background: #ff6b6b;
  color: #fff;
  font-size: 32rpx;
  font-weight: 600;
  border-radius: 44rpx;
  border: none;
}
.save-btn[disabled] { background: #ffb3b3; color: #fff; }
.popup-mask {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  z-index: 1000;
  background: rgba(0, 0, 0, 0.45);
}
.popup-mask--center {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 40rpx;
  box-sizing: border-box;
}
.popup-center-inner { width: 100%; display: flex; justify-content: center; }
.popup-mask--bottom { display: flex; flex-direction: column; justify-content: flex-end; }
.modal-box {
  width: 600rpx;
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  box-sizing: border-box;
}
.modal-title {
  display: block;
  font-size: 34rpx;
  font-weight: 600;
  color: #333;
  text-align: center;
  margin-bottom: 36rpx;
}
.modal-input {
  width: 100%;
  height: 88rpx;
  border: 1rpx solid #e5e5e5;
  border-radius: 12rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: #333;
  box-sizing: border-box;
  margin-bottom: 20rpx;
}
.modal-btns { display: flex; margin-top: 20rpx; }
.modal-btn {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  font-size: 30rpx;
  border-radius: 40rpx;
  border: none;
}
.modal-btn.cancel { background: #f5f5f5; color: #666; margin-right: 20rpx; }
.modal-btn.confirm { background: #ff6b6b; color: #fff; }
.taste-modal {
  width: 620rpx;
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  box-sizing: border-box;
  max-height: 80vh;
  overflow-y: auto;
}
.taste-modal__title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  text-align: center;
  margin-bottom: 32rpx;
}
.taste-tags { display: flex; flex-wrap: wrap; gap: 20rpx; margin-bottom: 32rpx; }
.taste-tag {
  padding: 14rpx 28rpx;
  border-radius: 40rpx;
  font-size: 26rpx;
  color: #666;
  background: #f0f0f0;
  border: 2rpx solid #e0e0e0;
  transition: all 0.2s;
}
.taste-tag--active { background: #fff1f0; color: #ff6b6b; border-color: #ff6b6b; }
.picker-popup { background: #fff; border-radius: 24rpx 24rpx 0 0; padding-bottom: env(safe-area-inset-bottom); }
.picker-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 88rpx;
  padding: 0 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.picker-cancel { font-size: 28rpx; color: #999; }
.picker-title { font-size: 32rpx; font-weight: 600; color: #333; }
.picker-confirm { font-size: 28rpx; color: #ff6b6b; }
.picker-view { height: 400rpx; }
.picker-item { display: flex; align-items: center; justify-content: center; font-size: 30rpx; color: #333; }
</style>
