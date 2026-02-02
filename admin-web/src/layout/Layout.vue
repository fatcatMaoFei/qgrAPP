<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" style="border-right: 1px solid var(--el-border-color)">
      <div style="padding: 16px; font-weight: 700">课程笔记 - 管理后台</div>
      <el-menu :default-active="active" @select="onSelect">
        <el-menu-item index="/users">用户管理</el-menu-item>
        <el-menu-item index="/courses">课程管理</el-menu-item>
        <el-menu-item index="/notes">笔记管理</el-menu-item>
        <el-menu-item index="/media">附件管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: flex-end; gap: 12px">
        <el-button type="danger" plain @click="logout">退出登录</el-button>
      </el-header>
      <el-main style="background: #fafafa">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearToken } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const active = computed(() => route.path)

function onSelect(index) {
  router.push(index)
}

function logout() {
  clearToken()
  router.replace('/login')
}
</script>

