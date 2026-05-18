"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      productId: "",
      shopDisabled: false,
      goodsOffSale: false,
      product: {
        store: 0,
        price: 0,
        unit: "公斤",
        isOrganic: false,
        isSeasonal: false
      },
      quantity: 1,
      currentImageIndex: 0,
      isFavorite: false,
      productImages: [],
      comments: []
    };
  },
  computed: {
    totalPrice() {
      const price = parseFloat(this.product.price) || 0;
      return (price * this.quantity).toFixed(2);
    }
  },
  onLoad(options) {
    this.productId = options.id;
    if (options.quantity) {
      this.quantity = parseInt(options.quantity) || 1;
    }
    this.loadProductDetail();
    this.loadComments();
  },
  onPullDownRefresh() {
    this.loadProductDetail();
    this.loadComments();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  methods: {
    // 返回上一页
    goBack() {
      common_vendor.index.navigateBack();
    },
    goHome() {
      common_vendor.index.switchTab({
        url: "/pages/index/index"
      });
    },
    // 跳转到商家店铺
    goToMerchantStore(merchantId) {
      if (!merchantId)
        return;
      common_vendor.index.navigateTo({
        url: `/pages/merchant/store?merchantId=${merchantId}`
      });
    },
    getShopLogo: utils_image.getShopLogo,
    // 切换收藏
    toggleFavorite() {
      this.isFavorite = !this.isFavorite;
      this.saveFavoriteStatus();
      common_vendor.index.showToast({
        title: this.isFavorite ? "已收藏" : "取消收藏",
        icon: "none"
      });
    },
    // 保存收藏状态
    saveFavoriteStatus() {
      let favorites = common_vendor.index.getStorageSync("favorites") || [];
      if (this.isFavorite) {
        const productToAdd = {
          id: this.product.id,
          name: this.product.name,
          price: this.product.price,
          img: this.product.img,
          unit: this.product.unit,
          shopName: this.product.shopName || ""
        };
        const existingIndex = favorites.findIndex((item) => item.id === this.product.id);
        if (existingIndex === -1) {
          favorites.push(productToAdd);
        }
      } else {
        favorites = favorites.filter((item) => item.id !== this.product.id);
      }
      common_vendor.index.setStorageSync("favorites", favorites);
    },
    // 加载收藏状态
    loadFavoriteStatus() {
      const favorites = common_vendor.index.getStorageSync("favorites") || [];
      this.isFavorite = favorites.some((item) => item.id === this.product.id);
    },
    // 分享商品
    shareProduct() {
      common_vendor.index.showShareMenu({
        withShareTicket: true,
        menus: ["shareAppMessage", "shareTimeline"]
      });
    },
    // 图片切换
    onImageChange(e) {
      this.currentImageIndex = e.detail.current;
    },
    // 选择缩略图
    selectImage(index) {
      this.currentImageIndex = index;
    },
    // 预览图片
    previewImage(index) {
      common_vendor.index.previewImage({
        current: this.productImages[index],
        urls: this.productImages
      });
    },
    // 减少数量
    decreaseQuantity() {
      if (this.quantity > 1) {
        this.quantity--;
      }
    },
    // 增加数量
    increaseQuantity() {
      if (this.quantity < (this.product.store || 100)) {
        this.quantity++;
      } else {
        common_vendor.index.showToast({
          title: "库存不足",
          icon: "none"
        });
      }
    },
    // 加载商品详情
    async loadProductDetail() {
      try {
        const res = await this.$request.get(`/goods/selectById/${this.productId}`);
        if (res && res.code === "403") {
          if (res.msg && res.msg.includes("下架")) {
            this.goodsOffSale = true;
          } else {
            this.shopDisabled = true;
          }
          return;
        }
        if (res && res.code === "200" && res.data) {
          if (res.data.status && res.data.status !== "ON_SALE") {
            this.goodsOffSale = true;
            return;
          }
          this.product = {
            ...res.data,
            isOrganic: res.data.isOrganic || false,
            isSeasonal: res.data.isSeasonal || false,
            rating: "0.0",
            commentCount: 0
          };
          this.productImages = this.getProductImages(this.product.name, this.product.img);
          this.loadFavoriteStatus();
        } else {
          common_vendor.index.showToast({
            title: "商品不存在",
            icon: "none"
          });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/product/detail.vue:411", "加载商品详情失败:", error);
        common_vendor.index.showToast({
          title: "加载失败",
          icon: "none"
        });
      }
    },
    // 获取商品图片
    getProductImages(productName, mainImg) {
      const images = [];
      if (mainImg) {
        images.push(utils_image.getImageUrl(mainImg));
      }
      if (this.product.img1) {
        images.push(utils_image.getImageUrl(this.product.img1));
      }
      if (this.product.img2) {
        images.push(utils_image.getImageUrl(this.product.img2));
      }
      if (images.length === 0) {
        images.push("/static/images/product-default.png");
      }
      return images;
    },
    // 加载评价
    async loadComments() {
      try {
        const res = await this.$request.get(`/comment/selectByGoodsId/${this.productId}`);
        if (res && res.code === "200") {
          this.comments = res.data || [];
          this.updateProductRating();
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/product/detail.vue:451", "加载评价失败:", error);
        this.comments = [];
        this.updateProductRating();
      }
    },
    // 更新商品评分和评价数量
    updateProductRating() {
      if (this.comments.length === 0) {
        this.product.rating = "0.0";
        this.product.commentCount = 0;
        return;
      }
      const totalRating = this.comments.reduce((sum, comment) => sum + (comment.rating || 0), 0);
      const averageRating = totalRating / this.comments.length;
      this.product.rating = averageRating.toFixed(1);
      this.product.commentCount = this.comments.length;
    },
    // 跳转到评价列表
    goToCommentList() {
      common_vendor.index.navigateTo({
        url: `/pages/comment/list?goodsId=${this.productId}`
      });
    },
    // 加入购物车
    async handleAddToCart() {
      if (!this.product.id) {
        common_vendor.index.showToast({ title: "商品信息加载中", icon: "none" });
        return;
      }
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        setTimeout(() => {
          common_vendor.index.navigateTo({ url: "/pages/login/login" });
        }, 1500);
        return;
      }
      if (this.quantity > this.product.store) {
        common_vendor.index.showToast({ title: "库存不足", icon: "none" });
        return;
      }
      const cartData = {
        userId: user.id,
        goodsId: this.product.id,
        num: this.quantity
      };
      try {
        const res = await this.$request.post("/cart/add", cartData);
        if (res && res.code === "200") {
          common_vendor.index.showToast({ title: "已加入购物车", icon: "success" });
        } else {
          common_vendor.index.showToast({ title: res.msg || "加入购物车失败", icon: "none" });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/product/detail.vue:516", "加入购物车失败:", error);
        common_vendor.index.showToast({ title: "加入购物车失败", icon: "none" });
      }
    },
    // 立即购买
    handleBuy() {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        setTimeout(() => {
          common_vendor.index.navigateTo({ url: "/pages/login/login" });
        }, 1500);
        return;
      }
      if (this.quantity > this.product.store) {
        common_vendor.index.showToast({ title: "库存不足", icon: "none" });
        return;
      }
      const orderData = {
        goodsId: this.product.id,
        goodsName: this.product.name,
        goodsImg: this.product.img,
        price: this.product.price,
        num: this.quantity,
        unit: this.product.unit
      };
      common_vendor.index.navigateTo({
        url: `/pages/settle/settle?goods=${encodeURIComponent(JSON.stringify([orderData]))}`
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
    a: $data.shopDisabled
  }, $data.shopDisabled ? {
    b: common_vendor.o((...args) => $options.goHome && $options.goHome(...args), "4e")
  } : {}, {
    c: $data.goodsOffSale
  }, $data.goodsOffSale ? {
    d: common_vendor.o((...args) => $options.goHome && $options.goHome(...args), "14")
  } : !$data.shopDisabled && !$data.goodsOffSale ? common_vendor.e({
    f: common_vendor.f($data.productImages, (img, index, i0) => {
      return {
        a: img,
        b: common_vendor.o(($event) => $options.previewImage(index), index),
        c: index
      };
    }),
    g: $data.currentImageIndex,
    h: common_vendor.o((...args) => $options.onImageChange && $options.onImageChange(...args), "78"),
    i: $data.product.isOrganic
  }, $data.product.isOrganic ? {} : {}, {
    j: $data.product.isSeasonal
  }, $data.product.isSeasonal ? {} : {}, {
    k: common_vendor.f($data.productImages, (img, index, i0) => {
      return {
        a: img,
        b: $data.currentImageIndex === index ? 1 : "",
        c: index,
        d: common_vendor.o(($event) => $options.selectImage(index), index)
      };
    }),
    l: $data.product.shopLogo
  }, $data.product.shopLogo ? {
    m: $options.getShopLogo($data.product.shopLogo)
  } : {
    n: common_vendor.p({
      type: "shop-filled",
      size: "18",
      color: "#0f5238"
    })
  }, {
    o: common_vendor.t($data.product.shopName || "品牌商家"),
    p: common_vendor.o(($event) => $options.goToMerchantStore($data.product.merchantId), "29"),
    q: common_vendor.t($data.product.name),
    r: common_vendor.p({
      type: "star-filled",
      size: "14",
      color: "#e9c46a"
    }),
    s: common_vendor.t($data.product.rating || "0.0"),
    t: common_vendor.t($data.product.commentCount || 0),
    v: common_vendor.t($data.product.store || 0),
    w: common_vendor.t($data.product.unit || "kg"),
    x: common_vendor.t($data.product.sold || 0),
    y: common_vendor.t($data.product.price || "0.00"),
    z: common_vendor.t($data.product.unit || "公斤"),
    A: $data.product.priceDesc
  }, $data.product.priceDesc ? {
    B: common_vendor.t($data.product.priceDesc)
  } : {}, {
    C: common_vendor.t($data.product.descr || "新鲜优质农产品，手工采摘自生态农场，保证品质。"),
    D: common_vendor.p({
      type: "minus",
      size: "16",
      color: "#1a1c19"
    }),
    E: common_vendor.o((...args) => $options.decreaseQuantity && $options.decreaseQuantity(...args), "b3"),
    F: common_vendor.t($data.quantity),
    G: common_vendor.p({
      type: "plus",
      size: "16",
      color: "#ffffff"
    }),
    H: common_vendor.o((...args) => $options.increaseQuantity && $options.increaseQuantity(...args), "4a"),
    I: common_vendor.p({
      type: "cart-filled",
      size: "20",
      color: "#0f5238"
    }),
    J: common_vendor.p({
      type: "auth-filled",
      size: "20",
      color: "#723800"
    }),
    K: common_vendor.o((...args) => $options.goToCommentList && $options.goToCommentList(...args), "97"),
    L: $data.comments.length > 0
  }, $data.comments.length > 0 ? {
    M: common_vendor.f($data.comments.slice(0, 2), (comment, k0, i0) => {
      return {
        a: common_vendor.t(comment.userName ? comment.userName.charAt(0) : "U"),
        b: common_vendor.t(comment.userName || "匿名用户"),
        c: common_vendor.f(5, (n, k1, i1) => {
          return {
            a: n,
            b: "5e1ef7af-6-" + i0 + "-" + i1,
            c: common_vendor.p({
              type: "star-filled",
              size: "12",
              color: n <= comment.rating ? "#e9c46a" : "#e0e0e0"
            })
          };
        }),
        d: common_vendor.t(comment.content),
        e: comment.id
      };
    })
  } : {}, {
    N: common_vendor.p({
      type: $data.isFavorite ? "star-filled" : "star",
      size: "24",
      color: $data.isFavorite ? "#e9c46a" : "#999"
    }),
    O: common_vendor.n($data.isFavorite ? "action-text active" : "action-text"),
    P: common_vendor.o((...args) => $options.toggleFavorite && $options.toggleFavorite(...args), "ee"),
    Q: common_vendor.p({
      type: "cart",
      size: "18",
      color: "#0f5238"
    }),
    R: common_vendor.o((...args) => $options.handleAddToCart && $options.handleAddToCart(...args), "74"),
    S: common_vendor.t($options.totalPrice),
    T: common_vendor.o((...args) => $options.handleBuy && $options.handleBuy(...args), "1e")
  }) : {}, {
    e: !$data.shopDisabled && !$data.goodsOffSale
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/product/detail.js.map
