"use strict";
const common_vendor = require("../../common/vendor.js");
const common_assets = require("../../common/assets.js");
const _sfc_main = {
  data() {
    return {
      form: {
        username: "",
        name: "",
        phone: "",
        password: "",
        passwordConfirm: "",
        verifyCode: "",
        role: "USER"
      },
      showPassword: false,
      showPasswordConfirm: false,
      agreeTerms: false,
      loading: false,
      countdown: 0,
      showSuccessModal: false,
      sentVerifyCode: "",
      verifyCodeTimer: null
    };
  },
  watch: {
    "form.username"(newVal) {
      this.form.name = newVal;
    }
  },
  methods: {
    // 返回上一页
    goBack() {
      common_vendor.index.navigateBack();
    },
    // 切换密码显示
    togglePassword() {
      this.showPassword = !this.showPassword;
    },
    // 切换确认密码显示
    togglePasswordConfirm() {
      this.showPasswordConfirm = !this.showPasswordConfirm;
    },
    // 切换条款同意状态
    toggleTerms(e) {
      this.agreeTerms = e.detail.value.length > 0;
    },
    // 显示服务条款
    showTerms() {
      common_vendor.index.showModal({
        title: "服务条款",
        content: "这里是服务条款内容...",
        showCancel: false
      });
    },
    // 显示隐私政策
    showPrivacy() {
      common_vendor.index.showModal({
        title: "隐私政策",
        content: "这里是隐私政策内容...",
        showCancel: false
      });
    },
    // 生成随机验证码
    generateVerifyCode() {
      return Math.floor(1e5 + Math.random() * 9e5).toString();
    },
    // 获取验证码
    getVerifyCode() {
      if (!this.form.phone) {
        common_vendor.index.showToast({
          title: "请输入手机号",
          icon: "none"
        });
        return;
      }
      const phoneReg = /^1[3-9]\d{9}$/;
      if (!phoneReg.test(this.form.phone)) {
        common_vendor.index.showToast({
          title: "请输入正确的手机号码",
          icon: "none"
        });
        return;
      }
      this.sentVerifyCode = this.generateVerifyCode();
      common_vendor.index.showModal({
        title: "模拟短信验证",
        content: `您的验证码是${this.sentVerifyCode}，5分钟内有效。`,
        showCancel: false,
        success: () => {
          common_vendor.index.showToast({
            title: "验证码已发送",
            icon: "success"
          });
        }
      });
      if (this.verifyCodeTimer) {
        clearInterval(this.verifyCodeTimer);
      }
      this.countdown = 60;
      this.verifyCodeTimer = setInterval(() => {
        this.countdown--;
        if (this.countdown <= 0) {
          clearInterval(this.verifyCodeTimer);
          this.verifyCodeTimer = null;
          this.sentVerifyCode = "";
        }
      }, 1e3);
      setTimeout(() => {
        this.sentVerifyCode = "";
      }, 5 * 60 * 1e3);
    },
    // 跳转到登录页面
    goLogin() {
      common_vendor.index.redirectTo({
        url: "/pages/login/login"
      });
    },
    async register() {
      if (!this.form.username) {
        common_vendor.index.showToast({
          title: "请输入账号名",
          icon: "none"
        });
        return;
      }
      if (this.form.username.length < 3) {
        common_vendor.index.showToast({
          title: "账号名至少3个字符",
          icon: "none"
        });
        return;
      }
      if (!this.form.phone) {
        common_vendor.index.showToast({
          title: "请输入手机号",
          icon: "none"
        });
        return;
      }
      const phoneReg = /^1[3-9]\d{9}$/;
      if (!phoneReg.test(this.form.phone)) {
        common_vendor.index.showToast({
          title: "请输入正确的手机号码",
          icon: "none"
        });
        return;
      }
      if (!this.form.verifyCode) {
        common_vendor.index.showToast({
          title: "请输入验证码",
          icon: "none"
        });
        return;
      }
      if (this.form.verifyCode !== this.sentVerifyCode) {
        common_vendor.index.showToast({
          title: "验证码错误，请重新输入",
          icon: "none"
        });
        return;
      }
      if (!this.form.password) {
        common_vendor.index.showToast({
          title: "请输入密码",
          icon: "none"
        });
        return;
      }
      if (this.form.password.length < 6) {
        common_vendor.index.showToast({
          title: "密码长度不能少于6位",
          icon: "none"
        });
        return;
      }
      if (this.form.password !== this.form.passwordConfirm) {
        common_vendor.index.showToast({
          title: "两次输入的密码不一致",
          icon: "none"
        });
        return;
      }
      if (!this.agreeTerms) {
        common_vendor.index.showToast({
          title: "请同意服务条款和隐私政策",
          icon: "none"
        });
        return;
      }
      this.loading = true;
      common_vendor.index.showLoading({
        title: "注册中...",
        mask: true
      });
      const registerData = {
        username: this.form.username,
        name: this.form.name,
        phone: this.form.phone,
        password: this.form.password,
        role: "USER"
      };
      try {
        const res = await this.$request.post("/register", registerData);
        common_vendor.index.hideLoading();
        this.loading = false;
        if (res.code === "200" || res.code === 200) {
          this.showSuccessModal = true;
        } else {
          common_vendor.index.showToast({
            icon: "none",
            title: res.msg || "注册失败"
          });
        }
      } catch (err) {
        common_vendor.index.hideLoading();
        this.loading = false;
        common_vendor.index.showToast({
          icon: "none",
          title: "网络错误，请重试"
        });
      }
    },
    // 关闭成功弹窗
    closeSuccessModal() {
      this.showSuccessModal = false;
    },
    // 跳转到首页
    goToHome() {
      this.showSuccessModal = false;
      common_vendor.index.redirectTo({
        url: "/pages/login/login"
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
  return common_vendor.e({
    a: common_assets._imports_0$1,
    b: common_vendor.p({
      type: "person",
      size: "18",
      color: "#0f5238"
    }),
    c: $data.form.username,
    d: common_vendor.o(($event) => $data.form.username = $event.detail.value, "04"),
    e: common_vendor.p({
      type: "phone-filled",
      size: "18",
      color: "#0f5238"
    }),
    f: $data.form.phone,
    g: common_vendor.o(($event) => $data.form.phone = $event.detail.value, "8c"),
    h: common_vendor.p({
      type: "checkbox-filled",
      size: "18",
      color: "#0f5238"
    }),
    i: $data.form.verifyCode,
    j: common_vendor.o(($event) => $data.form.verifyCode = $event.detail.value, "aa"),
    k: common_vendor.t($data.countdown > 0 ? `${$data.countdown}s` : "获取验证码"),
    l: $data.countdown > 0 || !$data.form.phone,
    m: common_vendor.o((...args) => $options.getVerifyCode && $options.getVerifyCode(...args), "ab"),
    n: common_vendor.p({
      type: "locked",
      size: "18",
      color: "#0f5238"
    }),
    o: $data.showPassword ? "text" : "password",
    p: $data.form.password,
    q: common_vendor.o(($event) => $data.form.password = $event.detail.value, "bb"),
    r: common_vendor.o($options.togglePassword, "09"),
    s: common_vendor.p({
      type: $data.showPassword ? "eye" : "eye-slash",
      size: "18",
      color: "#707973"
    }),
    t: common_vendor.p({
      type: "locked-filled",
      size: "18",
      color: "#0f5238"
    }),
    v: $data.showPasswordConfirm ? "text" : "password",
    w: $data.form.passwordConfirm,
    x: common_vendor.o(($event) => $data.form.passwordConfirm = $event.detail.value, "74"),
    y: common_vendor.o($options.togglePasswordConfirm, "e3"),
    z: common_vendor.p({
      type: $data.showPasswordConfirm ? "eye" : "eye-slash",
      size: "18",
      color: "#707973"
    }),
    A: $data.form.name,
    B: common_vendor.o(($event) => $data.form.name = $event.detail.value, "88"),
    C: $data.agreeTerms,
    D: common_vendor.o((...args) => $options.showTerms && $options.showTerms(...args), "1d"),
    E: common_vendor.o((...args) => $options.showPrivacy && $options.showPrivacy(...args), "21"),
    F: common_vendor.o((...args) => $options.toggleTerms && $options.toggleTerms(...args), "e7"),
    G: common_vendor.o((...args) => $options.register && $options.register(...args), "17"),
    H: $data.loading,
    I: common_vendor.o((...args) => $options.goLogin && $options.goLogin(...args), "8e"),
    J: $data.showSuccessModal
  }, $data.showSuccessModal ? {
    K: common_vendor.o((...args) => $options.closeSuccessModal && $options.closeSuccessModal(...args), "09"),
    L: common_vendor.p({
      type: "checkmarkempty",
      size: "40",
      color: "#0f5238"
    }),
    M: common_vendor.o((...args) => $options.goToHome && $options.goToHome(...args), "d5")
  } : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/register/register.js.map
