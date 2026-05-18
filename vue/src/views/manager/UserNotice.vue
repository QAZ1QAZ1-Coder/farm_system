<template>
  <div class="announcement-page">
    <!-- Hero Section -->
    <section class="hero-section">
      <div class="hero-bg">
        <img class="hero-image" alt="助农公告" src="https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=1920&q=80" />
        <div class="hero-overlay"></div>
      </div>
      <div class="hero-content">
        <div class="hero-text">
          <h1 class="hero-title">助农公告</h1>
          <p class="hero-description">
            汇聚最新农业政策，分享乡村致富智慧。<br />
            通过数字化赋能，共建现代化美丽乡村，让每一寸土地都焕发生机。
          </p>
          <div class="hero-buttons">
            <button class="btn-primary" @click="scrollToContent">立即查看最新公告 <span class="material-symbols-outlined">arrow_forward</span></button>
            <button class="btn-secondary" @click="goToHome">返回首页</button>
          </div>
        </div>
      </div>
    </section>

    <div ref="contentRef" class="content-wrapper">
      <!-- Policy & Stories Grid -->
      <div class="policy-stories-grid">
        <!-- Section 1: 最新公告 -->
        <section class="policy-section">
          <div class="section-header">
            <div>
              <h2 class="section-title">最新公告</h2>
              <p class="section-subtitle">了解平台最新动态和重要通知</p>
            </div>
          </div>
          <div class="policy-list" v-if="notices.length > 0">
            <div v-for="(notice, index) in notices.slice(0, 5)" :key="notice.id" :class="['policy-item', { 'primary': index === 0 }]">
              <div :class="['policy-date', index === 0 ? 'primary' : 'default']" @click="viewNotice(notice)">
                <span class="date-day">{{ formatDate(notice.time).day }}</span>
                <span class="date-month">{{ formatDate(notice.time).month }}</span>
              </div>
              <div class="policy-content" @click="viewNotice(notice)">
                <span :class="['policy-badge', notice.status === 'published' ? 'green' : 'default']">{{ notice.status === 'published' ? '已发布' : '草稿' }}</span>
                <h3 class="policy-title">{{ notice.title }}</h3>
                <p class="policy-desc">{{ notice.content?.substring(0, 60) || '' }}...</p>
              </div>
              <div class="policy-actions" @click.stop>
                <button class="action-icon-btn delete-btn" @click="handleDeleteNotice(notice.id)" title="删除">
                  <span class="material-symbols-outlined">delete</span>
                </button>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">
            <span class="material-symbols-outlined">campaign</span>
            <p>暂无公告信息</p>
          </div>
        </section>

        <!-- Section 2: 热门推荐 -->
        <section class="case-section">
          <div class="case-header">
            <h2 class="section-title">热门推荐</h2>
            <p class="section-subtitle">精选重要公告，不容错过</p>
          </div>
          <div v-if="featuredNotice" class="case-card" @click="viewNotice(featuredNotice)">
            <img class="case-image" alt="热门公告" :src="getNoticeImage(featuredNotice)" />
            <div class="case-overlay"></div>
            <div class="case-content">
              <div class="case-tags">
                <span :class="['case-tag', featuredNotice.status === 'published' ? 'tag-published' : 'tag-draft']">{{ featuredNotice.status === 'published' ? '重点推荐' : '草稿' }}</span>
                <span class="case-location">{{ featuredNotice.time?.substring(0, 10) || '' }}</span>
              </div>
              <h3 class="case-title">{{ featuredNotice.title }}</h3>
              <p class="case-desc">{{ featuredNotice.content?.substring(0, 80) || '' }}...</p>
              <button class="case-btn">查看详情 <span class="material-symbols-outlined">menu_book</span></button>
            </div>
          </div>
          <div v-else class="case-card empty-case">
            <div class="case-content center-content">
              <span class="material-symbols-outlined large-icon">info</span>
              <p>暂无热门推荐</p>
            </div>
          </div>
        </section>
      </div>

      <!-- All Notices Section -->
      <section class="classroom-section">
        <div class="classroom-header">
          <div>
            <h2 class="section-title">全部公告</h2>
            <p class="section-subtitle">浏览所有平台公告信息</p>
          </div>
        </div>
        <div class="notices-grid" v-if="notices.length > 0">
          <div v-for="notice in notices" :key="notice.id" :class="['notice-card', { 'featured': notice.isTop }]">
            <div class="card-image" @click="viewNotice(notice)">
              <img :src="getNoticeImage(notice)" :alt="notice.title" />
              <span :class="['card-badge', notice.status === 'published' ? 'published' : 'draft']">{{ notice.status === 'published' ? '已发布' : '草稿' }}</span>
            </div>
            <div class="card-content" @click="viewNotice(notice)">
              <h4 class="card-title">{{ notice.title }}</h4>
              <div class="card-meta">
                <span><span class="material-symbols-outlined">schedule</span>{{ notice.time?.substring(0, 10) || '' }}</span>
                <span><span class="material-symbols-outlined">visibility</span>{{ notice.views || 0 }} 阅读</span>
              </div>
            </div>
            <div class="card-actions-row">
              <button class="card-action-btn delete" @click.stop="handleDeleteNotice(notice.id)">
                <span class="material-symbols-outlined">delete</span> 删除
              </button>
            </div>
          </div>
        </div>
        <div v-else class="empty-state full-width">
          <span class="material-symbols-outlined">campaign</span>
          <p>暂无公告数据</p>
        </div>
      </section>
    </div>

    <!-- CTA Section -->
    <section class="cta-section">
      <div class="cta-container">
        <h2 class="cta-title">关注我们，获取最新资讯</h2>
        <p class="cta-description">
          订阅我们的通知服务，第一时间获取平台重要公告和政策解读。
        </p>
        <div class="cta-buttons">
          <button class="cta-primary" @click="refreshData">刷新公告</button>
          <button class="cta-secondary" @click="goToHome">返回首页</button>
        </div>
      </div>
    </section>

    <!-- Notice Detail Dialog -->
    <el-dialog v-model="showDetailDialog" width="720px" class="notice-detail-dialog">
      <template #header>
        <div class="detail-header">
          <h3 class="detail-title">{{ currentNotice?.title }}</h3>
          <div class="detail-header-meta">
            <span class="meta-tag"><span class="material-symbols-outlined">schedule</span> {{ currentNotice?.time }}</span>
            <span :class="['meta-tag', currentNotice?.status === 'published' ? 'tag-published' : 'tag-draft']">
              <span class="material-symbols-outlined">{{ currentNotice?.status === 'published' ? 'check_circle' : 'edit_note' }}</span>
              {{ currentNotice?.status === 'published' ? '已发布' : '草稿' }}
            </span>
            <span class="meta-tag"><span class="material-symbols-outlined">visibility</span> {{ currentNotice?.views || 0 }} 阅读</span>
          </div>
        </div>
      </template>

      <div class="notice-detail-body" v-if="currentNotice">
        <div class="detail-cover" v-if="currentNotice.image">
          <img :src="currentNotice.image" :alt="currentNotice.title" />
        </div>
        <div class="detail-content-text" v-html="formatContent(currentNotice.content)"></div>
      </div>
      <template #footer>
        <button class="detail-action-btn danger" @click="handleDeleteNotice(currentNotice.id)">
          <span class="material-symbols-outlined">delete</span> 删除
        </button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const contentRef = ref(null)
