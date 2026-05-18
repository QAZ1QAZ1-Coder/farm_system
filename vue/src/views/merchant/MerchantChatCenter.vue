<template>
  <div class="merchant-page">
    <div class="page-container">
    <div class="flex-layout">
      <!-- Main Content 主内容区域 -->
      <main class="main-content">
        <!-- Message Center Layout 消息中心布局 -->
        <section class="message-layout">
          <!-- Contacts List 左侧用户列表 -->
          <div class="contacts-panel">
            <div class="contacts-header">
              <h2 class="inbox-title">收件箱</h2>
              <div class="filter-tabs">
                <span :class="['filter-tab', { active: contactFilter === 'all' }]" @click="contactFilter = 'all'">全部</span>
                <span :class="['filter-tab', { active: contactFilter === 'unread' }]" @click="contactFilter = 'unread'">未读</span>
              </div>
            </div>
            <div class="contacts-list">
              <div
                v-for="user in filteredUsers"
                :key="user.id"
                :class="['contact-item', { active: selectedUserId === user.id }]"
                @click="selectUser(user)"
              >
                <div class="contact-avatar">
                  <img :src="getUserAvatar(user.avatar)" :alt="user.name" />
                  <span :class="'online-dot'"></span>
                </div>
                <div class="contact-info">
                  <div class="contact-name-row">
                    <span class="contact-name">{{ user.name }}</span>
                    <span class="contact-time">{{ getLastMessageTime(user.id) }}</span>
                  </div>
                  <p class="contact-preview">{{ getLastMessagePreview(user.id) }}</p>
                </div>
                <span v-if="getUnreadCount(user.id) > 0" class="unread-badge">{{ getUnreadCount(user.id) }}</span>
              </div>

              <div v-if="filteredUsers.length === 0" class="empty-contacts">
                <span class="material-symbols-outlined empty-icon">forum</span>
                <p>暂无消息记录</p>
              </div>
            </div>
          </div>

          <!-- Chat Window 聊天窗口 -->
          <div class="chat-panel">
            <div class="chat-header" v-if="selectedUser">
              <div class="chat-user">
                <img class="chat-avatar" :src="getUserAvatar(selectedUser.avatar)" :alt="selectedUser.name" />
                <div class="chat-user-info">
                  <h3 class="chat-user-name">{{ selectedUser.name }}</h3>
                  <div class="chat-status">
                    <span class="status-dot online"></span>
                    <span>在线</span>
                  </div>
                </div>
              </div>
              <div class="chat-actions">
                <button class="chat-action-btn" @click="viewUserOrders">
                  <span class="material-symbols-outlined">shopping_bag</span>
                </button>
                <button class="chat-action-btn">
                  <span class="material-symbols-outlined">more_vert</span>
                </button>
              </div>
            </div>

            <div v-else class="no-chat-selected">
              <span class="material-symbols-outlined">chat_bubble_outline</span>
              <p>请选择一个用户开始对话</p>
            </div>

            <div class="message-stream" ref="messageStream" v-if="selectedUser">
              <div class="date-divider">
                <span>今天</span>
              </div>

              <div
                v-for="message in currentMessages"
                :key="message.id"
                :class="['message', message.merchantId ? 'sent' : 'received']"
              >
                <img v-if="!message.merchantId" class="message-avatar" :src="getUserAvatar(selectedUser.avatar)" :alt="selectedUser.name" />
                <div :class="['message-bubble', message.merchantId ? 'sent' : 'received']">
                  <div class="message-text">{{ message.content || message.title }}</div>

                  <div v-if="message.orderId && getOrderByMessage(message.orderId)" class="product-card">
                    <img class="product-img" :src="getImageUrl(getOrderByMessage(message.orderId).goodsImg)" :alt="getOrderByMessage(message.orderId).goodsName" />
                    <div class="product-info">
                      <p class="product-title">{{ getOrderByMessage(message.orderId).goodsName }}</p>
                      <p class="product-origin">订单号：{{ getOrderByMessage(message.orderId).orderNo }}</p>
                      <p class="product-price">¥{{ (getOrderByMessage(message.orderId).total || getOrderByMessage(message.orderId).price || 0).toFixed(2) }}</p>
                    </div>
                  </div>

                  <div :class="['message-meta', message.merchantId ? '' : 'single']">
                    <span class="message-time">{{ formatMessageTime(message.time) }}</span>
                    <span v-if="message.merchantId" class="material-symbols-outlined read-status">done_all</span>
                  </div>
                </div>
                <div v-if="message.merchantId" class="message-avatar sent-avatar">MY</div>
              </div>

              <div v-if="currentMessages.length === 0" class="empty-messages">
                <span class="material-symbols-outlined">mail</span>
                <p>暂无与该用户的聊天记录</p>
              </div>
            </div>

            <div class="chat-input-area" v-if="selectedUser">
              <div class="input-actions">
                <button class="input-action-btn">
                  <span class="material-symbols-outlined">add_circle</span>
                </button>
                <button class="input-action-btn">
                  <span class="material-symbols-outlined">mood</span>
                </button>
              </div>
              <div class="input-wrapper">
                <textarea
                  v-model="messageInput"
                  class="message-input"
                  placeholder="输入您的回复..."
                  rows="1"
                  @keydown.enter.exact.prevent="sendMessage"
                  @input="autoResize"
                ></textarea>
              </div>
              <button class="send-btn" @click="sendMessage" :disabled="!messageInput.trim()">
                <span class="material-symbols-outlined">send</span>
              </button>
            </div>
          </div>

          <!-- Detail Sidebar 右侧详情栏 -->
          <div class="detail-sidebar" v-if="selectedUser">
            <div class="merchant-profile">
              <img class="merchant-logo" :src="getUserAvatar(selectedUser.avatar)" :alt="selectedUser.name" />
              <h3 class="merchant-name">{{ selectedUser.name }}</h3>
              <p class="merchant-badge">用户</p>
            </div>

            <div class="info-section">
              <h4 class="section-title">用户信息</h4>
              <div class="info-list">
                <div class="info-item">
                  <span class="material-symbols-outlined">phone</span>
                  <span>{{ selectedUser.phone || '-' }}</span>
                </div>
                <div class="info-item">
                  <span class="material-symbols-outlined">location_on</span>
                  <span>{{ selectedUser.address || '地址信息' }}</span>
                </div>
                <div class="info-item">
                  <span class="material-symbols-outlined">shopping_cart</span>
                  <span>{{ getUserOrderCount(selectedUser.id) }} 笔订单</span>
                </div>
              </div>
            </div>

            <div class="info-section">
              <h4 class="section-title">最近订单</h4>
              <div class="order-list">
                <div v-for="order in recentOrders" :key="order.id" class="order-item" @click="viewOrderDetail(order)">
                  <div class="order-icon">
                    <span class="material-symbols-outlined">shopping_bag</span>
                  </div>
                  <div class="order-info">
                    <p class="order-id">#{{ order.orderNo?.substring(0, 10) || order.id }}</p>
                    <p class="order-status">¥{{ (order.total || order.price || 0).toFixed(2) }} • {{ order.status }}</p>
                  </div>
                </div>
              </div>
              <div v-if="recentOrders.length === 0" class="no-orders">
                <p>暂无订单记录</p>
              </div>
            </div>

            <button class="block-btn" @click="viewUserOrders">
              <span class="material-symbols-outlined">list_alt</span>
              查看所有订单
            </button>
          </div>
        </section>
      </main>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()

