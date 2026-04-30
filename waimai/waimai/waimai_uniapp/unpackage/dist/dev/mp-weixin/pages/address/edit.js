"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const utils_amap = require("../../utils/amap.js");
const utils_dorms = require("../../utils/dorms.js");
const FIXED_PROVINCE = "湖北省";
const FIXED_CITY = "黄冈市";
const FIXED_DISTRICT = "黄州区";
const _sfc_main = {
  __name: "edit",
  setup(__props) {
    const store = store_index.useStore();
    const isEdit = common_vendor.ref(false);
    const addressId = common_vendor.ref(null);
    const form = common_vendor.ref({ name: "", phone: "" });
    const roomNo = common_vendor.ref("");
    const selectedDormName = common_vendor.ref("");
    const isDefault = common_vendor.ref(false);
    const saving = common_vendor.ref(false);
    const dormPickerVisible = common_vendor.ref(false);
    const dormPickerIndex = common_vendor.ref([0]);
    const dormBuildings = common_vendor.computed(() => utils_dorms.DORM_BUILDINGS);
    const onDefaultChange = (e) => {
      isDefault.value = e.detail.value;
    };
    common_vendor.onLoad(async (options) => {
      common_vendor.index.setNavigationBarTitle({ title: (options == null ? void 0 : options.id) ? "编辑地址" : "新增地址" });
      if (options == null ? void 0 : options.id) {
        isEdit.value = true;
        addressId.value = Number(options.id);
        await loadAddressDetail();
      }
    });
    const loadAddressDetail = async () => {
      var _a;
      try {
        const userId = (_a = store.user) == null ? void 0 : _a.id;
        const res = await api_index.getAddressList(userId);
        if (res.code === 200) {
          const list = res.data || [];
          const addr = list.find((a) => String(a.id) === String(addressId.value));
          if (addr) {
            form.value.name = addr.name || "";
            form.value.phone = addr.phone || "";
            isDefault.value = addr.isDefault === 1;
            const { building, room } = utils_dorms.parseDetailToBuildingRoom(addr.detail || "");
            selectedDormName.value = building;
            roomNo.value = room;
          }
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/address/edit.vue:128", "加载地址详情失败:", error);
      }
    };
    const openDormPicker = () => {
      const idx = Math.max(
        0,
        utils_dorms.DORM_BUILDINGS.findIndex((d) => d.name === selectedDormName.value)
      );
      dormPickerIndex.value = [idx < 0 ? 0 : idx];
      dormPickerVisible.value = true;
    };
    const closeDormPicker = () => {
      dormPickerVisible.value = false;
    };
    const onDormPickerChange = (e) => {
      dormPickerIndex.value = e.detail.value;
    };
    const confirmDorm = () => {
      const i = dormPickerIndex.value[0] || 0;
      const d = utils_dorms.DORM_BUILDINGS[i];
      if (d)
        selectedDormName.value = d.name;
      closeDormPicker();
    };
    const handleGetLocation = () => {
      common_vendor.index.authorize({
        scope: "scope.userLocation",
        success: () => runGetLocation(),
        fail: () => {
          common_vendor.index.showModal({
            title: "需要位置权限",
            content: "开启位置权限后，将通过高德地图解析并匹配宿舍楼。",
            confirmText: "去设置",
            success: (r) => {
              if (r.confirm)
                common_vendor.index.openSetting();
            }
          });
        }
      });
    };
    const prettifyRegeoError = (e) => {
      const raw = String((e == null ? void 0 : e.message) || (e == null ? void 0 : e.errMsg) || "").toUpperCase();
      if (raw.includes("USERKEY_PLAT_NOMATCH")) {
        return "高德服务配置异常（Key 与平台不匹配），已按定位匹配最近宿舍楼";
      }
      if (raw.includes("INVALID_USER_KEY")) {
        return "高德服务配置异常（Key 无效），已按定位匹配最近宿舍楼";
      }
      return "位置解析失败，已按定位匹配最近宿舍楼";
    };
    const runGetLocation = () => {
      common_vendor.index.getLocation({
        type: "gcj02",
        isHighAccuracy: true,
        success: async (res) => {
          const { latitude, longitude } = res;
          let geo = null;
          try {
            geo = await utils_amap.regeoByLngLat(longitude, latitude, { extensions: "all", radius: 1200 });
          } catch (e) {
            const nearest = utils_dorms.findNearestDorm(latitude, longitude);
            if (nearest == null ? void 0 : nearest.name) {
              selectedDormName.value = nearest.name;
              common_vendor.index.showToast({
                title: prettifyRegeoError(e),
                icon: "none",
                duration: 3200
              });
            } else {
              common_vendor.index.showToast({
                title: "位置解析失败，请手动选择宿舍楼",
                icon: "none",
                duration: 2800
              });
            }
            return;
          }
          const dormName = utils_dorms.matchDormNameFromAmapPayload(geo);
          if (dormName) {
            selectedDormName.value = dormName;
            common_vendor.index.showToast({ title: `宿舍楼：${dormName}`, icon: "success" });
          } else {
            const nearest = utils_dorms.findNearestDorm(latitude, longitude);
            if (nearest == null ? void 0 : nearest.name) {
              selectedDormName.value = nearest.name;
              common_vendor.index.showToast({
                title: `未识别宿舍楼，已匹配最近：${nearest.name}`,
                icon: "none",
                duration: 3e3
              });
            } else {
              common_vendor.index.showToast({
                title: "未从高德结果中识别到宿舍楼，请手动选择",
                icon: "none",
                duration: 2800
              });
            }
          }
        },
        fail: () => {
          common_vendor.index.showToast({ title: "定位失败，请手动选择宿舍楼", icon: "none" });
        }
      });
    };
    const validateForm = () => {
      if (!form.value.name.trim()) {
        common_vendor.index.showToast({ title: "请输入收货人姓名", icon: "none" });
        return false;
      }
      if (!/^1[3-9]\d{9}$/.test(String(form.value.phone).trim())) {
        common_vendor.index.showToast({ title: "请输入正确的手机号", icon: "none" });
        return false;
      }
      if (!selectedDormName.value) {
        common_vendor.index.showToast({ title: "请选择宿舍楼或使用「获取定位」", icon: "none" });
        return false;
      }
      if (!roomNo.value.trim()) {
        common_vendor.index.showToast({ title: "请输入宿舍号", icon: "none" });
        return false;
      }
      return true;
    };
    const buildDetail = () => `${selectedDormName.value} ${roomNo.value.trim()}`.trim();
    const handleSave = async () => {
      var _a;
      if (!validateForm())
        return;
      saving.value = true;
      try {
        const detailStr = buildDetail();
        const dormGeo = utils_dorms.getDormLngLatFromDetail(detailStr);
        const payload = {
          userId: (_a = store.user) == null ? void 0 : _a.id,
          name: form.value.name.trim(),
          phone: String(form.value.phone).trim(),
          province: FIXED_PROVINCE,
          city: FIXED_CITY,
          district: FIXED_DISTRICT,
          detail: detailStr,
          postalCode: null,
          isDefault: isDefault.value ? 1 : 0,
          status: 1
        };
        if (dormGeo) {
          payload.latitude = dormGeo.lat;
          payload.longitude = dormGeo.lng;
        }
        let res;
        if (isEdit.value) {
          payload.id = addressId.value;
          res = await api_index.updateAddress(payload);
        } else {
          res = await api_index.addAddress(payload);
        }
        if (res.code === 200) {
          common_vendor.index.showToast({ title: isEdit.value ? "修改成功" : "添加成功", icon: "success" });
          setTimeout(() => common_vendor.index.navigateBack(), 1500);
        }
      } catch (error) {
        common_vendor.index.showToast({ title: "保存失败，请重试", icon: "none" });
      } finally {
        saving.value = false;
      }
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: form.value.name,
        b: common_vendor.o(($event) => form.value.name = $event.detail.value),
        c: form.value.phone,
        d: common_vendor.o(($event) => form.value.phone = $event.detail.value),
        e: common_vendor.t(selectedDormName.value || "请选择宿舍楼（仅校内）"),
        f: !selectedDormName.value ? 1 : "",
        g: common_vendor.o(openDormPicker),
        h: common_vendor.o(handleGetLocation),
        i: roomNo.value,
        j: common_vendor.o(($event) => roomNo.value = $event.detail.value),
        k: isDefault.value,
        l: common_vendor.o(onDefaultChange),
        m: common_vendor.t(saving.value ? "保存中..." : "保存"),
        n: saving.value,
        o: common_vendor.o(handleSave),
        p: dormPickerVisible.value
      }, dormPickerVisible.value ? {
        q: common_vendor.o(closeDormPicker),
        r: common_vendor.o(confirmDorm),
        s: common_vendor.f(dormBuildings.value, (d, i, i0) => {
          return {
            a: common_vendor.t(d.name),
            b: i
          };
        }),
        t: dormPickerIndex.value,
        v: common_vendor.o(onDormPickerChange),
        w: common_vendor.o(() => {
        }),
        x: common_vendor.o(closeDormPicker)
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-dcb1f0d8"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/address/edit.js.map
