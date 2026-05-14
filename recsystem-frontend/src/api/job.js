import request from '@/utils/request'

/**
 * 岗位相关API
 */

// ==================== 岗位CRUD ====================

/**
 * 创建岗位
 */
export function createJob(data) {
  return request({
    url: '/job',
    method: 'post',
    data
  })
}

/**
 * 更新岗位
 */
export function updateJob(id, data) {
  return request({
    url: `/job/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除岗位
 */
export function deleteJob(id) {
  return request({
    url: `/job/${id}`,
    method: 'delete'
  })
}

/**
 * 下架岗位
 */
export function offlineJob(id) {
  return request({
    url: `/job/${id}/offline`,
    method: 'put'
  })
}

/**
 * 刷新岗位
 */
export function refreshJob(id) {
  return request({
    url: `/job/${id}/refresh`,
    method: 'put'
  })
}

// ==================== 岗位查询 ====================

/**
 * 获取岗位详情
 */
export function getJobDetail(id) {
  return request({
    url: `/job/${id}`,
    method: 'get'
  })
}

/**
 * 搜索岗位（支持分页和无限滚动）
 * @param {Object} params - 搜索参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页数量
 * @param {string} params.keyword - 关键词
 * @param {string} params.city - 城市
 * @param {number} params.categoryId - 分类ID
 * @param {number} params.salaryMin - 最低薪资
 * @param {number} params.salaryMax - 最高薪资
 * @param {string} params.sortBy - 排序字段
 * @param {string} params.sortOrder - 排序方式
 */
export function searchJobs(params) {
  return request({
    url: '/job/search',
    method: 'get',
    params
  })
}

/**
 * 获取热门岗位
 */
export function getHotJobs(limit = 10) {
  return request({
    url: '/job/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取企业岗位列表
 */
export function getCompanyJobs(companyId, pageNum = 1, pageSize = 10) {
  return request({
    url: `/job/company/${companyId}`,
    method: 'get',
    params: { pageNum, pageSize }
  })
}

/**
 * 根据技能推荐岗位
 */
export function recommendJobs(skills, limit = 10) {
  return request({
    url: '/job/recommend',
    method: 'get',
    params: { skills, limit }
  })
}

// ==================== 分类管理 ====================

/**
 * 获取分类列表
 */
export function getCategoryList() {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

/**
 * 获取分类树
 */
export function getCategoryTree() {
  return request({
    url: '/category/tree',
    method: 'get'
  })
}

/**
 * 获取子分类
 */
export function getCategoryChildren(parentId) {
  return request({
    url: `/category/children/${parentId}`,
    method: 'get'
  })
}
