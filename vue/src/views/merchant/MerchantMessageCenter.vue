<template>
  <div class="merchant-page">
    <div class="page-container">
      <PageHeader title="消息中心" description="管理您的店铺事务，及时处理订单和审核消息。">
        <template #actions>
          <button class="saas-btn saas-btn-success" @click="handlePushMessage">
            <span class="material-symbols-outlined">campaign</span>
            推送消息
          </button>
          <span v-if="unreadCount > 0" class="unread-total">{{ unreadCount }}条未读</span>
          <button class="saas-btn saas-btn-outline" @click="markAllAsRead">
            <span class="material-symbols-outlined">done_all</span>
            全部已读
          </button>
        </template>
      </PageHeader>

      <div class="two-column-layout">
        <div class="category-sidebar">
          <div class="category-list">
            <button
              v-for="cat in categories"
              :key="cat.key"
              :class="['category-item', { active: currentCategory === cat.key }]"
              @click="switchCategory(cat.key)"
            >
              <div class="category-left">
                <span class="material-symbols-outlined">{{ cat.icon }}</span>
                <span>{{ cat.label }}</span>
              </div>
              <span :class="['category-count-small', { 'category-count-badge': cat.unread > 0 }]">{{ cat.count }}</span>
            </button>
          </div>

          <div class="tip-card">
            <span class="material-symbols-outlined tip-icon">auto_awesome</span>
            <p class="tip-text">高优先级任务已置顶显示。新订单和退款申请需要及时处理，避免影响店铺评分。</p>
          </div>
        </div>

        <div class="message-list">
          <div v-if="loading" class="skeleton-list">
            <div v-for="i in 3" :key="i" class="skeleton-card">
              <div class="skeleton-icon"></div>
              <div class="skeleton-body">
                <div class="skeleton-title"></div>
                <div class="skeleton-text"></div>
              </div>
            </div>
          </div>

          <template v-else>
            <div
              v-for="message in filteredMessages"
              :key="message.id"
              :class="['message-card', { unread: message.isRead === 0, warning: isWarningType(message.type) }]"
              @click="handleMessageClick(message)"
            >
              <div :class="['card-icon', getTypeIconClass(message.type)]">
                <span class="material-symbols-outlined">{{ getTypeIcon(message.type) }}</span>
              </div>

              <div class="card-content">
                <div class="card-header">
                  <div class="card-title-row">
                    <span class="msg-type-tag" :class="getTypeTagClass(message.type)">{{ getTypeDesc(message.type) }}</span>
                    <h4 class="card-title">{{ message.title }}</h4>
                  </div>
                  <span class="card-time">{{ formatTime(message.createTime) }}</span>
                </div>
                <p class="card-desc">{{ message.content }}</p>
                <div class="card-actions">
                  <template v-if="message.type === 'ORDER'">
                    <button class="btn-primary-small" @click="goToOrder(message)">查看订单</button>
                    <button class="btn-secondary-small" @click="goToShip(message)">立即发货</button>
                  </template>
                  <template v-else-if="message.type === 'AUDIT'">
                    <button class="btn-primary-small" @click="goToGoods(message)">
                      {{ message.title.includes('失败') ? '重新编辑' : '查看商品' }}
                    </button>
                  </template>
                  <template v-else-if="message.type === 'INVENTORY'">
                    <button class="btn-primary-small" @click="goToGoods(message)">补货</button>
                  </template>
                  <template v-else-if="message.type === 'SHOP'">
                    <button class="btn-secondary-small" @click="goToDashboard">查看数据</button>
                  </template>
                  <button class="btn-delete-small" @click.stop="deleteMessage(message)">
                    <span class="material-symbols-outlined">delete_outline</span>
                  </button>
                </div>
              </div>

              <div v-if="message.isRead === 0" class="unread-dot"></div>
            </div>

            <div v-if="filteredMessages.length === 0" class="empty-state">
              <span class="material-symbols-outlined empty-icon">inbox</span>
              <p class="empty-text">暂无{{ getCategoryName(currentCategory) }}消息</p>
            </div>

            <div v-if="total > pageSize" class="saas-pagination">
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
      </div>
    </div>

    <el-dialog v-model="pushDialogVisible" title="推送消息给用户" width="520px">
      <el-form :model="pushForm" label-width="80px">
        <el-form-item label="消息标题">
          <el-input v-model="pushForm.title" placeholder="请输入消息标题" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="消息内容">
          <el-input v-model="pushForm.content" type="textarea" rows="4" placeholder="请输入消息内容，将发送给所有用户" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="pushForm.actionUrl" placeholder="可选，用户点击后跳转的页面路径，如：/buy" />
        </el-form-item>
        <el-form-item label="消息预览">
          <div class="message-preview">
            <div class="preview-header">
              <span class="preview-title">{{ pushForm.title || '消息标题' }}</span>
              <span class="preview-time">刚刚</span>
            </div>
            <div class="preview-content">{{ pushForm.content || '消息内容预览...' }}</div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pushDialogVisible = false">取消</el-button>
        <el-button type="success" @click="pushMessage">推送消息</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '@/router'
