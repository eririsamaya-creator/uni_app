"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const _sfc_main = {
  __name: "order-detail",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(true);
    const detail = common_vendor.ref(null);
    const orderId = common_vendor.ref(null);
    let pollTimer = null;
    const typeLabel = (t) => {
      if (t === "dish")
        return "菜品";
      if (t === "setmeal")
        return "套餐";
      return "";
    };
    const showMap = common_vendor.computed(() => {
      const d = detail.value;
      if (!d)
        return false;
      return d.deliveryLatitude != null && d.deliveryLongitude != null || d.riderLatitude != null && d.riderLongitude != null;
    });
    const markerLabel = (text, bgColor) => ({
      content: text,
      color: "#ffffff",
      fontSize: 11,
      borderRadius: 8,
      bgColor,
      padding: 5,
      textAlign: "center"
    });
    const markers = common_vendor.computed(() => {
      const d = detail.value;
      if (!d)
        return [];
      const list = [];
      let nid = 1;
      if (d.deliveryLatitude != null && d.deliveryLongitude != null) {
        list.push({
          id: nid++,
          latitude: d.deliveryLatitude,
          longitude: d.deliveryLongitude,
          title: "收货",
          width: 32,
          height: 32,
          label: markerLabel("收货", "#1565C0"),
          callout: { content: "收货地址", display: "BYCLICK" }
        });
      }
      if (d.riderLatitude != null && d.riderLongitude != null) {
        list.push({
          id: nid++,
          latitude: d.riderLatitude,
          longitude: d.riderLongitude,
          title: "我",
          width: 32,
          height: 32,
          label: markerLabel("我", "#2E7D32"),
          callout: { content: "我的位置（上报）", display: "BYCLICK" }
        });
      }
      return list;
    });
    const mapCenter = common_vendor.computed(() => {
      const pts = markers.value;
      if (!pts.length)
        return { lat: 30.45, lng: 114.92 };
      let sLat = 0;
      let sLng = 0;
      for (const p of pts) {
        sLat += p.latitude;
        sLng += p.longitude;
      }
      return { lat: sLat / pts.length, lng: sLng / pts.length };
    });
    const polyline = common_vendor.computed(() => {
      const d = detail.value;
      if (!d)
        return [];
      if (d.riderLatitude == null || d.riderLongitude == null || d.deliveryLatitude == null || d.deliveryLongitude == null) {
        return [];
      }
      return [
        {
          points: [
            { latitude: d.riderLatitude, longitude: d.riderLongitude },
            { latitude: d.deliveryLatitude, longitude: d.deliveryLongitude }
          ],
          color: "#1565C0AA",
          width: 4
        }
      ];
    });
    const loadDetail = async () => {
      var _a;
      const id = orderId.value;
      if (!id || !((_a = store.user) == null ? void 0 : _a.id))
        return;
      try {
        const r = await api_index.getRiderOrderView(Number(id), store.user.id);
        if (r.code === 200)
          detail.value = r.data;
      } catch {
      }
    };
    common_vendor.onLoad(async (options) => {
      var _a;
      orderId.value = (options == null ? void 0 : options.id) ? Number(options.id) : null;
      if (!orderId.value || !((_a = store.user) == null ? void 0 : _a.id)) {
        loading.value = false;
        return;
      }
      await loadDetail();
      loading.value = false;
    });
    common_vendor.onShow(() => {
      if (pollTimer)
        clearInterval(pollTimer);
      pollTimer = setInterval(() => {
        var _a;
        if (orderId.value && ((_a = store.user) == null ? void 0 : _a.id))
          loadDetail();
      }, 8e3);
    });
    common_vendor.onHide(() => {
      if (pollTimer) {
        clearInterval(pollTimer);
        pollTimer = null;
      }
    });
    common_vendor.onUnload(() => {
      if (pollTimer) {
        clearInterval(pollTimer);
        pollTimer = null;
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : !detail.value ? {} : common_vendor.e({
        c: showMap.value
      }, showMap.value ? {
        d: mapCenter.value.lat,
        e: mapCenter.value.lng,
        f: markers.value,
        g: polyline.value
      } : {}, {
        h: common_vendor.t(detail.value.orderNumber),
        i: common_vendor.t(detail.value.recipientName || "—"),
        j: common_vendor.t(detail.value.recipientPhone || "—"),
        k: common_vendor.t(detail.value.addressText || "—"),
        l: common_vendor.t(detail.value.shopName || "—"),
        m: common_vendor.t(detail.value.shopCanteenAddress || "—"),
        n: common_vendor.f(detail.value.lines || [], (line, i, i0) => {
          return common_vendor.e({
            a: common_vendor.t(line.name),
            b: common_vendor.t(line.number),
            c: line.type
          }, line.type ? {
            d: common_vendor.t(typeLabel(line.type))
          } : {}, {
            e: i
          });
        })
      }), {
        b: !detail.value
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-5c81e3fd"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/rider/order-detail.js.map
