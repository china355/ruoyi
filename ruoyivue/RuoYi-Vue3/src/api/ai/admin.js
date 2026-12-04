import request from '@/utils/request'

// ================= 智能体配置 =================

// 查询智能体配置列表
export function listAgent(query) {
  return request({
    url: '/ai/admin/agent',
    method: 'get',
    params: query
  })
}

// 查询智能体配置详细
export function getAgent(id) {
  return request({
    url: '/ai/admin/agent/' + id,
    method: 'get'
  })
}

// 新增智能体配置
export function addAgent(data) {
  return request({
    url: '/ai/admin/agent',
    method: 'post',
    data: data
  })
}

// 修改智能体配置
export function updateAgent(data) {
  return request({
    url: '/ai/admin/agent',
    method: 'put',
    data: data
  })
}

// 删除智能体配置
export function delAgent(id) {
  return request({
    url: '/ai/admin/agent/' + id,
    method: 'delete'
  })
}

// ================= 提示词模板 =================

// 查询提示词模板列表
export function listPrompt(query) {
  return request({
    url: '/ai/admin/prompt',
    method: 'get',
    params: query
  })
}

// 查询提示词模板详细
export function getPrompt(id) {
  return request({
    url: '/ai/admin/prompt/' + id,
    method: 'get'
  })
}

// 新增提示词模板
export function addPrompt(data) {
  return request({
    url: '/ai/admin/prompt',
    method: 'post',
    data: data
  })
}

// 修改提示词模板
export function updatePrompt(data) {
  return request({
    url: '/ai/admin/prompt',
    method: 'put',
    data: data
  })
}

// 删除提示词模板
export function delPrompt(id) {
  return request({
    url: '/ai/admin/prompt/' + id,
    method: 'delete'
  })
}

// ================= 模型参数配置 =================

// 查询模型参数配置
export function getModelConfig() {
  return request({
    url: '/ai/admin/model-config',
    method: 'get'
  })
}

// 修改模型参数配置
export function updateModelConfig(data) {
  return request({
    url: '/ai/admin/model-config',
    method: 'put',
    data: data
  })
}

// ================= 密钥状态 =================

// 查询密钥配置状态（只返回是否已配置，绝不返回密钥）
export function getSecretStatus() {
  return request({
    url: '/ai/admin/secret-status',
    method: 'get'
  })
}

// ================= 知识库 =================

// 查询课程—章节—知识点树
export function listKnowledgeTree() {
  return request({
    url: '/ai/knowledge/tree',
    method: 'get'
  })
}

// 查询课程列表
export function listCourse(query) {
  return request({
    url: '/ai/admin/knowledge/course',
    method: 'get',
    params: query
  })
}

// 新增课程
export function addCourse(data) {
  return request({
    url: '/ai/admin/knowledge/course',
    method: 'post',
    data: data
  })
}

// 修改课程
export function updateCourse(data) {
  return request({
    url: '/ai/admin/knowledge/course',
    method: 'put',
    data: data
  })
}

// 删除课程
export function delCourse(id) {
  return request({
    url: '/ai/admin/knowledge/course/' + id,
    method: 'delete'
  })
}

// 查询章节列表
export function listChapter(query) {
  return request({
    url: '/ai/admin/knowledge/chapter',
    method: 'get',
    params: query
  })
}

// 新增章节
export function addChapter(data) {
  return request({
    url: '/ai/admin/knowledge/chapter',
    method: 'post',
    data: data
  })
}

// 修改章节
export function updateChapter(data) {
  return request({
    url: '/ai/admin/knowledge/chapter',
    method: 'put',
    data: data
  })
}

// 删除章节
export function delChapter(id) {
  return request({
    url: '/ai/admin/knowledge/chapter/' + id,
    method: 'delete'
  })
}

// 查询知识点列表
export function listPoint(query) {
  return request({
    url: '/ai/admin/knowledge/point',
    method: 'get',
    params: query
  })
}

// 新增知识点
export function addPoint(data) {
  return request({
    url: '/ai/admin/knowledge/point',
    method: 'post',
    data: data
  })
}

// 修改知识点
export function updatePoint(data) {
  return request({
    url: '/ai/admin/knowledge/point',
    method: 'put',
    data: data
  })
}

// 删除知识点
export function delPoint(id) {
  return request({
    url: '/ai/admin/knowledge/point/' + id,
    method: 'delete'
  })
}

