// 消息中心API封装
// 对接后端 /message/user/* 系列接口
// 使用项目统一的 request 工具发送请求

/**
 * 获取用户消息列表（分页，支持分类筛选）
 * @param {Object} params - 查询参数
 * @param {string} [params.type] - 消息类型：ORDER/NOTICE/AUDIT/DELIVERY/ACTIVITY
 * @param {number} [params.pageNum=1] - 页码
 * @param {number} [params.pageSize=10] - 每页条数
 */
export const getMessageList = (params = {}) => {
    const cleanParams = {}
    if (params.type && params.type !== '') {
        cleanParams.type = params.type
    }
    if (params.pageNum) cleanParams.pageNum = params.pageNum
    if (params.pageSize) cleanParams.pageSize = params.pageSize
    return uni.$request.get('/message/user/list', cleanParams)
}

/**
 * 获取用户未读消息数量
 */
export const getUnreadCount = () => {
    return uni.$request.get('/message/user/unreadCount')
}

/**
 * 获取消息详情（同时标记为已读）
 * @param {number} id - 消息ID
 */
export const getMessageDetail = (id) => {
    return uni.$request.get(`/message/user/detail/${id}`)
}

/**
 * 标记单条消息为已读
 * @param {number} id - 消息ID
 */
export const markMessageRead = (id) => {
    return uni.$request.put(`/message/user/markRead/${id}`)
}

/**
 * 全部标记已读
 */
export const markAllRead = () => {
    return uni.$request.put('/message/user/markAllRead')
}

/**
 * 删除消息（逻辑删除）
 * @param {number} id - 消息ID
 */
export const deleteMessage = (id) => {
    return uni.$request.delete(`/message/user/delete/${id}`)
}
