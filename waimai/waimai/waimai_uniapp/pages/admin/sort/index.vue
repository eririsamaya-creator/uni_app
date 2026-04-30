<template>
  <view class="sort-container">
    <!-- 分类列表 -->
    <view class="category-list">

      <!-- 未分组：sortCategory 为空（含暂无已通过分类时） -->
      <view
        v-if="getUngroupedProducts().length > 0"
        class="category-item category-item--ungrouped"
      >
        <view class="category-header">
          <view class="category-info">
            <uni-icons type="info-filled" size="28" color="#ff9800"></uni-icons>
            <text class="category-name">未分组</text>
            <text class="category-audit">请移入已通过审核的排序分类</text>
            <text class="category-count">({{ getUngroupedProducts().length }})</text>
          </view>
        </view>
        <view class="product-list">
          <view
            v-for="(product, index) in getUngroupedProducts()"
            :key="product.uniqueId"
            class="product-item"
            :class="{ dragging: draggingProduct === product.uniqueId }"
          >
            <view
              class="product-handle"
              @touchstart.stop.prevent="touchStartProduct($event, product, index, UNGROUPED_KEY)"
              @touchmove.stop.prevent="touchMoveProduct"
              @touchend.stop="touchEndProduct"
            >
              <uni-icons type="navigate" size="20" color="#999"></uni-icons>
            </view>
            <view class="product-info">
              <image :src="getImageUrl(product.image)" class="product-image" mode="aspectFill"></image>
              <view class="product-details">
                <text class="product-name">{{ product.name }}</text>
                <text class="product-price">¥{{ product.price.toFixed(2) }}</text>
              </view>
            </view>
            <view class="product-actions">
              <view class="move-btn" hover-class="move-btn--hover" @tap.stop="showMoveModal(product)">
                <uni-icons type="arrow-right" size="20" color="#666"></uni-icons>
              </view>
              <view class="product-index">{{ index + 1 }}</view>
            </view>
          </view>
        </view>
      </view>

      <!-- 自定义分类 -->
      <view 
        v-for="(category, catIndex) in categories" 
        :key="category.id"
        class="category-item"
        :class="{ 'dragging': draggingCategory === category.id }"
        :data-category-id="category.id"
      >
        <view class="category-header">
          <view
            class="category-drag-handle"
            @touchstart.stop.prevent="touchStartCategory($event, category, catIndex)"
            @touchmove.stop.prevent="touchMoveCategory"
            @touchend.stop="touchEndCategory"
          >
            <uni-icons type="navigate" size="22" color="#ccc"></uni-icons>
          </view>
          <view class="category-info">
            <uni-icons type="folder" size="28" color="#ff6b6b"></uni-icons>
            <text class="category-name">{{ category.name }}</text>
            <text class="category-audit">{{ reviewStatusLabel(category.reviewStatus) }}</text>
            <text class="category-count">({{ getCategoryProducts(category.id).length }})</text>
          </view>
          <view class="category-actions">
            <view class="action-btn" hover-class="action-btn--hover" @tap.stop="editCategory(category)">
              <uni-icons type="compose" size="20" color="#666"></uni-icons>
            </view>
            <view class="action-btn" hover-class="action-btn--hover" @tap.stop="deleteCategory(category.id)">
              <uni-icons type="trash" size="20" color="#ff6b6b"></uni-icons>
            </view>
          </view>
        </view>
        
        <!-- 分类商品列表 -->
        <view class="product-list">
          <view 
            v-for="(product, index) in getCategoryProducts(category.id)" 
            :key="product.uniqueId"
            class="product-item"
            :class="{ 'dragging': draggingProduct === product.uniqueId }"
            :data-product-id="product.id"
          >
            <!-- 仅左侧手柄触发排序拖拽，避免整行 touch 抢占导致右侧箭头无法 tap（小程序常见） -->
            <view
              class="product-handle"
              @touchstart.stop.prevent="touchStartProduct($event, product, index, category.id)"
              @touchmove.stop.prevent="touchMoveProduct"
              @touchend.stop="touchEndProduct"
            >
              <uni-icons type="navigate" size="20" color="#999"></uni-icons>
            </view>
            <view class="product-info">
              <image :src="getImageUrl(product.image)" class="product-image" mode="aspectFill"></image>
              <view class="product-details">
                <text class="product-name">{{ product.name }}</text>
                <text class="product-price">¥{{ product.price.toFixed(2) }}</text>
              </view>
            </view>
            <view class="product-actions">
              <view
                class="move-btn"
                hover-class="move-btn--hover"
                @tap.stop="showMoveModal(product)"
              >
                <uni-icons type="arrow-right" size="20" color="#666"></uni-icons>
              </view>
              <view class="product-index">{{ index + 1 }}</view>
            </view>
          </view>
          
          <view v-if="getCategoryProducts(category.id).length === 0" class="empty-products">
            <text class="empty-text">暂无商品</text>
          </view>
        </view>
      </view>
    </view>

    <view class="sort-toolbar safe-bottom">
      <button class="toolbar-btn toolbar-save" @click="saveSort">
        <text>保存排序</text>
      </button>
      <button class="toolbar-btn toolbar-add" @click="showAddCategoryModal">
        <uni-icons type="plus" size="22" color="#ff6b6b"></uni-icons>
        <text>新分类</text>
      </button>
    </view>
    
    <!-- 添加分类弹窗 -->
    <view v-if="showCategoryModal" class="modal-overlay" @click="showCategoryModal = false">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <text class="modal-title">{{ editingCategory ? '编辑分类' : '添加分类' }}</text>
          <button class="close-btn" hover-class="none" @click.stop="showCategoryModal = false">
            <uni-icons type="closeempty" size="22" color="#999"></uni-icons>
          </button>
        </view>
        <view class="modal-body">
          <input 
            v-model="categoryName" 
            type="text" 
            class="category-input" 
            placeholder="请输入分类名称"
            placeholder-style="color: #999"
          />
        </view>
        <view class="modal-footer">
          <button class="cancel-btn" @click="showCategoryModal = false">取消</button>
          <button class="confirm-btn" @click="saveCategory">确定</button>
        </view>
      </view>
    </view>
    
    <!-- 移动商品弹窗 -->
    <view v-if="showMoveModalFlag" class="modal-overlay" @click="showMoveModalFlag = false">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <text class="modal-title">移动商品</text>
          <button class="close-btn" hover-class="none" @click.stop="showMoveModalFlag = false">
            <uni-icons type="closeempty" size="22" color="#999"></uni-icons>
          </button>
        </view>
        <view class="modal-body">
          <view class="modal-item">
            <text class="modal-label">商品名称</text>
            <text class="modal-value">{{ movingProduct?.name }}</text>
          </view>
          <view class="modal-item">
            <text class="modal-label">目标分类</text>
            <picker
              mode="selector"
              class="category-picker"
              :range="assignableSortCategories"
              range-key="name"
              :value="pickerMoveIndex"
              @change="handleMoveCategoryChange"
            >
              <view class="picker-text">
                {{ pickerMoveLabel }}
              </view>
            </picker>
          </view>
        </view>
        <view class="modal-footer">
          <button class="cancel-btn" @click="showMoveModalFlag = false">取消</button>
          <button class="confirm-btn" @click="moveProduct">确定</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { get, put, post, del } from '../../../utils/request';
