import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { userApi } from '@/api/user'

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

  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const removeUserInfo = () => {
    userInfo.value = {}
    localStorage.removeItem('userInfo')
  }

  const getUserInfoFromStorage = () => {
    const stored = localStorage.getItem('userInfo')
    if (stored) {
      try {
        userInfo.value = JSON.parse(stored)
      } catch (e) {
        console.error('解析用户信息失败', e)
      }
    }
  }

  const loginAction = async (data) => {
    try {
      const res = await userApi.login(data)
      // res 是后端返回的 data: { token, userId, username, realName, role, department }
      if (res?.token) {
        setToken(res.token)
        setUserInfo(res)
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const getUserInfo = async () => {
    if (token.value) {
      const res = await userApi.getInfo()
      userInfo.value = res.data
    }
  }

  const logoutAction = async () => {
    userApi.logout?.()
    removeToken()
    removeUserInfo()
  }

  return {
    token,
    userInfo,
    isLogin,
    setToken,
    removeToken,
    setUserInfo,
    removeUserInfo,
    getUserInfoFromStorage,
    loginAction,
    getUserInfo,
    logoutAction
  }
})
