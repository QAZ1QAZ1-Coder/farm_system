<template>
  <div class="merchant-page">
    <div class="page-container">
    <div class="merchant-notice-page">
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
            了解平台最新政策与通知，助力您的农业事业发展。
          </p>
          <div class="hero-buttons">
            <button class="btn-primary" @click="scrollToContent">浏览公告 <span class="material-symbols-outlined">arrow_forward</span></button>
            <button class="btn-secondary-hero" @click="handleAddNotice"><span class="material-symbols-outlined">add</span> 发布公告</button>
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
                <span :class="['policy-badge', getNoticeStatusClass(notice)]">{{ getNoticeStatusText(notice) }}</span>
                <h3 class="policy-title">{{ notice.title }}</h3>
                <p class="policy-desc">{{ notice.content?.substring(0, 60) || '' }}...</p>
              </div>
              <div class="policy-actions" @click.stop>
                <button class="action-icon-btn edit-btn" @click="handleEditNotice(notice)" title="编辑">
                  <span class="material-symbols-outlined">edit</span>
                </button>
                <button v-if="notice.status === 'published'" class="action-icon-btn draft-btn" @click="toggleDraftStatus(notice)" title="改为草稿">
                  <span class="material-symbols-outlined">drafts</span>
                </button>
                <button v-else-if="notice.status === 'pending'" class="action-icon-btn cancel-btn" @click="cancelReview(notice)" title="取消审核">
                  <span class="material-symbols-outlined">cancel</span>
                </button>
                <button v-else class="action-icon-btn publish-btn" @click="submitForReview(notice)" title="提交审核">
                  <span class="material-symbols-outlined">send</span>
                </button>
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
            <img class="case-image" alt="热门公告" :src="featuredNotice.image || 'https://images.unsplash.com/photo-1625246333195-78d9c82ad4f7?w=800&q=80'" />
            <div class="case-overlay"></div>
            <div class="case-content">
              <div class="case-tags">
                <span class="case-tag">重点推荐</span>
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
          <button class="add-notice-btn" @click="handleAddNotice">
            <span class="material-symbols-outlined">add</span>
            新建公告
          </button>
        </div>
        <div class="notices-grid" v-if="notices.length > 0">
          <div v-for="notice in notices" :key="notice.id" :class="['notice-card', { 'featured': notice.isTop }]">
            <div class="card-image" @click="viewNotice(notice)">
              <img :src="getNoticeImage(notice)" :alt="notice.title" />
              <span :class="['card-badge', getNoticeStatusClass(notice)]">{{ getNoticeStatusText(notice) }}</span>
            </div>
            <div class="card-content" @click="viewNotice(notice)">
              <h4 class="card-title">{{ notice.title }}</h4>
              <div class="card-meta">
                <span><span class="material-symbols-outlined">schedule</span>{{ notice.time?.substring(0, 10) || '' }}</span>
                <span><span class="material-symbols-outlined">visibility</span>{{ notice.views || 0 }} 阅读</span>
              </div>
            </div>
            <div class="card-actions-row">
              <button class="card-action-btn edit" @click.stop="handleEditNotice(notice)">
                <span class="material-symbols-outlined">edit</span> 编辑
              </button>
              <button v-if="notice.status === 'published'" class="card-action-btn draft" @click.stop="toggleDraftStatus(notice)">
                <span class="material-symbols-outlined">drafts</span> 存草稿
              </button>
              <button v-else-if="notice.status === 'pending'" class="card-action-btn cancel" @click.stop="cancelReview(notice)">
                <span class="material-symbols-outlined">cancel</span> 取消审核
              </button>
              <button v-else class="card-action-btn publish" @click.stop="submitForReview(notice)">
                <span class="material-symbols-outlined">send</span> 提交审核
              </button>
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
          订阅我们的通知服务，第一时间获取平台重要公告和政策解读，助力您的农业事业蓬勃发展。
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
            <span :class="['meta-tag', getNoticeStatusMetaClass(currentNotice)]">
              <span class="material-symbols-outlined">{{ currentNotice?.status === 'published' ? 'check_circle' : (currentNotice?.status === 'pending' ? 'pending' : 'edit_note') }}</span>
              {{ getNoticeStatusText(currentNotice) }}
            </span>
            <span class="meta-tag"><span class="material-symbols-outlined">visibility</span> {{ currentNotice?.views || 0 }} 阅读</span>
          </div>
        </div>
      </template>

      <div class="notice-detail-body" v-if="currentNotice">
        <div class="detail-cover" v-if="currentNotice.image">
          <img :src="currentNotice.image" :alt="currentNotice.title" />
        </div>
        <div v-if="currentNotice.status === 'rejected' && currentNotice.rejectReason" class="reject-reason-box">
          <span class="material-symbols-outlined warning-icon">warning</span>
          <div class="reject-reason-content">
            <span class="reject-label">拒绝原因</span>
            <p class="reject-text">{{ currentNotice.rejectReason }}</p>
          </div>
        </div>
        <div class="detail-content-text" v-html="formatContent(currentNotice.content)"></div>
      </div>
      <template #footer>
        <div class="detail-footer">
          <button class="detail-action-btn danger" @click="handleDeleteNotice(currentNotice.id)">
            <span class="material-symbols-outlined">delete</span> 删除
          </button>
          <div class="detail-footer-right">
            <button v-if="currentNotice?.status === 'published'" class="detail-action-btn warning" @click="toggleDraftStatus(currentNotice)">
              <span class="material-symbols-outlined">drafts</span> 改为草稿
            </button>
            <button v-else-if="currentNotice?.status === 'pending'" class="detail-action-btn warning" @click="cancelReview(currentNotice); showDetailDialog = false">
              <span class="material-symbols-outlined">cancel</span> 取消审核
            </button>
            <button v-else class="detail-action-btn success" @click="submitForReview(currentNotice); showDetailDialog = false">
              <span class="material-symbols-outlined">send</span> 提交审核
            </button>
            <button class="detail-action-btn primary" @click="handleEditNotice(currentNotice); showDetailDialog = false">
              <span class="material-symbols-outlined">edit</span> 编辑
            </button>
          </div>
        </div>
      </template>
    </el-dialog>

    <!-- 新增/编辑公告对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑公告' : '新建公告'"
      width="500px"
      style="background-color: #f8faf8; border-radius: 10px;"
    >
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题" style="margin-bottom: 10px; margin-top: 10px;">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="图片" style="margin-bottom: 10px; margin-top: 10px;">
          <el-upload
            class="avatar-uploader"
            :action="baseUrl + '/api/files/upload'"
            :headers="{ Authorization: `Bearer ${getToken()}` }"
            :show-file-list="false"
            :on-success="handleImageSuccess"
            :before-upload="beforeImageUpload"
          >
            <img v-if="form.image" :src="form.image" class="avatar" />
            <div v-else class="avatar-uploader-icon">
              <span class="material-symbols-outlined">add_photo_alternate</span>
            </div>
          </el-upload>
          <p class="avatar-tip">请选择一张图片作为公告封面</p>
        </el-form-item>
        <el-form-item label="内容" style="margin-bottom: 10px; margin-top: 10px;">
          <el-input
            v-model="form.content"
            type="textarea"
            rows="4"
            placeholder="请输入公告内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="info" @click="saveAsDraft">保存草稿</el-button>
          <el-button type="primary" @click="publishNotice">发布</el-button>
        </div>
      </template>
    </el-dialog>
    </div>
  </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const baseUrl = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'
