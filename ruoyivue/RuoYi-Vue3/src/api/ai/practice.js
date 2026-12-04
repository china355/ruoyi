import request from '@/utils/request'

// 组卷（不含答案）
export function generatePaper(data) {
  return request({
    url: '/ai/practice/generate',
    method: 'post',
    data: data
  })
}

// 交卷
export function submitPaper(data) {
  return request({
    url: '/ai/practice/submit',
    method: 'post',
    data: data
  })
}

// 错题本列表（分页，可按 pointId 筛选）
export function listMistakes(query) {
  return request({
    url: '/ai/mistakes',
    method: 'get',
    params: query
  })
}

// 错题重练（返回题目，不含答案）
export function retryMistake(mistakeId) {
  return request({
    url: '/ai/mistake/' + mistakeId + '/retry',
    method: 'post'
  })
}
