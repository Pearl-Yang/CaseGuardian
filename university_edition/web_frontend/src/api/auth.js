import request from '@/utils/request'

/**
 * 认证相关API
 */
export const authApi = {
  // 用户登录
  login(data) {
    return request.post('/auth/login', data)
  },

  // 用户注册
  register(data) {
    return request.post('/auth/register', data)
  },

  // 退出登录
  logout() {
    return request.post('/auth/logout')
  },

  // 获取验证码
  getCaptcha() {
    return request.get('/auth/captcha')
  },

  // 刷新Token
  refreshToken() {
    return request.post('/auth/refresh')
  },

  // 验证Token
  verifyToken() {
    return request.get('/auth/verify')
  }
}

export default authApi