const contentRef = ref(null)
const showDetailDialog = ref(false)
const currentNotice = ref(null)
const dialogVisible = ref(false)
const isEdit = ref(false)

const form = ref({
  id: '',
  title: '',
  content: '',
  time: '',
  image: '',
  status: 'published'
})

const notices = ref([])

const featuredNotice = computed(() => {
  // 筛选已发布的公告，选择浏览量最高的
  const published = notices.value.filter(n => n.status === 'published')
  if (published.length === 0) return null
  return published.reduce((prev, curr) => (curr.views || 0) > (prev.views || 0) ? curr : prev)
})

onMounted(() => {
  fetchNotices()
})

const fetchNotices = async () => {
  try {
    const merchant = JSON.parse(localStorage.getItem('system-merchant') || '{}')
    const merchantId = merchant.id || merchant.merchantId
    const response = await request.get('/api/merchant/notice/selectAll', {
      params: { publisherType: 'merchant', merchantId: merchantId }
    })
    if (response.code === '200' || response.code === 200) {
      notices.value = response.data || []
    }
  } catch (error) {
    console.error('获取公告失败:', error)
  }
}

const getToken = () => {
  const merchant = JSON.parse(localStorage.getItem('system-merchant') || '{}')
  return merchant.token || ''
}

const handleAddNotice = () => {
  isEdit.value = false
  const merchant = JSON.parse(localStorage.getItem('system-merchant') || '{}')
  const merchantId = merchant.id || merchant.merchantId
  form.value = {
    id: '',
    title: '',
    content: '',
    time: '',
    image: '',
    status: 'published',
    publisherType: 'merchant',
    merchantId: merchantId
  }
  dialogVisible.value = true
}

