<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <h2 class="sidebar-title">后台管理</h2>
      <router-link to="/admin">首页概览</router-link>
      <router-link to="/admin/users">用户管理</router-link>
      <router-link to="/admin/articles">文章管理</router-link>
      <router-link to="/admin/universities">院校管理</router-link>
      <router-link to="/admin/discussions">讨论管理</router-link>
      <div class="sidebar-footer">
        <button class="btn btn-default btn-small" @click="logout">退出登录</button>
      </div>
    </aside>
    <main class="admin-main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
const logout = () => { localStorage.removeItem('user'); router.push('/login') }
</script>

<style scoped>
.admin-layout { display: flex; min-height: 100vh; }
.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #263445, #1a2636);
  color: #fff;
  padding: 24px 0;
  display: flex; flex-direction: column;
  box-shadow: 2px 0 20px rgba(0,0,0,0.15);
  position: relative;
}
.sidebar::after {
  content: '';
  position: absolute; top: 0; right: 0; bottom: 0; width: 1px;
  background: linear-gradient(180deg, rgba(255,255,255,0.08), transparent 80%);
  pointer-events: none;
}
.sidebar-title {
  font-size: 20px; font-weight: 700; text-align: center; margin-bottom: 32px;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #fff, #a8c8f0);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
  background-clip: text;
}
.sidebar a {
  display: block; padding: 13px 28px; color: #a8b8cc; font-size: 14px;
  transition: all 0.25s;
  border-left: 3px solid transparent;
  position: relative;
}
.sidebar a::before {
  content: '';
  position: absolute; left: 0; top: 0; bottom: 0; width: 0;
  background: linear-gradient(90deg, rgba(64,158,255,0.3), transparent);
  transition: width 0.3s;
}
.sidebar a:hover { color: #fff; background: rgba(255,255,255,0.04); }
.sidebar a:hover::before { width: 100%; }
.sidebar a.router-link-active {
  color: #fff; background: rgba(64,158,255,0.15);
  border-left-color: #409eff;
}
.sidebar-footer { margin-top: auto; padding: 24px 28px; border-top: 1px solid rgba(255,255,255,0.06); }
.admin-main {
  flex: 1; padding: 28px; background: #f0f2f5; overflow-y: auto;
  position: relative;
}
.admin-main::before {
  content: '';
  position: fixed; top: 0; left: 220px; right: 0; bottom: 0;
  background-image:
    radial-gradient(circle, rgba(64,158,255,0.03) 1px, transparent 1px);
  background-size: 24px 24px;
  pointer-events: none; z-index: 0;
}
</style>
