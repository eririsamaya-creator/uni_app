"use strict";
const common_vendor = require("../../common/vendor.js");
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
  __name: "index",
  setup(__props) {
    const store = store_index.useStore();
    const sellerMenu = [
      { label: "员工管理", path: "/pages/admin/employee/list", icon: "staff" },
      { label: "分类管理", path: "/pages/admin/category/list", icon: "list" },
      { label: "菜品管理", path: "/pages/admin/dish/list", icon: "shop" },
      { label: "套餐管理", path: "/pages/admin/setmeal/list", icon: "gift" },
      { label: "订单管理", path: "/pages/admin/order/list", icon: "wallet" },
      { label: "店铺管理", path: "/pages/admin/shop/settings", icon: "settings" },
      { label: "商品排序管理", path: "/pages/admin/sort/index", icon: "bars" },
      { label: "审核详情", path: "/pages/seller/audit", icon: "chat" }
    ];
    const adminMenu = [
      { label: "商家与骑手审核", path: "/pages/sysadmin/user-audit", icon: "contact" },
      { label: "店铺管理", path: "/pages/sysadmin/shop-manage", icon: "settings" },
      { label: "用户管理", path: "/pages/sysadmin/users", icon: "person" },
      { label: "店铺审核", path: "/pages/sysadmin/shops", icon: "home" },
      { label: "商品审核", path: "/pages/sysadmin/goods-audit", icon: "shop" },
      { label: "分类与排序审核", path: "/pages/sysadmin/catalog-audit", icon: "list" },
      { label: "平台订单", path: "/pages/sysadmin/orders", icon: "wallet" },
      { label: "订单反馈", path: "/pages/sysadmin/feedbacks", icon: "chat" }
    ];
    const menuList = common_vendor.computed(() => {
      var _a;
      return ((_a = store.user) == null ? void 0 : _a.role) === "ADMIN" ? adminMenu : sellerMenu;
    });
    const headerTitle = common_vendor.computed(() => {
      var _a;
      return ((_a = store.user) == null ? void 0 : _a.role) === "ADMIN" ? "管理后台" : "商家后台";
    });
    const headerSubtitle = common_vendor.computed(
      () => {
        var _a;
        return ((_a = store.user) == null ? void 0 : _a.role) === "ADMIN" ? "审核与平台订单" : "请选择要管理的模块";
      }
    );
    const goPage = (path) => {
      common_vendor.index.navigateTo({ url: path });
    };
    const handleLogout = () => {
      common_vendor.index.showModal({
        title: "退出登录",
        content: "确定要退出当前账号吗？",
        success: (res) => {
          if (!res.confirm)
            return;
          store.logout();
          common_vendor.index.reLaunch({ url: "/pages/auth/login" });
        }
      });
    };
    return (_ctx, _cache) => {
      return {
        a: common_vendor.t(headerTitle.value),
        b: common_vendor.t(headerSubtitle.value),
        c: common_vendor.o(handleLogout),
        d: common_vendor.f(menuList.value, (item, k0, i0) => {
          return {
            a: "9a704506-0-" + i0,
            b: common_vendor.p({
              type: item.icon,
              size: "28",
              color: "#ff6b6b"
            }),
            c: common_vendor.t(item.label),
            d: item.path,
            e: common_vendor.o(($event) => goPage(item.path), item.path)
          };
        })
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-9a704506"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/admin/index.js.map