const handleEditNotice = (notice) => {
  isEdit.value = true
  const merchant = JSON.parse(localStorage.getItem('system-merchant') || '{}')
  const merchantId = merchant.id || merchant.merchantId
  form.value = {
    ...notice,
    image: notice.image || '',
    status: notice.status || 'published',
    publisherType: notice.publisherType || 'merchant',
    merchantId: notice.merchantId || merchantId
  }
  dialogVisible.value = true
}

const handleImageSuccess = (response) => {
  if (response.code === '200' && response.data) {
    form.value.image = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error('图片上传失败')
  }
}

const beforeImageUpload = (file) => {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp', 'image/bmp', 'image/svg+xml']
  const isImage = allowedTypes.includes(file.type)
  const isLt2M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件（支持 JPG、PNG、GIF、WebP、BMP、SVG 格式）!')
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 10MB!')
  }
  return isImage && isLt2M
}

const saveAsDraft = async () => {
  if (!form.value.title) {
    ElMessage.warning('请填写公告标题')
    return
  }

  try {
    form.value.status = 'draft'
    const now = new Date()
    const year = now.getFullYear()
    const month = String(now.getMonth() + 1).padStart(2, '0')
    const day = String(now.getDate()).padStart(2, '0')
    form.value.time = `${year}-${month}-${day}`

    let response
    if (isEdit.value) {
      response = await request.put('/api/merchant/notice/update', form.value)
    } else {
      response = await request.post('/api/merchant/notice/add', form.value)
    }

    if (response.code === 200 || response.code === '200') {
      ElMessage.success(isEdit.value ? '编辑成功' : '保存草稿成功')
      dialogVisible.value = false
      fetchNotices()
    }
  } catch (error) {
    console.error('保存草稿失败:', error)
    ElMessage.error('操作失败')
  }
}

const publishNotice = async () => {
  if (!form.value.title || !form.value.content) {
    ElMessage.warning('请填写完整信息')
    return
  }

  try {
    form.value.status = 'pending'
    const now = new Date()
    const year = now.getFullYear()
    const month = String(now.getMonth() + 1).padStart(2, '0')
    const day = String(now.getDate()).padStart(2, '0')
    form.value.time = `${year}-${month}-${day}`

    let response
    if (isEdit.value) {
      response = await request.put('/api/merchant/notice/update', form.value)
    } else {
      response = await request.post('/api/merchant/notice/add', form.value)
    }

    if (response.code === 200 || response.code === '200') {
      ElMessage.success(isEdit.value ? '编辑成功，等待管理员审核' : '提交成功，等待管理员审核')
      dialogVisible.value = false
      fetchNotices()
    }
  } catch (error) {
    console.error('发布失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleDeleteNotice = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条公告吗？删除后无法恢复。', '确认删除', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = await request.delete(`/api/merchant/notice/delete/${id}`)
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

const toggleDraftStatus = async (notice) => {
  const newStatus = notice.status === 'published' ? 'draft' : 'published'
  const actionText = newStatus === 'draft' ? '改为草稿' : '重新发布'

  try {
    await ElMessageBox.confirm(
      `确定要${actionText}吗？`,
      actionText,
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'info' }
    )
    const response = await request.put('/api/merchant/notice/update', {
      ...notice,
      status: newStatus
    })
    if (response.code === 200 || response.code === '200') {
      ElMessage.success(`${actionText}成功`)
      showDetailDialog.value = false
      fetchNotices()
    }
  } catch (error) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error(`${actionText}失败:`, error)
      ElMessage.error('操作失败')
    }
  }
}

