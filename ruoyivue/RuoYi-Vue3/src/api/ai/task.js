import request from '@/utils/request'

// 下单生成资源
export function generateTask(data) {
  return request({
    url: '/ai/task/generate',
    method: 'post',
    data: data
  })
}

// 任务详情
export function getTask(taskId) {
  return request({
    url: '/ai/task/' + taskId,
    method: 'get'
  })
}

// 我的任务列表（分页）
export function listTasks(query) {
  return request({
    url: '/ai/task/list',
    method: 'get',
    params: query
  })
}
