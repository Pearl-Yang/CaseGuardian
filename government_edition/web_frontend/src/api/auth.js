import request from '@/utils/request'

/**
 * 认证相关API
 */
export const authApi = {
  // ==================== 账号密码登录 ====================
  /**
   * 账号/手机号密码登录
   * @param {Object} data - { username: string, password: string }
   * @returns Promise<{ token: string, userInfo: Object }>
   */
  loginByPassword(data) {
    return request.post('/v1/auth/login', data)
  },

  // ==================== 手机验证码登录 ====================
  /**
   * 发送登录验证码
   * @param {Object} data - { phone: string }
   * @returns Promise<{ message: string }>
   */
  sendLoginCode(data) {
    return request.post('/v1/auth/sms/login/send', data)
  },

  /**
   * 验证码登录
   * @param {Object} data - { phone: string, code: string }
   * @returns Promise<{ token: string, userInfo: Object }>
   */
  loginBySms(data) {
    return request.post('/v1/auth/sms/login/verify', data)
  },

  // ==================== 微信扫码登录 ====================
  /**
   * 获取微信登录二维码
   * @returns Promise<{ qrcodeId: string, qrcodeUrl: string }>
   */
  getWxQrCode() {
    return request.get('/v1/auth/wx/qrcode')
  },

  /**
   * 查询二维码扫描状态
   * @param {string} qrcodeId - 二维码ID
   * @returns Promise<{ status: string, token?: string, userInfo?: Object }>
   *          status: waiting|scanned|confirmed|expired|error
   */
  checkWxQrStatus(qrcodeId) {
    return request.get(`/v1/auth/wx/qrcode/status/${qrcodeId}`)
  },

  /**
   * 关闭二维码（用户取消扫码）
   * @param {string} qrcodeId - 二维码ID
   */
  closeWxQrCode(qrcodeId) {
    return request.delete(`/v1/auth/wx/qrcode/${qrcodeId}`)
  },

  // ==================== 注册相关 ====================
  /**
   * 注册
   * @param {Object} data - 用户注册信息
   */
  register(data) {
    return request.post('/v1/auth/register', data)
  },

  /**
   * 发送注册验证码
   * @param {Object} data - { phone: string }
   */
  sendRegisterCode(data) {
    return request.post('/v1/auth/sms/register/send', data)
  },

  // ==================== 其他 ====================
  /**
   * 退出登录
   */
  logout() {
    return request.post('/v1/auth/logout')
  },

  /**
   * 刷新Token
   */
  refreshToken() {
    return request.post('/v1/auth/refresh')
  },

  /**
   * 获取用户信息
   */
  getUserInfo() {
    return request.get('/v1/auth/profile')
  }
}

export default authApi
