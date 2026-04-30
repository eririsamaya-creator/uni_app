<template>
  <view class="setmeal-edit-container">
    <!-- 页面头部 -->
    <view class="header">
      <button class="back-btn" @click="goBack">
        <uni-icons type="back" size="36" color="#333"></uni-icons>
      </button>
      <text class="header-title">{{ isEditMode ? '编辑套餐' : '添加套餐' }}</text>
      <view class="header-right-placeholder"></view>
    </view>
    
    <!-- 表单内容 -->
    <view class="form-container">
      <!-- 图片上传 -->
      <view class="form-item">
        <text class="label">套餐图片 *</text>
        <view class="upload-container">
          <view class="upload-area" @click="chooseImage">
            <image v-if="setmealForm.image" :src="getImageUrl(setmealForm.image)" mode="aspectFill"></image>
            <view v-else class="upload-placeholder">
              <uni-icons type="camera" size="48" color="#999"></uni-icons>
              <text class="upload-text">点击上传图片</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 套餐名称 -->
      <view class="form-item">
        <text class="label">套餐名称 *</text>
        <input 
          v-model="setmealForm.name" 
          type="text" 
          class="input" 
          placeholder="请输入套餐名称"
          placeholder-style="color: #999"
        />
      </view>
      
      <!-- 套餐价格 -->
      <view class="form-item">
        <text class="label">套餐价格 *</text>
        <input 
          v-model.number="setmealForm.price" 
          type="number" 
          class="input" 
          placeholder="请输入套餐价格"
          placeholder-style="color: #999"
        />
      </view>
      
      <!-- 套餐描述 -->
      <view class="form-item">
        <text class="label">套餐描述</text>
        <textarea 
          v-model="setmealForm.description" 
          class="textarea" 
          placeholder="请输入套餐描述"
          placeholder-style="color: #999"
          auto-height
        ></textarea>
      </view>

      <!-- 商品排序分类（可选，须已通过审核） -->
      <view class="form-item">
        <text class="label">商品排序分类</text>
        <view class="category-selector">
          <picker
            :range="sortCatPickerRange"
            range-key="name"
            :value="sortCatIndex"
            @change="onSortCatChange"
            class="picker"
          >
            <view class="picker-content">
              {{ sortCatPickerRange[sortCatIndex]?.name || '请选择' }}
              <uni-icons type="arrowdown" size="24" color="#999" class="picker-icon"></uni-icons>
            </view>
          </picker>
        </view>
      </view>
      
      <!-- 套餐状态 -->
      <view class="form-item">
        <text class="label">套餐状态</text>
        <view class="status-switch">
          <text class="status-text">{{ setmealForm.status === 1 ? '在售' : '停售' }}</text>
          <switch 
            :checked="setmealForm.status === 1" 
            @change="handleStatusChange"
            class="switch"
          />
        </view>
      </view>
      
      <!-- 选择菜品 -->
      <view class="form-item">
        <view class="label-row">
          <button class="select-dish-btn" @click="showDishSelector">
            <uni-icons type="plus" size="24" color="#ff6b6b"></uni-icons>
            <text class="select-dish-text">选择菜品</text>
          </button>
        </view>
        
        <view class="selected-dishes">
          <view 
            v-for="(dish, index) in setmealForm.dishes" 
            :key="dish.id" 
            class="selected-dish-item"
          >
            <image :src="getImageUrl(dish.image)" mode="aspectFill" class="dish-image"></image>
            <text class="dish-name">{{ dish.name }}</text>
            <text class="dish-price">¥{{ dish.price.toFixed(2) }}</text>
            <button class="remove-dish-btn" @click="removeDish(index)">
              <uni-icons type="close" size="24" color="#ff6b6b"></uni-icons>
            </button>
          </view>
          <view v-if="setmealForm.dishes.length === 0" class="no-dishes">
            <text class="no-dishes-text">暂无选择菜品</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 菜品选择弹窗 -->
    <view v-if="showSelector" class="selector-overlay" @click="toggleDishSelector">
      <view class="dish-selector" @click.stop>
        <view class="selector-header">
          <text class="selector-title">选择菜品</text>
          <button class="close-btn" @click="toggleDishSelector">
            <uni-icons type="close" size="24" color="#999"></uni-icons>
          </button>
        </view>
        
        <scroll-view scroll-y class="dish-list">
          <view v-for="dish in allDishes" :key="dish.id" class="dish-item">
            <image :src="getImageUrl(dish.image)" mode="aspectFill" class="dish-item-image"></image>
            <view class="dish-item-info">
              <text class="dish-item-name">{{ dish.name }}</text>
              <text class="dish-item-price">¥{{ dish.price.toFixed(2) }}</text>
            </view>
            <button 
              class="add-dish-btn" 
              :class="{ 'added': isDishSelected(dish.id) }"
              @click="addDishToSetmeal(dish)"
            >
              {{ isDishSelected(dish.id) ? '已选' : '添加' }}
            </button>
          </view>
          <view v-if="allDishes.length === 0" class="empty-list">
            <text>暂无已通过审核的菜品可选</text>
          </view>
        </scroll-view>
        
        <view class="selector-footer">
          <button class="confirm-btn" @click="toggleDishSelector">完成 ({{ setmealForm.dishes.length }})</button>
        </view>
      </view>
    </view>

    <view class="bottom-save-bar">
      <button class="bottom-save-btn" @click="saveSetmeal">保存</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { get, post, put } from '../../../utils/request';
