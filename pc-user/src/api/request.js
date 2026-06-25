import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  withCredentials: true
})

request.interceptors.request.use(
  config => {
    console.log('==== 发送请求 ====')
    console.log('URL:', config.url)
    console.log('Method:', config.method)
    console.log('Data:', config.data)
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = token
    } else {
      // 默认使用user-1作为测试用户
      config.headers['Authorization'] = 'user-1'
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    console.log('响应数据:', response)
    const res = response.data
    console.log('解析后的响应数据:', res)
    if (res && res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    console.error('网络错误:', error)
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
