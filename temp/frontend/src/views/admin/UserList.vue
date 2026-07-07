<template>
  <div>
    <div class="page-header"><h2>用户管理</h2></div>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else class="card" style="padding:0">
      <table>
        <thead><tr><th>ID</th><th>用户名</th><th>昵称</th><th>邮箱</th><th>角色</th><th>状态</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="u in users" :key="u.id">
            <td>{{ u.id }}</td><td>{{ u.username }}</td><td>{{ u.nickname || '-' }}</td><td>{{ u.email || '-' }}</td>
            <td>{{ u.role === 1 ? '管理员' : '学生' }}</td>
            <td>
              <span :class="['tag', statusClass(u.status)]">{{ statusText(u.status) }}</span>
            </td>
            <td>
              <button v-if="u.status !== 1" class="btn btn-success btn-small" @click="setStatus(u.id, 1)">启用</button>
              <button v-if="u.status === 1" class="btn btn-warning btn-small" @click="setStatus(u.id, 0)">禁用</button>
              <button class="btn btn-danger btn-small" @click="setStatus(u.id, 2)">注销</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminGetUsers, adminUpdateUserStatus } from '../../api'

const users = ref([]); const loading = ref(true)

onMounted(async () => {
  const res = await adminGetUsers(0, 100)
  users.value = res.data.data.content
  loading.value = false
})

const setStatus = async (id, status) => {
  await adminUpdateUserStatus(id, status)
  const u = users.value.find(u => u.id === id)
  if (u) u.status = status
}

const statusText = (s) => ({ 0: '已禁用', 1: '启用', 2: '已注销' }[s] || '-')
const statusClass = (s) => ({ 0: 'tag-warning', 1: 'tag-success', 2: 'tag-danger' }[s] || '')
</script>
