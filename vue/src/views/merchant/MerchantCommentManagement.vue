<template>
  <div class="merchant-page">
    <div class="page-container">
      <PageHeader title="评论管理" description="查看并回复所有商家评论，维护品牌声誉。">
      </PageHeader>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-header">
          <span class="stat-label">平均评分</span>
          <span class="material-symbols-outlined star-icon">stars</span>
        </div>
        <div class="stat-value">{{ averageRating }}</div>
        <div class="stat-trend">
          <span class="material-symbols-outlined">trending_up</span>
          基于全部评价
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-header">
          <span class="stat-label">评论总数</span>
          <span class="material-symbols-outlined forum-icon">forum</span>
        </div>
        <div class="stat-value">{{ totalRawComments }}</div>
        <div class="stat-sub">总活跃评论</div>
      </div>
      <div class="stat-card warning-card clickable" @click="switchTab('pending')">
        <div class="stat-header">
          <span class="stat-label">待回复</span>
          <span class="material-symbols-outlined priority-icon">priority_high</span>
        </div>
        <div class="stat-value error">{{ pendingCount }}</div>
        <div class="stat-sub error">需立即处理</div>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <div class="tab-group">
          <button :class="['tab-btn', { active: currentTab === 'all' }]" @click="switchTab('all')">全部评论</button>
          <button :class="['tab-btn', { active: currentTab === 'pending' }]" @click="switchTab('pending')">待回复</button>
          <button :class="['tab-btn', { active: currentTab === 'replied' }]" @click="switchTab('replied')">已解决</button>
        </div>
        <div class="filter-divider"></div>
        <select class="rating-select" v-model="ratingFilter" @change="loadComments">
          <option value="">所有评分</option>
          <option value="5">5星评论</option>
          <option value="4">4星及以下</option>
          <option value="3">3星及以下</option>
        </select>
      </div>
      <div class="pagination-info">
        当前显示 {{ startIndex }} - {{ endIndex }} 条，共 {{ totalComments }} 条评论
      </div>
    </div>

    <!-- 评论列表 -->
    <div class="comments-list" v-if="comments.length > 0">
      <div v-for="comment in comments" :key="comment.id" class="comment-card">
        <div class="comment-content">
          <div class="product-image">
            <img :src="getGoodsImage(comment.goodsImg)" :alt="comment.goodsName" />
          </div>
          <div class="comment-details">
            <div class="comment-header">
              <div>
                <h3 class="product-title">{{ comment.goodsName }}</h3>
                <div class="rating">
                  <div class="stars">
                    <span v-for="i in 5" :key="i" class="material-symbols-outlined" :class="{ filled: i <= (comment.rating || 0) }">star</span>
                  </div>
                  <span class="user-info-text">{{ comment.userName || '匿名用户' }} · {{ formatTime(comment.createTime || comment.date) }}</span>
                </div>
              </div>
              <span :class="['status-badge', getStatusClass(comment)]">{{ getStatusText(comment) }}</span>
            </div>
            <p class="comment-text">{{ comment.content }}</p>

            <!-- 评论图片 -->
            <div v-if="comment.images" class="comment-images">
              <div v-for="(img, index) in parseImages(comment.images)" :key="comment.id + '-img-' + index" class="comment-img">
                <img :src="getImageUrl(img)" alt="评论图片" />
              </div>
            </div>

            <!-- 商家回复 -->
            <div v-if="comment.merchantReply" class="merchant-reply">
              <div class="reply-header">
                <span class="reply-author">商家回复</span>
                <span class="reply-time">{{ formatTime(comment.merchantReplyTime) }}</span>
              </div>
              <p class="reply-text">{{ comment.merchantReply }}</p>
            </div>

            <!-- 操作按钮 -->
            <div class="action-buttons">
              <button v-if="!comment.merchantReply" class="action-btn reply" @click="toggleReply(comment.id)">
                <span class="material-symbols-outlined">reply</span>
                {{ showReplyId === comment.id ? '收起回复' : '立即回复' }}
              </button>
              <button v-else class="action-btn edit" @click="toggleEditReply(comment)">
                <span class="material-symbols-outlined">edit</span>
                编辑回复
              </button>
              <button class="action-btn delete" @click="deleteComment(comment)">
                <span class="material-symbols-outlined">delete</span>
                删除
              </button>
            </div>

            <!-- 回复表单 -->
            <div v-if="showReplyId === comment.id" class="reply-form">
              <textarea
                class="reply-textarea"
                v-model="replyContent"
                placeholder="输入您的回复..."
                rows="4"
              ></textarea>
              <div class="reply-actions">
                <button class="cancel-btn" @click="showReplyId = null">取消</button>
                <button class="submit-btn" @click="submitReply(comment)">提交回复</button>
              </div>
            </div>

            <!-- 编辑回复表单 -->
            <div v-if="editingComment && editingComment.id === comment.id" class="reply-form">
              <textarea
                class="reply-textarea"
                v-model="editReplyContent"
                placeholder="修改您的回复..."
                rows="4"
              ></textarea>
              <div class="reply-actions">
                <button class="cancel-btn" @click="editingComment = null">取消</button>
                <button class="submit-btn" @click="updateReply(comment)">保存修改</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state">
      <span class="material-symbols-outlined empty-icon">rate_review</span>
      <p class="empty-text">暂无{{ getTabName(currentTab) }}评论</p>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="totalPages > 1">
      <button class="page-btn" @click="goToPage(currentPage - 1)" :disabled="currentPage <= 1">
        <span class="material-symbols-outlined">chevron_left</span>
      </button>
      <button
        v-for="page in displayPages"
        :key="page"
        :class="['page-btn', { active: page === currentPage }]"
        @click="goToPage(page)"
      >
        {{ page }}
      </button>
      <span v-if="totalPages > 7 && currentPage < totalPages - 2" class="page-dots">...</span>
      <button v-if="totalPages > 6" class="page-btn" @click="goToPage(totalPages)">
        {{ totalPages }}
      </button>
      <button class="page-btn" @click="goToPage(currentPage + 1)" :disabled="currentPage >= totalPages">
        <span class="material-symbols-outlined">chevron_right</span>
      </button>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from "vue";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";
