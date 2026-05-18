<template>
  <div class="order-management-container">
    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 头部区域 -->
      <header class="content-header">
        <div class="header-text">
          <h2 class="page-title">订单管理</h2>
          <p class="page-subtitle">查看并追踪您的每一次新鲜馈赠</p>
        </div>
        <!-- 移动端搜索栏 -->
        <div class="mobile-search-wrapper">
          <span class="material-symbols-outlined mobile-search-icon">search</span>
          <input
            v-model="searchOrderId"
            type="text"
            placeholder="搜索订单号或商品名称..."
            class="mobile-search-input"
            @keyup.enter="handleSearch"
          />
        </div>
        <!-- 桌面端搜索栏 -->
        <div class="desktop-search">
          <div class="search-container">
            <span class="material-symbols-outlined search-icon">search</span>
            <input
              v-model="searchOrderId"
              type="text"
              placeholder="搜索订单号或商品名称..."
              class="search-input"
              @keyup.enter="handleSearch"
            />
            <button class="search-btn" @click="handleSearch">
              搜索
            </button>
          </div>
        </div>
      </header>

      <!-- 状态筛选选项卡 -->
      <div class="filter-tabs">
        <button
          v-for="tab in filterTabs"
          :key="tab.value"
          :class="['filter-tab', { active: activeFilter === tab.value }]"
          @click="activeFilter = tab.value; handleFilterChange()"
        >
          {{ tab.label }}
        </button>
      </div>

      <!-- 订单列表 -->
      <div v-if="data.loading" class="loading-container">
        <div class="loading-spinner"></div>
        <p class="loading-text">加载订单中...</p>
      </div>
      <div class="orders-grid" v-else>
        <!-- 订单卡片 -->
        <div class="order-card" v-for="order in data.tableData" :key="order.id" @click="handleRowClick(order)">
          <div class="order-header">
            <div class="order-status-container">
              <span :class="['order-status', getStatusClass(order)]">{{ getDisplayStatus(order) }}</span>
            </div>
            <div class="order-info">
              <span class="order-label">订单编号</span>
              <h3 class="order-id">{{ order.orderNo }}</h3>
              <p class="order-date">{{ formatDate(order.time) }}</p>
            </div>
          </div>
          <div class="order-product">
            <div class="product-image">
              <img :src="getImageUrl(order.goodsImg)" :alt="order.goodsName" @error="handleImageError" />
            </div>
            <div class="product-details">
              <p class="product-name">{{ order.goodsName }}</p>
              <p class="product-desc">{{ getProductDesc(order) }}</p>
            </div>
          </div>
          <div class="order-footer">
            <div class="amount-section">
              <span class="amount-label">订单金额</span>
              <span class="amount-value">¥{{ (order.totalAmount || ((order.price || 0) * (order.num || 0))).toFixed(2) }}</span>
            </div>
            <div class="action-buttons-group">
              <template v-if="data.user.role === 'USER'">
                <button v-if="order.status === '待支付' && !order.refundStatus" class="action-btn primary" @click.stop="payOrder(order)">
                  立即支付
                </button>
                <button v-if="order.status === '待支付' && !order.refundStatus" class="action-btn secondary" @click.stop="cancelOrder(order)">
                  取消订单
                </button>
                <button v-if="order.status === '待发货' && !order.refundStatus" class="action-btn secondary" @click.stop="applyRefund(order)">
                  申请退款
                </button>
                <button v-if="order.status === '待发货' && !order.refundStatus" class="action-btn primary" @click.stop="contactService(order)">
                  联系客服
                </button>
                <button v-if="order.status === '已发货' && !order.refundStatus" class="action-btn secondary" @click.stop="applyRefund(order)">
                  申请退款
                </button>
                <button v-if="order.status === '已发货' && !order.refundStatus" class="action-btn primary" @click.stop="confirmReceipt(order)">
                  确认收货
                </button>
                <button v-if="order.status === '已完成' && !order.refundStatus" class="action-btn secondary" @click.stop="applyRefund(order)">
                  申请售后
                </button>
                <button v-if="order.status === '已完成' && !order.refundStatus" class="action-btn primary" @click.stop="goToComment(order)">
                  评价得积分
                </button>
                <button v-if="order.status === '已完成' && !order.refundStatus" class="action-btn secondary" @click.stop="rebuy(order)">
                  再次购买
                </button>
                <button v-if="order.status === '已取消'" class="action-btn secondary" @click.stop="handleDelete(order.id)">
                  删除订单
                </button>
                <button v-if="order.status === '已取消'" class="action-btn primary" @click.stop="rebuy(order)">
                  再次购买
                </button>
                <button v-if="order.status === '已退款'" class="action-btn primary" @click.stop="rebuy(order)">
                  再次购买
                </button>
                <button v-if="order.refundStatus === '待审核'" class="action-btn secondary" @click.stop="cancelRefund(order)">
                  取消退款
                </button>
                <button v-if="order.refundStatus === '待审核' || order.refundStatus === '已拒绝'" class="action-btn secondary" @click.stop="viewRefundDetail(order)">
                  查看详情
                </button>
                <button v-if="order.refundStatus === '已拒绝'" class="action-btn primary" @click.stop="reApplyRefund(order)">
                  重新申请
                </button>
              </template>
              <template v-if="data.user.role === 'ADMIN'">
                <button v-if="order.status === '待发货' && !order.refundStatus" class="action-btn primary" @click.stop="deliver(order)">
                  发货
                </button>
                <button v-if="order.refundStatus === '待审核'" class="action-btn secondary" @click.stop="auditRefund(order)">
                  审核退款
                </button>
                <button class="action-btn secondary" @click.stop="handleDelete(order.id)">
                  删除
                </button>
              </template>
            </div>
          </div>
        </div>
        
        <!-- 空订单提示 -->
        <div v-if="data.tableData.length === 0" class="empty-orders">
          <span class="material-symbols-outlined empty-icon">receipt_long</span>
          <p class="empty-text">暂无订单记录</p>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-container" v-if="data.total > 0">
        <el-pagination
            layout="total, sizes, prev, pager, next"
            v-model:page-size="data.pageSize"
            v-model:current-page="data.pageNum"
            :total="data.total"
            @current-change="handleCurrentChange"
            @size-change="handleSizeChange"
            :page-sizes="[8, 12, 16, 20]"
        />
      </div>
    </div>

    <!-- 退款申请对话框 -->
    <el-dialog v-model="data.refundVisible" title="申请退款" width="500px">
      <el-form :model="data.refundForm" label-width="100px">
        <el-form-item label="退款原因">
          <el-select v-model="data.refundForm.refundReason" placeholder="请选择退款原因" style="width: 100%; margin-left: 5px;">
            <el-option label="不想要了" value="不想要了"></el-option>
            <el-option label="商品与描述不符" value="商品与描述不符"></el-option>
            <el-option label="商品质量问题" value="商品质量问题"></el-option>
            <el-option label="商品损坏" value="商品损坏"></el-option>
            <el-option label="发错货/漏发" value="发错货/漏发"></el-option>
            <el-option label="物流太慢" value="物流太慢"></el-option>
            <el-option label="其他原因" value="其他原因"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="详细说明" v-if="data.refundForm.refundReason === '其他原因'">
          <el-input 
            v-model="data.refundForm.refundDetail" 
            type="textarea" 
            :rows="3"
            placeholder="请详细描述退款原因"
          ></el-input>
        </el-form-item>
        <el-form-item label="退款方式">
          <div style="font-size: 14px; line-height: 1.5; margin-left: 5px;">
            <span v-if="data.refundForm.refundType === 'wechat'" style="color: #e74c3c;">微信支付原路退回</span>
            <span v-else-if="data.refundForm.refundType === 'alipay'" style="color: #e74c3c;">支付宝原路退回</span>
            <span v-else-if="data.refundForm.refundType === 'bank'" style="color: #e74c3c;">银行卡原路退回</span>
          </div>
        </el-form-item>
        <el-form-item label="退款金额">
          <span style="color: #e74c3c; font-size: 18px; font-weight: bold;">
            ¥{{ ((data.refundForm.price || 0) * (data.refundForm.num || 0)).toFixed(2) }}
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.refundVisible = false" style="width: 120px; height: 36px;">取消</el-button>
        <el-button type="primary" @click="submitRefund" style="width: 120px; height: 36px;">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 审核退款对话框 -->
    <el-dialog v-model="data.auditVisible" title="审核退款" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单编号">{{ data.auditForm.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ data.auditForm.goodsName }}</el-descriptions-item>
        <el-descriptions-item label="退款原因">{{ data.auditForm.refundReason }}</el-descriptions-item>
        <el-descriptions-item label="退款金额">
          <span style="color: #e74c3c; font-weight: bold;">¥{{ ((data.auditForm.price || 0) * (data.auditForm.num || 0)).toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="退款方式">
          <span v-if="data.auditForm.paymentMethod === 'wechat'">微信支付</span>
          <span v-else-if="data.auditForm.paymentMethod === 'alipay'">支付宝</span>
          <span v-else-if="data.auditForm.paymentMethod === 'bank'">银行卡</span>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ data.auditForm.refundTime }}</el-descriptions-item>
      </el-descriptions>
      <el-form :model="data.auditForm" label-width="100px" style="margin-top: 20px;">
        <el-form-item label="审核结果">
          <el-radio-group v-model="data.auditForm.refundStatus">
            <el-radio label="已同意">同意退款</el-radio>
            <el-radio label="已拒绝">拒绝退款</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="拒绝原因" v-if="data.auditForm.refundStatus === '已拒绝'">
          <el-input 
            v-model="data.auditForm.refundRejectReason" 
            type="textarea" 
            :rows="3"
            placeholder="请输入拒绝原因"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">确认审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref, computed, onMounted} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import {useRouter, useRoute} from "vue-router";

