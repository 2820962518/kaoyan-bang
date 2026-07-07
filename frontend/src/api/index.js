import axios from 'axios'

const api = axios.create({ baseURL: '/api', timeout: 10000 })

// ================== 认证 ==================
export const login = (username, password) => api.post('/auth/login', { username, password })
export const register = (data) => api.post('/auth/register', data)

// ================== 文章 ==================
export const getArticles = (page = 0, size = 10) => api.get('/articles', { params: { page, size } })
export const getArticle = (id) => api.get(`/articles/${id}`)
export const createArticle = (data) => api.post('/articles', data)
export const getArticleComments = (id) => api.get(`/articles/${id}/comments`)
export const addArticleComment = (id, data) => api.post(`/articles/${id}/comments`, data)

// ================== 院校 ==================
export const getUniversities = () => api.get('/universities')
export const getUniversity = (id) => api.get(`/universities/${id}`)
export const searchUniversities = (keyword) => api.get('/universities/search', { params: { keyword } })
export const getMajors = (uniId) => api.get(`/universities/${uniId}/majors`)
export const getScores = (uniId, majorId) => api.get(`/universities/${uniId}/scores`, { params: { majorId } })
export const matchScore = (data) => api.post('/universities/score-match', data)

// ================== 讨论 ==================
export const getDiscussions = (page = 0, size = 10) => api.get('/discussions', { params: { page, size } })
export const getDiscussion = (id) => api.get(`/discussions/${id}`)
export const createDiscussion = (data) => api.post('/discussions', data)
export const getDiscussionReplies = (id) => api.get(`/discussions/${id}/replies`)
export const addDiscussionReply = (id, data) => api.post(`/discussions/${id}/replies`, data)

// ================== 互动 ==================
export const toggleLike = (data) => api.post('/like/toggle', data)
export const checkLike = (userId, targetType, targetId) =>
  api.get('/like/check', { params: { userId, targetType, targetId } })
export const toggleFavorite = (data) => api.post('/favorite/toggle', data)
export const getFavorites = (userId) => api.get('/favorites', { params: { userId } })

// ================== 管理员 ==================
export const adminGetUsers = (page = 0, size = 10) => api.get('/admin/users', { params: { page, size } })
export const adminUpdateUser = (id, data) => api.put(`/admin/users/${id}`, data)
export const adminUpdateUserStatus = (id, status) => api.put(`/admin/users/${id}/status`, { status })

export const adminGetArticles = (page = 0, size = 10) => api.get('/admin/articles', { params: { page, size } })
export const adminReviewArticle = (id, data) => api.put(`/admin/articles/${id}/review`, data)

export const adminAddUniversity = (data) => api.post('/admin/universities', data)
export const adminUpdateUniversity = (id, data) => api.put(`/admin/universities/${id}`, data)
export const adminDeleteUniversity = (id) => api.delete(`/admin/universities/${id}`)
export const adminAddMajor = (uniId, data) => api.post(`/admin/universities/${uniId}/majors`, data)
export const adminDeleteMajor = (id) => api.delete(`/admin/majors/${id}`)
export const adminAddScore = (uniId, data) => api.post(`/admin/universities/${uniId}/scores`, data)
export const adminDeleteScore = (id) => api.delete(`/admin/scores/${id}`)
export const adminHideDiscussion = (id) => api.put(`/admin/discussions/${id}/hide`)

// ================== 志愿预测 ==================
export const volunteerPredict = (data) => api.post('/volunteer-predict', data)
