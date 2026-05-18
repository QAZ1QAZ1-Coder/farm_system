<template>
  <div class="message-center-app">
    <div class="flex-layout">
      <!-- Main Content 主内容区域 -->
      <main class="main-content">
        <!-- Message Center Layout 消息中心布局 -->
        <section class="message-layout">
          <!-- Contacts List 左侧联系人列表 -->
          <div class="contacts-panel">
            <div class="contacts-header">
              <h2 class="inbox-title">收件箱</h2>
              <div class="filter-tabs">
                <span :class="['filter-tab', { active: contactFilter === 'all' }]" @click="contactFilter = 'all'">全部</span>
                <span :class="['filter-tab', { active: contactFilter === 'unread' }]" @click="contactFilter = 'unread'">未读</span>
                <span :class="['filter-tab', { active: contactFilter === 'order' }]" @click="contactFilter = 'order'">订单相关</span>
              </div>
            </div>
            <div class="contacts-list">
              <!-- Contact Item - 遍历商家列表 -->
              <div
                v-for="merchant in filteredMerchants"
                :key="merchant.id"
                :class="['contact-item', { active: selectedMerchantId === merchant.id }]"
                @click="selectMerchant(merchant)"
              >
                <div class="contact-avatar">
                  <img :src="getMerchantLogo(merchant.logo)" :alt="merchant.name" />
                  <span :class="merchant.online ? 'online-dot' : 'offline-dot'"></span>
                </div>
                <div class="contact-info">
                  <div class="contact-name-row">
                    <span class="contact-name">{{ merchant.name }}</span>
                    <span class="contact-time">{{ getLastMessageTime(merchant.id) }}</span>
                  </div>
                  <p class="contact-preview">{{ getLastMessagePreview(merchant.id) }}</p>
                </div>
                <span v-if="getUnreadCount(merchant.id) > 0" class="unread-badge">{{ getUnreadCount(merchant.id) }}</span>
              </div>

              <!-- 空状态 -->
              <div v-if="filteredMerchants.length === 0" class="empty-contacts">
                <span class="material-symbols-outlined empty-icon">forum</span>
                <p>暂无消息记录</p>
              </div>
            </div>
          </div>

          <!-- Chat Window 聊天窗口 -->
          <div class="chat-panel">
            <!-- Chat Header -->
            <div class="chat-header" v-if="selectedMerchant">
              <div class="chat-user">
                <img class="chat-avatar" :src="getMerchantLogo(selectedMerchant.logo)" :alt="selectedMerchant.name" />
                <div class="chat-user-info">
                  <h3 class="chat-user-name">{{ selectedMerchant.name }}</h3>
                  <div class="chat-status">
                    <span class="status-dot online"></span>
                    <span>{{ selectedMerchant.online ? '在线' : '离线' }}</span>
                  </div>
                </div>
              </div>
              <div class="chat-actions">
                <button class="chat-action-btn" @click="viewFlagshipStore">
                  <span class="material-symbols-outlined">storefront</span>
                </button>
                <button class="chat-action-btn">
                  <span class="material-symbols-outlined">more_vert</span>
                </button>
              </div>
            </div>

            <!-- 未选择商家的占位符 -->
            <div v-else class="no-chat-selected">
              <span class="material-symbols-outlined">chat_bubble_outline</span>
              <p>请选择一个商家开始对话</p>
            </div>

            <!-- Message Stream 消息流 -->
            <div class="message-stream" ref="messageStream" v-if="selectedMerchant">
              <div class="date-divider">
                <span>今天</span>
              </div>

              <!-- 遍历消息列表 -->
              <div
                v-for="message in currentMessages"
                :key="message.id"
                :class="['message', message.userId === userInfo.id ? 'sent' : 'received']"
              >
                <img v-if="message.userId !== userInfo.id" class="message-avatar" :src="getMerchantLogo(selectedMerchant.logo)" :alt="selectedMerchant.name" />
                <div :class="['message-bubble', message.userId === userInfo.id ? 'sent' : 'received']">
                  <div class="message-text">{{ message.content }}</div>

                  <!-- 商品卡片（如果消息包含订单信息） -->
                  <div v-if="message.orderId && getOrderByMessage(message.orderId)" class="product-card">
                    <img class="product-img" :src="getImageUrl(getOrderByMessage(message.orderId).goodsImg)" :alt="getOrderByMessage(message.orderId).goodsName" />
                    <div class="product-info">
                      <p class="product-title">{{ getOrderByMessage(message.orderId).goodsName }}</p>
                      <p class="product-origin">订单号：{{ getOrderByMessage(message.orderId).orderNo }}</p>
                      <p class="product-price">¥{{ (getOrderByMessage(message.orderId).total || getOrderByMessage(message.orderId).price).toFixed(2) }}</p>
                    </div>
                  </div>

                  <div :class="['message-meta', message.userId === userInfo.id ? '' : 'single']">
                    <span class="message-time">{{ formatMessageTime(message.time) }}</span>
                    <span v-if="message.userId === userInfo.id" class="material-symbols-outlined read-status">done_all</span>
                  </div>
                </div>
                <div v-if="message.userId === userInfo.id" class="message-avatar sent-avatar">MY</div>
              </div>

              <!-- 空状态 -->
              <div v-if="currentMessages.length === 0" class="empty-messages">
                <span class="material-symbols-outlined">mail</span>
                <p>暂无与该商家的聊天记录</p>
              </div>
            </div>

            <!-- Chat Input 聊天输入框 -->
            <div class="chat-input-area" v-if="selectedMerchant">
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
                  placeholder="输入您的消息..."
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
          <div class="detail-sidebar" v-if="selectedMerchant">
            <div class="merchant-profile">
              <img class="merchant-logo" :src="getMerchantLogo(selectedMerchant.logo)" :alt="selectedMerchant.name" />
              <h3 class="merchant-name">{{ selectedMerchant.name }}</h3>
              <p class="merchant-badge">{{ selectedMerchant.description || '认证商家' }}</p>
            </div>

            <div class="info-section">
              <h4 class="section-title">商家信息</h4>
              <div class="info-list">
                <div class="info-item">
                  <span class="material-symbols-outlined">location_on</span>
                  <span>{{ selectedMerchant.address || '地址信息' }}</span>
                </div>
                <div class="info-item">
                  <span class="material-symbols-outlined">star</span>
                  <span>{{ selectedMerchant.rating || '4.8' }} ({{ selectedMerchant.reviewCount || '1,200' }} 评价)</span>
                </div>
                <div class="info-item">
                  <span class="material-symbols-outlined">history</span>
                  <span>合作 {{ getCooperationMonths(selectedMerchant.id) }} 个月</span>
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

                <div v-if="recentOrders.length === 0" class="no-orders">
                  <p>暂无订单记录</p>
                </div>
              </div>
            </div>

            <button class="block-btn" @click="viewFlagshipStore">
              <span class="material-symbols-outlined">storefront</span>
              访问店铺
            </button>
          </div>
        </section>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 独立的响应式变量（直接在模板中使用）
