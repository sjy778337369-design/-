import axios from 'axios'
import { getToken } from '@/utils/cookieData.js';

// 创建axios实例
const service = axios.create({
  baseURL: 'http://localhost:8088/', // 后端接口地址
  timeout: 5000
})

// 请求拦截器
service.interceptors.request.use(config => {
  // 可在此处添加token等请求头
  if (getToken()) {
    config.headers.satoken = getToken() // 让每个请求携带satoken
  }
  return config
})

// 响应拦截器
service.interceptors.response.use(
  response => response.data,
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 导出实例
export default service