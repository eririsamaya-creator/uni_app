"use strict";
const common_vendor = require("../../../common/vendor.js");
const utils_request = require("../../../utils/request.js");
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
    const dishForm = common_vendor.ref({
      name: "",
      price: 0,
      description: "",
      status: 1,
      image: "",
      categoryId: null,
      sort: 0,
      tastes: []
    });
    const availableTastes = common_vendor.ref([
      "微辣",
      "中辣",
      "特辣",
      "麻辣",
      "香辣",
      "酸甜",
      "甜",
      "咸",
      "清淡",
      "原味",
      "蒜香",
      "酱香",
      "椒盐",
      "孜然",
      "黑胡椒"
    ]);
    const categories = common_vendor.ref([]);
    const categoryIndex = common_vendor.ref(-1);
    const isEditMode = common_vendor.ref(false);
    const dishId = common_vendor.ref(null);
    const selectedCategory = common_vendor.computed(() => {
      if (categoryIndex.value >= 0 && categoryIndex.value < categories.value.length) {
        return categories.value[categoryIndex.value];
      }
      return null;
    });
    const syncCategoryIndex = () => {
      if (!dishForm.value.categoryId || categories.value.length === 0) {
        categoryIndex.value = -1;
        return;
      }
      const targetId = Number(dishForm.value.categoryId);
      const index = categories.value.findIndex((cat) => Number(cat.id) === targetId);
      categoryIndex.value = index >= 0 ? index : -1;
    };
    const loadCategories = async () => {
      try {
        const userId = store.user.id;
        const response = await utils_request.get("/admin/category/approved", { sellerId: userId, type: 1, status: 1 });
        if (response.success || response.code === 200) {
          categories.value = response.data;
          syncCategoryIndex();
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/admin/dish/edit.vue:193", "加载分类列表失败:", error);
      }
    };
    common_vendor.onMounted(async () => {
      await loadCategories();
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      const options = currentPage.options;
      if (options.id) {
        isEditMode.value = true;
        dishId.value = options.id;
        loadDishData();
      }
    });
    const loadDishData = async () => {
      try {
        const userId = store.user.id;
        const response = await utils_request.get(`/admin/dish/get/${dishId.value}`, { sellerId: userId });
        if (response.success || response.code === 200) {
          const dish = response.data;
          const resolvedCategoryId = dish.categoryId ?? (dish.category ? dish.category.id : null);
          dishForm.value = {
            ...dish,
            categoryId: resolvedCategoryId,
            tastes: dish.flavors ? dish.flavors.map((flavor) => flavor.name) : []
          };
          syncCategoryIndex();
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/admin/dish/edit.vue:233", "加载菜品数据失败:", error);
      }
    };
    const chooseImage = () => {
      common_vendor.index.chooseImage({
        count: 1,
        sizeType: ["original", "compressed"],
        sourceType: ["album", "camera"],
        success: (res) => {
          const tempFilePaths = res.tempFilePaths;
          common_vendor.index.uploadFile({
            url: `${utils_config.getApiBaseUrl()}/admin/dish/upload`,
            filePath: tempFilePaths[0],
            name: "file",
            success: (uploadRes) => {
              try {
                const response = JSON.parse(uploadRes.data);
                if (response.success || response.code === 200) {
                  dishForm.value.image = response.data;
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
              common_vendor.index.__f__("error", "at pages/admin/dish/edit.vue:273", "图片上传失败:", error);
            }
          });
        }
      });
    };
    const handleCategoryChange = (e) => {
      const index = e.detail.value;
      if (index >= 0 && index < categories.value.length) {
        categoryIndex.value = index;
        dishForm.value.categoryId = categories.value[index].id;
      }
    };
    common_vendor.watch(
      () => dishForm.value.categoryId,
      () => {
        syncCategoryIndex();
      }
    );
    const handleStatusChange = (e) => {
      dishForm.value.status = e.detail.value ? 1 : 0;
    };
    const toggleTaste = (taste) => {
      const index = dishForm.value.tastes.indexOf(taste);
      if (index > -1) {
        dishForm.value.tastes.splice(index, 1);
      } else {
        dishForm.value.tastes.push(taste);
      }
    };
    const saveDish = async () => {
      if (!dishForm.value.name.trim()) {
        common_vendor.index.showToast({
          title: "请输入菜品名称",
          icon: "none"
        });
        return;
      }
      if (!dishForm.value.price || dishForm.value.price <= 0) {
        common_vendor.index.showToast({
          title: "请输入有效的菜品价格",
          icon: "none"
        });
        return;
      }
      if (!dishForm.value.categoryId) {
        common_vendor.index.showToast({
          title: "请选择所属分类",
          icon: "none"
        });
        return;
      }
      if (!dishForm.value.image) {
        common_vendor.index.showToast({
          title: "请上传菜品图片",
          icon: "none"
        });
        return;
      }
      if (!dishForm.value.tastes || dishForm.value.tastes.length === 0) {
        common_vendor.index.showToast({
          title: "请至少选择一个口味",
          icon: "none"
        });
        return;
      }
      common_vendor.index.showLoading({
        title: "保存中..."
      });
      try {
        const userId = store.user.id;
        const dishData = {
          ...dishForm.value,
          category: {
            id: dishForm.value.categoryId
          }
        };
        const flavors = dishForm.value.tastes.map((taste) => ({
          name: taste,
          value: taste
          // 根据后端数据结构调整
        }));
        let response;
        if (isEditMode.value) {
          response = await utils_request.put("/admin/dish/update", {
            dish: dishData,
            flavors,
            operatorId: userId
          }, {
            params: {
              sellerId: userId
            }
          });
        } else {
          response = await utils_request.post("/admin/dish/add", {
            dish: dishData,
            flavors,
            operatorId: userId
          }, {
            params: {
              sellerId: userId
            }
          });
        }
        if (response.success || response.code === 200) {
          common_vendor.index.hideLoading();
          const msg = response.message && response.message !== "成功" ? response.message : "";
          if (isEditMode.value && msg && msg.includes("平台审核")) {
            common_vendor.index.showModal({
              title: "提交成功",
              content: msg,
              showCancel: false,
              success: () => {
                common_vendor.index.$emit("refreshDishes");
                common_vendor.index.navigateBack();
              }
            });
          } else {
            common_vendor.index.showToast({
              title: isEditMode.value ? "修改成功" : "添加成功",
              icon: "success"
            });
            common_vendor.index.$emit("refreshDishes");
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
        common_vendor.index.__f__("error", "at pages/admin/dish/edit.vue:445", "保存菜品失败:", error);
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
      return common_vendor.e({
        a: common_vendor.p({
          type: "back",
          size: "36",
          color: "#333"
        }),
        b: common_vendor.o(goBack),
        c: common_vendor.t(isEditMode.value ? "编辑菜品" : "添加菜品"),
        d: dishForm.value.image
      }, dishForm.value.image ? {
        e: getImageUrl(dishForm.value.image)
      } : {
        f: common_vendor.p({
          type: "camera",
          size: "48",
          color: "#999"
        })
      }, {
        g: common_vendor.o(chooseImage),
        h: dishForm.value.name,
        i: common_vendor.o(($event) => dishForm.value.name = $event.detail.value),
        j: common_vendor.t(selectedCategory.value ? selectedCategory.value.name : "请选择分类"),
        k: common_vendor.p({
          type: "arrowdown",
          size: "24",
          color: "#999"
        }),
        l: categories.value,
        m: categoryIndex.value,
        n: common_vendor.o(handleCategoryChange),
        o: dishForm.value.price,
        p: common_vendor.o(common_vendor.m(($event) => dishForm.value.price = $event.detail.value, {
          number: true
        })),
        q: dishForm.value.description,
        r: common_vendor.o(($event) => dishForm.value.description = $event.detail.value),
        s: common_vendor.t(dishForm.value.status === 1 ? "在售" : "停售"),
        t: dishForm.value.status === 1,
        v: common_vendor.o(handleStatusChange),
        w: common_vendor.t(dishForm.value.tastes.length),
        x: common_vendor.f(availableTastes.value, (taste, k0, i0) => {
          return {
            a: common_vendor.t(taste),
            b: taste,
            c: dishForm.value.tastes.includes(taste) ? 1 : "",
            d: common_vendor.o(($event) => toggleTaste(taste), taste)
          };
        }),
        y: common_vendor.o(saveDish)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-55eae02e"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/dish/edit.js.map
