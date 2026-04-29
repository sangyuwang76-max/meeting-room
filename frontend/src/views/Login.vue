<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h2>会议室预定系统 - 登录</h2>
      <el-form :model="form" label-width="80px" @submit.prevent="onSubmit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="admin / alice" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="123456" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="onSubmit">登 录</el-button>
          <el-button @click="$router.push('/register')">注 册</el-button>
        </el-form-item>
      </el-form>
      <p class="tip">默认账号：admin / 123456 或 alice / 123456</p>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'

const router = useRouter()
const form = reactive({ username: '', password: '' })
const loading = ref(false)

async function onSubmit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await http.post('/auth/login', form)
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify({
      userId: data.userId, username: data.username, displayName: data.displayName
    }))
    ElMessage.success('登录成功')
    router.push('/rooms')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: #fff;
}
.auth-card { width: 420px; padding: 16px; }
h2 { text-align: center; margin: 0 0 24px; color: #303133; }
.tip { text-align: center; color: #909399; font-size: 12px; margin-top: 8px; }
</style>
