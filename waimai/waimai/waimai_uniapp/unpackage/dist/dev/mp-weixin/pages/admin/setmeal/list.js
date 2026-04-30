"use strict";
const common_vendor = require("../../../common/vendor.js");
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
    const loading = common_vendor.ref(false);
    const list = common_vendor.ref([]);
    const keyword = common_vendor.ref("");
    const batchMode = common_vendor.ref(false);
    const selectedIds = common_vendor.ref([]);
    const filteredList = common_vendor.computed(() => {
      const k = keyword.value.trim().toLowerCase();
      if (!k)
        return list.value;
      return list.value.filter((item) => String(item.name || "").toLowerCase().includes(k));
    });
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
    const toggleBatch = () => {
      batchMode.value = !batchMode.value;
      selectedIds.value = [];
    };
    const loadData = async () => {
      var _a;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      if (!sellerId) {
        list.value = [];
        return;
      }
      loading.value = true;
      try {
        const res = await api_index.getAllSetmeals(sellerId);
        list.value = Array.isArray(res == null ? void 0 : res.data) ? res.data : [];
      } catch (error) {
        list.value = [];
        common_vendor.index.showToast({ title: "加载套餐失败", icon: "none" });
      } finally {
        loading.value = false;
      }
    };
    common_vendor.onShow(() => {
      loadData();
    });
    const goAdd = () => {
      common_vendor.index.navigateTo({ url: "/pages/admin/setmeal/edit" });
    };
    const goEdit = (id) => {
      common_vendor.index.navigateTo({ url: `/pages/admin/setmeal/edit?id=${id}` });
    };
    const handleDelete = (item) => {
      var _a;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      common_vendor.index.showModal({
        title: "提示",
        content: `确认删除套餐「${item.name}」吗？`,
        success: async ({ confirm }) => {
          if (!confirm)
            return;
          try {
            await api_index.deleteSetmeal(item.id, sellerId);
            common_vendor.index.showToast({ title: "删除成功", icon: "success" });
            loadData();
          } catch (error) {
            common_vendor.index.showToast({ title: "删除失败", icon: "none" });
          }
        }
      });
    };
    const batchDelete = () => {
      var _a;
      const ids = [...selectedIds.value];
      if (!ids.length)
        return;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      common_vendor.index.showModal({
        title: "批量删除",
        content: `确定删除选中的 ${ids.length} 个套餐？`,
        success: async ({ confirm }) => {
          if (!confirm)
            return;
          try {
            await api_index.batchDeleteSetmeal(ids, sellerId);
            selectedIds.value = [];
            common_vendor.index.showToast({ title: "已删除", icon: "success" });
            loadData();
          } catch (e) {
            common_vendor.index.showToast({ title: "删除失败", icon: "none" });
          }
        }
      });
    };
    const formatPrice = (price) => {
      const num = Number(price || 0);
      return Number.isNaN(num) ? "0.00" : num.toFixed(2);
    };
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "";
      return utils_config.resolveAssetUrl(imagePath);
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.t(batchMode.value ? "退出批量" : "批量操作"),
        b: common_vendor.o(toggleBatch),
        c: keyword.value,
        d: common_vendor.o(($event) => keyword.value = $event.detail.value),
        e: common_vendor.o(goAdd),
        f: batchMode.value
      }, batchMode.value ? common_vendor.e({
        g: !selectedIds.value.length,
        h: common_vendor.o(batchDelete),
        i: selectedIds.value.length
      }, selectedIds.value.length ? {
        j: common_vendor.t(selectedIds.value.length)
      } : {}) : {}, {
        k: loading.value
      }, loading.value ? {} : filteredList.value.length === 0 ? {
        m: common_vendor.p({
          type: "gift",
          size: "54",
          color: "#c9c9c9"
        })
      } : {
        n: common_vendor.f(filteredList.value, (item, k0, i0) => {
          return common_vendor.e(batchMode.value ? common_vendor.e({
            a: isSelected(item.id)
          }, isSelected(item.id) ? {} : {}, {
            b: common_vendor.n(isSelected(item.id) ? "on" : ""),
            c: common_vendor.o(($event) => toggleSelect(item.id), item.id)
          }) : {}, {
            d: getImageUrl(item.image),
            e: common_vendor.t(item.name),
            f: common_vendor.t(formatPrice(item.price)),
            g: common_vendor.t(common_vendor.unref(utils_reviewStatus.reviewStatusLabel)(item.reviewStatus)),
            h: common_vendor.t(Number(item.status) === 1 ? "在售" : "停售"),
            i: Number(item.status) !== 1 ? 1 : ""
          }, !batchMode.value ? {
            j: common_vendor.o(($event) => goEdit(item.id), item.id),
            k: common_vendor.o(($event) => handleDelete(item), item.id)
          } : {}, {
            l: item.id,
            m: batchMode.value && isSelected(item.id) ? 1 : "",
            n: common_vendor.o(($event) => batchMode.value && toggleSelect(item.id), item.id)
          });
        }),
        o: batchMode.value,
        p: !batchMode.value
      }, {
        l: filteredList.value.length === 0
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-31f51ec3"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/setmeal/list.js.map
