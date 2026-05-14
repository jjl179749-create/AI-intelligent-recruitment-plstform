import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  /**
   * 登录
   */
  async function login(loginForm) {
    try {
      const res = await loginApi(loginForm)
      // 响应拦截器已返回 response.data，即 {code: 200, message: "...", data: LoginResponse}
      // res.data 才是真正的用户信息和token
      const loginData = res.data
      token.value = loginData.token
      userInfo.value = loginData
      localStorage.setItem('token', loginData.token)
      return res
    } catch (error) {
      return Promise.reject(error)
    }
  }

  /**
   * 退出登录
   */
  async function logout() {
    try {
      await logoutApi()
    } finally {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
      // 使用window.location而不是router，避免循环依赖
      window.location.href = '/login'
    }
  }

  /**
   * 获取用户信息
   */
  async function fetchUserInfo() {
    try {
      const res = await getUserInfo()
      // res.data 是 UserInfoVO 对象
      userInfo.value = res.data
      return res
    } catch (error) {
      return Promise.reject(error)
    }
  }

  /**
   * 更新用户信息
   */
  function updateUserInfo(info) {
    userInfo.value = { ...userInfo.value, ...info }
  }

  return {
    token,
    userInfo,
    login,
    logout,
    fetchUserInfo,
    updateUserInfo
  }
})
