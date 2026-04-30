"use strict";
function reviewStatusLabel(rs) {
  if (rs === 0)
    return "审核中";
  if (rs === 2)
    return "未通过";
  if (rs === 1)
    return "已通过";
  return "审核中";
}
exports.reviewStatusLabel = reviewStatusLabel;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/reviewStatus.js.map
