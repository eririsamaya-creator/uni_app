"use strict";
const common_vendor = require("../../common/vendor.js");
const store_index = require("../../store/index.js");
const api_index = require("../../api/index.js");
const utils_config = require("../../utils/config.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const store = store_index.useStore();
    const searchKeyword = common_vendor.ref("");
    const recommendedDishes = common_vendor.ref([]);
    const merchants = common_vendor.ref([]);
    const filteredMerchants = common_vendor.computed(() => {
      let result = merchants.value.filter((merchant) => merchant.dishes && merchant.dishes.length > 0);
      if (searchKeyword.value.trim()) {
        const keyword = searchKeyword.value.trim().toLowerCase();
        result = result.filter((merchant) => {
          const shopNameMatch = merchant.name.toLowerCase().includes(keyword);
          const dishMatch = merchant.dishes.some(
            (dish) => dish.name.toLowerCase().includes(keyword)
          );
          return shopNameMatch || dishMatch;
        });
      }
      return result;
    });
    common_vendor.onMounted(() => {
      if (!store.user.id) {
        common_vendor.index.navigateTo({
          url: "/pages/auth/login"
        });
        return;
      }
      loadData();
    });
    common_vendor.onPullDownRefresh(async () => {
      var _a;
      if (!((_a = store.user) == null ? void 0 : _a.id)) {
        common_vendor.index.stopPullDownRefresh();
        return;
      }
      try {
        await loadData();
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/index/index.vue:162", "下拉刷新失败:", e);
      } finally {
        common_vendor.index.stopPullDownRefresh();
      }
    });
    const loadRecommendedDishes = async () => {
      try {
        if (!store.user || !store.user.id) {
          return;
        }
        const response = await api_index.getRecommendedDishes(store.user.id, 10);
        if (response.code === 200 && response.data) {
          recommendedDishes.value = response.data.map((dish) => ({
            ...dish,
            type: "dish",
            // 固定为菜品类型
            sellerId: dish.sellerId || 1
          }));
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/index/index.vue:185", "加载推荐菜品失败:", error);
      }
    };
    const goToRecommendPage = () => {
      common_vendor.index.navigateTo({
        url: "/pages/recommend/recommend"
      });
    };
    const loadData = async () => {
      try {
        await loadRecommendedDishes();
        const shopResponse = await api_index.getShopList();
        if (shopResponse.code === 200 && shopResponse.data) {
          const shops = shopResponse.data;
          const merchantsData = [];
          for (const shop of shops) {
            const dishResponse = await api_index.getOnSaleDishes(shop.sellerId);
            const dishes = dishResponse.code === 200 ? dishResponse.data : [];
            const setmealResponse = await api_index.getOnSaleSetmeals(shop.sellerId);
            const setmeals = setmealResponse.code === 200 ? setmealResponse.data : [];
            const allItems = [
              ...dishes.map((dish) => ({
                id: dish.id,
                name: dish.name,
                price: dish.price,
                image: dish.image,
                type: "dish",
                sort: dish.sort !== null && dish.sort !== void 0 ? dish.sort : 9999,
                sortCategory: dish.sortCategory
              })),
              ...setmeals.map((setmeal) => ({
                id: setmeal.id,
                name: setmeal.name,
                price: setmeal.price,
                image: setmeal.image,
                type: "setmeal",
                sort: setmeal.sort !== null && setmeal.sort !== void 0 ? setmeal.sort : 9999,
                sortCategory: setmeal.sortCategory
              }))
            ].filter((item) => item.sortCategory != null && item.sortCategory !== void 0).sort((a, b) => a.sort - b.sort);
            merchantsData.push({
              id: shop.id,
              name: shop.name,
              image: shop.image,
              dishes: allItems,
              sellerId: shop.sellerId
            });
          }
          merchants.value = merchantsData;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/index/index.vue:254", "加载数据失败:", error);
      }
    };
    const handleDishDetail = (dishId, type, shopId) => {
      common_vendor.index.__f__("log", "at pages/index/index.vue:260", "首页点击菜品:", dishId, type, shopId);
      common_vendor.index.navigateTo({
        url: `/pages/dish/detail?id=${dishId}&type=${type}&shopId=${shopId}`
      });
    };
    const enterShop = (merchantId) => {
      common_vendor.index.navigateTo({
        url: `/pages/shop/detail?merchantId=${merchantId}`
      });
    };
    const handleSearch = () => {
      common_vendor.index.__f__("log", "at pages/index/index.vue:277", "搜索关键词:", searchKeyword.value);
    };
    const clearSearch = () => {
      searchKeyword.value = "";
      common_vendor.index.__f__("log", "at pages/index/index.vue:284", "清空搜索");
    };
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "https://via.placeholder.com/200x200?text=Dish";
      return utils_config.resolveAssetUrl(imagePath);
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.p({
          type: "right",
          size: "16",
          color: "#ff6b6b"
        }),
        b: common_vendor.o(goToRecommendPage),
        c: recommendedDishes.value.length > 0
      }, recommendedDishes.value.length > 0 ? {
        d: common_vendor.f(recommendedDishes.value.slice(0, 2), (dish, k0, i0) => {
          return {
            a: getImageUrl(dish.image),
            b: common_vendor.t(dish.name),
            c: common_vendor.t(dish.price),
            d: dish.id,
            e: common_vendor.o(($event) => handleDishDetail(dish.id, dish.type, dish.sellerId), dish.id)
          };
        })
      } : {}, {
        e: common_vendor.p({
          type: "shop",
          size: "40",
          color: "#ff6b6b"
        }),
        f: common_vendor.o(goToRecommendPage),
        g: common_vendor.p({
          type: "search",
          size: "16",
          color: "#999"
        }),
        h: common_vendor.o([($event) => searchKeyword.value = $event.detail.value, handleSearch]),
        i: common_vendor.o(handleSearch),
        j: searchKeyword.value,
        k: searchKeyword.value
      }, searchKeyword.value ? {
        l: common_vendor.o(clearSearch)
      } : {}, {
        m: common_vendor.f(filteredMerchants.value, (merchant, k0, i0) => {
          return {
            a: getImageUrl(merchant.image),
            b: common_vendor.t(merchant.name),
            c: common_vendor.f(merchant.dishes.slice(0, 3), (dish, k1, i1) => {
              return {
                a: getImageUrl(dish.image),
                b: common_vendor.t(dish.name),
                c: common_vendor.t(dish.price),
                d: dish.id,
                e: common_vendor.o(($event) => handleDishDetail(dish.id, dish.type, merchant.sellerId), dish.id)
              };
            }),
            d: "1cf27b2a-3-" + i0,
            e: common_vendor.o(($event) => enterShop(merchant.id), merchant.id),
            f: merchant.id
          };
        }),
        n: common_vendor.p({
          type: "shop",
          size: "40",
          color: "#999"
        }),
        o: filteredMerchants.value.length === 0
      }, filteredMerchants.value.length === 0 ? {
        p: common_vendor.p({
          type: "shop",
          size: "100",
          color: "#ccc"
        })
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-1cf27b2a"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/index/index.js.map
