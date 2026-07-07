<template>
  <div>
    <header class="navbar">
      <div class="nav-inner">
        <h1 class="logo" @click="$router.push('/student')">考研帮</h1>
        <nav>
          <router-link to="/student/articles">文章社区</router-link>
          <router-link to="/student/universities">院校信息</router-link>
          <router-link to="/student/score-match">分数匹配</router-link>
          <router-link to="/student/volunteer-predict">志愿预测</router-link>
          <router-link to="/student/discussions">社区交流</router-link>
          <router-link to="/student/study-plan" class="nav-highlight"
            >🤖 AI备考计划</router-link
          >
        </nav>
        <div class="nav-right">
          <span class="user-name">{{ user?.nickname }}</span>
          <button class="btn btn-default btn-small" @click="logout">
            退出
          </button>
        </div>
      </div>
    </header>
    <main class="container">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";

const router = useRouter();
const user = ref(null);

onMounted(() => {
  const u = localStorage.getItem("user");
  if (u) user.value = JSON.parse(u);
});

const logout = () => {
  localStorage.removeItem("user");
  router.push("/login");
};
</script>

<style scoped>
.navbar {
  background: linear-gradient(135deg, #fff, #f8faff);
  box-shadow: 0 2px 16px rgba(64, 158, 255, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid rgba(64, 158, 255, 0.06);
}
.nav-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  padding: 0 20px;
  height: 60px;
}
.logo {
  font-size: 22px;
  font-weight: 700;
  cursor: pointer;
  margin-right: 48px;
  background: linear-gradient(135deg, #409eff, #2c6fce);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  transition: transform 0.2s;
}
.logo:hover {
  transform: scale(1.05);
}
nav {
  display: flex;
  gap: 28px;
  flex: 1;
}
nav a {
  font-size: 14px;
  color: #666;
  padding: 6px 0;
  border-bottom: 2px solid transparent;
  transition: all 0.25s;
  position: relative;
}
nav a::after {
  content: "";
  position: absolute;
  bottom: -2px;
  left: 50%;
  transform: translateX(-50%);
  width: 0;
  height: 2px;
  background: #409eff;
  transition: width 0.25s;
  border-radius: 1px;
}
nav a:hover {
  color: #409eff;
}
nav a:hover::after,
nav a.router-link-active::after {
  width: 100%;
}
nav a.router-link-active {
  color: #409eff;
  font-weight: 600;
}
.nav-highlight {
  background: linear-gradient(
    135deg,
    rgba(64, 158, 255, 0.08),
    rgba(102, 177, 255, 0.05)
  );
  padding: 6px 14px !important;
  border-radius: 20px;
  font-weight: 600 !important;
  transition: all 0.25s;
}
.nav-highlight:hover {
  background: linear-gradient(
    135deg,
    rgba(64, 158, 255, 0.15),
    rgba(102, 177, 255, 0.1)
  );
  transform: translateY(-1px);
}
.nav-highlight.router-link-active {
  background: linear-gradient(135deg, #409eff, #2c6fce);
  color: #fff !important;
}
.nav-highlight.router-link-active::after {
  display: none;
}
.nav-right {
  display: flex;
  align-items: center;
  gap: 14px;
}
.user-name {
  font-size: 14px;
  color: #409eff;
  font-weight: 500;
  background: rgba(64, 158, 255, 0.06);
  padding: 4px 12px;
  border-radius: 16px;
}
</style>
