<template>
  <div>
    <div class="page-header"><h2>分数匹配</h2></div>
    <div class="card">
      <p style="color: #666; margin-bottom: 16px">
        输入你的目标分数和志愿专业，系统会根据往年录取情况为你推荐合适的院校。
      </p>
      <div
        style="display: flex; gap: 12px; align-items: flex-end; flex-wrap: wrap"
      >
        <div class="form-group" style="margin-bottom: 0">
          <label>目标分数</label
          ><input
            v-model.number="targetScore"
            class="form-control"
            type="number"
            placeholder="如: 350"
            style="width: 150px"
          />
        </div>
        <div class="form-group" style="margin-bottom: 0">
          <label>志愿专业</label
          ><input
            v-model="majorKeyword"
            class="form-control"
            placeholder="如: 计算机"
            style="width: 200px"
          />
        </div>
        <button
          class="btn btn-primary"
          @click="match"
          :disabled="loading"
          v-if="targetScore && majorKeyword != ''"
        >
          {{ loading ? "分析中..." : "开始匹配" }}
        </button>
      </div>
    </div>

    <div v-if="results.length > 0" style="margin-top: 20px">
      <h3 style="margin-bottom: 12px">
        匹配结果 (共 {{ results.length }} 所院校)
      </h3>
      <div v-for="r in results" :key="r.universityId" class="card result-item">
        <div>
          <h3>{{ r.universityName }}</h3>
          <p class="meta">
            近一年平均分: {{ r.latestAvgScore }} | 与你的分数差距:
            {{ r.scoreDiff > 0 ? "+" : "" }}{{ r.scoreDiff }}分
          </p>
        </div>
        <span :class="['tag', levelClass(r.level)]">{{ r.level }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { matchScore } from "../../api";

const targetScore = ref(350);
const majorKeyword = ref("");
const results = ref([]);
const loading = ref(false);

const match = async () => {
  if (!targetScore.value) return alert("请输入目标分数");
  loading.value = true;
  try {
    const res = await matchScore({
      targetScore: targetScore.value,
      majorKeyword: majorKeyword.value,
    });
    results.value = res.data.data;
    if (results.value.length === 0) {
      alert("暂无匹配结果，请确认数据库已录入院校专业和录取分数数据");
    }
  } catch (e) {
    alert("匹配失败: " + (e.response?.data?.message || e.message));
  } finally {
    loading.value = false;
  }
};

const levelClass = (l) => {
  if (l === "冲刺") return "tag-danger";
  if (l === "稳妥") return "tag-success";
  if (l === "保底") return "tag-info";
  return "tag-warning";
};
</script>

<style scoped>
.result-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-left: 4px solid transparent;
  border-radius: 12px;
  transition: all 0.25s;
  animation: fadeInUp 0.3s ease both;
}
.result-item:nth-child(1) {
  animation-delay: 0s;
}
.result-item:nth-child(2) {
  animation-delay: 0.06s;
}
.result-item:nth-child(3) {
  animation-delay: 0.12s;
}
.result-item:nth-child(4) {
  animation-delay: 0.18s;
}
.result-item:nth-child(5) {
  animation-delay: 0.24s;
}
.result-item:nth-child(6) {
  animation-delay: 0.3s;
}
.result-item:nth-child(7) {
  animation-delay: 0.36s;
}
.result-item:nth-child(8) {
  animation-delay: 0.42s;
}
.result-item:nth-child(9) {
  animation-delay: 0.48s;
}
.result-item:nth-child(10) {
  animation-delay: 0.54s;
}
.result-item:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border-left-color: #409eff;
  transform: translateX(4px);
}
.result-item h3 {
  font-size: 17px;
  color: #303133;
}
</style>
