<template>
  <div class="login-page">
    <div class="login-card">
      <h2>考研帮 - 登录</h2>
      <div class="form-group">
        <label>用户名</label
        ><input
          v-model="form.username"
          class="form-control"
          placeholder="请输入用户名"
        />
      </div>
      <div class="form-group">
        <label>密码</label
        ><input
          v-model="form.password"
          class="form-control"
          type="password"
          placeholder="请输入密码"
        />
      </div>
      <button
        class="btn btn-primary"
        style="width: 100%; margin-top: 8px"
        @click="handleLogin"
      >
        登 录
      </button>
      <p class="tip">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import { useRouter } from "vue-router";
import { login } from "../api";

const router = useRouter();
const form = reactive({ username: "", password: "" });

const handleLogin = async () => {
  if (!form.username || !form.password) return alert("请填写用户名和密码");
  try {
    const res = await login(form.username, form.password);
    localStorage.setItem("user", JSON.stringify(res.data.data));
    router.push(res.data.data.role === 1 ? "/admin" : "/student");
  } catch (e) {
    alert(e.response?.data?.message || "登录失败");
  }
};
</script>

<style scoped>
.login-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background:
    linear-gradient(135deg, rgba(30, 40, 60, 0.75), rgba(40, 60, 100, 0.7)),
    url("public/images/beijing.jpg") center / cover no-repeat;
  position: relative;
  animation: fadeIn 0.6s ease;
}
/* 装饰性浮动圆 */
.login-page::before {
  content: "";
  position: absolute;
  top: 15%;
  right: 10%;
  width: 280px;
  height: 280px;
  background: radial-gradient(
    circle,
    rgba(64, 158, 255, 0.15),
    transparent 60%
  );
  border-radius: 50%;
  pointer-events: none;
}
.login-page::after {
  content: "";
  position: absolute;
  bottom: 10%;
  left: 8%;
  width: 320px;
  height: 320px;
  background: radial-gradient(circle, rgba(103, 194, 58, 0.1), transparent 60%);
  border-radius: 50%;
  pointer-events: none;
}
.login-card {
  width: 400px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  padding: 44px 40px;
  border-radius: 16px;
  box-shadow:
    0 8px 40px rgba(0, 0, 0, 0.15),
    0 0 0 1px rgba(255, 255, 255, 0.2);
  z-index: 1;
  animation: fadeInUp 0.6s ease;
}
.login-card h2 {
  text-align: center;
  margin-bottom: 28px;
  font-size: 24px;
  background: linear-gradient(135deg, #409eff, #2c6fce);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.tip {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #909399;
}
.tip a {
  font-weight: 500;
}
</style>