const router = useRouter()
const route = useRoute()

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  pageNum: 1,
  pageSize: 10,
  total: 0,
  tableData: [],
  queryType: 'orderNo',
  queryValue: null,
  refundVisible: false,
  refundForm: {},
  auditVisible: false,
  auditForm: {},
  loading: false
})

const searchOrderId = ref('')
const activeFilter = ref('all')
const filterTabs = [
  { label: '全部', value: 'all' },
  { label: '待付款', value: 'pending_payment' },
  { label: '待发货', value: 'pending_ship' },
  { label: '待收货', value: 'pending_receipt' },
  { label: '待评价', value: 'pending_review' },
  { label: '退换货', value: 'return_exchange' }
]

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getStatusClass = (order) => {
  if (order.refundStatus === '待审核') return 'status-refund-pending'
  if (order.refundStatus === '已拒绝') return 'status-refund-rejected'
  if (order.refundStatus === '已同意' || order.status === '已退款') return 'status-refunded'
  switch(order.status) {
    case '待支付': return 'status-pending-payment'
    case '待发货': return 'status-pending-ship'
    case '已发货': return 'status-pending-receipt'
    case '已完成': return 'status-completed'
    case '已取消': return 'status-canceled'
    case '已退款': return 'status-refunded'
    default: return ''
  }
}

