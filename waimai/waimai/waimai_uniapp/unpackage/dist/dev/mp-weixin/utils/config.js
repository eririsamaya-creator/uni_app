"use strict";
const common_vendor = require("../common/vendor.js");
const STORAGE_KEY = "waimai_api_base_url";
const DEVTOOLS_API_BASE_URL = "http://127.0.0.1:8080/api";
const REAL_DEVICE_API_BASE_URL = "http://10.199.200.100:8080/api";
function readWeixinDevicePlatform() {
  if (typeof common_vendor.wx$1 === "undefined" || typeof common_vendor.wx$1.getDeviceInfo !== "function") {
    return null;
  }
  try {
    const d = common_vendor.wx$1.getDeviceInfo();
    return d && d.platform != null ? String(d.platform) : null;
  } catch (e) {
    return null;
  }
}
function resolveRuntimeDefaultBaseUrl() {
  const wxPlatform = readWeixinDevicePlatform();
  if (wxPlatform != null) {
    if (wxPlatform === "devtools") {
      return DEVTOOLS_API_BASE_URL;
    }
    if (typeof common_vendor.wx$1 !== "undefined" && typeof common_vendor.wx$1.request === "function" && (wxPlatform === "ios" || wxPlatform === "android" || wxPlatform === "ohos")) {
      return REAL_DEVICE_API_BASE_URL.trim().replace(/\/+$/, "");
    }
    return DEVTOOLS_API_BASE_URL;
  }
  try {
    const info = common_vendor.index.getSystemInfoSync();
    if (info.platform === "devtools") {
      return DEVTOOLS_API_BASE_URL;
    }
    const isMpWx = info.uniPlatform === "mp-weixin" || typeof common_vendor.wx$1 !== "undefined" && typeof common_vendor.wx$1.request === "function" && (info.platform === "ios" || info.platform === "android");
    if (isMpWx) {
      return REAL_DEVICE_API_BASE_URL.trim().replace(/\/+$/, "");
    }
  } catch (e) {
  }
  return DEVTOOLS_API_BASE_URL;
}
function getApiBaseUrl() {
  try {
    const v = common_vendor.index.getStorageSync(STORAGE_KEY);
    if (typeof v === "string") {
      const s = v.trim().replace(/\/+$/, "");
      if (/^https?:\/\/.+/i.test(s))
        return s;
    }
  } catch (e) {
  }
  return resolveRuntimeDefaultBaseUrl();
}
function rewriteLocalhostAssetUrl(absoluteUrl) {
  try {
    const u = new URL(absoluteUrl);
    if (u.hostname !== "localhost" && u.hostname !== "127.0.0.1") {
      return absoluteUrl;
    }
    const api = new URL(getApiBaseUrl());
    return `${api.origin}${u.pathname}${u.search}${u.hash}`;
  } catch (e) {
    return absoluteUrl;
  }
}
function resolveAssetUrl(path) {
  if (path == null || path === "")
    return "";
  const p = String(path).trim();
  if (/^https?:\/\/.+/i.test(p)) {
    return rewriteLocalhostAssetUrl(p);
  }
  const base = getApiBaseUrl();
  return base + (p.startsWith("/") ? p : "/" + p);
}
exports.getApiBaseUrl = getApiBaseUrl;
exports.resolveAssetUrl = resolveAssetUrl;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/config.js.map
