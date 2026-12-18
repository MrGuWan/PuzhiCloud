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

    <!-- 右侧登录表单 -->
    <section class="form-side">
      <div class="mobile-logo">
        <span class="logo-mark">芝</span>
        <b>埔芝云</b>
      </div>

      <div class="form-card">
        <h2>欢迎回来</h2>
        <p class="form-tip">登录埔芝云，进入您的角色工作台</p>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="handleLogin">
          <el-form-item label="账号" prop="account">
            <el-input
              v-model="form.account"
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
              v-model="form.password"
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
            <el-checkbox v-model="form.remember">记住账号</el-checkbox>
            <el-button link type="primary" @click="forgotTip">忘记密码？</el-button>
          </div>

          <el-button
            class="submit-btn"
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form>

        <div class="demo-block">
          <button class="demo-toggle" type="button" @click="showDemo = !showDemo">
            <span>演示账号（点击填入）</span>
            <el-icon :class="{ expanded: showDemo }"><ArrowDown /></el-icon>
          </button>
          <div v-if="showDemo" class="demo-list">
            <button
              v-for="item in DEMO_ACCOUNTS"
              :key="item.account"
              type="button"
              class="demo-item"
              :class="{ active: form.account === item.account }"
              @click="useDemo(item)"
            >
              <b>{{ findRole(item.roleCode)?.name }}</b>
              <small>{{ item.account }} / {{ item.password }}</small>
            </button>
          </div>
        </div>
      </div>

      <p class="form-footer">© 2026 埔芝云 · 丰顺埔寨镇灵芝产业服务平台</p>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { DEMO_ACCOUNTS, findRole } from '../config/roles'

const formRef = ref()
const loading = ref(false)
const showDemo = ref(false)
const router = useRouter()
const route = useRoute()
const user = useUserStore()

const ACCOUNT_KEY = 'pzc_last_account'
const form = reactive({
  account: localStorage.getItem(ACCOUNT_KEY) || 'admin',
  password: '',
  remember: !!localStorage.getItem(ACCOUNT_KEY),
})

const rules = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' },
  ],
}

onMounted(() => {
  const demo = DEMO_ACCOUNTS.find((item) => item.account === form.account)
  if (demo) form.password = demo.password
})

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = await user.login(form.account, form.password)
    if (form.remember) {
      localStorage.setItem(ACCOUNT_KEY, form.account)
    } else {
      localStorage.removeItem(ACCOUNT_KEY)
    }
    ElMessage.success(`欢迎回来，${data.realName || data.account}`)
    const redirect = route.query.redirect
    router.replace(typeof redirect === 'string' ? redirect : '/')
  } catch (err) {
    ElMessage.error(err.message || '登录失败')
  } finally {
    loading.value = false
  }
}

function useDemo(item) {
  form.account = item.account
  form.password = item.password
  formRef.value?.clearValidate()
}

function forgotTip() {
  ElMessage.info('请联系平台管理员重置密码')
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(420px, 1fr) minmax(420px, 1fr);
  background: #fff;
}

/* 品牌侧 */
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

/* 表单侧 */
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
  padding: 38px 36px 30px;
  background: #fff;
  border: 1px solid var(--pzc-line);
  border-radius: 16px;
  box-shadow: 0 18px 48px rgba(20, 65, 44, 0.08);
}
.form-card h2 {
  margin: 0 0 6px;
  font-size: 26px;
  color: var(--pzc-ink);
}
.form-tip {
  margin: 0 0 26px;
  font-size: 13px;
  color: var(--pzc-muted);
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

.demo-block {
  margin-top: 22px;
  border-top: 1px dashed var(--pzc-line);
  padding-top: 16px;
}
.demo-toggle {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border: 0;
  background: none;
  color: var(--pzc-muted);
  font-size: 12px;
  cursor: pointer;
}
.demo-toggle .el-icon {
  transition: transform 0.2s;
}
.demo-toggle .expanded {
  transform: rotate(180deg);
}
.demo-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-top: 12px;
}
.demo-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
  padding: 8px 10px;
  border: 1px solid var(--pzc-line);
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  text-align: left;
  transition: all 0.2s;
}
.demo-item:hover,
.demo-item.active {
  border-color: var(--pzc-green);
  background: var(--pzc-green-soft);
}
.demo-item b {
  font-size: 12px;
  color: var(--pzc-ink);
}
.demo-item small {
  font-size: 11px;
  color: var(--pzc-muted);
}
.form-footer {
  position: absolute;
  bottom: 20px;
  margin: 0;
  font-size: 11px;
  color: #9aa9a1;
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