import { useStore } from '../../../store';
import { resolveAssetUrl } from '../../../utils/config';
import { reviewStatusLabel } from '../../../utils/reviewStatus';

// 状态管理
const store = useStore();

// 商品数据
const products = ref([]);

// 分类数据
const categories = ref([]);

/** 仅已通过平台审核的排序分类可作为菜品/套餐的归类目标 */
const UNGROUPED_KEY = '__ungrouped__';
const isAssignableSortCategory = (c) => c && Number(c.reviewStatus) === 1;

const assignableSortCategories = computed(() => categories.value.filter(isAssignableSortCategory));

// 原始排序数据
const originalOrder = ref([]);
const originalCategoryOrder = ref([]);
const originalProducts = ref([]);

// 拖拽状态
const draggingCategory = ref(null);
const draggingProduct = ref(null);
const draggingStartY = ref(0);
const draggingCategoryIndex = ref(-1);
const draggingProductIndex = ref(-1);
const draggingCategoryId = ref('');

// 弹窗状态
const showCategoryModal = ref(false);
const showMoveModalFlag = ref(false);

// 分类编辑数据
const categoryName = ref('');
const editingCategory = ref(null);

// 商品移动数据
const movingProduct = ref(null);
const selectedMoveCategoryIndex = ref(-1);

