<template>
  <view class="dish-edit-container">
    <!-- 页面头部 -->
    <view class="header">
      <button class="back-btn" @click="goBack">
        <uni-icons type="back" size="36" color="#333"></uni-icons>
      </button>
      <text class="header-title">{{ isEditMode ? '编辑菜品' : '添加菜品' }}</text>
      <view class="header-right-placeholder"></view>
    </view>
    
    <!-- 表单内容 -->
    <view class="form-container">
      <!-- 图片上传 -->
      <view class="form-item">
        <text class="label">菜品图片 *</text>
        <view class="upload-container">
          <view class="upload-area" @click="chooseImage">
            <image v-if="dishForm.image" :src="getImageUrl(dishForm.image)" mode="aspectFill"></image>
            <view v-else class="upload-placeholder">
              <uni-icons type="camera" size="48" color="#999"></uni-icons>
              <text class="upload-text">点击上传图片</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 菜品名称 -->
      <view class="form-item">
        <text class="label">菜品名称 *</text>
        <input 
          v-model="dishForm.name" 
          type="text" 
          class="input" 
          placeholder="请输入菜品名称"
          placeholder-style="color: #999"
        />
      </view>
      
      <!-- 所属分类 -->
      <view class="form-item">
        <text class="label">所属分类 *</text>
        <view class="category-selector">
          <picker 
            :range="categories" 
            :range-key="'name'" 
            :value="categoryIndex" 
            @change="handleCategoryChange"
            class="picker"
          >
            <view class="picker-content">
              {{ selectedCategory ? selectedCategory.name : '请选择分类' }}
              <uni-icons type="arrowdown" size="24" color="#999" class="picker-icon"></uni-icons>
            </view>
          </picker>
        </view>
      </view>
      
      <!-- 菜品价格 -->
      <view class="form-item">
        <text class="label">菜品价格 *</text>
        <input 
          v-model.number="dishForm.price" 
          type="number" 
          class="input" 
          placeholder="请输入菜品价格"
          placeholder-style="color: #999"
        />
      </view>
      
      <!-- 菜品描述 -->
      <view class="form-item">
        <text class="label">菜品描述</text>
        <textarea 
          v-model="dishForm.description" 
          class="textarea" 
          placeholder="请输入菜品描述"
          placeholder-style="color: #999"
          auto-height
        ></textarea>
      </view>
      
      <!-- 菜品状态 -->
      <view class="form-item">
        <text class="label">菜品状态</text>
        <view class="status-switch">
          <text class="status-text">{{ dishForm.status === 1 ? '在售' : '停售' }}</text>
          <switch 
            :checked="dishForm.status === 1" 
            @change="handleStatusChange"
            class="switch"
          />
        </view>
      </view>
      
      <!-- 口味管理 -->
      <view class="form-item">
        <view class="label-row">
          <text class="label">口味管理</text>
          <text class="selected-count">{{ dishForm.tastes.length }} 个已选择</text>
        </view>
        
        <view class="taste-selector">
          <view 
            v-for="taste in availableTastes" 
            :key="taste" 
            class="taste-option"
            :class="{ 'selected': dishForm.tastes.includes(taste) }"
            @click="toggleTaste(taste)"
          >
            <text>{{ taste }}</text>
          </view>
        </view>
      </view>
    </view>

    <view class="bottom-save-bar">
      <button class="bottom-save-btn" @click="saveDish">保存</button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import { post, put, get } from '../../../utils/request';
import { useStore } from '../../../store';
import { getApiBaseUrl, resolveAssetUrl } from '../../../utils/config';

// 状态管理
const store = useStore();

// 菜品表单数据
const dishForm = ref({
  name: '',
  price: 0,
  description: '',
  status: 1,
  image: '',
  categoryId: null,
  sort: 0,
  tastes: []
});

// 可选口味列表
const availableTastes = ref([
  '微辣', '中辣', '特辣', '麻辣', '香辣',
  '酸甜', '甜', '咸', '清淡', '原味',
  '蒜香', '酱香', '椒盐', '孜然', '黑胡椒'
]);

// 分类数据
const categories = ref([]);

// 分类索引
const categoryIndex = ref(-1);

// 是否为编辑模式
const isEditMode = ref(false);

// 编辑的菜品ID
const dishId = ref(null);

// 选中的分类
const selectedCategory = computed(() => {
  if (categoryIndex.value >= 0 && categoryIndex.value < categories.value.length) {
    return categories.value[categoryIndex.value];
  }
  return null;
});

// 根据 categoryId 同步 picker 选中项
const syncCategoryIndex = () => {
  if (!dishForm.value.categoryId || categories.value.length === 0) {
    categoryIndex.value = -1;
    return;
  }
  const targetId = Number(dishForm.value.categoryId);
  const index = categories.value.findIndex(cat => Number(cat.id) === targetId);
  categoryIndex.value = index >= 0 ? index : -1;
};