const showDetailDialog = ref(false)
const currentNotice = ref(null)

// 公告数据
const notices = ref([])

// 热门公告
const featuredNotice = computed(() => {
  return notices.value.find(n => n.views > 100) || notices.value[0] || null
})

// 页面加载时获取公告数据
onMounted(() => {
  fetchNotices()
})

// 获取公告列表
const fetchNotices = async () => {
  try {
    const response = await request.get('/api/notice/selectPage', {
      params: { pageNum: 1, pageSize: 20, status: 'published' }
    })

    if (response.code === 200 || response.code === '200') {
      const data = response.data
      notices.value = data.list || data.records || []
    }
  } catch (error) {
    console.error('获取公告失败:', error)
  }
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return { day: '--', month: '--' }
  
  try {
    const date = new Date(dateStr)
    if (isNaN(date.getTime())) return { day: '--', month: '--' }
    
    const day = String(date.getDate()).padStart(2, '0')
    const months = ['01月', '02月', '03月', '04月', '05月', '06月', '07月', '08月', '09月', '10月', '11月', '12月']
    const month = months[date.getMonth()]
    
    return { day, month }
  } catch (e) {
    return { day: '--', month: '--' }
  }
}

// 获取公告类型样式类（已废弃，保留兼容）
const getNoticeTypeClass = (type) => {
  return 'green'
}

