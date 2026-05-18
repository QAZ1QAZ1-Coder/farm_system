﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
  <div class="admin-page">
    <div class="page-container">
      <PageHeader title="公告管理" description="审核商家发布的公告，通过后对用户可见。">
        <template #actions>
          <button class="saas-btn saas-btn-success" @click="handleAddActivity">
            <span class="material-symbols-outlined">campaign</span> 发布平台活动
          </button>
          <button class="saas-btn saas-btn-primary" @click="handleAddNotice">
            <span class="material-symbols-outlined">add</span> 发布平台公告
          </button>
        </template>
      </PageHeader>

      <section class="stats-tabs">
        <div :class="['stat-tab', { active: currentStatTab === 'all' }]" @click="switchTab('all', '')">
          <div class="stat-tab-icon" style="background: rgba(107,114,128,0.1); color: #6B7280;">
            <span class="material-symbols-outlined">campaign</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count">{{ totalCount }}</span>
            <span class="tab-label">全部公告</span>
          </div>
        </div>
        <div :class="['stat-tab', { active: currentStatTab === 'pending' }]" @click="switchTab('pending', 'pending')">
          <div class="stat-tab-icon" style="background: rgba(245,158,11,0.1); color: #D97706;">
            <span class="material-symbols-outlined">pending_actions</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count highlight-pending">{{ pendingCount }}</span>
            <span class="tab-label">待审核</span>
          </div>
        </div>
        <div :class="['stat-tab', { active: currentStatTab === 'published' }]" @click="switchTab('published', 'published')">
          <div class="stat-tab-icon" style="background: rgba(34,197,94,0.1); color: #22C55E;">
            <span class="material-symbols-outlined">check_circle</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count highlight-success">{{ publishedCount }}</span>
            <span class="tab-label">已发布</span>
          </div>
        </div>
        <div :class="['stat-tab', { active: currentStatTab === 'rejected' }]" @click="switchTab('rejected', 'rejected')">
          <div class="stat-tab-icon" style="background: rgba(239,68,68,0.1); color: #EF4444;">
            <span class="material-symbols-outlined">cancel</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count highlight-danger">{{ rejectedCount }}</span>
            <span class="tab-label">已拒绝</span>
          </div>
        </div>
      </section>

      <div class="saas-filter-bar">
        <div class="saas-filter-row">
          <div class="saas-filter-group">
            <span class="saas-filter-label">来源</span>
            <select v-model="sourceFilter" @change="loadNotices" class="saas-select">
              <option value="">全部来源</option>
              <option value="admin">平台公告</option>
              <option value="merchant">商家公告</option>
            </select>
          </div>
          <div class="saas-filter-group">
            <span class="saas-filter-label">状态</span>
            <select v-model="statusFilter" @change="loadNotices" class="saas-select">
              <option value="">全部状态</option>
              <option value="pending">待审核</option>
              <option value="published">已发布</option>
              <option value="rejected">已拒绝</option>
              <option value="draft">草稿</option>
            </select>
          </div>
          <div class="saas-filter-group" style="margin-left: auto;">
            <span class="saas-filter-label">搜索</span>
            <div class="search-wrapper">
              <span class="material-symbols-outlined search-icon">search</span>
              <input v-model="searchKeyword" @input="loadNotices" class="saas-input search-input" placeholder="搜索公告标题..." type="text" />
            </div>
          </div>
        </div>
      </div>

      <div class="saas-table-wrapper">
        <table class="saas-table">
          <thead>
            <tr>
              <th style="width: 40px;">#</th>
              <th>公告标题</th>
              <th style="width: 100px;">来源</th>
              <th style="width: 100px;">状态</th>
              <th style="width: 90px;">浏览量</th>
              <th style="width: 160px;">发布时间</th>
              <th style="width: 240px; text-align: right;">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="filteredList.length === 0">
              <td colspan="7">
                <div class="saas-empty">
                  <span class="material-symbols-outlined">inbox</span>
                  <p>暂无公告数据</p>
                </div>
              </td>
            </tr>
            <tr v-for="(item, index) in filteredList" :key="item.id">
              <td style="color: var(--color-text-muted);">{{ index + 1 }}</td>
              <td>
                <div class="notice-title-cell">
                  <div class="notice-thumb" v-if="item.image">
                    <img :src="item.image" :alt="item.title" />
                  </div>
                  <div class="notice-thumb placeholder" v-else>
                    <span class="material-symbols-outlined">article</span>
                  </div>
                  <div class="notice-title-info">
                    <span class="notice-title-text" @click="handleView(item)">{{ item.title }}</span>
                    <span class="notice-content-preview">{{ item.content }}</span>
                  </div>
                </div>
              </td>
              <td>
                <span :class="['saas-status', item.publisherType === 'admin' ? 'saas-status-info' : 'saas-status-default']">
                  <span class="status-dot"></span>
                  {{ item.publisherType === 'admin' ? '平台' : (item.shopName || '商家') }}
                </span>
              </td>
              <td>
                <span :class="['saas-status', getStatusClass(item)]">
                  <span class="status-dot"></span>
                  {{ getStatusText(item) }}
                </span>
              </td>
              <td style="font-weight: 600; color: var(--color-text-title);">{{ item.views || 0 }}</td>
              <td style="color: var(--color-text-secondary);">{{ item.time || '-' }}</td>
              <td>
                <div class="action-cell">
                  <button class="saas-action-btn saas-action-view" @click="handleView(item)">查看</button>
                  <template v-if="item.publisherType === 'admin'">
                    <button class="saas-action-btn saas-action-info" @click="handleEdit(item)">编辑</button>
                    <button v-if="item.status === 'published'" class="saas-action-btn saas-action-warning" @click="handleUnpublish(item)">下架</button>
                    <button v-else class="saas-action-btn saas-action-success" @click="handlePublish(item)">发布</button>
                  </template>
                  <template v-else>
                    <button v-if="item.status === 'pending' || item.status === 'PENDING_REVIEW'" class="saas-action-btn saas-action-success" @click="handleApprove(item)">通过</button>
                    <button v-if="item.status === 'pending' || item.status === 'PENDING_REVIEW'" class="saas-action-btn saas-action-danger" @click="handleReject(item)">拒绝</button>
                    <button v-if="item.status === 'rejected' || item.status === 'REJECTED'" class="saas-action-btn saas-action-info" @click="handleReReview(item)">重审</button>
                    <button v-if="item.status === 'published' || item.status === 'APPROVED'" class="saas-action-btn saas-action-warning" @click="handleUnpublish(item)">下架</button>
                    <button v-if="item.status === 'draft'" class="saas-action-btn saas-action-success" @click="handlePublishDirect(item)">发布</button>
                  </template>
                  <button class="saas-action-btn saas-action-danger" @click="handleDeleteNotice(item.id)">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
        <div class="saas-pagination" v-if="filteredList.length > 0">
          <span class="saas-pagination-info">共 {{ filteredList.length }} 条记录</span>
        </div>
      </div>

      <el-dialog v-model="viewDialogVisible" title="公告详情" width="560px" class="view-dialog">
        <div class="detail-body" v-if="viewItem">
          <div v-if="viewItem.image" class="detail-image">
            <img :src="viewItem.image" :alt="viewItem.title" />
          </div>
          <h3 class="detail-title">{{ viewItem.title }}</h3>
          <div class="detail-info">
            <div class="info-row">
              <label>发布者</label>
              <span>{{ viewItem.publisherType === 'admin' ? '平台管理员' : (viewItem.shopName || '商家') }}</span>
            </div>
            <div class="info-row">
              <label>状态</label>
              <span :class="['saas-status', getStatusClass(viewItem)]">
                <span class="status-dot"></span>
                {{ getStatusText(viewItem) }}
              </span>
            </div>
            <div class="info-row">
              <label>时间</label>
              <span>{{ viewItem.time || '-' }}</span>
            </div>
            <div class="info-row">
              <label>浏览量</label>
              <span>{{ viewItem.views || 0 }} 次</span>
            </div>
            <div class="info-row" v-if="viewItem.status === 'rejected' && viewItem.rejectReason">
              <label>拒绝原因</label>
              <span class="reject-reason">{{ viewItem.rejectReason }}</span>
            </div>
          </div>
          <div class="detail-content-box">
            <label>内容</label>
            <p>{{ viewItem.content }}</p>
          </div>
        </div>
      </el-dialog>

      <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布平台公告'" width="520px">
        <el-form :model="form" label-width="80px">
          <el-form-item label="标题">
            <el-input v-model="form.title" placeholder="请输入公告标题" />
          </el-form-item>
          <el-form-item label="封面图">
            <el-upload
              class="avatar-uploader"
              :action="baseUrl + '/api/files/upload'"
              :headers="{ Authorization: `Bearer ${getToken()}` }"
              :show-file-list="false"
              :on-success="handleImageSuccess"
              :before-upload="beforeImageUpload"
            >
              <img v-if="form.image" :src="form.image" class="avatar" />
              <div v-else class="avatar-uploader-icon"><span class="material-symbols-outlined">add_photo_alternate</span></div>
            </el-upload>
          </el-form-item>
          <el-form-item label="内容">
            <el-input v-model="form.content" type="textarea" rows="4" placeholder="请输入公告内容" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="publishNotice">发布</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="activityDialogVisible" title="发布平台活动" width="520px">
        <el-form :model="activityForm" label-width="80px">
          <el-form-item label="活动标题">
            <el-input v-model="activityForm.title" placeholder="请输入活动标题" maxlength="50" show-word-limit />
          </el-form-item>
          <el-form-item label="活动内容">
            <el-input v-model="activityForm.content" type="textarea" rows="4" placeholder="请输入活动内容，将发送给所有用户" maxlength="200" show-word-limit />
          </el-form-item>
          <el-form-item label="推送范围">
            <el-select v-model="activityForm.targetGroup" placeholder="选择推送范围" style="width: 100%">
              <el-option label="所有用户和商家" value="ALL" />
              <el-option label="仅普通用户" value="USER" />
              <el-option label="仅商家" value="MERCHANT" />
              <el-option label="仅会员用户" value="VIP" />
            </el-select>
          </el-form-item>
          <el-form-item label="跳转链接">
            <el-input v-model="activityForm.actionUrl" placeholder="可选，用户点击后跳转的页面路径，如：/buy" />
          </el-form-item>
          <el-form-item label="消息预览">
            <div class="message-preview">
              <div class="preview-header">
                <span class="preview-title">{{ activityForm.title || '活动标题' }}</span>
                <span class="preview-time">刚刚</span>
              </div>
              <div class="preview-content">{{ activityForm.content || '活动内容预览...' }}</div>
            </div>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="activityDialogVisible = false">取消</el-button>
          <el-button type="success" @click="publishActivity">发布活动</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { PageHeader } from '@/components/common'

