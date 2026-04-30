"use strict";
const common_vendor = require("../../../common/vendor.js");
const api_index = require("../../../api/index.js");
const store_index = require("../../../store/index.js");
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
    const loading = common_vendor.ref(false);
    const categories = common_vendor.ref([]);
    const loadData = async () => {
      var _a;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      if (!sellerId) {
        categories.value = [];
        return;
      }
      loading.value = true;
      try {
        const res = await api_index.getAllCategories(sellerId);
        categories.value = Array.isArray(res == null ? void 0 : res.data) ? res.data : [];
      } catch (error) {
        categories.value = [];
        common_vendor.index.showToast({ title: "加载分类失败", icon: "none" });
      } finally {
        loading.value = false;
      }
    };
    common_vendor.onShow(() => {
      loadData();
    });
    const goAdd = () => {
      common_vendor.index.navigateTo({ url: "/pages/admin/category/edit" });
    };
    const goEdit = (id) => {
      common_vendor.index.navigateTo({ url: `/pages/admin/category/edit?id=${id}` });
    };
    const goDishPage = (item) => {
      if (item.reviewStatus == null || item.reviewStatus !== 1) {
        common_vendor.index.showToast({ title: "分类通过审核后才能管理菜品", icon: "none" });
        return;
      }
      common_vendor.index.navigateTo({
        url: `/pages/admin/category/dishes?categoryId=${item.id}&categoryName=${encodeURIComponent(item.name || "")}`
      });
    };
    const handleDelete = (item) => {
      var _a;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      common_vendor.index.showModal({
        title: "提示",
        content: `确认删除分类「${item.name}」吗？`,
        success: async ({ confirm }) => {
          if (!confirm)
            return;
          try {
            await api_index.deleteCategory(item.id, sellerId);
            common_vendor.index.showToast({ title: "删除成功", icon: "success" });
            loadData();
          } catch (error) {
            common_vendor.index.showToast({ title: "删除失败", icon: "none" });
          }
        }
      });
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(goAdd),
        b: loading.value
      }, loading.value ? {} : categories.value.length === 0 ? {
        d: common_vendor.p({
          type: "list",
          size: "54",
          color: "#c9c9c9"
        })
      } : {
        e: common_vendor.f(categories.value, (item, k0, i0) => {
          return {
            a: common_vendor.t(item.name),
            b: common_vendor.t(common_vendor.unref(utils_reviewStatus.reviewStatusLabel)(item.reviewStatus)),
            c: common_vendor.o(($event) => goEdit(item.id), item.id),
            d: common_vendor.o(($event) => handleDelete(item), item.id),
            e: item.id,
            f: common_vendor.o(($event) => goDishPage(item), item.id)
          };
        })
      }, {
        c: categories.value.length === 0
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-fe13d8fc"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/category/list.js.map
