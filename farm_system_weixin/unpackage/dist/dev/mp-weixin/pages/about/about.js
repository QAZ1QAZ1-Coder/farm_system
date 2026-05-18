"use strict";
const common_vendor = require("../../common/vendor.js");
const common_assets = require("../../common/assets.js");
const _sfc_main = {
  data() {
    return {};
  },
  onPullDownRefresh() {
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  methods: {
    showUserAgreement() {
      common_vendor.index.showModal({
        title: "用户协议",
        content: "欢迎使用助农·农产品销售系统！在使用本平台前，请您仔细阅读以下协议：\n\n1. 用户应遵守国家相关法律法规，不得利用平台从事违法违规活动。\n\n2. 用户应提供真实、准确的个人信息，并对所提供信息的真实性负责。\n\n3. 用户应妥善保管账户密码，因密码泄露造成的损失由用户自行承担。\n\n4. 平台有权对违规用户进行警告、限制功能或封禁账户等处理。\n\n5. 本协议最终解释权归平台所有。",
        showCancel: false,
        confirmText: "我已阅读"
      });
    },
    showPrivacyPolicy() {
      common_vendor.index.showModal({
        title: "隐私政策",
        content: "我们高度重视用户隐私保护，承诺：\n\n1. 信息收集：仅收集必要的用户信息（如姓名、手机号、地址等）用于订单配送。\n\n2. 信息使用：用户信息仅用于平台服务，不会出售或非法分享给第三方。\n\n3. 信息安全：采用加密技术保护用户信息安全，防止信息泄露。\n\n4. 用户权利：用户有权查看、修改、删除个人信息。\n\n5. Cookie使用：平台可能使用Cookie技术提升用户体验。\n\n6. 政策更新：隐私政策如有变更，将在平台公示。",
        showCancel: false,
        confirmText: "我已阅读"
      });
    },
    showDisclaimer() {
      common_vendor.index.showModal({
        title: "免责声明",
        content: "1. 本平台仅供学习交流使用，不构成任何商业建议或承诺。\n\n2. 平台展示的商品信息由商家提供，平台不承担商品质量责任。\n\n3. 因不可抗力（如自然灾害、网络故障等）导致的服务中断，平台不承担责任。\n\n4. 用户因违反平台规则造成的损失，由用户自行承担。\n\n5. 平台保留随时修改或中断服务的权利。\n\n6. 本声明最终解释权归平台所有。",
        showCancel: false,
        confirmText: "我已阅读"
      });
    }
  }
};
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  _easycom_uni_icons2();
}
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  _easycom_uni_icons();
}
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return {
    a: common_assets._imports_0$1,
    b: common_vendor.p({
      type: "hand-up",
      size: "20",
      color: "#0f5238"
    }),
    c: common_vendor.p({
      type: "star",
      size: "20",
      color: "#0f5238"
    }),
    d: common_vendor.p({
      type: "shop",
      size: "24",
      color: "#0f5238"
    }),
    e: common_vendor.p({
      type: "cart",
      size: "24",
      color: "#0f5238"
    }),
    f: common_vendor.p({
      type: "wallet",
      size: "24",
      color: "#0f5238"
    }),
    g: common_vendor.p({
      type: "location",
      size: "24",
      color: "#0f5238"
    }),
    h: common_vendor.p({
      type: "medal",
      size: "20",
      color: "#0f5238"
    }),
    i: common_vendor.p({
      type: "flag",
      size: "28",
      color: "#fff"
    }),
    j: common_vendor.p({
      type: "checkbox",
      size: "28",
      color: "#fff"
    }),
    k: common_vendor.p({
      type: "fire",
      size: "28",
      color: "#fff"
    }),
    l: common_vendor.p({
      type: "chat",
      size: "28",
      color: "#fff"
    }),
    m: common_vendor.p({
      type: "phone",
      size: "20",
      color: "#0f5238"
    }),
    n: common_vendor.p({
      type: "phone-filled",
      size: "20",
      color: "#0f5238"
    }),
    o: common_vendor.p({
      type: "email-filled",
      size: "20",
      color: "#0f5238"
    }),
    p: common_vendor.p({
      type: "location-filled",
      size: "20",
      color: "#0f5238"
    }),
    q: common_vendor.p({
      type: "clock",
      size: "20",
      color: "#0f5238"
    }),
    r: common_vendor.p({
      type: "staff",
      size: "20",
      color: "#0f5238"
    }),
    s: common_vendor.o((...args) => $options.showUserAgreement && $options.showUserAgreement(...args), "0e"),
    t: common_vendor.o((...args) => $options.showPrivacyPolicy && $options.showPrivacyPolicy(...args), "34"),
    v: common_vendor.o((...args) => $options.showDisclaimer && $options.showDisclaimer(...args), "dc")
  };
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-13a78ac6"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/about/about.js.map
