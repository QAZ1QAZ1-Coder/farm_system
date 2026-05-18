<template>
  <div class="admin-page">
    <div class="page-container">
      <PageHeader title="商品管理" description="审核商家提交的商品信息，管理平台所有在售商品，确保商品质量符合平台标准。">
        <template #actions>
          <button class="saas-btn saas-btn-outline" @click="handleExport">
            <span class="material-symbols-outlined">download</span>
            导出档案
          </button>
        </template>
      </PageHeader>

      <section class="stats-tabs">
        <div :class="['stat-tab', { active: filter.status === '' }]" @click="filter.status = ''; currentPage = 1; loadGoods()">
          <div class="stat-tab-icon" style="background: rgba(107,114,128,0.1); color: #6B7280;">
            <span class="material-symbols-outlined">inventory_2</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count">{{ stats.total }}</span>
            <span class="tab-label">全部商品</span>
          </div>
        </div>
        <div :class="['stat-tab', { active: filter.status === 'PENDING_REVIEW' }]" @click="filter.status = 'PENDING_REVIEW'; currentPage = 1; loadGoods()">
          <div class="stat-tab-icon" style="background: rgba(245,158,11,0.1); color: #D97706;">
            <span class="material-symbols-outlined">pending_actions</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count highlight-pending">{{ stats.pending }}</span>
            <span class="tab-label">待审核</span>
          </div>
        </div>
        <div :class="['stat-tab', { active: filter.status === 'REJECTED' }]" @click="filter.status = 'REJECTED'; currentPage = 1; loadGoods()">
          <div class="stat-tab-icon" style="background: rgba(239,68,68,0.1); color: #EF4444;">
            <span class="material-symbols-outlined">cancel</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count highlight-rejected">{{ stats.rejected }}</span>
            <span class="tab-label">已拒绝</span>
          </div>
        </div>
        <div :class="['stat-tab', { active: filter.status === 'OFF_SALE' }]" @click="filter.status = 'OFF_SALE'; currentPage = 1; loadGoods()">
          <div class="stat-tab-icon" style="background: rgba(107,114,128,0.1); color: #6B7280;">
            <span class="material-symbols-outlined">remove_shopping_cart</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count highlight-off">{{ stats.offSale }}</span>
            <span class="tab-label">已下架</span>
          </div>
        </div>
        <div :class="['stat-tab', { active: filter.status === 'ON_SALE' }]" @click="filter.status = 'ON_SALE'; currentPage = 1; loadGoods()">
          <div class="stat-tab-icon" style="background: rgba(34,197,94,0.1); color: #22C55E;">
            <span class="material-symbols-outlined">check_circle</span>
          </div>
          <div class="stat-tab-info">
            <span class="tab-count highlight-approved">{{ stats.approved }}</span>
            <span class="tab-label">已通过</span>
          </div>
        </div>
      </section>

      <div class="saas-card filter-bar">
        <div class="filter-left">
          <div class="filter-item">
            <label>商品名称</label>
            <input v-model="filter.name" type="text" placeholder="搜索商品名称..." class="saas-input" />
          </div>
          <div class="filter-item">
            <label>商家名称</label>
            <input v-model="filter.shopName" type="text" placeholder="搜索商家名称..." class="saas-input" />
          </div>
          <div class="filter-item">
            <label>分类</label>
            <select v-model="filter.categoryId" @change="currentPage = 1; loadGoods()" class="saas-select">
              <option value="">所有分类</option>
              <option v-for="category in categories" :key="category.id" :value="category.id">{{ category.name }}</option>
            </select>
          </div>
          <button v-if="filter.name || filter.shopName || filter.categoryId || filter.status" class="saas-btn saas-btn-outline" @click="resetFilter">
            <span class="material-symbols-outlined">refresh</span>
            重置
          </button>
        </div>
      </div>

      <div class="saas-card table-card" v-loading="loading">
        <el-table :data="goodsList" style="width: 100%" :header-cell-style="{ background: '#F9FAFB', color: '#374151', fontWeight: '600', fontSize: '13px', borderBottom: '2px solid #E5E7EB' }" :row-style="{ height: '56px' }" :cell-style="{ fontSize: '13px', color: '#4B5563' }">
          <el-table-column label="商品" min-width="200">
            <template #default="scope">
              <div class="product-cell">
                <el-image style="width: 40px; height: 40px; border-radius: 8px; flex-shrink: 0;" :src="getImageUrl(scope.row.img)" :preview-src-list="[getImageUrl(scope.row.img)]" preview-teleported fit="cover" />
                <div class="product-cell-info">
                  <span class="product-name">{{ scope.row.name }}</span>
                  <span class="product-category">{{ scope.row.categoryName || '未分类' }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="商家" min-width="100">
            <template #default="scope">
              <span>{{ scope.row.shopName || '未知商家' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="价格" width="100">
            <template #default="scope">
              <span class="price-cell">¥{{ scope.row.price }}<small>/{{ scope.row.unit }}</small></span>
            </template>
          </el-table-column>
          <el-table-column label="库存" width="80">
            <template #default="scope">
              <span :class="scope.row.store <= 10 ? 'stock-warning' : 'stock-normal'">{{ scope.row.store }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="scope">
              <span :class="['saas-status', getStatusTagClass(scope.row)]">{{ getStatusText(scope.row) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="发布时间" width="160">
            <template #default="scope">
              <span class="time-cell">{{ scope.row.createTime || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right" align="center">
            <template #default="scope">
              <div class="action-group">
                <button class="saas-btn-sm saas-btn-outline-sm" @click="handleView(scope.row)">查看</button>
                <button v-if="scope.row.status !== 'ON_SALE'" class="saas-btn-sm saas-btn-success-sm" @click="handleApprove(scope.row)">通过</button>
                <button v-if="scope.row.status !== 'REJECTED'" class="saas-btn-sm saas-btn-danger-light-sm" @click="handleReject(scope.row)">拒绝</button>
                <button class="saas-btn-sm saas-btn-danger-sm" @click="handleDelete(scope.row.id)">删除</button>
              </div>
            </template>
          </el-table-column>
        </el-table>
        <div class="saas-empty" v-if="!loading && goodsList.length === 0">
          <span class="material-symbols-outlined">inventory_2</span>
          <p>暂无商品数据</p>
        </div>
      </div>

      <div class="pagination-container">
        <p class="pagination-info">显示 {{ (currentPage - 1) * pageSize + 1 }}-{{ Math.min(currentPage * pageSize, totalGoods) }} 条，共 {{ totalGoods }} 条</p>
        <el-pagination background layout="prev, pager, next" v-model:current-page="currentPage" :total="totalGoods" :page-size="pageSize" @current-change="changePage" />
      </div>

      <el-dialog v-model="showModal" title="商品详情" width="640px" :close-on-click-modal="true">
        <div class="view-detail">
          <div class="view-left">
            <div class="view-image-wrapper">
              <el-image style="width: 100%; height: 280px; border-radius: 12px" :src="getImageUrl(form.img)" :preview-src-list="[getImageUrl(form.img)]" preview-teleported fit="cover" />
              <div class="view-status-tag" :class="editingGoods ? getStatusTagClass(editingGoods) : ''">{{ editingGoods ? getStatusText(editingGoods) : '' }}</div>
            </div>
          </div>
          <div class="view-right">
            <h3 class="view-name">{{ form.name }}</h3>
            <p class="view-merchant">所属商家：{{ editingGoods?.shopName || '未知商家' }}</p>
            <div class="view-detail-row"><span class="detail-label">价格：</span><span class="detail-value price-value">¥ {{ form.price }} / {{ form.unit }}</span></div>
            <div class="view-detail-row"><span class="detail-label">库存：</span><span class="detail-value">{{ form.store }} 件</span></div>
            <div class="view-detail-row"><span class="detail-label">运费：</span><span class="detail-value">{{ form.shipFee > 0 ? '¥' + form.shipFee : '免运费' }}</span></div>
            <div class="view-detail-row"><span class="detail-label">特色：</span><span class="detail-value">{{ form.specials || '-' }}</span></div>
            <div class="view-detail-row"><span class="detail-label">分类：</span><span class="detail-value">{{ getCategoryName(form.categoryId) }}</span></div>
            <div class="view-desc"><span class="detail-label">描述：</span><p>{{ form.descr || '暂无描述' }}</p></div>
          </div>
        </div>
        <template #footer><el-button @click="showModal = false">关闭</el-button></template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { PageHeader } from '@/components/common'
import { getImageUrl } from '@/utils/image'

const loading = ref(false)

const filter = reactive({ name: '', shopName: '', categoryId: '', status: '' })
const currentPage = ref(1)
const pageSize = ref(10)
const goodsList = ref([])
const categories = ref([])
const totalGoods = ref(0)
const showModal = ref(false)
const editingGoods = ref(null)
const form = ref({ name: '', img: '', descr: '', specials: '', price: '', unit: '', store: '', shipFee: 0, categoryId: '' })

const stats = reactive({ total: 0, pending: 0, approved: 0, rejected: 0, offSale: 0, other: 0 })

let searchTimer = null

const normalizeStatus = (status) => {
  if (!status) return ''
  return String(status).trim().toUpperCase()
}

const normalizeToStandardStatus = (status) => {
  const normalized = normalizeStatus(status)
  if (normalized === 'PENDING' || normalized.startsWith('PENDING')) return 'PENDING_REVIEW'
  return normalized
}

const loadCategories = () => {
  request.get('/api/admin/category/selectAll').then(res => {
    if (res.code === '200') {
      const allCategories = res.data || []
      const seen = new Set()
      categories.value = allCategories.filter(c => { if (seen.has(c.name)) return false; seen.add(c.name); return true })
    }
  }).catch(err => console.error(err))
}

const loadStats = () => {
  request.get('/api/goods/stats').then(res => {
    if (res.code === '200' && res.data) {
      stats.total = res.data.total || 0
      stats.pending = res.data.pending || 0
      stats.approved = res.data.approved || 0
      stats.rejected = res.data.rejected || 0
      stats.offSale = res.data.offSale || 0
      stats.other = res.data.other || 0
      
      console.log('商品统计数据:', stats)
    }
  }).catch(err => {
    console.error('获取商品统计失败:', err)
  })
}

const loadGoods = () => {
  loading.value = true

  if (filter.status === 'OTHER') {
    request.get('/api/goods/selectAll', { params: {} })
      .then(res => {
        if (res.code === '200') {
          const allList = Array.isArray(res.data) ? res.data : []
          const knownStatuses = ['PENDING_REVIEW', 'ON_SALE', 'REJECTED', 'OFF_SALE']
          let filteredList = allList.filter(g => !knownStatuses.includes(normalizeToStandardStatus(g.status)))
          if (filter.name) filteredList = filteredList.filter(g => g.name && g.name.toLowerCase().includes(filter.name.toLowerCase()))
          if (filter.shopName) filteredList = filteredList.filter(g => g.shopName && g.shopName.toLowerCase().includes(filter.shopName.toLowerCase()))
          if (filter.categoryId) filteredList = filteredList.filter(g => g.categoryId == filter.categoryId)
          const start = (currentPage.value - 1) * pageSize.value
          goodsList.value = filteredList.slice(start, start + pageSize.value)
          totalGoods.value = filteredList.length
        } else { ElMessage.error(res.msg || '加载失败') }
      })
      .catch(err => { ElMessage.error('加载失败'); console.error(err) })
      .finally(() => { loading.value = false })
  } else {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      name: filter.name || undefined,
      shopName: filter.shopName || undefined,
      categoryId: filter.categoryId || undefined,
      status: filter.status !== '' ? filter.status : undefined
    }
    request.get('/api/goods/selectPage', { params })
      .then(res => {
        if (res.code === '200') {
          goodsList.value = res.data?.list || []
          totalGoods.value = res.data?.total || 0
        } else { ElMessage.error(res.msg || '加载失败') }
      })
      .catch(err => { ElMessage.error('加载失败'); console.error(err) })
      .finally(() => { loading.value = false })
  }
}

const resetFilter = () => { filter.name = ''; filter.shopName = ''; filter.categoryId = ''; filter.status = ''; currentPage.value = 1; loadGoods() }

const doSearch = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => { currentPage.value = 1; loadGoods() }, 350)
}

watch([() => filter.name, () => filter.shopName], doSearch)

const getStatusText = (goods) => ({ PENDING_REVIEW: '待审核', ON_SALE: '已通过', REJECTED: '已拒绝', OFF_SALE: '已下架' }[goods.status] || '待审核')
const getStatusTagClass = (goods) => ({ PENDING_REVIEW: 'saas-status-warning', ON_SALE: 'saas-status-success', REJECTED: 'saas-status-danger', OFF_SALE: 'saas-status-default' }[goods.status] || 'saas-status-warning')
const getCategoryName = (categoryId) => { const cat = categories.value.find(c => c.id == categoryId); return cat ? cat.name : '未分类' }

const handleView = (goods) => {
  editingGoods.value = goods
  form.value = { name: goods.name, img: goods.img, descr: goods.descr || '', specials: goods.specials || '', price: goods.price, unit: goods.unit, store: goods.store, shipFee: goods.shipFee || 0, categoryId: goods.categoryId }
  showModal.value = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，确定要删除该商品吗？', '删除确认', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }).then(() => {
    request.delete(`/api/goods/delete/${id}`).then(res => { if (res.code === '200') { ElMessage.success('删除成功'); loadGoods(); loadStats() } else { ElMessage.error(res.msg || '删除失败') } }).catch(() => ElMessage.error('删除失败'))
  }).catch(() => {})
}

const handleApprove = (goods) => {
  ElMessageBox.confirm(`确认通过「${goods.name}」的审核？商品将上架销售。`, '审核确认', { type: 'success', confirmButtonText: '确认通过', cancelButtonText: '取消' }).then(() => {
    request.put('/api/goods/update', { id: goods.id, status: 'ON_SALE' }).then(res => {
      if (res.code === '200') {
        request.post('/api/message/add', { title: '商品审核通过', content: `您提交的商品「${goods.name}」已通过审核，现已上架销售。`, type: 'GOODS_REVIEW', senderType: 'ADMIN', receiverId: goods.merchantId, receiverType: 'MERCHANT', relatedId: goods.id, isRead: 0 }).catch(() => {})
        ElMessage.success('审核通过，商品已上架'); loadGoods(); loadStats()
      } else { ElMessage.error(res.msg || '操作失败') }
    }).catch(() => ElMessage.error('操作失败'))
  }).catch(() => {})
}

const handleReject = (goods) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝确认', { confirmButtonText: '确认拒绝', cancelButtonText: '取消', inputPlaceholder: '请输入拒绝原因...', inputValidator: (v) => (!v || !v.trim() ? '拒绝原因不能为空' : true) }).then(({ value }) => {
    request.put('/api/goods/update', { id: goods.id, status: 'REJECTED' }).then(res => {
      if (res.code === '200') {
        request.post('/api/message/add', { title: '商品审核未通过', content: `您提交的商品「${goods.name}」未通过审核。原因：${value}，请修改后重新提交。`, type: 'GOODS_REVIEW', senderType: 'ADMIN', receiverId: goods.merchantId, receiverType: 'MERCHANT', relatedId: goods.id, isRead: 0 }).catch(() => {})
        ElMessage.success('已拒绝该商品'); loadGoods(); loadStats()
      } else { ElMessage.error(res.msg || '操作失败') }
    }).catch(() => ElMessage.error('操作失败'))
  }).catch(() => {})
}

