import request from '@/utils/request'

/**
 * 获取会话列表
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码（默认1）
 * @param {number} params.pageSize - 每页数量（默认20）
 * @returns {Promise} 会话列表
 */
export function getSessions(params = {}) {
  return request({
    url: '/chat/sessions',
    method: 'get',
    params: {
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 20
    }
  })
}

/**
 * 获取会话详情
 * @param {string} sessionId - 会话ID
 * @returns {Promise} 会话详情
 */
export function getSessionDetail(sessionId) {
  return request({
    url: `/chat/session/${sessionId}`,
    method: 'get'
  })
}

/**
 * 创建或获取会话
 * @param {Object} data - 会话数据
 * @param {number} data.hrId - HR ID
 * @param {number} [data.jobId] - 岗位ID（可选）
 * @param {number} [data.applicationId] - 投递ID（可选）
 * @returns {Promise} 会话ID
 */
export function createSession(data) {
  return request({
    url: '/chat/session',
    method: 'post',
    params: data
  })
}

/**
 * 获取消息历史
 * @param {string} sessionId - 会话ID
 * @param {Object} params - 查询参数
 * @param {number} [params.lastMessageId] - 最后一条消息ID（可选，用于分页）
 * @param {number} [params.limit] - 查询数量（默认20）
 * @returns {Promise} 消息列表
 */
export function getMessageHistory(sessionId, params = {}) {
  return request({
    url: `/chat/messages/${sessionId}`,
    method: 'get',
    params: {
      lastMessageId: params.lastMessageId || null,
      limit: params.limit || 20
    }
  })
}

/**
 * 撤回消息
 * @param {number} messageId - 消息ID
 * @returns {Promise}
 */
export function recallMessage(messageId) {
  return request({
    url: `/chat/message/${messageId}`,
    method: 'delete'
  })
}

/**
 * 标记消息已读
 * @param {number} messageId - 消息ID
 * @returns {Promise}
 */
export function markAsRead(messageId) {
  return request({
    url: `/chat/message/${messageId}/read`,
    method: 'put'
  })
}

/**
 * 获取未读消息数
 * @returns {Promise} 各会话未读数映射
 */
export function getUnreadCount() {
  return request({
    url: '/chat/unread/count',
    method: 'get'
  })
}

/**
 * 重置未读数
 * @param {string} sessionId - 会话ID
 * @returns {Promise}
 */
export function resetUnread(sessionId) {
  return request({
    url: `/chat/session/${sessionId}/unread/reset`,
    method: 'put'
  })
}
