"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      cartList: [],
      selectedAddress: null,
      addressList: [],
      loading: false,
      searchKeyword: "",
      showSearch: false,
      couponCode: "",
      showDetailPopup: false
    };
  },
  computed: {
    filteredCartList() {
      if (!this.searchKeyword.trim()) {
        return this.cartList;
      }
      const keyword = this.searchKeyword.trim().toLowerCase();
      return this.cartList.filter(
        (item) => item.goodsName && item.goodsName.toLowerCase().includes(keyword) || item.shopName && item.shopName.toLowerCase().includes(keyword)
      );
    },
    isAllSelected() {
      return this.cartList.length > 0 && this.cartList.every((item) => item.selected);
    },
    selectedCount() {
      return this.cartList.filter((item) => item.selected).length;
    },
    selectedItems() {
      return this.cartList.filter((item) => item.selected);
    },
    subtotal() {
      let total = 0;
      this.cartList.forEach((item) => {
        if (item.selected) {
          total += parseFloat(item.price) * item.num;
        }
      });
      return total.toFixed(2);
    },
    totalAmount() {
      return this.subtotal;
    },
    groupedCartList() {
      const list = this.searchKeyword.trim() ? this.filteredCartList : this.cartList;
      const groupMap = {};
      list.forEach((item) => {
        const key = item.merchantId || 0;
        if (!groupMap[key]) {
          groupMap[key] = {
            merchantId: key,
            shopName: item.shopName || "未知商家",
            shopLogo: item.shopLogo || "",
            items: []
          };
        }
        groupMap[key].items.push(item);
      });
      return Object.values(groupMap);
    }
  },
  onLoad() {
    const user = common_vendor.index.getStorageSync("user") || {};
    if (!user.id) {
      common_vendor.index.showToast({
        title: "请先登录",
        icon: "none"
      });
      setTimeout(() => {
        common_vendor.index.redirectTo({
          url: "/pages/login/login"
        });
      }, 1500);
      return;
    }
    this.loadCart();
    this.loadAddress();
  },
  onShow() {
    const user = common_vendor.index.getStorageSync("user") || {};
    if (!user.id) {
      return;
    }
    this.loadCart();
    this.loadAddress();
    this.checkAddressFromStorage();
  },
  onPullDownRefresh() {
    this.loadCart();
    this.loadAddress();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  methods: {
    getImageUrl(img) {
      if (!img || img === "null" || img === "undefined") {
        return "/static/images/product-default.png";
      }
      return utils_image.getImageUrl(img);
    },
    getShopLogo(logo) {
      if (!logo || logo === "null" || logo === "undefined") {
        return "/static/images/default-avatar.png";
      }
      return utils_image.getShopLogo(logo);
    },
    onSearch() {
      if (!this.searchKeyword.trim()) {
        return;
      }
    },
    onSearchInput() {
    },
    clearSearchKeyword() {
      this.searchKeyword = "";
    },
    cancelSearch() {
      this.showSearch = false;
      this.searchKeyword = "";
    },
    async loadCart() {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        this.cartList = [];
        return;
      }
      this.loading = true;
      try {
        const res = await this.$request.get(`/cart/selectByUserId/${user.id}`);
        if (res && res.code === "200") {
          this.cartList = (res.data || []).map((item) => ({
            ...item,
            selected: false
          }));
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/cart/cart.vue:367", "加载购物车失败", error);
        common_vendor.index.showToast({
          title: "加载失败",
          icon: "none"
        });
      } finally {
        this.loading = false;
      }
    },
    async loadAddress() {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        this.selectedAddress = null;
        return;
      }
      try {
        const res = await this.$request.get(`/address/selectByUserId/${user.id}`);
        if (res && res.code === "200") {
          this.addressList = res.data || [];
          const defaultAddr = this.addressList.find((item) => item.isDefault === true || item.isDefault === 1 || item.isDefault === "true" || item.isDefault === "1");
          this.selectedAddress = defaultAddr || this.addressList[0] || null;
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/cart/cart.vue:392", "加载地址失败:", error);
      }
    },
    checkAddressFromStorage() {
      const selectedAddress = common_vendor.index.getStorageSync("selected_address");
      if (selectedAddress) {
        this.selectedAddress = selectedAddress;
        common_vendor.index.removeStorageSync("selected_address");
      }
    },
    async toggleSelect(item) {
      const newSelected = !item.selected;
      this.$set(item, "selected", newSelected);
      try {
        await this.$request.put("/cart/updateSelected", null, {
          params: { id: item.id, selected: newSelected }
        });
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/cart/cart.vue:412", "更新选中状态失败", error);
        this.$set(item, "selected", !newSelected);
      }
    },
    async toggleSelectAll() {
      const user = common_vendor.index.getStorageSync("user") || {};
      const newStatus = !this.isAllSelected;
      this.cartList.forEach((item) => {
        item.selected = newStatus;
      });
      try {
        await this.$request.put("/cart/updateAllSelected", null, {
          params: { userId: user.id, selected: newStatus }
        });
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/cart/cart.vue:430", "更新全选状态失败", error);
        this.cartList.forEach((item) => {
          item.selected = !newStatus;
        });
      }
    },
    isMerchantAllSelected(group) {
      return group.items.length > 0 && group.items.every((item) => item.selected);
    },
    async toggleMerchantSelect(group) {
      const newStatus = !this.isMerchantAllSelected(group);
      group.items.forEach((item) => {
        item.selected = newStatus;
      });
      try {
        for (const item of group.items) {
          await this.$request.put("/cart/updateSelected", null, {
            params: { id: item.id, selected: item.selected }
          });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/cart/cart.vue:455", "更新商家选中状态失败", error);
      }
    },
    async decreaseNum(item) {
      if (item.num > 1) {
        item.num--;
        try {
          await this.$request.put("/cart/updateNum", {
            id: item.id,
            num: item.num
          });
        } catch (error) {
          common_vendor.index.__f__("error", "at pages/cart/cart.vue:468", "更新数量失败:", error);
          item.num++;
        }
      }
    },
    async increaseNum(item) {
      const maxStock = item.goodsStore || 99;
      if (item.num < maxStock) {
        item.num++;
        try {
          await this.$request.put("/cart/updateNum", {
            id: item.id,
            num: item.num
          });
        } catch (error) {
          common_vendor.index.__f__("error", "at pages/cart/cart.vue:484", "更新数量失败:", error);
          item.num--;
        }
      } else {
        common_vendor.index.showToast({
          title: `库存不足，当前库存：${maxStock}`,
          icon: "none"
        });
      }
    },
    deleteItem(item) {
      common_vendor.index.showModal({
        title: "确认删除",
        content: `确定要删除"${item.goodsName}"吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              await this.$request.delete(`/cart/delete/${item.id}`);
              this.cartList = this.cartList.filter((i) => i.id !== item.id);
              common_vendor.index.showToast({
                title: "已删除",
                icon: "success"
              });
            } catch (error) {
              common_vendor.index.__f__("error", "at pages/cart/cart.vue:509", "删除失败:", error);
              common_vendor.index.showToast({
                title: "删除失败",
                icon: "none"
              });
            }
          }
        }
      });
    },
    goToGoodsDetail(goodsId) {
      common_vendor.index.__f__("log", "at pages/cart/cart.vue:521", "点击商品，goodsId:", goodsId);
      if (!goodsId) {
        common_vendor.index.__f__("log", "at pages/cart/cart.vue:523", "goodsId为空");
        common_vendor.index.showToast({
          title: "商品信息错误",
          icon: "none"
        });
        return;
      }
      common_vendor.index.__f__("log", "at pages/cart/cart.vue:530", "准备跳转到商品详情页，goodsId:", goodsId);
      const url = `/pages/product/detail?id=${goodsId}`;
      common_vendor.index.__f__("log", "at pages/cart/cart.vue:533", "跳转URL:", url);
      try {
        common_vendor.index.navigateTo({
          url,
          success: (res) => {
            common_vendor.index.__f__("log", "at pages/cart/cart.vue:539", "跳转成功:", res);
          },
          fail: (err) => {
            common_vendor.index.__f__("error", "at pages/cart/cart.vue:542", "跳转失败:", err);
            common_vendor.index.showToast({
              title: "跳转失败，请重试",
              icon: "none"
            });
          }
        });
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/cart/cart.vue:550", "跳转过程中出现错误", error);
        common_vendor.index.showToast({
          title: "系统错误，请重试",
          icon: "none"
        });
      }
    },
    handleSettle() {
      if (this.selectedCount === 0) {
        common_vendor.index.showToast({ title: "请选择商品", icon: "none" });
        return;
      }
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      if (!this.selectedAddress) {
        common_vendor.index.showModal({
          title: "提示",
          content: "请先设置收货地址",
          confirmText: "去设置",
          cancelText: "取消",
          success: (res) => {
            if (res.confirm) {
              common_vendor.index.navigateTo({
                url: "/pages/address/address?from=cart"
              });
            }
          }
        });
        return;
      }
      const selectedItems = this.cartList.filter((item) => item.selected);
      common_vendor.index.setStorageSync("settle_goods", JSON.stringify(selectedItems));
      common_vendor.index.setStorageSync("settle_address", JSON.stringify(this.selectedAddress));
      common_vendor.index.setStorageSync("settle_cartIds", JSON.stringify(selectedItems.map((i) => i.id)));
      common_vendor.index.navigateTo({ url: `/pages/settle/settle?total=${this.totalAmount}` });
    },
    onImageError(index) {
      this.cartList[index].goodsImg = "/static/images/product-default.png";
    },
    loadMore() {
    },
    goToMerchantStore(merchantId) {
      if (!merchantId)
        return;
      common_vendor.index.navigateTo({
        url: `/pages/merchant/store?merchantId=${merchantId}`
      });
    },
    goShopping() {
      common_vendor.index.switchTab({
        url: "/pages/index/index"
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
    a: $data.showSearch
  }, $data.showSearch ? common_vendor.e({
    b: common_vendor.p({
      type: "search",
      size: "16",
      color: "#707973"
    }),
    c: common_vendor.o([($event) => $data.searchKeyword = $event.detail.value, (...args) => $options.onSearchInput && $options.onSearchInput(...args)], "42"),
    d: common_vendor.o((...args) => $options.onSearch && $options.onSearch(...args), "94"),
    e: $data.searchKeyword,
    f: $data.searchKeyword
  }, $data.searchKeyword ? {
    g: common_vendor.p({
      type: "clear",
      size: "16",
      color: "#999"
    }),
    h: common_vendor.o((...args) => $options.clearSearchKeyword && $options.clearSearchKeyword(...args), "c0")
  } : {}, {
    i: common_vendor.o((...args) => $options.cancelSearch && $options.cancelSearch(...args), "24"),
    j: $data.searchKeyword.trim()
  }, $data.searchKeyword.trim() ? {
    k: common_vendor.t($options.filteredCartList.length)
  } : {}) : {}, {
    l: common_vendor.p({
      type: "search",
      size: "18",
      color: "#0f5238"
    }),
    m: common_vendor.o(($event) => $data.showSearch = true, "37"),
    n: common_vendor.t($data.cartList.length),
    o: $options.groupedCartList.length > 0
  }, $options.groupedCartList.length > 0 ? {
    p: common_vendor.f($options.groupedCartList, (group, gIndex, i0) => {
      return common_vendor.e({
        a: $options.isMerchantAllSelected(group)
      }, $options.isMerchantAllSelected(group) ? {
        b: "0902b3e1-3-" + i0,
        c: common_vendor.p({
          type: "checkmarkempty",
          size: "14",
          color: "#fff"
        })
      } : {}, {
        d: $options.isMerchantAllSelected(group) ? 1 : "",
        e: common_vendor.o(($event) => $options.toggleMerchantSelect(group), gIndex),
        f: group.shopLogo
      }, group.shopLogo ? {
        g: $options.getShopLogo(group.shopLogo)
      } : {
        h: "0902b3e1-4-" + i0,
        i: common_vendor.p({
          type: "shop-filled",
          size: "18",
          color: "#0f5238"
        })
      }, {
        j: common_vendor.t(group.shopName || "未知商家"),
        k: "0902b3e1-5-" + i0,
        l: common_vendor.t(group.items.length),
        m: common_vendor.o(($event) => $options.goToMerchantStore(group.merchantId), gIndex),
        n: common_vendor.f(group.items, (item, index, i1) => {
          return common_vendor.e({
            a: item.selected
          }, item.selected ? {
            b: "0902b3e1-6-" + i0 + "-" + i1,
            c: common_vendor.p({
              type: "checkmarkempty",
              size: "14",
              color: "#fff"
            })
          } : {}, {
            d: item.selected ? 1 : "",
            e: common_vendor.o(($event) => $options.toggleSelect(item), item.id),
            f: $options.getImageUrl(item.goodsImg),
            g: item.goodsStatus && item.goodsStatus !== "ON_SALE" ? 1 : "",
            h: common_vendor.o(($event) => $options.onImageError(index), item.id),
            i: item.goodsStatus && item.goodsStatus !== "ON_SALE"
          }, item.goodsStatus && item.goodsStatus !== "ON_SALE" ? {} : {}, {
            j: common_vendor.t(item.goodsName),
            k: item.goodsStatus && item.goodsStatus !== "ON_SALE" ? 1 : "",
            l: "0902b3e1-7-" + i0 + "-" + i1,
            m: common_vendor.o(($event) => $options.deleteItem(item), item.id),
            n: item.goodsDescr
          }, item.goodsDescr ? {
            o: common_vendor.t(item.goodsDescr)
          } : {}, {
            p: item.goodsStatus === "ON_SALE"
          }, item.goodsStatus === "ON_SALE" ? {
            q: "0902b3e1-8-" + i0 + "-" + i1,
            r: common_vendor.p({
              type: "minus",
              size: "14",
              color: "#1a1c19"
            }),
            s: common_vendor.o(($event) => $options.decreaseNum(item), item.id),
            t: common_vendor.t(item.num),
            v: "0902b3e1-9-" + i0 + "-" + i1,
            w: common_vendor.p({
              type: "plus",
              size: "14",
              color: "#ffffff"
            }),
            x: common_vendor.o(($event) => $options.increaseNum(item), item.id),
            y: common_vendor.o(() => {
            }, item.id)
          } : {}, {
            z: common_vendor.t((item.price * item.num).toFixed(2)),
            A: item.goodsStatus && item.goodsStatus !== "ON_SALE" ? 1 : "",
            B: item.id,
            C: common_vendor.o(($event) => $options.goToGoodsDetail(item.goodsId), item.id)
          });
        }),
        o: gIndex
      });
    }),
    q: common_vendor.p({
      type: "right",
      size: "14",
      color: "#999"
    }),
    r: common_vendor.p({
      type: "trash",
      size: "18",
      color: "#e07a5f"
    })
  } : !$data.loading ? {
    t: common_vendor.p({
      type: "cart",
      size: "80",
      color: "#c7c7c7"
    }),
    v: common_vendor.o((...args) => $options.goShopping && $options.goShopping(...args), "a8")
  } : {}, {
    s: !$data.loading,
    w: $data.cartList.length > 0
  }, $data.cartList.length > 0 ? {} : {}, {
    x: common_vendor.o((...args) => $options.loadMore && $options.loadMore(...args), "38"),
    y: $data.cartList.length > 0 ? "180rpx" : "0",
    z: $data.cartList.length > 0
  }, $data.cartList.length > 0 ? common_vendor.e({
    A: $options.isAllSelected
  }, $options.isAllSelected ? {
    B: common_vendor.p({
      type: "checkmarkempty",
      size: "14",
      color: "#fff"
    })
  } : {}, {
    C: $options.isAllSelected ? 1 : "",
    D: common_vendor.o((...args) => $options.toggleSelectAll && $options.toggleSelectAll(...args), "27"),
    E: common_vendor.t($options.totalAmount),
    F: $options.selectedCount > 0
  }, $options.selectedCount > 0 ? {} : {}, {
    G: common_vendor.o(($event) => $data.showDetailPopup = true, "43"),
    H: common_vendor.t($options.selectedCount),
    I: $options.selectedCount === 0 ? 1 : "",
    J: $options.selectedCount === 0,
    K: common_vendor.o((...args) => $options.handleSettle && $options.handleSettle(...args), "93")
  }) : {}, {
    L: $data.showDetailPopup
  }, $data.showDetailPopup ? {
    M: common_vendor.p({
      type: "close",
      size: "20",
      color: "#999"
    }),
    N: common_vendor.o(($event) => $data.showDetailPopup = false, "3f"),
    O: common_vendor.f($options.selectedItems, (item, k0, i0) => {
      return {
        a: $options.getImageUrl(item.goodsImg),
        b: common_vendor.t(item.goodsName),
        c: common_vendor.t(item.shopName || "商家"),
        d: common_vendor.t(item.num),
        e: common_vendor.t((item.price * item.num).toFixed(2)),
        f: item.id
      };
    }),
    P: common_vendor.t($options.subtotal),
    Q: common_vendor.t($options.totalAmount),
    R: common_vendor.o(() => {
    }, "84"),
    S: common_vendor.o(($event) => $data.showDetailPopup = false, "39")
  } : {}, {
    T: $data.loading
  }, $data.loading ? {
    U: common_vendor.p({
      type: "spinner-cycle",
      size: "40",
      color: "#0f5238"
    })
  } : {});
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/cart/cart.js.map
