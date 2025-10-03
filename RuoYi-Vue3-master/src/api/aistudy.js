import request from '@/utils/request'

// 查询用户档案列表
export function listUserProfile(query) {
  return request({
    url: '/ai-study/profile/list',
    method: 'get',
    params: query
  })
}

// 查询用户档案详细
export function getUserProfile(userId) {
  return request({
    url: '/ai-study/profile/' + userId,
    method: 'get'
  })
}

// 新增用户档案
export function addUserProfile(data) {
  return request({
    url: '/ai-study/profile',
    method: 'post',
    data: data
  })
}

// 修改用户档案
export function updateUserProfile(data) {
  return request({
    url: '/ai-study/profile',
    method: 'put',
    data: data
  })
}

// 删除用户档案
export function delUserProfile(userIds) {
  return request({
    url: '/ai-study/profile/' + userIds,
    method: 'delete'
  })
}

// 生成AI学习计划
export function generateStudyPlan(userId, data) {
  return request({
    url: '/ai-study/ai-study/generate/' + userId,
    method: 'post',
    data: data
  })
}

// 重新生成学习计划
export function regenerateStudyPlan(planId) {
  return request({
    url: '/ai-study/ai-study/regenerate/' + planId,
    method: 'post'
  })
}

// 调整学习计划
export function adjustStudyPlan(planId, data) {
  return request({
    url: '/ai-study/ai-study/adjust/' + planId,
    method: 'post',
    data: data
  })
}

// 发送学习报告邮件
export function sendStudyReport(data) {
  return request({
    url: '/ai-study/email-report/send',
    method: 'post',
    data: data
  })
}

// 立即执行定时邮件推送
export function executeScheduledEmail() {
  return request({
    url: '/ai-study/email-report/schedule-now',
    method: 'post'
  })
}