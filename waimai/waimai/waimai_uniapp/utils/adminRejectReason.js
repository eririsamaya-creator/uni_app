/**
 * 管理员拒绝时填写原因（微信小程序基础库需支持 showModal editable）
 */
export function promptRejectReason() {
  return new Promise((resolve) => {
    uni.showModal({
      title: '未通过原因',
      editable: true,
      placeholderText: '请说明原因，将展示给商家',
      success: (res) => {
        if (!res.confirm) {
          resolve(null);
          return;
        }
        const t = (res.content != null ? String(res.content) : '').trim();
        resolve(t);
      },
      fail: () => resolve(null)
    });
  });
}
