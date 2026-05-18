<template>
  <div class="merchant-page">
    <div class="page-container">
      <PageHeader title="订单管理" description="管理您的所有订单，处理发货和售后。" />

      <div class="saas-card" style="margin-bottom: var(--spacing-lg); padding: 0;">
        <div class="status-tabs">
          <button :class="['tab', { active: activeStatus === 'all' }]" @click="setActiveStatus('all')">全部 <span class="tab-badge">{{ statusCounts.total || 0 }}</span></button>
          <button :class="['tab', { active: activeStatus === 'pending' }]" @click="setActiveStatus('pending')">待付款 <span class="tab-badge">{{ statusCounts.pending || 0 }}</span></button>
          <button :class="['tab', { active: activeStatus === 'shipping' }]" @click="setActiveStatus('shipping')">待发货 <span class="tab-badge primary">{{ statusCounts.shipping || 0 }}</span></button>
          <button :class="['tab', { active: activeStatus === 'shipped' }]" @click="setActiveStatus('shipped')">已发货 <span class="tab-badge">{{ statusCounts.shipped || 0 }}</span></button>
          <button :class="['tab', { active: activeStatus === 'refund' }]" @click="setActiveStatus('refund')">退款/售后 <span class="tab-badge warning">{{ statusCounts.refund || 0 }}</span></button>
          <button :class="['tab', { active: activeStatus === 'refunded' }]" @click="setActiveStatus('refunded')">已退款 <span class="tab-badge">{{ statusCounts.refunded || 0 }}</span></button>
          <button :class="['tab', { active: activeStatus === 'completed' }]" @click="setActiveStatus('completed')">已完成 <span class="tab-badge">{{ statusCounts.completed || 0 }}</span></button>
          <button :class="['tab', { active: activeStatus === 'cancelled' }]" @click="setActiveStatus('cancelled')">已取消 <span class="tab-badge">{{ statusCounts.cancelled || 0 }}</span></button>
        </div>
      </div>

      <FilterBar>
        <div class="saas-filter-group">
          <span class="saas-filter-label">订单搜索</span>
          <div class="search-input-wrapper">
            <input v-model="searchParams.keyword" class="saas-input" placeholder="输入订单号或商品名称" type="text" />
            <span class="material-symbols-outlined search-icon">search</span>
          </div>
        </div>
        <div class="saas-filter-group">
          <span class="saas-filter-label">下单时间范围</span>
          <div class="date-range">
            <input v-model="searchParams.startDate" class="saas-input" type="date" />
            <span class="date-sep">至</span>
            <input v-model="searchParams.endDate" class="saas-input" type="date" />
          </div>
        </div>
        <div class="saas-filter-group">
          <span class="saas-filter-label">支付方式</span>
          <select v-model="searchParams.paymentMethod" class="saas-select">
            <option value="">全部方式</option>
            <option value="wechat">微信支付</option>
            <option value="alipay">支付宝</option>
          </select>
        </div>
        <div class="saas-filter-group" style="flex-direction: row; align-items: flex-end;">
          <button class="saas-btn saas-btn-primary" @click="fetchOrders">
            <span class="material-symbols-outlined">search</span>
            查询
          </button>
          <button class="saas-btn saas-btn-outline" @click="resetFilters">重置</button>
        </div>
      </FilterBar>

      <!-- Table Controls -->
      <div class="table-controls">
        <div class="controls-left">
          <p class="result-count">当前展示 <span class="count">{{ orders.length }}</span> 条符合条件的订单</p>
        </div>
      </div>

      <!-- Order Table -->
      <div class="saas-table-wrapper">
        <table class="saas-table">
          <thead>
            <tr>
              <th>商品信息</th>
              <th>单价/数量</th>
              <th>售后状态</th>
              <th>订单状态</th>
              <th>商户收入</th>
              <th>买家信息</th>
              <th class="text-right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in orders" :key="order.id" class="table-row">
              <td>
                <div class="product-cell">
                  <img v-if="order.goodsImg" class="product-image" :src="getGoodsImgUrl(order.goodsImg)" :alt="order.goodsName" @error="handleImgError" />
                  <div v-else class="product-image-placeholder">
                    <span class="material-symbols-outlined">shopping_bag</span>
                  </div>
                  <div class="product-info">
                    <p class="product-name">{{ order.goodsName }}</p>
                    <p class="product-order-id">订单号: {{ order.orderNo }}</p>
                    <p class="product-date">{{ formatDateTime(order.createTime) }}</p>
                  </div>
                </div>
              </td>
              <td>
                <p class="price">¥{{ order.price?.toFixed(2) || '0.00' }}</p>
                <p class="quantity">x {{ order.num || 1 }}</p>
              </td>
              <td>
                <div v-if="order.refundStatus && order.refundStatus !== '无'" :class="['refund-badge', { 'refunding': order.refundStatus === '退款中', 'rejected': order.refundStatus === '已拒绝' }]">
                  {{ order.refundStatus }}
                </div>
                <span v-else class="status-text">无</span>
              </td>
              <td>
                <div :class="['status-badge', getStatusClass(order.status)]">
                  <span v-if="order.status === '待发货'" class="status-dot"></span>
                  <span>{{ order.status }}</span>
                </div>
              </td>
              <td>
                <p :class="['merchant-income', { zero: !order.sellerIncome || order.sellerIncome === 0 }]">
                  ¥{{ order.sellerIncome ? Number(order.sellerIncome).toFixed(2) : ((order.totalAmount || 0) - (order.totalAmount || 0) * 0.08).toFixed(2) }}
                </p>
                <p v-if="order.platformFee && Number(order.platformFee) > 0" class="platform-fee-tip">
                  佣金: ¥{{ Number(order.platformFee).toFixed(2) }}
                </p>
              </td>
              <td>
                <p class="buyer-name">{{ order.userName || '匿名用户' }}</p>
                <p class="buyer-phone">{{ order.phone || '-' }}</p>
                <p class="buyer-address" v-if="order.fullAddress || (order.province && order.city)">
                  {{ order.fullAddress || `${order.province}${order.city}${order.district}${order.addressDetail}` }}
                </p>
                <p class="buyer-address" v-else-if="order.consignee">
                  收货人：{{ order.consignee }}
                </p>
              </td>
              <td class="text-right">
                <div class="action-buttons">
                <button v-if="order.status === '待发货' && (!order.refundStatus || order.refundStatus === '无' || order.refundStatus === '已拒绝')" class="action-btn ship-btn" @click="handleShip(order)">发货</button>
                <button v-else-if="order.status !== '已退款' && order.status !== '已完成' && order.status !== '已取消' && order.refundStatus && order.refundStatus !== '无' && order.refundStatus !== '已拒绝' && order.refundStatus !== '已同意'" class="action-btn outline" @click="handleRefund(order)">处理售后</button>
                <button v-else-if="order.status !== '已退款' && order.status !== '已完成' && order.status !== '已取消'" class="action-btn disabled" disabled>{{ getActionButtonText(order.status) }}</button>
                <button class="action-link" @click="viewOrderDetail(order)">订单详情</button>
                <button v-if="order.status === '待发货' && (!order.refundStatus || order.refundStatus === '无' || order.refundStatus === '已拒绝')" class="action-link" @click="editAddress(order)">修改地址</button>
              </div>
              </td>
            </tr>
            <tr v-if="orders.length === 0">
              <td colspan="7" class="empty-state">
                <span class="material-symbols-outlined">receipt_long</span>
                <p>暂无订单数据</p>
              </td>
            </tr>
          </tbody>
        </table>

        <!-- 地址修改对话框 -->
        <el-dialog
          v-model="addressDialogVisible"
          title="修改收货地址"
          width="500px"
          :close-on-click-modal="false"
        >
          <div class="address-form">
            <el-form :model="addressForm" label-width="100px">
              <el-form-item label="收货人" prop="consignee">
                <el-input v-model="addressForm.consignee" placeholder="请输入收货人姓名" />
              </el-form-item>
              <el-form-item label="联系电话" prop="phone">
                <el-input v-model="addressForm.phone" placeholder="请输入联系电话" />
              </el-form-item>
              <el-form-item label="所在地区" prop="province">
                <el-input v-model="addressForm.province" placeholder="请输入省份/城市/区县，如：四川省成都市武侯区" />
              </el-form-item>
              <el-form-item label="详细地址" prop="addressDetail">
                <el-input type="textarea" v-model="addressForm.addressDetail" placeholder="请输入详细地址（街道、门牌号等）" :rows="3" />
              </el-form-item>
            </el-form>
          </div>
          <template #footer>
            <el-button @click="addressDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="saveAddress">保存修改</el-button>
          </template>
        </el-dialog>

        <div class="saas-pagination">
          <div class="page-size">
            <select v-model="pageSize" class="saas-select" style="width: auto; height: 36px;" @change="fetchOrders">
              <option :value="10">10 条/页</option>
              <option :value="20">20 条/页</option>
              <option :value="50">50 条/页</option>
            </select>
          </div>
          <div class="pagination">
            <!-- 上一页按钮 -->
            <button class="page-btn arrow" @click="changePage(currentPage - 1)" :disabled="currentPage === 1">
              <span class="material-symbols-outlined">chevron_left</span>
            </button>
            
            <!-- 页码按钮 -->
            <button 
              v-for="page in getPageNumbers()" 
              :key="page"
              :class="['page-btn', { active: currentPage === page, dots: page === '...' }]"
              @click="page !== '...' && changePage(page)"
            >
              {{ page }}
            </button>
            
            <!-- 下一页按钮 -->
            <button class="page-btn arrow" @click="changePage(currentPage + 1)" :disabled="currentPage === totalPages">
              <span class="material-symbols-outlined">chevron_right</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 售后处理对话框 -->
    <el-dialog v-model="refundDialogVisible" title="售后处理" width="600px" :close-on-click-modal="false">
      <div class="refund-info-section">
        <div class="refund-info-card">
          <h4 class="refund-title">退款信息</h4>
          <div class="refund-detail-row">
            <span class="refund-label">订单号：</span>
            <span class="refund-value">{{ currentRefundOrder?.orderNo }}</span>
          </div>
          <div class="refund-detail-row">
            <span class="refund-label">退款类型：</span>
            <span class="refund-value">{{ currentRefundOrder?.refundType === 'only_refund' ? '仅退款' : '退货退款' }}</span>
          </div>
          <div class="refund-detail-row">
            <span class="refund-label">当前状态：</span>
            <el-tag :type="currentRefundOrder?.refundStatus === '待审核' ? 'warning' : 'info'" size="small">{{ currentRefundOrder?.refundStatus }}</el-tag>
          </div>
          <div class="refund-detail-row" v-if="currentRefundOrder?.refundReason">
            <span class="refund-label">退款原因：</span>
            <span class="refund-value">{{ currentRefundOrder.refundReason }}</span>
          </div>
          <div class="refund-detail-row">
            <span class="refund-label">退款金额：</span>
            <span class="refund-value refund-amount">¥ {{ (currentRefundOrder?.totalAmount || 0).toFixed(2) }}</span>
          </div>
        </div>
      </div>

      <el-divider />

      <div class="audit-action-section">
        <h4 class="audit-title">请选择处理方式</h4>
        <el-radio-group v-model="refundAuditForm.auditResult" class="audit-radio-group">
          <div :class="['audit-option', { active: refundAuditForm.auditResult === 'agree' }]" @click="refundAuditForm.auditResult = 'agree'">
            <span class="option-radio">
              <span :class="['radio-circle', { checked: refundAuditForm.auditResult === 'agree' }]"></span>
            </span>
            <div class="option-content">
              <span class="option-title">同意{{ currentRefundOrder?.refundType === 'only_refund' ? '退款' : '退货退款' }}</span>
              <span class="option-desc">将原路退回用户支付金额</span>
            </div>
          </div>
          <div :class="['audit-option', { active: refundAuditForm.auditResult === 'reject' }]" @click="refundAuditForm.auditResult = 'reject'">
            <span class="option-radio">
              <span :class="['radio-circle', { checked: refundAuditForm.auditResult === 'reject' }]"></span>
            </span>
            <div class="option-content">
              <span class="option-title">拒绝申请</span>
              <span class="option-desc">需要填写拒绝原因</span>
            </div>
          </div>
        </el-radio-group>

        <div v-if="refundAuditForm.auditResult === 'reject'" class="reject-reason-section">
          <el-form label-width="80px">
            <el-form-item label="拒绝原因" required>
              <el-select v-model="refundAuditForm.rejectReason" placeholder="请选择拒绝原因" style="width: 100%" size="large">
                <el-option label="商品质量问题，但已协商解决" value="商品质量问题，但已协商解决" />
                <el-option label="非商品本身问题" value="非商品本身问题" />
                <el-option label="买家误操作或反悔" value="买家误操作或反悔" />
                <el-option label="未收到退货商品" value="未收到退货商品" />
                <el-option label="退货商品不符合要求" value="退货商品不符合要求" />
                <el-option label="其他原因" value="其他原因" />
              </el-select>
            </el-form-item>
            <el-form-item label="补充说明">
              <el-input type="textarea" v-model="refundAuditForm.rejectRemark" placeholder="可补充说明（选填）" :rows="3" maxlength="200" show-word-limit size="large" />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer-buttons">
          <el-button size="large" @click="refundDialogVisible = false" class="cancel-btn">取 消</el-button>
          <el-button type="primary" size="large" @click="submitRefundAudit" :loading="refundSubmitting" :disabled="canSubmitRefund" class="confirm-btn">
            确认处理
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { useRouter } from 'vue-router'
import { PageHeader, FilterBar } from '@/components/common'

