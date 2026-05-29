Page({
  data: {
    activeTab: 'total',
    totalRank: [],
    weeklyRank: []
  },

  onLoad() {
    this.loadRank('total')
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
    if (tab === 'total' && this.data.totalRank.length === 0) {
      this.loadRank('total')
    } else if (tab === 'weekly' && this.data.weeklyRank.length === 0) {
      this.loadRank('weekly')
    }
  },

  async loadRank(type) {
    try {
      const res = await wx.request({
        url: `${getApp().globalData.apiBaseUrl}/rank/list`,
        method: 'GET',
        data: { type },
        header: { Authorization: `Bearer ${getApp().globalData.token}` }
      })
      if (res.data.code === 200) {
        const key = type === 'total' ? 'totalRank' : 'weeklyRank'
        this.setData({ [key]: res.data.data.list || [] })
      }
    } catch (error) {
      console.error(error)
    }
  }
})
