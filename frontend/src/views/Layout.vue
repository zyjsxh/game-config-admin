<template>
  <el-container style="height:100%">
    <el-aside width="210px" class="aside">
      <div class="logo">
        <span class="logo-icon">🎮</span>
        <div>
          <div class="logo-title">数值配置后台</div>
          <div class="logo-sub">Game Config Admin</div>
        </div>
      </div>
      <el-menu :default-active="$route.path" router background-color="transparent"
               text-color="rgba(255,255,255,.75)" active-text-color="#ffffff"
               class="menu">
        <el-menu-item index="/dashboard"><span class="mi">🏠</span> 仪表盘</el-menu-item>
        <el-menu-item index="/characters"><span class="mi">⚔️</span> 角色管理</el-menu-item>
        <el-menu-item index="/attributes"><span class="mi">📊</span> 属性字典</el-menu-item>
        <el-menu-item index="/curves"><span class="mi">📈</span> 成长曲线</el-menu-item>
        <el-menu-item index="/formulas"><span class="mi">🧮</span> 公式管理</el-menu-item>
        <el-menu-item index="/users"><span class="mi">👥</span> 用户管理</el-menu-item>
      </el-menu>
      <div class="aside-footer">v1.0 · Spring Boot + Vue3</div>
    </el-aside>

    <el-container class="main-wrap">
      <el-header class="header">
        <span class="page-title">{{ $route.meta.title }}</span>
        <el-dropdown @command="onCommand">
          <span class="user-chip">👤 {{ nickname }} <el-icon><arrow-down /></el-icon></span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
const router = useRouter()
const nickname = localStorage.getItem('nickname') || '用户'

function onCommand(cmd) {
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('nickname')
    router.push('/login')
  }
}
</script>

<style scoped>
.aside {
  background: linear-gradient(180deg, #1a2a45 0%, #14213a 60%, #101a30 100%);
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 12px rgba(0, 0, 0, .15);
  position: relative;
  z-index: 2;
}
.logo { display: flex; align-items: center; gap: 10px; padding: 20px 18px 16px; }
.logo-icon { font-size: 26px; }
.logo-title { color: #fff; font-weight: bold; font-size: 15px; letter-spacing: 1px; }
.logo-sub { color: rgba(255,255,255,.4); font-size: 10px; margin-top: 2px; letter-spacing: .5px; }
.menu { border-right: none; flex: 1; }
.menu :deep(.el-menu-item) {
  margin: 4px 10px;
  border-radius: 8px;
  height: 44px;
}
.menu :deep(.el-menu-item:hover) { background: rgba(255,255,255,.08) !important; }
.menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #409eff, #3a8ee6) !important;
  box-shadow: 0 2px 8px rgba(64, 158, 255, .45);
}
.mi { margin-right: 6px; }
.aside-footer { color: rgba(255,255,255,.25); font-size: 11px; text-align: center; padding: 14px 0; }
.main-wrap { background: #f0f2f7; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  background: #fff; box-shadow: 0 1px 4px rgba(0,21,41,.06); z-index: 1;
}
.page-title { font-size: 17px; font-weight: bold; color: #1a2a45; }
.user-chip {
  cursor: pointer; display: inline-flex; align-items: center; gap: 4px;
  background: #f4f6fa; padding: 6px 14px; border-radius: 18px; color: #40607e; font-size: 13px;
}
.main { padding: 16px; }
</style>
