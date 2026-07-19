import { defineStore } from 'pinia'
import { ref } from 'vue'

/**
 * 定义并导出一个名为useUserStore的状态管理store
 * 第一个参数'user'是store的唯一标识
 * 第二个参数是一个组合式函数，定义了store的状态和方法
 */
export const useUserStore = defineStore('user', () => {
  /**
   * 创建响应式用户信息对象，初始值为null
   * 用于存储当前登录用户的详细信息
   */
  const userInfo = ref(null)
  /**
   * 创建响应式token字符串，初始值为空字符串
   * 用于存储用户身份验证令牌
   */
  const token = ref('')

  /**
   * 设置用户信息的函数
   * @param {any} user - 用户信息对象
   * 将传入的用户对象赋值给userInfo响应式变量
   */
  function setUser(user: any) {
    userInfo.value = user
  }

  /**
   * 返回store中所有需要暴露的状态和方法
   * 这些可以在组件中通过store实例访问和修改
   */
  return { userInfo, token, setUser }
})
