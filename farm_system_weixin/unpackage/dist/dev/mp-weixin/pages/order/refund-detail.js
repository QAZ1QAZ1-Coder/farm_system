"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      refundId: null,
      refundInfo: {
        orderNo: "",
        serviceNo: "",
        applyTime: "",
        amount: "",
        goodsName: "",
        goodsImg: "",
        price: "",
        num: 1,
        specials: "",
        refundReason: "",
        refundDetail: "",
        refundStatus: "",
        refundMethod: "",
        refundType: ""
      },
      processSteps: [
        {
          title: "退款处理中",
          time: "2024-01-20 14:00",
          status: "completed",
          desc: "退款已汇入您的原支付账户，请注意查收支付宝账单。"
        },
        {
          title: "退款处理中",
          time: "2024-01-20 11:30",
          status: "pending",
          desc: ""
        },
        {
          title: "申请已提交",
          time: "2024-01-20 10:30",
          status: "pending",
          desc: ""
        }
      ]
    };
  },
  onLoad(options) {
    this.refundId = options.id;
    this.loadRefundDetail();
  },
  methods: {
    loadRefundDetail() {
      if (!this.refundId) {
        common_vendor.index.showToast({ title: "订单ID不能为空", icon: "none" });
        return;
      }
      common_vendor.index.showLoading({ title: "加载中..." });
      this.$request.get("/orders/selectById/" + this.refundId).then((res) => {
        common_vendor.index.hideLoading();
        if (res && res.code === "200" && res.data) {
          const order = res.data;
          this.refundInfo = {
            orderNo: order.orderNo || "",
            serviceNo: "TK" + (order.orderNo || ""),
            applyTime: order.refundTime || order.createTime || "",
            amount: order.totalAmount || order.price || "0.00",
            goodsName: order.goodsName || "",
            goodsImg: order.goodsImg || "",
            price: order.price || "0.00",
            num: order.num || 1,
            specials: order.specials || "",
            refundReason: order.refundReason || "",
            refundDetail: "",
            refundStatus: order.refundStatus || "",
            refundRejectReason: order.refundRejectReason || "",
            refundMethod: this.getPaymentMethodName(order.paymentMethod),
            refundType: order.refundType === "only_refund" ? "仅退款" : "退货退款"
          };
          this.processSteps = this.buildProcessSteps(order);
        } else {
          common_vendor.index.showToast({ title: "加载失败", icon: "none" });
        }
      }).catch((err) => {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/order/refund-detail.vue:219", "加载退款详情失败:", err);
        common_vendor.index.showToast({ title: "网络错误", icon: "none" });
      });
    },
    buildProcessSteps(order) {
      const steps = [];
      const status = order.refundStatus;
      if (status === "已同意" || status === "已退款") {
        steps.push({
          title: "退款成功",
          time: this.formatTime(order.refundTime),
          status: "completed",
          desc: "退款已原路退回至您的支付账户"
        });
        steps.push({
          title: "商家同意退款",
          time: this.formatTime(order.refundTime),
          status: "completed",
          desc: ""
        });
        steps.push({
          title: "申请已提交",
          time: this.formatTime(order.createTime),
          status: "completed",
          desc: ""
        });
      } else if (status === "待审核") {
        steps.push({
          title: "等待商家审核",
          time: "",
          status: "pending",
          desc: "商家正在审核您的申请，请耐心等待"
        });
        steps.push({
          title: "申请已提交",
          time: this.formatTime(order.createTime),
          status: "completed",
          desc: ""
        });
      } else if (status === "已拒绝") {
        steps.push({
          title: "商家拒绝退款",
          time: this.formatTime(order.refundTime),
          status: "completed",
          desc: order.refundRejectReason || "如有疑问请联系客服"
        });
        steps.push({
          title: "申请已提交",
          time: this.formatTime(order.createTime),
          status: "completed",
          desc: ""
        });
      }
      return steps;
    },
    getPaymentMethodName(method) {
      const names = {
        "wechat": "微信支付",
        "alipay": "支付宝",
        "bank": "银行卡"
      };
      return names[method] || "微信支付";
    },
    getStatusIcon(status) {
      switch (status) {
        case "待审核":
          return "time-filled";
        case "已审核":
          return "checkmark-circle-filled";
        case "已退款":
          return "checkmark-circle-filled";
        case "已拒绝":
          return "close-circle-filled";
        default:
          return "info-filled";
      }
    },
    getStatusClass(status) {
      switch (status) {
        case "待审核":
          return "status-pending";
        case "已审核":
          return "status-processing";
        case "已退款":
          return "status-success";
        case "已拒绝":
          return "status-rejected";
        default:
          return "status-pending";
      }
    },
    getStatusText(status) {
      switch (status) {
        case "待审核":
          return "待商家审核";
        case "已审核":
          return "审核通过";
        case "已退款":
          return "退款成功";
        case "已拒绝":
          return "审核拒绝";
        default:
          return status;
      }
    },
    getStatusDesc(status) {
      switch (status) {
        case "待审核":
          return "商家正在审核您的申请，请耐心等待";
        case "已审核":
          return "审核已通过，正在处理退款";
        case "已退款":
          return "已原路退回至支付账户";
        case "已拒绝":
          return "审核未通过，如有疑问请联系客服";
        default:
          return "";
      }
    },
    formatTime(time) {
      if (!time)
        return "";
      const date = new Date(time);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")} ${String(date.getHours()).padStart(2, "0")}:${String(date.getMinutes()).padStart(2, "0")}`;
    },
    contactService() {
      common_vendor.index.showToast({ title: "客服功能开发中", icon: "none" });
    },
    getImageUrl: utils_image.getImageUrl,
    goBack() {
      common_vendor.index.navigateBack();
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
      type: "back",
      size: "28",
      color: "#0f5238"
    }),
    b: common_vendor.o((...args) => $options.goBack && $options.goBack(...args), "7f"),
    c: common_vendor.p({
      type: "more",
      size: "28",
      color: "#0f5238"
    }),
    d: common_vendor.p({
      type: $options.getStatusIcon($data.refundInfo.refundStatus),
      size: "48",
      color: "#ffffff"
    }),
    e: common_vendor.t($options.getStatusText($data.refundInfo.refundStatus)),
    f: common_vendor.t($data.refundInfo.amount || "0.00"),
    g: common_vendor.t($options.getStatusDesc($data.refundInfo.refundStatus)),
    h: common_vendor.n($options.getStatusClass($data.refundInfo.refundStatus)),
    i: common_vendor.p({
      type: "wallet",
      size: "32",
      color: "#7a5649"
    }),
    j: common_vendor.t($data.refundInfo.refundMethod || "支付宝"),
    k: common_vendor.p({
      type: "arrowright",
      size: "24",
      color: "#707973"
    }),
    l: $options.getImageUrl($data.refundInfo.goodsImg),
    m: common_vendor.t($data.refundInfo.goodsName || "有机番茄"),
    n: $data.refundInfo.specials
  }, $data.refundInfo.specials ? {
    o: common_vendor.t($data.refundInfo.specials)
  } : {}, {
    p: common_vendor.t($data.refundInfo.price || "56.00"),
    q: common_vendor.t($data.refundInfo.num || 1),
    r: common_vendor.t($data.refundInfo.serviceNo || "TK202401201234"),
    s: common_vendor.t($options.formatTime($data.refundInfo.applyTime)),
    t: common_vendor.t($data.refundInfo.refundReason || "质量问题"),
    v: $data.refundInfo.refundDetail
  }, $data.refundInfo.refundDetail ? {
    w: common_vendor.t($data.refundInfo.refundDetail)
  } : {}, {
    x: common_vendor.t($data.refundInfo.refundType || "退货退款"),
    y: $data.refundInfo.refundStatus === "已拒绝" && $data.refundInfo.refundRejectReason
  }, $data.refundInfo.refundStatus === "已拒绝" && $data.refundInfo.refundRejectReason ? {
    z: common_vendor.t($data.refundInfo.refundRejectReason)
  } : {}, {
    A: common_vendor.f($data.processSteps, (step, index, i0) => {
      return common_vendor.e({
        a: step.status === "completed"
      }, step.status === "completed" ? {
        b: "07ddedcf-5-" + i0,
        c: common_vendor.p({
          type: "checkmark",
          size: "20",
          color: "#ffffff"
        })
      } : {}, {
        d: step.status === "completed" ? 1 : "",
        e: common_vendor.t(step.title),
        f: common_vendor.t(step.time),
        g: step.desc
      }, step.desc ? {
        h: common_vendor.t(step.desc)
      } : {}, {
        i: index,
        j: step.status === "completed" ? 1 : ""
      });
    }),
    B: common_vendor.p({
      type: "headphones",
      size: "24",
      color: "#ffffff"
    }),
    C: common_vendor.o((...args) => $options.contactService && $options.contactService(...args), "de")
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-07ddedcf"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/order/refund-detail.js.map
