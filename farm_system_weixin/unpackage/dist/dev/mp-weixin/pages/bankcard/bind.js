"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      bankCard: {
        cardNumber: "",
        cardholderName: "",
        bankName: "",
        idNumber: "",
        phone: "",
        verifyCode: ""
      },
      countdown: 0,
      showBankSelect: false,
      banks: [
        { id: 1, name: "中国工商银行" },
        { id: 2, name: "中国建设银行" },
        { id: 3, name: "中国农业银行" },
        { id: 4, name: "中国银行" },
        { id: 5, name: "交通银行" },
        { id: 6, name: "招商银行" },
        { id: 7, name: "中信银行" },
        { id: 8, name: "浦发银行" },
        { id: 9, name: "兴业银行" },
        { id: 10, name: "民生银行" }
      ]
    };
  },
  computed: {
    canSubmit() {
      return this.bankCard.cardNumber && this.bankCard.cardholderName && this.bankCard.bankName && this.bankCard.idNumber && this.bankCard.phone && this.bankCard.verifyCode;
    }
  },
  methods: {
    formatCardNumber() {
      let cardNumber = this.bankCard.cardNumber.replace(/\s/g, "");
      cardNumber = cardNumber.replace(/(\d{4})/g, "$1 ").trim();
      this.bankCard.cardNumber = cardNumber;
    },
    sendVerifyCode() {
      common_vendor.index.showToast({ title: "验证码已发送", icon: "success" });
      this.countdown = 60;
      const timer = setInterval(() => {
        this.countdown--;
        if (this.countdown <= 0) {
          clearInterval(timer);
        }
      }, 1e3);
    },
    selectBank(bank) {
      this.bankCard.bankName = bank.name;
      this.showBankSelect = false;
    },
    bindBankCard() {
      common_vendor.index.showLoading({ title: "绑定中..." });
      setTimeout(() => {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          title: "银行卡绑定成功",
          icon: "success",
          duration: 1500
        });
        setTimeout(() => {
          common_vendor.index.navigateBack();
        }, 1500);
      }, 1e3);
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
  return common_vendor.e({
    a: common_vendor.o([($event) => $data.bankCard.cardNumber = $event.detail.value, (...args) => $options.formatCardNumber && $options.formatCardNumber(...args)], "be"),
    b: $data.bankCard.cardNumber,
    c: $data.bankCard.cardholderName,
    d: common_vendor.o(($event) => $data.bankCard.cardholderName = $event.detail.value, "15"),
    e: common_vendor.t($data.bankCard.bankName || "请选择银行"),
    f: common_vendor.p({
      type: "down",
      size: "16",
      color: "#999"
    }),
    g: common_vendor.o(($event) => $data.showBankSelect = true, "5a"),
    h: $data.bankCard.idNumber,
    i: common_vendor.o(($event) => $data.bankCard.idNumber = $event.detail.value, "4d"),
    j: $data.bankCard.phone,
    k: common_vendor.o(($event) => $data.bankCard.phone = $event.detail.value, "fb"),
    l: $data.bankCard.verifyCode,
    m: common_vendor.o(($event) => $data.bankCard.verifyCode = $event.detail.value, "55"),
    n: common_vendor.t($data.countdown > 0 ? `${$data.countdown}s后重新发送` : "获取验证码"),
    o: $data.countdown > 0,
    p: common_vendor.o((...args) => $options.sendVerifyCode && $options.sendVerifyCode(...args), "10"),
    q: common_vendor.o((...args) => $options.bindBankCard && $options.bindBankCard(...args), "84"),
    r: !$options.canSubmit,
    s: $data.showBankSelect
  }, $data.showBankSelect ? {
    t: common_vendor.o(($event) => $data.showBankSelect = false, "df"),
    v: common_vendor.p({
      type: "close",
      size: "24",
      color: "#999"
    }),
    w: common_vendor.f($data.banks, (bank, k0, i0) => {
      return {
        a: common_vendor.t(bank.name),
        b: bank.id,
        c: common_vendor.o(($event) => $options.selectBank(bank), bank.id)
      };
    }),
    x: common_vendor.o(() => {
    }, "cb"),
    y: common_vendor.o(($event) => $data.showBankSelect = false, "66")
  } : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/bankcard/bind.js.map