import { PageHeader } from '@/components/common';

const comments = ref([])
const rawComments = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const totalComments = ref(0)
const currentTab = ref('all')
const ratingFilter = ref('')
const showReplyId = ref(null)
const replyContent = ref('')
const editingComment = ref(null)
const editReplyContent = ref('')
const data = reactive({
  noMoreData: false
})

// 计算属性：平均评分（基于全部原始数据，不受筛选影响）
const averageRating = computed(() => {
  if (rawComments.value.length === 0) return '0.0'
  const sum = rawComments.value.reduce((acc, c) => acc + (c.rating || 0), 0)
  return (sum / rawComments.value.length).toFixed(1)
})

// 计算属性：原始评论总数（不受筛选影响）
const totalRawComments = computed(() => {
  return rawComments.value.length
})

// 计算属性：待回复数量（基于全部原始数据）
const pendingCount = computed(() => {
  return rawComments.value.filter(c => !c.merchantReply).length
})

// 计算属性：分页范围
const startIndex = computed(() => {
  if (totalComments.value === 0) return 0
  return (currentPage.value - 1) * pageSize.value + 1
})

const endIndex = computed(() => {
  const end = currentPage.value * pageSize.value
  return Math.min(end, totalComments.value)
})

// 计算属性：总页数
const totalPages = computed(() => {
  return Math.ceil(totalComments.value / pageSize.value)
})

// 计算属性：显示的页码
const displayPages = computed(() => {
  const pages = []
  const total = totalPages.value
  const current = currentPage.value

  if (total <= 7) {
    for (let i = 1; i <= total; i++) pages.push(i)
  } else {
    if (current <= 4) {
      for (let i = 1; i <= 5; i++) pages.push(i)
    } else if (current >= total - 3) {
      for (let i = total - 4; i < total; i++) pages.push(i)
    } else {
      for (let i = current - 2; i <= current + 1; i++) pages.push(i)
    }
  }

  return pages
})

