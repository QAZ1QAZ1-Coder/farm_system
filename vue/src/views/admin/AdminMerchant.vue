﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
  <div class="admin-page">
    <div class="page-container">
      <PageHeader title="商家管理" description="管理、审核并监控全平台的农业商户合作伙伴，确保农产品的质量与供应链的稳定流通。">
        <template #actions>
          <div class="search-wrapper">
            <span class="material-symbols-outlined search-icon">search</span>
            <input v-model="searchKeyword" @input="handleSearch" class="saas-input search-input" placeholder="搜索店铺名、姓名、手机号" type="text" />
          </div>
        </template>
      </PageHeader>

      <section class="stats-tabs">
        <div :class="['stat-tab', { active: currentStatTab === 'all' }]" @click="currentStatTab = 'all'; changeFilter('')">
          <div class="stat-tab-icon" style="background: rgba(107,114,128,0.1); color: #6B7280;">
            <span class="material-symbols-outlined">storefront</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count">{{ stats.total }}</span>
            <span class="tab-label">全部商家</span>
          </div>
        </div>
        <div :class="['stat-tab', { active: currentStatTab === 'pending' }]" @click="currentStatTab = 'pending'; changeFilter('PENDING')">
          <div class="stat-tab-icon" style="background: rgba(245,158,11,0.1); color: #D97706;">
            <span class="material-symbols-outlined">pending_actions</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count highlight-pending">{{ stats.pending }}</span>
            <span class="tab-label">待审核</span>
          </div>
        </div>
        <div :class="['stat-tab', { active: currentStatTab === 'active' }]" @click="currentStatTab = 'active'; changeFilter('normal')">
          <div class="stat-tab-icon" style="background: rgba(34,197,94,0.1); color: #22C55E;">
            <span class="material-symbols-outlined">check_circle</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count highlight-approved">{{ stats.active }}</span>
            <span class="tab-label">正常运营</span>
          </div>
        </div>
      </section>

      <div class="saas-card table-card">
        <div class="table-header">
          <div class="status-filter">
            <button v-for="f in statusFilters" :key="f.value" :class="['filter-btn', { active: currentFilter === f.value }]" @click="changeFilter(f.value)">{{ f.label }}</button>
          </div>
        </div>

        <el-table :data="merchants" style="width: 100%" :header-cell-style="{ background: '#F9FAFB', color: '#374151', fontWeight: '600', fontSize: '13px', borderBottom: '2px solid #E5E7EB' }" :row-style="{ height: '56px' }" :cell-style="{ fontSize: '13px', color: '#4B5563' }">
          <el-table-column label="店铺" min-width="220">
            <template #default="scope">
              <div class="merchant-cell">
                <div class="merchant-logo">
                  <img v-if="scope.row.logo && scope.row.logo !== 'undefined' && scope.row.logo !== 'null'" :src="getImageUrl(scope.row.logo)" :alt="scope.row.shopName" class="logo-image" />
                  <div v-else :class="['merchant-avatar', getAvatarClass(scope.row.shopName)]">{{ getAvatarText(scope.row.shopName) }}</div>
                </div>
                <div class="merchant-cell-info">
                  <span class="merchant-name">{{ scope.row.shopName }}</span>
                  <span class="merchant-sub">{{ scope.row.username || '-' }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="手机号" width="120">
            <template #default="scope">{{ scope.row.phone || '-' }}</template>
          </el-table-column>
          <el-table-column label="认证状态" width="90">
            <template #default="scope">
              <span :class="['saas-status', scope.row.vipStatus === 1 ? 'saas-status-warning' : 'saas-status-default']">
                {{ scope.row.vipStatus === 1 ? '会员' : '普通' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="佣金" width="70">
            <template #default="scope">{{ scope.row.commissionRate ? (scope.row.commissionRate * 100).toFixed(0) + '%' : '8%' }}</template>
          </el-table-column>

          <el-table-column label="状态" width="90">
            <template #default="scope">
              <span :class="['saas-status', getMerchantStatusClass(scope.row)]">{{ getMerchantStatusText(scope.row) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="入驻时间" width="100">
            <template #default="scope">
              <span class="time-cell">{{ formatDate(scope.row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="320" fixed="right" align="center">
            <template #default="scope">
              <div class="action-group">
                <button class="saas-btn-sm saas-btn-outline-sm" @click="editMerchant(scope.row.id)">编辑</button>
                <button class="saas-btn-sm saas-btn-outline-sm" @click="viewMerchant(scope.row.id)">详情</button>
                <button v-if="scope.row.vipStatus !== 1" class="saas-btn-sm saas-btn-warning-sm" @click="toggleVip(scope.row.id, 1)">开通会员</button>
                <template v-if="scope.row.status === 'PENDING'">
                  <button class="saas-btn-sm saas-btn-success-sm" @click="approveMerchant(scope.row.id)">通过</button>
                  <button class="saas-btn-sm saas-btn-danger-light-sm" @click="openRejectDialog(scope.row.id)">拒绝</button>
                </template>
                <button v-if="isNormalStatus(scope.row)" class="saas-btn-sm saas-btn-danger-light-sm" @click="openDisableDialog(scope.row.id)">禁用</button>
                <button v-if="scope.row.status === 'disabled' || scope.row.status === 'DISABLED'" class="saas-btn-sm saas-btn-success-sm" @click="openEnableDialog(scope.row.id)">启用</button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container">
          <p class="pagination-info">共 {{ stats.total }} 条记录</p>
          <el-pagination background layout="prev, pager, next" v-model:current-page="page" :total="stats.total" :page-size="pageSize" @current-change="changePage" />
        </div>
      </div>

      <el-dialog v-model="rejectDialogVisible" title="拒绝商家入驻" width="480px" :close-on-click-modal="false">
        <div class="dialog-body-content">
          <textarea v-model="rejectReason" class="saas-textarea" placeholder="请输入拒绝原因（必填）" rows="4"></textarea>
        </div>
        <template #footer>
          <el-button @click="closeRejectDialog">取消</el-button>
          <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="viewRejectDialogVisible" title="拒绝原因" width="480px">
        <p class="reason-text">{{ currentRejectReason }}</p>
        <template #footer><el-button @click="closeViewRejectDialog">关闭</el-button></template>
      </el-dialog>

      <el-dialog v-model="disableDialogVisible" title="禁用商家" width="480px" :close-on-click-modal="false">
        <div class="dialog-body-content">
          <div class="dialog-warning">禁用后该商家将无法登录系统，请谨慎操作！</div>
          <label class="dialog-label">禁用原因（必填）</label>
          <textarea v-model="disableReason" class="saas-textarea" placeholder="请输入禁用原因..." rows="4"></textarea>
        </div>
        <template #footer>
          <el-button @click="closeDisableDialog">取消</el-button>
          <el-button type="danger" @click="confirmDisable">确认禁用</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="enableDialogVisible" title="解封商家" width="480px">
        <div class="dialog-info">确定要解封该商家吗？解封后商家可以正常登录和使用系统。</div>
        <template #footer>
          <el-button @click="closeEnableDialog">取消</el-button>
          <el-button type="success" @click="confirmEnable">确认解封</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="viewDisableDialogVisible" title="禁用原因" width="480px">
        <p class="reason-text">{{ currentDisableReason }}</p>
        <template #footer><el-button @click="closeViewDisableDialog">关闭</el-button></template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { PageHeader } from '@/components/common'
import request from '@/utils/request'

const router = useRouter()
const merchants = ref([])
const stats = ref({ total: 0, pending: 0, active: 0 })
const currentStatTab = ref('all')
const page = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const currentFilter = ref('')
const totalPages = computed(() => Math.ceil(stats.value.total / pageSize.value))

const statusFilters = [
  { label: '全部', value: '' },
  { label: '正常', value: 'NORMAL' },
  { label: '待审核', value: 'PENDING' },
  { label: '已禁用', value: 'DISABLED' }
]

const rejectDialogVisible = ref(false)
const viewRejectDialogVisible = ref(false)
const disableDialogVisible = ref(false)
const enableDialogVisible = ref(false)
const viewDisableDialogVisible = ref(false)
const rejectReason = ref('')
const currentRejectReason = ref('')
const disableReason = ref('')
const currentDisableReason = ref('')
const currentMerchantId = ref(null)

const isNormalStatus = (merchant) => {
  const s = (merchant.status || '').toLowerCase()
  return s === 'normal' || s === 'approved'
}

const getMerchantStatusText = (merchant) => {
  const s = (merchant.status || '').toLowerCase()
  const map = { normal: '正常', pending: '待审核', disabled: '已禁用', approved: '已通过', rejected: '已拒绝' }
  return map[s] || s
}

const getMerchantStatusClass = (merchant) => {
  const s = (merchant.status || '').toLowerCase()
  const map = { normal: 'saas-status-success', pending: 'saas-status-warning', disabled: 'saas-status-danger', approved: 'saas-status-success', rejected: 'saas-status-danger' }
  return map[s] || 'saas-status-default'
}

const loadMerchants = async () => {
  try {
    const response = await request.get('/api/admin/merchant/list', {
      params: { pageNum: page.value, pageSize: pageSize.value, keyword: searchKeyword.value, status: currentFilter.value }
    })
    if (response.code === '200') {
      merchants.value = response.data.records
      stats.value = response.data.stats
    }
  } catch (error) {
    ElMessage.error('加载商家数据失败')
    console.error('加载商家数据失败:', error)
  }
}

const loadStats = async () => {
  try {
    const response = await request.get('/api/admin/merchant/stats')
    if (response.code === '200') {
      stats.value = response.data
    }
  } catch (error) {
    ElMessage.error('加载统计数据失败')
    console.error('加载统计数据失败:', error)
  }
}

let searchTimer = null

const handleSearch = () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => { page.value = 1; loadMerchants() }, 300)
}

const getAvatarText = (shopName) => shopName ? shopName.charAt(0) : '商'

const getAvatarClass = (shopName) => {
  const classes = ['green', 'purple', 'gray']
  if (!shopName) return classes[0]
  return classes[shopName.charCodeAt(0) % classes.length]
}

const getImageUrl = (fileName) => {
  if (!fileName || fileName === 'undefined' || fileName === 'null') return ''
  const BASE_URL = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'
  const fileStr = String(fileName).trim()
  
  // 处理完整URL
  if (fileStr.startsWith('http://') || fileStr.startsWith('https://')) {
    // 提取文件路径部分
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

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toISOString().split('T')[0]
}

const changePage = (newPage) => {
  if (newPage >= 1 && newPage <= totalPages.value) {
    page.value = newPage
    loadMerchants()
  }
}

const changeFilter = (filterValue) => {
  currentFilter.value = filterValue
  page.value = 1
  loadMerchants()
}

const viewMerchant = (id) => router.push(`/admin/merchant/detail/${id}`)
const editMerchant = (id) => router.push(`/admin/merchant/edit/${id}`)

const approveMerchant = async (id) => {
  try {
    const response = await request.put(`/api/admin/merchant/status/${id}`, { status: 'NORMAL', rejectReason: null })
    if (response.code === '200') { ElMessage.success('审核通过，商家已启用'); loadMerchants(); loadStats() }
  } catch (error) { ElMessage.error('操作失败'); console.error('操作失败:', error) }
}

const openRejectDialog = (id) => { currentMerchantId.value = id; rejectReason.value = ''; rejectDialogVisible.value = true }
const closeRejectDialog = () => { rejectDialogVisible.value = false; rejectReason.value = ''; currentMerchantId.value = null }

const confirmReject = async () => {
  if (!rejectReason.value || rejectReason.value.trim() === '') { ElMessage.error('请输入拒绝原因'); return }
  try {
    const response = await request.put(`/api/admin/merchant/status/${currentMerchantId.value}`, { status: 'REJECTED', rejectReason: rejectReason.value })
    if (response.code === '200') { ElMessage.success('已拒绝该商家入驻申请'); closeRejectDialog(); loadMerchants(); loadStats() }
  } catch (error) { ElMessage.error('操作失败'); console.error('操作失败:', error) }
}

const showRejectReason = (reason) => { currentRejectReason.value = reason; viewRejectDialogVisible.value = true }
const closeViewRejectDialog = () => { viewRejectDialogVisible.value = false; currentRejectReason.value = '' }

const openDisableDialog = (id) => { currentMerchantId.value = id; disableReason.value = ''; disableDialogVisible.value = true }
const closeDisableDialog = () => { disableDialogVisible.value = false; disableReason.value = ''; currentMerchantId.value = null }

const confirmDisable = async () => {
  if (!disableReason.value || disableReason.value.trim() === '') { ElMessage.error('请输入禁用原因'); return }
  try {
    const response = await request.put(`/api/admin/merchant/status/${currentMerchantId.value}`, { status: 'DISABLED', rejectReason: null, disableReason: disableReason.value })
    if (response.code === '200') { ElMessage.success('已禁用该商家'); closeDisableDialog(); loadMerchants(); loadStats() }
  } catch (error) { ElMessage.error('操作失败'); console.error('操作失败:', error) }
}

const openEnableDialog = (id) => { currentMerchantId.value = id; enableDialogVisible.value = true }
const closeEnableDialog = () => { enableDialogVisible.value = false; currentMerchantId.value = null }

const confirmEnable = async () => {
  try {
    const response = await request.put(`/api/admin/merchant/status/${currentMerchantId.value}`, { status: 'NORMAL', rejectReason: null, disableReason: null })
    if (response.code === '200') { ElMessage.success('已成功解封该商家'); closeEnableDialog(); loadMerchants(); loadStats() }
  } catch (error) { ElMessage.error('操作失败'); console.error('操作失败:', error) }
}

const showDisableReason = (reason) => { currentDisableReason.value = reason; viewDisableDialogVisible.value = true }
const closeViewDisableDialog = () => { viewDisableDialogVisible.value = false; currentDisableReason.value = '' }

const toggleVip = async (id, vipStatus) => {
  if (vipStatus === 1) {
    try {
      const action = await ElMessageBox.confirm('请选择会员套餐', '开通会员', { distinguishCancelAndClose: true, confirmButtonText: '年度会员 (¥999/年)', cancelButtonText: '月度会员 (¥99/月)', type: 'info' })
      const vipType = action === 'confirm' ? 'YEAR' : 'MONTH'
      const response = await request.put(`/api/admin/seller/${id}/vip`, { vipStatus, vipType })
      if (response.code === '200') { ElMessage.success('开通会员成功'); loadMerchants() } else { ElMessage.error(response.msg || '开通会员失败') }
    } catch (action) { if (action === 'close') return }
  } else {
    try {
      await ElMessageBox.confirm('确定取消该商家的会员？取消后佣金比例将恢复为8%', '取消会员', { type: 'warning' })
      const response = await request.put(`/api/admin/seller/${id}/vip`, { vipStatus })
      if (response.code === '200') { ElMessage.success('取消会员成功'); loadMerchants() } else { ElMessage.error(response.msg || '取消会员失败') }
    } catch { return }
  }
}

onMounted(() => { loadMerchants(); loadStats() })
</script>

<style scoped>
.admin-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-lg);
}

.page-container {
  max-width: var(--content-max-width);
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.search-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--color-text-muted);
  font-size: 18px;
  pointer-events: none;
}

.search-input {
  padding-left: 38px !important;
  width: 260px;
}

.stats-tabs {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-md);
}

.stat-tab {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-md) var(--spacing-lg);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.stat-tab:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-1px);
}

.stat-tab.active {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 1px var(--color-primary);
}

.stat-tab-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-tab-icon .material-symbols-outlined {
  font-size: 20px;
}

.stat-tab-info {
  display: flex;
  flex-direction: column;
}

.tab-count {
  font-size: var(--font-size-xl);
  font-weight: 700;
  color: var(--color-text-title);
  line-height: 1.2;
}

.tab-count.highlight-pending { color: #D97706; }
.tab-count.highlight-approved { color: #22C55E; }

.tab-label {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.table-card {
  overflow: hidden;
  width: 100%;
}

.table-card :deep(.el-table) {
  width: 100% !important;
  min-width: 100%;
}

.table-card :deep(.el-table__header-wrapper),
.table-card :deep(.el-table__body-wrapper) {
  width: 100% !important;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid #F3F4F6;
}

.status-filter {
  display: flex;
  gap: 6px;
}

.filter-btn {
  padding: 6px 14px;
  border: 1px solid var(--border-color);
  border-radius: 6px;
  background: var(--bg-card);
  color: var(--color-text-secondary);
  font-size: var(--font-size-xs);
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s ease;
}

.filter-btn:hover {
  color: var(--color-primary);
  border-color: var(--color-primary);
}

.filter-btn.active {
  background: var(--color-primary);
  color: #fff;
  border-color: var(--color-primary);
}

.merchant-cell {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.merchant-logo {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.merchant-avatar {
  width: 100%;
  height: 100%;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 700;
  font-size: 14px;
}

.merchant-avatar.green { background: linear-gradient(135deg, #0F5C2E, #1A7A3E); }
.merchant-avatar.purple { background: linear-gradient(135deg, #7C3AED, #6D28D9); }
.merchant-avatar.gray { background: linear-gradient(135deg, #6B7280, #4B5563); }

.merchant-cell-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.merchant-name {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-title);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.merchant-sub {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.biz-count {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
}

.time-cell {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.action-group {
  display: flex;
  gap: 6px;
  justify-content: center;
  flex-wrap: nowrap;
}

.saas-btn-sm {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s ease;
  border: 1px solid transparent;
  white-space: nowrap;
}

.saas-btn-outline-sm {
  background: var(--bg-card);
  color: var(--color-text-secondary);
  border-color: var(--border-color);
}

.saas-btn-outline-sm:hover {
  color: var(--color-primary);
  border-color: var(--color-primary);
}

.saas-btn-success-sm {
  background: var(--color-primary);
  color: #fff;
  border-color: var(--color-primary);
}

.saas-btn-success-sm:hover {
  background: var(--color-primary-hover);
}

.saas-btn-danger-light-sm {
  background: #FEF2F2;
  color: #EF4444;
  border-color: #FECACA;
}

.saas-btn-danger-light-sm:hover {
  background: #FEE2E2;
}

.saas-btn-warning-sm {
  background: #FFFBEB;
  color: #D97706;
  border-color: #FDE68A;
}

.saas-btn-warning-sm:hover {
  background: #FEF3C7;
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-md) var(--spacing-lg);
  border-top: 1px solid #F3F4F6;
}

.pagination-info {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.dialog-body-content {
  padding: var(--spacing-md) 0;
}

.saas-textarea {
  width: 100%;
  padding: var(--spacing-md);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  resize: none;
  outline: none;
  font-family: inherit;
  transition: border-color 0.2s;
}

.saas-textarea:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px rgba(15, 92, 46, 0.1);
}

.dialog-warning {
  color: #DC2626;
  font-size: var(--font-size-sm);
  margin-bottom: var(--spacing-md);
  padding: var(--spacing-md);
  background: #FEF2F2;
  border-radius: var(--radius-sm);
  border-left: 3px solid #EF4444;
}

.dialog-info {
  color: #16A34A;
  font-size: var(--font-size-sm);
  padding: var(--spacing-md);
  background: #F0FDF4;
  border-radius: var(--radius-sm);
  border-left: 3px solid #22C55E;
}

.dialog-label {
  display: block;
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-title);
  margin-bottom: var(--spacing-sm);
}

.reason-text {
  color: #DC2626;
  font-size: var(--font-size-sm);
  line-height: 1.6;
  margin: 0;
}

@media (max-width: 1200px) {
  .stats-tabs {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-tabs {
    grid-template-columns: 1fr;
  }

  .search-input {
    width: 200px;
  }
}
</style>
