import axios from 'axios'
import { showToast } from 'vant'

/**
 * axios 封装。
 * <p>
 * 后端所有接口统一返回 { code, message, data }，这里在响应拦截器里拆包：
 * 成功直接把 data 交给页面，失败统一弹提示并 reject，页面就不用每次都判断 code。
 * <p>
 * 身份认证：登录模块（胡欣怡）的拦截器要求所有 /api/** 请求带
 * Authorization: Bearer <token>，没有 token 直接返回 401。
 * 前端还没有登录页，所以这里在发请求前自动用演示账号换一次 token；
 * 登录页做好后把 ensureToken / doLogin 删掉、改成读登录页存下的 token 即可。
 * 演示账号：buyer01（买家）、admin（管理员），密码统一 123456。
 */
const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

/** 演示账号密码，初始化脚本里所有账号都是这个密码 */
const DEMO_PASSWORD = '123456'
/** 没指定账号时默认用买家身份 */
const DEFAULT_ACCOUNT = 'buyer01'

/** 当前演示账号名（存在 localStorage，切换账号时改这个） */
export function currentAccount() {
  return localStorage.getItem('loginUser') || DEFAULT_ACCOUNT
}

/** 切换演示账号：清掉旧 token，下次请求会自动重新登录 */
export function switchAccount(username) {
  localStorage.setItem('loginUser', username)
  localStorage.removeItem('token')
}

/** 登录换 token，并把用户信息写进 localStorage（页面用它判断是不是管理员） */
async function doLogin(username) {
  const res = await axios.post('/api/auth/login', { username, password: DEMO_PASSWORD })
  const body = res.data
  if (!body || body.code !== 200 || !body.data) {
    throw new Error((body && body.message) || '登录失败')
  }
  const data = body.data
  localStorage.setItem('token', data.token)
  localStorage.setItem('userId', String(data.user.id))
  localStorage.setItem('role', String(data.user.role))
  localStorage.setItem('nickname', data.user.nickname || data.user.username)
  return data
}

let loginTask = null

/** 保证本地有 token：没有就登录一次，并发请求共用同一个登录任务 */
export function ensureToken(force = false) {
  if (!force && localStorage.getItem('token')) return Promise.resolve()
  if (!loginTask) {
    loginTask = doLogin(currentAccount()).finally(() => {
      loginTask = null
    })
  }
  return loginTask
}

http.interceptors.request.use(async (config) => {
  if (!config.noAuth) {
    await ensureToken()
    const token = localStorage.getItem('token')
    if (token) config.headers.Authorization = `Bearer ${token}`
  }
  // 首页 / 购物车模块暂时还认这个头，保留兼容
  config.headers['X-User-Id'] = localStorage.getItem('userId') || '2'
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.code === 200) {
      return body.data
    }
    const message = (body && body.message) || '请求失败'
    showToast(message)
    return Promise.reject(new Error(message))
  },
  async (error) => {
    const config = error.config || {}
    const status = error.response && error.response.status
    // token 过期 / 后端换了密钥：重新登录一次并重试，只重试一次
    if (status === 401 && !config.__retried) {
      config.__retried = true
      localStorage.removeItem('token')
      try {
        await ensureToken(true)
        return http(config)
      } catch (e) {
        showToast('演示账号登录失败，请确认后端已启动')
      }
    }
    const message = error.response
      ? `请求失败（${error.response.status}）`
      : '网络异常，请确认后端已启动（8080 端口）'
    showToast(message)
    return Promise.reject(error)
  }
)

export default http
