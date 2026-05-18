<template>
  <div class="admin-page">
    <div class="page-container">
    <div class="app-container">
    <!-- Main Content -->
    <main class="main-content">

      <div class="content-container">
        <!-- Page Header -->
        <div class="page-header">
          <div class="title-section">
            <h2 class="page-title">商家详情</h2>
            <span :class="['status-badge', 'status-' + merchant.status?.toLowerCase()]">
              <span :class="['status-dot', merchant.status?.toLowerCase()]"></span>
              {{ getStatusText(merchant.status?.toLowerCase()) }}
            </span>
          </div>
        </div>

        <!-- Bento Grid Layout -->
        <div class="two-column-grid">
          <!-- Section 1: Basic Information -->
          <section class="info-section">
            <div class="section-header">
              <h3 class="section-title">基本信息</h3>
            </div>
            <div class="info-grid">
              <div class="info-field">
                <label class="info-label">店铺名称</label>
                <p class="info-value">{{ merchant.shopName || '-' }}</p>
              </div>
              <div class="info-field">
                <label class="info-label">联系人</label>
                <p class="info-value">{{ merchant.username || '-' }}</p>
              </div>
              <div class="info-field">
                <label class="info-label">身份证号</label>
                <p class="info-value">{{ merchant.idCard || '-' }}</p>
              </div>
              <div class="info-field">
                <label class="info-label">联系电话</label>
                <p class="info-value">{{ merchant.phone || '-' }}</p>
              </div>
              <div class="info-field">
                <label class="info-label">电子邮箱</label>
                <p class="info-value">{{ merchant.email || '-' }}</p>
              </div>
              <div class="info-field">
                <label class="info-label">注册日期</label>
                <p class="info-value">{{ formatDate(merchant.createTime) }}</p>
              </div>
              <div class="info-field full-width">
                <label class="info-label">商家简介</label>
                <p class="info-description">
                  {{ merchant.description || '无简介' }}
                </p>
              </div>
            </div>
          </section>

          <!-- Section 2: Branding & Identity (Logo) -->
          <section class="brand-section">
            <label class="brand-label">商家标志</label>
            <div class="logo-container">
              <img 
                v-if="merchant.logo && merchant.logo !== 'undefined' && merchant.logo !== 'null'" 
                class="logo-image" 
                :alt="merchant.shopName + ' Logo'" 
                :src="getImageUrl(merchant.logo)" 
                @error="handleImageError($event, 'logo')"
              />
              <div v-else class="logo-placeholder">
                <span class="material-symbols-outlined">store</span>
                <p>无标志</p>
              </div>
            </div>
            <div class="brand-info">
              <h4 class="brand-title">品牌LOGO</h4>
              <p class="brand-desc">PNG/SVG格式，建议尺寸 512x512px</p>
            </div>
            <button v-if="merchant.logo" class="download-btn" @click="downloadFile(merchant.logo)">
              <span class="material-symbols-outlined">download</span>
              下载原始文件
            </button>
          </section>
        </div>

        <!-- Section 3: Qualifications -->
        <section class="qualification-section">
          <div class="qualification-header">
            <div>
              <h3 class="section-title">资质核验</h3>
            </div>
            <span class="verified-badge">已完成自动核对</span>
          </div>
          <div class="qualification-grid">
            <div class="license-image">
              <img 
                v-if="merchant.license && merchant.license !== 'undefined' && merchant.license !== 'null' && merchant.license !== ''" 
                :alt="merchant.shopName + ' License'" 
                :src="getLicenseUrl(merchant.license)" 
                @error="handleImageError($event, 'license')"
              />
              <div v-else class="license-placeholder">
                <span class="material-symbols-outlined">description</span>
                <p>无营业执照</p>
              </div>
              <div class="image-overlay">
                <div class="zoom-icon" @click="previewImage(merchant.license)">
                  <span class="material-symbols-outlined">zoom_in</span>
                </div>
              </div>
            </div>
            <div class="ocr-result">
              <div class="ocr-card">
                <h4 class="ocr-title">
                  <span class="material-symbols-outlined">check_circle</span>
                  自动OCR结果
                </h4>
                <ul class="ocr-list">
                  <li>
                    <span>统一社会信用代码：</span>
                    <span class="ocr-value">{{ merchant.creditCode || '未识别' }}</span>
                  </li>
                  <li>
                    <span>法定代表人：</span>
                    <span class="ocr-value">{{ merchant.username || '未识别' }}</span>
                  </li>
                  <li>
                    <span>有效期至：</span>
                    <span class="ocr-value">{{ merchant.licenseExpiry || '未识别' }}</span>
                  </li>
                </ul>
              </div>
              <p class="ocr-note">* 注意：请人工核对扫描件中的公章与企业名称是否一致。</p>
            </div>
          </div>
        </section>

        <!-- Section 4: Admin Review Controls -->
        <section class="review-section">
          <div class="review-header">
            <h3 class="section-title">审核操作</h3>
          </div>

          <!-- 显示禁用原因（如果已禁用） -->
          <div v-if="merchant.status === 'DISABLED' && merchant.disableReason" class="disable-reason-box">
            <div class="disable-reason-header">
              <span class="material-symbols-outlined">warning</span>
              <strong>禁用原因</strong>
            </div>
            <p class="disable-reason-content">{{ merchant.disableReason }}</p>
          </div>

          <!-- 显示拒绝原因（如果已拒绝） -->
          <div v-if="merchant.status === 'REJECTED' && merchant.rejectReason" class="reject-reason-box">
            <div class="reject-reason-header">
              <span class="material-symbols-outlined">cancel</span>
              <strong>拒绝原因</strong>
            </div>
            <p class="reject-reason-content">{{ merchant.rejectReason }}</p>
          </div>

          <div class="review-notes" v-if="merchant.status === 'PENDING'">
            <label class="notes-label" for="review-notes">审核备注 (必填项)</label>
            <textarea id="review-notes" v-model="reviewNotes" class="notes-textarea" placeholder="在此输入审核意见，驳回请详细说明原因..." rows="4"></textarea>
          </div>
          <div class="review-actions">
            <button v-if="merchant.status === 'PENDING'" class="btn-approve" @click="approveMerchant">
              <span class="material-symbols-outlined filled">task_alt</span>
              通过审核
            </button>
            <button v-if="merchant.status === 'PENDING'" class="btn-reject" @click="rejectMerchant">
              <span class="material-symbols-outlined">cancel</span>
              驳回申请
            </button>
            <button v-if="merchant.status === 'NORMAL' || merchant.status === 'APPROVED'" class="btn-disable" @click="openDisableDialog">
              <span class="material-symbols-outlined">block</span>
              禁用商家
            </button>
            <button v-if="merchant.status === 'DISABLED'" class="btn-enable" @click="enableMerchant">
              <span class="material-symbols-outlined filled">check_circle</span>
              解封商家
            </button>
            <button class="btn-draft" @click="saveDraft">
              <span class="material-symbols-outlined">save</span>
              保存草稿
            </button>
          </div>
        </section>
      </div>

      <footer class="footer"></footer>
    </main>
  </div>

  <!-- Image Preview Dialog -->
  <div v-if="previewDialogVisible" class="dialog-overlay" @click.self="closePreviewDialog">
    <div class="preview-dialog">
      <button class="preview-close" @click="closePreviewDialog">
        <span class="material-symbols-outlined">close</span>
      </button>
      <div class="preview-content">
        <img v-if="previewImageUrl" :src="previewImageUrl" alt="Preview" />
      </div>
    </div>
  </div>

  <!-- Disable Merchant Dialog -->
  <div v-if="disableDialogVisible" class="dialog-overlay" @click.self="closeDisableDialog">
    <div class="disable-dialog">
      <div class="dialog-header">
        <h3>禁用商家</h3>
        <button class="dialog-close" @click="closeDisableDialog">
          <span class="material-symbols-outlined">close</span>
        </button>
      </div>
      <div class="dialog-body">
        <p class="disable-warning">禁用后该商家将无法登录系统，请谨慎操作！</p>
        <label class="disable-label">禁用原因（必填）</label>
        <textarea v-model="disableReasonText" class="disable-textarea" placeholder="请输入禁用原因，如：违规操作、虚假宣传等..." rows="4"></textarea>
      </div>
      <div class="dialog-footer">
        <button class="dialog-btn cancel" @click="closeDisableDialog">取消</button>
        <button class="dialog-btn confirm-error" @click="confirmDisableMerchant">确认禁用</button>
      </div>
    </div>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const merchantId = computed(() => route.params.id)

