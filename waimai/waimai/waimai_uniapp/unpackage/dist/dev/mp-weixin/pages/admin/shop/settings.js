"use strict";
const common_vendor = require("../../../common/vendor.js");
const store_index = require("../../../store/index.js");
const api_index = require("../../../api/index.js");
const utils_config = require("../../../utils/config.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const _sfc_main = {
  __name: "settings",
  setup(__props) {
    const store = store_index.useStore();
    const saving = common_vendor.ref(false);
    const imageRenderKey = common_vendor.ref(0);
    const form = common_vendor.reactive({
      id: null,
      sellerId: null,
      name: "",
      image: "",
      description: "",
      canteenAddress: "",
      status: 1
    });
    const getImageUrl = (imagePath) => {
      if (!imagePath)
        return "";
      return utils_config.resolveAssetUrl(imagePath);
    };
    const loadData = async () => {
      var _a;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      if (!sellerId)
        return;
      try {
        const res = await api_index.getShopSetting(sellerId);
        if (res.code === 200 && res.data) {
          form.id = res.data.id || null;
          form.sellerId = res.data.sellerId || sellerId;
          form.name = res.data.name || "";
          form.image = res.data.image || "";
          form.description = res.data.description || "";
          form.canteenAddress = res.data.canteenAddress || "";
          form.status = res.data.status ?? 1;
        } else {
          form.id = null;
          form.sellerId = sellerId;
        }
      } catch (e) {
        common_vendor.index.showToast({ title: "加载店铺设置失败", icon: "none" });
      }
    };
    common_vendor.onShow(() => {
      loadData();
    });
    const parseUploadResponse = (uploadRes) => {
      if (uploadRes.statusCode !== 200) {
        return { ok: false, message: `上传失败(${uploadRes.statusCode})` };
      }
      const raw = uploadRes.data;
      let data;
      try {
        data = typeof raw === "string" ? JSON.parse(raw) : raw;
      } catch (e) {
        return { ok: false, message: "服务器响应异常" };
      }
      if (data && data.code === 200 && data.data) {
        return { ok: true, path: data.data };
      }
      return { ok: false, message: (data == null ? void 0 : data.message) || "上传失败" };
    };
    const chooseImage = () => {
      common_vendor.index.chooseImage({
        count: 1,
        sizeType: ["compressed"],
        sourceType: ["album", "camera"],
        success: (res) => {
          const tempFilePath = res.tempFilePaths[0];
          common_vendor.index.showLoading({ title: "上传中…" });
          common_vendor.index.uploadFile({
            url: `${utils_config.getApiBaseUrl()}/upload/shop`,
            filePath: tempFilePath,
            name: "file",
            success: (uploadRes) => {
              common_vendor.index.hideLoading();
              const parsed = parseUploadResponse(uploadRes);
              if (parsed.ok) {
                form.image = parsed.path;
                imageRenderKey.value += 1;
                common_vendor.index.showToast({ title: "上传成功，请保存", icon: "none" });
              } else {
                common_vendor.index.showToast({ title: parsed.message, icon: "none" });
              }
            },
            fail: (err) => {
              common_vendor.index.hideLoading();
              const msg = (err == null ? void 0 : err.errMsg) || "上传失败";
              common_vendor.index.showToast({ title: msg.includes("fail") ? "网络异常，请检查与电脑是否同网" : msg, icon: "none" });
            }
          });
        }
      });
    };
    const handleSave = async () => {
      var _a;
      const sellerId = (_a = store.user) == null ? void 0 : _a.id;
      if (!sellerId) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      if (!form.name.trim()) {
        common_vendor.index.showToast({ title: "请输入店铺名称", icon: "none" });
        return;
      }
      if (!form.image) {
        common_vendor.index.showToast({ title: "请上传店铺图片", icon: "none" });
        return;
      }
      saving.value = true;
      try {
        const payload = {
          id: form.id,
          sellerId,
          name: form.name.trim(),
          image: form.image,
          description: form.description || "",
          canteenAddress: (form.canteenAddress || "").trim(),
          status: form.status ?? 1,
          updateUser: sellerId
        };
        const res = await api_index.updateShopSetting(payload);
        if (res.code === 200) {
          const msg = res.message && res.message !== "成功" ? res.message : "";
          if (msg && (msg.includes("平台审核") || msg.includes("审核"))) {
            common_vendor.index.showModal({
              title: "已提交审核",
              content: msg,
              showCancel: false
            });
          } else {
            common_vendor.index.showToast({ title: "保存成功", icon: "success" });
          }
        } else {
          common_vendor.index.showToast({ title: res.message || "保存失败", icon: "none" });
        }
      } catch (e) {
        const m = (e == null ? void 0 : e.message) || "";
        if (m && (m.includes("平台审核") || m.includes("审核"))) {
          common_vendor.index.showModal({ title: "已提交审核", content: m, showCancel: false });
        } else {
          common_vendor.index.showToast({ title: "保存失败", icon: "none" });
        }
      } finally {
        saving.value = false;
      }
    };
    const goBack = () => {
      common_vendor.index.navigateBack();
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.p({
          type: "back",
          size: "22",
          color: "#333"
        }),
        b: common_vendor.o(goBack),
        c: form.image
      }, form.image ? {
        d: form.image + "_" + imageRenderKey.value,
        e: getImageUrl(form.image)
      } : {
        f: common_vendor.p({
          type: "camera-filled",
          size: "32",
          color: "#999"
        })
      }, {
        g: common_vendor.o(chooseImage),
        h: form.name,
        i: common_vendor.o(($event) => form.name = $event.detail.value),
        j: form.canteenAddress,
        k: common_vendor.o(($event) => form.canteenAddress = $event.detail.value),
        l: common_vendor.t(saving.value ? "保存中…" : "保存"),
        m: saving.value,
        n: common_vendor.o(handleSave)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-960bf015"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../../.sourcemap/mp-weixin/pages/admin/shop/settings.js.map
