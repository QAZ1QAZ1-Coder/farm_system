"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      favorites: [],
      searchKeyword: ""
    };
  },
  computed: {
    filteredFavorites() {
      if (!this.searchKeyword.trim()) {
        return this.favorites;
      }
      const keyword = this.searchKeyword.trim().toLowerCase();
      return this.favorites.filter(
        (item) => item.name && item.name.toLowerCase().includes(keyword) || item.shopName && item.shopName.toLowerCase().includes(keyword)
      );
    }
  },
  onLoad() {
    this.loadFavorites();
  },
  onPullDownRefresh() {
    this.loadFavorites();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  methods: {
    onSearchInput() {
    },
    onSearch() {
    },
    clearSearch() {
      this.searchKeyword = "";
    },
    // 加载收藏列表
    loadFavorites() {
      let list = common_vendor.index.getStorageSync("favorites") || [];
      if (list.length === 0) {
        this.favorites = [];
        return;
      }
      const needFetch = list.filter((item) => !item.shopName || !item.status);
      if (needFetch.length === 0) {
        this.favorites = list;
        return;
      }
      Promise.all(needFetch.map(
        (item) => this.$request.get(`/goods/selectById/${item.id}`).catch(() => null)
      )).then((results) => {
        const shopMap = {};
        const statusMap = {};
        results.forEach((res) => {
          if (res && res.code === "200" && res.data) {
            if (res.data.shopName) {
              shopMap[res.data.id] = res.data.shopName;
            }
            if (res.data.status) {
              statusMap[res.data.id] = res.data.status;
            }
          }
        });
        list = list.map((item) => ({
          ...item,
          shopName: item.shopName || shopMap[item.id] || "",
          status: item.status || statusMap[item.id] || "ON_SALE"
        }));
        this.favorites = list;
        common_vendor.index.setStorageSync("favorites", list);
      }).catch(() => {
        this.favorites = list;
      });
    },
    // 跳转到商品详情
    goToDetail(productId) {
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${productId}`
      });
    },
    // 加入购物车
    addToCart(product) {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        setTimeout(() => {
          common_vendor.index.navigateTo({ url: "/pages/login/login" });
        }, 1500);
        return;
      }
      const cartData = {
        userId: user.id,
        goodsId: product.id,
        num: 1
      };
      common_vendor.index.showLoading({ title: "添加.." });
      this.$request.post("/cart/add", cartData).then((res) => {
        common_vendor.index.hideLoading();
        if (res && res.code === "200") {
          common_vendor.index.showToast({ title: "已加入购物车", icon: "success" });
        } else {
          common_vendor.index.showToast({ title: res.msg || "加入购物车失败", icon: "none" });
        }
      }).catch((error) => {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/user/favorites.vue:193", "加入购物车失败", error);
        common_vendor.index.showToast({ title: "加入购物车失败", icon: "none" });
      });
    },
    // 立即购买
    buyNow(product) {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        setTimeout(() => {
          common_vendor.index.navigateTo({ url: "/pages/login/login" });
        }, 1500);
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
      common_vendor.index.navigateTo({
        url: `/pages/settle/settle?goods=${encodeURIComponent(JSON.stringify([orderData]))}`
      });
    },
    // 移除收藏
    removeFavorite(productId, index) {
      common_vendor.index.showModal({
        title: "确认移除",
        content: "确定要从收藏中移除该商品吗？",
        confirmText: "确定",
        cancelText: "取消",
        success: (res) => {
          if (res.confirm) {
            let favorites = common_vendor.index.getStorageSync("favorites") || [];
            favorites = favorites.filter((item) => item.id !== productId);
            common_vendor.index.setStorageSync("favorites", favorites);
            this.favorites = favorites;
            common_vendor.index.showToast({ title: "已移除", icon: "success" });
          }
        }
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
  return common_vendor.e({
    a: common_vendor.p({
      type: "search",
      size: "16",
      color: "#707973"
    }),
    b: common_vendor.o([($event) => $data.searchKeyword = $event.detail.value, (...args) => $options.onSearchInput && $options.onSearchInput(...args)], "42"),
    c: common_vendor.o((...args) => $options.onSearch && $options.onSearch(...args), "11"),
    d: $data.searchKeyword,
    e: $data.searchKeyword
  }, $data.searchKeyword ? {
    f: common_vendor.p({
      type: "clear",
      size: "16",
      color: "#999"
    }),
    g: common_vendor.o((...args) => $options.clearSearch && $options.clearSearch(...args), "b8")
  } : {}, {
    h: $data.searchKeyword.trim()
  }, $data.searchKeyword.trim() ? {
    i: common_vendor.t($options.filteredFavorites.length)
  } : {}, {
    j: $options.filteredFavorites.length > 0
  }, $options.filteredFavorites.length > 0 ? {
    k: common_vendor.f($options.filteredFavorites, (item, index, i0) => {
      return common_vendor.e({
        a: $options.getImageUrl(item.img),
        b: item.status && item.status !== "ON_SALE" ? 1 : "",
        c: item.status && item.status !== "ON_SALE"
      }, item.status && item.status !== "ON_SALE" ? {} : {}, {
        d: common_vendor.o(($event) => $options.goToDetail(item.id), item.id),
        e: common_vendor.t(item.name),
        f: item.status && item.status !== "ON_SALE" ? 1 : "",
        g: common_vendor.o(($event) => $options.goToDetail(item.id), item.id),
        h: common_vendor.t(item.price),
        i: common_vendor.t(item.unit),
        j: item.status === "ON_SALE"
      }, item.status === "ON_SALE" ? {
        k: common_vendor.o(($event) => $options.addToCart(item), item.id),
        l: common_vendor.o(($event) => $options.buyNow(item), item.id),
        m: "4ea8435e-2-" + i0,
        n: common_vendor.p({
          type: "close",
          size: "20",
          color: "#999"
        }),
        o: common_vendor.o(($event) => $options.removeFavorite(item.id, index), item.id)
      } : {
        p: "4ea8435e-3-" + i0,
        q: common_vendor.p({
          type: "close",
          size: "20",
          color: "#999"
        }),
        r: common_vendor.o(($event) => $options.removeFavorite(item.id, index), item.id)
      }, {
        s: item.status && item.status !== "ON_SALE" ? 1 : "",
        t: item.id
      });
    })
  } : $data.favorites.length === 0 ? {
    m: common_vendor.p({
      type: "star",
      size: "80",
      color: "#e0e0e0"
    })
  } : {
    n: common_vendor.p({
      type: "search",
      size: "80",
      color: "#e0e0e0"
    })
  }, {
    l: $data.favorites.length === 0
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/user/favorites.js.map
