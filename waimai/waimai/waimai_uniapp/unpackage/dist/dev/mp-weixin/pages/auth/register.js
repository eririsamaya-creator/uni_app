"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const utils_config = require("../../utils/config.js");
const utils_amap = require("../../utils/amap.js");
const utils_campus = require("../../utils/campus.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
const CAMPUS_REGISTER_MSG = "当前位置不在黄冈师范学院内，无法注册商家";
const _sfc_main = {
  __name: "register",
  setup(__props) {
    const loading = common_vendor.ref(false);
    const form = common_vendor.reactive({
      username: "",
      password: "",
      confirmPassword: "",
      phone: "",
      role: "BUYER",
      avatar: "",
      tastePreference: [],
      hometown: "",
      shopLatitude: null,
      shopLongitude: null,
      shopAddress: ""
    });
    const provinces = [
      "北京",
      "天津",
      "河北",
      "山西",
      "内蒙古",
      "辽宁",
      "吉林",
      "黑龙江",
      "上海",
      "江苏",
      "浙江",
      "安徽",
      "福建",
      "江西",
      "山东",
      "河南",
      "湖北",
      "湖南",
      "广东",
      "广西",
      "海南",
      "重庆",
      "四川",
      "贵州",
      "云南",
      "西藏",
      "陕西",
      "甘肃",
      "青海",
      "宁夏",
      "新疆",
      "香港",
      "澳门",
      "台湾"
    ];
    const tasteOptions = [
      "辣",
      "甜",
      "咸",
      "酸",
      "苦",
      "清淡",
      "浓郁",
      "麻",
      "鲜",
      "香"
    ];
    const searchProvinces = (keyword) => {
      if (!keyword)
        return [];
      const filtered = provinces.filter((province) => province.includes(keyword));
      return [...new Set(filtered)];
    };
    const selectProvince = (province) => {
      form.hometown = province;
    };
    const selectTaste = (taste) => {
      const index = form.tastePreference.indexOf(taste);
      if (index > -1) {
        form.tastePreference.splice(index, 1);
      } else {
        form.tastePreference.push(taste);
      }
    };
    const applyLocationFromGps = async (longitude, latitude) => {
      if (!utils_campus.isInsideCampus(latitude, longitude)) {
        form.shopLongitude = null;
        form.shopLatitude = null;
        form.shopAddress = "";
        common_vendor.index.showToast({ title: CAMPUS_REGISTER_MSG, icon: "none" });
        return false;
      }
      try {
        const geo = await utils_amap.regeoByLngLat(longitude, latitude, { extensions: "all", radius: 1500 });
        const poi = utils_amap.pickNearestCanteenPoi(geo.pois || [], longitude, latitude);
        if (poi && utils_campus.isInsideCampus(poi.lat, poi.lng)) {
          form.shopLongitude = poi.lng;
          form.shopLatitude = poi.lat;
          form.shopAddress = (poi.label || "").trim() || (geo.formattedAddress || "").trim();
        } else {
          form.shopLongitude = longitude;
          form.shopLatitude = latitude;
          const comp = geo.component || {};
          const nameParts = [
            comp.neighborhood,
            comp.township,
            comp.district,
            comp.city,
            comp.province
          ].filter(Boolean);
          const formatted = (geo.formattedAddress || "").trim();
          form.shopAddress = formatted || (nameParts.length ? nameParts.join("") : "") || "黄冈师范学院（高德定位）";
        }
      } catch (e) {
        form.shopLongitude = longitude;
        form.shopLatitude = latitude;
        form.shopAddress = "黄冈师范学院（高德定位）";
        common_vendor.index.__f__("warn", "at pages/auth/register.vue:266", "逆地理失败", e);
      }
      return true;
    };
    const pickLocationGps = () => {
      common_vendor.index.getLocation({
        type: "gcj02",
        success: async (res) => {
          const ok = await applyLocationFromGps(res.longitude, res.latitude);
          if (ok) {
            const snapped = /食堂|餐厅|餐饮/.test(form.shopAddress || "");
            common_vendor.index.showToast({
              title: snapped ? "已对齐高德附近的食堂/餐饮点" : "已获取位置（高德解析）",
              icon: "success"
            });
          }
        },
        fail: () => {
          common_vendor.index.showToast({ title: "定位失败，请检查权限", icon: "none" });
        }
      });
    };
    const handleRegister = async () => {
      if (!form.username) {
        common_vendor.index.showToast({
          title: "请输入用户名",
          icon: "none"
        });
        return;
      }
      if (!form.password) {
        common_vendor.index.showToast({
          title: "请输入密码",
          icon: "none"
        });
        return;
      }
      if (form.password !== form.confirmPassword) {
        common_vendor.index.showToast({
          title: "两次输入的密码不一致",
          icon: "none"
        });
        return;
      }
      if (!form.phone) {
        common_vendor.index.showToast({
          title: "请输入手机号",
          icon: "none"
        });
        return;
      }
      const phoneRegex = /^1[3-9]\d{9}$/;
      if (!phoneRegex.test(form.phone)) {
        common_vendor.index.showToast({
          title: "请输入正确的 11 位手机号",
          icon: "none"
        });
        return;
      }
      if (!form.role) {
        common_vendor.index.showToast({
          title: "请选择用户角色",
          icon: "none"
        });
        return;
      }
      if (form.role === "BUYER") {
        if (!form.tastePreference || form.tastePreference.length === 0) {
          common_vendor.index.showToast({
            title: "请至少选择一种口味偏好",
            icon: "none"
          });
          return;
        }
        if (!form.hometown || !form.hometown.trim()) {
          common_vendor.index.showToast({
            title: "请填写来自省份",
            icon: "none"
          });
          return;
        }
        if (!provinces.includes(form.hometown)) {
          common_vendor.index.showToast({
            title: "请选择有效的国内省份",
            icon: "none"
          });
          return;
        }
      }
      if (form.role === "SELLER") {
        if (form.shopLatitude == null || form.shopLongitude == null) {
          common_vendor.index.showToast({
            title: "商家注册请完成店铺定位",
            icon: "none"
          });
          return;
        }
        if (!utils_campus.isInsideCampus(form.shopLatitude, form.shopLongitude)) {
          common_vendor.index.showToast({ title: CAMPUS_REGISTER_MSG, icon: "none" });
          return;
        }
        if (!form.shopAddress || !form.shopAddress.trim()) {
          common_vendor.index.showToast({
            title: "请重新获取定位以解析位置名称",
            icon: "none"
          });
          return;
        }
      }
      loading.value = true;
      try {
        const payload = {
          username: form.username,
          password: form.password,
          phone: form.phone,
          role: form.role,
          avatar: form.avatar,
          tastePreference: form.role === "BUYER" && form.tastePreference && form.tastePreference.length ? form.tastePreference.join(",") : "",
          hometown: form.role === "BUYER" ? form.hometown : ""
        };
        if (form.role === "SELLER") {
          payload.shopLatitude = form.shopLatitude;
          payload.shopLongitude = form.shopLongitude;
          payload.shopAddress = form.shopAddress || "";
        }
        const response = await api_index.register(payload);
        if (!response || response.code !== 200) {
          throw new Error(response.message || "注册失败");
        }
        const pendingStaff = form.role === "SELLER" || form.role === "RIDER";
        common_vendor.index.showToast({
          title: pendingStaff ? "已提交，管理员审核通过后即可登录" : "注册成功",
          icon: "success"
        });
        setTimeout(() => {
          common_vendor.index.navigateTo({
            url: "/pages/auth/login"
          });
        }, pendingStaff ? 2e3 : 1500);
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/auth/register.vue:422", "注册失败:", error);
        const msg = (error == null ? void 0 : error.message) || (error == null ? void 0 : error.msg) || (typeof error === "string" ? error : "") || "注册失败，请重试";
        common_vendor.index.showToast({
          title: msg,
          icon: "none"
        });
      } finally {
        loading.value = false;
      }
    };
    const handleBack = () => {
      common_vendor.index.navigateBack();
    };
    const handleLogin = () => {
      common_vendor.index.navigateTo({
        url: "/pages/auth/login"
      });
    };
    const chooseAvatar = () => {
      common_vendor.index.chooseImage({
        count: 1,
        sizeType: ["compressed"],
        sourceType: ["album", "camera"],
        success: (res) => {
          common_vendor.index.uploadFile({
            url: `${utils_config.getApiBaseUrl()}/upload/avatar`,
            filePath: res.tempFilePaths[0],
            name: "file",
            success: (uploadRes) => {
              try {
                const result = JSON.parse(uploadRes.data);
                if (result.code === 200) {
                  form.avatar = result.data;
                  common_vendor.index.showToast({
                    title: "上传成功",
                    icon: "success"
                  });
                } else {
                  common_vendor.index.showToast({
                    title: "上传失败: " + result.message,
                    icon: "none"
                  });
                }
              } catch (error) {
                common_vendor.index.__f__("error", "at pages/auth/register.vue:474", "解析上传结果失败:", error);
                common_vendor.index.showToast({
                  title: "上传失败，请重试",
                  icon: "none"
                });
              }
            },
            fail: (err) => {
              common_vendor.index.__f__("error", "at pages/auth/register.vue:482", "上传头像失败:", err);
              common_vendor.index.showToast({
                title: "上传失败，请重试",
                icon: "none"
              });
            }
          });
        },
        fail: (err) => {
          common_vendor.index.__f__("error", "at pages/auth/register.vue:491", "选择头像失败:", err);
        }
      });
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.p({
          type: "back",
          size: "24",
          color: "#333"
        }),
        b: common_vendor.o(handleBack),
        c: form.username,
        d: common_vendor.o(($event) => form.username = $event.detail.value),
        e: form.password,
        f: common_vendor.o(($event) => form.password = $event.detail.value),
        g: form.confirmPassword,
        h: common_vendor.o(($event) => form.confirmPassword = $event.detail.value),
        i: form.phone,
        j: common_vendor.o(($event) => form.phone = $event.detail.value),
        k: form.role === "BUYER" ? 1 : "",
        l: common_vendor.o(($event) => form.role = "BUYER"),
        m: form.role === "SELLER" ? 1 : "",
        n: common_vendor.o(($event) => form.role = "SELLER"),
        o: form.role === "RIDER" ? 1 : "",
        p: common_vendor.o(($event) => form.role = "RIDER"),
        q: form.role === "SELLER"
      }, form.role === "SELLER" ? common_vendor.e({
        r: common_vendor.o(pickLocationGps),
        s: form.shopLatitude != null && form.shopAddress
      }, form.shopLatitude != null && form.shopAddress ? {
        t: common_vendor.t(form.shopAddress)
      } : {}) : {}, {
        v: form.role === "BUYER"
      }, form.role === "BUYER" ? {
        w: common_vendor.f(tasteOptions, (taste, k0, i0) => {
          return {
            a: common_vendor.t(taste),
            b: taste,
            c: form.tastePreference.includes(taste) ? 1 : "",
            d: common_vendor.o(($event) => selectTaste(taste), taste)
          };
        })
      } : {}, {
        x: form.role === "BUYER"
      }, form.role === "BUYER" ? common_vendor.e({
        y: form.hometown,
        z: common_vendor.o(($event) => form.hometown = $event.detail.value),
        A: form.hometown && searchProvinces(form.hometown).length > 0 && !provinces.includes(form.hometown)
      }, form.hometown && searchProvinces(form.hometown).length > 0 && !provinces.includes(form.hometown) ? {
        B: common_vendor.f(searchProvinces(form.hometown), (province, k0, i0) => {
          return {
            a: common_vendor.t(province),
            b: province,
            c: common_vendor.o(($event) => selectProvince(province), province)
          };
        })
      } : {}) : {}, {
        C: form.avatar
      }, form.avatar ? {
        D: common_vendor.unref(utils_config.resolveAssetUrl)(form.avatar)
      } : {}, {
        E: common_vendor.o(chooseAvatar),
        F: loading.value,
        G: loading.value,
        H: common_vendor.o(handleRegister),
        I: common_vendor.o(handleLogin)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-4bb68961"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/auth/register.js.map
