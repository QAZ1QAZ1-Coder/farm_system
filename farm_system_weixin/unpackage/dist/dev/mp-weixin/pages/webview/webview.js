"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      webviewUrl: ""
    };
  },
  onLoad(options) {
    if (options.url) {
      this.webviewUrl = decodeURIComponent(options.url);
    }
  },
  methods: {
    onLoad(e) {
      common_vendor.index.__f__("log", "at pages/webview/webview.vue:21", "WebView loaded", e);
    },
    onError(e) {
      common_vendor.index.__f__("error", "at pages/webview/webview.vue:24", "WebView error", e);
      common_vendor.index.showToast({
        title: "页面加载失败",
        icon: "none"
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return {
    a: $data.webviewUrl,
    b: common_vendor.o((...args) => $options.onLoad && $options.onLoad(...args), "96"),
    c: common_vendor.o((...args) => $options.onError && $options.onError(...args), "6d")
  };
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/webview/webview.js.map
