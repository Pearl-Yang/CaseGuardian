Page({
  data: {
    categories: [
      { label: '全部', value: '' },
      { label: '刑法', value: 'criminal' },
      { label: '民法', value: 'civil' },
      { label: '行政法', value: 'administrative' },
      { label: '诉讼法', value: 'procedural' }
    ],
    currentCategory: '',
    questions: [],
    page: 1,
    hasMore: true
  },

  onLoad() {
    this.loadQuestions()
  },

  switchCategory(e) {
    const value = e.currentTarget.dataset.value
    this.setData({
      currentCategory: value,
      questions: [],
      page: 1,
      hasMore: true
    })
    this.loadQuestions()
  },

  async loadQuestions() {
    try {
      const res = await wx.request({
        url: `${getApp().globalData.apiBaseUrl}/question/list`,
        method: 'GET',
        data: {
          category: this.data.currentCategory,
          page: this.data.page,
          pageSize: 20
        },
        header: { Authorization: `Bearer ${getApp().globalData.token}` }
      })
      if (res.data.code === 200) {
        const list = (res.data.data.list || []).map(item => ({
          ...item,
          typeText: this.getTypeText(item.type),
          difficultyText: this.getDifficultyText(item.difficulty)
        }))
        this.setData({
          questions: this.data.questions.concat(list),
          hasMore: list.length === 20
        })
      }
    } catch (error) {
      console.error(error)
    }
  },

  getTypeText(type) {
    const map = { choice: '选择题', truefalse: '判断题', analysis: '案例题' }
    return map[type] || type
  },

  getDifficultyText(level) {
    const map = { 1: '入门', 2: '简单', 3: '中等', 4: '困难', 5: '专家' }
    return map[level] || '未知'
  },

  startPractice(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/practice/detail?id=${id}` })
  },

  onReachBottom() {
    if (this.data.hasMore) {
      this.setData({ page: this.data.page + 1 })
      this.loadQuestions()
    }
  }
})