const handleExport = () => ElMessage.info('导出功能开发中...')
const changePage = (page) => { currentPage.value = page; loadGoods() }

onMounted(() => { loadCategories(); loadGoods(); loadStats() })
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

.stats-tabs {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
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
.tab-count.highlight-rejected { color: #EF4444; }
.tab-count.highlight-off { color: #6B7280; }
.tab-count.highlight-approved { color: #22C55E; }

.tab-label {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.filter-bar {
  padding: var(--spacing-md) var(--spacing-lg) !important;
}

.filter-left {
  display: flex;
  gap: var(--spacing-md);
  align-items: flex-end;
  flex-wrap: wrap;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.filter-item label {
  font-size: var(--font-size-xs);
  font-weight: 600;
  color: var(--color-text-muted);
}

.table-card {
  overflow: hidden;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.product-cell-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.product-name {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-title);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-category {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.price-cell {
  font-weight: 600;
  color: var(--color-text-title);
}

.price-cell small {
  font-weight: 400;
  color: var(--color-text-muted);
  font-size: var(--font-size-xs);
}

.stock-warning {
  color: #EF4444;
  font-weight: 600;
}

.stock-normal {
  color: var(--color-text-title);
}

.time-cell {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
  white-space: nowrap;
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

.saas-btn-danger-sm {
  background: #EF4444;
  color: #fff;
  border-color: #EF4444;
}

.saas-btn-danger-sm:hover {
  background: #DC2626;
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-md) 0;
}

.pagination-info {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.view-detail {
  display: flex;
  gap: var(--spacing-lg);
}

.view-left {
  width: 280px;
  flex-shrink: 0;
}

.view-image-wrapper {
  position: relative;
}

.view-status-tag {
  position: absolute;
  top: 8px;
  left: 8px;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.9);
}

.view-right {
  flex: 1;
}

.view-name {
  margin: 0 0 8px;
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-text-title);
}

.view-merchant {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin: 0 0 16px;
}

.view-detail-row {
  display: flex;
  align-items: center;
  padding: 6px 0;
  border-bottom: 1px solid #F3F4F6;
}

.detail-label {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
  width: 60px;
  flex-shrink: 0;
}

.detail-value {
  font-size: var(--font-size-sm);
  color: var(--color-text-title);
  font-weight: 500;
}

.price-value {
  color: var(--color-primary);
  font-weight: 700;
}

.view-desc {
  margin-top: 12px;
}

.view-desc p {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin: 4px 0 0;
}

@media (max-width: 1200px) {
  .stats-tabs {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-tabs {
    grid-template-columns: repeat(2, 1fr);
  }

  .view-detail {
    flex-direction: column;
  }

  .view-left {
    width: 100%;
  }
}
</style>
