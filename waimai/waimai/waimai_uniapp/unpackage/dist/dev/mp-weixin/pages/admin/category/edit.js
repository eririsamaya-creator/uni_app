"use strict";
const common_vendor = require("../../../common/vendor.js");
const api_index = require("../../../api/index.js");
const store_index = require("../../../store/index.js");
const _sfc_main = {
  __name: "edit",
  setup(__props) {
    const store = store_index.useStore();
    const categoryId = common_vendor.ref(null);
    const submitting = common_vendor.ref(false);
    const form = common_vendor.ref({
      name: "",
      type: 1,
      sort: "1",
      status: 1
    });
    const loadDefaultSort = async () => {
      var _a;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      if (!sellerId)
        return;
      try {
        const res = await api_index.getAllCategories(sellerId);
        const list = Array.isArray(res == null ? void 0 : res.data) ? res.data : [];
        const maxSort = list.reduce((max, item) => Math.max(max, Number((item == null ? void 0 : item.sort) || 0)), 0);
        form.value.sort = String(maxSort + 1);
      } catch (error) {
        form.value.sort = "1";
      }
    };
    const loadDetail = async (id) => {
      var _a;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      try {
        const res = await api_index.getCategoryById(id, sellerId);
        const data = (res == null ? void 0 : res.data) || {};
        form.value.name = data.name || "";
        form.value.type = Number(data.type || 1);
        form.value.sort = String(data.sort ?? 1);
        form.value.status = Number(data.status ?? 1);
      } catch (error) {
        common_vendor.index.showToast({ title: "加载分类失败", icon: "none" });
      }
    };
    common_vendor.onLoad((query) => {
      const t = (query == null ? void 0 : query.type) != null ? Number(query.type) : null;
      if (t === 1 || t === 2) {
        form.value.type = t;
      }
      const id = query == null ? void 0 : query.id;
      if (id) {
        categoryId.value = id;
        common_vendor.index.setNavigationBarTitle({ title: "编辑分类" });
        loadDetail(id);
      } else {
        common_vendor.index.setNavigationBarTitle({ title: "添加分类" });
        loadDefaultSort();
      }
    });
    const handleSubmit = async () => {
      var _a, _b;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      const operatorId = (_b = store.user) == null ? void 0 : _b.id;
      const name = form.value.name.trim();
      if (!name) {
        common_vendor.index.showToast({ title: "请输入分类名称", icon: "none" });
        return;
      }
      if (!sellerId || !operatorId) {
        common_vendor.index.showToast({ title: "登录信息失效，请重新登录", icon: "none" });
        return;
      }
      submitting.value = true;
      try {
        const payload = {
          name,
          type: form.value.type,
          sort: Number(form.value.sort || 1),
          status: form.value.status
        };
        if (categoryId.value) {
          await api_index.updateCategory({ id: Number(categoryId.value), ...payload }, operatorId, sellerId);
        } else {
          await api_index.addCategory(payload, operatorId, sellerId);
        }
        common_vendor.index.showToast({ title: "已保存，平台审核通过后对顾客生效", icon: "success" });
        setTimeout(() => {
          common_vendor.index.navigateBack();
        }, 300);
      } catch (error) {
        common_vendor.index.showToast({ title: "保存失败", icon: "none" });
      } finally {
        submitting.value = false;
      }
    };
    return (_ctx, _cache) => {
      return {
        a: form.value.name,
        b: common_vendor.o(($event) => form.value.name = $event.detail.value),
        c: common_vendor.t(submitting.value ? "保存中..." : "保存"),
        d: submitting.value,
        e: common_vendor.o(handleSubmit)
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-fac5b590"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/category/edit.js.map
