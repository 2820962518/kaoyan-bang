<template>
  <div>
    <div class="page-header"><h2>志愿预测助手</h2></div>

    <!-- 输入区 -->
    <div class="card">
      <p style="color:#666;margin-bottom:16px">选择目标院校和专业，输入预估分数，系统将结合历年录取数据为你分析录取概率并推荐备选院校。</p>
      <div style="display:flex;gap:12px;align-items:flex-end;flex-wrap:wrap">
        <div class="form-group" style="margin-bottom:0">
          <label>目标院校</label>
          <select v-model="form.universityId" class="form-control" style="width:200px" @change="onUniChange">
            <option value="">-- 请选择院校 --</option>
            <option v-for="u in universities" :key="u.id" :value="u.id">{{ u.name }}</option>
          </select>
        </div>
        <div class="form-group" style="margin-bottom:0">
          <label>目标专业</label>
          <select v-model="form.majorId" class="form-control" style="width:200px" :disabled="!form.universityId">
            <option value="">-- 请选择专业 --</option>
            <option v-for="m in majors" :key="m.id" :value="m.id">{{ m.name }}</option>
          </select>
        </div>
        <div class="form-group" style="margin-bottom:0">
          <label>预估分数</label>
          <input v-model.number="form.estimatedScore" class="form-control" type="number" placeholder="如: 380" style="width:130px" />
        </div>
        <div class="form-group" style="margin-bottom:0">
          <label>目标年份</label>
          <input v-model.number="form.targetYear" class="form-control" type="number" placeholder="如: 2026" style="width:110px" />
        </div>
        <button class="btn btn-primary" @click="doPredict" :disabled="loading">
          {{ loading ? 'AI分析中...' : '开始预测' }}
        </button>
      </div>
    </div>

    <!-- 结果区 -->
    <div v-if="result" style="margin-top:20px">
      <!-- 摘要条 -->
      <div class="card risk-bar" :class="riskBarClass">
        <div style="display:flex;align-items:center;gap:20px">
          <div>
            <div style="font-size:13px;color:#666">风险等级</div>
            <div style="font-size:28px;font-weight:700">{{ result.riskLevel }}</div>
          </div>
          <div style="width:1px;height:50px;background:#ddd"></div>
          <div>
            <div style="font-size:13px;color:#666">预估录取概率</div>
            <div style="font-size:28px;font-weight:700;color:#409eff">{{ result.probability }}</div>
          </div>
        </div>
      </div>

      <!-- 分析详情 -->
      <div class="card" style="margin-top:16px">
        <h3>分析详情</h3>
        <p style="line-height:1.8;color:#555;white-space:pre-wrap;margin-top:8px">{{ result.analysis }}</p>
        <p v-if="result.rawDataSummary" class="meta" style="margin-top:12px">📊 {{ result.rawDataSummary }}</p>
      </div>

      <!-- 备选院校 -->
      <div class="card" style="margin-top:16px" v-if="result.alternatives && result.alternatives.length > 0">
        <h3>备选院校推荐</h3>
        <div v-for="(a, i) in result.alternatives" :key="i" class="alt-item">
          <div class="alt-rank">{{ i + 1 }}</div>
          <div class="alt-info">
            <div class="alt-name">{{ a.universityName }} — {{ a.majorName }}</div>
            <div class="alt-meta">往年平均分: {{ a.avgScore }}分</div>
            <div class="alt-reason">💡 {{ a.reason }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getUniversities, getMajors, volunteerPredict } from '../../api'

const universities = ref([])
const majors = ref([])
const loading = ref(false)
const result = ref(null)

const form = ref({ universityId: '', majorId: '', estimatedScore: 380, targetYear: 2026 })

onMounted(async () => {
  const res = await getUniversities()
  universities.value = res.data.data
})

const onUniChange = async () => {
  majors.value = []
  form.value.majorId = ''
  if (form.value.universityId) {
    const res = await getMajors(form.value.universityId)
    majors.value = res.data.data
  }
}

const doPredict = async () => {
  if (!form.value.universityId) return alert('请选择目标院校')
  if (!form.value.majorId) return alert('请选择目标专业')
  if (!form.value.estimatedScore) return alert('请输入预估分数')
  loading.value = true
  try {
    const res = await volunteerPredict(form.value)
    result.value = res.data.data
  } catch (e) {
    alert('预测失败: ' + (e.response?.data?.message || e.message))
  } finally {
    loading.value = false
  }
}

const riskBarClass = computed(() => {
  if (!result.value) return ''
  const r = result.value.riskLevel
  if (r.includes('低')) return 'risk-low'
  if (r.includes('高') || r.includes('极高')) return 'risk-high'
  return 'risk-mid'
})

</script>

<style scoped>
.risk-bar {
  border-left: 5px solid #ddd;
  border-radius: 12px;
  transition: all 0.3s;
}
.risk-bar.risk-low { border-color: #67c23a; background: linear-gradient(135deg, #f0f9eb, #e8f5e0); }
.risk-bar.risk-mid { border-color: #e6a23c; background: linear-gradient(135deg, #fdf6ec, #fef3e0); }
.risk-bar.risk-high { border-color: #f56c6c; background: linear-gradient(135deg, #fef0f0, #fde8e8); }

.alt-item {
  display: flex; gap: 16px; padding: 16px 0; border-bottom: 1px solid #f0f0f0;
  transition: all 0.25s;
  border-radius: 8px; padding: 14px 12px;
}
.alt-item:hover { background: #fafbfd; }
.alt-item:last-child { border-bottom: none; }
.alt-rank {
  width: 38px; height: 38px; border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-weight: 700; font-size: 16px; flex-shrink: 0;
  box-shadow: 0 3px 10px rgba(64,158,255,0.3);
}
.alt-name { font-size: 15px; font-weight: 600; color: #303133; }
.alt-meta { font-size: 13px; color: #999; margin-top: 2px; }
.alt-reason { font-size: 14px; color: #666; margin-top: 4px; }
</style>
