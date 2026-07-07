<template>
  <div>
    <button
      class="btn btn-default"
      @click="$router.back()"
      style="margin-bottom: 16px"
    >
      ← 返回
    </button>
    <div v-if="post" class="card">
      <h2>{{ post.title }}</h2>
      <div class="meta" style="margin: 12px 0">
        <span><i class="bi bi-eye"></i> {{ post.viewCount }}</span>
        <span><i class="bi bi-hand-thumbs-up"></i> {{ post.likeCount }}</span>
        <span>{{ post.createdAt?.substring(0, 16) }}</span>
      </div>
      <div
        class="post-content"
        v-html="post.content?.replace(/\n/g, '<br>')"
      ></div>
      <div style="margin-top: 16px">
        <button class="btn btn-default btn-small" @click="handleLike">
          <i class="bi bi-hand-thumbs-up"></i> {{ liked ? "已点赞" : "点赞" }}
        </button>
      </div>
    </div>

    <!-- 回复 -->
    <div class="card" style="margin-top: 16px">
      <h3>回复 ({{ replies.length }})</h3>
      <div v-for="r in replies" :key="r.id" class="reply-item">
        <p class="comment-content">{{ r.content }}</p>
        <span class="meta">{{ r.createdAt?.substring(0, 16) }}</span>
      </div>
      <div v-if="replies.length === 0" class="empty">暂无回复</div>
      <div style="margin-top: 16px; display: flex; gap: 8px">
        <input
          v-model="replyText"
          class="form-control"
          placeholder="写回复..."
          style="flex: 1"
        />
        <button class="btn btn-primary" @click="submitReply">发表</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRoute } from "vue-router";
import {
  getDiscussion,
  getDiscussionReplies,
  addDiscussionReply,
  toggleLike,
} from "../../api";

const route = useRoute();
const post = ref(null);
const replies = ref([]);
const replyText = ref("");
const liked = ref(false);
const user = JSON.parse(localStorage.getItem("user") || "{}");

onMounted(async () => {
  const id = route.params.id;
  const [pRes, rRes] = await Promise.all([
    getDiscussion(id),
    getDiscussionReplies(id),
  ]);
  post.value = pRes.data.data;
  replies.value = rRes.data.data;
});

const submitReply = async () => {
  if (!replyText.value.trim()) return;
  await addDiscussionReply(route.params.id, {
    userId: user.id,
    content: replyText.value,
  });
  replyText.value = "";
  const rRes = await getDiscussionReplies(route.params.id);
  replies.value = rRes.data.data;
};

const handleLike = () => {
  toggleLike({ userId: user.id, targetType: 2, targetId: post.value.id }).then(
    (res) => {
      liked.value = res.data.data.liked;
      post.value.likeCount += liked.value ? 1 : -1;
    },
  );
};
</script>

<style scoped>
.post-content {
  line-height: 2;
  font-size: 15px;
  white-space: pre-wrap;
  padding: 20px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
  color: #444;
}
.reply-item {
  padding: 10px 12px;
  border-bottom: 1px solid #f5f5f5;
  transition: background 0.2s;
  border-radius: 6px;
}
.reply-item:hover {
  background: #fafbfd;
}
</style>
