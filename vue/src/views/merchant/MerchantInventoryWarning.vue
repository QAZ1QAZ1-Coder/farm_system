<template>
  <div class="merchant-page">
    <div class="page-container">
      <PageHeader title="库存预警" description="监控商品库存状态，及时补货避免断货风险。">
        <template #actions>
          <div class="search-wrapper">
            <span class="material-symbols-outlined search-icon">search</span>
            <input
              v-model="searchKeyword"
              class="search-input"
              placeholder="搜索商品或编号..."
              type="text"
            />
          </div>
        </template>
      </PageHeader>

    <!-- 统计卡片 -->
    <section class="stats-grid">
      <!-- 严重不足 -->
      <div class="stat-card critical">
        <div class="stat-info">
          <p class="stat-label">严重不足</p>
          <h3 class="stat-value error">{{ criticalCount }}</h3>
          <p class="stat-trend">
            <span class="material-symbols-outlined">trending_up</span>
            {{ criticalTrend }}
          </p>
        </div>
        <div class="stat-icon critical-icon">
          <span class="material-symbols-outlined filled">priority_high</span>
        </div>
        <div class="stat-bg"></div>
      </div>

      <!-- 低库存 -->
      <div class="stat-card low">
        <div class="stat-info">
          <p class="stat-label">低库存</p>
          <h3 class="stat-value tertiary">{{ lowStockCount }}</h3>
          <p class="stat-trend">
            <span class="material-symbols-outlined">inventory</span>
            需在本周内补货
          </p>
        </div>
        <div class="stat-icon low-icon">
          <span class="material-symbols-outlined filled">warning</span>
        </div>
        <div class="stat-bg low-bg"></div>
      </div>
    </section>

    <!-- 补货清单表格 -->
    <section class="table-section">
      <div class="table-header">
        <h4 class="table-title">补货清单</h4>
        <div class="header-filters">
          <select v-model="filterCategory" @change="loadWarningData" class="filter-select">
            <option value="">全部分类</option>
            <option v-for="cat in categories" :key="cat.id" :value="cat.name">{{ cat.name }}</option>
          </select>
          <select v-model="filterStatus" @change="loadWarningData" class="filter-select">
            <option value="">全部状态</option>
            <option value="critical">严重不足</option>
            <option value="low">低库存</option>
          </select>
        </div>
      </div>

      <div class="table-wrapper">
        <table class="inventory-table">
          <thead>
            <tr>
              <th>商品信息</th>
              <th>分类</th>
              <th>当前库存</th>
              <th>安全阈值</th>
              <th>建议补货</th>
              <th class="text-right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, index) in warningList" :key="item.id" class="table-row">
              <td>
                <div class="product-cell">
                  <img 
                    class="product-image" 
                    :src="getGoodsImg(item.img)" 
                    :alt="item.name" 
                  />
                  <div>
                    <p class="product-name">{{ item.name }}</p>
                    <p class="product-sku">{{ item.unit || '斤' }}</p>
                  </div>
                </div>
              </td>
              <td><span class="category-badge">{{ item.categoryName || '未分类' }}</span></td>
              <td>
                <span :class="['stock-level', getStockClass(item)]">
                  {{ item.store }} {{ item.unit || 'kg' }}
                </span>
              </td>
              <td><span class="threshold">{{ getSafetyThreshold(item) }} {{ item.unit || 'kg' }}</span></td>
              <td><span class="suggest">{{ getSuggestedRestock(item) }} {{ item.unit || 'kg' }}</span></td>
              <td class="text-right">
                <button class="restock-btn" @click="handleRestock(item)">立即补货</button>
              </td>
            </tr>
            <tr v-if="warningList.length === 0">
              <td colspan="6" class="empty-message">
                暂无库存预警数据
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div class="table-footer">
        <p class="pagination-info">
          显示 {{ (currentPage - 1) * pageSize + 1 }}-{{ Math.min(currentPage * pageSize, totalCount) }} 之 {{ totalCount }} 个项目
        </p>
        <div class="pagination">
          <button 
            class="page-btn" 
            :disabled="currentPage === 1"
            @click="changePage(currentPage - 1)"
          >
            <span class="material-symbols-outlined">chevron_left</span>
          </button>
          <button 
            v-for="page in totalPages" 
            :key="page"
            class="page-btn" 
            :class="{ active: currentPage === page }"
            @click="changePage(page)"
          >
            {{ page }}
          </button>
          <button 
            class="page-btn" 
            :disabled="currentPage === totalPages"
            @click="changePage(currentPage + 1)"
          >
            <span class="material-symbols-outlined">chevron_right</span>
          </button>
        </div>
      </div>
    </section>

    <!-- 补货弹窗 -->
    <div class="modal-overlay" v-if="showRestockModal" @click="closeRestockModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>立即补货 - {{ restockItem?.name }}</h3>
          <button class="close-btn" @click="closeRestockModal">
            <span class="material-symbols-outlined">close</span>
          </button>
        </div>
        <div class="modal-body">
          <div class="info-row">
            <label>当前库存：</label>
            <span>{{ restockItem?.store }} {{ restockItem?.unit || 'kg' }}</span>
          </div>
          <div class="info-row">
            <label>安全阈值：</label>
            <span>{{ getSafetyThreshold(restockItem) }} {{ restockItem?.unit || 'kg' }}</span>
          </div>
          <div class="info-row">
            <label>建议补货量：</label>
            <span>{{ getSuggestedRestock(restockItem) }} {{ restockItem?.unit || 'kg' }}</span>
          </div>
          <div class="form-group required">
            <label for="restockQuantity">补货数量（{{ restockItem?.unit || 'kg' }}）</label>
            <input 
              id="restockQuantity" 
              v-model.number="restockQuantity" 
              type="number" 
              :min="getSuggestedRestock(restockItem)"
              placeholder="请输入补货数量"
            />
          </div>
          <div class="form-group required">
            <label for="unitPrice">单价(元)</label>
            <input id="unitPrice" v-model.number="unitPrice" type="number" min="0" step="0.01" placeholder="请输入单价" />
          </div>
          <div class="form-group required">
            <label for="supplierName">供应商名称</label>
            <input id="supplierName" v-model="supplierName" placeholder="请输入供应商名称" />
          </div>
          <div class="form-group required">
            <label for="supplierPhone">供应商电话</label>
            <input id="supplierPhone" v-model="supplierPhone" placeholder="请输入供应商电话" />
          </div>
          <div class="form-group required">
            <label for="channel">进货渠道</label>
            <input id="channel" v-model="channel" placeholder="请输入进货渠道" />
          </div>
          <div class="form-group">
            <label for="remark">备注</label>
            <textarea id="remark" v-model="remark" placeholder="请输入备注信息（选填）"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="closeRestockModal">取消</button>
          <button class="confirm-btn" @click="confirmRestock">确认补货</button>
        </div>
      </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { PageHeader } from '@/components/common'

