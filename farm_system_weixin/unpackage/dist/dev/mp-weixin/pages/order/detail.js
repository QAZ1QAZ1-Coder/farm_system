"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      orderId: "",
      orderInfo: {},
      orderItems: [],
      orderLogs: [],
      showRefundModal: false,
      refundReasons: [
        "不想要了",
        "商品信息描述不符",
        "商品质量问题",
        "商品损坏/少件",
        "发货太慢",
        "快递一直未送达",
        "其他原因"
      ],
      refundForm: {
        id: null,
        totalPrice: "0.00",
        paymentMethod: "",
        refundReason: "",
        refundDetail: ""
      }
    };
  },
  onLoad(options) {
    this.orderId = options.id;
    this.loadOrderDetail();
  },
  onShow() {
    if (this.orderId) {
      this.loadOrderDetail();
    }
    const selectedAddress = common_vendor.index.getStorageSync("selected_address");
    const fromPage = common_vendor.index.getStorageSync("from_page");
    if (selectedAddress && fromPage === "order_detail") {
      common_vendor.index.removeStorageSync("selected_address");
      common_vendor.index.removeStorageSync("from_page");
      this.loadOrderDetail();
    }
  },
  methods: {
    async loadOrderDetail() {
      if (!this.orderId)
        return;
      try {
        const res = await this.$request.get(`/orders/selectById/${this.orderId}`);
        if (res && res.code === "200") {
          this.orderInfo = res.data || {};
          common_vendor.index.__f__("log", "at pages/order/detail.vue:334", "订单详情数据:", this.orderInfo);
          await this.loadOrderItems();
          await this.loadAddressInfo();
          this.loadOrderLogs();
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/order/detail.vue:342", "加载订单详情失败:", error);
        common_vendor.index.showToast({ title: "加载失败", icon: "none" });
      }
    },
    async loadOrderItems() {
      if (!this.orderInfo.orderNo) {
        common_vendor.index.__f__("warn", "at pages/order/detail.vue:349", "订单号不存在，使用当前订单信息");
        this.orderItems = [this.orderInfo];
        return;
      }
      try {
        common_vendor.index.__f__("log", "at pages/order/detail.vue:355", "加载订单商品, orderNo:", this.orderInfo.orderNo);
        const res = await this.$request.get("/orders/selectAll", {
          orderNo: this.orderInfo.orderNo
        });
        common_vendor.index.__f__("log", "at pages/order/detail.vue:359", "订单商品响应:", res);
        if (res && res.code === "200") {
          const items = res.data || [];
          common_vendor.index.__f__("log", "at pages/order/detail.vue:362", "订单商品列表:", items);
          if (items.length > 0) {
            this.orderItems = items.map((item) => ({
              ...item,
              goodsId: item.goodsId || item.goods_id,
              goodsName: item.goodsName || item.goods_name || "未知商品",
              goodsImg: item.goodsImg || item.goods_img || "",
              price: item.price || item.totalAmount || item.total_amount || 0,
              num: item.num || 1,
              specials: item.specials || ""
            }));
          } else {
            this.orderItems = [{
              ...this.orderInfo,
              goodsId: this.orderInfo.goodsId || this.orderInfo.goods_id,
              goodsName: this.orderInfo.goodsName || this.orderInfo.goods_name || "未知商品",
              goodsImg: this.orderInfo.goodsImg || this.orderInfo.goods_img || "",
              price: this.orderInfo.price || this.orderInfo.totalAmount || this.orderInfo.total_amount || 0,
              num: this.orderInfo.num || 1
            }];
          }
        } else {
          this.orderItems = [{
            ...this.orderInfo,
            goodsId: this.orderInfo.goodsId || this.orderInfo.goods_id,
            goodsName: this.orderInfo.goodsName || this.orderInfo.goods_name || "未知商品",
            goodsImg: this.orderInfo.goodsImg || this.orderInfo.goods_img || "",
            price: this.orderInfo.price || this.orderInfo.totalAmount || this.orderInfo.total_amount || 0,
            num: this.orderInfo.num || 1
          }];
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/order/detail.vue:394", "加载订单商品失败:", error);
        this.orderItems = [{
          ...this.orderInfo,
          goodsId: this.orderInfo.goodsId || this.orderInfo.goods_id,
          goodsName: this.orderInfo.goodsName || this.orderInfo.goods_name || "未知商品",
          goodsImg: this.orderInfo.goodsImg || this.orderInfo.goods_img || "",
          price: this.orderInfo.price || this.orderInfo.totalAmount || this.orderInfo.total_amount || 0,
          num: this.orderInfo.num || 1
        }];
      }
    },
    async loadAddressInfo() {
      const addressId = this.orderInfo.addressId || this.orderInfo.address_id;
      if (!addressId) {
        common_vendor.index.__f__("log", "at pages/order/detail.vue:410", "订单中没有地址ID");
        return;
      }
      try {
        const res = await this.$request.get(`/address/selectById/${addressId}`);
        if (res && res.code === "200") {
          this.orderInfo.addressInfo = res.data || {};
          common_vendor.index.__f__("log", "at pages/order/detail.vue:419", "加载地址信息成功:", this.orderInfo.addressInfo);
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/order/detail.vue:422", "加载地址信息失败:", error);
      }
    },
    loadOrderLogs() {
      common_vendor.index.__f__("log", "at pages/order/detail.vue:428", "订单日志接口不存在，跳过加载");
      this.orderLogs = [];
    },
    getStatusCardClass() {
      switch (this.orderInfo.status) {
        case "待支付":
          return "status-pending";
        case "待发货":
          return "status-processing";
        case "已发货":
          return "status-shipped";
        case "已完成":
          return "status-completed";
        case "已取消":
          return "status-cancelled";
        case "已退款":
          return "status-refunded";
        default:
          return "status-pending";
      }
    },
    getStatusIcon() {
      switch (this.orderInfo.status) {
        case "待支付":
          return "clock";
        case "待发货":
          return "box";
        case "已发货":
          return "paperplane";
        case "已完成":
          return "checkmarkempty";
        case "已取消":
          return "closeempty";
        case "已退款":
          return "refreshempty";
        default:
          return "info";
      }
    },
    getStatusTitle() {
      if (this.orderInfo.refundStatus && this.orderInfo.refundStatus !== "已拒绝") {
        return this.orderInfo.refundStatus;
      }
      switch (this.orderInfo.status) {
        case "待支付":
          return "等待付款";
        case "待发货":
          return "待发货";
        case "已发货":
          return "待收货";
        case "已完成":
          return "待评价";
        case "已取消":
          return "已取消";
        case "已退款":
          return "已退款";
        default:
          return this.orderInfo.status;
      }
    },
    getStatusDesc() {
      switch (this.orderInfo.status) {
        case "待支付":
          return "请在30分钟内完成支付，超时订单将自动取消";
        case "待发货":
          return "商家正在准备您的商品，请耐心等待";
        case "已发货":
          return "感谢您在 Terra & Vine 购物，您的包裹已妥投。";
        case "已完成":
          return "订单已完成，期待您的评价";
        case "已取消":
          return "订单已取消，商品库存已恢复";
        case "已退款":
          return "退款已原路返回，请注意查收";
        default:
          return "";
      }
    },
    getConsignee() {
      const address = this.orderInfo.addressInfo || this.orderInfo.address || this.orderInfo.address_id;
      return (address == null ? void 0 : address.consignee) || (address == null ? void 0 : address.name) || "未知";
    },
    getPhone() {
      const address = this.orderInfo.addressInfo || this.orderInfo.address || this.orderInfo.address_id;
      return (address == null ? void 0 : address.phone) || (address == null ? void 0 : address.mobile) || "";
    },
    maskPhone(phone) {
      if (!phone || phone.length < 11)
        return phone;
      return phone.substring(0, 3) + "****" + phone.substring(7);
    },
    getAddressDetail() {
      const address = this.orderInfo.addressInfo || this.orderInfo.address || this.orderInfo.address_id;
      if (!address)
        return "到达购买地址";
      return `${address.province || ""}${address.city || ""}${address.district || ""}${address.detail || ""}${address.address || ""}`;
    },
    // 物流信息相关方法
    showLogisticsInfo() {
      return this.orderInfo.status === "已发货" || this.orderInfo.status === "已完成" || this.orderInfo.status === "已退款" || this.orderInfo.refundStatus && this.orderInfo.refundStatus !== "已拒绝";
    },
    getLogisticsText() {
      var _a;
      if (this.orderInfo.refundStatus && this.orderInfo.refundStatus !== "已拒绝") {
        return `退款申请已${this.orderInfo.refundStatus}`;
      }
      if (this.orderInfo.status === "已退款") {
        return "退款已处理完成，款项将原路返回";
      }
      if (this.orderInfo.status === "已完成") {
        return "包裹已送达，感谢您的购买";
      }
      if (this.orderInfo.status === "已发货") {
        return "包裹已到达：" + (((_a = this.orderInfo.logisticsInfo) == null ? void 0 : _a.location) || "配送中心");
      }
      return "";
    },
    getLogisticsTime() {
      if (this.orderInfo.time) {
        return this.formatTime(this.orderInfo.time);
      }
      return this.formatTime(/* @__PURE__ */ new Date());
    },
    isDefaultAddress() {
      var _a;
      return ((_a = this.orderInfo.addressInfo) == null ? void 0 : _a.isDefault) || false;
    },
    formatPrice(price) {
      if (!price)
        return "0.00";
      return parseFloat(price).toFixed(2);
    },
    formatTime(time) {
      if (!time)
        return "";
      const date = new Date(time);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");
      const hour = String(date.getHours()).padStart(2, "0");
      const minute = String(date.getMinutes()).padStart(2, "0");
      const second = String(date.getSeconds()).padStart(2, "0");
      return `${year}-${month}-${day} ${hour}:${minute}:${second}`;
    },
    getPaymentMethodName(method) {
      const map = {
        "wechat": "微信支付",
        "alipay": "支付宝",
        "balance": "余额支付",
        "bank": "银行卡"
      };
      return map[method] || "在线支付";
    },
    calculateGoodsTotal() {
      common_vendor.index.__f__("log", "at pages/order/detail.vue:570", "calculateGoodsTotal - orderInfo:", this.orderInfo);
      common_vendor.index.__f__("log", "at pages/order/detail.vue:571", "calculateGoodsTotal - orderItems:", this.orderItems);
      if (this.orderInfo && this.orderInfo.totalAmount) {
        const amount = parseFloat(this.orderInfo.totalAmount);
        if (!isNaN(amount) && amount > 0) {
          common_vendor.index.__f__("log", "at pages/order/detail.vue:576", "使用 totalAmount:", amount);
          return amount.toFixed(2);
        }
      }
      if (this.orderInfo && this.orderInfo.totalPrice) {
        const price = parseFloat(this.orderInfo.totalPrice);
        if (!isNaN(price) && price > 0) {
          common_vendor.index.__f__("log", "at pages/order/detail.vue:583", "使用 totalPrice:", price);
          return price.toFixed(2);
        }
      }
      if (this.orderInfo && this.orderInfo.total) {
        const total = parseFloat(this.orderInfo.total);
        if (!isNaN(total) && total > 0) {
          common_vendor.index.__f__("log", "at pages/order/detail.vue:590", "使用 total:", total);
          return total.toFixed(2);
        }
      }
      let calculatedTotal = 0;
      if (this.orderItems && this.orderItems.length > 0) {
        this.orderItems.forEach((item) => {
          const itemPrice = parseFloat(item.price) || 0;
          const itemNum = parseInt(item.num) || 1;
          calculatedTotal += itemPrice * itemNum;
          common_vendor.index.__f__("log", "at pages/order/detail.vue:601", "商品计算:", item.goodsName, "价格:", itemPrice, "数量:", itemNum);
        });
      }
      common_vendor.index.__f__("log", "at pages/order/detail.vue:605", "最终计算结果:", calculatedTotal);
      return calculatedTotal.toFixed(2);
    },
    calculateActualPay() {
      const total = parseFloat(this.calculateGoodsTotal()) || 0;
      const discount = parseFloat(this.orderInfo.discount) || 0;
      return (total - discount).toFixed(2);
    },
    totalItemsNum() {
      return this.orderItems.reduce((sum, item) => sum + (parseInt(item.num) || 1), 0);
    },
    goBack() {
      common_vendor.index.navigateBack();
    },
    shareOrder() {
      common_vendor.index.showToast({ title: "分享功能开发中", icon: "none" });
    },
    copyOrderNo() {
      common_vendor.index.setClipboardData({
        data: this.orderInfo.orderNo || "",
        success: () => {
          common_vendor.index.showToast({ title: "已复制", icon: "success" });
        }
      });
    },
    goToGoodsDetail(goodsId) {
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${goodsId}`
      });
    },
    handlePay() {
      common_vendor.index.navigateTo({
        url: `/pages/settle/settle?orderId=${this.orderInfo.id}`
      });
    },
    handleCancel() {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定取消该订单吗？",
        success: (res) => {
          if (res.confirm) {
            this.$request.put("/orders/cancel/" + this.orderInfo.id).then((res2) => {
              if (res2 && res2.code === "200") {
                common_vendor.index.showToast({ title: "取消成功", icon: "success" });
                this.loadOrderDetail();
              } else {
                common_vendor.index.showToast({ title: res2.msg || "取消失败", icon: "none" });
              }
            });
          }
        }
      });
    },
    handleConfirmReceipt() {
      common_vendor.index.showModal({
        title: "提示",
        content: "确认已收到商品吗？",
        success: (res) => {
          if (res.confirm) {
            this.$request.put("/orders/confirmReceipt/" + this.orderInfo.id).then((res2) => {
              if (res2 && res2.code === "200") {
                common_vendor.index.showToast({ title: "确认成功", icon: "success" });
                this.loadOrderDetail();
              } else {
                common_vendor.index.showToast({ title: res2.msg || "确认失败", icon: "none" });
              }
            });
          }
        }
      });
    },
    goToComment() {
      const goodsInfo = {
        goodsId: this.orderInfo.goodsId,
        goodsName: encodeURIComponent(this.orderInfo.goodsName),
        goodsImg: encodeURIComponent(this.orderInfo.goodsImg || ""),
        price: this.orderInfo.price,
        orderId: this.orderInfo.id
      };
      common_vendor.index.navigateTo({
        url: `/pages/comment/publish?goodsId=${goodsInfo.goodsId}&goodsName=${goodsInfo.goodsName}&goodsImg=${goodsInfo.goodsImg}&price=${goodsInfo.price}&orderId=${goodsInfo.orderId}`
      });
    },
    handleBuyAgain() {
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${this.orderInfo.goodsId}`
      });
    },
    handleDelete() {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定删除该订单吗？删除后仅从您的列表中移除，商家仍可查看订单数据",
        success: (res) => {
          if (res.confirm) {
            this.$request.delete(`/orders/delete/${this.orderInfo.id}`).then((res2) => {
              if (res2 && res2.code === "200") {
                common_vendor.index.showToast({ title: "已删除", icon: "success" });
                setTimeout(() => {
                  common_vendor.index.navigateBack();
                }, 1e3);
              } else {
                common_vendor.index.showToast({ title: res2.msg || "删除失败", icon: "none" });
              }
            });
          }
        }
      });
    },
    contactService() {
      common_vendor.index.showToast({ title: "客服功能开发中", icon: "none" });
    },
    showAddressSelect() {
      common_vendor.index.navigateTo({
        url: "/pages/address/address?from=order_detail&orderId=" + this.orderId
      });
    },
    viewLogistics() {
      common_vendor.index.showToast({ title: "查看物流功能开发中", icon: "none" });
    },
    openRefundModal() {
      this.refundForm = {
        id: this.orderInfo.id,
        totalPrice: this.calculateGoodsTotal(),
        paymentMethod: this.orderInfo.paymentMethod || "wechat",
        refundReason: "",
        refundDetail: ""
      };
      this.showRefundModal = true;
    },
    closeRefundModal() {
      this.showRefundModal = false;
    },
    selectRefundReason(reason) {
      this.refundForm.refundReason = reason;
    },
    submitRefund() {
      if (!this.refundForm.refundReason) {
        common_vendor.index.showToast({ title: "请选择退款原因", icon: "none" });
        return;
      }
      this.$request.post("/orders/applyRefund", this.refundForm).then((res) => {
        if (res && res.code === "200") {
          common_vendor.index.showToast({ title: "申请已提交", icon: "success" });
          this.closeRefundModal();
          this.loadOrderDetail();
        } else {
          common_vendor.index.showToast({ title: res.msg || "申请失败", icon: "none" });
        }
      });
    },
    getImageUrl: utils_image.getImageUrl,
    cancelRefund() {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定取消退款申请吗？",
        success: (res) => {
          if (res.confirm) {
            this.$request.put("/orders/cancelRefund/" + this.orderInfo.id).then((res2) => {
              if (res2 && res2.code === "200") {
                common_vendor.index.showToast({ title: "已取消", icon: "success" });
                this.loadOrderDetail();
              } else {
                common_vendor.index.showToast({ title: res2.msg || "取消失败", icon: "none" });
              }
            }).catch((error) => {
              common_vendor.index.__f__("error", "at pages/order/detail.vue:792", "取消退款失败:", error);
              common_vendor.index.showToast({ title: "取消退款失败", icon: "none" });
            });
          }
        }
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
    a: common_vendor.p({
      type: $options.getStatusIcon(),
      size: "32",
      color: "#ffffff"
    }),
    b: common_vendor.t($options.getStatusTitle()),
    c: common_vendor.t($options.getStatusDesc()),
    d: $data.orderInfo.status === "已发货" || $data.orderInfo.status === "已完成"
  }, $data.orderInfo.status === "已发货" || $data.orderInfo.status === "已完成" ? common_vendor.e({
    e: $data.orderInfo.status === "已发货"
  }, $data.orderInfo.status === "已发货" ? {
    f: common_vendor.p({
      type: "paperplane",
      size: "16",
      color: "#ffffff"
    }),
    g: common_vendor.o((...args) => $options.viewLogistics && $options.viewLogistics(...args), "af")
  } : {}, {
    h: $data.orderInfo.status === "已完成"
  }, $data.orderInfo.status === "已完成" ? {
    i: common_vendor.o((...args) => $options.goToComment && $options.goToComment(...args), "75")
  } : {}) : {}, {
    j: common_vendor.n($options.getStatusCardClass()),
    k: common_vendor.p({
      type: "location-filled",
      size: "20",
      color: "#0f5238"
    }),
    l: $data.orderInfo.status === "待发货"
  }, $data.orderInfo.status === "待发货" ? {
    m: common_vendor.o((...args) => $options.showAddressSelect && $options.showAddressSelect(...args), "4a")
  } : {}, {
    n: $data.orderInfo.addressInfo
  }, $data.orderInfo.addressInfo ? {
    o: common_vendor.t($options.getConsignee()),
    p: common_vendor.t($options.maskPhone($options.getPhone())),
    q: common_vendor.t($options.getAddressDetail())
  } : {}, {
    r: common_vendor.p({
      type: "list",
      size: "20",
      color: "#0f5238"
    }),
    s: common_vendor.t($options.totalItemsNum()),
    t: $options.showLogisticsInfo()
  }, $options.showLogisticsInfo() ? {
    v: common_vendor.p({
      type: "location",
      size: "20",
      color: "#0f5238"
    }),
    w: common_vendor.t($options.getLogisticsText()),
    x: common_vendor.t($options.getLogisticsTime())
  } : {}, {
    y: common_vendor.f($data.orderItems, (item, index, i0) => {
      return common_vendor.e({
        a: $options.getImageUrl(item.goodsImg),
        b: common_vendor.t(item.goodsName || "未知商品"),
        c: item.specials
      }, item.specials ? {
        d: common_vendor.t(item.specials)
      } : {}, {
        e: common_vendor.t($options.formatPrice(item.price)),
        f: common_vendor.t(item.num || 1),
        g: item.id,
        h: common_vendor.o(($event) => $options.goToGoodsDetail(item.goodsId), item.id)
      });
    }),
    z: common_vendor.p({
      type: "info-filled",
      size: "20",
      color: "#0f5238"
    }),
    A: common_vendor.t($data.orderInfo.orderNo || "未知"),
    B: common_vendor.o($options.copyOrderNo, "21"),
    C: common_vendor.p({
      type: "copy",
      size: "16",
      color: "#707973"
    }),
    D: common_vendor.t($options.formatTime($data.orderInfo.time)),
    E: common_vendor.t($options.getPaymentMethodName($data.orderInfo.paymentMethod)),
    F: common_vendor.t($options.formatPrice($options.calculateGoodsTotal())),
    G: $data.orderInfo.discount && $data.orderInfo.discount > 0
  }, $data.orderInfo.discount && $data.orderInfo.discount > 0 ? {
    H: common_vendor.t($options.formatPrice($data.orderInfo.discount))
  } : {}, {
    I: common_vendor.t($options.formatPrice($options.calculateActualPay())),
    J: $data.orderInfo.status === "待支付"
  }, $data.orderInfo.status === "待支付" ? {
    K: common_vendor.o((...args) => $options.handleCancel && $options.handleCancel(...args), "10"),
    L: common_vendor.t($options.formatPrice($options.calculateGoodsTotal())),
    M: common_vendor.o((...args) => $options.handlePay && $options.handlePay(...args), "2a")
  } : {}, {
    N: $data.orderInfo.status === "待发货"
  }, $data.orderInfo.status === "待发货" ? common_vendor.e({
    O: $data.orderInfo.refundStatus !== "待审核"
  }, $data.orderInfo.refundStatus !== "待审核" ? {
    P: common_vendor.o((...args) => $options.openRefundModal && $options.openRefundModal(...args), "f4")
  } : {}, {
    Q: $data.orderInfo.refundStatus === "待审核"
  }, $data.orderInfo.refundStatus === "待审核" ? {
    R: common_vendor.o((...args) => $options.cancelRefund && $options.cancelRefund(...args), "e8")
  } : {}, {
    S: common_vendor.o((...args) => $options.contactService && $options.contactService(...args), "5e")
  }) : {}, {
    T: $data.orderInfo.status === "已发货"
  }, $data.orderInfo.status === "已发货" ? {
    U: common_vendor.o((...args) => $options.viewLogistics && $options.viewLogistics(...args), "73"),
    V: common_vendor.o((...args) => $options.handleConfirmReceipt && $options.handleConfirmReceipt(...args), "70")
  } : {}, {
    W: $data.orderInfo.status === "已完成"
  }, $data.orderInfo.status === "已完成" ? common_vendor.e({
    X: !$data.orderInfo.refundStatus || $data.orderInfo.refundStatus === "已拒绝"
  }, !$data.orderInfo.refundStatus || $data.orderInfo.refundStatus === "已拒绝" ? {
    Y: common_vendor.o((...args) => $options.openRefundModal && $options.openRefundModal(...args), "9a")
  } : {}, {
    Z: $data.orderInfo.refundStatus === "待审核"
  }, $data.orderInfo.refundStatus === "待审核" ? {
    aa: common_vendor.o((...args) => $options.cancelRefund && $options.cancelRefund(...args), "d0")
  } : {}, {
    ab: common_vendor.o((...args) => $options.goToComment && $options.goToComment(...args), "d8")
  }) : {}, {
    ac: $data.orderInfo.status === "已取消"
  }, $data.orderInfo.status === "已取消" ? {
    ad: common_vendor.o((...args) => $options.handleDelete && $options.handleDelete(...args), "b4"),
    ae: common_vendor.o((...args) => $options.handleBuyAgain && $options.handleBuyAgain(...args), "b0")
  } : {}, {
    af: $data.orderInfo.status === "已退款"
  }, $data.orderInfo.status === "已退款" ? {
    ag: common_vendor.o((...args) => $options.handleBuyAgain && $options.handleBuyAgain(...args), "20"),
    ah: common_vendor.o((...args) => $options.contactService && $options.contactService(...args), "e1")
  } : {}, {
    ai: $data.showRefundModal
  }, $data.showRefundModal ? common_vendor.e({
    aj: common_vendor.p({
      type: "close",
      size: "20",
      color: "#707973"
    }),
    ak: common_vendor.o((...args) => $options.closeRefundModal && $options.closeRefundModal(...args), "55"),
    al: common_vendor.t($data.refundForm.totalPrice),
    am: common_vendor.t($options.getPaymentMethodName($data.refundForm.paymentMethod)),
    an: common_vendor.f($data.refundReasons, (reason, index, i0) => {
      return common_vendor.e({
        a: $data.refundForm.refundReason === reason
      }, $data.refundForm.refundReason === reason ? {} : {}, {
        b: common_vendor.t(reason),
        c: $data.refundForm.refundReason === reason ? 1 : "",
        d: index,
        e: common_vendor.o(($event) => $options.selectRefundReason(reason), index)
      });
    }),
    ao: $data.refundForm.refundReason === "其他原因"
  }, $data.refundForm.refundReason === "其他原因" ? {
    ap: $data.refundForm.refundDetail,
    aq: common_vendor.o(($event) => $data.refundForm.refundDetail = $event.detail.value, "6b")
  } : {}, {
    ar: common_vendor.o((...args) => $options.closeRefundModal && $options.closeRefundModal(...args), "19"),
    as: common_vendor.o((...args) => $options.submitRefund && $options.submitRefund(...args), "c8"),
    at: common_vendor.o(() => {
    }, "9b"),
    av: common_vendor.o((...args) => $options.closeRefundModal && $options.closeRefundModal(...args), "b9")
  }) : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-6b23c96c"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/order/detail.js.map
