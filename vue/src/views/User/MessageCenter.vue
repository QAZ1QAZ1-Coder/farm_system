<template>
  <div class="user-message-center">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">消息中心</h2>
        <p class="page-subtitle">查看您的订单动态、平台活动和系统通知</p>
      </div>
      <div class="header-right">
        <span v-if="unreadCount > 0" class="unread-total">{{ unreadCount }}条未读</span>
        <button class="mark-all-btn" @click="markAllAsRead">
          <span class="material-symbols-outlined">done_all</span>
          全部已读
        </button>
      </div>
    </div>

    <!-- 分类标签栏 -->
    <div class="category-tabs">
      <button
        v-for="cat in categories"
        :key="cat.key"
        :class="['tab-item', { active: currentCategory === cat.key }]"
        @click="switchCategory(cat.key)"
      >
        <span class="material-symbols-outlined">{{ cat.icon }}</span>
        <span>{{ cat.label }}</span>
        <span v-if="cat.count > 0" class="tab-badge">{{ cat.count }}</span>
      </button>
    </div>

    <!-- 消息列表 -->
    <div class="message-list">
      <!-- 骨架屏 -->
      <div v-if="loading" class="skeleton-list">
        <div v-for="i in 4" :key="i" class="skeleton-card">
          <div class="skeleton-avatar"></div>
          <div class="skeleton-content">
            <div class="skeleton-title"></div>
            <div class="skeleton-text"></div>
            <div class="skeleton-text short"></div>
          </div>
        </div>
      </div>

      <!-- 真实消息 -->
      <template v-else>
        <div
          v-for="message in messages"
          :key="message.id"
          :class="['message-card', { unread: message.isRead === 0 }]"
          @click="handleMessageClick(message)"
        >
          <!-- 左侧图标 -->
          <div :class="['msg-icon', getTypeIconClass(message.type)]">
            <span class="material-symbols-outlined">{{ getTypeIcon(message.type) }}</span>
          </div>

          <!-- 中间内容 -->
          <div class="msg-content">
            <div class="msg-header">
              <span class="msg-type-tag" :class="getTypeTagClass(message.type)">{{ getTypeDesc(message.type) }}</span>
              <span class="msg-time">{{ formatTime(message.createTime) }}</span>
            </div>
            <h4 class="msg-title">{{ message.title }}</h4>
            <p class="msg-desc">{{ message.content }}</p>
          </div>

          <!-- 右侧操作 -->
          <div class="msg-actions">
            <div v-if="message.isRead === 0" class="unread-dot"></div>
            <button class="delete-btn" @click.stop="deleteMessage(message)">
              <span class="material-symbols-outlined">delete_outline</span>
            </button>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="messages.length === 0 && !loading" class="empty-state">
          <span class="material-symbols-outlined empty-icon">inbox</span>
          <p class="empty-text">暂无{{ getCategoryName(currentCategory) }}消息</p>
          <p class="empty-sub">相关消息会在这里显示</p>
        </div>

        <!-- 分页 -->
        <div v-if="total > pageSize" class="pagination">
          <el-pagination
            v-model:current-page="pageNum"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="loadMessages"
          />
        </div>
      </template>
    </div>

    <!-- 消息详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="detailData?.title" width="560px" class="detail-dialog">
      <div class="detail-content">
        <div class="detail-meta">
          <span :class="['msg-type-tag', getTypeTagClass(detailData?.type)]">{{ getTypeDesc(detailData?.type) }}</span>
          <span class="detail-time">{{ formatFullTime(detailData?.createTime) }}</span>
          <span v-if="detailData?.senderName" class="detail-sender">来自：{{ detailData.senderName }}</span>
        </div>
        <div class="detail-body">{{ detailData?.content }}</div>
        <div v-if="detailData?.actionUrl" class="detail-action">
          <button class="action-btn" @click="handleAction(detailData)">
            <span class="material-symbols-outlined">arrow_forward</span>
            查看详情
          </button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '@/router'

const messages = ref([])
const loading = ref(false)
const currentCategory = ref('ALL')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const unreadCount = ref(0)
const detailVisible = ref(false)
const detailData = ref(null)

// 各分类未读数缓存
const categoryCounts = ref({ ALL: 0, ORDER: 0, ACTIVITY: 0, SYSTEM: 0, NOTICE: 0 })