const searchKeyword = ref('')
const baseUrl = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'
const sourceFilter = ref('')
const statusFilter = ref('')
const currentStatTab = ref('all')
const noticeList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const viewDialogVisible = ref(false)
const viewItem = ref(null)
const form = ref({ id: '', title: '', content: '', time: '', image: '', status: 'published', publisherType: 'admin' })
const activityDialogVisible = ref(false)
const activityForm = ref({ title: '', content: '', actionUrl: '/buy', targetGroup: 'ALL' })

const getToken = () => localStorage.getItem('token') || ''

const switchTab = (tab, status) => {
  currentStatTab.value = tab
  statusFilter.value = status
  loadNotices()
}

const filteredList = computed(() => {
  let list = noticeList.value
  if (sourceFilter.value) list = list.filter(i => i.publisherType === sourceFilter.value)
  if (statusFilter.value) {
    const statusMap = {
      'pending': ['pending', 'PENDING_REVIEW'],
      'published': ['published', 'APPROVED'],
      'rejected': ['rejected', 'REJECTED'],
      'draft': ['draft']
    }
    const validStatuses = statusMap[statusFilter.value] || [statusFilter.value]
    list = list.filter(i => validStatuses.includes(i.status))
  }
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    list = list.filter(i => (i.title || '').toLowerCase().includes(kw))
  }
  return list
})

