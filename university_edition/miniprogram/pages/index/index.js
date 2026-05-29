Page({
  data: {
    banners: [
      { id: 1, image: '/static/banner1.jpg' },
      { id: 2, image: '/static/banner2.jpg' }
    ],
    hotCompetitions: [],
    progress: {
      todayStudy: 0,
      weekStudy: 0,
      totalStudy: 0
    }
  },

  onShow() {
    this.loadCompetitions()
    this.loadProgress()
  },

  async loadCompetitions() {
    try {
      const res = await wx.request({
        url: `${getApp().globalData.apiBaseUrl}/competition/hot`,
        method: 'GET',
        header: { Authorization: `Bearer ${getApp().globalData.token}` }
      })
      if (res.data.code === 200) {
        const list = (res.data.data.list || []).map(item => ({
          ...item,
          statusText: this.getStatusText(item.status)
        }))
        this.setData({ hotCompetitions: list })
      }
    } catch (error) {
      console.error(error)
    }
  },

  async loadProgress() {
    try {
      const res = await wx.request({
        url: `${getApp().globalData.apiBaseUrl}/user/study-progress`,
        method: 'GET',
        header: { Authorization: `Bearer ${getApp().globalData.token}` }
      })
      if (res.data.code === 200) {
        this.setData({ progress: res.data.data })
      }
    } catch (error) {
      console.error(error)
    }
  },

  getStatusText(status) {
    const map = { pending: '报名中', ongoing: '进行中', finished: '已结束' }
    return map[status] || status
  },

  goPractice() {
    wx.switchTab({ url: '/pages/practice/practice' })
  },

  goContest() {
    wx.switchTab({ url: '/pages/contest/contest' })
  },

  goRank() {
    wx.switchTab({ url: '/pages/rank/rank' })
  },

  goWrongBook() {
    wx.navigateTo({ url: '/pages/practice/wrong' })
  },

  viewCompetition(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/contest/detail?id=${id}` })
  }
})