// 响应式数据
const orders = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const activeStatus = ref('all')

// 路由实例
const router = useRouter()

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return dateTime.replace('T', ' ')
}

// 地址修改对话框
const addressDialogVisible = ref(false)
const currentOrder = ref(null)

// 售后处理对话框
const refundDialogVisible = ref(false)
const currentRefundOrder = ref(null)
const refundSubmitting = ref(false)

// 地址表单
const addressForm = ref({
  consignee: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  addressDetail: ''
})

// 售后审核表单
const refundAuditForm = ref({
  auditResult: 'agree',
  rejectReason: '',
  rejectRemark: ''
})

// 省份数据
const provinces = ref([
  '北京市', '天津市', '河北省', '山西省', '内蒙古自治区',
  '辽宁省', '吉林省', '黑龙江省', '上海市', '江苏省',
  '浙江省', '安徽省', '福建省', '江西省', '山东省',
  '河南省', '湖北省', '湖南省', '广东省', '广西壮族自治区',
  '海南省', '重庆市', '四川省', '贵州省', '云南省',
  '西藏自治区', '陕西省', '甘肃省', '青海省', '宁夏回族自治区',
  '新疆维吾尔自治区', '台湾省', '香港特别行政区', '澳门特别行政区'
])

// 城市数据（简化示例）
const citiesMap = {
  '北京市': ['东城区', '西城区', '朝阳区', '海淀区', '丰台区', '石景山区'],
  '上海市': ['黄浦区', '徐汇区', '长宁区', '静安区', '普陀区', '虹口区', '杨浦区'],
  '广东省': ['广州市', '深圳市', '珠海市', '汕头市', '佛山市', '韶关市'],
  '四川省': ['成都市', '自贡市', '攀枝花市', '泸州市', '德阳市', '绵阳市'],
  '浙江省': ['杭州市', '宁波市', '温州市', '嘉兴市', '湖州市', '绍兴市'],
  '江苏省': ['南京市', '无锡市', '徐州市', '常州市', '苏州市', '南通市'],
  '山东省': ['济南市', '青岛市', '淄博市', '枣庄市', '东营市', '烟台市'],
  '湖北省': ['武汉市', '黄石市', '十堰市', '宜昌市', '襄阳市', '鄂州市'],
  '湖南省': ['长沙市', '株洲市', '湘潭市', '衡阳市', '邵阳市', '岳阳市'],
  '福建省': ['福州市', '厦门市', '莆田市', '三明市', '泉州市', '漳州市']
}

