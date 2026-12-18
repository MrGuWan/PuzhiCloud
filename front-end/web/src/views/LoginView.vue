<template>
  <div class="login-page">
    <!-- 左侧品牌展示 -->
    <section class="brand">
      <div class="brand-bg" aria-hidden="true">
        <svg viewBox="0 0 520 720" preserveAspectRatio="xMidYMid slice">
          <defs>
            <linearGradient id="ridge" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stop-color="#ffffff" stop-opacity="0.16" />
              <stop offset="100%" stop-color="#ffffff" stop-opacity="0" />
            </linearGradient>
          </defs>
          <path d="M0 470 Q120 330 230 440 T520 360 V720 H0Z" fill="url(#ridge)" />
          <path d="M0 560 Q140 420 270 520 T520 450 V720 H0Z" fill="#ffffff" fill-opacity="0.07" />
          <circle cx="392" cy="150" r="64" fill="#ffffff" fill-opacity="0.06" />
          <circle cx="392" cy="150" r="96" fill="none" stroke="#ffffff" stroke-opacity="0.12" />
        </svg>
      </div>

      <div class="brand-content">
        <div class="logo">
          <span class="logo-mark">芝</span>
          <div>
            <div class="logo-name">埔芝云</div>
            <div class="logo-en">PUZHI CLOUD</div>
          </div>
        </div>

        <div class="brand-text">
          <h1>丰顺埔寨镇<br />灵芝产业服务平台</h1>
          <p class="brand-sub">以数字化链接种植、加工、流通与服务，让每一株灵芝都有迹可循</p>
          <div class="features">
            <div class="feature"><span>01</span><b>数字种植</b><small>基地档案 · 农事记录</small></div>
            <div class="feature"><span>02</span><b>一码溯源</b><small>全程留痕 · 可信查询</small></div>
            <div class="feature"><span>03</span><b>产销协同</b><small>供需对接 · 行情助农</small></div>
          </div>
        </div>

        <p class="brand-footer">丰顺县埔寨镇 · 灵芝产业数字化示范项目</p>
      </div>
    </section>

    <!-- 右侧表单 -->
    <section class="form-side">
      <div class="mobile-logo">
        <span class="logo-mark">芝</span>
        <b>埔芝云</b>
      </div>

      <div class="form-card">
        <el-tabs v-model="activeTab" class="auth-tabs">
          <el-tab-pane label="登录" name="login">
            <h2>欢迎回来</h2>
            <p class="form-tip">登录埔芝云，进入您的角色工作台</p>

            <el-radio-group v-model="loginMode" class="login-mode" size="small">
              <el-radio-button value="password">密码登录</el-radio-button>
              <el-radio-button value="sms">短信登录</el-radio-button>
            </el-radio-group>

            <el-form v-if="loginMode === 'password'" ref="loginRef" :model="loginForm" :rules="loginRules" label-position="top" @submit.prevent="handleLogin">
              <el-form-item label="账号" prop="account">
                <el-input
                  v-model="loginForm.account"
                  size="large"
                  placeholder="请输入用户名 / 手机号"
                  clearable
                  autocomplete="username"
                >
                  <template #prefix><el-icon><User /></el-icon></template>
                </el-input>
              </el-form-item>

              <el-form-item label="密码" prop="password">
                <el-input
                  v-model="loginForm.password"
                  size="large"
                  type="password"
                  placeholder="请输入密码"
                  show-password
                  autocomplete="current-password"
                  @keyup.enter="handleLogin"
                >
                  <template #prefix><el-icon><Lock /></el-icon></template>
                </el-input>
              </el-form-item>

              <div class="form-row">
                <el-checkbox v-model="loginForm.remember">记住账号</el-checkbox>
                <el-button link type="primary" @click="forgotTip">忘记密码？</el-button>
              </div>

              <el-button class="submit-btn" type="primary" size="large" :loading="loading" @click="handleLogin">
                登 录
              </el-button>
            </el-form>

            <el-form v-else ref="smsLoginRef" :model="smsLoginForm" :rules="smsLoginRules" label-position="top" @submit.prevent="handleSmsLogin">
              <el-form-item label="手机号" prop="phone">
                <el-input
                  v-model="smsLoginForm.phone"
                  size="large"
                  placeholder="请输入注册手机号"
                  maxlength="11"
                  clearable
                >
                  <template #prefix><el-icon><Iphone /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="验证码" prop="code">
                <el-input
                  v-model="smsLoginForm.code"
                  size="large"
                  placeholder="请输入短信验证码"
                  maxlength="6"
                  @keyup.enter="handleSmsLogin"
                >
                  <template #prefix><el-icon><Message /></el-icon></template>
                  <template #append>
                    <el-button :disabled="smsSending || countdown > 0" :loading="smsSending" @click="handleSendSmsCode">
                      {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
                    </el-button>
                  </template>
                </el-input>
              </el-form-item>
              <el-button class="submit-btn" type="primary" size="large" :loading="loading" @click="handleSmsLogin">
                登 录
              </el-button>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <h2>加入埔芝云</h2>
            <p class="form-tip">注册后即可进入对应角色工作台</p>

            <el-form ref="registerRef" :model="registerForm" :rules="registerRules" label-position="top" @submit.prevent="handleRegister">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="registerForm.username" placeholder="用于登录的唯一账号" clearable>
                  <template #prefix><el-icon><User /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="registerForm.phone" placeholder="11 位手机号" maxlength="11" clearable>
                  <template #prefix><el-icon><Iphone /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="真实姓名" prop="realName">
                <el-input v-model="registerForm.realName" placeholder="选填" clearable />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="registerForm.password" type="password" placeholder="至少 6 位" show-password>
                  <template #prefix><el-icon><Lock /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="registerForm.confirmPassword" type="password" placeholder="再次输入密码" show-password>
                  <template #prefix><el-icon><Lock /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="注册角色" prop="roleCode">
                <el-select v-model="registerForm.roleCode" placeholder="请选择角色" style="width: 100%">
                  <el-option
                    v-for="code in REGISTER_ROLES"
                    :key="code"
                    :label="findRole(code)?.name || code"
                    :value="code"
                  />
                </el-select>
              </el-form-item>

              <el-button class="submit-btn" type="primary" size="large" :loading="loading" @click="handleRegister">
                注册并登录
              </el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>

      <p class="form-footer">© 2026 埔芝云 · 丰顺埔寨镇灵芝产业服务平台</p>

      <!-- 一个账号拥有多个角色时，登录后选择本次进入的身份 -->
      <el-dialog
        v-model="roleDialogVisible"
        title="选择进入的身份"
        width="400px"
        :show-close="false"
        :close-on-click-modal="false"
        :close-on-press-escape="false"
      >
        <p class="role-dialog-tip">检测到当前账号拥有多个角色，请选择本次进入的身份。</p>
        <el-radio-group v-model="selectedRoleCode" class="role-dialog-list">
          <el-radio
            v-for="item in roleOptions"
            :key="item.roleCode"
            :value="item.roleCode"
            border
          >
            {{ item.roleName || findRole(item.roleCode)?.name || item.roleCode }}
          </el-radio>
        </el-radio-group>
        <template #footer>
          <el-button type="primary" :loading="switchingRole" @click="handleConfirmRole">
            进入工作台
          </el-button>
        </template>
      </el-dialog>
    </section>
  </div>
</template>

<script setup>
import { onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Iphone, Lock, Message, User } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { REGISTER_ROLES, findRole } from '../config/roles'

const loginRef = ref()
const smsLoginRef = ref()
const registerRef = ref()
const activeTab = ref('login')
const loginMode = ref('password')
const loading = ref(false)
const smsSending = ref(false)
const countdown = ref(0)
let countdownTimer = null

// 多角色选择：登录/注册成功后，若拥有多个角色则弹窗选择进入身份
const roleDialogVisible = ref(false)
const roleOptions = ref([])
const selectedRoleCode = ref('')
const switchingRole = ref(false)
let pendingAuth = null
const router = useRouter()
const route = useRoute()
const user = useUserStore()

const ACCOUNT_KEY = 'pzc_last_account'
const loginForm = reactive({
  account: localStorage.getItem(ACCOUNT_KEY) || '',
  password: '',
  remember: !!localStorage.getItem(ACCOUNT_KEY),
})
const smsLoginForm = reactive({
  phone: '',
  code: '',
})
const registerForm = reactive({
  username: '',
  phone: '',
  realName: '',
  password: '',
  confirmPassword: '',
  roleCode: 'FARMER',
})

const loginRules = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' },
  ],
}
const smsLoginRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入 11 位手机号', trigger: 'blur' },
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码为 6 位数字', trigger: 'blur' },
  ],
}
const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '请输入 11 位手机号', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== registerForm.password) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur',
    },
  ],
  roleCode: [{ required: true, message: '请选择角色', trigger: 'change' }],
}