const totalCount = computed(() => noticeList.value.length)
const pendingCount = computed(() => noticeList.value.filter(i => i.status === 'pending' || i.status === 'PENDING_REVIEW').length)
const publishedCount = computed(() => noticeList.value.filter(i => i.status === 'published' || i.status === 'APPROVED').length)
const rejectedCount = computed(() => noticeList.value.filter(i => i.status === 'rejected' || i.status === 'REJECTED').length)

const getStatusText = (item) => {
  const s = item.status || 'pending'
  const statusMap = {
    pending: '待审核',
    PENDING_REVIEW: '待审核',
    published: '已发布',
    APPROVED: '已发布',
    rejected: '已拒绝',
    REJECTED: '已拒绝',
    draft: '草稿'
  }
  return statusMap[s] || '待审核'
}

const getStatusClass = (item) => {
  const s = item.status || 'pending'
  const classMap = {
    pending: 'saas-status-warning',
    PENDING_REVIEW: 'saas-status-warning',
    published: 'saas-status-success',
    APPROVED: 'saas-status-success',
    rejected: 'saas-status-danger',
    REJECTED: 'saas-status-danger',
    draft: 'saas-status-default'
  }
  return classMap[s] || 'saas-status-warning'
}

const loadNotices = () => {
  request.get('/api/notice/selectAll').then(res => {
    if (res.code === '200' || res.code === 200) {
      noticeList.value = Array.isArray(res.data) ? res.data : []
    }
  }).catch(err => { console.error('加载失败:', err) })
}

