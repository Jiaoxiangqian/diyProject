import axios from 'axios'

// 创建 axios 实例
const request = axios.create({
  //baseURL: 'http://localhost:8080',  // 后端地址
  baseURL: '' ,  // 或者不设置 baseURL
  timeout: 10000,
})

// 请求拦截器：自动添加 token
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理错误
request.interceptors.response.use(
  (response) => {
    // 后端统一返回格式：{ code, message, data }
    const res = response.data
    if (res.code === 200) {
      return res.data  // 直接返回 data 部分
    } else {
      // 业务错误（如 400）
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  (error) => {
    // HTTP 错误（如 401、500）
    if (error.response?.status === 401) {
      // Token 过期或无效，跳转登录
      localStorage.removeItem('token')
      // 可以加一个跳转逻辑
    }
    return Promise.reject(error)
  }
)

export default request