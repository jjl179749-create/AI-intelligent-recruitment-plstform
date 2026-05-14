import request from '@/utils/request'

/**
 * 用户注册
 */
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

/**
 * 用户登录
 */
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

/**
 * 退出登录
 */
export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

/**
 * 获取用户信息
 */
export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

/**
 * 刷新Token
 */
export function refreshToken() {
  return request({
    url: '/user/refresh-token',
    method: 'post'
  })
}

/**
 * 修改密码
 */
export function changePassword(data) {
  return request({
    url: '/user/password',
    method: 'put',
    data
  })
}

/**
 * 更新用户信息
 */
export function updateUserInfo(data) {
  return request({
    url: '/user/profile',
    method: 'put',
    data
  })
}

/**
 * 获取教育经历列表
 */
export function getEducations() {
  return request({
    url: '/profile/educations',
    method: 'get'
  })
}

/**
 * 添加教育经历
 */
export function addEducation(data) {
  return request({
    url: '/profile/education',
    method: 'post',
    data
  })
}

/**
 * 更新教育经历
 */
export function updateEducation(id, data) {
  return request({
    url: `/profile/education/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除教育经历
 */
export function deleteEducation(id) {
  return request({
    url: `/profile/education/${id}`,
    method: 'delete'
  })
}

/**
 * 获取工作经历列表
 */
export function getWorkExperiences() {
  return request({
    url: '/profile/work-experiences',
    method: 'get'
  })
}

/**
 * 添加工作经历
 */
export function addWorkExperience(data) {
  return request({
    url: '/profile/work-experience',
    method: 'post',
    data
  })
}

/**
 * 更新工作经历
 */
export function updateWorkExperience(id, data) {
  return request({
    url: `/profile/work-experience/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除工作经历
 */
export function deleteWorkExperience(id) {
  return request({
    url: `/profile/work-experience/${id}`,
    method: 'delete'
  })
}

/**
 * 获取求职者档案（包含教育和工作经历）
 */
export function getJobSeekerProfile() {
  return request({
    url: '/profile/seeker',
    method: 'get'
  })
}

/**
 * 更新求职者档案
 */
export function updateJobSeekerProfile(data) {
  return request({
    url: '/profile/seeker',
    method: 'put',
    data
  })
}

/**
 * 获取企业档案
 */
export function getEnterpriseProfile() {
  return request({
    url: '/profile/enterprise',
    method: 'get'
  })
}

/**
 * 更新企业档案
 */
export function updateEnterpriseProfile(data) {
  return request({
    url: '/profile/enterprise',
    method: 'put',
    data
  })
}
