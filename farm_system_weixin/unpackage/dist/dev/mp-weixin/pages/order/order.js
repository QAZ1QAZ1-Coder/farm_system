"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const common_assets = require("../../common/assets.js");
const _sfc_main = {
  data() {
    return {
      statusList: [
        { label: "全部", value: "" },
        { label: "待支付", value: "待支付" },
        { label: "待发货", value: "待发货" },
        { label: "待收货", value: "已发货" },
        { label: "待评价", value: "已完成" },
        { label: "已取消", value: "已取消" },
        { label: "已退款", value: "已退款" }
      ],
      orderList: [],
      activeStatus: "",
      loading: false,
      orderId: 0,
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
  onShow() {
    const status = common_vendor.index.getStorageSync("orderStatus");
    if (status) {
      if (status === "退款") {
        this.activeStatus = "退款";
      } else if (status === "待评价" || status === "已完成") {
        this.activeStatus = "已完成";
      } else if (status === "全部") {
        this.activeStatus = "";
      } else {
        this.activeStatus = status;
      }
      common_vendor.index.removeStorageSync("orderStatus");
    }
    this.load();
  },
  onPullDownRefresh() {
    this.load();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  methods: {
    load() {
      this.loading = true;
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id) {
        common_vendor.index.showToast({
          title: "请先登录",
          icon: "none",
          duration: 1500
        });
        setTimeout(() => {
          common_vendor.index.navigateTo({
            url: "/pages/login/login"
          });
        }, 1500);
        this.loading = false;
        return;
      }
      let requestPromise;
      if (this.activeStatus === "退款") {
        requestPromise = this.$request.get("/orders/selectRefundOrders", { userId: user.id });
      } else if (this.activeStatus === "已完成") {
        requestPromise = this.$request.get("/comment/selectCanComment", { userId: user.id });
      } else {
        let params = {
          userId: user.id,
          pageNum: 1,
          pageSize: 10
        };
        if (this.activeStatus) {
          params.status = this.activeStatus;
        }
        requestPromise = this.$request.get("/orders/selectPage", params);
      }
      requestPromise.then((res) => {
        var _a;
        if (res && res.code === "200") {
          if (this.activeStatus === "退款" || this.activeStatus === "已完成") {
            this.orderList = res.data || [];
          } else {
            this.orderList = ((_a = res.data) == null ? void 0 : _a.list) || [];
          }
        } else {
          common_vendor.index.showToast({
            icon: "none",
            title: (res == null ? void 0 : res.msg) || "加载失败"
          });
          this.orderList = [];
        }
      }).catch((err) => {
        common_vendor.index.__f__("error", "at pages/order/order.vue:579", "加载订单失败:", err);
        common_vendor.index.showToast({
          icon: "none",
          title: "网络错误"
        });
        this.orderList = [];
      }).finally(() => {
        this.loading = false;
      });
    },
    changeStatus(status) {
      this.activeStatus = status;
      this.load();
    },
    handlePay(order) {
      if (order.status !== "待支付") {
        common_vendor.index.showToast({
          title: "该订单无法支付",
          icon: "none"
        });
        return;
      }
      common_vendor.index.showModal({
        title: "确认支付",
        content: `确定要支付订单 ${order.orderNo} 吗？
金额：¥${order.total}`,
        success: (res) => {
          if (res.confirm) {
            this.$request.post("/orders/paySuccess/" + order.id).then((res2) => {
              if (res2 && res2.code === "200") {
                common_vendor.index.showToast({
                  icon: "success",
                  title: "支付成功"
                });
                this.load();
              } else {
                common_vendor.index.showToast({
                  icon: "none",
                  title: res2.msg || "支付失败"
                });
              }
            }).catch(() => {
              common_vendor.index.showToast({
                icon: "none",
                title: "支付失败"
              });
            });
          }
        }
      });
    },
    handleCancel(order) {
      if (order.status !== "待支付") {
        common_vendor.index.showToast({
          title: "该订单无法取消",
          icon: "none"
        });
        return;
      }
      common_vendor.index.showModal({
        title: "确认取消",
        content: `确定要取消订单 ${order.orderNo} 吗？
取消后商品库存将恢复`,
        success: (res) => {
          if (res.confirm) {
            this.$request.put("/orders/cancel/" + order.id).then((res2) => {
              if (res2 && res2.code === "200") {
                common_vendor.index.showToast({
                  icon: "success",
                  title: "订单已取消"
                });
                this.load();
              } else {
                common_vendor.index.showToast({
                  icon: "none",
                  title: res2.msg || "取消失败"
                });
              }
            }).catch(() => {
              common_vendor.index.showToast({
                icon: "none",
                title: "取消失败"
              });
            });
          }
        }
      });
    },
    handleConfirmReceipt(order) {
      if (order.status !== "已发货") {
        common_vendor.index.showToast({
          title: "该订单无法确认收货",
          icon: "none"
        });
        return;
      }
      common_vendor.index.showModal({
        title: "确认收货",
        content: `确定已收到商品吗？
订单号：${order.orderNo}`,
        success: (res) => {
          if (res.confirm) {
            this.$request.put("/orders/confirmReceipt/" + order.id).then((res2) => {
              if (res2 && res2.code === "200") {
                common_vendor.index.showToast({
                  icon: "success",
                  title: "确认收货成功"
                });
                this.load();
              } else {
                common_vendor.index.showToast({
                  icon: "none",
                  title: res2.msg || "操作失败"
                });
              }
            }).catch(() => {
              common_vendor.index.showToast({
                icon: "none",
                title: "操作失败"
              });
            });
          }
        }
      });
    },
    openRefundModal(order) {
      this.refundForm = {
        id: order.id,
        totalPrice: order.total,
        paymentMethod: order.paymentMethod || "wechat",
        orderStatus: order.status,
        refundReason: "",
        refundDetail: ""
      };
      this.showRefundModal = true;
    },
    closeRefundModal() {
      this.showRefundModal = false;
      this.refundForm = {
        id: null,
        totalPrice: "0.00",
        paymentMethod: "",
        refundReason: "",
        refundDetail: ""
      };
    },
    selectRefundReason(reason) {
      this.refundForm.refundReason = reason;
    },
    getPaymentMethodName(method) {
      const names = {
        "wechat": "微信支付",
        "alipay": "支付宝",
        "bank": "银行卡"
      };
      return names[method] || "微信支付";
    },
    submitRefund() {
      if (!this.refundForm.refundReason) {
        common_vendor.index.showToast({
          title: "请选择退款原因",
          icon: "none"
        });
        return;
      }
      if (this.refundForm.refundReason === "其他原因" && !this.refundForm.refundDetail) {
        common_vendor.index.showToast({
          title: "请填写详细说明",
          icon: "none"
        });
        return;
      }
      const refundData = {
        id: this.refundForm.id,
        refundReason: this.refundForm.refundReason === "其他原因" ? this.refundForm.refundDetail : this.refundForm.refundReason
      };
      common_vendor.index.showLoading({ title: "提交中..." });
      this.$request.post("/orders/applyRefund", refundData).then((res) => {
        common_vendor.index.hideLoading();
        if (res && res.code === "200") {
          const orderStatus = this.refundForm.orderStatus;
          if (orderStatus === "待发货") {
            common_vendor.index.showToast({
              icon: "success",
              title: "退款成功",
              duration: 2e3
            });
          } else {
            common_vendor.index.showToast({
              icon: "success",
              title: "退款申请已提交，等待商家审核"
            });
          }
          this.closeRefundModal();
          this.load();
        } else {
          common_vendor.index.showToast({
            icon: "none",
            title: res.msg || "申请失败"
          });
        }
      }).catch(() => {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          icon: "none",
          title: "申请失败"
        });
      });
    },
    cancelRefund(order) {
      common_vendor.index.showModal({
        title: "取消退款",
        content: "确定要取消退款申请吗？",
        success: (res) => {
          if (res.confirm) {
            this.$request.put("/orders/cancelRefund/" + order.id).then((res2) => {
              if (res2 && res2.code === "200") {
                common_vendor.index.showToast({
                  icon: "success",
                  title: "已取消退款"
                });
                this.load();
              } else {
                common_vendor.index.showToast({
                  icon: "none",
                  title: res2.msg || "操作失败"
                });
              }
            }).catch(() => {
              common_vendor.index.showToast({
                icon: "none",
                title: "操作失败"
              });
            });
          }
        }
      });
    },
    handleDelete(order) {
      if (order.status !== "已取消") {
        common_vendor.index.showToast({
          title: "只能删除已取消的订单",
          icon: "none"
        });
        return;
      }
      if (!order.id) {
        common_vendor.index.showToast({
          title: "订单ID不能为空",
          icon: "none"
        });
        return;
      }
      common_vendor.index.showModal({
        title: "删除订单",
        content: `确定要永久删除订单 ${order.orderNo} 吗？`,
        success: (res) => {
          if (res.confirm) {
            this.$request.delete("/orders/delete/" + order.id).then((res2) => {
              if (res2.code === "200") {
                common_vendor.index.showToast({
                  icon: "success",
                  title: "删除成功"
                });
                this.load();
              } else {
                common_vendor.index.showToast({
                  icon: "none",
                  title: res2.msg
                });
              }
            }).catch(() => {
              common_vendor.index.showToast({
                icon: "none",
                title: "删除失败"
              });
            });
          }
        }
      });
    },
    handleBuyAgain(order) {
      if (!order.goodsId) {
        common_vendor.index.showToast({
          title: "商品信息错误",
          icon: "none"
        });
        return;
      }
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${order.goodsId}`
      });
    },
    contactService() {
      common_vendor.index.showModal({
        title: "联系客服",
        content: "客服电话：11111111\n工作时间：9:00-18:00",
        showCancel: false,
        confirmText: "确定"
      });
    },
    goShopping() {
      common_vendor.index.switchTab({
        url: "/pages/index/index"
      });
    },
    formatTime(time) {
      if (!time)
        return "";
      if (typeof time === "number") {
        return new Date(time).toLocaleString();
      }
      return time.replace("T", " ");
    },
    // 计算订单总金额
    calculateOrderTotal(item) {
      if (item.totalAmount && parseFloat(item.totalAmount) > 0) {
        return parseFloat(item.totalAmount).toFixed(2);
      }
      if (item.total && parseFloat(item.total) > 0) {
        return parseFloat(item.total).toFixed(2);
      }
      const price = parseFloat(item.price) || 0;
      const num = parseInt(item.num) || 1;
      const total = price * num;
      return total.toFixed(2);
    },
    getImageUrl: utils_image.getImageUrl,
    // 新增：跳转到订单详情
    goToOrderDetail(orderId) {
      if (!orderId) {
        common_vendor.index.showToast({
          title: "订单ID不能为空",
          icon: "none"
        });
        return;
      }
      common_vendor.index.navigateTo({
        url: `/pages/order/detail?id=${orderId}`
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: common_vendor.f($data.statusList, (status, k0, i0) => {
      return {
        a: common_vendor.t(status.label),
        b: status.value,
        c: $data.activeStatus === status.value ? "#4CD964" : "#f5f5f5",
        d: $data.activeStatus === status.value ? "#fff" : "#666",
        e: $data.activeStatus === status.value ? "1rpx solid #4CD964" : "1rpx solid #f0f0f0",
        f: common_vendor.o(($event) => $options.changeStatus(status.value), status.value)
      };
    }),
    b: $data.showRefundModal
  }, $data.showRefundModal ? common_vendor.e({
    c: common_vendor.o((...args) => $options.closeRefundModal && $options.closeRefundModal(...args), "07"),
    d: common_vendor.t($data.refundForm.totalPrice),
    e: common_vendor.t($options.getPaymentMethodName($data.refundForm.paymentMethod)),
    f: common_vendor.f($data.refundReasons, (reason, index, i0) => {
      return common_vendor.e({
        a: $data.refundForm.refundReason === reason
      }, $data.refundForm.refundReason === reason ? {} : {}, {
        b: common_vendor.t(reason),
        c: index,
        d: $data.refundForm.refundReason === reason ? 1 : "",
        e: common_vendor.o(($event) => $options.selectRefundReason(reason), index)
      });
    }),
    g: $data.refundForm.refundReason === "其他原因"
  }, $data.refundForm.refundReason === "其他原因" ? {
    h: $data.refundForm.refundDetail,
    i: common_vendor.o(($event) => $data.refundForm.refundDetail = $event.detail.value, "70")
  } : {}, {
    j: common_vendor.o((...args) => $options.closeRefundModal && $options.closeRefundModal(...args), "5d"),
    k: common_vendor.o((...args) => $options.submitRefund && $options.submitRefund(...args), "b8"),
    l: common_vendor.o(() => {
    }, "89"),
    m: common_vendor.o((...args) => $options.closeRefundModal && $options.closeRefundModal(...args), "8a")
  }) : {}, {
    n: common_vendor.f($data.orderList, (item, k0, i0) => {
      return common_vendor.e({
        a: common_vendor.t(item.orderNo),
        b: item.status === "待支付"
      }, item.status === "待支付" ? {
        c: common_vendor.t(item.status)
      } : item.status === "待发货" ? {
        e: common_vendor.t(item.status)
      } : item.status === "已发货" ? {} : item.status === "已完成" ? {} : item.status === "已取消" ? {
        i: common_vendor.t(item.status)
      } : item.status === "已退款" ? {
        k: common_vendor.t(item.status)
      } : {
        l: common_vendor.t(item.status || "未知状态")
      }, {
        d: item.status === "待发货",
        f: item.status === "已发货",
        g: item.status === "已完成",
        h: item.status === "已取消",
        j: item.status === "已退款",
        m: item.refundStatus
      }, item.refundStatus ? common_vendor.e({
        n: common_vendor.t(item.refundStatus),
        o: item.refundType
      }, item.refundType ? {
        p: common_vendor.t($options.getPaymentMethodName(item.refundType))
      } : {}, {
        q: item.refundReason
      }, item.refundReason ? {
        r: common_vendor.t(item.refundReason)
      } : {}, {
        s: item.refundRejectReason
      }, item.refundRejectReason ? {
        t: common_vendor.t(item.refundRejectReason)
      } : {}) : {}, {
        v: $options.getImageUrl(item.goodsImg),
        w: common_vendor.t(item.goodsName),
        x: item.specials
      }, item.specials ? {
        y: common_vendor.t(item.specials)
      } : {}, {
        z: common_vendor.t(item.price),
        A: item.unit
      }, item.unit ? {
        B: common_vendor.t(item.unit)
      } : {}, {
        C: common_vendor.t(item.num),
        D: common_vendor.t($options.formatTime(item.createTime)),
        E: common_vendor.t(item.num),
        F: common_vendor.t($options.calculateOrderTotal(item)),
        G: item.status === "待支付"
      }, item.status === "待支付" ? {
        H: common_vendor.o(($event) => $options.handleCancel(item), item.id),
        I: common_vendor.o(($event) => $options.handlePay(item), item.id)
      } : {}, {
        J: item.status === "待发货"
      }, item.status === "待发货" ? common_vendor.e({
        K: item.refundStatus !== "待审核"
      }, item.refundStatus !== "待审核" ? {
        L: common_vendor.o(($event) => $options.openRefundModal(item), item.id)
      } : {}, {
        M: item.refundStatus === "待审核"
      }, item.refundStatus === "待审核" ? {
        N: common_vendor.o(($event) => $options.cancelRefund(item), item.id)
      } : {}, {
        O: common_vendor.o((...args) => $options.contactService && $options.contactService(...args), item.id)
      }) : {}, {
        P: item.status === "已发货"
      }, item.status === "已发货" ? common_vendor.e({
        Q: common_vendor.o(($event) => $options.handleConfirmReceipt(item), item.id),
        R: !item.refundStatus || item.refundStatus === "已拒绝"
      }, !item.refundStatus || item.refundStatus === "已拒绝" ? {
        S: common_vendor.o(($event) => $options.openRefundModal(item), item.id)
      } : {}, {
        T: item.refundStatus === "待审核"
      }, item.refundStatus === "待审核" ? {
        U: common_vendor.o(($event) => $options.cancelRefund(item), item.id)
      } : {}) : {}, {
        V: item.status === "已完成"
      }, item.status === "已完成" ? common_vendor.e({
        W: !item.refundStatus || item.refundStatus === "已拒绝"
      }, !item.refundStatus || item.refundStatus === "已拒绝" ? {
        X: common_vendor.o(($event) => $options.openRefundModal(item), item.id)
      } : {}, {
        Y: item.refundStatus === "待审核"
      }, item.refundStatus === "待审核" ? {
        Z: common_vendor.o(($event) => $options.cancelRefund(item), item.id)
      } : {}, {
        aa: common_vendor.o(($event) => $options.handleBuyAgain(item), item.id),
        ab: common_vendor.o((...args) => $options.contactService && $options.contactService(...args), item.id)
      }) : {}, {
        ac: item.status === "已取消"
      }, item.status === "已取消" ? {
        ad: common_vendor.o(($event) => $options.handleDelete(item), item.id),
        ae: common_vendor.o(($event) => $options.handleBuyAgain(item), item.id)
      } : {}, {
        af: item.status === "已退款"
      }, item.status === "已退款" ? {
        ag: common_vendor.o(($event) => $options.handleBuyAgain(item), item.id),
        ah: common_vendor.o((...args) => $options.contactService && $options.contactService(...args), item.id)
      } : {}, {
        ai: item.id,
        aj: common_vendor.o(($event) => $options.goToOrderDetail(item.id), item.id)
      });
    }),
    o: $data.orderList.length === 0 && !$data.loading
  }, $data.orderList.length === 0 && !$data.loading ? {
    p: common_assets._imports_0$2,
    q: common_vendor.o((...args) => $options.goShopping && $options.goShopping(...args), "f7")
  } : {}, {
    r: $data.loading && $data.orderList.length === 0
  }, $data.loading && $data.orderList.length === 0 ? {} : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/order/order.js.map