import { PageHeader } from '@/components/common'

const messages = ref([])
const loading = ref(false)
const currentCategory = ref('ALL')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const unreadCount = ref(0)
const pushDialogVisible = ref(false)
const pushForm = ref({ title: '', content: '', actionUrl: '/buy' })

// 商家消息分类
const categories = computed(() => [
  { key: 'ALL', label: '全部', icon: 'list', count: total.value, unread: unreadCount.value },
  { key: 'ORDER', label: '订单提醒', icon: 'shopping_cart', count: messages.value.filter(m => m.type === 'ORDER').length, unread: messages.value.filter(m => m.type === 'ORDER' && m.isRead === 0).length },
  { key: 'AUDIT', label: '审核通知', icon: 'verified', count: messages.value.filter(m => m.type === 'AUDIT').length, unread: messages.value.filter(m => m.type === 'AUDIT' && m.isRead === 0).length },
  { key: 'INVENTORY', label: '库存预警', icon: 'inventory_2', count: messages.value.filter(m => m.type === 'INVENTORY').length, unread: messages.value.filter(m => m.type === 'INVENTORY' && m.isRead === 0).length },
  { key: 'SHOP', label: '店铺动态', icon: 'trending_up', count: messages.value.filter(m => m.type === 'SHOP').length, unread: 0 },
  { key: 'SYSTEM', label: '平台通知', icon: 'notifications_active', count: messages.value.filter(m => m.type === 'SYSTEM' || m.type === 'NOTICE').length, unread: messages.value.filter(m => (m.type === 'SYSTEM' || m.type === 'NOTICE') && m.isRead === 0).length }
])

// 过滤后的消息
const filteredMessages = computed(() => {
  if (currentCategory.value === 'ALL') return messages.value
  if (currentCategory.value === 'SYSTEM') {
    return messages.value.filter(m => m.type === 'SYSTEM' || m.type === 'NOTICE')
  }
  return messages.value.filter(m => m.type === currentCategory.value)
})

// 获取商家ID
const getMerchantId = () => {
  const mStr = localStorage.getItem('system-merchant')
  try { return mStr ? JSON.parse(mStr).id : null } catch { return null }
}

/**
 * 加载商家消息
 */
const loadMessages = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/message/merchant/list', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, type: currentCategory.value === 'ALL' ? '' : currentCategory.value }
    })
    if (res.code === '200' && res.data) {
      messages.value = res.data.list || res.data || []
      total.value = res.data.total || messages.value.length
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
    const res = await request.get('/api/message/merchant/unreadCount')
    if (res.code === '200') unreadCount.value = res.data || 0
  } catch (err) { console.error('获取未读数失败:', err) }
}

const switchCategory = (key) => {
  currentCategory.value = key
  pageNum.value = 1
  loadMessages()
}

/**
 * 点击消息卡片（标记已读）
 */
const handleMessageClick = async (message) => {
  if (message.isRead === 0) {
    try {
      await request.put(`/api/message/merchant/markRead/${message.id}`)
      message.isRead = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
      // 同步更新 Manager.vue 顶部导航的未读数
      window.dispatchEvent(new CustomEvent('unreadCountChanged', { detail: unreadCount.value }))
    } catch (err) {
      console.error('标记已读失败:', err)
    }
  }
}

const markAllAsRead = async () => {
  try {
    await request.put('/api/message/merchant/markAllRead')
    messages.value.forEach(m => m.isRead = 1)
    unreadCount.value = 0
    // 同步更新 Manager.vue 顶部导航的未读数
    window.dispatchEvent(new CustomEvent('unreadCountChanged', { detail: 0 }))
    ElMessage.success('已全部标记为已读')
  } catch (err) { console.error('标记已读失败:', err) }
}

const deleteMessage = async (message) => {
  try {
    await ElMessageBox.confirm('确定删除这条消息吗？', '提示', { type: 'warning' })
    await request.delete(`/api/message/merchant/delete/${message.id}`)
    messages.value = messages.value.filter(m => m.id !== message.id)
    total.value--
    if (message.isRead === 0) {
      unreadCount.value = Math.max(0, unreadCount.value - 1)
      // 同步更新 Manager.vue 顶部导航的未读数
      window.dispatchEvent(new CustomEvent('unreadCountChanged', { detail: unreadCount.value }))
    }
    ElMessage.success('删除成功')
  } catch (err) { if (err !== 'cancel') console.error('删除失败:', err) }
}

