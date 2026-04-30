"use strict";
const common_vendor = require("../../common/vendor.js");
const store_index = require("../../store/index.js");
const api_index = require("../../api/index.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const pageSize = 10;
const _sfc_main = {
  __name: "list",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(false);
    const loadingMore = common_vendor.ref(false);
    const refreshing = common_vendor.ref(false);
    const orders = common_vendor.ref([]);
    const activeTab = common_vendor.ref("pending");
    const orderNumberKeyword = common_vendor.ref("");
    const page = common_vendor.ref(1);
    const noMore = common_vendor.ref(false);
    const total = common_vendor.ref(0);
    const tabs = [
      { key: "pending", label: "待完成" },
      { key: "shipping", label: "待送达" },
      { key: "confirm", label: "待确认" },
      { key: "completed", label: "已确认" },
      { key: "timeout", label: "配送超时" }
    ];
    const tabToStatus = {
      pending: 1,
      shipping: 2,
      confirm: 3,
      completed: 4,
      timeout: 6
    };
    const getStatusCode = (order) => {
      const raw = order == null ? void 0 : order.status;
      const code = Number(raw);
      return Number.isNaN(code) ? null : code;
    };
    const getOrderId = (order) => (order == null ? void 0 : order.id) ?? (order == null ? void 0 : order.orderId);
    const getOrderNo = (order) => (order == null ? void 0 : order.orderNumber) || (order == null ? void 0 : order.number) || (order == null ? void 0 : order.orderNo) || `#${getOrderId(order)}`;
    const getShopName = (order) => {
      var _a, _b;
      return (order == null ? void 0 : order.shopName) ?? ((_a = order == null ? void 0 : order.seller) == null ? void 0 : _a.nickname) ?? ((_b = order == null ? void 0 : order.seller) == null ? void 0 : _b.username) ?? (order == null ? void 0 : order.sellerName) ?? "商家";
    };
    const formatOrderTime = (order) => {
      const raw = (order == null ? void 0 : order.orderTime) ?? (order == null ? void 0 : order.createTime) ?? "";
      if (!raw)
        return "";
      const d = new Date(raw);
      if (Number.isNaN(d.getTime()))
        return String(raw);
      const y = d.getFullYear();
      const m = String(d.getMonth() + 1).padStart(2, "0");
      const day = String(d.getDate()).padStart(2, "0");
      const h = String(d.getHours()).padStart(2, "0");
      const min = String(d.getMinutes()).padStart(2, "0");
      return `${y}-${m}-${day} ${h}:${min}`;
    };
    const getItemCount = (order) => {
      if ((order == null ? void 0 : order.itemCount) !== void 0)
        return order.itemCount;
      if ((order == null ? void 0 : order.sumNum) !== void 0)
        return order.sumNum;
      if ((order == null ? void 0 : order.numberOfItems) !== void 0)
        return order.numberOfItems;
      if (Array.isArray(order == null ? void 0 : order.orderDetails)) {
        return order.orderDetails.reduce((sum, item) => sum + Number((item == null ? void 0 : item.number) || (item == null ? void 0 : item.quantity) || 0), 0);
      }
      return 0;
    };
    const getOrderAmount = (order) => (order == null ? void 0 : order.amount) ?? (order == null ? void 0 : order.totalAmount) ?? 0;
    const formatAmount = (amount) => {
      const num = Number(amount || 0);
      return Number.isNaN(num) ? "0.00" : num.toFixed(2);
    };
    const getStatusLabel = (order) => {
      const code = getStatusCode(order);
      if (code === 1)
        return "待完成";
      if (code === 2)
        return "待送达";
      if (code === 3) {
        if (order == null ? void 0 : order.completeTime)
          return "已确认";
        return "待确认";
      }
      if (code === 4)
        return "已确认";
      if (code === 5)
        return "已取消";
      if (code === 6)
        return "配送超时";
      return "未知状态";
    };
    const goDetail = (order) => {
      const id = getOrderId(order);
      if (!id)
        return;
      common_vendor.index.navigateTo({
        url: `/pages/order/detail?id=${id}`
      });
    };
    const parseListResponse = (data) => {
      if (!data)
        return { list: [], total: 0 };
      if (Array.isArray(data))
        return { list: data, total: data.length };
      const list = data.records || data.list || data.rows || [];
      const t = data.total != null ? Number(data.total) : list.length;
      return { list, total: t };
    };
    const fetchPage = async (reset) => {
      var _a;
      if (!((_a = store.user) == null ? void 0 : _a.id)) {
        orders.value = [];
        return;
      }
      const status = tabToStatus[activeTab.value];
      const kw = orderNumberKeyword.value.trim();
      if (reset) {
        page.value = 1;
        orders.value = [];
        noMore.value = false;
        total.value = 0;
        loading.value = true;
      } else {
        if (noMore.value || loadingMore.value)
          return;
        loadingMore.value = true;
      }
      try {
        const res = await api_index.getOrderList(store.user.id, status, page.value, pageSize, kw || null);
        const data = res == null ? void 0 : res.data;
        const { list, total: t } = parseListResponse(data);
        total.value = t;
        if (reset) {
          orders.value = list;
        } else {
          orders.value = [...orders.value, ...list];
        }
        const reachedEnd = list.length < pageSize || Number(total.value) > 0 && orders.value.length >= Number(total.value);
        if (reachedEnd) {
          noMore.value = true;
        } else {
          page.value += 1;
        }
      } catch (e) {
        if (reset)
          orders.value = [];
      } finally {
        loading.value = false;
        loadingMore.value = false;
        refreshing.value = false;
      }
    };
    const loadMore = () => {
      if (!noMore.value && !loading.value) {
        fetchPage(false);
      }
    };
    const onRefresh = () => {
      refreshing.value = true;
      fetchPage(true);
    };
    const switchTab = (key) => {
      activeTab.value = key;
      fetchPage(true);
    };
    const onSearchConfirm = () => {
      fetchPage(true);
    };
    const clearSearch = () => {
      orderNumberKeyword.value = "";
      fetchPage(true);
    };
    common_vendor.onLoad((query) => {
      const status = query == null ? void 0 : query.status;
      if (status && tabs.some((tab) => tab.key === status)) {
        activeTab.value = status;
      }
    });
    common_vendor.onShow(() => {
      fetchPage(true);
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.p({
          type: "search",
          size: "18",
          color: "#999"
        }),
        b: common_vendor.o(onSearchConfirm),
        c: orderNumberKeyword.value,
        d: common_vendor.o(($event) => orderNumberKeyword.value = $event.detail.value),
        e: orderNumberKeyword.value
      }, orderNumberKeyword.value ? {
        f: common_vendor.o(clearSearch)
      } : {}, {
        g: common_vendor.f(tabs, (tab, k0, i0) => {
          return {
            a: common_vendor.t(tab.label),
            b: tab.key,
            c: activeTab.value === tab.key ? 1 : "",
            d: common_vendor.o(($event) => switchTab(tab.key), tab.key)
          };
        }),
        h: loading.value && page.value === 1
      }, loading.value && page.value === 1 ? {} : orders.value.length === 0 ? {
        j: common_vendor.p({
          type: "inbox",
          size: "52",
          color: "#c7c7c7"
        })
      } : common_vendor.e({
        k: common_vendor.f(orders.value, (order, k0, i0) => {
          return {
            a: common_vendor.t(getOrderNo(order)),
            b: common_vendor.t(getStatusLabel(order)),
            c: common_vendor.t(getShopName(order)),
            d: common_vendor.t(formatOrderTime(order)),
            e: common_vendor.t(getItemCount(order)),
            f: common_vendor.t(formatAmount(getOrderAmount(order))),
            g: getOrderId(order),
            h: common_vendor.o(($event) => goDetail(order), getOrderId(order))
          };
        }),
        l: loadingMore.value
      }, loadingMore.value ? {} : noMore.value && orders.value.length > 0 ? {} : {}, {
        m: noMore.value && orders.value.length > 0
      }), {
        i: orders.value.length === 0,
        n: common_vendor.o(loadMore),
        o: refreshing.value,
        p: common_vendor.o(onRefresh)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-456ecf67"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/order/list.js.map