const merchant = ref({})
const reviewNotes = ref('')
const previewDialogVisible = ref(false)
const previewImageUrl = ref('')
const disableDialogVisible = ref(false)
const disableReasonText = ref('')

const loadMerchantDetail = async () => {
  try {
    const response = await request.get(`/api/admin/merchant/${merchantId.value}`)
    if (response.code === '200') {
      merchant.value = response.data
      console.log('商家详情数据:', response.data)
      console.log('Logo值:', response.data.logo)
      console.log('License值:', response.data.license)
      console.log('Logo完整URL:', getImageUrl(response.data.logo))
      console.log('License完整URL:', getImageUrl(response.data.license))
    }
  } catch (error) {
    ElMessage.error('加载商家详情失败')
    console.error('加载商家详情失败:', error)
  }
}

const getStatusText = (status) => {
  const statusMap = {
    normal: '正常',
    pending: '待审核',
    disabled: '已禁用',
    approved: '已通过',
    rejected: '已拒绝'
  }
  return statusMap[status] || status
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toISOString().split('T')[0]
}

const getImageUrl = (fileName) => {
  if (!fileName || fileName === 'undefined' || fileName === 'null' || fileName === undefined || fileName === '') return ''
  
  const BASE_URL = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'
  const fileStr = String(fileName).trim()
  
  // 处理完整URL
  if (fileStr.startsWith('http://') || fileStr.startsWith('https://')) {
    if (fileStr.includes('/api/files/')) {
      const filePath = fileStr.substring(fileStr.indexOf('/api/files/'))
      return BASE_URL + filePath
    }
    if (fileStr.includes('/files/')) {
      let filePath = fileStr.substring(fileStr.indexOf('/files/'))
      if (!filePath.startsWith('/api/')) {
        filePath = '/api' + filePath
      }
      return BASE_URL + filePath
    }
    return fileStr
  }
  
  // 处理相对路径 - 优先检测 /api/files/preview/
  if (fileStr.startsWith('/api/files/preview/')) return BASE_URL + fileStr
  if (fileStr.startsWith('/api/files/')) return BASE_URL + fileStr
  if (fileStr.startsWith('/files/')) return BASE_URL + '/api' + fileStr
  
  // 默认添加预览路径
  return BASE_URL + '/api/files/preview/' + fileStr
}

