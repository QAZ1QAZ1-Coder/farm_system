<template>
  <div class="admin-page">
    <div class="page-container">
    <div class="admin-user-container">
    <PageHeader title="用户管理" description="管理系统内所有注册用户，包括普通消费者、农业专家等，确保平台用户生态的健康运行。">
      <template #actions>
        <div class="search-wrapper">
          <span class="material-symbols-outlined search-icon">search</span>
          <input v-model="filter.search" @input="handleSearch" class="search-input" placeholder="搜索姓名、手机号或用户名" type="text" />
        </div>
      </template>
    </PageHeader>

    <!-- 统计卡片 (与申诉管理一致) -->
    <div class="saas-stats-grid">
      <div class="saas-stat-card" @click="filter.status = ''; currentPage = 1; loadUsers()" :class="{ 'active': filter.status === '' }">
        <div class="saas-stat-icon" style="background: rgba(107,114,128,0.1); color: #6B7280;">
          <span class="material-symbols-outlined">groups</span>
        </div>
        <div class="saas-stat-info">
          <div class="saas-stat-value">{{ stats.total }}</div>
          <div class="saas-stat-label">全部用户</div>
        </div>
      </div>
      <div class="saas-stat-card" @click="filter.status = 'active'; currentPage = 1; loadUsers()" :class="{ 'active': filter.status === 'active' }">
        <div class="saas-stat-icon" style="background: rgba(34,197,94,0.1); color: #22C55E;">
          <span class="material-symbols-outlined">person_check</span>
        </div>
        <div class="saas-stat-info">
          <div class="saas-stat-value">{{ stats.active }}</div>
          <div class="saas-stat-label">活跃</div>
        </div>
      </div>
      <div class="saas-stat-card" @click="filter.status = 'inactive'; currentPage = 1; loadUsers()" :class="{ 'active': filter.status === 'inactive' }">
        <div class="saas-stat-icon" style="background: rgba(245,158,11,0.1); color: #D97706;">
          <span class="material-symbols-outlined">person_off</span>
        </div>
        <div class="saas-stat-info">
          <div class="saas-stat-value">{{ stats.inactive }}</div>
          <div class="saas-stat-label">不活跃</div>
        </div>
      </div>
      <div class="saas-stat-card" @click="filter.status = 'banned'; currentPage = 1; loadUsers()" :class="{ 'active': filter.status === 'banned' }">
        <div class="saas-stat-icon" style="background: rgba(239,68,68,0.1); color: #EF4444;">
          <span class="material-symbols-outlined">block</span>
        </div>
        <div class="saas-stat-info">
          <div class="saas-stat-value">{{ stats.banned }}</div>
          <div class="saas-stat-label">已封禁</div>
        </div>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <div class="filter-item">
          <label>注册方式</label>
          <select v-model="filter.loginType" @change="currentPage = 1; loadUsers()" class="filter-select">
            <option value="">全部方式</option>
            <option value="phone">手机号注册</option>
            <option value="password">账户密码注册</option>
            <option value="wechat">微信注册</option>
          </select>
        </div>
        <button v-if="filter.search || filter.loginType || filter.status" class="reset-btn" @click="resetFilter"><span class="material-symbols-outlined">refresh</span> 重置</button>
      </div>
    </div>

    <!-- User List Table -->
    <section class="table-container">
      <div class="table-header">
        <h3 class="table-title">用户列表</h3>
      </div>
      <div class="table-wrapper">
        <table class="user-table">
          <thead>
            <tr>
              <th>用户信息</th>
              <th>注册日期</th>
              <th>最后登录</th>
              <th class="text-right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id">
              <td>
                <div class="user-info">
                  <div class="user-avatar">
                    <img v-if="user.avatar" :src="getImageUrl(user.avatar)" :alt="user.name || user.username" class="avatar-image" @error="(e) => { e.target.style.display = 'none'; e.target.nextElementSibling.style.display = 'flex'; }" />
                    <div :class="['avatar-placeholder', getAvatarClass(user.name || user.username)]" :style="{ display: !user.avatar ? 'flex' : '' }">{{ getAvatarText(user.name || user.username) }}</div>
                  </div>
                  <div class="user-details">
                    <div class="user-name-row">
                      <span class="user-name">{{ user.name || user.username || '未知用户' }}</span>
                      <span :class="['role-badge', getRoleClass(user.role)]">{{ getRoleText(user.role) }}</span>
                    </div>
                    <div class="user-phone">{{ user.phone || '未绑定手机号' }}</div>
                    <div class="user-status-row">
                      <span :class="['status-badge', getStatusClass(user)]">
                        <span :class="['status-dot', getDotClass(user)]"></span>
                        {{ getStatusText(user) }}
                      </span>
                      <span v-if="user.isDisabled && user.banReason" class="ban-reason" @click="showBanReason(user.banReason)">
                        查看原因
                      </span>
                    </div>
                  </div>
                </div>
              </td>
              <td>{{ formatDate(user.createdAt || user.createTime) }}</td>
              <td>{{ formatLastLogin(user.lastLoginTime) }}</td>
              <td class="text-right">
                <div class="action-buttons">
                  <button class="action-link primary" @click="viewUserDetail(user)">详情</button>
                  <button v-if="!user.isDisabled" class="action-link error" @click="toggleUserStatus(user)">禁用</button>
                  <button v-if="user.isDisabled" class="action-link success" @click="toggleUserStatus(user)">解封</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Pagination -->
      <div class="pagination-area">
        <span class="pagination-info">共 {{ totalUsers }} 条记录</span>
        <div class="pagination-controls">
          <button class="page-btn" @click="prevPage" :disabled="currentPage === 1">
            <span class="material-symbols-outlined">chevron_left</span>
          </button>
          <button v-for="i in displayPages" :key="i" class="page-btn" :class="{ active: currentPage === i }" @click="goToPage(i)">{{ i }}</button>
          <button class="page-btn" @click="nextPage" :disabled="currentPage === totalPages">
            <span class="material-symbols-outlined">chevron_right</span>
          </button>
        </div>
      </div>
    </section>

    <!-- 用户详情弹窗 -->
    <div v-if="detailDialogVisible" class="dialog-overlay" @click.self="closeDetailDialog">
      <div class="detail-dialog">
        <div class="dialog-header">
          <h3 class="dialog-title">用户详情</h3>
          <button class="dialog-close" @click="closeDetailDialog">
            <span class="material-symbols-outlined">close</span>
          </button>
        </div>
        <div class="dialog-body user-detail-body">
          <!-- 用户头像区域 -->
          <div class="user-avatar-section">
            <div :class="['avatar-large', getAvatarClass(currentUser)]">
              <span class="avatar-initial">{{ (currentUser.name || currentUser.username || '用户').charAt(0).toUpperCase() }}</span>
            </div>
            <div class="user-name-row">
              <span class="user-fullname">{{ currentUser.name || currentUser.username }}</span>
              <span :class="['status-tag', currentUser.isDisabled ? 'status-banned' : 'status-active']">
                {{ currentUser.isDisabled ? '已禁用' : '正常' }}
              </span>
            </div>
            <span class="user-role">{{ getRoleText(currentUser.role) }}</span>
          </div>
          
          <!-- 用户信息表格 -->
          <div class="user-info-grid">
            <div class="info-item">
              <span class="info-label">用户ID</span>
              <span class="info-value">{{ currentUser.id }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">用户名</span>
              <span class="info-value">{{ currentUser.username || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">姓名</span>
              <span class="info-value">{{ currentUser.name || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">手机号</span>
              <span class="info-value">{{ currentUser.phone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">邮箱</span>
              <span class="info-value">{{ currentUser.email || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">登录方式</span>
              <span class="info-value">{{ getLoginTypeText(currentUser.loginType) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">注册时间</span>
              <span class="info-value">{{ formatDate(currentUser.createdAt || currentUser.createTime) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">最后登录</span>
              <span class="info-value">{{ formatLastLogin(currentUser.lastLoginTime) }}</span>
            </div>
          </div>

          <!-- 封禁原因（如果有） -->
          <div v-if="currentUser.isDisabled && currentUser.banReason" class="ban-reason-section">
            <div class="reason-header">
              <span class="material-symbols-outlined">warning</span>
              <span class="reason-title">封禁原因</span>
            </div>
            <p class="reason-content">{{ currentUser.banReason }}</p>
          </div>
        </div>
        <div class="dialog-footer">
          <button v-if="!currentUser.isDisabled" class="dialog-btn cancel" @click="handleDisableFromDetail">禁用用户</button>
          <button v-if="currentUser.isDisabled" class="dialog-btn confirm" @click="handleUnbanFromDetail">解封用户</button>
          <button class="dialog-btn confirm" @click="closeDetailDialog">关闭</button>
        </div>
      </div>
    </div>

    <!-- Ban Reason Dialog -->
    <div v-if="banReasonDialogVisible" class="dialog-overlay" @click.self="closeBanReasonDialog">
      <div class="dialog-content">
        <div class="dialog-header">
          <h3>封禁原因</h3>
          <button class="dialog-close" @click="closeBanReasonDialog">
            <span class="material-symbols-outlined">close</span>
          </button>
        </div>
        <div class="dialog-body">
          <p class="ban-reason-text">{{ currentBanReason }}</p>
        </div>
        <div class="dialog-footer">
          <button class="dialog-btn confirm" @click="closeBanReasonDialog">关闭</button>
        </div>
      </div>
    </div>

    <!-- 禁用用户弹窗 -->
    <div v-if="disableDialogVisible" class="disable-dialog-overlay" @click="closeDisableDialog">
      <div class="disable-dialog" @click.stop>
        <div class="dialog-header">
          <h3 class="dialog-title">禁用用户</h3>
          <button class="dialog-close" @click="closeDisableDialog">
            <span class="material-symbols-outlined">close</span>
          </button>
        </div>
        <div class="dialog-body">
          <p class="disable-warning">禁用后该用户将无法登录系统，请谨慎操作！</p>
          <label class="disable-label">禁用原因（必填）</label>
          <textarea v-model="disableReasonText" class="disable-textarea" placeholder="请输入禁用原因，如：违规操作、恶意行为等..." rows="4"></textarea>
        </div>
        <div class="dialog-footer">
          <button class="dialog-btn cancel" @click="closeDisableDialog">取消</button>
          <button class="dialog-btn confirm-error" @click="confirmDisableUser">确认禁用</button>
        </div>
      </div>
    </div>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { PageHeader } from '@/components/common'

const users = ref([])
const totalUsers = ref(0)
const currentPage = ref(1)
const itemsPerPage = ref(10)
const banReasonDialogVisible = ref(false)
const currentBanReason = ref('')
const disableDialogVisible = ref(false)
const disableReasonText = ref('')
const userToDisable = ref(null)
const detailDialogVisible = ref(false)
const currentUser = ref({})

const filter = ref({
  search: '',
  loginType: '',
  status: ''
})

const stats = ref({
  total: 0,
  active: 0,
  inactive: 0,
  banned: 0
})

const totalPages = computed(() => Math.ceil(totalUsers.value / itemsPerPage.value))
const displayPages = computed(() => {
  const pages = []
  const total = totalPages.value
  const current = currentPage.value
  
  if (total <= 5) {
    for (let i = 1; i <= total; i++) pages.push(i)
  } else {
    if (current <= 3) {
      pages.push(1, 2, 3, 4, '...', total)
    } else if (current >= total - 2) {
      pages.push(1, '...', total - 3, total - 2, total - 1, total)
    } else {
      pages.push(1, '...', current - 1, current, current + 1, '...', total)
    }
  }
  return pages
})

const loadStats = async () => {
  try {
    const response = await request.get('/api/user/selectAll', { params: { pageSize: 99999 } })
    if (response.code === 200 || response.code === '200') {
      const allUsers = response.data || []
      stats.value.total = allUsers.length
      stats.value.active = allUsers.filter(u => !u.isDisabled && isUserActive(u)).length
      stats.value.inactive = allUsers.filter(u => !u.isDisabled && !isUserActive(u)).length
      stats.value.banned = allUsers.filter(u => u.isDisabled).length
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const loadUsers = async () => {
  try {
    let userList = []

    // 如果是按状态筛选（活跃/不活跃），需要获取全部数据再过滤
    if (filter.value.status === 'active' || filter.value.status === 'inactive') {
      const response = await request.get('/api/user/selectAll', { params: { pageSize: 99999 } })
      if (response.code === 200 || response.code === '200') {
        const allUsers = response.data || []
        if (filter.value.status === 'active') {
          userList = allUsers.filter(user => !user.isDisabled && isUserActive(user))
        } else if (filter.value.status === 'inactive') {
          userList = allUsers.filter(user => !user.isDisabled && !isUserActive(user))
        }

        // 应用搜索和注册方式筛选
        if (filter.value.search.trim()) {
          const keyword = filter.value.search.trim().toLowerCase()
          userList = userList.filter(user =>
            (user.name && user.name.toLowerCase().includes(keyword)) ||
            (user.phone && user.phone.includes(keyword)) ||
            (user.username && user.username.toLowerCase().includes(keyword))
          )
        }
        if (filter.value.loginType) {
          userList = userList.filter(user => user.loginType === filter.value.loginType)
        }

        // 手动分页
        const start = (currentPage.value - 1) * itemsPerPage.value
        const end = start + itemsPerPage.value
        users.value = userList.slice(start, end)
        totalUsers.value = userList.length
      }
    } else {
      // 其他情况使用分页接口
      const params = {
        pageNum: currentPage.value,
        pageSize: itemsPerPage.value
      }

      if (filter.value.search.trim()) {
        params.search = filter.value.search.trim()
      }
      if (filter.value.loginType) {
        params.loginType = filter.value.loginType
      }
      if (filter.value.status === 'banned') {
        params.isDisabled = true
      }

      const response = await request.get('/api/user/selectPage', { params })

      if (response.code === 200 || response.code === '200') {
        const data = response.data
        users.value = data.list || data.records || []
        totalUsers.value = data.total || users.value.length
      }
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadUsers()
}

const resetFilter = () => {
  filter.value = {
    search: '',
    loginType: '',
    status: ''
  }
  currentPage.value = 1
  loadUsers()
}

const prevPage = () => {
  if (currentPage.value > 1) {
    currentPage.value--
    loadUsers()
  }
}

const nextPage = () => {
  if (currentPage.value < totalPages.value) {
    currentPage.value++
    loadUsers()
  }
}

const goToPage = (page) => {
  if (typeof page === 'number' && page !== currentPage.value) {
    currentPage.value = page
    loadUsers()
  }
}

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${url}`
  if (url.startsWith('/api/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}${url}`
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${url}`
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  
  try {
    const date = new Date(dateStr)
    if (isNaN(date.getTime())) return dateStr
    
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    
    return `${year}-${month}-${day}`
  } catch (e) {
    return dateStr || '-'
  }
}

const formatLastLogin = (dateStr) => {
  if (!dateStr) return '从未登录'
  
  try {
    const date = new Date(dateStr)
    if (isNaN(date.getTime())) return '从未登录'
    
    const now = new Date()
    const diffMs = now - date
    const diffMins = Math.floor(diffMs / 60000)
    const diffHours = Math.floor(diffMs / 3600000)
    const diffDays = Math.floor(diffMs / 86400000)
    
    if (diffMins < 1) return '刚刚'
    if (diffMins < 60) return `${diffMins}分钟前`
    if (diffHours < 24) return `${diffHours}小时前`
    if (diffDays < 7) return `${diffDays}天前`
    
    return formatDate(dateStr)
  } catch (e) {
    return '从未登录'
  }
}

const getRoleClass = (role) => {
  const roleMap = {
    'USER': 'role-user',
    'ADMIN': 'role-admin',
    'MERCHANT': 'role-merchant'
  }
  return roleMap[role] || 'role-user'
}

const getRoleText = (role) => {
  const roleMap = {
    'USER': '普通用户',
    'ADMIN': '管理员',
    'MERCHANT': '商家'
  }
  return roleMap[role] || '普通用户'
}

const isUserActive = (user) => {
  if (!user.lastLoginTime) return false
  const lastLogin = new Date(user.lastLoginTime)
  if (isNaN(lastLogin.getTime())) return false
  const now = new Date()
  const diffDays = (now - lastLogin) / (1000 * 60 * 60 * 24)
  return diffDays <= 7
}

const getStatusClass = (user) => {
  if (user.isDisabled) return 'status-banned'
  return isUserActive(user) ? 'status-active' : 'status-inactive'
}

const getStatusText = (user) => {
  if (user.isDisabled) return '已封禁'
  return isUserActive(user) ? '活跃' : '不活跃'
}

const getDotClass = (user) => {
  if (user.isDisabled) return 'dot-banned'
  return isUserActive(user) ? 'dot-active' : 'dot-inactive'
}

const getAvatarClass = (userOrName) => {
  // 兼容字符串和对象两种调用方式
  const name = typeof userOrName === 'object' 
    ? (userOrName.name || userOrName.username || '用户')
    : (userOrName || '用户')
  const colors = ['avatar-blue', 'avatar-green', 'avatar-purple', 'avatar-orange', 'avatar-pink', 'avatar-gray']
  const index = name.charCodeAt(0) % colors.length
  return colors[index]
}

const getAvatarText = (name) => {
  if (!name) return '?'
  return name.charAt(0).toUpperCase()
}

const viewUserDetail = (user) => {
  currentUser.value = user
  detailDialogVisible.value = true
}

const closeDetailDialog = () => {
  detailDialogVisible.value = false
  currentUser.value = {}
}

const handleDisableFromDetail = () => {
  closeDetailDialog()
  userToDisable.value = currentUser.value
  disableReasonText.value = ''
  disableDialogVisible.value = true
}

const handleUnbanFromDetail = async () => {
  const confirmText = `确定要解封用户「${currentUser.value.name || currentUser.value.username}」吗？解封后该用户将恢复正常使用。`
  
  try {
    await ElMessageBox.confirm(confirmText, '解封用户', {
      type: 'success',
      confirmButtonText: '确认解封',
      cancelButtonText: '取消'
    })

    const response = await request.put(`/api/user/update`, {
      id: currentUser.value.id,
      isDisabled: false,
      banReason: null
    })

    if (response.code === 200 || response.code === '200') {
      ElMessage.success('用户已解封')
      closeDetailDialog()
      loadUsers()
      loadStats()
    } else {
      ElMessage.error(response.msg || '解封失败')
    }
  } catch (error) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('解封用户失败:', error)
      ElMessage.error('解封失败')
    }
  }
}

const getLoginTypeText = (type) => {
  const types = {
    'password': '账号密码',
    'wechat': '微信登录',
    'phone': '手机号登录'
  }
  return types[type] || type || '-'
}

const toggleUserStatus = async (user) => {
  if (user.isDisabled) {
    // 解封操作，直接确认
    const confirmText = `确定要解封用户「${user.name || user.username}」吗？解封后该用户将恢复正常使用。`
    
    try {
      await ElMessageBox.confirm(confirmText, '解封用户', {
        type: 'success',
        confirmButtonText: '确认解封',
        cancelButtonText: '取消'
      })

      const response = await request.put(`/api/user/update`, {
        id: user.id,
        isDisabled: false,
        banReason: null
      })

      if (response.code === 200 || response.code === '200') {
        ElMessage.success('用户已解封')
        loadUsers()
        loadStats()
      } else {
        ElMessage.error(response.msg || '解封失败')
      }
    } catch (error) {
      if (error !== 'cancel' && error?.message !== 'cancel') {
        console.error('解封用户失败:', error)
        ElMessage.error('解封失败')
      }
    }
  } else {
    // 禁用操作，显示弹窗输入原因
    userToDisable.value = user
    disableReasonText.value = ''
    disableDialogVisible.value = true
  }
}

const openDisableDialog = (user) => {
  userToDisable.value = user
  disableReasonText.value = ''
  disableDialogVisible.value = true
}

const closeDisableDialog = () => {
  disableDialogVisible.value = false
  disableReasonText.value = ''
  userToDisable.value = null
}

const confirmDisableUser = async () => {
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
    
    const response = await request.put(`/api/user/update`, {
      id: userToDisable.value.id,
      isDisabled: true,
      banReason: disableReasonText.value.trim()
    })

    if (response.code === 200 || response.code === '200') {
      ElMessage.success('✅ 已成功禁用该用户，用户将无法登录系统')
      closeDisableDialog()
      loadUsers()
      loadStats()
    } else {
      ElMessage.error(response.msg || '禁用操作失败')
    }
  } catch (error) {
    console.error('禁用用户失败:', error)
    ElMessage.error('禁用失败')
  }
}

const showBanReason = (reason) => {
  currentBanReason.value = reason || '未提供原因'
  banReasonDialogVisible.value = true
}

const closeBanReasonDialog = () => {
  banReasonDialogVisible.value = false
  currentBanReason.value = ''
}

onMounted(() => {
  loadStats()
  loadUsers()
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

.admin-user-container { background: var(--bg-page); }

.search-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 14px;
  color: #9ca3af;
  font-size: 19px;
  pointer-events: none;
}

.search-input {
  padding: 10px 16px 10px 44px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  font-size: 14px;
  width: 280px;
  outline: none;
  transition: all 0.2s;
}

.search-input:focus {
  border-color: #154212;
  box-shadow: 0 0 0 3px rgba(21, 66, 18, 0.08);
}

/* 统计卡片 (与申诉管理一致) */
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

/* 筛选栏 */
.filter-bar {
  display: flex;
  align-items: center;
  background: white;
  border-radius: 12px;
  padding: 14px 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(21, 66, 18, 0.06);
}
.filter-left {
  display: flex;
  gap: 10px;
  align-items: flex-end;
}
.filter-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.filter-item label {
  font-size: 11px;
  color: #9ca3af;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}
.filter-select {
  padding: 8px 14px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 13px;
  background: white;
  min-width: 150px;
  cursor: pointer;
  outline: none;
  transition: all 0.2s;
}
.filter-select:focus { border-color: #154212; box-shadow: 0 0 0 3px rgba(21, 66, 18, 0.08); }
.reset-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 14px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: white;
  color: #6b7280;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}
.reset-btn:hover { border-color: #154212; color: #154212; background: #f8faf8; }

/* 表格容器 */
.table-container {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(21, 66, 18, 0.06);
}
.table-header {
  margin-bottom: 16px;
}
.table-title {
  font-size: 16px;
  font-weight: 700;
  color: #154212;
  margin: 0;
}
.table-wrapper {
  overflow-x: auto;
  border-radius: 8px;
  border: 1px solid #f3f4f6;
}
.user-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}
.user-table thead { background: linear-gradient(135deg, #f8faf8, #f0f4f0); }
.user-table th {
  padding: 12px 14px;
  text-align: left;
  font-weight: 700;
  color: #374151;
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border-bottom: 2px solid #e5e7eb;
}
.user-table td {
  padding: 14px;
  border-bottom: 1px solid #f3f4f6;
  vertical-align: middle;
}
.user-table tbody tr:hover { background-color: #fafbfd; }
.user-table tbody tr:last-child td { border-bottom: none; }
.text-right { text-align: right; }

/* 用户信息 */
.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user-avatar {
  flex-shrink: 0;
  position: relative;
}
.avatar-image {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e5e7eb;
}
.avatar-placeholder {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: none;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 15px;
  color: white;
}
.avatar-blue { background: linear-gradient(135deg, #3b82f6, #2563eb); }
.avatar-green { background: linear-gradient(135deg, #10b981, #059669); }
.avatar-purple { background: linear-gradient(135deg, #8b5cf6, #7c3aed); }
.avatar-orange { background: linear-gradient(135deg, #f59e0b, #d97706); }
.avatar-pink { background: linear-gradient(135deg, #ec4899, #db2777); }
.avatar-gray { background: linear-gradient(135deg, #9ca3af, #6b7280); }
.user-details { flex: 1; min-width: 0; }
.user-name { font-weight: 600; color: #1f2937; font-size: 13px; margin-bottom: 2px; }
.user-name-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 2px;
}
.user-name-row .user-name {
  margin-bottom: 0;
}
.user-status-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
}
.user-phone { font-size: 11px; color: #9ca3af; }

/* 角色和状态标签 */
.role-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.3px;
}
.role-user { background: linear-gradient(135deg, #dbeafe, #bfdbfe); color: #1d4ed8; }
.role-admin { background: linear-gradient(135deg, #ede9fe, #ddd6fe); color: #7c3aed; }
.role-merchant { background: linear-gradient(135deg, #fef3c7, #fde68a); color: #b45309; }

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 10px;
  font-weight: 700;
}
.status-active { background: linear-gradient(135deg, #d1fae5, #a7f3d0); color: #059669; }
.status-inactive { background: linear-gradient(135deg, #fef3c7, #fde68a); color: #b45309; }
.status-banned { background: linear-gradient(135deg, #fee2e2, #fecaca); color: #dc2626; }
.status-dot { width: 5px; height: 5px; border-radius: 50%; display: inline-block; }
.dot-active { background-color: #059669; animation: pulse 2s infinite; }
.dot-inactive { background-color: #b45309; }
.dot-banned { background-color: #dc2626; }
@keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.5; } }

.ban-reason {
  display: block;
  margin-top: 4px;
  font-size: 10px;
  color: #dc2626;
  cursor: pointer;
  text-decoration: underline;
}
.ban-reason:hover { color: #b91c1c; }

/* 操作按钮 */
.action-buttons { display: flex; gap: 6px; justify-content: flex-end; }
.action-link {
  padding: 5px 12px;
  border: none;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}
.action-link.primary { background: rgba(99, 102, 241, 0.08); color: #6366f1; }
.action-link.primary:hover { background: rgba(99, 102, 241, 0.18); }
.action-link.error { background: rgba(239, 68, 68, 0.08); color: #ef4444; }
.action-link.error:hover { background: rgba(239, 68, 68, 0.18); }
.action-link.success { background: rgba(16, 185, 129, 0.08); color: #059669; }
.action-link.success:hover { background: rgba(16, 185, 129, 0.18); }

/* 分页 */
.pagination-area {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f3f4f6;
}
.pagination-info { font-size: 12px; color: #6b7280; }
.pagination-controls { display: flex; gap: 6px; align-items: center; }
.page-btn {
  min-width: 34px;
  height: 34px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: white;
  color: #374151;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  padding: 0 10px;
}
.page-btn:hover:not(:disabled) { border-color: #154212; color: #154212; background: #f8faf8; }
.page-btn.active { background: #154212; color: white; border-color: #154212; }
.page-btn:disabled { opacity: 0.4; cursor: not-allowed; }

/* 弹窗 */
.dialog-overlay,
.disable-dialog-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}
.dialog-content,
.disable-dialog,
.detail-dialog {
  background: white;
  border-radius: 16px;
  max-width: 480px;
  width: 90%;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  animation: slideUp 0.3s ease-out;
}
@keyframes slideUp { from { transform: translateY(20px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }
.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 22px;
  border-bottom: 1px solid #f3f4f6;
}
.dialog-header h3 { font-size: 17px; font-weight: 700; color: #154212; margin: 0; }
.dialog-close {
  width: 30px;
  height: 30px;
  border: none;
  border-radius: 8px;
  background: #f3f4f6;
  color: #6b7280;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}
.dialog-close:hover { background: #fee2e2; color: #ef4444; }
.dialog-body { padding: 22px; }
.ban-reason-text { font-size: 13px; line-height: 1.7; color: #4b5563; margin: 0; }
.dialog-footer {
  padding: 14px 22px;
  border-top: 1px solid #f3f4f6;
  display: flex;
  justify-content: flex-end;
}
.dialog-btn {
  padding: 9px 22px;
  border: none;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}
.dialog-btn.confirm { background: #154212; color: white; }
.dialog-btn.confirm:hover { background: #1f381c; }
.dialog-btn.cancel { background: #f3f4f6; color: #6b7280; margin-right: 12px; }
.dialog-btn.cancel:hover { background: #e5e7eb; }
.dialog-btn.confirm-error { background: linear-gradient(135deg, #dc2626, #b91c1c); color: white; }
.dialog-btn.confirm-error:hover { background: linear-gradient(135deg, #b91c1c, #991b1b); }

/* 用户详情弹窗样式 */
.user-detail-body {
  padding: 0;
}

.user-avatar-section {
  text-align: center;
  padding: 30px 22px 20px;
  background: linear-gradient(135deg, #154212 0%, #1f5720 100%);
  border-radius: 16px 16px 0 0;
}

.avatar-large {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 14px;
  border: 4px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.avatar-large .avatar-initial {
  font-size: 32px;
  font-weight: 700;
  color: white;
}

.user-name-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 6px;
}

.user-fullname {
  font-size: 20px;
  font-weight: 700;
  color: white;
}

.status-tag {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 600;
}

.status-tag.status-active {
  background: rgba(16, 185, 129, 0.25);
  color: #6ee7b7;
}

.status-tag.status-banned {
  background: rgba(239, 68, 68, 0.25);
  color: #fca5a5;
}

.user-role {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

.user-info-grid {
  padding: 22px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  border-bottom: 1px solid #f3f4f6;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #9ca3af;
  font-weight: 500;
}

.info-value {
  font-size: 13px;
  color: #374151;
  font-weight: 600;
}

.ban-reason-section {
  margin: 0 22px 22px;
  padding: 16px;
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border: 1px solid #fca5a5;
  border-radius: 12px;
}

.reason-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  color: #dc2626;
}

.reason-header .material-symbols-outlined {
  font-size: 18px;
}

.reason-title {
  font-size: 13px;
  font-weight: 700;
}

.reason-content {
  font-size: 13px;
  color: #991b1b;
  line-height: 1.6;
  margin: 0;
}

/* 禁用弹窗特定样式 */
.disable-warning {
  background: linear-gradient(135deg, #fef3c7, #fde68a);
  border: 1px solid #fbbf24;
  border-radius: 10px;
  padding: 14px 16px;
  font-size: 13px;
  color: #92400e;
  margin: 0 0 18px 0;
  line-height: 1.6;
}
.disable-label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 10px;
}
.disable-textarea {
  width: 100%;
  padding: 12px 14px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  font-size: 13px;
  line-height: 1.6;
  resize: vertical;
  min-height: 100px;
  outline: none;
  transition: all 0.2s;
  box-sizing: border-box;
}
.disable-textarea:focus {
  border-color: #dc2626;
  box-shadow: 0 0 0 3px rgba(220, 38, 38, 0.1);
}
.disable-textarea::placeholder {
  color: #9ca3af;
}

@media (max-width: 768px) {
  .admin-user-container { padding: 16px; }
  .page-header { flex-direction: column; gap: 16px; text-align: center; }
  .saas-stats-grid { grid-template-columns: repeat(2, 1fr); gap: 12px; }
  .saas-stat-card { padding: 16px; gap: 12px; }
  .saas-stat-icon { width: 40px; height: 40px; font-size: 20px; }
  .saas-stat-value { font-size: 24px; }
  .filter-left { flex-wrap: wrap; }
  .search-input { width: 100%; }
  .user-table { font-size: 11px; }
  .user-table th, .user-table td { padding: 10px 8px; }
  .pagination-area { flex-direction: column; gap: 12px; }
}
</style>
