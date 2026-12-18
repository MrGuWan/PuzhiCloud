<template>
  <div class="home">
    <header class="topbar">
      <div class="brand">
        <span class="logo-mark">芝</span>
        <b>埔芝云</b>
      </div>
      <div class="user">
        <el-dropdown v-if="user.roles.length > 1" @command="handleSwitchRole">
          <el-tag type="success" effect="plain" class="role-switch">
            {{ user.roleName || role?.name || user.roleCode }}
            <el-icon><ArrowDown /></el-icon>
          </el-tag>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item
                v-for="item in user.roles"
                :key="item.roleCode"
                :command="item.roleCode"
                :disabled="item.roleCode === user.roleCode"
              >
                {{ item.roleName || item.roleCode }}
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-tag v-else type="success" effect="plain">{{ user.roleName || role?.name || user.roleCode }}</el-tag>
        <span>{{ user.realName }}</span>
        <el-button size="small" :loading="loggingOut" @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <main class="main">
      <h1>登录成功</h1>
      <p class="muted">
        当前账号将进入 <b>{{ role?.workbench || '对应工作台' }}</b>，后续业务页面将在此扩展。
      </p>
      <div class="cards">
        <div class="card"><b>当前角色</b><span>{{ user.roleName || role?.name || user.roleCode }}</span></div>
        <div class="card"><b>拥有角色</b><span>{{ user.roles.map(r => r.roleName || r.roleCode).join('、') || '—' }}</span></div>
        <div class="card"><b>账号</b><span>{{ user.username }}</span></div>
        <div class="card">
          <b>登录来源</b>
          <span>网关 JWT 认证</span>
        </div>
        <div class="card">
          <b>令牌状态</b>
          <span>{{ tokenState }}</span>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { findRole } from '../config/roles'

const user = useUserStore()
const router = useRouter()
const loggingOut = ref(false)
const role = computed(() => findRole(user.roleCode))

const tokenState = computed(() => {
  if (!user.expiresAt) return '有效'
  const minutes = Math.round((user.expiresAt - Date.now()) / 60000)
  return minutes > 0 ? `有效 · 剩余约 ${minutes} 分钟` : '已过期'
})

async function handleSwitchRole(roleCode) {
  try {
    const data = await user.switchRole(roleCode)
    ElMessage.success(`已切换至「${data.roleName || roleCode}」`)
  } catch (err) {
    ElMessage.error(err.message || '角色切换失败')
  }
}

async function handleLogout() {
  loggingOut.value = true
  try {
    await user.logout()
  } finally {
    loggingOut.value = false
    router.replace('/login')
  }
}
</script>

<style scoped>
.home {
  min-height: 100vh;
  background: var(--pzc-bg);
}
.topbar {
  height: 64px;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid var(--pzc-line);
}
.brand,
.user {
  display: flex;
  align-items: center;
  gap: 12px;
}
.brand b {
  font-size: 18px;
  color: var(--pzc-green-dark);
}
.role-switch {
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}
.logo-mark {
  width: 32px;
  height: 32px;
  display: inline-grid;
  place-items: center;
  border-radius: 9px;
  background: var(--pzc-green);
  color: #fff;
  font-weight: 700;
}
.main {
  max-width: 900px;
  margin: 0 auto;
  padding: 64px 24px;
}
.main h1 {
  margin: 0 0 8px;
  font-size: 28px;
}
.cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-top: 32px;
}
.card {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 20px;
  background: #fff;
  border: 1px solid var(--pzc-line);
  border-radius: 12px;
}
.card b {
  font-size: 12px;
  color: var(--pzc-muted);
}
.card span {
  font-size: 16px;
  font-weight: 600;
}
@media (max-width: 700px) {
  .cards { grid-template-columns: 1fr; }
  .user span { display: none; }
}
</style>
