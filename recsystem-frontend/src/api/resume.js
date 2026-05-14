import request from '@/utils/request'

/**
 * 简历相关API
 */

// ==================== 简历CRUD ====================

/**
 * 创建简历
 */
export function createResume(data) {
  return request({
    url: '/resume',
    method: 'post',
    data
  })
}

/**
 * 更新简历
 */
export function updateResume(id, data) {
  return request({
    url: `/resume/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除简历
 */
export function deleteResume(id) {
  return request({
    url: `/resume/${id}`,
    method: 'delete'
  })
}

/**
 * 设置默认简历
 */
export function setDefaultResume(id) {
  return request({
    url: `/resume/${id}/default`,
    method: 'put'
  })
}

// ==================== 简历查询 ====================

/**
 * 获取简历详情
 */
export function getResumeDetail(id) {
  return request({
    url: `/resume/${id}`,
    method: 'get'
  })
}

/**
 * 获取用户的简历列表
 */
export function getResumeList() {
  return request({
    url: '/resume/list',
    method: 'get'
  })
}

/**
 * 获取默认简历
 */
export function getDefaultResume() {
  return request({
    url: '/resume/default',
    method: 'get'
  })
}

/**
 * 获取简历完整度
 */
export function getResumeCompleteness(id) {
  return request({
    url: `/resume/${id}/completeness`,
    method: 'get'
  })
}

// ==================== 文件上传 ====================

/**
 * 上传简历文件
 */
export function uploadResume(file) {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/resume/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
