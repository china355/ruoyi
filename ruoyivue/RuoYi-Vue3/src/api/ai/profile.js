import request from '@/utils/request'

// 画像对话（非流式）
export function chatProfile(data) {
  return request({
    url: '/ai/profile/chat',
    method: 'post',
    data: data
  })
}

// 我的画像
export function getMyProfile() {
  return request({
    url: '/ai/profile/me',
    method: 'get'
  })
}

// 手动编辑画像
export function updateMyProfile(data) {
  return request({
    url: '/ai/profile/me',
    method: 'put',
    data: data
  })
}

// 画像看板
export function getProfileBoard() {
  return request({
    url: '/ai/profile/board',
    method: 'get'
  })
}
