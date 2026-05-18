<template>
  <div class="merchant-page">
    <div class="page-container">
      <PageHeader title="商品管理" description="概览您的农产品库存状态与交易表现，实时调整供应策略。">
        <template #actions>
          <button class="saas-btn saas-btn-primary" @click="handleAddGoods">
            <span class="material-symbols-outlined">add</span>
            上架新商品
          </button>
        </template>
      </PageHeader>

      <div class="stats-grid">
        <div class="stat-card" :class="{ active: !filter.status }" @click="filterByStatus('')">
          <div class="stat-icon" style="background: rgba(107, 114, 128, 0.1); color: #6B7280;">
            <span class="material-symbols-outlined">inventory_2</span>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ totalCount }}</div>
            <div class="stat-label">全部商品</div>
          </div>
        </div>

        <div class="stat-card" :class="{ active: filter.status === 'ON_SALE' }" @click="filterByStatus('ON_SALE')">
          <div class="stat-icon" style="background: rgba(34, 197, 94, 0.1); color: #16A34A;">
            <span class="material-symbols-outlined">check_circle</span>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ onSaleCount }}</div>
            <div class="stat-label">已上架</div>
          </div>
        </div>

        <div class="stat-card" :class="{ active: filter.status === 'PENDING_REVIEW' }" @click="filterByStatus('PENDING_REVIEW')">
          <div class="stat-icon" style="background: rgba(245, 158, 11, 0.1); color: #D97706;">
            <span class="material-symbols-outlined">pending</span>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ pendingReviewCount }}</div>
            <div class="stat-label">待审核</div>
          </div>
        </div>

        <div class="stat-card" :class="{ active: filter.status === 'OFF_SALE' }" @click="filterByStatus('OFF_SALE')">
          <div class="stat-icon" style="background: rgba(239, 68, 68, 0.1); color: #DC2626;">
            <span class="material-symbols-outlined">cancel</span>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ offSaleCount }}</div>
            <div class="stat-label">已下架</div>
          </div>
        </div>

        <div class="stat-card" :class="{ active: filter.status === 'DRAFT' }" @click="filterByStatus('DRAFT')">
          <div class="stat-icon" style="background: rgba(147, 197, 253, 0.1); color: #3B82F6;">
            <span class="material-symbols-outlined">file_copy</span>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ draftCount }}</div>
            <div class="stat-label">草稿</div>
          </div>
        </div>
      </div>

      <FilterBar>
        <div class="saas-filter-group">
          <span class="saas-filter-label">商品名称</span>
          <input type="text" v-model="filter.name" class="saas-input" placeholder="搜索商品名称..." @input="debouncedSearch" />
        </div>
        <div class="saas-filter-group">
          <span class="saas-filter-label">分类</span>
          <select v-model="filter.categoryId" class="saas-select" @change="applyFilter">
            <option value="">所有分类</option>
            <option v-for="category in categories" :key="category.id" :value="category.id">
              {{ category.name }}
            </option>
          </select>
        </div>
        <div class="saas-filter-group">
          <span class="saas-filter-label">状态</span>
          <select v-model="filter.status" class="saas-select" @change="applyFilter">
            <option value="">所有状态</option>
            <option value="ON_SALE">已上架</option>
            <option value="OFF_SALE">已下架</option>
            <option value="PENDING_REVIEW">待审核</option>
            <option value="DRAFT">草稿</option>
          </select>
        </div>
        <div class="saas-filter-group">
          <span class="saas-filter-label">排序方式</span>
          <select class="saas-select" v-model="sortBy" @change="loadGoods">
            <option value="updateTime">最新更新</option>
            <option value="priceDesc">价格从高到低</option>
            <option value="priceAsc">价格从低到高</option>
            <option value="stockAsc">库存由少到多</option>
            <option value="stockDesc">库存由多到少</option>
          </select>
        </div>
      </FilterBar>

      <!-- Product Table -->
      <div class="saas-table-wrapper" v-loading="loading">
        <el-table :data="goodsList" stripe style="width: 100%">
          <el-table-column label="名称" prop="name"></el-table-column>
          <el-table-column label="图片" prop="img">
            <template #default="scope">
              <el-image style="width: 50px; height: 50px; border-radius: 5px" :src="getImageUrl(scope.row.img)" 
                        :preview-src-list="[getImageUrl(scope.row.img)]" preview-teleported></el-image>
            </template>
          </el-table-column>
          <el-table-column label="简介" prop="descr" show-overflow-tooltip>
            <template #default="scope">
              <span class="descr-cell">{{ scope.row.descr || '暂无简介' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="特色" prop="specials" show-overflow-tooltip>
            <template #default="scope">
              <span class="descr-cell">{{ scope.row.specials || '暂无特色' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="价格" prop="price">
            <template #default="scope">
              <span>¥ {{ scope.row.price }}</span>
            </template>
          </el-table-column>
          <el-table-column label="单位" prop="unit"></el-table-column>
          <el-table-column label="运费" prop="shipFee">
            <template #default="scope">
              <span :class="{ 'free-ship': !scope.row.shipFee || scope.row.shipFee === 0 }">{{ scope.row.shipFee > 0 ? '¥' + scope.row.shipFee : '免运费' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存" prop="store">
            <template #default="scope">
              <span :class="scope.row.store <= 10 ? 'error-value' : ''">{{ scope.row.store }}</span>
            </template>
          </el-table-column>
          <el-table-column label="销量" prop="sold">
            <template #default="scope">
              <span>{{ scope.row.sold || 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" prop="status">
            <template #default="scope">
              <span :class="scope.row.status === 'PENDING_REVIEW' ? 'status-pending' : scope.row.status === 'OFF_SALE' ? 'status-off-sale' : scope.row.status === 'DRAFT' ? 'status-draft' : scope.row.store <= 10 ? 'status-low-stock' : 'status-on-sale'">{{ scope.row.status === 'PENDING_REVIEW' ? '待审核' : scope.row.status === 'OFF_SALE' ? '已下架' : scope.row.status === 'DRAFT' ? '草稿' : scope.row.store <= 10 ? '库存告急' : '出售中' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="分类" prop="categoryName">
            <template #default="scope">
              <span>{{ scope.row.categoryName || '未分类' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" header-align="center" width="260">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button v-if="scope.row.status === 'DRAFT'" type="success" size="small" @click="submitForReview(scope.row)">提交审核</el-button>
              <el-button v-if="scope.row.status === 'PENDING_REVIEW'" type="info" size="small" @click="cancelReview(scope.row)">取消审核</el-button>
              <el-button v-if="scope.row.status === 'ON_SALE'" type="warning" size="small" @click="toggleStatus(scope.row)">下架</el-button>
              <el-button v-if="scope.row.status === 'OFF_SALE'" type="success" size="small" @click="toggleStatus(scope.row)">上架</el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <!-- Empty State -->
        <div class="empty-state" v-if="!loading && goodsList.length === 0">
          <span class="material-symbols-outlined empty-icon">inventory_2</span>
          <p>暂无商品数据</p>
          <p class="empty-hint">点击"上架新商品"开始添加您的第一个产品</p>
        </div>
      </div>

      <!-- Pagination -->
      <div class="saas-pagination" v-if="total > pageSize">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          v-model:page-size="pageSize"
          v-model:current-page="currentPage"
          :total="total"
          @current-change="changePage"
          @size-change="handleSizeChange"
        />
      </div>
    </div>

    <!-- Add/Edit Goods Dialog -->
    <el-dialog
      v-model="showDialog"
      :title="editingGoods ? '编辑商品' : '上架新商品'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="100px" ref="formRef" :rules="rules">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品图片" prop="img">
          <el-upload
            :action="BASE_URL + '/api/files/upload'"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <img v-if="form.img" :src="getImageUrl(form.img)" class="upload-preview" />
            <el-button v-else type="primary">上传图片</el-button>
          </el-upload>
          <div style="color: #67C23A; font-size: 12px; margin-top: 5px">支持 JPG、PNG 格式，系统将自动优化图片大小（建议上传清晰图片）</div>
        </el-form-item>
        <el-form-item label="商品简介" prop="descr">
          <el-input v-model="form.descr" type="textarea" rows="3" placeholder="请输入商品简介" />
        </el-form-item>
        <el-form-item label="商品特色" prop="specials">
          <el-input v-model="form.specials" placeholder="请输入商品特色" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :precision="2" :step="0.5" :min="0" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" placeholder="如：斤、个、包等" />
        </el-form-item>
        <el-form-item label="运费" prop="shipFee">
          <el-input-number v-model="form.shipFee" :precision="2" :step="1" :min="0" />
          <span style="margin-left: 8px; color: #999; font-size: 12px;">0 表示免运费</span>
        </el-form-item>
        <el-form-item label="库存数量" prop="store">
          <el-input-number v-model="form.store" :min="0" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <div class="footer-left">
            <el-button @click="showDialog = false">取消</el-button>
            <el-button type="info" @click="saveAsDraft" :loading="saving" v-if="!editingGoods || !['PENDING_REVIEW', 'ON_SALE'].includes(editingGoods.status)">
              <span class="material-symbols-outlined" style="font-size: 16px; margin-right: 4px;">file_copy</span>
              存为草稿
            </el-button>
          </div>
          <div class="footer-right">
            <el-button type="primary" @click="saveGoods" :loading="saving">{{ editingGoods ? '保存修改' : '确认上架' }}</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { PageHeader, FilterBar, StatCard } from '@/components/common'
import { getImageUrl, BASE_URL } from '@/utils/image'

const loading = ref(false)
const saving = ref(false)
const showDialog = ref(false)
const editingGoods = ref(null)

const merchant = computed(() => {
  return JSON.parse(localStorage.getItem('system-merchant') || '{}')
})

const goodsList = ref([])
const categories = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(8)
const sortBy = ref('updateTime')
const formRef = ref(null)

const filter = ref({
  name: '',
  categoryId: '',
  status: ''
})

// 防抖函数
const debounce = (fn, delay) => {
  let timer = null
  return function() {
    clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, arguments)
    }, delay)
  }
}

// 实时搜索
const debouncedSearch = debounce(() => {
  currentPage.value = 1
  loadGoods()
}, 300)

watch(() => filter.value.name, () => {
  debouncedSearch()
})

const form = ref({
  name: '',
  img: '',
  descr: '',
  specials: '',
  price: 0,
  unit: '',
  shipFee: 0,
  store: 0,
  categoryId: ''
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  img: [{ required: true, message: '请上传商品图片', trigger: 'change' }],
  descr: [{ required: true, message: '请输入商品简介', trigger: 'blur' }],
  specials: [{ required: true, message: '请输入商品特色', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'change' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
  shipFee: [{ required: true, message: '请输入运费', trigger: 'change' }],
  store: [{ required: true, message: '请输入库存数量', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const todaySales = ref(0)
const salesGrowth = ref(0)
const pendingOrders = ref(0)
const lowStockCount = ref(0)

const totalCount = ref(0)
const onSaleCount = ref(0)
const pendingReviewCount = ref(0)
const offSaleCount = ref(0)
const draftCount = ref(0)
const sellingCount = ref(0)

const filterByStatus = (status) => {
  filter.value.status = status
  currentPage.value = 1
  loadGoods()
}

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))
const startIndex = computed(() => (currentPage.value - 1) * pageSize.value)
const endIndex = computed(() => Math.min(startIndex.value + pageSize.value, total.value))

const displayPages = computed(() => {
  const pages = []
  const total = totalPages.value
  const current = currentPage.value
  
  if (total <= 7) {
    for (let i = 1; i <= total; i++) pages.push(i)
  } else {
    if (current <= 4) {
      for (let i = 1; i <= 5; i++) pages.push(i)
      pages.push('...')
      pages.push(total)
    } else if (current >= total - 3) {
      pages.push(1)
      pages.push('...')
      for (let i = total - 4; i <= total; i++) pages.push(i)
    } else {
      pages.push(1)
      pages.push('...')
      for (let i = current - 1; i <= current + 1; i++) pages.push(i)
      pages.push('...')
      pages.push(total)
    }
  }
  
  return pages
})

const formatNumber = (num) => {
  return num.toLocaleString()
}

const router = useRouter()

const goToFinancial = () => {
  router.push('/merchant/financial')
}

const goToOrders = () => {
  router.push('/merchant/orders')
}

const goToInventoryWarning = () => {
  router.push('/merchant/inventory-warning')
}

const loadCategories = async () => {
  try {
    const res = await request.get('/api/merchant/category/selectAll')
    if (res.code === '200') {
      categories.value = (res.data || []).filter(c => c.status === 'active')
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadStatistics = async () => {
  try {
    const res = await request.get('/api/merchant/dashboard', {
      params: { merchantId: merchant.value.id }
    })
    if (res.code === '200' && res.data) {
      todaySales.value = res.data.todaySales || 0
      salesGrowth.value = res.data.salesGrowth || 0
      pendingOrders.value = res.data.pendingOrders || 0
      lowStockCount.value = res.data.lowStockCount || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const fetchCounts = async () => {
  try {
    const res = await request.get('/api/merchant/goods/counts')
    if (res.code === '200' && res.data) {
      totalCount.value = res.data.total || 0
      onSaleCount.value = res.data.onSale || 0
      pendingReviewCount.value = res.data.pendingReview || 0
      offSaleCount.value = res.data.offSale || 0
      draftCount.value = res.data.draft || 0
      sellingCount.value = res.data.selling || 0
    }
  } catch (error) {
    console.error('加载商品统计失败:', error)
  }
}

const loadGoods = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      name: filter.value.name || undefined,
      categoryId: filter.value.categoryId || undefined,
      status: filter.value.status || undefined,
      sortBy: sortBy.value
    }
    
    const res = await request.get('/api/merchant/goods/selectByMerchant', { params })
    
    if (res.code === '200') {
      let goods = res.data?.list || res.data || []
      
      if (Array.isArray(goods)) {
        total.value = res.data?.total || goods.length

        if (filter.value.status === 'ON_SALE') {
          goods = goods.filter(item => item.status === 'ON_SALE')
        } else if (filter.value.status === 'OFF_SALE') {
          goods = goods.filter(item => item.status === 'OFF_SALE')
        } else if (filter.value.status === 'PENDING_REVIEW') {
          goods = goods.filter(item => item.status === 'PENDING_REVIEW')
        } else if (filter.value.status === 'DRAFT') {
          goods = goods.filter(item => item.status === 'DRAFT')
        } else if (filter.value.status === 'SELLING') {
          goods = goods.filter(item => item.status === 'ON_SALE' && item.store > 0)
        } else if (filter.value.status === 'LOW_STOCK') {
          goods = goods.filter(item => item.store > 0 && item.store <= 10)
        }

        const statusPriority = { 'PENDING_REVIEW': 0, 'DRAFT': 1, 'ON_SALE': 2, 'OFF_SALE': 3, 'REJECTED': 4 }
        goods.sort((a, b) => {
          const priorityA = statusPriority[a.status] ?? 99
          const priorityB = statusPriority[b.status] ?? 99
          if (priorityA !== priorityB) return priorityA - priorityB
          if (sortBy.value === 'priceDesc') return (b.price || 0) - (a.price || 0)
          if (sortBy.value === 'priceAsc') return (a.price || 0) - (b.price || 0)
          if (sortBy.value === 'stockAsc') return (a.store || 0) - (b.store || 0)
          if (sortBy.value === 'stockDesc') return (b.store || 0) - (a.store || 0)
          return new Date(b.updateTime || b.createTime || 0) - new Date(a.updateTime || a.createTime || 0)
        })

        goodsList.value = goods
      } else {
        goodsList.value = []
        total.value = 0
      }
      
      await loadStatistics()
    }
  } catch (error) {
    console.error('加载商品失败:', error)
    ElMessage.error('加载商品列表失败')
  } finally {
    loading.value = false
  }
}

const applyFilter = () => {
  currentPage.value = 1
  loadGoods()
}

const resetFilter = () => {
  filter.value = {
    name: '',
    categoryId: '',
    status: ''
  }
  currentPage.value = 1
  loadGoods()
}

const changePage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    loadGoods()
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadGoods()
}

const handleAddGoods = () => {
  editingGoods.value = null
  form.value = {
    name: '',
    img: '',
    descr: '',
    specials: '',
    price: 0,
    unit: '',
    shipFee: 0,
    store: 0,
    categoryId: ''
  }
  showDialog.value = true
}

const handleEdit = (goods) => {
  editingGoods.value = goods
  form.value = { ...goods }
  showDialog.value = true
}

const handleDelete = async (goods) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除商品"${goods.name}"吗？删除后不可恢复！`,
      '删除确认',
      { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
    )
    
    const res = await request.delete(`/api/goods/delete/${goods.id}`)
    if (res.code === '200') {
      ElMessage.success('商品已删除')
      loadGoods()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除操作失败')
    }
  }
}

const toggleStatus = async (goods) => {
  const newStatus = goods.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE'
  const action = newStatus === 'ON_SALE' ? '上架' : '下架'

  try {
    await ElMessageBox.confirm(
      `确定要${action}商品"${goods.name}"吗？`,
      '确认操作',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )

    const res = await request.put(`/api/merchant/goods/update`, {
      ...goods,
      status: newStatus
    })

    if (res.code === '200') {
      ElMessage.success(`商品已${action}`)
      loadGoods()
      fetchCounts()
    } else {
      ElMessage.error(res.msg || `${action}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`${action}操作失败`)
    }
  }
}

const submitForReview = async (goods) => {
  try {
    await ElMessageBox.confirm(
      `确定要提交商品"${goods.name}"审核吗？提交后将等待管理员审核。`,
      '提交审核确认',
      { confirmButtonText: '确定提交', cancelButtonText: '取消', type: 'info' }
    )

    const res = await request.put(`/api/merchant/goods/update`, {
      ...goods,
      status: 'PENDING_REVIEW'
    })

    if (res.code === '200') {
      ElMessage.success('商品已提交审核')
      loadGoods()
      fetchCounts()
    } else {
      ElMessage.error(res.msg || '提交审核失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('提交审核操作失败')
    }
  }
}

const cancelReview = async (goods) => {
  try {
    await ElMessageBox.confirm(
      `确定要取消审核商品"${goods.name}"吗？取消后可重新编辑提交。`,
      '取消审核确认',
      { confirmButtonText: '确定取消', cancelButtonText: '保留', type: 'info' }
    )

    const res = await request.put(`/api/merchant/goods/update`, {
      ...goods,
      status: 'DRAFT'
    })

    if (res.code === '200') {
      ElMessage.success('已取消审核，商品已退回草稿状态')
      loadGoods()
      fetchCounts()
    } else {
      ElMessage.error(res.msg || '取消审核失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消审核操作失败')
    }
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }

  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB!')
    return false
  }

  ElMessage.success('图片上传中，系统将自动优化...')
  return true
}

const handleUploadSuccess = (response) => {
  if (response.code === '200') {
    form.value.img = response.data
  }
}

const saveAsDraft = async () => {
  if (!formRef.value) return
  
  if (!form.value.name || form.value.name.trim() === '') {
    ElMessage.warning('请至少填写商品名称')
    return
  }
  
  saving.value = true
  
  try {
    const data = {
      ...form.value,
      status: 'DRAFT'
    }
    
    let res
    if (editingGoods.value) {
      res = await request.put(`/api/merchant/goods/update`, data)
    } else {
      res = await request.post('/api/merchant/goods/add', data)
    }
    
    if (res.code === '200') {
      ElMessage.success(editingGoods.value ? '商品已保存为草稿' : '草稿保存成功')
      showDialog.value = false
      loadGoods()
      fetchCounts()
    } else {
      ElMessage.error(res.msg || '保存草稿失败')
    }
  } catch (error) {
    console.error('保存草稿失败:', error)
    ElMessage.error('保存草稿失败')
  } finally {
    saving.value = false
  }
}

const saveGoods = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
  } catch (err) {
    ElMessage.warning('请填写所有必填项')
    return
  }
  
  saving.value = true
  
  try {
    const data = {
      ...form.value,
      status: editingGoods.value ? form.value.status : 'PENDING_REVIEW'
    }
    
    let res
    if (editingGoods.value) {
      res = await request.put(`/api/merchant/goods/update`, data)
    } else {
      res = await request.post('/api/merchant/goods/add', data)
    }
    
    if (res.code === '200') {
      ElMessage.success(editingGoods.value ? '商品更新成功' : '商品已提交，等待管理员审核')
      showDialog.value = false
      loadGoods()
      fetchCounts()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('保存商品失败:', error)
    ElMessage.error('保存商品失败')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await Promise.all([
    loadCategories(),
    loadGoods(),
    fetchCounts()
  ])
})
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
}

.stat-card {
  background: white;
  border-radius: var(--radius-lg);
  padding: 1.25rem 1.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 2px solid transparent;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 76, 34, 0.12);
}

.stat-card.active {
  border-color: var(--color-primary);
  background: rgba(15, 92, 46, 0.02);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--color-text);
  line-height: 1.2;
}

.stat-label {
  font-size: 0.875rem;
  color: var(--color-text-muted);
  margin-top: 0.25rem;
}

.descr-cell {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-on-sale {
  color: #059669;
  font-weight: 600;
}

.status-off-sale {
  color: var(--color-text-muted);
  font-weight: 600;
}

.status-low-stock {
  color: #DC2626;
  font-weight: 600;
}

.status-pending {
  color: #D97706;
  font-weight: 600;
}

.status-draft {
  color: var(--color-text-muted);
  font-weight: 600;
}

.error-value {
  color: #DC2626;
  font-weight: 600;
}

.free-ship {
  color: var(--color-primary);
}

.empty-state {
  text-align: center;
  padding: var(--spacing-2xl);
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  border: 2px dashed var(--border-color-light);
  margin: var(--spacing-lg);
}

.empty-icon {
  font-size: 48px;
  color: var(--color-text-muted);
  margin-bottom: var(--spacing-md);
  opacity: 0.5;
}

.empty-state p {
  font-size: var(--font-size-md);
  font-weight: 600;
  color: var(--color-text-body);
  margin-bottom: var(--spacing-sm);
}

.empty-hint {
  font-size: var(--font-size-sm) !important;
  color: var(--color-text-muted) !important;
  font-weight: 400 !important;
}

.upload-preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: var(--radius-md);
  border: 2px dashed var(--border-color-light);
}

@media (max-width: 1200px) {
  .merchant-page {
    padding: var(--spacing-lg);
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .merchant-page {
    padding: var(--spacing-md);
  }
}

.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.footer-left {
  display: flex;
  gap: 10px;
}

.footer-right {
  display: flex;
  gap: 10px;
}
</style>