function finishAuth(data, successText) {
  if (loginForm.remember) localStorage.setItem(ACCOUNT_KEY, data.username || loginForm.account)
  else localStorage.removeItem(ACCOUNT_KEY)
  ElMessage.success(`${successText}，${data.realName || data.username || ''}`.trim())
  const redirect = route.query.redirect
  router.replace(typeof redirect === 'string' ? redirect : '/')
}

function afterAuth(data, successText) {
  // 一个账号多个角色：暂存认证结果，弹窗让用户选择本次进入的身份
  if (Array.isArray(data.roles) && data.roles.length > 1) {
    pendingAuth = { data, successText }
    roleOptions.value = data.roles
    selectedRoleCode.value = data.roleCode || data.roles[0]?.roleCode || ''
    roleDialogVisible.value = true
    return
  }
  finishAuth(data, successText)
}

async function handleConfirmRole() {
  if (!selectedRoleCode.value || !pendingAuth) return
  switchingRole.value = true
  try {
    const { successText } = pendingAuth
    // 若选择的正是当前生效角色则无需重新签发，否则调用 switch-role 换 token
    const finalData = selectedRoleCode.value === user.profile?.roleCode
      ? pendingAuth.data
      : await user.switchRole(selectedRoleCode.value)
    roleDialogVisible.value = false
    pendingAuth = null
    finishAuth(finalData, successText)
  } catch (err) {
    ElMessage.error(err.message || '角色切换失败')
  } finally {
    switchingRole.value = false
  }
}

