<template>
  <div class="register-page">
    <div class="register-card">
      <h2>考研帮 - 注册</h2>
      <div class="form-group"><label>用户名</label><input v-model="form.username" class="form-control" placeholder="请输入用户名" /></div>
      <div class="form-group"><label>密码</label><input v-model="form.password" class="form-control" type="password" placeholder="请输入密码" /></div>
      <div class="form-group"><label>昵称</label><input v-model="form.nickname" class="form-control" placeholder="请输入昵称" /></div>
      <button class="btn btn-primary" style="width:100%;margin-top:8px" @click="handleRegister">注 册</button>
      <p class="tip">已有账号？<router-link to="/login">去登录</router-link></p>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api'

const router = useRouter()
const form = reactive({ username: '', password: '', nickname: '' })

const handleRegister = async () => {
  if (!form.username || !form.password) return alert('请填写用户名和密码')
  try {
    await register(form)
    alert('注册成功')
    router.push('/login')
  } catch (e) {
    alert(e.response?.data?.message || '注册失败')
  }
}
</script>

<style scoped>
.register-page {
  display: flex; justify-content: center; align-items: center; min-height: 100vh;
  background:
    linear-gradient(135deg, rgba(25, 35, 55, 0.75), rgba(45, 65, 95, 0.7)),
    url('https://images.unsplash.com/photo-1541339907198-e08756dedf3f?w=1920&q=80')
    center / cover no-repeat;
  position: relative;
  animation: fadeIn 0.6s ease;
}
.register-page::before {
  content: '';
  position: absolute; bottom: 12%; right: 8%;
  width: 300px; height: 300px;
  background: radial-gradient(circle, rgba(64,158,255,0.15), transparent 60%);
  border-radius: 50%;
  pointer-events: none;
}
.register-page::after {
  content: '';
  position: absolute; top: 8%; left: 10%;
  width: 260px; height: 260px;
  background: radial-gradient(circle, rgba(230,162,60,0.1), transparent 60%);
  border-radius: 50%;
  pointer-events: none;
}
.register-card {
  width: 400px;
  background: rgba(255,255,255,0.92);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  padding: 44px 40px;
  border-radius: 16px;
  box-shadow: 0 8px 40px rgba(0,0,0,0.15), 0 0 0 1px rgba(255,255,255,0.2);
  z-index: 1;
  animation: fadeInUp 0.6s ease;
}
.register-card h2 {
  text-align: center; margin-bottom: 28px; font-size: 24px;
  background: linear-gradient(135deg, #409eff, #2c6fce);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
  background-clip: text;
}
.tip { text-align: center; margin-top: 20px; font-size: 14px; color: #909399; }
.tip a { font-weight: 500; }
</style>
