<template>
  <div class="home">
    <header class="topbar">
      <div class="brand">
        <span class="logo-mark">芝</span>
        <b>埔芝云</b>
      </div>
      <div class="user">
        <el-tag type="success" effect="plain">{{ role?.name || user.roleCode }}</el-tag>
        <span>{{ user.realName }}</span>
        <el-button size="small" @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <main class="main">
      <h1>登录成功</h1>
      <p class="muted">当前账号将进入 <b>{{ role?.workbench || '对应工作台' }}</b>，后续业务页面将在此扩展。</p>
      <div class="cards">
        <div class="card"><b>当前角色</b><span>{{ role?.name || user.roleCode }}</span></div>
        <div class="card"><b>账号</b><span>{{ user.profile?.account }}</span></div>
        <div class="card"><b>登录来源</b><span>{{ user.profile?.source === 'demo' ? '本地演示模式' : '网关认证' }}</span></div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { findRole } from '../config/roles'

const user = useUserStore()
const router = useRouter()
const role = computed(() => findRole(user.roleCode))

function handleLogout() {
  user.logout()
  router.replace('/login')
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
  grid-template-columns: repeat(3, 1fr);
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
