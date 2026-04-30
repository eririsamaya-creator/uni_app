"use strict";
const common_vendor = require("../../../common/vendor.js");
const utils_request = require("../../../utils/request.js");
const store_index = require("../../../store/index.js");
const utils_config = require("../../../utils/config.js");
const utils_reviewStatus = require("../../../utils/reviewStatus.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const UNGROUPED_KEY = "__ungrouped__";
const DRAG_SWAP_PX = 28;
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const store = store_index.useStore();
    const products = common_vendor.ref([]);
    const categories = common_vendor.ref([]);
    const isAssignableSortCategory = (c) => c && Number(c.reviewStatus) === 1;
    const assignableSortCategories = common_vendor.computed(() => categories.value.filter(isAssignableSortCategory));
    const originalOrder = common_vendor.ref([]);
    const originalCategoryOrder = common_vendor.ref([]);
    const originalProducts = common_vendor.ref([]);
    const draggingCategory = common_vendor.ref(null);
    const draggingProduct = common_vendor.ref(null);
    const draggingStartY = common_vendor.ref(0);
    const draggingCategoryIndex = common_vendor.ref(-1);
    const draggingProductIndex = common_vendor.ref(-1);
    const draggingCategoryId = common_vendor.ref("");
    const showCategoryModal = common_vendor.ref(false);
    const showMoveModalFlag = common_vendor.ref(false);
    const categoryName = common_vendor.ref("");
    const editingCategory = common_vendor.ref(null);
    const movingProduct = common_vendor.ref(null);
    const selectedMoveCategoryIndex = common_vendor.ref(-1);
    const pickerMoveIndex = common_vendor.computed(() => {
      const i = selectedMoveCategoryIndex.value;
      const len = assignableSortCategories.value.length;
      if (len === 0)
        return 0;
      if (i < 0 || i >= len)
        return 0;
      return i;
    });
    const pickerMoveLabel = common_vendor.computed(() => {
      var _a;
      const list = assignableSortCategories.value;
      const i = pickerMoveIndex.value;
      return ((_a = list[i]) == null ? void 0 : _a.name) || "请选择分类";
    });
    common_vendor.computed(() => {
      const currentProductOrder = products.value.map((item) => item.id);
      const productOrderChanged = JSON.stringify(currentProductOrder) !== JSON.stringify(originalOrder.value);
      const productCategoryChanged = products.value.some((product) => {
        const originalProduct = originalProducts.value.find((p) => p.id === product.id);
        return originalProduct && product.sortCategory !== originalProduct.sortCategory;
      });
      const currentCategoryOrder = categories.value.map((item) => item.id);
      const categoryOrderChanged = JSON.stringify(currentCategoryOrder) !== JSON.stringify(originalCategoryOrder.value);
      return productOrderChanged || productCategoryChanged || categoryOrderChanged;
    });
    const getUngroupedProducts = () => {
      return products.value.filter(
        (product) => product.sortCategory == null || product.sortCategory === ""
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
    const loadProducts = async () => {
      try {
        const userId = store.user.id;
        const dishResponse = await utils_request.get("/admin/dish/all", { sellerId: userId });
        const dishes = dishResponse.code === 200 ? dishResponse.data : [];
        const setmealResponse = await utils_request.get("/admin/setmeal/all", { sellerId: userId });
        const setmeals = setmealResponse.code === 200 ? setmealResponse.data : [];
        products.value = [
          ...dishes.map((dish) => ({ ...dish, type: "dish", sortCategory: dish.sortCategory || null, uniqueId: `dish_${dish.id}` })),
          ...setmeals.map((setmeal) => ({ ...setmeal, type: "setmeal", sortCategory: setmeal.sortCategory || null, uniqueId: `setmeal_${setmeal.id}` }))
        ];
        const assignable = categories.value.filter(isAssignableSortCategory);
        const defaultSid = assignable.length > 0 ? assignable[0].id : null;
        products.value.forEach((product) => {
          let sid = product.sortCategory;
          if (sid == null || sid === "") {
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
        products.value.sort((a, b) => (a.sort || 0) - (b.sort || 0));
        originalOrder.value = products.value.map((item) => item.id);
        originalProducts.value = JSON.parse(JSON.stringify(products.value));
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/admin/sort/index.vue:346", "加载商品数据失败:", error);
      }
    };
    const loadCategories = async () => {
      try {
        const userId = store.user.id;
        const response = await utils_request.get("/admin/sort/category/all", { sellerId: userId });
        if (response.code === 200 && response.data && response.data.length > 0) {
          categories.value = response.data.map((category, idx) => ({
            id: category.id,
            name: category.name,
            sort: category.sort ?? idx,
            sellerId: category.sellerId,
            reviewStatus: category.reviewStatus
          }));
        } else {
          categories.value = [
            { id: 1, name: "默认分类", sellerId: userId, reviewStatus: 0 }
          ];
        }
        originalCategoryOrder.value = categories.value.map((item) => item.id);
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/admin/sort/index.vue:372", "加载分类数据失败:", error);
        const userId = store.user.id;
        categories.value = [{ id: 1, name: "默认分类", sellerId: userId, reviewStatus: 0 }];
        originalCategoryOrder.value = categories.value.map((item) => item.id);
      }
    };
    const saveSort = async () => {
      try {
        let sortIndex = 0;
        const allProducts = [];
        const ungrouped = products.value.filter(
          (p) => p.sortCategory == null || p.sortCategory === ""
        );
        ungrouped.forEach((product) => {
          product.sort = sortIndex++;
          allProducts.push(product);
        });
        categories.value.forEach((category) => {
          const categoryProducts = products.value.filter(
            (p) => String(p.sortCategory) === String(category.id)
          );
          categoryProducts.forEach((product) => {
            product.sort = sortIndex++;
            allProducts.push(product);
          });
        });
        const dishes = allProducts.filter((item) => item.type === "dish");
        const setmeals = allProducts.filter((item) => item.type === "setmeal");
        const userId = store.user.id;
        if (dishes.length > 0) {
          const dishData = dishes.map((item) => ({
            id: item.id,
            sort: item.sort,
            sortCategory: item.sortCategory
          }));
          const dishResponse = await utils_request.put("/admin/dish/sort", dishData, { params: { sellerId: userId } });
          common_vendor.index.__f__("log", "at pages/admin/sort/index.vue:418", "保存菜品排序成功:", dishResponse);
        }
        if (setmeals.length > 0) {
          const setmealData = setmeals.map((item) => ({
            id: item.id,
            sort: item.sort,
            sortCategory: item.sortCategory
          }));
          const setmealResponse = await utils_request.put("/admin/setmeal/sort", setmealData, { params: { sellerId: userId } });
          common_vendor.index.__f__("log", "at pages/admin/sort/index.vue:429", "保存套餐排序成功:", setmealResponse);
        }
        const categoryData = categories.value.map((category, index) => ({
          id: category.id,
          name: category.name,
          sort: index,
          sellerId: category.sellerId || userId
        }));
        if (categoryData.length > 0) {
          const categoryResponse = await utils_request.put("/admin/sort/category/sort", categoryData, { params: { sellerId: userId } });
          common_vendor.index.__f__("log", "at pages/admin/sort/index.vue:441", "保存分类排序成功:", categoryResponse);
        }
        originalOrder.value = allProducts.map((item) => item.id);
        originalCategoryOrder.value = categories.value.map((item) => item.id);
        originalProducts.value = JSON.parse(JSON.stringify(allProducts));
        common_vendor.index.showToast({ title: "已保存", icon: "success" });
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/admin/sort/index.vue:450", "保存排序失败:", error);
        common_vendor.index.showToast({ title: "保存失败", icon: "none" });
      }
    };
    const touchStartCategory = (event, category, index) => {
      draggingCategory.value = category.id;
      draggingCategoryIndex.value = index;
      draggingStartY.value = event.touches[0].clientY;
    };
    const touchMoveCategory = (event) => {
      if (!draggingCategory.value)
        return;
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
    const touchEndCategory = () => {
      draggingCategory.value = null;
      draggingCategoryIndex.value = -1;
    };
    const touchStartProduct = (event, product, index, categoryId) => {
      draggingProduct.value = product.uniqueId;
      draggingProductIndex.value = index;
      draggingCategoryId.value = categoryId;
      draggingStartY.value = event.touches[0].clientY;
    };
    const touchMoveProduct = (event) => {
      if (!draggingProduct.value)
        return;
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
          const categoryProductsStartIndex = cid === UNGROUPED_KEY ? products.value.findIndex((p) => p.sortCategory == null || p.sortCategory === "") : products.value.findIndex((p) => String(p.sortCategory) === String(cid));
          const insertIndex = categoryProductsStartIndex === -1 ? products.value.length : categoryProductsStartIndex + targetIndex;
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
    const touchEndProduct = () => {
      draggingProduct.value = null;
      draggingProductIndex.value = -1;
      draggingCategoryId.value = "";
    };
    const showAddCategoryModal = () => {
      categoryName.value = "";
      editingCategory.value = null;
      showCategoryModal.value = true;
    };
    const editCategory = (category) => {
      categoryName.value = category.name;
      editingCategory.value = category;
      showCategoryModal.value = true;
    };
    const saveCategory = async () => {
      var _a;
      if (!categoryName.value.trim()) {
        common_vendor.index.showToast({ title: "请输入分类名称", icon: "none" });
        return;
      }
      try {
        const userId = store.user.id;
        if (editingCategory.value) {
          const response = await utils_request.put("/admin/sort/category/update", {
            id: editingCategory.value.id,
            name: categoryName.value.trim(),
            sort: editingCategory.value.sort ?? categories.value.findIndex(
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
              const rs = (_a = response.data) == null ? void 0 : _a.reviewStatus;
              if (rs !== void 0 && rs !== null) {
                categories.value[index].reviewStatus = rs;
              } else if (response.message && response.message.includes("平台审核")) {
                categories.value[index].reviewStatus = 0;
              }
            }
            if (response.message && response.message.includes("平台审核")) {
              common_vendor.index.showModal({
                title: "已提交审核",
                content: response.message,
                showCancel: false
              });
            }
          } else {
            common_vendor.index.showToast({ title: "编辑分类失败", icon: "none" });
            return;
          }
        } else {
          const response = await utils_request.post("/admin/sort/category/add", {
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
              reviewStatus: row.reviewStatus !== void 0 && row.reviewStatus !== null ? row.reviewStatus : 0
            });
            originalCategoryOrder.value = categories.value.map((c) => c.id);
            showCategoryModal.value = false;
            categoryName.value = "";
            editingCategory.value = null;
            common_vendor.index.showToast({ title: "已添加分类", icon: "success" });
            return;
          }
          common_vendor.index.showToast({ title: response.message || "添加分类失败", icon: "none" });
          return;
        }
        showCategoryModal.value = false;
        await saveSort();
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/admin/sort/index.vue:640", "保存分类失败:", error);
        common_vendor.index.showToast({ title: "保存分类失败", icon: "none" });
      }
    };
    const deleteCategory = async (categoryId) => {
      common_vendor.index.showModal({
        title: "确认删除",
        content: "删除分类后，分类中的商品将移到其他分类",
        success: async (res) => {
          var _a, _b;
          if (!res.confirm)
            return;
          if (categories.value.length <= 1) {
            common_vendor.index.showToast({ title: "至少需要保留一个分类", icon: "none" });
            return;
          }
          try {
            const userId = store.user.id;
            const response = await utils_request.del(
              `/admin/sort/category/delete/${categoryId}`,
              null,
              { params: { sellerId: userId } }
            );
            if (response.code === 200) {
              let defaultCategoryId = (_a = categories.value.find(
                (cat) => String(cat.id) !== String(categoryId) && isAssignableSortCategory(cat)
              )) == null ? void 0 : _a.id;
              if (!defaultCategoryId) {
                defaultCategoryId = (_b = categories.value.find(
                  (cat) => String(cat.id) !== String(categoryId)
                )) == null ? void 0 : _b.id;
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
            common_vendor.index.__f__("error", "at pages/admin/sort/index.vue:688", "删除分类失败:", error);
          }
        }
      });
    };
    const showMoveModal = (product) => {
      if (!(product == null ? void 0 : product.uniqueId)) {
        common_vendor.index.showToast({ title: "数据异常", icon: "none" });
        return;
      }
      const list = assignableSortCategories.value;
      if (list.length === 0) {
        common_vendor.index.showToast({ title: "暂无已通过审核的排序分类", icon: "none" });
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
    const handleMoveCategoryChange = (event) => {
      var _a;
      const v = (_a = event == null ? void 0 : event.detail) == null ? void 0 : _a.value;
      selectedMoveCategoryIndex.value = v === void 0 || v === null ? 0 : Number(v);
    };
    const moveProduct = () => {
      const moving = movingProduct.value;
      if (!(moving == null ? void 0 : moving.uniqueId)) {
        showMoveModalFlag.value = false;
        return;
      }
      const idx = selectedMoveCategoryIndex.value;
      const cats = assignableSortCategories.value;
      if (idx < 0 || idx >= cats.length) {
        common_vendor.index.showToast({ title: "请选择分类", icon: "none" });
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
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "";
      return utils_config.resolveAssetUrl(imagePath);
    };
    common_vendor.onMounted(async () => {
      await loadCategories();
      await loadProducts();
    });
    return (_ctx, _cache) => {
      var _a;
      return common_vendor.e({
        a: getUngroupedProducts().length > 0
      }, getUngroupedProducts().length > 0 ? {
        b: common_vendor.p({
          type: "info-filled",
          size: "28",
          color: "#ff9800"
        }),
        c: common_vendor.t(getUngroupedProducts().length),
        d: common_vendor.f(getUngroupedProducts(), (product, index, i0) => {
          return {
            a: "fb7e7424-1-" + i0,
            b: common_vendor.o(($event) => touchStartProduct($event, product, index, UNGROUPED_KEY), product.uniqueId),
            c: common_vendor.o(touchMoveProduct, product.uniqueId),
            d: common_vendor.o(touchEndProduct, product.uniqueId),
            e: getImageUrl(product.image),
            f: common_vendor.t(product.name),
            g: common_vendor.t(product.price.toFixed(2)),
            h: "fb7e7424-2-" + i0,
            i: common_vendor.o(($event) => showMoveModal(product), product.uniqueId),
            j: common_vendor.t(index + 1),
            k: product.uniqueId,
            l: draggingProduct.value === product.uniqueId ? 1 : ""
          };
        }),
        e: common_vendor.p({
          type: "navigate",
          size: "20",
          color: "#999"
        }),
        f: common_vendor.p({
          type: "arrow-right",
          size: "20",
          color: "#666"
        })
      } : {}, {
        g: common_vendor.f(categories.value, (category, catIndex, i0) => {
          return common_vendor.e({
            a: "fb7e7424-3-" + i0,
            b: common_vendor.o(($event) => touchStartCategory($event, category, catIndex), category.id),
            c: common_vendor.o(touchMoveCategory, category.id),
            d: common_vendor.o(touchEndCategory, category.id),
            e: "fb7e7424-4-" + i0,
            f: common_vendor.t(category.name),
            g: common_vendor.t(common_vendor.unref(utils_reviewStatus.reviewStatusLabel)(category.reviewStatus)),
            h: common_vendor.t(getCategoryProducts(category.id).length),
            i: "fb7e7424-5-" + i0,
            j: common_vendor.o(($event) => editCategory(category), category.id),
            k: "fb7e7424-6-" + i0,
            l: common_vendor.o(($event) => deleteCategory(category.id), category.id),
            m: common_vendor.f(getCategoryProducts(category.id), (product, index, i1) => {
              return {
                a: "fb7e7424-7-" + i0 + "-" + i1,
                b: common_vendor.o(($event) => touchStartProduct($event, product, index, category.id), product.uniqueId),
                c: common_vendor.o(touchMoveProduct, product.uniqueId),
                d: common_vendor.o(touchEndProduct, product.uniqueId),
                e: getImageUrl(product.image),
                f: common_vendor.t(product.name),
                g: common_vendor.t(product.price.toFixed(2)),
                h: "fb7e7424-8-" + i0 + "-" + i1,
                i: common_vendor.o(($event) => showMoveModal(product), product.uniqueId),
                j: common_vendor.t(index + 1),
                k: product.uniqueId,
                l: draggingProduct.value === product.uniqueId ? 1 : "",
                m: product.id
              };
            }),
            n: getCategoryProducts(category.id).length === 0
          }, getCategoryProducts(category.id).length === 0 ? {} : {}, {
            o: category.id,
            p: draggingCategory.value === category.id ? 1 : "",
            q: category.id
          });
        }),
        h: common_vendor.p({
          type: "navigate",
          size: "22",
          color: "#ccc"
        }),
        i: common_vendor.p({
          type: "folder",
          size: "28",
          color: "#ff6b6b"
        }),
        j: common_vendor.p({
          type: "compose",
          size: "20",
          color: "#666"
        }),
        k: common_vendor.p({
          type: "trash",
          size: "20",
          color: "#ff6b6b"
        }),
        l: common_vendor.p({
          type: "navigate",
          size: "20",
          color: "#999"
        }),
        m: common_vendor.p({
          type: "arrow-right",
          size: "20",
          color: "#666"
        }),
        n: common_vendor.o(saveSort),
        o: common_vendor.p({
          type: "plus",
          size: "22",
          color: "#ff6b6b"
        }),
        p: common_vendor.o(showAddCategoryModal),
        q: showCategoryModal.value
      }, showCategoryModal.value ? {
        r: common_vendor.t(editingCategory.value ? "编辑分类" : "添加分类"),
        s: common_vendor.p({
          type: "closeempty",
          size: "22",
          color: "#999"
        }),
        t: common_vendor.o(($event) => showCategoryModal.value = false),
        v: categoryName.value,
        w: common_vendor.o(($event) => categoryName.value = $event.detail.value),
        x: common_vendor.o(($event) => showCategoryModal.value = false),
        y: common_vendor.o(saveCategory),
        z: common_vendor.o(() => {
        }),
        A: common_vendor.o(($event) => showCategoryModal.value = false)
      } : {}, {
        B: showMoveModalFlag.value
      }, showMoveModalFlag.value ? {
        C: common_vendor.p({
          type: "closeempty",
          size: "22",
          color: "#999"
        }),
        D: common_vendor.o(($event) => showMoveModalFlag.value = false),
        E: common_vendor.t((_a = movingProduct.value) == null ? void 0 : _a.name),
        F: common_vendor.t(pickerMoveLabel.value),
        G: assignableSortCategories.value,
        H: pickerMoveIndex.value,
        I: common_vendor.o(handleMoveCategoryChange),
        J: common_vendor.o(($event) => showMoveModalFlag.value = false),
        K: common_vendor.o(moveProduct),
        L: common_vendor.o(() => {
        }),
        M: common_vendor.o(($event) => showMoveModalFlag.value = false)
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-fb7e7424"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/sort/index.js.map
