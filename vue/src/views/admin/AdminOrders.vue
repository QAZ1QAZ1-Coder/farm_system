<template>
  <div class="admin-page">
    <div class="page-container">
      <PageHeader title="订单管理" description="管理全平台订单，跟踪发货与退款流程。">
        <template #actions>
          <button class="saas-btn saas-btn-outline" @click="exportOrders">
            <span class="material-symbols-outlined">download</span> 导出订单
          </button>
        </template>
      </PageHeader>

      <div class="saas-tabs">
        <button :class="['saas-tab', { active: activeTab === '' }]" @click="changeTab('')">
          全部
          <span class="tab-count">{{ stats.total }}</span>
        </button>
        <button :class="['saas-tab', { active: activeTab === '待支付' }]" @click="changeTab('待支付')">
          待付款
          <span class="tab-count">{{ stats.unpaid }}</span>
        </button>
        <button :class="['saas-tab', { active: activeTab === '待发货' }]" @click="changeTab('待发货')">
          待发货
          <span class="tab-count highlight-pending">{{ stats.pendingShip }}</span>
        </button>
        <button :class="['saas-tab', { active: activeTab === '已发货' }]" @click="changeTab('已发货')">
          已发货
          <span class="tab-count">{{ stats.shipped }}</span>
        </button>
        <button :class="['saas-tab', { active: activeTab === '已完成' }]" @click="changeTab('已完成')">
          已完成
          <span class="tab-count">{{ stats.completed }}</span>
        </button>
        <button :class="['saas-tab', { active: activeTab === '退款中' }]" @click="changeTab('退款中')">
          退款中
          <span class="tab-count highlight-danger">{{ stats.refunding }}</span>
        </button>
        <button :class="['saas-tab', { active: activeTab === '已取消' }]" @click="changeTab('已取消')">
          已取消
          <span class="tab-count">{{ stats.cancelled }}</span>
        </button>
      </div>

      <div class="saas-filter-bar">
        <div class="saas-filter-row">
          <div class="saas-filter-group" style="flex: 1; max-width: 320px;">
            <span class="saas-filter-label">搜索订单</span>
            <div class="search-wrapper">
              <span class="material-symbols-outlined search-icon">search</span>
              <input v-model="searchQuery" class="saas-input search-input" placeholder="搜索订单ID、客户名称..." type="text" />
            </div>
          </div>
          <div class="saas-filter-group">
            <span class="saas-filter-label">商家筛选</span>
            <el-select
              v-model="merchantFilter"
              placeholder="全部商家"
              clearable
              filterable
              class="merchant-filter-select"
              @change="handleSearch"
            >
              <el-option
                v-for="m in merchantList"
                :key="m.id"
                :label="m.name"
                :value="m.id"
              />
            </el-select>
          </div>
          <div class="saas-filter-group">
            <span class="saas-filter-label">时间筛选</span>
            <input v-model="dateRange" type="date" class="saas-input" style="width: 160px;" @change="handleSearch" />
          </div>
        </div>
      </div>

      <div class="saas-table-wrapper">
        <table class="saas-table">
          <thead>
            <tr>
              <th style="width: 140px;">订单ID</th>
              <th>客户名称</th>
              <th>商家</th>
              <th>所购产品</th>
              <th style="width: 110px;">金额</th>
              <th style="width: 160px;">日期</th>
              <th style="width: 100px;">状态</th>
              <th style="width: 160px; text-align: right;">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="orders.length === 0">
              <td colspan="8">
                <div class="saas-empty">
                  <span class="material-symbols-outlined">inbox</span>
                  <p>暂无订单数据</p>
                </div>
              </td>
            </tr>
            <tr v-for="order in orders" :key="order.id">
              <td>
                <span class="order-id-text">{{ order.orderNo }}</span>
              </td>
              <td>
                <div class="customer-cell">
                  <div class="customer-avatar" :class="getAvatarClass(order)">{{ getInitials(getDisplayName(order)) }}</div>
                  <span class="customer-name">{{ getDisplayName(order) || '未知用户' }}</span>
                </div>
              </td>
              <td>
                <span class="merchant-tag">{{ order.shopName || '平台自营' }}</span>
              </td>
              <td style="color: var(--color-text-secondary);">{{ order.goodsSummary || '-' }}</td>
              <td>
                <span class="amount-text">¥{{ (order.totalAmount || 0).toFixed(2) }}</span>
              </td>
              <td style="color: var(--color-text-secondary); font-size: var(--font-size-xs);">{{ formatDate(order.createTime) }}</td>
              <td>
                <span :class="['saas-status', getOrderStatusClass(order.status)]">
                  <span class="status-dot"></span>
                  {{ order.status }}
                </span>
              </td>
              <td>
                <div class="action-cell">
                  <button class="saas-action-btn saas-action-view" @click="viewOrder(order)">查看</button>
                  <template v-if="order.status === '退款中'">
                    <button class="saas-action-btn saas-action-success" @click="handleAgreeRefund(order)">同意退款</button>
                    <button class="saas-action-btn saas-action-danger" @click="handleRejectRefund(order)">拒绝退款</button>
                  </template>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
        <div class="saas-pagination" v-if="total > 0">
          <span class="saas-pagination-info">共 {{ total }} 条记录，第 {{ currentPage }} / {{ totalPages }} 页</span>
          <div class="saas-pagination-btns">
            <button class="saas-pagination-btn" :disabled="currentPage === 1" @click="changePage(currentPage - 1)">
              <span class="material-symbols-outlined">chevron_left</span>
            </button>
            <button
              v-for="page in displayPages"
              :key="page"
              class="saas-pagination-btn"
              :class="{ active: currentPage === page }"
              @click="changePage(page)"
            >
              {{ page }}
            </button>
            <button class="saas-pagination-btn" :disabled="currentPage === totalPages" @click="changePage(currentPage + 1)">
              <span class="material-symbols-outlined">chevron_right</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { PageHeader } from '@/components/common'

