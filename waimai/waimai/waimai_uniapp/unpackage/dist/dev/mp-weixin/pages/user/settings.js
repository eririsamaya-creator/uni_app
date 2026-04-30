"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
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
  __name: "settings",
  setup(__props) {
    var _a, _b, _c, _d, _e, _f, _g, _h, _i, _j, _k, _l, _m, _n, _o;
    const store = store_index.useStore();
    const saving = common_vendor.ref(false);
    const form = common_vendor.reactive({
      id: ((_a = store.user) == null ? void 0 : _a.id) || null,
      username: ((_b = store.user) == null ? void 0 : _b.username) || "",
      nickname: ((_c = store.user) == null ? void 0 : _c.nickname) || "",
      avatar: ((_d = store.user) == null ? void 0 : _d.avatar) || "",
      tastePreference: ((_e = store.user) == null ? void 0 : _e.tastePreference) || "",
      hometown: ((_f = store.user) == null ? void 0 : _f.hometown) || "",
      phone: ((_g = store.user) == null ? void 0 : _g.phone) || "",
      address: ((_h = store.user) == null ? void 0 : _h.address) || ""
    });
    const original = common_vendor.reactive({
      username: ((_i = store.user) == null ? void 0 : _i.username) || "",
      nickname: ((_j = store.user) == null ? void 0 : _j.nickname) || "",
      avatar: ((_k = store.user) == null ? void 0 : _k.avatar) || "",
      tastePreference: ((_l = store.user) == null ? void 0 : _l.tastePreference) || "",
      hometown: ((_m = store.user) == null ? void 0 : _m.hometown) || "",
      phone: ((_n = store.user) == null ? void 0 : _n.phone) || "",
      address: ((_o = store.user) == null ? void 0 : _o.address) || ""
    });
    const showUsernameModalFlag = common_vendor.ref(false);
    const showTasteModal = common_vendor.ref(false);
    const showProvinceModal = common_vendor.ref(false);
    const showPasswordSection = common_vendor.ref(false);
    const showVerifyModal = common_vendor.ref(false);
    const usernameForm = common_vendor.reactive({ newUsername: "" });
    const verifyForm = common_vendor.reactive({ password: "" });
    const pwdForm = common_vendor.reactive({ oldPassword: "", newPassword: "", confirmPassword: "" });
    const passwordConfirmed = common_vendor.ref(false);
    const passwordToUpdate = common_vendor.reactive({ oldPassword: "", newPassword: "" });
    const passwordFieldsFilled = common_vendor.computed(() => {
      return !!(pwdForm.oldPassword || pwdForm.newPassword || pwdForm.confirmPassword);
    });
    const tasteOptions = ["不辣", "微辣", "中辣", "重辣", "清淡", "甜", "酸", "苦", "麻", "原味"];
    const tasteSelected = common_vendor.ref([]);
    const provinceOptions = [
      "北京市",
      "天津市",
      "上海市",
      "重庆市",
      "河北省",
      "山西省",
      "辽宁省",
      "吉林省",
      "黑龙江省",
      "江苏省",
      "浙江省",
      "安徽省",
      "福建省",
      "江西省",
      "山东省",
      "河南省",
      "湖北省",
      "湖南省",
      "广东省",
      "海南省",
      "四川省",
      "贵州省",
      "云南省",
      "陕西省",
      "甘肃省",
      "青海省",
      "台湾省",
      "内蒙古自治区",
      "广西壮族自治区",
      "西藏自治区",
      "宁夏回族自治区",
      "新疆维吾尔自治区",
      "香港特别行政区",
      "澳门特别行政区"
    ];
    const provinceIndex = common_vendor.ref(0);
    const avatarFullUrl = common_vendor.computed(() => {
      const a = String(form.avatar || "");
      if (!a)
        return "";
      return utils_config.resolveAssetUrl(a);
    });
    const tasteDisplayText = common_vendor.computed(() => {
      if (!form.tastePreference)
        return "";
      const arr = String(form.tastePreference).split(",").map((s) => s.trim()).filter((s) => s);
      return arr.length ? arr.join("、") : "";
    });
    const hasProfileChanges = common_vendor.computed(() => {
      return form.username !== original.username || form.avatar !== original.avatar || form.tastePreference !== original.tastePreference || form.hometown !== original.hometown;
    });
    const isUsernameChanged = common_vendor.computed(() => form.username !== original.username);
    const hasPendingChanges = common_vendor.computed(() => {
      return hasProfileChanges.value || passwordFieldsFilled.value || passwordConfirmed.value;
    });
    const syncFromServer = async () => {
      var _a2;
      if (!((_a2 = store.user) == null ? void 0 : _a2.id))
        return;
      if (hasPendingChanges.value)
        return;
      try {
        const res = await api_index.getUserInfo(store.user.id);
        if (res.code !== 200 || !res.data)
          return;
        const u = res.data;
        form.id = u.id ?? form.id;
        form.username = u.username ?? "";
        form.nickname = u.nickname ?? "";
        form.avatar = u.avatar ?? "";
        form.tastePreference = u.tastePreference ?? "";
        form.hometown = u.hometown ?? "";
        form.phone = u.phone ?? "";
        form.address = u.address ?? "";
        original.username = form.username;
        original.nickname = form.nickname;
        original.avatar = form.avatar;
        original.tastePreference = form.tastePreference;
        original.hometown = form.hometown;
        original.phone = form.phone;
        original.address = form.address;
      } catch (e) {
      }
    };
    common_vendor.onShow(() => {
      syncFromServer();
    });
    const notifyNeedSave = (content) => {
      common_vendor.index.showModal({
        title: "提示",
        content: content || "修改已暂存，点击底部“保存修改”后才会真正更新。",
        showCancel: false
      });
    };
    const openUsernameModal = () => {
      usernameForm.newUsername = form.username || "";
      showUsernameModalFlag.value = true;
    };
    const closeUsernameModal = () => {
      showUsernameModalFlag.value = false;
    };
    const confirmUsernameEdit = () => {
      const v = String(usernameForm.newUsername || "").trim();
      if (!v) {
        common_vendor.index.showToast({ title: "请输入用户名", icon: "none" });
        return;
      }
      form.username = v;
      showUsernameModalFlag.value = false;
      notifyNeedSave("用户名已修改，点击底部“保存修改”后才会生效。");
    };
    const openTasteModal = () => {
      tasteSelected.value = form.tastePreference ? String(form.tastePreference).split(",").map((s) => s.trim()).filter((s) => s) : [];
      showTasteModal.value = true;
    };
    const toggleTaste = (t) => {
      const idx = tasteSelected.value.indexOf(t);
      if (idx >= 0) {
        tasteSelected.value.splice(idx, 1);
      } else {
        tasteSelected.value.push(t);
      }
    };
    const confirmTaste = () => {
      form.tastePreference = tasteSelected.value.join(",");
      showTasteModal.value = false;
      notifyNeedSave("口味偏好已选择，点击底部“保存修改”后才会生效。");
    };
    const openProvinceModal = () => {
      const idx = provinceOptions.indexOf(form.hometown);
      provinceIndex.value = idx >= 0 ? idx : 0;
      showProvinceModal.value = true;
    };
    const onProvinceChange = (e) => {
      provinceIndex.value = e.detail.value[0];
    };
    const confirmProvince = () => {
      form.hometown = provinceOptions[provinceIndex.value];
      showProvinceModal.value = false;
      notifyNeedSave("省份已选择，点击底部“保存修改”后才会生效。");
    };
    const changeAvatar = () => {
      common_vendor.index.chooseImage({
        count: 1,
        sizeType: ["compressed"],
        sourceType: ["album", "camera"],
        success: (res) => {
          const tempFilePath = res.tempFilePaths[0];
          common_vendor.index.showLoading({ title: "上传中…" });
          common_vendor.index.uploadFile({
            url: `${utils_config.getApiBaseUrl()}/upload/avatar`,
            filePath: tempFilePath,
            name: "file",
            success: (uploadRes) => {
              common_vendor.index.hideLoading();
              try {
                const data = JSON.parse(uploadRes.data);
                if (data.code === 200) {
                  form.avatar = data.data;
                  notifyNeedSave("头像已选择并上传，点击底部“保存修改”后才会更新到个人资料。");
                } else {
                  common_vendor.index.showToast({ title: data.message || "上传失败", icon: "none" });
                }
              } catch (e) {
                common_vendor.index.showToast({ title: "上传失败", icon: "none" });
              }
            },
            fail: () => {
              common_vendor.index.hideLoading();
              common_vendor.index.showToast({ title: "上传失败", icon: "none" });
            }
          });
        }
      });
    };
    const confirmPasswordChange = () => {
      if (!pwdForm.oldPassword) {
        common_vendor.index.showToast({ title: "请输入当前密码", icon: "none" });
        return;
      }
      if (!pwdForm.newPassword || String(pwdForm.newPassword).length < 6) {
        common_vendor.index.showToast({ title: "新密码至少 6 位", icon: "none" });
        return;
      }
      if (pwdForm.newPassword !== pwdForm.confirmPassword) {
        common_vendor.index.showToast({ title: "两次密码不一致", icon: "none" });
        return;
      }
      passwordConfirmed.value = true;
      passwordToUpdate.oldPassword = String(pwdForm.oldPassword || "");
      passwordToUpdate.newPassword = String(pwdForm.newPassword || "");
      notifyNeedSave("密码修改已确认，点击底部“保存修改”后才会生效。");
    };
    const onPasswordInput = () => {
      if (!passwordConfirmed.value)
        return;
      passwordConfirmed.value = false;
      passwordToUpdate.oldPassword = "";
      passwordToUpdate.newPassword = "";
    };
    const closeVerifyModal = () => {
      showVerifyModal.value = false;
    };
    const confirmVerifyPassword = () => {
      if (!verifyForm.password) {
        common_vendor.index.showToast({ title: "请输入当前密码", icon: "none" });
        return;
      }
      showVerifyModal.value = false;
      common_vendor.index.showToast({ title: "请点击“保存修改”完成验证", icon: "none" });
    };
    const verifyCurrentPassword = async () => {
      const loginName = original.username || form.username;
      const pwd = passwordConfirmed.value ? passwordToUpdate.oldPassword : verifyForm.password || pwdForm.oldPassword;
      if (!loginName) {
        common_vendor.index.showToast({ title: "缺少登录账号", icon: "none" });
        return false;
      }
      if (!pwd) {
        showVerifyModal.value = true;
        return false;
      }
      try {
        const res = await api_index.login(loginName, pwd);
        if (res.code !== 200) {
          common_vendor.index.showToast({ title: res.message || "密码错误，请重新验证", icon: "none" });
          verifyForm.password = "";
          showVerifyModal.value = true;
          if (passwordConfirmed.value) {
            passwordConfirmed.value = false;
            passwordToUpdate.oldPassword = "";
            passwordToUpdate.newPassword = "";
          }
          return false;
        }
        return true;
      } catch (e) {
        common_vendor.index.showToast({ title: "验证失败", icon: "none" });
        verifyForm.password = "";
        showVerifyModal.value = true;
        return false;
      }
    };
    const handleSave = async () => {
      if (!form.id) {
        common_vendor.index.showToast({ title: "用户未登录", icon: "none" });
        return;
      }
      if (!passwordConfirmed.value && passwordFieldsFilled.value) {
        notifyNeedSave("你已填写密码修改内容，请先点击“确认”，再点击底部“保存修改”才会更新。");
        return;
      }
      if (!hasProfileChanges.value && !passwordConfirmed.value) {
        common_vendor.index.showToast({ title: "暂无需要保存的修改", icon: "none" });
        return;
      }
      const ok = await verifyCurrentPassword();
      if (!ok)
        return;
      saving.value = true;
      try {
        if (isUsernameChanged.value) {
          const res2 = await api_index.updateUsername(form.id, form.username);
          if (res2.code !== 200) {
            common_vendor.index.showToast({ title: res2.message || "用户名保存失败", icon: "none" });
            saving.value = false;
            return;
          }
        }
        if (passwordConfirmed.value) {
          const pwdRes = await api_index.changePassword(form.id, passwordToUpdate.oldPassword || verifyForm.password, passwordToUpdate.newPassword);
          if (pwdRes.code !== 200) {
            common_vendor.index.showToast({ title: pwdRes.message || "密码修改失败", icon: "none" });
            saving.value = false;
            return;
          }
        }
        const updateData = {
          id: form.id,
          nickname: original.nickname,
          avatar: form.avatar,
          tastePreference: form.tastePreference,
          hometown: form.hometown,
          phone: original.phone,
          address: original.address
        };
        const res = await api_index.updateUserProfile(updateData);
        if (res.code === 200) {
          store.setUser({
            ...store.user,
            username: form.username,
            nickname: updateData.nickname,
            avatar: form.avatar,
            tastePreference: form.tastePreference,
            hometown: form.hometown,
            phone: updateData.phone,
            address: updateData.address
          });
          common_vendor.index.showModal({
            title: "保存成功",
            content: "资料已更新。为保证安全，需要重新登录后生效。",
            showCancel: false,
            success: () => {
              store.logout();
              common_vendor.index.reLaunch({ url: "/pages/auth/login" });
            }
          });
        } else {
          common_vendor.index.showToast({ title: res.message || "保存失败", icon: "none" });
        }
      } catch (e) {
        common_vendor.index.showToast({ title: "网络错误", icon: "none" });
      } finally {
        saving.value = false;
      }
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: form.avatar
      }, form.avatar ? {
        b: avatarFullUrl.value
      } : {
        c: common_vendor.p({
          type: "camera-filled",
          size: "32",
          color: "#999"
        })
      }, {
        d: common_vendor.p({
          type: "plus",
          size: "12",
          color: "#fff"
        }),
        e: common_vendor.o(changeAvatar),
        f: common_vendor.t(form.username || "未设置"),
        g: common_vendor.p({
          type: "right",
          size: "14",
          color: "#ccc"
        }),
        h: common_vendor.o(openUsernameModal),
        i: common_vendor.t(form.hometown || "未设置"),
        j: common_vendor.p({
          type: "right",
          size: "14",
          color: "#ccc"
        }),
        k: common_vendor.o(openProvinceModal),
        l: common_vendor.t(tasteDisplayText.value || "未设置"),
        m: common_vendor.p({
          type: "right",
          size: "14",
          color: "#ccc"
        }),
        n: common_vendor.o(openTasteModal),
        o: common_vendor.t(passwordConfirmed.value ? "已确认" : "未确认"),
        p: common_vendor.p({
          type: showPasswordSection.value ? "up" : "right",
          size: "14",
          color: "#ccc"
        }),
        q: common_vendor.o(($event) => showPasswordSection.value = !showPasswordSection.value),
        r: showPasswordSection.value
      }, showPasswordSection.value ? {
        s: common_vendor.o([($event) => pwdForm.oldPassword = $event.detail.value, onPasswordInput]),
        t: pwdForm.oldPassword,
        v: common_vendor.o([($event) => pwdForm.newPassword = $event.detail.value, onPasswordInput]),
        w: pwdForm.newPassword,
        x: common_vendor.o([($event) => pwdForm.confirmPassword = $event.detail.value, onPasswordInput]),
        y: pwdForm.confirmPassword,
        z: common_vendor.o(confirmPasswordChange)
      } : {}, {
        A: common_vendor.t(saving.value ? "保存中…" : "保存修改"),
        B: saving.value,
        C: common_vendor.o(handleSave),
        D: showUsernameModalFlag.value
      }, showUsernameModalFlag.value ? {
        E: usernameForm.newUsername,
        F: common_vendor.o(($event) => usernameForm.newUsername = $event.detail.value),
        G: common_vendor.o(closeUsernameModal),
        H: common_vendor.o(confirmUsernameEdit),
        I: common_vendor.o(() => {
        }),
        J: common_vendor.o(closeUsernameModal)
      } : {}, {
        K: showTasteModal.value
      }, showTasteModal.value ? {
        L: common_vendor.f(tasteOptions, (t, k0, i0) => {
          return {
            a: common_vendor.t(t),
            b: t,
            c: common_vendor.n(tasteSelected.value.includes(t) ? "taste-tag taste-tag--active" : "taste-tag"),
            d: common_vendor.o(($event) => toggleTaste(t), t)
          };
        }),
        M: common_vendor.o(($event) => showTasteModal.value = false),
        N: common_vendor.o(confirmTaste),
        O: common_vendor.o(() => {
        }),
        P: common_vendor.o(($event) => showTasteModal.value = false)
      } : {}, {
        Q: showProvinceModal.value
      }, showProvinceModal.value ? {
        R: common_vendor.o(($event) => showProvinceModal.value = false),
        S: common_vendor.o(confirmProvince),
        T: common_vendor.f(provinceOptions, (h, i, i0) => {
          return {
            a: common_vendor.t(h),
            b: i
          };
        }),
        U: [provinceIndex.value],
        V: common_vendor.o(onProvinceChange),
        W: common_vendor.o(() => {
        }),
        X: common_vendor.o(($event) => showProvinceModal.value = false)
      } : {}, {
        Y: showVerifyModal.value
      }, showVerifyModal.value ? {
        Z: verifyForm.password,
        aa: common_vendor.o(($event) => verifyForm.password = $event.detail.value),
        ab: common_vendor.o(closeVerifyModal),
        ac: common_vendor.o(confirmVerifyPassword),
        ad: common_vendor.o(() => {
        }),
        ae: common_vendor.o(closeVerifyModal)
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-ce914230"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/user/settings.js.map
