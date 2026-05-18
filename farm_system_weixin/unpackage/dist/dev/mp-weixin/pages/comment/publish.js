"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_config = require("../../utils/config.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      goodsId: null,
      orderId: null,
      goodsInfo: null,
      rating: 0,
      content: "",
      imageList: [],
      isAnonymous: false
    };
  },
  onBackPress() {
    if (this.content.trim() || this.rating > 0 || this.imageList.length > 0) {
      common_vendor.index.showModal({
        title: "提示",
        content: "此次评价未完成，是否确认退出？",
        success: (res) => {
          if (res.confirm) {
            common_vendor.index.navigateBack();
          }
        }
      });
      return true;
    }
    return false;
  },
  computed: {
    ratingText() {
      const texts = {
        1: "非常差",
        2: "比较差",
        3: "一般般",
        4: "比较好",
        5: "非常好"
      };
      return texts[this.rating] || "非常好";
    },
    canSubmit() {
      return this.content.trim().length >= 1;
    }
  },
  onLoad(options) {
    this.goodsId = parseInt(options.goodsId);
    this.orderId = options.orderId ? parseInt(options.orderId) : null;
    let goodsName = options.goodsName || "";
    let goodsImg = options.goodsImg || "";
    let price = options.price || "0";
    let batch = options.batch || "TV-2023-OCT";
    try {
      if (goodsName) {
        goodsName = decodeURIComponent(goodsName);
      }
      if (goodsImg) {
        goodsImg = decodeURIComponent(goodsImg);
      }
      if (price) {
        price = decodeURIComponent(price);
      }
      if (batch) {
        batch = decodeURIComponent(batch);
      }
    } catch (e) {
      common_vendor.index.__f__("error", "at pages/comment/publish.vue:151", "解码参数失败:", e);
    }
    goodsName = goodsName || "番茄";
    batch = batch || "TV-2023-OCT";
    this.goodsInfo = {
      goodsId: this.goodsId,
      goodsName,
      goodsImg,
      price,
      batch
    };
  },
  methods: {
    getImageUrl: utils_image.getImageUrl,
    goBack() {
      common_vendor.index.navigateBack();
    },
    setRating(star) {
      this.rating = star;
    },
    onRatingChange(e) {
      this.rating = e.value;
    },
    onAnonymousChange(e) {
      this.isAnonymous = e.detail.value;
    },
    showImageSource() {
      common_vendor.index.showActionSheet({
        itemList: ["从相册选择", "拍照"],
        success: (res) => {
          if (res.tapIndex === 0) {
            this.chooseImage("album");
          } else if (res.tapIndex === 1) {
            this.chooseImage("camera");
          }
        }
      });
    },
    chooseImage(sourceType) {
      common_vendor.index.chooseImage({
        count: 9 - this.imageList.length,
        sizeType: ["compressed"],
        sourceType: [sourceType],
        success: (res) => {
          this.imageList = [...this.imageList, ...res.tempFilePaths];
        }
      });
    },
    deleteImage(index) {
      this.imageList.splice(index, 1);
    },
    async uploadImages() {
      if (this.imageList.length === 0)
        return "";
      const uploadedUrls = [];
      for (let i = 0; i < this.imageList.length; i++) {
        try {
          const res = await new Promise((resolve, reject) => {
            common_vendor.index.uploadFile({
              url: utils_config.BASE_URL + "/api/files/upload",
              filePath: this.imageList[i],
              name: "file",
              header: {
                "Authorization": `Bearer ${common_vendor.index.getStorageSync("token")}`
              },
              success: (uploadRes) => {
                if (uploadRes.statusCode === 200) {
                  const data = JSON.parse(uploadRes.data);
                  resolve(data.data);
                } else {
                  reject(new Error("上传失败"));
                }
              },
              fail: reject
            });
          });
          const fileName = res.split("/").pop();
          uploadedUrls.push(fileName);
        } catch (e) {
          common_vendor.index.__f__("error", "at pages/comment/publish.vue:241", "上传图片失败:", e);
        }
      }
      return uploadedUrls.join(",");
    },
    async submitComment() {
      if (!this.canSubmit) {
        common_vendor.index.showToast({
          title: "请输入评价内容",
          icon: "none"
        });
        return;
      }
      this.canSubmit = false;
      common_vendor.index.showLoading({ title: "发布中..." });
      try {
        const images = await this.uploadImages();
        const user = common_vendor.index.getStorageSync("user") || {};
        const commentData = {
          userId: user.id,
          goodsId: this.goodsId,
          orderId: this.orderId,
          content: this.content.trim(),
          rating: this.rating,
          images,
          isAnonymous: this.isAnonymous
        };
        const res = await this.$request.post("/comment/add", commentData);
        common_vendor.index.hideLoading();
        if (res.code === "200") {
          common_vendor.index.showToast({
            title: "评价成功可前往评价中心查看",
            icon: "success",
            duration: 1500
          });
          setTimeout(() => {
            common_vendor.index.navigateBack();
          }, 1500);
        } else {
          common_vendor.index.showToast({
            title: res.msg || "评价失败",
            icon: "none",
            duration: 1500
          });
          this.canSubmit = true;
        }
      } catch (e) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/comment/publish.vue:301", "发布评价失败:", e);
        common_vendor.index.showToast({
          title: "发布失败，请重试",
          icon: "none",
          duration: 1500
        });
        this.canSubmit = true;
      }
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
    a: $data.goodsInfo
  }, $data.goodsInfo ? {
    b: $options.getImageUrl($data.goodsInfo.goodsImg),
    c: common_vendor.t($data.goodsInfo.goodsName || "Organic Heirloom Vine Tomatoes"),
    d: common_vendor.t($data.goodsInfo.price || "0.00")
  } : {}, {
    e: common_vendor.f(5, (star, k0, i0) => {
      return {
        a: star,
        b: common_vendor.o(($event) => $options.setRating(star), star),
        c: "f2f84552-0-" + i0,
        d: common_vendor.p({
          type: star <= $data.rating ? "star-filled" : "star",
          size: 48,
          color: star <= $data.rating ? "#FFD700" : "#bfc9c1"
        })
      };
    }),
    f: $data.content,
    g: common_vendor.o(($event) => $data.content = $event.detail.value, "3a"),
    h: common_vendor.t($data.imageList.length),
    i: common_vendor.f($data.imageList, (img, index, i0) => {
      return {
        a: img,
        b: "f2f84552-1-" + i0,
        c: common_vendor.o(($event) => $options.deleteImage(index), index),
        d: index
      };
    }),
    j: common_vendor.p({
      type: "close",
      size: "20",
      color: "#ffffff"
    }),
    k: $data.imageList.length < 9
  }, $data.imageList.length < 9 ? {
    l: common_vendor.p({
      type: "camera",
      size: "32",
      color: "#0f5238"
    }),
    m: common_vendor.o((...args) => $options.showImageSource && $options.showImageSource(...args), "7b")
  } : {}, {
    n: common_vendor.p({
      type: "visibility-off",
      size: "20",
      color: "#0f5238"
    }),
    o: $data.isAnonymous,
    p: common_vendor.o((...args) => $options.onAnonymousChange && $options.onAnonymousChange(...args), "0c"),
    q: common_vendor.p({
      type: "arrow-right",
      size: "20",
      color: "#ffffff"
    }),
    r: !$options.canSubmit ? 1 : "",
    s: common_vendor.o((...args) => $options.submitComment && $options.submitComment(...args), "07")
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-f2f84552"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/comment/publish.js.map
