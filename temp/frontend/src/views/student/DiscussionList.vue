<template>
  <div>
    <div class="page-header">
      <h2>社区交流</h2>
      <button
        class="btn btn-primary"
        @click="$router.push('/student/discussions/create')"
      >
        发布帖子
      </button>
    </div>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else>
      <div v-if="posts.length === 0" class="empty">暂无帖子</div>
      <div
        v-for="p in posts"
        :key="p.id"
        class="card post-item"
        @click="$router.push(`/student/discussions/${p.id}`)"
      >
        <h3>
          <span
            v-if="p.isPinned"
            class="tag tag-danger"
            style="margin-right: 6px"
            >置顶</span
          >
          {{ p.title }}
        </h3>
        <p class="post-preview">{{ p.content?.substring(0, 120) }}</p>
        <div class="meta">
          <span><i class="bi bi-eye"></i> {{ p.viewCount }}</span>
          <span><i class="bi bi-hand-thumbs-up"></i> {{ p.likeCount }}</span>
          <span><i class="bi bi-chat-dots"></i>{{ p.replyCount }}</span>
          <span>{{ p.createdAt?.substring(0, 10) }}</span>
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
import { getDiscussions } from "../../api";

const posts = ref([]);
const loading = ref(true);
const page = ref(0);
const size = 10;
const total = ref(0);

const load = async () => {
  loading.value = true;
  try {
    const res = await getDiscussions(page.value, size);
    posts.value = res.data.data.content;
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
.post-item {
  cursor: pointer;
  border-left: 3px solid transparent;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: fadeInUp 0.4s ease both;
}
.post-item:nth-child(1) {
  animation-delay: 0s;
}
.post-item:nth-child(2) {
  animation-delay: 0.05s;
}
.post-item:nth-child(3) {
  animation-delay: 0.1s;
}
.post-item:nth-child(4) {
  animation-delay: 0.15s;
}
.post-item:nth-child(5) {
  animation-delay: 0.2s;
}
.post-item:nth-child(6) {
  animation-delay: 0.25s;
}
.post-item:nth-child(7) {
  animation-delay: 0.3s;
}
.post-item:nth-child(8) {
  animation-delay: 0.35s;
}
.post-item:nth-child(9) {
  animation-delay: 0.4s;
}
.post-item:nth-child(10) {
  animation-delay: 0.45s;
}
.post-item:hover {
  box-shadow: 0 6px 24px rgba(64, 158, 255, 0.12);
  border-left-color: #67c23a;
  transform: translateX(4px);
}
.post-preview {
  color: #666;
  font-size: 14px;
  margin: 8px 0 14px;
  line-height: 1.6;
}
</style>
