"use strict";
const common_vendor = require("../../../common/vendor.js");
const utils_request = require("../../../utils/request.js");
const api_index = require("../../../api/index.js");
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
const _sfc_main = {
  __name: "list",
  setup(__props) {
    const store = store_index.useStore();
    const categoryId = common_vendor.ref(null);
    const categoryName = common_vendor.ref("");
    common_vendor.onLoad((options) => {
      if (options == null ? void 0 : options.categoryId) {
        categoryId.value = parseInt(options.categoryId);
        categoryName.value = options.categoryName ? decodeURIComponent(options.categoryName) : "";
        const sub = categoryName.value ? `${categoryName.value} · 菜品` : "菜品管理";
        common_vendor.index.setNavigationBarTitle({ title: sub });
      }
    });
    const dishes = common_vendor.ref([]);
    const searchKeyword = common_vendor.ref("");
    const batchMode = common_vendor.ref(false);
    const selectedIds = common_vendor.ref([]);
    const filteredDishes = common_vendor.computed(() => {
      let result = dishes.value;
      if (categoryId.value) {
        result = result.filter((dish) => dish.categoryId === categoryId.value);
      }
      const keyword = searchKeyword.value.trim().toLowerCase();
      if (keyword) {
        result = result.filter((dish) => String(dish.name || "").toLowerCase().includes(keyword));
      }
      return result;
    });
    const selectedCount = common_vendor.computed(() => selectedIds.value.length);
    const handleSearch = () => {
    };
    const onDishRowTap = (id) => {
      if (batchMode.value)
        toggleSelect(id);
    };
    const toggleBatchMode = () => {
      batchMode.value = !batchMode.value;
      selectedIds.value = [];
    };
    const isSelected = (id) => selectedIds.value.includes(id);
    const toggleSelect = (id) => {
      const arr = [...selectedIds.value];
      const i = arr.indexOf(id);
      if (i >= 0)
        arr.splice(i, 1);
      else
        arr.push(id);
      selectedIds.value = arr;
    };
    const selectAllFiltered = () => {
      const ids = new Set(selectedIds.value);
      filteredDishes.value.forEach((d) => ids.add(d.id));
      selectedIds.value = Array.from(ids);
    };
    const goToAddDish = () => {
      common_vendor.index.navigateTo({ url: "/pages/admin/dish/edit" });
    };
    const goToEditDish = (dishId) => {
      common_vendor.index.navigateTo({ url: `/pages/admin/dish/edit?id=${dishId}` });
    };
    const deleteDish = async (dishId) => {
      common_vendor.index.showModal({
        title: "确认删除",
        content: "确定要删除这个菜品吗？",
        success: async (res) => {
          if (res.confirm) {
            try {
              const userId = store.user.id;
              const response = await utils_request.del(`/admin/dish/delete/${dishId}`, null, { params: { sellerId: userId } });
              if (response.success || response.code === 200) {
                dishes.value = dishes.value.filter((dish) => dish.id !== dishId);
                common_vendor.index.showToast({ title: "删除成功", icon: "success" });
              }
            } catch (error) {
              common_vendor.index.showToast({ title: "删除失败", icon: "none" });
            }
          }
        }
      });
    };
    const batchDelete = () => {
      const ids = [...selectedIds.value];
      if (!ids.length)
        return;
      common_vendor.index.showModal({
        title: "批量删除",
        content: `确定删除选中的 ${ids.length} 个菜品？`,
        success: async (res) => {
          if (!res.confirm)
            return;
          try {
            const userId = store.user.id;
            await api_index.batchDeleteDish(ids, userId);
            dishes.value = dishes.value.filter((d) => !ids.includes(d.id));
            selectedIds.value = [];
            common_vendor.index.showToast({ title: "已删除", icon: "success" });
          } catch (e) {
            common_vendor.index.showToast({ title: "删除失败", icon: "none" });
          }
        }
      });
    };
    const batchSetStatus = (status) => {
      const ids = [...selectedIds.value];
      if (!ids.length)
        return;
      const label = status === 1 ? "起售" : "停售";
      common_vendor.index.showModal({
        title: `批量${label}`,
        content: `将选中的 ${ids.length} 个菜品设为${label}？`,
        success: async (res) => {
          if (!res.confirm)
            return;
          try {
            const userId = store.user.id;
            await api_index.batchUpdateDishStatus(ids, status, userId, userId);
            dishes.value = dishes.value.map(
              (d) => ids.includes(d.id) ? { ...d, status } : d
            );
            selectedIds.value = [];
            common_vendor.index.showToast({ title: "已更新", icon: "success" });
          } catch (e) {
            common_vendor.index.showToast({ title: "操作失败", icon: "none" });
          }
        }
      });
    };
    const loadDishes = async () => {
      try {
        const userId = store.user.id;
        const response = await utils_request.get("/admin/dish/all", { sellerId: userId });
        if (response.success || response.code === 200) {
          dishes.value = response.data;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/admin/dish/list.vue:232", "加载菜品列表失败:", error);
      }
    };
    common_vendor.onMounted(() => {
      loadDishes();
    });
    common_vendor.onShow(() => {
      loadDishes();
    });
    common_vendor.index.$on("refreshDishes", () => {
      loadDishes();
    });
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "";
      return utils_config.resolveAssetUrl(imagePath);
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.t(batchMode.value ? "退出批量" : "批量操作"),
        b: common_vendor.o(toggleBatchMode),
        c: batchMode.value
      }, batchMode.value ? {
        d: !selectedCount.value,
        e: common_vendor.o(batchDelete),
        f: !selectedCount.value,
        g: common_vendor.o(($event) => batchSetStatus(0)),
        h: !selectedCount.value,
        i: common_vendor.o(($event) => batchSetStatus(1)),
        j: common_vendor.o(selectAllFiltered)
      } : {}, {
        k: common_vendor.o([($event) => searchKeyword.value = $event.detail.value, handleSearch]),
        l: searchKeyword.value,
        m: common_vendor.p({
          type: "search",
          size: "24",
          color: "#999"
        }),
        n: common_vendor.f(filteredDishes.value, (dish, k0, i0) => {
          return common_vendor.e(batchMode.value ? common_vendor.e({
            a: isSelected(dish.id)
          }, isSelected(dish.id) ? {} : {}, {
            b: common_vendor.n(isSelected(dish.id) ? "on" : ""),
            c: common_vendor.o(($event) => toggleSelect(dish.id), dish.id)
          }) : {}, {
            d: getImageUrl(dish.image),
            e: common_vendor.t(dish.name),
            f: common_vendor.t(dish.price.toFixed(2)),
            g: common_vendor.t(common_vendor.unref(utils_reviewStatus.reviewStatusLabel)(dish.reviewStatus)),
            h: common_vendor.t(dish.status === 1 ? "在售" : "停售"),
            i: common_vendor.n(dish.status === 1 ? "status-on" : "status-off")
          }, !batchMode.value ? {
            j: "1113bdb8-1-" + i0,
            k: common_vendor.p({
              type: "compose",
              size: "24",
              color: "#666"
            }),
            l: common_vendor.o(($event) => goToEditDish(dish.id), dish.id),
            m: "1113bdb8-2-" + i0,
            n: common_vendor.p({
              type: "trash",
              size: "24",
              color: "#ff6b6b"
            }),
            o: common_vendor.o(($event) => deleteDish(dish.id), dish.id)
          } : {}, {
            p: dish.id,
            q: batchMode.value && isSelected(dish.id) ? 1 : "",
            r: common_vendor.o(($event) => onDishRowTap(dish.id), dish.id)
          });
        }),
        o: batchMode.value,
        p: !batchMode.value,
        q: filteredDishes.value.length === 0
      }, filteredDishes.value.length === 0 ? {
        r: common_vendor.p({
          type: "grid",
          size: "100",
          color: "#ccc"
        }),
        s: common_vendor.o(goToAddDish)
      } : {}, {
        t: batchMode.value && selectedCount.value
      }, batchMode.value && selectedCount.value ? {
        v: common_vendor.t(selectedCount.value)
      } : {}, {
        w: common_vendor.p({
          type: "plus-filled",
          size: "40",
          color: "#fff"
        }),
        x: common_vendor.o(goToAddDish)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-1113bdb8"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/dish/list.js.map
