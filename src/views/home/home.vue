<!-- src/views/home/home.vue -->
<template>
  <div class="layout-wrapper">
    <el-container class="layout-container">
      <!-- Header -->
      <el-header class="layout-header">
        <div class="header-content">
          <div class="header-left">
            <el-button link class="menu-toggle" @click="toggleMenu">
              <el-icon><Expand v-if="isCollapse" /><Fold v-else /></el-icon>
            </el-button>
            <h2 class="app-title">企业管理</h2>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleUserCommand">
              <span class="user-info">
                <el-avatar :size="30" icon="User" />
                <span class="username">{{ currentUser }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="settings">风格设置</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出系统</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>

      <el-container>
        <!-- Sidebar Menu -->
        <el-aside :width="isCollapse ? '64px' : '200px'" class="layout-aside">
          <el-menu
            :default-active="activeMenu"
            class="sidebar-menu"
            :collapse="isCollapse"
            :collapse-transition="false"
            router
          >
            <el-menu-item index="/home/orgMain">
              <el-icon><Odometer /></el-icon>
              <template #title>部门管理</template>
            </el-menu-item>
            <el-menu-item index="/home/user">
              <el-icon><User /></el-icon>
              <template #title>用户管理</template>
            </el-menu-item>
            <el-menu-item index="/home/role">
              <el-icon><Goods /></el-icon>
              <template #title>角色管理</template>
            </el-menu-item>
            <el-menu-item index="/home/ticket">
              <el-icon><Document /></el-icon>
              <template #title>人工订票</template>
            </el-menu-item>
            <el-menu-item index="/home/ticketManager">
              <el-icon><Document /></el-icon>
              <template #title>订票管理</template>
            </el-menu-item>
            <el-menu-item index="/home/holidayApply">
              <el-icon><Setting /></el-icon>
              <template #title>请假申请</template>
            </el-menu-item>
            <el-menu-item index="/home/holidayApproval">
              <el-icon><Setting /></el-icon>
              <template #title>请假审批</template>
            </el-menu-item>
            <el-menu-item index="/home/smartLeave">
              <el-icon><Setting /></el-icon>
              <template #title>智能请假</template>
            </el-menu-item>
          </el-menu>
        </el-aside>

        <!-- Main Content -->
        <el-main class="layout-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed,onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getUserName,getUserId } from '@/utils/cookieData.js'
import {
  Odometer,
  User,
  Goods,
  Document,
  Setting,
  Expand,
  Fold
} from '@element-plus/icons-vue'

// State
const isCollapse = ref(false)
const currentUser = ref('John Doe') // This should come from your auth system

// Router
const route = useRoute()
const router = useRouter()

// Computed
const activeMenu = computed(() => route.path)

// Methods
const toggleMenu = () => {
  isCollapse.value = !isCollapse.value
}

onMounted(()=>{
  currentUser.value = getUserName()
})

const handleUserCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      // Handle logout logic here
      console.log('User logged out')
      router.push('/') // 添加退出登录后跳转到登录页
      break
  }
}
</script>

<style scoped>
.layout-wrapper {
  height: 100vh;
  background-color: #ffffff; /* 添加背景色 */
}

.layout-container {
  height: 100%;
}

.layout-header {
  background-color: #ffffff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  z-index: 1000;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.header-left {
  display: flex;
  align-items: center;
}

.menu-toggle {
  font-size: 20px;
  margin-right: 15px;
}

.app-title {
  margin: 0;
  color: #303133;
  font-size: 18px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.username {
  margin-left: 10px;
  font-size: 14px;
  color: #606266;
}

.layout-aside {
  background-color: #ffffff;
  border-right: 1px solid #e6e6e6;
  transition: width 0.3s ease;
  overflow: hidden;
  height: calc(100vh - 60px); /* 调整高度 */
}

.sidebar-menu {
  height: 100%;
  border-right: none;
}

.layout-main {
  background-color: #f5f5f5;
  padding: 20px;
  height: calc(100vh - 60px); /* 调整高度 */
}
</style>