// 获取商家ID
const getMerchantId = () => {
  const merchantStr = localStorage.getItem('system-merchant')
  const merchant = merchantStr ? JSON.parse(merchantStr) : {}
  return merchant.id
}

// 加载评论列表
const loadComments = async () => {
  try {
    const merchantId = getMerchantId()
    
    console.log('=== 开始加载商家评论 ===')
    console.log('商家ID:', merchantId)

    // 使用商家专用接口获取该商家的评论
    const res = await request.get('/api/comment/merchant/selectAll', {
      params: { merchantId }
    })

    console.log('✅ 评论列表响应:')
    console.log('响应数据:', res)
    console.log('状态码:', res.code)
    
    if (res.code === '200' && res.data) {
      let rawData = Array.isArray(res.data) ? res.data : []
      
      console.log('📊 原始数据数量:', rawData.length)
      console.log('📋 原始数据详情:', JSON.parse(JSON.stringify(rawData.slice(0, 5))))

      // 按时间倒序排序
      rawData.sort((a, b) => new Date(b.createTime || b.time) - new Date(a.createTime || a.time))

      // 保存原始全部数据（用于统计卡片计算）
      rawComments.value = [...rawData]

      // 根据标签筛选
      let filtered = [...rawData]
      if (currentTab.value === 'pending') {
        filtered = filtered.filter(c => !c.merchantReply)
        console.log('🔍 筛选待回复评论:', filtered.length, '条')
      } else if (currentTab.value === 'replied') {
        filtered = filtered.filter(c => c.merchantReply)
        console.log('🔍 筛选已回复评论:', filtered.length, '条')
      }

      // 根据评分筛选
      if (ratingFilter.value) {
        const maxScore = parseInt(ratingFilter.value)
        filtered = filtered.filter(c => (c.rating || 0) <= maxScore)
        console.log('🔍 筛选评分 <=', ratingFilter.value + ':', filtered.length, '条')
      }

      totalComments.value = filtered.length

      // 分页处理
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      comments.value = filtered.slice(start, end)

      // 判断是否还有更多数据
      data.noMoreData = end >= filtered.length
      
      console.log('💾 分页显示: 第', currentPage.value, '页, 显示', comments.value.length, '条')
      
    } else {
      console.error('❌ 加载评论失败:', res.msg || '未知错误')
    }
  } catch (err) {
    console.error('=== 加载评论异常 ===')
    console.error('错误对象:', err)
    console.error('错误消息:', err.message)
    ElMessage.error('加载评论失败')
  }
}

// 切换标签页
const switchTab = (tab) => {
  currentTab.value = tab
  currentPage.value = 1
  loadComments()
}

// 跳转页面
const goToPage = (page) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  loadComments()
}

// 切换回复表单
const toggleReply = (commentId) => {
  if (showReplyId.value === commentId) {
    showReplyId.value = null
    replyContent.value = ''
  } else {
    showReplyId.value = commentId
    editingComment.value = null
    replyContent.value = ''
  }
}

// 切换编辑回复
const toggleEditReply = (comment) => {
  editingComment.value = comment
  showReplyId.value = null
  editReplyContent.value = comment.merchantReply || ''
}

