<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { computed } from 'vue'
import { Menu, Location, Calendar, User, Setting, Monitor, Reading } from '@element-plus/icons-vue'
import { useUserStore } from '../store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const username = computed(() => (userStore.userInfo as any)?.username || '访客')

const handleSelect = (key: string) => {
  router.push(key)
}

const handleLogout = () => {
  userStore.setUser(null)
  router.push('/login')
}
</script>

<template>
  <div class="app-container">
    <aside class="sidebar">
      <div class="logo-area" @click="handleSelect('/dashboard')">
        <div class="logo-icon">L</div>
        <span class="logo-text">Lab Space</span>
      </div>
      
      <div class="menu-wrapper">
        <div class="menu-group">
          <div class="group-title">主菜单</div>
          <div 
            class="menu-item" 
            :class="{ active: activeMenu === '/dashboard' }"
            @click="handleSelect('/dashboard')"
          >
            <el-icon><Menu /></el-icon>
            <span>主页面</span>
          </div>
          <div 
            class="menu-item" 
            :class="{ active: activeMenu === '/dashboard/labs' }"
            @click="handleSelect('/dashboard/labs')"
          >
            <el-icon><Location /></el-icon>
            <span>实验室</span>
          </div>
          <div 
            class="menu-item" 
            :class="{ active: activeMenu === '/dashboard/devices' }"
            @click="handleSelect('/dashboard/devices')"
          >
            <el-icon><Monitor /></el-icon>
            <span>设备管理</span>
          </div>
          <div 
            class="menu-item" 
            :class="{ active: activeMenu === '/dashboard/courses' }"
            @click="handleSelect('/dashboard/courses')"
          >
            <el-icon><Reading /></el-icon>
            <span>课程管理</span>
          </div>
          <div 
            class="menu-item" 
            :class="{ active: activeMenu === '/dashboard/reservations' }"
            @click="handleSelect('/dashboard/reservations')"
          >
            <el-icon><Calendar /></el-icon>
            <span>预约记录</span>
          </div>
        </div>
      </div>
      
      <div class="user-profile">
        <div class="avatar-circle">{{ username.charAt(0).toUpperCase() }}</div>
        <div class="user-info">
          <div class="name">{{ username }}</div>
          <div class="role">{{ (userStore.userInfo as any)?.role || '访客' }}</div>
        </div>
        <el-icon class="logout-icon" @click="handleLogout"><Setting /></el-icon>
      </div>
    </aside>
    
    <main class="main-content">
      <header class="top-header">
        <h2 class="page-title">{{ route.meta.title || '主页面' }}</h2>
      </header>
      <div class="content-scroll">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<style scoped>
.app-container {
  display: flex;
  height: 100vh;
  background-color: #F5F5F7;
  overflow: hidden;
}

/* Sidebar */
.sidebar {
  width: 260px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: saturate(180%) blur(20px);
  border-right: 1px solid rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  padding: 24px 16px;
  z-index: 10;
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 40px;
  padding: 0 12px;
}

.logo-icon {
  width: 32px;
  height: 32px;
  background: #007AFF;
  color: white;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 18px;
}

.logo-text {
  font-size: 19px;
  font-weight: 600;
  color: #1D1D1F;
}

.menu-wrapper {
  flex: 1;
}

.group-title {
  font-size: 11px;
  font-weight: 600;
  color: #86868B;
  margin-bottom: 8px;
  padding-left: 12px;
  letter-spacing: 0.05em;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 10px;
  cursor: pointer;
  color: #1D1D1F;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s ease;
  margin-bottom: 4px;
}

.menu-item:hover {
  background-color: rgba(0, 0, 0, 0.04);
}

.menu-item.active {
  background-color: #007AFF;
  color: white;
}

/* User Profile */
.user-profile {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 0, 0, 0.03);
  border-radius: 12px;
  margin-top: auto;
}

.avatar-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #8E8E93;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
}

.user-info {
  flex: 1;
}

.name {
  font-size: 14px;
  font-weight: 600;
  color: #1D1D1F;
}

.role {
  font-size: 12px;
  color: #86868B;
}

.logout-icon {
  cursor: pointer;
  color: #86868B;
  transition: color 0.2s;
}

.logout-icon:hover {
  color: #1D1D1F;
}

/* Main Content */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
}

.top-header {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 40px;
  flex-shrink: 0;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #1D1D1F;
  margin: 0;
}

.content-scroll {
  flex: 1;
  overflow-y: auto;
  padding: 0 40px 40px;
}

/* Transitions */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