const router = useRouter()

const searchQuery = ref('')
const activeTab = ref('')
const merchantFilter = ref('')
const dateRange = ref('')
const merchantList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const orders = ref([])
const total = ref(0)

const stats = reactive({
  total: 0,
  unpaid: 0,
  pendingShip: 0,
  shipped: 0,
  completed: 0,
  refunding: 0,
  cancelled: 0
})

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const displayPages = computed(() => {
  const pages = []
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, currentPage.value + 2)
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${d} ${h}:${min}`
}

const getInitials = (name) => {
  if (!name) return '?'
  return name.substring(0, 2).toUpperCase()
}

const getDisplayName = (order) => {
  return order.buyerNickname || '未知用户'
}

const getAvatarClass = (order) => {
  const status = order.status
  if (status === '待支付') return 'avatar-warning'
  if (status === '待发货') return 'avatar-info'
  if (status === '已发货') return 'avatar-success'
  if (status === '退款中') return 'avatar-danger'
  return 'avatar-default'
}

const getOrderStatusClass = (status) => {
  const map = {
    '已完成': 'saas-status-success',
    '已发货': 'saas-status-info',
    '待发货': 'saas-status-warning',
    '待支付': 'saas-status-warning',
    '退款中': 'saas-status-danger',
    '已取消': 'saas-status-default'
  }
  return map[status] || 'saas-status-default'
}

const changeTab = (status) => {
  activeTab.value = status
  currentPage.value = 1
  loadOrders()
}

const handleSearch = () => {
  currentPage.value = 1
  loadOrders()
}

const exportOrders = () => {
  ElMessage.info('导出功能开发中')
}

const viewOrder = (order) => {
  router.push({ path: '/admin/orderDetail', query: { id: order.id } })
}

const handleShip = (order) => {
  ElMessageBox.confirm(`确认对订单 ${order.orderNo} 进行发货？`, '发货确认', { type: 'info' }).then(() => {
    request.put('/api/admin/orders/ship', { id: order.id }).then(res => {
      if (res.code === '200') { ElMessage.success('发货成功'); loadOrders() }
      else { ElMessage.error(res.msg || '发货失败') }
    }).catch(() => { ElMessage.error('发货失败') })
  }).catch(() => {})
}

const handleAgreeRefund = (order) => {
  ElMessageBox.confirm(`确认同意订单 ${order.orderNo} 的退款申请？`, '同意退款', { type: 'warning' }).then(() => {
    request.put('/api/admin/orders/refund/agree', { id: order.id }).then(res => {
      if (res.code === '200') { ElMessage.success('已同意退款'); loadOrders() }
      else { ElMessage.error(res.msg || '操作失败') }
    }).catch(() => { ElMessage.error('操作失败') })
  }).catch(() => {})
}

const handleRejectRefund = (order) => {
  ElMessageBox.prompt('请输入拒绝退款原因', '拒绝退款', { type: 'warning', inputPlaceholder: '请输入拒绝原因...', inputValidator: (v) => (!v || !v.trim() ? '拒绝原因不能为空' : true) }).then(({ value }) => {
    request.put('/api/admin/orders/refund/reject', { id: order.id, reason: value }).then(res => {
      if (res.code === '200') { ElMessage.success('已拒绝退款'); loadOrders() }
      else { ElMessage.error(res.msg || '操作失败') }
    }).catch(() => { ElMessage.error('操作失败') })
  }).catch(() => {})
}

const changePage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    loadOrders()
  }
}

const loadOrders = () => {
  const params = {
    pageNum: currentPage.value,
    pageSize: pageSize.value
  }
  if (searchQuery.value) {
    params.orderNo = searchQuery.value
    params.buyerName = searchQuery.value
  }
  if (activeTab.value) params.status = activeTab.value
  if (merchantFilter.value) {
    params.shopName = merchantList.value.find(m => m.id === merchantFilter.value)?.name || ''
  }
  if (dateRange.value) {
    params.startTime = dateRange.value + ' 00:00:00'
    params.endTime = dateRange.value + ' 23:59:59'
  }

  request.get('/api/admin/orders', { params }).then(res => {
    if (res.data?.list) {
      orders.value = res.data.list
      total.value = res.data.total || 0
    } else {
      orders.value = []
      total.value = 0
    }
  }).catch(() => {
    orders.value = []
    total.value = 0
  })
}

const loadStats = () => {
  request.get('/api/admin/orders', { params: { pageNum: 1, pageSize: 1000 } }).then(res => {
    if (res.data?.list) {
      const allOrders = res.data.list
      stats.total = allOrders.length
      stats.unpaid = allOrders.filter(o => o.status === '待支付').length
      stats.pendingShip = allOrders.filter(o => o.status === '待发货').length
      stats.shipped = allOrders.filter(o => o.status === '已发货').length
      stats.completed = allOrders.filter(o => o.status === '已完成').length
      stats.refunding = allOrders.filter(o => o.status === '退款中').length
      stats.cancelled = allOrders.filter(o => o.status === '已取消').length
    }
  }).catch(() => {})
}

const loadMerchants = () => {
  request.get('/api/admin/merchant/list', { params: { pageNum: 1, pageSize: 100 } }).then(res => {
    if (res.data) {
      const list = Array.isArray(res.data) ? res.data : (res.data.list || res.data.records || [])
      merchantList.value = list.map(m => ({ id: m.id, name: m.name || m.shopName || '未知商家' }))
    }
  }).catch(() => {})
}

onMounted(() => {
  loadOrders()
  loadMerchants()
  loadStats()
})

watch([searchQuery], () => {
  currentPage.value = 1
  loadOrders()
}, { debounce: 300 })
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

.highlight-pending { color: #D97706 !important; }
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
}

.merchant-filter-select {
  width: 180px;
}

.merchant-filter-select :deep(.el-input__wrapper) {
  height: var(--height-input);
  border-radius: var(--radius-md);
  background-color: var(--bg-card);
  border: 1px solid var(--border-color-input);
  box-shadow: none;
  font-size: var(--font-size-sm);
}

.merchant-filter-select :deep(.el-input__wrapper:hover) {
  border-color: var(--color-primary);
}

.merchant-filter-select :deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px var(--color-primary-light);
}

.order-id-text {
  font-weight: 600;
  color: var(--color-text-title);
  font-size: var(--font-size-sm);
}

.customer-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.customer-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 700;
  flex-shrink: 0;
}

.avatar-default { background: #f3f4f6; color: #6b7280; }
.avatar-warning { background: var(--color-warning-light); color: #D97706; }
.avatar-info { background: var(--color-info-light); color: #2563eb; }
.avatar-success { background: var(--color-success-light); color: #059669; }
.avatar-danger { background: var(--color-danger-light); color: #DC2626; }

.customer-name {
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--color-text-body);
}

.merchant-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 6px;
  font-size: var(--font-size-xs);
  font-weight: 600;
  background: #f0fdf4;
  color: #166534;
  border: 1px solid #bbf7d0;
}

.amount-text {
  font-weight: 700;
  color: var(--color-text-title);
  font-size: var(--font-size-sm);
}

.action-cell {
  display: flex;
  justify-content: flex-end;
  gap: 6px;
  flex-wrap: wrap;
}

.saas-pagination-btn.active {
  background: var(--color-primary);
  color: white;
  border-color: var(--color-primary);
}

@media (max-width: 1200px) {
  .saas-tabs {
    overflow-x: auto;
  }
}

@media (max-width: 768px) {
  .saas-filter-row {
    flex-direction: column;
  }
  .saas-filter-group {
    width: 100%;
  }
  .merchant-filter-select {
    width: 100%;
  }
}
</style>
