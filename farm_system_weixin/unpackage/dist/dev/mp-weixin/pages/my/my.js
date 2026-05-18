"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const common_assets = require("../../common/assets.js");
const _sfc_main = {
  data() {
    return {
      userInfo: {},
      orderCounts: {
        pending: 0,
        shipping: 0,
        delivered: 0,
        review: 0,
        refund: 0
      }
    };
  },
  onShow() {
    this.loadUserInfo();
    this.loadOrderCounts();
    this.checkPaySuccess();
  },
  onPullDownRefresh() {
    this.loadUserInfo();
    this.loadOrderCounts();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  methods: {
    loadUserInfo() {
      const user = common_vendor.index.getStorageSync("user");
      if (user) {
        const avatar = utils_image.getAvatarUrl(user.avatar);
        this.userInfo = {
          ...user,
          avatar
        };
      } else {
        common_vendor.index.__f__("log", "at pages/my/my.vue:162", "用户未登录");
      }
    },
    // 加载订单状态计数
    async loadOrderCounts() {
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id)
        return;
      try {
        const res = await this.$request.get(`/orders/statistics/${user.id}`);
        if (res && res.code === "200" && res.data) {
          this.orderCounts = {
            pending: res.data.unpaid || 0,
            shipping: res.data.unshipped || 0,
            delivered: res.data.unreceived || 0,
            review: res.data.unevaluated || 0,
            refund: res.data.refund || 0
          };
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/my/my.vue:183", "获取订单统计失败:", error);
        this.orderCounts = { pending: 0, shipping: 0, delivered: 0, review: 0, refund: 0 };
      }
    },
    // 跳转到其他页面
    goUserInfo() {
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id) {
        common_vendor.index.navigateTo({
          url: "/pages/login/login"
        });
      } else {
        common_vendor.index.navigateTo({
          url: "/pages/my/mydetail"
        });
      }
    },
    goAddressManage() {
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id) {
        common_vendor.index.navigateTo({
          url: "/pages/login/login"
        });
      } else {
        common_vendor.index.navigateTo({
          url: "/pages/address/address"
        });
      }
    },
    // 检测是否从支付成功页面过来
    checkPaySuccess() {
      const paySuccessOrderNo = common_vendor.index.getStorageSync("paySuccessOrderNo");
      const paySuccessTime = common_vendor.index.getStorageSync("paySuccessTime");
      if (paySuccessOrderNo && paySuccessTime) {
        const now = (/* @__PURE__ */ new Date()).getTime();
        if (now - paySuccessTime < 5 * 60 * 1e3) {
          common_vendor.index.removeStorageSync("paySuccessOrderNo");
          common_vendor.index.removeStorageSync("paySuccessTime");
          common_vendor.index.showToast({
            title: "支付成功！",
            icon: "success",
            duration: 1500
          });
          setTimeout(() => {
            this.goOrders();
          }, 1600);
        } else {
          common_vendor.index.removeStorageSync("paySuccessOrderNo");
          common_vendor.index.removeStorageSync("paySuccessTime");
        }
      }
    },
    goOrders() {
      common_vendor.index.setStorageSync("orderStatus", "全部");
      common_vendor.index.navigateTo({
        url: "/pages/order/order"
      });
    },
    goOrderByStatus(status) {
      common_vendor.index.setStorageSync("orderStatus", status);
      common_vendor.index.navigateTo({
        url: "/pages/order/order"
      });
    },
    goCoupons() {
      common_vendor.index.showToast({
        title: "优惠券功能暂未开放",
        icon: "none"
      });
    },
    goFollowedShops() {
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id) {
        common_vendor.index.navigateTo({ url: "/pages/login/login" });
      } else {
        common_vendor.index.navigateTo({ url: "/pages/user/followed-shops" });
      }
    },
    goFavorites() {
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id) {
        common_vendor.index.navigateTo({
          url: "/pages/login/login"
        });
      } else {
        common_vendor.index.navigateTo({
          url: "/pages/user/favorites"
        });
      }
    },
    goCommentCenter() {
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id) {
        common_vendor.index.navigateTo({
          url: "/pages/login/login"
        });
      } else {
        common_vendor.index.navigateTo({
          url: "/pages/user/comment-center"
        });
      }
    },
    goSecurity() {
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id) {
        common_vendor.index.navigateTo({
          url: "/pages/login/login"
        });
      } else {
        common_vendor.index.navigateTo({
          url: "/pages/user/security"
        });
      }
    },
    goAbout() {
      common_vendor.index.navigateTo({
        url: "/pages/about/about"
      });
    },
    goHome() {
      common_vendor.index.switchTab({
        url: "/pages/index/index"
      });
    },
    goCategory() {
      common_vendor.index.switchTab({
        url: "/pages/category/category"
      });
    },
    goCart() {
      common_vendor.index.switchTab({
        url: "/pages/cart/cart"
      });
    },
    // 退出登录
    logout() {
      common_vendor.index.showModal({
        title: "确认退出",
        content: "确定要退出登录吗？",
        success: (res) => {
          if (res.confirm) {
            common_vendor.index.removeStorageSync("user");
            common_vendor.index.removeStorageSync("token");
            common_vendor.index.reLaunch({
              url: "/pages/login/login"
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
    a: $data.userInfo.avatar || "/static/images/default-avatar.png",
    b: common_vendor.p({
      type: "edit",
      size: "16",
      color: "#ffffff"
    }),
    c: common_vendor.t($data.userInfo.name || $data.userInfo.username || "未登录"),
    d: common_vendor.o((...args) => $options.goUserInfo && $options.goUserInfo(...args), "8b"),
    e: common_vendor.o((...args) => $options.goOrders && $options.goOrders(...args), "b7"),
    f: common_assets._imports_0$3,
    g: $data.orderCounts.pending > 0
  }, $data.orderCounts.pending > 0 ? {
    h: common_vendor.t($data.orderCounts.pending)
  } : {}, {
    i: common_vendor.o(($event) => $options.goOrderByStatus("待支付"), "75"),
    j: common_assets._imports_1,
    k: $data.orderCounts.shipping > 0
  }, $data.orderCounts.shipping > 0 ? {
    l: common_vendor.t($data.orderCounts.shipping)
  } : {}, {
    m: common_vendor.o(($event) => $options.goOrderByStatus("待发货"), "43"),
    n: common_assets._imports_2,
    o: $data.orderCounts.delivered > 0
  }, $data.orderCounts.delivered > 0 ? {
    p: common_vendor.t($data.orderCounts.delivered)
  } : {}, {
    q: common_vendor.o(($event) => $options.goOrderByStatus("已发货"), "20"),
    r: common_assets._imports_3,
    s: $data.orderCounts.review > 0
  }, $data.orderCounts.review > 0 ? {
    t: common_vendor.t($data.orderCounts.review)
  } : {}, {
    v: common_vendor.o(($event) => $options.goOrderByStatus("已完成"), "3b"),
    w: common_assets._imports_4,
    x: $data.orderCounts.refund > 0
  }, $data.orderCounts.refund > 0 ? {
    y: common_vendor.t($data.orderCounts.refund)
  } : {}, {
    z: common_vendor.o(($event) => $options.goOrderByStatus("已退款"), "35"),
    A: common_vendor.p({
      type: "star",
      size: "24",
      color: "#f59e0b"
    }),
    B: common_vendor.o((...args) => $options.goFavorites && $options.goFavorites(...args), "be"),
    C: common_vendor.p({
      type: "location",
      size: "24",
      color: "#10b981"
    }),
    D: common_vendor.o((...args) => $options.goAddressManage && $options.goAddressManage(...args), "2e"),
    E: common_vendor.p({
      type: "heart-filled",
      size: "24",
      color: "#e07a5f"
    }),
    F: common_vendor.o((...args) => $options.goFollowedShops && $options.goFollowedShops(...args), "5a"),
    G: common_vendor.p({
      type: "chat",
      size: "24",
      color: "#8b5cf6"
    }),
    H: common_vendor.o((...args) => $options.goCommentCenter && $options.goCommentCenter(...args), "6c"),
    I: common_vendor.p({
      type: "locked",
      size: "24",
      color: "#6b7280"
    }),
    J: common_vendor.o((...args) => $options.goSecurity && $options.goSecurity(...args), "79"),
    K: common_vendor.p({
      type: "info",
      size: "24",
      color: "#10b981"
    }),
    L: common_vendor.o((...args) => $options.goAbout && $options.goAbout(...args), "9a"),
    M: common_vendor.p({
      type: "logout",
      size: "18",
      color: "#404943"
    }),
    N: common_vendor.o((...args) => $options.logout && $options.logout(...args), "32")
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-2f1ef635"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/my/my.js.map
