// 封装uni-app请求
import { getApiBaseUrl } from './config';

// 构建带参数的URL（数组参数重复 key，兼容 Spring @RequestParam List）
const buildUrl = (url, params) => {
  if (!params) return url;
  const parts = [];
  Object.keys(params).forEach((key) => {
    const val = params[key];
    if (val === undefined || val === null || val === '') return;
    if (Array.isArray(val)) {
      val.forEach((item) => {
        parts.push(`${encodeURIComponent(key)}=${encodeURIComponent(item)}`);
      });
    } else {
      parts.push(`${encodeURIComponent(key)}=${encodeURIComponent(val)}`);
    }
  });
  const queryString = parts.join('&');
  return queryString ? `${url}?${queryString}` : url;
};

export const request = (options) => {
  // 处理params参数，将其添加到URL中
  const url = buildUrl(options.url, options.params);
  const fullUrl = getApiBaseUrl() + url;
  
  return new Promise((resolve, reject) => {
    uni.request({
      url: fullUrl,
      method: options.method || 'GET',
      data: options.data || {},
      timeout: options.timeout || 10000,
      header: {
        'Content-Type': 'application/json',
        ...options.header
      },
      success: (res) => {
        if (res.statusCode === 200) {
          // 后端返回的成功响应格式是 {code: 200, message: "成功", data: ...}
          // 所以只需要检查code是否为200
          if (res.data.code === 200) {
            resolve(res.data);
          } else {
            uni.showToast({
              title: res.data.message || '请求失败',
              icon: 'none'
            });
            reject(res.data);
          }
        } else {
          uni.showToast({
            title: '网络错误',
            icon: 'none'
          });
          reject(res);
        }
      },
      fail: (err) => {
        const errMsg = (err && err.errMsg) || '';
        const isTimeout = errMsg.includes('TIMED_OUT');
        const readableMsg = isTimeout
          ? `连接超时，请检查服务是否可达：${getApiBaseUrl()}`
          : `请求失败，请检查网络或服务地址：${getApiBaseUrl()}`;
        console.error('request fail:', {
          url: fullUrl,
          method: options.method || 'GET',
          err
        });
        uni.showToast({
          title: readableMsg,
          icon: 'none'
        });
        reject(err);
      }
    });
  });
};

// 封装 GET 请求
export const get = (url, params, config) => {
  // 添加时间戳参数防止缓存
  const timestamp = new Date().getTime();
  const paramsWithTimestamp = params ? { ...params, _timestamp: timestamp } : { _timestamp: timestamp };
  
  return request({
    url,
    method: 'GET',
    params: paramsWithTimestamp,
    ...config
  });
};

// 封装 POST 请求
export const post = (url, data, config) => {
  // 如果第三个参数存在，将其作为查询参数处理
  if (config && typeof config === 'object' && !Array.isArray(config)) {
    const urlWithParams = buildUrl(url, config.params);
    // 解构出 params，避免重复添加到 URL
    const { params, ...restConfig } = config;
    return request({
      url: urlWithParams,
      method: 'POST',
      data: data || {},
      ...restConfig
    });
  }
  return request({
    url,
    method: 'POST',
    data,
    ...config
  });
};

// 封装 PUT 请求
export const put = (url, data, config) => {
  // 如果第三个参数存在，将其作为查询参数处理
  if (config && typeof config === 'object' && !Array.isArray(config)) {
    const urlWithParams = buildUrl(url, config.params);
    // 解构出 params，避免重复添加到 URL
    const { params, ...restConfig } = config;
    return request({
      url: urlWithParams,
      method: 'PUT',
      data: data || {},
      ...restConfig
    });
  }
  return request({
    url,
    method: 'PUT',
    data,
    ...config
  });
};

// 封装DELETE请求
export const del = (url, params, config) => {
  // 如果第三个参数存在，将其作为查询参数处理
  if (config && typeof config === 'object' && !Array.isArray(config)) {
    const urlWithParams = buildUrl(url, config.params);
    // 解构出 params，避免重复添加到 URL
    const { params: configParams, ...restConfig } = config;
    return request({
      url: urlWithParams,
      method: 'DELETE',
      data: params || {},
      ...restConfig
    });
  }
  return request({
    url,
    method: 'DELETE',
    data: params,
    ...config
  });
};

export default {
  request,
  get,
  post,
  put,
  delete: del
};