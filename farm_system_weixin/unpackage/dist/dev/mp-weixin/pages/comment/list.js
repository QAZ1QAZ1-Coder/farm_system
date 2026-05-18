"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const common_assets = require("../../common/assets.js");
const _sfc_main = {
  data() {
    return {
      commentList: [],
      currentComment: null,
      appendContent: "",
      goodsId: "",
      activeTab: "all",
      overallRating: 0,
      ratingDistribution: [
        { count: 0, percentage: 0 },
        { count: 0, percentage: 0 },
        { count: 0, percentage: 0 },
        { count: 0, percentage: 0 },
        { count: 0, percentage: 0 }
      ]
    };
  },
  onLoad(options) {
    if (options.goodsId) {
      this.goodsId = options.goodsId;
      common_vendor.index.setNavigationBarTitle({
        title: "商品评价"
      });
    } else {
      common_vendor.index.setNavigationBarTitle({
        title: "我的评价"
      });
    }
  },
  onShow() {
    this.loadComments();
  },
  onPullDownRefresh() {
    this.loadComments();
    setTimeout(() => {
      common_vendor.index.stopPullDownRefresh();
    }, 500);
  },
  computed: {
    // 过滤后的评价列表
    filteredComments() {
      let comments = [...this.commentList];
      switch (this.activeTab) {
        case "image":
          comments = comments.filter((item) => item.images && item.images.length > 0);
          break;
        case "positive":
          comments = comments.filter((item) => item.rating >= 4);
          break;
        case "negative":
          comments = comments.filter((item) => item.rating <= 2);
          break;
      }
      return comments;
    },
    // 有图评价数量
    imageCount() {
      return this.commentList.filter((item) => item.images && item.images.length > 0).length;
    },
    // 好评数量
    positiveCount() {
      return this.commentList.filter((item) => item.rating >= 4).length;
    },
    // 差评数量
    negativeCount() {
      return this.commentList.filter((item) => item.rating <= 2).length;
    }
  },
  methods: {
    async loadComments() {
      if (this.goodsId) {
        const user = common_vendor.index.getStorageSync("user") || {};
        try {
          const res = await this.$request.get(`/comment/selectByGoodsId/${this.goodsId}`, {
            params: {
              userId: user.id
            }
          });
          if (res.code === "200") {
            this.commentList = res.data || [];
            this.calculateRating();
          }
        } catch (e) {
          common_vendor.index.__f__("error", "at pages/comment/list.vue:264", "加载商品评价失败:", e);
        }
      } else {
        const user = common_vendor.index.getStorageSync("user") || {};
        if (!user.id) {
          common_vendor.index.showToast({
            title: "请先登录",
            icon: "none"
          });
          return;
        }
        try {
          const res = await this.$request.get(`/comment/selectByUserId/${user.id}`);
          if (res.code === "200") {
            this.commentList = res.data || [];
          }
        } catch (e) {
          common_vendor.index.__f__("error", "at pages/comment/list.vue:283", "加载评论失败:", e);
        }
      }
    },
    // 计算总体评分和评分分布
    calculateRating() {
      if (this.commentList.length === 0) {
        this.overallRating = 0;
        this.ratingDistribution = [
          { count: 0, percentage: 0 },
          { count: 0, percentage: 0 },
          { count: 0, percentage: 0 },
          { count: 0, percentage: 0 },
          { count: 0, percentage: 0 }
        ];
        return;
      }
      const totalRating = this.commentList.reduce((sum, item) => sum + (item.rating || 0), 0);
      this.overallRating = (totalRating / this.commentList.length).toFixed(1);
      const distribution = [0, 0, 0, 0, 0];
      this.commentList.forEach((item) => {
        const rating = item.rating || 0;
        if (rating >= 1 && rating <= 5) {
          distribution[5 - rating]++;
        }
      });
      this.ratingDistribution = distribution.map((count, index) => ({
        count,
        percentage: (count / this.commentList.length * 100).toFixed(0)
      }));
    },
    // 根据类型加载评价
    async loadCommentsByType(type) {
      this.activeTab = type;
      if (!this.goodsId)
        return;
      const user = common_vendor.index.getStorageSync("user") || {};
      try {
        const res = await this.$request.get(`/comment/selectByGoodsId/${this.goodsId}`, {
          params: {
            type,
            userId: user.id
          }
        });
        if (res.code === "200") {
          this.commentList = res.data || [];
          this.calculateRating();
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/comment/list.vue:341", "加载评价失败:", e);
      }
    },
    getAvatarUrl: utils_image.getAvatarUrl,
    // 加购商品
    addToCart(goodsId) {
      common_vendor.index.showToast({
        title: "已加入购物车",
        icon: "success"
      });
    },
    // 加载更多评价
    loadMore() {
      common_vendor.index.showToast({
        title: "已加载全部评价",
        icon: "none"
      });
    },
    // 点赞评论
    async likeComment(commentId) {
      try {
        const user = common_vendor.index.getStorageSync("user") || {};
        if (!user.id) {
          common_vendor.index.showToast({
            title: "请先登录",
            icon: "none"
          });
          return;
        }
        const res = await this.$request.post("/comment/toggleLike", {
          commentId,
          userId: user.id
        });
        if (res.code === "200") {
          const comment = this.commentList.find((item) => item.id === commentId);
          if (comment) {
            comment.isLiked = !comment.isLiked;
            comment.likeCount = comment.isLiked ? (comment.likeCount || 0) + 1 : (comment.likeCount || 1) - 1;
            common_vendor.index.showToast({
              title: comment && comment.isLiked ? "点赞成功" : "取消点赞",
              icon: "success"
            });
          } else {
            common_vendor.index.showToast({
              title: res.msg || "操作失败",
              icon: "none"
            });
          }
        } else {
          common_vendor.index.showToast({
            title: res.msg || "操作失败",
            icon: "none"
          });
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/comment/list.vue:405", "点赞失败:", e);
        common_vendor.index.showToast({
          title: "点赞失败",
          icon: "none"
        });
      }
    },
    // 显示回复输入框
    showReplyInput(item) {
      this.currentComment = { ...item, isReply: true };
      this.appendContent = "";
      this.$refs.appendPopup.open();
    },
    // 提交回复
    async submitReply() {
      if (!this.appendContent.trim()) {
        common_vendor.index.showToast({
          title: "请输入回复内容",
          icon: "none"
        });
        return;
      }
      const user = common_vendor.index.getStorageSync("user") || {};
      try {
        const res = await this.$request.post("/comment/reply", {
          parentId: this.currentComment.id,
          userId: user.id,
          content: this.appendContent.trim(),
          goodsId: this.currentComment.goodsId,
          rating: this.currentComment.rating
        });
        if (res.code === "200") {
          common_vendor.index.showToast({
            title: "回复成功",
            icon: "success"
          });
          this.closeAppendPopup();
          this.loadComments();
        } else {
          common_vendor.index.showToast({
            title: res.msg || "回复失败",
            icon: "none"
          });
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/comment/list.vue:455", "回复失败:", e);
        common_vendor.index.showToast({
          title: "回复失败",
          icon: "none"
        });
      }
    },
    getImageUrl: utils_image.getImageUrl,
    formatTime(time) {
      if (!time)
        return "";
      const date = new Date(time);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;
    },
    previewImage(images, index) {
      const urls = images.split(",").map((img) => this.getImageUrl(img));
      common_vendor.index.previewImage({
        urls,
        current: index
      });
    },
    goToGoods(goodsId) {
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${goodsId}`
      });
    },
    showAppendInput(item) {
      this.currentComment = item;
      this.appendContent = "";
      this.$refs.appendPopup.open();
    },
    closeAppendPopup() {
      this.$refs.appendPopup.close();
    },
    async submitAppend() {
      if (!this.appendContent.trim()) {
        common_vendor.index.showToast({
          title: "请输入追评内容",
          icon: "none"
        });
        return;
      }
      const user = common_vendor.index.getStorageSync("user") || {};
      try {
        const res = await this.$request.post("/comment/append", {
          commentId: this.currentComment.id,
          userId: user.id,
          content: this.appendContent.trim()
        });
        if (res.code === "200") {
          common_vendor.index.showToast({
            title: "追评成功",
            icon: "success"
          });
          this.closeAppendPopup();
          this.loadComments();
        } else {
          common_vendor.index.showToast({
            title: res.msg || "追评失败",
            icon: "none"
          });
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/comment/list.vue:527", "追评失败:", e);
        common_vendor.index.showToast({
          title: "追评失败",
          icon: "none"
        });
      }
    },
    deleteComment(item) {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定删除该评价吗？",
        success: async (res) => {
          if (res.confirm) {
            const user = common_vendor.index.getStorageSync("user") || {};
            try {
              const result = await this.$request.delete(`/comment/delete/${item.id}?userId=${user.id}`);
              if (result.code === "200") {
                common_vendor.index.showToast({
                  title: "删除成功",
                  icon: "success"
                });
                this.loadComments();
              } else {
                common_vendor.index.showToast({
                  title: result.msg || "删除失败",
                  icon: "none"
                });
              }
            } catch (e) {
              common_vendor.index.__f__("error", "at pages/comment/list.vue:557", "删除失败:", e);
              common_vendor.index.showToast({
                title: "删除失败",
                icon: "none"
              });
            }
          }
        }
      });
    }
  }
};
if (!Array) {
  const _easycom_uni_rate2 = common_vendor.resolveComponent("uni-rate");
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  const _easycom_uni_popup2 = common_vendor.resolveComponent("uni-popup");
  (_easycom_uni_rate2 + _easycom_uni_icons2 + _easycom_uni_popup2)();
}
const _easycom_uni_rate = () => "../../uni_modules/uni-rate/components/uni-rate/uni-rate.js";
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
const _easycom_uni_popup = () => "../../uni_modules/uni-popup/components/uni-popup/uni-popup.js";
if (!Math) {
  (_easycom_uni_rate + _easycom_uni_icons + _easycom_uni_popup)();
}
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  return common_vendor.e({
    a: $data.goodsId
  }, $data.goodsId ? {
    b: common_vendor.t($data.overallRating),
    c: common_vendor.p({
      value: Math.round($data.overallRating),
      size: 24,
      readonly: true
    }),
    d: common_vendor.t($data.commentList.length),
    e: common_vendor.f($data.ratingDistribution, (item, index, i0) => {
      return {
        a: common_vendor.t(5 - index),
        b: item.percentage + "%",
        c: common_vendor.t(item.count),
        d: index
      };
    }),
    f: common_vendor.t($data.commentList.length),
    g: $data.activeTab === "all" ? 1 : "",
    h: common_vendor.o(($event) => $options.loadCommentsByType("all"), "4d"),
    i: common_vendor.t($options.imageCount),
    j: $data.activeTab === "image" ? 1 : "",
    k: common_vendor.o(($event) => $options.loadCommentsByType("image"), "50"),
    l: common_vendor.t($options.positiveCount),
    m: $data.activeTab === "positive" ? 1 : "",
    n: common_vendor.o(($event) => $options.loadCommentsByType("positive"), "6d"),
    o: common_vendor.t($options.negativeCount),
    p: $data.activeTab === "negative" ? 1 : "",
    q: common_vendor.o(($event) => $options.loadCommentsByType("negative"), "37")
  } : {}, {
    r: $options.filteredComments.length > 0
  }, $options.filteredComments.length > 0 ? {
    s: common_vendor.f($options.filteredComments, (item, k0, i0) => {
      return common_vendor.e({
        a: $options.getAvatarUrl(item.userId),
        b: common_vendor.t(item.userName),
        c: "2e82a63a-1-" + i0,
        d: common_vendor.p({
          value: item.rating,
          size: 16,
          readonly: true
        }),
        e: common_vendor.t($options.formatTime(item.createTime)),
        f: common_vendor.t(item.content),
        g: item.appendList && item.appendList.length > 0
      }, item.appendList && item.appendList.length > 0 ? {
        h: common_vendor.f(item.appendList, (append, k1, i1) => {
          return {
            a: common_vendor.t($options.formatTime(append.createTime)),
            b: common_vendor.t(append.content),
            c: append.id
          };
        })
      } : {}, {
        i: item.merchantReply
      }, item.merchantReply ? {
        j: common_vendor.t(item.merchantReply)
      } : {}, {
        k: item.replyList && item.replyList.length > 0
      }, item.replyList && item.replyList.length > 0 ? {
        l: common_vendor.f(item.replyList, (reply, k1, i1) => {
          return {
            a: common_vendor.t(reply.userName),
            b: common_vendor.t($options.formatTime(reply.createTime)),
            c: common_vendor.t(reply.content),
            d: reply.id
          };
        })
      } : {}, {
        m: item.images
      }, item.images ? {
        n: common_vendor.f(item.images.split(","), (img, index, i1) => {
          return {
            a: index,
            b: $options.getImageUrl(img),
            c: common_vendor.o(($event) => $options.previewImage(item.images, index), index)
          };
        })
      } : {}, {
        o: "2e82a63a-2-" + i0,
        p: common_vendor.p({
          type: item.isLiked ? "star-filled" : "star",
          size: "24",
          color: item.isLiked ? "#ff9500" : "#999"
        }),
        q: common_vendor.t(item.likeCount || 0),
        r: common_vendor.o(($event) => $options.likeComment(item.id), item.id),
        s: "2e82a63a-3-" + i0,
        t: common_vendor.t(item.commentCount || 0),
        v: common_vendor.o(($event) => $options.showReplyInput(item), item.id)
      }, !$data.goodsId ? common_vendor.e({
        w: item.status !== "deleted"
      }, item.status !== "deleted" ? {
        x: common_vendor.o(($event) => $options.showAppendInput(item), item.id)
      } : {}, {
        y: item.status !== "deleted"
      }, item.status !== "deleted" ? {
        z: common_vendor.o(($event) => $options.deleteComment(item), item.id)
      } : {}) : {}, {
        A: item.id
      });
    }),
    t: common_vendor.p({
      type: "chatbubble",
      size: "24",
      color: "#999"
    }),
    v: !$data.goodsId
  } : {
    w: common_assets._imports_0$4,
    x: common_vendor.t($data.goodsId ? "暂无评价" : "暂无评价记录")
  }, {
    y: $options.filteredComments.length > 0
  }, $options.filteredComments.length > 0 ? {
    z: common_vendor.o((...args) => $options.loadMore && $options.loadMore(...args), "ec")
  } : {}, {
    A: common_vendor.o((...args) => $options.closeAppendPopup && $options.closeAppendPopup(...args), "e4"),
    B: $data.appendContent,
    C: common_vendor.o(($event) => $data.appendContent = $event.detail.value, "cc"),
    D: common_vendor.o((...args) => $options.closeAppendPopup && $options.closeAppendPopup(...args), "2f"),
    E: common_vendor.t($data.currentComment && $data.currentComment.isReply ? "提交回复" : "提交追评"),
    F: common_vendor.o(($event) => $data.currentComment && $data.currentComment.isReply ? $options.submitReply() : $options.submitAppend(), "00"),
    G: common_vendor.sr("appendPopup", "2e82a63a-4"),
    H: common_vendor.p({
      type: "bottom",
      ["background-color"]: "#fff"
    })
  });
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-2e82a63a"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/comment/list.js.map
