"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_config = require("../../utils/config.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      statusBarHeight: 20,
      merchantId: null,
      merchantInfo: {},
      shopDisabled: false,
      products: [],
      categories: [],
      activeTab: "goods",
      sortBy: "default",
      viewMode: "grid",
      searchKeyword: "",
      pageNum: 1,
      pageSize: 10,
      hasMore: true,
      loading: false,
      isFollowed: false,
      selectedCategoryId: null,
      categoryProducts: [],
      categoryPageNum: 1,
      categoryHasMore: true,
      categoryLoading: false
    };
  },
  onLoad(options) {
    const systemInfo = common_vendor.index.getSystemInfoSync();
    this.statusBarHeight = systemInfo.statusBarHeight || 20;
    this.merchantId = options.merchantId;
    if (this.merchantId) {
      this.loadMerchantInfo();
      this.loadCategories();
      this.loadProducts();
      this.checkFollowStatus();
    }
  },
  onPullDownRefresh() {
    this.resetData();
    this.loadMerchantInfo();
    this.loadCategories();
    this.loadProducts();
    this.checkFollowStatus();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  methods: {
    goHome() {
      common_vendor.index.switchTab({
        url: "/pages/index/index"
      });
    },
    goBack() {
      common_vendor.index.navigateBack();
    },
    showMoreMenu() {
      common_vendor.index.showActionSheet({
        itemList: ["分享店铺", "举报店铺"],
        success: (res) => {
          if (res.tapIndex === 0) {
            this.shareStore();
          }
        }
      });
    },
    async loadMerchantInfo() {
      try {
        const res = await this.$request.get(`/merchant/info/${this.merchantId}`);
        if (res && res.code === "403") {
          this.shopDisabled = true;
          return;
        }
        if (res && res.code === "200") {
          this.merchantInfo = res.data || {};
          common_vendor.index.setNavigationBarTitle({
            title: this.merchantInfo.shopName || "店铺详情"
          });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/merchant/store.vue:394", "加载商家信息失败:", error);
      }
    },
    async loadCategories() {
      try {
        const res = await this.$request.get(`/merchant/categories/${this.merchantId}`);
        if (res && res.code === "200") {
          this.categories = res.data || [];
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/merchant/store.vue:405", "加载分类失败:", error);
      }
    },
    async loadProducts() {
      if (this.loading)
        return;
      this.loading = true;
      try {
        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        };
        if (this.searchKeyword && this.searchKeyword.trim()) {
          params.name = this.searchKeyword.trim();
        }
        if (this.sortBy !== "default") {
          params.sortBy = this.sortBy;
        }
        const res = await this.$request.get(`/goods/byMerchant/${this.merchantId}`, params);
        if (res && res.code === "200") {
          const pageData = res.data;
          const list = pageData.records || pageData.list || pageData || [];
          if (this.pageNum === 1) {
            this.products = list;
          } else {
            this.products = [...this.products, ...list];
          }
          this.hasMore = list.length >= this.pageSize;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/merchant/store.vue:442", "加载商品失败:", error);
      } finally {
        this.loading = false;
      }
    },
    loadMore() {
      if (this.hasMore && !this.loading) {
        this.pageNum++;
        this.loadProducts();
      }
    },
    resetData() {
      this.pageNum = 1;
      this.products = [];
      this.hasMore = true;
    },
    switchTab(tab) {
      this.activeTab = tab;
      if (tab === "category" && this.categoryProducts.length === 0) {
        this.loadCategoryProducts();
      }
    },
    changeSort(sort) {
      this.sortBy = sort;
      this.resetData();
      this.loadProducts();
    },
    togglePriceSort() {
      if (this.sortBy === "priceAsc") {
        this.sortBy = "priceDesc";
      } else {
        this.sortBy = "priceAsc";
      }
      this.resetData();
      this.loadProducts();
    },
    toggleViewMode() {
      this.viewMode = this.viewMode === "grid" ? "list" : "grid";
    },
    handleSearch() {
      this.resetData();
      this.loadProducts();
    },
    selectCategory(categoryId, categoryName) {
      common_vendor.index.navigateTo({
        url: `/pages/goods/list?merchantId=${this.merchantId}&category=${categoryId}&name=${encodeURIComponent(categoryName)}`
      });
    },
    selectCategoryInStore(categoryId) {
      if (this.selectedCategoryId === categoryId)
        return;
      this.selectedCategoryId = categoryId;
      this.categoryPageNum = 1;
      this.categoryProducts = [];
      this.categoryHasMore = true;
      this.loadCategoryProducts();
    },
    async loadCategoryProducts() {
      if (this.categoryLoading)
        return;
      this.categoryLoading = true;
      try {
        const params = {
          pageNum: this.categoryPageNum,
          pageSize: this.pageSize
        };
        if (this.selectedCategoryId) {
          params.categoryId = this.selectedCategoryId;
        }
        const res = await this.$request.get(`/goods/byMerchant/${this.merchantId}`, params);
        if (res && res.code === "200") {
          const pageData = res.data;
          const list = pageData.records || pageData.list || pageData || [];
          if (this.categoryPageNum === 1) {
            this.categoryProducts = list;
          } else {
            this.categoryProducts = [...this.categoryProducts, ...list];
          }
          this.categoryHasMore = list.length >= this.pageSize;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/merchant/store.vue:537", "加载分类商品失败:", error);
      } finally {
        this.categoryLoading = false;
      }
    },
    loadCategoryMore() {
      if (this.categoryHasMore && !this.categoryLoading) {
        this.categoryPageNum++;
        this.loadCategoryProducts();
      }
    },
    goToProductDetail(goodsId) {
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${goodsId}`
      });
    },
    addToCart(product) {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      const cartData = {
        userId: user.id,
        goodsId: product.id,
        num: 1,
        price: product.price,
        total: product.price,
        selected: false
      };
      this.$request.post("/cart/add", cartData).then((res) => {
        if (res && res.code === "200") {
          common_vendor.index.showToast({ title: "已加入购物车", icon: "success" });
        } else {
          common_vendor.index.showToast({ title: res.msg || "添加失败", icon: "none" });
        }
      }).catch((err) => {
        common_vendor.index.__f__("error", "at pages/merchant/store.vue:579", "添加购物车失败:", err);
        common_vendor.index.showToast({ title: "添加失败", icon: "none" });
      });
    },
    async toggleFollow() {
      const token = common_vendor.index.getStorageSync("token");
      if (!token) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      try {
        if (this.isFollowed) {
          await this.$request.delete("/merchant/favorite/remove", {
            merchantId: this.merchantId
          });
          this.isFollowed = false;
          common_vendor.index.showToast({ title: "已取消关注", icon: "success" });
        } else {
          await this.$request.post("/merchant/favorite/add", {
            merchantId: this.merchantId,
            shopName: this.merchantInfo.shopName || "",
            logo: this.merchantInfo.logo || ""
          });
          this.isFollowed = true;
          common_vendor.index.showToast({ title: "关注成功", icon: "success" });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/merchant/store.vue:608", "操作失败:", error);
        common_vendor.index.showToast({ title: "操作失败", icon: "none" });
      }
    },
    async checkFollowStatus() {
      const token = common_vendor.index.getStorageSync("token");
      if (!token || !this.merchantId)
        return;
      try {
        const res = await this.$request.get("/merchant/favorite/check", {
          merchantId: this.merchantId
        });
        if (res && res.code === "200") {
          this.isFollowed = res.data === true || res.data === 1;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/merchant/store.vue:625", "检查关注状态失败:", error);
      }
    },
    shareStore() {
      common_vendor.index.showModal({
        title: "分享店铺",
        content: `分享「${this.merchantInfo.shopName || "这家店铺"}」给好友`,
        confirmText: "复制链接",
        success: (res) => {
          if (res.confirm) {
            common_vendor.index.setClipboardData({
              data: `快来逛逛${this.merchantInfo.shopName || "这家店铺"}吧！`,
              success: () => {
                common_vendor.index.showToast({ title: "链接已复制", icon: "success" });
              }
            });
          }
        }
      });
    },
    getImageUrl: utils_image.getImageUrl,
    getShopLogo: utils_image.getShopLogo,
    getBgImage(bgImage) {
      if (!bgImage)
        return "/static/images/banner1.png";
      if (bgImage.startsWith("http"))
        return bgImage;
      return `${utils_config.BASE_URL}/api/files/preview/${bgImage}`;
    },
    formatFans(count) {
      if (!count)
        return "0";
      if (count >= 1e4) {
        return (count / 1e4).toFixed(1) + "w";
      }
      return count.toString();
    },
    formatSales(sales) {
      if (!sales)
        return "0";
      if (sales >= 1e4) {
        return Math.floor(sales / 1e4) + "0w";
      }
      if (sales >= 1e3) {
        return Math.floor(sales / 1e3) + "000";
      }
      return sales.toString();
    },
    formatSold(sold) {
      if (!sold)
        return "0";
      if (sold >= 1e4) {
        return (sold / 1e4).toFixed(1) + "w";
      }
      return sold.toString();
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
    b: common_vendor.o((...args) => $options.goHome && $options.goHome(...args), "c1")
  } : common_vendor.e({
    c: common_vendor.p({
      type: "left",
      size: "20",
      color: "#0f5238"
    }),
    d: common_vendor.o((...args) => $options.goBack && $options.goBack(...args), "eb"),
    e: common_vendor.p({
      type: "search",
      size: "16",
      color: "#707973"
    }),
    f: common_vendor.o((...args) => $options.handleSearch && $options.handleSearch(...args), "83"),
    g: $data.searchKeyword,
    h: common_vendor.o(($event) => $data.searchKeyword = $event.detail.value, "88"),
    i: common_vendor.p({
      type: "more-filled",
      size: "20",
      color: "#0f5238"
    }),
    j: common_vendor.o((...args) => $options.showMoreMenu && $options.showMoreMenu(...args), "ca"),
    k: $data.statusBarHeight + "px",
    l: $options.getBgImage($data.merchantInfo.bgImage),
    m: $options.getShopLogo($data.merchantInfo.logo),
    n: common_vendor.t($data.merchantInfo.shopName || "店铺名称"),
    o: common_vendor.p({
      type: "star-filled",
      size: "14",
      color: "#e9c46a"
    }),
    p: common_vendor.t($data.merchantInfo.rating || "5.0"),
    q: common_vendor.t($options.formatFans($data.merchantInfo.fansCount)),
    r: common_vendor.p({
      type: $data.isFollowed ? "heart-filled" : "heart",
      size: "16",
      color: "#fff"
    }),
    s: common_vendor.t($data.isFollowed ? "已关注" : "关注店铺"),
    t: $data.isFollowed ? 1 : "",
    v: common_vendor.o((...args) => $options.toggleFollow && $options.toggleFollow(...args), "33"),
    w: common_vendor.p({
      type: "redo",
      size: "18",
      color: "#404943"
    }),
    x: common_vendor.o((...args) => $options.shareStore && $options.shareStore(...args), "8f"),
    y: common_vendor.p({
      type: "checkbox",
      size: "16",
      color: "#0f5238"
    }),
    z: common_vendor.t($options.formatSales($data.merchantInfo.totalSales)),
    A: common_vendor.p({
      type: "loop",
      size: "16",
      color: "#0f5238"
    }),
    B: $data.activeTab === "goods" ? 1 : "",
    C: common_vendor.o(($event) => $options.switchTab("goods"), "ab"),
    D: $data.activeTab === "category" ? 1 : "",
    E: common_vendor.o(($event) => $options.switchTab("category"), "e1"),
    F: $data.activeTab === "goods"
  }, $data.activeTab === "goods" ? {
    G: $data.sortBy === "default" ? 1 : "",
    H: common_vendor.o(($event) => $options.changeSort("default"), "d4"),
    I: $data.sortBy === "sales" ? 1 : "",
    J: common_vendor.o(($event) => $options.changeSort("sales"), "69"),
    K: $data.sortBy === "newest" ? 1 : "",
    L: common_vendor.o(($event) => $options.changeSort("newest"), "96"),
    M: common_vendor.p({
      type: $data.sortBy === "priceAsc" ? "up" : $data.sortBy === "priceDesc" ? "down" : "bottom",
      size: "12",
      color: "#404943"
    }),
    N: $data.sortBy === "priceAsc" || $data.sortBy === "priceDesc" ? 1 : "",
    O: common_vendor.o((...args) => $options.togglePriceSort && $options.togglePriceSort(...args), "bf"),
    P: $data.viewMode === "grid" ? 1 : "",
    Q: common_vendor.o((...args) => $options.toggleViewMode && $options.toggleViewMode(...args), "fd")
  } : {}, {
    R: $data.activeTab === "category"
  }, $data.activeTab === "category" ? common_vendor.e({
    S: $data.selectedCategoryId === null ? 1 : "",
    T: common_vendor.o(($event) => $options.selectCategoryInStore(null), "61"),
    U: common_vendor.f($data.categories, (cat, index, i0) => {
      return {
        a: common_vendor.t(cat.name),
        b: $data.selectedCategoryId === cat.id ? 1 : "",
        c: index,
        d: common_vendor.o(($event) => $options.selectCategoryInStore(cat.id), index)
      };
    }),
    V: common_vendor.f($data.categoryProducts, (product, k0, i0) => {
      return common_vendor.e({
        a: $options.getImageUrl(product.img),
        b: product.sold > 100
      }, product.sold > 100 ? {} : {}, {
        c: common_vendor.t(product.name),
        d: product.descr || product.specials
      }, product.descr || product.specials ? {
        e: common_vendor.t(product.descr || product.specials)
      } : {}, {
        f: common_vendor.t(product.price),
        g: common_vendor.t($options.formatSold(product.sold)),
        h: "78ba61ff-9-" + i0,
        i: common_vendor.o(($event) => $options.addToCart(product), product.id),
        j: product.id,
        k: common_vendor.o(($event) => $options.goToProductDetail(product.id), product.id)
      });
    }),
    W: common_vendor.p({
      type: "cart",
      size: "16",
      color: "#fff"
    }),
    X: $data.categoryLoading && $data.categoryProducts.length > 0
  }, $data.categoryLoading && $data.categoryProducts.length > 0 ? {} : {}, {
    Y: !$data.categoryLoading && !$data.categoryHasMore && $data.categoryProducts.length > 0
  }, !$data.categoryLoading && !$data.categoryHasMore && $data.categoryProducts.length > 0 ? {} : {}, {
    Z: !$data.categoryLoading && $data.categoryProducts.length === 0
  }, !$data.categoryLoading && $data.categoryProducts.length === 0 ? {
    aa: common_vendor.p({
      type: "shop",
      size: "80",
      color: "#c7c7c7"
    })
  } : {}, {
    ab: common_vendor.o((...args) => $options.loadCategoryMore && $options.loadCategoryMore(...args), "eb")
  }) : {}, {
    ac: $data.activeTab === "goods"
  }, $data.activeTab === "goods" ? {
    ad: common_vendor.f($data.products, (product, k0, i0) => {
      return common_vendor.e({
        a: $options.getImageUrl(product.img),
        b: product.sold > 100
      }, product.sold > 100 ? {} : {}, {
        c: common_vendor.t(product.name),
        d: product.descr || product.specials
      }, product.descr || product.specials ? {
        e: common_vendor.t(product.descr || product.specials)
      } : {}, {
        f: common_vendor.t(product.price),
        g: common_vendor.t($options.formatSold(product.sold)),
        h: "78ba61ff-11-" + i0,
        i: common_vendor.o(($event) => $options.addToCart(product), product.id),
        j: product.id,
        k: common_vendor.o(($event) => $options.goToProductDetail(product.id), product.id)
      });
    }),
    ae: common_vendor.p({
      type: "cart",
      size: "16",
      color: "#fff"
    }),
    af: $data.viewMode === "grid" ? 1 : "",
    ag: $data.viewMode === "list" ? 1 : ""
  } : {}, {
    ah: $data.loading && $data.products.length > 0
  }, $data.loading && $data.products.length > 0 ? {} : {}, {
    ai: !$data.loading && !$data.hasMore && $data.products.length > 0
  }, !$data.loading && !$data.hasMore && $data.products.length > 0 ? {} : {}, {
    aj: !$data.loading && $data.products.length === 0 && $data.activeTab === "goods"
  }, !$data.loading && $data.products.length === 0 && $data.activeTab === "goods" ? {
    ak: common_vendor.p({
      type: "shop",
      size: "80",
      color: "#c7c7c7"
    })
  } : {}, {
    al: common_vendor.o((...args) => $options.loadMore && $options.loadMore(...args), "0e"),
    am: $data.statusBarHeight + 44 + "px"
  }));
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-78ba61ff"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/merchant/store.js.map
