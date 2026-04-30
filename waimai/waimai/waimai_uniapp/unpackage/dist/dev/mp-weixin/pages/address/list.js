"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const _sfc_main = {
  __name: "list",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(false);
    const addressList = common_vendor.ref([]);
    common_vendor.onShow(() => {
      loadAddresses();
    });
    const loadAddresses = async () => {
      var _a;
      const userId = (_a = store.user) == null ? void 0 : _a.id;
      if (!userId) {
        addressList.value = [];
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      loading.value = true;
      try {
        const res = await api_index.getAddressList(userId);
        if (res.code === 200) {
          addressList.value = res.data || [];
        } else {
          addressList.value = [];
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/address/list.vue:90", "加载地址失败:", error);
        addressList.value = [];
      } finally {
        loading.value = false;
      }
    };
    const goAddAddress = () => {
      common_vendor.index.navigateTo({ url: "/pages/address/edit" });
    };
    const goEditAddress = (id) => {
      common_vendor.index.navigateTo({ url: "/pages/address/edit?id=" + id });
    };
    const handleSetDefault = async (address) => {
      if (address.isDefault === 1)
        return;
      try {
        const res = await api_index.setDefaultAddress(address.id, store.user.id);
        if (res.code === 200) {
          await loadAddresses();
        }
      } catch (error) {
        common_vendor.index.showToast({ title: "设置默认失败", icon: "none" });
        await loadAddresses();
      }
    };
    const handleDelete = (address) => {
      common_vendor.index.showModal({
        title: "确认删除",
        content: "确定要删除该地址吗？",
        confirmColor: "#f56c6c",
        success: async (res) => {
          if (!res.confirm)
            return;
          try {
            const result = await api_index.deleteAddress(address.id, store.user.id);
            if (result.code === 200) {
              common_vendor.index.showToast({ title: "删除成功", icon: "success" });
              await loadAddresses();
            }
          } catch (error) {
            common_vendor.index.showToast({ title: "删除失败", icon: "none" });
          }
        }
      });
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.p({
          type: "plus",
          size: "16",
          color: "#fff"
        }),
        b: common_vendor.o(goAddAddress),
        c: loading.value
      }, loading.value ? {} : addressList.value.length === 0 ? {
        e: common_vendor.p({
          type: "location",
          size: "64",
          color: "#c9c9c9"
        }),
        f: common_vendor.o(goAddAddress)
      } : {
        g: common_vendor.f(addressList.value, (address, k0, i0) => {
          return common_vendor.e({
            a: address.isDefault === 1
          }, address.isDefault === 1 ? {} : {}, {
            b: common_vendor.t(address.name),
            c: common_vendor.t(address.phone),
            d: common_vendor.t(address.detail),
            e: address.isDefault === 1,
            f: common_vendor.o(($event) => handleSetDefault(address), address.id),
            g: "90a3874e-2-" + i0,
            h: common_vendor.o(($event) => goEditAddress(address.id), address.id),
            i: "90a3874e-3-" + i0,
            j: common_vendor.o(($event) => handleDelete(address), address.id),
            k: address.id,
            l: address.isDefault === 1 ? 1 : ""
          });
        }),
        h: common_vendor.p({
          type: "compose",
          size: "14",
          color: "#ff9800"
        }),
        i: common_vendor.p({
          type: "trash",
          size: "14",
          color: "#f56c6c"
        })
      }, {
        d: addressList.value.length === 0
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-90a3874e"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/address/list.js.map