// 移动弹窗里 picker 的展示（避免下标越界与类型不一致）
const pickerMoveIndex = computed(() => {
  const i = selectedMoveCategoryIndex.value;
  const len = assignableSortCategories.value.length;
  if (len === 0) return 0;
  if (i < 0 || i >= len) return 0;
  return i;
});

const pickerMoveLabel = computed(() => {
  const list = assignableSortCategories.value;
  const i = pickerMoveIndex.value;
  return list[i]?.name || '请选择分类';
});

// 计算是否有变化
const hasChanges = computed(() => {
  // 检查商品顺序是否变化
  const currentProductOrder = products.value.map(item => item.id);
  const productOrderChanged = JSON.stringify(currentProductOrder) !== JSON.stringify(originalOrder.value);
  
  // 检查商品分类是否变化
  const productCategoryChanged = products.value.some((product) => {
    const originalProduct = originalProducts.value.find(p => p.id === product.id);
    return originalProduct && product.sortCategory !== originalProduct.sortCategory;
  });
  
  // 检查分类顺序是否变化
  const currentCategoryOrder = categories.value.map(item => item.id);
  const categoryOrderChanged = JSON.stringify(currentCategoryOrder) !== JSON.stringify(originalCategoryOrder.value);
  
  return productOrderChanged || productCategoryChanged || categoryOrderChanged;
});

const getUngroupedProducts = () => {
  return products.value.filter(
    (product) => product.sortCategory == null || product.sortCategory === ''
  );
};

const getCategoryProducts = (categoryId) => {
  const cat = categories.value.find((c) => String(c.id) === String(categoryId));
  if (cat && !isAssignableSortCategory(cat)) {
    return [];
  }
  return products.value.filter(
    (product) => String(product.sortCategory) === String(categoryId)
  );
};

const getCategoryProductListForDrag = (categoryId) => {
  if (categoryId === UNGROUPED_KEY) {
    return getUngroupedProducts();
  }
  return getCategoryProducts(categoryId);
};

// 加载商品数据
const loadProducts = async () => {
  try {
    const userId = store.user.id;
    // 加载菜品数据
    const dishResponse = await get('/admin/dish/all', { sellerId: userId });
    const dishes = dishResponse.code === 200 ? dishResponse.data : [];
    
    // 加载套餐数据
    const setmealResponse = await get('/admin/setmeal/all', { sellerId: userId });
    const setmeals = setmealResponse.code === 200 ? setmealResponse.data : [];
    
    // 合并数据
    products.value = [
      ...dishes.map(dish => ({ ...dish, type: 'dish', sortCategory: dish.sortCategory || null, uniqueId: `dish_${dish.id}` })),
      ...setmeals.map(setmeal => ({ ...setmeal, type: 'setmeal', sortCategory: setmeal.sortCategory || null, uniqueId: `setmeal_${setmeal.id}` }))
    ];
    
    const assignable = categories.value.filter(isAssignableSortCategory);
    const defaultSid = assignable.length > 0 ? assignable[0].id : null;
    products.value.forEach((product) => {
      let sid = product.sortCategory;
      if (sid == null || sid === '') {
        if (defaultSid != null) {
          product.sortCategory = defaultSid;
        }
        return;
      }
      const cat = categories.value.find((c) => String(c.id) === String(sid));
      if (!cat || !isAssignableSortCategory(cat)) {
        product.sortCategory = defaultSid;
      }
    });
    
    // 按sort字段排序
    products.value.sort((a, b) => (a.sort || 0) - (b.sort || 0));
    originalOrder.value = products.value.map(item => item.id);
    originalProducts.value = JSON.parse(JSON.stringify(products.value));
  } catch (error) {
    console.error('加载商品数据失败:', error);
  }
};

