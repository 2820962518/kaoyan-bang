<template>
  <div class="study-plan-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>🤖 AI 个性化备考计划</h2>
      <p>
        根据你的考试时间、薄弱科目和每日可用时间，AI
        为你生成精细化的每周备考时间分配表
      </p>
    </div>

    <div class="plan-layout">
      <!-- ========== 左侧：参数配置 ========== -->
      <div class="plan-left">
        <!-- 参数输入卡片 -->
        <div class="card param-card">
          <h3 class="card-title">📝 备考参数设置</h3>
          <div class="form-group">
            <label>考试类型</label>
            <select v-model="params.examType" class="form-input">
              <option value="考研">考研</option>
              <option value="公务员考试">公务员考试</option>
              <option value="雅思">雅思</option>
              <option value="托福">托福</option>
              <option value="四六级">四六级</option>
              <option value="教师资格证">教师资格证</option>
              <option value="司法考试">司法考试</option>
              <option value="CPA">CPA</option>
              <option value="其他">其他</option>
            </select>
          </div>
          <div class="form-group">
            <label>距离考试天数 <span class="required">*</span></label>
            <input
              type="number"
              v-model.number="params.daysUntilExam"
              class="form-input"
              placeholder="例如：180"
              min="1"
              max="730"
            />
          </div>
          <div class="form-group">
            <label>薄弱科目 <span class="required">*</span></label>
            <input
              type="text"
              v-model="params.weakSubjects"
              class="form-input"
              placeholder="例如：英语,数学,政治（逗号分隔）"
            />
            <span class="form-hint"
              >用逗号分隔多个科目，排在前面的表示越薄弱</span
            >
          </div>
          <div class="form-group">
            <label
              >每日可用学习时间（小时） <span class="required">*</span></label
            >
            <input
              type="number"
              v-model.number="params.dailyHours"
              class="form-input"
              placeholder="例如：6"
              min="1"
              max="16"
              step="0.5"
            />
          </div>
          <div class="form-group">
            <label>目标分数（可选）</label>
            <input
              type="number"
              v-model.number="params.targetScore"
              class="form-input"
              placeholder="例如：400"
            />
          </div>

          <button
            class="btn btn-primary btn-block"
            :disabled="generating"
            @click="generatePlan"
          >
            <span v-if="generating" class="loading-spinner"></span>
            {{
              generating
                ? "AI 正在生成备考计划..."
                : hasPlan
                  ? "🔄 重新生成计划"
                  : "🚀 生成备考计划"
            }}
          </button>

          <div v-if="hasPlan" class="regen-hint">
            💡 修改上方参数后点击"重新生成"，AI 将为你更新备考计划
          </div>
        </div>

        <!-- 当前参数展示 -->
        <div v-if="hasPlan" class="card current-params-card">
          <h3 class="card-title">📌 当前计划参数</h3>
          <div class="params-list">
            <div class="param-item">
              <span class="param-label">考试类型</span>
              <span class="param-value">{{
                currentPlan.examType || "考研"
              }}</span>
            </div>
            <div class="param-item">
              <span class="param-label">距考试</span>
              <span class="param-value highlight"
                >{{ currentPlan.daysUntilExam }} 天</span
              >
            </div>
            <div class="param-item">
              <span class="param-label">薄弱科目</span>
              <span class="param-value">{{ currentPlan.weakSubjects }}</span>
            </div>
            <div class="param-item">
              <span class="param-label">每日学习</span>
              <span class="param-value highlight"
                >{{ currentPlan.dailyHours }} 小时</span
              >
            </div>
            <div class="param-item" v-if="currentPlan.targetScore">
              <span class="param-label">目标分数</span>
              <span class="param-value">{{ currentPlan.targetScore }} 分</span>
            </div>
          </div>
        </div>
      </div>

      <!-- ========== 右侧：计划展示 + 对话 ========== -->
      <div class="plan-right">
        <!-- 空状态 -->
        <div v-if="!hasPlan && !generating" class="card empty-state">
          <div class="empty-icon">📋</div>
          <h3>还没有备考计划</h3>
          <p>
            在左侧填写你的备考参数，点击"生成备考计划"，AI
            将为你量身定制学习方案
          </p>
        </div>

        <!-- 生成中 -->
        <div v-if="generating" class="card generating-state">
          <div class="generating-icon">🤖</div>
          <h3>AI 正在为你生成备考计划...</h3>
          <p>这可能需要 10-30 秒，请耐心等待</p>
          <div class="progress-bar">
            <div class="progress-fill"></div>
          </div>
        </div>

        <!-- 计划内容展示 -->
        <div v-if="hasPlan && !generating" class="plan-content-wrapper">
          <div class="card plan-card">
            <div class="plan-content markdown-body" v-html="renderedPlan"></div>
          </div>

          <!-- 多轮对话区域 -->
          <div class="card chat-card">
            <h3 class="card-title"><i class="bi bi-chat-dots"></i> 备考答疑</h3>
            <p class="chat-desc">
              对备考计划有任何疑问？直接向 AI 提问，获取个性化解答
            </p>

            <!-- 对话消息列表 -->
            <div class="chat-messages" ref="chatContainer">
              <div v-if="chatMessages.length === 0" class="chat-empty">
                <p>👋 还没有对话，试试问这些问题：</p>
                <div class="quick-questions">
                  <button
                    v-for="q in quickQuestions"
                    :key="q"
                    class="btn btn-small btn-outline quick-btn"
                    @click="sendMessage(q)"
                  >
                    {{ q }}
                  </button>
                </div>
              </div>
              <div
                v-for="msg in chatMessages"
                :key="msg.id"
                :class="[
                  'chat-bubble',
                  msg.role === 'user' ? 'chat-user' : 'chat-assistant',
                ]"
              >
                <div class="chat-avatar">
                  {{ msg.role === "user" ? "👤" : "🤖" }}
                </div>
                <div class="chat-content">
                  <div class="chat-role">
                    {{ msg.role === "user" ? "你" : "AI 备考导师" }}
                  </div>
                  <div
                    class="chat-text markdown-body"
                    v-html="renderMarkdown(msg.content)"
                  ></div>
                </div>
              </div>
              <div v-if="chatLoading" class="chat-bubble chat-assistant">
                <div class="chat-avatar">🤖</div>
                <div class="chat-content">
                  <div class="chat-role">AI 备考导师</div>
                  <div class="chat-text typing-indicator">
                    <span></span><span></span><span></span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 输入区域 -->
            <div class="chat-input-area">
              <input
                type="text"
                v-model="chatInput"
                class="form-input chat-input"
                placeholder="输入你的问题，例如：英语基础差该怎么安排时间？"
                @keyup.enter="sendMessage(chatInput)"
                :disabled="chatLoading"
              />
              <button
                class="btn btn-primary btn-icon"
                :disabled="chatLoading || !chatInput.trim()"
                @click="sendMessage(chatInput)"
                title="发送"
              >
                ➤
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from "vue";
import axios from "axios";

