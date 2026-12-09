import { getCache, removeCache } from '@/utils/cache.js'

// 统一对接自研企业级 Spring Boot 后端（本地联调/容器部署地址）
const baseURL = process.env.NODE_ENV === 'production'
  ? 'https://api.your-domain.com'
  : 'http://127.0.0.1:8080'

const request = (method, url, data = {}) => {
  const token = getCache('ACCESS_TOKEN')
  const headers = {
    'Accept': 'application/json',
    'Content-Type': 'application/json'
  }
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  return new Promise((resolve, reject) => {
    uni.request({
      url: baseURL + url,
      data,
      header: headers,
      method,
      success: (response) => {
        const res = response.data
        if (res && res.code === 200) {
          resolve(res.data)
        } else if (res && res.code === 401) {
          removeCache('ACCESS_TOKEN')
          uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          setTimeout(() => uni.navigateTo({ url: '/pages/login/index' }), 1200)
          reject(res)
        } else {
          const msg = (res && res.message) ? res.message : '请求失败'
          uni.showToast({ title: msg, icon: 'none' })
          reject(res)
        }
      },
      fail: (error) => {
        uni.showToast({ title: '网络连接异常', icon: 'none' })
        reject(error)
      }
    })
  })
}

export default {
  baseURL,
  get: (url, data) => request('GET', url, data),
  post: (url, data) => request('POST', url, data),
  put: (url, data) => request('PUT', url, data),
  delete: (url, data) => request('DELETE', url, data)
}
