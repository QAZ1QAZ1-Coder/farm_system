"use strict";
const common_vendor = require("../../common/vendor.js");
const common_assets = require("../../common/assets.js");
const _sfc_main = {
  data() {
    return {
      form: {
        username: "",
        password: "",
        verifyCode: "",
        role: "USER"
      },
      loginType: "password",
      showPassword: false,
      loading: false,
      countdown: 0,
      sentVerifyCode: "",
      verifyCodeTimer: null,
      wechatAccount: null,
      showForgotPassword: false,
      forgotPasswordForm: {
        phone: "",
        verificationCode: "",
        newPassword: "",
        confirmPassword: ""
      },
      forgotPasswordCountdown: 0,
      showForgotPasswordInput: false,
      forgotPasswordVerifyCode: "",
      forgotPasswordTimer: null,
      showUnlockDialog: false,
      unlockForm: {
        reason: "",
        contact: "",
        email: ""
      },
      disableReason: ""
    };
  },
  onShow() {
    try {
      const wechatAccountStr = common_vendor.index.getStorageSync("wechat_account");
      if (wechatAccountStr) {
        const wechatAccount = JSON.parse(wechatAccountStr);
        this.wechatAccount = wechatAccount;
        this.handleWechatLoginSuccess(wechatAccount);
        common_vendor.index.removeStorageSync("wechat_account");
      }
    } catch (e) {
      common_vendor.index.__f__("error", "at pages/login/login.vue:391", "解析微信账户信息失败", e);
    }
  },
  methods: {
    // 切换登录方式
    switchLoginType(type) {
      this.loginType = type;
      this.form.password = "";
      this.form.verifyCode = "";
      this.form.username = "";
    },
    // 切换密码显示
    togglePassword() {
      this.showPassword = !this.showPassword;
    },
    // 忘记密码
    forgotPassword() {
      this.showForgotPassword = true;
    },
    // 生成随机验证码
    generateVerifyCode() {
      return Math.floor(1e5 + Math.random() * 9e5).toString();
    },
    // 获取验证码
    getVerifyCode() {
      if (!this.form.username) {
        common_vendor.index.showToast({
          title: "请输入手机号码",
          icon: "none"
        });
        return;
      }
      const phoneReg = /^1[3-9]\d{9}$/;
      if (!phoneReg.test(this.form.username)) {
        common_vendor.index.showToast({
          title: "请输入正确的手机号码",
          icon: "none"
        });
        return;
      }
      this.sentVerifyCode = this.generateVerifyCode();
      common_vendor.index.showModal({
        title: "模拟短信验证码",
        content: `您的验证码是：${this.sentVerifyCode}，5分钟内有效。`,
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
    // 微信登录（小程序方式 - 使用wx.login）
    async wechatLogin() {
      common_vendor.index.showLoading({
        title: "正在登录...",
        mask: true
      });
      common_vendor.index.login({
        provider: "weixin",
        success: async (loginRes) => {
          if (loginRes.code) {
            try {
              const res = await this.$request.post("/user/wechat/login", {
                code: loginRes.code
              });
              common_vendor.index.hideLoading();
              if (res && (res.code === "200" || res.code === 200) && res.data) {
                const account = res.data.account;
                this.handleWechatLoginSuccess(account);
              } else {
                common_vendor.index.showToast({
                  title: res.msg || "微信登录失败",
                  icon: "none"
                });
              }
            } catch (err) {
              common_vendor.index.hideLoading();
              common_vendor.index.showToast({
                title: "网络错误，请重试",
                icon: "none"
              });
            }
          } else {
            common_vendor.index.hideLoading();
            common_vendor.index.showToast({
              title: "获取微信授权码失败",
              icon: "none"
            });
          }
        },
        fail: (err) => {
          common_vendor.index.hideLoading();
          common_vendor.index.showToast({
            title: "微信登录失败",
            icon: "none"
          });
        }
      });
    },
    // 处理微信登录成功
    handleWechatLoginSuccess(account) {
      if (!account) {
        return;
      }
      common_vendor.index.showLoading({
        title: "登录中...",
        mask: true
      });
      const user = {
        id: account.id || null,
        username: account.username || "",
        name: account.name || "",
        phone: account.phone || "",
        email: account.email || "",
        sex: account.sex || "未知",
        avatar: account.avatar || "",
        role: account.role || "USER",
        token: account.token || "",
        ...account
      };
      common_vendor.index.setStorageSync("user", user);
      if (account.token) {
        common_vendor.index.setStorageSync("token", account.token);
      } else {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({ icon: "error", title: "登录失败：服务器未返回有效凭证", duration: 2e3 });
        return;
      }
      setTimeout(() => {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          icon: "success",
          title: "微信登录成功",
          duration: 1500
        });
        setTimeout(() => {
          common_vendor.index.switchTab({
            url: "/pages/index/index"
          });
        }, 1500);
      }, 500);
    },
    // 手机号登录（已合并到主登录方法）
    phoneLogin() {
      this.switchLoginType("phone");
    },
    // 跳转到注册页面
    goToRegister() {
      common_vendor.index.navigateTo({
        url: "/pages/register/register"
      });
    },
    // 登录
    async login() {
      if (!this.form.username) {
        common_vendor.index.showToast({
          title: this.loginType === "phone" ? "请输入手机号码" : "请输入账号",
          icon: "none"
        });
        return;
      }
      if (this.loginType === "phone") {
        const phoneReg = /^1[3-9]\d{9}$/;
        if (!phoneReg.test(this.form.username)) {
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
            title: "验证码错误",
            icon: "none"
          });
          return;
        }
      } else {
        if (!this.form.password) {
          common_vendor.index.showToast({
            title: "请输入密码",
            icon: "none"
          });
          return;
        }
      }
      this.loading = true;
      common_vendor.index.showLoading({
        title: "登录中...",
        mask: true
      });
      const loginData = {
        username: this.form.username,
        password: this.loginType === "phone" ? "" : this.form.password,
        role: "USER",
        loginType: this.loginType
      };
      try {
        const res = await this.$request.post("/login", loginData);
        common_vendor.index.hideLoading();
        this.loading = false;
        if (res.code === "200" || res.code === 200) {
          const loginData2 = res.data;
          if (!loginData2) {
            common_vendor.index.showToast({
              icon: "none",
              title: "登录返回数据异常"
            });
            return;
          }
          const user = {
            id: loginData2.id || null,
            username: loginData2.username || "",
            name: loginData2.name || "",
            phone: loginData2.phone || "",
            email: loginData2.email || "",
            sex: loginData2.sex || "未知",
            avatar: loginData2.avatar || "",
            role: loginData2.role || "USER",
            token: loginData2.token || "",
            ...loginData2
          };
          common_vendor.index.setStorageSync("user", user);
          if (loginData2.token) {
            common_vendor.index.setStorageSync("token", loginData2.token);
          } else if (res.token) {
            common_vendor.index.setStorageSync("token", res.token);
          } else {
            common_vendor.index.showToast({ icon: "error", title: "登录失败：服务器未返回有效凭证", duration: 2e3 });
            return;
          }
          common_vendor.index.showToast({
            icon: "success",
            title: "登录成功",
            duration: 1500
          });
          setTimeout(() => {
            common_vendor.index.switchTab({
              url: "/pages/index/index"
            });
          }, 1500);
        } else {
          const errorMsg = res.msg || "登录失败";
          if (errorMsg.includes("已被禁用") || errorMsg.includes("禁用")) {
            this.disableReason = errorMsg;
            common_vendor.index.showToast({
              icon: "none",
              title: "账号已被禁用，请申请解封",
              duration: 2e3
            });
          } else {
            common_vendor.index.showToast({
              icon: "none",
              title: errorMsg
            });
          }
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
    // 关闭忘记密码弹出层
    closeForgotPassword() {
      this.showForgotPassword = false;
      this.forgotPasswordForm = {
        phone: "",
        verificationCode: "",
        newPassword: "",
        confirmPassword: ""
      };
      this.forgotPasswordCountdown = 0;
      this.showForgotPasswordInput = false;
      this.forgotPasswordVerifyCode = "";
      if (this.forgotPasswordTimer) {
        clearInterval(this.forgotPasswordTimer);
        this.forgotPasswordTimer = null;
      }
    },
    // 切换忘记密码输入框的密码可见性
    toggleForgotPasswordInput() {
      this.showForgotPasswordInput = !this.showForgotPasswordInput;
    },
    // 发送忘记密码验证码
    sendForgotPasswordVerifyCode() {
      if (!this.forgotPasswordForm.phone) {
        common_vendor.index.showToast({
          title: "请输入手机号",
          icon: "none"
        });
        return;
      }
      const phoneReg = /^1[3-9]\d{9}$/;
      if (!phoneReg.test(this.forgotPasswordForm.phone)) {
        common_vendor.index.showToast({
          title: "请输入正确的手机号码",
          icon: "none"
        });
        return;
      }
      this.forgotPasswordVerifyCode = this.generateVerifyCode();
      common_vendor.index.showModal({
        title: "模拟短信验证码",
        content: `您的验证码是：${this.forgotPasswordVerifyCode}，5分钟内有效。`,
        showCancel: false,
        success: () => {
          common_vendor.index.showToast({
            title: "验证码已发送",
            icon: "success"
          });
        }
      });
      if (this.forgotPasswordTimer) {
        clearInterval(this.forgotPasswordTimer);
      }
      this.forgotPasswordCountdown = 60;
      this.forgotPasswordTimer = setInterval(() => {
        this.forgotPasswordCountdown--;
        if (this.forgotPasswordCountdown <= 0) {
          clearInterval(this.forgotPasswordTimer);
          this.forgotPasswordTimer = null;
          this.forgotPasswordVerifyCode = "";
        }
      }, 1e3);
      setTimeout(() => {
        this.forgotPasswordVerifyCode = "";
      }, 5 * 60 * 1e3);
    },
    async handleForgotPassword() {
      if (!this.forgotPasswordForm.phone) {
        common_vendor.index.showToast({
          title: "请输入手机号",
          icon: "none"
        });
        return;
      }
      if (!/^1[3-9]\d{9}$/.test(this.forgotPasswordForm.phone)) {
        common_vendor.index.showToast({
          title: "请输入正确的手机号",
          icon: "none"
        });
        return;
      }
      if (!this.forgotPasswordForm.verificationCode) {
        common_vendor.index.showToast({
          title: "请输入验证码",
          icon: "none"
        });
        return;
      }
      if (!this.forgotPasswordForm.newPassword) {
        common_vendor.index.showToast({
          title: "请输入新密码",
          icon: "none"
        });
        return;
      }
      if (!this.forgotPasswordForm.confirmPassword) {
        common_vendor.index.showToast({
          title: "请确认新密码",
          icon: "none"
        });
        return;
      }
      if (this.forgotPasswordForm.newPassword !== this.forgotPasswordForm.confirmPassword) {
        common_vendor.index.showToast({
          title: "两次输入的密码不一致",
          icon: "none"
        });
        return;
      }
      if (this.forgotPasswordForm.verificationCode !== this.forgotPasswordVerifyCode) {
        common_vendor.index.showToast({
          title: "验证码错误",
          icon: "none"
        });
        return;
      }
      this.loading = true;
      common_vendor.index.showLoading({
        title: "正在重置密码...",
        mask: true
      });
      const resetData = {
        phone: this.forgotPasswordForm.phone,
        code: this.forgotPasswordForm.verificationCode,
        newPassword: this.forgotPasswordForm.newPassword
      };
      try {
        const res = await this.$request.post("/user/reset/password", resetData);
        common_vendor.index.hideLoading();
        this.loading = false;
        if (res.code === "200" || res.code === 200) {
          common_vendor.index.showToast({
            icon: "success",
            title: "密码重置成功",
            duration: 1500
          });
          setTimeout(() => {
            this.closeForgotPassword();
          }, 1500);
        } else {
          common_vendor.index.showToast({
            icon: "none",
            title: res.msg || "密码重置失败"
          });
        }
      } catch (err) {
        common_vendor.index.hideLoading();
        this.loading = false;
        common_vendor.index.showToast({
          title: "密码重置失败，请稍后重试",
          icon: "none"
        });
      }
    },
    async submitUnlockRequest() {
      if (!this.unlockForm.reason || this.unlockForm.reason.trim() === "") {
        common_vendor.index.showToast({
          icon: "none",
          title: "请输入申请理由"
        });
        return;
      }
      if (this.unlockForm.reason.trim().length < 10) {
        common_vendor.index.showToast({
          icon: "none",
          title: "申请理由至少10个字符"
        });
        return;
      }
      if (!this.unlockForm.contact || this.unlockForm.contact.trim() === "") {
        common_vendor.index.showToast({
          icon: "none",
          title: "请输入手机号"
        });
        return;
      }
      if (this.unlockForm.contact.trim().length < 11) {
        common_vendor.index.showToast({
          icon: "none",
          title: "请输入正确的手机号"
        });
        return;
      }
      if (!this.unlockForm.email || this.unlockForm.email.trim() === "") {
        common_vendor.index.showToast({
          icon: "none",
          title: "请输入邮箱地址"
        });
        return;
      }
      const emailReg = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailReg.test(this.unlockForm.email.trim())) {
        common_vendor.index.showToast({
          icon: "none",
          title: "请输入正确的邮箱格式"
        });
        return;
      }
      common_vendor.index.showLoading({
        title: "提交中...",
        mask: true
      });
      const unlockData = {
        username: this.form.username,
        roleType: "USER",
        appealReason: this.unlockForm.reason.trim(),
        contactPhone: this.unlockForm.contact.trim(),
        contactEmail: this.unlockForm.email.trim()
      };
      try {
        const res = await this.$request.post("/appeal/submit", unlockData);
        common_vendor.index.hideLoading();
        if (res.code === "200" || res.code === 200) {
          common_vendor.index.showModal({
            title: "申请已提交",
            content: "您的解封申请已成功提交，管理员将在24小时内处理，请耐心等待。",
            showCancel: false,
            confirmText: "我知道了",
            success: () => {
              this.showUnlockDialog = false;
              this.unlockForm = {
                reason: "",
                contact: "",
                email: ""
              };
            }
          });
        } else {
          common_vendor.index.showToast({
            icon: "none",
            title: res.msg || "提交失败"
          });
        }
      } catch (err) {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          icon: "none",
          title: "网络错误，请重试"
        });
      }
    },
    closeUnlockDialog() {
      this.showUnlockDialog = false;
      this.unlockForm = {
        reason: "",
        contact: "",
        email: ""
      };
    },
    showAppealOptions() {
      if (!this.form.username || this.form.username.trim() === "") {
        common_vendor.index.showModal({
          title: "申请解封",
          content: "请先输入您的账号（用户名/手机号），然后点击登录，系统会自动显示解封入口。",
          showCancel: false,
          confirmText: "我知道了"
        });
        return;
      }
      this.disableReason = "账号可能已被禁用，如需解封请填写以下信息";
      this.showUnlockDialog = true;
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
    b: $data.disableReason
  }, $data.disableReason ? {
    c: common_vendor.t($data.disableReason),
    d: common_vendor.o(($event) => $data.showUnlockDialog = true, "47")
  } : {}, {
    e: common_vendor.t($data.disableReason ? "商家登录" : "欢迎回来"),
    f: common_vendor.t($data.disableReason ? "欢迎回到商户平台" : "开启您的新鲜农产品探索之旅"),
    g: $data.loginType === "password" ? 1 : "",
    h: common_vendor.o(($event) => $options.switchLoginType("password"), "84"),
    i: $data.loginType === "phone" ? 1 : "",
    j: common_vendor.o(($event) => $options.switchLoginType("phone"), "cc"),
    k: common_vendor.t($data.loginType === "phone" ? "手机号码" : "账号/手机号/邮箱"),
    l: common_vendor.p({
      type: $data.loginType === "phone" ? "phone-filled" : "person",
      size: "20",
      color: "#707973"
    }),
    m: $data.loginType === "phone" ? "number" : "text",
    n: $data.loginType === "phone" ? 11 : -1,
    o: $data.loginType === "phone" ? "请输入手机号码" : "请输入您的账号、手机号或邮箱",
    p: $data.form.username,
    q: common_vendor.o(($event) => $data.form.username = $event.detail.value, "f9"),
    r: $data.loginType === "password"
  }, $data.loginType === "password" ? {
    s: common_vendor.o((...args) => $options.forgotPassword && $options.forgotPassword(...args), "df"),
    t: common_vendor.p({
      type: "locked",
      size: "20",
      color: "#707973"
    }),
    v: !$data.showPassword,
    w: $data.form.password,
    x: common_vendor.o(($event) => $data.form.password = $event.detail.value, "1a"),
    y: common_vendor.o($options.togglePassword, "0e"),
    z: common_vendor.p({
      type: $data.showPassword ? "eye" : "eye-slash",
      size: "20",
      color: "#707973"
    })
  } : {}, {
    A: $data.loginType === "phone"
  }, $data.loginType === "phone" ? {
    B: common_vendor.p({
      type: "checkbox-filled",
      size: "18",
      color: "#707973"
    }),
    C: $data.form.verifyCode,
    D: common_vendor.o(($event) => $data.form.verifyCode = $event.detail.value, "94"),
    E: common_vendor.t($data.countdown > 0 ? `${$data.countdown}s` : "获取验证码"),
    F: $data.countdown > 0 || !$data.form.username,
    G: common_vendor.o((...args) => $options.getVerifyCode && $options.getVerifyCode(...args), "c8")
  } : {}, {
    H: common_vendor.t($data.loginType === "phone" ? "验证码登录" : "立即登录"),
    I: common_vendor.o((...args) => $options.login && $options.login(...args), "7b"),
    J: $data.loading,
    K: common_vendor.p({
      type: "chat",
      size: "24",
      color: "#07c160"
    }),
    L: common_vendor.o((...args) => $options.wechatLogin && $options.wechatLogin(...args), "df"),
    M: common_vendor.p({
      type: "phone-filled",
      size: "24",
      color: "#707973"
    }),
    N: common_vendor.o((...args) => $options.phoneLogin && $options.phoneLogin(...args), "df"),
    O: common_vendor.o((...args) => $options.goToRegister && $options.goToRegister(...args), "bf"),
    P: common_vendor.p({
      type: "right",
      size: "16",
      color: "#dc2626"
    }),
    Q: common_vendor.o((...args) => $options.showAppealOptions && $options.showAppealOptions(...args), "6c"),
    R: $data.showForgotPassword
  }, $data.showForgotPassword ? {
    S: common_vendor.o((...args) => $options.closeForgotPassword && $options.closeForgotPassword(...args), "d4"),
    T: common_vendor.p({
      type: "phone-filled",
      size: "20",
      color: "#707973"
    }),
    U: $data.forgotPasswordForm.phone,
    V: common_vendor.o(($event) => $data.forgotPasswordForm.phone = $event.detail.value, "9d"),
    W: common_vendor.p({
      type: "checkbox-filled",
      size: "18",
      color: "#707973"
    }),
    X: $data.forgotPasswordForm.verificationCode,
    Y: common_vendor.o(($event) => $data.forgotPasswordForm.verificationCode = $event.detail.value, "17"),
    Z: common_vendor.t($data.forgotPasswordCountdown > 0 ? `${$data.forgotPasswordCountdown}s` : "获取验证码"),
    aa: $data.forgotPasswordCountdown > 0 || !$data.forgotPasswordForm.phone,
    ab: common_vendor.o((...args) => $options.sendForgotPasswordVerifyCode && $options.sendForgotPasswordVerifyCode(...args), "24"),
    ac: common_vendor.p({
      type: "locked",
      size: "20",
      color: "#707973"
    }),
    ad: !$data.showForgotPasswordInput,
    ae: $data.forgotPasswordForm.newPassword,
    af: common_vendor.o(($event) => $data.forgotPasswordForm.newPassword = $event.detail.value, "06"),
    ag: common_vendor.o($options.toggleForgotPasswordInput, "6d"),
    ah: common_vendor.p({
      type: $data.showForgotPasswordInput ? "eye" : "eye-slash",
      size: "20",
      color: "#707973"
    }),
    ai: common_vendor.p({
      type: "locked",
      size: "20",
      color: "#707973"
    }),
    aj: $data.forgotPasswordForm.confirmPassword,
    ak: common_vendor.o(($event) => $data.forgotPasswordForm.confirmPassword = $event.detail.value, "af"),
    al: common_vendor.o((...args) => $options.handleForgotPassword && $options.handleForgotPassword(...args), "75"),
    am: $data.loading,
    an: common_vendor.o(() => {
    }, "2f"),
    ao: common_vendor.o((...args) => $options.closeForgotPassword && $options.closeForgotPassword(...args), "40")
  } : {}, {
    ap: $data.showUnlockDialog
  }, $data.showUnlockDialog ? {
    aq: common_vendor.o((...args) => $options.closeUnlockDialog && $options.closeUnlockDialog(...args), "6d"),
    ar: common_vendor.t($data.disableReason),
    as: $data.unlockForm.reason,
    at: common_vendor.o(($event) => $data.unlockForm.reason = $event.detail.value, "e6"),
    av: common_vendor.t($data.unlockForm.reason.length),
    aw: $data.unlockForm.contact,
    ax: common_vendor.o(($event) => $data.unlockForm.contact = $event.detail.value, "8f"),
    ay: $data.unlockForm.email,
    az: common_vendor.o(($event) => $data.unlockForm.email = $event.detail.value, "0c"),
    aA: common_vendor.o((...args) => $options.closeUnlockDialog && $options.closeUnlockDialog(...args), "82"),
    aB: common_vendor.o((...args) => $options.submitUnlockRequest && $options.submitUnlockRequest(...args), "0d"),
    aC: common_vendor.o(() => {
    }, "56"),
    aD: common_vendor.o((...args) => $options.closeUnlockDialog && $options.closeUnlockDialog(...args), "fc")
  } : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/login/login.js.map
