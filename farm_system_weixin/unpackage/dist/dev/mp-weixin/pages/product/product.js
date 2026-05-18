"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      productList: [],
      searchKeyword: "",
      activeCategory: "",
      loading: false,
      pageNum: 1,
      pageSize: 10,
      hasMore: true,
      searchTimer: null
    };
  },
  onLoad() {
    this.loadProducts();
  },
  onPullDownRefresh() {
    this.pageNum = 1;
    this.loadProducts().finally(() => {
      common_vendor.index.stopPullDownRefresh();
    });
  },
  methods: {
    async addToCart(product) {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        common_vendor.index.showToast({
          title: "请先登录",
          icon: "none"
        });
        setTimeout(() => {
          common_vendor.index.navigateTo({
            url: "/pages/login/login"
          });
        }, 1500);
        return;
      }
      if (!product.store || product.store <= 0) {
        common_vendor.index.showToast({
          title: "商品库存不足",
          icon: "none"
        });
        return;
      }
      const cartData = {
        userId: user.id,
        goodsId: product.id,
        num: 1,
        price: product.price
      };
      try {
        const res = await this.$request.post("/cart/add", cartData);
        if (res && res.code === "200") {
          product.store -= 1;
          common_vendor.index.showToast({
            title: "已加入购物车",
            icon: "success"
          });
        } else {
          common_vendor.index.showToast({
            title: res.msg || "加入购物车失败",
            icon: "none"
          });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/product/product.vue:220", "加入购物车失败", error);
        common_vendor.index.showToast({
          title: "加入购物车失败",
          icon: "none"
        });
      }
    },
    async loadProducts() {
      var _a;
      this.loading = true;
      try {
        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        };
        if (this.activeCategory) {
          params.categoryId = this.activeCategory;
        }
        if (this.searchKeyword && this.searchKeyword.trim()) {
          params.name = this.searchKeyword.trim();
        }
        common_vendor.index.__f__("log", "at pages/product/product.vue:245", "请求参数:", params);
        const res = await this.$request.get("/goods/list", params);
        common_vendor.index.__f__("log", "at pages/product/product.vue:249", "API响应:", res);
        common_vendor.index.__f__("log", "at pages/product/product.vue:250", "商品列表原始数据:", (_a = res.data) == null ? void 0 : _a.list);
        if (res && res.code === "200") {
          const productListData = res.data.list || [];
          common_vendor.index.__f__("log", "at pages/product/product.vue:254", "商品数据详情:", productListData);
          productListData.forEach((product, index) => {
            common_vendor.index.__f__("log", "at pages/product/product.vue:258", `商品${index + 1}:`, {
              id: product.id,
              name: product.name,
              descr: product.descr,
              specials: product.specials,
              price: product.price,
              store: product.store,
              img: product.img
            });
          });
          if (this.pageNum === 1) {
            this.productList = productListData;
          } else {
            this.productList = [...this.productList, ...productListData];
          }
          this.hasMore = this.productList.length < (res.data.total || 0);
        } else {
          common_vendor.index.__f__("log", "at pages/product/product.vue:279", "API返回失败:", res);
          common_vendor.index.showToast({
            title: res.msg || "加载失败",
            icon: "none"
          });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/product/product.vue:286", "加载商品失败:", error);
        common_vendor.index.showToast({
          title: "网络错误，请重试",
          icon: "none"
        });
      } finally {
        this.loading = false;
      }
    },
    // 立即购买 - 直接购买，不跳转详情
    buyNow(product) {
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${product.id}`
      });
    },
    changeCategory(categoryId) {
      this.activeCategory = categoryId;
      this.pageNum = 1;
      this.loadProducts();
    },
    // 修复搜索方法
    searchProducts() {
      this.pageNum = 1;
      this.hasMore = true;
      this.loadProducts();
    },
    // 添加输入防抖
    handleSearchInput() {
      if (this.searchTimer) {
        clearTimeout(this.searchTimer);
      }
      this.searchTimer = setTimeout(() => {
        this.searchProducts();
      }, 500);
    },
    // 清除搜索
    clearSearch() {
      this.searchKeyword = "";
      this.pageNum = 1;
      this.loadProducts();
    },
    loadMore() {
      if (this.hasMore && !this.loading && !this.searchKeyword) {
        this.pageNum++;
        this.loadProducts();
      }
    },
    getImageUrl: utils_image.getImageUrl,
    // 查看商品详情 - 只跳转，不购买
    viewProductDetail(productId) {
      if (productId) {
        common_vendor.index.navigateTo({
          url: `/pages/product/detail?id=${productId}`
        });
      } else {
        common_vendor.index.showToast({
          title: "商品ID错误",
          icon: "none"
        });
      }
    },
    onImageError(e) {
      common_vendor.index.__f__("log", "at pages/product/product.vue:360", "图片加载失败:", e);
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
      type: "search",
      size: "18",
      color: "#999"
    }),
    b: common_vendor.o((...args) => $options.searchProducts && $options.searchProducts(...args), "37"),
    c: common_vendor.o([($event) => $data.searchKeyword = $event.detail.value, (...args) => $options.handleSearchInput && $options.handleSearchInput(...args)], "f2"),
    d: $data.searchKeyword,
    e: $data.searchKeyword
  }, $data.searchKeyword ? {
    f: common_vendor.p({
      type: "clear",
      size: "16",
      color: "#999"
    }),
    g: common_vendor.o((...args) => $options.clearSearch && $options.clearSearch(...args), "f5")
  } : {}, {
    h: $data.activeCategory === "" ? 1 : "",
    i: common_vendor.o(($event) => $options.changeCategory(""), "a2"),
    j: $data.activeCategory === "1" ? 1 : "",
    k: common_vendor.o(($event) => $options.changeCategory("1"), "4b"),
    l: $data.activeCategory === "2" ? 1 : "",
    m: common_vendor.o(($event) => $options.changeCategory("2"), "65"),
    n: $data.activeCategory === "3" ? 1 : "",
    o: common_vendor.o(($event) => $options.changeCategory("3"), "6a"),
    p: $data.activeCategory === "4" ? 1 : "",
    q: common_vendor.o(($event) => $options.changeCategory("4"), "69"),
    r: $data.activeCategory === "5" ? 1 : "",
    s: common_vendor.o(($event) => $options.changeCategory("5"), "1f"),
    t: $data.activeCategory === "6" ? 1 : "",
    v: common_vendor.o(($event) => $options.changeCategory("6"), "b2"),
    w: $data.searchKeyword && $data.productList.length > 0
  }, $data.searchKeyword && $data.productList.length > 0 ? {
    x: common_vendor.t($data.searchKeyword),
    y: common_vendor.t($data.productList.length)
  } : {}, {
    z: common_vendor.f($data.productList, (product, k0, i0) => {
      return common_vendor.e({
        a: $options.getImageUrl(product.img),
        b: common_vendor.o((...args) => $options.onImageError && $options.onImageError(...args), product.id),
        c: common_vendor.o(($event) => $options.viewProductDetail(product.id), product.id),
        d: common_vendor.t(product.name || "商品名称"),
        e: common_vendor.o(($event) => $options.viewProductDetail(product.id), product.id),
        f: common_vendor.t(product.descr || "新鲜农产品"),
        g: common_vendor.o(($event) => $options.viewProductDetail(product.id), product.id),
        h: product.specials
      }, product.specials ? {
        i: common_vendor.t(product.specials)
      } : {}, {
        j: common_vendor.t(product.price || "0.00"),
        k: common_vendor.t(product.unit || "斤"),
        l: common_vendor.t(product.store || 0),
        m: common_vendor.t(product.sold || 0),
        n: "ecad48fe-2-" + i0,
        o: common_vendor.o(($event) => $options.addToCart(product), product.id),
        p: common_vendor.o(($event) => $options.buyNow(product), product.id),
        q: product.id
      });
    }),
    A: common_vendor.p({
      type: "cart",
      size: "16",
      color: "#fff"
    }),
    B: $data.hasMore && !$data.searchKeyword
  }, $data.hasMore && !$data.searchKeyword ? {
    C: common_vendor.o((...args) => $options.loadMore && $options.loadMore(...args), "41")
  } : {}, {
    D: $data.productList.length === 0 && $data.searchKeyword && !$data.loading
  }, $data.productList.length === 0 && $data.searchKeyword && !$data.loading ? {
    E: common_vendor.p({
      type: "search",
      size: "60",
      color: "#ccc"
    }),
    F: common_vendor.t($data.searchKeyword),
    G: common_vendor.o((...args) => $options.clearSearch && $options.clearSearch(...args), "3a")
  } : {}, {
    H: $data.productList.length === 0 && !$data.searchKeyword && !$data.loading
  }, $data.productList.length === 0 && !$data.searchKeyword && !$data.loading ? {
    I: common_vendor.p({
      type: "shop",
      size: "60",
      color: "#ccc"
    })
  } : {}, {
    J: $data.loading
  }, $data.loading ? {} : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/product/product.js.map
