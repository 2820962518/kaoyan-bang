<template>
  <div>
    <button class="btn btn-default" @click="$router.back()" style="margin-bottom:16px">← 返回</button>
    <div v-if="uni" class="card uni-header">
      <h2>{{ uni.name }}</h2>
      <p class="meta" style="margin:8px 0">{{ uni.province }} {{ uni.city }} | {{ uni.address }}</p>
      <p class="meta">招生电话: {{ uni.contact || '暂无' }} | 官网: <a :href="uni.website" target="_blank">{{ uni.website || '暂无' }}</a></p>
      <p class="meta">
        <span v-if="uni.type" class="tag tag-warning">{{ uni.type }}</span>
        <span v-if="uni.category" class="tag tag-info" style="margin-left:4px">{{ uni.category }}</span>
      </p>
      <p v-if="uni.description" style="margin-top:12px;color:#666;line-height:1.8">{{ uni.description }}</p>
    </div>

    <!-- 开设专业 -->
    <div class="card" style="margin-top:16px">
      <h3>开设专业</h3>
      <div v-if="majors.length === 0" class="empty">暂无专业数据</div>
      <table v-else>
        <thead><tr><th>专业名称</th><th>专业代码</th><th>学科门类</th></tr></thead>
        <tbody>
          <tr v-for="m in majors" :key="m.id"><td>{{ m.name }}</td><td>{{ m.code || '-' }}</td><td>{{ m.category || '-' }}</td></tr>
        </tbody>
      </table>
    </div>

    <!-- 录取分数 -->
    <div class="card" style="margin-top:16px">
      <h3>往年录取分数</h3>
      <div v-if="scores.length === 0" class="empty">暂无分数数据</div>
      <table v-else>
        <thead><tr><th>年份</th><th>最低分</th><th>平均分</th><th>最高分</th><th>录取人数</th></tr></thead>
        <tbody>
          <tr v-for="s in scores" :key="s.id">
            <td>{{ s.year }}</td><td>{{ s.minScore }}</td><td>{{ s.avgScore }}</td><td>{{ s.maxScore }}</td><td>{{ s.enrollmentCount || '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getUniversity, getMajors, getScores } from '../../api'

const route = useRoute()
const uni = ref(null)
const majors = ref([])
const scores = ref([])

onMounted(async () => {
  const id = route.params.id
  const [uniRes, majorRes, scoreRes] = await Promise.all([
    getUniversity(id), getMajors(id), getScores(id)
  ])
  uni.value = uniRes.data.data
  majors.value = majorRes.data.data
  scores.value = scoreRes.data.data
})
</script>

<style scoped>
.uni-header {
  border-left: 4px solid #409eff;
  border-radius: 12px;
}
.uni-header h2 { font-size: 24px; color: #303133; }
</style>
