import request from '@/utils/request'

// 课程—章节—知识点树
export function getKnowledgeTree() {
  return request({
    url: '/ai/knowledge/tree',
    method: 'get'
  })
}