// 获取公告图片 - 优先使用公告自身的image字段
const getNoticeImage = (notice) => {
  if (notice.image) return notice.image
  const fallbackImages = [
    'https://images.unsplash.com/photo-1574943320018-06c34eccf376?w=800&q=80',
    'https://images.unsplash.com/photo-1593113598332-cd288d649433?w=800&q=80',
    'https://images.unsplash.com/photo-1464226184884-fa280b87c399?w=800&q=80',
    'https://images.unsplash.com/photo-1500937386694-aa2515cbd056?w=800&q=80'
  ]
  if (notice.id) return fallbackImages[notice.id % fallbackImages.length]
  return fallbackImages[0]
}

// 格式化内容
const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}

// 查看公告详情
const viewNotice = (notice) => {
  currentNotice.value = notice
  showDetailDialog.value = true
  
  // 增加阅读次数
  incrementViews(notice.id)
}

// 增加阅读次数
const incrementViews = async (id) => {
  try {
    await request.post(`/api/notice/incrementViews/${id}`)
  } catch (e) {
    console.log('更新阅读次数失败')
  }
}

// 删除公告
const handleDeleteNotice = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条公告吗？删除后无法恢复。', '确认删除', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = await request.delete(`/api/notice/delete/${id}`)
    if (response.code === 200 || response.code === '200') {
      ElMessage.success('删除成功')
      showDetailDialog.value = false
      fetchNotices()
    }
  } catch (error) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 滚动到内容区域
const scrollToContent = () => {
  contentRef.value?.scrollIntoView({ behavior: 'smooth' })
}

// 返回首页
const goToHome = () => {
  router.push('/home')
}

// 刷新数据
const refreshData = () => {
  fetchNotices()
}
</script>

<style scoped>
/* Reset & Base */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', sans-serif;
  background-color: #faf9f4;
  color: #1a1c19;
}

h1, h2, h3, h4 {
  font-family: 'Manrope', sans-serif;
}

.material-symbols-outlined {
  font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
  font-size: 20px;
}

.announcement-page {
  min-height: 100vh;
  background-color: #faf9f4;
}

/* Hero Section */
.hero-section {
  position: relative;
  height: 480px;
  display: flex;
  align-items: center;
  overflow: hidden;
  margin-bottom: 3rem;
}

.hero-bg {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to right, rgba(5, 30, 5, 0.75), rgba(5, 30, 5, 0.3));
}

.hero-content {
  width: 100%;
  margin: 0 auto;
  padding: 0 2rem;
  position: relative;
  z-index: 10;
}

.hero-text {
  max-width: 600px;
}

.hero-title {
  font-size: 3rem;
  font-weight: 800;
  color: white;
  letter-spacing: -0.025em;
  margin-bottom: 1rem;
  line-height: 1.2;
}

@media (min-width: 768px) {
  .hero-title {
    font-size: 3.75rem;
  }
}

.hero-description {
  font-size: 1.125rem;
  color: #ccebc2;
  font-weight: 500;
  margin-bottom: 2rem;
  line-height: 1.6;
}

