"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const utils_adminRejectReason = require("../../utils/adminRejectReason.js");
const utils_config = require("../../utils/config.js");
const _sfc_main = {
  __name: "shops",
  setup(__props) {
    const coverUrl = (p) => utils_config.resolveAssetUrl(p);
    const coordText = (s) => {
      const lo = s.longitude;
      const la = s.latitude;
      if (lo == null && la == null)
        return "—";
      return `${lo ?? "—"}, ${la ?? "—"}`;
    };
    const store = store_index.useStore();
    const shops = common_vendor.ref([]);
    const loading = common_vendor.ref(false);
    const load = async () => {
      loading.value = true;
      try {
        const res = await api_index.sysadminPendingShops(store.user.id);
        if (res.code === 200)
          shops.value = res.data || [];
      } catch {
        shops.value = [];
      } finally {
        loading.value = false;
      }
    };
    const audit = async (shopId, st) => {
      let reason;
      if (st === 2) {
        reason = await utils_adminRejectReason.promptRejectReason();
        if (reason == null)
          return;
      }
      try {
        const res = await api_index.sysadminAuditShop(shopId, store.user.id, st, reason);
        if (res.code === 200) {
          common_vendor.index.showToast({ title: "已处理", icon: "success" });
          shops.value = shops.value.filter((x) => x.id !== shopId);
        }
      } catch (e) {
      }
    };
    common_vendor.onShow(() => {
      load();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(shops.value, (s, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(s.auditKind === "SETTING_UPDATE" ? "信息修改待审" : "新店待审"),
            b: common_vendor.n(s.auditKind === "SETTING_UPDATE" ? "upd" : "new"),
            c: s.auditKind === "SETTING_UPDATE"
          }, s.auditKind === "SETTING_UPDATE" ? {} : {}, {
            d: s.image
          }, s.image ? {
            e: coverUrl(s.image)
          } : {}, {
            f: common_vendor.t(s.name),
            g: common_vendor.t(s.sellerId),
            h: s.canteenAddress
          }, s.canteenAddress ? {
            i: common_vendor.t(s.canteenAddress)
          } : {}, {
            j: common_vendor.t(coordText(s)),
            k: common_vendor.t(s.geoAddress || "—"),
            l: s.description
          }, s.description ? {
            m: common_vendor.t(s.description)
          } : {}, {
            n: common_vendor.o(($event) => audit(s.id, 1), s.id),
            o: common_vendor.o(($event) => audit(s.id, 2), s.id),
            p: s.id
          });
        }),
        b: !shops.value.length && !loading.value
      }, !shops.value.length && !loading.value ? {} : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-c773d724"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/shops.js.map
