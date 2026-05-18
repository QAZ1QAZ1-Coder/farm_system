"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_image = require("../../utils/image.js");
const _sfc_main = {
  data() {
    return {
      activeTab: "completed",
      pendingCount: 0,
      completedCount: 0,
      totalViewCount: 0,
      totalLikeCount: 0,
      userInfo: {
        username: "",
        name: "",
        viewCount: 0,
        likeCount: 0,
        avatar: ""
      },
      pendingComments: [],
      completedComments: [],
      loading: true,
      showMenuIndex: -1,
      showCommentInput: null,
      commentReplyMap: {}
    };
  },
  computed: {
    currentMonth() {
      const date = /* @__PURE__ */ new Date();
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const nextMonth = String((date.getMonth() + 2) % 12 || 12).padStart(2, "0");
      return `${month}/${nextMonth}月`;
    }
  },
  onLoad() {
    this.loadData();
  },
  onShow() {
    this.refreshAllData();
  },
  methods: {
    async refreshAllData() {
      this.loading = true;
      try {
        await this.getUserInfo();
        await this.getCommentStats();
        await Promise.all([
          this.getPendingComments(),
          this.getCompletedComments()
        ]);
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/user/comment-center.vue:260", "加载数据失败:", error);
        common_vendor.index.showToast({ title: "网络错误，请重试", icon: "none" });
      } finally {
        this.loading = false;
      }
    },
    async loadData() {
      this.loading = true;
      try {
        await this.getUserInfo();
        await this.getCommentStats();
        if (this.activeTab === "completed") {
          await this.getCompletedComments();
        } else {
          await this.getPendingComments();
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/user/comment-center.vue:277", "加载数据失败:", error);
        common_vendor.index.showToast({ title: "网络错误，请重试", icon: "none" });
      } finally {
        this.loading = false;
      }
    },
    async getUserInfo() {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (user.id) {
        try {
          const res = await this.$request.get("/user/info", { id: user.id });
          if (res.code === "200") {
            this.userInfo = res.data || {
              username: user.username || "用户",
              name: user.name || "",
              viewCount: 0,
              likeCount: 0,
              avatar: ""
            };
          } else {
            common_vendor.index.showToast({ title: "网络错误", icon: "none" });
            this.userInfo = {
              username: user.username || "用户",
              name: user.name || "",
              viewCount: 0,
              likeCount: 0,
              avatar: ""
            };
          }
        } catch (error) {
          common_vendor.index.__f__("error", "at pages/user/comment-center.vue:308", "获取用户信息失败:", error);
          common_vendor.index.showToast({ title: "网络错误", icon: "none" });
          this.userInfo = {
            username: user.username || "用户",
            name: user.name || "",
            viewCount: 0,
            likeCount: 0,
            avatar: ""
          };
        }
      } else {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        setTimeout(() => {
          common_vendor.index.navigateBack();
        }, 1500);
      }
    },
    async getCommentStats() {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (user.id) {
        try {
          const res = await this.$request.get("/comment/stats", { userId: user.id });
          if (res.code === "200") {
            this.pendingCount = res.data.pendingCount || 0;
            this.completedCount = res.data.completedCount || 0;
            this.totalViewCount = res.data.totalViewCount || 0;
            this.totalLikeCount = res.data.totalLikeCount || 0;
          }
        } catch (error) {
          common_vendor.index.__f__("error", "at pages/user/comment-center.vue:338", "获取评价统计失败:", error);
        }
      }
    },
    async getPendingComments() {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (user.id) {
        try {
          const res = await this.$request.get("/comment/pending", { userId: user.id });
          if (res.code === "200") {
            this.pendingComments = res.data || [];
          }
        } catch (error) {
          common_vendor.index.__f__("error", "at pages/user/comment-center.vue:352", "获取待评价列表失败", error);
          this.pendingComments = [];
        }
      }
    },
    async getCompletedComments() {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (user.id) {
        try {
          const res = await this.$request.get("/comment/completed", { userId: user.id });
          if (res.code === "200") {
            this.completedComments = res.data || [];
            for (const comment of this.completedComments) {
              if (comment.id) {
                this.incrementViewCount(comment.id);
              }
            }
            this.getCommentStats();
          }
        } catch (error) {
          common_vendor.index.__f__("error", "at pages/user/comment-center.vue:373", "获取已评价列表失败", error);
          this.completedComments = [];
        }
      }
    },
    getImageUrl: utils_image.getImageUrl,
    getAvatarUrl: utils_image.getAvatarUrl,
    switchTab(tab) {
      if (tab === "pending") {
        common_vendor.index.setStorageSync("orderActiveStatus", "已完成");
        common_vendor.index.navigateTo({
          url: "/pages/order/order"
        });
      } else {
        this.activeTab = tab;
        this.getCompletedComments();
      }
    },
    async loadPendingAndNavigate() {
      try {
        await this.getPendingComments();
        if (this.pendingComments.length > 0) {
          this.goToComment(this.pendingComments[0]);
        } else {
          this.activeTab = "pending";
          common_vendor.index.showToast({ title: "暂无待评价商品", icon: "none" });
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/user/comment-center.vue:409", "加载待评价列表失败", error);
        common_vendor.index.showToast({ title: "网络错误", icon: "none" });
      }
    },
    goToGoodsDetail(goodsId) {
      common_vendor.index.navigateTo({
        url: `/pages/product/detail?id=${goodsId}`
      });
    },
    goToComment(item) {
      if (!item) {
        common_vendor.index.showToast({ title: "商品信息获取失败", icon: "none" });
        return;
      }
      const orderId = item.orderId || item.id || item.order_id;
      const goodsId = item.goodsId || item.goods_id;
      common_vendor.index.navigateTo({
        url: `/pages/comment/publish?orderId=${orderId}&goodsId=${goodsId}&goodsName=${encodeURIComponent(item.goodsName || "")}&goodsImg=${encodeURIComponent(item.goodsImg || "")}&price=${item.price || 0}`
      });
    },
    toggleMenu(index) {
      if (this.showMenuIndex === index) {
        this.showMenuIndex = -1;
      } else {
        this.showMenuIndex = index;
      }
    },
    toggleAnonymous(comment) {
      try {
        comment.isAnonymous = !comment.isAnonymous;
        common_vendor.index.showToast({
          title: comment.isAnonymous ? "已设为匿名" : "已取消匿名",
          icon: "success"
        });
        this.showMenuIndex = -1;
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/user/comment-center.vue:451", "切换匿名状态失败", error);
        common_vendor.index.showToast({
          title: "操作失败",
          icon: "none"
        });
      }
    },
    formatDate(dateStr) {
      if (!dateStr)
        return "";
      if (typeof dateStr === "string" && dateStr.includes("T")) {
        return dateStr.split("T")[0];
      }
      let date;
      try {
        date = new Date(dateStr);
        if (isNaN(date.getTime())) {
          if (dateStr && dateStr.includes("/")) {
            const parts = dateStr.split(" ")[0].split("/");
            if (parts.length === 3) {
              date = new Date(parts[0], parts[1] - 1, parts[2]);
            }
          }
        }
        if (isNaN(date.getTime()))
          return dateStr;
      } catch (e) {
        return dateStr || "";
      }
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");
      return `${year}-${month}-${day}`;
    },
    toggleLike(comment) {
      const user = common_vendor.index.getStorageSync("user") || {};
      if (!user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      this.$request.post("/comment/toggleLike", {
        commentId: comment.id,
        userId: user.id
      }).then((res) => {
        if (res.code === "200" && res.data) {
          comment.isLiked = res.data.isLiked;
          comment.likeCount = res.data.likeCount || 0;
          this.getCommentStats();
        }
      }).catch((error) => {
        common_vendor.index.__f__("error", "at pages/user/comment-center.vue:502", "切换点赞状态失败", error);
        common_vendor.index.showToast({ title: "操作失败", icon: "none" });
      });
    },
    toggleCommentInput(comment) {
      if (!comment || !comment.id) {
        this.showCommentInput = null;
        return;
      }
      if (this.showCommentInput === comment.id) {
        this.showCommentInput = null;
      } else {
        this.showCommentInput = comment.id;
        if (!this.commentReplyMap[comment.id]) {
          this.commentReplyMap[comment.id] = "";
        }
      }
    },
    sendComment(comment) {
      common_vendor.index.__f__("log", "at pages/user/comment-center.vue:525", "发送评论按钮被点击", comment);
      const user = common_vendor.index.getStorageSync("user") || {};
      common_vendor.index.__f__("log", "at pages/user/comment-center.vue:527", "用户信息:", user);
      if (!user.id) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        return;
      }
      const content = this.commentReplyMap[comment.id];
      common_vendor.index.__f__("log", "at pages/user/comment-center.vue:534", "评论内容:", content);
      if (!content || content.trim() === "") {
        common_vendor.index.showToast({ title: "请输入评论内容", icon: "none" });
        return;
      }
      try {
        common_vendor.index.__f__("log", "at pages/user/comment-center.vue:542", "准备发送评论", {
          userId: user.id,
          parentId: comment.id,
          content: content.trim(),
          isAnonymous: false
        });
        this.$request.post("/comment/reply", {
          userId: user.id,
          parentId: comment.id,
          content: content.trim(),
          isAnonymous: false
        }).then((res) => {
          if (res.code === "200") {
            this.getCompletedComments();
            this.getCommentStats();
            this.commentReplyMap[comment.id] = "";
            this.showCommentInput = null;
            common_vendor.index.showToast({ title: "评论成功", icon: "success" });
          } else {
            common_vendor.index.showToast({ title: res.msg || "评论失败", icon: "none" });
          }
        }).catch((error) => {
          common_vendor.index.__f__("error", "at pages/user/comment-center.vue:564", "评论发送失", error);
          common_vendor.index.showToast({ title: "网络错误", icon: "none" });
        });
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/user/comment-center.vue:568", "发送评论失", error);
        common_vendor.index.showToast({ title: "操作失败", icon: "none" });
      }
    },
    incrementViewCount(commentId) {
      this.$request.post("/comment/view", {
        commentId
      }).then((res) => {
        if (res.code === "200") {
          const comment = this.completedComments.find((c) => c.id === commentId);
          if (comment) {
            comment.viewCount = (comment.viewCount || 0) + 1;
          }
        }
      }).catch((error) => {
        common_vendor.index.__f__("error", "at pages/user/comment-center.vue:584", "增加浏览量失", error);
      });
    },
    onAvatarError(e) {
      e.detail.src = "/static/images/default-avatar.png";
    },
    onCommentAvatarError(e, comment) {
      e.detail.src = "/static/images/default-avatar.png";
      comment.userAvatar = "";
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
    a: $data.loading
  }, $data.loading ? {
    b: common_vendor.p({
      type: "spinner",
      size: "48",
      color: "#0f5238",
      animation: "spin"
    })
  } : common_vendor.e({
    c: $options.getAvatarUrl($data.userInfo.avatar),
    d: common_vendor.o((...args) => $options.onAvatarError && $options.onAvatarError(...args), "5f"),
    e: common_vendor.t($data.userInfo.username || $data.userInfo.name || "用户"),
    f: common_vendor.t($data.totalViewCount),
    g: common_vendor.t($data.totalLikeCount),
    h: common_vendor.t($data.pendingCount),
    i: common_vendor.o(($event) => $options.switchTab("pending"), "f9"),
    j: common_vendor.t($data.completedCount),
    k: common_vendor.o(($event) => $options.switchTab("completed"), "d2"),
    l: $data.activeTab === "completed" && $data.completedComments.length > 0
  }, $data.activeTab === "completed" && $data.completedComments.length > 0 ? {
    m: common_vendor.t($options.currentMonth),
    n: common_vendor.f($data.completedComments, (comment, index, i0) => {
      return common_vendor.e({
        a: $options.getAvatarUrl(comment.userAvatar),
        b: common_vendor.o(($event) => $options.onCommentAvatarError($event, comment), comment.id),
        c: common_vendor.t(comment.userName || "用户"),
        d: common_vendor.t(comment.isAnonymous ? "匿名评价" : "公开评价"),
        e: common_vendor.f(5, (n, k1, i1) => {
          return {
            a: n,
            b: "48770a1d-1-" + i0 + "-" + i1,
            c: common_vendor.p({
              type: "star-filled",
              size: "14",
              color: n <= (comment.rating || 5) ? "#e9c46a" : "#e0e0e0"
            })
          };
        }),
        f: common_vendor.t($options.formatDate(comment.createTime)),
        g: "48770a1d-2-" + i0,
        h: common_vendor.o(($event) => $options.toggleMenu(index), comment.id),
        i: common_vendor.t(comment.content),
        j: $options.getImageUrl(comment.goodsImg),
        k: common_vendor.t(comment.goodsName),
        l: common_vendor.t(comment.price),
        m: "48770a1d-3-" + i0,
        n: common_vendor.o(($event) => $options.goToGoodsDetail(comment.goodsId), comment.id),
        o: "48770a1d-4-" + i0,
        p: common_vendor.t(comment.viewCount || 0),
        q: "48770a1d-5-" + i0,
        r: common_vendor.p({
          type: comment.isLiked ? "heart-filled" : "heart",
          size: "20",
          color: comment.isLiked ? "#e76f51" : "#c7c7c7"
        }),
        s: common_vendor.t(comment.likeCount || 0),
        t: comment.isLiked ? 1 : "",
        v: common_vendor.o(($event) => $options.toggleLike(comment), comment.id),
        w: "48770a1d-6-" + i0,
        x: common_vendor.t(comment.commentCount || 0),
        y: common_vendor.o(($event) => $options.toggleCommentInput(comment), comment.id),
        z: $data.showCommentInput === comment.id
      }, $data.showCommentInput === comment.id ? {
        A: $data.commentReplyMap[comment.id],
        B: common_vendor.o(($event) => $data.commentReplyMap[comment.id] = $event.detail.value, comment.id),
        C: common_vendor.o(($event) => $options.toggleCommentInput(null), comment.id),
        D: common_vendor.o(($event) => $options.sendComment(comment), comment.id),
        E: !$data.commentReplyMap[comment.id] || $data.commentReplyMap[comment.id].trim() === ""
      } : {}, {
        F: comment.appendList && comment.appendList.length > 0
      }, comment.appendList && comment.appendList.length > 0 ? {
        G: common_vendor.f(comment.appendList, (append, k1, i1) => {
          return common_vendor.e({
            a: $options.getAvatarUrl(append.userAvatar || comment.userAvatar),
            b: common_vendor.o((...args) => $options.onAvatarError && $options.onAvatarError(...args), append.id),
            c: common_vendor.t(append.userName || comment.userName || "用户"),
            d: common_vendor.t(append.content),
            e: common_vendor.t($options.formatDate(append.createTime)),
            f: append.images
          }, append.images ? {
            g: common_vendor.f(append.images.split(","), (img, imgIndex, i2) => {
              return {
                a: imgIndex,
                b: $options.getImageUrl(img)
              };
            })
          } : {}, {
            h: append.id
          });
        })
      } : {}, {
        H: comment.replyList && comment.replyList.length > 0
      }, comment.replyList && comment.replyList.length > 0 ? {
        I: common_vendor.f(comment.replyList, (reply, k1, i1) => {
          return {
            a: $options.getAvatarUrl(reply.userAvatar),
            b: common_vendor.o((...args) => $options.onAvatarError && $options.onAvatarError(...args), reply.id),
            c: common_vendor.t(reply.userName || "用户"),
            d: common_vendor.t(reply.content),
            e: common_vendor.t($options.formatDate(reply.createTime)),
            f: reply.id
          };
        })
      } : {}, {
        J: $data.showMenuIndex === index
      }, $data.showMenuIndex === index ? {
        K: common_vendor.t(comment.isAnonymous ? "取消匿名" : "设为匿名"),
        L: common_vendor.o(($event) => $options.toggleAnonymous(comment), comment.id),
        M: common_vendor.o(($event) => $options.toggleMenu(-1), comment.id)
      } : {}, {
        N: comment.id
      });
    }),
    o: common_vendor.p({
      type: "more",
      size: "24",
      color: "#707973"
    }),
    p: common_vendor.p({
      type: "right",
      size: "20",
      color: "#c7c7c7"
    }),
    q: common_vendor.p({
      type: "eye",
      size: "14",
      color: "#c7c7c7"
    }),
    r: common_vendor.p({
      type: "chat",
      size: "20",
      color: "#c7c7c7"
    })
  } : {}, {
    s: $data.activeTab === "pending" && $data.pendingComments.length > 0
  }, $data.activeTab === "pending" && $data.pendingComments.length > 0 ? {
    t: common_vendor.t($options.currentMonth),
    v: common_vendor.f($data.pendingComments, (item, k0, i0) => {
      return {
        a: $options.getImageUrl(item.goodsImg),
        b: common_vendor.t(item.goodsName),
        c: common_vendor.t(item.price),
        d: "48770a1d-7-" + i0,
        e: common_vendor.o(($event) => $options.goToGoodsDetail(item.goodsId), item.id),
        f: common_vendor.o(($event) => $options.goToComment(item), item.id),
        g: item.id,
        h: common_vendor.o(($event) => $options.goToComment(item), item.id)
      };
    }),
    w: common_vendor.p({
      type: "right",
      size: "20",
      color: "#c7c7c7"
    })
  } : {}, {
    x: $data.activeTab === "pending" && $data.pendingComments.length === 0 || $data.activeTab === "completed" && $data.completedComments.length === 0
  }, $data.activeTab === "pending" && $data.pendingComments.length === 0 || $data.activeTab === "completed" && $data.completedComments.length === 0 ? {
    y: common_vendor.p({
      type: "chat",
      size: "80",
      color: "#c7c7c7"
    }),
    z: common_vendor.t($data.activeTab === "pending" ? "暂无待评价订单" : "暂无评价记录")
  } : {}));
}
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-48770a1d"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/user/comment-center.js.map