const getLicenseUrl = (fileName) => {
  console.log('原始license值:', fileName)
  console.log('license类型:', typeof fileName)
  
  // 直接复用getImageUrl逻辑
  const url = getImageUrl(fileName)
  console.log('生成的license URL:', url)
  return url
}

const downloadFile = (fileName) => {
  if (!fileName) return
  const url = getImageUrl(fileName)
  window.open(url.replace('/files/preview/', '/files/download/'), '_blank')
}

const previewImage = (fileName) => {
  if (!fileName) return
  previewImageUrl.value = getImageUrl(fileName)
  previewDialogVisible.value = true
}

const closePreviewDialog = () => {
  previewDialogVisible.value = false
  previewImageUrl.value = ''
}

const handleImageError = (event, type) => {
  console.error(`${type}图片加载失败:`, event.target.src)
  // 隐藏图片，显示占位符
  if (type === 'logo') {
    merchant.value.logo = null
  } else if (type === 'license') {
    merchant.value.license = null
  }
}

const approveMerchant = async () => {
  if (!reviewNotes.value || reviewNotes.value.trim() === '') {
    ElMessage.warning('请输入审核备注')
    return
  }

  try {
    ElMessage.info('正在提交审核通过...')
    
    const response = await request.put(`/api/admin/merchant/status/${merchantId.value}`, {
      status: 'NORMAL',
      reviewNotes: reviewNotes.value.trim(),
      rejectReason: null
    })
    
    if (response.code === '200') {
      ElMessage.success('✅ 审核通过！商家已成功启用，系统已发送通知邮件')
      
      setTimeout(() => {
        goBack()
      }, 1500)
    } else {
      ElMessage.error(response.msg || '审核操作失败')
    }
  } catch (error) {
    console.error('审核通过失败:', error)
    ElMessage.error('❌ 审核失败，请检查网络连接或联系管理员')
  }
}

