<template>
  <div>
    <div class="page-header"><h2>讨论管理</h2></div>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else class="card" style="padding:0">
      <table>
        <thead><tr><th>ID</th><th>标题</th><th>作者ID</th><th>浏览</th><th>回复</th><th>点赞</th><th>状态</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="p in posts" :key="p.id">
            <td>{{ p.id }}</td><td>{{ p.title }}</td><td>{{ p.userId }}</td>
            <td>{{ p.viewCount }}</td><td>{{ p.replyCount }}</td><td>{{ p.likeCount }}</td>
            <td><span :class="['tag', p.status === 0 ? 'tag-success' : 'tag-danger']">{{ p.status === 0 ? '正常' : '已隐藏' }}</span></td>
            <td>
              <button v-if="p.status === 0" class="btn btn-danger btn-small" @click="handleHide(p.id)">隐藏</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDiscussions, adminHideDiscussion } from '../../api'

const posts = ref([]); const loading = ref(true)

onMounted(async () => {
  const res = await getDiscussions(0, 50)
  posts.value = res.data.data.content
  loading.value = false
})

const handleHide = async (id) => {
  await adminHideDiscussion(id)
  const p = posts.value.find(p => p.id === id)
  if (p) p.status = 1
}
</script>
