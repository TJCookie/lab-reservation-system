<script setup lang="ts">
/**
 * 用户注册页面组件
 * 实现新用户注册功能，包括角色选择、信息提交等
 * 延续登录页面的Apple设计风格
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { Monitor, ArrowRight } from '@element-plus/icons-vue'

// 路由实例
const router = useRouter()
const loading = ref(false)

// 注册表单数据
const form = ref({
  username: '',
  password: '',
  role: 'STUDENT' // 默认角色为学生
})

/**
 * 处理注册逻辑
 * 1. 验证所有字段是否填写
 * 2. 提交注册请求
 * 3. 注册成功后跳转至登录页
 */
const handleRegister = async () => {
  // 表单完整性验证
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入所有字段')
    return
  }
  
  loading.value = true
  try {
    // 调用后端注册接口
    await request.post('/users/register', form.value)
    ElMessage.success('账号创建成功')
    // 注册成功跳转登录
    router.push('/login')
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
      <h1 class="app-title">加入实验室空间</h1>
      <p class="app-subtitle">创建你的账号</p>
      
      <!-- 注册表单区域 -->
      <div class="form-wrapper">
        <div class="input-group">
          <el-input 
            v-model="form.username" 
            placeholder="用户名" 
            size="large"
            class="apple-input"
          />
        </div>
        
        <!-- 角色选择下拉框 -->
        <div class="input-group">
          <el-select v-model="form.role" class="w-100 apple-select" size="large">
            <el-option label="学生" value="STUDENT" />
            <el-option label="教师" value="TEACHER" />
          </el-select>
        </div>
        
        <div class="input-group">
          <el-input 
            v-model="form.password" 
            placeholder="密码" 
            type="password" 
            size="large"
            class="apple-input"
            @keyup.enter="handleRegister"
          />
        </div>
        
        <!-- 注册按钮 -->
        <el-button 
          type="primary" 
          :loading="loading"
          class="login-btn"
          @click="handleRegister"
        >
          <span>创建账号</span>
          <el-icon class="el-icon--right"><ArrowRight /></el-icon>
        </el-button>
      </div>
      
      <!-- 底部链接 -->
      <div class="footer-links">
        <span>已有账号？ </span>
        <router-link to="/login">立即登录</router-link>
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

/* 自定义输入框和下拉框样式 */
.apple-input :deep(.el-input__wrapper),
.apple-select :deep(.el-input__wrapper) {
  padding: 12px 16px;
  background-color: #fff;
  border: 1px solid #D1D1D6;
  box-shadow: none !important;
}

.apple-input :deep(.el-input__wrapper.is-focus),
.apple-select :deep(.el-input__wrapper.is-focus) {
  border-color: #007AFF;
  box-shadow: 0 0 0 4px rgba(0, 122, 255, 0.1) !important;
}

.w-100 {
  width: 100%;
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

/* 淡入动画 */
@keyframes fadeIn {
  from { opacity: 0; transform: scale(0.98); }
  to { opacity: 1; transform: scale(1); }
}
</style>
