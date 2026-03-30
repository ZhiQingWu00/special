import axios from 'axios'
import { message } from 'ant-design-vue'
import router from '../router'

// 创建axios实例
const request = axios.create({
  // 请求超时时间
  timeout: 5000,
  // 设置baseURL，与api模块保持一致
  baseURL: 'http://localhost:8081'
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 添加token到请求头
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    // 直接返回响应数据
    return response.data
  },
  error => {
    console.error('响应错误:', error)
    
    // 处理不同的错误状态码
    if (error.response) {
      console.error('请求失败，状态码：', error.response.status)
      console.error('请求失败，响应数据：', error.response.data)
      
      switch (error.response.status) {
        case 401:
          // 未授权，跳转到登录页
          console.error('登录已过期，请重新登录')
          message.error('登录已过期，请重新登录')
          router.push('/login')
          break
        case 403:
          message.error('没有操作权限')
          break
        case 404:
          message.error('请求的资源不存在')
          break
        case 500:
          message.error('服务器内部错误')
          break
        default:
          message.error('请求失败：' + (error.response.data.message || error.message))
      }
    } else if (error.request) {
      console.error('网络请求超时，请检查网络连接')
      message.error('网络请求超时，请检查网络连接')
    } else {
      console.error('请求配置错误：', error.message)
      message.error('请求配置错误：' + error.message)
    }
    
    return Promise.reject(error)
  }
)

export default request
