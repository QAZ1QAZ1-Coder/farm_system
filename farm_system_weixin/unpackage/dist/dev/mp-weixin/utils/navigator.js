"use strict";
const common_vendor = require("../common/vendor.js");
const MAX_URL_LENGTH = 500;
const parseUrl = (url) => {
  const questionIndex = url.indexOf("?");
  const path = questionIndex > -1 ? url.substring(0, questionIndex) : url;
  const queryString = questionIndex > -1 ? url.substring(questionIndex + 1) : "";
  const params = {};
  if (queryString) {
    queryString.split("&").forEach((pair) => {
      const equalIndex = pair.indexOf("=");
      if (equalIndex > -1) {
        const key = pair.substring(0, equalIndex);
        const value = pair.substring(equalIndex + 1);
        if (key) {
          params[decodeURIComponent(key)] = value ? decodeURIComponent(value) : "";
        }
      } else if (pair) {
        params[decodeURIComponent(pair)] = "";
      }
    });
  }
  return { path, params };
};
const buildUrl = (path, params) => {
  const query = Object.entries(params).filter(([k, v]) => v !== void 0 && v !== null).map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(v)}`).join("&");
  return query ? `${path}?${query}` : path;
};
const safeNavigateTo = (url, options = {}) => {
  if (!url) {
    common_vendor.index.__f__("error", "at utils/navigator.js:52", "导航失败: URL 为空");
    return false;
  }
  const fullUrl = url.startsWith("/") ? url : `/${url}`;
  if (fullUrl.length > MAX_URL_LENGTH) {
    common_vendor.index.__f__("warn", "at utils/navigator.js:59", "URL过长，使用替代方案:", fullUrl.length, "字符");
    try {
      const { path, params } = parseUrl(fullUrl);
      let goodsData = null;
      if (params.goods && typeof params.goods === "string") {
        try {
          const parsed = JSON.parse(decodeURIComponent(params.goods));
          if (Array.isArray(parsed)) {
            goodsData = parsed;
          } else {
            common_vendor.index.__f__("warn", "at utils/navigator.js:73", "goods数据不是数组格式:", parsed);
          }
          delete params.goods;
        } catch (e) {
          common_vendor.index.__f__("error", "at utils/navigator.js:77", "解析商品数据失败:", e);
        }
      }
      if (goodsData && goodsData.length > 0) {
        const firstGoods = goodsData[0];
        if (firstGoods && firstGoods.goodsId) {
          params.goodsId = firstGoods.goodsId;
          params.quantity = firstGoods.num || 1;
        }
      }
      const newUrl = buildUrl(path, params);
      common_vendor.index.__f__("log", "at utils/navigator.js:91", "使用简化URL:", newUrl);
      common_vendor.index.navigateTo({
        url: newUrl,
        ...options,
        fail: (err) => {
          common_vendor.index.__f__("error", "at utils/navigator.js:97", "导航失败:", err);
          if (options.fail)
            options.fail(err);
          if (err.errMsg && err.errMsg.includes("timeout")) {
            common_vendor.index.showToast({
              title: "页面跳转超时",
              icon: "none"
            });
          }
        }
      });
      return true;
    } catch (e) {
      common_vendor.index.__f__("error", "at utils/navigator.js:111", "处理长URL失败:", e);
      common_vendor.index.navigateTo({
        url: fullUrl,
        ...options,
        fail: (err) => {
          common_vendor.index.__f__("error", "at utils/navigator.js:117", "导航失败:", err);
          if (options.fail)
            options.fail(err);
          common_vendor.index.showToast({
            title: "页面跳转失败",
            icon: "none"
          });
        }
      });
      return false;
    }
  }
  common_vendor.index.navigateTo({
    url: fullUrl,
    ...options,
    fail: (err) => {
      common_vendor.index.__f__("error", "at utils/navigator.js:134", "导航失败:", err);
      if (options.fail)
        options.fail(err);
      if (err.errMsg && err.errMsg.includes("timeout")) {
        common_vendor.index.showToast({
          title: "页面跳转超时，请重试",
          icon: "none"
        });
      } else if (err.errMsg && err.errMsg.includes("fail page")) {
        common_vendor.index.showToast({
          title: "页面不存在",
          icon: "none"
        });
      }
    }
  });
  return true;
};
const safeRedirectTo = (url, options = {}) => {
  if (!url) {
    common_vendor.index.__f__("error", "at utils/navigator.js:156", "重定向失败: URL 为空");
    return false;
  }
  const fullUrl = url.startsWith("/") ? url : `/${url}`;
  common_vendor.index.redirectTo({
    url: fullUrl,
    ...options,
    fail: (err) => {
      common_vendor.index.__f__("error", "at utils/navigator.js:166", "重定向失败:", err);
      if (options.fail)
        options.fail(err);
    }
  });
  return true;
};
const safeSwitchTab = (url, options = {}) => {
  if (!url) {
    common_vendor.index.__f__("error", "at utils/navigator.js:176", "切换Tab失败: URL 为空");
    return false;
  }
  const fullUrl = url.startsWith("/") ? url : `/${url}`;
  common_vendor.index.switchTab({
    url: fullUrl,
    ...options,
    fail: (err) => {
      common_vendor.index.__f__("error", "at utils/navigator.js:186", "切换Tab失败:", err);
      if (options.fail)
        options.fail(err);
    }
  });
  return true;
};
const navigateBack = (delta = 1, options = {}) => {
  const pages = getCurrentPages();
  if (pages.length <= delta) {
    common_vendor.index.__f__("warn", "at utils/navigator.js:198", "页面栈不足，无法返回");
    common_vendor.index.switchTab({
      url: "/pages/index/index",
      ...options,
      fail: () => {
        if (options.fail)
          options.fail({ errMsg: "无法返回首页" });
      }
    });
    return false;
  }
  common_vendor.index.navigateBack({
    delta,
    ...options,
    fail: (err) => {
      common_vendor.index.__f__("error", "at utils/navigator.js:213", "返回失败:", err);
      if (options.fail)
        options.fail(err);
    }
  });
  return true;
};
const navigator = {
  install(app) {
    if (app.config && app.config.globalProperties) {
      app.config.globalProperties.$navigate = {
        to: safeNavigateTo,
        redirect: safeRedirectTo,
        switchTab: safeSwitchTab,
        back: navigateBack
      };
    } else if (app.prototype) {
      app.prototype.$navigate = {
        to: safeNavigateTo,
        redirect: safeRedirectTo,
        switchTab: safeSwitchTab,
        back: navigateBack
      };
    }
  },
  to: safeNavigateTo,
  redirect: safeRedirectTo,
  switchTab: safeSwitchTab,
  back: navigateBack
};
exports.navigator = navigator;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/navigator.js.map
