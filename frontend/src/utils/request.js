import axios from 'axios'
import store from '@/store'
import { getToken } from '@/utils/auth'
import { Toast } from 'vant'

// 创建axios实例
const service = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 如果响应码不是200，说明有错误
    if (res.code !== 200) {
      Toast.fail(res.message || '请求失败')
      
      // 401: Token过期或未登录
      if (res.code === 401) {
        store.dispatch('logout')
        window.location.href = '/login'
      }
      
      return Promise.reject(new Error(res.message || 'Error'))
    } else {
      return res
    }
  },
  error => {
    console.error('Response error:', error)
    
    let message = '网络错误'
    if (error.response) {
      message = error.response.data?.message || '服务器错误'
    } else if (error.request) {
      message = '网络连接失败'
    }
    
    Toast.fail(message)
    return Promise.reject(error)
  }
)

export default service