const cities = ref([])
const districts = ref(['城区', '郊区', '县1', '县2', '开发区'])

const onProvinceChange = () => {
  cities.value = citiesMap[addressForm.value.province] || []
  addressForm.value.city = ''
}

const onCityChange = () => {
  districts.value = ['城区', '郊区', '县1', '县2', '开发区']
}

// 状态统计
const statusCounts = ref({
  total: 0,
  pending: 0,
  shipping: 0,
  shipped: 0,
  completed: 0,
  refund: 0,
  refunded: 0,
  cancelled: 0
})

// 搜索参数
const searchParams = ref({
  keyword: '',
  status: '',
  startDate: '',
  endDate: '',
  paymentMethod: ''
})

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value)
})

// 生成页码数组
const getPageNumbers = () => {
  const pages = []
  const total = totalPages.value
  const current = currentPage.value
  
  // 总是显示第1页
  pages.push(1)
  
  // 如果总页数小于等于 5，显示所有页码
  if (total <= 5) {
    for (let i = 2; i <= total; i++) {
      pages.push(i)
    }
  } else {
    // 显示当前页附近的页码
    const start = Math.max(2, current - 2)
    const end = Math.min(total - 1, current + 2)
    
    // 如果开始页大于 2，添加省略号
    if (start > 2) {
      pages.push('...')
    }
    
    // 添加中间的页码
    for (let i = start; i <= end; i++) {
      pages.push(i)
    }
    
    // 如果结束页小于总页数 - 1，添加省略号
    if (end < total - 1) {
      pages.push('...')
    }
    
    // 总是显示最后一页
    pages.push(total)
  }
  
  return pages
}

