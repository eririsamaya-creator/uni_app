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
  __name: "list",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(false);
    const employeeList = common_vendor.ref([]);
    const normalizeResponseList = (data) => {
      if (Array.isArray(data))
        return data;
      if (Array.isArray(data == null ? void 0 : data.records))
        return data.records;
      if (Array.isArray(data == null ? void 0 : data.list))
        return data.list;
      if (Array.isArray(data == null ? void 0 : data.rows))
        return data.rows;
      return [];
    };
    const loadEmployees = async () => {
      var _a;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      if (!sellerId) {
        employeeList.value = [];
        return;
      }
      loading.value = true;
      try {
        const res = await utils_request.get(`/admin/employee/list/${sellerId}`);
        employeeList.value = normalizeResponseList(res == null ? void 0 : res.data);
      } catch (error) {
        employeeList.value = [];
        common_vendor.index.showToast({
          title: "员工数据加载失败",
          icon: "none"
        });
      } finally {
        loading.value = false;
      }
    };
    common_vendor.onShow(() => {
      loadEmployees();
    });
    const goAddEmployee = () => {
      common_vendor.index.navigateTo({
        url: "/pages/admin/employee/edit"
      });
    };
    const goEditEmployee = (employee) => {
      const id = getEmployeeId(employee);
      if (!id) {
        return;
      }
      common_vendor.index.navigateTo({
        url: `/pages/admin/employee/edit?id=${id}`
      });
    };
    const handleDelete = (employee) => {
      var _a;
      const id = getEmployeeId(employee);
      if (!id) {
        return;
      }
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      common_vendor.index.showModal({
        title: "提示",
        content: `确认删除员工「${getName(employee)}」吗？`,
        success: async ({ confirm }) => {
          if (!confirm) {
            return;
          }
          try {
            await utils_request.del(`/admin/employee/delete/${id}`, null, { params: { sellerId } });
            common_vendor.index.showToast({ title: "删除成功", icon: "success" });
            loadEmployees();
          } catch (error) {
            common_vendor.index.showToast({ title: "删除失败", icon: "none" });
          }
        }
      });
    };
    const getEmployeeId = (employee) => (employee == null ? void 0 : employee.id) ?? (employee == null ? void 0 : employee.employeeId) ?? (employee == null ? void 0 : employee.userId) ?? Math.random();
    const getName = (employee) => (employee == null ? void 0 : employee.name) ?? (employee == null ? void 0 : employee.nickname) ?? "未命名员工";
    const getPhone = (employee) => (employee == null ? void 0 : employee.phone) ?? (employee == null ? void 0 : employee.mobile) ?? "-";
    const getRole = (employee) => (employee == null ? void 0 : employee.roleName) ?? (employee == null ? void 0 : employee.position) ?? "员工";
    const getAvatar = (employee) => {
      const avatar = (employee == null ? void 0 : employee.avatar) || (employee == null ? void 0 : employee.image) || "";
      if (!avatar)
        return "";
      return utils_config.resolveAssetUrl(avatar);
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(goAddEmployee),
        b: loading.value
      }, loading.value ? {} : employeeList.value.length === 0 ? {
        d: common_vendor.p({
          type: "staff",
          size: "54",
          color: "#c9c9c9"
        })
      } : {
        e: common_vendor.f(employeeList.value, (employee, k0, i0) => {
          return common_vendor.e({
            a: getAvatar(employee)
          }, getAvatar(employee) ? {
            b: getAvatar(employee)
          } : {
            c: common_vendor.t(getName(employee).slice(0, 1))
          }, {
            d: common_vendor.t(getName(employee)),
            e: common_vendor.t(getRole(employee)),
            f: common_vendor.t(getPhone(employee)),
            g: common_vendor.o(($event) => goEditEmployee(employee), getEmployeeId(employee)),
            h: common_vendor.o(($event) => handleDelete(employee), getEmployeeId(employee)),
            i: getEmployeeId(employee)
          });
        })
      }, {
        c: employeeList.value.length === 0
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-941e93cd"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/employee/list.js.map
