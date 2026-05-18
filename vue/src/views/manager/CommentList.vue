﻿﻿﻿﻿﻿﻿<template>
  <div class="comment-list-container">
    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 头部区域 -->
      <header class="content-header">
        <div class="header-text">
          <h2 class="page-title">我的评价</h2>
          <p class="page-subtitle">查看和管理您的所有评价</p>
        </div>
      </header>

      <!-- 评价列表 -->
      <div class="comments-grid">
        <!-- 评价卡片 -->
        <div class="comment-card" v-for="item in commentList" :key="item.id">
          <div class="comment-header" @click="goToGoods(item.goodsId)">
            <div class="goods-image">
              <img :src="getImageUrl(item.goodsImg)" :alt="item.goodsName" />
            </div>
            <div class="goods-info">
              <h3 class="goods-name">{{ item.goodsName }}</h3>
              <div class="rating-container">
                <div class="rating-stars">
                  <span 
                    v-for="i in 5" 
                    :key="i"
                    class="star" 
                    :class="{ 'active': i <= item.rating }"
                  >
                    ★
                  </span>
                </div>
                <span class="rating-text">{{ item.rating }}分</span>
              </div>
            </div>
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

          <div class="merchant-reply" v-if="item.merchantReply">
            <div class="reply-header">
              <span class="reply-tag merchant">商家回复</span>
            </div>
            <p class="reply-content">{{ item.merchantReply }}</p>
          </div>

          <div class="comment-footer">
            <span class="comment-time">{{ formatTime(item.createTime) }}</span>
            <div class="action-buttons">
              <button 
                class="action-btn like-btn"
                :class="{ liked: item.isLiked }"
                @click="toggleLike(item)"
              >
                <span class="like-icon">{{ item.isLiked ? '❤️' : '🤍' }}</span>
                <span class="like-count">{{ item.likeCount || 0 }}</span>
              </button>
              <button 
                v-if="item.status !== 'deleted'"
                class="action-btn secondary"
                @click="showAppendInput(item)"
              >
                追评
              </button>
              <button 
                v-if="item.status !== 'deleted'"
                class="action-btn delete"
                @click="deleteComment(item)"
              >
                删除
              </button>
            </div>
          </div>
        </div>

        <!-- 空评价提示 -->
        <div v-if="commentList.length === 0" class="empty-comments">
          <span class="material-symbols-outlined empty-icon">rate_review</span>
          <p class="empty-text">暂无评价记录</p>
        </div>
      </div>
    </div>

    <!-- 追评弹窗 -->
    <el-dialog v-model="appendVisible" title="追加评价" width="500px">
      <el-form :model="appendForm" label-width="80px">
        <el-form-item label="追评内容">
          <el-input 
            v-model="appendForm.content" 
            type="textarea" 
            :rows="4"
            placeholder="请输入追评内容"
            maxlength="300"
            show-word-limit
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="appendVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAppend">提交追评</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref, onMounted} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import {useRouter} from "vue-router";

const router = useRouter()

const commentList = ref([])
const appendVisible = ref(false)
const currentComment = ref(null)
const appendForm = reactive({
  content: ''
})

const loadComments = async () => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (!user.id) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    const res = await request.get(`/api/comment/selectByUserId/${user.id}`)
    if (res.code === '200') {
      commentList.value = res.data || []
    }
  } catch (error) {
    console.error('加载评论失败:', error)
    ElMessage.error('加载评论失败')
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

const previewImage = (images, index) => {
  const urls = images.split(',').map(img => getImageUrl(img))
  // 这里可以使用Element Plus的图片预览组件，或者自定义预览
  console.log('预览图片:', urls, index)
}

const goToGoods = (goodsId) => {
  router.push({
    path: '/goodsDetail',
    query: { id: goodsId }
  })
}

const showAppendInput = (item) => {
  currentComment.value = item
  appendForm.content = ''
  appendVisible.value = true
}

const submitAppend = async () => {
  if (!appendForm.content.trim()) {
    ElMessage.warning('请输入追评内容')
    return
  }
  
  const user = JSON.parse(localStorage.getItem('system-user') || '{}')
  
  try {
    const res = await request.post('/api/comment/append', {
      commentId: currentComment.value.id,
      userId: user.id,
      content: appendForm.content.trim()
    })
    
    if (res.code === '200') {
      ElMessage.success('追评成功')
      appendVisible.value = false
      loadComments()
    } else {
      ElMessage.error(res.msg || '追评失败')
    }
  } catch (error) {
    console.error('追评失败:', error)
    ElMessage.error('追评失败')
  }
}

const deleteComment = (item) => {
  ElMessageBox.confirm('确定删除该评价吗？', '删除确认', { type: 'warning' }).then(() => {
    const user = JSON.parse(localStorage.getItem('system-user') || '{}')
    request.delete(`/api/comment/delete/${item.id}?userId=${user.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadComments()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    })
  }).catch(() => {})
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
    }
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

onMounted(() => {
  loadComments()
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

.comment-list-container {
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
  align-items: center;
  gap: 16px;
  cursor: pointer;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(194, 201, 187, 0.1);
}

.goods-image {
  width: 80px;
  height: 80px;
  background-color: var(--surface-container);
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.goods-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.goods-info {
  flex: 1;
}

.goods-name {
  font-weight: 600;
  color: var(--on-surface);
  margin-bottom: 8px;
}

.rating-container {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rating-stars {
  display: flex;
  gap: 4px;
}

.star {
  font-size: 16px;
  color: #e0e0e0;
  transition: color 0.2s;
}

.star.active {
  color: #ffc107;
}

.rating-text {
  font-size: 14px;
  color: var(--on-surface-variant);
  font-weight: 500;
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
.merchant-reply {
  background-color: #f0f9eb;
  padding: 16px;
  border-radius: 8px;
  margin: 16px 0;
}

.admin-reply {
  background-color: #fdf6ec;
  padding: 16px;
  border-radius: 8px;
  margin: 16px 0;
}

.reply-header {
  margin-bottom: 8px;
}

.reply-tag {
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 12px;
  font-weight: 600;
}

.reply-tag.merchant {
  background-color: #67c23a;
  color: white;
}

.reply-tag.admin {
  background-color: #e6a23c;
  color: white;
}

.reply-content {
  font-size: 14px;
  line-height: 1.5;
  color: var(--on-surface);
}

/* 评价底部 */
.comment-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid rgba(194, 201, 187, 0.1);
}

.comment-time {
  font-size: 14px;
  color: var(--on-surface-variant);
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.action-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 9999px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.action-btn.secondary {
  background-color: var(--surface-container-low);
  color: var(--on-surface-variant);
}

.action-btn.secondary:hover {
  background-color: var(--surface-container-high);
}

.action-btn.delete {
  background-color: rgba(186, 26, 26, 0.1);
  color: var(--error);
}

.action-btn.delete:hover {
  background-color: rgba(186, 26, 26, 0.2);
}

.action-btn.like-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  background-color: var(--surface-container-low);
  color: var(--on-surface-variant);
}

.action-btn.like-btn.liked {
  background-color: rgba(229, 57, 53, 0.08);
  color: #e53935;
}

.action-btn.like-btn:hover {
  background-color: var(--surface-container-high);
}

.like-icon {
  font-size: 14px;
  line-height: 1;
}

.like-count {
  font-size: 13px;
  font-weight: 600;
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