// 提交回复
const submitReply = async (comment) => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  console.log('=== 开始提交商家回复 ===')
  console.log('评论ID:', comment.id)
  console.log('回复内容:', replyContent.value)
  
  // 检查登录状态
  const merchantStr = localStorage.getItem('system-merchant')
  const userStr = localStorage.getItem('system-user')
  
  console.log('商家登录信息:', merchantStr ? '已登录' : '未登录')
  console.log('用户登录信息:', userStr ? '已登录' : '未登录')
  
  if (merchantStr) {
    try {
      const merchant = JSON.parse(merchantStr)
      console.log('商家ID:', merchant.id)
      console.log('商家Token:', merchant.token ? '存在 (' + merchant.token.substring(0, 20) + '...)' : '不存在')
      console.log('Token长度:', merchant.token ? merchant.token.length : 0)
    } catch (e) {
      console.error('解析商家信息失败:', e)
    }
  }

  try {
    console.log('发送请求: PUT /api/comment/merchantReply')
    console.log('请求参数: commentId=' + comment.id + ', merchantReply=' + replyContent.value)
    
    const res = await request.put('/api/comment/merchantReply', null, {
      params: {
        commentId: comment.id,
        merchantReply: replyContent.value
      }
    })

    console.log('✅ 回复响应成功:')
    console.log('响应数据:', res)
    console.log('状态码:', res.code)
    
    if (res.code === '200') {
      ElMessage.success('回复成功')
      showReplyId.value = null
      replyContent.value = ''
      loadComments()
      console.log('💬 回复提交成功完成')
    } else {
      const errorMsg = res.msg || '回复失败'
      console.error('❌ 回复失败（业务错误）:')
      console.error('错误代码:', res.code)
      console.error('错误消息:', errorMsg)
      ElMessage.error(errorMsg)
    }
  } catch (err) {
    console.error('=== 回复提交异常 ===')
    console.error('错误对象:', err)
    console.error('错误消息:', err.message)
    console.error('错误代码:', err.code)
    console.error('响应状态:', err.response?.status)
    console.error('响应数据:', err.response?.data)
    
    let showErrorMsg = '回复失败'
    
    if (err.response?.status === 401) {
      showErrorMsg = '登录已过期或权限不足，请重新登录商家账号'
      
      const merchantStr = localStorage.getItem('system-merchant')
      if (!merchantStr) {
        showErrorMsg = '未检测到商家登录信息，请先登录商家账号'
        console.warn('⚠️ localStorage中没有system-merchant')
      } else {
        console.warn('⚠️ 商家token可能无效或已过期')
      }
      
      ElMessage.warning(showErrorMsg)
      
      setTimeout(() => {
        window.location.href = '/merchant-login'
      }, 2000)
      
    } else if (err.message?.includes('timeout') || err.code === 'ECONNABORTED') {
      showErrorMsg = '回复请求超时，请检查网络后重试'
      ElMessage.error(showErrorMsg)
    } else if (err.message?.includes('Network Error')) {
      showErrorMsg = '网络连接失败，请检查网络设置'
      if (window.location.hostname === 'localhost') {
        showErrorMsg += '（后端服务可能未启动）'
      }
      ElMessage.error(showErrorMsg)
    } else if (err.response?.status >= 500) {
      const serverError = err.response.data?.msg || '服务器错误'
      showErrorMsg = `服务器异常: ${serverError}`
      ElMessage.error(showErrorMsg)
    } else if (err.message) {
      showErrorMsg = `回复失败: ${err.message}`
      ElMessage.error(showErrorMsg)
    } else {
      ElMessage.error(showErrorMsg)
    }
  }
}