const merchants = ref([])
const messages = ref([])
const orders = ref([])
const selectedMerchantId = ref(null)
const searchKeyword = ref('')
const contactFilter = ref('all')
const messageInput = ref('')

const userInfo = ref({})
const messageStream = ref(null)

// 获取当前用户信息
const getUserInfo = () => {
  const userStr = localStorage.getItem('system-user')
  try {
    return userStr ? JSON.parse(userStr) : {}
  } catch (e) {
    console.error('解析用户信息失败:', e)
    return {}
  }
}

// 过滤后的商家列表
const filteredMerchants = computed(() => {
  let merchantList = merchants.value

  // 根据筛选条件过滤
  if (contactFilter.value === 'unread') {
    merchantList = merchantList.filter(m => getUnreadCount(m.id) > 0)
  } else if (contactFilter.value === 'order') {
    merchantList = merchantList.filter(m => hasOrderMessages(m.id))
  }

  // 根据搜索关键词过滤
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.toLowerCase()
    merchantList = merchantList.filter(m =>
      m.name?.toLowerCase().includes(keyword)
    )
  }

  return merchantList
})

// 当前选中的商家
const selectedMerchant = computed(() => {
  return merchants.value.find(m => m.id === selectedMerchantId.value)
})

// 当前商家的消息列表
const currentMessages = computed(() => {
  if (!selectedMerchantId.value) return []

  return messages.value
    .filter(msg => msg.merchantId === selectedMerchantId.value || (msg.type === 'LOGISTICS' && getOrderByMerchant(selectedMerchantId.value)?.id))
    .sort((a, b) => new Date(b.time || b.createTime) - new Date(a.time || a.createTime))
})