const users = ref([])
const messages = ref([])
const orders = ref([])
const selectedUserId = ref(null)
const contactFilter = ref('all')
const messageInput = ref('')
const messageStream = ref(null)

const merchantInfo = ref({})

const getMerchantInfo = () => {
  const merchantStr = localStorage.getItem('system-merchant')
  try {
    return merchantStr ? JSON.parse(merchantStr) : {}
  } catch (e) {
    return {}
  }
}

const filteredUsers = computed(() => {
  let userList = users.value

  if (contactFilter.value === 'unread') {
    userList = userList.filter(u => getUnreadCount(u.id) > 0)
  }

  return userList
})

const selectedUser = computed(() => {
  return users.value.find(u => u.id === selectedUserId.value)
})

const currentMessages = computed(() => {
  if (!selectedUserId.value) return []

  return messages.value
    .filter(msg => {
      // 筛选与该用户相关的消息
      return msg.userId === selectedUserId.value ||
             (msg.orderId && orders.value.find(o =>
               o.id === msg.orderId && o.userId === selectedUserId.value
             ))
    })
    .sort((a, b) => new Date(a.time || a.createTime || 0) - new Date(b.time || b.createTime || 0))
})

const recentOrders = computed(() => {
  if (!selectedUserId.value) return []

  return orders.value
    .filter(order => order.userId === selectedUserId.value)
    .sort((a, b) => new Date(b.createTime || b.time) - new Date(a.createTime || a.time))
    .slice(0, 5)
})

