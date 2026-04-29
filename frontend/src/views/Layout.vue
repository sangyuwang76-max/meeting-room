<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="logo">📅 会议室预定系统</div>
      <el-menu mode="horizontal" :default-active="activeMenu" router class="menu">
        <el-menu-item index="/rooms">会议室列表</el-menu-item>
        <el-menu-item index="/mine">我的预定</el-menu-item>
      </el-menu>
      <div class="user">
        <span>你好，{{ user?.displayName || user?.username }}</span>
        <el-button size="small" @click="logout">退出</el-button>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const user = JSON.parse(localStorage.getItem('user') || 'null')
const activeMenu = computed(() => '/' + route.path.split('/')[1])

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.header {
  background: #fff; border-bottom: 1px solid #ebeef5;
  display: flex; align-items: center; padding: 0 24px;
}
.logo { font-size: 18px; font-weight: 600; margin-right: 32px; color: #409eff; }
.menu { flex: 1; border-bottom: none; }
.user { display: flex; align-items: center; gap: 12px; color: #606266; }
</style>