// 加载分类数据
const loadCategories = async () => {
  try {
    const userId = store.user.id;
    // 从API加载分类数据
    const response = await get('/admin/sort/category/all', { sellerId: userId });
    if (response.code === 200 && response.data && response.data.length > 0) {
      categories.value = response.data.map((category, idx) => ({
        id: category.id,
        name: category.name,
        sort: category.sort ?? idx,
        sellerId: category.sellerId,
        reviewStatus: category.reviewStatus
      }));
    } else {
      // 如果没有分类数据，创建一个默认分类
      categories.value = [
        { id: 1, name: '默认分类', sellerId: userId, reviewStatus: 0 }
      ];
    }
    originalCategoryOrder.value = categories.value.map(item => item.id);
  } catch (error) {
    console.error('加载分类数据失败:', error);
    const userId = store.user.id;
    categories.value = [{ id: 1, name: '默认分类', sellerId: userId, reviewStatus: 0 }];
    originalCategoryOrder.value = categories.value.map((item) => item.id);
  }
};

// 保存排序
const saveSort = async () => {
  try {
    // 重新组织商品数据，按分类排序
    let sortIndex = 0;
    const allProducts = [];

    const ungrouped = products.value.filter(
      (p) => p.sortCategory == null || p.sortCategory === ''
    );
    ungrouped.forEach((product) => {
      product.sort = sortIndex++;
      allProducts.push(product);
    });

    // 按分类顺序处理商品（仅已归类到具体分类 id 的）
    categories.value.forEach((category) => {
      const categoryProducts = products.value.filter(
        (p) => String(p.sortCategory) === String(category.id)
      );
      categoryProducts.forEach((product) => {
        product.sort = sortIndex++;
        allProducts.push(product);
      });
    });
    
    // 分离菜品和套餐
    const dishes = allProducts.filter(item => item.type === 'dish');
    const setmeals = allProducts.filter(item => item.type === 'setmeal');
    
    const userId = store.user.id;
    // 保存菜品排序和分类
    if (dishes.length > 0) {
      const dishData = dishes.map((item) => ({
        id: item.id,
        sort: item.sort,
        sortCategory: item.sortCategory
      }));
      const dishResponse = await put('/admin/dish/sort', dishData, { params: { sellerId: userId } });
      console.log('保存菜品排序成功:', dishResponse);
    }
    
    // 保存套餐排序和分类
    if (setmeals.length > 0) {
      const setmealData = setmeals.map((item) => ({
        id: item.id,
        sort: item.sort,
        sortCategory: item.sortCategory
      }));
      const setmealResponse = await put('/admin/setmeal/sort', setmealData, { params: { sellerId: userId } });
      console.log('保存套餐排序成功:', setmealResponse);
    }
    
    // 保存分类排序
    const categoryData = categories.value.map((category, index) => ({
      id: category.id,
      name: category.name,
      sort: index,
      sellerId: category.sellerId || userId
    }));
    if (categoryData.length > 0) {
      const categoryResponse = await put('/admin/sort/category/sort', categoryData, { params: { sellerId: userId } });
      console.log('保存分类排序成功:', categoryResponse);
    }
    
    // 更新原始数据
    originalOrder.value = allProducts.map(item => item.id);
    originalCategoryOrder.value = categories.value.map(item => item.id);
    originalProducts.value = JSON.parse(JSON.stringify(allProducts));
    uni.showToast({ title: '已保存', icon: 'success' });
  } catch (error) {
    console.error('保存排序失败:', error);
    uni.showToast({ title: '保存失败', icon: 'none' });
  }
};

