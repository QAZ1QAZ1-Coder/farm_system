<template>
  <div class="admin-page">
    <div class="page-container">
    <div class="admin-todo-center">
    <PageHeader title="平台待办中心" description="审核商家入驻、商品上架，处理用户申诉和系统预警">
      <template #actions>
        <div class="header-stats">
          <div class="stat-item">
            <span class="stat-number">{{ pendingCount }}</span>
            <span class="stat-label">待处理</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">{{ unreadCount }}</span>
            <span class="stat-label">未读</span>
          </div>
        </div>
      </template>
    </PageHeader>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-select v-model="filterType" placeholder="消息类型" clearable style="width: 160px" @change="handleFilter">
          <el-option label="全部" value="" />
          <el-option label="商家审核" value="MERCHANT_AUDIT" />
          <el-option label="商品审核" value="GOODS_AUDIT" />
          <el-option label="平台公告" value="NOTICE" />
          <el-option label="申诉中心" value="APPEAL" />
          <el-option label="系统通知" value="SYSTEM" />
          <el-option label="审核通知" value="AUDIT" />
        </el-select>

      <el-select v-model="filterStatus" placeholder="状态" clearable style="width: 120px" @change="handleFilter">
        <el-option label="全部" value="" />
        <el-option label="未读" value="0" />
        <el-option label="已读" value="1" />
      </el-select>

      <el-button type="primary" @click="batchMarkRead" :disabled="selectedIds.length === 0">
        批量标记已读 ({{ selectedIds.length }})
      </el-button>

      <el-button @click="markAllRead">全部标记已读</el-button>
    </div>

    <!-- 数据表格 -->
    <el-table
      :data="messages"
      stripe
      @selection-change="handleSelectionChange"
      v-loading="loading"
      style="width: 100%"
    >
      <el-table-column type="selection" width="50" />

      <el-table-column label="类型" width="120">
        <template #default="{ row }">
          <el-tag :type="getTypeTagType(row.type)" size="small" effect="plain">
            {{ getTypeDesc(row.type) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="标题" min-width="240">
        <template #default="{ row }">
          <div class="title-cell">
            <span v-if="row.isRead === 0" class="unread-indicator"></span>
            <span :class="{ 'font-bold': row.isRead === 0 }">{{ row.title }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="提交人" width="120">
        <template #default="{ row }">
          <span class="sender-text">{{ row.senderName || '系统' }}</span>
        </template>
      </el-table-column>

      <el-table-column label="时间" width="160">
        <template #default="{ row }">
          <span class="time-text">{{ formatFullTime(row.createTime) }}</span>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.isRead === 0 ? 'danger' : 'info'" size="small">
            {{ row.isRead === 0 ? '未读' : '已读' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="viewDetail(row)">查看</el-button>
          <el-button
            v-if="isAuditType(row.type) && row.isRead === 0"
            type="success"
            link
            size="small"
            @click="handleAudit(row)"
          >
            审核
          </el-button>
          <el-button type="danger" link size="small" @click="deleteMessage(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadMessages"
        @current-change="loadMessages"
      />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="detailData?.title" width="600px">
      <div class="detail-content">
        <div class="detail-meta">
          <el-tag :type="getTypeTagType(detailData?.type)">{{ getTypeDesc(detailData?.type) }}</el-tag>
          <span class="detail-time">{{ formatFullTime(detailData?.createTime) }}</span>
          <span v-if="detailData?.senderName" class="detail-sender">提交人：{{ detailData.senderName }}</span>
        </div>
        <div class="detail-body">{{ detailData?.content }}</div>
        <div v-if="detailData?.actionUrl" class="detail-action">
          <el-button type="primary" @click="goToAction(detailData)">前往处理</el-button>
        </div>
      </div>
    </el-dialog>
    </div>
    </div>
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
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const unreadCount = ref(0)
const filterType = ref('')
const filterStatus = ref('')
const selectedIds = ref([])
const detailVisible = ref(false)
const detailData = ref(null)

// 待处理数量
const pendingCount = computed(() => messages.value.filter(m => m.isRead === 0 && isAuditType(m.type)).length)

/**
 * 加载管理员消息列表
 */
const loadMessages = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (filterType.value) params.type = filterType.value
    if (filterStatus.value !== '') params.isRead = filterStatus.value

    const res = await request.get('/api/message/admin/list', { params })
    if (res.code === '200' && res.data) {
      messages.value = res.data.list || []
      total.value = res.data.total || 0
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
    const res = await request.get('/api/message/admin/unreadCount')
    if (res.code === '200') unreadCount.value = res.data || 0
  } catch (err) { 
    console.error('获取未读数失败:', err)
  }
}

const handleFilter = () => {
  pageNum.value = 1
  loadMessages()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(s => s.id)
}

/**
 * 批量标记已读
 */
const batchMarkRead = async () => {
  try {
    for (const id of selectedIds.value) {
      await request.put(`/api/message/admin/markRead/${id}`)
    }
    messages.value.forEach(m => {
      if (selectedIds.value.includes(m.id)) m.isRead = 1
    })
    unreadCount.value = Math.max(0, unreadCount.value - selectedIds.value.length)
    selectedIds.value = []
    window.dispatchEvent(new CustomEvent('unreadCountChanged', { detail: unreadCount.value }))
    ElMessage.success('批量标记已读成功')
  } catch (err) { console.error('批量标记已读失败:', err) }
}

const markAllRead = async () => {
  try {
    await request.put('/api/message/admin/markAllRead')
    messages.value.forEach(m => m.isRead = 1)
    unreadCount.value = 0
    window.dispatchEvent(new CustomEvent('unreadCountChanged', { detail: 0 }))
    ElMessage.success('已全部标记为已读')
  } catch (err) { console.error('标记已读失败:', err) }
}

/**
 * 查看详情
 */
const viewDetail = async (row) => {
  if (row.isRead === 0) {
    try {
      await request.put(`/api/message/admin/markRead/${row.id}`)
      row.isRead = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
      window.dispatchEvent(new CustomEvent('unreadCountChanged', { detail: unreadCount.value }))
    } catch (err) { console.error('标记已读失败:', err) }
  }
  detailData.value = row
  detailVisible.value = true
}

/**
 * 审核操作
 */
const handleAudit = (row) => {
  viewDetail(row)
  goToAction(row)
}

const goToAction = (row) => {
  detailVisible.value = false
  if (row.actionUrl) {
    // 兼容旧的错误 URL，重定向到正确的页面
    if (row.actionUrl.startsWith('/admin/withdrawal')) {
      router.push('/admin/financial')
    } else {
      router.push(row.actionUrl)
    }
  } else {
    const routeMap = {
      'MERCHANT_AUDIT': '/admin/merchant',
      'GOODS_AUDIT': '/admin/goods',
      'GOODS_MODIFY': '/admin/goods',
      'AUDIT': '/admin/goods',
      'NOTICE': '/admin/notice',
      'APPEAL': '/admin/appeal',
      'WITHDRAWAL': '/admin/financial'
    }
    const route = routeMap[row.type]
    if (route) router.push(route)
  }
}

const deleteMessage = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除这条消息吗？', '提示', { type: 'warning' })
    await request.delete(`/api/message/admin/delete/${row.id}`)
    messages.value = messages.value.filter(m => m.id !== row.id)
    total.value--
    if (row.isRead === 0) {
      unreadCount.value = Math.max(0, unreadCount.value - 1)
      window.dispatchEvent(new CustomEvent('unreadCountChanged', { detail: unreadCount.value }))
    }
    ElMessage.success('删除成功')
  } catch (err) { if (err !== 'cancel') console.error('删除失败:', err) }
}

const isAuditType = (type) => ['MERCHANT_AUDIT', 'GOODS_AUDIT', 'GOODS_MODIFY', 'APPEAL', 'AUDIT'].includes(type)

const getTypeDesc = (type) => {
  const map = {
    'MERCHANT_AUDIT': '商家审核', 'GOODS_AUDIT': '商品审核', 'GOODS_MODIFY': '商品审核',
    'NOTICE': '平台公告', 'APPEAL': '申诉中心', 'SYSTEM': '系统通知',
    'ORDER': '订单通知', 'AUDIT': '审核通知'
  }
  return map[type] || '通知'
}

const getTypeTagType = (type) => {
  const map = {
    'MERCHANT_AUDIT': 'success', 'GOODS_AUDIT': 'warning', 'GOODS_MODIFY': 'warning',
    'NOTICE_AUDIT': '', 'APPEAL': 'danger', 'SYSTEM': 'info'
  }
  return map[type] || 'info'
}

const formatFullTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  loadMessages()
  loadUnreadCount()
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

.admin-todo-center {
  background: var(--bg-page);
}

.header-stats { display: flex; gap: 20px; }
.stat-item { display: flex; flex-direction: column; align-items: center; padding: 12px 20px; background: var(--bg-card); border-radius: var(--radius-md); border: 1px solid var(--border-color); }
.stat-number { font-size: 24px; font-weight: 800; color: var(--color-primary); }
.stat-label { font-size: var(--font-size-xs); color: var(--color-text-muted); margin-top: 2px; }

.filter-bar { display: flex; gap: 12px; margin-bottom: 20px; align-items: center; flex-wrap: wrap; }

.title-cell { display: flex; align-items: center; gap: 6px; }
.unread-indicator { width: 6px; height: 6px; background-color: #154212; border-radius: 50%; flex-shrink: 0; }
.font-bold { font-weight: 700; }
.sender-text { font-size: 13px; color: #666; }
.time-text { font-size: 13px; color: #999; }

.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 20px; }

.detail-content { padding: 8px 0; }
.detail-meta { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.detail-time { font-size: 13px; color: #999; }
.detail-sender { font-size: 13px; color: #666; }
.detail-body { font-size: 15px; line-height: 1.8; color: #333; white-space: pre-wrap; }
.detail-action { margin-top: 20px; padding-top: 16px; border-top: 1px solid #f0f0f0; }
</style>
