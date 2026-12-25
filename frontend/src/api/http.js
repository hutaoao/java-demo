import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, clearAuth } from '../store/auth'

const http = axios.create({
  baseURL: '/api',
  timeout: 15000
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const res = response.data
    if (!res || typeof res !== 'object' || res.code === undefined) {
      const error = new Error('响应格式异常')
      error.code = -1
      ElMessage.error(error.message)
      return Promise.reject(error)
    }
    if (res.code === 0) {
      return res.data
    }
    if (res.code === 2001 || res.code === 2002) {
      clearAuth()
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }
    const error = new Error(res.message || '请求失败')
    error.code = res.code
    ElMessage.error(error.message)
    return Promise.reject(error)
  },
  (error) => {
    const message = error.response?.data?.message || error.message || '网络异常'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default http