// 业务跳转
const goToOrder = (msg) => { router.push(msg.actionUrl || '/merchant/orders') }
const goToShip = (msg) => { router.push('/merchant/orders') }
const goToGoods = (msg) => { router.push(msg.actionUrl || '/merchant/goods') }
const goToDashboard = () => { router.push('/merchant/home') }

const isWarningType = (type) => type === 'INVENTORY'

const getTypeIcon = (type) => {
  const map = { 'ORDER': 'shopping_cart', 'AUDIT': 'verified', 'INVENTORY': 'inventory_2', 'SHOP': 'trending_up', 'SYSTEM': 'notifications_active', 'NOTICE': 'campaign' }
  return map[type] || 'notifications'
}

const getTypeIconClass = (type) => {
  const map = { 'ORDER': 'order-icon', 'AUDIT': 'audit-icon', 'INVENTORY': 'inventory-icon', 'SHOP': 'shop-icon', 'SYSTEM': 'system-icon', 'NOTICE': 'notice-icon' }
  return map[type] || 'system-icon'
}

const getTypeTagClass = (type) => {
  const map = { 'ORDER': 'order-tag', 'AUDIT': 'audit-tag', 'INVENTORY': 'inventory-tag', 'SHOP': 'shop-tag', 'SYSTEM': 'system-tag', 'NOTICE': 'notice-tag' }
  return map[type] || 'system-tag'
}

const getTypeDesc = (type) => {
  const map = { 'ORDER': '订单提醒', 'AUDIT': '审核通知', 'INVENTORY': '库存预警', 'SHOP': '店铺动态', 'SYSTEM': '平台通知', 'NOTICE': '平台公告', 'DELIVERY': '发货通知' }
  return map[type] || '通知'
}

const getCategoryName = (key) => {
  const map = { 'ALL': '', 'ORDER': '订单提醒', 'AUDIT': '审核通知', 'INVENTORY': '库存预警', 'SHOP': '店铺动态', 'SYSTEM': '平台通知' }
  return map[key] || ''
}

