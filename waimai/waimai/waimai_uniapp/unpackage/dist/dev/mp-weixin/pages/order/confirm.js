"use strict";
const common_vendor = require("../../common/vendor.js");
const store_index = require("../../store/index.js");
const api_index = require("../../api/index.js");
const utils_config = require("../../utils/config.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const _sfc_main = {
  __name: "confirm",
  setup(__props) {
    const store = store_index.useStore();
    const shopIdRef = common_vendor.ref("");
    const buyNowMode = common_vendor.ref(false);
    const buyNowItems = common_vendor.ref([]);
    const selectedAddress = common_vendor.ref(null);
    const selectedPayment = common_vendor.ref("wechat");
    const orderRemark = common_vendor.ref("");
    const paymentOptions = [
      { id: "wechat", name: "微信支付" },
      { id: "alipay", name: "支付宝" }
    ];
    const getPaymentIconType = (paymentId) => {
      return paymentId === "wechat" ? "weixin" : "wallet";
    };
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "/static/uploads/默认.png";
      return utils_config.resolveAssetUrl(imagePath);
    };
    const cartItems = common_vendor.computed(() => {
      if (buyNowMode.value) {
        return buyNowItems.value;
      }
      const sid = shopIdRef.value;
      if (!sid)
        return [];
      return store.getCartItemsByShopId(sid);
    });
    const emptyGoodsHint = common_vendor.computed(
      () => buyNowMode.value ? "未能加载商品，请返回商品页重试" : "暂无商品，请返回购物车添加"
    );
    const goodsPrice = common_vendor.computed(
      () => cartItems.value.reduce((t, i) => t + Number(i.price) * Number(i.quantity), 0)
    );
    const totalPrice = common_vendor.computed(() => goodsPrice.value);
    const selectAddress = () => {
      common_vendor.index.navigateTo({
        url: "/pages/address/list"
      });
    };
    const submitOrder = async () => {
      if (!selectedAddress.value) {
        common_vendor.index.showToast({ title: "请选择收货地址", icon: "none" });
        return;
      }
      if (cartItems.value.length === 0) {
        common_vendor.index.showToast({ title: "购物车为空", icon: "none" });
        return;
      }
      const sid = shopIdRef.value ? Number(shopIdRef.value) : null;
      const orderData = {
        userId: store.user.id,
        sellerId: sid,
        addressId: selectedAddress.value.id,
        address: {
          id: selectedAddress.value.id,
          name: selectedAddress.value.name,
          phone: selectedAddress.value.phone,
          province: selectedAddress.value.province || "",
          city: selectedAddress.value.city || "",
          district: selectedAddress.value.district || "",
          detail: selectedAddress.value.detail || "",
          isDefault: selectedAddress.value.isDefault || 0
        },
        paymentMethod: selectedPayment.value === "wechat" ? 1 : 2,
        remark: orderRemark.value,
        amount: totalPrice.value,
        orderDetails: cartItems.value.map((item) => ({
          dishId: item.dishId || null,
          setmealId: item.setmealId || null,
          name: item.name,
          number: item.quantity,
          price: item.price,
          image: item.image || null
        }))
      };
      try {
        const response = await api_index.createOrder(orderData);
        if (response.code === 200) {
          const created = response.data;
          const oid = created == null ? void 0 : created.id;
          const amt = totalPrice.value;
          if (buyNowMode.value) {
            try {
              common_vendor.index.removeStorageSync("__waimai_confirm_buy_now");
            } catch (e) {
            }
            buyNowItems.value = [];
            buyNowMode.value = false;
          } else if (shopIdRef.value) {
            await store.clearCart(shopIdRef.value);
          }
          if (oid != null) {
            common_vendor.index.redirectTo({
              url: `/pages/order/pay-result?orderId=${encodeURIComponent(oid)}&amount=${encodeURIComponent(String(amt))}`
            });
          } else {
            common_vendor.index.showToast({ title: "订单创建成功", icon: "success" });
            setTimeout(() => common_vendor.index.redirectTo({ url: "/pages/order/list" }), 1200);
          }
        } else {
          common_vendor.index.showToast({ title: response.message || "订单创建失败", icon: "none" });
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/order/confirm.vue:213", e);
        common_vendor.index.showToast({ title: "网络错误，请重试", icon: "none" });
      }
    };
    common_vendor.onLoad(async (options) => {
      var _a;
      const raw = options == null ? void 0 : options.shopId;
      shopIdRef.value = raw != null && raw !== "" ? String(raw) : "";
      const isBuyNow = (options == null ? void 0 : options.buyNow) === "1" || (options == null ? void 0 : options.buyNow) === 1;
      buyNowMode.value = !!isBuyNow;
      buyNowItems.value = [];
      if (isBuyNow) {
        try {
          const stored = common_vendor.index.getStorageSync("__waimai_confirm_buy_now");
          const parsed = typeof stored === "string" && stored ? JSON.parse(stored) : stored;
          if (parsed && Array.isArray(parsed.items) && parsed.items.length > 0) {
            buyNowItems.value = parsed.items;
          }
        } catch (e) {
          common_vendor.index.__f__("error", "at pages/order/confirm.vue:236", "读取立即购买数据失败", e);
        }
      } else if (((_a = store.user) == null ? void 0 : _a.id) && shopIdRef.value) {
        await store.loadCartFromStorage(shopIdRef.value);
      }
    });
    common_vendor.onShow(async () => {
      var _a;
      if (!((_a = store.user) == null ? void 0 : _a.id)) {
        return;
      }
      if (!buyNowMode.value && shopIdRef.value) {
        await store.loadCartFromStorage(shopIdRef.value);
      }
      await store.loadAddresses();
      const addresses = store.addresses;
      if (addresses.length === 0) {
        selectedAddress.value = null;
        return;
      }
      if (selectedAddress.value) {
        const found = addresses.find((a) => String(a.id) === String(selectedAddress.value.id));
        selectedAddress.value = found || addresses.find((a) => a.isDefault === 1) || addresses[0];
      } else {
        selectedAddress.value = addresses.find((a) => a.isDefault === 1) || addresses[0];
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: selectedAddress.value
      }, selectedAddress.value ? common_vendor.e({
        b: common_vendor.t(selectedAddress.value.name),
        c: common_vendor.t(selectedAddress.value.phone),
        d: selectedAddress.value.isDefault === 1
      }, selectedAddress.value.isDefault === 1 ? {} : {}, {
        e: common_vendor.t(selectedAddress.value.detail)
      }) : {}, {
        f: common_vendor.p({
          type: "right",
          size: "18",
          color: "#999"
        }),
        g: common_vendor.o(selectAddress),
        h: cartItems.value.length === 0
      }, cartItems.value.length === 0 ? {
        i: common_vendor.t(emptyGoodsHint.value)
      } : {
        j: common_vendor.f(cartItems.value, (item, k0, i0) => {
          return {
            a: getImageUrl(item.image),
            b: common_vendor.t(item.name),
            c: common_vendor.t(Number(item.price).toFixed(2)),
            d: common_vendor.t(item.quantity),
            e: item.id
          };
        })
      }, {
        k: common_vendor.f(paymentOptions, (option, k0, i0) => {
          return {
            a: "324e7894-1-" + i0,
            b: common_vendor.p({
              type: getPaymentIconType(option.id),
              size: "24",
              color: "#333"
            }),
            c: common_vendor.t(option.name),
            d: "324e7894-2-" + i0,
            e: common_vendor.p({
              type: selectedPayment.value === option.id ? "checkbox-filled" : "circle",
              size: "18",
              color: selectedPayment.value === option.id ? "#ff6b6b" : "#bbb"
            }),
            f: option.id,
            g: selectedPayment.value === option.id ? 1 : "",
            h: common_vendor.o(($event) => selectedPayment.value = option.id, option.id)
          };
        }),
        l: orderRemark.value,
        m: common_vendor.o(($event) => orderRemark.value = $event.detail.value),
        n: common_vendor.t(goodsPrice.value.toFixed(2)),
        o: common_vendor.t(totalPrice.value.toFixed(2)),
        p: common_vendor.t(totalPrice.value.toFixed(2)),
        q: common_vendor.o(submitOrder)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-324e7894"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/order/confirm.js.map