// 搜索和筛选
const searchKeyword = ref('')
const filterCategory = ref('')
const filterStatus = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)

// 数据
const warningList = ref([])
const categories = ref([])
const criticalCount = ref(0)
const lowStockCount = ref(0)
const criticalTrend = ref('比昨日增加 2 项')

// 补货弹窗
const showRestockModal = ref(false)
const restockItem = ref(null)
const restockQuantity = ref(0)
const supplierName = ref('')
const supplierPhone = ref('')
const unitPrice = ref(0)
const channel = ref('')
const remark = ref('')

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(totalCount.value / pageSize.value)
})

// 获取商品图片
const getGoodsImg = (img) => {
  if (!img) return 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20icon&image_size=square'
  if (img.startsWith('http')) return img
  if (img.startsWith('/files/')) return `/api${img}`
  return `/api/files/preview/${img}`
}

// 判断库存等级
const getStockClass = (item) => {
  const threshold = getSafetyThreshold(item)
  const ratio = item.store / threshold
  
  if (ratio <= 0.3) {
    return 'stock-critical'
  } else if (ratio <= 0.6) {
    return 'stock-warning'
  }
  return 'stock-normal'
}

// 计算安全阈值（根据商品类型设置固定阈值）
const getSafetyThreshold = (item) => {
  if (!item) return 50
  
  // 根据商品分类设置不同的安全阈值
  const categoryThresholds = {
    '蔬菜': 80,
    '水果': 60,
    '肉类': 50,
    '乳制品': 40,
    '粮食': 200,
    '调料': 30,
    '叶菜类': 50,
    '根茎类': 70,
    '瓜果类': 60,
    '菌菇类': 20,
    '豆制品': 40,
    '水产品': 35,
    '禽蛋类': 45,
    '其他': 50
  }
  
  const threshold = categoryThresholds[item.categoryName] || 50
  return threshold
}

