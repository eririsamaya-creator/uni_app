// 状态管理
import { reactive, ref, computed } from 'vue';
import storage from '../utils/storage';
import { getAddressList, addToCart as apiAddToCart, updateCartItem as apiUpdateCartItem, getCartList as apiGetCartList, clearCart as apiClearCart, deleteCartItem as apiDeleteCartItem } from '../api';

// 创建状态
const state = reactive({
  // 用户信息
  user: storage.getUserInfo() || {
    id: null,
    username: '',
    nickname: '',
    phone: '',
    avatar: '',
    role: 'BUYER'
  },
  
  // 购物车商品 - 按 shopId 分组 (使用数据库后，初始化为空)
  cartItems: {},
  
  // 地址列表
  addresses: [],
  
  // 订单列表
  orders: []
});

// 方法
const methods = {
  // 用户相关
  setUser(userInfo) {
    state.user = userInfo;
    storage.saveUserInfo(userInfo);
  },
  
  logout() {
    state.user = {
      id: null,
      username: '',
      nickname: '',
      phone: '',
      avatar: '',
      role: 'BUYER'
    };
    storage.removeUserInfo();
  },
  
  // 购物车相关
  async addToCart(item, shopId) {
    if (!shopId) {
      console.error('shopId is required for addToCart');
      return;
    }
    
    if (!state.user || !state.user.id) {
      console.error('用户未登录');
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }
    
    try {
      // 构建购物车数据
      const cartItem = {
        userId: state.user.id,
        shopId: shopId,
        name: item.name,
        image: item.image,
        price: item.price,
        number: item.quantity || 1
      };
      
      // 判断是菜品还是套餐
      if (item.type === 'dish' || !item.type) {
        cartItem.dishId = item.id;
      } else if (item.type === 'setmeal') {
        cartItem.setmealId = item.id;
      }
      
      console.log('添加到购物车:', cartItem);
      
      // 调用后端 API
      const response = await apiAddToCart(cartItem);
      console.log('添加到购物车响应:', response);
      
      if (response.code === 200) {
        // 重新加载购物车
        await methods.loadCartFromStorage(shopId);
      } else {
        uni.showToast({
          title: response.message || '添加失败',
          icon: 'none'
        });
      }
    } catch (error) {
      console.error('添加到购物车失败:', error);
      uni.showToast({
        title: '添加失败',
        icon: 'none'
      });
    }
  },
  
  async removeFromCart(itemId, shopId) {
    if (!state.user || !state.user.id) {
      console.error('用户未登录');
      return;
    }
    
    try {
      // 调用后端 API 删除
      const response = await apiDeleteCartItem(itemId);
      console.log('删除购物车响应:', response);
      
      if (response.code === 200) {
        // 重新加载购物车
        await methods.loadCartFromStorage(shopId);
      }
    } catch (error) {
      console.error('删除购物车失败:', error);
    }
  },
  
  async updateCartItemQuantity(itemId, quantity, shopId) {
    if (!state.user || !state.user.id) {
      console.error('用户未登录');
      return;
    }
    
    try {
      // 找到要更新的购物车项
      const cartItems = state.cartItems[shopId] || [];
      const item = cartItems.find(item => item.id === itemId);
      
      if (!item) {
        console.error('购物车项不存在');
        return;
      }
      
      // 调用后端 API 更新
      const response = await apiUpdateCartItem({
        userId: state.user.id,
        shopId: shopId,
        dishId: item.dishId,
        setmealId: item.setmealId,
        number: quantity
      });
      console.log('更新购物车响应:', response);
      
      if (response.code === 200) {
        // 重新加载购物车
        await methods.loadCartFromStorage(shopId);
      }
    } catch (error) {
      console.error('更新购物车失败:', error);
    }
  },
  
  async clearCart(shopId) {
    if (!state.user || !state.user.id) {
      console.error('用户未登录');
      return;
    }
    
    try {
      // 调用后端 API 清空
      const response = await apiClearCart(state.user.id, shopId);
      console.log('清空购物车响应:', response);
      
      if (response.code === 200) {
        state.cartItems = {};
      }
    } catch (error) {
      console.error('清空购物车失败:', error);
    }
  },
  
  async loadCartFromStorage(shopId) {
    if (!state.user || !state.user.id || !shopId) {
      state.cartItems = {};
      return;
    }
    
    try {
      // 调用后端 API 获取购物车
      const response = await apiGetCartList(state.user.id, shopId);
      console.log('获取购物车响应:', response);
      
      if (response.code === 200 && response.data) {
        // 统一用字符串作 key，避免 number / string 混用导致确认页取不到数据
        const key = String(shopId);
        const cartItemsMap = {};
        cartItemsMap[key] = response.data.map(item => ({
          id: item.id,
          name: item.name,
          price: item.price,
          image: item.image,
          quantity: item.number,
          dishId: item.dishId,
          setmealId: item.setmealId
        }));
        state.cartItems = cartItemsMap;
        console.log('加载购物车成功:', state.cartItems);
      } else {
        state.cartItems = {};
      }
    } catch (error) {
      console.error('加载购物车失败:', error);
      state.cartItems = {};
    }
  },
  
  getCartItemsByShopId(shopId) {
    if (shopId == null || shopId === '') return [];
    const s = String(shopId);
    const map = state.cartItems;
    return map[s] || map[shopId] || (Number.isFinite(Number(s)) ? map[Number(s)] : null) || [];
  },
  
  getCartCountByShopId(shopId) {
    const items = methods.getCartItemsByShopId(shopId);
    return items.reduce((total, item) => total + item.quantity, 0);
  },
  
  // 地址相关
  setAddresses(addresses) {
    state.addresses = addresses;
  },
  
  getAddressById(id) {
    // 确保类型匹配，将id转换为字符串进行比较
    const idStr = String(id);
    return state.addresses.find(address => String(address.id) === idStr);
  },
  
  removeAddress(id) {
    // 确保类型匹配，将id转换为字符串进行比较
    const idStr = String(id);
    state.addresses = state.addresses.filter(address => String(address.id) !== idStr);
  },
  
  setDefaultAddress(id) {
    // 确保类型匹配，将id转换为字符串进行比较
    const idStr = String(id);
    state.addresses.forEach(address => {
      address.isDefault = String(address.id) === idStr ? 1 : 0;
    });
  },
  
  async loadAddresses() {
    // 从API获取地址列表
    try {
      const response = await getAddressList(state.user.id);
      if (response.code === 200) {
        state.addresses = response.data;
      }
    } catch (error) {
      console.error('加载地址列表失败:', error);
    }
  },
  
  // 订单相关
  setOrders(orders) {
    state.orders = orders;
  },
  
  addOrder(order) {
    state.orders.unshift(order); // 添加到订单列表开头
    console.log('添加订单:', order);
  },
  
  updateOrderStatus(orderId, newStatus) {
    const order = state.orders.find(o => o.id === orderId);
    if (order) {
      order.status = newStatus;
      console.log('更新订单状态:', orderId, newStatus);
    }
  }
};

// 导出useStore函数
export function useStore() {
  return {
    get user() {
      return state.user;
    },
    get cartItems() {
      return state.cartItems;
    },
    get addresses() {
      return state.addresses;
    },
    get orders() {
      return state.orders;
    },
    ...methods
  };
}

export default {
  useStore
};