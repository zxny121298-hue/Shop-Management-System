import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo, LoginParams } from '@/types'
import { login as loginApi, logout as logoutApi, getProfile } from '@/api/auth'
import router from '@/router'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(
    JSON.parse(localStorage.getItem('userInfo') || 'null')
  )

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => userInfo.value?.username || '')
  const userRole = computed(() => userInfo.value?.role || '')

  // 登录
  async function login(params: LoginParams) {
    try {
      const res = await loginApi(params)
      const { token: newToken, userInfo: newUserInfo } = res.data.data

      // 保存 token 和用户信息
      token.value = newToken
      userInfo.value = newUserInfo

      // 持久化存储
      localStorage.setItem('token', newToken)
      localStorage.setItem('userInfo', JSON.stringify(newUserInfo))

      // 获取重定向地址或跳转到首页
      const redirect = (router.currentRoute.value.query.redirect as string) || '/'
      router.push(redirect)

      return res
    } catch (error) {
      throw error
    }
  }

  // 登出
  async function logout() {
    try {
      await logoutApi()
    } catch (error) {
      console.error('登出接口调用失败:', error)
    } finally {
      // 无论接口是否成功，都清除本地状态
      clearAuth()
      router.push('/login')
    }
  }

  // 清除认证信息
  function clearAuth() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  // 获取用户信息
  async function fetchUserInfo() {
    try {
      const res = await getProfile()
      userInfo.value = res.data.data
      localStorage.setItem('userInfo', JSON.stringify(res.data.data))
      return res.data.data
    } catch (error) {
      clearAuth()
      throw error
    }
  }

  // 检查 token 是否有效
  function checkToken(): boolean {
    const storedToken = localStorage.getItem('token')
    if (!storedToken) {
      clearAuth()
      return false
    }
    token.value = storedToken
    return true
  }

  return {
    // 状态
    token,
    userInfo,
    // 计算属性
    isLoggedIn,
    username,
    userRole,
    // 方法
    login,
    logout,
    clearAuth,
    fetchUserInfo,
    checkToken,
  }
})