const rejectMerchant = async () => {
  if (!reviewNotes.value || reviewNotes.value.trim() === '') {
    ElMessage.warning('请详细说明拒绝原因（至少10个字符）')
    return
  }

  if (reviewNotes.value.trim().length < 10) {
    ElMessage.warning('拒绝原因需要更详细的说明（至少10个字符）')
    return
  }

  try {
    ElMessage.info('正在处理驳回申请...')
    
    const response = await request.put(`/api/admin/merchant/status/${merchantId.value}`, {
      status: 'REJECTED',
      rejectReason: reviewNotes.value.trim(),
      reviewNotes: reviewNotes.value.trim()
    })
    
    if (response.code === '200') {
      ElMessage.success('✅ 已成功拒绝该商家入驻申请，商家将收到通知邮件')
      
      setTimeout(() => {
        goBack()
      }, 1500)
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error) {
    console.error('驳回申请失败:', error)
    ElMessage.error('❌ 操作失败，请稍后重试')
  }
}

const saveDraft = async () => {
  try {
    ElMessage.info('正在保存草稿...')
    
    // 模拟保存草稿到本地存储
    const draftData = {
      merchantId: merchantId.value,
      notes: reviewNotes.value,
      timestamp: new Date().toISOString(),
      merchantStatus: merchant.value.status
    }
    
    localStorage.setItem(`merchant-review-draft-${merchantId.value}`, JSON.stringify(draftData))
    
    ElMessage.success('💾 草稿已保存，下次打开时可继续编辑')
    
  } catch (error) {
    console.error('保存草稿失败:', error)
    ElMessage.error('保存草稿失败')
  }
}

const openDisableDialog = () => {
  disableReasonText.value = ''
  disableDialogVisible.value = true
}

const closeDisableDialog = () => {
  disableDialogVisible.value = false
  disableReasonText.value = ''
}

const confirmDisableMerchant = async () => {
  if (!disableReasonText.value || disableReasonText.value.trim() === '') {
    ElMessage.warning('请输入禁用原因')
    return
  }

  if (disableReasonText.value.trim().length < 10) {
    ElMessage.warning('禁用原因需要更详细的说明（至少10个字符）')
    return
  }

  try {
    ElMessage.info('正在处理禁用操作...')
    
    const response = await request.put(`/api/admin/merchant/status/${merchantId.value}`, {
      status: 'DISABLED',
      rejectReason: null,
      disableReason: disableReasonText.value.trim(),
      reviewNotes: `商家被禁用，原因：${disableReasonText.value.trim()}`
    })
    
    if (response.code === '200') {
      ElMessage.success('✅ 已成功禁用该商家，商家将无法登录系统')
      closeDisableDialog()
      loadMerchantDetail()
    } else {
      ElMessage.error(response.msg || '禁用操作失败')
    }
  } catch (error) {
    console.error('禁用商家失败:', error)
    ElMessage.error('❌ 禁用失败，请稍后重试')
  }
}

const enableMerchant = async () => {
  try {
    const confirmed = await new Promise((resolve) => {
      ElMessageBox.confirm(
        '确定要解封该商家吗？解封后该商家将可以正常登录和经营。',
        '确认解封',
        {
          confirmButtonText: '确定解封',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(() => resolve(true)).catch(() => resolve(false))
    })
    
    if (!confirmed) return
    
    ElMessage.info('正在处理解封操作...')
    
    const response = await request.put(`/api/admin/merchant/status/${merchantId.value}`, {
      status: 'NORMAL',
      rejectReason: null,
      disableReason: null,
      reviewNotes: '商家已解封，恢复正常状态'
    })
    
    if (response.code === '200') {
      ElMessage.success('✅ 已成功解封该商家，商家现已恢复使用')
      loadMerchantDetail()
    } else {
      ElMessage.error(response.msg || '解封操作失败')
    }
  } catch (error) {
    console.error('解封商家失败:', error)
    ElMessage.error('❌ 解封失败，请稍后重试')
  }
}

const goBack = () => {
  // 优先使用浏览器历史记录返回
  if (window.history.length > 1) {
    router.back()
  } else {
    // 如果没有历史记录，跳转到商家列表页
    router.push('/manager/admin-merchant')
  }
}

// 监听浏览器前进/后退事件
onMounted(() => {
  loadMerchantDetail()
  
  // 加载保存的草稿（如果有）
  const savedDraft = localStorage.getItem(`merchant-review-draft-${merchantId.value}`)
  if (savedDraft) {
    try {
      const draftData = JSON.parse(savedDraft)
      reviewNotes.value = draftData.notes || ''
      
      ElMessage.info('💾 已加载上次保存的草稿')
    } catch (error) {
      console.error('加载草稿失败:', error)
    }
  }
  
  // 监听popstate事件（浏览器后退）
  window.addEventListener('popstate', () => {
    console.log('用户点击了浏览器后退按钮')
  })
})

// 组件卸载时移除监听
onUnmounted(() => {
  window.removeEventListener('popstate', () => {})
})
</script>

<style scoped>
.admin-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl);
}

.page-container {
  max-width: var(--content-max-width);
  margin: 0 auto;
}

.app-container {
  background: var(--bg-page);
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  background: var(--bg-page);
  overflow-y: auto;
}

/* Content Container */
.content-container {
  max-width: 1152px;
  margin: 0 auto;
  width: 100%;
  padding: 2rem;
  display: flex;
  flex-direction: column;
  gap: 3rem;
}

/* Breadcrumbs & Header */
.page-header {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #434840;
  font-size: 0.875rem;
  margin-bottom: 1rem;
}

.title-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 1rem;
}