import { getSortCategories } from '../../../api';
import { useStore } from '../../../store';
import { getApiBaseUrl, resolveAssetUrl } from '../../../utils/config';

// 状态管理
const store = useStore();

// 套餐表单数据
const setmealForm = ref({
  name: '',
  price: 0,
  description: '',
  image: '',
  status: 1,
  dishes: [],
  sortCategoryId: null
});

const sortCatPickerRange = ref([{ id: null, name: '不指定（顾客端归未分组）' }]);
const sortCatIndex = ref(0);

const syncSortCatIndex = () => {
  const id = setmealForm.value.sortCategoryId;
  const list = sortCatPickerRange.value;
  if (id == null || id === '' || id === undefined) {
    sortCatIndex.value = 0;
    return;
  }
  const idx = list.findIndex((c) => c.id != null && Number(c.id) === Number(id));
  if (idx >= 0) {
    sortCatIndex.value = idx;
  } else {
    setmealForm.value.sortCategoryId = null;
    sortCatIndex.value = 0;
  }
};

const loadSortCategories = async () => {
  const userId = store.user.id;
  try {
    const res = await getSortCategories(userId);
    const raw = res.code === 200 && Array.isArray(res.data) ? res.data : [];
    const approved = raw.filter((c) => c && Number(c.reviewStatus) === 1);
    sortCatPickerRange.value = [{ id: null, name: '不指定（顾客端归未分组）' }, ...approved];
    syncSortCatIndex();
  } catch (e) {
    sortCatPickerRange.value = [{ id: null, name: '不指定（顾客端归未分组）' }];
  }
};

const onSortCatChange = (e) => {
  sortCatIndex.value = Number(e.detail.value || 0);
  const c = sortCatPickerRange.value[sortCatIndex.value];
  setmealForm.value.sortCategoryId = c && c.id != null ? c.id : null;
};

// 处理状态变化
const handleStatusChange = (e) => {
  setmealForm.value.status = e.detail.value ? 1 : 0;
};



// 是否为编辑模式
const isEditMode = ref(false);

// 编辑的套餐ID
const setmealId = ref(null);

// 菜品选择器状态
const showSelector = ref(false);
const allDishes = ref([]);

// 页面加载时获取参数
const initPage = async () => {
  await loadSortCategories();
  const pages = getCurrentPages();
  const currentPage = pages[pages.length - 1];
  const options = currentPage.options;

  if (options.id) {
    isEditMode.value = true;
    setmealId.value = options.id;
    loadSetmealData();
  }
};

onMounted(() => {
  initPage();
});

onShow(() => {
  if (!store.user?.id) return;
  loadSortCategories();
});

// 加载套餐数据
const loadSetmealData = async () => {
  try {
    const userId = store.user.id;
    // 调用 API 获取套餐详情
    const response = await get(`/admin/setmeal/get/${setmealId.value}`, { sellerId: userId });
    if (response.success || response.code === 200) {
      const setmeal = response.data;
      setmealForm.value = {
        ...setmeal,
        sortCategoryId: setmeal.sortCategory != null ? setmeal.sortCategory : null,
        dishes: setmeal.setmealDishes ? setmeal.setmealDishes.map(dish => ({
          id: dish.dishId,
          name: dish.dishName,
          price: dish.price,
          image: dish.image,
          copies: dish.copies
        })) : []
      };
      syncSortCatIndex();
    }
  } catch (error) {
    console.error('加载套餐数据失败:', error);
  }
};



