"use strict";
const common_vendor = require("../../common/vendor.js");
const api_message = require("../../api/message.js");
if (!Array) {
  const _easycom_uni_load_more2 = common_vendor.resolveComponent("uni-load-more");
  const _easycom_uni_icons2 = common_vendor.resolveComponent("uni-icons");
  (_easycom_uni_load_more2 + _easycom_uni_icons2)();
}
const _easycom_uni_load_more = () => "../../uni_modules/uni-load-more/components/uni-load-more/uni-load-more.js";
const _easycom_uni_icons = () => "../../uni_modules/uni-icons/components/uni-icons/uni-icons.js";
if (!Math) {
  (_easycom_uni_load_more + _easycom_uni_icons)();
}
const _sfc_main = {
  __name: "detail",
  setup(__props) {
    const message = common_vendor.ref(null);
    const loading = common_vendor.ref(true);
    const messageId = common_vendor.ref(null);
    common_vendor.onLoad((options) => {
      if (options.id) {
        messageId.value = options.id;
        loadDetail();
      }
    });
    const loadDetail = async () => {
      loading.value = true;
      try {
        const res = await api_message.getMessageDetail(messageId.value);
        if (res.code === "200" && res.data) {
          message.value = res.data;
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/message/detail.vue:80", "加载消息详情失败:", e);
        common_vendor.index.showToast({ title: "加载失败", icon: "none" });
      } finally {
        loading.value = false;
      }
    };
    const handleDelete = () => {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定删除该消息？",
        success: async (res) => {
          if (res.confirm) {
            try {
              const result = await api_message.deleteMessage(messageId.value);
              if (result.code === "200") {
                common_vendor.index.showToast({ title: "已删除", icon: "success" });
                setTimeout(() => {
                  common_vendor.index.navigateBack();
                }, 1500);
              }
            } catch (e) {
              common_vendor.index.showToast({ title: "删除失败", icon: "none" });
            }
          }
        }
      });
    };
    const getSenderLabel = (senderType) => {
      const labelMap = {
        "SYSTEM": "系统",
        "ADMIN": "管理员",
        "SELLER": "商家",
        "MERCHANT": "商家",
        "USER": "用户"
      };
      return labelMap[senderType] || "系统";
    };
    const isShowRelatedInfo = (msg) => {
      const showTypes = ["ORDER", "DELIVERY", "INVENTORY", "AUDIT"];
      return showTypes.includes(msg.type) || msg.relatedType === "ORDER" || msg.relatedType === "GOODS";
    };
    const getRelatedIcon = (type) => {
      const iconMap = {
        "ORDER": "shop",
        "DELIVERY": "paperplane",
        "INVENTORY": "box",
        "GOODS": "gift",
        "AUDIT": "checkbox"
      };
      return iconMap[type] || "link";
    };
    const getRelatedLabel = (msg) => {
      if (msg.relatedType === "GOODS")
        return `关联商品ID：${msg.relatedId}`;
      if (msg.type === "INVENTORY")
        return `预警商品ID：${msg.relatedId}`;
      if (["ORDER", "DELIVERY"].includes(msg.type))
        return `关联订单号：${msg.relatedId}`;
      return `查看详情`;
    };
    const goToRelated = () => {
      if (!message.value || !message.value.relatedId)
        return;
      const type = message.value.relatedType || message.value.type;
      const id = message.value.relatedId;
      if (type === "ORDER" || ["ORDER", "DELIVERY"].includes(message.value.type)) {
        common_vendor.index.navigateTo({ url: `/pages/order/detail?id=${id}` });
      } else if (type === "GOODS" || message.value.type === "INVENTORY") {
        common_vendor.index.navigateTo({ url: `/pages/goods/detail?id=${id}` });
      }
    };
    const formatTime = (timeStr) => {
      if (!timeStr)
        return "";
      const date = new Date(timeStr);
      const y = date.getFullYear();
      const m = String(date.getMonth() + 1).padStart(2, "0");
      const d = String(date.getDate()).padStart(2, "0");
      const h = String(date.getHours()).padStart(2, "0");
      const min = String(date.getMinutes()).padStart(2, "0");
      return `${y}-${m}-${d} ${h}:${min}`;
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {
        b: common_vendor.p({
          status: "loading"
        })
      } : message.value ? common_vendor.e({
        d: common_vendor.t(message.value.typeDesc),
        e: common_vendor.n("tag-" + message.value.type),
        f: common_vendor.t(message.value.title),
        g: common_vendor.t(formatTime(message.value.createTime)),
        h: message.value.senderType
      }, message.value.senderType ? {
        i: common_vendor.t(getSenderLabel(message.value.senderType))
      } : {}, {
        j: common_vendor.t(message.value.content),
        k: message.value.relatedId && isShowRelatedInfo(message.value)
      }, message.value.relatedId && isShowRelatedInfo(message.value) ? {
        l: common_vendor.p({
          type: getRelatedIcon(message.value.relatedType || message.value.type),
          size: "20",
          color: "#389e0d"
        }),
        m: common_vendor.t(getRelatedLabel(message.value)),
        n: common_vendor.p({
          type: "right",
          size: "16",
          color: "#9ca396"
        }),
        o: common_vendor.o(goToRelated, "11")
      } : {}, {
        p: common_vendor.p({
          type: "trash",
          size: "18",
          color: "#e74c3c"
        }),
        q: common_vendor.o(handleDelete, "dd")
      }) : {
        r: common_vendor.p({
          type: "notification",
          size: "64",
          color: "#c8d6c0"
        })
      }, {
        c: message.value
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-5fe0c721"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/message/detail.js.map
