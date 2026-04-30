"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const utils_adminRejectReason = require("../../utils/adminRejectReason.js");
const utils_config = require("../../utils/config.js");
const _sfc_main = {
  __name: "shop-manage",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(false);
    const list = common_vendor.ref([]);
    const keyword = common_vendor.ref("");
    const img = (p) => utils_config.resolveAssetUrl(p);
    const reviewLabel = (rs) => {
      if (rs === 1)
        return "已通过";
      if (rs === 2)
        return "未通过";
      return "审核中";
    };
    const filtered = common_vendor.computed(() => {
      const k = keyword.value.trim().toLowerCase();
      if (!k)
        return list.value;
      return list.value.filter((s) => {
        const name = String(s.shopName || "").toLowerCase();
        const sid = String(s.sellerId || "");
        return name.includes(k) || sid.includes(k);
      });
    });
    const load = async () => {
      var _a;
      if (!((_a = store.user) == null ? void 0 : _a.id))
        return;
      loading.value = true;
      try {
        const r = await api_index.sysadminManageShops(store.user.id);
        if (r.code === 200)
          list.value = r.data || [];
      } catch {
        list.value = [];
      } finally {
        loading.value = false;
      }
    };
    const runReject = async (fn) => {
      const reason = await utils_adminRejectReason.promptRejectReason();
      if (reason == null)
        return;
      const res = await fn(reason);
      if (res.code === 200) {
        common_vendor.index.showToast({ title: "已置为不通过", icon: "success" });
        await load();
      }
    };
    const rejectDish = async (id) => runReject((reason) => api_index.sysadminAuditDish(id, store.user.id, 2, reason));
    const rejectSetmeal = async (id) => runReject((reason) => api_index.sysadminAuditSetmeal(id, store.user.id, 2, reason));
    const rejectCategory = async (id) => runReject((reason) => api_index.sysadminAuditCategory(id, store.user.id, 2, reason));
    const rejectSortCategory = async (id) => runReject((reason) => api_index.sysadminAuditSortCategory(id, store.user.id, 2, reason));
    const goDish = (id, sellerId) => {
      if (!id || !sellerId)
        return;
      common_vendor.index.navigateTo({ url: `/pages/sysadmin/goods-dish-detail?id=${id}&sellerId=${sellerId}` });
    };
    const goSetmeal = (id, sellerId) => {
      if (!id || !sellerId)
        return;
      common_vendor.index.navigateTo({ url: `/pages/sysadmin/goods-setmeal-detail?id=${id}&sellerId=${sellerId}` });
    };
    common_vendor.onShow(() => load());
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: keyword.value,
        b: common_vendor.o(($event) => keyword.value = $event.detail.value),
        c: common_vendor.f(filtered.value, (s, k0, i0) => {
          return common_vendor.e({
            a: s.shopImage
          }, s.shopImage ? {
            b: img(s.shopImage)
          } : {}, {
            c: common_vendor.t(s.shopName || "未命名店铺"),
            d: common_vendor.t(s.sellerId),
            e: common_vendor.f(s.dishes || [], (d, k1, i1) => {
              return common_vendor.e({
                a: common_vendor.t(d.name),
                b: common_vendor.o(($event) => goDish(d.id, s.sellerId), "d" + d.id),
                c: common_vendor.t(reviewLabel(d.reviewStatus)),
                d: d.reviewStatus !== 2
              }, d.reviewStatus !== 2 ? {
                e: common_vendor.o(($event) => rejectDish(d.id), "d" + d.id)
              } : {}, {
                f: "d" + d.id
              });
            }),
            f: common_vendor.f(s.setmeals || [], (m, k1, i1) => {
              return common_vendor.e({
                a: common_vendor.t(m.name),
                b: common_vendor.o(($event) => goSetmeal(m.id, s.sellerId), "m" + m.id),
                c: common_vendor.t(reviewLabel(m.reviewStatus)),
                d: m.reviewStatus !== 2
              }, m.reviewStatus !== 2 ? {
                e: common_vendor.o(($event) => rejectSetmeal(m.id), "m" + m.id)
              } : {}, {
                f: "m" + m.id
              });
            }),
            g: common_vendor.f(s.categories || [], (c, k1, i1) => {
              return common_vendor.e({
                a: common_vendor.t(c.name),
                b: common_vendor.t(reviewLabel(c.reviewStatus)),
                c: c.reviewStatus !== 2
              }, c.reviewStatus !== 2 ? {
                d: common_vendor.o(($event) => rejectCategory(c.id), "c" + c.id)
              } : {}, {
                e: "c" + c.id
              });
            }),
            h: common_vendor.f(s.sortCategories || [], (sc, k1, i1) => {
              return common_vendor.e({
                a: common_vendor.t(sc.name),
                b: common_vendor.t(reviewLabel(sc.reviewStatus)),
                c: sc.reviewStatus !== 2
              }, sc.reviewStatus !== 2 ? {
                d: common_vendor.o(($event) => rejectSortCategory(sc.id), "sc" + sc.id)
              } : {}, {
                e: "sc" + sc.id
              });
            }),
            i: s.shopId
          });
        }),
        d: !filtered.value.length && !loading.value
      }, !filtered.value.length && !loading.value ? {} : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-fc284b04"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/shop-manage.js.map
