"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_config = require("../../utils/config.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      commentId: null,
      commentInfo: null,
      content: "",
      imageList: []
    };
  },
  computed: {
    canSubmit() {
      return this.content.trim().length >= 1;
    }
  },
  onLoad(options) {
    this.commentId = parseInt(options.commentId);
    this.loadCommentInfo();
  },
  methods: {
    getImageUrl: utils_image.getImageUrl,
    formatDate(dateStr) {
      if (!dateStr)
        return "";
      let date;
      try {
        date = new Date(dateStr);
        if (isNaN(date.getTime())) {
          if (dateStr.includes("/")) {
            const parts = dateStr.split(" ")[0].split("/");
            if (parts.length === 3) {
              date = new Date(parts[0], parts[1] - 1, parts[2]);
            }
          }
        }
      } catch (e) {
        date = /* @__PURE__ */ new Date();
      }
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");
      return `${day}/${month}月`;
    },
    async loadCommentInfo() {
      try {
        const res = await this.$request.get(`/comment/selectById/${this.commentId}`);
        if (res.code === "200") {
          this.commentInfo = res.data;
        } else {
          common_vendor.index.showToast({ title: "获取评论信息失败", icon: "none" });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/comment/append.vue:125", "获取评论信息失败:", error);
        common_vendor.index.showToast({ title: "网络错误", icon: "none" });
      }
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
          common_vendor.index.__f__("error", "at pages/comment/append.vue:186", "上传图片失败:", e);
        }
      }
      return uploadedUrls.join(",");
    },
    cancelAppend() {
      common_vendor.index.navigateBack();
    },
    async submitAppend() {
      if (!this.canSubmit) {
        common_vendor.index.showToast({
          title: "请输入追评内容",
          icon: "none"
        });
        return;
      }
      this.canSubmit = false;
      common_vendor.index.showLoading({ title: "发布中..." });
      try {
        const images = await this.uploadImages();
        const user = common_vendor.index.getStorageSync("user") || {};
        const appendData = {
          commentId: this.commentId,
          userId: user.id,
          content: this.content.trim(),
          images
        };
        const res = await this.$request.post("/comment/append", appendData);
        common_vendor.index.hideLoading();
        if (res.code === "200") {
          common_vendor.index.showToast({
            title: "追评成功",
            icon: "success",
            duration: 1500
          });
          setTimeout(() => {
            common_vendor.index.navigateBack();
          }, 1500);
        } else {
          common_vendor.index.showToast({
            title: res.msg || "追评失败",
            icon: "none",
            duration: 1500
          });
          this.canSubmit = true;
        }
      } catch (e) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/comment/append.vue:247", "发布追评失败:", e);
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
    a: $data.commentInfo
  }, $data.commentInfo ? {
    b: $options.getImageUrl($data.commentInfo.goodsImg),
    c: common_vendor.t($data.commentInfo.goodsName),
    d: common_vendor.t($data.commentInfo.price)
  } : {}, {
    e: $data.commentInfo
  }, $data.commentInfo ? {
    f: common_vendor.t($options.formatDate($data.commentInfo.date || $data.commentInfo.createTime)),
    g: common_vendor.t($data.commentInfo.isAnonymous ? "匿名评价" : "公开评价"),
    h: common_vendor.t($data.commentInfo.rating || 5),
    i: common_vendor.t($data.commentInfo.content)
  } : {}, {
    j: $data.content,
    k: common_vendor.o(($event) => $data.content = $event.detail.value, "01"),
    l: common_vendor.t($data.imageList.length),
    m: common_vendor.f($data.imageList, (img, index, i0) => {
      return {
        a: img,
        b: "476a9063-0-" + i0,
        c: common_vendor.o(($event) => $options.deleteImage(index), index),
        d: index
      };
    }),
    n: common_vendor.p({
      type: "close",
      size: "20",
      color: "#ffffff"
    }),
    o: $data.imageList.length < 9
  }, $data.imageList.length < 9 ? {
    p: common_vendor.p({
      type: "camera",
      size: "32",
      color: "#0f5238"
    }),
    q: common_vendor.o((...args) => $options.showImageSource && $options.showImageSource(...args), "35")
  } : {}, {
    r: common_vendor.o((...args) => $options.cancelAppend && $options.cancelAppend(...args), "fc"),
    s: !$options.canSubmit ? 1 : "",
    t: common_vendor.o((...args) => $options.submitAppend && $options.submitAppend(...args), "70")
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-476a9063"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/comment/append.js.map
