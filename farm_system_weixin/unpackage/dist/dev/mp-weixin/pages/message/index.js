"use strict";
const common_vendor = require("../../common/vendor.js");
const api_message = require("../../api/message.js");
if (!Array) {
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  const _easycom_uni_load_more2 = common_vendor.resolveComponent("uni-load-more");
  (_easycom_uni_icons2 + _easycom_uni_load_more2)();
}
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
const _easycom_uni_load_more = () => "../../uni_modules/uni-load-more/components/uni-load-more/uni-load-more.js";
if (!Math) {
  (_easycom_uni_icons + _easycom_uni_load_more)();
}
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const categories = [
      { label: "全部", value: "" },
      { label: "订单物流", value: "ORDER" },
      { label: "平台活动", value: "ACTIVITY" },
      { label: "系统通知", value: "SYSTEM" },
      { label: "助农公告", value: "NOTICE" }
    ];
    const currentType = common_vendor.ref("");
    const messageList = common_vendor.ref([]);
    const unreadCount = common_vendor.ref(0);
    const loading = common_vendor.ref(false);
    const pageNum = common_vendor.ref(1);
    const pageSize = common_vendor.ref(10);
    const hasMore = common_vendor.ref(true);
    const loadMoreStatus = common_vendor.ref("more");
    const total = common_vendor.ref(0);
    const isEditMode = common_vendor.ref(false);
    const selectedIds = common_vendor.ref([]);
    common_vendor.onMounted(() => {
      loadMessages();
      fetchUnreadCount();
    });
    common_vendor.onPullDownRefresh(() => {
      pageNum.value = 1;
      hasMore.value = true;
      messageList.value = [];
      loadMessages(true);
      fetchUnreadCount();
    });
    common_vendor.onReachBottom(() => {
      if (hasMore.value && !loading.value) {
        loadMessages();
      }
    });
    const switchCategory = (type) => {
      currentType.value = type;
      pageNum.value = 1;
      hasMore.value = true;
      messageList.value = [];
      loadMessages();
    };
    const loadMessages = async (isRefresh = false) => {
      if (loading.value)
        return;
      loading.value = true;
      loadMoreStatus.value = "loading";
      try {
        const params = {
          pageNum: pageNum.value,
          pageSize: pageSize.value
        };
        if (currentType.value && currentType.value !== "") {
          if (currentType.value === "ORDER") {
            params.type = "ORDER,DELIVERY";
          } else {
            params.type = currentType.value;
          }
        }
        const res = await api_message.getMessageList(params);
        if (res.code === "200" && res.data) {
          const pageData = res.data;
          if (pageNum.value === 1) {
            messageList.value = pageData.list || [];
            total.value = pageData.total || 0;
          } else {
            messageList.value = [...messageList.value, ...pageData.list || []];
          }
          hasMore.value = pageData.hasNextPage;
          loadMoreStatus.value = hasMore.value ? "more" : "noMore";
          if (hasMore.value) {
            pageNum.value++;
          }
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/message/index.vue:206", "加载消息失败:", e);
        loadMoreStatus.value = "more";
      } finally {
        loading.value = false;
        if (isRefresh) {
          common_vendor.index.stopPullDownRefresh();
        }
      }
    };
    const fetchUnreadCount = async () => {
      try {
        const res = await api_message.getUnreadCount();
        if (res.code === "200") {
          unreadCount.value = res.data || 0;
          updateTabBarBadge();
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/message/index.vue:226", "获取未读数量失败:", e);
      }
    };
    const updateTabBarBadge = () => {
      const TAB_BAR_PAGES = [
        "pages/index/index",
        "pages/message/index",
        "pages/cart/cart",
        "pages/my/my"
      ];
      try {
        const pages = getCurrentPages();
        if (!pages || pages.length === 0) {
          common_vendor.index.__f__("log", "at pages/message/index.vue:242", "无法获取页面栈，跳过更新红点");
          return;
        }
        const currentPage = pages[pages.length - 1];
        const currentRoute = currentPage.route || "";
        if (!TAB_BAR_PAGES.includes(currentRoute)) {
          common_vendor.index.__f__("log", "at pages/message/index.vue:250", "当前非TabBar页面，跳过更新红点:", currentRoute);
          return;
        }
        if (unreadCount.value > 0) {
          common_vendor.index.setTabBarBadge({
            index: 1,
            text: unreadCount.value > 99 ? "99+" : String(unreadCount.value),
            success: () => {
              common_vendor.index.__f__("log", "at pages/message/index.vue:259", "设置消息红点成功");
            },
            fail: (err) => {
              common_vendor.index.__f__("warn", "at pages/message/index.vue:262", "设置消息红点失败:", err);
            }
          });
        } else {
          common_vendor.index.removeTabBarBadge({
            index: 1,
            success: () => {
              common_vendor.index.__f__("log", "at pages/message/index.vue:269", "移除消息红点成功");
            },
            fail: (err) => {
              common_vendor.index.__f__("warn", "at pages/message/index.vue:272", "移除消息红点失败:", err);
            }
          });
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/message/index.vue:277", "更新TabBar红点异常:", e);
      }
    };
    const handleMarkAllRead = async () => {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定将所有消息标记为已读？",
        success: async (res) => {
          if (res.confirm) {
            try {
              const result = await api_message.markAllRead();
              if (result.code === "200") {
                common_vendor.index.showToast({ title: "已全部标记为已读", icon: "success" });
                unreadCount.value = 0;
                messageList.value.forEach((item) => {
                  item.isRead = 1;
                });
                updateTabBarBadge();
              }
            } catch (e) {
              common_vendor.index.showToast({ title: "操作失败", icon: "none" });
            }
          }
        }
      });
    };
    const toggleEditMode = () => {
      isEditMode.value = !isEditMode.value;
      if (!isEditMode.value) {
        selectedIds.value = [];
      }
    };
    const cancelEdit = () => {
      isEditMode.value = false;
      selectedIds.value = [];
    };
    const toggleSelect = (item) => {
      const index = selectedIds.value.indexOf(item.id);
      if (index > -1) {
        selectedIds.value.splice(index, 1);
      } else {
        selectedIds.value.push(item.id);
      }
    };
    const batchDelete = () => {
      if (selectedIds.value.length === 0) {
        common_vendor.index.showToast({ title: "请先选择要删除的消息", icon: "none" });
        return;
      }
      common_vendor.index.showModal({
        title: "确认删除",
        content: `确定删除选中的 ${selectedIds.value.length} 条消息吗？`,
        confirmColor: "#e74c3c",
        success: async (res) => {
          if (res.confirm) {
            try {
              for (const id of selectedIds.value) {
                await api_message.deleteMessage(id);
              }
              messageList.value = messageList.value.filter((item) => !selectedIds.value.includes(item.id));
              total.value -= selectedIds.value.length;
              common_vendor.index.showToast({
                title: `已删除 ${selectedIds.value.length} 条消息`,
                icon: "success"
              });
              cancelEdit();
            } catch (e) {
              common_vendor.index.__f__("error", "at pages/message/index.vue:363", "批量删除失败:", e);
              common_vendor.index.showToast({ title: "删除失败，请重试", icon: "none" });
            }
          }
        }
      });
    };
    const goToDetail = async (item) => {
      if (item.isRead === 0) {
        try {
          await api_message.markMessageRead(item.id);
          item.isRead = 1;
          unreadCount.value = Math.max(0, unreadCount.value - 1);
          updateTabBarBadge();
        } catch (e) {
          common_vendor.index.__f__("error", "at pages/message/index.vue:380", "标记已读失败:", e);
        }
      }
      common_vendor.index.navigateTo({
        url: `/pages/message/detail?id=${item.id}`
      });
    };
    const getIconType = (type) => {
      const iconMap = {
        "ORDER": "shop",
        "DELIVERY": "paperplane",
        "ACTIVITY": "gift",
        "SYSTEM": "notification",
        "NOTICE": "flag",
        "INVENTORY": "box",
        "AUDIT": "checkbox"
      };
      return iconMap[type] || "chat";
    };
    const getIconColor = (type) => {
      const colorMap = {
        "ORDER": "#1565c0",
        "DELIVERY": "#389e0d",
        "ACTIVITY": "#c62828",
        "SYSTEM": "#7b1fa2",
        "NOTICE": "#2e7d32",
        "INVENTORY": "#e65100",
        "AUDIT": "#0277bd"
      };
      return colorMap[type] || "#0f5238";
    };
    const getIconClass = (type) => {
      const classMap = {
        "ORDER": "icon-order",
        "DELIVERY": "icon-delivery",
        "ACTIVITY": "icon-activity",
        "SYSTEM": "icon-system",
        "NOTICE": "icon-notice",
        "INVENTORY": "icon-inventory",
        "AUDIT": "icon-audit"
      };
      return classMap[type] || "icon-notice";
    };
    const formatTime = (timeStr) => {
      if (!timeStr)
        return "";
      const date = new Date(timeStr);
      const now = /* @__PURE__ */ new Date();
      const diff = now - date;
      const minute = 60 * 1e3;
      const hour = 60 * minute;
      const day = 24 * hour;
      if (diff < minute)
        return "刚刚";
      if (diff < hour)
        return Math.floor(diff / minute) + "分钟前";
      if (diff < day)
        return Math.floor(diff / hour) + "小时前";
      if (diff < 2 * day)
        return "昨天";
      if (diff < 7 * day)
        return Math.floor(diff / day) + "天前";
      const y = date.getFullYear();
      const m = String(date.getMonth() + 1).padStart(2, "0");
      const d = String(date.getDate()).padStart(2, "0");
      return `${y}-${m}-${d}`;
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: unreadCount.value > 0
      }, unreadCount.value > 0 ? {
        b: common_vendor.t(unreadCount.value > 99 ? "99+" : unreadCount.value)
      } : {}, {
        c: isEditMode.value
      }, isEditMode.value ? {
        d: common_vendor.o(cancelEdit, "64"),
        e: common_vendor.p({
          type: "trash",
          size: "16",
          color: selectedIds.value.length > 0 ? "#e74c3c" : "#9ca396"
        }),
        f: common_vendor.t(selectedIds.value.length),
        g: selectedIds.value.length > 0 ? "#e74c3c" : "#9ca396",
        h: common_vendor.o(batchDelete, "08"),
        i: selectedIds.value.length === 0 ? 1 : ""
      } : common_vendor.e({
        j: unreadCount.value > 0
      }, unreadCount.value > 0 ? {
        k: common_vendor.o(handleMarkAllRead, "41")
      } : {}, {
        l: common_vendor.p({
          type: "compose",
          size: "18",
          color: "#0f5238"
        }),
        m: common_vendor.o(toggleEditMode, "5c")
      }), {
        n: common_vendor.f(categories, (item, k0, i0) => {
          return {
            a: common_vendor.t(item.label),
            b: currentType.value === item.value ? 1 : "",
            c: item.value,
            d: common_vendor.o(($event) => switchCategory(item.value), item.value)
          };
        }),
        o: loading.value && messageList.value.length === 0
      }, loading.value && messageList.value.length === 0 ? {
        p: common_vendor.f(5, (i, k0, i0) => {
          return {
            a: i
          };
        })
      } : common_vendor.e({
        q: !loading.value && messageList.value.length === 0
      }, !loading.value && messageList.value.length === 0 ? {
        r: common_vendor.p({
          type: "notification",
          size: "64",
          color: "#c8d6c0"
        })
      } : {}, {
        s: common_vendor.f(messageList.value, (item, k0, i0) => {
          return common_vendor.e(isEditMode.value ? common_vendor.e({
            a: selectedIds.value.includes(item.id)
          }, selectedIds.value.includes(item.id) ? {
            b: "780fc0ad-3-" + i0,
            c: common_vendor.p({
              type: "checkmarkempty",
              size: "14",
              color: "#ffffff"
            })
          } : {}, {
            d: selectedIds.value.includes(item.id) ? 1 : "",
            e: common_vendor.o(($event) => toggleSelect(item), item.id)
          }) : {}, {
            f: "780fc0ad-4-" + i0,
            g: common_vendor.p({
              type: getIconType(item.type),
              size: "22",
              color: getIconColor(item.type)
            }),
            h: common_vendor.n(getIconClass(item.type)),
            i: common_vendor.t(item.title),
            j: item.isRead === 0
          }, item.isRead === 0 ? {} : {}, {
            k: common_vendor.t(item.content),
            l: common_vendor.t(item.typeDesc),
            m: common_vendor.t(formatTime(item.createTime)),
            n: item.isRead === 0 ? 1 : "",
            o: item.id,
            p: common_vendor.o(($event) => isEditMode.value ? toggleSelect(item) : goToDetail(item), item.id)
          });
        }),
        t: isEditMode.value,
        v: isEditMode.value ? 1 : "",
        w: messageList.value.length > 0
      }, messageList.value.length > 0 ? {
        x: common_vendor.p({
          status: loadMoreStatus.value
        })
      } : {}));
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-780fc0ad"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/message/index.js.map