// 消息分类定义
const categories = computed(() => [
  { key: 'ALL', label: '全部', icon: 'list', count: categoryCounts.value.ALL || total.value },
  { key: 'ORDER', label: '订单物流', icon: 'local_shipping', count: categoryCounts.value.ORDER },
  { key: 'ACTIVITY', label: '平台活动', icon: 'campaign', count: categoryCounts.value.ACTIVITY },
  { key: 'SYSTEM', label: '系统通知', icon: 'notifications_active', count: categoryCounts.value.SYSTEM },
  { key: 'NOTICE', label: '助农公告', icon: 'eco', count: categoryCounts.value.NOTICE }
])

// 获取当前用户ID
const getUserId = () => {
  const userStr = localStorage.getItem('system-user')
  try {
    return userStr ? JSON.parse(userStr).id : null
  } catch { return null }
}

/**
 * 加载消息列表
 */
const loadMessages = async () => {
  loading.value = true
  try {
    const userId = getUserId()
    if (!userId) return

    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    
    if (currentCategory.value === 'ORDER') {
      params.type = 'ORDER,DELIVERY'
    } else if (currentCategory.value !== 'ALL') {
      params.type = currentCategory.value
    }

    const res = await request.get('/api/message/user/list', { params })
    if (res.code === '200' && res.data) {
      messages.value = res.data.list || res.data || []
      total.value = res.data.total || messages.value.length
      
      if (currentCategory.value === 'ALL') {
        categoryCounts.value.ALL = total.value
        categoryCounts.value.ORDER = messages.value.filter(m => m.type === 'ORDER' || m.type === 'DELIVERY').length
        categoryCounts.value.ACTIVITY = messages.value.filter(m => m.type === 'ACTIVITY').length
        categoryCounts.value.SYSTEM = messages.value.filter(m => m.type === 'SYSTEM').length
        categoryCounts.value.NOTICE = messages.value.filter(m => m.type === 'NOTICE').length
      }
    }
  } catch (err) {
    console.error('加载消息失败:', err)
  } finally {
    loading.value = false
  }
}

/**
 * 加载未读数量
 */
const loadUnreadCount = async () => {
  try {
    const res = await request.get('/api/message/user/unreadCount')
    if (res.code === '200') {
      unreadCount.value = res.data || 0
    }
  } catch (err) {
    console.error('获取未读数失败:', err)
  }
}

/**
 * 切换分类
 */
const switchCategory = (key) => {
  currentCategory.value = key
  pageNum.value = 1
  loadMessages()
}

/**
 * 点击消息
 */
const handleMessageClick = async (message) => {
  // 标记已读
  if (message.isRead === 0) {
    try {
      await request.put(`/api/message/user/markRead/${message.id}`)
      message.isRead = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
      
      // 同步更新 Manager.vue 顶部导航的未读数
      window.dispatchEvent(new CustomEvent('unreadCountChanged', { detail: unreadCount.value }))
    } catch (err) {
      console.error('标记已读失败:', err)
    }
  }

  // 显示详情弹窗
  detailData.value = message
  detailVisible.value = true
}

/**
 * 删除消息
 */