.page-title {
  font-size: 2.25rem;
  font-weight: 800;
  letter-spacing: -0.025em;
  color: #1a1c19;
}

.status-badge {
  background-color: #ccebc2;
  color: #082107;
  padding: 0.25rem 1rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 0.375rem;
  box-shadow: 0 0 0 1px rgba(5, 30, 5, 0.2);
}

.status-dot {
  width: 0.5rem;
  height: 0.5rem;
  border-radius: 9999px;
  background-color: #051e05;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* Two Column Grid */
.two-column-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 2rem;
}

@media (min-width: 1024px) {
  .two-column-grid {
    grid-template-columns: 2fr 1fr;
  }
}

/* Basic Information Section */
.info-section {
  background-color: white;
  padding: 2.5rem;
  border-radius: 0.75rem;
  display: flex;
  flex-direction: column;
  gap: 2.5rem;
}

.section-header {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.section-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: #051e05;
  border-bottom: 2px solid #051e05;
  width: fit-content;
  padding-bottom: 0.25rem;
}

.section-subtitle {
  font-size: 0.875rem;
  color: #434840;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 2rem;
}

@media (min-width: 768px) {
  .info-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 2rem 3rem;
  }
}

.info-field {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.info-field.full-width {
  grid-column: span 2;
}

.info-label {
  font-size: 0.625rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #73796f;
  font-weight: 700;
}

.info-value {
  font-size: 1rem;
  font-weight: 600;
  color: #1a1c19;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid rgba(195, 200, 189, 0.2);
  transition: border-color 0.2s;
}

.info-field:hover .info-value {
  border-bottom-color: #051e05;
}

.info-description {
  font-size: 0.875rem;
  color: #1a1c19;
  line-height: 1.5;
  background-color: #f4f4ef;
  padding: 0.75rem 1rem;
  border-radius: 0.5rem;
  margin-top: 0.5rem;
}

/* Brand Section */
.brand-section {
  background-color: #efeee9;
  padding: 2rem;
  border-radius: 0.75rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 1.5rem;
}

.brand-label {
  font-size: 0.625rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #73796f;
  font-weight: 700;
  align-self: flex-start;
}

.logo-container {
  width: 12rem;
  height: 12rem;
  border-radius: 9999px;
  background: linear-gradient(135deg, #f0f4ef 0%, #e8f0e4 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 25px -5px rgba(21, 66, 18, 0.1), 0 8px 10px -6px rgba(21, 66, 18, 0.05);
  padding: 1.5rem;
  overflow: hidden;
  border: 3px solid white;
}

.logo-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.75rem;
  color: #7d9175;
}

.logo-placeholder .material-symbols-outlined {
  font-size: 2.5rem;
  color: #154212;
}

.logo-placeholder p {
  font-size: 0.875rem;
  font-weight: 600;
  color: #7d9175;
}

.logo-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  border-radius: 9999px;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.logo-image:hover {
  transform: scale(1.05);
  box-shadow: 0 15px 30px -5px rgba(21, 66, 18, 0.15);
}

.logo-container:hover .logo-image {
  transform: scale(1.1);
}

.brand-info {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.brand-title {
  font-weight: 700;
  color: #1a1c19;
}

.brand-desc {
  font-size: 0.75rem;
  color: #434840;
}

.download-btn {
  background: none;
  border: none;
  color: #051e05;
  font-weight: 700;
  font-size: 0.875rem;
  display: flex;
  align-items: center;
  gap: 0.25rem;
  cursor: pointer;
  transition: text-decoration 0.2s;
}

.download-btn:hover {
  text-decoration: underline;
}

.download-btn .material-symbols-outlined {
  font-size: 0.875rem;
}

/* Qualification Section */
.qualification-section {
  background-color: white;
  padding: 2.5rem;
  border-radius: 0.75rem;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.qualification-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 1rem;
}

.verified-badge {
  background-color: #d7e3d0;
  color: #5a6656;
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  font-size: 0.625rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.qualification-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 2rem;
}

@media (min-width: 768px) {
  .qualification-grid {
    grid-template-columns: 1fr 1fr;
  }
}

.license-image {
  position: relative;
  border-radius: 1rem;
  overflow: hidden;
  background: linear-gradient(135deg, #f0f4ef 0%, #e8f0e4 100%);
  aspect-ratio: 4 / 3;
  cursor: pointer;
  box-shadow: 0 10px 25px -5px rgba(21, 66, 18, 0.1);
  border: 2px solid white;
}

.license-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #7d9175;
  gap: 0.75rem;
}

.license-placeholder .material-symbols-outlined {
  font-size: 3.5rem;
  color: #154212;
}

.license-placeholder p {
  font-size: 1rem;
  font-weight: 600;
  color: #7d9175;
}

.license-image img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  transition: transform 0.3s ease;
}

.license-image:hover img {
  transform: scale(1.02);
}

.image-overlay {
  position: absolute;
  inset: 0;
  background-color: rgba(5, 30, 5, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
  backdrop-filter: blur(4px);
}

.license-image:hover .image-overlay {
  opacity: 1;
}

.zoom-icon {
  background-color: rgba(255, 255, 255, 0.2);
  padding: 1rem;
  border-radius: 9999px;
  cursor: pointer;
}

.zoom-icon .material-symbols-outlined {
  color: white;
  font-size: 2rem;
}

.ocr-result {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 1.5rem;
}

.ocr-card {
  background-color: #f4f4ef;
  padding: 1.5rem;
  border-radius: 0.75rem;
  border-left: 4px solid #051e05;
}

.ocr-title {
  font-weight: 700;
  color: #051e05;
  margin-bottom: 0.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.ocr-title .material-symbols-outlined {
  font-size: 1.125rem;
}

.ocr-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.ocr-list li {
  display: flex;
  justify-content: space-between;
  border-bottom: 1px solid rgba(195, 200, 189, 0.1);
  padding-bottom: 0.25rem;
  font-size: 0.875rem;
  color: #434840;
}

.ocr-value {
  font-weight: 500;
  color: #1a1c19;
}

.ocr-note {
  font-size: 0.75rem;
  color: #434840;
  font-style: italic;
}

/* Review Section */
.review-section {
  background-color: #f4f4ef;
  padding: 2.5rem;
  border-radius: 0.75rem;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.review-header {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.review-notes {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.notes-label {
  font-size: 0.625rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #73796f;
  font-weight: 700;
}

.notes-textarea {
  width: 100%;
  background-color: white;
  border: none;
  border-bottom: 2px solid rgba(195, 200, 189, 0.2);
  border-radius: 0.5rem;
  padding: 1rem;
  font-size: 0.875rem;
  font-family: 'Inter', sans-serif;
  resize: vertical;
  outline: none;
  transition: border-color 0.2s;
}

.notes-textarea:focus {
  border-bottom-color: #051e05;
}

.review-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  padding-top: 1.5rem;
}

.btn-approve, .btn-reject, .btn-disable, .btn-enable, .btn-draft {
  padding: 0.875rem 2rem;
  border-radius: 0.75rem;
  font-weight: 700;
  font-size: 0.9375rem;
  font-family: 'Manrope', sans-serif;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  min-width: fit-content;
}

.btn-approve {
  background-color: #051e05;
  color: white;
  box-shadow: 0 4px 6px -1px rgba(5, 30, 5, 0.1);
}

.btn-approve:hover {
  opacity: 0.9;
}

.btn-approve:active {
  transform: scale(0.98);
}

.btn-reject {
  background-color: transparent;
  color: #ba1a1a;
  border: 2px solid #ba1a1a;
}

.btn-reject:hover {
  background-color: rgba(186, 26, 26, 0.1);
}

.btn-reject:active {
  transform: scale(0.98);
}

.btn-disable {
  width: 100%;
  padding: 1rem 2.5rem;
  border-radius: 0.75rem;
  font-weight: 700;
  font-size: 1rem;
  font-family: 'Manrope', sans-serif;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
  background-color: transparent;
  color: #ba1a1a;
  border: 2px solid #ba1a1a;
}

.btn-disable:hover {
  background-color: rgba(186, 26, 26, 0.1);
}

.btn-disable:active {
  transform: scale(0.98);
}

.btn-enable {
  width: 100%;
  padding: 1rem 2.5rem;
  border-radius: 0.75rem;
  font-weight: 700;
  font-size: 1rem;
  font-family: 'Manrope', sans-serif;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
  background-color: #051e05;
  color: white;
  box-shadow: 0 4px 6px -1px rgba(5, 30, 5, 0.1);
}

.btn-enable:hover {
  opacity: 0.9;
}

.btn-enable:active {
  transform: scale(0.98);
}

.btn-draft {
  background: linear-gradient(135deg, #f8f9f7 0%, #ffffff 100%);
  border: 1px solid rgba(21, 66, 18, 0.15);
  color: #154212;
  box-shadow: 0 2px 4px rgba(21, 66, 18, 0.05);
}

.btn-draft:hover {
  background: linear-gradient(135deg, #e8e9e7 0%, #f5f5f5 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(21, 66, 18, 0.1);
}

.btn-draft:active {
  transform: translateY(0);
}

/* Footer */
.footer {
  height: 64px;
}

/* Dialog Styles */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.preview-dialog {
  background-color: white;
  border-radius: 1rem;
  width: auto;
  max-width: 80vw;
  max-height: 80vh;
  overflow: hidden;
  position: relative;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
}

.preview-close {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background-color: rgba(0, 0, 0, 0.1);
  color: #333;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
  transition: all 0.2s ease;
}

.preview-close:hover {
  background-color: rgba(0, 0, 0, 0.2);
  transform: scale(1.1);
}

.preview-close .material-symbols-outlined {
  font-size: 18px;
}

.preview-content {
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.preview-content img {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
  border-radius: 0.5rem;
}

/* Status styles */
.status-badge.status-normal {
  background-color: rgba(34, 197, 94, 0.1);
  color: #16a34a;
}

.status-badge.status-pending {
  background-color: rgba(245, 158, 11, 0.1);
  color: #d97706;
}

.status-badge.status-disabled {
  background-color: rgba(239, 68, 68, 0.1);
  color: #dc2626;
}

.status-badge.status-rejected {
  background-color: rgba(239, 68, 68, 0.1);
  color: #dc2626;
}

.status-dot.normal {
  background-color: #22c55e;
}

.status-dot.pending {
  background-color: #f59e0b;
}

.status-dot.disabled,
.status-dot.rejected {
  background-color: #ef4444;
}

.material-symbols-outlined {
  font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
  display: inline-block;
  line-height: 1;
}

.material-symbols-outlined.filled {
  font-variation-settings: 'FILL' 1;
}

/* Disable/Reject Reason Box Styles */
.disable-reason-box, .reject-reason-box {
  background-color: rgba(186, 26, 26, 0.05);
  border-left: 4px solid #ba1a1a;
  border-radius: 0.5rem;
  padding: 1rem 1.5rem;
  margin-bottom: 1.5rem;
}

.disable-reason-header, .reject-reason-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #ba1a1a;
  font-size: 1rem;
  font-weight: 700;
  margin-bottom: 0.75rem;
}

.disable-reason-content, .reject-reason-content {
  color: #ba1a1a;
  font-size: 0.875rem;
  line-height: 1.6;
  margin: 0;
}

/* Disable Dialog Styles */
.disable-dialog {
  background-color: white;
  border-radius: 1rem;
  width: 90%;
  max-width: 600px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  animation: dialogFadeIn 0.3s ease-out;
}

@keyframes dialogFadeIn {
  from {
    opacity: 0;
    transform: translateY(-30px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.5rem 2rem;
  border-bottom: 1px solid #f3f4f6;
}

.dialog-header h3 {
  font-size: 1.25rem;
  font-weight: 700;
  color: #111827;
  margin: 0;
}

.dialog-close {
  width: 2.5rem;
  height: 2.5rem;
  border: none;
  border-radius: 50%;
  background-color: #f3f4f6;
  color: #6b7280;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.dialog-close:hover {
  background-color: #e5e7eb;
  color: #374151;
  transform: rotate(90deg);
}

.dialog-close .material-symbols-outlined {
  font-size: 1.5rem;
}

.dialog-body {
  padding: 2rem;
}

.dialog-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 0.75rem;
  padding: 1.5rem 2rem;
  border-top: 1px solid #f3f4f6;
  background-color: #fafafa;
}

.dialog-btn {
  padding: 0.75rem 1.75rem;
  border-radius: 0.5rem;
  font-weight: 600;
  font-size: 0.9375rem;
  cursor: pointer;
  transition: all 0.2s ease;
  border: none;
  min-width: 100px;
}

.dialog-btn.cancel {
  background-color: white;
  border: 1px solid #d1d5db;
  color: #374151;
}

.dialog-btn.cancel:hover {
  background-color: #f9fafb;
  border-color: #9ca3af;
  transform: translateY(-1px);
}

.disable-warning {
  display: flex;
  align-items: flex-start;
  gap: 0.875rem;
  color: #991b1b;
  font-size: 0.95rem;
  line-height: 1.6;
  margin-bottom: 1.5rem;
  padding: 1.125rem 1.25rem;
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.08) 0%, rgba(220, 38, 38, 0.05) 100%);
  border-radius: 0.625rem;
  border-left: 4px solid #dc2626;
}

.disable-warning::before {
  content: '⚠️';
  font-size: 1.25rem;
  flex-shrink: 0;
  margin-top: 0.125rem;
}

.disable-label {
  display: block;
  font-size: 0.9375rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 0.75rem;
}

.disable-textarea {
  width: 100%;
  padding: 1.125rem;
  border: 2px solid #e5e7eb;
  border-radius: 0.625rem;
  font-size: 0.9375rem;
  resize: vertical;
  min-height: 120px;
  outline: none;
  font-family: inherit;
  transition: all 0.2s ease;
  line-height: 1.6;
}

.disable-textarea:focus {
  border-color: #dc2626;
  box-shadow: 0 0 0 4px rgba(220, 38, 38, 0.08);
}

.disable-textarea::placeholder {
  color: #9ca3af;
}

.dialog-btn.confirm-error {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.35);
  min-width: 120px;
}

.dialog-btn.confirm-error:hover {
  background: linear-gradient(135deg, #b91c1c 0%, #991b1b 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(220, 38, 68, 0.45);
}
</style>