// ========== 状态 ==========
const params = ref({
  examType: "考研",
  daysUntilExam: null,
  weakSubjects: "",
  dailyHours: null,
  targetScore: null,
});

const generating = ref(false);
const chatLoading = ref(false);
const currentPlan = ref(null);
const chatMessages = ref([]);
const chatInput = ref("");
const chatContainer = ref(null); // template ref for scroll

// 快捷问题
const quickQuestions = [
  "英语基础很差，应该怎么分配时间？",
  "每天学习时间不够用怎么办？",
  "可以帮我调整一下周末的安排吗？",
  "如何高效利用碎片时间？",
  "考前一个月应该重点复习什么？",
  "感觉计划太紧了，能放宽一些吗？",
];

// ========== 计算属性 ==========
const hasPlan = computed(() => currentPlan.value !== null);

const renderedPlan = computed(() => {
  if (!currentPlan.value?.planContent) return "";
  return renderMarkdown(currentPlan.value.planContent);
});

// ========== 初始化 ==========
onMounted(async () => {
  await loadLatestPlan();
});

// 加载最新计划
async function loadLatestPlan() {
  try {
    const userId = getUserId();
    if (!userId) return;
    const res = await axios.get("/api/study-plan/latest", {
      headers: { "X-User-Id": userId },
    });
    if (res.data.code === 200 && res.data.data) {
      currentPlan.value = res.data.data;
      // 回填参数
      params.value.examType = currentPlan.value.examType || "考研";
      params.value.daysUntilExam = currentPlan.value.daysUntilExam;
      params.value.weakSubjects = currentPlan.value.weakSubjects;
      params.value.dailyHours = currentPlan.value.dailyHours;
      params.value.targetScore = currentPlan.value.targetScore;
      // 加载对话历史
      await loadChatHistory(currentPlan.value.id);
    }
  } catch (e) {
    console.error("加载计划失败:", e);
  }
}