const getDisplayStatus = (order) => {
  if (order.refundStatus === '待审核') return '退款售后'
  if (order.refundStatus === '已拒绝') return '退款被拒'
  if (order.refundStatus === '已同意' || order.status === '已退款') return '已退款'
  return order.status
}

const getProductDesc = (order) => {
  if (order.num > 1) {
    return `${order.num}件商品`
  }
  return '极速冷链 · 顺丰配送'
}

// 获取完整图片URL
const getImageUrl = (img) => {
  if (!img) {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }
  
  if (img.startsWith('http')) {
    return img
  }
  
  if (img.startsWith('/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${img}`
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${img}`
}

// 图片加载失败处理
const handleImageError = (event) => {
  event.target.src = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
}

const handleSearch = () => {
  const searchValue = searchOrderId.value.trim()
  if (searchValue) {
    // 自动判断搜索类型：如果是数字开头且长度符合订单编号格式，认为是订单编号
    // 订单编号通常是数字格式，如202604118427
    if (/^\d{12,}$/.test(searchValue)) {
      data.queryType = 'orderNo'
    } else {
      data.queryType = 'goodsName'
    }
    data.queryValue = searchValue
  } else {
    data.queryType = 'orderNo'
    data.queryValue = null
  }
  data.pageNum = 1
  load()
}

const handleFilterChange = () => {
  switch(activeFilter.value) {
    case 'all':
      data.queryType = 'orderNo'
      data.queryValue = null
      break
    case 'pending_payment':
      data.queryType = 'status'
      data.queryValue = '待支付'
      break
    case 'pending_receipt':
      data.queryType = 'status'
      data.queryValue = '已发货'
      break
    case 'pending_ship':
      data.queryType = 'status'
      data.queryValue = '待发货'
      break
    case 'pending_review':
      // 待评价使用特殊处理，在load函数中单独查询
      data.queryType = 'status'
      data.queryValue = null
      break
    case 'return_exchange':
      // 退换货使用refund_status字段筛选（只显示进行中的）
      data.queryType = 'refundStatus'
      data.queryValue = 'pending' // 表示待审核、已同意、退款中、退货中等状态
      break
  }
  data.pageNum = 1
  load()
}

const handleRowClick = (row) => {
  router.push({
    path: '/orderDetail',
    query: { id: row.id }
  })
}

const load = () => {
  if (data.loading) return
  data.loading = true
  console.log('=== 加载订单开始 ===')
  console.log('当前筛选状态:', activeFilter.value)
  console.log('用户角色:', data.user.role)
  // 待评价状态需要特殊处理，只显示未评价的订单
  if (activeFilter.value === 'pending_review' && data.user.role === 'USER') {
    console.log('加载待评价订单，用户ID:', data.user.id)
    request.get(`/api/comment/selectCanComment/${data.user.id}`).then(res => {
      console.log('待评价订单响应:', res)
      if (res.code === '200' && res.data) {
        // 确保数据唯一，避免重复订单
        const uniqueOrders = []
        const orderIds = new Set()
        
        res.data.forEach(order => {
          if (order && order.id && !orderIds.has(order.id)) {
            orderIds.add(order.id)
            // 添加状态字段，方便前端显示
            order.status = '已完成'
            uniqueOrders.push(order)
          }
        })
        
        data.tableData = uniqueOrders
        data.total = uniqueOrders.length
        console.log('待评价订单数量:', uniqueOrders.length)
      } else {
        data.tableData = []
        data.total = 0
        console.log('待评价订单为空')
      }
    }).catch(err => {
      console.error('加载待评价订单失败:', err)
      data.tableData = []
      data.total = 0
    }).finally(() => {
      data.loading = false
    })
  } else if (activeFilter.value === 'return_exchange') {
    // 退换货：只显示进行中的退款/退货订单（待审核、已同意、退款中、退货中）
    if (!data.user.id) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }
    const params = {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      userId: data.user.id
    }

    console.log('加载退换货订单参数:', params)
    request.get('/api/orders/selectRefundOrders', {
      params: params
    }).then(res => {
      console.log('退换货订单响应:', res)
      
      // 后端直接返回数组：{ code: "200", data: [order1, order2, ...] }
      const orderList = Array.isArray(res.data) ? res.data : (res.data?.list || [])
      
      if (orderList.length > 0) {
        const uniqueOrders = []
        const orderIds = new Set()
        
        orderList.forEach(order => {
          if (order && order.id && !orderIds.has(order.id)) {
            orderIds.add(order.id)
            uniqueOrders.push(order)
          }
        })
        
        data.tableData = uniqueOrders
        data.total = uniqueOrders.length
        console.log('退换货订单数量:', uniqueOrders.length)
      } else {
        data.tableData = []
        data.total = 0
      }
    }).catch(err => {
      console.error('加载退换货订单失败:', err)
      data.tableData = []
      data.total = 0
    }).finally(() => {
      data.loading = false
    })
  } else {
    const params = {
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }

    if (data.queryValue) {
      params[data.queryType] = data.queryValue
    }

    // 确保设置用户ID
    if (data.user.role === 'USER' && data.user.id) {
      params.userId = data.user.id
    } else if (data.user.role === 'USER') {
      ElMessage.warning('请先登录')
      router.push('/login')
      data.loading = false
      return
    }

    console.log('加载订单参数:', params)
    request.get('/api/orders/selectPage', {
      params: params
    }).then(res => {
      console.log('订单响应:', res)
      // 确保数据唯一，避免重复订单
      if (res.data?.list) {
        // 使用 Set 去重，基于订单ID
        const uniqueOrders = []
        const orderIds = new Set()
        
        res.data.list.forEach(order => {
          if (order && order.id && !orderIds.has(order.id)) {
            orderIds.add(order.id)
            uniqueOrders.push(order)
          }
        })
        
        data.tableData = uniqueOrders
        data.total = res.data.total || 0
        console.log('订单数量:', uniqueOrders.length)
        console.log('总订单数量:', res.data.total)
        console.log('订单列表:', uniqueOrders)
      } else {
        data.tableData = []
        data.total = 0
        console.log('订单为空')
      }
    }).catch(err => {
      console.error('加载订单失败:', err)
      data.tableData = []
      data.total = 0
    }).finally(() => {
      data.loading = false
    })
  }
  console.log('=== 加载订单结束 ===')
}

const payOrder = (row) => {
  // 显示支付方式选择对话框
  ElMessageBox.confirm(
    `<div style="padding: 20px 0;">
      <div style="margin-bottom: 16px;">请选择支付方式：</div>
      <div style="display: flex; gap: 16px; justify-content: center;">
        <div class="payment-option" style="padding: 12px 24px; border: 2px solid #e0e0e0; border-radius: 8px; cursor: pointer; text-align: center; min-width: 100px;" onclick="document.getElementById('payment-wechat').checked = true; this.style.borderColor = '#154212'; document.getElementById('payment-alipay').parentElement.style.borderColor = '#e0e0e0'; document.getElementById('payment-bank').parentElement.style.borderColor = '#e0e0e0';">
          <div style="font-weight: 600; color: #07c160; margin-bottom: 4px;">微信支付</div>
          <input type="radio" id="payment-wechat" name="payment" value="wechat" checked style="display: none;">
        </div>
        <div class="payment-option" style="padding: 12px 24px; border: 2px solid #e0e0e0; border-radius: 8px; cursor: pointer; text-align: center; min-width: 100px;" onclick="document.getElementById('payment-alipay').checked = true; this.style.borderColor = '#154212'; document.getElementById('payment-wechat').parentElement.style.borderColor = '#e0e0e0'; document.getElementById('payment-bank').parentElement.style.borderColor = '#e0e0e0';">
          <div style="font-weight: 600; color: #1677ff; margin-bottom: 4px;">支付宝</div>
          <input type="radio" id="payment-alipay" name="payment" value="alipay" style="display: none;">
        </div>
        <div class="payment-option" style="padding: 12px 24px; border: 2px solid #e0e0e0; border-radius: 8px; cursor: pointer; text-align: center; min-width: 100px;" onclick="document.getElementById('payment-bank').checked = true; this.style.borderColor = '#154212'; document.getElementById('payment-wechat').parentElement.style.borderColor = '#e0e0e0'; document.getElementById('payment-alipay').parentElement.style.borderColor = '#e0e0e0';">
          <div style="font-weight: 600; color: #ff9500; margin-bottom: 4px;">银行卡</div>
          <input type="radio" id="payment-bank" name="payment" value="bank" style="display: none;">
        </div>
      </div>
    </div>`,
    '选择支付方式',
    {
      type: 'info',
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      dangerouslyUseHTMLString: true,
      beforeClose: (action, instance, done) => {
        if (action === 'confirm') {
          const selectedPayment = document.querySelector('input[name="payment"]:checked')?.value
          if (selectedPayment) {
            request.post('/api/orders/pay', {
              orderId: row.id,
              paymentMethod: selectedPayment
            }).then(res => {
              if (res.code === '200') {
                ElMessage.success('支付成功')
                // 确保重置筛选条件，显示所有订单
                activeFilter.value = 'all'
                handleFilterChange()
                load()
                done()
              } else {
                ElMessage.error(res.msg || '支付失败')
                done()
              }
            }).catch(err => {
              console.error('支付失败:', err)
              ElMessage.error('支付失败，请重试')
              done()
            })
          } else {
            ElMessage.warning('请选择支付方式')
          }
        } else {
          done()
        }
      }
    }
  )
}

const cancelOrder = (row) => {
  ElMessageBox.confirm('确定取消该订单吗？取消后库存将恢复', '取消订单', { type: 'warning' }).then(() => {
    request.put(`/api/orders/cancel/${row.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('订单已取消')
        load()
      } else {
        ElMessage.error(res.msg || '取消失败')
      }
    })
  }).catch(() => {})
}

