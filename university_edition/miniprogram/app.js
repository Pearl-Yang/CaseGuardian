App({
  globalData: {
    apiBaseUrl: 'http://localhost:8081/api',
    token: ''
  },

  onLaunch() {
    this.loadToken()
  },

  loadToken() {
    const token = wx.getStorageSync('token')
    if (token) {
      this.globalData.token = token
    }
  },

  saveToken(token) {
    this.globalData.token = token
    wx.setStorageSync('token', token)
  },

  removeToken() {
    this.globalData.token = ''
    wx.removeStorageSync('token')
  }
})
