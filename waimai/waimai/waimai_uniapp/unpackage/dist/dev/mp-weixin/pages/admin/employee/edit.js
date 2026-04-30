"use strict";
const common_vendor = require("../../../common/vendor.js");
const utils_request = require("../../../utils/request.js");
const store_index = require("../../../store/index.js");
const _sfc_main = {
  __name: "edit",
  setup(__props) {
    const store = store_index.useStore();
    const employeeId = common_vendor.ref(null);
    const submitting = common_vendor.ref(false);
    const form = common_vendor.ref({
      name: "",
      phone: ""
    });
    const isValidPhone = (phone) => /^1\d{10}$/.test(phone);
    const loadDetail = async (id) => {
      try {
        const res = await utils_request.get(`/admin/employee/get/${id}`);
        const data = (res == null ? void 0 : res.data) || {};
        form.value.name = data.name || "";
        form.value.phone = data.phone || "";
      } catch (error) {
        common_vendor.index.showToast({
          title: "加载员工失败",
          icon: "none"
        });
      }
    };
    common_vendor.onLoad((query) => {
      const id = query == null ? void 0 : query.id;
      if (id) {
        employeeId.value = id;
        common_vendor.index.setNavigationBarTitle({ title: "编辑员工" });
        loadDetail(id);
      } else {
        common_vendor.index.setNavigationBarTitle({ title: "添加员工" });
      }
    });
    const handleSubmit = async () => {
      var _a, _b;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      const operatorId = (_b = store.user) == null ? void 0 : _b.id;
      const name = form.value.name.trim();
      const phone = form.value.phone.trim();
      if (!name) {
        common_vendor.index.showToast({ title: "请输入员工姓名", icon: "none" });
        return;
      }
      if (!phone) {
        common_vendor.index.showToast({ title: "请输入员工电话", icon: "none" });
        return;
      }
      if (!isValidPhone(phone)) {
        common_vendor.index.showToast({ title: "请输入正确的手机号", icon: "none" });
        return;
      }
      if (!sellerId || !operatorId) {
        common_vendor.index.showToast({ title: "登录信息失效，请重新登录", icon: "none" });
        return;
      }
      submitting.value = true;
      try {
        if (employeeId.value) {
          await utils_request.put("/admin/employee/update", {
            id: employeeId.value,
            name,
            phone
          }, { params: { operatorId } });
        } else {
          await utils_request.post("/admin/employee/add", {
            name,
            phone
          }, { params: { operatorId, sellerId } });
        }
        common_vendor.index.showToast({
          title: "保存成功",
          icon: "success"
        });
        setTimeout(() => {
          common_vendor.index.navigateBack();
        }, 300);
      } catch (error) {
        common_vendor.index.showToast({
          title: (error == null ? void 0 : error.message) || "保存失败",
          icon: "none"
        });
      } finally {
        submitting.value = false;
      }
    };
    return (_ctx, _cache) => {
      return {
        a: form.value.name,
        b: common_vendor.o(($event) => form.value.name = $event.detail.value),
        c: form.value.phone,
        d: common_vendor.o(($event) => form.value.phone = $event.detail.value),
        e: common_vendor.t(submitting.value ? "保存中..." : "保存"),
        f: submitting.value,
        g: common_vendor.o(handleSubmit)
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-ad63e7cd"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/employee/edit.js.map
