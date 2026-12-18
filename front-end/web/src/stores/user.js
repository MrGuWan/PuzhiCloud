import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { login as loginRequest } from '../api/auth'

const TOKEN_KEY = 'pzc_token'
const USER_KEY = 'pzc_user'

function readProfile() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const profile = ref(readProfile())

  const isLogin = computed(() => !!token.value)
  const roleCode = computed(() => profile.value?.roleCode || '')
  const realName = computed(() => profile.value?.realName || profile.value?.account || '')

  function persist(data) {
    token.value = data.token || token.value
    profile.value = data
    localStorage.setItem(TOKEN_KEY, token.value)
    localStorage.setItem(USER_KEY, JSON.stringify(data))
  }

  async function login(account, password) {
    const data = await loginRequest(account, password)
    persist(data)
    return data
  }

  function logout() {
    token.value = ''
    profile.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return { token, profile, isLogin, roleCode, realName, login, logout }
})
