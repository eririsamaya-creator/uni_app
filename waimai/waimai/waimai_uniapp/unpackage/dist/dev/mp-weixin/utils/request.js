"use strict";
const common_vendor = require("../common/vendor.js");
const utils_config = require("./config.js");
const buildUrl = (url, params) => {
  if (!params)
    return url;
  const parts = [];
  Object.keys(params).forEach((key) => {
    const val = params[key];
    if (val === void 0 || val === null || val === "")
      return;
    if (Array.isArray(val)) {
      val.forEach((item) => {
        parts.push(`${encodeURIComponent(key)}=${encodeURIComponent(item)}`);
      });
    } else {
      parts.push(`${encodeURIComponent(key)}=${encodeURIComponent(val)}`);
    }
  });
  const queryString = parts.join("&");
  return queryString ? `${url}?${queryString}` : url;
};
const request = (options) => {
  const url = buildUrl(options.url, options.params);
  const fullUrl = utils_config.getApiBaseUrl() + url;
  return new Promise((resolve, reject) => {
    common_vendor.index.request({
      url: fullUrl,
      method: options.method || "GET",
      data: options.data || {},
      timeout: options.timeout || 1e4,
      header: {
        "Content-Type": "application/json",
        ...options.header
      },
      success: (res) => {
        if (res.statusCode === 200) {
          if (res.data.code === 200) {
            resolve(res.data);
          } else {
            common_vendor.index.showToast({
              title: res.data.message || "请求失败",
              icon: "none"
            });
            reject(res.data);
          }
        } else {
          common_vendor.index.showToast({
            title: "网络错误",
            icon: "none"
          });
          reject(res);
        }
      },
      fail: (err) => {
        const errMsg = err && err.errMsg || "";
        const isTimeout = errMsg.includes("TIMED_OUT");
        const readableMsg = isTimeout ? `连接超时，请检查服务是否可达：${utils_config.getApiBaseUrl()}` : `请求失败，请检查网络或服务地址：${utils_config.getApiBaseUrl()}`;
        common_vendor.index.__f__("error", "at utils/request.js:65", "request fail:", {
          url: fullUrl,
          method: options.method || "GET",
          err
        });
        common_vendor.index.showToast({
          title: readableMsg,
          icon: "none"
        });
        reject(err);
      }
    });
  });
};
const get = (url, params, config) => {
  const timestamp = (/* @__PURE__ */ new Date()).getTime();
  const paramsWithTimestamp = params ? { ...params, _timestamp: timestamp } : { _timestamp: timestamp };
  return request({
    url,
    method: "GET",
    params: paramsWithTimestamp,
    ...config
  });
};
const post = (url, data, config) => {
  if (config && typeof config === "object" && !Array.isArray(config)) {
    const urlWithParams = buildUrl(url, config.params);
    const { params, ...restConfig } = config;
    return request({
      url: urlWithParams,
      method: "POST",
      data: data || {},
      ...restConfig
    });
  }
  return request({
    url,
    method: "POST",
    data,
    ...config
  });
};
const put = (url, data, config) => {
  if (config && typeof config === "object" && !Array.isArray(config)) {
    const urlWithParams = buildUrl(url, config.params);
    const { params, ...restConfig } = config;
    return request({
      url: urlWithParams,
      method: "PUT",
      data: data || {},
      ...restConfig
    });
  }
  return request({
    url,
    method: "PUT",
    data,
    ...config
  });
};
const del = (url, params, config) => {
  if (config && typeof config === "object" && !Array.isArray(config)) {
    const urlWithParams = buildUrl(url, config.params);
    const { params: configParams, ...restConfig } = config;
    return request({
      url: urlWithParams,
      method: "DELETE",
      data: params || {},
      ...restConfig
    });
  }
  return request({
    url,
    method: "DELETE",
    data: params,
    ...config
  });
};
exports.del = del;
exports.get = get;
exports.post = post;
exports.put = put;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/request.js.map