const loadMessages = async () => {
  try {
    const res = await request.get('/api/notice/selectAll')

    if (res.code === '200' && res.data) {
      messages.value = Array.isArray(res.data) ? res.data : []
    }
  } catch (err) {
    console.error('加载消息失败:', err)
  }
}

const loadOrders = async () => {
  try {
    const res = await request.get('/api/merchant/orders/selectAll')

    if (res.code === '200' && res.data) {
      const data = res.data
      orders.value = Array.isArray(data.list) ? data.list : Array.isArray(data) ? data : []
    }
  } catch (err) {
    console.error('加载订单失败:', err)
  }
}

const buildUserListFromData = () => {
  const userMap = new Map()

  // 方式1: 从订单中获取所有购买过该商家商品的用户
  for (const order of orders.value) {
    if (order.userId && !userMap.has(order.userId)) {
      userMap.set(order.userId, {
        id: order.userId,
        name: order.userName || `用户${order.userId}`,
        avatar: '',
        phone: order.phone || '',
        address: order.fullAddress || `${order.province || ''}${order.city || ''}${order.district || ''}`
      })
    }
  }

  // 方式2: 从消息中补充用户信息
  for (const msg of messages.value) {
    if (msg.userId && !userMap.has(msg.userId)) {
      userMap.set(msg.userId, {
        id: msg.userId,
        name: `用户${msg.userId}`,
        avatar: '',
        phone: '',
        address: ''
      })
    }
  }

  users.value = Array.from(userMap.values())
}

const selectUser = (user) => {
  selectedUserId.value = user.id

  markMessagesAsRead(user.id)

  nextTick(() => {
    scrollToBottom()
  })
}

const markMessagesAsRead = async (userId) => {
  try {
    const unreadMessages = messages.value.filter(
      msg => !msg.isRead && msg.userId === userId
    )

    for (const msg of unreadMessages) {
      await request.put('/api/notice/update', {
        ...msg,
        isRead: 1
      })
      msg.isRead = 1
    }
  } catch (err) {
    console.error('标记已读失败:', err)
  }
}

const getUnreadCount = (userId) => {
  return messages.value.filter(
    msg => !msg.isRead && msg.userId === userId
  ).length
}

const getLastMessageTime = (userId) => {
  const msgList = messages.value.filter(msg => msg.userId === userId)

  if (msgList.length === 0) return ''

  const lastMsg = msgList.sort((a, b) => new Date(b.time || b.createTime) - new Date(a.time || a.createTime))[0]
  return formatRelativeTime(lastMsg.time || lastMsg.createTime)
}

const getLastMessagePreview = (userId) => {
  const msgList = messages.value.filter(msg => msg.userId === userId)

  if (msgList.length === 0) return '暂无消息'

  const lastMsg = msgList.sort((a, b) => new Date(b.time || b.createTime) - new Date(a.time || a.createTime))[0]
  return (lastMsg.content || lastMsg.title || '').length > 30
    ? (lastMsg.content || lastMsg.title).substring(0, 30) + '...'
    : (lastMsg.content || lastMsg.title || '暂无消息')
}

const getOrderByMessage = (orderId) => {
  return orders.value.find(o => o.id === orderId || o.orderNo === orderId)
}

