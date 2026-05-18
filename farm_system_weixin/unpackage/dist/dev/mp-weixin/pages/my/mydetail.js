"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_config = require("../../utils/config.js");
const utils_image = require("../../utils/image.js");
const log = (...args) => {
  common_vendor.index.__f__("log", "at pages/my/mydetail.vue:164", "[MyDetail]", ...args);
};
const logError = (...args) => {
  common_vendor.index.__f__("error", "at pages/my/mydetail.vue:168", "[MyDetail Error]", ...args);
};
const _sfc_main = {
  data() {
    return {
      formData: {
        id: null,
        avatar: "",
        name: "",
        username: "",
        phone: "",
        email: "",
        sex: "不展示",
        bio: "",
        birthday: "",
        account: "",
        token: "",
        role: "USER",
        lastUsernameEditTime: ""
      },
      originalData: {},
      isSaving: false,
      showAvatarPicker: false,
      isFormValid: false,
      hasToken: false,
      isLoadingFromServer: false,
      isDataLoadedFromServer: false,
      showGenderSelector: false,
      showBirthdaySelector: false,
      showEditModal: false,
      editField: "",
      editValue: "",
      editTitle: "",
      editPlaceholder: "",
      editMaxlength: 50,
      birthdayValue: "",
      phoneCode: "",
      emailCode: "",
      phoneCountdown: 0,
      emailCountdown: 0,
      phoneTimer: null,
      emailTimer: null,
      mockPhoneCode: "",
      mockEmailCode: "",
      showPhoneCodeInput: false,
      showEmailCodeInput: false,
      nameError: "",
      originalName: "",
      nameChecking: false,
      baseUrl: utils_config.BASE_URL + "/api",
      defaultAvatar: "/static/images/default-avatar.png",
      debounceTimer: null
    };
  },
  onLoad() {
    this.loadUserInfo();
  },
  onShow() {
    common_vendor.index.$on("updateUserInfo", this.handleUserInfoUpdate);
    if (!this.isDataLoadedFromServer && !this.isLoadingFromServer) {
      this.loadUserFromServerSilently();
    }
  },
  onPullDownRefresh() {
    this.loadUserFromServerSilently();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  onHide() {
    common_vendor.index.$off("updateUserInfo", this.handleUserInfoUpdate);
  },
  onUnload() {
    if (this.phoneTimer)
      clearInterval(this.phoneTimer);
    if (this.emailTimer)
      clearInterval(this.emailTimer);
    if (this.debounceTimer)
      clearTimeout(this.debounceTimer);
  },
  computed: {
    // 性别显示文本
    genderText() {
      return this.formData.sex || "不展示";
    }
  },
  onBackPress(options) {
    if (this.hasUnsavedChanges()) {
      this.showUnsavedChangesDialog();
      return true;
    }
    return false;
  },
  methods: {
    // 返回上一页
    goBack() {
      if (this.hasUnsavedChanges()) {
        this.showUnsavedChangesDialog();
      } else {
        common_vendor.index.navigateBack();
      }
    },
    // 处理用户信息更新事件
    handleUserInfoUpdate(userInfo) {
      if (userInfo) {
        this.formData = {
          ...this.formData,
          ...userInfo
        };
      }
    },
    getAvatarUrl: utils_image.getAvatarUrl,
    // 跳转到编辑页
    goToEdit(field) {
      if (field === "username") {
        this.checkUsernameEditLimit();
        return;
      }
      switch (field) {
        case "name":
          this.editField = "name";
          this.editTitle = "修改名字";
          this.editPlaceholder = "请输入名字";
          this.editMaxlength = 20;
          this.editValue = this.formData.name || "";
          break;
        case "bio":
          this.editField = "bio";
          this.editTitle = "修改简介";
          this.editPlaceholder = "介绍喜好、个性或@你的亲友";
          this.editMaxlength = 100;
          this.editValue = this.formData.bio || "";
          break;
        case "account":
          this.editField = "account";
          this.editTitle = "修改账号";
          this.editPlaceholder = "设置账号";
          this.editMaxlength = 50;
          this.editValue = this.formData.account || "";
          break;
      }
      this.showEditModal = true;
    },
    // 检查账号修改限制
    checkUsernameEditLimit() {
      const lastEditTime = this.formData.lastUsernameEditTime;
      if (lastEditTime) {
        const lastEditDate = new Date(lastEditTime);
        const now = /* @__PURE__ */ new Date();
        const oneYearLater = new Date(lastEditDate.getTime() + 365 * 24 * 60 * 60 * 1e3);
        if (now < oneYearLater) {
          const nextEditDate = oneYearLater.toISOString().split("T")[0];
          common_vendor.index.showToast({
            title: `账号一年只能修改一次，下次可修改日期：${nextEditDate}`,
            icon: "none",
            duration: 3e3
          });
          return;
        }
      }
      this.editField = "username";
      this.editTitle = "修改账号";
      this.editPlaceholder = "请输入新账号";
      this.editMaxlength = 20;
      this.editValue = this.formData.username || "";
      this.showEditModal = true;
    },
    // 编辑输入处理
    onEditInput(e) {
      this.editValue = e.detail.value;
    },
    // 确认编辑
    confirmEdit() {
      if (this.editField === "username" && this.editValue !== this.formData.username) {
        const now = /* @__PURE__ */ new Date();
        const year = now.getFullYear();
        const month = String(now.getMonth() + 1).padStart(2, "0");
        const day = String(now.getDate()).padStart(2, "0");
        const hours = String(now.getHours()).padStart(2, "0");
        const minutes = String(now.getMinutes()).padStart(2, "0");
        const seconds = String(now.getSeconds()).padStart(2, "0");
        this.formData.lastUsernameEditTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
      }
      this.formData[this.editField] = this.editValue;
      this.closeEditModal();
    },
    // 关闭编辑弹窗
    closeEditModal() {
      this.showEditModal = false;
      this.editField = "";
      this.editValue = "";
      this.editTitle = "";
      this.editPlaceholder = "";
      this.editMaxlength = 50;
    },
    // 显示性别选择器
    showGenderPicker() {
      this.showGenderSelector = true;
    },
    // 选择性别
    selectGender(gender) {
      this.formData.sex = gender;
      this.closeGenderSelector();
    },
    // 关闭性别选择器
    closeGenderSelector() {
      this.showGenderSelector = false;
    },
    // 显示生日选择器
    showBirthdayPicker() {
      this.birthdayValue = this.formData.birthday || "";
      this.showBirthdaySelector = true;
    },
    // 生日变化
    onBirthdayChange(e) {
      this.birthdayValue = e.detail.value;
    },
    // 确认生日
    confirmBirthday() {
      this.formData.birthday = this.birthdayValue;
      this.closeBirthdaySelector();
    },
    // 关闭生日选择器
    closeBirthdaySelector() {
      this.showBirthdaySelector = false;
      this.birthdayValue = "";
    },
    loadUserInfo() {
      try {
        this.loadUserFromLocal();
        this.loadUserFromServerSilently();
      } catch (error) {
        logError("加载用户信息失败:", error);
        common_vendor.index.showToast({ title: "加载用户信息失败", icon: "none" });
      }
    },
    loadUserFromLocal() {
      const user = common_vendor.index.getStorageSync("user");
      const token = common_vendor.index.getStorageSync("token");
      log("本地用户信息:", user);
      this.hasToken = !!token;
      if (!user) {
        log("用户信息不存在");
        common_vendor.index.showToast({ title: "请先登录", icon: "none", duration: 2e3 });
        setTimeout(() => {
          common_vendor.index.switchTab({ url: "/pages/my/my" });
        }, 2e3);
        return;
      }
      this.formData = {
        id: user.id || null,
        avatar: user.avatar || "",
        name: user.name || "",
        username: user.username || "",
        phone: user.phone || "",
        email: user.email || "",
        sex: user.sex || "不展示",
        bio: user.bio || "",
        birthday: user.birthday || "",
        account: user.account || "",
        lastUsernameEditTime: user.lastUsernameEditTime || "",
        token: user.token || "",
        role: user.role || "USER"
      };
      this.originalData = JSON.parse(JSON.stringify(this.formData));
      this.originalName = user.name || "";
      this.validateForm();
    },
    async loadUserFromServerSilently() {
      var _a;
      const token = common_vendor.index.getStorageSync("token");
      if (!token || this.isLoadingFromServer)
        return;
      this.isLoadingFromServer = true;
      try {
        const responseData = await common_vendor.index.$request.get("/user/currentUser");
        this.isLoadingFromServer = false;
        if (!responseData || responseData.code !== 200 && responseData.code !== "200") {
          if ((responseData == null ? void 0 : responseData.code) === 401 || ((_a = responseData == null ? void 0 : responseData.msg) == null ? void 0 : _a.includes("Token"))) {
            log("Token认证失败");
          }
          return;
        }
        const serverUser = responseData.data;
        if (!serverUser)
          return;
        log("服务器用户数据:", serverUser);
        const updatedData = {
          id: serverUser.id || this.formData.id,
          avatar: serverUser.avatar || this.formData.avatar,
          name: serverUser.name || this.formData.name,
          username: serverUser.username || this.formData.username,
          phone: serverUser.phone || this.formData.phone,
          email: serverUser.email || this.formData.email,
          sex: serverUser.sex || this.formData.sex || "不展示",
          bio: serverUser.bio || this.formData.bio || "",
          birthday: serverUser.birthday || this.formData.birthday || "",
          account: serverUser.account || this.formData.account || "",
          lastUsernameEditTime: serverUser.lastUsernameEditTime || this.formData.lastUsernameEditTime || "",
          token: serverUser.token || this.formData.token || token,
          role: serverUser.role || this.formData.role || "USER"
        };
        this.formData = updatedData;
        this.isDataLoadedFromServer = true;
        const localUser = common_vendor.index.getStorageSync("user") || {};
        const mergedUser = { ...localUser, ...updatedData };
        common_vendor.index.setStorageSync("user", mergedUser);
        this.originalData = JSON.parse(JSON.stringify(updatedData));
        this.validateForm();
        if (this.hasDataChanged(serverUser)) {
          common_vendor.index.showToast({ title: "用户信息已同步", icon: "none", duration: 1500 });
          common_vendor.index.$emit("userInfoUpdated", mergedUser);
        }
      } catch (error) {
        this.isLoadingFromServer = false;
        log("从服务器获取用户信息失败:", error);
      }
    },
    hasDataChanged(newUser) {
      const localUser = common_vendor.index.getStorageSync("user");
      if (!localUser)
        return false;
      const compareFields = ["phone", "email", "sex", "avatar", "name"];
      for (const field of compareFields) {
        const oldValue = localUser[field] || "";
        const newValue = newUser[field] || "";
        if (oldValue !== newValue) {
          log(`字段 ${field} 变化: ${oldValue} -> ${newValue}`);
          return true;
        }
      }
      return false;
    },
    // 显示登录过期提示
    showLoginExpired() {
      common_vendor.index.showModal({
        title: "提示",
        content: "登录已过期，请重新登录",
        showCancel: false,
        confirmText: "去登录",
        success: (res) => {
          if (res.confirm) {
            this.goToLogin();
          }
        }
      });
    },
    goToLogin() {
      log("跳转到登录页");
      common_vendor.index.removeStorageSync("user");
      common_vendor.index.removeStorageSync("token");
      this.hasToken = false;
      common_vendor.index.reLaunch({
        url: "/pages/login/login?from=MyEdit&message=登录已过期，请重新登录"
      });
    },
    handleTokenExpired() {
      log("Token已过期");
      common_vendor.index.showToast({
        title: "登录已过期，请重新登录",
        icon: "none",
        duration: 2e3
      });
      setTimeout(() => {
        this.goToLogin();
      }, 1500);
    },
    chooseAvatar() {
      if (!this.hasToken) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      this.showAvatarPicker = true;
    },
    closeAvatarPicker() {
      this.showAvatarPicker = false;
    },
    chooseImage(sourceType) {
      this.closeAvatarPicker();
      common_vendor.index.chooseImage({
        count: 1,
        sizeType: ["compressed"],
        sourceType: [sourceType],
        success: (res) => {
          this.uploadAvatar(res.tempFilePaths[0]);
        },
        fail: (err) => {
          logError("选择图片失败:", err);
          if (!err.errMsg.includes("cancel")) {
            common_vendor.index.showToast({ title: "选择图片失败", icon: "none" });
          }
        }
      });
    },
    async uploadAvatar(tempFilePath) {
      common_vendor.index.showLoading({ title: "上传中...", mask: true });
      const token = common_vendor.index.getStorageSync("token");
      if (!token) {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      log("上传头像:", tempFilePath);
      common_vendor.index.uploadFile({
        url: utils_config.BASE_URL + `/api/user/uploadAvatar`,
        filePath: tempFilePath,
        name: "file",
        header: { "Authorization": `Bearer ${token}` },
        success: (uploadRes) => {
          log("上传响应:", uploadRes.statusCode);
          common_vendor.index.hideLoading();
          if (uploadRes.statusCode !== 200) {
            logError("HTTP状态码异常:", uploadRes.statusCode);
            common_vendor.index.showToast({ title: "服务器错误: " + uploadRes.statusCode, icon: "none" });
            return;
          }
          try {
            const res = JSON.parse(uploadRes.data);
            log("解析响应:", res);
            if (res.code === 200 || res.code === "200") {
              const avatarUrl = res.data;
              if (avatarUrl) {
                this.formData.avatar = avatarUrl;
                const localUser = common_vendor.index.getStorageSync("user") || {};
                const updatedUser = { ...localUser, avatar: avatarUrl };
                common_vendor.index.setStorageSync("user", updatedUser);
                common_vendor.index.showToast({ title: "头像上传成功", icon: "success", duration: 2e3 });
                common_vendor.index.$emit("userInfoUpdated", updatedUser);
              }
            } else {
              logError("业务错误:", res.msg);
              common_vendor.index.showToast({ title: res.msg || "上传失败", icon: "none" });
            }
          } catch (parseError) {
            logError("解析响应失败:", parseError);
            common_vendor.index.showToast({ title: "解析响应失败", icon: "none" });
          }
        },
        fail: (err) => {
          common_vendor.index.hideLoading();
          logError("上传失败:", err);
          common_vendor.index.showToast({ title: "上传失败: " + (err.errMsg || "网络错误"), icon: "none", duration: 3e3 });
        }
      });
    },
    onPhoneInput(e) {
      let value = e.detail.value;
      this.formData.phone = value.replace(/[^\d]/g, "");
      this.validateForm();
    },
    validateEmail() {
      const email = this.formData.email;
      if (email && !this.isValidEmail(email)) {
        common_vendor.index.showToast({ title: "请输入有效的邮箱地址", icon: "none", duration: 2e3 });
      }
      this.validateForm();
    },
    isValidEmail(email) {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      return emailRegex.test(email);
    },
    async checkName() {
      const name = this.formData.name;
      if (!name || name.trim() === "") {
        this.nameError = "名称不能为空";
        return false;
      }
      if (name === this.originalName) {
        this.nameError = "";
        return true;
      }
      if (name.length < 2 || name.length > 20) {
        this.nameError = "名称长度需在2-20个字符之间";
        return false;
      }
      this.nameChecking = true;
      try {
        const res = await common_vendor.index.$request.post("/user/checkName", {
          name,
          excludeId: this.formData.id
        });
        log("名称检查响应", res);
        if (res && res.code === "200") {
          if (res.data === true) {
            this.nameError = "";
            return true;
          } else {
            this.nameError = "该名称已被使用";
            return false;
          }
        } else {
          this.nameError = res.msg || "检查名称失败";
          return false;
        }
      } catch (error) {
        logError("检查名称失败", error);
        this.nameError = "网络错误，请重试";
        return false;
      } finally {
        this.nameChecking = false;
      }
    },
    validateForm() {
      const { name } = this.formData;
      if (!name || name.trim() === "") {
        this.isFormValid = false;
        return false;
      }
      this.isFormValid = true;
      return true;
    },
    hasUnsavedChanges() {
      const current = JSON.stringify(this.formData);
      const original = JSON.stringify(this.originalData);
      const hasChanges = current !== original;
      log("检查未保存更改:", hasChanges);
      return hasChanges;
    },
    // 显示未保存更改对话框
    showUnsavedChangesDialog() {
      common_vendor.index.showModal({
        title: "提示",
        content: "您有未保存的更改，确定要离开吗？",
        showCancel: true,
        cancelText: "继续编辑",
        confirmText: "离开",
        success: (res) => {
          if (res.confirm) {
            common_vendor.index.navigateBack();
          }
        }
      });
    },
    async saveUserInfo() {
      if (!this.hasToken) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      if (!this.validateForm()) {
        common_vendor.index.showToast({ title: "请填写正确的信息", icon: "none" });
        return;
      }
      if (this.formData.name !== this.originalName) {
        const nameValid = await this.checkName();
        if (!nameValid) {
          common_vendor.index.showToast({ title: this.nameError || "名称验证失败", icon: "none" });
          return;
        }
      }
      if (!this.hasUnsavedChanges()) {
        common_vendor.index.showToast({ title: "信息未更新", icon: "none" });
        return;
      }
      this.isSaving = true;
      try {
        const token = common_vendor.index.getStorageSync("token");
        const localUser = common_vendor.index.getStorageSync("user") || {};
        if (!token) {
          common_vendor.index.showToast({ title: "请先登录", icon: "none" });
          this.isSaving = false;
          this.hasToken = false;
          return;
        }
        const requestData = {
          id: this.formData.id || localUser.id,
          username: this.formData.username || localUser.username,
          name: this.formData.name || localUser.name,
          sex: this.formData.sex || "不展示",
          bio: this.formData.bio || "",
          birthday: this.formData.birthday || "",
          account: this.formData.account || "",
          phone: this.formData.phone || localUser.phone || "",
          email: this.formData.email || localUser.email || "",
          lastUsernameEditTime: this.formData.lastUsernameEditTime || "",
          avatar: this.formData.avatar || localUser.avatar || "",
          token: this.formData.token || localUser.token || token,
          role: this.formData.role || localUser.role || "USER"
        };
        Object.keys(requestData).forEach((key) => {
          if (requestData[key] === void 0 || requestData[key] === null) {
            requestData[key] = "";
          }
        });
        log("保存数据:", requestData);
        const response = await common_vendor.index.$request.put("/user/update", requestData);
        log("保存响应:", response);
        if (response && (response.code === 200 || response.code === "200" || response.code === "success")) {
          const updatedUser = {
            ...localUser,
            name: this.formData.name || localUser.name,
            sex: this.formData.sex || "未知",
            avatar: this.formData.avatar || localUser.avatar || "",
            id: this.formData.id || localUser.id,
            token
          };
          common_vendor.index.setStorageSync("user", updatedUser);
          this.originalData = JSON.parse(JSON.stringify(this.formData));
          this.originalName = this.formData.name;
          common_vendor.index.showToast({ title: "保存成功", icon: "success", duration: 2e3 });
          common_vendor.index.$emit("userInfoUpdated", updatedUser);
          setTimeout(() => {
            common_vendor.index.navigateBack();
          }, 1500);
        } else if (response && (response.code === 401 || response.msg === "Token无效或已过期")) {
          log("Token过期");
          this.handleTokenExpired();
        } else {
          common_vendor.index.showToast({ title: (response == null ? void 0 : response.msg) || "保存失败", icon: "none" });
        }
      } catch (error) {
        logError("保存失败:", error);
        const localUser = common_vendor.index.getStorageSync("user") || {};
        const updatedUser = {
          ...localUser,
          name: this.formData.name || localUser.name,
          sex: this.formData.sex || "不展示",
          bio: this.formData.bio || "",
          birthday: this.formData.birthday || "",
          account: this.formData.account || "",
          phone: this.formData.phone || localUser.phone || "",
          email: this.formData.email || localUser.email || "",
          lastUsernameEditTime: this.formData.lastUsernameEditTime || "",
          avatar: this.formData.avatar || localUser.avatar || ""
        };
        common_vendor.index.setStorageSync("user", updatedUser);
        this.originalData = JSON.parse(JSON.stringify(this.formData));
        common_vendor.index.showToast({ title: "网络错误，已保存到本地", icon: "none", duration: 2e3 });
        common_vendor.index.$emit("userInfoUpdated", updatedUser);
        setTimeout(() => {
          common_vendor.index.navigateBack();
        }, 1500);
      } finally {
        this.isSaving = false;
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
    a: $options.getAvatarUrl($data.formData.avatar),
    b: common_vendor.p({
      type: "camera",
      size: "24",
      color: "#ffffff"
    }),
    c: common_vendor.o((...args) => $options.chooseAvatar && $options.chooseAvatar(...args), "6c"),
    d: common_vendor.t($data.formData.name || "请输入名字"),
    e: common_vendor.p({
      type: "right",
      size: "24",
      color: "#999"
    }),
    f: common_vendor.o(($event) => $options.goToEdit("name"), "ac"),
    g: common_vendor.t($data.formData.bio || "介绍喜好、个性或@你的亲友"),
    h: common_vendor.p({
      type: "right",
      size: "24",
      color: "#999"
    }),
    i: common_vendor.o(($event) => $options.goToEdit("bio"), "9e"),
    j: common_vendor.t($options.genderText),
    k: common_vendor.p({
      type: "right",
      size: "24",
      color: "#999"
    }),
    l: common_vendor.o((...args) => $options.showGenderPicker && $options.showGenderPicker(...args), "5e"),
    m: common_vendor.t($data.formData.birthday || "生日当天会收到祝福"),
    n: common_vendor.p({
      type: "right",
      size: "24",
      color: "#999"
    }),
    o: common_vendor.o((...args) => $options.showBirthdayPicker && $options.showBirthdayPicker(...args), "d6"),
    p: common_vendor.t($data.formData.username || "设置账号"),
    q: common_vendor.p({
      type: "right",
      size: "24",
      color: "#999"
    }),
    r: common_vendor.o(($event) => $options.goToEdit("username"), "fe"),
    s: $data.showGenderSelector
  }, $data.showGenderSelector ? {
    t: common_vendor.o(($event) => $options.selectGender("男"), "65"),
    v: common_vendor.o(($event) => $options.selectGender("女"), "0f"),
    w: common_vendor.o(($event) => $options.selectGender("不展示"), "29"),
    x: common_vendor.o((...args) => $options.closeGenderSelector && $options.closeGenderSelector(...args), "ce"),
    y: common_vendor.o(() => {
    }, "4a"),
    z: common_vendor.o((...args) => $options.closeGenderSelector && $options.closeGenderSelector(...args), "6e")
  } : {}, {
    A: $data.showBirthdaySelector
  }, $data.showBirthdaySelector ? {
    B: common_vendor.t($data.birthdayValue || "请选择生日"),
    C: $data.birthdayValue,
    D: common_vendor.o((...args) => $options.onBirthdayChange && $options.onBirthdayChange(...args), "4d"),
    E: common_vendor.o((...args) => $options.closeBirthdaySelector && $options.closeBirthdaySelector(...args), "78"),
    F: common_vendor.o((...args) => $options.confirmBirthday && $options.confirmBirthday(...args), "4f"),
    G: common_vendor.o(() => {
    }, "f8"),
    H: common_vendor.o((...args) => $options.closeBirthdaySelector && $options.closeBirthdaySelector(...args), "09")
  } : {}, {
    I: $data.showEditModal
  }, $data.showEditModal ? {
    J: common_vendor.t($data.editTitle),
    K: $data.editPlaceholder,
    L: $data.editMaxlength,
    M: common_vendor.o([($event) => $data.editValue = $event.detail.value, (...args) => $options.onEditInput && $options.onEditInput(...args)], "32"),
    N: $data.editValue,
    O: common_vendor.o((...args) => $options.closeEditModal && $options.closeEditModal(...args), "c2"),
    P: common_vendor.o((...args) => $options.confirmEdit && $options.confirmEdit(...args), "31"),
    Q: common_vendor.o(() => {
    }, "ab"),
    R: common_vendor.o((...args) => $options.closeEditModal && $options.closeEditModal(...args), "5b")
  } : {}, {
    S: common_vendor.p({
      type: "save",
      size: "20",
      color: "#ffffff"
    }),
    T: !$data.hasToken
  }, !$data.hasToken ? {} : $data.isSaving ? {} : {}, {
    U: $data.isSaving,
    V: !$data.isFormValid || $data.isSaving || !$data.hasToken ? 1 : "",
    W: !$data.isFormValid || $data.isSaving || !$data.hasToken,
    X: common_vendor.o((...args) => $options.saveUserInfo && $options.saveUserInfo(...args), "71"),
    Y: $data.showAvatarPicker
  }, $data.showAvatarPicker ? {
    Z: common_vendor.p({
      type: "image",
      size: "24",
      color: "#4CD964"
    }),
    aa: common_vendor.o(($event) => $options.chooseImage("album"), "43"),
    ab: common_vendor.o((...args) => $options.closeAvatarPicker && $options.closeAvatarPicker(...args), "43"),
    ac: common_vendor.o(() => {
    }, "79"),
    ad: common_vendor.o((...args) => $options.closeAvatarPicker && $options.closeAvatarPicker(...args), "a1")
  } : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-b99dc71b"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/my/mydetail.js.map