// 分类拖拽开始
const touchStartCategory = (event, category, index) => {
  draggingCategory.value = category.id;
  draggingCategoryIndex.value = index;
  draggingStartY.value = event.touches[0].clientY;
};

const DRAG_SWAP_PX = 28;

// 分类拖拽移动（仅左侧手柄触发，不与商品拖拽冲突）
const touchMoveCategory = (event) => {
  if (!draggingCategory.value) return;

  const currentY = event.touches[0].clientY;
  const deltaY = currentY - draggingStartY.value;

  if (Math.abs(deltaY) > DRAG_SWAP_PX) {
    const targetIndex = deltaY > 0 ? draggingCategoryIndex.value + 1 : draggingCategoryIndex.value - 1;

    if (targetIndex >= 0 && targetIndex < categories.value.length) {
      const draggingItem = categories.value[draggingCategoryIndex.value];
      categories.value.splice(draggingCategoryIndex.value, 1);
      categories.value.splice(targetIndex, 0, draggingItem);
      draggingCategoryIndex.value = targetIndex;
      draggingStartY.value = currentY;
    }
  }
};

// 分类拖拽结束
const touchEndCategory = () => {
  draggingCategory.value = null;
  draggingCategoryIndex.value = -1;
};

// 商品拖拽开始
const touchStartProduct = (event, product, index, categoryId) => {
  draggingProduct.value = product.uniqueId;
  draggingProductIndex.value = index;
  draggingCategoryId.value = categoryId;
  draggingStartY.value = event.touches[0].clientY;
};

// 商品拖拽移动
const touchMoveProduct = (event) => {
  if (!draggingProduct.value) return;

  const currentY = event.touches[0].clientY;
  const deltaY = currentY - draggingStartY.value;

  if (Math.abs(deltaY) > DRAG_SWAP_PX) {
    const cid = draggingCategoryId.value;
    const currentList = getCategoryProductListForDrag(cid);
    const targetIndex = deltaY > 0 ? draggingProductIndex.value + 1 : draggingProductIndex.value - 1;

    if (targetIndex >= 0 && targetIndex < currentList.length) {
      const draggingItem = currentList[draggingProductIndex.value];

      const productIndex = products.value.findIndex((p) => p.uniqueId === draggingItem.uniqueId);
      if (productIndex > -1) {
        products.value.splice(productIndex, 1);
      }

      const categoryProductsStartIndex =
        cid === UNGROUPED_KEY
          ? products.value.findIndex((p) => p.sortCategory == null || p.sortCategory === '')
          : products.value.findIndex((p) => String(p.sortCategory) === String(cid));
      const insertIndex =
        categoryProductsStartIndex === -1
          ? products.value.length
          : categoryProductsStartIndex + targetIndex;

      if (cid === UNGROUPED_KEY) {
        draggingItem.sortCategory = null;
      } else {
        draggingItem.sortCategory = cid;
      }

      products.value.splice(insertIndex, 0, draggingItem);
      draggingProductIndex.value = targetIndex;
      draggingStartY.value = currentY;
    }
  }
};

// 商品拖拽结束
const touchEndProduct = () => {
  draggingProduct.value = null;
  draggingProductIndex.value = -1;
  draggingCategoryId.value = '';
};

// 显示添加分类弹窗
const showAddCategoryModal = () => {
  categoryName.value = '';
  editingCategory.value = null;
  showCategoryModal.value = true;
};

// 编辑分类
const editCategory = (category) => {
  categoryName.value = category.name;
  editingCategory.value = category;
  showCategoryModal.value = true;
};

