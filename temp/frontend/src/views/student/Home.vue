<template>
  <div class="home-page">
    <div class="home-banner">
      <div class="banner-overlay"></div>
      <div class="banner-content">
        <h2>欢迎来到考研帮</h2>
        <p>
          考研路上，我们与你同行。查院校、看经验、AI志愿预测，一站式备考平台。
        </p>
        <div class="banner-stats">
          <div class="stat-item">
            <span class="stat-num">2000+</span>
            <span class="stat-label">院校数据</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">10万+</span>
            <span class="stat-label">经验文章</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">AI</span>
            <span class="stat-label">智能预测</span>
          </div>
        </div>
      </div>
    </div>

    <h3 class="section-title">核心功能</h3>
    <div class="home-grid">
      <div
        class="card home-card"
        v-for="item in menus"
        :key="item.path"
        @click="$router.push(item.path)"
      >
        <div class="card-icon" :style="{ background: item.bg }">
          <IconFont :type="item.icon" :size="24" />
        </div>
        <div class="card-body">
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </div>
        <div class="card-arrow">→</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import IconFont from "@components/Icons/IconFont";
const menus = [
  {
    title: "文章社区",
    icon: "icon-file-text",
    desc: "查看考研经验、复习资料分享，与万千考生交流心得",
    path: "/student/articles",
    bg: "linear-gradient(135deg, #e1f3d8, #c8e6c9)",
  },
  {
    title: "院校信息",
    icon: "icon-bank",
    desc: "查询高校信息、往年录取分数，全面了解目标院校",
    path: "/student/universities",
    bg: "linear-gradient(135deg, #d9ecff, #bbdefb)",
  },
  {
    title: "分数匹配",
    icon: "icon-bulb",
    desc: "根据目标分数智能匹配合适院校，精准定位",
    path: "/student/score-match",
    bg: "linear-gradient(135deg, #faecd8, #ffe0b2)",
  },
  {
    title: "志愿预测",
    icon: "icon-rocket",
    desc: "AI 智能分析录取概率，提供备选院校推荐方案",
    path: "/student/volunteer-predict",
    bg: "linear-gradient(135deg, #fde2e2, #ffcdd2)",
  },
  {
    title: "AI备考计划",
    icon: "icon-calendar-check",
    desc: "AI根据你的考试时间、弱项科目和每日可用时间，生成精细化每周备考时间表",
    path: "/student/study-plan",
    bg: "linear-gradient(135deg, #e8f5e9, #c8e6c9)",
  },
  {
    title: "社区交流",
    icon: "icon-message",
    desc: "与广大考研学子交流讨论，分享学习心得与备考经验",
    path: "/student/discussions",
    bg: "linear-gradient(135deg, #e8eaf6, #c5cae9)",
  },
];
</script>

<style scoped>
.home-page {
  animation: fadeInUp 0.5s ease;
}

/* Banner */
.home-banner {
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 32px;
  min-height: 260px;
  background:
    linear-gradient(135deg, rgba(30, 50, 80, 0.78), rgba(44, 111, 206, 0.72)),
    url("https://images.unsplash.com/photo-1523050854058-8df90110a449?w=1200&q=80")
      center / cover no-repeat;
  display: flex;
  align-items: center;
}
.banner-content {
  position: relative;
  z-index: 1;
  padding: 48px 44px;
  color: #fff;
}
.banner-content h2 {
  font-size: 30px;
  margin-bottom: 10px;
  font-weight: 700;
}
.banner-content > p {
  font-size: 15px;
  opacity: 0.9;
  max-width: 500px;
  line-height: 1.6;
}
.banner-stats {
  display: flex;
  gap: 36px;
  margin-top: 22px;
}
.stat-item {
  display: flex;
  flex-direction: column;
}
.stat-num {
  font-size: 26px;
  font-weight: 700;
}
.stat-label {
  font-size: 12px;
  opacity: 0.8;
  margin-top: 2px;
}

/* Section title */
.section-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #303133;
}

/* Grid */
.home-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.home-card {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-radius: 12px;
  background: #fff;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}
.home-card::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #409eff, #66b1ff);
  border-radius: 0 0 3px 3px;
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.3s;
}
.home-card:hover::before {
  transform: scaleX(1);
}
.home-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
  border-color: rgba(64, 158, 255, 0.15);
}
.card-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}
.card-body {
  flex: 1;
  min-width: 0;
}
.card-body h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
  color: #303133;
}
.card-body p {
  color: #909399;
  font-size: 13px;
  line-height: 1.5;
  margin: 0;
}
.card-arrow {
  font-size: 18px;
  color: #c0c4cc;
  flex-shrink: 0;
  transition: all 0.3s;
}
.home-card:hover .card-arrow {
  color: #409eff;
  transform: translateX(4px);
}

@media (max-width: 768px) {
  .home-grid {
    grid-template-columns: 1fr;
  }
  .home-banner {
    min-height: 200px;
  }
  .banner-content {
    padding: 32px 24px;
  }
  .banner-content h2 {
    font-size: 22px;
  }
  .banner-stats {
    gap: 20px;
  }
}
</style>