const handleView = (item) => { viewItem.value = item; viewDialogVisible.value = true }

const handleEdit = (item) => {
  isEdit.value = true
  form.value = { id: item.id, title: item.title, content: item.content, time: item.time || '', image: item.image || '', status: item.status || 'published', publisherType: 'admin' }
  dialogVisible.value = true
}

const handlePublish = (item) => {
  ElMessageBox.confirm(`确认发布「${item.title}」？`, '发布公告', { type: 'info' }).then(() => {
    request.put('/api/notice/update', { id: item.id, status: 'published' }).then(res => {
      if (res.code === '200') { ElMessage.success('公告已发布'); loadNotices() }
    })
  }).catch(() => {})
}

const handleUnpublish = (item) => {
  ElMessageBox.confirm(`确认下架「${item.title}」？下架后将不再对用户可见。`, '下架公告', { type: 'warning' }).then(() => {
    request.put('/api/notice/update', { id: item.id, status: 'draft' }).then(res => {
      if (res.code === '200') { ElMessage.success('已下架'); loadNotices() }
    })
  }).catch(() => {})
}

const handlePublishDirect = (item) => {
  ElMessageBox.confirm(`确认直接发布商家公告「${item.title}」？`, '直接发布', { type: 'info' }).then(() => {
    request.put('/api/notice/update', { id: item.id, status: 'published' }).then(res => {
      if (res.code === '200') {
        if (item.merchantId) {
          request.post('/api/message/add', {
            title: '公告已发布',
            content: `您的公告「${item.title}」已被管理员直接发布，现已对用户可见。`,
            type: 'NOTICE_REVIEW',
            senderType: 'ADMIN',
            receiverId: item.merchantId,
            receiverType: 'MERCHANT',
            relatedId: item.id,
            isRead: 0
          }).catch(() => {})
        }
        ElMessage.success('已直接发布'); loadNotices()
      }
    })
  }).catch(() => {})
}

const handleReReview = (item) => {
  ElMessageBox.confirm(`确认将「${item.title}」重新设为待审核状态？`, '重新审核', { type: 'info' }).then(() => {
    request.put('/api/notice/update', { id: item.id, status: 'pending' }).then(res => {
      if (res.code === '200') { ElMessage.success('已重新提交审核'); loadNotices() }
    })
  }).catch(() => {})
}

