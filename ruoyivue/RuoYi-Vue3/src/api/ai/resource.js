import request from '@/utils/request'

// 我的资源列表（可按 resourceType 筛选，分页）
export function listResources(query) {
  return request({
    url: '/ai/resource/list',
    method: 'get',
    params: query
  })
}

// 资源详情
export function getResource(resourceId) {
  return request({
    url: '/ai/resource/' + resourceId,
    method: 'get'
  })
}

// 资源反馈
export function feedbackResource(resourceId, data) {
  return request({
    url: '/ai/resource/' + resourceId + '/feedback',
    method: 'post',
    data: data
  })
}
