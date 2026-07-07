<template>
  <div>
    <h2 style="margin-bottom: 24px; font-size: 22px; font-weight: 600">
      管理后台首页
    </h2>
    <div class="dashboard-grid">
      <div
        class="card dash-card"
        v-for="item in cards"
        :key="item.path"
        @click="$router.push(item.path)"
      >
        <div class="dash-icon" :style="{ background: item.bg }">
          <IconFont :type="item.icon" :size="24" />
        </div>
        <div class="dash-body">
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </div>
        <span class="dash-arrow">→</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import IconFont from "@components/Icons/IconFont";

const cards = [
  {
    title: "用户管理",
    icon: "icon-user",
    desc: "查看、修改用户信息，管理帐号状态",
    path: "/admin/users",
    bg: "linear-gradient(135deg, #d9ecff, #bbdefb)",
  },
  {
    title: "文章管理",
    icon: "icon-book-fill",
    desc: "审核用户提交的文章内容",
    path: "/admin/articles",
    bg: "linear-gradient(135deg, #e1f3d8, #c8e6c9)",
  },
  {
    title: "院校管理",
    icon: "icon-orderedlist",
    desc: "添加、编辑、删除院校和专业信息",
    path: "/admin/universities",
    bg: "linear-gradient(135deg, #faecd8, #ffe0b2)",
  },
  {
    title: "讨论管理",
    icon: "icon-message",
    desc: "管理社区讨论内容",
    path: "/admin/discussions",
    bg: "linear-gradient(135deg, #fde2e2, #ffcdd2)",
  },
];
</script>

<style scoped>
.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}
.dash-card {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  border-radius: 12px;
  border: 1px solid rgba(0, 0, 0, 0.04);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: fadeInUp 0.4s ease both;
}
.dash-card:nth-child(1) {
  animation-delay: 0s;
}
.dash-card:nth-child(2) {
  animation-delay: 0.08s;
}
.dash-card:nth-child(3) {
  animation-delay: 0.16s;
}
.dash-card:nth-child(4) {
  animation-delay: 0.24s;
}
.dash-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.12);
}
.dash-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}
.dash-body {
  flex: 1;
}
.dash-body h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
  color: #303133;
}
.dash-body p {
  color: #909399;
  font-size: 13px;
  margin: 0;
  line-height: 1.5;
}
.dash-arrow {
  font-size: 18px;
  color: #c0c4cc;
  transition: all 0.3s;
}
.dash-card:hover .dash-arrow {
  color: #409eff;
  transform: translateX(4px);
}
</style>