// 加载对话历史
async function loadChatHistory(planId) {
  try {
    const res = await axios.get("/api/study-plan/chat/history", {
      params: { planId },
    });
    if (res.data.code === 200 && res.data.data) {
      chatMessages.value = res.data.data;
      await nextTick();
      scrollToBottom();
    }
  } catch (e) {
    console.error("加载对话历史失败:", e);
  }
}

// ========== 计划生成 ==========
async function generatePlan() {
  if (
    !params.value.daysUntilExam ||
    !params.value.weakSubjects.trim() ||
    !params.value.dailyHours
  ) {
    alert("请填写必填项：距考试天数、薄弱科目、每日学习时间");
    return;
  }

  generating.value = true;
  try {
    const userId = getUserId();
    const res = await axios.post(
      "/api/study-plan/generate",
      {
        examType: params.value.examType,
        daysUntilExam: params.value.daysUntilExam,
        weakSubjects: params.value.weakSubjects,
        dailyHours: params.value.dailyHours,
        targetScore: params.value.targetScore || null,
      },
      {
        headers: { "X-User-Id": userId },
      },
    );

    if (res.data.code === 200) {
      currentPlan.value = res.data.data;
      chatMessages.value = []; // 清空旧对话
      if (currentPlan.value.id) {
        await loadChatHistory(currentPlan.value.id);
      }
    } else {
      alert("生成失败: " + res.data.message);
    }
  } catch (e) {
    console.error("生成计划失败:", e);
    alert("生成失败: " + (e.response?.data?.message || e.message));
  } finally {
    generating.value = false;
  }
}

// ========== 多轮对话 ==========
async function sendMessage(text) {
  const content =
    typeof text === "string" ? text.trim() : chatInput.value.trim();
  if (!content || chatLoading.value) return;

  if (!currentPlan.value) {
    alert("请先生成备考计划");
    return;
  }

  chatInput.value = "";
  chatLoading.value = true;

  // 先添加到本地（乐观更新）
  const tempUserMsg = {
    id: Date.now(),
    planId: currentPlan.value.id,
    role: "user",
    content: content,
    createdAt: new Date().toISOString(),
  };
  chatMessages.value.push(tempUserMsg);
  await nextTick();
  scrollToBottom();

  try {
    const userId = getUserId();
    const res = await axios.post(
      "/api/study-plan/chat",
      {
        planId: currentPlan.value.id,
        message: content,
      },
      {
        headers: { "X-User-Id": userId },
      },
    );

    if (res.data.code === 200) {
      // 替换临时消息 + 添加AI回复
      // 移除临时消息
      chatMessages.value = chatMessages.value.filter(
        (m) => m.id !== tempUserMsg.id,
      );
      const respData = res.data.data;
      // 添加正式的用户消息和AI回复（后端已保存）
      chatMessages.value.push({
        id: respData.id - 1, // 近似，实际应该从历史重新加载
        planId: respData.planId,
        role: "user",
        content: content,
        createdAt: new Date().toISOString(),
      });
      chatMessages.value.push({
        id: respData.id,
        planId: respData.planId,
        role: respData.role,
        content: respData.content,
        createdAt: respData.createdAt,
      });
    } else {
      alert("发送失败: " + res.data.message);
      chatMessages.value = chatMessages.value.filter(
        (m) => m.id !== tempUserMsg.id,
      );
    }
  } catch (e) {
    console.error("对话失败:", e);
    alert("发送失败: " + (e.response?.data?.message || e.message));
    chatMessages.value = chatMessages.value.filter(
      (m) => m.id !== tempUserMsg.id,
    );
  } finally {
    chatLoading.value = false;
    await nextTick();
    scrollToBottom();
  }
}

