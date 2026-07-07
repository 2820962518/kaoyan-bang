import axios from "axios";

const api = axios.create({ baseURL: "/api", timeout: 10000 });

// ================== 认证 ==================
export const login = (username, password) =>
  api.post("/auth/login", { username, password });
//data传参--可变性
export const register = (data) => api.post("/auth/register", data);

// ================== 文章 ==================
//默认第0页,每页10条
export const getArticles = (page = 0, size = 10) =>
  api.get("/articles", { params: { page, size } });
// 查看文章详细内容
export const getArticle = (id) => api.get(`/articles/${id}`);
//发布新文章
export const createArticle = (data) => api.post("/articles", data);
// 获取文章评论
export const getArticleComments = (id) => api.get(`/articles/${id}/comments`);
//发表评论
export const addArticleComment = (id, data) =>
  api.post(`/articles/${id}/comments`, data);

// ================== 院校 ==================
// 获取全国所有考研院校列表
export const getUniversities = () => api.get("/universities");
// 查看某一所院校的信息
export const getUniversity = (id) => api.get(`/universities/${id}`);
//搜索院校
// params，get请求用于拼接字符串
export const searchUniversities = (keyword) =>
  api.get("/universities/search", { params: { keyword } });
// 获取该院校的所有专业
export const getMajors = (uniId) => api.get(`/universities/${uniId}/majors`);
// 该专业的历年分数线
export const getScores = (uniId, majorId) =>
  api.get(`/universities/${uniId}/scores`, { params: { majorId } });
//ai匹配分数推荐院校
export const matchScore = (data) => api.post("/universities/score-match", data);

// ================== 讨论 ==================
//获取列表
export const getDiscussions = (page = 0, size = 10) =>
  api.get("/discussions", { params: { page, size } });
//某个帖子的详情
export const getDiscussion = (id) => api.get(`/discussions/${id}`);
//发布新帖子
export const createDiscussion = (data) => api.post("/discussions", data);
//获取回复
export const getDiscussionReplies = (id) =>
  api.get(`/discussions/${id}/replies`);
//添加评论，回复
export const addDiscussionReply = (id, data) =>
  api.post(`/discussions/${id}/replies`, data);

// ================== 互动 ==================
//点赞/取消点赞--一个接口
export const toggleLike = (data) => api.post("/like/toggle", data);
// 判断是否点赞
export const checkLike = (userId, targetType, targetId) =>
  api.get("/like/check", { params: { userId, targetType, targetId } });
// 收藏/取消收藏--一个接口
export const toggleFavorite = (data) => api.post("/favorite/toggle", data);
//查看所有收藏列表
export const getFavorites = (userId) =>
  api.get("/favorites", { params: { userId } });

// ================== 管理员 ==================
// 所有用户列表
export const adminGetUsers = (page = 0, size = 10) =>
  api.get("/admin/users", { params: { page, size } });
// 修改
export const adminUpdateUser = (id, data) =>
  api.put(`/admin/users/${id}`, data);
// 修改状态
export const adminUpdateUserStatus = (id, status) =>
  api.put(`/admin/users/${id}/status`, { status });
// 查看所有文章
export const adminGetArticles = (page = 0, size = 10) =>
  api.get("/admin/articles", { params: { page, size } });
// 审核文章
export const adminReviewArticle = (id, data) =>
  api.put(`/admin/articles/${id}/review`, data);
//新增院校
export const adminAddUniversity = (data) =>
  api.post("/admin/universities", data);
//修改院校信息
export const adminUpdateUniversity = (id, data) =>
  api.put(`/admin/universities/${id}`, data);
//删除院校
export const adminDeleteUniversity = (id) =>
  api.delete(`/admin/universities/${id}`);
// 添加专业
export const adminAddMajor = (uniId, data) =>
  api.post(`/admin/universities/${uniId}/majors`, data);
// 删除专业
export const adminDeleteMajor = (id) => api.delete(`/admin/majors/${id}`);
// 添加分数线
export const adminAddScore = (uniId, data) =>
  api.post(`/admin/universities/${uniId}/scores`, data);
// 删除分数线
export const adminDeleteScore = (id) => api.delete(`/admin/scores/${id}`);
//隐藏帖子
export const adminHideDiscussion = (id) =>
  api.put(`/admin/discussions/${id}/hide`);

//智能预测
// ================== 志愿预测 ==================
export const volunteerPredict = (data) => api.post("/volunteer-predict", data);
