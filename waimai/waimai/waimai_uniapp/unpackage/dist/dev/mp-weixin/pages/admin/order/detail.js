"use strict";
const common_vendor = require("../../../common/vendor.js");
const api_index = require("../../../api/index.js");
const utils_config = require("../../../utils/config.js");
const store_index = require("../../../store/index.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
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
    common_vendor.onLoad((options) => {
      if (options.id) {
        orderId.value = options.id;
        loadDetail();
      }
    });
    const loadDetail = async () => {
      loading.value = true;
      try {
        const res = await api_index.getOrderDetail(orderId.value);
        if (res.code === 200) {
          order.value = res.data;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/admin/order/detail.vue:107", "加载详情失败:", error);
      } finally {
        loading.value = false;
      }
    };
    const getStatusName = (status) => {
      const s = Number(status);
      const names = {
        1: "待完成",
        2: "待送达",
        3: "待确认",
        4: "已确认",
        5: "已取消",
        6: "配送超时"
      };
      return names[s] || "未知状态";
    };
    const getStatusDesc = (status) => {
      const s = Number(status);
      const descs = {
        1: "等待骑手接单，请备货",
        2: "骑手配送中，请标记出餐",
        3: "等待用户确认收货",
        4: "订单已完成",
        5: "订单已取消",
        6: "系统判定配送超时，请关注用户反馈"
      };
      return descs[s] || "";
    };
    const formatTime = (timeStr) => {
      if (!timeStr)
        return "";
      const date = new Date(timeStr);
      const y = date.getFullYear();
      const m = String(date.getMonth() + 1).padStart(2, "0");
      const d = String(date.getDate()).padStart(2, "0");
      const h = String(date.getHours()).padStart(2, "0");
      const min = String(date.getMinutes()).padStart(2, "0");
      return `${y}-${m}-${d} ${h}:${min}`;
    };
    const formatAddress = (addr) => {
      if (!addr)
        return "";
      return `${addr.province || ""}${addr.city || ""}${addr.district || ""}${addr.detail || ""}`;
    };
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "";
      return utils_config.resolveAssetUrl(imagePath);
    };
    const markMealReady = () => {
      common_vendor.index.showModal({
        title: "提示",
        content: "确认已出餐？",
        success: async (res) => {
          if (!res.confirm)
            return;
          try {
            const updateRes = await api_index.merchantMealReady(order.value.id, store.user.id);
            if (updateRes.code === 200) {
              common_vendor.index.showToast({ title: "已记录出餐", icon: "success" });
              loadDetail();
            }
          } catch (error) {
            common_vendor.index.showToast({ title: "操作失败", icon: "none" });
          }
        }
      });
    };
    return (_ctx, _cache) => {
      var _a, _b;
      return common_vendor.e({
        a: order.value
      }, order.value ? common_vendor.e({
        b: common_vendor.p({
          type: "info",
          size: "30",
          color: "#fff"
        }),
        c: common_vendor.t(getStatusName(order.value.status)),
        d: common_vendor.t(getStatusDesc(order.value.status)),
        e: common_vendor.n("status-" + order.value.status),
        f: common_vendor.t(order.value.orderNumber),
        g: common_vendor.t(formatTime(order.value.orderTime)),
        h: order.value.paymentTime
      }, order.value.paymentTime ? {
        i: common_vendor.t(formatTime(order.value.paymentTime))
      } : {}, {
        j: common_vendor.t(order.value.remark || "无"),
        k: common_vendor.t((_a = order.value.address) == null ? void 0 : _a.name),
        l: common_vendor.t((_b = order.value.address) == null ? void 0 : _b.phone),
        m: common_vendor.t(formatAddress(order.value.address)),
        n: common_vendor.f(order.value.orderDetails, (item, index, i0) => {
          return {
            a: getImageUrl(item.image),
            b: common_vendor.t(item.name),
            c: common_vendor.t(item.number),
            d: common_vendor.t((item.price * item.number).toFixed(2)),
            e: index
          };
        }),
        o: common_vendor.t(order.value.amount.toFixed(2))
      }) : !loading.value ? {} : {}, {
        p: !loading.value,
        q: order.value && order.value.status === 2
      }, order.value && order.value.status === 2 ? {
        r: common_vendor.o(markMealReady)
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-9074fc7c"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/order/detail.js.map
