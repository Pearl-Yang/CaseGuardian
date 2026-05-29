Page({
  data: {
    userInfo: {},
    stats: {
      totalScore: 0,
      participationCount: 0,
      correctRate: 0,
      rank: 0
    }
  },

  onShow() {
    this.getUserInfo()
    this.loadStats()
  },

  getUserInfo() {
    const userInfo = wx.getStorageSync('userInfo') || {}
    this.setData({ userInfo })
  },

  async loadStats() {
    try {
      const res = await wx.request({
        url: `${getApp().globalData.apiBaseUrl}/user/my-stats`,
        method: 'GET',
        header: { Authorization: `Bearer ${getApp().globalData.token}` }
      })
      if (res.data.code === 200) {
        this.setData({ stats: res.data.data })
      }
    } catch (error) {
      console.error(error)
    }
  },

  goToWrongBook() {
    wx.navigateTo({ url: '/pages/practice/wrong' })
  },

  goToHistory() {
    wx.navigateTo({ url: '/pages/user/history' })
  },

  goToSettings() {
    wx.showToast({ title: '功能开发中', icon: 'none' })
  },

  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          getApp().removeToken()
          wx.reLaunch({ url: '/pages/login/login' })
        }
      }
    })
  }
})
