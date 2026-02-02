<template>
  <div class="page">
    <el-card class="card">
      <template #header>
        <div style="font-weight: 700">管理员登录</div>
      </template>

      <el-form :model="form" label-width="90px" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" autocomplete="current-password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%" @click="submit">登录</el-button>
        </el-form-item>
      </el-form>

      <div style="color: #666; font-size: 12px">
        默认账号：<code>admin</code> / <code>admin123456</code>（可在后端 <code>application.yml</code> 修改）
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminLogin } from '../api/admin'
import { setToken } from '../utils/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: 'admin', password: 'admin123456' })

async function submit() {
  loading.value = true
  try {
    const data = await adminLogin(form.username, form.password)
    setToken(data.token)
    ElMessage.success('登录成功')
    router.replace('/users')
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f6f8ff, #f0f6ff);
}
.card {
  width: 420px;
}
</style>

