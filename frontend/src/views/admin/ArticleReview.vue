<template>
  <div>
    <div class="page-header"><h2>文章审核</h2></div>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else>
      <div v-if="articles.length === 0" class="empty">暂无待审核文章</div>
      <div v-for="a in articles" :key="a.id" class="card">
        <div style="display:flex;justify-content:space-between;align-items:flex-start">
          <div style="flex:1">
            <h3>{{ a.title }}</h3>
            <p class="meta">作者ID: {{ a.userId }} | {{ a.createdAt?.substring(0, 16) }}</p>
            <p class="meta">
              状态: <span :class="['tag', statusClass(a.status)]">{{ statusText(a.status) }}</span>
            </p>
            <div class="article-summary" style="margin-top:12px;line-height:1.8;white-space:pre-wrap">{{ a.content }}</div>
          </div>
          <div style="margin-left:20px" v-if="a.status !== 0">
            <button v-if="a.status === 1" class="btn btn-success btn-small" @click="review(a.id, 2)">通过</button>
            <button v-if="a.status === 1" class="btn btn-danger btn-small" @click="review(a.id, 3)">驳回</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminGetArticles, adminReviewArticle } from '../../api'

const articles = ref([]); const loading = ref(true)
const user = JSON.parse(localStorage.getItem('user') || '{}')

onMounted(async () => {
  const res = await adminGetArticles(0, 50)
  articles.value = res.data.data.content
  loading.value = false
})

const review = async (id, status) => {
  await adminReviewArticle(id, { status, reviewComment: status === 2 ? '审核通过' : '内容不符合规范', reviewerId: user.id })
  const a = articles.value.find(a => a.id === id)
  if (a) a.status = status
}

const statusText = (s) => ({ 0: '草稿', 1: '待审核', 2: '已通过', 3: '已驳回' }[s] || '-')
const statusClass = (s) => ({ 0: 'tag-info', 1: 'tag-warning', 2: 'tag-success', 3: 'tag-danger' }[s] || '')
</script>
