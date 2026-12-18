import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { fetchProfile, login as loginRequest, loginBySms as loginBySmsRequest, sendSmsCode as sendSmsCodeRequest, switchRole as switchRoleRequest, logoutRequest, register as registerRequest } from '../api/auth'
import { findRole } from '../config/roles'
import { TOKEN_KEY, USER_KEY, EXPIRES_KEY, clearLocalSession } from '../api/http'

function readProfile() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

/** 令牌剩余有效期（秒）；无 expiresIn 时按 2 小时兜底 */
function expiresAtOf(data) {
  const seconds = Number(data?.expiresIn || 7200)
  return Date.now() + seconds * 1000
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const profile = ref(readProfile())
  const expiresAt = ref(Number(localStorage.getItem(EXPIRES_KEY) || 0))
  const restoring = ref(false)
  const restored = ref(false)

  const isLogin = computed(() => {
    if (!token.value) return false
    return !expiresAt.value || Date.now() < expiresAt.value
  })
  const roleCode = computed(() => profile.value?.roleCode || '')
  const roleName = computed(() => profile.value?.roleName || findRole(roleCode.value)?.name || '')
  const activeRoleId = computed(() => profile.value?.activeRoleId ?? profile.value?.roleId ?? null)
  /** 当前账号拥有的全部角色；空数组表示后端未返回（兼容旧数据） */
  const roles = computed(() => profile.value?.roles || [])
  const realName = computed(() => profile.value?.realName || profile.value?.username || '')
  const username = computed(() => profile.value?.username || profile.value?.account || '')

  function persist(data) {
    token.value = data.token || token.value
    profile.value = data
    expiresAt.value = expiresAtOf(data)
    localStorage.setItem(TOKEN_KEY, token.value)
    localStorage.setItem(USER_KEY, JSON.stringify(data))
    localStorage.setItem(EXPIRES_KEY, String(expiresAt.value))
    restored.value = true
  }

  function clearLocal() {
    token.value = ''
    profile.value = null
    expiresAt.value = 0
    restored.value = false
    clearLocalSession()
  }

  async function login(account, password) {
    const data = await loginRequest(account, password)
    persist(data)
    return data
  }

  /** 发送短信验证码（注册与登录共用） */
  async function sendSmsCode(phone) {
    return sendSmsCodeRequest(phone)
  }

  /** 短信验证码登录 */
  async function loginBySms(phone, code) {
    const data = await loginBySmsRequest(phone, code)
    persist(data)
    return data
  }

  async function register(payload) {
    const data = await registerRequest(payload)
    persist(data)
    return data
  }

  /** 切换当前生效角色：用后端返回的新 token 覆盖本地会话 */
  async function switchRole(roleCode) {
    const data = await switchRoleRequest(roleCode)
    persist(data)
    return data
  }

  /** 刷新/首次进入时用 Bearer token 调用 /me 恢复并校验会话 */
  async function restore() {
    if (restored.value || !token.value) return isLogin.value
    if (!isLogin.value) {
      clearLocal()
      return false
    }

    restoring.value = true
    try {
      const data = await fetchProfile()
      persist(data)
      return true
    } catch (err) {
      // 会话校验失败（401/token 失效）则清除本地会话，跳转登录页重新登录
      clearLocal()
      return false
    } finally {
      restoring.value = false
      restored.value = true
    }
  }

  async function logout() {
    try {
      await logoutRequest()
    } finally {
      clearLocal()
    }
  }

  // http 层在收到 401 时清除 localStorage，这里同步清空 store 响应式状态
  if (typeof window !== 'undefined') {
    window.addEventListener('pzc:unauthorized', clearLocal)
  }

  return {
    token,
    profile,
    expiresAt,
    restoring,
    restored,
    isLogin,
    roleCode,
    roleName,
    activeRoleId,
    roles,
    realName,
    username,
    login,
    loginBySms,
    sendSmsCode,
    switchRole,
    register,
    restore,
    logout,
    clearLocal,
  }
})
