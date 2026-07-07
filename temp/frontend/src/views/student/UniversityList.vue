<template>
  <div>
    <div class="page-header">
      <h2>院校信息</h2>
      <div style="display:flex;gap:8px">
        <input v-model="keyword" class="form-control" placeholder="搜索院校名称..." style="width:240px" @keyup.enter="search" />
        <button class="btn btn-primary" @click="search">搜索</button>
      </div>
    </div>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else class="uni-grid">
      <div v-for="u in universities" :key="u.id" class="card uni-card" @click="$router.push(`/student/universities/${u.id}`)">
        <h3>{{ u.name }}</h3>
        <p class="meta">{{ u.province }} {{ u.city }}</p>
        <p class="meta">
          <span v-if="u.type" class="tag tag-warning">{{ u.type }}</span>
          <span v-if="u.category" class="tag tag-info" style="margin-left:4px">{{ u.category }}</span>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getUniversities, searchUniversities } from '../../api'

const universities = ref([])
const loading = ref(true)
const keyword = ref('')

const load = async () => {
  loading.value = true
  try {
    const res = keyword.value ? await searchUniversities(keyword.value) : await getUniversities()
    universities.value = res.data.data
  } finally { loading.value = false }
}

const search = () => load()
onMounted(load)
</script>

<style scoped>
.uni-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.uni-card {
  cursor: pointer;
  border-radius: 12px;
  border-top: 4px solid #409eff;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative; overflow: hidden;
  animation: fadeInUp 0.4s ease both;
}
.uni-card::after {
  content: '';
  position: absolute; bottom: 0; left: 0; right: 0; height: 3px;
  background: linear-gradient(90deg, #409eff, #66b1ff, #a0cfff);
  transform: scaleX(0); transition: transform 0.3s;
}
.uni-card:hover { transform: translateY(-6px); box-shadow: 0 12px 32px rgba(0,0,0,0.1); }
.uni-card:hover::after { transform: scaleX(1); }
.uni-card h3 { color: #303133; font-size: 17px; }
@media (max-width: 768px) { .uni-grid { grid-template-columns: 1fr; } }
</style>
