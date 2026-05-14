import request from '@/utils/request'

/**
 * AI模块相关API
 */

// ==================== 简历解析 ====================

/**
 * 异步解析简历
 */
export function parseResumeAsync(resumeId, userId) {
  console.log('[AI API] parseResumeAsync called with:', { resumeId, userId })
  return request({
    url: '/ai/parse/async',
    method: 'post',
    params: { userId },
    data: { resumeId },
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

/**
 * 同步解析简历文件
 */
export function parseResumeSync(file, userId) {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/ai/parse/sync',
    method: 'post',
    params: { userId },
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 获取解析结果
 */
export function getParseResult(logId) {
  return request({
    url: `/ai/parse/result/${logId}`,
    method: 'get'
  })
}

/**
 * 重新解析简历
 */
export function reparseResume(resumeId, userId) {
  return request({
    url: '/ai/parse/reparse',
    method: 'post',
    params: { userId },
    data: { resumeId },
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

// ==================== 人岗匹配分析 ====================

/**
 * 分析人岗匹配度
 */
export function analyzeMatch(jobId, resumeId, userId) {
  return request({
    url: '/ai/match/analyze',
    method: 'post',
    params: { userId },
    data: { jobId, resumeId }
  })
}

/**
 * 获取匹配分析结果
 */
export function getMatchAnalysis(applicationId) {
  return request({
    url: `/ai/match/${applicationId}`,
    method: 'get'
  })
}

// ==================== 简历优化 ====================

/**
 * 优化简历内容
 */
export function optimizeResume(resumeId, optimizationType, content, userId) {
  return request({
    url: '/ai/optimize',
    method: 'post',
    params: { userId },
    data: { resumeId, optimizationType, content }
  })
}

/**
 * 获取优化记录
 */
export function getOptimization(optimizationId) {
  return request({
    url: `/ai/optimize/${optimizationId}`,
    method: 'get'
  })
}

/**
 * 采纳优化建议
 */
export function acceptOptimization(optimizationId, userId) {
  return request({
    url: `/ai/optimize/accept/${optimizationId}`,
    method: 'post',
    params: { userId }
  })
}

// ==================== AI智能助手 ====================

/**
 * 与AI助手对话
 */
export function chatWithAI(data) {
  return request({
    url: '/ai/chat',
    method: 'post',
    data
  })
}
