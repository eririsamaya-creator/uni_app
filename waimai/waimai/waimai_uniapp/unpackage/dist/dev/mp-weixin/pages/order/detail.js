"use strict";
const common_vendor = require("../../common/vendor.js");
const store_index = require("../../store/index.js");
const api_index = require("../../api/index.js");
const utils_config = require("../../utils/config.js");
const utils_dorms = require("../../utils/dorms.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const _sfc_main = {
  __name: "detail",
  setup(__props) {
    const store = store_index.useStore();
    const orderId = common_vendor.ref(null);
    const order = common_vendor.ref(null);
    const loading = common_vendor.ref(false);
    const mapMarkers = common_vendor.ref([]);
    const mapCenterLat = common_vendor.ref(30.45);
    const mapCenterLng = common_vendor.ref(114.92);
    const feedbackText = common_vendor.ref("");
    let pollTimer = null;
    const feedbackVisible = common_vendor.computed(() => {
      var _a;
      const s = (_a = order.value) == null ? void 0 : _a.status;
      return s != null && s !== 4 && s !== 5;
    });
    const displayShopName = common_vendor.computed(() => {
      var _a, _b;
      const o = order.value;
      if (!o)
        return "—";
      return o.shopName || ((_a = o.seller) == null ? void 0 : _a.nickname) || ((_b = o.seller) == null ? void 0 : _b.username) || "商家";
    });
    common_vendor.onLoad((options) => {
      if (options == null ? void 0 : options.id) {
        orderId.value = options.id;
        loadDetail();
      }
    });
    common_vendor.onShow(() => {
      if (pollTimer)
        clearInterval(pollTimer);
      pollTimer = setInterval(() => {
        var _a;
        if (orderId.value && ((_a = store.user) == null ? void 0 : _a.id))
          loadDetail();
      }, 15e3);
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
    const buyerMarkerLabel = (text, bgColor) => ({
      content: text,
      color: "#ffffff",
      fontSize: 11,
      borderRadius: 8,
      bgColor,
      padding: 5,
      textAlign: "center"
    });
    const updateMap = () => {
      const o = order.value;
      if (!o) {
        mapMarkers.value = [];
        return;
      }
      const ms = [];
      let idx = 1;
      let recvLat = null;
      let recvLng = null;
      const addr = o.address;
      if ((addr == null ? void 0 : addr.latitude) != null && (addr == null ? void 0 : addr.longitude) != null) {
        recvLat = Number(addr.latitude);
        recvLng = Number(addr.longitude);
      }
      if ((recvLat == null || Number.isNaN(recvLat)) && (addr == null ? void 0 : addr.detail)) {
        const dorm = utils_dorms.getDormLngLatFromDetail(addr.detail);
        if (dorm) {
          recvLat = dorm.lat;
          recvLng = dorm.lng;
        }
      }
      if (recvLat != null && recvLng != null && !Number.isNaN(recvLat) && !Number.isNaN(recvLng)) {
        ms.push({
          id: idx++,
          latitude: recvLat,
          longitude: recvLng,
          title: "收货",
          width: 32,
          height: 32,
          label: buyerMarkerLabel("收货", "#1565C0"),
          callout: { content: "收货地址", display: "BYCLICK" }
        });
      }
      if (o.mapRiderLatitude != null && o.mapRiderLongitude != null) {
        ms.push({
          id: idx++,
          latitude: o.mapRiderLatitude,
          longitude: o.mapRiderLongitude,
          title: "骑手",
          width: 32,
          height: 32,
          label: buyerMarkerLabel("骑手", "#E65100"),
          callout: { content: "骑手位置", display: "BYCLICK" }
        });
      }
      mapMarkers.value = ms;
      if (ms.length) {
        mapCenterLat.value = ms.reduce((s, m) => s + m.latitude, 0) / ms.length;
        mapCenterLng.value = ms.reduce((s, m) => s + m.longitude, 0) / ms.length;
      }
    };
    const loadDetail = async () => {
      var _a;
      if (!orderId.value)
        return;
      if (!((_a = store.user) == null ? void 0 : _a.id)) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      const first = !order.value;
      if (first)
        loading.value = true;
      try {
        const res = await api_index.getOrderDetail(orderId.value, store.user.id);
        if (res.code === 200) {
          order.value = res.data;
          updateMap();
        } else {
          order.value = null;
        }
      } catch (e) {
        order.value = null;
      } finally {
        if (first)
          loading.value = false;
      }
    };
    const getStatusName = (status) => {
      const s = Number(status);
      const names = { 1: "待完成", 2: "待送达", 3: "待确认", 4: "已确认", 5: "已取消", 6: "配送超时" };
      return names[s] || "未知状态";
    };
    const getStatusDesc = (status) => {
      const s = Number(status);
      const descs = {
        1: "等待骑手接单",
        2: "骑手正在为您配送",
        3: "请确认收到餐品",
        4: "订单已完成，感谢购买",
        5: "订单已取消",
        6: "骑手接单后超过规定时间未送达，您可提交反馈联系管理员"
      };
      return descs[s] || "";
    };
    const formatTime = (timeStr) => {
      if (!timeStr)
        return "—";
      const date = new Date(timeStr);
      if (Number.isNaN(date.getTime()))
        return String(timeStr);
      const y = date.getFullYear();
      const m = String(date.getMonth() + 1).padStart(2, "0");
      const d = String(date.getDate()).padStart(2, "0");
      const h = String(date.getHours()).padStart(2, "0");
      const min = String(date.getMinutes()).padStart(2, "0");
      return `${y}-${m}-${d} ${h}:${min}`;
    };
    const formatAddress = (addr) => {
      if (!addr)
        return "—";
      return `${addr.province || ""}${addr.city || ""}${addr.district || ""}${addr.detail || ""}` || "—";
    };
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "";
      return utils_config.resolveAssetUrl(imagePath);
    };
    const lineAmount = (item) => {
      const n = Number((item == null ? void 0 : item.number) || 0);
      const p = Number((item == null ? void 0 : item.price) || 0);
      return n * p;
    };
    const formatAmount = (amount) => {
      const num = Number(amount || 0);
      return Number.isNaN(num) ? "0.00" : num.toFixed(2);
    };
    const submitFeedback = async () => {
      const t = (feedbackText.value || "").trim();
      if (!t) {
        common_vendor.index.showToast({ title: "请填写反馈内容", icon: "none" });
        return;
      }
      try {
        const r = await api_index.submitOrderFeedback({
          userId: store.user.id,
          orderId: order.value.id,
          content: t
        });
        if (r.code === 200) {
          feedbackText.value = "";
          common_vendor.index.showToast({ title: "已提交", icon: "success" });
        }
      } catch {
      }
    };
    const onConfirmReceipt = () => {
      common_vendor.index.showModal({
        title: "确认收货",
        content: "确认已收到餐品？确认后订单将变为已确认。",
        success: async (res) => {
          if (!res.confirm)
            return;
          try {
            const r = await api_index.confirmReceipt(order.value.id, store.user.id);
            if (r.code === 200) {
              common_vendor.index.showToast({ title: "已确认收货", icon: "success" });
              order.value = r.data;
            }
          } catch (e) {
          }
        }
      });
    };
    return (_ctx, _cache) => {
      var _a, _b;
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : !order.value ? {} : common_vendor.e({
        c: common_vendor.p({
          type: "info",
          size: "30",
          color: "#fff"
        }),
        d: common_vendor.t(getStatusName(order.value.status)),
        e: common_vendor.t(getStatusDesc(order.value.status)),
        f: common_vendor.n("status-" + order.value.status),
        g: common_vendor.t(order.value.orderNumber || "#" + order.value.id),
        h: common_vendor.t(displayShopName.value),
        i: common_vendor.t(formatTime(order.value.orderTime)),
        j: common_vendor.t(((_a = order.value.address) == null ? void 0 : _a.name) || "—"),
        k: common_vendor.t(((_b = order.value.address) == null ? void 0 : _b.phone) || "—"),
        l: common_vendor.t(formatAddress(order.value.address)),
        m: common_vendor.f(order.value.orderDetails || [], (item, index, i0) => {
          return {
            a: getImageUrl(item.image),
            b: common_vendor.t(item.name),
            c: common_vendor.t(item.number),
            d: common_vendor.t(lineAmount(item).toFixed(2)),
            e: index
          };
        }),
        n: common_vendor.t(formatAmount(order.value.amount)),
        o: order.value.remark
      }, order.value.remark ? {
        p: common_vendor.t(order.value.remark)
      } : {}, {
        q: mapMarkers.value.length
      }, mapMarkers.value.length ? {
        r: mapCenterLat.value,
        s: mapCenterLng.value,
        t: mapMarkers.value
      } : {}, {
        v: order.value && feedbackVisible.value
      }, order.value && feedbackVisible.value ? {
        w: feedbackText.value,
        x: common_vendor.o(($event) => feedbackText.value = $event.detail.value),
        y: common_vendor.o(submitFeedback)
      } : {}), {
        b: !order.value,
        z: order.value && order.value.status === 3 && !order.value.completeTime
      }, order.value && order.value.status === 3 && !order.value.completeTime ? {
        A: common_vendor.o(onConfirmReceipt)
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-6b23c96c"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/order/detail.js.map