// 加载分类列表
const loadCategories = async () => {
  try {
    const userId = store.user.id;
    // 调用API获取分类列表
    const response = await get('/admin/category/approved', { sellerId: userId, type: 1, status: 1 });
    if (response.success || response.code === 200) {
      categories.value = response.data;
      syncCategoryIndex();
    }
  } catch (error) {
    console.error('加载分类列表失败:', error);
  }
};

// 页面加载时获取参数
onMounted(async () => {
  // 加载分类列表
  await loadCategories();
  
  // 获取页面参数
  const pages = getCurrentPages();
  const currentPage = pages[pages.length - 1];
  const options = currentPage.options;
  
  if (options.id) {
    // 编辑模式
    isEditMode.value = true;
    dishId.value = options.id;
    // 加载菜品数据
    loadDishData();
  }
});

// 加载菜品数据
const loadDishData = async () => {
  try {
    const userId = store.user.id;
    // 调用 API 获取菜品详情
    const response = await get(`/admin/dish/get/${dishId.value}`, { sellerId: userId });
    if (response.success || response.code === 200) {
        const dish = response.data;
        const resolvedCategoryId = dish.categoryId ?? (dish.category ? dish.category.id : null);
        dishForm.value = {
          ...dish,
          categoryId: resolvedCategoryId,
          tastes: dish.flavors ? dish.flavors.map(flavor => flavor.name) : []
        };
        syncCategoryIndex();
      }
  } catch (error) {
    console.error('加载菜品数据失败:', error);
  }
};

// 选择图片
const chooseImage = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['original', 'compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const tempFilePaths = res.tempFilePaths;
      // 上传图片
      uni.uploadFile({
        url: `${getApiBaseUrl()}/admin/dish/upload`,
        filePath: tempFilePaths[0],
        name: 'file',
        success: (uploadRes) => {
          try {
            const response = JSON.parse(uploadRes.data);
            if (response.success || response.code === 200) {
              dishForm.value.image = response.data;
            } else {
              uni.showToast({
                title: '图片上传失败',
                icon: 'none'
              });
            }
          } catch (error) {
            uni.showToast({
              title: '图片上传失败',
              icon: 'none'
            });
          }
        },
        fail: (error) => {
          uni.showToast({
            title: '图片上传失败',
            icon: 'none'
          });
          console.error('图片上传失败:', error);
        }
      });
    }
  });
};

// 处理分类变化
const handleCategoryChange = (e) => {
  const index = e.detail.value;
  if (index >= 0 && index < categories.value.length) {
    categoryIndex.value = index;
    dishForm.value.categoryId = categories.value[index].id;
  }
};

watch(
  () => dishForm.value.categoryId,
  () => {
    syncCategoryIndex();
  }
);

// 处理状态变化
const handleStatusChange = (e) => {
  dishForm.value.status = e.detail.value ? 1 : 0;
};

// 添加口味
const addTaste = () => {
  dishForm.value.tastes.push({ name: '', price: 0 });
};

// 切换口味选择状态
const toggleTaste = (taste) => {
  const index = dishForm.value.tastes.indexOf(taste);
  if (index > -1) {
    // 取消选择
    dishForm.value.tastes.splice(index, 1);
  } else {
    // 选择口味
    dishForm.value.tastes.push(taste);
  }
};

// 删除口味
const deleteTaste = (index) => {
  dishForm.value.tastes.splice(index, 1);
};

// 保存菜品
const saveDish = async () => {
  // 表单验证
  if (!dishForm.value.name.trim()) {
    uni.showToast({
      title: '请输入菜品名称',
      icon: 'none'
    });
    return;
  }
  
  if (!dishForm.value.price || dishForm.value.price <= 0) {
    uni.showToast({
      title: '请输入有效的菜品价格',
      icon: 'none'
    });
    return;
  }
  
  if (!dishForm.value.categoryId) {
    uni.showToast({
      title: '请选择所属分类',
      icon: 'none'
    });
    return;
  }
  
  if (!dishForm.value.image) {
    uni.showToast({
      title: '请上传菜品图片',
      icon: 'none'
    });
    return;
  }

  if (!dishForm.value.tastes || dishForm.value.tastes.length === 0) {
    uni.showToast({
      title: '请至少选择一个口味',
      icon: 'none'
    });
    return;
  }
  
  uni.showLoading({
    title: '保存中...'
  });
  
  try {
    const userId = store.user.id;
    // 构建菜品数据
    const dishData = {
      ...dishForm.value,
      category: {
        id: dishForm.value.categoryId
      }
    };
    
    // 构建口味数据
    const flavors = dishForm.value.tastes.map(taste => ({
      name: taste,
      value: taste // 根据后端数据结构调整
    }));
    
    let response;
    if (isEditMode.value) {
      // 编辑模式
      response = await put('/admin/dish/update', {
        dish: dishData,
        flavors: flavors,
        operatorId: userId
      }, {
        params: {
          sellerId: userId
        }
      });
    } else {
      // 添加模式
      response = await post('/admin/dish/add', {
        dish: dishData,
        flavors: flavors,
        operatorId: userId
      }, {
        params: {
          sellerId: userId
        }
      });
    }
    
    if (response.success || response.code === 200) {
      uni.hideLoading();
      const msg = response.message && response.message !== '成功' ? response.message : '';
      if (isEditMode.value && msg && msg.includes('平台审核')) {
        uni.showModal({
          title: '提交成功',
          content: msg,
          showCancel: false,
          success: () => {
            uni.$emit('refreshDishes');
            uni.navigateBack();
          }
        });
      } else {
        uni.showToast({
          title: isEditMode.value ? '修改成功' : '添加成功',
          icon: 'success'
        });
        uni.$emit('refreshDishes');
        uni.navigateBack();
      }
    } else {
      uni.hideLoading();
      uni.showToast({
        title: response.message || '保存失败',
        icon: 'none'
      });
    }
  } catch (error) {
    uni.hideLoading();
    uni.showToast({
      title: '保存失败',
      icon: 'none'
    });
    console.error('保存菜品失败:', error);
  }
};