async function handleLogin() {
  const valid = await loginRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = await user.login(loginForm.account, loginForm.password)
    afterAuth(data, '登录成功')
  } catch (err) {
    ElMessage.error(err.message || '登录失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  const valid = await registerRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = await user.register(registerForm)
    loginForm.account = data.username || registerForm.username
    loginForm.password = registerForm.password
    afterAuth(data, '注册成功')
  } catch (err) {
    ElMessage.error(err.message || '注册失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}

async function handleSendSmsCode() {
  const valid = await smsLoginRef.value.validateField('phone').catch(() => false)
  if (!valid) return

  smsSending.value = true
  try {
    await user.sendSmsCode(smsLoginForm.phone.trim())
    ElMessage.success('验证码已发送，请注意查收')
    countdown.value = 60
    countdownTimer = setInterval(() => {
      countdown.value -= 1
      if (countdown.value <= 0) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
    }, 1000)
  } catch (err) {
    ElMessage.error(err.message || '验证码发送失败')
  } finally {
    smsSending.value = false
  }
}

async function handleSmsLogin() {
  const valid = await smsLoginRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = await user.loginBySms(smsLoginForm.phone.trim(), smsLoginForm.code.trim())
    afterAuth(data, '登录成功')
  } catch (err) {
    ElMessage.error(err.message || '登录失败，请检查手机号或验证码')
  } finally {
    loading.value = false
  }
}

function forgotTip() {
  ElMessage.info('忘记密码可使用短信验证码登录，或联系平台管理员重置')
}

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(420px, 1fr) minmax(420px, 1fr);
  background: #fff;
}
.brand {
  position: relative;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(155deg, #0f3325 0%, #17563b 45%, #1f6b4a 100%);
  padding: 48px 56px;
  display: flex;
  flex-direction: column;
}
.brand-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}
.brand-bg svg {
  width: 100%;
  height: 100%;
}
.brand-content {
  position: relative;
  z-index: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
}
.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}
.logo-mark {
  width: 42px;
  height: 42px;
  display: inline-grid;
  place-items: center;
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 12px;
  font-size: 20px;
  font-weight: 700;
  background: rgba(255, 255, 255, 0.12);
}
.logo-name {
  font-size: 19px;
  font-weight: 700;
  letter-spacing: 2px;
}
.logo-en {
  font-size: 10px;
  letter-spacing: 3px;
  opacity: 0.7;
}
.brand-text {
  margin: auto 0;
  padding: 40px 0;
}
.brand-text h1 {
  margin: 0 0 18px;
  font-size: clamp(30px, 3vw, 44px);
  line-height: 1.35;
  font-weight: 700;
}
.brand-sub {
  max-width: 420px;
  margin: 0 0 40px;
  font-size: 14px;
  line-height: 1.9;
  opacity: 0.82;
}
.features {
  display: flex;
  flex-direction: column;
  gap: 14px;
  max-width: 420px;
}
.feature {
  display: grid;
  grid-template-columns: 34px 90px 1fr;
  align-items: baseline;
  padding: 12px 16px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.06);
  backdrop-filter: blur(4px);
}
.feature span {
  font-size: 12px;
  opacity: 0.6;
}
.feature b {
  font-size: 14px;
}
.feature small {
  font-size: 12px;
  opacity: 0.72;
}
.brand-footer {
  margin: 0;
  font-size: 12px;
  opacity: 0.55;
}

