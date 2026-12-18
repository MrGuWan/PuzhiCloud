import { http } from './http'

/**
 * 后端认证契约（base-service /api/auth）：
 *   POST /login      { account, password }                             -> UserVo（含 token/tokenType/expiresIn）
 *   POST /login-sms  { phone, code }                                   -> UserVo（含 token）
 *   POST /sms-code   { phone }                                         -> null
 *   POST /register   { username, phone, password, realName, roleCode } -> UserVo（含 token）
 *   GET  /me           Bearer token                                    -> UserVo（不含 token，含 roles/activeRoleId）
 *   POST /switch-role  Bearer token { roleCode }                       -> UserVo（含新 token，切换当前生效角色）
 *   POST /logout       Bearer token                                    -> null
 * 响应统一为 R：{ code, message, data }，code=0 表示成功。
 *
 * 所有请求严格走后端真实接口；后端不可达或业务失败时直接抛错，
 * 不做任何本地降级，由页面展示后端返回的错误信息。
 */

export function login(account, password) {
  return http.post('/auth/login', { account, password })
}

/** 发送注册/登录验证码（阿里云号码认证服务生成并校验） */
export function sendSmsCode(phone) {
  return http.post('/auth/sms-code', { phone })
}

/** 短信验证码登录 */
export function loginBySms(phone, code) {
  return http.post('/auth/login-sms', { phone, code })
}

export function register(payload) {
  return http.post('/auth/register', {
    username: String(payload.username || '').trim(),
    phone: String(payload.phone || '').trim(),
    password: payload.password,
    realName: String(payload.realName || '').trim(),
    roleCode: payload.roleCode,
  })
}

export function fetchProfile() {
  return http.get('/auth/me')
}

/** 切换当前生效角色：返回含新 token 的 UserVo */
export function switchRole(roleCode) {
  return http.post('/auth/switch-role', { roleCode })
}

export async function logoutRequest() {
  // 后端 JWT 无状态，登出为预留扩展点；失败也不影响本地清除
  try {
    await http.post('/auth/logout')
  } catch {
    /* ignore */
  }
}
