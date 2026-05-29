import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, logout, getInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref({})

  const isLogin = computed(() => !!token.value)

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const removeToken = () => {
    token.value = ''
    localStorage.removeItem('token')
  }

  const loginAction = async (data) => {
    const res = await login(data)
    setToken(res.data.token)
    await getUserInfo()
    return res
  }

  const getUserInfo = async () => {
    if (token.value) {
      const res = await getInfo()
      userInfo.value = res.data
    }
  }

  const logoutAction = async () => {
    await logout()
    removeToken()
    userInfo.value = {}
  }

  return {
    token,
    userInfo,
    isLogin,
    setToken,
    removeToken,
    loginAction,
    getUserInfo,
    logoutAction
  }
})
