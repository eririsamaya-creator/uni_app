"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const utils_adminRejectReason = require("../../utils/adminRejectReason.js");
const _sfc_main = {
  __name: "goods-audit",
  setup(__props) {
    const store = store_index.useStore();
    const dishes = common_vendor.ref([]);
    const setmeals = common_vendor.ref([]);
    const load = async () => {
      const aid = store.user.id;
      const [d, sm] = await Promise.all([api_index.sysadminPendingDishes(aid), api_index.sysadminPendingSetmeals(aid)]);
      if (d.code === 200)
        dishes.value = d.data || [];
      if (sm.code === 200)
        setmeals.value = sm.data || [];
    };
    const sameGoodsRow = (x, row) => {
      if (row.rowKey && x.rowKey)
        return x.rowKey === row.rowKey;
      return x.id === row.id && (x.sellerAuditItemId || null) === (row.sellerAuditItemId || null);
    };
    const removeDishRow = (row) => {
      dishes.value = dishes.value.filter((x) => !sameGoodsRow(x, row));
    };
    const removeSetmealRow = (row) => {
      setmeals.value = setmeals.value.filter((x) => !sameGoodsRow(x, row));
    };
    const auditDishRow = async (row, st) => {
      let reason;
      if (st === 2) {
        reason = await utils_adminRejectReason.promptRejectReason();
        if (reason == null)
          return;
      }
      const aid = store.user.id;
      let res;
      if (row.sellerAuditItemId != null) {
        if (st === 1) {
          res = await api_index.sysadminSellerAuditApprove(aid, row.sellerAuditItemId);
        } else {
          res = await api_index.sysadminSellerAuditReject(aid, row.sellerAuditItemId, reason);
        }
      } else {
        res = await api_index.sysadminAuditDish(row.id, aid, st, reason);
      }
      if (res.code === 200) {
        common_vendor.index.showToast({ title: "已处理", icon: "success" });
        removeDishRow(row);
      }
    };
    const auditSetmealRow = async (row, st) => {
      let reason;
      if (st === 2) {
        reason = await utils_adminRejectReason.promptRejectReason();
        if (reason == null)
          return;
      }
      const aid = store.user.id;
      let res;
      if (row.sellerAuditItemId != null) {
        if (st === 1) {
          res = await api_index.sysadminSellerAuditApprove(aid, row.sellerAuditItemId);
        } else {
          res = await api_index.sysadminSellerAuditReject(aid, row.sellerAuditItemId, reason);
        }
      } else {
        res = await api_index.sysadminAuditSetmeal(row.id, aid, st, reason);
      }
      if (res.code === 200) {
        common_vendor.index.showToast({ title: "已处理", icon: "success" });
        removeSetmealRow(row);
      }
    };
    const goDish = (d) => {
      if (!d || d.id == null || d.sellerId == null)
        return;
      common_vendor.index.navigateTo({ url: `/pages/sysadmin/goods-dish-detail?id=${d.id}&sellerId=${d.sellerId}` });
    };
    const goSetmeal = (s) => {
      if (!s || s.id == null || s.sellerId == null)
        return;
      const q = s.sellerAuditItemId != null ? `&auditItemId=${s.sellerAuditItemId}` : "";
      common_vendor.index.navigateTo({ url: `/pages/sysadmin/goods-setmeal-detail?id=${s.id}&sellerId=${s.sellerId}${q}` });
    };
    common_vendor.onShow(() => load());
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(dishes.value, (d, k0, i0) => {
          return common_vendor.e({
            a: d.pendingType === "MODIFY"
          }, d.pendingType === "MODIFY" ? {} : {}, {
            b: common_vendor.t(d.name),
            c: common_vendor.t(d.sellerId),
            d: common_vendor.t(d.price),
            e: common_vendor.o(($event) => auditDishRow(d, 1), d.rowKey || "d" + d.id),
            f: common_vendor.o(($event) => auditDishRow(d, 2), d.rowKey || "d" + d.id),
            g: common_vendor.o(() => {
            }, d.rowKey || "d" + d.id),
            h: d.rowKey || "d" + d.id,
            i: common_vendor.o(($event) => goDish(d), d.rowKey || "d" + d.id)
          });
        }),
        b: common_vendor.f(setmeals.value, (s, k0, i0) => {
          return common_vendor.e({
            a: s.pendingType === "MODIFY"
          }, s.pendingType === "MODIFY" ? {} : {}, {
            b: common_vendor.t(s.name),
            c: common_vendor.t(s.sellerId),
            d: common_vendor.t(s.price),
            e: common_vendor.o(($event) => auditSetmealRow(s, 1), s.rowKey || "s" + s.id),
            f: common_vendor.o(($event) => auditSetmealRow(s, 2), s.rowKey || "s" + s.id),
            g: common_vendor.o(() => {
            }, s.rowKey || "s" + s.id),
            h: s.rowKey || "s" + s.id,
            i: common_vendor.o(($event) => goSetmeal(s), s.rowKey || "s" + s.id)
          });
        }),
        c: !dishes.value.length && !setmeals.value.length
      }, !dishes.value.length && !setmeals.value.length ? {} : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-9a369878"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/goods-audit.js.map