.form-side {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 40px;
  background: #f7faf8;
}
.mobile-logo {
  display: none;
}
.form-card {
  width: min(420px, 100%);
  padding: 24px 32px 28px;
  background: #fff;
  border: 1px solid var(--pzc-line);
  border-radius: 16px;
  box-shadow: 0 18px 48px rgba(20, 65, 44, 0.08);
}
.form-card h2 {
  margin: 6px 0 6px;
  font-size: 26px;
  color: var(--pzc-ink);
}
.form-tip {
  margin: 0 0 18px;
  font-size: 13px;
  color: var(--pzc-muted);
}
.login-mode {
  display: block;
  margin-bottom: 20px;
}
.form-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -4px 0 18px;
  font-size: 13px;
}
.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  letter-spacing: 4px;
  background: var(--pzc-green);
  border-color: var(--pzc-green);
}
.submit-btn:hover {
  background: #17583d;
  border-color: #17583d;
}
.form-footer {
  position: absolute;
  bottom: 20px;
  margin: 0;
  font-size: 11px;
  color: #9aa9a1;
}
.role-dialog-tip {
  margin: 0 0 16px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--pzc-muted);
}
.role-dialog-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}
.role-dialog-list :deep(.el-radio) {
  margin-right: 0;
  width: 100%;
}

@media (max-width: 900px) {
  .login-page {
    grid-template-columns: 1fr;
  }
  .brand {
    display: none;
  }
  .mobile-logo {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 24px;
    font-size: 20px;
    color: var(--pzc-green-dark);
  }
  .mobile-logo .logo-mark {
    width: 36px;
    height: 36px;
    border-color: var(--pzc-green);
    color: var(--pzc-green);
    font-size: 17px;
  }
  .form-side {
    padding: 40px 20px 64px;
  }
}
</style>
