"use strict";
const common_vendor = require("../common/vendor.js");
function promptRejectReason() {
  return new Promise((resolve) => {
    common_vendor.index.showModal({
      title: "未通过原因",
      editable: true,
      placeholderText: "请说明原因，将展示给商家",
      success: (res) => {
        if (!res.confirm) {
          resolve(null);
          return;
        }
        const t = (res.content != null ? String(res.content) : "").trim();
        resolve(t);
      },
      fail: () => resolve(null)
    });
  });
}
exports.promptRejectReason = promptRejectReason;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/adminRejectReason.js.map