const submitForReview = async (notice) => {
  try {
    await ElMessageBox.confirm(
      '确定要提交审核吗？提交后需等待管理员审核通过才能发布。',
      '提交审核',
      { confirmButtonText: '确定提交', cancelButtonText: '取消', type: 'info' }
    )
    const response = await request.put(`/api/merchant/notice/${notice.id}/submit`)
    if (response.code === 200 || response.code === '200') {
      ElMessage.success('已提交审核，请等待管理员审核')
      showDetailDialog.value = false
      fetchNotices()
    }
  } catch (error) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('提交审核失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

const cancelReview = async (notice) => {
  try {
    await ElMessageBox.confirm(
      '确定要取消审核吗？取消后可修改内容重新提交。',
      '取消审核',
      { confirmButtonText: '确定取消', cancelButtonText: '取消', type: 'info' }
    )
    const response = await request.put('/api/merchant/notice/update', {
      ...notice,
      status: 'draft',
      rejectReason: null
    })
    if (response.code === 200 || response.code === '200') {
      ElMessage.success('已取消审核')
      showDetailDialog.value = false
      fetchNotices()
    }
  } catch (error) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('取消审核失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

const getNoticeStatusText = (notice) => {
  if (!notice) return '-'
  return { published: '已发布', pending: '待审核', rejected: '已拒绝', draft: '草稿' }[notice.status] || '待审核'
}

const getNoticeStatusClass = (notice) => {
  if (!notice) return 'default'
  return { published: 'green', pending: 'warning', rejected: 'danger', draft: 'default' }[notice.status] || 'default'
}

const getNoticeStatusMetaClass = (notice) => {
  if (!notice) return 'tag-draft'
  return { published: 'tag-published', pending: 'tag-warning', rejected: 'tag-danger', draft: 'tag-draft' }[notice.status] || 'tag-draft'
}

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

const getNoticeImage = (notice) => {
  if (notice.image) return notice.image
  const images = [
    'https://images.unsplash.com/photo-1574943320018-06c34eccf376?w=400&q=80',
    'https://images.unsplash.com/photo-1593113598332-cd288d649433?w=400&q=80',
    'https://images.unsplash.com/photo-1464226184884-fa280b87c399?w=400&q=80',
    'https://images.unsplash.com/photo-1500937386694-aa2515cbd056?w=400&q=80'
  ]
  if (notice.id) {
    return images[notice.id % images.length]
  }
  return images[0]
}

const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}

const viewNotice = (notice) => {
  currentNotice.value = notice
  showDetailDialog.value = true
  incrementViews(notice.id)
}

const incrementViews = async (id) => {
  try {
    await request.post(`/api/merchant/notice/incrementViews/${id}`)
  } catch (e) {
    console.log('更新阅读次数失败')
  }
}

const scrollToContent = () => {
  contentRef.value?.scrollIntoView({ behavior: 'smooth' })
}

const goToHome = () => {
  router.push('/merchant/home')
}

const refreshData = () => {
  fetchNotices()
}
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

.merchant-notice-page {
  min-height: calc(100vh - 70px);
  background: var(--bg-page);
}

.hero-section {
  position: relative;
  height: 380px;
  display: flex;
  align-items: center;
  overflow: hidden;
  margin-bottom: 2rem;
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
  background: linear-gradient(to right, rgba(5, 30, 5, 0.75), rgba(5, 30, 5, 0.35));
}

.hero-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 2rem;
  position: relative;
  z-index: 10;
  width: 100%;
}

.hero-text {
  max-width: 550px;
}

.hero-title {
  font-size: 2.75rem;
  font-weight: 800;
  color: white;
  letter-spacing: -0.025em;
  margin-bottom: 0.75rem;
  line-height: 1.2;
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 2rem;
  }
}

.hero-description {
  font-size: 1rem;
  color: #ccebc2;
  font-weight: 500;
  margin-bottom: 1.5rem;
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
  padding: 0.85rem 1.75rem;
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

.btn-secondary-hero {
  background-color: rgba(255, 255, 255, 0.15);
  color: white;
  padding: 0.85rem 1.75rem;
  border-radius: 0.75rem;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  border: 2px solid rgba(255, 255, 255, 0.4);
  cursor: pointer;
  transition: all 0.2s;
}

.btn-secondary-hero:hover {
  background-color: rgba(255, 255, 255, 0.25);
  border-color: rgba(255, 255, 255, 0.7);
  transform: translateY(-2px);
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 2rem;
}

.policy-stories-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 2rem;
  margin-bottom: 3rem;
}

@media (min-width: 1024px) {
  .policy-stories-grid {
    grid-template-columns: 7fr 5fr;
    gap: 2.5rem;
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 1.25rem;
}

.section-title {
  font-size: 1.625rem;
  font-weight: 800;
  color: #051e05;
  margin-bottom: 0.25rem;
}

.section-subtitle {
  color: #434840;
  font-size: 0.85rem;
}

.policy-list {
  display: flex;
  flex-direction: column;
  gap: 0.875rem;
}

.policy-item {
  background-color: white;
  padding: 1.125rem;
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
  padding: 0.65rem 0.85rem;
  border-radius: 0.5rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 65px;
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
  font-size: 1.0625rem;
  font-weight: 700;
  line-height: 1;
}

.date-month {
  font-size: 0.6875rem;
  font-weight: 500;
}

.policy-content {
  flex: 1;
  min-width: 0;
}

.policy-badge {
  display: inline-block;
  padding: 0.18rem 0.55rem;
  border-radius: 9999px;
  font-size: 0.6875rem;
  font-weight: 600;
  margin-bottom: 0.35rem;
}

.policy-badge.green {
  background-color: #d7e3d0;
  color: #5a6656;
}

.policy-badge.default {
  background-color: #e3e3de;
  color: #434840;
}

.policy-badge.warning {
  background-color: #fff3e0;
  color: #e65100;
}

.policy-badge.danger {
  background-color: #ffebee;
  color: #c62828;
}

.policy-title {
  font-size: 0.9375rem;
  font-weight: 700;
  color: #1a1c19;
  margin-bottom: 0.25rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.policy-item:hover .policy-title {
  color: #051e05;
}

.policy-desc {
  font-size: 0.8125rem;
  color: #434840;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.case-section {
  margin-bottom: 0.75rem;
}

.case-header {
  margin-bottom: 1.25rem;
}

.case-card {
  position: relative;
  height: 360px;
  border-radius: 0.75rem;
  overflow: hidden;
  box-shadow: 0 10px 20px -5px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s;
}

.case-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 30px -10px rgba(0, 0, 0, 0.15);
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
  background: linear-gradient(to top, rgba(0, 0, 0, 0.88), rgba(0, 0, 0, 0.32), transparent);
}

.case-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 1.25rem;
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
  font-size: 2.75rem;
  opacity: 0.65;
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
  margin-bottom: 0.625rem;
}

.case-tag {
  background-color: #051e05;
  color: white;
  padding: 0.18rem 0.55rem;
  border-radius: 9999px;
  font-size: 0.6875rem;
  font-weight: 700;
}

.case-location {
  color: rgba(255, 255, 255, 0.82);
  font-size: 0.8125rem;
}

.case-title {
  font-size: 1.375rem;
  font-weight: 700;
  color: white;
  margin-bottom: 0.625rem;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.case-desc {
  color: rgba(255, 255, 255, 0.72);
  margin-bottom: 0.875rem;
  font-size: 0.875rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.case-btn {
  background-color: white;
  color: #051e05;
  padding: 0.5rem 1.125rem;
  border-radius: 0.5rem;
  font-weight: 700;
  font-size: 0.8125rem;
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
}

.case-btn:hover {
  background-color: #051e05;
  color: white;
}

.classroom-section {
  margin-bottom: 3rem;
}

.classroom-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1.75rem;
}

.add-notice-btn {
  background-color: #051e05;
  color: white;
  padding: 0.75rem 1.5rem;
  border-radius: 0.75rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-weight: 600;
  border: none;
  cursor: pointer;
  transition: opacity 0.2s;
  box-shadow: 0 10px 15px -3px rgba(74, 101, 68, 0.05);
}

.add-notice-btn:hover {
  opacity: 0.9;
}

.notices-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 1.25rem;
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
  box-shadow: 0 10px 18px -5px rgba(0, 0, 0, 0.08);
  border-color: rgba(5, 30, 5, 0.12);
  transform: translateY(-3px);
}

.notice-card.featured {
  border-color: #051e05;
  box-shadow: 0 6px 14px -4px rgba(5, 30, 5, 0.15);
}

.card-image {
  height: 145px;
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
  transform: scale(1.06);
}

.card-badge {
  position: absolute;
  top: 0.65rem;
  right: 0.65rem;
  padding: 0.18rem 0.45rem;
  border-radius: 0.25rem;
  font-size: 0.625rem;
  font-weight: 700;
}

.card-badge.published {
  background-color: rgba(204, 235, 194, 0.95);
  backdrop-filter: blur(0.25rem);
  color: #082107;
}

.card-badge.draft {
  background-color: rgba(227, 227, 222, 0.95);
  backdrop-filter: blur(0.25rem);
  color: #434840;
}

.card-badge.warning {
  background-color: rgba(255, 243, 224, 0.95);
  backdrop-filter: blur(0.25rem);
  color: #e65100;
}

.card-badge.danger {
  background-color: rgba(255, 235, 238, 0.95);
  backdrop-filter: blur(0.25rem);
  color: #c62828;
}

.card-content {
  padding: 1.125rem;
}

.card-title {
  font-size: 0.9375rem;
  font-weight: 700;
  color: #1a1c19;
  margin-bottom: 0.625rem;
  line-height: 1.38;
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
  font-size: 0.71875rem;
  color: #73796f;
}

.card-meta span {
  display: flex;
  align-items: center;
  gap: 0.22rem;
}

.empty-state {
  text-align: center;
  padding: 2.5rem 1.5rem;
  color: #73796f;
  background-color: white;
  border-radius: 0.75rem;
}

.empty-state .material-symbols-outlined {
  font-size: 2.75rem;
  opacity: 0.38;
  margin-bottom: 0.625rem;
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

.action-icon-btn.edit-btn:hover {
  background-color: #e3f2fd;
}
.action-icon-btn.edit-btn:hover .material-symbols-outlined {
  color: #1976d2;
}

.action-icon-btn.draft-btn:hover {
  background-color: #fff3e0;
}
.action-icon-btn.draft-btn:hover .material-symbols-outlined {
  color: #f57c00;
}

.action-icon-btn.delete-btn:hover {
  background-color: #ffebee;
}
.action-icon-btn.delete-btn:hover .material-symbols-outlined {
  color: #d32f2f;
}

.action-icon-btn.publish-btn:hover {
  background-color: #e8f5e9;
}
.action-icon-btn.publish-btn:hover .material-symbols-outlined {
  color: #2e7d32;
}

.action-icon-btn.cancel-btn:hover {
  background-color: #fff3e0;
}
.action-icon-btn.cancel-btn:hover .material-symbols-outlined {
  color: #f57c00;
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

.card-action-btn.edit:hover {
  border-color: #1976d2;
  color: #1976d2;
  background-color: #e3f2fd;
}

.card-action-btn.draft:hover {
  border-color: #f57c00;
  color: #f57c00;
  background-color: #fff3e0;
}

.card-action-btn.delete:hover {
  border-color: #d32f2f;
  color: #d32f2f;
  background-color: #ffebee;
}

.card-action-btn.publish:hover {
  border-color: #2e7d32;
  color: #2e7d32;
  background-color: #e8f5e9;
}

.card-action-btn.cancel:hover {
  border-color: #f57c00;
  color: #f57c00;
  background-color: #fff3e0;
}

/* 详情弹窗 - 操作按钮 */
.detail-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding-top: 12px;
  border-top: 1px solid #eee;
}

.detail-footer-right {
  display: flex;
  gap: 10px;
  align-items: center;
}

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

.detail-action-btn.primary {
  background-color: #051e05;
  color: white;
}
.detail-action-btn.primary:hover {
  background-color: #1a3317;
}

.detail-action-btn.warning {
  background-color: #fff3e0;
  color: #e65100;
  border: 1px solid #ffcc80;
}
.detail-action-btn.warning:hover {
  background-color: #ffe0b2;
}

.detail-action-btn.danger {
  background-color: #ffebee;
  color: #c62828;
  border: 1px solid #ef9a9a;
}
.detail-action-btn.danger:hover {
  background-color: #ffcdd2;
}

.detail-action-btn.success {
  background-color: #e8f5e9;
  color: #2e7d32;
  border: 1px solid #a5d6a7;
}
.detail-action-btn.success:hover {
  background-color: #c8e6c9;
}

.cta-section {
  background: linear-gradient(135deg, #051e05 0%, #154212 100%);
  padding: 3.5rem 2rem;
}

.cta-container {
  max-width: 750px;
  margin: 0 auto;
  text-align: center;
}

.cta-title {
  font-size: 1.875rem;
  font-weight: 800;
  color: white;
  margin-bottom: 0.875rem;
}

.cta-description {
  color: #b8d4ae;
  font-size: 0.9375rem;
  max-width: 480px;
  margin: 0 auto 1.75rem;
  opacity: 0.88;
  line-height: 1.55;
}

.cta-buttons {
  display: flex;
  justify-content: center;
  gap: 0.875rem;
  flex-wrap: wrap;
}

.cta-primary {
  background-color: #ccebc2;
  color: #051e05;
  padding: 0.8rem 1.75rem;
  border-radius: 0.6875rem;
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
  padding: 0.8rem 1.75rem;
  border-radius: 0.6875rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}

.cta-secondary:hover {
  background-color: #ccebc2;
  color: #051e05;
}

.notice-detail {
  padding: 1rem 0;
}

.detail-meta {
  display: flex;
  gap: 1.25rem;
  margin-bottom: 1.25rem;
  padding-bottom: 0.875rem;
  border-bottom: 1px solid #eee;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  color: #666;
  font-size: 0.84375rem;
}

.meta-item .material-symbols-outlined {
  font-size: 17px;
}

.detail-content {
  line-height: 1.78;
  color: #333;
  font-size: 0.9375rem;
}

/* 公告详情弹窗 - 新样式 */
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

.tag-warning {
  background-color: #fff8e1;
  color: #f9a825;
}

.tag-warning .material-symbols-outlined {
  color: #fbc02d;
}

.tag-danger {
  background-color: #ffebee;
  color: #c62828;
}

.tag-danger .material-symbols-outlined {
  color: #e53935;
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

/* 对话框按钮 - 一行排列 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  width: 100%;
}

.dialog-footer .el-button {
  min-width: 90px;
  padding: 10px 22px;
  border-radius: 8px;
  font-weight: 600;
}

.avatar-uploader .avatar {
  width: 200px;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
}

.avatar-uploader-icon {
  width: 200px;
  height: 120px;
  border: 2px dashed #d9d9d9;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.3s;
}

.avatar-uploader-icon:hover {
  border-color: #051e05;
}

.avatar-uploader-icon .material-symbols-outlined {
  font-size: 32px;
  color: #8c939d;
}

.avatar-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

@media (max-width: 768px) {
  .hero-section {
    height: 300px;
  }

  .hero-title {
    font-size: 1.875rem;
  }

  .policy-stories-grid {
    grid-template-columns: 1fr;
  }

  .case-card {
    height: 280px;
  }

  .notices-grid {
    grid-template-columns: 1fr;
  }
}

</style>