// 计算建议补货量
const getSuggestedRestock = (item) => {
  if (!item) return 50
  const threshold = getSafetyThreshold(item)
  // 建议补货到安全阈值的200%，确保有足够库存
  const suggested = Math.ceil(threshold * 2 - item.store)
  return Math.max(suggested, 20) // 至少建议补货20单位
}

// 加载预警数据
const loadWarningData = async () => {
  try {
    const response = await request.get('/api/merchant/goods/inventory-warning')

    if (response.code == '200' && response.data) {
      let goodsList = response.data.list || []
      
      console.log('加载到商品数量:', goodsList.length)
      
      // 应用搜索筛选
      if (searchKeyword.value) {
        goodsList = goodsList.filter(item => 
          item.name?.toLowerCase().includes(searchKeyword.value.toLowerCase())
        )
      }
      
      // 应用分类筛选
      if (filterCategory.value) {
        goodsList = goodsList.filter(item => 
          item.categoryName === filterCategory.value
        )
      }

      // 分类统计：严重不足(<=30%) 和 低库存(>30% 且 <=60%)
      let criticalItems = []
      let lowItems = []

      goodsList.forEach(item => {
        const threshold = getSafetyThreshold(item)
        if (item.store <= threshold * 0.3) {
          criticalItems.push(item)
        } else {
          lowItems.push(item)
        }
      })

      console.log('预警商品数:', goodsList.length, '严重不足:', criticalItems.length, '低库存:', lowItems.length)

      // 应用状态筛选
      let warningItems = goodsList
      if (filterStatus.value === 'critical') {
        warningItems = criticalItems
      } else if (filterStatus.value === 'low') {
        warningItems = lowItems
      }

      // 分页处理
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value

      warningList.value = warningItems.slice(start, end)
      totalCount.value = warningItems.length
      criticalCount.value = criticalItems.length
      lowStockCount.value = lowItems.length
    } else {
      console.warn('API返回异常:', response)
      ElMessage.warning(response.msg || '未获取到商品数据')
    }
  } catch (error) {
    console.error('加载预警数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

// 加载分类列表
const loadCategories = async () => {
  try {
    const response = await request.get('/api/merchant/category/selectAll')
    if (response.code == '200') {
      categories.value = response.data || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

// 处理补货
const handleRestock = async (item) => {
  restockItem.value = item
  restockQuantity.value = getSuggestedRestock(item)
  
  console.log('=== 补货查询 ===')
  console.log('商品ID:', item.id, '商品名:', item.name)
  
  let hasHistoryData = false
  
  try {
    const response = await request.get('/api/goodsStock/merchant/latestByGoodsId', {
      params: { goodsId: item.id }
    })
    
    console.log('API响应:', response)
    console.log('响应code:', response.code)
    console.log('响应data:', response.data)
    
    if (response.code == '200' && response.data) {
      const latest = response.data
      console.log('最近进货记录:', latest)
      supplierName.value = latest.supplierName || ''
      supplierPhone.value = latest.supplierPhone || ''
      unitPrice.value = latest.unitPrice || item.price || 0
      channel.value = latest.channel || '手动补货'
      hasHistoryData = true
      console.log('填充结果 - 供应商:', supplierName.value, '电话:', supplierPhone.value, '渠道:', channel.value)
    } else {
      console.log('⚠️ 该商品暂无历史进货记录')
      supplierName.value = ''
      supplierPhone.value = ''
      unitPrice.value = item.price || 0
      channel.value = '手动补货'
    }
  } catch (error) {
    console.error('❌ 查询最近进货记录失败:', error)
    supplierName.value = ''
    supplierPhone.value = ''
    unitPrice.value = item.price || 0
    channel.value = '手动补货'
  }
  
  remark.value = hasHistoryData ? '补货' : '首次补货'
  showRestockModal.value = true
  
  if (!hasHistoryData) {
    ElMessage.info(`「${item.name}」暂无历史进货记录，请手动填写信息`)
  }
}

// 关闭补货弹窗
const closeRestockModal = () => {
  showRestockModal.value = false
  restockItem.value = null
}

// 确认补货
const confirmRestock = async () => {
  if (!restockQuantity.value || restockQuantity.value <= 0) {
    ElMessage.warning('请输入有效的补货数量')
    return
  }
  if (!unitPrice.value || unitPrice.value <= 0) {
    ElMessage.warning('请输入有效的单价')
    return
  }
  if (!supplierName.value || !supplierName.value.trim()) {
    ElMessage.warning('请输入供应商名称')
    return
  }
  if (!supplierPhone.value || !supplierPhone.value.trim()) {
    ElMessage.warning('请输入供应商电话')
    return
  }
  if (!channel.value || !channel.value.trim()) {
    ElMessage.warning('请输入进货渠道')
    return
  }

  try {
    const data = {
      goodsId: restockItem.value.id,
      merchantId: localStorage.getItem('merchantId'),
      num: restockQuantity.value,
      unitPrice: unitPrice.value || 0,
      totalAmount: (restockQuantity.value * (unitPrice.value || 0)).toFixed(2),
      supplierName: supplierName.value,
      supplierPhone: supplierPhone.value,
      channel: channel.value,
      status: '已入库',
      comment: remark.value,
      isRestock: 1,
      date: new Date().toISOString().split('T')[0]
    }

    const response = await request.post('/api/goodsStock/merchant/add', data)
    
    if (response.code == '200') {
      ElMessage.success('补货成功！库存已更新')
      closeRestockModal()
      loadWarningData()
    } else {
      ElMessage.error(response.msg || '补货失败')
    }
  } catch (error) {
    console.error('提交补货失败:', error)
    ElMessage.error('补货失败')
  }
}

// 切换页面
const changePage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    loadWarningData()
  }
}

// 监听搜索输入
watch(searchKeyword, () => {
  currentPage.value = 1
  loadWarningData()
})

// 初始加载
onMounted(() => {
  loadWarningData()
  loadCategories()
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

.search-wrapper {
  position: relative;
  width: 280px;
}

.search-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 18px;
  color: var(--color-text-muted);
}

.search-input {
  width: 100%;
  background-color: var(--bg-input);
  border: 1px solid var(--border-color-input);
  border-radius: var(--radius-md);
  padding: 9px 16px 9px 42px;
  font-size: var(--font-size-sm);
  outline: none;
  transition: all 0.25s ease;
}

.search-input:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
}

.stat-card {
  background: var(--bg-card);
  padding: var(--spacing-lg);
  border-radius: var(--radius-lg);
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  overflow: hidden;
  border: 1px solid var(--border-color);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

.stat-info { z-index: 10; }

.stat-label {
  font-weight: 600;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
  font-size: var(--font-size-sm);
}

.stat-value {
  font-size: 36px;
  font-weight: 800;
  letter-spacing: -0.02em;
  line-height: 1;
  margin-bottom: 8px;
  color: var(--color-text-title);
}

.stat-value.error { color: #DC2626; }
.stat-value.tertiary { color: #D97706; }

.stat-trend {
  font-size: var(--font-size-xs);
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  color: #DC2626;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
}

.critical-icon { background: #FEE2E2; color: #DC2626; }
.low-icon { background: #FEF3C7; color: #D97706; }
.stat-icon .material-symbols-outlined { font-size: 28px; }

.stat-bg {
  position: absolute;
  right: -16px;
  bottom: -16px;
  width: 128px;
  height: 128px;
  background-color: rgba(220, 38, 38, 0.04);
  border-radius: 9999px;
  filter: blur(32px);
}

.stat-bg.low-bg { background-color: rgba(217, 119, 6, 0.04); }

.table-section {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--border-color);
  margin-bottom: var(--spacing-lg);
}

.table-header {
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-title {
  font-size: var(--font-size-md);
  font-weight: 700;
  color: var(--color-text-title);
}

.header-filters {
  display: flex;
  gap: var(--spacing-sm);
  align-items: center;
}

.filter-select {
  padding: 8px 14px;
  border: 1px solid var(--border-color-input);
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  background-color: var(--bg-card);
  cursor: pointer;
  transition: all 0.2s ease;
  min-width: 120px;
  color: var(--color-text-body);
}

.filter-select:focus {
  outline: none;
  border-color: var(--color-primary);
}

.table-wrapper { overflow-x: auto; }

.inventory-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.inventory-table th {
  background: var(--bg-sub);
  padding: 14px var(--spacing-lg);
  font-size: var(--font-size-xs);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: var(--color-text-secondary);
}

.inventory-table td {
  padding: 16px var(--spacing-lg);
  border-bottom: 1px solid var(--border-color);
  vertical-align: middle;
}

.table-row { transition: background-color 0.2s ease; }
.table-row:hover { background-color: var(--bg-sub); }
.text-right { text-align: right; }

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-image {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  object-fit: cover;
  border: 1px solid var(--border-color);
  background-color: var(--bg-sub);
}

.product-name {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text-title);
  margin-bottom: 2px;
}

.product-sku {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.category-badge {
  background: var(--color-primary-light);
  color: var(--color-primary);
  font-size: var(--font-size-xs);
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 9999px;
  display: inline-block;
}

.stock-critical {
  font-size: var(--font-size-sm);
  font-weight: 700;
  color: #DC2626;
  background: #FEE2E2;
  padding: 4px 10px;
  border-radius: var(--radius-sm);
}

.stock-warning {
  font-size: var(--font-size-sm);
  font-weight: 700;
  color: #D97706;
  background: #FEF3C7;
  padding: 4px 10px;
  border-radius: var(--radius-sm);
}

.stock-normal {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: #059669;
  background: #ECFDF5;
  padding: 4px 10px;
  border-radius: var(--radius-sm);
}

.threshold {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  font-weight: 500;
}

.suggest {
  font-size: var(--font-size-sm);
  font-weight: 700;
  color: var(--color-text-title);
}

.restock-btn {
  background: var(--color-primary);
  color: white;
  font-size: var(--font-size-xs);
  font-weight: 600;
  padding: 8px 16px;
  border-radius: var(--radius-sm);
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
}

.restock-btn:hover {
  background: var(--color-primary-hover);
  transform: translateY(-1px);
}

.empty-message {
  text-align: center;
  padding: 48px !important;
  color: var(--color-text-muted);
  font-size: var(--font-size-base);
}

.table-footer {
  padding: var(--spacing-md) var(--spacing-lg);
  background: var(--bg-sub);
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: var(--font-size-xs);
  font-weight: 500;
  color: var(--color-text-secondary);
}

.pagination { display: flex; gap: 6px; }

.page-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--color-text-body);
}

.page-btn:hover:not(:disabled) {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.page-btn.active {
  background: var(--color-primary);
  color: white;
  border-color: var(--color-primary);
  font-weight: 700;
}

.page-btn:disabled { opacity: 0.45; cursor: not-allowed; }

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1050;
  backdrop-filter: blur(4px);
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.modal-content {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  width: 92%;
  max-width: 520px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 24px 64px rgba(0, 0, 0, 0.15);
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from { transform: translateY(24px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-color);
}

.modal-header h3 {
  font-size: var(--font-size-md);
  font-weight: 700;
  color: var(--color-text-title);
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: var(--color-text-muted);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 6px;
  border-radius: var(--radius-sm);
  transition: all 0.2s ease;
}

.close-btn:hover {
  background: var(--bg-sub);
  color: var(--color-text-body);
}

.modal-body { padding: var(--spacing-lg); }

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid var(--border-color);
  font-size: var(--font-size-sm);
  margin-bottom: 14px;
}

.info-row label { font-weight: 600; color: var(--color-text-secondary); }
.info-row span { font-weight: 700; color: var(--color-text-title); }

.form-group { margin-bottom: 18px; }

.form-group.required label::after {
  content: ' *';
  color: #EF4444;
  font-weight: 700;
}

.form-group label {
  display: block;
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-body);
  margin-bottom: 6px;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid var(--border-color-input);
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  transition: all 0.25s ease;
  font-family: inherit;
  background: var(--bg-card);
  color: var(--color-text-body);
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.form-group textarea { resize: vertical; min-height: 80px; }

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-sm);
  padding: var(--spacing-md) var(--spacing-lg);
  border-top: 1px solid var(--border-color);
}

.cancel-btn {
  padding: 10px 20px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  background: var(--bg-card);
  color: var(--color-text-body);
  font-size: var(--font-size-sm);
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.cancel-btn:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.confirm-btn {
  padding: 10px 20px;
  border: none;
  border-radius: var(--radius-md);
  background: var(--color-primary);
  color: white;
  font-size: var(--font-size-sm);
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.confirm-btn:hover {
  background: var(--color-primary-hover);
  transform: translateY(-1px);
}

@media (max-width: 1200px) {
  .merchant-page {
    padding: var(--spacing-lg);
  }
}

@media (max-width: 768px) {
  .merchant-page { padding: var(--spacing-md); }

  .search-wrapper { width: 100%; }
  .stats-grid { grid-template-columns: 1fr; }
  .stat-value { font-size: 28px; }
  .header-filters { flex-direction: column; gap: 8px; }
  .filter-select { width: 100%; }
  .modal-content { width: 96%; margin: 16px; }
}
</style>