// 最近订单
const recentOrders = computed(() => {
  if (!selectedMerchantId.value) return []

  return orders.value
    .filter(order => order.merchantId === selectedMerchantId.value)
    .sort((a, b) => new Date(b.createTime || b.time) - new Date(a.createTime || a.time))
    .slice(0, 5)
})

// 加载商家列表（从订单和消息中动态提取）
const loadMerchants = async () => {
  try {
    // 方案1: 尝试调用公开的商家接口
    const res = await request.get('/api/merchant/selectAll')
    if (res.code === '200' && res.data) {
      merchants.value = Array.isArray(res.data) ? res.data : []
      return
    }
  } catch (err) {
    console.log('商家接口需要认证，改用订单数据提取')
  }

  // 方案2: 如果接口失败，从已加载的订单中提取商家信息
  buildMerchantListFromOrders()
}

// 从订单数据构建商家列表（只显示有发货通知的商家）
const buildMerchantListFromOrders = () => {
  const merchantMap = new Map()

  // 1️⃣ 从消息中筛选出"商品已发货"类型的通知
  const logisticsMessages = messages.value.filter(msg => msg.type === 'LOGISTICS')

  // 2️⃣ 从发货通知中提取orderId，再从订单中获取merchantId
  for (const msg of logisticsMessages) {
    let merchantId = msg.merchantId

    if (!merchantId && msg.orderId) {
      const order = orders.value.find(o =>
        o.id === msg.orderId || o.orderNo === msg.orderId
      )
      if (order) {
        merchantId = order.merchantId
      }
    }

    if (merchantId && !merchantMap.has(merchantId)) {
      const merchantOrders = orders.value.filter(o => o.merchantId === merchantId)
      const firstOrder = merchantOrders[0]

      // 尝试多种方式获取店铺名称
      let shopName = firstOrder?.merchantName || firstOrder?.shopName

      // 如果还是没有，尝试从消息标题中提取
      if (!shopName && msg.content) {
        const match = msg.content.match(/【(.+?)】/)
        if (match) {
          shopName = match[1]
        }
      }

      merchantMap.set(merchantId, {
        id: merchantId,
        name: shopName || `店铺${merchantId}`,
        logo: firstOrder?.merchantLogo || firstOrder?.logo || firstOrder?.goodsImg || '',
        address: firstOrder?.merchantAddress || '',
        description: '认证商家',
        online: true,
        rating: '4.8',
        reviewCount: `${merchantOrders.length}+`
      })
    }
  }

  merchants.value = Array.from(merchantMap.values())
}

// 加载消息列表
const loadMessages = async () => {
  try {
    const user = getUserInfo()
    const res = await request.get('/api/notice/selectAll')

    if (res.code === '200' && res.data) {
      messages.value = Array.isArray(res.data) ? res.data : []
    }
  } catch (err) {
    console.error('加载消息失败:', err)
  }
}

// 加载用户订单
const loadOrders = async () => {
  try {
    const user = getUserInfo()
    if (!user.id) return

    const res = await request.get('/api/orders/selectAll', { params: { userId: user.id } })

    if (res.code === '200' && res.data) {
      orders.value = Array.isArray(res.data) ? res.data : []
    }
  } catch (err) {
    console.error('加载订单失败:', err)
  }
}

// 选择商家
const selectMerchant = (merchant) => {
  selectedMerchantId.value = merchant.id

  // 标记该商家的消息为已读
  markMessagesAsRead(merchant.id)

  nextTick(() => {
    scrollToBottom()
  })
}

