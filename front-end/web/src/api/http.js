const BASE = '/api'

/** 区分网络错误与业务错误：仅网络错误才回退本地演示账号 */
export class RequestError extends Error {
  constructor(message, { network = false } = {}) {
    super(message)
    this.network = network
  }
}

function getToken() {
  return localStorage.getItem('pzc_token') || ''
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
    throw new RequestError('无法连接到服务器，请检查网关是否已启动', { network: true })
  }

  if (res.status === 401) {
    localStorage.removeItem('pzc_token')
    localStorage.removeItem('pzc_user')
    throw new RequestError('登录已过期，请重新登录')
  }

  // 网关尚未实现接口时会返回 HTML 404，视为接口未就绪以回退演示账号
  const contentType = res.headers.get('content-type') || ''
  if (!contentType.includes('application/json')) {
    throw new RequestError('认证接口尚未就绪', { network: true })
  }

  let json
  try {
    json = await res.json()
  } catch {
    throw new RequestError('认证接口尚未就绪', { network: true })
  }

  if (json.code !== 0) {
    throw new RequestError(json.message || '请求失败')
  }
  return json.data
}

export const http = {
  get: (path) => request(path),
  post: (path, body) => request(path, { method: 'POST', body: JSON.stringify(body ?? {}) }),
  put: (path, body) => request(path, { method: 'PUT', body: JSON.stringify(body ?? {}) }),
  delete: (path) => request(path, { method: 'DELETE' }),
}
