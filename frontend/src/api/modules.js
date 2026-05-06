import api from './index'

// Auth APIs
export const authApi = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data)
}

// User APIs
export const userApi = {
  getProfile: () => api.get('/user/profile'),
  updateProfile: (data) => api.put('/user/profile', data),
  changePassword: (data) => api.post('/user/change-password', data),
  getList: (params) => api.get('/user/list', { params }),
  getById: (id) => api.get(`/user/${id}`),
  update: (id, data) => api.put(`/user/${id}`, data),
  delete: (id) => api.delete(`/user/${id}`)
}

// Category APIs
export const categoryApi = {
  getAll: () => api.get('/category/all'),
  getList: (params) => api.get('/category/list', { params }),
  getById: (id) => api.get(`/category/${id}`),
  create: (data) => api.post('/category', data),
  update: (id, data) => api.put(`/category/${id}`, data),
  delete: (id) => api.delete(`/category/${id}`)
}

// Book APIs
export const bookApi = {
  getList: (params) => api.get('/book/list', { params }),
  getById: (id) => api.get(`/book/${id}`),
  create: (data) => api.post('/book', data),
  update: (id, data) => api.put(`/book/${id}`, data),
  delete: (id) => api.delete(`/book/${id}`)
}

// Borrow APIs
export const borrowApi = {
  getList: (params) => api.get('/borrow/list', { params }),
  getMyBorrows: (params) => api.get('/borrow/my', { params }),
  getById: (id) => api.get(`/borrow/${id}`),
  request: (data) => api.post('/borrow/request', data),
  approve: (id) => api.post(`/borrow/${id}/approve`),
  reject: (id, data) => api.post(`/borrow/${id}/reject`, data),
  return: (id) => api.post(`/borrow/${id}/return`)
}

// Dashboard APIs
export const dashboardApi = {
  getStats: () => api.get('/dashboard/stats'),
  getRecentBorrows: () => api.get('/dashboard/recent-borrows')
}
