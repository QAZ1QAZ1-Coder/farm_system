"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_config = require("../../utils/config.js");
const _sfc_main = {
  data() {
    return {
      shops: [],
      loading: false,
      searchKeyword: ""
    };
  },
  computed: {
    filteredShops() {
      if (!this.searchKeyword.trim()) {
        return this.shops;
      }
      const keyword = this.searchKeyword.trim().toLowerCase();
      return this.shops.filter(
        (shop) => shop.shopName && shop.shopName.toLowerCase().includes(keyword) || shop.description && shop.description.toLowerCase().includes(keyword)
      );
    }
  },
  onLoad() {
    this.loadFollowedShops();
  },
  onPullDownRefresh() {
    this.loadFollowedShops();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  onShow() {
    if (this.shops.length > 0) {
      this.loadFollowedShops();
    }
  },
  methods: {
    onSearchInput() {
    },
    onSearch() {
    },
    clearSearch() {
      this.searchKeyword = "";
    },
    async loadFollowedShops() {
      const token = common_vendor.index.getStorageSync("token");
      if (!token) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        setTimeout(() => {
          common_vendor.index.switchTab({ url: "/pages/my/my" });
        }, 1500);
        return;
      }
      this.loading = true;
      try {
        const res = await this.$request.get("/merchant/favorite/list");
        if (res && res.code === "200") {
          this.shops = (res.data || []).map((item) => ({
            ...item,
            unfollowing: false,
            logoError: false
          }));
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/user/followed-shops.vue:162", "加载关注店铺失败:", error);
      } finally {
        this.loading = false;
      }
    },
    unfollowShop(shop) {
      common_vendor.index.showModal({
        title: "取消关注",
        content: `确定取消关注「${shop.shopName || "该店铺"}」吗？`,
        confirmText: "确定",
        cancelText: "再想想",
        success: async (res) => {
          if (res.confirm) {
            try {
              shop.unfollowing = true;
              await this.$request.delete("/merchant/favorite/remove", {
                merchantId: shop.merchantId
              });
              this.shops = this.shops.filter((s) => s.merchantId !== shop.merchantId);
              common_vendor.index.showToast({ title: "已取消关注", icon: "success" });
            } catch (error) {
              shop.unfollowing = false;
              common_vendor.index.showToast({ title: "操作失败", icon: "none" });
            }
          }
        }
      });
    },
    onLogoError(shop) {
      this.$set(shop, "logoError", true);
    },
    goToStore(merchantId) {
      common_vendor.index.navigateTo({
        url: `/pages/merchant/store?merchantId=${merchantId}`
      });
    },
    getLogoUrl(logo) {
      if (!logo)
        return "";
      if (logo.startsWith("http")) {
        if (logo.includes("/files/") && !logo.includes("/api/")) {
          logo = logo.replace("9090/", "9090/api/");
        }
        return logo;
      }
      return `${utils_config.BASE_URL}/api/files/preview/${logo}`;
    },
    formatTime(time) {
      if (!time)
        return "";
      const d = new Date(time);
      const m = String(d.getMonth() + 1).padStart(2, "0");
      const day = String(d.getDate()).padStart(2, "0");
      return `${m}/${day}`;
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
      size: "16",
      color: "#707973"
    }),
    b: common_vendor.o([($event) => $data.searchKeyword = $event.detail.value, (...args) => $options.onSearchInput && $options.onSearchInput(...args)], "42"),
    c: common_vendor.o((...args) => $options.onSearch && $options.onSearch(...args), "ed"),
    d: $data.searchKeyword,
    e: $data.searchKeyword
  }, $data.searchKeyword ? {
    f: common_vendor.p({
      type: "clear",
      size: "16",
      color: "#999"
    }),
    g: common_vendor.o((...args) => $options.clearSearch && $options.clearSearch(...args), "0f")
  } : {}, {
    h: $data.searchKeyword.trim()
  }, $data.searchKeyword.trim() ? {
    i: common_vendor.t($options.filteredShops.length)
  } : {}, {
    j: $options.filteredShops.length > 0
  }, $options.filteredShops.length > 0 ? {
    k: common_vendor.f($options.filteredShops, (shop, k0, i0) => {
      return common_vendor.e({
        a: shop.logo && !shop.logoError
      }, shop.logo && !shop.logoError ? {
        b: $options.getLogoUrl(shop.logo),
        c: common_vendor.o(($event) => $options.onLogoError(shop), shop.merchantId)
      } : {
        d: "7967f736-2-" + i0,
        e: common_vendor.p({
          type: "shop-filled",
          size: "32",
          color: "#0f5238"
        })
      }, {
        f: common_vendor.t(shop.shopName || "未命名店铺"),
        g: common_vendor.t(shop.description || "暂无简介"),
        h: common_vendor.t(shop.level || 1),
        i: common_vendor.t($options.formatTime(shop.createTime)),
        j: common_vendor.o(($event) => $options.goToStore(shop.merchantId), shop.merchantId),
        k: !shop.unfollowing
      }, !shop.unfollowing ? {
        l: "7967f736-3-" + i0,
        m: common_vendor.p({
          type: "heart-filled",
          size: "14",
          color: "#e07a5f"
        }),
        n: common_vendor.o(($event) => $options.unfollowShop(shop), shop.merchantId)
      } : {}, {
        o: "7967f736-4-" + i0,
        p: common_vendor.o(($event) => $options.goToStore(shop.merchantId), shop.merchantId),
        q: shop.merchantId
      });
    }),
    l: common_vendor.p({
      type: "shop",
      size: "14",
      color: "#0f5238"
    })
  } : $data.shops.length === 0 && !$data.loading ? {
    n: common_vendor.p({
      type: "heart",
      size: "80",
      color: "#e0e0e0"
    })
  } : !$data.loading ? {
    p: common_vendor.p({
      type: "search",
      size: "80",
      color: "#e0e0e0"
    })
  } : {}, {
    m: $data.shops.length === 0 && !$data.loading,
    o: !$data.loading,
    q: $data.loading && $data.shops.length === 0
  }, $data.loading && $data.shops.length === 0 ? {} : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/user/followed-shops.js.map
