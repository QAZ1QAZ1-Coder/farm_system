"use strict";
const common_vendor = require("../common/vendor.js");
const utils_config = require("./config.js");
const baseURL = utils_config.BASE_URL + "/api";
let isRedirecting = false;
const buildQueryString = (params) => {
  if (!params)
    return "";
  const parts = [];
  for (const key in params) {
    if (params.hasOwnProperty(key) && params[key] !== void 0 && params[key] !== null) {
      parts.push(encodeURIComponent(key) + "=" + encodeURIComponent(params[key]));
    }
  }
  return parts.length > 0 ? "?" + parts.join("&") : "";
};
const handleUnauthorized = () => {
  if (isRedirecting)
    return;
  isRedirecting = true;
  common_vendor.index.removeStorageSync("user");
  common_vendor.index.removeStorageSync("token");
  common_vendor.index.showToast({
    title: "登录已过期，请重新登录",
    icon: "none",
    duration: 2e3
  });
  setTimeout(() => {
    isRedirecting = false;
    common_vendor.index.redirectTo({
      url: "/pages/login/login"
    });
  }, 1500);
};
const request = (options) => {
  return new Promise((resolve, reject) => {
    const token = common_vendor.index.getStorageSync("token");
    let url = baseURL + options.url;
    common_vendor.index.__f__("log", "at utils/request.js:45", "=== 发起请求 ===");
    common_vendor.index.__f__("log", "at utils/request.js:46", "请求URL:", url);
    common_vendor.index.__f__("log", "at utils/request.js:47", "请求方法:", options.method || "GET");
    common_vendor.index.__f__("log", "at utils/request.js:48", "请求数据:", options.data);
    if ((options.method === "GET" || !options.method) && options.data) {
      const queryString = buildQueryString(options.data);
      if (queryString) {
        url += queryString;
      }
    }
    if (options.params) {
      url += buildQueryString(options.params);
    }
    common_vendor.index.request({
      url,
      method: options.method || "GET",
      data: options.data,
      timeout: options.timeout || 15e3,
      header: {
        "Content-Type": "application/json",
        "Authorization": token ? `Bearer ${token}` : "",
        ...options.header
      },
      success: (res) => {
        common_vendor.index.__f__("log", "at utils/request.js:74", "=== 请求成功 ===");
        common_vendor.index.__f__("log", "at utils/request.js:75", "状态码:", res.statusCode);
        common_vendor.index.__f__("log", "at utils/request.js:76", "响应数据:", res.data);
        if (res.statusCode === 200) {
          if (res.data && res.data.code === "401") {
            handleUnauthorized();
            reject(res);
            return;
          }
          resolve(res.data);
        } else if (res.statusCode === 401) {
          handleUnauthorized();
          reject(res);
        } else if (res.statusCode >= 500) {
          common_vendor.index.__f__("error", "at utils/request.js:89", "服务器错误:", res.statusCode, res.data);
          let errorMsg = "服务器繁忙，请稍后重试";
          if (res.data && res.data.msg) {
            errorMsg = `服务器错误: ${res.data.msg}`;
          }
          common_vendor.index.showToast({
            title: errorMsg,
            icon: "none",
            duration: 3e3
          });
          reject(res);
        } else {
          common_vendor.index.__f__("warn", "at utils/request.js:101", "请求异常:", res.statusCode, res.data);
          let errorMsg = `请求异常 (${res.statusCode})`;
          if (res.data && res.data.msg) {
            errorMsg = res.data.msg;
          }
          common_vendor.index.showToast({
            title: errorMsg,
            icon: "none",
            duration: 3e3
          });
          reject(res);
        }
      },
      fail: (err) => {
        common_vendor.index.__f__("error", "at utils/request.js:115", "=== 请求失败 ===");
        common_vendor.index.__f__("error", "at utils/request.js:116", "错误对象:", err);
        common_vendor.index.__f__("error", "at utils/request.js:117", "错误信息:", err.errMsg);
        let errorMsg = "网络错误，请检查网络连接";
        let errorDetail = "";
        if (err.errMsg) {
          errorDetail = err.errMsg;
          if (err.errMsg.includes("timeout")) {
            errorMsg = "请求超时，请检查网络后重试";
          } else if (err.errMsg.includes("fail")) {
            errorMsg = "网络连接失败，请检查网络设置";
            if (err.errMsg.includes("request:fail")) {
              if (!url.includes("localhost") && !url.includes("127.0.0.1")) {
                errorMsg += "（可能是域名无法访问）";
              } else {
                errorMsg += "（后端服务可能未启动）";
              }
            } else if (err.errMsg.includes("net::ERR_CONNECTION_REFUSED")) {
              errorMsg = "无法连接到服务器，请确认后端已启动";
            } else if (err.errMsg.includes("net::ERR_INTERNET_DISCONNECTED")) {
              errorMsg = "网络未连接，请检查网络设置";
            } else if (err.errMsg.includes("net::ERR_NETWORK_CHANGED")) {
              errorMsg = "网络发生变化，请重试";
            } else if (err.errMsg.includes("SSL")) {
              errorMsg = "安全证书验证失败";
            }
          } else if (err.errMsg.includes("abort")) {
            errorMsg = "请求被取消";
          }
        }
        common_vendor.index.__f__("error", "at utils/request.js:151", "显示错误提示:", errorMsg);
        common_vendor.index.__f__("error", "at utils/request.js:152", "错误详情:", errorDetail);
        common_vendor.index.showToast({
          title: errorMsg,
          icon: "none",
          duration: 3e3
        });
        reject(err);
      },
      complete: () => {
        common_vendor.index.__f__("log", "at utils/request.js:163", "=== 请求完成 ===");
      }
    });
  });
};
const requestWithRetry = async (options, retryCount = 0) => {
  const maxRetry = options.maxRetry !== void 0 ? options.maxRetry : 2;
  const retryDelay = options.retryDelay || 1e3;
  try {
    return await request(options);
  } catch (err) {
    if (retryCount < maxRetry && err.statusCode >= 500) {
      common_vendor.index.__f__("log", "at utils/request.js:177", `请求失败，第${retryCount + 1}次重试...`);
      await new Promise((resolve) => setTimeout(resolve, retryDelay));
      return requestWithRetry(options, retryCount + 1);
    }
    throw err;
  }
};
const requestMethods = {
  get: (url, data, options) => request({ url, method: "GET", data, ...options }),
  post: (url, data, options) => request({ url, method: "POST", data, ...options }),
  put: (url, data, options) => request({ url, method: "PUT", data, ...options }),
  delete: (url, data, options) => request({ url, method: "DELETE", data, ...options }),
  retry: (url, options) => requestWithRetry({ url, ...options })
};
if (typeof common_vendor.index !== "undefined") {
  common_vendor.index.$request = requestMethods;
}
const request$1 = {
  install(app) {
    if (app.config && app.config.globalProperties) {
      app.config.globalProperties.$request = requestMethods;
    } else if (app.prototype) {
      app.prototype.$request = requestMethods;
    }
  },
  // 直接导出方法，供非组件代码使用
  get: requestMethods.get,
  post: requestMethods.post,
  put: requestMethods.put,
  delete: requestMethods.delete,
  retry: requestMethods.retry
};
exports.request = request$1;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/request.js.map