.hero-buttons {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.btn-primary {
  background-color: #051e05;
  color: white;
  padding: 1rem 2rem;
  border-radius: 0.75rem;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary:hover {
  background-color: #1a3317;
  transform: translateY(-2px);
}

.btn-secondary {
  background-color: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(0.25rem);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  padding: 1rem 2rem;
  border-radius: 0.75rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-secondary:hover {
  background-color: rgba(255, 255, 255, 0.25);
}

/* Content Wrapper */
.content-wrapper {
  width: 100%;
  margin: 0 auto;
  padding: 0 2rem;
}

/* Policy & Stories Grid */
.policy-stories-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 2rem;
  margin-bottom: 4rem;
}

@media (min-width: 1024px) {
  .policy-stories-grid {
    grid-template-columns: 7fr 5fr;
    gap: 3rem;
  }
}

/* Policy Section */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 1.5rem;
}

.section-title {
  font-size: 1.75rem;
  font-weight: 800;
  color: #051e05;
  margin-bottom: 0.25rem;
}

.section-subtitle {
  color: #434840;
  font-size: 0.875rem;
}

.policy-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.policy-item {
  background-color: white;
  padding: 1.25rem;
  border-radius: 0.75rem;
  display: flex;
  gap: 1rem;
  align-items: flex-start;
  transition: all 0.2s;
  cursor: pointer;
  border: 1px solid transparent;
}

.policy-item:hover {
  background-color: #e9e8e3;
  border-color: rgba(5, 30, 5, 0.1);
  transform: translateX(4px);
}

.policy-date {
  padding: 0.75rem;
  border-radius: 0.5rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 70px;
  flex-shrink: 0;
}

.policy-date.primary {
  background-color: #ccebc2;
  color: #082107;
}

.policy-date.default {
  background-color: #e3e3de;
  color: #434840;
}

.date-day {
  font-size: 1.125rem;
  font-weight: 700;
  line-height: 1;
}

.date-month {
  font-size: 0.7rem;
  font-weight: 500;
}

.policy-content {
  flex: 1;
  min-width: 0;
}

.policy-badge {
  display: inline-block;
  padding: 0.2rem 0.6rem;
  border-radius: 9999px;
  font-size: 0.7rem;
  font-weight: 600;
  margin-bottom: 0.4rem;
}

.policy-badge.green {
  background-color: #d7e3d0;
  color: #5a6656;
}

.policy-badge.purple {
  background-color: #ede0e5;
  color: #7a3a4a;
}

.policy-badge.blue {
  background-color: #d0e3ed;
  color: #3a5a6a;
}

.policy-badge.orange {
  background-color: #eddcd0;
  color: #7a5a3a;
}

.policy-badge.default {
  background-color: #e3e3de;
  color: #434840;
}

.policy-title {
  font-size: 1rem;
  font-weight: 700;
  color: #1a1c19;
  margin-bottom: 0.3rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.policy-item:hover .policy-title {
  color: #051e05;
}

.policy-desc {
  font-size: 0.85rem;
  color: #434840;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* Case Section */
.case-section {
  margin-bottom: 1rem;
}

.case-header {
  margin-bottom: 1.5rem;
}

.case-card {
  position: relative;
  height: 340px;
  border-radius: 0.75rem;
  overflow: hidden;
  box-shadow: 0 8px 20px -5px rgba(0, 0, 0, 0.12);
  cursor: pointer;
  transition: all 0.3s;
}

.case-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 30px -8px rgba(0, 0, 0, 0.18);
}

.case-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.7s;
}

.case-card:hover .case-image {
  transform: scale(1.05);
}

.case-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.88), rgba(0, 0, 0, 0.35), transparent);
}

.case-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 1.5rem;
}

.case-content.center-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: white;
}

.center-content .large-icon {
  font-size: 3rem;
  opacity: 0.7;
  margin-bottom: 0.5rem;
}

