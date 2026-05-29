import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElNotification } from 'element-plus'

export const useAppStore = defineStore('app', () => {
  // 全局加载状态
  const loading = ref(false)
  const loadingText = ref('加载中...')

  // 侧边栏状态
  const sidebarCollapsed = ref(localStorage.getItem('sidebar_collapsed') === 'true')

  // 通知相关
  const notifications = ref([])
  const unreadCount = computed(() => notifications.value.filter(n => !n.read).length)

  // 最近访问
  const recentVisits = ref(
    JSON.parse(localStorage.getItem('recent_visits') || '[]')
  )

  // 快捷操作历史
  const quickActions = ref([
    { id: 1, name: '新建案件', path: '/case/create', icon: 'Plus' },
    { id: 2, name: '文书上传', path: '/document/upload', icon: 'Upload' },
    { id: 3, name: '质量评查', path: '/assessment', icon: 'CircleCheck' }
  ])

  // 设置侧边栏状态
  const setSidebarCollapsed = (collapsed) => {
    sidebarCollapsed.value = collapsed
    localStorage.setItem('sidebar_collapsed', collapsed)
  }

  // 切换侧边栏
  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
    localStorage.setItem('sidebar_collapsed', sidebarCollapsed.value)
  }

  // 添加通知
  const addNotification = (notification) => {
    const newNotification = {
      id: Date.now(),
      read: false,
      time: new Date(),
      ...notification
    }
    notifications.value.unshift(newNotification)

    // 如果是重要通知，显示桌面通知
    if (notification.important) {
      ElNotification({
        title: notification.title,
        message: notification.content,
        type: notification.type || 'info',
        duration: 5000
      })
    }

    // 保持最多50条通知
    if (notifications.value.length > 50) {
      notifications.value = notifications.value.slice(0, 50)
    }

    return newNotification
  }

  // 标记通知为已读
  const markAsRead = (id) => {
    const notification = notifications.value.find(n => n.id === id)
    if (notification) {
      notification.read = true
    }
  }

  // 全部标记为已读
  const markAllAsRead = () => {
    notifications.value.forEach(n => n.read = true)
  }

  // 清空通知
  const clearNotifications = () => {
    notifications.value = []
  }

  // 删除单个通知
  const removeNotification = (id) => {
    const index = notifications.value.findIndex(n => n.id === id)
    if (index > -1) {
      notifications.value.splice(index, 1)
    }
  }

  // 添加最近访问
  const addRecentVisit = (visit) => {
    // 移除已有的相同访问
    recentVisits.value = recentVisits.value.filter(v => v.path !== visit.path)
    
    // 添加到最前面
    recentVisits.value.unshift({
      id: Date.now(),
      ...visit,
      time: new Date()
    })

    // 保持最多10条
    if (recentVisits.value.length > 10) {
      recentVisits.value = recentVisits.value.slice(0, 10)
    }

    // 保存到本地
    localStorage.setItem('recent_visits', JSON.stringify(recentVisits.value))
  }

  // 清空最近访问
  const clearRecentVisits = () => {
    recentVisits.value = []
    localStorage.removeItem('recent_visits')
  }

  // 全局提示
  const showMessage = (options) => {
    ElNotification(options)
  }

  // 成功提示
  const success = (message, title = '成功') => {
    showMessage({ type: 'success', title, message })
  }

  // 错误提示
  const error = (message, title = '错误') => {
    showMessage({ type: 'error', title, message })
  }

  // 警告提示
  const warning = (message, title = '警告') => {
    showMessage({ type: 'warning', title, message })
  }

  // 信息提示
  const info = (message, title = '提示') => {
    showMessage({ type: 'info', title, message })
  }

  // 设置全局加载状态
  const setLoading = (value, text = '加载中...') => {
    loading.value = value
    loadingText.value = text
  }

  // 初始化默认通知
  const initDefaultNotifications = () => {
    if (notifications.value.length === 0) {
      notifications.value = [
        {
          id: 1,
          title: '案件即将超期提醒',
          content: '张三盗窃案距离超期还有3天',
          time: new Date(Date.now() - 1000 * 60 * 30),
          type: 'warning',
          read: false,
          important: true
        },
        {
          id: 2,
          title: '新案件分配',
          content: '李四故意伤害案已分配给您',
          time: new Date(Date.now() - 1000 * 60 * 60 * 2),
          type: 'info',
          read: false
        },
        {
          id: 3,
          title: '评查完成通知',
          content: '王五诈骗案已完成质量评查，评分92分',
          time: new Date(Date.now() - 1000 * 60 * 60 * 24),
          type: 'success',
          read: true
        },
        {
          id: 4,
          title: '系统更新',
          content: '系统将于本周六进行版本更新',
          time: new Date(Date.now() - 1000 * 60 * 60 * 48),
          type: 'system',
          read: true
        }
      ]
    }
  }

  return {
    // 状态
    loading,
    loadingText,
    sidebarCollapsed,
    notifications,
    unreadCount,
    recentVisits,
    quickActions,

    // 方法
    setSidebarCollapsed,
    toggleSidebar,
    addNotification,
    markAsRead,
    markAllAsRead,
    clearNotifications,
    removeNotification,
    addRecentVisit,
    clearRecentVisits,
    showMessage,
    success,
    error,
    warning,
    info,
    setLoading,
    initDefaultNotifications
  }
})
