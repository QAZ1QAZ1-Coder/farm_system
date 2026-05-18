"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_location = require("../../utils/location.js");
const utils_image = require("../../utils/image.js");
const common_assets = require("../../common/assets.js");
const _sfc_main = {
  data() {
    return {
      searchKeyword: "",
      locationText: "定位中...",
      isLocating: false,
      categories: [],
      newProducts: [],
      flashSaleProducts: []
    };
  },
  onLoad() {
    this.initLocation();
    this.loadCategories();
    this.loadHomeData();
  },
  onPullDownRefresh() {
    this.loadCategories();
    this.loadHomeData();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 800);
  },
  methods: {
    /**
     * 初始化定位
     * 优先使用缓存，减少API调用
     */
    async initLocation() {
      const cached = utils_location.locationUtil.getLocationCache();
      if (cached && cached.simpleAddress) {
        common_vendor.index.__f__("log", "at pages/index/index.vue:164", "【首页】使用缓存定位:", cached.simpleAddress);
        this.locationText = cached.simpleAddress;
        return;
      }
      try {
        this.isLocating = true;
        const simpleAddress = await utils_location.locationUtil.getSimpleAddress();
        this.locationText = simpleAddress;
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/index/index.vue:175", "初始化定位失败:", error);
        this.locationText = utils_location.locationUtil.DEFAULT_CITY;
      } finally {
        this.isLocating = false;
      }
    },
    /**
     * 刷新定位（强制刷新）
     */
    async refreshLocation() {
      if (this.isLocating) {
        common_vendor.index.__f__("log", "at pages/index/index.vue:187", "【首页】正在定位中，跳过重复请求");
        return;
      }
      common_vendor.index.showLoading({
        title: "定位中...",
        mask: true
      });
      this.isLocating = true;
      try {
        const simpleAddress = await utils_location.locationUtil.getSimpleAddress(true);
        this.locationText = simpleAddress;
        common_vendor.index.showToast({
          title: "定位成功",
          icon: "success",
          duration: 1500
        });
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/index/index.vue:209", "刷新定位失败:", error);
        let errorMsg = "定位失败";
        if (error.message && error.message.includes("拒绝授权")) {
          errorMsg = "请开启定位权限";
        } else if (error.errMsg && error.errMsg.includes("auth deny")) {
          errorMsg = "请开启定位权限";
        }
        common_vendor.index.showToast({
          title: errorMsg,
          icon: "none",
          duration: 2e3
        });
        this.locationText = "点击重新定位";
      } finally {
        this.isLocating = false;
        common_vendor.index.hideLoading();
      }
    },
    async loadHomeData() {
      try {
        const res = await this.$request.get("/goods/list");
        common_vendor.index.__f__("log", "at pages/index/index.vue:234", "加载首页商品响应:", res);
        if (res && (res.code === "200" || res.code === 200)) {
          const list = res.data.list || [];
          this.newProducts = list.slice(0, 4).map((item) => ({
            id: item.id,
            goodsName: item.name,
            price: item.price || "0",
            unit: item.unit || "斤",
            goodsImg: item.img,
            descr: item.descr || "",
            specials: item.specials || "",
            isNew: true
          }));
          this.flashSaleProducts = list.slice(0, 6).map((item, index) => ({
            id: item.id,
            goodsName: item.name,
            price: item.price || "0",
            unit: item.unit || "斤",
            goodsImg: item.img,
            discount: ["5", "6.8", "限时", "立减", "特惠", "买1送1"][index % 6]
          }));
          common_vendor.index.__f__("log", "at pages/index/index.vue:255", "新品数据:", this.newProducts);
          common_vendor.index.__f__("log", "at pages/index/index.vue:256", "限时抢购数据:", this.flashSaleProducts);
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/index/index.vue:259", "加载首页商品失败:", err);
      }
    },
    async loadCategories() {
      try {
        const res = await this.$request.get("/category/selectAll");
        common_vendor.index.__f__("log", "at pages/index/index.vue:266", "加载分类响应:", res);
        if (res && (res.code === "200" || res.code === 200)) {
          this.categories = res.data || [];
          common_vendor.index.__f__("log", "at pages/index/index.vue:269", "分类数据:", this.categories);
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/index/index.vue:272", "加载分类失败:", err);
      }
    },
    getCategoryImage(categoryName) {
      const imageMap = {
        "蔬菜": "/static/category/蔬菜.png",
        "水果": "/static/category/水果.png",
        "农副产品": "/static/category/农副产品.png",
        "菌菇": "/static/category/菌菇.png",
        "水产": "/static/category/水产.png",
        "肉类": "/static/category/肉类.png"
      };
      return imageMap[categoryName] || "/static/images/product-default.png";
    },
    getImageUrl: utils_image.getImageUrl,
    async addToCart(goodsId) {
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
      common_vendor.index.showLoading({ title: "加入中..." });
      try {
        const res = await this.$request.post("/cart/add", {
          userId: user.id,
          goodsId,
          num: 1
        });
        common_vendor.index.hideLoading();
        if (res && res.code === "200") {
          common_vendor.index.showToast({
            title: "已加入购物车",
            icon: "success"
          });
        } else {
          common_vendor.index.showToast({
            title: (res == null ? void 0 : res.msg) || "加入失败",
            icon: "none"
          });
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/index/index.vue:329", "加入购物车失败:", error);
        common_vendor.index.showToast({
          title: "网络错误",
          icon: "none"
        });
      }
    },
    buyNow(goodsId) {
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
      common_vendor.index.navigateTo({
        url: `/pages/settle/settle?goodsId=${goodsId}&quantity=1`
      });
    },
    goToCategory(category) {
      common_vendor.index.navigateTo({
        url: `/pages/goods/list?category=${category.id}&name=${encodeURIComponent(category.name)}`
      });
    },
    goToDetail(id) {
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${id}`
      });
    },
    goToShop(id) {
      common_vendor.index.navigateTo({
        url: `/pages/merchant/store?id=${id}`
      });
    },
    viewAll(type) {
      common_vendor.index.navigateTo({
        url: `/pages/goods/list?type=${type}`
      });
    },
    onSearch() {
      if (this.searchKeyword.trim()) {
        const keyword = this.searchKeyword.trim();
        common_vendor.index.navigateTo({
          url: `/pages/goods/list?keyword=${encodeURIComponent(keyword)}`
        });
      }
    },
    // 清空搜索
    clearSearch() {
      this.searchKeyword = "";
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
      type: "location",
      size: "16",
      color: "#0f5238"
    }),
    b: !$data.isLocating
  }, !$data.isLocating ? {
    c: common_vendor.t($data.locationText)
  } : {}, {
    d: !$data.isLocating
  }, !$data.isLocating ? {
    e: common_vendor.p({
      type: "refresh",
      size: "14",
      color: "#0f5238"
    })
  } : {}, {
    f: common_vendor.o((...args) => $options.refreshLocation && $options.refreshLocation(...args), "d6"),
    g: common_vendor.p({
      type: "search",
      size: "16",
      color: "#707973"
    }),
    h: common_vendor.o((...args) => $options.onSearch && $options.onSearch(...args), "b4"),
    i: $data.searchKeyword,
    j: common_vendor.o(($event) => $data.searchKeyword = $event.detail.value, "87"),
    k: $data.searchKeyword
  }, $data.searchKeyword ? {
    l: common_vendor.o((...args) => $options.clearSearch && $options.clearSearch(...args), "1b")
  } : {}, {
    m: common_vendor.f($data.categories, (category, index, i0) => {
      return {
        a: $options.getCategoryImage(category.name),
        b: common_vendor.n("icon-" + index % 4),
        c: common_vendor.t(category.name),
        d: category.id,
        e: common_vendor.o(($event) => $options.goToCategory(category), category.id)
      };
    }),
    n: common_vendor.o(($event) => $options.viewAll("new"), "dc"),
    o: common_vendor.f($data.newProducts, (product, k0, i0) => {
      return common_vendor.e({
        a: $options.getImageUrl(product.goodsImg),
        b: common_vendor.t(product.goodsName),
        c: product.descr || product.specials
      }, product.descr || product.specials ? {
        d: common_vendor.t(product.descr || product.specials)
      } : {}, {
        e: common_vendor.t(product.price),
        f: common_vendor.o(($event) => $options.addToCart(product.id), product.id),
        g: common_vendor.o(($event) => $options.buyNow(product.id), product.id),
        h: product.id,
        i: common_vendor.o(($event) => $options.goToDetail(product.id), product.id)
      });
    }),
    p: common_assets._imports_0,
    q: common_vendor.f($data.flashSaleProducts, (product, index, i0) => {
      return common_vendor.e({
        a: $options.getImageUrl(product.goodsImg),
        b: product.discount
      }, product.discount ? {
        c: common_vendor.t(product.discount)
      } : {}, {
        d: common_vendor.t(product.goodsName),
        e: common_vendor.t(product.price),
        f: common_vendor.o(($event) => $options.buyNow(product.id), product.id),
        g: product.id,
        h: common_vendor.o(($event) => $options.goToDetail(product.id), product.id)
      });
    })
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/index/index.js.map
