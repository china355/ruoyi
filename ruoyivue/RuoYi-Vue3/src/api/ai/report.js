import request from '@/utils/request'

// 学习报告（周）
export function getWeeklyReport() {
  return request({
    url: '/ai/report/weekly',
    method: 'get'
  })
}