// 显示菜品选择器
const showDishSelector = async () => {
  try {
    const userId = store.user.id;
    // 调用API获取菜品列表
    const response = await get('/admin/dish/all', { sellerId: userId });
    if (response.success || response.code === 200) {
      const list = Array.isArray(response.data) ? response.data : [];
      // 仅可选已通过平台审核的菜品（reviewStatus === 1）
      allDishes.value = list.filter((d) => d.reviewStatus === 1);
      showSelector.value = true;
    }
  } catch (error) {
    console.error('加载菜品列表失败:', error);
    uni.showToast({
      title: '加载菜品列表失败',
      icon: 'none'
    });
  }
};

// 切换选择器显示状态
const toggleDishSelector = () => {
  showSelector.value = !showSelector.value;
};

// 添加菜品到套餐
const addDishToSetmeal = (dish) => {
  // 检查是否已经添加过该菜品
  const isAdded = setmealForm.value.dishes.some(item => item.id === dish.id);
  if (!isAdded) {
    setmealForm.value.dishes.push({
      id: dish.id,
      name: dish.name,
      price: dish.price,
      image: dish.image
    });
  } else {
    // 如果已经添加，则移除
    const index = setmealForm.value.dishes.findIndex(item => item.id === dish.id);
    if (index > -1) {
      setmealForm.value.dishes.splice(index, 1);
    }
  }
};

