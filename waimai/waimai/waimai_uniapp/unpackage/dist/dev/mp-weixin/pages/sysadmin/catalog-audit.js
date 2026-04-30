"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const utils_adminRejectReason = require("../../utils/adminRejectReason.js");
const _sfc_main = {
  __name: "catalog-audit",
  setup(__props) {
    const store = store_index.useStore();
    const categories = common_vendor.ref([]);
    const sortCategories = common_vendor.ref([]);
    const load = async () => {
      const aid = store.user.id;
      const [c, s] = await Promise.all([
        api_index.sysadminPendingCategories(aid),
        api_index.sysadminPendingSortCategories(aid)
      ]);
      if (c.code === 200)
        categories.value = c.data || [];
      if (s.code === 200)
        sortCategories.value = s.data || [];
    };
    const auditCat = async (id, st) => {
      let reason;
      if (st === 2) {
        reason = await utils_adminRejectReason.promptRejectReason();
        if (reason == null)
          return;
      }
      const res = await api_index.sysadminAuditCategory(id, store.user.id, st, reason);
      if (res.code === 200) {
        common_vendor.index.showToast({ title: "已处理", icon: "success" });
        categories.value = categories.value.filter((x) => x.id !== id);
      }
    };
    const auditSort = async (row, st) => {
      let reason;
      if (st === 2) {
        reason = await utils_adminRejectReason.promptRejectReason();
        if (reason == null)
          return;
      }
      let res;
      if (row.sellerAuditItemId != null) {
        if (st === 1) {
          res = await api_index.sysadminSellerAuditApprove(store.user.id, row.sellerAuditItemId);
        } else {
          res = await api_index.sysadminSellerAuditReject(store.user.id, row.sellerAuditItemId, reason);
        }
      } else {
        res = await api_index.sysadminAuditSortCategory(row.id, store.user.id, st, reason);
      }
      if (res.code === 200) {
        common_vendor.index.showToast({ title: "已处理", icon: "success" });
        sortCategories.value = sortCategories.value.filter(
          (x) => !(x.id === row.id && (x.sellerAuditItemId || null) === (row.sellerAuditItemId || null))
        );
      }
    };
    common_vendor.onShow(() => load());
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(categories.value, (c, k0, i0) => {
          return {
            a: common_vendor.t(c.name),
            b: common_vendor.t(c.sellerId),
            c: common_vendor.t(c.type === 2 ? "套餐" : "菜品"),
            d: common_vendor.o(($event) => auditCat(c.id, 1), "c" + c.id),
            e: common_vendor.o(($event) => auditCat(c.id, 2), "c" + c.id),
            f: "c" + c.id
          };
        }),
        b: common_vendor.f(sortCategories.value, (s, k0, i0) => {
          return common_vendor.e({
            a: s.pendingType === "MODIFY"
          }, s.pendingType === "MODIFY" ? {} : {}, {
            b: common_vendor.t(s.name),
            c: common_vendor.t(s.sellerId),
            d: common_vendor.o(($event) => auditSort(s, 1), "s" + s.id),
            e: common_vendor.o(($event) => auditSort(s, 2), "s" + s.id),
            f: "s" + s.id
          });
        }),
        c: !categories.value.length && !sortCategories.value.length
      }, !categories.value.length && !sortCategories.value.length ? {} : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-e9e6fe2f"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/catalog-audit.js.map
