/** 平台审核：0 审核中 · 2 未通过 · 1 已通过；未知/null 按审核中展示（与后端新建默认 0 一致） */
export function reviewStatusLabel(rs) {
  if (rs === 0) return '审核中';
  if (rs === 2) return '未通过';
  if (rs === 1) return '已通过';
  return '审核中';
}
