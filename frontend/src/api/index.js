import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const authAPI = {
  login: data => api.post('/auth/login', data),
  register: data => api.post('/auth/register', data)
}

export const categoryAPI = {
  getAll: () => api.get('/categories'),
  create: data => api.post('/categories', data),
  update: (id, data) => api.put(`/categories/${id}`, data),
  delete: id => api.delete(`/categories/${id}`)
}

export const productAPI = {
  getAll: () => api.get('/products'),
  getActive: () => api.get('/products/active'),
  getByCategory: id => api.get(`/products/category/${id}`),
  search: keyword => api.get('/products/search', { params: { keyword } }),
  create: data => api.post('/products', data),
  update: (id, data) => api.put(`/products/${id}`, data),
  delete: id => api.delete(`/products/${id}`)
}

export const bundleAPI = {
  getAll: () => api.get('/bundles'),
  getActive: () => api.get('/bundles/active'),
  getById: id => api.get(`/bundles/${id}`),
  create: data => api.post('/bundles', data),
  update: (id, data) => api.put(`/bundles/${id}`, data),
  delete: id => api.delete(`/bundles/${id}`),
  recordView: id => api.post(`/bundles/${id}/view`),
  recordCart: id => api.post(`/bundles/${id}/cart`),
  recordPurchase: (id, amount) => api.post(`/bundles/${id}/purchase`, null, { params: { amount } })
}

export const rulesAPI = {
  getRules: (minSupport, minConfidence) => api.get('/rules', { params: { minSupport, minConfidence } }),
  getTopRules: () => api.get('/rules/top'),
  getRecommendations: (productId, topN) => api.get(`/rules/recommend/${productId}`, { params: { topN } })
}

export const analyticsAPI = {
  getBundleAnalytics: () => api.get('/analytics/bundles'),
  getTopPerforming: (topN) => api.get('/analytics/bundles/top', { params: { topN } }),
  getBundleById: id => api.get(`/analytics/bundles/${id}`)
}