// 保存分类
const saveCategory = async () => {
  if (!categoryName.value.trim()) {
    uni.showToast({ title: '请输入分类名称', icon: 'none' });
    return;
  }
  
  try {
    const userId = store.user.id;
    if (editingCategory.value) {
      // 编辑现有分类
      const response = await put('/admin/sort/category/update', {
        id: editingCategory.value.id,
        name: categoryName.value.trim(),
        sort:
          editingCategory.value.sort ??
          categories.value.findIndex(
            (c) => String(c.id) === String(editingCategory.value.id)
          )
      }, {
        params: { operatorId: userId, sellerId: userId }
      });
      
      if (response.code === 200) {
        const index = categories.value.findIndex(
          (cat) => String(cat.id) === String(editingCategory.value.id)
        );
        if (index > -1) {
          categories.value[index].name = categoryName.value.trim();
          const rs = response.data?.reviewStatus;
          if (rs !== undefined && rs !== null) {
            categories.value[index].reviewStatus = rs;
          } else if (response.message && response.message.includes('平台审核')) {
            categories.value[index].reviewStatus = 0;
          }
        }
        if (response.message && response.message.includes('平台审核')) {
          uni.showModal({
            title: '已提交审核',
            content: response.message,
            showCancel: false
          });
        }
      } else {
        uni.showToast({ title: '编辑分类失败', icon: 'none' });
        return;
      }
    } else {
      const response = await post('/admin/sort/category/add', {
        name: categoryName.value.trim(),
        sort: categories.value.length
      }, {
        params: { operatorId: userId, sellerId: userId }
      });
      
      if (response.code === 200 && response.data) {
        const row = response.data;
        categories.value.push({
          id: row.id,
          name: row.name || categoryName.value.trim(),
          sort: row.sort ?? categories.value.length,
          sellerId: row.sellerId || userId,
          reviewStatus: row.reviewStatus !== undefined && row.reviewStatus !== null ? row.reviewStatus : 0
        });
        originalCategoryOrder.value = categories.value.map((c) => c.id);
        showCategoryModal.value = false;
        categoryName.value = '';
        editingCategory.value = null;
        uni.showToast({ title: '已添加分类', icon: 'success' });
        return;
      }
      uni.showToast({ title: response.message || '添加分类失败', icon: 'none' });
      return;
    }
    
    showCategoryModal.value = false;
    // 编辑分类时更新本地数据
    await saveSort();
  } catch (error) {
    console.error('保存分类失败:', error);
    uni.showToast({ title: '保存分类失败', icon: 'none' });
  }
};

// 删除分类（del 须传第三参数才能把 sellerId 拼到 query，否则 delete 请求会缺参）
const deleteCategory = async (categoryId) => {
  uni.showModal({
    title: '确认删除',
    content: '删除分类后，分类中的商品将移到其他分类',
    success: async (res) => {
      if (!res.confirm) return;
      if (categories.value.length <= 1) {
        uni.showToast({ title: '至少需要保留一个分类', icon: 'none' });
        return;
      }
      try {
        const userId = store.user.id;
        const response = await del(
          `/admin/sort/category/delete/${categoryId}`,
          null,
          { params: { sellerId: userId } }
        );

        if (response.code === 200) {
          let defaultCategoryId = categories.value.find(
            (cat) => String(cat.id) !== String(categoryId) && isAssignableSortCategory(cat)
          )?.id;
          if (!defaultCategoryId) {
            defaultCategoryId = categories.value.find(
              (cat) => String(cat.id) !== String(categoryId)
            )?.id;
          }

          if (defaultCategoryId) {
            products.value.forEach((product) => {
              if (String(product.sortCategory) === String(categoryId)) {
                product.sortCategory = defaultCategoryId;
              }
            });
          }

          categories.value = categories.value.filter(
            (cat) => String(cat.id) !== String(categoryId)
          );
          await saveSort();
        }
      } catch (error) {
        console.error('删除分类失败:', error);
      }
    }
  });
};

