"use strict";
const common_vendor = require("../../../common/vendor.js");
const utils_request = require("../../../utils/request.js");
const api_index = require("../../../api/index.js");
const store_index = require("../../../store/index.js");
const utils_config = require("../../../utils/config.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const _sfc_main = {
  __name: "edit",
  setup(__props) {
    const store = store_index.useStore();
    const setmealForm = common_vendor.ref({
      name: "",
      price: 0,
      description: "",
      image: "",
      status: 1,
      dishes: [],
      sortCategoryId: null
    });
    const sortCatPickerRange = common_vendor.ref([{ id: null, name: "不指定（顾客端归未分组）" }]);
    const sortCatIndex = common_vendor.ref(0);
    const syncSortCatIndex = () => {
      const id = setmealForm.value.sortCategoryId;
      const list = sortCatPickerRange.value;
      if (id == null || id === "" || id === void 0) {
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
        const res = await api_index.getSortCategories(userId);
        const raw = res.code === 200 && Array.isArray(res.data) ? res.data : [];
        const approved = raw.filter((c) => c && Number(c.reviewStatus) === 1);
        sortCatPickerRange.value = [{ id: null, name: "不指定（顾客端归未分组）" }, ...approved];
        syncSortCatIndex();
      } catch (e) {
        sortCatPickerRange.value = [{ id: null, name: "不指定（顾客端归未分组）" }];
      }
    };
    const onSortCatChange = (e) => {
      sortCatIndex.value = Number(e.detail.value || 0);
      const c = sortCatPickerRange.value[sortCatIndex.value];
      setmealForm.value.sortCategoryId = c && c.id != null ? c.id : null;
    };
    const handleStatusChange = (e) => {
      setmealForm.value.status = e.detail.value ? 1 : 0;
    };
    const isEditMode = common_vendor.ref(false);
    const setmealId = common_vendor.ref(null);
    const showSelector = common_vendor.ref(false);
    const allDishes = common_vendor.ref([]);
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
    common_vendor.onMounted(() => {
      initPage();
    });
    common_vendor.onShow(() => {
      var _a;
      if (!((_a = store.user) == null ? void 0 : _a.id))
        return;
      loadSortCategories();
    });
    const loadSetmealData = async () => {
      try {
        const userId = store.user.id;
        const response = await utils_request.get(`/admin/setmeal/get/${setmealId.value}`, { sellerId: userId });
        if (response.success || response.code === 200) {
          const setmeal = response.data;
          setmealForm.value = {
            ...setmeal,
            sortCategoryId: setmeal.sortCategory != null ? setmeal.sortCategory : null,
            dishes: setmeal.setmealDishes ? setmeal.setmealDishes.map((dish) => ({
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
        common_vendor.index.__f__("error", "at pages/admin/setmeal/edit.vue:289", "加载套餐数据失败:", error);
      }
    };
    const showDishSelector = async () => {
      try {
        const userId = store.user.id;
        const response = await utils_request.get("/admin/dish/all", { sellerId: userId });
        if (response.success || response.code === 200) {
          const list = Array.isArray(response.data) ? response.data : [];
          allDishes.value = list.filter((d) => d.reviewStatus === 1);
          showSelector.value = true;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/admin/setmeal/edit.vue:308", "加载菜品列表失败:", error);
        common_vendor.index.showToast({
          title: "加载菜品列表失败",
          icon: "none"
        });
      }
    };
    const toggleDishSelector = () => {
      showSelector.value = !showSelector.value;
    };
    const addDishToSetmeal = (dish) => {
      const isAdded = setmealForm.value.dishes.some((item) => item.id === dish.id);
      if (!isAdded) {
        setmealForm.value.dishes.push({
          id: dish.id,
          name: dish.name,
          price: dish.price,
          image: dish.image
        });
      } else {
        const index = setmealForm.value.dishes.findIndex((item) => item.id === dish.id);
        if (index > -1) {
          setmealForm.value.dishes.splice(index, 1);
        }
      }
    };
    const isDishSelected = (dishId) => {
      return setmealForm.value.dishes.some((item) => item.id === dishId);
    };
    const chooseImage = () => {
      common_vendor.index.chooseImage({
        count: 1,
        sizeType: ["original", "compressed"],
        sourceType: ["album", "camera"],
        success: (res) => {
          const tempFilePaths = res.tempFilePaths;
          common_vendor.index.uploadFile({
            url: `${utils_config.getApiBaseUrl()}/admin/setmeal/upload`,
            filePath: tempFilePaths[0],
            name: "file",
            success: (uploadRes) => {
              try {
                const response = JSON.parse(uploadRes.data);
                if (response.success || response.code === 200) {
                  setmealForm.value.image = response.data;
                } else {
                  common_vendor.index.showToast({
                    title: "图片上传失败",
                    icon: "none"
                  });
                }
              } catch (error) {
                common_vendor.index.showToast({
                  title: "图片上传失败",
                  icon: "none"
                });
              }
            },
            fail: (error) => {
              common_vendor.index.showToast({
                title: "图片上传失败",
                icon: "none"
              });
              common_vendor.index.__f__("error", "at pages/admin/setmeal/edit.vue:382", "图片上传失败:", error);
            }
          });
        }
      });
    };
    const removeDish = (index) => {
      setmealForm.value.dishes.splice(index, 1);
    };
    const saveSetmeal = async () => {
      if (!setmealForm.value.name.trim()) {
        common_vendor.index.showToast({
          title: "请输入套餐名称",
          icon: "none"
        });
        return;
      }
      if (!setmealForm.value.price || setmealForm.value.price <= 0) {
        common_vendor.index.showToast({
          title: "请输入有效的套餐价格",
          icon: "none"
        });
        return;
      }
      if (!setmealForm.value.image) {
        common_vendor.index.showToast({
          title: "请上传套餐图片",
          icon: "none"
        });
        return;
      }
      if (setmealForm.value.dishes.length === 0) {
        common_vendor.index.showToast({
          title: "请选择至少一个菜品",
          icon: "none"
        });
        return;
      }
      common_vendor.index.showLoading({
        title: "保存中..."
      });
      try {
        const userId = store.user.id;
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
        const setmealDishes = setmealForm.value.dishes.map((dish) => ({
          dish: {
            id: dish.id
          },
          name: dish.name,
          price: dish.price,
          copies: 1
          // 暂时固定为1份，实际项目中应该让用户设置
        }));
        let response;
        if (isEditMode.value) {
          response = await utils_request.put("/admin/setmeal/update", {
            setmeal: setmealData,
            setmealDishes
          }, {
            params: {
              operatorId: userId,
              sellerId: userId
            }
          });
        } else {
          response = await utils_request.post("/admin/setmeal/add", {
            setmeal: setmealData,
            setmealDishes
          }, {
            params: {
              operatorId: userId,
              sellerId: userId
            }
          });
        }
        if (response.success || response.code === 200) {
          common_vendor.index.hideLoading();
          const msg = response.message && response.message !== "成功" ? response.message : "";
          if (msg && msg.includes("平台审核")) {
            common_vendor.index.showModal({
              title: "提交成功",
              content: msg,
              showCancel: false,
              success: () => common_vendor.index.navigateBack()
            });
          } else {
            common_vendor.index.showToast({
              title: isEditMode.value ? "已保存，待平台审核后对顾客生效" : "已提交，待平台审核后对顾客生效",
              icon: "success"
            });
            common_vendor.index.navigateBack();
          }
        } else {
          common_vendor.index.hideLoading();
          common_vendor.index.showToast({
            title: response.message || "保存失败",
            icon: "none"
          });
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          title: "保存失败",
          icon: "none"
        });
        common_vendor.index.__f__("error", "at pages/admin/setmeal/edit.vue:518", "保存套餐失败:", error);
      }
    };
    const goBack = () => {
      common_vendor.index.navigateBack();
    };
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "";
      return utils_config.resolveAssetUrl(imagePath);
    };
    return (_ctx, _cache) => {
      var _a;
      return common_vendor.e({
        a: common_vendor.p({
          type: "back",
          size: "36",
          color: "#333"
        }),
        b: common_vendor.o(goBack),
        c: common_vendor.t(isEditMode.value ? "编辑套餐" : "添加套餐"),
        d: setmealForm.value.image
      }, setmealForm.value.image ? {
        e: getImageUrl(setmealForm.value.image)
      } : {
        f: common_vendor.p({
          type: "camera",
          size: "48",
          color: "#999"
        })
      }, {
        g: common_vendor.o(chooseImage),
        h: setmealForm.value.name,
        i: common_vendor.o(($event) => setmealForm.value.name = $event.detail.value),
        j: setmealForm.value.price,
        k: common_vendor.o(common_vendor.m(($event) => setmealForm.value.price = $event.detail.value, {
          number: true
        })),
        l: setmealForm.value.description,
        m: common_vendor.o(($event) => setmealForm.value.description = $event.detail.value),
        n: common_vendor.t(((_a = sortCatPickerRange.value[sortCatIndex.value]) == null ? void 0 : _a.name) || "请选择"),
        o: common_vendor.p({
          type: "arrowdown",
          size: "24",
          color: "#999"
        }),
        p: sortCatPickerRange.value,
        q: sortCatIndex.value,
        r: common_vendor.o(onSortCatChange),
        s: common_vendor.t(setmealForm.value.status === 1 ? "在售" : "停售"),
        t: setmealForm.value.status === 1,
        v: common_vendor.o(handleStatusChange),
        w: common_vendor.p({
          type: "plus",
          size: "24",
          color: "#ff6b6b"
        }),
        x: common_vendor.o(showDishSelector),
        y: common_vendor.f(setmealForm.value.dishes, (dish, index, i0) => {
          return {
            a: getImageUrl(dish.image),
            b: common_vendor.t(dish.name),
            c: common_vendor.t(dish.price.toFixed(2)),
            d: "9dde2dd4-4-" + i0,
            e: common_vendor.o(($event) => removeDish(index), dish.id),
            f: dish.id
          };
        }),
        z: common_vendor.p({
          type: "close",
          size: "24",
          color: "#ff6b6b"
        }),
        A: setmealForm.value.dishes.length === 0
      }, setmealForm.value.dishes.length === 0 ? {} : {}, {
        B: showSelector.value
      }, showSelector.value ? common_vendor.e({
        C: common_vendor.p({
          type: "close",
          size: "24",
          color: "#999"
        }),
        D: common_vendor.o(toggleDishSelector),
        E: common_vendor.f(allDishes.value, (dish, k0, i0) => {
          return {
            a: getImageUrl(dish.image),
            b: common_vendor.t(dish.name),
            c: common_vendor.t(dish.price.toFixed(2)),
            d: common_vendor.t(isDishSelected(dish.id) ? "已选" : "添加"),
            e: isDishSelected(dish.id) ? 1 : "",
            f: common_vendor.o(($event) => addDishToSetmeal(dish), dish.id),
            g: dish.id
          };
        }),
        F: allDishes.value.length === 0
      }, allDishes.value.length === 0 ? {} : {}, {
        G: common_vendor.t(setmealForm.value.dishes.length),
        H: common_vendor.o(toggleDishSelector),
        I: common_vendor.o(() => {
        }),
        J: common_vendor.o(toggleDishSelector)
      }) : {}, {
        K: common_vendor.o(saveSetmeal)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-9dde2dd4"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/setmeal/edit.js.map
