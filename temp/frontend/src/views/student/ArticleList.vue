<template>
  <div>
    <div class="page-header">
      <h2>文章社区</h2>
      <button
        class="btn btn-primary"
        @click="$router.push('/student/articles/create')"
      >
        发布文章
      </button>
    </div>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else>
      <div v-if="articles.length === 0" class="empty">暂无文章</div>
      <div
        v-for="a in articles"
        :key="a.id"
        class="card article-item"
        @click="$router.push(`/student/articles/${a.id}`)"
      >
        <h3>{{ a.title }}</h3>
        <p class="article-summary">
          {{ a.summary || a.content?.substring(0, 150) }}
        </p>
        <div class="meta">
          <span class="tag tag-info">{{ a.category || "未分类" }}</span>
          <span><i class="bi bi-eye"></i>{{ a.viewCount }}</span>
          <span><i class="bi bi-hand-thumbs-up"></i> {{ a.likeCount }}</span>
          <span><i class="bi bi-star"></i>{{ a.commentCount }}</span>
          <span>{{ a.createdAt?.substring(0, 10) }}</span>
        </div>
      </div>
      <div class="pagination" v-if="total > 0">
        <button
          class="btn btn-default btn-small"
          :disabled="page === 0"
          @click="changePage(page - 1)"
        >
          上一页
        </button>
        <span style="line-height: 32px"
          >第 {{ page + 1 }} / {{ Math.ceil(total / size) }} 页</span
        >
        <button
          class="btn btn-default btn-small"
          :disabled="(page + 1) * size >= total"
          @click="changePage(page + 1)"
        >
          下一页
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { getArticles } from "../../api";

const articles = ref([]);
const loading = ref(true);
const page = ref(0);
const size = 10;
const total = ref(0);

const load = async () => {
  loading.value = true;
  try {
    const res = await getArticles(page.value, size);
    articles.value = res.data.data.content;
    total.value = res.data.data.totalElements;
  } finally {
    loading.value = false;
  }
};

const changePage = (p) => {
  page.value = p;
  load();
};

onMounted(load);
</script>

<style scoped>
.article-item {
  cursor: pointer;
  border-left: 3px solid transparent;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: fadeInUp 0.4s ease both;
}
.article-item:nth-child(1) {
  animation-delay: 0s;
}
.article-item:nth-child(2) {
  animation-delay: 0.05s;
}
.article-item:nth-child(3) {
  animation-delay: 0.1s;
}
.article-item:nth-child(4) {
  animation-delay: 0.15s;
}
.article-item:nth-child(5) {
  animation-delay: 0.2s;
}
.article-item:nth-child(6) {
  animation-delay: 0.25s;
}
.article-item:nth-child(7) {
  animation-delay: 0.3s;
}
.article-item:nth-child(8) {
  animation-delay: 0.35s;
}
.article-item:nth-child(9) {
  animation-delay: 0.4s;
}
.article-item:nth-child(10) {
  animation-delay: 0.45s;
}
.article-item:hover {
  box-shadow: 0 6px 24px rgba(64, 158, 255, 0.12);
  border-left-color: #409eff;
  transform: translateX(4px);
}
.article-summary {
  color: #666;
  font-size: 14px;
  margin: 8px 0 14px;
  line-height: 1.6;
}
</style>
