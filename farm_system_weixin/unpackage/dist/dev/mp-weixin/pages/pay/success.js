"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      orderNo: "",
      totalPrice: "0.00",
      recommendList: []
    };
  },
  onLoad(options) {
    if (options.orderNo) {
      this.orderNo = options.orderNo;
    }
    if (options.total) {
      this.totalPrice = options.total;
    }
    this.loadRecommendGoods();
  },
  methods: {
    async loadRecommendGoods() {
      var _a;
      try {
        const res = await this.$request.get("/goods/selectPage", {
          pageNum: 1,
          pageSize: 4
        });
        if (res && res.code === "200") {
          const list = ((_a = res.data) == null ? void 0 : _a.list) || [];
          this.recommendList = list.map((item, index) => ({
            id: item.id,
            name: item.name,
            price: item.price,
            img: item.img,
            tag: index === 0 ? "今日鲜采" : index === 1 ? "纯天然" : ""
          }));
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/pay/success.vue:131", "加载推荐商品失败:", error);
      }
    },
    goToOrderDetail() {
      common_vendor.index.setStorageSync("paySuccessOrderNo", this.orderNo);
      common_vendor.index.setStorageSync("paySuccessTime", (/* @__PURE__ */ new Date()).getTime());
      common_vendor.index.switchTab({
        url: "/pages/my/my"
      });
    },
    goToHome() {
      common_vendor.index.switchTab({
        url: "/pages/index/index"
      });
    },
    goToProductDetail(id) {
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${id}`
      });
    },
    addToCart(item) {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      const cartData = {
        userId: user.id,
        goodsId: item.id,
        num: 1,
        price: item.price
      };
      this.$request.post("/cart/add", cartData).then((res) => {
        if (res && res.code === "200") {
          common_vendor.index.showToast({ title: "已加入购物车", icon: "success" });
        } else {
          common_vendor.index.showToast({ title: res.msg || "添加失败", icon: "none" });
        }
      }).catch(() => {
        common_vendor.index.showToast({ title: "添加失败", icon: "none" });
      });
    },
    getImageUrl: utils_image.getImageUrl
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
  return {
    a: common_vendor.p({
      type: "checkmarkempty",
      size: "60",
      color: "#ffffff"
    }),
    b: common_vendor.p({
      type: "shop-filled",
      size: "24",
      color: "#723800"
    }),
    c: common_vendor.t($data.orderNo || "TV-20240582"),
    d: common_vendor.t($data.totalPrice || "284.50"),
    e: common_vendor.o((...args) => $options.goToOrderDetail && $options.goToOrderDetail(...args), "c2"),
    f: common_vendor.o((...args) => $options.goToHome && $options.goToHome(...args), "97"),
    g: common_vendor.o((...args) => $options.goToHome && $options.goToHome(...args), "bf"),
    h: common_vendor.f($data.recommendList, (item, index, i0) => {
      return common_vendor.e({
        a: $options.getImageUrl(item.img),
        b: item.tag
      }, item.tag ? {
        c: common_vendor.t(item.tag)
      } : {}, {
        d: common_vendor.t(item.name),
        e: common_vendor.t(item.price),
        f: "2b0b9865-2-" + i0,
        g: common_vendor.o(($event) => $options.addToCart(item), item.id),
        h: item.id,
        i: common_vendor.o(($event) => $options.goToProductDetail(item.id), item.id)
      });
    }),
    i: common_vendor.p({
      type: "cart",
      size: "16",
      color: "#0f5238"
    }),
    j: common_vendor.p({
      type: "shop-filled",
      size: "32",
      color: "#0f5238"
    })
  };
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-2b0b9865"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/pay/success.js.map