// 更新回复
const updateReply = async (comment) => {
  if (!editReplyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  console.log('=== 开始更新商家回复 ===')
  console.log('评论ID:', comment.id)
  console.log('新回复内容:', editReplyContent.value)

  try {
    console.log('发送请求: PUT /api/comment/merchantReply (更新)')
    
    const res = await request.put('/api/comment/merchantReply', null, {
      params: {
        commentId: comment.id,
        merchantReply: editReplyContent.value
      }
    })

    console.log('✅ 更新响应成功:', res)
    
    if (res.code === '200') {
      ElMessage.success('更新成功')
      editingComment.value = null
      editReplyContent.value = ''
      loadComments()
      console.log('💬 回复更新成功完成')
    } else {
      const errorMsg = res.msg || '更新失败'
      console.error('❌ 更新失败（业务错误）:', errorMsg)
      ElMessage.error(errorMsg)
    }
  } catch (err) {
    console.error('=== 更新回复异常 ===')
    console.error('错误对象:', err)
    console.error('错误消息:', err.message)
    console.error('响应状态:', err.response?.status)
    
    let showErrorMsg = '更新失败'
    
    if (err.response?.status === 401) {
      showErrorMsg = '登录已过期，请重新登录商家账号'
      ElMessage.warning(showErrorMsg)
      
      setTimeout(() => {
        window.location.href = '/merchant-login'
      }, 2000)
    } else if (err.message?.includes('timeout')) {
      showErrorMsg = '请求超时，请重试'
      ElMessage.error(showErrorMsg)
    } else if (err.message?.includes('Network Error')) {
      showErrorMsg = '网络连接失败，请检查网络'
      ElMessage.error(showErrorMsg)
    } else {
      ElMessage.error(showErrorMsg)
    }
  }
}

// 删除评论
const deleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除这条关于"${comment.goodsName}"的评论吗？`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    // 获取商家ID作为操作者ID
    const merchant = JSON.parse(localStorage.getItem('system-merchant') || '{}')
    const res = await request.delete(`/api/comment/delete/${comment.id}`, {
      params: { userId: merchant.id || 0 } // 商家操作使用商家ID
    })

    if (res.code === '200') {
      ElMessage.success('删除成功')
      loadComments()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (err) {
    if (err !== 'cancel') {
      console.error('删除失败:', err)
      ElMessage.error('删除失败')
    }
  }
}

// 获取状态文本
const getStatusText = (comment) => {
  if (!comment.merchantReply) return '待回复'
  return '已回复'
}

// 获取状态样式类
const getStatusClass = (comment) => {
  if (!comment.merchantReply) return 'pending'
  return 'replied'
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''

  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  // 小于1分钟
  if (diff < 60000) return '刚刚'
  // 小于1小时
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  // 小于24小时
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  // 小于7天
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

  // 否则显示日期
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${month}月${day}日`
}

// 获取标签名称
const getTabName = (tab) => {
  const names = {
    all: '',
    pending: '待回复',
    replied: '已解决'
  }
  return names[tab] || ''
}

