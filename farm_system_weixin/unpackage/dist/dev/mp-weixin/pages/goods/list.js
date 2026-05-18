"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      pageTitle: "商品列表",
      categoryId: null,
      categoryName: "",
      keyword: "",
      type: "",
      products: [],
      showSearch: false,
      searchKeyword: "",
      sortBy: "default",
      searchTimer: null,
      loading: false,
      requestId: 0
    };
  },
  onLoad(options) {
    common_vendor.index.__f__("log", "at pages/goods/list.vue:139", "接收到的参数:", options);
    const categoryParam = options.category || options.categoryId;
    this.categoryId = categoryParam ? parseInt(categoryParam) : null;
    this.categoryName = options.name ? decodeURIComponent(options.name) : options.categoryName ? decodeURIComponent(options.categoryName) : "";
    this.keyword = options.keyword ? decodeURIComponent(options.keyword) : "";
    this.searchKeyword = this.keyword;
    this.type = options.type || "";
    common_vendor.index.__f__("log", "at pages/goods/list.vue:149", "解析后的参数:", {
      categoryId: this.categoryId,
      categoryName: this.categoryName,
      keyword: this.keyword,
      type: this.type
    });
    if (this.categoryName) {
      this.pageTitle = this.categoryName;
      common_vendor.index.setNavigationBarTitle({
        title: this.categoryName
      });
    } else if (this.keyword) {
      this.pageTitle = "搜索结果";
      common_vendor.index.setNavigationBarTitle({
        title: "搜索结果"
      });
    } else if (this.type === "new") {
      this.pageTitle = "新品上架";
      common_vendor.index.setNavigationBarTitle({
        title: "新品上架"
      });
    }
    this.loadProducts();
  },
  onPullDownRefresh() {
    this.loadProducts().finally(() => {
      common_vendor.index.stopPullDownRefresh();
    });
  },
  onUnload() {
    if (this.searchTimer) {
      clearTimeout(this.searchTimer);
      this.searchTimer = null;
    }
    this.loading = false;
    this.requestId++;
  },
  methods: {
    async loadProducts() {
      var _a;
      if (this.loading) {
        common_vendor.index.__f__("log", "at pages/goods/list.vue:195", "请求进行中，跳过重复请求");
        return;
      }
      const currentRequestId = ++this.requestId;
      this.loading = true;
      try {
        common_vendor.index.showLoading({
          title: "加载中..."
        });
        const params = {
          pageNum: 1,
          pageSize: 100
        };
        common_vendor.index.__f__("log", "at pages/goods/list.vue:214", "当前状态:", {
          searchKeyword: this.searchKeyword,
          categoryId: this.categoryId,
          sortBy: this.sortBy
        });
        if (this.searchKeyword && this.searchKeyword.trim()) {
          params.name = this.searchKeyword.trim();
          common_vendor.index.__f__("log", "at pages/goods/list.vue:222", "使用搜索关键词:", params.name);
        } else if (this.categoryId) {
          params.categoryId = this.categoryId;
          common_vendor.index.__f__("log", "at pages/goods/list.vue:225", "使用分类ID:", params.categoryId);
        }
        if (this.sortBy !== "default") {
          params.sortBy = this.sortBy;
        }
        common_vendor.index.__f__("log", "at pages/goods/list.vue:232", "请求参数:", params, "请求ID:", currentRequestId);
        const res = await this.$request.get("/goods/list", params);
        if (currentRequestId !== this.requestId) {
          common_vendor.index.__f__("log", "at pages/goods/list.vue:238", "忽略过期的请求响应，当前ID:", this.requestId, "响应ID:", currentRequestId);
          return;
        }
        common_vendor.index.hideLoading();
        if (res && res.code === "200") {
          let products = ((_a = res.data) == null ? void 0 : _a.list) || res.data || [];
          if (this.type === "new") {
            products = products.slice(0, 20);
          }
          this.products = products.map((item, index) => ({
            ...item,
            tag: this.getTag(index)
          }));
          common_vendor.index.__f__("log", "at pages/goods/list.vue:256", "加载商品成功:", this.products.length, "个");
        } else {
          common_vendor.index.__f__("error", "at pages/goods/list.vue:258", "API返回错误:", res);
          this.products = [];
        }
      } catch (error) {
        if (currentRequestId !== this.requestId) {
          common_vendor.index.__f__("log", "at pages/goods/list.vue:264", "忽略过期请求的错误");
          return;
        }
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/goods/list.vue:269", "加载商品失败:", error);
        common_vendor.index.showToast({
          title: "加载失败",
          icon: "none"
        });
        this.products = [];
      } finally {
        if (currentRequestId === this.requestId) {
          this.loading = false;
        }
      }
    },
    getTag(index) {
      const tags = ["今日抢鲜", "热销", "特惠", "新品", "推荐"];
      return index < 5 ? tags[index % tags.length] : "";
    },
    handleSearchInput() {
      if (this.searchTimer) {
        clearTimeout(this.searchTimer);
        this.searchTimer = null;
      }
      const keywordToSearch = this.searchKeyword;
      this.searchTimer = setTimeout(() => {
        if (this.searchKeyword === keywordToSearch) {
          this.handleSearch();
        }
        this.searchTimer = null;
      }, 500);
    },
    handleSearch() {
      if (this.searchTimer) {
        clearTimeout(this.searchTimer);
        this.searchTimer = null;
      }
      common_vendor.index.__f__("log", "at pages/goods/list.vue:312", "执行搜索:", this.searchKeyword);
      this.loadProducts();
    },
    clearSearch() {
      this.searchKeyword = "";
      this.loadProducts();
    },
    changeSort(sortType) {
      common_vendor.index.__f__("log", "at pages/goods/list.vue:323", "切换排序:", sortType);
      this.sortBy = sortType;
      this.loadProducts();
    },
    togglePriceSort() {
      if (this.sortBy === "priceAsc") {
        this.changeSort("priceDesc");
      } else {
        this.changeSort("priceAsc");
      }
    },
    goBack() {
      common_vendor.index.navigateBack();
    },
    viewProductDetail(productId) {
      if (!productId) {
        common_vendor.index.showToast({
          title: "商品ID错误",
          icon: "none"
        });
        return;
      }
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${productId}`
      });
    },
    addToCart(product) {
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id) {
        common_vendor.index.showToast({
          title: "请先登录",
          icon: "none"
        });
        return;
      }
      if (!product || !product.id) {
        common_vendor.index.showToast({
          title: "商品信息错误",
          icon: "none"
        });
        return;
      }
      this.$request.post("/cart/add", {
        userId: user.id,
        goodsId: product.id,
        num: 1
      }).then((res) => {
        if (res.code === "200") {
          common_vendor.index.showToast({
            title: "已加入菜篮",
            icon: "success"
          });
        } else {
          common_vendor.index.showToast({
            title: res.msg || "添加失败",
            icon: "none"
          });
        }
      }).catch((err) => {
        common_vendor.index.showToast({
          title: "添加失败",
          icon: "none"
        });
      });
    },
    buyNow(product) {
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id) {
        common_vendor.index.showToast({
          title: "请先登录",
          icon: "none"
        });
        return;
      }
      if (!product || !product.id) {
        common_vendor.index.showToast({
          title: "商品信息错误",
          icon: "none"
        });
        return;
      }
      const orderData = {
        goodsId: product.id,
        goodsName: product.name,
        goodsImg: product.img,
        price: product.price,
        num: 1,
        unit: product.unit
      };
      const jsonData = encodeURIComponent(JSON.stringify([orderData]));
      if (jsonData.length > 500) {
        common_vendor.index.navigateTo({
          url: `/pages/settle/settle?goodsId=${product.id}&quantity=1`
        });
      } else {
        common_vendor.index.navigateTo({
          url: `/pages/settle/settle?goods=${jsonData}`
        });
      }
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
  return common_vendor.e({
    a: common_vendor.p({
      type: "search",
      size: "16",
      color: "#707973"
    }),
    b: common_vendor.o([($event) => $data.searchKeyword = $event.detail.value, (...args) => $options.handleSearchInput && $options.handleSearchInput(...args)], "f2"),
    c: common_vendor.o((...args) => $options.handleSearch && $options.handleSearch(...args), "fa"),
    d: $data.searchKeyword,
    e: $data.searchKeyword
  }, $data.searchKeyword ? {
    f: common_vendor.o((...args) => $options.clearSearch && $options.clearSearch(...args), "0f")
  } : {}, {
    g: !$data.searchKeyword
  }, !$data.searchKeyword ? {
    h: $data.sortBy === "default" ? 1 : "",
    i: common_vendor.o(($event) => $options.changeSort("default"), "83"),
    j: $data.sortBy === "sales" ? 1 : "",
    k: common_vendor.o(($event) => $options.changeSort("sales"), "25"),
    l: common_vendor.p({
      type: "up",
      size: "10",
      color: $data.sortBy === "priceAsc" ? "#0f5238" : "#999"
    }),
    m: common_vendor.p({
      type: "down",
      size: "10",
      color: $data.sortBy === "priceDesc" ? "#0f5238" : "#999"
    }),
    n: $data.sortBy && $data.sortBy.startsWith("price") ? 1 : "",
    o: common_vendor.o((...args) => $options.togglePriceSort && $options.togglePriceSort(...args), "2e"),
    p: $data.sortBy === "newest" ? 1 : "",
    q: common_vendor.o(($event) => $options.changeSort("newest"), "ad")
  } : {}, {
    r: $data.products.length > 0
  }, $data.products.length > 0 ? {
    s: common_vendor.f($data.products, (product, k0, i0) => {
      return common_vendor.e({
        a: $options.getImageUrl(product.img),
        b: product.tag
      }, product.tag ? {
        c: common_vendor.t(product.tag)
      } : {}, {
        d: common_vendor.o(($event) => $options.viewProductDetail(product.id), product.id),
        e: "b26b3416-3-" + i0,
        f: common_vendor.t(product.shopName || "绿谷农场直供"),
        g: common_vendor.t(product.name),
        h: common_vendor.t(product.descr || "新鲜优质农产品"),
        i: common_vendor.t(product.price),
        j: common_vendor.t(product.unit || "件"),
        k: common_vendor.o(($event) => $options.addToCart(product), product.id),
        l: common_vendor.o(($event) => $options.buyNow(product), product.id),
        m: product.id
      });
    }),
    t: common_vendor.p({
      type: "shop",
      size: "12",
      color: "#0f5238"
    })
  } : {
    v: common_vendor.p({
      type: "shop",
      size: "60",
      color: "#c7c7c7"
    })
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/goods/list.js.map