const deleteMessage = async (message) => {
  try {
    await ElMessageBox.confirm('确定删除这条消息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/api/message/user/delete/${message.id}`)
    messages.value = messages.value.filter(m => m.id !== message.id)
    total.value--
    categoryCounts.value.ALL = total.value
    if (message.type === 'ORDER' || message.type === 'DELIVERY') categoryCounts.value.ORDER = Math.max(0, (categoryCounts.value.ORDER || 0) - 1)
    if (message.type === 'ACTIVITY') categoryCounts.value.ACTIVITY = Math.max(0, (categoryCounts.value.ACTIVITY || 0) - 1)
    if (message.type === 'SYSTEM') categoryCounts.value.SYSTEM = Math.max(0, (categoryCounts.value.SYSTEM || 0) - 1)
    if (message.type === 'NOTICE') categoryCounts.value.NOTICE = Math.max(0, (categoryCounts.value.NOTICE || 0) - 1)
    if (message.isRead === 0) {
      unreadCount.value = Math.max(0, unreadCount.value - 1)
      window.dispatchEvent(new CustomEvent('unreadCountChanged', { detail: unreadCount.value }))
    }
    ElMessage.success('删除成功')
  } catch (err) {
    if (err !== 'cancel') {
      console.error('删除消息失败:', err)
    }
  }
}

/**
 * 全部标记已读
 */
const markAllAsRead = async () => {
  try {
    await request.put('/api/message/user/markAllRead')
    messages.value.forEach(m => m.isRead = 1)
    unreadCount.value = 0
    
    // 同步更新 Manager.vue 顶部导航的未读数
    window.dispatchEvent(new CustomEvent('unreadCountChanged', { detail: 0 }))
    
    ElMessage.success('已全部标记为已读')
  } catch (err) {
    console.error('标记已读失败:', err)
  }
}

/**
 * 点击跳转
 */
const handleAction = (message) => {
  detailVisible.value = false
  if (message.actionUrl) {
    if (message.actionUrl.startsWith('/pages/')) {
      ElMessage.info('请在小程序中查看')
    } else {
      router.push(message.actionUrl)
    }
  }
}

/**
 * 获取消息类型图标
 */
const getTypeIcon = (type) => {
  const iconMap = {
    'ORDER': 'local_shipping',
    'DELIVERY': 'local_shipping',
    'ACTIVITY': 'campaign',
    'SYSTEM': 'notifications_active',
    'NOTICE': 'eco'
  }
  return iconMap[type] || 'notifications'
}

/**
 * 获取图标样式类
 */
const getTypeIconClass = (type) => {
  const classMap = {
    'ORDER': 'order-icon',
    'DELIVERY': 'order-icon',
    'ACTIVITY': 'activity-icon',
    'SYSTEM': 'system-icon',
    'NOTICE': 'notice-icon'
  }
  return classMap[type] || 'system-icon'
}

/**
 * 获取类型标签样式
 */
const getTypeTagClass = (type) => {
  const classMap = {
    'ORDER': 'order-tag',
    'DELIVERY': 'order-tag',
    'ACTIVITY': 'activity-tag',
    'SYSTEM': 'system-tag',
    'NOTICE': 'notice-tag'
  }
  return classMap[type] || 'system-tag'
}

/**
 * 获取类型描述
 */
const getTypeDesc = (type) => {
  const descMap = {
    'ORDER': '订单物流',
    'DELIVERY': '发货通知',
    'ACTIVITY': '平台活动',
    'SYSTEM': '系统通知',
    'NOTICE': '助农公告',
    'AUDIT': '审核通知',
    'INVENTORY': '库存预警',
    'SHOP': '店铺动态'
  }
  return descMap[type] || '通知'
}

/**
 * 获取分类名称
 */
const getCategoryName = (key) => {
  const nameMap = { 'ALL': '', 'ORDER': '订单物流', 'ACTIVITY': '平台活动', 'SYSTEM': '系统通知', 'NOTICE': '助农公告' }
  return nameMap[key] || ''
}

/**
 * 格式化时间（相对时间）
 */
const formatTime = (time) => {
  if (!time) return ''
  const now = new Date()
  const date = new Date(time)
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`

  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${month}月${day}日`
}

/**
 * 格式化完整时间
 */
const formatFullTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  loadMessages()
  loadUnreadCount()
})
</script>

<style scoped>
.user-message-center {
  min-height: calc(100vh - 70px);
  background-color: #f5f5f0;
  padding: 24px;
  max-width: 900px;
  margin: 0 auto;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 12px;
}

.page-title {
  font-size: 28px;
  font-weight: 800;
  color: #154212;
  margin: 0;
}

.page-subtitle {
  color: #666;
  font-size: 14px;
  margin-top: 4px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.unread-total {
  font-size: 13px;
  color: #e53935;
  font-weight: 600;
}

.mark-all-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background-color: #e8f0e5;
  color: #154212;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.mark-all-btn:hover {
  background-color: #d7e3d0;
}

.mark-all-btn .material-symbols-outlined {
  font-size: 16px;
}

/* 分类标签栏 */
.category-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: white;
  border: 1px solid #e0e0d8;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.tab-item:hover {
  border-color: #154212;
  color: #154212;
}