.empty-case {
  background: linear-gradient(135deg, #e3e3de 0%, #d0d0cb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.case-tags {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.case-tag {
  background-color: #051e05;
  color: white;
  padding: 0.2rem 0.6rem;
  border-radius: 9999px;
  font-size: 0.7rem;
  font-weight: 700;
}

.case-tag.tag-published {
  background-color: #051e05;
}

.case-tag.tag-draft {
  background-color: rgba(255, 255, 255, 0.4);
}

.case-location {
  color: rgba(255, 255, 255, 0.85);
  font-size: 0.8rem;
}

.case-title {
  font-size: 1.35rem;
  font-weight: 700;
  color: white;
  margin-bottom: 0.6rem;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.case-desc {
  color: rgba(255, 255, 255, 0.75);
  margin-bottom: 0.9rem;
  font-size: 0.88rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.case-btn {
  background-color: white;
  color: #051e05;
  padding: 0.6rem 1.25rem;
  border-radius: 0.5rem;
  font-weight: 700;
  font-size: 0.85rem;
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
}

.case-btn:hover {
  background-color: #051e05;
  color: white;
}

/* Classroom / Notices Section */
.classroom-section {
  margin-bottom: 4rem;
}

.classroom-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 2rem;
}

.notices-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 1.5rem;
}

.notice-card {
  background-color: white;
  border-radius: 0.75rem;
  overflow: hidden;
  transition: all 0.25s;
  border: 1px solid transparent;
  cursor: pointer;
}

.notice-card:hover {
  box-shadow: 0 10px 20px -5px rgba(0, 0, 0, 0.1);
  border-color: rgba(5, 30, 5, 0.15);
  transform: translateY(-4px);
}

.notice-card.featured {
  border-color: #051e05;
  box-shadow: 0 8px 16px -4px rgba(5, 30, 5, 0.2);
}

.card-image {
  height: 160px;
  overflow: hidden;
  position: relative;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.notice-card:hover .card-image img {
  transform: scale(1.08);
}

.card-badge {
  position: absolute;
  top: 0.75rem;
  right: 0.75rem;
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(0.25rem);
  padding: 0.2rem 0.5rem;
  border-radius: 0.25rem;
  font-size: 0.65rem;
  font-weight: 700;
}

.card-badge.published {
  background-color: rgba(204, 235, 194, 0.95);
  color: #082107;
}

.card-badge.draft {
  background-color: rgba(227, 227, 222, 0.95);
  color: #434840;
}

.card-content {
  padding: 1.25rem;
}

.card-title {
  font-size: 1rem;
  font-weight: 700;
  color: #1a1c19;
  margin-bottom: 0.75rem;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.2s;
}

.notice-card:hover .card-title {
  color: #051e05;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.75rem;
  color: #73796f;
}

.card-meta span {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

/* Empty State */
.empty-state {
  text-align: center;
  padding: 3rem 2rem;
  color: #73796f;
  background-color: white;
  border-radius: 0.75rem;
}

.empty-state .material-symbols-outlined {
  font-size: 3rem;
  opacity: 0.4;
  margin-bottom: 0.75rem;
}

.full-width {
  grid-column: 1 / -1;
}

/* 最新公告 - 操作按钮 */
.policy-item {
  display: flex;
  align-items: flex-start;
  gap: 0.875rem;
}

.policy-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-left: auto;
  flex-shrink: 0;
  opacity: 0;
  transition: opacity 0.2s;
}

.policy-item:hover .policy-actions {
  opacity: 1;
}

.action-icon-btn {
  width: 30px;
  height: 30px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s;
  background-color: #f5f5f5;
}

.action-icon-btn .material-symbols-outlined {
  font-size: 16px;
  color: #666;
}

.action-icon-btn.delete-btn:hover {
  background-color: #ffebee;
}
.action-icon-btn.delete-btn:hover .material-symbols-outlined {
  color: #d32f2f;
}

/* 全部公告卡片 - 操作按钮行 */
.card-actions-row {
  display: flex;
  justify-content: center;
  gap: 8px;
  padding: 10px 12px 12px;
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

.card-action-btn {
  padding: 5px 14px;
  border-radius: 6px;
  border: 1px solid #e0e0e0;
  background: white;
  cursor: pointer;
  font-size: 0.75rem;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  transition: all 0.15s;
  color: #555;
}

.card-action-btn .material-symbols-outlined {
  font-size: 14px;
}

.card-action-btn.delete:hover {
  border-color: #d32f2f;
  color: #d32f2f;
  background-color: #ffebee;
}

/* 公告详情弹窗 */
.notice-detail-dialog :deep(.el-dialog__header) {
  padding: 24px 28px 12px;
  border-bottom: none;
}

.notice-detail-dialog :deep(.el-dialog__body) {
  padding: 16px 28px 20px;
}

.detail-header {
  padding-right: 30px;
}

.detail-title {
  font-family: 'Manrope', sans-serif;
  font-size: 1.375rem;
  font-weight: 700;
  color: #1a1c19;
  margin-bottom: 10px;
  line-height: 1.4;
}

.detail-header-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.meta-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 0.8125rem;
  color: #666;
  padding: 3px 10px;
  background-color: #f5f5f5;
  border-radius: 6px;
}

.meta-tag .material-symbols-outlined {
  font-size: 15px;
  color: #888;
}

.tag-published {
  background-color: #e8f5e9;
  color: #2e7d32;
}

.tag-published .material-symbols-outlined {
  color: #43a047;
}

.tag-draft {
  background-color: #fff3e0;
  color: #e65100;
}

.tag-draft .material-symbols-outlined {
  color: #f57c00;
}

.notice-detail-body {
  min-height: 60px;
}

.detail-cover {
  width: 100%;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 18px;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
}

.detail-cover img {
  width: 100%;
  height: auto;
  max-height: 360px;
  object-fit: cover;
  display: block;
}

.detail-content-text {
  line-height: 1.85;
  color: #374151;
  font-size: 0.9375rem;
  white-space: pre-wrap;
  word-break: break-word;
}

/* 详情弹窗操作按钮 */
.detail-action-btn {
  padding: 9px 18px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  transition: all 0.15s;
}

.detail-action-btn .material-symbols-outlined {
  font-size: 17px;
}

.detail-action-btn.danger {
  background-color: #ffebee;
  color: #c62828;
  border: 1px solid #ef9a9a;
}
.detail-action-btn.danger:hover {
  background-color: #ffcdd2;
}

/* CTA Section */
.cta-section {
  background: linear-gradient(135deg, #051e05 0%, #154212 100%);
  padding: 4rem 2rem;
}

.cta-container {
  max-width: 800px;
  margin: 0 auto;
  text-align: center;
}

.cta-title {
  font-size: 2rem;
  font-weight: 800;
  color: white;
  margin-bottom: 1rem;
}

.cta-description {
  color: #b8d4ae;
  font-size: 1rem;
  max-width: 500px;
  margin: 0 auto 2rem;
  opacity: 0.9;
}

.cta-buttons {
  display: flex;
  justify-content: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.cta-primary {
  background-color: #ccebc2;
  color: #051e05;
  padding: 0.875rem 2rem;
  border-radius: 0.75rem;
  font-weight: 700;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
}

.cta-primary:hover {
  background-color: #fff;
  transform: translateY(-2px);
}

.cta-secondary {
  background-color: transparent;
  border: 2px solid #ccebc2;
  color: #ccebc2;
  padding: 0.875rem 2rem;
  border-radius: 0.75rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}

.cta-secondary:hover {
  background-color: #ccebc2;
  color: #051e05;
}

/* Notice Detail Dialog */
.notice-detail {
  padding: 1rem 0;
}

.detail-meta {
  display: flex;
  gap: 1.5rem;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid #eee;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  color: #666;
  font-size: 0.875rem;
}

.meta-item .material-symbols-outlined {
  font-size: 18px;
}

.detail-content {
  line-height: 1.8;
  color: #333;
  font-size: 0.95rem;
}

/* Responsive */
@media (max-width: 768px) {
  .hero-section {
    height: 360px;
  }
  
  .hero-title {
    font-size: 2.25rem;
  }
  
  .policy-stories-grid {
    grid-template-columns: 1fr;
  }
  
  .case-card {
    height: 320px;
  }
  
  .notices-grid {
    grid-template-columns: 1fr;
  }
}
</style>