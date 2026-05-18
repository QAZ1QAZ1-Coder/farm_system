﻿﻿﻿﻿﻿﻿<template>
  <div class="goods-comment-container">
    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 头部区域 -->
      <header class="content-header">
        <div class="header-text">
          <h2 class="page-title">商品评价</h2>
          <p class="page-subtitle">查看其他用户对该商品的评价</p>
        </div>
      </header>

      <!-- 评价统计 -->
      <div class="comment-stats" v-if="commentStats">
        <div class="stats-overview">
          <div class="average-rating">
            <span class="rating-value">{{ commentStats.averageRating || 0 }}</span>
            <div class="rating-stars">
              <span 
                v-for="i in 5" 
                :key="i"
                class="star" 
                :class="{ 'active': i <= (commentStats.averageRating || 0) }"
              >
                ★
              </span>
            </div>
            <span class="rating-count">({{ commentStats.totalCount || 0 }}条评价)</span>
          </div>
          <div class="rating-distribution">
            <div class="distribution-item" v-for="i in 5" :key="i">
              <span class="rating-label">{{ i }}星</span>
              <div class="rating-bar">
                <div 
                  class="rating-bar-fill" 
                  :style="{ width: (commentStats[`rating${i}Count`] || 0) / (commentStats.totalCount || 1) * 100 + '%' }"
                ></div>
              </div>
              <span class="rating-percentage">{{ Math.round(((commentStats[`rating${i}Count`] || 0) / (commentStats.totalCount || 1) * 100)) }}%</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 评价列表 -->
      <div class="comments-grid">
        <!-- 评价卡片 -->
        <div class="comment-card" v-for="item in commentList" :key="item.id">
          <div class="comment-header">
            <div class="user-info">
              <div class="user-avatar">
                <span class="avatar-text">{{ getUserName(item.userId) }}</span>
              </div>
              <div class="user-details">
                <span class="user-name">{{ item.anonymous ? '匿名用户' : '用户' + item.userId }}</span>
                <div class="rating-stars small">
                  <span 
                    v-for="i in 5" 
                    :key="i"
                    class="star" 
                    :class="{ 'active': i <= item.rating }"
                  >
                    ★
                  </span>
                </div>
              </div>
            </div>
            <span class="comment-time">{{ formatTime(item.createTime) }}</span>
          </div>

          <div class="comment-content">
            <p>{{ item.content }}</p>
          </div>

          <div class="comment-images" v-if="item.images">
            <img 
              v-for="(img, index) in item.images.split(',')" 
              :key="index"
              :src="getImageUrl(img)" 
              class="comment-img"
              @click="previewImage(item.images, index)"
            />
          </div>

          <div class="append-list" v-if="item.appendList && item.appendList.length > 0">
            <div class="append-item" v-for="append in item.appendList" :key="append.id">
              <div class="append-header">
                <span class="append-tag">追评</span>
                <span class="append-time">{{ formatTime(append.createTime) }}</span>
              </div>
              <p class="append-content">{{ append.content }}</p>
            </div>
          </div>

          <div class="admin-reply" v-if="item.adminReply">
            <div class="reply-header">
              <span class="reply-tag">商家回复</span>
            </div>
            <p class="reply-content">{{ item.adminReply }}</p>
          </div>

          <div class="comment-footer">
            <div class="comment-actions">
              <span class="action-item" @click="toggleLike(item)">
                <span class="material-symbols-outlined">favorite</span>
                <span>{{ item.likeCount || 0 }}</span>
              </span>
              <span class="action-item" @click="showReplyInput(item)">
                <span class="material-symbols-outlined">chat</span>
                <span>{{ item.replyCount || 0 }}</span>
              </span>
            </div>
          </div>
        </div>

        <!-- 空评价提示 -->
        <div v-if="commentList.length === 0" class="empty-comments">
          <span class="material-symbols-outlined empty-icon">rate_review</span>
          <p class="empty-text">暂无评价</p>
        </div>
      </div>
    </div>

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyVisible" title="回复评价" width="500px">
      <el-form :model="replyForm" label-width="80px">
        <el-form-item label="回复内容">
          <el-input 
            v-model="replyForm.content" 
            type="textarea" 
            :rows="4"
            placeholder="请输入回复内容"
            maxlength="200"
            show-word-limit
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref, onMounted} from "vue";
import {ElMessage} from "element-plus";
import {useRoute} from "vue-router";

const route = useRoute()

const commentList = ref([])
const commentStats = ref(null)
const replyVisible = ref(false)
const currentComment = ref(null)
const replyForm = reactive({
  content: ''
})