// 返回上一页
const goBack = () => {
  uni.navigateBack();
};

// 获取图片完整URL
const getImageUrl = (imagePath) => {
  if (!imagePath) return '';
  return resolveAssetUrl(imagePath);
};
</script>

<style lang="scss" scoped>
.dish-edit-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: calc(140rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 120rpx;
  background-color: #fff;
  padding-top: calc(var(--status-bar-height) + 12rpx);
  padding-right: 190rpx;
  padding-bottom: 16rpx;
  padding-left: 30rpx;
  box-sizing: border-box;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 10;
  
  .back-btn {
    width: 80rpx;
    height: 80rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: transparent;
    border: none;
    padding: 0;
  }
  
  .header-title {
    font-size: 36rpx;
    font-weight: 500;
    color: #333;
    flex: 1;
    text-align: center;
  }

  .header-right-placeholder {
    width: 80rpx;
    height: 80rpx;
  }
}

.form-container {
  padding: 30rpx;
  background-color: #fff;
  margin-top: 20rpx;
}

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

.form-item {
  margin-bottom: 40rpx;
  
  .label {
    display: block;
    font-size: 32rpx;
    font-weight: 500;
    color: #333;
    margin-bottom: 16rpx;
  }
  
  .label-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16rpx;
    
    .label {
      margin-bottom: 0;
    }
    
    .add-taste-btn {
      display: flex;
      align-items: center;
      gap: 8rpx;
      font-size: 28rpx;
      color: #ff6b6b;
      background: transparent;
      border: 1rpx solid #ff6b6b;
      border-radius: 36rpx;
      padding: 0 24rpx;
      height: 60rpx;
      line-height: 60rpx;
    }
  }
  
  .input {
    width: 100%;
    height: 80rpx;
    border: 1rpx solid #e0e0e0;
    border-radius: 12rpx;
    padding: 0 24rpx;
    font-size: 28rpx;
    color: #333;
    box-sizing: border-box;
  }
  
  .textarea {
    width: 100%;
    border: 1rpx solid #e0e0e0;
    border-radius: 12rpx;
    padding: 24rpx;
    font-size: 28rpx;
    color: #333;
    box-sizing: border-box;
    min-height: 160rpx;
  }
  
  .upload-container {
    .upload-area {
      width: 200rpx;
      height: 200rpx;
      border: 1rpx dashed #e0e0e0;
      border-radius: 12rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;
      overflow: hidden;
      
      image {
        width: 100%;
        height: 100%;
      }
      
      .upload-placeholder {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        
        .upload-text {
          font-size: 24rpx;
          color: #999;
          margin-top: 12rpx;
        }
      }
    }
  }
  
  .category-selector {
    .picker {
      width: 100%;
      height: 80rpx;
      border: 1rpx solid #e0e0e0;
      border-radius: 12rpx;
      padding: 0 24rpx;
      box-sizing: border-box;
      
      .picker-content {
        display: flex;
        align-items: center;
        justify-content: space-between;
        height: 100%;
        font-size: 28rpx;
        color: #333;
      }
    }
  }
  
  .status-switch {
    display: flex;
    align-items: center;
    justify-content: space-between;
    
    .status-text {
      font-size: 28rpx;
      color: #333;
    }
    
    .switch {
      transform: scale(1.2);
    }
  }
  
  .taste-selector {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
    margin-top: 16rpx;
    
    .taste-option {
      padding: 16rpx 24rpx;
      border: 1rpx solid #e0e0e0;
      border-radius: 36rpx;
      font-size: 28rpx;
      color: #333;
      background-color: #f9f9f9;
      transition: all 0.3s;
      
      &:hover {
        border-color: #ff6b6b;
        background-color: #fff5f5;
      }
      
      &.selected {
        border-color: #ff6b6b;
        background-color: #ff6b6b;
        color: #fff;
      }
    }
  }
  
  .selected-count {
    font-size: 24rpx;
    color: #999;
  }
}
</style>