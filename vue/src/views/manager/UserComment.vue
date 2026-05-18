<template>
  <div class="user-comment-center">
    <div class="header">
      <el-icon class="back-icon" @click="goBack"><ArrowLeft /></el-icon>
      <h1 class="title">评价中心</h1>
      <div class="header-actions">
        <el-icon class="icon"><More /></el-icon>
        <el-icon class="icon"><Sunny /></el-icon>
      </div>
    </div>

    <div class="user-info">
      <img 
        :src="userAvatar" 
        class="avatar" 
        alt="" 
        onerror="this.src='https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
      />
      <div class="user-details">
        <h2 class="user-name">{{ user.name || '用户' }}</h2>
        <p class="user-stats">被浏览 {{ totalViewCount }} | 获赞 {{ totalLikeCount }}</p>
      </div>
    </div>

    <div class="stats-container">
      <div class="stat-item">
        <div class="stat-number">{{ pendingCount }}</div>
        <div class="stat-label">待评价</div>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <div class="stat-number">{{ totalCount }}</div>
        <div class="stat-label">全部</div>
      </div>
    </div>

    <div class="comment-list">
      <div v-if="comments.length === 0" class="empty-state">
        <el-empty description="暂无评价" />
      </div>
      <div v-else>
        <div class="time-section" v-for="(section, index) in commentSections" :key="section.month + '-' + index">
          <div class="section-title">{{ section.month }}</div>
          <div class="comment-item" v-for="comment in section.comments" :key="comment.id">
            <div class="comment-header">
              <el-tag size="small" type="success" class="comment-type">公开评价</el-tag>
              <span class="comment-rating">
                <el-rate v-model="comment.rating" disabled :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
              </span>
              <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
              <el-dropdown class="comment-more">
                <el-icon><More /></el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item>举报</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
            
            <div class="comment-content">{{ comment.content }}</div>
            
            <div class="comment-goods">
              <el-image :src="getImageUrl(comment.goodsImg)" class="goods-image" />
              <div class="goods-info">
                <div class="goods-name">{{ comment.goodsName }}</div>
                <div class="goods-price">¥{{ comment.price }}</div>
              </div>
              <el-icon class="arrow-icon"><ArrowRight /></el-icon>
            </div>
            
            <!-- 追评内容 -->
            <div class="append-list" v-if="comment.appendList && comment.appendList.length > 0">
              <div v-for="(append, index) in comment.appendList" :key="append.id" class="append-item">
                <el-tag size="small" type="warning" class="append-tag">追评</el-tag>
                <div class="append-content">{{ append.content }}</div>
                <div class="append-time">{{ formatTime(append.createTime) }}</div>
              </div>
            </div>
            
            <!-- 回复内容 -->
            <div class="reply-list" v-if="comment.replyList && comment.replyList.length > 0">
              <div v-for="(reply, index) in comment.replyList" :key="reply.id" class="reply-item">
                <div class="reply-header">
                  <span class="reply-user">{{ reply.userName || '用户' }}</span>
                  <span class="reply-time">{{ formatTime(reply.createTime) }}</span>
                </div>
                <div class="reply-content">{{ reply.content }}</div>
              </div>
            </div>
            
            <div class="comment-stats">
              <div class="stat-item" @click="incrementView(comment.id)">
                <el-icon><View /></el-icon>
                <span>{{ comment.viewCount || 0 }}次</span>
              </div>
              <div class="stat-item" @click="toggleLike(comment)" :class="{ 'liked': comment.isLiked }">
                <el-icon :size="16"><Star /></el-icon>
                <span>{{ comment.likeCount || 0 }}</span>
              </div>
              <div class="stat-item" @click="openReplyDialog(comment.id)">
                <el-icon><ChatDotRound /></el-icon>
                <span>{{ comment.commentCount || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 评论对话框 -->
    <el-dialog v-model="replyDialogVisible" title="写评论" width="90%" max-width="500px">
      <el-form :model="replyForm" label-width="80px">
        <el-form-item label="评论内容">
          <el-input
            v-model="replyForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入评论内容..."
            :maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">提交评论</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ArrowLeft, More, Sunny, View, Star, ChatDotRound, ArrowRight } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()

const user = ref(JSON.parse(localStorage.getItem('system-user') || '{}'))
const comments = ref([])
const pendingCount = ref(0)
const totalCount = ref(0)
const totalViewCount = ref(0)
const totalLikeCount = ref(0)
const avatarUrl = ref('')

const replyDialogVisible = ref(false)
const replyForm = ref({
  commentId: null,
  content: ''
})

const commentSections = computed(() => {
  const sections = {}
  
  comments.value.forEach(comment => {
    const date = new Date(comment.createTime)
    const month = `${date.getMonth() + 1}/${date.getFullYear()}`
    
    if (!sections[month]) {
      sections[month] = {
        month: month,
        comments: []
      }
    }
    
    sections[month].comments.push(comment)
  })
  
  return Object.values(sections)
})

const userAvatar = computed(() => {
  const avatar = user.value.avatar
  if (!avatar || avatar === 'null' || avatar === 'undefined') {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }
  
  const avatarStr = String(avatar).trim()
  
  if (avatarStr.startsWith('http')) {
    return avatarStr
  }
  
  if (avatarStr.startsWith('/files/')) {
    return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${avatarStr}`
  }
  
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${avatarStr}`
})

const getImageUrl = (url) => {
  if (!url) return 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'
  if (url.startsWith('http')) return url
  if (url.startsWith('/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${url}`
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${url}`
}

const formatTime = (time) => {
  if (!time) return ''
  if (typeof time === 'string') {
    const date = new Date(time)
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
  }
  return time
}

const loadUserInfo = () => {
  if (user.value.id) {
    request.get(`/api/user/selectById/${user.value.id}`).then(res => {
      if (res.code === '200' && res.data) {
        // 合并数据，保留原有token
        const updatedData = {
          ...user.value,
          ...res.data,
          token: user.value.token
        }
        user.value = updatedData
        
        // 更新localStorage
        localStorage.setItem('system-user', JSON.stringify(updatedData))
      }
    }).catch(error => {
      console.error('获取用户信息失败:', error)
    })
  }
}

const loadComments = () => {
  request.get('/api/comment/completed', {
    params: {
      userId: user.value.id
    }
  }).then(res => {
    if (res.code === '200') {
      comments.value = res.data || []
    } else {
      ElMessage.error(res.msg || '获取评价失败')
    }
  }).catch(err => {
    console.error('获取评价失败:', err)
    ElMessage.error('获取评价失败')
  })
  
  loadStats()
}

const loadStats = () => {
  request.get('/api/comment/stats', {
    params: {
      userId: user.value.id
    }
  }).then(res => {
    if (res.code === '200') {
      pendingCount.value = res.data?.pendingCount || 0
      totalCount.value = res.data?.completedCount || 0
      totalViewCount.value = res.data?.totalViewCount || 0
      totalLikeCount.value = res.data?.totalLikeCount || 0
    }
  }).catch(err => {
    console.error('获取评价统计失败:', err)
  })
}

const handleAvatarError = (e) => {
  e.target.src = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
}

const goBack = () => {
  router.push('/user')
}

// 点赞功能
const toggleLike = (comment) => {
  request.post('/api/comment/toggleLike', {
    commentId: comment.id,
    userId: user.value.id
  }).then(res => {
    if (res.code === '200' && res.data) {
      comment.isLiked = res.data.isLiked
      comment.likeCount = res.data.likeCount || 0
      ElMessage.success(comment.isLiked ? '点赞成功' : '取消点赞成功')
      loadStats()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  }).catch(err => {
    console.error('点赞失败:', err)
    ElMessage.error('操作失败')
  })
}

// 增加浏览量
const incrementView = (commentId) => {
  request.post('/api/comment/view', {
    commentId: commentId
  }).then(res => {
    if (res.code === '200') {
      // 更新本地状态
      const comment = comments.value.find(c => c.id === commentId)
      if (comment) {
        comment.viewCount = (comment.viewCount || 0) + 1
      }
    }
  }).catch(err => {
    console.error('增加浏览量失败:', err)
  })
}

// 打开评论对话框
const openReplyDialog = (commentId) => {
  replyForm.value = {
    commentId: commentId,
    content: ''
  }
  replyDialogVisible.value = true
}

// 提交评论
const submitReply = () => {
  if (!replyForm.value.content || !replyForm.value.content.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  request.post('/api/comment/reply', {
    parentId: replyForm.value.commentId,
    userId: user.value.id,
    content: replyForm.value.content.trim()
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('评论成功')
      replyDialogVisible.value = false
      loadComments()
      loadStats()
    } else {
      ElMessage.error(res.msg || '评论失败')
    }
  }).catch(err => {
    console.error('评论失败:', err)
    ElMessage.error('评论失败')
  })
}

onMounted(() => {
  loadUserInfo()
  loadComments()
})
</script>

<style scoped>
.user-comment-center {
  min-height: 100vh;
  background-color: #f8f9fa;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-icon {
  font-size: 20px;
  cursor: pointer;
  color: #333;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 16px;
}

.icon {
  font-size: 20px;
  color: #666;
}

.user-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 0;
  background-color: #fff;
  margin-bottom: 10px;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 12px;
  border: 2px solid #f0f0f0;
}

.user-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 4px 0;
}

.user-stats {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.stats-container {
  display: flex;
  background-color: #fff;
  margin-bottom: 10px;
  border-radius: 8px;
  overflow: hidden;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

.stat-number {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.stat-divider {
  width: 1px;
  background-color: #f0f0f0;
}

.comment-list {
  padding: 0 16px 20px;
}

.empty-state {
  padding: 60px 0;
  text-align: center;
}

.time-section {
  margin-bottom: 20px;
}

.section-title {
  font-size: 14px;
  color: #999;
  margin: 16px 0 12px 0;
  padding-left: 4px;
}

.comment-item {
  background-color: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  flex-wrap: wrap;
  gap: 8px;
}

.comment-type {
  margin-right: 8px;
}

.comment-rating {
  margin-right: 12px;
}

.comment-time {
  font-size: 12px;
  color: #999;
  margin-right: auto;
}

.comment-more {
  font-size: 16px;
  color: #999;
  cursor: pointer;
}

.comment-content {
  font-size: 15px;
  line-height: 1.5;
  color: #333;
  margin-bottom: 12px;
  word-break: break-word;
}

.comment-goods {
  display: flex;
  align-items: center;
  background-color: #f8f9fa;
  border-radius: 6px;
  padding: 12px;
  margin-bottom: 12px;
}

.goods-image {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  margin-right: 12px;
}

.goods-info {
  flex: 1;
  min-width: 0;
}

.goods-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.goods-price {
  font-size: 14px;
  color: #ff4d4f;
  font-weight: 500;
}

.arrow-icon {
  font-size: 16px;
  color: #999;
}

.comment-stats {
  display: flex;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.comment-stats .stat-item {
  display: flex;
  align-items: center;
  margin-right: 16px;
  padding: 0;
  flex: none;
}

.comment-stats .stat-item span {
  margin-left: 4px;
}

/* 追评样式 */
.append-list {
  margin: 12px 0;
  padding: 12px;
  background-color: #f8f9fa;
  border-radius: 6px;
}

.append-item {
  margin-bottom: 10px;
}

.append-item:last-child {
  margin-bottom: 0;
}

.append-tag {
  margin-bottom: 8px;
}

.append-content {
  font-size: 14px;
  line-height: 1.5;
  color: #333;
  margin-bottom: 4px;
  word-break: break-word;
}

.append-time {
  font-size: 12px;
  color: #999;
}

/* 回复样式 */
.reply-list {
  margin: 12px 0;
  padding: 12px;
  background-color: #f0f9eb;
  border-radius: 6px;
  border-left: 3px solid #67c23a;
}

.reply-item {
  margin-bottom: 10px;
  padding-bottom: 10px;
  border-bottom: 1px dashed #e6f7ff;
}

.reply-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}

.reply-user {
  font-size: 13px;
  font-weight: 500;
  color: #333;
}

.reply-content {
  font-size: 13px;
  line-height: 1.5;
  color: #666;
  word-break: break-word;
}

/* 点赞样式 */
.stat-item {
  cursor: pointer;
  transition: all 0.2s;
}

.stat-item:hover {
  color: #ff9900;
}

.stat-item.liked {
  color: #ff9900;
}

.stat-item.liked .el-icon {
  fill: #ff9900;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header {
    padding: 12px 16px;
  }
  
  .user-info {
    padding: 20px 0;
  }
  
  .comment-list {
    padding: 0 12px 16px;
  }
  
  .comment-item {
    padding: 12px;
  }
}
</style>