const handleApprove = (item) => {
  ElMessageBox.confirm(`确认通过「${item.title}」的审核？通过后将对所有用户可见。`, '审核通过', { type: 'success' }).then(() => {
    request.put('/api/notice/update', { id: item.id, status: 'published' }).then(res => {
      if (res.code === '200') {
        if (item.publisherType === 'merchant' && item.merchantId) {
          request.post('/api/message/add', {
            title: '公告审核通过',
            content: `您发布的公告「${item.title}」已通过管理员审核，现已正式发布。`,
            type: 'NOTICE_REVIEW',
            senderType: 'ADMIN',
            receiverId: item.merchantId,
            receiverType: 'MERCHANT',
            relatedId: item.id,
            isRead: 0
          }).catch(() => {})
        }
        ElMessage.success('审核通过，公告已发布'); loadNotices()
      }
    })
  }).catch(() => {})
}

const handleReject = (item) => {
  ElMessageBox.prompt('请输入拒绝原因（将通知商家）', '拒绝公告', { type: 'warning', inputPlaceholder: '请输入拒绝原因...', inputValidator: (v) => (!v || !v.trim() ? '拒绝原因不能为空' : true) }).then(({ value }) => {
    request.put('/api/notice/update', { id: item.id, status: 'rejected', rejectReason: value }).then(res => {
      if (res.code === '200') {
        if (item.publisherType === 'merchant' && item.merchantId) {
          request.post('/api/message/add', {
            title: '公告审核未通过',
            content: `您发布的公告「${item.title}」未通过管理员审核。原因：${value}，请修改后重新提交。`,
            type: 'NOTICE_REVIEW',
            senderType: 'ADMIN',
            receiverId: item.merchantId,
            receiverType: 'MERCHANT',
            relatedId: item.id,
            isRead: 0
          }).catch(() => {})
        }
        ElMessage.success('已拒绝该公告'); loadNotices()
      }
    })
  }).catch(() => {})
}

const handleDeleteNotice = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该公告？', '删除确认', { type: 'warning' })
    const res = await request.delete(`/api/notice/delete/${id}`)
    if (res.code === '200') { ElMessage.success('删除成功'); loadNotices() }
  } catch {}
}

const handleAddNotice = () => {
  isEdit.value = false
  form.value = { id: '', title: '', content: '', time: '', image: '', status: 'published', publisherType: 'admin' }
  dialogVisible.value = true
}

const handleImageSuccess = (res) => {
  if (res.code === '200' && res.data) { form.value.image = res.data; ElMessage.success('图片上传成功') }
}

const beforeImageUpload = (file) => {
  const ok = ['image/jpeg','image/png','image/gif','image/webp'].includes(file.type) && file.size / 1024 / 1024 < 10
  if (!ok) ElMessage.error('仅支持图片，不超过10MB')
  return ok
}

const publishNotice = () => {
  if (!form.value.title || !form.value.content) { ElMessage.warning('请填写完整信息'); return }
  const now = new Date()
  form.value.time = `${now.getFullYear()}-${String(now.getMonth()+1).padStart(2,'0')}-${String(now.getDate()).padStart(2,'0')}`
  form.value.status = 'published'
  const url = isEdit.value ? '/api/notice/update' : '/api/notice/add'
  const method = isEdit.value ? 'put' : 'post'
  const data = isEdit.value ? { ...form.value, id: form.value.id } : form.value
  request[method](url, data).then(res => {
    if (res.code === '200') { ElMessage.success(isEdit.value ? '编辑成功' : '发布成功'); dialogVisible.value = false; loadNotices() }
  })
}

const handleAddActivity = () => {
  activityForm.value = { title: '', content: '', actionUrl: '/buy', targetGroup: 'ALL' }
  activityDialogVisible.value = true
}