const goodsId = ref('')

const loadComments = async () => {
  try {
    const res = await request.get(`/api/comment/selectByGoodsId/${goodsId.value}`)
    if (res.code === '200') {
      commentList.value = res.data || []
    }
  } catch (error) {
    console.error('加载评论失败:', error)
    ElMessage.error('加载评论失败')
  }
}

const loadCommentStats = async () => {
  try {
    const res = await request.get(`/api/comment/stats/${goodsId.value}`)
    if (res.code === '200') {
      commentStats.value = res.data || {}
    }
  } catch (error) {
    console.error('加载评论统计失败:', error)
  }
}

const getImageUrl = (img) => {
  if (!img) {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }

  if (img.startsWith('http')) {
    return img
  }

  if (img.startsWith('/api/files/')) {
    return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}${img}`
  }

  if (img.startsWith('/files/')) {
    return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${img}`
  }

  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${img}`
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

const getUserName = (userId) => {
  // 生成用户名首字母或其他标识
  return userId.toString().charAt(0).toUpperCase()
}

const previewImage = (images, index) => {
  const urls = images.split(',').map(img => getImageUrl(img))
  // 这里可以使用Element Plus的图片预览组件，或者自定义预览
  console.log('预览图片:', urls, index)
}

const toggleLike = async (item) => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (!user.id) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    const res = await request.post('/api/comment/toggleLike', {
      commentId: item.id,
      userId: user.id
    })
    
    if (res.code === '200') {
      item.isLiked = !item.isLiked
      item.likeCount = item.isLiked ? (item.likeCount || 0) + 1 : (item.likeCount || 1) - 1
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

const showReplyInput = (item) => {
  currentComment.value = item
  replyForm.content = ''
  replyVisible.value = true
}

const submitReply = async () => {
  if (!replyForm.content.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  const user = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (!user.id) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    const res = await request.post('/api/comment/reply', {
      parentId: currentComment.value.id,
      userId: user.id,
      content: replyForm.content.trim()
    })
    
    if (res.code === '200') {
      ElMessage.success('回复成功')
      replyVisible.value = false
      loadComments()
    } else {
      ElMessage.error(res.msg || '回复失败')
    }
  } catch (error) {
    console.error('回复失败:', error)
    ElMessage.error('回复失败')
  }
}

onMounted(() => {
  // 从路由参数中获取商品ID
  goodsId.value = route.query.id || ''
  if (goodsId.value) {
    loadComments()
    loadCommentStats()
  }
})
</script>

<style scoped>
/* Google Fonts 导入 */
@import url('https://fonts.googleapis.com/css2?family=Epilogue:wght@700;800;900&family=Manrope:wght@400;500;600;700&display=swap');

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Manrope', sans-serif;
  background-color: #f4f4f0;
  color: #1b1c1a;
}

.goods-comment-container {
  min-height: 100vh;
  background-color: #f4f4f0;
  position: relative;
  --primary: #154212;
  --primary-container: #2d5a27;
  --on-primary: #ffffff;
  --on-surface: #1b1c1a;
  --on-surface-variant: #42493e;
  --surface: #faf9f5;
  --surface-container-lowest: #ffffff;
  --surface-container-low: #f4f4f0;
  --surface-container: #efeeea;
  --surface-container-high: #e9e8e4;
  --surface-container-highest: #e3e2df;
  --outline: #72796e;
  --outline-variant: #c2c9bb;
  --error: #ba1a1a;
  --tertiary: #715c00;
  --secondary-container: #ffca98;
  --on-secondary-container: #7a532a;
}

/* 主内容区域 */
.main-content {
  padding: 48px 24px 96px;
  background-color: white;
  box-shadow: -12px 0 32px rgba(0, 0, 0, 0.03);
  position: relative;
  min-height: 100vh;
  margin-left: 0;
}

@media (min-width: 1024px) {
  .main-content {
    padding: 48px 48px 48px;
  }
}

/* 头部 */
.content-header {
  margin-bottom: 48px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 24px;
}

@media (min-width: 768px) {
  .content-header {
    flex-direction: row;
    align-items: flex-end;
  }
}

.page-title {
  font-family: 'Epilogue', sans-serif;
  font-size: 2.25rem;
  font-weight: 800;
  color: var(--primary);
  letter-spacing: -0.025em;
  margin-bottom: 12px;
}

@media (min-width: 768px) {
  .page-title {
    font-size: 3rem;
  }
}

.page-subtitle {
  color: var(--on-surface-variant);
  font-weight: 500;
  font-size: 1.125rem;
}

/* 评价统计 */
.comment-stats {
  background-color: var(--surface-container-low);
  padding: 32px;
  border-radius: 16px;
  margin-bottom: 48px;
}

.stats-overview {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.average-rating {
  display: flex;
  align-items: center;
  gap: 24px;
}

.rating-value {
  font-size: 3rem;
  font-weight: 800;
  color: var(--primary);
  font-family: 'Epilogue', sans-serif;
}

.rating-stars {
  display: flex;
  gap: 8px;
}

.star {
  font-size: 24px;
  color: #e0e0e0;
  transition: color 0.2s;
}

.star.active {
  color: #ffc107;
}

.rating-count {
  font-size: 16px;
  color: var(--on-surface-variant);
  font-weight: 500;
}

.rating-distribution {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.distribution-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.rating-label {
  width: 40px;
  font-size: 14px;
  color: var(--on-surface-variant);
}

.rating-bar {
  flex: 1;
  height: 8px;
  background-color: var(--surface-container-high);
  border-radius: 4px;
  overflow: hidden;
}

.rating-bar-fill {
  height: 100%;
  background-color: #ffc107;
  transition: width 0.3s;
}

.rating-percentage {
  width: 60px;
  font-size: 14px;
  color: var(--on-surface-variant);
  text-align: right;
}

/* 评价网格 */
.comments-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 32px;
}

@media (min-width: 1024px) {
  .comments-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 评价卡片 */
.comment-card {
  background-color: var(--surface-container-lowest);
  padding: 24px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(194, 201, 187, 0.2);
  transition: transform 0.2s, box-shadow 0.2s;
}

.comment-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

/* 评价头部 */
.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(194, 201, 187, 0.1);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: var(--primary-container);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 18px;
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-weight: 600;
  color: var(--on-surface);
  font-size: 14px;
}

.rating-stars.small {
  gap: 2px;
}

.rating-stars.small .star {
  font-size: 14px;
}

.comment-time {
  font-size: 14px;
  color: var(--on-surface-variant);
}

/* 评价内容 */
.comment-content {
  font-size: 16px;
  line-height: 1.6;
  color: var(--on-surface);
  padding: 16px 0;
  border-bottom: 1px solid rgba(194, 201, 187, 0.1);
}

/* 评价图片 */
.comment-images {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid rgba(194, 201, 187, 0.1);
}

.comment-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  cursor: pointer;
  transition: transform 0.2s;
}

.comment-img:hover {
  transform: scale(1.05);
}

/* 追评 */
.append-list {
  background-color: var(--surface-container-low);
  padding: 16px;
  border-radius: 8px;
  margin: 16px 0;
}

.append-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.append-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.append-tag {
  background-color: var(--tertiary);
  color: white;
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 12px;
  font-weight: 600;
}

.append-time {
  font-size: 14px;
  color: var(--on-surface-variant);
}

.append-content {
  font-size: 14px;
  line-height: 1.5;
  color: var(--on-surface);
}

/* 商家回复 */
.admin-reply {
  background-color: #f0f9eb;
  padding: 16px;
  border-radius: 8px;
  margin: 16px 0;
}

.reply-header {
  margin-bottom: 8px;
}

.reply-tag {
  background-color: #67c23a;
  color: white;
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 12px;
  font-weight: 600;
}

.reply-content {
  font-size: 14px;
  line-height: 1.5;
  color: var(--on-surface);
}

/* 评价底部 */
.comment-footer {
  padding-top: 16px;
  border-top: 1px solid rgba(194, 201, 187, 0.1);
}

.comment-actions {
  display: flex;
  gap: 32px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--on-surface-variant);
  cursor: pointer;
  transition: color 0.2s;
}

.action-item:hover {
  color: var(--primary);
}

.action-item .material-symbols-outlined {
  font-size: 18px;
}

/* 空评价提示 */
.empty-comments {
  grid-column: 1 / -1;
  text-align: center;
  padding: 64px 24px;
  background-color: var(--surface-container-lowest);
  border-radius: 1rem;
  box-shadow: 0 12px 32px -4px rgba(27, 28, 26, 0.06);
  border: 1px solid rgba(194, 201, 187, 0.1);
}

.empty-icon {
  font-size: 4rem;
  color: var(--outline);
  margin-bottom: 16px;
}

.empty-text {
  color: var(--on-surface-variant);
  font-size: 1.125rem;
}
</style>