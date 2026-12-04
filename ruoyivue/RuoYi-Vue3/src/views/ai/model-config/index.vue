<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header><span>模型参数配置</span></template>
      <el-form :model="form" :rules="rules" ref="modelRef" label-width="140px" style="max-width: 640px" v-loading="loading">
        <el-form-item label="模型" prop="model">
          <el-select v-model="form.model" filterable allow-create default-first-option placeholder="请选择或输入模型名称" style="width: 100%">
            <el-option v-for="item in modelOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="采样温度" prop="temperature">
          <el-input-number v-model="form.temperature" :min="0" :max="2" :step="0.1" style="width: 100%" />
          <div class="form-tip">取值范围 0 到 2，值越大输出越随机</div>
        </el-form-item>
        <el-form-item label="最大 Token 数" prop="maxTokens">
          <el-input-number v-model="form.maxTokens" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="超时时间（秒）" prop="timeoutSeconds">
          <el-input-number v-model="form.timeoutSeconds" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm" v-hasPermi="['ai:model-config:edit']">保 存</el-button>
          <el-button @click="getConfig">重 置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup name="AiModelConfig">
import { getModelConfig, updateModelConfig } from '@/api/ai/admin'

const { proxy } = getCurrentInstance()

const loading = ref(true)
const modelOptions = ref([
  'deepseek-ai/DeepSeek-V3',
  'deepseek-ai/DeepSeek-V3.1',
  'Qwen/Qwen2.5-72B-Instruct',
  'Qwen/Qwen3-32B',
  'moonshotai/Kimi-K2-Instruct'
])

const data = reactive({
  form: {},
  rules: {
    model: [{ required: true, message: '模型不能为空', trigger: 'blur' }],
    temperature: [{ required: true, message: '采样温度不能为空', trigger: 'blur' }],
    maxTokens: [{ required: true, message: '最大 Token 数不能为空', trigger: 'blur' }],
    timeoutSeconds: [{ required: true, message: '超时时间不能为空', trigger: 'blur' }]
  }
})

const { form, rules } = toRefs(data)

function getConfig() {
  loading.value = true
  getModelConfig().then(response => {
    form.value = response.data || {}
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

function submitForm() {
  proxy.$refs['modelRef'].validate(valid => {
    if (valid) {
      updateModelConfig(form.value).then(() => {
        proxy.$modal.msgSuccess('保存成功')
        getConfig()
      })
    }
  })
}

getConfig()
</script>

<style scoped>
.form-tip {
  font-size: 12px;
  color: #909399;
}
</style>
