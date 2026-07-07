<template>
  <div>
    <button
      class="btn btn-default"
      @click="$router.back()"
      style="margin-bottom: 16px"
    >
      ← 返回
    </button>
    <div v-if="article" class="card">
      <h2>{{ article.title }}</h2>
      <div class="meta" style="margin: 12px 0">
        <span class="tag tag-info">{{ article.category || "未分类" }}</span>
        <span><i class="bi bi-eye"></i> {{ article.viewCount }}</span>
        <span
          ><i class="bi bi-hand-thumbs-up"></i> {{ article.likeCount }}</span
        >
        <span>{{ article.createdAt?.substring(0, 10) }}</span>
      </div>
      <div
        class="article-content"
        v-html="article.content?.replace(/\n/g, '<br>')"
      ></div>
      <div style="margin-top: 16px">
        <button class="btn btn-default btn-small" @click="handleLike">
          <i class="bi bi-hand-thumbs-up"></i>
          {{ liked ? "已点赞" : "点赞" }} ({{ article.likeCount }})
        </button>
        <button class="btn btn-default btn-small" @click="handleFavorite">
          <i class="bi bi-star-fill"></i> {{ fav ? "已收藏" : "收藏" }}
        </button>
      </div>
    </div>

    <!-- 评论 -->
    <div class="card" style="margin-top: 16px">
      <h3>评论 ({{ comments.length }})</h3>
      <div v-for="c in comments" :key="c.id" class="comment-item">
        <p class="comment-content">{{ c.content }}</p>
        <span class="meta">{{ c.createdAt?.substring(0, 16) }}</span>
      </div>
      <div v-if="comments.length === 0" class="empty">暂无评论</div>
      <div style="margin-top: 16px; display: flex; gap: 8px">
        <input
          v-model="commentText"
          class="form-control"
          placeholder="写评论..."
          style="flex: 1"
        />
        <button class="btn btn-primary" @click="submitComment">发表</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRoute } from "vue-router";
import {
  getArticle,
  getArticleComments,
  addArticleComment,
  toggleLike,
  toggleFavorite,
} from "../../api";

const route = useRoute();
const article = ref(null);
const comments = ref([]);
const commentText = ref("");
const liked = ref(false);
const fav = ref(false);

const user = JSON.parse(localStorage.getItem("user") || "{}");

onMounted(async () => {
  const res = await getArticle(route.params.id);
  article.value = res.data.data;
  const cRes = await getArticleComments(route.params.id);
  comments.value = cRes.data.data;
});

const submitComment = async () => {
  if (!commentText.value.trim()) return;
  await addArticleComment(route.params.id, {
    userId: user.id,
    content: commentText.value,
  });
  commentText.value = "";
  const cRes = await getArticleComments(route.params.id);
  comments.value = cRes.data.data;
};

const handleLike = () => {
  toggleLike({
    userId: user.id,
    targetType: 0,
    targetId: article.value.id,
  }).then((res) => {
    liked.value = res.data.data.liked;
    article.value.likeCount += liked.value ? 1 : -1;
  });
};

const handleFavorite = () => {
  toggleFavorite({
    userId: user.id,
    targetType: 0,
    targetId: article.value.id,
  }).then((res) => {
    fav.value = res.data.data.favorited;
  });
};
</script>

<style scoped>
.article-content {
  line-height: 2;
  font-size: 15px;
  white-space: pre-wrap;
  padding: 20px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
  color: #444;
}
.comment-item {
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
  transition: background 0.2s;
  border-radius: 6px;
  padding: 10px 12px;
}
.comment-item:hover {
  background: #fafbfd;
}
.comment-content {
  font-size: 14px;
  margin-bottom: 4px;
  color: #444;
  line-height: 1.6;
}
</style>
