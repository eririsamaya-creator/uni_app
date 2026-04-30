"use strict";
const common_vendor = require("../../common/vendor.js");
const api_index = require("../../api/index.js");
const store_index = require("../../store/index.js");
const _sfc_main = {
  __name: "users",
  setup(__props) {
    const store = store_index.useStore();
    const loading = common_vendor.ref(false);
    const saving = common_vendor.ref(false);
    const users = common_vendor.ref([]);
    const keyword = common_vendor.ref("");
    const editing = common_vendor.ref(null);
    const form = common_vendor.ref({
      username: "",
      phone: "",
      status: 1,
      riderAuditStatus: null,
      address: "",
      hometown: "",
      tastePreference: ""
    });
    const riderAuditOptions = [
      { value: 0, label: "待审" },
      { value: 1, label: "通过" },
      { value: 2, label: "拒绝" }
    ];
    const riderAuditText = (st) => {
      if (st === 0)
        return "待审";
      if (st === 1)
        return "通过";
      if (st === 2)
        return "拒绝";
      return "—";
    };
    const filtered = common_vendor.computed(() => {
      const k = keyword.value.trim().toLowerCase();
      if (!k)
        return users.value;
      return users.value.filter(
        (u) => [u.username, u.phone].some((x) => String(x || "").toLowerCase().includes(k))
      );
    });
    const isEditingRider = common_vendor.computed(() => {
      var _a;
      return (((_a = editing.value) == null ? void 0 : _a.roles) || []).includes("RIDER");
    });
    const riderAuditIndex = common_vendor.computed(() => {
      const idx = riderAuditOptions.findIndex((x) => x.value === form.value.riderAuditStatus);
      return idx >= 0 ? idx : 0;
    });
    const load = async () => {
      var _a;
      const adminId = (_a = store.user) == null ? void 0 : _a.id;
      if (!adminId)
        return;
      loading.value = true;
      try {
        const res = await api_index.sysadminManageUsers(adminId);
        users.value = res.code === 200 ? res.data || [] : [];
      } catch {
        users.value = [];
      } finally {
        loading.value = false;
      }
    };
    const openEdit = (u) => {
      const isRider = (u.roles || []).includes("RIDER");
      editing.value = u;
      form.value = {
        username: u.username || "",
        phone: u.phone || "",
        status: u.status == null ? 1 : u.status,
        riderAuditStatus: isRider ? u.riderAuditStatus == null ? 1 : u.riderAuditStatus : null,
        address: u.address || "",
        hometown: u.hometown || "",
        tastePreference: u.tastePreference || ""
      };
    };
    const closeEdit = () => {
      editing.value = null;
    };
    const onStatusChange = (e) => {
      form.value.status = e.detail.value ? 1 : 0;
    };
    const onRiderAuditChange = (e) => {
      const idx = Number(e.detail.value || 0);
      form.value.riderAuditStatus = riderAuditOptions[idx].value;
    };
    const submitEdit = async () => {
      if (!editing.value)
        return;
      if (!form.value.username.trim()) {
        common_vendor.index.showToast({ title: "用户名不能为空", icon: "none" });
        return;
      }
      saving.value = true;
      try {
        const payload = {
          username: form.value.username.trim(),
          phone: form.value.phone.trim(),
          status: form.value.status,
          address: form.value.address.trim(),
          hometown: form.value.hometown.trim(),
          tastePreference: form.value.tastePreference.trim()
        };
        if (isEditingRider.value) {
          payload.riderAuditStatus = form.value.riderAuditStatus;
        }
        const res = await api_index.sysadminUpdateUser(editing.value.id, store.user.id, payload);
        if (res.code === 200) {
          common_vendor.index.showToast({ title: "保存成功", icon: "success" });
          closeEdit();
          await load();
        } else {
          common_vendor.index.showToast({ title: res.message || "保存失败", icon: "none" });
        }
      } catch (e) {
        common_vendor.index.showToast({ title: (e == null ? void 0 : e.message) || "保存失败", icon: "none" });
      } finally {
        saving.value = false;
      }
    };
    common_vendor.onShow(() => load());
    return (_ctx, _cache) => {
      var _a;
      return common_vendor.e({
        a: keyword.value,
        b: common_vendor.o(($event) => keyword.value = $event.detail.value),
        c: common_vendor.t(filtered.value.length),
        d: common_vendor.f(filtered.value, (u, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(u.username),
            b: common_vendor.t(u.phone || "—"),
            c: common_vendor.t((u.roles || []).join(", ") || "—"),
            d: common_vendor.t(u.status === 1 ? "启用" : "禁用"),
            e: (u.roles || []).includes("RIDER")
          }, (u.roles || []).includes("RIDER") ? {
            f: common_vendor.t(riderAuditText(u.riderAuditStatus))
          } : {}, {
            g: common_vendor.o(($event) => openEdit(u), u.id),
            h: u.id
          });
        }),
        e: !filtered.value.length && !loading.value
      }, !filtered.value.length && !loading.value ? {} : {}, {
        f: editing.value
      }, editing.value ? common_vendor.e({
        g: form.value.username,
        h: common_vendor.o(($event) => form.value.username = $event.detail.value),
        i: form.value.phone,
        j: common_vendor.o(($event) => form.value.phone = $event.detail.value),
        k: form.value.address,
        l: common_vendor.o(($event) => form.value.address = $event.detail.value),
        m: form.value.hometown,
        n: common_vendor.o(($event) => form.value.hometown = $event.detail.value),
        o: form.value.tastePreference,
        p: common_vendor.o(($event) => form.value.tastePreference = $event.detail.value),
        q: form.value.status === 1,
        r: common_vendor.o(onStatusChange),
        s: isEditingRider.value
      }, isEditingRider.value ? {
        t: common_vendor.t((_a = riderAuditOptions[riderAuditIndex.value]) == null ? void 0 : _a.label),
        v: riderAuditOptions,
        w: riderAuditIndex.value,
        x: common_vendor.o(onRiderAuditChange)
      } : {}, {
        y: common_vendor.o(closeEdit),
        z: saving.value,
        A: common_vendor.o(submitEdit),
        B: common_vendor.o(() => {
        }),
        C: common_vendor.o(closeEdit)
      }) : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-9a188bbb"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/sysadmin/users.js.map