// ========== 辅助方法 ==========
function getUserId() {
  const user = localStorage.getItem("user");
  if (user) {
    try {
      return JSON.parse(user).id;
    } catch {}
  }
  return null;
}

function scrollToBottom() {
  const el = chatContainer.value;
  if (el) {
    el.scrollTop = el.scrollHeight;
  }
}

function renderMarkdown(text) {
  if (!text) return "";
  // 简单的 Markdown 渲染（生产环境建议使用 marked 或 markdown-it）
  let html = text
    // 转义 HTML
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    // 标题
    .replace(/^#### (.+)$/gm, "<h4>$1</h4>")
    .replace(/^### (.+)$/gm, "<h3>$1</h3>")
    .replace(/^## (.+)$/gm, "<h2>$1</h2>")
    .replace(/^# (.+)$/gm, "<h1>$1</h1>")
    // 粗体和斜体
    .replace(/\*\*\*(.+?)\*\*\*/g, "<strong><em>$1</em></strong>")
    .replace(/\*\*(.+?)\*\*/g, "<strong>$1</strong>")
    .replace(/\*(.+?)\*/g, "<em>$1</em>")
    // 行内代码
    .replace(/`([^`]+)`/g, "<code>$1</code>")
    // 水平线
    .replace(/^---$/gm, "<hr>")
    // 无序列表
    .replace(/^- (.+)$/gm, "<li>$1</li>")
    // 有序列表
    .replace(/^\d+\. (.+)$/gm, "<li>$1</li>")
    // 换行
    .replace(/\n\n/g, "</p><p>")
    .replace(/\n/g, "<br>");

  // 包裹段落
  html = "<p>" + html + "</p>";

  // 修复列表：将连续的 <li> 包裹在 <ul> 中
  html = html.replace(/(<li>.*?<\/li>(?:<br>)?)+/g, (match) => {
    return "<ul>" + match.replace(/<br>/g, "") + "</ul>";
  });

  // 修复：去除空段落
  html = html.replace(/<p>\s*<\/p>/g, "");
  // 修复：表格（简单处理，将 | 分隔的行转为表格）
  html = html.replace(/((?:\|.+\|\n?)+)/g, (match) => {
    const rows = match
      .trim()
      .split("\n")
      .filter((r) => r.trim());
    if (rows.length < 2) return match;
    let table = "<table>";
    rows.forEach((row, i) => {
      const cells = row.split("|").filter((c) => c.trim());
      const tag = i === 0 ? "th" : "td";
      table +=
        "<tr>" +
        cells.map((c) => `<${tag}>${c.trim()}</${tag}>`).join("") +
        "</tr>";
    });
    table += "</table>";
    return table;
  });

  return html;
}
</script>

<style scoped>
.study-plan-page {
  animation: fadeInUp 0.5s ease;
  max-width: 1400px;
}

/* Page Header */
.page-header {
  margin-bottom: 28px;
}
.page-header h2 {
  font-size: 26px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 6px;
}
.page-header p {
  color: #909399;
  font-size: 14px;
  margin: 0;
}

/* Layout */
.plan-layout {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 24px;
  align-items: start;
}

/* Card */
.card {
  background: #fff;
  border-radius: 14px;
  padding: 24px;
  box-shadow: 0 2px 14px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

/* Form */
.form-group {
  margin-bottom: 16px;
}
.form-group label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 6px;
}
.required {
  color: #f56c6c;
}
.form-input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #e4e7ed;
  border-radius: 10px;
  font-size: 14px;
  color: #303133;
  background: #fafbfc;
  transition: all 0.25s;
  box-sizing: border-box;
  outline: none;
}
.form-input:focus {
  border-color: #409eff;
  background: #fff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}
select.form-input {
  cursor: pointer;
}
.form-hint {
  display: block;
  font-size: 11px;
  color: #909399;
  margin-top: 4px;
}

/* Buttons */
.btn {
  padding: 10px 22px;
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
.btn-primary {
  background: linear-gradient(135deg, #409eff, #2c6fce);
  color: #fff;
}
.btn-primary:hover:not(:disabled) {
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.35);
  transform: translateY(-1px);
}
.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.btn-block {
  width: 100%;
}
.btn-small {
  padding: 6px 14px;
  font-size: 12px;
}
.btn-outline {
  background: #fff;
  color: #409eff;
  border: 1px solid #409eff;
}
.btn-outline:hover {
  background: rgba(64, 158, 255, 0.04);
}
.btn-icon {
  width: 42px;
  height: 42px;
  padding: 0;
  border-radius: 10px;
  font-size: 18px;
  flex-shrink: 0;
}
.quick-btn {
  border-radius: 20px;
  white-space: nowrap;
}

/* Loading */
.loading-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  display: inline-block;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* Regen hint */
.regen-hint {
  margin-top: 12px;
  font-size: 12px;
  color: #909399;
  text-align: center;
  line-height: 1.5;
}

/* Current params */
.params-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.param-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}
.param-item + .param-item {
  border-top: 1px solid #f5f5f5;
}
.param-label {
  font-size: 13px;
  color: #909399;
}
.param-value {
  font-size: 13px;
  color: #303133;
  font-weight: 500;
}
.param-value.highlight {
  color: #409eff;
  font-weight: 700;
  font-size: 14px;
}

/* Empty state */
.empty-state,
.generating-state {
  text-align: center;
  padding: 60px 40px;
}
.empty-icon,
.generating-icon {
  font-size: 64px;
  margin-bottom: 16px;
}
.empty-state h3,
.generating-state h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 8px;
}
.empty-state p,
.generating-state p {
  color: #909399;
  font-size: 14px;
  max-width: 400px;
  margin: 0 auto;
}

/* Generating progress bar */
.progress-bar {
  width: 200px;
  height: 4px;
  background: #e4e7ed;
  border-radius: 2px;
  margin: 20px auto 0;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  width: 30%;
  background: linear-gradient(90deg, #409eff, #66b1ff);
  border-radius: 2px;
  animation: progressMove 1.5s ease-in-out infinite;
}
@keyframes progressMove {
  0% {
    width: 10%;
  }
  50% {
    width: 70%;
  }
  100% {
    width: 10%;
  }
}

/* Plan content */
.plan-content {
  line-height: 1.8;
  color: #303133;
}

/* Markdown body */
.markdown-body h1 {
  font-size: 22px;
  color: #303133;
  margin: 24px 0 12px;
}
.markdown-body h2 {
  font-size: 19px;
  color: #303133;
  margin: 20px 0 10px;
}
.markdown-body h3 {
  font-size: 16px;
  color: #409eff;
  margin: 16px 0 8px;
}
.markdown-body h4 {
  font-size: 14px;
  color: #606266;
  margin: 12px 0 6px;
}
.markdown-body p {
  margin: 8px 0;
  font-size: 14px;
}
.markdown-body ul,
.markdown-body ol {
  margin: 8px 0;
  padding-left: 24px;
}
.markdown-body li {
  font-size: 14px;
  margin: 4px 0;
  line-height: 1.7;
}
.markdown-body strong {
  color: #409eff;
}
.markdown-body code {
  background: #f4f4f5;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 13px;
  color: #e33b3b;
}
.markdown-body hr {
  border: none;
  border-top: 1px solid #eee;
  margin: 20px 0;
}
.markdown-body table {
  width: 100%;
  border-collapse: collapse;
  margin: 12px 0;
  font-size: 13px;
}
.markdown-body th,
.markdown-body td {
  border: 1px solid #e4e7ed;
  padding: 10px 14px;
  text-align: left;
}
.markdown-body th {
  background: linear-gradient(135deg, #f0f5ff, #e8f0fe);
  font-weight: 600;
  color: #409eff;
}
.markdown-body td {
  background: #fafbfc;
}
.markdown-body tr:hover td {
  background: #f5f8ff;
}

/* ========== 对话区域 ========== */
.chat-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 16px;
}
.chat-messages {
  max-height: 500px;
  overflow-y: auto;
  padding-right: 8px;
}
.chat-empty {
  text-align: center;
  padding: 24px 16px;
}
.chat-empty p {
  font-size: 13px;
  color: #909399;
  margin-bottom: 14px;
}
.quick-questions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

/* Chat bubbles */
.chat-bubble {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}
.chat-user {
  flex-direction: row-reverse;
}
.chat-avatar {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  font-size: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: #f0f5ff;
}
.chat-user .chat-avatar {
  background: #e8f4fd;
}

.chat-content {
  flex: 1;
  min-width: 0;
}
.chat-role {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}
.chat-user .chat-role {
  text-align: right;
}

.chat-text {
  padding: 14px 18px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.7;
  display: inline-block;
  max-width: 100%;
}
.chat-user .chat-text {
  background: linear-gradient(135deg, #409eff, #2c6fce);
  color: #fff;
  border-radius: 14px 4px 14px 14px;
}
.chat-assistant .chat-text {
  background: #f4f5f7;
  color: #303133;
  border-radius: 4px 14px 14px 14px;
}
/* 对话中的 markdown 样式重载 */
.chat-user .chat-text strong {
  color: #fff;
}
.chat-assistant .chat-text strong {
  color: #409eff;
}
.chat-text h2 {
  font-size: 16px;
}
.chat-text h3 {
  font-size: 15px;
}
.chat-text p {
  font-size: 13px;
  margin: 4px 0;
}
.chat-text ul,
.chat-text ol {
  padding-left: 18px;
}
.chat-text li {
  font-size: 13px;
}
.chat-text code {
  font-size: 12px;
  padding: 2px 5px;
}
.chat-text table {
  font-size: 12px;
}
.chat-text th,
.chat-text td {
  padding: 6px 10px;
}

/* Typing indicator */
.typing-indicator {
  display: flex;
  gap: 5px;
  padding: 16px 18px;
}
.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #c0c4cc;
  animation: typingBounce 1.4s infinite ease-in-out;
}
.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}
.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}
@keyframes typingBounce {
  0%,
  80%,
  100% {
    transform: scale(0.6);
    opacity: 0.4;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

/* Input area */
.chat-input-area {
  display: flex;
  gap: 10px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}
.chat-input {
  flex: 1;
  padding: 10px 16px;
  border: 1px solid #e4e7ed;
  border-radius: 10px;
  font-size: 14px;
  outline: none;
  background: #fafbfc;
  transition: all 0.25s;
}
.chat-input:focus {
  border-color: #409eff;
  background: #fff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}

/* Animations */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Responsive */
@media (max-width: 1024px) {
  .plan-layout {
    grid-template-columns: 1fr;
  }
}
</style>