// 标记消息为已读
const markMessagesAsRead = async (merchantId) => {
  try {
    const unreadMessages = messages.value.filter(
      msg => !msg.isRead && (msg.merchantId === merchantId || msg.type === 'LOGISTICS')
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

// 获取未读数量
const getUnreadCount = (merchantId) => {
  return messages.value.filter(
    msg => !msg.isRead && (msg.merchantId === merchantId || (msg.orderId && getOrderByMessage(msg.orderId)?.merchantId === merchantId))
  ).length
}

// 获取最后一条消息时间
const getLastMessageTime = (merchantId) => {
  const msgList = messages.value.filter(
    msg => msg.merchantId === merchantId || (msg.orderId && getOrderByMessage(msg.orderId)?.merchantId === merchantId)
  )

  if (msgList.length === 0) return ''

  const lastMsg = msgList.sort((a, b) => new Date(b.time || b.createTime) - new Date(a.time || a.createTime))[0]
  return formatRelativeTime(lastMsg.time || lastMsg.createTime)
}

// 获取最后一条消息预览
const getLastMessagePreview = (merchantId) => {
  const msgList = messages.value.filter(
    msg => msg.merchantId === merchantId || (msg.orderId && getOrderByMessage(msg.orderId)?.merchantId === merchantId)
  )

  if (msgList.length === 0) return '暂无消息'

  const lastMsg = msgList.sort((a, b) => new Date(b.time || b.createTime) - new Date(a.time || a.createTime))[0]
  return (lastMsg.content || lastMsg.title || '').length > 30
    ? (lastMsg.content || lastMsg.title).substring(0, 30) + '...'
    : (lastMsg.content || lastMsg.title || '暂无消息')
}

// 是否有订单相关消息
const hasOrderMessages = (merchantId) => {
  return messages.value.some(
    msg => msg.type === 'LOGISTICS' && getOrderByMessage(msg.orderId)?.merchantId === merchantId
  )
}

// 根据订单ID获取订单信息
const getOrderByMessage = (orderId) => {
  return orders.value.find(o => o.id === orderId || o.orderNo === orderId)
}

// 根据商家ID获取订单
const getOrderByMerchant = (merchantId) => {
  return orders.value.find(o => o.merchantId === merchantId)
}

// 获取合作月数
const getCooperationMonths = (merchantId) => {
  const orderList = orders.value.filter(o => o.merchantId === merchantId)
  if (orderList.length === 0) return 0

  const firstOrder = orderList.sort((a, b) => new Date(a.createTime || a.time) - new Date(b.createTime || b.time))[0]
  const months = Math.floor((Date.now() - new Date(firstOrder.createTime || firstOrder.time)) / (30 * 24 * 60 * 60 * 1000))

  return months > 0 ? months : 1
}

// 格式化时间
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

// 发送消息
const sendMessage = async () => {
  if (!messageInput.value.trim() || !selectedMerchantId.value) return

  try {
    const user = getUserInfo()

    // 创建消息对象（实际上这里应该是发送给商家的系统消息）
    const noticeData = {
      title: '用户留言',
      content: messageInput.value,
      time: new Date().toISOString().replace('T', ' ').substring(0, 19),
      type: 'SYSTEM',
      userId: 0, // 商家可以看到
      isRead: 0,
      merchantId: selectedMerchantId.value,
      status: 'published'
    }

    const res = await request.post('/api/notice/add', noticeData)

    if (res.code === '200') {
      // 添加到本地消息列表
      messages.value.unshift({
        id: res.data || Date.now(),
        ...noticeData,
        userId: user.id
      })

      messageInput.value = ''

      ElMessage.success('消息已发送')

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

// 自动调整输入框高度
const autoResize = (event) => {
  const textarea = event.target
  textarea.style.height = 'auto'
  textarea.style.height = textarea.scrollHeight + 'px'
}

// 滚动到底部
const scrollToBottom = () => {
  if (messageStream.value) {
    messageStream.value.scrollTop = messageStream.value.scrollHeight
  }
}

// 搜索处理
const handleSearch = () => {
  // 搜索逻辑已在computed中实现
}

// 查看旗舰店
const viewFlagshipStore = () => {
  if (selectedMerchant.value) {
    router.push(`/flagship/${selectedMerchant.value.id}`)
  }
}

// 查看订单详情
const viewOrderDetail = (order) => {
  router.push({ path: '/orderDetail', query: { id: order.id } })
}

// 去购物
const goToShop = () => {
  router.push('/buy')
}

// 退出登录
const logout = () => {
  localStorage.removeItem('system-user')
  router.push('/login')
}

// 获取商家Logo URL
const getMerchantLogo = (logo) => {
  if (!logo || logo === 'null' || logo === 'undefined') {
    // 返回默认的商家头像（使用首字母或默认图片）
    return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDgiIGhlaWdodD0iNDgiIHZpZXdCb3g9IjAgMCA0OCA0OCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPGNpcmNsZSBjeD0iMjQiIGN5PSIyNCIgcj0iMjQiIGZpbGw9IiMwNTFlMDUiLz4KPHRleHQgeD0iMjQiIHk9IjMwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMjAiIGZpbGw9IndoaXRlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIj5NYXJrZXQ8L3RleHQ+Cjwvc3ZnPgo='
  }

  // 如果是完整的URL，直接返回
  if (logo.startsWith('http') || logo.startsWith('data:')) {
    return logo
  }

  // 否则拼接API路径
  return `/api/files/${logo}`
}

// 获取图片URL
const getImageUrl = (imgPath) => {
  if (!imgPath) return '/default-product.png'
  return imgPath.startsWith('http') ? imgPath : `/api/files/${imgPath}`
}

// 初始化
onMounted(async () => {
  userInfo.value = getUserInfo()

  // 第一步：先加载基础数据（消息和订单）
  await Promise.all([
    loadMessages(),
    loadOrders()
  ])

  // 第二步：从发货通知中提取商家信息
  buildMerchantListFromOrders()

  // 如果有商家，默认选中第一个
  if (merchants.value.length > 0) {
    selectMerchant(merchants.value[0])
  }
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', sans-serif;
  background-color: #faf9f4;
  color: #1a1c19;
  overflow: hidden;
}

h1, h2, h3, h4 {
  font-family: 'Manrope', sans-serif;
}

.material-symbols-outlined {
  font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
  display: inline-block;
  line-height: 1;
}

/* Layout */
.message-center-app {
  min-height: 100vh;
  background-color: #faf9f4;
}

.flex-layout {
  display: flex;
  min-height: 100vh;
  overflow: hidden;
}

/* Main Content */
.main-content {
  flex: 1;
  margin-left: 0;
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
}

/* Message Layout 消息中心布局 */
.message-layout {
  display: flex;
  flex: 1;
  height: 100vh;
  overflow: hidden;
}

/* Contacts Panel 左侧联系人列表 */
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
  border: 2px solid #faf9f4;
}

.online-dot {
  background-color: #22c55e;
}

.offline-dot {
  background-color: #9ca3af;
}

.contact-info {
  flex: 1;
  min-width: 0;
}

.contact-name-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.25rem;
}

.contact-name {
  font-size: 0.875rem;
  font-weight: 600;
  color: #1a1c19;
}

.contact-time {
  font-size: 0.6875rem;
  color: #9ca3af;
}

.contact-preview {
  font-size: 0.75rem;
  color: #73796f;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.unread-badge {
  position: absolute;
  top: 0.75rem;
  right: 1rem;
  min-width: 18px;
  height: 18px;
  padding: 0 6px;
  background-color: #dc2626;
  color: white;
  font-size: 0.625rem;
  font-weight: 700;
  border-radius: 9999px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-contacts {
  text-align: center;
  padding: 3rem 1rem;
  color: #9ca3af;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

/* Chat Panel 聊天面板 */
.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: white;
  min-width: 0;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid rgba(195, 200, 189, 0.2);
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
  font-weight: 700;
  color: #1a1c19;
}

.chat-status {
  display: flex;
  align-items: center;
  gap: 0.375rem;
  font-size: 0.75rem;
  color: #22c55e;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-dot.online {
  background-color: #22c55e;
}

.chat-actions {
  display: flex;
  gap: 0.5rem;
}

.chat-action-btn {
  width: 36px;
  height: 36px;
  border: none;
  background-color: transparent;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.2s;
  color: #434840;
}

.chat-action-btn:hover {
  background-color: rgba(195, 200, 189, 0.2);
}

.no-chat-selected {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  gap: 1rem;
}

.no-chat-selected .material-symbols-outlined {
  font-size: 4rem;
}

/* Message Stream 消息流 */
.message-stream {
  flex: 1;
  overflow-y: auto;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.date-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0.5rem 0;
}

.date-divider span {
  font-size: 0.6875rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #9ca3af;
  background-color: #f4f4ef;
  padding: 0.375rem 1rem;
  border-radius: 9999px;
}

.message {
  display: flex;
  gap: 0.75rem;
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

.sent-avatar {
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
  border-radius: 1rem;
  position: relative;
}

.message-bubble.received {
  background-color: #f4f4ef;
  color: #1a1c19;
  border-top-left-radius: 0.25rem;
}

.message-bubble.sent {
  background-color: #051e05;
  color: white;
  border-top-right-radius: 0.25rem;
}

.message-text {
  font-size: 0.875rem;
  line-height: 1.5;
  word-wrap: break-word;
}

.product-card {
  margin-top: 0.75rem;
  padding: 0.75rem;
  background-color: white;
  border-radius: 0.5rem;
  display: flex;
  gap: 0.75rem;
  border: 1px solid rgba(195, 200, 189, 0.2);
}

.product-img {
  width: 60px;
  height: 60px;
  border-radius: 0.375rem;
  object-fit: cover;
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.product-title {
  font-size: 0.8125rem;
  font-weight: 600;
  color: #1a1c19;
  margin-bottom: 0.25rem;
}

.product-origin {
  font-size: 0.6875rem;
  color: #73796f;
  margin-bottom: 0.25rem;
}

.product-price {
  font-size: 0.8125rem;
  font-weight: 700;
  color: #051e05;
}

.message-meta {
  display: flex;
  align-items: center;
  gap: 0.375rem;
  margin-top: 0.5rem;
  font-size: 0.6875rem;
  opacity: 0.7;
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
  color: #9ca3af;
}

/* Chat Input 聊天输入框 */
.chat-input-area {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 1.5rem;
  border-top: 1px solid rgba(195, 200, 189, 0.2);
  background-color: white;
}

.input-actions {
  display: flex;
  gap: 0.5rem;
}

.input-action-btn {
  width: 36px;
  height: 36px;
  border: none;
  background-color: transparent;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.2s;
  color: #73796f;
}

.input-action-btn:hover {
  background-color: rgba(195, 200, 189, 0.2);
}

.input-wrapper {
  flex: 1;
}

.message-input {
  width: 100%;
  padding: 0.75rem 1rem;
  border: 1px solid rgba(195, 200, 189, 0.3);
  border-radius: 1rem;
  resize: none;
  outline: none;
  font-size: 0.875rem;
  font-family: inherit;
  line-height: 1.5;
  max-height: 120px;
  transition: border-color 0.2s;
}

.message-input:focus {
  border-color: #051e05;
}

.send-btn {
  width: 44px;
  height: 44px;
  background-color: #051e05;
  color: white;
  border: none;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.05);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Detail Sidebar 右侧详情栏 */
.detail-sidebar {
  width: 280px;
  background-color: #faf9f4;
  border-left: 1px solid rgba(195, 200, 189, 0.1);
  padding: 1.5rem;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.merchant-profile {
  text-align: center;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid rgba(195, 200, 189, 0.2);
}

.merchant-logo {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 0.75rem;
}

.merchant-name {
  font-size: 1.125rem;
  font-weight: 700;
  color: #1a1c19;
  margin-bottom: 0.375rem;
}

.merchant-badge {
  font-size: 0.75rem;
  color: #73796f;
  font-weight: 500;
}

.info-section {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.section-title {
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #73796f;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 0.625rem;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 0.625rem;
  font-size: 0.8125rem;
  color: #434840;
}

.info-item .material-symbols-outlined {
  font-size: 1.125rem;
  color: #73796f;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 0.625rem;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem;
  background-color: white;
  border-radius: 0.5rem;
  cursor: pointer;
  transition: background-color 0.2s;
  border: 1px solid rgba(195, 200, 189, 0.2);
}

.order-item:hover {
  background-color: rgba(215, 227, 208, 0.3);
}

.order-icon {
  width: 36px;
  height: 36px;
  background-color: rgba(215, 227, 208, 0.5);
  border-radius: 0.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #051e05;
}

.order-icon .material-symbols-outlined {
  font-size: 1.125rem;
}

.order-info {
  flex: 1;
}

.order-id {
  font-size: 0.8125rem;
  font-weight: 600;
  color: #1a1c19;
}

.order-status {
  font-size: 0.75rem;
  color: #73796f;
}

.no-orders {
  text-align: center;
  padding: 1rem;
  color: #9ca3af;
  font-size: 0.8125rem;
}

.block-btn {
  width: 100%;
  padding: 0.75rem;
  background-color: transparent;
  border: 1px solid rgba(220, 38, 38, 0.3);
  border-radius: 0.5rem;
  color: #dc2626;
  font-weight: 600;
  font-size: 0.8125rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  transition: all 0.2s;
  margin-top: auto;
}

.block-btn:hover {
  background-color: rgba(220, 38, 38, 0.1);
}

@media (max-width: 1200px) {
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
