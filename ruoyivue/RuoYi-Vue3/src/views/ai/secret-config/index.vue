<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header><span>模型密钥状态</span></template>
      <el-descriptions :column="1" border v-loading="loading">
        <el-descriptions-item label="配置状态">
          <el-tag v-if="configured === true" type="success">已配置</el-tag>
          <el-tag v-else-if="configured === false" type="danger">未配置</el-tag>
          <span v-else>未知</span>
        </el-descriptions-item>
        <el-descriptions-item label="维护方式">
          模型密钥由服务器端 `.env` 文件统一维护，本页面仅展示配置状态，不提供密钥录入、查看与修改功能。
        </el-descriptions-item>
        <el-descriptions-item label="说明">
          密钥通过环境变量注入后端服务，全程不经过前端、不写入数据库。如需新增或更换密钥，请运维人员在服务器项目根目录的 `.env` 文件中维护后重启后端服务。
        </el-descriptions-item>
      </el-descriptions>
      <el-alert
        v-if="configured === false"
        title="当前未配置模型密钥，AI 生成功能将无法调用模型服务，请联系运维人员在服务器 .env 文件中配置后重启服务。"
        type="warning"
        show-icon
        style="margin-top: 16px"
      />
      <div style="margin-top: 16px">
        <el-button type="primary" icon="Refresh" @click="getStatus">刷新状态</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup name="AiSecretConfig">
import { getSecretStatus } from '@/api/ai/admin'

const loading = ref(true)
const configured = ref(undefined)

function getStatus() {
  loading.value = true
  getSecretStatus().then(response => {
    const data = response.data || {}
    configured.value = data.configured
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

getStatus()
</script>
