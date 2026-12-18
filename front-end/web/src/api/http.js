const BASE = '/api'

export const TOKEN_KEY = 'pzc_token'
export const USER_KEY = 'pzc_user'
export const EXPIRES_KEY = 'pzc_token_expires'

/**
 * status: HTTP 状态码；code: 后端业务码；network: 服务不可达（仅用于错误提示区分）
 */
export class RequestError extends Error {
  constructor(message, { status = 0, code = 0, network = false } = {}) {
    super(message)
    this.status = status
    this.code = code
    this.network = network
  }
}

export function clearLocalSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(EXPIRES_KEY)
}

function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export async function request(path, options = {}) {
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {}),
  }
  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}`

  let res
  try {
    res = await fetch(`${BASE}${path}`, { ...options, headers })
  } catch {
    throw new RequestError('无法连接到服务器，请检查后端服务是否已启动', { network: true })
  }

  const contentType = res.headers.get('content-type') || ''
  const isJson = contentType.includes('application/json')
  let json = null
  if (isJson) {
    try {
      json = await res.json()
    } catch {
      json = null
    }
  }

  // 401：Token 缺失/过期，后端返回 R.fail(401, message)，需保留后端消息
  if (res.status === 401) {
    clearLocalSession()
    // 通知 Pinia 同步响应式状态，避免 localStorage 已清但界面仍显示已登录
    if (typeof window !== 'undefined') {
      window.dispatchEvent(new CustomEvent('pzc:unauthorized'))
    }
    throw new RequestError(json?.message || '登录已过期，请重新登录', { status: 401, code: json?.code || 401 })
  }

  // 非 JSON（网关未配路由时返回 HTML 404）：视为服务不可用
  if (!isJson || json === null) {
    throw new RequestError(`服务暂不可用（HTTP ${res.status}），请检查网关与后端服务`, {
      status: res.status,
      network: true,
    })
  }

  if (json.code !== 0) {
    throw new RequestError(json.message || '请求失败', { status: res.status, code: json.code })
  }
  return json.data
}

export const http = {
  get: (path) => request(path),
  post: (path, body) => request(path, { method: 'POST', body: JSON.stringify(body ?? {}) }),
  put: (path, body) => request(path, { method: 'PUT', body: JSON.stringify(body ?? {}) }),
  delete: (path) => request(path, { method: 'DELETE' }),
}
