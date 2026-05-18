"use strict";
const common_vendor = require("../common/vendor.js");
const getMessageList = (params = {}) => {
  const cleanParams = {};
  if (params.type && params.type !== "") {
    cleanParams.type = params.type;
  }
  if (params.pageNum)
    cleanParams.pageNum = params.pageNum;
  if (params.pageSize)
    cleanParams.pageSize = params.pageSize;
  return common_vendor.index.$request.get("/message/user/list", cleanParams);
};
const getUnreadCount = () => {
  return common_vendor.index.$request.get("/message/user/unreadCount");
};
const getMessageDetail = (id) => {
  return common_vendor.index.$request.get(`/message/user/detail/${id}`);
};
const markMessageRead = (id) => {
  return common_vendor.index.$request.put(`/message/user/markRead/${id}`);
};
const markAllRead = () => {
  return common_vendor.index.$request.put("/message/user/markAllRead");
};
const deleteMessage = (id) => {
  return common_vendor.index.$request.delete(`/message/user/delete/${id}`);
};
exports.deleteMessage = deleteMessage;
exports.getMessageDetail = getMessageDetail;
exports.getMessageList = getMessageList;
exports.getUnreadCount = getUnreadCount;
exports.markAllRead = markAllRead;
exports.markMessageRead = markMessageRead;
//# sourceMappingURL=../../.sourcemap/mp-weixin/api/message.js.map
