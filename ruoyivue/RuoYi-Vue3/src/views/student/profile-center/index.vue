<template>
  <div class="app-container">
    <el-card>
      <template #header><span>个人中心</span></template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="center-form">
        <el-form-item label="用户昵称" prop="nickName">
          <el-input v-model="form.nickName" placeholder="请输入用户昵称" maxlength="30" />
        </el-form-item>
        <el-form-item label="手机号码" prop="phonenumber">
          <el-input v-model="form.phonenumber" placeholder="请输入手机号码" maxlength="11" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" maxlength="50" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="form.sex" placeholder="请选择性别">
            <el-option label="男" value="0" />
            <el-option label="女" value="1" />
            <el-option label="未知" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="section-card">
      <template #header><span>学习统计（本周）</span></template>
      <el-empty v-if="!report" description="暂无学习统计数据" />
      <el-descriptions v-else :column="2" border>
        <el-descriptions-item label="练习正确率">
          {{ Math.round((report.accuracy || 0) * 100) }}%
        </el-descriptions-item>
        <el-descriptions-item label="学习完成率">
          {{ Math.round((report.completion || 0) * 100) }}%
        </el-descriptions-item>
        <el-descriptions-item label="学习时长（分钟）">{{ report.minutes || 0 }}</el-descriptions-item>
        <el-descriptions-item label="薄弱知识点">
          {{ (report.weakPoints || []).join('、') || '无' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserProfile, updateUserProfile } from '@/api/system/user'
import { getWeeklyReport } from '@/api/ai/report'

const formRef = ref(null)
const saving = ref(false)
const report = ref(null)

const form = reactive({
  nickName: '',
  phonenumber: '',
  email: '',
  sex: ''
})

const rules = {
  nickName: [{ required: true, message: '用户昵称不能为空', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }]
}

function handleSave() {
  formRef.value.validate((valid) => {
    if (!valid) {
      return
    }
    saving.value = true
    updateUserProfile(form).then(() => {
      ElMessage.success('个人信息已保存')
    }).finally(() => {
      saving.value = false
    })
  })
}

onMounted(() => {
  getUserProfile().then((res) => {
    const data = res.data || {}
    form.nickName = data.nickName || ''
    form.phonenumber = data.phonenumber || ''
    form.email = data.email || ''
    form.sex = data.sex || ''
  }).catch(() => {
    // 个人信息加载失败时保留空表单，由全局错误提示展示
  })
  getWeeklyReport().then((res) => {
    report.value = res.data || null
  }).catch(() => {
    report.value = null
  })
})
</script>

<style scoped>
.center-form {
  max-width: 560px;
}
.section-card {
  margin-top: 16px;
}
</style>
