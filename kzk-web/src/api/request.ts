/**
 * 文件作用：统一管理 KZK 前端 HTTP 请求。
 *
 * 请求流程：
 * 1. 所有业务 API 使用 /api 前缀，由 Vite 代理到 Spring Boot。
 * 2. 本地 dev 模式从 localStorage 读取演示 Token，并放入 Authorization。
 * 3. 后端统一返回 ApiResult，响应拦截器保留完整业务响应对象，
 *    这样页面统一通过 result.data 读取业务数据。
 * 4. 401 表示未认证；登录接口自身失败时不再次跳转，避免登录重定向循环。
 *
 * 注意：kzk_dev_token 仅是本地开发演示凭证，正式环境必须替换为公司 SSO
 * 完成后的 KZK 自身认证会话，不可将固定演示 Token 部署到生产。
 */
import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
  // 本地开发后端如使用 Session Cookie，可启用 withCredentials。
  // 当前演示版本使用 Authorization Bearer Token，因此不依赖 Cookie。
  withCredentials: false
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('kzk_dev_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  // 保留 ApiResult 完整结构：{ code, message, data }
  (response) => response.data,
  (error) => {
    const status = error.response?.status
    const requestUrl = String(error.config?.url ?? '')
    const isDevLoginRequest = requestUrl.includes('/dev/login')

    // 登录接口失败时只把错误交给登录页展示，不触发再次跳转。
    if (status === 401 && !isDevLoginRequest) {
      localStorage.removeItem('kzk_dev_token')
      if (window.location.pathname !== '/dev-login') {
        window.location.replace('/dev-login')
      }
    }
    return Promise.reject(error)
  }
)

export default request
