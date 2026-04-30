"use strict";
const common_vendor = require("../../../common/vendor.js");
const api_index = require("../../../api/index.js");
const store_index = require("../../../store/index.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const size = 10;
const _sfc_main = {
  __name: "list",
  setup(__props) {
    const store = store_index.useStore();
    const keyword = common_vendor.ref("");
    const currentStatus = common_vendor.ref(null);
    const orders = common_vendor.ref([]);
    const page = common_vendor.ref(1);
    const loading = common_vendor.ref(false);
    const noMore = common_vendor.ref(false);
    const isRefreshing = common_vendor.ref(false);
    const tabs = [
      { name: "全部", status: null },
      { name: "待完成", status: 1 },
      { name: "待送达", status: 2 },
      { name: "待确认", status: 3 },
      { name: "已确认", status: 4 },
      { name: "配送超时", status: 6 }
    ];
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
    const loadData = async (reset = false) => {
      if (loading.value || noMore.value && !reset)
        return;
      loading.value = true;
      if (reset) {
        page.value = 1;
        orders.value = [];
        noMore.value = false;
      }
      try {
        const sellerId = store.user.id;
        let res;
        if (keyword.value) {
          res = await api_index.searchSellerOrders(sellerId, keyword.value, page.value, size);
        } else {
          res = await api_index.getSellerOrderList(sellerId, currentStatus.value, page.value, size);
        }
        if (res.code === 200) {
          const data = res.data || {};
          const newList = data.records || data.list || [];
          if (newList.length < size) {
            noMore.value = true;
          }
          orders.value = [...orders.value, ...newList];
          page.value++;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/admin/order/list.vue:197", "加载订单失败:", error);
        common_vendor.index.showToast({ title: "加载失败", icon: "none" });
      } finally {
        loading.value = false;
        isRefreshing.value = false;
      }
    };
    const handleSearch = () => {
      loadData(true);
    };
    const clearSearch = () => {
      keyword.value = "";
      loadData(true);
    };
    const switchTab = (status) => {
      currentStatus.value = status;
      loadData(true);
    };
    const onRefresh = () => {
      isRefreshing.value = true;
      loadData(true);
    };
    const loadMore = () => {
      loadData();
    };
    const markMealReady = (order) => {
      common_vendor.index.showModal({
        title: "提示",
        content: "确认已出餐？（订单由骑手配送，请勿重复点击）",
        success: async (res) => {
          var _a;
          if (!res.confirm)
            return;
          try {
            const sellerId = store.user.id;
            const updateRes = await api_index.merchantMealReady(order.id, sellerId);
            if (updateRes.code === 200) {
              common_vendor.index.showToast({ title: "已记录出餐", icon: "success" });
              order.mealReadyTime = (_a = updateRes.data) == null ? void 0 : _a.mealReadyTime;
            }
          } catch (error) {
            common_vendor.index.showToast({ title: "操作失败", icon: "none" });
          }
        }
      });
    };
    const goDetail = (orderId) => {
      common_vendor.index.navigateTo({
        url: `/pages/admin/order/detail?id=${orderId}`
      });
    };
    common_vendor.onMounted(() => {
      loadData(true);
    });
    common_vendor.onShow(() => {
      loadData(true);
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.p({
          type: "search",
          size: "20",
          color: "#999"
        }),
        b: common_vendor.o(handleSearch),
        c: keyword.value,
        d: common_vendor.o(($event) => keyword.value = $event.detail.value),
        e: keyword.value
      }, keyword.value ? {
        f: common_vendor.o(clearSearch)
      } : {}, {
        g: common_vendor.f(tabs, (tab, k0, i0) => {
          return {
            a: common_vendor.t(tab.name),
            b: tab.status,
            c: currentStatus.value === tab.status ? 1 : "",
            d: common_vendor.o(($event) => switchTab(tab.status), tab.status)
          };
        }),
        h: orders.value.length > 0
      }, orders.value.length > 0 ? common_vendor.e({
        i: common_vendor.f(orders.value, (order, k0, i0) => {
          var _a, _b;
          return common_vendor.e({
            a: common_vendor.t(order.orderNumber),
            b: common_vendor.t(getStatusName(order.status)),
            c: common_vendor.n("status-" + order.status),
            d: common_vendor.t(formatTime(order.orderTime)),
            e: common_vendor.t((_a = order.address) == null ? void 0 : _a.name),
            f: common_vendor.t((_b = order.address) == null ? void 0 : _b.phone),
            g: common_vendor.t(formatAddress(order.address)),
            h: common_vendor.t(order.amount.toFixed(2)),
            i: common_vendor.f(order.orderDetails, (item, index, i1) => {
              return {
                a: common_vendor.t(item.name),
                b: common_vendor.t(item.number),
                c: index
              };
            }),
            j: order.status === 2
          }, order.status === 2 ? {
            k: common_vendor.o(($event) => markMealReady(order), order.id)
          } : {}, {
            l: common_vendor.o(($event) => goDetail(order.id), order.id),
            m: order.id
          });
        }),
        j: loading.value
      }, loading.value ? {} : noMore.value ? {} : {}, {
        k: noMore.value
      }) : {
        l: common_vendor.p({
          type: "paperpiece",
          size: "80",
          color: "#ccc"
        })
      }, {
        m: common_vendor.o(loadMore),
        n: isRefreshing.value,
        o: common_vendor.o(onRefresh)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-51ff537d"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/order/list.js.map