// 页面加载时获取订单数据
onMounted(() => {
  fetchOrders()
})

// 获取订单数据
const fetchOrders = async () => {
  loading.value = true
  try {
    const countsResponse = await request.get('/api/merchant/orders/counts')
    
    if (countsResponse.code === '200' && countsResponse.data) {
      statusCounts.value = countsResponse.data
      console.log('订单统计数据:', countsResponse.data)
    }
    
    // 再获取当前页的数据
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }

    // 搜索关键词：支持订单号或商品名称
    if (searchParams.value.keyword && searchParams.value.keyword.trim()) {
      params.keyword = searchParams.value.keyword.trim()
    }

    // 状态过滤
    if (activeStatus.value !== 'all') {
      const statusMap = {
        pending: '待付款',
        shipping: '待发货',
        shipped: '已发货',
        completed: '已完成',
        refund: '退款',
        refunded: '已退款',
        cancelled: '已取消'
      }
      params.status = statusMap[activeStatus.value]
    }

    // 支付方式过滤
    if (searchParams.value.paymentMethod && searchParams.value.paymentMethod !== '全部方式') {
      params.paymentMethod = searchParams.value.paymentMethod
    }
    
    // 时间范围过滤
    if (searchParams.value.startDate) {
      params.startDate = searchParams.value.startDate
    }
    if (searchParams.value.endDate) {
      params.endDate = searchParams.value.endDate
    }
    
    console.log('查询参数:', params)
    
    const response = await request.get('/api/merchant/orders', { params })
    
    console.log('查询响应:', response)
    
    if (response.code === '200') {
      orders.value = response.data.list || []
      total.value = response.data.total || 0
      console.log('订单列表:', response.data.list?.length, '条, 总数:', response.data.total)
    } else {
      ElMessage.error('获取订单失败: ' + response.msg)
    }
  } catch (error) {
    console.error('获取订单失败:', error)
    ElMessage.error('网络错误，请重试')
  } finally {
    loading.value = false
  }
}