// 获取商品图片URL
const getGoodsImage = (img) => {
  if (!img) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

  if (img.startsWith('http')) return img
  if (img.startsWith('/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${img}`
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${img}`
}

// 获取图片URL（通用）
const getImageUrl = (img) => {
  if (!img) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

  if (img.startsWith('http')) return img
  if (img.startsWith('/api/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}${img}`
  if (img.startsWith('/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${img}`
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${img}`
}

// 解析图片字符串
const parseImages = (imagesStr) => {
  if (!imagesStr) return []

  try {
    if (Array.isArray(imagesStr)) return imagesStr
    return imagesStr.split(',').filter(img => img.trim())
  } catch (e) {
    return []
  }
}

onMounted(() => {
  loadComments()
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
}

.stat-card {
  background: var(--bg-card);
  padding: var(--spacing-lg);
  border-radius: var(--radius-lg);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  border: 1px solid var(--border-color);
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-label {
  color: var(--color-text-secondary);
  font-size: var(--font-size-xs);
  font-weight: 700;
  letter-spacing: 0.05em;
  text-transform: uppercase;
}

.star-icon, .forum-icon, .priority-icon {
  font-size: 22px;
  color: var(--color-primary);
}

.stat-value {
  font-size: 36px;
  font-weight: 800;
  color: var(--color-text-title);
  letter-spacing: -1px;
  line-height: 1;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.stat-sub { font-size: var(--font-size-xs); color: var(--color-text-muted); }
.stat-value.error { color: #DC2626; }
.stat-sub.error { color: #DC2626; }

.warning-card { border: 2px solid transparent; }

.stat-card.clickable { cursor: pointer; transition: transform 0.2s, box-shadow 0.2s; }
.stat-card.clickable:hover { transform: translateY(-3px); box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08); }

.filter-bar {
  background: var(--bg-card);
  padding: var(--spacing-md) var(--spacing-lg);
  border-radius: var(--radius-lg);
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
  border: 1px solid var(--border-color);
}

.filter-left { display: flex; align-items: center; gap: var(--spacing-md); flex-wrap: wrap; }

.tab-group {
  display: flex;
  background: var(--bg-sub);
  padding: 4px;
  border-radius: var(--radius-md);
}

.tab-btn {
  padding: 8px 16px;
  background: none;
  border: none;
  border-radius: var(--radius-sm);
  font-size: var(--font-size-sm);
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s ease;
  color: var(--color-text-secondary);
}

.tab-btn.active {
  background: var(--bg-card);
  color: var(--color-text-title);
  font-weight: 700;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.tab-btn:hover:not(.active) { background: rgba(255, 255, 255, 0.5); }

.filter-divider { width: 1px; height: 32px; background: var(--border-color); }

.rating-select {
  background: transparent;
  border: none;
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-body);
  cursor: pointer;
  outline: none;
  padding: 8px 12px;
  border-radius: var(--radius-sm);
  transition: background-color 0.2s;
}

.rating-select:hover { background: var(--bg-sub); }

.pagination-info { font-size: var(--font-size-xs); color: var(--color-text-muted); font-weight: 500; }

.comments-list { display: flex; flex-direction: column; gap: var(--spacing-md); }

.comment-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  transition: all 0.3s ease;
  border: 1px solid var(--border-color);
}

.comment-card:hover { box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06); }

.comment-content { display: flex; gap: 20px; flex-wrap: wrap; }

.product-image {
  width: 88px;
  height: 88px;
  border-radius: var(--radius-md);
  overflow: hidden;
  flex-shrink: 0;
  background: var(--bg-sub);
}

.product-image img { width: 100%; height: 100%; object-fit: cover; }

.comment-details { flex: 1; min-width: 280px; }

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
  flex-wrap: wrap;
  gap: 12px;
}

.product-title {
  font-size: var(--font-size-md);
  font-weight: 700;
  color: var(--color-text-title);
  margin-bottom: 4px;
  line-height: 1.3;
}

.rating { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }

.stars { display: flex; color: #FFB800; gap: 2px; }
.stars .material-symbols-outlined { font-size: 18px; font-variation-settings: 'FILL' 0; }
.stars .material-symbols-outlined.filled { font-variation-settings: 'FILL' 1; }

.user-info-text { font-size: var(--font-size-xs); font-weight: 600; color: var(--color-text-muted); }

.status-badge {
  padding: 4px 10px;
  border-radius: 9999px;
  font-size: var(--font-size-xs);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.03em;
  white-space: nowrap;
  transition: all 0.25s ease;
}

.status-badge.pending { background: #FEF3C7; color: #92400E; }
.status-badge.pending:hover { background: #92400E; color: white; }
.status-badge.replied { background: #ECFDF5; color: #059669; }
.status-badge.replied:hover { background: #059669; color: white; }

.comment-text {
  color: var(--color-text-body);
  line-height: 1.6;
  margin-bottom: 14px;
  font-size: var(--font-size-sm);
}

.comment-images { display: flex; gap: 10px; margin-bottom: 14px; flex-wrap: wrap; }

.comment-img {
  width: 76px;
  height: 76px;
  border-radius: var(--radius-md);
  overflow: hidden;
  border: 1px solid var(--border-color);
  cursor: pointer;
  transition: transform 0.25s ease;
}

.comment-img:hover { transform: scale(1.05); }
.comment-img img { width: 100%; height: 100%; object-fit: cover; }

.merchant-reply {
  border-left: 3px solid var(--color-primary);
  padding: 14px 18px;
  margin-bottom: 14px;
  background: var(--bg-sub);
  border-radius: 0 var(--radius-md) var(--radius-md) 0;
}

.admin-reply {
  border-left: 3px solid #e6a23c;
  padding: 14px 18px;
  margin-bottom: 14px;
  background: #fdf6ec;
  border-radius: 0 var(--radius-md) var(--radius-md) 0;
}

.reply-header { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.reply-author { font-size: var(--font-size-xs); font-weight: 700; color: var(--color-primary); }
.reply-author.admin { color: #e6a23c; }
.reply-time { font-size: var(--font-size-xs); color: var(--color-text-muted); }
.reply-text { font-size: var(--font-size-sm); color: var(--color-text-body); line-height: 1.6; }

.action-buttons { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }

.action-btn {
  background: none;
  border: none;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-size-sm);
  font-weight: 600;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: var(--radius-sm);
  transition: all 0.25s ease;
}

.action-btn .material-symbols-outlined { font-size: 18px; }
.action-btn.reply { color: var(--color-primary); background: var(--color-primary-light); }
.action-btn.reply:hover { background: var(--color-primary); color: white; }
.action-btn.edit { color: var(--color-text-secondary); background: var(--bg-sub); }
.action-btn.edit:hover { background: var(--border-color); }
.action-btn.delete { color: #DC2626; background: #FEF2F2; }
.action-btn.delete:hover { background: #DC2626; color: white; }

.reply-form {
  margin-top: 16px;
  padding: var(--spacing-md);
  background: var(--bg-sub);
  border-radius: var(--radius-md);
  border-bottom: 3px solid var(--color-primary-light);
}

.reply-textarea {
  width: 100%;
  background: var(--bg-card);
  border: 1px solid var(--border-color-input);
  border-radius: var(--radius-md);
  resize: vertical;
  font-size: var(--font-size-sm);
  font-family: inherit;
  outline: none;
  padding: 12px;
  transition: border-color 0.25s ease;
  line-height: 1.5;
  color: var(--color-text-body);
}

.reply-textarea:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.reply-textarea::placeholder { color: var(--color-text-muted); }

.reply-actions { display: flex; justify-content: flex-end; gap: var(--spacing-sm); margin-top: 14px; }

.cancel-btn {
  padding: 8px 18px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-body);
  cursor: pointer;
  border-radius: var(--radius-sm);
  transition: all 0.25s ease;
}

.cancel-btn:hover { background: var(--bg-sub); }

.submit-btn {
  padding: 8px 20px;
  background: var(--color-primary);
  color: white;
  border: none;
  border-radius: var(--radius-sm);
  font-size: var(--font-size-sm);
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s ease;
}

.submit-btn:hover {
  background: var(--color-primary-hover);
  transform: translateY(-1px);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 6px;
  margin-top: var(--spacing-xl);
}

.page-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  cursor: pointer;
  color: var(--color-text-body);
  transition: all 0.25s ease;
  font-size: var(--font-size-sm);
  font-weight: 600;
}

.page-btn:hover:not(:disabled) { background: var(--color-primary); color: white; border-color: var(--color-primary); }
.page-btn.active { background: var(--color-primary); color: white; border-color: var(--color-primary); }
.page-btn:disabled { opacity: 0.4; cursor: not-allowed; }
.page-dots { padding: 0 8px; color: var(--color-text-muted); font-weight: 700; }

.empty-state {
  text-align: center;
  padding: 60px 40px;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color);
}

.empty-icon { font-size: 64px; color: var(--color-text-muted); margin-bottom: 16px; display: block; }
.empty-text { font-size: var(--font-size-base); color: var(--color-text-muted); margin: 0; }

@media (max-width: 1200px) {
  .merchant-page { margin-left: 0; padding: var(--spacing-lg); }
}

@media (max-width: 768px) {
  .merchant-page { padding: var(--spacing-md); }
  .stats-grid { grid-template-columns: 1fr; }
  .filter-bar { flex-direction: column; align-items: stretch; }
  .filter-left { flex-direction: column; }
  .comment-content { flex-direction: column; }
  .product-image { width: 100%; height: 160px; }
}
</style>