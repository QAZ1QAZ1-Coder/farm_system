"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  data() {
    return {
      addressList: [],
      fromDetail: false,
      orderId: "",
      fromOrderDetail: false,
      fromSettle: false,
      showModal: false,
      isEditing: false,
      addressId: null,
      addressForm: {
        consignee: "",
        phone: "",
        province: "",
        city: "",
        district: "",
        detail: "",
        isDefault: false
      }
    };
  },
  onLoad(options) {
    if (options.from === "detail") {
      this.fromDetail = true;
      common_vendor.index.__f__("log", "at pages/address/address.vue:162", "从商品详情页跳转过来");
    } else if (options.from === "order_detail") {
      this.fromDetail = true;
      this.fromOrderDetail = true;
      this.orderId = options.orderId;
      common_vendor.index.__f__("log", "at pages/address/address.vue:168", "从订单详情页跳转过来，订单ID:", this.orderId);
      const orderInfo = common_vendor.index.getStorageSync("order_for_address");
      if (orderInfo) {
        common_vendor.index.__f__("log", "at pages/address/address.vue:172", "有订单信息", orderInfo);
      }
    } else if (options.from === "settle") {
      this.fromDetail = true;
      this.fromSettle = true;
      common_vendor.index.__f__("log", "at pages/address/address.vue:178", "从结算页跳转过来");
    }
    this.loadAddressList();
  },
  onShow() {
    this.calcScrollViewHeight();
  },
  onPullDownRefresh() {
    this.loadAddressList();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  onReady() {
    this.calcScrollViewHeight();
  },
  methods: {
    // 计算滚动视图高度
    calcScrollViewHeight() {
      common_vendor.index.__f__("log", "at pages/address/address.vue:197", "计算滚动视图高度");
    },
    // 格式化手机号
    formatPhone(phone) {
      if (!phone)
        return "";
      return phone.replace(/(\d{3})(\d{4})(\d{4})/, "$1****$3");
    },
    // 选择地址（从结算页跳转过来时使用）
    selectAddress(item) {
      common_vendor.index.setStorageSync("selected_address", item);
      common_vendor.index.navigateBack();
    },
    // 加载地址列表
    async loadAddressList() {
      try {
        const user = common_vendor.index.getStorageSync("user");
        if (!user || !user.id) {
          common_vendor.index.showToast({
            icon: "none",
            title: "请先登录"
          });
          setTimeout(() => {
            common_vendor.index.navigateTo({
              url: "/pages/login/login"
            });
          }, 1500);
          return;
        }
        common_vendor.index.showLoading({
          title: "加载中..."
        });
        const res = await this.$request.get(`/address/selectByUserId/${user.id}`);
        common_vendor.index.hideLoading();
        if (res.code === "200") {
          this.addressList = res.data || [];
          this.calcScrollViewHeight();
        } else {
          common_vendor.index.showToast({
            icon: "none",
            title: "加载失败：" + (res.msg || "未知错误")
          });
          this.addressList = [];
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/address/address.vue:248", "加载地址列表失败:", error);
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          icon: "none",
          title: "网络错误，请重试"
        });
        this.addressList = [];
      }
    },
    // 打开新增弹框
    async openAddModal() {
      this.isEditing = false;
      this.addressId = null;
      this.resetAddressForm();
      try {
        const user = common_vendor.index.getStorageSync("user");
        if (user && user.id) {
          const res = await this.$request.get(`/address/selectByUserId/${user.id}`);
          if (res.code === "200") {
            const list = res.data || [];
            if (list.length === 0) {
              this.addressForm.isDefault = true;
            }
          }
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/address/address.vue:276", "检查地址数量失败:", error);
      }
      this.showModal = true;
    },
    // 打开编辑弹框
    openEditModal(address) {
      this.isEditing = true;
      this.addressId = address.id;
      this.addressForm = {
        consignee: address.consignee || "",
        phone: address.phone || "",
        province: address.province || "",
        city: address.city || "",
        district: address.district || "",
        detail: address.detail || "",
        isDefault: address.isDefault || false
      };
      this.showModal = true;
    },
    // 关闭弹框
    closeModal() {
      this.showModal = false;
      setTimeout(() => {
        this.resetAddressForm();
      }, 300);
    },
    // 重置表单
    resetAddressForm() {
      this.addressForm = {
        consignee: "",
        phone: "",
        province: "",
        city: "",
        district: "",
        detail: "",
        isDefault: false
      };
    },
    // 默认地址切换
    onDefaultChange(e) {
      this.addressForm.isDefault = e.detail.value;
    },
    // 保存地址
    async saveAddress() {
      try {
        if (!this.addressForm.consignee) {
          common_vendor.index.showToast({
            icon: "none",
            title: "请输入收货人姓名"
          });
          return;
        }
        if (!this.addressForm.phone) {
          common_vendor.index.showToast({
            icon: "none",
            title: "请输入手机号"
          });
          return;
        }
        if (!/^1[3-9]\d{9}$/.test(this.addressForm.phone)) {
          common_vendor.index.showToast({
            icon: "none",
            title: "手机号格式不正确"
          });
          return;
        }
        if (!this.addressForm.province) {
          common_vendor.index.showToast({
            icon: "none",
            title: "请输入省份"
          });
          return;
        }
        if (!this.addressForm.city) {
          common_vendor.index.showToast({
            icon: "none",
            title: "请输入城市"
          });
          return;
        }
        if (!this.addressForm.district) {
          common_vendor.index.showToast({
            icon: "none",
            title: "请输入区县"
          });
          return;
        }
        if (!this.addressForm.detail) {
          common_vendor.index.showToast({
            icon: "none",
            title: "请输入详细地址"
          });
          return;
        }
        const user = common_vendor.index.getStorageSync("user");
        if (!user || !user.id) {
          common_vendor.index.showToast({
            icon: "none",
            title: "请先登录"
          });
          return;
        }
        const addressData = {
          ...this.addressForm,
          userId: user.id
        };
        common_vendor.index.showLoading({ title: "保存中..." });
        let res;
        if (this.isEditing) {
          addressData.id = this.addressId;
          res = await this.$request.put("/address/update", addressData);
        } else {
          res = await this.$request.post("/address/add", addressData);
        }
        common_vendor.index.hideLoading();
        if (res.code === "200") {
          common_vendor.index.showToast({
            icon: "success",
            title: "保存成功"
          });
          this.closeModal();
          setTimeout(() => {
            this.loadAddressList();
          }, 300);
        } else {
          common_vendor.index.showToast({
            icon: "none",
            title: res.msg || "保存失败"
          });
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/address/address.vue:429", "保存地址失败:", error);
        common_vendor.index.showToast({
          icon: "none",
          title: "保存失败，请重试"
        });
      }
    },
    // 设置默认地址
    async setDefaultAddress(address) {
      const user = common_vendor.index.getStorageSync("user");
      if (!user || !user.id) {
        common_vendor.index.showToast({
          icon: "none",
          title: "请先登录"
        });
        return;
      }
      common_vendor.index.showLoading({
        title: "设置中..."
      });
      try {
        const res = await this.$request.put(`/address/setDefault/${address.id}?userId=${user.id}`);
        common_vendor.index.hideLoading();
        if (res.code === "200") {
          common_vendor.index.showToast({
            icon: "success",
            title: "设置成功"
          });
          setTimeout(() => {
            this.loadAddressList();
          }, 300);
        } else {
          common_vendor.index.showToast({
            icon: "none",
            title: res.msg || "设置失败"
          });
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/address/address.vue:474", "设置默认地址失败:", error);
        common_vendor.index.showToast({
          icon: "none",
          title: "网络错误，请重试"
        });
      }
    },
    // 删除地址
    deleteAddress(address, index) {
      common_vendor.index.showModal({
        title: "确认删除",
        content: "确定要删除这个地址吗？",
        success: async (res) => {
          if (res.confirm) {
            common_vendor.index.showLoading({
              title: "删除中..."
            });
            try {
              const result = await this.$request.delete("/address/delete/" + address.id);
              common_vendor.index.hideLoading();
              if (result.code === "200") {
                common_vendor.index.showToast({
                  icon: "success",
                  title: "删除成功"
                });
                setTimeout(() => {
                  this.loadAddressList();
                }, 300);
              } else {
                common_vendor.index.showToast({
                  icon: "none",
                  title: result.msg || "删除失败"
                });
              }
            } catch (error) {
              common_vendor.index.hideLoading();
              common_vendor.index.__f__("error", "at pages/address/address.vue:515", "删除地址失败:", error);
              common_vendor.index.showToast({
                icon: "none",
                title: "网络错误，请重试"
              });
            }
          }
        }
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: $data.addressList.length === 0
  }, $data.addressList.length === 0 ? {} : {
    b: common_vendor.f($data.addressList, (item, index, i0) => {
      return common_vendor.e({
        a: common_vendor.t(item.consignee),
        b: common_vendor.t($options.formatPhone(item.phone)),
        c: item.isDefault
      }, item.isDefault ? {} : {}, {
        d: common_vendor.t(item.province),
        e: common_vendor.t(item.city),
        f: common_vendor.t(item.district),
        g: common_vendor.t(item.detail),
        h: common_vendor.o(($event) => $options.openEditModal(item), item.id),
        i: common_vendor.o(($event) => $options.deleteAddress(item, index), item.id),
        j: !item.isDefault
      }, !item.isDefault ? {
        k: common_vendor.o(($event) => $options.setDefaultAddress(item), item.id)
      } : {}, {
        l: item.id,
        m: item.isDefault ? 1 : "",
        n: common_vendor.o(($event) => $data.fromSettle ? $options.selectAddress(item) : null, item.id)
      });
    }),
    c: $data.fromSettle ? 1 : ""
  }, {
    d: common_vendor.o((...args) => $options.openAddModal && $options.openAddModal(...args), "5b"),
    e: common_vendor.t($data.isEditing ? "编辑地址" : "新增地址"),
    f: common_vendor.o((...args) => $options.closeModal && $options.closeModal(...args), "a1"),
    g: $data.addressForm.consignee,
    h: common_vendor.o(($event) => $data.addressForm.consignee = $event.detail.value, "79"),
    i: $data.addressForm.phone,
    j: common_vendor.o(($event) => $data.addressForm.phone = $event.detail.value, "7e"),
    k: $data.addressForm.province,
    l: common_vendor.o(($event) => $data.addressForm.province = $event.detail.value, "64"),
    m: $data.addressForm.city,
    n: common_vendor.o(($event) => $data.addressForm.city = $event.detail.value, "b6"),
    o: $data.addressForm.district,
    p: common_vendor.o(($event) => $data.addressForm.district = $event.detail.value, "fa"),
    q: $data.addressForm.detail,
    r: common_vendor.o(($event) => $data.addressForm.detail = $event.detail.value, "a6"),
    s: $data.addressForm.isDefault,
    t: common_vendor.o((...args) => $options.onDefaultChange && $options.onDefaultChange(...args), "d0"),
    v: common_vendor.o((...args) => $options.closeModal && $options.closeModal(...args), "57"),
    w: common_vendor.o((...args) => $options.saveAddress && $options.saveAddress(...args), "51"),
    x: common_vendor.o(() => {
    }, "85"),
    y: $data.showModal,
    z: $data.showModal ? 1 : "",
    A: common_vendor.o((...args) => $options.closeModal && $options.closeModal(...args), "d4")
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-40ca010a"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/address/address.js.map
