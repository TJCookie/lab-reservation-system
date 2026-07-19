<script setup lang="ts">
/**
 * 登录页面组件
 * 实现用户登录功能，包括表单验证、API调用和状态管理
 * 采用Apple风格的极简设计
 *
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'
import { Monitor, ArrowRight } from '@element-plus/icons-vue'

// 路由和状态管理实例
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

// 登录表单数据
const form = ref({
  username: '',
  password: ''
})

/**
 * 处理登录逻辑
 * 1. 验证表单输入
 * 2. 调用登录API
 * 3. 更新用户状态
 * 4. 跳转至仪表盘
 */
const handleLogin = async () => {
  // 表单基础验证
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  
  loading.value = true
  try {
    // 调用后端登录接口
    const res = await request.post('/users/login', form.value)
    // 保存用户信息和Token到Pinia Store
    userStore.setUser(res)
    ElMessage.success('欢迎回来')
    // 登录成功后跳转到仪表盘
    router.push('/dashboard')
  } catch (error) {
    console.error(error)
    // 错误处理已在request拦截器中统一处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-container">
    <div class="login-card">
      <!-- Logo图标区域 -->
      <div class="icon-wrapper">
        <el-icon :size="48" color="#007AFF"><Monitor /></el-icon>
      </div>
      
      <!-- 页面标题 -->
      <h1 class="app-title">实验室预约系统</h1>
      <p class="app-subtitle">登录以管理预约</p>
      
      <!-- 登录表单区域 -->
      <div class="form-wrapper">
        <div class="input-group">
          <el-input 
            v-model="form.username" 
            placeholder="用户名" 
            size="large"
            class="apple-input"
          />
        </div>
        <div class="input-group">
          <el-input 
            v-model="form.password" 
            placeholder="密码" 
            type="password" 
            size="large"
            class="apple-input"
            @keyup.enter="handleLogin"
          />
        </div>
        
        <!-- 登录按钮 -->
        <el-button 
          type="primary" 
          :loading="loading"
          class="login-btn"
          @click="handleLogin"
        >
          <span>登录</span>
          <el-icon class="el-icon--right"><ArrowRight /></el-icon>
        </el-button>
      </div>
      
      <!-- 底部链接 -->
      <div class="footer-links">
        <router-link to="/register">创建账号</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 容器样式：全屏居中 */
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #F5F5F7;
}

/* 卡片样式：Apple风格 */
.login-card {
  width: 100%;
  max-width: 400px;
  padding: 40px;
  text-align: center;
  animation: fadeIn 0.6s ease-out;
}

.icon-wrapper {
  margin-bottom: 24px;
}

.app-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px;
  color: #1D1D1F;
}

.app-subtitle {
  font-size: 17px;
  color: #86868B;
  margin: 0 0 40px;
}

.form-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 自定义Element Plus输入框样式以匹配Apple设计 */
.apple-input :deep(.el-input__wrapper) {
  padding: 12px 16px;
  background-color: #fff;
  border: 1px solid #D1D1D6;
  box-shadow: none !important;
}

.apple-input :deep(.el-input__wrapper.is-focus) {
  border-color: #007AFF;
  box-shadow: 0 0 0 4px rgba(0, 122, 255, 0.1) !important;
}

.login-btn {
  height: 48px;
  font-size: 17px;
  border-radius: 12px;
  margin-top: 16px;
  width: 100%;
}

.footer-links {
  margin-top: 32px;
  font-size: 13px;
  color: #86868B;
}

.footer-links a {
  color: #007AFF;
  text-decoration: none;
}

.divider {
  margin: 0 8px;
}

/* 淡入动画 */
@keyframes fadeIn {
  from { opacity: 0; transform: scale(0.98); }
  to { opacity: 1; transform: scale(1); }
}
</style>