// 查询知识库文档列表
export function listDoc(query) {
  return request({
    url: '/ai/admin/knowledge/doc',
    method: 'get',
    params: query
  })
}

// 上传知识库文档（multipart/form-data，字段 file, pointId）
export function uploadDoc(formData) {
  return request({
    url: '/ai/admin/knowledge/doc',
    method: 'post',
    headers: { 'Content-Type': 'multipart/form-data' },
    data: formData
  })
}

// 删除知识库文档
export function delDoc(id) {
  return request({
    url: '/ai/admin/knowledge/doc/' + id,
    method: 'delete'
  })
}

// ================= 生成资源审核 =================

// 查询待审核资源列表
export function listAudit(query) {
  return request({
    url: '/ai/admin/resource/audit',
    method: 'get',
    params: query
  })
}

// 审核通过
export function approveResource(id) {
  return request({
    url: '/ai/admin/resource/' + id + '/approve',
    method: 'post'
  })
}

// 审核驳回
export function rejectResource(id, data) {
  return request({
    url: '/ai/admin/resource/' + id + '/reject',
    method: 'post',
    data: data
  })
}

// ================= 生成资源管理 =================

// 查询生成资源列表
export function listResource(query) {
  return request({
    url: '/ai/admin/resource',
    method: 'get',
    params: query
  })
}

// 删除生成资源
export function delResource(id) {
  return request({
    url: '/ai/admin/resource/' + id,
    method: 'delete'
  })
}

// 资源下架
export function offlineResource(id) {
  return request({
    url: '/ai/admin/resource/' + id + '/offline',
    method: 'post'
  })
}

// ================= 学习路径模板 =================

// 查询路径模板列表
export function listPathTemplate(query) {
  return request({
    url: '/ai/admin/path-template',
    method: 'get',
    params: query
  })
}

// 查询路径模板详细
export function getPathTemplate(id) {
  return request({
    url: '/ai/admin/path-template/' + id,
    method: 'get'
  })
}

// 新增路径模板
export function addPathTemplate(data) {
  return request({
    url: '/ai/admin/path-template',
    method: 'post',
    data: data
  })
}

// 修改路径模板
export function updatePathTemplate(data) {
  return request({
    url: '/ai/admin/path-template',
    method: 'put',
    data: data
  })
}

// 删除路径模板
export function delPathTemplate(id) {
  return request({
    url: '/ai/admin/path-template/' + id,
    method: 'delete'
  })
}

// ================= 题库 =================

// 查询题目列表
export function listQuestion(query) {
  return request({
    url: '/ai/admin/question',
    method: 'get',
    params: query
  })
}

// 查询题目详细
export function getQuestion(id) {
  return request({
    url: '/ai/admin/question/' + id,
    method: 'get'
  })
}

// 新增题目
export function addQuestion(data) {
  return request({
    url: '/ai/admin/question',
    method: 'post',
    data: data
  })
}

// 修改题目
export function updateQuestion(data) {
  return request({
    url: '/ai/admin/question',
    method: 'put',
    data: data
  })
}

// 删除题目
export function delQuestion(id) {
  return request({
    url: '/ai/admin/question/' + id,
    method: 'delete'
  })
}

// 导入题目（multipart，JSON 数组文件，字段 file）
export function importQuestion(formData) {
  return request({
    url: '/ai/admin/question/import',
    method: 'post',
    headers: { 'Content-Type': 'multipart/form-data' },
    data: formData
  })
}

// ================= 生成任务监控 =================

// 查询生成任务列表
export function listTaskMonitor(query) {
  return request({
    url: '/ai/admin/task-monitor',
    method: 'get',
    params: query
  })
}

// 重试生成任务
export function retryTask(id) {
  return request({
    url: '/ai/admin/task/' + id + '/retry',
    method: 'post'
  })
}

// ================= 数据看板 =================

// 查询后台数据看板汇总
export function getDashboard() {
  return request({
    url: '/ai/admin/dashboard',
    method: 'get'
  })
}

// ================= 学习行为分析 =================

// 查询学习行为分析数据
export function getBehavior() {
  return request({
    url: '/ai/admin/behavior',
    method: 'get'
  })
}

// ================= API 调用统计 =================

// 查询 API 调用日志（分页）及汇总
export function listApiStats(query) {
  return request({
    url: '/ai/admin/api-stats',
    method: 'get',
    params: query
  })
}
