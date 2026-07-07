import { createRouter, createWebHistory } from "vue-router";

const routes = [
  { path: "/", redirect: "/login" },
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/Login.vue"),
  },
  {
    path: "/register",
    name: "Register",
    component: () => import("../views/Register.vue"),
  },

  // 学生端
  {
    path: "/student",
    //共用布局
    component: () => import("../layouts/StudentLayout.vue"),
    children: [
      {
        path: "",
        name: "StudentHome",
        component: () => import("../views/student/Home.vue"),
      },
      {
        path: "articles",
        name: "ArticleList",
        component: () => import("../views/student/ArticleList.vue"),
      },
      {
        path: "articles/create",
        name: "ArticleCreate",
        component: () => import("../views/student/ArticleCreate.vue"),
      },
      {
        path: "articles/:id",
        name: "ArticleDetail",
        component: () => import("../views/student/ArticleDetail.vue"),
      },
      {
        path: "universities",
        name: "UniversityList",
        component: () => import("../views/student/UniversityList.vue"),
      },
      {
        path: "universities/:id",
        name: "UniversityDetail",
        component: () => import("../views/student/UniversityDetail.vue"),
      },
      {
        path: "score-match",
        name: "ScoreMatch",
        component: () => import("../views/student/ScoreMatch.vue"),
      },
      {
        path: "volunteer-predict",
        name: "VolunteerPredict",
        component: () => import("../views/student/VolunteerPredict.vue"),
      },
      {
        path: "discussions",
        name: "DiscussionList",
        component: () => import("../views/student/DiscussionList.vue"),
      },
      {
        path: "discussions/create",
        name: "DiscussionCreate",
        component: () => import("../views/student/DiscussionCreate.vue"),
      },
      {
        path: "discussions/:id",
        name: "DiscussionDetail",
        component: () => import("../views/student/DiscussionDetail.vue"),
      },
      {
        path: "study-plan",
        name: "StudyPlan",
        component: () => import("../views/student/StudyPlan.vue"),
      },
    ],
  },

  // 后台管理端
  {
    path: "/admin",
    //共用布局
    component: () => import("../layouts/AdminLayout.vue"),
    children: [
      {
        path: "",
        name: "Dashboard",
        component: () => import("../views/admin/Dashboard.vue"),
      },
      {
        path: "users",
        name: "UserList",
        component: () => import("../views/admin/UserList.vue"),
      },
      {
        path: "articles",
        name: "ArticleReview",
        component: () => import("../views/admin/ArticleReview.vue"),
      },
      {
        path: "universities",
        name: "UniversityManage",
        component: () => import("../views/admin/UniversityManage.vue"),
      },
      {
        path: "discussions",
        name: "DiscussionManage",
        component: () => import("../views/admin/DiscussionManage.vue"),
      },
    ],
  },
];

const router = createRouter({ history: createWebHistory(), routes });
// 路由守卫
// 在进入路由之前执行
// 如果是后台管理端，需要验证用户是否登录，登陆了但是不是1，就是学生
// 如果是学生端，不需要验证用户是否登录
// 如果用户登录，验证用户角色正确，继续执行路由跳转
router.beforeEach((to, from, next) => {
  const user = localStorage.getItem("user");
  //对login进行拦截
  if (user && (to.path === "/login" || to.path === "/register")) {
    const u = JSON.parse(user);
    return next(u.role === 1 ? "/admin" : "/student");
  }
  if (to.path.startsWith("/admin")) {
    if (!user) return next("/login");
    //反序列化拿到这个角色的类型
    const u = JSON.parse(user);
    if (u.role !== 1) return next("/student");
  }
  if (to.path.startsWith("/student")) {
    if (!user) return next("/login");
  }
  next();
});

export default router;