// 切换页码
const changePage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    fetchOrders()
  }
}

// 设置激活状态
const setActiveStatus = (status) => {
  activeStatus.value = status
  currentPage.value = 1
  fetchOrders()
}

// 重置筛选条件
const resetFilters = () => {
  searchParams.value = {
    keyword: '',
    status: '',
    startDate: '',
    endDate: '',
    paymentMethod: ''
  }
  activeStatus.value = 'all'
  currentPage.value = 1
  fetchOrders()
}

// 处理发货
const handleShip = async (order) => {
  try {
    const confirmResult = await ElMessageBox.confirm(
      `确认要发货订单 ${order.orderNo} 吗？`,
      '确认发货',
      {
        confirmButtonText: '确认发货',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await request.put(`/api/merchant/orders/deliver/${order.id}`)

    if (response.code === '200') {
      ElMessage.success('发货成功！已通知用户')
      fetchOrders()
    } else {
      ElMessage.error('发货失败: ' + response.msg)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发货失败:', error)
      ElMessage.error('网络错误，请重试')
    }
  }
}

// 处理售后
const handleRefund = (order) => {
  currentRefundOrder.value = order
  refundAuditForm.value = {
    auditResult: 'agree',
    rejectReason: '',
    rejectRemark: ''
  }
  refundDialogVisible.value = true
}

const canSubmitRefund = computed(() => {
  if (refundAuditForm.value.auditResult === 'reject') {
    return !refundAuditForm.value.rejectReason
  }
  return false
})

const submitRefundAudit = async () => {
  if (!refundAuditForm.value.auditResult) {
    ElMessage.warning('请选择处理方式')
    return
  }

  if (refundAuditForm.value.auditResult === 'reject' && !refundAuditForm.value.rejectReason) {
    ElMessage.warning('请选择拒绝原因')
    return
  }

  try {
    refundSubmitting.value = true

    const auditData = {
      id: currentRefundOrder.value.id,
      refundStatus: refundAuditForm.value.auditResult === 'agree' ? '已同意' : '已拒绝',
      rejectReason: refundAuditForm.value.auditResult === 'reject' ? refundAuditForm.value.rejectReason : null,
      rejectRemark: refundAuditForm.value.auditResult === 'reject' ? refundAuditForm.value.rejectRemark : null
    }

    const response = await request.put('/api/orders/auditRefund', auditData)

    if (response.code === '200') {
      const actionText = refundAuditForm.value.auditResult === 'agree' ? '同意' : '拒绝'
      ElMessage.success(`已${actionText}退款申请`)
      refundDialogVisible.value = false
      fetchOrders()
    } else {
      ElMessage.error('处理失败: ' + response.msg)
    }
  } catch (error) {
    console.error('处理售后失败:', error)
    ElMessage.error('网络错误，请重试')
  } finally {
    refundSubmitting.value = false
  }
}

// 查看订单详情
const viewOrderDetail = (order) => {
  router.push(`/merchant/orders/detail/${order.id}`)
}

// 修改地址
const editAddress = (order) => {
  currentOrder.value = order
  addressForm.value = {
    consignee: order.consignee || '',
    phone: order.phone || '',
    province: order.province || '',
    addressDetail: order.addressDetail || ''
  }
  addressDialogVisible.value = true
}

// 保存地址
const saveAddress = async () => {
  if (!addressForm.value.consignee || !addressForm.value.phone) {
    ElMessage.error('请填写收货人姓名和联系电话')
    return
  }
  
  if (!addressForm.value.province) {
    ElMessage.error('请填写所在地区')
    return
  }
  
  try {
    const response = await request.put('/api/orders/updateAddress', {
      id: currentOrder.value.id,
      consignee: addressForm.value.consignee,
      phone: addressForm.value.phone,
      province: addressForm.value.province,
      city: addressForm.value.province,
      district: addressForm.value.province,
      addressDetail: addressForm.value.addressDetail,
      fullAddress: `${addressForm.value.province}${addressForm.value.addressDetail}`
    })

    if (response.code === '200') {
      ElMessage.success('地址修改成功！')
      addressDialogVisible.value = false
      currentPage.value = 1
      setTimeout(() => {
        fetchOrders()
      }, 300)
    } else {
      ElMessage.error('地址修改失败: ' + response.msg)
    }
  } catch (error) {
    console.error('修改地址失败:', error)
    ElMessage.error('网络错误，请重试')
  }
}

// 获取状态样式类
const getStatusClass = (status) => {
  const statusMap = {
    '待付款': 'pending',
    '待发货': 'shipping',
    '已发货': 'shipped',
    '已完成': 'completed',
    '已取消': 'closed',
    '已退款': 'refunded'
  }
  return statusMap[status] || 'closed'
}

// 获取操作按钮文本
const getActionButtonText = (status) => {
  const textMap = {
    '已发货': '修改运单',
    '已完成': '查看详情',
    '已取消': '已关闭'
  }
  return textMap[status] || '操作'
}

// 处理图片加载错误
const handleImgError = (event) => {
  event.target.style.display = 'none'
}

// 获取商品图片URL
const getGoodsImgUrl = (imgPath) => {
  if (!imgPath) return ''
  if (imgPath.startsWith('http')) return imgPath
  if (imgPath.startsWith('/api/files/preview/')) return imgPath
  return '/api/files/preview/' + imgPath
}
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

.status-tabs {
  display: flex;
  gap: 0;
  overflow-x: auto;
  scrollbar-width: none;
  padding: 0 var(--spacing-lg);
}

.status-tabs::-webkit-scrollbar {
  display: none;
}

.tab {
  padding: var(--spacing-md) var(--spacing-md);
  font-size: var(--font-size-base);
  font-weight: 500;
  color: var(--color-text-secondary);
  background: transparent;
  border: none;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
  border-bottom: 2px solid transparent;
}

.tab:hover {
  color: var(--color-primary);
}

.tab.active {
  color: var(--color-primary);
  font-weight: 600;
  border-bottom-color: var(--color-primary);
}

.tab-badge {
  display: inline-block;
  margin-left: 6px;
  padding: 2px 8px;
  background: #F3F4F6;
  border-radius: 10px;
  font-size: var(--font-size-xs);
  font-weight: 600;
}

.tab-badge.primary {
  background: rgba(15, 92, 46, 0.1);
  color: var(--color-primary);
}

.tab-badge.warning {
  background: #FFFBEB;
  color: #D97706;
}

.search-input-wrapper {
  position: relative;
}

.search-input-wrapper .search-icon {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 18px;
  color: var(--color-text-muted);
  pointer-events: none;
}

.search-input-wrapper .saas-input {
  padding-right: 40px;
}

.date-range {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.date-sep {
  color: var(--color-text-muted);
  font-size: var(--font-size-sm);
}

.table-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-md);
}

.controls-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.result-count {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.result-count .count {
  font-weight: 700;
  color: var(--color-primary);
}

.product-cell {
  display: flex;
  gap: var(--spacing-md);
}

.product-image {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  background: #F3F4F6;
  object-fit: cover;
  flex-shrink: 0;
}

.product-image-placeholder {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  background: #F3F4F6;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.product-image-placeholder .material-symbols-outlined {
  font-size: 24px;
  color: var(--color-text-muted);
}

.product-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.product-name {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text-title);
}

.product-order-id {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.product-date {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.price {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: var(--color-text-title);
}

.quantity {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.status-text {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.refund-badge {
  display: inline-flex;
  padding: 4px 10px;
  background: #FEF2F2;
  color: #DC2626;
  border-radius: 20px;
  font-size: var(--font-size-xs);
  font-weight: 600;
}

.refund-badge.refunding {
  background: #FEF2F2;
  color: #DC2626;
}

.refund-badge.rejected {
  background: #F3F4F6;
  color: var(--color-text-muted);
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: var(--font-size-xs);
  font-weight: 600;
}

.status-badge.pending {
  background: #FFFBEB;
  color: #D97706;
}

.status-badge.shipping {
  background: #ECFDF5;
  color: #059669;
}

.status-badge.shipped {
  background: #EFF6FF;
  color: #2563EB;
}

.status-badge.completed {
  background: #ECFDF5;
  color: #059669;
}

.status-badge.closed {
  background: #F3F4F6;
  color: var(--color-text-secondary);
}

.status-badge.refunded {
  background: #FEF2F2;
  color: #DC2626;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--color-primary);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.merchant-income {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: var(--color-primary);
}

.merchant-income.zero {
  color: var(--color-text-muted);
}

.platform-fee-tip {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
  margin-top: 2px;
}

.buyer-name {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text-title);
}

.buyer-phone {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.buyer-address {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.text-right {
  text-align: right;
}

.action-buttons {
  display: flex;
  flex-direction: row;
  gap: var(--spacing-sm);
  align-items: center;
  justify-content: flex-end;
}

.action-btn {
  padding: 6px 16px;
  border-radius: var(--radius-sm);
  font-size: var(--font-size-sm);
  font-weight: 500;
  border: none;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
}

.action-btn.primary {
  background: var(--color-primary);
  color: white;
}

.action-btn.primary:hover {
  background: var(--color-primary-hover);
}

.action-btn.ship-btn {
  background: transparent;
  border: 1px solid var(--color-primary);
  color: var(--color-primary);
}

.action-btn.ship-btn:hover {
  background: var(--color-primary-light);
}

.action-btn.outline {
  background: transparent;
  border: 1px solid var(--border-color-light);
  color: var(--color-primary);
}

.action-btn.outline:hover {
  background: var(--color-primary-light);
}

.action-btn.disabled {
  background: #F3F4F6;
  color: var(--color-text-muted);
  cursor: not-allowed;
  border: none;
}

.action-link {
  background: transparent;
  border: none;
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--color-primary);
  cursor: pointer;
  transition: opacity 0.2s;
}

.action-link:hover {
  opacity: 0.8;
}

.pagination {
  display: flex;
  align-items: center;
  gap: 4px;
}

.page-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  background: transparent;
  border: 1px solid var(--border-color-light);
  font-size: var(--font-size-sm);
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  color: var(--color-text-body);
}

.page-btn:hover:not(:disabled):not(.dots) {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.page-btn.active {
  background: var(--color-primary);
  color: white;
  border-color: var(--color-primary);
}

.page-btn.arrow:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-btn.dots {
  background: transparent;
  cursor: default;
  border: none;
  font-weight: normal;
}

.page-btn .material-symbols-outlined {
  font-size: 16px;
}

.empty-state {
  text-align: center;
  padding: var(--spacing-2xl);
  color: var(--color-text-muted);
}

.empty-state .material-symbols-outlined {
  font-size: 48px;
  margin-bottom: var(--spacing-md);
  opacity: 0.5;
}

.empty-state p {
  font-size: var(--font-size-md);
}

.address-form {
  padding: var(--spacing-sm) 0;
}

.address-form :deep(.el-form-item) {
  margin-bottom: 10px;
}

.address-form :deep(.el-form-item__content) {
  margin-top: 10px;
}

:deep(.el-dialog__footer) .el-button {
  min-width: 100px;
}

.refund-info-section {
  margin-bottom: var(--spacing-md);
}

.refund-info-card {
  background: #FFFBEB;
  border: 1px solid #FDE68A;
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
}

.refund-title {
  margin: 0 0 var(--spacing-md);
  font-size: var(--font-size-md);
  font-weight: 600;
  color: #92400E;
}

.refund-detail-row {
  display: flex;
  align-items: center;
  margin-bottom: var(--spacing-sm);
}

.refund-label {
  color: var(--color-text-secondary);
  font-size: var(--font-size-sm);
  min-width: 85px;
}

.refund-value {
  color: var(--color-text-title);
  font-size: var(--font-size-sm);
  font-weight: 500;
}

.refund-amount {
  color: #DC2626;
  font-weight: 700;
  font-size: var(--font-size-xl) !important;
}

.audit-action-section {
  padding: var(--spacing-sm) 0;
}

.audit-title {
  margin: 0 0 var(--spacing-lg);
  font-size: var(--font-size-md);
  font-weight: 600;
  color: var(--color-text-title);
}

.audit-radio-group {
  width: 100%;
  display: flex;
  justify-content: space-between;
  gap: var(--spacing-md);
}

.audit-option {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: var(--spacing-lg);
  border: 2px solid var(--border-color-light);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all 0.2s ease;
  background: white;
  flex: 1;
}

.audit-option:hover {
  border-color: #93C5FD;
  background: #F0F9FF;
}

.audit-option.active {
  border-color: #3B82F6;
  background: #EFF6FF;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.option-radio {
  display: flex;
  align-items: center;
  padding-top: 4px;
}

.radio-circle {
  width: 20px;
  height: 20px;
  border: 2px solid #D1D5DB;
  border-radius: 50%;
  position: relative;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.radio-circle.checked {
  border-color: #3B82F6;
  background: #3B82F6;
}

.radio-circle.checked::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 8px;
  height: 8px;
  background: white;
  border-radius: 50%;
}

.option-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}

.option-title {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text-title);
}

.option-desc {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.reject-reason-section {
  margin-top: var(--spacing-lg);
  padding: var(--spacing-lg);
  background: #FEF2F2;
  border: 1px solid #FECACA;
  border-radius: var(--radius-lg);
}

.reject-reason-section :deep(.el-form-item) {
  margin-bottom: var(--spacing-md);
}

.reject-reason-section :deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

.dialog-footer-buttons {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-md);
  padding-top: var(--spacing-sm);
}

.cancel-btn,
.confirm-btn {
  min-width: 140px !important;
  height: 44px !important;
  font-size: var(--font-size-md) !important;
  font-weight: 500 !important;
  border-radius: var(--radius-md) !important;
}

.cancel-btn {
  background: #F3F4F6;
  border-color: #D1D5DB;
  color: var(--color-text-body);
}

.cancel-btn:hover {
  background: #E5E7EB;
}

.confirm-btn {
  box-shadow: 0 4px 6px -1px rgba(59, 130, 246, 0.3);
}

@media (max-width: 1200px) {
  .merchant-page {
    padding: var(--spacing-lg);
  }

  .product-cell {
    flex-direction: column;
    gap: var(--spacing-sm);
  }

  .product-image {
    width: 44px;
    height: 44px;
  }
}

@media (max-width: 768px) {
  .merchant-page {
    padding: var(--spacing-md);
  }
}
</style>