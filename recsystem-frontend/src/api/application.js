import request from '@/utils/request'

/**
 * 投递相关API
 */

// ==================== 求职者操作 ====================

/**
 * 投递简历
 * @param {Object} data - 投递数据
 * @param {number} data.jobId - 岗位ID
 * @param {number} data.resumeId - 简历ID
 * @param {string} data.coverLetter - 求职信（可选）
 */
export function applyJob(data) {
  return request({
    url: '/application',
    method: 'post',
    data
  })
}

/**
 * 撤回投递
 * @param {number} applicationId - 投递ID
 */
export function withdrawApplication(applicationId) {
  return request({
    url: `/application/${applicationId}/withdraw`,
    method: 'put'
  })
}

// ==================== HR操作 ====================

/**
 * 更新投递状态
 * @param {number} applicationId - 投递ID
 * @param {Object} data - 状态数据
 * @param {number} data.status - 新状态
 * @param {string} data.remark - 备注（可选）
 * @param {string} data.rejectReason - 拒绝原因（可选）
 */
export function updateApplicationStatus(applicationId, data) {
  return request({
    url: `/application/${applicationId}/status`,
    method: 'put',
    data
  })
}

// ==================== 查询操作 ====================

/**
 * 获取投递详情
 * @param {number} applicationId - 投递ID
 */
export function getApplicationDetail(applicationId) {
  return request({
    url: `/application/${applicationId}`,
    method: 'get'
  })
}

/**
 * 获取用户的投递列表（求职者）
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页数量
 */
export function getUserApplications(params) {
  return request({
    url: '/application/user/list',
    method: 'get',
    params
  })
}

/**
 * 获取企业收到的投递列表（HR）
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页数量
 */
export function getCompanyApplications(params) {
  return request({
    url: '/application/company/list',
    method: 'get',
    params
  })
}

/**
 * 获取岗位的投递列表
 * @param {number} jobId - 岗位ID
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页数量
 */
export function getJobApplications(jobId, params) {
  return request({
    url: `/application/job/${jobId}/list`,
    method: 'get',
    params
  })
}

/**
 * 获取投递统计（HR）
 */
export function getApplicationStatistics() {
  return request({
    url: '/application/statistics',
    method: 'get'
  })
}