// 显示移动商品弹窗
const showMoveModal = (product) => {
  if (!product?.uniqueId) {
    uni.showToast({ title: '数据异常', icon: 'none' });
    return;
  }
  const list = assignableSortCategories.value;
  if (list.length === 0) {
    uni.showToast({ title: '暂无已通过审核的排序分类', icon: 'none' });
    return;
  }
  movingProduct.value = { ...product };
  let currentIndex = list.findIndex((cat) => String(cat.id) === String(product.sortCategory));
  if (currentIndex < 0) {
    currentIndex = 0;
  }
  selectedMoveCategoryIndex.value = currentIndex;
  showMoveModalFlag.value = true;
};

// 处理分类选择（各端 detail.value 可能是 string）
const handleMoveCategoryChange = (event) => {
  const v = event?.detail?.value;
  selectedMoveCategoryIndex.value = v === undefined || v === null ? 0 : Number(v);
};

// 移动商品（必须用 uniqueId：菜品与套餐 id 可能同为 1、2…）
const moveProduct = () => {
  const moving = movingProduct.value;
  if (!moving?.uniqueId) {
    showMoveModalFlag.value = false;
    return;
  }
  const idx = selectedMoveCategoryIndex.value;
  const cats = assignableSortCategories.value;
  if (idx < 0 || idx >= cats.length) {
    uni.showToast({ title: '请选择分类', icon: 'none' });
    return;
  }
  const targetCategory = cats[idx];
  const productIndex = products.value.findIndex((p) => p.uniqueId === moving.uniqueId);
  if (productIndex > -1) {
    products.value[productIndex].sortCategory = targetCategory.id;
  }
  showMoveModalFlag.value = false;
  movingProduct.value = null;
};

// 获取图片URL
const getImageUrl = (imagePath) => {
  if (!imagePath) return '';
  return resolveAssetUrl(imagePath);
};

// 页面加载时
onMounted(async () => {
  await loadCategories();
  await loadProducts();
});
</script>

<style lang="scss" scoped>
.sort-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: calc(140rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}

.sort-toolbar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 90;
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 16rpx 24rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 -4rpx 24rpx rgba(0, 0, 0, 0.06);
  border-top: 1rpx solid #f0f0f0;
  box-sizing: border-box;
}

.toolbar-btn {
  flex: 1;
  height: 88rpx;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  font-size: 30rpx;
  font-weight: 600;
  border: none;
  margin: 0;
  line-height: 1;
}
.toolbar-btn::after {
  border: none;
}

