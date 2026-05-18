<template>
  <div class="admin-page">
    <div class="page-container">
      <PageHeader title="申诉管理" description="处理用户和商家的账号申诉请求">
      </PageHeader>

      <div class="saas-stats-grid">
        <div class="saas-stat-card" @click="handleStatCardClick('')" :class="{ 'active': !filterStatus }">
          <div class="saas-stat-icon" style="background: rgba(107, 114, 128, 0.1); color: #6B7280;">
            <span class="material-symbols-outlined">list</span>
          </div>
          <div class="saas-stat-info">
            <div class="saas-stat-value">{{ totalCount }}</div>
            <div class="saas-stat-label">全部</div>
          </div>
        </div>
        <div class="saas-stat-card" @click="handleStatCardClick('PENDING')" :class="{ 'active': filterStatus === 'PENDING' }">
          <div class="saas-stat-icon" style="background: rgba(245, 158, 11, 0.1); color: #D97706;">
            <span class="material-symbols-outlined">pending_actions</span>
          </div>
          <div class="saas-stat-info">
            <div class="saas-stat-value">{{ pendingCount }}</div>
            <div class="saas-stat-label">待处理</div>
          </div>
        </div>
        <div class="saas-stat-card" @click="handleStatCardClick('APPROVED')" :class="{ 'active': filterStatus === 'APPROVED' }">
          <div class="saas-stat-icon" style="background: rgba(34, 197, 94, 0.1); color: #16A34A;">
            <span class="material-symbols-outlined">check_circle</span>
          </div>
          <div class="saas-stat-info">
            <div class="saas-stat-value">{{ approvedCount }}</div>
            <div class="saas-stat-label">已通过</div>
          </div>
        </div>
        <div class="saas-stat-card" @click="handleStatCardClick('REJECTED')" :class="{ 'active': filterStatus === 'REJECTED' }">
          <div class="saas-stat-icon" style="background: rgba(239, 68, 68, 0.1); color: #DC2626;">
            <span class="material-symbols-outlined">cancel</span>
          </div>
          <div class="saas-stat-info">
            <div class="saas-stat-value">{{ rejectedCount }}</div>
            <div class="saas-stat-label">已拒绝</div>
          </div>
        </div>
      </div>

      <div class="saas-filter-bar">
        <div class="saas-filter-row">
          <div class="saas-filter-group">
            <span class="saas-filter-label">状态筛选</span>
            <el-select v-model="filterStatus" placeholder="全部状态" clearable @change="loadAppeals" style="width: 150px;">
              <el-option label="全部" value="" />
              <el-option label="待处理" value="PENDING" />
              <el-option label="已通过" value="APPROVED" />
              <el-option label="已拒绝" value="REJECTED" />
            </el-select>
          </div>
          <div class="saas-filter-group">
            <span class="saas-filter-label">角色筛选</span>
            <el-select v-model="filterRoleType" placeholder="全部角色" clearable @change="loadAppeals" style="width: 150px;">
              <el-option label="全部" value="" />
              <el-option label="用户" value="USER" />
              <el-option label="商家" value="SELLER" />
            </el-select>
          </div>
          <div class="saas-filter-group">
            <button class="saas-btn saas-btn-outline" @click="resetFilters" style="height: 36px; padding: 0 16px; font-size: 13px;">
              <span class="material-symbols-outlined" style="font-size: 16px;">refresh</span>
              重置筛选
            </button>
          </div>
        </div>
      </div>

    <div class="table-container">
      <el-table :data="appealList" stripe style="width: 100%" v-loading="loading">
        <el-table-column label="申诉人" width="140">
          <template #default="scope">
            <span class="display-name">{{ scope.row.displayName || scope.row.username }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="roleType" label="角色类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.roleType === 'USER' ? 'primary' : 'success'" size="small">
              {{ scope.row.roleType === 'USER' ? '用户' : '商家' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="banReason" label="封禁原因" min-width="150">
          <template #default="scope">
            <span class="ban-reason">{{ scope.row.banReason || '未填写' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="appealReason" label="申诉原因" min-width="200">
          <template #default="scope">
            <el-popover placement="top" :width="300" trigger="hover" :content="scope.row.appealReason">
              <template #reference>
                <span class="appeal-reason">{{ scope.row.appealReason }}</span>
              </template>
            </el-popover>
          </template>
        </el-table-column>
        <el-table-column label="联系方式" width="180">
          <template #default="scope">
            <div class="contact-info">
              <div v-if="scope.row.contactPhone">
                <span class="contact-label">📱</span>
                <span>{{ scope.row.contactPhone }}</span>
              </div>
              <div v-if="scope.row.contactEmail">
                <span class="contact-label">📧</span>
                <span>{{ scope.row.contactEmail }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <div v-if="scope.row.status === 'PENDING'" class="action-buttons">
              <el-button type="success" size="small" @click="handleApprove(scope.row)">通过</el-button>
              <el-button type="danger" size="small" @click="handleReject(scope.row)">拒绝</el-button>
            </div>
            <div v-else class="processed-info">
              <el-popover placement="left" :width="250" trigger="hover">
                <template #reference>
                  <el-button type="info" size="small" text>查看详情</el-button>
                </template>
                <div class="detail-popover">
                  <p><strong>处理状态：</strong>{{ getStatusText(scope.row.status) }}</p>
                  <p><strong>管理员回复：</strong>{{ scope.row.replyContent || '无' }}</p>
                  <p><strong>处理时间：</strong>{{ formatTime(scope.row.updateTime) }}</p>
                </div>
              </el-popover>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="rejectDialogVisible" title="拒绝申诉" width="500px">
      <el-form :model="rejectForm" label-width="100px">
        <el-form-item label="拒绝原因">
          <el-input
            v-model="rejectForm.replyContent"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { PageHeader } from '@/components/common'

const loading = ref(false)
const appealList = ref([])
const allAppealList = ref([])
const filterStatus = ref('')
const filterRoleType = ref('')
const rejectDialogVisible = ref(false)
const rejectForm = ref({
  id: null,
  replyContent: ''
})

const totalCount = computed(() => allAppealList.value.length)
const pendingCount = computed(() => allAppealList.value.filter(a => a.status === 'PENDING').length)
const approvedCount = computed(() => allAppealList.value.filter(a => a.status === 'APPROVED').length)
const rejectedCount = computed(() => allAppealList.value.filter(a => a.status === 'REJECTED').length)

const loadAllAppeals = () => {
  request.get('/api/appeal/admin/list').then(res => {
    if (res.code === '200') {
      allAppealList.value = res.data || []
    }
  }).catch(() => {})
}

const loadAppeals = () => {
  loading.value = true
  const params = new URLSearchParams()
  if (filterStatus.value) params.append('status', filterStatus.value)
  if (filterRoleType.value) params.append('roleType', filterRoleType.value)

  request.get(`/api/appeal/admin/list?${params.toString()}`).then(res => {
    if (res.code === '200') {
      appealList.value = res.data || []
    } else {
      ElMessage.error(res.msg || '加载失败')
    }
  }).catch(err => {
    ElMessage.error('网络错误')
  }).finally(() => {
    loading.value = false
  })
}

const handleStatCardClick = (status) => {
  filterStatus.value = status
  loadAppeals()
}

const resetFilters = () => {
  filterStatus.value = ''
  filterRoleType.value = ''
  loadAppeals()
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待处理',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝'
  }
  return map[status] || status
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const handleApprove = (row) => {
  ElMessageBox.confirm(
    `确定通过 ${row.displayName || row.username} 的申诉并解封账号吗？`,
    '确认通过',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(() => {
    request.put('/api/appeal/admin/review', {
      id: String(row.id),
      status: 'APPROVED',
      replyContent: '申诉审核通过'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功')
        loadAppeals()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    })
  })
}

const handleReject = (row) => {
  rejectForm.value.id = row.id
  rejectForm.value.replyContent = ''
  rejectDialogVisible.value = true
}

const confirmReject = () => {
  request.put('/api/appeal/admin/review', {
    id: String(rejectForm.value.id),
    status: 'REJECTED',
    replyContent: rejectForm.value.replyContent
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      rejectDialogVisible.value = false
      loadAppeals()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  })
}

onMounted(() => {
  loadAllAppeals()
  loadAppeals()
})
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
}

.saas-stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.saas-stat-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 2px solid transparent;
}

.saas-stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.saas-stat-card.active {
  border-color: #0F5C2E;
  background: #f0fdf4;
}

.saas-stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.saas-stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  line-height: 1.2;
}

.saas-stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 4px;
}

.saas-filter-bar {
  background: white;
  padding: 16px 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.saas-filter-row {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}

.saas-filter-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.saas-filter-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.table-container {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.ban-reason {
  color: #f56c6c;
  font-weight: 500;
}

.display-name {
  font-weight: 600;
  color: #154212;
}

.appeal-reason {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.contact-info {
  font-size: 13px;
  line-height: 1.6;
}

.contact-label {
  margin-right: 4px;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.processed-info {
  color: #909399;
}

.detail-popover p {
  margin: 8px 0;
  font-size: 13px;
  line-height: 1.6;
}

.detail-popover strong {
  color: #606266;
}
</style>