"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      showPasswordModal: false,
      showPhoneModal: false,
      showEmailModal: false,
      passwordForm: {
        oldPassword: "",
        newPassword: "",
        confirmPassword: ""
      },
      phoneForm: {
        oldPhone: "",
        newPhone: "",
        verificationCode: ""
      },
      emailForm: {
        oldEmail: "",
        newEmail: "",
        verificationCode: ""
      },
      userInfo: {
        phone: "",
        email: ""
      }
    };
  },
  onLoad() {
    this.loadUserInfo();
  },
  methods: {
    loadUserInfo() {
      const user = common_vendor.index.getStorageSync("user") || {};
      this.userInfo = {
        phone: user.phone || "",
        email: user.email || ""
      };
    },
    changePassword() {
      this.showPasswordModal = true;
    },
    bindPhone() {
      this.phoneForm = {
        oldPhone: "",
        newPhone: "",
        verificationCode: ""
      };
      this.showPhoneModal = true;
    },
    changePhone() {
      this.phoneForm = {
        oldPhone: this.userInfo.phone || "",
        newPhone: "",
        verificationCode: ""
      };
      this.showPhoneModal = true;
    },
    bindEmail() {
      this.emailForm = {
        oldEmail: "",
        newEmail: "",
        verificationCode: ""
      };
      this.showEmailModal = true;
    },
    changeEmail() {
      this.emailForm = {
        oldEmail: this.userInfo.email || "",
        newEmail: "",
        verificationCode: ""
      };
      this.showEmailModal = true;
    },
    sendVerificationCode() {
      if (!this.phoneForm.newPhone) {
        common_vendor.index.showToast({ title: "请输入新手机号", icon: "none" });
        return;
      }
      common_vendor.index.showToast({ title: "验证码已发送", icon: "success" });
    },
    async submitPhone() {
      if (this.userInfo.phone && !this.phoneForm.oldPhone) {
        common_vendor.index.showToast({ title: "请输入原手机号", icon: "none" });
        return;
      }
      if (!this.phoneForm.newPhone) {
        common_vendor.index.showToast({ title: "请输入手机号", icon: "none" });
        return;
      }
      if (!this.phoneForm.verificationCode) {
        common_vendor.index.showToast({ title: "请输入验证码", icon: "none" });
        return;
      }
      common_vendor.index.showLoading({ title: this.userInfo.phone ? "修改中..." : "绑定中..." });
      try {
        const user = common_vendor.index.getStorageSync("user") || {};
        const res = await this.$request.put("/user/update", {
          id: user.id,
          phone: this.phoneForm.newPhone,
          email: user.email || "",
          username: user.username,
          name: user.name || "",
          sex: user.sex || "",
          bio: user.bio || "",
          birthday: user.birthday || "",
          account: user.account || "",
          lastUsernameEditTime: user.lastUsernameEditTime || "",
          avatar: user.avatar || "",
          token: user.token || "",
          role: user.role || "USER"
        });
        common_vendor.index.hideLoading();
        if (res && res.code === "200") {
          common_vendor.index.showToast({ title: this.userInfo.phone ? "手机号修改成功" : "手机号绑定成功", icon: "success" });
          user.phone = this.phoneForm.newPhone;
          common_vendor.index.setStorageSync("user", user);
          this.loadUserInfo();
          this.closePhoneModal();
        } else {
          common_vendor.index.showToast({ title: res.msg || "操作失败", icon: "none" });
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({ title: this.userInfo.phone ? "修改失败，请重试" : "绑定失败，请重试", icon: "none" });
      }
    },
    closePhoneModal() {
      this.showPhoneModal = false;
      this.phoneForm = {
        oldPhone: "",
        newPhone: "",
        verificationCode: ""
      };
    },
    sendEmailVerificationCode() {
      if (!this.emailForm.newEmail) {
        common_vendor.index.showToast({ title: "请输入新邮箱", icon: "none" });
        return;
      }
      common_vendor.index.showToast({ title: "验证码已发送", icon: "success" });
    },
    async submitEmail() {
      if (this.userInfo.email && !this.emailForm.oldEmail) {
        common_vendor.index.showToast({ title: "请输入原邮箱", icon: "none" });
        return;
      }
      if (!this.emailForm.newEmail) {
        common_vendor.index.showToast({ title: "请输入邮箱", icon: "none" });
        return;
      }
      if (!this.emailForm.verificationCode) {
        common_vendor.index.showToast({ title: "请输入验证码", icon: "none" });
        return;
      }
      common_vendor.index.showLoading({ title: this.userInfo.email ? "修改中..." : "绑定中..." });
      try {
        const user = common_vendor.index.getStorageSync("user") || {};
        const res = await this.$request.put("/user/update", {
          id: user.id,
          email: this.emailForm.newEmail,
          phone: user.phone || "",
          username: user.username,
          name: user.name || "",
          sex: user.sex || "",
          bio: user.bio || "",
          birthday: user.birthday || "",
          account: user.account || "",
          lastUsernameEditTime: user.lastUsernameEditTime || "",
          avatar: user.avatar || "",
          token: user.token || "",
          role: user.role || "USER"
        });
        common_vendor.index.hideLoading();
        if (res && res.code === "200") {
          common_vendor.index.showToast({ title: this.userInfo.email ? "邮箱修改成功" : "邮箱绑定成功", icon: "success" });
          user.email = this.emailForm.newEmail;
          common_vendor.index.setStorageSync("user", user);
          this.loadUserInfo();
          this.closeEmailModal();
        } else {
          common_vendor.index.showToast({ title: res.msg || "操作失败", icon: "none" });
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({ title: this.userInfo.email ? "修改失败，请重试" : "绑定失败，请重试", icon: "none" });
      }
    },
    closeEmailModal() {
      this.showEmailModal = false;
      this.emailForm = {
        oldEmail: "",
        newEmail: "",
        verificationCode: ""
      };
    },
    confirmDeleteAccount() {
      common_vendor.index.showModal({
        title: "确认注销",
        content: "注销后您的所有农场数据、订单记录及认证信息将被永久移除且不可恢复。确定要继续吗？",
        success: (res) => {
          if (res.confirm) {
            common_vendor.index.showToast({
              title: "注销成功",
              icon: "success"
            });
            setTimeout(() => {
              common_vendor.index.reLaunch({ url: "/pages/login/login" });
            }, 1500);
          }
        }
      });
    },
    closePasswordModal() {
      this.showPasswordModal = false;
      this.passwordForm = {
        oldPassword: "",
        newPassword: "",
        confirmPassword: ""
      };
    },
    async submitPassword() {
      if (!this.passwordForm.oldPassword) {
        common_vendor.index.showToast({ title: "请输入原密码", icon: "none" });
        return;
      }
      if (!this.passwordForm.newPassword) {
        common_vendor.index.showToast({ title: "请输入新密码", icon: "none" });
        return;
      }
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        common_vendor.index.showToast({ title: "两次密码输入不一致", icon: "none" });
        return;
      }
      if (this.passwordForm.newPassword.length < 6) {
        common_vendor.index.showToast({ title: "密码长度不能少于6位", icon: "none" });
        return;
      }
      common_vendor.index.showLoading({ title: "修改中..." });
      try {
        const user = common_vendor.index.getStorageSync("user") || {};
        const res = await this.$request.put("/updatePassword", {
          username: user.username,
          password: this.passwordForm.oldPassword,
          newPassword: this.passwordForm.newPassword,
          role: "USER"
        });
        common_vendor.index.hideLoading();
        if (res && res.code === "200") {
          common_vendor.index.showToast({ title: "密码修改成功", icon: "success" });
          this.closePasswordModal();
        } else {
          common_vendor.index.showToast({ title: res.msg || "修改失败", icon: "none" });
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/user/security.vue:487", "修改密码失败:", error);
        common_vendor.index.showToast({ title: "修改失败，请重试", icon: "none" });
      }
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
    a: common_vendor.t($data.userInfo.phone || "未绑定"),
    b: common_vendor.p({
      type: "arrowright",
      size: "16",
      color: "#999"
    }),
    c: common_vendor.o(() => $data.userInfo.phone ? $options.changePhone() : $options.bindPhone(), "b9"),
    d: common_vendor.t($data.userInfo.email || "未绑定"),
    e: common_vendor.p({
      type: "arrowright",
      size: "16",
      color: "#999"
    }),
    f: common_vendor.o(() => $data.userInfo.email ? $options.changeEmail() : $options.bindEmail(), "82"),
    g: common_vendor.p({
      type: "arrowright",
      size: "16",
      color: "#999"
    }),
    h: common_vendor.o((...args) => $options.changePassword && $options.changePassword(...args), "60"),
    i: common_vendor.p({
      type: "close",
      size: "20",
      color: "#ba1a1a"
    }),
    j: common_vendor.o((...args) => $options.confirmDeleteAccount && $options.confirmDeleteAccount(...args), "55"),
    k: $data.showPasswordModal
  }, $data.showPasswordModal ? {
    l: common_vendor.o((...args) => $options.closePasswordModal && $options.closePasswordModal(...args), "9e"),
    m: $data.passwordForm.oldPassword,
    n: common_vendor.o(($event) => $data.passwordForm.oldPassword = $event.detail.value, "88"),
    o: $data.passwordForm.newPassword,
    p: common_vendor.o(($event) => $data.passwordForm.newPassword = $event.detail.value, "1b"),
    q: $data.passwordForm.confirmPassword,
    r: common_vendor.o(($event) => $data.passwordForm.confirmPassword = $event.detail.value, "fe"),
    s: common_vendor.o((...args) => $options.closePasswordModal && $options.closePasswordModal(...args), "c4"),
    t: common_vendor.o((...args) => $options.submitPassword && $options.submitPassword(...args), "92"),
    v: common_vendor.o(() => {
    }, "68"),
    w: common_vendor.o((...args) => $options.closePasswordModal && $options.closePasswordModal(...args), "48")
  } : {}, {
    x: $data.showPhoneModal
  }, $data.showPhoneModal ? common_vendor.e({
    y: common_vendor.t($data.userInfo.phone ? "修改手机号" : "绑定手机号"),
    z: common_vendor.o((...args) => $options.closePhoneModal && $options.closePhoneModal(...args), "29"),
    A: $data.userInfo.phone
  }, $data.userInfo.phone ? {
    B: $data.phoneForm.oldPhone,
    C: common_vendor.o(($event) => $data.phoneForm.oldPhone = $event.detail.value, "00")
  } : {}, {
    D: common_vendor.t($data.userInfo.phone ? "新手机号" : "手机号"),
    E: $data.phoneForm.newPhone,
    F: common_vendor.o(($event) => $data.phoneForm.newPhone = $event.detail.value, "72"),
    G: $data.phoneForm.verificationCode,
    H: common_vendor.o(($event) => $data.phoneForm.verificationCode = $event.detail.value, "2f"),
    I: common_vendor.o((...args) => $options.sendVerificationCode && $options.sendVerificationCode(...args), "9e"),
    J: common_vendor.o((...args) => $options.closePhoneModal && $options.closePhoneModal(...args), "d7"),
    K: common_vendor.t($data.userInfo.phone ? "确认修改" : "确认绑定"),
    L: common_vendor.o((...args) => $options.submitPhone && $options.submitPhone(...args), "80"),
    M: common_vendor.o(() => {
    }, "1e"),
    N: common_vendor.o((...args) => $options.closePhoneModal && $options.closePhoneModal(...args), "48")
  }) : {}, {
    O: $data.showEmailModal
  }, $data.showEmailModal ? common_vendor.e({
    P: common_vendor.t($data.userInfo.email ? "修改邮箱" : "绑定邮箱"),
    Q: common_vendor.o((...args) => $options.closeEmailModal && $options.closeEmailModal(...args), "6b"),
    R: $data.userInfo.email
  }, $data.userInfo.email ? {
    S: $data.emailForm.oldEmail,
    T: common_vendor.o(($event) => $data.emailForm.oldEmail = $event.detail.value, "9c")
  } : {}, {
    U: common_vendor.t($data.userInfo.email ? "新邮箱" : "邮箱"),
    V: $data.emailForm.newEmail,
    W: common_vendor.o(($event) => $data.emailForm.newEmail = $event.detail.value, "ff"),
    X: $data.emailForm.verificationCode,
    Y: common_vendor.o(($event) => $data.emailForm.verificationCode = $event.detail.value, "3e"),
    Z: common_vendor.o((...args) => $options.sendEmailVerificationCode && $options.sendEmailVerificationCode(...args), "ee"),
    aa: common_vendor.o((...args) => $options.closeEmailModal && $options.closeEmailModal(...args), "c9"),
    ab: common_vendor.t($data.userInfo.email ? "确认修改" : "确认绑定"),
    ac: common_vendor.o((...args) => $options.submitEmail && $options.submitEmail(...args), "c9"),
    ad: common_vendor.o(() => {
    }, "ff"),
    ae: common_vendor.o((...args) => $options.closeEmailModal && $options.closeEmailModal(...args), "93")
  }) : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-b48a6a9f"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/user/security.js.map