const publishActivity = () => {
  if (!activityForm.value.title || !activityForm.value.content) {
    ElMessage.warning('请填写活动标题和内容')
    return
  }
  request.post('/api/message/admin/activity', activityForm.value).then(res => {
    if (res.code === '200') {
      ElMessage.success('平台活动已发送给所有用户')
      activityDialogVisible.value = false
    } else {
      ElMessage.error(res.msg || '发送失败')
    }
  }).catch(err => {
    console.error('发送活动失败:', err)
    ElMessage.error('发送失败，请重试')
  })
}

onMounted(() => loadNotices())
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

.stats-tabs {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
}

.stat-tab {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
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
  box-shadow: 0 0 0 1px var(--color-primary), var(--shadow-md);
}

.stat-tab-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-tab-icon .material-symbols-outlined {
  font-size: 22px;
}

.stat-tab-info {
  display: flex;
  flex-direction: column;
}

.tab-count {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  color: var(--color-text-title);
  line-height: 1.2;
}

.tab-label {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.highlight-pending { color: #D97706 !important; }
.highlight-success { color: #059669 !important; }
.highlight-danger { color: #DC2626 !important; }

.search-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.search-wrapper .search-icon {
  position: absolute;
  left: 12px;
  color: var(--color-text-muted);
  font-size: 18px;
  pointer-events: none;
}

.search-input {
  padding-left: 40px !important;
  width: 260px;
}

.notice-title-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.notice-thumb {
  width: 48px;
  height: 36px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  flex-shrink: 0;
}

.notice-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.notice-thumb.placeholder {
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
}

.notice-thumb.placeholder .material-symbols-outlined {
  font-size: 18px;
  color: var(--color-text-muted);
}

.notice-title-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.notice-title-text {
  font-weight: 600;
  color: var(--color-text-title);
  cursor: pointer;
  transition: color 0.15s;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 300px;
}

.notice-title-text:hover {
  color: var(--color-primary);
}

.notice-content-preview {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 300px;
  margin-top: 2px;
}

.action-cell {
  display: flex;
  justify-content: flex-end;
  gap: 4px;
  flex-wrap: nowrap;
}

.action-cell .saas-action-btn {
  padding: 4px 10px;
  font-size: 12px;
}

.detail-body {
  padding: 8px 0;
}

.detail-image {
  margin-bottom: var(--spacing-md);
  border-radius: var(--radius-md);
  overflow: hidden;
}

.detail-image img {
  width: 100%;
  max-height: 240px;
  object-fit: cover;
}

.detail-title {
  font-size: var(--font-size-xl);
  font-weight: 700;
  color: var(--color-text-title);
  margin: 0 0 var(--spacing-md);
}

.detail-info {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-md);
  background: var(--bg-page);
  border-radius: var(--radius-md);
}

.info-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.info-row label {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
  min-width: 70px;
  flex-shrink: 0;
}

.info-row span {
  font-size: var(--font-size-sm);
  color: var(--color-text-body);
}

.reject-reason {
  color: var(--color-danger) !important;
  font-weight: 500;
}

.detail-content-box {
  padding: var(--spacing-md);
  background: var(--bg-page);
  border-radius: var(--radius-md);
}

.detail-content-box label {
  display: block;
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
  margin-bottom: var(--spacing-sm);
  font-weight: 500;
}

.detail-content-box p {
  font-size: var(--font-size-sm);
  color: var(--color-text-body);
  line-height: 1.6;
  margin: 0;
}

.avatar-uploader-icon {
  width: 100px;
  height: 100px;
  border: 2px dashed var(--border-color-light);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.2s;
}

.avatar-uploader-icon:hover {
  border-color: var(--color-primary);
}

.avatar-uploader-icon .material-symbols-outlined {
  font-size: 28px;
  color: var(--color-text-muted);
}

.avatar {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: var(--radius-md);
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
    width: 100%;
  }
}

.message-preview {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  padding: var(--spacing-md);
  width: 100%;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-sm);
}

.preview-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-title);
}

.preview-time {
  font-size: 12px;
  color: var(--color-text-muted);
}

.preview-content {
  font-size: 13px;
  color: var(--color-text-secondary);
  line-height: 1.6;
}
</style>
