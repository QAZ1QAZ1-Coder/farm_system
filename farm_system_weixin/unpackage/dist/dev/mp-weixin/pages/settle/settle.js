"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_config = require("../../utils/config.js");
const utils_network = require("../../utils/network.js");
const _sfc_main = {
  data() {
    return {
      goodsList: [],
      selectedAddress: null,
      orderNo: "",
      orderTime: "",
      totalPrice: "0.00",
      paymentMethod: "alipay",
      remainingTime: 1800,
      timer: null,
      showTimeoutModal: false,
      showPayModal: false,
      showNetworkCheck: false,
      cartIds: []
    };
  },
  computed: {
    subtotal() {
      let total = 0;
      this.goodsList.forEach((item) => {
        total += parseFloat(item.price) * item.num;
      });
      return total.toFixed(2);
    }
  },
  onLoad(options) {
    common_vendor.index.__f__("log", "at pages/settle/settle.vue:244", "settle.vue onLoad options:", options);
    const user = common_vendor.index.getStorageSync("user") || {};
    if (!user.id) {
      common_vendor.index.showToast({
        title: "请先登录",
        icon: "none"
      });
      setTimeout(() => {
        common_vendor.index.redirectTo({
          url: "/pages/login/login"
        });
      }, 1500);
      return;
    }
    if (options.total) {
      this.totalPrice = options.total;
    }
    const settleGoods = common_vendor.index.getStorageSync("settle_goods");
    const settleAddress = common_vendor.index.getStorageSync("settle_address");
    const settleCartIds = common_vendor.index.getStorageSync("settle_cartIds");
    if (settleGoods) {
      try {
        this.goodsList = JSON.parse(settleGoods);
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/settle/settle.vue:272", "解析商品数据失败:", e);
        this.goodsList = [];
        common_vendor.index.showToast({ title: "商品数据异常，请返回重试", icon: "none" });
      }
      common_vendor.index.removeStorageSync("settle_goods");
    } else if (options.goodsId) {
      const goodsId = options.goodsId;
      const quantity = parseInt(options.quantity) || 1;
      common_vendor.index.__f__("log", "at pages/settle/settle.vue:280", "从首页直接购买，goodsId:", goodsId, "quantity:", quantity);
      this.loadGoodsById(goodsId, quantity);
    } else {
      this.goodsList = [];
      common_vendor.index.showToast({ title: "未获取到商品信息，请返回重试", icon: "none" });
    }
    common_vendor.index.__f__("log", "at pages/settle/settle.vue:287", "最终商品数据:", this.goodsList);
    if (settleAddress) {
      try {
        this.selectedAddress = JSON.parse(settleAddress);
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/settle/settle.vue:292", "解析地址数据失败:", e);
      }
      common_vendor.index.removeStorageSync("settle_address");
    }
    if (settleCartIds) {
      try {
        this.cartIds = JSON.parse(settleCartIds);
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/settle/settle.vue:300", "解析购物车ID失败:", e);
      }
      common_vendor.index.removeStorageSync("settle_cartIds");
    }
    this.orderNo = this.generateOrderNo();
    this.orderTime = this.formatDateTime(/* @__PURE__ */ new Date());
    this.startCountdown();
    if (!this.selectedAddress) {
      this.loadAddress();
    }
  },
  onShow() {
    this.checkAddressFromStorage();
  },
  onUnload() {
    this.clearTimer();
  },
  methods: {
    checkAddressFromStorage() {
      const selectedAddress = common_vendor.index.getStorageSync("selected_address");
      if (selectedAddress) {
        this.selectedAddress = selectedAddress;
        common_vendor.index.removeStorageSync("selected_address");
      }
    },
    async loadGoodsById(goodsId, quantity) {
      try {
        const res = await this.$request.get(`/goods/selectById/${goodsId}`);
        common_vendor.index.__f__("log", "at pages/settle/settle.vue:331", "获取商品详情响应:", res);
        if (res && res.code === "200") {
          const goodsInfo = res.data;
          this.goodsList = [
            {
              id: goodsInfo.id,
              goodsId: goodsInfo.id,
              goodsName: goodsInfo.name,
              goodsImg: goodsInfo.img,
              price: goodsInfo.price || "0",
              num: quantity
            }
          ];
          common_vendor.index.__f__("log", "at pages/settle/settle.vue:344", "获取到的商品数据:", this.goodsList);
          let total = 0;
          this.goodsList.forEach((item) => {
            total += parseFloat(item.price) * item.num;
          });
          this.totalPrice = total.toFixed(2);
        } else {
          common_vendor.index.__f__("error", "at pages/settle/settle.vue:351", "获取商品详情失败:", res == null ? void 0 : res.msg);
          this.goodsList = [];
          common_vendor.index.showToast({ title: "获取商品信息失败", icon: "none" });
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/settle/settle.vue:356", "获取商品详情失败:", err);
        this.goodsList = [];
        common_vendor.index.showToast({ title: "获取商品信息失败", icon: "none" });
      }
    },
    generateOrderNo() {
      const now = /* @__PURE__ */ new Date();
      const year = now.getFullYear();
      const month = String(now.getMonth() + 1).padStart(2, "0");
      const day = String(now.getDate()).padStart(2, "0");
      const random = Math.random().toString(36).substring(2, 10).toUpperCase();
      return `${year}${month}${day}${random}`;
    },
    formatDateTime(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");
      const hour = String(date.getHours()).padStart(2, "0");
      const minute = String(date.getMinutes()).padStart(2, "0");
      const second = String(date.getSeconds()).padStart(2, "0");
      return `${year}-${month}-${day} ${hour}:${minute}:${second}`;
    },
    formatTime(seconds) {
      const minutes = Math.floor(seconds / 60);
      const secs = seconds % 60;
      return `${String(minutes).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
    },
    startCountdown() {
      this.timer = setInterval(() => {
        if (this.remainingTime > 0) {
          this.remainingTime--;
        } else {
          this.handleTimeout();
        }
      }, 1e3);
    },
    clearTimer() {
      if (this.timer) {
        clearInterval(this.timer);
        this.timer = null;
      }
    },
    async handleTimeout() {
      this.clearTimer();
      this.showTimeoutModal = true;
    },
    async loadAddress() {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id)
        return;
      try {
        const res = await this.$request.get(`/address/selectByUserId/${user.id}`);
        if (res && res.code === "200") {
          const addressList = res.data || [];
          this.selectedAddress = addressList.find((item) => item.isDefault) || addressList[0] || null;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/settle/settle.vue:420", "加载地址失败:", error);
      }
    },
    showAddressSelect() {
      common_vendor.index.navigateTo({
        url: "/pages/address/address?from=settle"
      });
    },
    // 获取图片URL
    getImageUrl(img) {
      if (!img || img === "null" || img === "undefined")
        return "/static/images/product-default.png";
      const baseUrl = utils_config.BASE_URL + "/api/files/preview/";
      if (img.startsWith("http://") || img.startsWith("https://")) {
        if (img.includes("/files/preview/") && !img.includes("/api/files/preview/")) {
          return img.replace("/files/preview/", "/api/files/preview/");
        }
        return img;
      }
      if (img.startsWith("/api/files/preview/"))
        return utils_config.BASE_URL + img;
      if (img.startsWith("/files/preview/"))
        return utils_config.BASE_URL + "/api" + img;
      let fileName = img.replace(/^\/+/, "");
      return baseUrl + fileName;
    },
    selectPayment(method) {
      this.paymentMethod = method;
      if (method === "bank") {
        common_vendor.index.navigateTo({
          url: "/pages/bankcard/bind"
        });
      }
    },
    async confirmPay() {
      if (!this.paymentMethod) {
        common_vendor.index.showToast({ title: "请选择支付方式", icon: "none" });
        return;
      }
      if (!this.selectedAddress) {
        common_vendor.index.showToast({ title: "请选择收货地址", icon: "none" });
        return;
      }
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      common_vendor.index.__f__("log", "at pages/settle/settle.vue:472", "=== 开始支付流程 ===");
      common_vendor.index.__f__("log", "at pages/settle/settle.vue:473", "用户信息:", user);
      common_vendor.index.__f__("log", "at pages/settle/settle.vue:474", "支付方式:", this.paymentMethod);
      common_vendor.index.__f__("log", "at pages/settle/settle.vue:475", "收货地址:", this.selectedAddress);
      common_vendor.index.__f__("log", "at pages/settle/settle.vue:476", "商品列表:", this.goodsList);
      common_vendor.index.showLoading({ title: "支付中...", mask: true });
      const orderItems = this.goodsList.map((item) => ({
        goodsId: item.goodsId,
        num: item.num,
        price: item.price,
        total: (parseFloat(item.price) * item.num).toFixed(2)
      }));
      const orderData = {
        userId: user.id,
        addressId: this.selectedAddress.id,
        totalPrice: parseFloat(this.totalPrice),
        orderItemList: orderItems,
        cartIds: this.cartIds,
        orderNo: this.orderNo,
        paymentMethod: this.paymentMethod
      };
      common_vendor.index.__f__("log", "at pages/settle/settle.vue:497", "订单数据:", orderData);
      try {
        let res;
        common_vendor.index.__f__("log", "at pages/settle/settle.vue:501", "准备创建订单...");
        if (this.cartIds && this.cartIds.length > 0) {
          common_vendor.index.__f__("log", "at pages/settle/settle.vue:504", "调用接口: /orders/addFromCart");
          res = await this.$request.post("/orders/addFromCart", orderData, { timeout: 3e4 });
        } else {
          common_vendor.index.__f__("log", "at pages/settle/settle.vue:507", "调用接口: /orders/addFromDirect");
          res = await this.$request.post("/orders/addFromDirect", orderData, { timeout: 3e4 });
        }
        common_vendor.index.__f__("log", "at pages/settle/settle.vue:511", "创建订单响应:", res);
        if (res && res.code === "200") {
          common_vendor.index.__f__("log", "at pages/settle/settle.vue:514", "订单创建成功，准备支付...");
          const payRes = await this.$request.post("/orders/pay", {
            orderNo: this.orderNo,
            paymentMethod: this.paymentMethod
          }, { timeout: 6e4 });
          common_vendor.index.__f__("log", "at pages/settle/settle.vue:521", "支付响应:", payRes);
          if (payRes && payRes.code === "200") {
            this.clearTimer();
            common_vendor.index.hideLoading();
            this.showPayModal = true;
            common_vendor.index.__f__("log", "at pages/settle/settle.vue:527", "支付成功！");
          } else {
            common_vendor.index.hideLoading();
            const errorMsg = (payRes == null ? void 0 : payRes.msg) || "支付失败";
            common_vendor.index.__f__("error", "at pages/settle/settle.vue:531", "支付失败:", errorMsg, payRes);
            common_vendor.index.showToast({
              title: errorMsg,
              icon: "none",
              duration: 3e3
            });
          }
        } else {
          common_vendor.index.hideLoading();
          const errorMsg = (res == null ? void 0 : res.msg) || "下单失败";
          common_vendor.index.__f__("error", "at pages/settle/settle.vue:541", "下单失败:", errorMsg, res);
          common_vendor.index.showToast({
            title: errorMsg,
            icon: "none",
            duration: 3e3
          });
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/settle/settle.vue:550", "=== 支付流程异常 ===");
        common_vendor.index.__f__("error", "at pages/settle/settle.vue:551", "错误对象:", error);
        common_vendor.index.__f__("error", "at pages/settle/settle.vue:552", "错误信息:", error.message || error.errMsg || error);
        common_vendor.index.__f__("error", "at pages/settle/settle.vue:553", "错误详情:", JSON.stringify(error));
        let showErrorMsg = "下单失败";
        if (error.errMsg) {
          if (error.errMsg.includes("timeout")) {
            showErrorMsg = "请求超时，请检查网络后重试";
          } else if (error.errMsg.includes("fail")) {
            showErrorMsg = "网络连接失败，请检查网络设置";
          } else if (error.errMsg.includes("401") || error.errMsg.includes("403")) {
            showErrorMsg = "登录已过期，请重新登录";
          } else if (error.statusCode >= 500) {
            showErrorMsg = "服务器繁忙，请稍后重试";
          } else {
            showErrorMsg = `请求失败: ${error.errMsg}`;
          }
        } else if (error.message) {
          showErrorMsg = error.message;
        }
        common_vendor.index.__f__("error", "at pages/settle/settle.vue:573", "显示错误信息:", showErrorMsg);
        common_vendor.index.showToast({
          title: showErrorMsg,
          icon: "none",
          duration: 3e3
        });
        if (error.errMsg && (error.errMsg.includes("fail") || error.errMsg.includes("timeout"))) {
          setTimeout(() => {
            this.showNetworkCheck = true;
            common_vendor.index.__f__("log", "at pages/settle/settle.vue:584", "已显示网络诊断按钮");
            common_vendor.index.showToast({
              title: '如仍无法支付，可点击"网络诊断"',
              icon: "none",
              duration: 2e3
            });
          }, 3500);
        }
      }
    },
    goBack() {
      this.showTimeoutModal = false;
      common_vendor.index.navigateBack();
    },
    goToOrders() {
      this.showPayModal = false;
      common_vendor.index.setStorageSync("paySuccessOrderNo", this.orderNo);
      common_vendor.index.setStorageSync("paySuccessTime", (/* @__PURE__ */ new Date()).getTime());
      common_vendor.index.switchTab({
        url: "/pages/my/my"
      });
    },
    goToHome() {
      this.showPayModal = false;
      common_vendor.index.switchTab({
        url: "/pages/index/index"
      });
    },
    async checkNetwork() {
      common_vendor.index.__f__("log", "at pages/settle/settle.vue:621", "用户点击网络诊断");
      await utils_network.showNetworkDiagnosis();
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
    a: common_vendor.p({
      type: "location-filled",
      size: "20",
      color: "#0f5238"
    }),
    b: common_vendor.o((...args) => $options.showAddressSelect && $options.showAddressSelect(...args), "34"),
    c: $data.selectedAddress
  }, $data.selectedAddress ? common_vendor.e({
    d: $data.selectedAddress.isDefault
  }, $data.selectedAddress.isDefault ? {} : {}, {
    e: common_vendor.t($data.selectedAddress.consignee),
    f: common_vendor.t($data.selectedAddress.province),
    g: common_vendor.t($data.selectedAddress.city),
    h: common_vendor.t($data.selectedAddress.district),
    i: common_vendor.t($data.selectedAddress.detail),
    j: common_vendor.t($data.selectedAddress.phone)
  }) : {
    k: common_vendor.p({
      type: "location",
      size: "40",
      color: "#c7c7c7"
    }),
    l: common_vendor.o((...args) => $options.showAddressSelect && $options.showAddressSelect(...args), "c5")
  }, {
    m: common_vendor.p({
      type: "wallet-filled",
      size: "20",
      color: "#723800"
    }),
    n: common_vendor.p({
      type: "wallet",
      size: "20",
      color: "#0f5238"
    }),
    o: $data.paymentMethod === "alipay"
  }, $data.paymentMethod === "alipay" ? {} : {}, {
    p: $data.paymentMethod === "alipay" ? 1 : "",
    q: common_vendor.o(($event) => $options.selectPayment("alipay"), "28"),
    r: common_vendor.p({
      type: "chatbubble-filled",
      size: "20",
      color: "#07C160"
    }),
    s: $data.paymentMethod === "wechat"
  }, $data.paymentMethod === "wechat" ? {} : {}, {
    t: $data.paymentMethod === "wechat" ? 1 : "",
    v: common_vendor.o(($event) => $options.selectPayment("wechat"), "24"),
    w: common_vendor.p({
      type: "creditcard",
      size: "20",
      color: "#723800"
    }),
    x: $data.paymentMethod === "bank"
  }, $data.paymentMethod === "bank" ? {} : {}, {
    y: $data.paymentMethod === "bank" ? 1 : "",
    z: common_vendor.o(($event) => $options.selectPayment("bank"), "e6"),
    A: common_vendor.f($data.goodsList, (item, index, i0) => {
      return common_vendor.e({
        a: $options.getImageUrl(item.goodsImg),
        b: common_vendor.t(item.goodsName),
        c: item.goodsSpecials
      }, item.goodsSpecials ? {
        d: common_vendor.t(item.goodsSpecials)
      } : {}, {
        e: common_vendor.t(item.price),
        f: item.id
      });
    }),
    B: common_vendor.t($options.subtotal),
    C: common_vendor.t($data.totalPrice),
    D: common_vendor.p({
      type: "arrow-right",
      size: "16",
      color: "#ffffff"
    }),
    E: common_vendor.o((...args) => $options.confirmPay && $options.confirmPay(...args), "0b"),
    F: $data.showNetworkCheck
  }, $data.showNetworkCheck ? {
    G: common_vendor.p({
      type: "info",
      size: "14",
      color: "#666"
    }),
    H: common_vendor.o((...args) => $options.checkNetwork && $options.checkNetwork(...args), "2d")
  } : {}, {
    I: common_vendor.p({
      type: "locked",
      size: "12",
      color: "#707973"
    }),
    J: common_vendor.p({
      type: "shop",
      size: "20",
      color: "#7a5649"
    }),
    K: $data.showTimeoutModal
  }, $data.showTimeoutModal ? {
    L: common_vendor.p({
      type: "info-filled",
      size: "60",
      color: "#e07a5f"
    }),
    M: common_vendor.o((...args) => $options.goBack && $options.goBack(...args), "76")
  } : {}, {
    N: $data.showPayModal
  }, $data.showPayModal ? {
    O: common_vendor.p({
      type: "checkmarkempty",
      size: "60",
      color: "#ffffff"
    }),
    P: common_vendor.p({
      type: "shop-filled",
      size: "24",
      color: "#723800"
    }),
    Q: common_vendor.t($data.orderNo || "生成中..."),
    R: common_vendor.t($data.totalPrice || "0.00"),
    S: common_vendor.o((...args) => $options.goToOrders && $options.goToOrders(...args), "ee"),
    T: common_vendor.o((...args) => $options.goToHome && $options.goToHome(...args), "70")
  } : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-5f53db61"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/settle/settle.js.map
