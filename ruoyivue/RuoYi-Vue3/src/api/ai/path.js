import request from '@/utils/request'

// 生成学习路径
export function generatePath(data) {
  return request({
    url: '/ai/path/generate',
    method: 'post',
    data: data
  })
}

// 当前路径
export function getCurrentPath() {
  return request({
    url: '/ai/path/current',
    method: 'get'
  })
}

// 步骤完成打勾
export function completeStep(stepId) {
  return request({
    url: '/ai/path/step/' + stepId + '/complete',
    method: 'post'
  })
}

// 个性化推送列表
export function getRecommend() {
  return request({
    url: '/ai/recommend',
    method: 'get'
  })
}