const applyRefund = (row) => {
  data.refundForm = {
    id: row.id,
    price: row.price,
    num: row.num,
    refundReason: '',
    refundDetail: '',
    refundType: row.paymentMethod || 'wechat'
  }
  data.refundVisible = true
}

const submitRefund = () => {
  if (!data.refundForm.refundReason) {
    ElMessage.warning('请选择退款原因')
    return
  }
  
  if (data.refundForm.refundReason === '其他原因' && !data.refundForm.refundDetail) {
    ElMessage.warning('请填写详细说明')
    return
  }
  
  const refundData = {
    id: data.refundForm.id,
    refundReason: data.refundForm.refundReason === '其他原因' 
      ? data.refundForm.refundDetail 
      : data.refundForm.refundReason
  }
  
  request.post('/api/orders/applyRefund', refundData).then(res => {
    if (res.code === '200') {
      ElMessage.success('退款申请已提交，请等待审核')
      data.refundVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '申请失败')
    }
  })
}

const cancelRefund = (row) => {
  ElMessageBox.confirm('确定取消退款申请吗？', '取消退款', { type: 'warning' }).then(() => {
    request.put(`/api/orders/cancelRefund/${row.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('退款申请已取消')
        load()
      } else {
        ElMessage.error(res.msg || '取消失败')
      }
    })
  }).catch(() => {})
}

const confirmReceipt = (row) => {
  ElMessageBox.confirm('确认已收到商品吗？', '确认收货', { type: 'info' }).then(() => {
    request.put(`/api/orders/confirmReceipt/${row.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('已确认收货')
        load()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    })
  }).catch(() => {})
}

