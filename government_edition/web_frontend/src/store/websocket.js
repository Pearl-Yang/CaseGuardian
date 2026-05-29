import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElNotification } from 'element-plus'
import { useAppStore } from './app'

export const useWebSocketStore = defineStore('websocket', () => {
  // WebSocket 连接状态
  const isConnected = ref(false)
  const connectionStatus = ref('disconnected') // disconnected, connecting, connected, error

  // WebSocket 实例
  let ws = null
  let reconnectTimer = null
  let heartbeatTimer = null

  // 消息相关
  const crossDeptMessages = ref([])
  const warningAlerts = ref([])
  const todoReminders = ref([])
  const systemNotifications = ref([])

  // 未读计数
  const unreadCrossDeptCount = computed(() =>
    crossDeptMessages.value.filter(m => !m.read).length
  )
  const unreadWarningCount = computed(() =>
    warningAlerts.value.filter(w => !w.read).length
  )
  const unreadTodoCount = computed(() =>
    todoReminders.value.filter(t => !t.read).length
  )

  // 消息处理函数
  const messageHandlers = new Map()

  /**
   * 获取 WebSocket URL
   */
  const getWebSocketUrl = () => {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const host = window.location.host
    return `${protocol}//${host}/ws/messages`
  }

  /**
   * 连接 WebSocket
   */
  const connect = () => {
    if (ws && ws.readyState === WebSocket.OPEN) {
      console.log('WebSocket 已连接')
      return
    }

    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    if (!userInfo.id) {
      console.log('未登录，不建立 WebSocket 连接')
      return
    }

    connectionStatus.value = 'connecting'

    try {
      ws = new WebSocket(getWebSocketUrl())

      ws.onopen = () => {
        console.log('WebSocket 连接成功')
        isConnected.value = true
        connectionStatus.value = 'connected'

        // 清除重连定时器
        if (reconnectTimer) {
          clearTimeout(reconnectTimer)
          reconnectTimer = null
        }

        // 启动心跳
        startHeartbeat()

        // 发送认证消息
        sendMessage({
          type: 'AUTH',
          userId: userInfo.id,
          timestamp: Date.now()
        })
      }

      ws.onmessage = (event) => {
        try {
          const message = JSON.parse(event.data)
          handleMessage(message)
        } catch (e) {
          console.error('解析 WebSocket 消息失败:', e)
        }
      }

      ws.onerror = (error) => {
        console.error('WebSocket 错误:', error)
        connectionStatus.value = 'error'
      }

      ws.onclose = (event) => {
        console.log('WebSocket 连接关闭:', event.code, event.reason)
        isConnected.value = false
        connectionStatus.value = 'disconnected'

        // 停止心跳
        stopHeartbeat()

        // 自动重连
        if (event.code !== 1000 && event.code !== 1001) {
          scheduleReconnect()
        }
      }
    } catch (error) {
      console.error('创建 WebSocket 连接失败:', error)
      scheduleReconnect()
    }
  }

  /**
   * 断开连接
   */
  const disconnect = () => {
    if (reconnectTimer) {
      clearTimeout(reconnectTimer)
      reconnectTimer = null
    }
    stopHeartbeat()

    if (ws) {
      ws.close(1000, '用户主动断开')
      ws = null
    }

    isConnected.value = false
    connectionStatus.value = 'disconnected'
  }

  /**
   * 发送消息
   */
  const sendMessage = (message) => {
    if (ws && ws.readyState === WebSocket.OPEN) {
      ws.send(JSON.stringify(message))
      return true
    }
    return false
  }

  /**
   * 处理收到的消息
   */
  const handleMessage = (message) => {
    console.log('收到 WebSocket 消息:', message)

    const { type, data, message: msgContent } = message

    // 调用注册的处理器
    const handlers = messageHandlers.get(type) || []
    handlers.forEach(handler => handler(message))

    // 根据消息类型处理
    switch (type) {
      case 'CONNECT':
        console.log('WebSocket 连接确认')
        break

      case 'PONG':
        // 心跳响应
        break

      case 'CROSS_DEPT_MESSAGE':
        addCrossDeptMessage(data)
        showNotification('跨部门消息', data?.messageTitle || '收到新消息', 'info')
        break

      case 'WARNING_ALERT':
        addWarningAlert(data)
        showNotification('预警提醒', msgContent || '案件预警', 'warning')
        break

      case 'TODO_REMINDER':
        addTodoReminder(data)
        showNotification('待办提醒', msgContent || '有待办事项', 'info')
        break

      case 'CASE_UPDATE':
        showNotification('案件更新', msgContent || '案件有更新', 'info')
        break

      case 'SYSTEM_NOTIFICATION':
        systemNotifications.value.unshift({
          id: Date.now(),
          title: msgContent,
          content: data,
          time: new Date(),
          read: false
        })
        showNotification('系统通知', msgContent || '系统消息', 'info')
        break

      case 'WARNING_LEVEL_CHANGE':
        addWarningAlert(data)
        showNotification('预警级别变更', msgContent || '案件预警级别发生变化', 'warning')
        break

      case 'ERROR':
        console.error('WebSocket 错误消息:', msgContent)
        break
    }
  }

  /**
   * 显示通知
   */
  const showNotification = (title, message, type = 'info') => {
    ElNotification({
      title,
      message,
      type,
      duration: 5000,
      position: 'top-right'
    })
  }

  /**
   * 添加跨部门消息
   */
  const addCrossDeptMessage = (data) => {
    const newMessage = {
      id: data?.id || Date.now(),
      messageNo: data?.messageNo,
      sourceOrgType: data?.sourceOrgType,
      sourceOrgName: data?.sourceOrgName,
      messageType: data?.messageType,
      messageTitle: data?.messageTitle,
      messageContent: data?.messageContent,
      caseNo: data?.caseNo,
      caseId: data?.caseId,
      priority: data?.priority,
      receiveTime: data?.receiveTime || new Date(),
      read: false
    }

    crossDeptMessages.value.unshift(newMessage)

    // 保持最多100条
    if (crossDeptMessages.value.length > 100) {
      crossDeptMessages.value = crossDeptMessages.value.slice(0, 100)
    }

    // 更新 App Store 中的通知
    const appStore = useAppStore()
    appStore.addNotification({
      title: '【跨部门】' + newMessage.messageTitle,
      content: newMessage.messageContent,
      type: 'info',
      important: newMessage.priority === 'URGENT' || newMessage.priority === 'HIGH'
    })
  }

  /**
   * 添加预警提醒
   */
  const addWarningAlert = (data) => {
    const newAlert = {
      id: data?.supervisionCaseId || Date.now(),
      caseNo: data?.caseNo,
      caseName: data?.caseName,
      warningLevel: data?.warningLevel || data?.newWarningLevel,
      warningReason: data?.warningReason || data?.warningReasons,
      time: new Date(),
      read: false
    }

    warningAlerts.value.unshift(newAlert)

    // 保持最多50条
    if (warningAlerts.value.length > 50) {
      warningAlerts.value = warningAlerts.value.slice(0, 50)
    }

    // 更新 App Store
    const appStore = useAppStore()
    appStore.addNotification({
      title: '【预警】案件 ' + newAlert.caseNo,
      content: newAlert.warningReason || '预警级别: ' + newAlert.warningLevel,
      type: newAlert.warningLevel === 'RED' ? 'error' : 'warning',
      important: newAlert.warningLevel === 'RED' || newAlert.warningLevel === 'ORANGE'
    })
  }

  /**
   * 添加待办提醒
   */
  const addTodoReminder = (data) => {
    const newReminder = {
      id: data?.id || Date.now(),
      title: data?.title,
      todoType: data?.todoType,
      dueDate: data?.dueDate,
      caseNo: data?.caseNo,
      caseName: data?.caseName,
      time: new Date(),
      read: false
    }

    todoReminders.value.unshift(newReminder)

    // 保持最多50条
    if (todoReminders.value.length > 50) {
      todoReminders.value = todoReminders.value.slice(0, 50)
    }

    // 更新 App Store
    const appStore = useAppStore()
    appStore.addNotification({
      title: '【待办】' + newReminder.title,
      content: newReminder.caseNo ? '关联案件: ' + newReminder.caseNo : '',
      type: 'info'
    })
  }

  /**
   * 注册消息处理器
   */
  const onMessage = (type, handler) => {
    if (!messageHandlers.has(type)) {
      messageHandlers.set(type, [])
    }
    messageHandlers.get(type).push(handler)

    // 返回取消订阅函数
    return () => {
      const handlers = messageHandlers.get(type)
      const index = handlers.indexOf(handler)
      if (index > -1) {
        handlers.splice(index, 1)
      }
    }
  }

  /**
   * 启动心跳
   */
  const startHeartbeat = () => {
    stopHeartbeat()
    heartbeatTimer = setInterval(() => {
      if (ws && ws.readyState === WebSocket.OPEN) {
        sendMessage({ type: 'PING', timestamp: Date.now() })
      }
    }, 30000) // 30秒心跳
  }

  /**
   * 停止心跳
   */
  const stopHeartbeat = () => {
    if (heartbeatTimer) {
      clearInterval(heartbeatTimer)
      heartbeatTimer = null
    }
  }

  /**
   * 调度重连
   */
  const scheduleReconnect = () => {
    if (reconnectTimer) {
      return
    }

    reconnectTimer = setTimeout(() => {
      console.log('尝试重新连接 WebSocket...')
      reconnectTimer = null
      connect()
    }, 5000) // 5秒后重连
  }

  /**
   * 标记消息为已读
   */
  const markAsRead = (type, id) => {
    switch (type) {
      case 'cross_dept':
        const crossMsg = crossDeptMessages.value.find(m => m.id === id)
        if (crossMsg) crossMsg.read = true
        break
      case 'warning':
        const alert = warningAlerts.value.find(w => w.id === id)
        if (alert) alert.read = true
        break
      case 'todo':
        const todo = todoReminders.value.find(t => t.id === id)
        if (todo) todo.read = true
        break
    }
  }

  /**
   * 清空所有消息
   */
  const clearAll = () => {
    crossDeptMessages.value = []
    warningAlerts.value = []
    todoReminders.value = []
    systemNotifications.value = []
  }

  return {
    // 状态
    isConnected,
    connectionStatus,
    crossDeptMessages,
    warningAlerts,
    todoReminders,
    systemNotifications,

    // 计算属性
    unreadCrossDeptCount,
    unreadWarningCount,
    unreadTodoCount,

    // 方法
    connect,
    disconnect,
    sendMessage,
    onMessage,
    markAsRead,
    clearAll,
    getWebSocketUrl
  }
})
