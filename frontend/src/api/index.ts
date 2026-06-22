import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 90000
})

// 请求拦截器
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      const path = window.location.pathname
      const requestUrl = error.config?.url ?? ''
      const isPublicPage = path === '/' || path === '/login' || path === '/register'
      const isPublicApi = requestUrl.includes('/assets/gallery')

      if (!isPublicPage && !isPublicApi) {
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

export default api

