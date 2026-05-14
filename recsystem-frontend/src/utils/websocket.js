/**
 * WebSocket客户端
 * 用于实时聊天通信
 */
class ChatWebSocketClient {
  constructor() {
    this.ws = null
    this.token = null
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 10
    this.reconnectDelay = 1000 // 初始重连延迟1秒
    this.messageHandlers = new Map()
    this.messageQueue = [] // 断线时的消息队列
    this.heartbeatTimer = null
    this.heartbeatInterval = 30000 // 心跳间隔30秒
    this.isConnected = false
  }

  /**
   * 建立WebSocket连接
   * @param {string} token - JWT Token
   */
  connect(token) {
    if (this.isConnected) {
      console.warn('WebSocket已连接')
      return
    }

    this.token = token
    
    // 构建WebSocket URL
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const host = window.location.host
    const wsUrl = `${protocol}//${host}/ws/chat?token=${token}`
    
    console.log('尝试建立WebSocket连接:', wsUrl)

    try {
      this.ws = new WebSocket(wsUrl)
      
      // 连接成功
      this.ws.onopen = () => {
        console.log('✅ WebSocket连接成功')
        this.isConnected = true
        this.reconnectAttempts = 0
        this.startHeartbeat()
        
        // 发送队列中的消息
        this.flushMessageQueue()
        
        // 触发连接成功回调
        this.emit('CONNECTED', { timestamp: Date.now() })
      }

      // 接收消息
      this.ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          console.log('📨 收到WebSocket消息:', data)
          
          // 根据消息类型分发
          const type = data.type
          if (type && this.messageHandlers.has(type)) {
            this.messageHandlers.get(type).forEach(callback => {
              try {
                callback(data)
              } catch (error) {
                console.error(`处理${type}消息回调失败:`, error)
              }
            })
          }
          
          // 触发通用消息回调
          this.emit('MESSAGE', data)
        } catch (error) {
          console.error('解析WebSocket消息失败:', error)
        }
      }

      // 连接关闭
      this.ws.onclose = (event) => {
        console.log('❌ WebSocket连接关闭:', event.code, event.reason)
        
        // 只有在真正关闭时才更新状态
        if (this.ws && this.ws.readyState === WebSocket.CLOSED) {
          this.isConnected = false
          this.stopHeartbeat()
          
          // 触发断开连接回调
          this.emit('DISCONNECTED', { code: event.code, reason: event.reason })
          
          // 尝试重连
          if (!event.wasClean) {
            this.reconnect()
          }
        }
      }

      // 连接错误
      this.ws.onerror = (error) => {
        console.error('⚠️ WebSocket错误:', error)
        this.emit('ERROR', { error })
      }
    } catch (error) {
      console.error('创建WebSocket连接失败:', error)
      this.reconnect()
    }
  }

  /**
   * 断开连接
   */
  disconnect() {
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    this.isConnected = false
    this.stopHeartbeat()
    this.reconnectAttempts = this.maxReconnectAttempts // 阻止自动重连
  }

  /**
   * 发送消息
   * @param {string} type - 消息类型
   * @param {Object} data - 消息数据
   */
  sendMessage(type, data) {
    const message = {
      type,
      ...data,
      timestamp: Date.now()
    }

    // 优先检查WebSocket实际状态
    const wsOpen = this.ws && this.ws.readyState === WebSocket.OPEN
    
    console.log('准备发送消息, isConnected:', this.isConnected, 'ws状态:', this.ws ? this.ws.readyState : 'null', 'wsOpen:', wsOpen)

    if (wsOpen) {
      try {
        this.ws.send(JSON.stringify(message))
        console.log('✅ 发送WebSocket消息:', message)
        // 同步更新isConnected状态
        if (!this.isConnected) {
          this.isConnected = true
        }
      } catch (error) {
        console.error('发送消息失败:', error)
        this.queueMessage(message)
      }
    } else {
      console.warn('⚠️ WebSocket未连接，消息已加入队列', {
        isConnected: this.isConnected,
        wsExists: !!this.ws,
        wsReadyState: this.ws ? this.ws.readyState : 'N/A'
      })
      this.queueMessage(message)
    }
  }

  /**
   * 注册消息监听器
   * @param {string} type - 消息类型
   * @param {Function} callback - 回调函数
   */
  onMessage(type, callback) {
    if (!this.messageHandlers.has(type)) {
      this.messageHandlers.set(type, [])
    }
    this.messageHandlers.get(type).push(callback)
  }

  /**
   * 移除消息监听器
   * @param {string} type - 消息类型
   * @param {Function} callback - 回调函数
   */
  offMessage(type, callback) {
    if (this.messageHandlers.has(type)) {
      const handlers = this.messageHandlers.get(type)
      const index = handlers.indexOf(callback)
      if (index > -1) {
        handlers.splice(index, 1)
      }
    }
  }

  /**
   * 触发事件
   * @param {string} type - 事件类型
   * @param {*} data - 事件数据
   */
  emit(type, data) {
    if (this.messageHandlers.has(type)) {
      this.messageHandlers.get(type).forEach(callback => {
        try {
          callback(data)
        } catch (error) {
          console.error(`触发${type}事件回调失败:`, error)
        }
      })
    }
  }

  /**
   * 重连（指数退避）
   */
  reconnect() {
    if (this.reconnectAttempts >= this.maxReconnectAttempts) {
      console.error('达到最大重连次数，停止重连')
      this.emit('RECONNECT_FAILED', { attempts: this.reconnectAttempts })
      return
    }

    this.reconnectAttempts++
    const delay = this.reconnectDelay * Math.pow(2, this.reconnectAttempts - 1)
    
    console.log(`${delay}ms后尝试第${this.reconnectAttempts}次重连...`)
    
    setTimeout(() => {
      if (this.token) {
        this.connect(this.token)
      }
    }, delay)
  }

  /**
   * 启动心跳
   */
  startHeartbeat() {
    this.stopHeartbeat()
    this.heartbeatTimer = setInterval(() => {
      if (this.isConnected) {
        this.sendMessage('PING', {})
      }
    }, this.heartbeatInterval)
  }

  /**
   * 停止心跳
   */
  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  /**
   * 将消息加入队列
   * @param {Object} message - 消息对象
   */
  queueMessage(message) {
    this.messageQueue.push(message)
    // 限制队列长度
    if (this.messageQueue.length > 100) {
      this.messageQueue.shift()
    }
  }

  /**
   * 发送队列中的消息
   */
  flushMessageQueue() {
    while (this.messageQueue.length > 0) {
      const message = this.messageQueue.shift()
      try {
        this.ws.send(JSON.stringify(message))
        console.log('发送队列消息:', message)
      } catch (error) {
        console.error('发送队列消息失败:', error)
        this.messageQueue.unshift(message) // 放回队列头部
        break
      }
    }
  }

  /**
   * 获取连接状态
   * @returns {boolean} 是否已连接
   */
  getConnectedStatus() {
    return this.isConnected
  }
}

// 创建单例
const chatWS = new ChatWebSocketClient()

export default chatWS