// 检查菜品是否已在套餐中
const isDishSelected = (dishId) => {
  return setmealForm.value.dishes.some(item => item.id === dishId);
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
        url: `${getApiBaseUrl()}/admin/setmeal/upload`,
        filePath: tempFilePaths[0],
        name: 'file',
        success: (uploadRes) => {
          try {
            const response = JSON.parse(uploadRes.data);
            if (response.success || response.code === 200) {
              setmealForm.value.image = response.data;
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



// 移除菜品
const removeDish = (index) => {
  // 从套餐菜品中移除
  setmealForm.value.dishes.splice(index, 1);
};

// 保存套餐
const saveSetmeal = async () => {
  // 表单验证
  if (!setmealForm.value.name.trim()) {
    uni.showToast({
      title: '请输入套餐名称',
      icon: 'none'
    });
    return;
  }
  
  if (!setmealForm.value.price || setmealForm.value.price <= 0) {
    uni.showToast({
      title: '请输入有效的套餐价格',
      icon: 'none'
    });
    return;
  }
  
  if (!setmealForm.value.image) {
    uni.showToast({
      title: '请上传套餐图片',
      icon: 'none'
    });
    return;
  }
  
  if (setmealForm.value.dishes.length === 0) {
    uni.showToast({
      title: '请选择至少一个菜品',
      icon: 'none'
    });
    return;
  }

  uni.showLoading({
    title: '保存中...'
  });
  
  try {
    const userId = store.user.id;
    // 构建套餐数据
    const setmealData = {
      name: setmealForm.value.name,
      price: setmealForm.value.price,
      description: setmealForm.value.description,
      image: setmealForm.value.image,
      status: setmealForm.value.status,
      category: null,
      sortCategory: setmealForm.value.sortCategoryId,
      sort: setmealForm.value.sort != null ? setmealForm.value.sort : 0
    };
    if (isEditMode.value && setmealId.value) {
      setmealData.id = setmealId.value;
    }
    
    // 构建套餐菜品关联数据
    const setmealDishes = setmealForm.value.dishes.map(dish => ({
      dish: {
        id: dish.id
      },
      name: dish.name,
      price: dish.price,
      copies: 1 // 暂时固定为1份，实际项目中应该让用户设置
    }));
    
    let response;
    if (isEditMode.value) {
      // 编辑模式
      response = await put('/admin/setmeal/update', {
        setmeal: setmealData,
        setmealDishes: setmealDishes
      }, {
        params: {
          operatorId: userId,
          sellerId: userId
        }
      });
    } else {
      // 添加模式
      response = await post('/admin/setmeal/add', {
        setmeal: setmealData,
        setmealDishes: setmealDishes
      }, {
        params: {
          operatorId: userId,
          sellerId: userId
        }
      });
    }
    
    if (response.success || response.code === 200) {
      uni.hideLoading();
      const msg = response.message && response.message !== '成功' ? response.message : '';
      if (msg && msg.includes('平台审核')) {
        uni.showModal({
          title: '提交成功',
          content: msg,
          showCancel: false,
          success: () => uni.navigateBack()
        });
      } else {
        uni.showToast({
          title: isEditMode.value ? '已保存，待平台审核后对顾客生效' : '已提交，待平台审核后对顾客生效',
          icon: 'success'
        });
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
    console.error('保存套餐失败:', error);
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
.setmeal-edit-container {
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
    flex-direction: column;
    align-items: center;
    margin-bottom: 16rpx;
    
    .label {
      margin-bottom: 16rpx;
    }
    
    .select-dish-btn {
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

  .category-selector {
    .picker {
      width: 100%;
    }
    .picker-content {
      display: flex;
      align-items: center;
      justify-content: space-between;
      height: 80rpx;
      padding: 0 24rpx;
      border: 1rpx solid #e0e0e0;
      border-radius: 12rpx;
      font-size: 28rpx;
      color: #333;
      box-sizing: border-box;
    }
  }

  .hint-link {
    display: block;
    margin-top: 12rpx;
    font-size: 24rpx;
    color: #409eff;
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
  
  .selected-dishes {
    .selected-dish-item {
      display: flex;
      align-items: center;
      gap: 20rpx;
      padding: 20rpx;
      border: 1rpx solid #e0e0e0;
      border-radius: 12rpx;
      margin-bottom: 20rpx;
      
      .dish-image {
        width: 80rpx;
        height: 80rpx;
        border-radius: 8rpx;
      }
      
      .dish-name {
        flex: 1;
        font-size: 28rpx;
        color: #333;
      }
      
      .dish-price {
        font-size: 28rpx;
        font-weight: 500;
        color: #ff6b6b;
        margin-right: 20rpx;
      }
      
      .remove-dish-btn {
        width: 50rpx;
        height: 50rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        background: transparent;
        border: 1rpx solid #ff6b6b;
        border-radius: 25rpx;
      }
    }
    
    .no-dishes {
      padding: 40rpx;
      text-align: center;
      border: 1rpx dashed #e0e0e0;
      border-radius: 12rpx;
      
      .no-dishes-text {
        font-size: 28rpx;
        color: #999;
      }
    }
  }
}

// 菜品选择弹窗样式
.selector-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 100;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}

.dish-selector {
  height: 80vh;
  background-color: #fff;
  border-top-left-radius: 32rpx;
  border-top-right-radius: 32rpx;
  display: flex;
  flex-direction: column;
  animation: slideUp 0.3s ease-out;
  
  .selector-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 30rpx;
    border-bottom: 1rpx solid #e0e0e0;
    
    .selector-title {
      font-size: 36rpx;
      font-weight: 500;
      color: #333;
    }
    
    .close-btn {
      width: 80rpx;
      height: 80rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      background: transparent;
      border: none;
      padding: 0;
    }
  }
  
  .dish-list {
    flex: 1;
    overflow-y: auto;
    padding: 30rpx;
    
    .dish-item {
      display: flex;
      align-items: center;
      gap: 20rpx;
      padding: 20rpx;
      border: 1rpx solid #e0e0e0;
      border-radius: 12rpx;
      margin-bottom: 20rpx;
      
      .dish-item-image {
        width: 100rpx;
        height: 100rpx;
        border-radius: 8rpx;
      }

      .dish-item-info {
        flex: 1;
        display: flex;
        flex-direction: column;
        gap: 8rpx;
      }
      
      .dish-item-name {
        font-size: 28rpx;
        color: #333;
      }
      
      .dish-item-price {
        font-size: 28rpx;
        font-weight: 500;
        color: #ff6b6b;
      }
      
      .add-dish-btn {
        font-size: 28rpx;
        color: #ff6b6b;
        background: transparent;
        border: 1rpx solid #ff6b6b;
        border-radius: 36rpx;
        padding: 0 32rpx;
        height: 60rpx;
        line-height: 60rpx;
        margin: 0;
        
        &.added {
          color: #fff;
          background-color: #ff6b6b;
          border-color: #ff6b6b;
        }
      }
    }

    .empty-list {
      padding: 100rpx 0;
      text-align: center;
      color: #999;
      font-size: 28rpx;
    }
  }
  
  .selector-footer {
    padding: 30rpx;
    border-top: 1rpx solid #e0e0e0;
    padding-bottom: calc(30rpx + env(safe-area-inset-bottom));
    
    .confirm-btn {
      width: 100%;
      height: 80rpx;
      line-height: 80rpx;
      background-color: #ff6b6b;
      color: #fff;
      font-size: 32rpx;
      border-radius: 40rpx;
      border: none;
    }
  }
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}
</style>