const deliver = (row) => {
  ElMessageBox.confirm('确认发货吗？', '发货确认', { type: 'info' }).then(() => {
    request.put(`/api/orders/deliver/${row.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('发货成功')
        load()
      } else {
        ElMessage.error(res.msg || '发货失败')
      }
    })
  }).catch(() => {})
}

const auditRefund = (row) => {
  data.auditForm = {
    id: row.id,
    orderNo: row.orderNo,
    goodsName: row.goodsName,
    price: row.price,
    num: row.num,
    refundReason: row.refundReason,
    paymentMethod: row.paymentMethod,
    refundTime: row.refundTime,
    refundStatus: '已同意',
    refundRejectReason: ''
  }
  data.auditVisible = true
}

const submitAudit = () => {
  if (data.auditForm.refundStatus === '已拒绝' && !data.auditForm.refundRejectReason) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  
  request.put('/api/orders/auditRefund', data.auditForm).then(res => {
    if (res.code === '200') {
      ElMessage.success('审核完成')
      data.auditVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '审核失败')
    }
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/api/orders/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

const rebuy = (order) => {
  router.push({
    path: '/goodsDetail',
    query: { id: order.goodsId }
  })
}

const contactService = (order) => {
  ElMessage.info('客服功能开发中')
}

const viewLogistics = (order) => {
  ElMessage.info('查看物流功能开发中')
}

const goToComment = (order) => {
  router.push({
    path: '/commentPublish',
    query: { 
      goodsId: order.goodsId,
      goodsName: order.goodsName,
      goodsImg: order.goodsImg,
      price: order.price,
      orderId: order.id
    }
  })
}

const viewRefundDetail = (order) => {
  router.push({
    path: '/orderDetail',
    query: { id: order.id }
  })
}

const reApplyRefund = (order) => {
  data.refundForm = {
    id: order.id,
    price: order.price,
    num: order.num,
    refundReason: '',
    refundDetail: '',
    refundType: order.paymentMethod || 'wechat'
  }
  data.refundVisible = true
}

const goToHome = () => {
  router.push('/home')
}

const goToBuy = () => {
  router.push('/buy')
}

const goToCart = () => {
  router.push('/cart')
}

const goToAddress = () => {
  router.push('/address')
}

const goToProfile = () => {
  router.push('/profile')
}

const handleLogout = () => {
  localStorage.removeItem('system-user')
  router.push('/login')
}

// 页码变化
const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}

// 每页条数变化
const handleSizeChange = (pageSize) => {
  data.pageSize = pageSize
  data.pageNum = 1
  load()
}

onMounted(() => {
  // 检查是否有来自User页面的订单类型参数
  const typeFromQuery = route.query.type || route.query.Type
  if (typeFromQuery) {
    console.log('📦 接收到订单类型参数:', typeFromQuery)
    
    // 类型映射：User.vue的type → Orders.vue的filterTabs value
    const typeMapping = {
      'unpaid': 'pending_payment',
      'unshipped': 'pending_ship',
      'unreceived': 'pending_receipt',
      'unevaluated': 'pending_review',
      'refund': 'return_exchange'
    }
    
    if (typeMapping[typeFromQuery]) {
      activeFilter.value = typeMapping[typeFromQuery]
      console.log('✅ 设置筛选状态为:', activeFilter.value)
    }
  }
  
  // 调用handleFilterChange来更新查询参数，然后自动调用load()
  handleFilterChange()
})
</script>

<style scoped>
/* Google Fonts 导入 */
@import url('https://fonts.googleapis.com/css2?family=Epilogue:wght@700;800;900&family=Manrope:wght@400;500;600;700&display=swap');

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Manrope', sans-serif;
  background-color: #f4f4f0;
  color: #1b1c1a;
}

.order-management-container {
  min-height: 100vh;
  background-color: #f4f4f0;
  position: relative;
  --primary: #154212;
  --primary-container: #2d5a27;
  --on-primary: #ffffff;
  --on-surface: #1b1c1a;
  --on-surface-variant: #42493e;
  --surface: #faf9f5;
  --surface-container-lowest: #ffffff;
  --surface-container-low: #f4f4f0;
  --surface-container: #efeeea;
  --surface-container-high: #e9e8e4;
  --surface-container-highest: #e3e2df;
  --outline: #72796e;
  --outline-variant: #c2c9bb;
  --error: #ba1a1a;
  --tertiary: #715c00;
  --secondary-container: #ffca98;
  --on-secondary-container: #7a532a;
}

/* 主内容区域 */
.main-content {
  padding: 48px 24px 96px;
  background-color: white;
  box-shadow: -12px 0 32px rgba(0, 0, 0, 0.03);
  position: relative;
  min-height: 100vh;
  margin-left: 0;
}

@media (min-width: 1024px) {
  .main-content {
    padding: 48px 48px 48px;
  }
}

/* 头部 */
.content-header {
  margin-bottom: 48px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 24px;
}

@media (min-width: 768px) {
  .content-header {
    flex-direction: row;
    align-items: flex-end;
  }
}

.page-title {
  font-family: 'Epilogue', sans-serif;
  font-size: 2.25rem;
  font-weight: 800;
  color: var(--primary);
  letter-spacing: -0.025em;
  margin-bottom: 12px;
}

@media (min-width: 768px) {
  .page-title {
    font-size: 3rem;
  }
}

.page-subtitle {
  color: var(--on-surface-variant);
  font-weight: 500;
  font-size: 1.125rem;
}

.mobile-search-wrapper {
  position: relative;
  width: 100%;
}

@media (min-width: 1024px) {
  .mobile-search-wrapper {
    display: none;
  }
}

.mobile-search-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--outline);
}

.mobile-search-wrapper {
  position: relative;
  width: 100%;
}

.mobile-search-input {
  width: 100%;
  padding: 16px 16px 16px 48px;
  background-color: var(--surface-container-low);
  border: 1px solid var(--outline-variant);
  border-radius: 8px;
  outline: none;
  transition: all 0.2s;
}

.mobile-search-input:focus {
  box-shadow: 0 0 0 2px rgba(21, 66, 18, 0.3);
  border-color: var(--primary);
}

/* 筛选选项卡 */
.filter-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 48px;
  overflow-x: auto;
  padding-bottom: 16px;
}

.filter-tab {
  padding: 14px 40px;
  background-color: var(--surface-container-low);
  color: var(--on-surface-variant);
  border: none;
  border-radius: 9999px;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
}

.filter-tab:hover {
  background-color: var(--surface-container-high);
}

.filter-tab.active {
  background-color: var(--primary);
  color: white;
  box-shadow: 0 10px 15px -3px rgba(21, 66, 18, 0.2);
}

/* 订单网格 */
.orders-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 40px;
}

@media (min-width: 1024px) {
  .orders-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 订单卡片 */
.order-card {
  background-color: var(--surface-container-lowest);
  padding: 24px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(194, 201, 187, 0.2);
  position: relative;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.order-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

.order-card:last-child {
  grid-column: span 1;
}

@media (min-width: 1024px) {
  .order-card:last-child {
    grid-column: span 1;
  }
}



.order-header {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: flex-start;
  position: relative;
  z-index: 10;
}

.order-status-container {
  display: flex;
  justify-content: flex-end;
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-label {
  font-size: 0.75rem;
  font-weight: 700;
  color: var(--tertiary);
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.order-id {
  font-family: 'Epilogue', sans-serif;
  font-size: 1.125rem;
  font-weight: 700;
  margin: 4px 0;
}

.order-date {
  font-size: 0.875rem;
  color: var(--on-surface-variant);
}

.order-status {
  padding: 8px 16px;
  border-radius: 9999px;
  font-size: 14px;
  font-weight: 600;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
}

.status-pending-payment {
  background-color: var(--secondary-container);
  color: var(--on-secondary-container);
}

.status-pending-receipt {
  background-color: rgba(45, 90, 39, 0.2);
  color: var(--primary);
}

.status-pending-ship {
  background-color: rgba(21, 66, 18, 0.1);
  color: var(--primary);
}

.status-completed {
  background-color: var(--surface-container-high);
  color: var(--outline);
}

.status-canceled {
  background-color: var(--surface-container-high);
  color: var(--outline);
}

.status-refunded {
  background-color: rgba(186, 26, 26, 0.1);
  color: var(--error);
}

.status-refund-pending {
  background-color: rgba(217, 119, 6, 0.15);
  color: #D97706;
}

.status-refund-rejected {
  background-color: rgba(186, 26, 26, 0.15);
  color: #DC2626;
}

/* 商品信息 */
.order-product {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-top: 1px solid rgba(194, 201, 187, 0.1);
  border-bottom: 1px solid rgba(194, 201, 187, 0.1);
}

.product-image {
  width: 80px;
  height: 80px;
  background-color: var(--surface-container);
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-name {
  font-weight: 600;
  color: var(--on-surface);
}

.product-desc {
  font-size: 0.875rem;
  color: var(--on-surface-variant);
  margin-top: 4px;
}

/* 订单底部 */
.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
  padding-top: 8px;
}

.amount-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.amount-label {
  font-size: 0.75rem;
  font-weight: 500;
  color: var(--outline);
}

.amount-value {
  font-size: 1.5rem;
  font-family: 'Epilogue', sans-serif;
  font-weight: 800;
  color: var(--primary);
}

.action-buttons-group {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.action-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 9999px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn.primary {
  background: linear-gradient(to bottom right, var(--primary), var(--primary-container));
  color: white;
  box-shadow: 0 10px 15px -3px rgba(21, 66, 18, 0.2);
}

.action-btn.primary:hover {
  transform: translateY(-2px);
}

.action-btn.secondary {
  background: transparent;
  color: var(--on-surface-variant);
}

.action-btn.secondary:hover {
  background-color: var(--surface-container-high);
}

/* 空订单提示 */
.empty-orders {
  grid-column: 1 / -1;
  text-align: center;
  padding: 64px 24px;
  background-color: var(--surface-container-lowest);
  border-radius: 1rem;
  box-shadow: 0 12px 32px -4px rgba(27, 28, 26, 0.06);
  border: 1px solid rgba(194, 201, 187, 0.1);
}

.empty-icon {
  font-size: 4rem;
  color: var(--outline);
  margin-bottom: 16px;
}

.empty-text {
  color: var(--on-surface-variant);
  font-size: 1.125rem;
}

/* 隐藏桌面端搜索栏在小屏幕上 */
.desktop-search {
  display: none;
}

@media (min-width: 1024px) {
  .desktop-search {
    display: flex;
  }
}

/* 桌面端搜索栏样式 */
.search-container {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--outline);
  z-index: 1;
}

.search-input {
  padding: 12px 16px 12px 48px;
  background-color: var(--surface-container-low);
  border: 1px solid var(--outline-variant);
  border-radius: 8px;
  outline: none;
  transition: all 0.2s;
  min-width: 300px;
}

.search-input:focus {
  box-shadow: 0 0 0 2px rgba(21, 66, 18, 0.3);
  border-color: var(--primary);
}

.search-btn {
  padding: 12px 24px;
  background: linear-gradient(to bottom right, var(--primary), var(--primary-container));
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 6px rgba(21, 66, 18, 0.1);
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 8px rgba(21, 66, 18, 0.15);
}

.search-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 4px rgba(21, 66, 18, 0.1);
}

/* 分页样式 */
.pagination-container {
  margin-top: 48px;
  display: flex;
  justify-content: center;
}

.pagination-container .el-pagination {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination-container .el-pagination__sizes {
  margin-right: 16px;
}

.pagination-container .el-pagination__total {
  font-size: 14px;
  color: var(--on-surface-variant);
}

.pagination-container .el-pagination__item {
  border-radius: 8px;
  border: 1px solid var(--outline-variant);
  background-color: var(--surface-container-low);
  color: var(--on-surface);
  transition: all 0.2s;
}

.pagination-container .el-pagination__item:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.pagination-container .el-pagination__item.is-active {
  background-color: var(--primary);
  border-color: var(--primary);
  color: white;
}

.pagination-container .el-pagination__prev, 
.pagination-container .el-pagination__next {
  border-radius: 8px;
  border: 1px solid var(--outline-variant);
  background-color: var(--surface-container-low);
  color: var(--on-surface);
  transition: all 0.2s;
}

.pagination-container .el-pagination__prev:hover, 
.pagination-container .el-pagination__next:hover {
  border-color: var(--primary);
  color: var(--primary);
}

/* 退款原因下拉选项样式 */
:deep(.el-select-dropdown__list .el-select-dropdown__item) {
  padding-left: 15px !important;
}

/* 加载状态样式 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  min-height: 300px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid var(--surface-variant);
  border-top: 4px solid var(--primary);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

.loading-text {
  margin-top: 16px;
  font-size: 14px;
  color: var(--on-surface-variant);
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