const getUserOrderCount = (userId) => {
  return orders.value.filter(o => o.userId === userId).length
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

const formatMessageTime = (time) => {
  if (!time) return ''
  return time.substring(11, 16)
}

const formatRelativeTime = (time) => {
  if (!time) return ''

  const now = new Date()
  const msgTime = new Date(time)
  const diff = now - msgTime

  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`

  return time.substring(5, 10)
}

const sendMessage = async () => {
  if (!messageInput.value.trim() || !selectedUserId.value) return

  try {
    const merchant = getMerchantInfo()

    const noticeData = {
      title: '商家回复',
      content: messageInput.value,
      time: new Date().toISOString().replace('T', ' ').substring(0, 19),
      type: 'SYSTEM',
      userId: selectedUserId.value,
      isRead: 0,
      merchantId: merchant.id,
      status: 'published'
    }

    const res = await request.post('/api/notice/add', noticeData)

    if (res.code === '200') {
      messages.value.unshift({
        id: res.data || Date.now(),
        ...noticeData
      })

      messageInput.value = ''

      ElMessage.success('回复已发送')

      nextTick(() => {
        scrollToBottom()
      })
    } else {
      ElMessage.error('发送失败')
    }
  } catch (err) {
    console.error('发送消息失败:', err)
    ElMessage.error('网络错误')
  }
}

const autoResize = (event) => {
  const textarea = event.target
  textarea.style.height = 'auto'
  textarea.style.height = textarea.scrollHeight + 'px'
}

const scrollToBottom = () => {
  if (messageStream.value) {
    messageStream.value.scrollTop = messageStream.value.scrollHeight
  }
}

const viewUserOrders = () => {
  router.push({ path: '/merchant/orders', query: { userId: selectedUserId.value } })
}

const viewOrderDetail = (order) => {
  router.push({ path: '/orderDetail', query: { id: order.id } })
}

const getUserAvatar = (avatar) => {
  if (!avatar || avatar === 'null' || avatar === 'undefined') {
    return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDgiIGhlaWdodD0iNDgiIHZpZXdCb3g9IjAgMCA0OCA0OCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPGNpcmNsZSBjeD0iMjQiIGN5PSIyNCIgcj0iMjQiIGZpbGw9IiMwNTFlMDUiLz4KPHRleHQgeD0iMjQiIHk9IjMwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMjAiIGZpbGw9IndoaXRlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIj5VPC90ZXh0Pgo8L3N2Zz4='
  }

  if (avatar.startsWith('http') || avatar.startsWith('data:')) {
    return avatar
  }

  return `/api/files/avatars/${avatar}`
}

const getImageUrl = (imgPath) => {
  if (!imgPath) return '/default-product.png'
  return imgPath.startsWith('http') ? imgPath : `/api/files/preview/${imgPath}`
}

onMounted(async () => {
  merchantInfo.value = getMerchantInfo()

  await Promise.all([
    loadMessages(),
    loadOrders()
  ])

  buildUserListFromData()

  // 自动选择第一个用户
  if (users.value.length > 0) {
    selectUser(users.value[0])
  }
})
</script>

<style scoped>
.merchant-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl);
}

.page-container {
  max-width: var(--content-max-width);
  margin: 0 auto;
}

.message-center-app {
  min-height: calc(100vh - 60px);
  background: var(--bg-page);
}

.flex-layout {
  display: flex;
  min-height: calc(100vh - 60px);
  overflow: hidden;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px);
  overflow: hidden;
}

.message-layout {
  display: flex;
  flex: 1;
  height: calc(100vh - 60px);
  overflow: hidden;
}

.contacts-panel {
  width: 320px;
  background-color: #faf9f4;
  border-right: 1px solid rgba(195, 200, 189, 0.1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.contacts-header {
  padding: 1.5rem 1.5rem 0.5rem;
}

.inbox-title {
  font-size: 1.125rem;
  font-weight: 700;
  margin-bottom: 0.75rem;
  color: #051e05;
}

.filter-tabs {
  display: flex;
  gap: 0.5rem;
}

.filter-tab {
  padding: 0.375rem 0.75rem;
  font-size: 0.6875rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.03em;
  color: #73796f;
  background-color: transparent;
  border: 1px solid rgba(195, 200, 189, 0.3);
  border-radius: 9999px;
  cursor: pointer;
  transition: all 0.2s;
}

.filter-tab.active {
  background-color: #051e05;
  color: white;
  border-color: #051e05;
}

.contacts-list {
  flex: 1;
  overflow-y: auto;
  padding: 0.5rem 0;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.875rem 1.5rem;
  cursor: pointer;
  transition: background-color 0.15s;
  position: relative;
}

.contact-item:hover {
  background-color: rgba(215, 227, 208, 0.3);
}

.contact-item.active {
  background-color: rgba(215, 227, 208, 0.5);
}

.contact-avatar {
  position: relative;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
}

.contact-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.online-dot,
.offline-dot {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  border: 2px solid white;
}

.online-dot {
  background-color: #22c55e;
}

.offline-dot {
  background-color: #94a3b8;
}

.contact-info {
  flex: 1;
  min-width: 0;
}

.contact-name-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.125rem;
}

.contact-name {
  font-size: 0.875rem;
  font-weight: 600;
  color: #1a1c19;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.contact-time {
  font-size: 0.6875rem;
  color: #94a3b8;
  flex-shrink: 0;
  margin-left: 0.5rem;
}

.contact-preview {
  font-size: 0.75rem;
  color: #6b7280;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.unread-badge {
  position: absolute;
  top: 0.75rem;
  right: 1rem;
  background-color: #dc2626;
  color: white;
  font-size: 0.625rem;
  font-weight: 700;
  padding: 0.125rem 0.375rem;
  border-radius: 9999px;
  min-width: 18px;
  text-align: center;
}

.empty-contacts {
  text-align: center;
  padding: 3rem 1.5rem;
  color: #94a3b8;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 0.5rem;
}

.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: white;
  overflow: hidden;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid rgba(195, 200, 189, 0.15);
  background-color: white;
}

.chat-user {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.chat-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.chat-user-info {
  display: flex;
  flex-direction: column;
}

.chat-user-name {
  font-size: 0.9375rem;
  font-weight: 600;
  color: #1a1c19;
}

.chat-status {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  font-size: 0.75rem;
  color: #22c55e;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #22c55e;
}

.status-dot.online {
  background-color: #22c55e;
}

.chat-actions {
  display: flex;
  gap: 0.25rem;
}

.chat-action-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  transition: all 0.2s;
}

.chat-action-btn:hover {
  background-color: #f3f4f6;
  color: #1a1c19;
}

.no-chat-selected {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  gap: 1rem;
}

.no-chat-selected .material-symbols-outlined {
  font-size: 4rem;
  opacity: 0.3;
}

.message-stream {
  flex: 1;
  overflow-y: auto;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.date-divider {
  text-align: center;
  position: relative;
  margin: 0.5rem 0;
}

.date-divider span {
  background-color: #f3f4f6;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.6875rem;
  font-weight: 500;
  color: #6b7280;
}

.message {
  display: flex;
  align-items: flex-end;
  gap: 0.5rem;
  max-width: 80%;
}

.message.sent {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message.received {
  align-self: flex-start;
}

.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.message-avatar.sent-avatar {
  background-color: #051e05;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.625rem;
  font-weight: 700;
}

.message-bubble {
  max-width: 100%;
  padding: 0.875rem 1rem;
  border-radius: 18px;
  position: relative;
}

.message-bubble.sent {
  background-color: #051e05;
  color: white;
  border-bottom-right-radius: 6px;
}

.message-bubble.received {
  background-color: #f3f4f6;
  color: #1a1c19;
  border-bottom-left-radius: 6px;
}

.message-text {
  font-size: 0.875rem;
  line-height: 1.5;
  word-break: break-word;
}

.product-card {
  display: flex;
  gap: 0.75rem;
  padding: 0.75rem;
  background-color: rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  margin-top: 0.75rem;
}

.message-bubble.received .product-card {
  background-color: white;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.product-img {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
}

.product-info {
  flex: 1;
}

.product-title {
  font-size: 0.8125rem;
  font-weight: 600;
  margin-bottom: 0.25rem;
}

.product-origin {
  font-size: 0.6875rem;
  opacity: 0.7;
  margin-bottom: 0.25rem;
}

.product-price {
  font-size: 0.875rem;
  font-weight: 700;
  color: inherit;
}

.message-meta {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  margin-top: 0.375rem;
  font-size: 0.625rem;
  opacity: 0.6;
}

.message-meta.single {
  justify-content: flex-start;
}

.read-status {
  font-size: 14px;
}

.empty-messages {
  text-align: center;
  padding: 3rem 1rem;
  color: #94a3b8;
}

.empty-messages .material-symbols-outlined {
  font-size: 3rem;
  margin-bottom: 0.5rem;
  opacity: 0.3;
}

.chat-input-area {
  display: flex;
  align-items: flex-end;
  gap: 0.5rem;
  padding: 1rem 1.5rem;
  border-top: 1px solid rgba(195, 200, 189, 0.15);
  background-color: white;
}

.input-actions {
  display: flex;
  gap: 0.25rem;
}

.input-action-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  transition: all 0.2s;
}

.input-action-btn:hover {
  background-color: #f3f4f6;
  color: #1a1c19;
}

.input-wrapper {
  flex: 1;
}

.message-input {
  width: 100%;
  border: 1px solid rgba(195, 200, 189, 0.3);
  border-radius: 20px;
  padding: 0.625rem 1rem;
  font-size: 0.875rem;
  resize: none;
  outline: none;
  font-family: inherit;
  max-height: 120px;
  overflow-y: auto;
  transition: border-color 0.2s;
}

.message-input:focus {
  border-color: #051e05;
}

.send-btn {
  width: 40px;
  height: 40px;
  border: none;
  background-color: #051e05;
  color: white;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.send-btn:hover:not(:disabled) {
  background-color: #14532d;
  transform: scale(1.05);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.detail-sidebar {
  width: 280px;
  background-color: #faf9f4;
  border-left: 1px solid rgba(195, 200, 189, 0.1);
  padding: 1.5rem;
  overflow-y: auto;
}

.merchant-profile {
  text-align: center;
  margin-bottom: 1.5rem;
}

.merchant-logo {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 0.75rem;
  border: 3px solid white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.merchant-name {
  font-size: 1rem;
  font-weight: 700;
  color: #1a1c19;
  margin-bottom: 0.25rem;
}

.merchant-badge {
  font-size: 0.6875rem;
  color: #6b7280;
  background-color: #e5e7eb;
  padding: 0.125rem 0.5rem;
  border-radius: 9999px;
  display: inline-block;
}

.info-section {
  margin-bottom: 1.5rem;
}

.section-title {
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.03em;
  color: #6b7280;
  margin-bottom: 0.75rem;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.8125rem;
  color: #434840;
}

.info-item .material-symbols-outlined {
  font-size: 16px;
  color: #6b7280;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.625rem;
  background-color: white;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.order-item:hover {
  background-color: #f0fdf4;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
}

.order-icon {
  width: 36px;
  height: 36px;
  background-color: #f0fdf4;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #16a34a;
}

.order-icon .material-symbols-outlined {
  font-size: 18px;
}

.order-info {
  flex: 1;
}

.order-id {
  font-size: 0.75rem;
  font-weight: 600;
  color: #1a1c19;
}

.order-status {
  font-size: 0.6875rem;
  color: #6b7280;
}

.no-orders {
  text-align: center;
  padding: 1rem;
  color: #94a3b8;
  font-size: 0.8125rem;
}

.block-btn {
  width: 100%;
  padding: 0.75rem;
  background-color: #051e05;
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 0.8125rem;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  transition: all 0.2s;
}

.block-btn:hover {
  background-color: #14532d;
}

@media (max-width: 1024px) {
  .detail-sidebar {
    display: none;
  }

  .contacts-panel {
    width: 280px;
  }
}

@media (max-width: 768px) {
  .contacts-panel {
    width: 240px;
  }
}
</style>