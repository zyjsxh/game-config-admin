<template>
  <div class="login-page">
    <div class="blob blob1" />
    <div class="blob blob2" />
    <div class="blob blob3" />
    <el-card class="login-card">
      <div class="brand">🎮</div>
      <h2 class="title">游戏数值配置后台</h2>
      <p class="subtitle">Game Character Stats &amp; Growth Console</p>
      <el-form :model="form" @keyup.enter="onLogin">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="onLogin">
          登 录
        </el-button>
      </el-form>
      <p class="tip">默认账号 admin / admin123</p>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'

const router = useRouter()
const form = reactive({ username: '', password: '' })
const loading = ref(false)

async function onLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await api.login(form)
    localStorage.setItem('token', data.token)
    localStorage.setItem('nickname', data.nickname || data.username)
    ElMessage.success('登录成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f2027 0%, #203a43 50%, #2c5364 100%);
  position: relative;
  overflow: hidden;
}
.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: .35;
  animation: float 9s ease-in-out infinite;
}
.blob1 { width: 320px; height: 320px; background: #409eff; top: -80px; left: -60px; }
.blob2 { width: 260px; height: 260px; background: #67c23a; bottom: -60px; right: 8%; animation-delay: 3s; }
.blob3 { width: 200px; height: 200px; background: #e6a23c; top: 20%; right: 22%; animation-delay: 6s; }
@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-28px) scale(1.06); }
}
.login-card {
  width: 400px;
  padding: 12px 8px 0;
  border-radius: 14px;
  border: none;
  box-shadow: 0 18px 50px rgba(0, 0, 0, .4);
  position: relative;
  z-index: 1;
}
.brand { text-align: center; font-size: 44px; margin-top: 6px; }
.title { text-align: center; color: #1a2a45; margin: 8px 0 2px; letter-spacing: 2px; }
.subtitle { text-align: center; color: #a8abb2; font-size: 11px; margin-bottom: 24px; letter-spacing: 1px; }
.login-btn { width: 100%; border-radius: 8px; letter-spacing: 6px; }
.tip { text-align: center; color: #909399; font-size: 12px; margin-top: 14px; }
</style>
