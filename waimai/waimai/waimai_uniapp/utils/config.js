const STORAGE_KEY = 'waimai_api_base_url';

const DEVTOOLS_API_BASE_URL = 'http://127.0.0.1:8080/api';

export const REAL_DEVICE_API_BASE_URL = 'http://10.199.200.100:8080/api';

export const DEFAULT_API_BASE_URL = DEVTOOLS_API_BASE_URL;

function readWeixinDevicePlatform() {
  if (typeof wx === 'undefined' || typeof wx.getDeviceInfo !== 'function') {
    return null;
  }
  try {
    const d = wx.getDeviceInfo();
    return d && d.platform != null ? String(d.platform) : null;
  } catch (e) {
    return null;
  }
}

function resolveRuntimeDefaultBaseUrl() {
  const wxPlatform = readWeixinDevicePlatform();
  if (wxPlatform != null) {
    if (wxPlatform === 'devtools') {
      return DEVTOOLS_API_BASE_URL;
    }
    if (
      typeof wx !== 'undefined' &&
      typeof wx.request === 'function' &&
      (wxPlatform === 'ios' || wxPlatform === 'android' || wxPlatform === 'ohos')
    ) {
      return REAL_DEVICE_API_BASE_URL.trim().replace(/\/+$/, '');
    }
    return DEVTOOLS_API_BASE_URL;
  }

  try {
    const info = uni.getSystemInfoSync();
    if (info.platform === 'devtools') {
      return DEVTOOLS_API_BASE_URL;
    }
    const isMpWx =
      info.uniPlatform === 'mp-weixin' ||
      (typeof wx !== 'undefined' &&
        typeof wx.request === 'function' &&
        (info.platform === 'ios' || info.platform === 'android'));
    if (isMpWx) {
      return REAL_DEVICE_API_BASE_URL.trim().replace(/\/+$/, '');
    }
  } catch (e) {
  }
  return DEVTOOLS_API_BASE_URL;
}

export function getApiBaseUrl() {
  try {
    const v = uni.getStorageSync(STORAGE_KEY);
    if (typeof v === 'string') {
      const s = v.trim().replace(/\/+$/, '');
      if (/^https?:\/\/.+/i.test(s)) return s;
    }
  } catch (e) {
  }
  return resolveRuntimeDefaultBaseUrl();
}

function rewriteLocalhostAssetUrl(absoluteUrl) {
  try {
    const u = new URL(absoluteUrl);
    if (u.hostname !== 'localhost' && u.hostname !== '127.0.0.1') {
      return absoluteUrl;
    }
    const api = new URL(getApiBaseUrl());
    return `${api.origin}${u.pathname}${u.search}${u.hash}`;
  } catch (e) {
    return absoluteUrl;
  }
}

export function resolveAssetUrl(path) {
  if (path == null || path === '') return '';
  const p = String(path).trim();
  if (/^https?:\/\/.+/i.test(p)) {
    return rewriteLocalhostAssetUrl(p);
  }
  const base = getApiBaseUrl();
  return base + (p.startsWith('/') ? p : '/' + p);
}
