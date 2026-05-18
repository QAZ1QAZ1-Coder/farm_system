"use strict";
Object.defineProperty(exports, Symbol.toStringTag, { value: "Module" });
const common_vendor = require("./common/vendor.js");
const utils_location = require("./utils/location.js");
const utils_request = require("./utils/request.js");
const utils_navigator = require("./utils/navigator.js");
const utils_config = require("./utils/config.js");
if (!Math) {
  "./pages/index/index.js";
  "./pages/login/login.js";
  "./pages/register/register.js";
  "./pages/goods/list.js";
  "./pages/merchant/store.js";
  "./pages/order/order.js";
  "./pages/my/my.js";
  "./pages/product/detail.js";
  "./pages/address/address.js";
  "./pages/my/mydetail.js";
  "./pages/order/detail.js";
  "./pages/cart/cart.js";
  "./pages/settle/settle.js";
  "./pages/user/favorites.js";
  "./pages/user/comment-center.js";
  "./pages/user/security.js";
  "./pages/user/followed-shops.js";
  "./pages/about/about.js";
  "./pages/comment/publish.js";
  "./pages/comment/list.js";
  "./pages/comment/append.js";
  "./pages/bankcard/bind.js";
  "./pages/webview/webview.js";
  "./pages/message/index.js";
  "./pages/message/detail.js";
  "./pages/order/refund-detail.js";
  "./pages/pay/success.js";
  "./pages/product/product.js";
}
const TAB_BAR_PAGES = [
  "pages/index/index",
  "pages/message/index",
  "pages/cart/cart",
  "pages/my/my"
];
const _sfc_main = {
  onLaunch: function() {
    common_vendor.index.__f__("log", "at App.vue:13", "App Launch");
    this.initAppLocation();
  },
  onShow: function() {
    common_vendor.index.__f__("log", "at App.vue:17", "App Show");
    this.refreshUnreadCount();
  },
  onHide: function() {
    common_vendor.index.__f__("log", "at App.vue:21", "App Hide");
  },
  methods: {
    async initAppLocation() {
      common_vendor.index.__f__("log", "at App.vue:25", "【App初始化】开始初始化定位...");
      try {
        if (utils_location.locationUtil.isCacheValid()) {
          common_vendor.index.__f__("log", "at App.vue:28", "【App初始化】定位缓存有效，无需重新定位");
          return;
        }
        await utils_location.locationUtil.initLocation();
        common_vendor.index.__f__("log", "at App.vue:33", "【App初始化】定位初始化完成");
      } catch (error) {
        common_vendor.index.__f__("error", "at App.vue:35", "【App初始化】定位初始化失败:", error);
      }
    },
    isTabBarPage() {
      try {
        const pages = getCurrentPages();
        if (pages && pages.length > 0) {
          const currentPage = pages[pages.length - 1];
          const currentRoute = currentPage.route || "";
          return TAB_BAR_PAGES.includes(currentRoute);
        }
      } catch (e) {
        common_vendor.index.__f__("warn", "at App.vue:48", "获取当前页面路径失败:", e);
      }
      return false;
    },
    safeSetTabBarBadge(index, text) {
      if (!this.isTabBarPage()) {
        common_vendor.index.__f__("log", "at App.vue:55", "当前非TabBar页面，跳过设置红点");
        return;
      }
      try {
        common_vendor.index.setTabBarBadge({
          index,
          text,
          success: () => {
            common_vendor.index.__f__("log", "at App.vue:64", "设置TabBar红点成功:", text);
          },
          fail: (err) => {
            common_vendor.index.__f__("warn", "at App.vue:67", "设置TabBar红点失败:", err);
          }
        });
      } catch (e) {
        common_vendor.index.__f__("error", "at App.vue:71", "设置TabBar红点异常:", e);
      }
    },
    safeRemoveTabBarBadge(index) {
      if (!this.isTabBarPage()) {
        common_vendor.index.__f__("log", "at App.vue:77", "当前非TabBar页面，跳过移除红点");
        return;
      }
      try {
        common_vendor.index.removeTabBarBadge({
          index,
          success: () => {
            common_vendor.index.__f__("log", "at App.vue:85", "移除TabBar红点成功");
          },
          fail: (err) => {
            common_vendor.index.__f__("warn", "at App.vue:88", "移除TabBar红点失败:", err);
          }
        });
      } catch (e) {
        common_vendor.index.__f__("error", "at App.vue:92", "移除TabBar红点异常:", e);
      }
    },
    async refreshUnreadCount() {
      const token = common_vendor.index.getStorageSync("token");
      if (!token)
        return;
      try {
        const res = await common_vendor.index.$request.get("/message/user/unreadCount");
        if (res && res.code === "200") {
          const count = res.data || 0;
          if (count > 0) {
            this.safeSetTabBarBadge(1, count > 99 ? "99+" : String(count));
          } else {
            this.safeRemoveTabBarBadge(1);
          }
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at App.vue:111", "刷新未读数量异常:", e);
      }
    }
  }
};
function createApp() {
  const app = common_vendor.createSSRApp(_sfc_main);
  app.config.globalProperties.$baseUrl = utils_config.BASE_URL;
  app.use(utils_request.request);
  app.use(utils_navigator.navigator);
  return {
    app
  };
}
createApp().app.mount("#app");
exports.createApp = createApp;
//# sourceMappingURL=../.sourcemap/mp-weixin/app.js.map