.toolbar-save {
  background: linear-gradient(135deg, #ff8a7a 0%, #ff6b6b 100%);
  color: #fff;
  box-shadow: 0 8rpx 24rpx rgba(255, 107, 107, 0.35);
}

.toolbar-add {
  flex: 0 0 auto;
  min-width: 200rpx;
  padding: 0 28rpx;
  background: #fff;
  color: #ff6b6b;
  border: 2rpx solid #ff6b6b !important;
  box-sizing: border-box;
}
.toolbar-add text {
  color: #ff6b6b;
  font-size: 28rpx;
}

.category-list {
  padding: 20rpx;
}

.category-item {
  background-color: #fff;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
  transition: box-shadow 0.25s ease, opacity 0.25s ease, transform 0.22s ease;
  overflow: hidden;

  &.dragging {
    opacity: 0.94;
    transform: scale(1.008);
    box-shadow: 0 8rpx 28rpx rgba(0, 0, 0, 0.1);
  }

  .category-header {
    display: flex;
    align-items: center;
    padding: 20rpx 24rpx 20rpx 16rpx;
    border-bottom: 1rpx solid #f0f0f0;
    gap: 12rpx;

    .category-drag-handle {
      width: 52rpx;
      flex-shrink: 0;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 8rpx 0;
    }

    .category-info {
      display: flex;
      align-items: center;
      gap: 12rpx;
      flex: 1;
      min-width: 0;

      .category-name {
        font-size: 32rpx;
        font-weight: 500;
        color: #333;
      }

      .category-audit {
        font-size: 22rpx;
        color: #e65100;
        flex-shrink: 0;
      }

      .category-count {
        font-size: 24rpx;
        color: #999;
      }
    }

    .category-actions {
      display: flex;
      gap: 16rpx;
      flex-shrink: 0;

      .action-btn {
        width: 50rpx;
        height: 50rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        background: transparent;
        border: 1rpx solid #e0e0e0;
        border-radius: 25rpx;
        padding: 0;
        box-sizing: border-box;
      }
    }
  }
  
  .product-list {
    padding: 10rpx 0;
  }
}

.product-item {
  display: flex;
  align-items: center;
  padding: 15rpx 30rpx;
  transition: background-color 0.22s ease, transform 0.22s ease;

  &.dragging {
    background-color: #faf8f8;
    transform: scale(1.006);
  }
  
  .product-handle {
    min-width: 72rpx;
    min-height: 72rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: move;
    margin-right: 8rpx;
    flex-shrink: 0;
  }
  
  .product-info {
    flex: 1;
    display: flex;
    align-items: center;
  }
  
  .product-image {
    width: 80rpx;
    height: 80rpx;
    border-radius: 8rpx;
    margin-right: 16rpx;
  }
  
  .product-details {
    flex: 1;
  }
  
  .product-name {
    font-size: 28rpx;
    color: #333;
    margin-bottom: 4rpx;
    display: block;
  }
  
  .product-price {
    font-size: 24rpx;
    color: #ff6b6b;
  }
  
  .product-actions {
    display: flex;
    align-items: center;
    gap: 16rpx;
  }
  
  .move-btn {
    min-width: 72rpx;
    min-height: 72rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: transparent;
    border: 1rpx solid #e0e0e0;
    border-radius: 36rpx;
    padding: 0;
    box-sizing: border-box;
  }
  
  .product-index {
    font-size: 24rpx;
    color: #999;
    min-width: 40rpx;
    text-align: center;
  }
}

.empty-products {
  padding: 40rpx 0;
  text-align: center;
  
  .empty-text {
    font-size: 24rpx;
    color: #999;
  }
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background-color: #fff;
  border-radius: 32rpx 32rpx 0 0;
  padding: 30rpx;
  width: 100%;
  max-height: 80vh;
  overflow-y: auto;
  
  .modal-header {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 40rpx;
    min-height: 72rpx;
    padding: 0 72rpx;

    .modal-title {
      font-size: 36rpx;
      font-weight: 600;
      color: #333;
      text-align: center;
      line-height: 1.3;
    }

    .close-btn {
      position: absolute;
      right: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 72rpx;
      height: 72rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      background: transparent;
      border: none;
      padding: 0;
      margin: 0;
      line-height: 1;
    }
    .close-btn::after {
      border: none;
    }
  }
  
  .modal-body {
    margin-bottom: 40rpx;
    
    .category-input {
      width: 100%;
      height: 80rpx;
      border: 1rpx solid #e0e0e0;
      border-radius: 8rpx;
      padding: 0 20rpx;
      font-size: 28rpx;
      color: #333;
    }
    
    .modal-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 30rpx;
      
      .modal-label {
        font-size: 28rpx;
        color: #666;
        width: 120rpx;
      }
      
      .modal-value {
        font-size: 28rpx;
        color: #333;
        flex: 1;
        text-align: right;
      }
      
      .category-picker {
        flex: 1;
        text-align: right;
      }
      
      .picker-text {
        font-size: 28rpx;
        color: #333;
      }
    }
  }
  
  .modal-footer {
    display: flex;
    gap: 20rpx;
    
    .cancel-btn,
    .confirm-btn {
      flex: 1;
      height: 80rpx;
      border-radius: 8rpx;
      font-size: 28rpx;
    }
    
    .cancel-btn {
      background-color: #f5f5f5;
      color: #666;
      border: none;
    }
    
    .confirm-btn {
      background-color: #ff6b6b;
      color: #fff;
      border: none;
    }
  }
}

/* 小程序 button 换为 view 后的按压反馈（hover-class） */
.action-btn--hover {
  opacity: 0.72;
}
.move-btn--hover {
  opacity: 0.72;
}
</style>