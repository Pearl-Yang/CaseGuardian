/**
 * WebSocket 钩子函数
 * 用于前端连接 WebSocket 接收实时消息推送
 */
import { ref, onMounted, onUnmounted } from 'vue'
import { ElNotification } from 'element-plus'

// WebSocket 实例
let ws = null
let reconnectTimer = null
let heartbeatTimer = null

// 连接状态
const isConnected = ref(false)
const connectionStatus = ref('disconnected')

// 消息队列
const messageQueue = ref([])

// 消息处理函数
const messageHandlers = new Map()

// 当前用户ID
let currentUserId = null

/**
 * 初始化 WebSocket 连接
 * @param {number} userId - 当前用户ID
 * @param {string} wsUrl - WebSocket 服务器地址（可选）
 */
export function useWebSocket(userId, wsUrl = null) {
  currentUserId = userId

  const baseUrl = wsUrl || getWebSocketUrl()

  const connect = () => {
    if (ws && ws.readyState === WebSocket.OPEN) {
      console.log('WebSocket 已连接')
      return
    }

    try {
      console.log('正在连接 WebSocket...', baseUrl)
      ws = new WebSocket(baseUrl)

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

        // 如果有用户ID，发送认证消息
        if (currentUserId) {
          sendMessage({
            type: 'AUTH',
            userId: currentUserId,
            timestamp: Date.now()
          })
        }

        // 处理队列中的消息
        flushMessageQueue()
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

        // 自动重连（如果不是正常关闭）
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
   * 断开 WebSocket 连接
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
    } else {
      // 消息加入队列，等连接恢复后发送
      messageQueue.value.push(message)
      return false
    }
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

    // 根据消息类型显示通知
    switch (type) {
      case 'CROSS_DEPT_MESSAGE':
        showNotification('跨部门消息', data?.messageTitle || '收到新消息', 'info')
        break
      case 'WARNING_ALERT':
        showNotification('预警提醒', msgContent || '案件预警', 'warning')
        break
      case 'TODO_REMINDER':
        showNotification('待办提醒', msgContent || '有待办事项', 'info')
        break
      case 'CASE_UPDATE':
        showNotification('案件更新', msgContent || '案件有更新', 'info')
        break
      case 'SYSTEM_NOTIFICATION':
        showNotification('系统通知', msgContent || '系统消息', 'info')
        break
      case 'WARNING_LEVEL_CHANGE':
        showNotification('预警级别变更', msgContent || '案件预警级别发生变化', 'warning')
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
   * 订阅跨部门消息
   */
  const subscribeToCrossDeptMessages = (handler) => {
    return onMessage('CROSS_DEPT_MESSAGE', handler)
  }

  /**
   * 订阅预警提醒
   */
  const subscribeToWarnings = (handler) => {
    return onMessage('WARNING_ALERT', handler)
  }

  /**
   * 订阅待办提醒
   */
  const subscribeToTodos = (handler) => {
    return onMessage('TODO_REMINDER', handler)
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
   * 处理队列中的消息
   */
  const flushMessageQueue = () => {
    while (messageQueue.value.length > 0) {
      const message = messageQueue.value.shift()
      sendMessage(message)
    }
  }

  /**
   * 获取 WebSocket URL
   */
  const getWebSocketUrl = () => {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const host = window.location.host
    return `${protocol}//${host}/ws/messages`
  }

  return {
    // 连接状态
    isConnected,
    connectionStatus,

    // 连接管理
    connect,
    disconnect,

    // 发送消息
    sendMessage,

    // 订阅消息
    onMessage,
    subscribeToCrossDeptMessages,
    subscribeToWarnings,
    subscribeToTodos,

    // 工具
    getWebSocketUrl
  }
}

/**
 * 简易的全局 WebSocket 钩子
 * 无需传入 userId，从 localStorage 获取
 */
export function useGlobalWebSocket() {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  return useWebSocket(userInfo.id)
}

export default useWebSocket