const formatTime = (time) => {
  if (!time) return ''
  const now = new Date(), date = new Date(time), diff = now - date
  const min = Math.floor(diff / 60000), hrs = Math.floor(diff / 3600000), days = Math.floor(diff / 86400000)
  if (min < 1) return '刚刚'
  if (min < 60) return `${min}分钟前`
  if (hrs < 24) return `${hrs}小时前`
  if (days < 7) return `${days}天前`
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const handlePushMessage = () => {
  pushForm.value = { title: '', content: '', actionUrl: '/buy' }
  pushDialogVisible.value = true
}

const pushMessage = () => {
  if (!pushForm.value.title || !pushForm.value.content) {
    ElMessage.warning('请填写消息标题和内容')
    return
  }
  request.post('/api/message/merchant/push', pushForm.value).then(res => {
    if (res.code === '200') {
      ElMessage.success('消息已推送给所有用户')
      pushDialogVisible.value = false
    } else {
      ElMessage.error(res.msg || '推送失败')
    }
  }).catch(err => {
    console.error('推送消息失败:', err)
    ElMessage.error('推送失败，请重试')
  })
}

onMounted(() => {
  loadMessages()
  loadUnreadCount()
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

.unread-total {
  font-size: var(--font-size-sm);
  color: #DC2626;
  font-weight: 600;
}

.two-column-layout {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: var(--spacing-lg);
}

@media (max-width: 1024px) {
  .two-column-layout { grid-template-columns: 1fr; }
}

.category-sidebar {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.category-list {
  background: var(--bg-card);
  padding: 6px;
  border-radius: var(--radius-lg);
  display: flex;
  flex-direction: column;
  gap: 4px;
  border: 1px solid var(--border-color);
}

.category-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 11px 14px;
  background: none;
  border: none;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all 0.2s;
  font-size: var(--font-size-base);
  font-weight: 500;
  color: var(--color-text-body);
}

.category-item:hover { background: var(--color-primary-light); }

.category-item.active {
  background: var(--color-primary);
  color: white;
  font-weight: 700;
}

.category-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.category-left .material-symbols-outlined { font-size: 18px; }

.category-count-small { font-size: var(--font-size-xs); opacity: 0.6; }

.category-count-badge {
  background: #FEE2E2;
  color: #DC2626;
  padding: 2px 8px;
  border-radius: 9999px;
  font-weight: 700;
  opacity: 1;
}

.category-item.active .category-count-badge {
  background: rgba(255,255,255,0.2);
  color: white;
}

.tip-card {
  background: var(--color-primary);
  padding: var(--spacing-lg);
  border-radius: var(--radius-lg);
  color: rgba(255,255,255,0.8);
}

.tip-icon { font-size: 28px; opacity: 0.5; margin-bottom: 10px; display: block; }
.tip-text { font-size: var(--font-size-sm); line-height: 1.6; margin: 0; }

.message-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.message-card {
  position: relative;
  display: flex;
  gap: 18px;
  padding: 18px;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all 0.25s;
  border: 1px solid var(--border-color);
}

.message-card:hover {
  box-shadow: 0 6px 20px rgba(0,0,0,0.06);
  border-color: var(--border-color-light);
  transform: translateY(-1px);
}

.message-card.unread { border-left: 3px solid var(--color-primary); }
.message-card.warning { background: #FFFBEB; border-left: 3px solid #D97706; }

.card-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.card-icon .material-symbols-outlined { font-size: 20px; }

.order-icon { background: #EFF6FF; color: #2563EB; }
.audit-icon { background: #ECFDF5; color: #059669; }
.inventory-icon { background: #FFF7ED; color: #D97706; }
.shop-icon { background: #F5F3FF; color: #7C3AED; }
.system-icon { background: #F3F4F6; color: #6B7280; }
.notice-icon { background: #ECFDF5; color: #059669; }

.card-content { flex: 1; min-width: 0; }

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-sm);
}

.card-title-row { display: flex; align-items: center; gap: var(--spacing-sm); }

.msg-type-tag {
  font-size: 11px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 4px;
  white-space: nowrap;
}

.order-tag { background: #EFF6FF; color: #2563EB; }
.audit-tag { background: #ECFDF5; color: #059669; }
.inventory-tag { background: #FFF7ED; color: #D97706; }
.shop-tag { background: #F5F3FF; color: #7C3AED; }
.system-tag { background: #F3F4F6; color: #6B7280; }
.notice-tag { background: #ECFDF5; color: #059669; }

.card-title {
  font-size: var(--font-size-md);
  font-weight: 600;
  color: var(--color-text-title);
  margin: 0;
}

.card-time { font-size: var(--font-size-xs); color: var(--color-text-muted); white-space: nowrap; }

.card-desc {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  line-height: 1.5;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-actions { display: flex; align-items: center; gap: var(--spacing-sm); flex-wrap: wrap; }

.btn-primary-small {
  background: var(--color-primary);
  color: white;
  padding: 6px 14px;
  border-radius: 6px;
  font-size: var(--font-size-xs);
  font-weight: 600;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary-small:hover { background: var(--color-primary-hover); }

.btn-secondary-small {
  background: var(--bg-card);
  color: var(--color-primary);
  padding: 6px 14px;
  border-radius: 6px;
  font-size: var(--font-size-xs);
  font-weight: 600;
  border: 1px solid var(--color-primary);
  cursor: pointer;
  transition: all 0.2s;
}

.btn-secondary-small:hover { background: var(--color-primary-light); }

.btn-delete-small {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  opacity: 0;
  transition: all 0.2s;
  margin-left: auto;
}

.message-card:hover .btn-delete-small { opacity: 1; }
.btn-delete-small .material-symbols-outlined { font-size: 16px; color: var(--color-text-muted); }
.btn-delete-small:hover .material-symbols-outlined { color: #DC2626; }

.unread-dot {
  width: 8px;
  height: 8px;
  background: var(--color-primary);
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 4px;
}

.skeleton-list { display: flex; flex-direction: column; gap: 12px; }
.skeleton-card { display: flex; gap: 18px; padding: 18px; background: var(--bg-card); border-radius: var(--radius-lg); }
.skeleton-icon { width: 44px; height: 44px; border-radius: var(--radius-md); background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%); background-size: 200% 100%; animation: shimmer 1.5s infinite; }
.skeleton-body { flex: 1; }
.skeleton-title { height: 16px; width: 50%; border-radius: 4px; background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%); background-size: 200% 100%; animation: shimmer 1.5s infinite; margin-bottom: 8px; }
.skeleton-text { height: 12px; width: 80%; border-radius: 4px; background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%); background-size: 200% 100%; animation: shimmer 1.5s infinite; }
@keyframes shimmer { 0% { background-position: 200% 0; } 100% { background-position: -200% 0; } }

.empty-state { text-align: center; padding: 60px 20px; }
.empty-icon { font-size: 56px; color: var(--color-text-muted); display: block; margin-bottom: 12px; }
.empty-text { font-size: var(--font-size-md); color: var(--color-text-muted); margin: 0; }

@media (max-width: 1200px) {
  .merchant-page {
    padding: var(--spacing-lg);
  }
}

@media (max-width: 768px) {
  .merchant-page {
    padding: var(--spacing-md);
  }

  .two-column-layout {
    grid-template-columns: 1fr;
  }
}

.message-preview {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  padding: var(--spacing-md);
  width: 100%;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-sm);
}

.preview-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-title);
}

.preview-time {
  font-size: 12px;
  color: var(--color-text-muted);
}

.preview-content {
  font-size: 13px;
  color: var(--color-text-secondary);
  line-height: 1.6;
}
</style>