.tab-item.active {
  background-color: #154212;
  color: white;
  border-color: #154212;
}

.tab-item.active .material-symbols-outlined {
  color: white;
}

.tab-item .material-symbols-outlined {
  font-size: 16px;
}

.tab-badge {
  background-color: #ff5252;
  color: white;
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 10px;
  font-weight: 700;
}

.tab-item.active .tab-badge {
  background-color: rgba(255, 255, 255, 0.3);
}

/* 消息列表 */
.message-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* 消息卡片 */
.message-card {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px;
  background: white;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s;
  border: 1px solid transparent;
}

.message-card:hover {
  box-shadow: 0 4px 16px rgba(21, 66, 18, 0.08);
  border-color: #e0e0d8;
  transform: translateY(-1px);
}

.message-card.unread {
  background: white;
  border-left: 3px solid #154212;
}

/* 消息图标 */
.msg-icon {
  width: 42px;
  height: 42px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.msg-icon .material-symbols-outlined {
  font-size: 20px;
}

.order-icon { background-color: #e3f2fd; color: #1565c0; }
.activity-icon { background-color: #fce4ec; color: #c62828; }
.system-icon { background-color: #f3e5f5; color: #7b1fa2; }
.notice-icon { background-color: #e8f5e9; color: #2e7d32; }

/* 消息内容 */
.msg-content {
  flex: 1;
  min-width: 0;
}

.msg-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.msg-type-tag {
  font-size: 11px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 4px;
}

.order-tag { background-color: #e3f2fd; color: #1565c0; }
.activity-tag { background-color: #fce4ec; color: #c62828; }
.system-tag { background-color: #f3e5f5; color: #7b1fa2; }
.notice-tag { background-color: #e8f5e9; color: #2e7d32; }

.msg-time {
  font-size: 12px;
  color: #999;
}

.msg-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1c19;
  margin: 0 0 4px 0;
  line-height: 1.4;
}

.msg-desc {
  font-size: 13px;
  color: #666;
  margin: 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 右侧操作 */
.msg-actions {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.unread-dot {
  width: 8px;
  height: 8px;
  background-color: #154212;
  border-radius: 50%;
}

.delete-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  opacity: 0;
  transition: all 0.2s;
}

.message-card:hover .delete-btn {
  opacity: 1;
}

.delete-btn:hover {
  background-color: #ffebee;
}

.delete-btn .material-symbols-outlined {
  font-size: 18px;
  color: #999;
}

.delete-btn:hover .material-symbols-outlined {
  color: #e53935;
}

/* 骨架屏 */
.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.skeleton-card {
  display: flex;
  gap: 14px;
  padding: 16px;
  background: white;
  border-radius: 12px;
}

.skeleton-avatar {
  width: 42px;
  height: 42px;
  border-radius: 10px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-content {
  flex: 1;
}

.skeleton-title {
  height: 16px;
  width: 60%;
  border-radius: 4px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  margin-bottom: 8px;
}

.skeleton-text {
  height: 12px;
  width: 90%;
  border-radius: 4px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  margin-bottom: 6px;
}

.skeleton-text.short {
  width: 50%;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 56px;
  color: #ddd;
  display: block;
  margin-bottom: 12px;
}

.empty-text {
  font-size: 16px;
  color: #999;
  margin: 0 0 4px 0;
}

.empty-sub {
  font-size: 13px;
  color: #ccc;
  margin: 0;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* 详情弹窗 */
.detail-content {
  padding: 8px 0;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.detail-time {
  font-size: 13px;
  color: #999;
}

.detail-sender {
  font-size: 13px;
  color: #666;
}

.detail-body {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
  white-space: pre-wrap;
}

.detail-action {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background-color: #154212;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background-color: #1e5a1a;
}

.action-btn .material-symbols-outlined {
  font-size: 18px;
}

/* Material Icons */
.material-symbols-outlined {
  font-family: 'Material Symbols Outlined';
  font-weight: normal;
  font-style: normal;
  font-size: 24px;
  line-height: 1;
  letter-spacing: normal;
  text-transform: none;
  display: inline-block;
  white-space: nowrap;
  word-wrap: normal;
  direction: ltr;
  font-feature-settings: 'liga';
  -webkit-font-smoothing: antialiased;
}
</style>
