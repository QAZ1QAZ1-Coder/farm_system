<template>
  <div class="order-detail-container">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p class="loading-text">加载订单详情中...</p>
    </div>

    <!-- 订单内容 -->
    <div v-else-if="orderData.id" class="main-content">
      <div class="content-layout">
        <!-- 左侧内容 -->
        <div class="left-content">
          <!-- 订单状态栏 -->
          <section class="status-section">
            <div class="status-info">
              <div class="status-badge-row">
                <span class="status-badge" :class="getStatusClass(orderData)">{{ getDisplayStatus(orderData) }}</span>
                <span class="order-number">订单编号: {{ orderData.orderNo }}</span>
              </div>
              <h1 class="page-title">{{ getStatusTitle(orderData) }}</h1>
            </div>
            <div class="action-buttons-top">
              <button class="btn-secondary" @click="contactService">
                <span class="material-symbols-outlined">support_agent</span>
                联系客服
              </button>
              <button class="btn-primary" v-if="orderData.status === '已发货' && !orderData.refundStatus" @click="trackLogistics">
                <span class="material-symbols-outlined">local_shipping</span>
                追踪物流
              </button>
            </div>
          </section>

          <!-- 收货信息 & 订单摘要 双栏 -->
          <div class="info-grid">
            <div class="info-card">
              <div class="card-header">
                <h2 class="card-title">
                  <span class="material-symbols-outlined">location_on</span>
                  收货信息
                </h2>
                <div class="address-actions" v-if="canModifyAddress">
                  <button 
                    class="modify-address-btn add-address-btn" 
                    @click="openAddAddressDialog"
                  >
                    <span class="material-symbols-outlined btn-icon">add</span>
                    新建地址
                  </button>
                  <button 
                    class="modify-address-btn edit-address-btn" 
                    @click="openAddressSelector"
                  >
                    修改
                  </button>
                </div>
              </div>
              <div class="card-content">
                <div>
                  <p class="contact-name">{{ orderData.consignee }}</p>
                  <p class="contact-phone">{{ maskPhone(orderData.phone) }}</p>
                </div>
                <p class="address">
                  {{ orderData.province }}{{ orderData.city }}{{ orderData.district }}<br />
                  {{ orderData.addressDetail }}
                </p>
              </div>
            </div>
            <div class="info-card">
              <h2 class="card-title">
                <span class="material-symbols-outlined">receipt_long</span>
                订单摘要
              </h2>
              <div class="summary-list">
                <div class="summary-row">
                  <span>下单时间</span>
                  <span>{{ formatDate(orderData.time) }}</span>
                </div>
                <div class="summary-row">
                  <span>支付方式</span>
                  <span>{{ getPaymentMethod(orderData.paymentMethod) }}</span>
                </div>
                <div class="summary-row">
                  <span>配送方式</span>
                  <span>极速冷链专送</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 退款信息卡片 -->
          <div class="refund-info-card" v-if="orderData.refundStatus">
            <div class="refund-header">
              <span class="material-symbols-outlined refund-icon">assignment_return</span>
              <h2 class="card-title">退款信息</h2>
              <span :class="['refund-status-badge', getRefundBadgeClass(orderData)]">
                {{ getRefundStatusText(orderData) }}
              </span>
            </div>
            <div class="refund-body">
              <div class="refund-row">
                <span class="refund-label">退款原因</span>
                <span class="refund-value">{{ orderData.refundReason || '-' }}</span>
              </div>
              <div class="refund-row" v-if="orderData.refundTime">
                <span class="refund-label">申请时间</span>
                <span class="refund-value">{{ formatDate(orderData.refundTime) }}</span>
              </div>
              <div class="refund-row" v-if="orderData.auditTime">
                <span class="refund-label">审核时间</span>
                <span class="refund-value">{{ formatDate(orderData.auditTime) }}</span>
              </div>
              <div class="refund-row">
                <span class="refund-label">退款金额</span>
                <span class="refund-amount">¥{{ calculateFinalTotal().toFixed(2) }}</span>
              </div>
              <div class="refund-progress">
                <div class="refund-step" :class="{ active: true }">
                  <div class="step-dot"></div>
                  <span>提交申请</span>
                </div>
                <div class="refund-step-line" :class="{ active: orderData.refundStatus === '已同意' || orderData.status === '已退款' }"></div>
                <div class="refund-step" :class="{ active: orderData.refundStatus === '已同意' || orderData.status === '已退款', rejected: orderData.refundStatus === '已拒绝' }">
                  <div class="step-dot"></div>
                  <span>{{ orderData.refundStatus === '已拒绝' ? '审核拒绝' : '审核通过' }}</span>
                </div>
                <div class="refund-step-line" v-if="orderData.refundStatus !== '已拒绝'" :class="{ active: orderData.status === '已退款' || orderData.refundStatus === '已同意' }"></div>
                <div class="refund-step" v-if="orderData.refundStatus !== '已拒绝'" :class="{ active: orderData.status === '已退款' }">
                  <div class="step-dot"></div>
                  <span>退款到账</span>
                </div>
              </div>
              <div class="refund-actions" v-if="orderData.refundStatus === '待审核'">
                <button class="cancel-refund-btn" @click="cancelRefund">撤销退款申请</button>
              </div>
              <div class="refund-actions" v-if="orderData.refundStatus === '已拒绝'">
                <p style="color: #f56c6c; margin-bottom: 10px; font-size: 14px;">拒绝原因：{{ orderData.auditRemark || '未填写' }}</p>
                <button class="reapply-refund-btn" @click="reApplyRefund">重新申请退款</button>
              </div>
            </div>
          </div>

          <!-- 商品清单 -->
          <section class="products-section">
            <h2 class="section-title">商品清单 ({{ orderItemsList.length }})</h2>
            
            <!-- 品牌信息显示在商品列表上方 - 可点击跳转 -->
            <div 
              class="brand-info-bar" 
              v-if="merchantInfo"
              @click="goToMerchantPage(merchantInfo.id)"
              :class="{ 'clickable': merchantInfo.id }"
            >
              <div class="brand-content">
                <img :src="getImageUrl(merchantInfo.logo)" alt="" class="brand-logo" />
                <span class="brand-name">{{ merchantInfo.shopName || '旗舰店' }}</span>
                <span class="material-symbols-outlined brand-arrow">arrow_forward</span>
              </div>
            </div>

            <div class="products-list">
              <div 
                class="product-item clickable-item" 
                v-for="item in orderItemsList" 
                :key="item.id"
                @click="goToGoodsDetail(item.goodsId)"
              >
                <div class="product-image">
                  <img :src="getImageUrl(item.goodsImg)" :alt="item.goodsName" @error="handleImageError" />
                  <span class="image-overlay">查看详情</span>
                </div>
                <div class="product-details">
                  <div>
                    <h3 class="product-name">{{ item.goodsName }}</h3>
                    <p class="product-unit">{{ item.unit || '斤' }}/份</p>
                    <p class="product-price">¥{{ parseFloat(item.price).toFixed(2) }}</p>
                  </div>
                  <div class="product-right" @click.stop>
                    <span class="product-qty">x{{ item.num }}</span>
                    <button 
                      v-if="orderData.status === '已发货' && !item.refundApplied"
                      class="after-sales-btn" 
                      @click="applyRefundForItem(item)"
                    >
                      申请售后
                    </button>
                    <span v-if="item.refundApplied" class="refund-applied">已申请</span>
                  </div>
                </div>
              </div>
            </div>
          </section>
        </div>

        <!-- 右侧边栏 -->
        <aside class="right-sidebar">
          <!-- 物流追踪卡片 -->
          <div class="tracking-card" v-if="orderData.status === '已发货'">
            <h2 class="sidebar-title">
              <span class="material-symbols-outlined">route</span>
              物流追踪
            </h2>
            <div class="timeline">
              <div class="timeline-node active">
                <div class="timeline-dot active"></div>
                <div>
                  <p class="timeline-title">包裹正在派送中</p>
                  <p class="timeline-desc">快递员正在为您派送</p>
                  <p class="timeline-time">{{ getTodayTime() }}</p>
                </div>
              </div>
              <div class="timeline-node">
                <div class="timeline-dot inactive"></div>
                <div>
                  <p class="timeline-title-inactive">到达本地分拨中心</p>
                  <p class="timeline-time">{{ getYesterdayTime() }}</p>
                </div>
              </div>
              <div class="timeline-node">
                <div class="timeline-dot inactive"></div>
                <div>
                  <p class="timeline-title-inactive">商家已发出</p>
                  <p class="timeline-time">{{ formatDate(orderData.time) }}</p>
                </div>
              </div>
            </div>
            <button class="more-link">查看更多动态</button>
          </div>

          <!-- 费用明细卡片 -->
          <div class="cost-card">
            <h2 class="sidebar-title">费用明细</h2>
            <div class="cost-list">
              <div class="cost-row">
                <span>商品总计</span>
                <span>¥{{ calculateTotalAmount().toFixed(2) }}</span>
              </div>
              <div class="cost-row">
                <span>运费</span>
                <span :class="{ 'free-ship': !orderData.shipFee || parseFloat(orderData.shipFee) === 0 }">{{ (parseFloat(orderData.shipFee) || 0) > 0 ? '¥' + parseFloat(orderData.shipFee).toFixed(2) : '免运费' }}</span>
              </div>
              <div class="cost-row discount" v-if="discountAmount > 0">
                <span>会员优惠</span>
                <span>- ¥{{ discountAmount.toFixed(2) }}</span>
              </div>
              <div class="cost-total">
                <span>实付款</span>
                <span>¥{{ calculateFinalTotal().toFixed(2) }}</span>
              </div>
            </div>
          </div>

          <!-- 操作按钮组 -->
          <div class="action-group">
            <button 
              class="confirm-btn" 
              v-if="orderData.status === '已发货' && !orderData.refundStatus" 
              @click="confirmReceipt"
            >
              确认收货
            </button>
            <button 
              class="pay-btn" 
              v-if="orderData.status === '待支付' && !orderData.refundStatus" 
              @click="payOrder"
            >
              立即支付
            </button>
            <button 
              class="refund-btn" 
              v-if="['待发货', '已发货', '已完成'].includes(orderData.status) && !orderData.refundStatus" 
              @click="applyRefund"
            >
              {{ orderData.status === '已完成' ? '申请售后' : '申请退款' }}
            </button>
            <button 
              class="cancel-refund-btn" 
              v-if="orderData.refundStatus === '待审核'" 
              @click="cancelRefund"
            >
              取消退款
            </button>
            <button 
              class="reapply-refund-btn" 
              v-if="orderData.refundStatus === '已拒绝'" 
              @click="reApplyRefund"
            >
              重新申请退款
            </button>
            
            <!-- 管理员专用操作按钮 -->
            <template v-if="isAdmin">
              <button 
                class="admin-refund-btn" 
                v-if="['待发货', '已付款', '退款中'].includes(orderData.status)" 
                @click="adminRefundOrder"
              >
                强制退款
              </button>
              <button 
                class="admin-cancel-btn" 
                v-if="!['已完成', '已取消'].includes(orderData.status)" 
                @click="adminCancelOrder"
              >
                取消订单
              </button>
            </template>
          </div>

          <!-- 管理员内部备注区域 -->
          <div class="admin-notes-section" v-if="isAdmin">
            <h2 class="section-title">
              <span class="material-symbols-outlined">note</span>
              内部备注 ({{ adminNotes.length }})
            </h2>
            
            <!-- 添加备注 -->
            <div class="add-note-form">
              <el-input
                v-model="newNoteContent"
                type="textarea"
                :rows="3"
                placeholder="请输入备注内容..."
                maxlength="500"
                show-word-limit
              ></el-input>
              <button class="add-note-btn" @click="addAdminNote" :disabled="!newNoteContent.trim()">
                添加备注
              </button>
            </div>
            
            <!-- 备注列表 -->
            <div class="notes-list" v-if="adminNotes.length > 0">
              <div class="note-item" v-for="note in adminNotes" :key="note.id">
                <div class="note-header">
                  <span class="note-admin">{{ note.adminName || '管理员' }}</span>
                  <span class="note-time">{{ formatDateTime(note.createTime) }}</span>
                </div>
                <div class="note-content">{{ note.content }}</div>
                <div class="note-actions">
                  <button class="delete-note-btn" @click="deleteAdminNote(note.id)">
                    删除
                  </button>
                </div>
              </div>
            </div>
            <div class="no-notes" v-else>
              暂无备注
            </div>
          </div>

          <!-- 状态时间线（管理员可见） -->
          <div class="status-timeline-section" v-if="isAdmin && statusTimeline.length > 0">
            <h2 class="section-title">
              <span class="material-symbols-outlined">timeline</span>
              订单状态时间线
            </h2>
            <div class="timeline-container">
              <div class="timeline-item" v-for="(item, index) in statusTimeline" :key="item.statusName + '-' + index">
                <div class="timeline-dot" :class="{ active: index === statusTimeline.length - 1 }"></div>
                <div class="timeline-content">
                  <div class="timeline-status">{{ item.statusName }}</div>
                  <div class="timeline-desc">{{ item.description }}</div>
                  <div class="timeline-time">{{ formatDateTime(item.time) }}</div>
                </div>
              </div>
            </div>
          </div>
        </aside>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else class="error-container">
      <span class="material-symbols-outlined error-icon">error_outline</span>
      <p class="error-text">订单信息加载失败</p>
      <button class="retry-btn" @click="loadOrderDetail">重新加载</button>
    </div>

    <!-- 退款申请对话框 -->
    <el-dialog v-model="refundVisible" title="申请退款" width="500px">
      <el-form :model="refundForm" label-width="100px">
        <el-form-item label="退款原因">
          <el-select v-model="refundForm.refundReason" placeholder="请选择退款原因" style="width: 100%">
            <el-option label="不想要了" value="不想要了"></el-option>
            <el-option label="商品与描述不符" value="商品与描述不符"></el-option>
            <el-option label="商品质量问题" value="商品质量问题"></el-option>
            <el-option label="商品损坏" value="商品损坏"></el-option>
            <el-option label="发错货/漏发" value="发错货/漏发"></el-option>
            <el-option label="物流太慢" value="物流太慢"></el-option>
            <el-option label="其他原因" value="其他原因"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="详细说明" v-if="refundForm.refundReason === '其他原因'">
          <el-input 
            v-model="refundForm.refundDetail" 
            type="textarea" 
            :rows="3"
            placeholder="请详细描述退款原因"
          ></el-input>
        </el-form-item>
        <el-form-item label="退款金额">
          <span style="color: #e74c3c; font-size: 18px; font-weight: bold;">
            ¥{{ calculateFinalTotal().toFixed(2) }}
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRefund">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 地址选择器弹框 -->
    <el-dialog v-model="showAddressSelector" title="修改收货地址" width="600px">
      <div class="address-selector-content">
        <p class="address-tip">请选择新的收货地址：</p>
        
        <div class="address-list-container">
          <div 
            v-for="address in addressList" 
            :key="address.id"
            :class="['address-item', { 'selected': selectedNewAddress?.id === address.id }]"
            @click="selectNewAddress(address)"
          >
            <div class="address-item-header">
              <span class="address-name">{{ address.consignee }}</span>
              <span class="address-phone">{{ address.phone }}</span>
              <span class="default-tag" v-if="address.isDefault">默认</span>
            </div>
            <div class="address-detail">
              {{ address.province }} {{ address.city }} {{ address.district }} {{ address.detail }}
            </div>
          </div>
        </div>
        
        <div v-if="addressList.length === 0" class="no-address">
          <p>暂无地址，请先添加新地址</p>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showAddressSelector = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="confirmChangeAddress"
          :disabled="!selectedNewAddress"
        >
          确认修改
        </el-button>
      </template>
    </el-dialog>

    <!-- 新建地址弹框 - 与Address.vue保持一致 -->
    <el-dialog 
      v-model="showAddAddressDialog" 
      title="新增地址" 
      width="600px" 
      @close="resetAddressForm"
      custom-class="address-dialog"
    >
      <el-form
        ref="addressFormRef"
        :model="addressForm"
        :rules="addressRules"
        label-width="100px"
        class="address-form"
      >
        <el-form-item label="收货人" prop="consignee">
          <el-input 
            v-model="addressForm.consignee" 
            placeholder="请输入收货人姓名" 
            class="form-input"
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input 
            v-model="addressForm.phone" 
            placeholder="请输入手机号码" 
            class="form-input"
          />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="省份" prop="province">
              <el-input 
                v-model="addressForm.province" 
                placeholder="省" 
                class="form-input"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市" prop="city">
              <el-input 
                v-model="addressForm.city" 
                placeholder="市" 
                class="form-input"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区域" prop="district">
              <el-input 
                v-model="addressForm.district" 
                placeholder="区/县" 
                class="form-input"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="详细地址" prop="detail">
          <el-input
            v-model="addressForm.detail"
            type="textarea"
            :rows="4"
            placeholder="请输入详细地址（街道、门牌号等）"
            class="form-textarea"
          />
        </el-form-item>

        <el-form-item label="默认地址">
          <el-checkbox v-model="addressForm.isDefault" class="default-checkbox">
            设为默认收货地址
          </el-checkbox>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showAddAddressDialog = false" class="dialog-btn cancel-btn">取消</el-button>
        <el-button type="primary" @click="submitNewAddress" class="dialog-btn confirm-btn">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const loading = ref(true)
const merchantInfo = ref(null)
const discountAmount = ref(0)

// 地址相关
const addressList = ref([])
const showAddressSelector = ref(false)
const selectedNewAddress = ref(null)
const showAddAddressDialog = ref(false)
const addressFormRef = ref()
const addressForm = reactive({
  consignee: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false
})

// 地址表单验证规则
const addressRules = reactive({
  consignee: [
    { required: true, message: '请输入收货人姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  province: [
    { required: true, message: '请输入省份', trigger: 'blur' }
  ],
  city: [
    { required: true, message: '请输入城市', trigger: 'blur' }
  ],
  district: [
    { required: true, message: '请输入区域', trigger: 'blur' }
  ],
  detail: [
    { required: true, message: '请输入详细地址', trigger: 'blur' }
  ]
})

const orderData = reactive({
  id: null,
  orderNo: '',
  status: '',
  time: '',
  paymentMethod: '',
  consignee: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  addressDetail: '',
  goodsId: null,
  goodsName: '',
  goodsImg: '',
  price: 0,
  num: 0,
  specials: '',
  shipFee: 0,
  totalAmount: 0,
  userRemark: '',
  cancelType: ''
})

const orderItems = ref([])
const refundVisible = ref(false)
const refundForm = reactive({
  refundReason: '',
  refundDetail: ''
})

// 管理员相关数据
const isAdmin = computed(() => {
  const userStr = localStorage.getItem('system-user')
  if (userStr) {
    try {
      const user = JSON.parse(userStr)
      return user.role === 'ADMIN'
    } catch (e) {
      return false
    }
  }
  return false
})

const adminNotes = ref([])
const newNoteContent = ref('')
const statusTimeline = ref([])

// 格式化日期时间（包含时分秒）
const formatDateTime = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 计算订单商品列表
const orderItemsList = computed(() => {
  if (orderItems.value.length > 0) {
    return orderItems.value.map(item => ({
      ...item,
      refundApplied: false
    }))
  }
  if (orderData.goodsId) {
    return [{ ...orderData, refundApplied: false }]
  }
  return []
})

// 计算总金额
const calculateTotalAmount = () => {
  return orderItemsList.value.reduce((total, item) => {
    return total + (parseFloat(item.price) * parseInt(item.num))
  }, 0)
}

// 计算最终实付款（商品总计 + 运费 - 优惠）
const calculateFinalTotal = () => {
  const goodsTotal = calculateTotalAmount()
  const shipFee = parseFloat(orderData.shipFee) || 0
  const discount = discountAmount > 0 ? discountAmount : 0
  return goodsTotal + shipFee - discount
}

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

const getTodayTime = () => {
  const now = new Date()
  return `今天 ${now.getHours()}:${now.getMinutes().toString().padStart(2, '0')}`
}

const getYesterdayTime = () => {
  const yesterday = new Date()
  yesterday.setDate(yesterday.getDate() - 1)
  return `${yesterday.getMonth() + 1}月${yesterday.getDate()}日 ${yesterday.getHours()}:${yesterday.getMinutes()}`
}

const getStatusClass = (order) => {
  if (order.refundStatus === '待审核') return 'refund-pending'
  if (order.refundStatus === '已拒绝') return 'refund-rejected'
  if (order.refundStatus === '已同意' || order.status === '已退款') return 'refunded'
  switch(order.status) {
    case '待支付': return 'pending-payment'
    case '待发货': return 'pending-ship'
    case '已发货': return 'shipped'
    case '已完成': return 'completed'
    case '已取消': return 'canceled'
    case '已退款': return 'refunded'
    default: return ''
  }
}

const getDisplayStatus = (order) => {
  if (order.refundStatus === '待审核') return '退款售后'
  if (order.refundStatus === '已拒绝') return '退款被拒'
  if (order.refundStatus === '已同意' || order.status === '已退款') return '已退款'
  return order.status
}

const getRefundBadgeClass = (order) => {
  if (order.refundStatus === '待审核') return 'refunding'
  if (order.refundStatus === '已拒绝') return 'refund-rejected-badge'
  return 'refunded'
}

const getRefundStatusText = (order) => {
  if (order.refundStatus === '待审核') return '审核中'
  if (order.refundStatus === '已拒绝') return '已拒绝'
  if (order.refundStatus === '已同意') return '已通过'
  return order.status
}

const getStatusTitle = (order) => {
  if (order.refundStatus === '待审核') return '您的退款申请正在审核中'
  if (order.refundStatus === '已拒绝') return '退款申请已被商家拒绝，可重新申请'
  if (order.refundStatus === '已同意' || order.status === '已退款') return '退款已完成，款项将原路退回'
  switch(order.status) {
    case '待支付': return '等待您完成支付'
    case '待发货': return '商家正在准备您的订单'
    case '已发货': return '包裹预计很快送达'
    case '已完成': return '订单已完成，感谢购买'
    case '已取消': return '订单已取消'
    case '已退款': return '退款已完成'
    default: return '订单详情'
  }
}

const getPaymentMethod = (method) => {
  switch(method) {
    case 'wechat': return '微信支付'
    case 'alipay': return '支付宝'
    case 'bank': return '银行卡'
    default: return method || '未知'
  }
}

const getImageUrl = (img) => {
  if (!img) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  if (img.startsWith('http')) return img
  if (img.startsWith('/api/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}${img}`
  if (img.startsWith('/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${img}`
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${img}`
}

// 图片加载失败处理
const handleImageError = (event) => {
  event.target.src = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
}

const maskPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// 加载商家信息 - 增强版，支持多种数据源
const loadMerchantInfo = async () => {
  try {
    console.log('=== 开始加载商家信息 ===')
    console.log('订单商品列表长度:', orderItemsList.value.length)
    
    let merchantId = null
    
    // 方法1: 尝试从订单商品列表获取merchantId
    if (orderItemsList.value.length > 0) {
      const firstItem = orderItemsList.value[0]
      console.log('第一个商品项:', firstItem)
      merchantId = firstItem.merchantId || 
                   firstItem.merchant_id || 
                   firstItem.merchantID ||
                   firstItem.shopId ||
                   firstItem.shop_id
      console.log('方法1 - 从商品列表获取merchantId:', merchantId)
    }
    
    // 方法2: 尝试从订单基本信息获取merchantId
    if (!merchantId) {
      merchantId = orderData.merchantId || 
                   orderData.merchant_id || 
                   orderData.merchantID
      console.log('方法2 - 从订单基本信息获取merchantId:', merchantId)
    }
    
    // 方法3: 如果merchantId仍然为null，通过goodsId查询商品详情
    if (!merchantId && (orderData.goodsId || (orderItemsList.value[0]?.goodsId))) {
      const goodsId = orderData.goodsId || orderItemsList.value[0].goodsId
      console.log(`⚠️ merchantId为null，尝试通过goodsId(${goodsId})查询商品详情...`)
      
      try {
        const goodsRes = await request.get(`/api/goods/selectById/${goodsId}`)
        console.log('商品详情API响应:', goodsRes)
        
        if (goodsRes.code === '200' && goodsRes.data) {
          const goodsInfo = goodsRes.data
          console.log('商品详情:', goodsInfo)
          
          // 从商品信息中提取merchantId
          merchantId = goodsInfo.merchantId || 
                       goodsInfo.merchant_id || 
                       goodsInfo.userId  // 有些系统用userId表示商家ID
          
          console.log(`✅ 方法3成功 - 从商品详情获取到merchantId:`, merchantId)
          
          // 同时更新orderItemsList中的merchantId（可选）
          if (orderItemsList.value.length > 0) {
            orderItemsList.value[0].merchantId = merchantId
          }
        } else {
          console.log('❌ 商品详情API返回异常:', goodsRes.msg)
        }
      } catch (err) {
        console.error('查询商品详情失败:', err)
      }
    }
    
    // 最终：如果有merchantId，加载商家信息
    if (merchantId) {
      console.log('🎯 最终找到merchantId:', merchantId, '，正在请求商家API...')
      const res = await request.get(`/api/merchant/info/${merchantId}`)
      console.log('商家API响应:', res)
      
      if (res.code === '200' && res.data) {
        merchantInfo.value = res.data
        console.log('✅✅✅ 商家信息加载成功！')
        console.log('店铺名称:', merchantInfo.value.shopName)
        console.log('店铺Logo:', merchantInfo.value.logo)
      } else {
        console.log('❌ 商家API返回异常:', res.msg)
      }
    } else {
      console.log('❌ 所有方法都未能获取到merchantId')
      console.log('可用信息:')
      console.log('- orderData.goodsId:', orderData.goodsId)
      console.log('- 订单状态:', orderData.status)
      console.log('- 完整字段列表已输出在上方')
    }
  } catch (err) {
    console.error('加载商家信息过程出错:', err)
  }
}

const loadOrderDetail = () => {
  loading.value = true
  const orderId = route.query.id
  if (!orderId) {
    ElMessage.error('订单ID不存在')
    router.push('/orders')
    return
  }

  request.get(`/api/orders/selectById/${orderId}`).then(res => {
    if (res.code === '200' && res.data) {
      Object.assign(orderData, res.data)
      
      console.log('=== 订单基本信息加载完成 ===')
      console.log('订单状态:', orderData.status)
      console.log('订单完整数据:', JSON.stringify(res.data, null, 2))

      if (res.data.orderNo) {
        request.get(`/api/orders/selectByOrderNo/${res.data.orderNo}`).then(itemsRes => {
          loading.value = false
          if (itemsRes.code === '200' && itemsRes.data) {
            orderItems.value = itemsRes.data
          }
          // 使用nextTick确保Vue响应式更新完成后再加载商家信息
          nextTick(() => {
            setTimeout(() => {
              loadMerchantInfo()
            }, 100)
          })
        }).catch(err => {
          console.error('加载订单商品失败:', err)
          loading.value = false
          nextTick(() => {
            setTimeout(() => {
              loadMerchantInfo()
            }, 100)
          })
        })
      } else {
        loading.value = false
        nextTick(() => {
          setTimeout(() => {
            loadMerchantInfo()
          }, 100)
        })
      }
    } else {
      loading.value = false
      ElMessage.error(res.msg || '加载订单详情失败')
    }
  }).catch(err => {
    loading.value = false
    console.error('加载订单详情失败:', err)
    ElMessage.error('加载订单详情失败')
  })
}

// 加载用户地址列表
const loadAddressList = () => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (user.id) {
    request.get(`/api/address/selectByUserId/${user.id}`).then(res => {
      if (res.code === '200' && res.data) {
        addressList.value = res.data
        console.log('✅ 地址列表加载成功，共', addressList.value.length, '条')
      }
    }).catch(err => {
      console.error('加载地址列表失败:', err)
    })
  }
}

// 打开地址选择器
const openAddressSelector = () => {
  loadAddressList()
  showAddressSelector.value = true
  selectedNewAddress.value = null
}

// 选择新地址
const selectNewAddress = (address) => {
  selectedNewAddress.value = address
}

// 确认修改地址
const confirmChangeAddress = async () => {
  if (!selectedNewAddress.value) {
    ElMessage.warning('请选择一个地址')
    return
  }

  try {
    // 调用API更新订单地址
    const res = await request.put('/api/orders/updateAddress', {
      id: orderData.id,
      consignee: selectedNewAddress.value.consignee,
      phone: selectedNewAddress.value.phone,
      province: selectedNewAddress.value.province,
      city: selectedNewAddress.value.city,
      district: selectedNewAddress.value.district,
      addressDetail: selectedNewAddress.value.detail
    })

    if (res.code === '200') {
      // 更新本地数据（从服务器返回的数据）
      orderData.consignee = selectedNewAddress.value.consignee
      orderData.phone = selectedNewAddress.value.phone
      orderData.province = selectedNewAddress.value.province
      orderData.city = selectedNewAddress.value.city
      orderData.district = selectedNewAddress.value.district
      orderData.addressDetail = selectedNewAddress.value.detail

      ElMessage.success('地址修改成功')
      showAddressSelector.value = false
    } else {
      ElMessage.error(res.msg || '地址修改失败')
    }
  } catch (err) {
    console.error('修改地址失败:', err)
    ElMessage.error('网络错误，请重试')
  }
}

// 判断是否可以修改地址（待支付和待发货状态）
const canModifyAddress = computed(() => {
  console.log('=== 检查是否可修改地址 ===')
  console.log('当前订单状态:', orderData.status)
  const canModify = ['待支付', '待发货'].includes(orderData.status)
  console.log('是否可修改地址:', canModify)
  return canModify
})

// 打开新建地址弹框
const openAddAddressDialog = () => {
  resetAddressForm()
  showAddAddressDialog.value = true
}

// 重置地址表单
const resetAddressForm = () => {
  addressForm.consignee = ''
  addressForm.phone = ''
  addressForm.province = ''
  addressForm.city = ''
  addressForm.district = ''
  addressForm.detail = ''
  addressForm.isDefault = false
}

// 提交新建地址
const submitNewAddress = () => {
  addressFormRef.value.validate((valid) => {
    if (valid) {
      const user = JSON.parse(localStorage.getItem('system-user') || '{}')
      const addressData = {
        ...addressForm,
        userId: user.id
      }

      request.post('/api/address/add', addressData).then(res => {
        if (res.code === '200') {
          ElMessage.success('地址添加成功')
          showAddAddressDialog.value = false
          // 重新加载地址列表
          loadAddressList()
        } else {
          ElMessage.error(res.msg || '添加失败')
        }
      }).catch(err => {
        console.error('添加地址失败:', err)
        ElMessage.error('添加地址失败，请重试')
      })
    }
  })
}

// 跳转到商品详情页
const goToGoodsDetail = (goodsId) => {
  if (goodsId) {
    console.log('跳转到商品详情，goodsId:', goodsId)
    router.push({
      path: '/goodsDetail',
      query: { id: goodsId }
    })
  } else {
    ElMessage.warning('商品信息不完整')
  }
}

// 跳转到旗舰店页面
const goToMerchantPage = (merchantId) => {
  if (merchantId) {
    console.log('跳转到旗舰店，merchantId:', merchantId)
    router.push({
      path: `/flagship/${merchantId}`
    })
  } else {
    ElMessage.warning('商家信息不完整')
  }
}

const goBack = () => {
  router.push('/orders')
}

const contactService = () => {
  ElMessage.info('正在联系客服...')
}

const trackLogistics = () => {
  ElMessage.info('正在查询物流信息...')
}

const confirmReceipt = () => {
  ElMessageBox.confirm('确认已收到商品吗？', '确认收货', { type: 'info' }).then(() => {
    request.put(`/api/orders/confirmReceipt/${orderData.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('已确认收货')
        loadOrderDetail()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    })
  }).catch(() => {})
}

const payOrder = () => {
  ElMessageBox.confirm('确认支付该订单吗？', '支付确认', { type: 'info' }).then(() => {
    request.post('/api/orders/pay', {
      orderId: orderData.id,
      paymentMethod: 'wechat'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('支付成功')
        loadOrderDetail()
      } else {
        ElMessage.error(res.msg || '支付失败')
      }
    })
  }).catch(() => {})
}

const applyRefund = () => {
  refundVisible = true
}

const applyRefundForItem = (item) => {
  item.refundApplied = true
  ElMessage.info('已提交售后申请')
}

const submitRefund = () => {
  if (!refundForm.refundReason) {
    ElMessage.warning('请选择退款原因')
    return
  }

  if (refundForm.refundReason === '其他原因' && !refundForm.refundDetail) {
    ElMessage.warning('请填写详细说明')
    return
  }

  const refundData = {
    id: orderData.id,
    refundReason: refundForm.refundReason === '其他原因' ? refundForm.refundDetail : refundForm.refundReason
  }

  request.post('/api/orders/applyRefund', refundData).then(res => {
    if (res.code === '200') {
      ElMessage.success('退款申请已提交，请等待审核')
      refundVisible = false
      loadOrderDetail()
    } else {
      ElMessage.error(res.msg || '申请失败')
    }
  })
}

const cancelRefund = () => {
  ElMessageBox.confirm('确定要撤销退款申请吗？', '撤销退款', { type: 'warning' }).then(() => {
    request.put(`/api/orders/cancelRefund/${orderData.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('已撤销退款申请')
        loadOrderDetail()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    })
  }).catch(() => {})
}

const reApplyRefund = () => {
  refundForm.refundReason = ''
  refundForm.refundDetail = ''
  refundVisible = true
}

// ========== 管理员专用方法 ==========

// 强制退款
const adminRefundOrder = () => {
  ElMessageBox.confirm('确认要对该订单进行强制退款吗？此操作不可撤销。', '强制退款确认', {
    type: 'warning',
    confirmButtonText: '确认退款',
    cancelButtonText: '取消'
  }).then(() => {
    request.post(`/api/admin/orders/${orderData.id}/refund`).then(res => {
      if (res.code === '200') {
        ElMessage.success('强制退款成功')
        loadOrderDetail()
      } else {
        ElMessage.error(res.msg || '退款失败')
      }
    }).catch(err => {
      console.error('强制退款失败:', err)
      ElMessage.error('网络错误，请重试')
    })
  }).catch(() => {})
}

// 取消订单
const adminCancelOrder = () => {
  ElMessageBox.confirm('确认要取消该订单吗？取消后库存将自动回滚。', '取消订单确认', {
    type: 'warning',
    confirmButtonText: '确认取消',
    cancelButtonText: '返回'
  }).then(() => {
    request.put(`/api/admin/orders/${orderData.id}/cancel`).then(res => {
      if (res.code === '200') {
        ElMessage.success('订单已取消')
        loadOrderDetail()
      } else {
        ElMessage.error(res.msg || '取消失败')
      }
    }).catch(err => {
      console.error('取消订单失败:', err)
      ElMessage.error('网络错误，请重试')
    })
  }).catch(() => {})
}

// 添加管理员备注
const addAdminNote = () => {
  if (!newNoteContent.value.trim()) {
    ElMessage.warning('请输入备注内容')
    return
  }

  request.post(`/api/admin/orders/${orderData.id}/notes`, {
    content: newNoteContent.value.trim()
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('备注添加成功')
      newNoteContent.value = ''
      loadAdminNotes()
    } else {
      ElMessage.error(res.msg || '添加失败')
    }
  }).catch(err => {
    console.error('添加备注失败:', err)
    ElMessage.error('网络错误，请重试')
  })
}

// 删除管理员备注
const deleteAdminNote = (noteId) => {
  ElMessageBox.confirm('确认删除该备注吗？', '删除确认', {
    type: 'warning'
  }).then(() => {
    request.delete(`/api/admin/orders/notes/${noteId}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadAdminNotes()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    }).catch(err => {
      console.error('删除备注失败:', err)
      ElMessage.error('网络错误，请重试')
    })
  }).catch(() => {})
}

// 加载管理员备注列表
const loadAdminNotes = () => {
  request.get(`/api/admin/orders/${orderData.id}/notes`).then(res => {
    if (res.code === '200') {
      adminNotes.value = res.data || []
    }
  }).catch(err => {
    console.error('加载备注失败:', err)
  })
}

// 加载状态时间线
const loadStatusTimeline = () => {
  // 从订单数据构建时间线
  const timeline = []
  
  if (orderData.time) {
    timeline.push({
      status: 'CREATED',
      statusName: '下单',
      description: '订单创建成功',
      time: orderData.time
    })
  }

  if (orderData.payTime) {
    timeline.push({
      status: 'PAID',
      statusName: '付款',
      description: '订单支付成功',
      time: orderData.payTime
    })
  }

  if (orderData.deliveryTime) {
    timeline.push({
      status: 'DELIVERED',
      statusName: '发货',
      description: '商家已发货',
      time: orderData.deliveryTime
    })
  }

  if (orderData.completeTime) {
    timeline.push({
      status: 'COMPLETED',
      statusName: '完成',
      description: '订单已完成',
      time: orderData.completeTime
    })
  }

  statusTimeline.value = timeline
}

onMounted(() => {
  loadOrderDetail()
  
  // 如果是管理员，加载管理员相关数据
  if (isAdmin.value) {
    // 等待订单数据加载完成后加载备注和时间线
    nextTick(() => {
      setTimeout(() => {
        if (orderData.id) {
          loadAdminNotes()
          loadStatusTimeline()
        }
      }, 500)
    })
  }
})
</script>

<style scoped>
/* 全局样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
  background-color: #faf9f4;
  color: #1a1c19;
}

h1, h2, h3 {
  font-family: 'Manrope', -apple-system, BlinkMacSystemFont, sans-serif;
}

.material-symbols-outlined {
  font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
  display: inline-block;
  line-height: 1;
}

/* 容器 */
.order-detail-container {
  min-height: 100vh;
  background-color: #faf9f4;
  padding: 2rem;
}

.main-container {
  max-width: 1440px;
  margin: 0 auto;
}

.main-content {
  max-width: 1440px;
  margin: 0 auto;
}

/* 内容布局 */
.content-layout {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

@media (min-width: 1024px) {
  .content-layout {
    flex-direction: row;
    gap: 2.5rem;
  }
}

.left-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.right-sidebar {
  width: 100%;
}

@media (min-width: 1024px) {
  .right-sidebar {
    width: 380px;
  }
}

/* 订单状态栏 */
.status-section {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 1.25rem;
  padding: 2rem;
  background-color: white;
  border-radius: 0.75rem;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

@media (min-width: 768px) {
  .status-section {
    flex-direction: row;
    align-items: center;
  }
}

.status-badge-row {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-wrap: wrap;
  margin-bottom: 0.5rem;
}

.status-badge {
  color: white;
  padding: 0.25rem 1rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.02em;
}

.status-badge.pending-payment {
  background-color: #f59e0b;
}

.status-badge.pending-ship {
  background-color: #3b82f6;
}

.status-badge.shipped {
  background-color: #051e05;
}

.status-badge.completed {
  background-color: #10b981;
}

.status-badge.canceled,
.status-badge.refunded {
  background-color: #6b7280;
}

.status-badge.refund-pending {
  background-color: rgba(230, 162, 60, 0.15);
  color: #e6a23c;
}

.status-badge.refund-rejected {
  background-color: rgba(245, 108, 108, 0.15);
  color: #f56c6c;
}

.order-number {
  color: #434840;
  font-size: 0.875rem;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 800;
  letter-spacing: -0.025em;
  color: #051e05;
}

@media (min-width: 1024px) {
  .page-title {
    font-size: 2.5rem;
  }
}

.action-buttons-top {
  display: flex;
  gap: 0.875rem;
}

.btn-secondary {
  background-color: #d7e3d0;
  color: #5a6656;
  padding: 0.65rem 1.25rem;
  border-radius: 0.625rem;
  font-weight: 600;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 0.45rem;
  transition: opacity 0.2s;
  font-size: 0.875rem;
}

.btn-secondary:hover {
  opacity: 0.85;
}

.btn-primary {
  background-color: #051e05;
  color: white;
  padding: 0.65rem 1.25rem;
  border-radius: 0.625rem;
  font-weight: 600;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 0.45rem;
  transition: opacity 0.2s;
  font-size: 0.875rem;
}

.btn-primary:hover {
  opacity: 0.9;
}

/* 信息卡片双栏 */
.info-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 1.5rem;
}

@media (min-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr 1fr;
  }
}

.info-card {
  background-color: white;
  padding: 1.75rem;
  border-radius: 0.75rem;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(195, 200, 189, 0.1);
}

.card-title {
  font-size: 0.85rem;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.04em;
  color: #434840;
  margin-bottom: 1.35rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.card-title .material-symbols-outlined {
  color: #051e05;
  font-size: 1.125rem;
}

.card-content {
  display: flex;
  flex-direction: column;
  gap: 0.875rem;
}

.contact-name {
  color: #051e05;
  font-weight: 700;
  font-size: 1.0625rem;
}

.contact-phone {
  color: #434840;
  font-size: 0.9375rem;
}

.address {
  color: #434840;
  line-height: 1.55;
  font-size: 0.9375rem;
}

.summary-list {
  display: flex;
  flex-direction: column;
  gap: 0.7rem;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.875rem;
}

.summary-row span:first-child {
  color: #434840;
}

.summary-row span:last-child {
  color: #1a1c19;
  font-weight: 500;
}

/* 退款信息卡片 */
.refund-info-card {
  background-color: white;
  padding: 2rem;
  border-radius: 1rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  border: 1px solid rgba(194, 201, 187, 0.2);
  margin-bottom: 1.5rem;
}

.refund-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid rgba(194, 201, 187, 0.15);
}

.refund-icon {
  font-size: 28px;
  color: #e74c3c;
}

.refund-body {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.refund-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.refund-label {
  color: #72796e;
  font-size: 14px;
  font-weight: 500;
}

.refund-value {
  color: #1b1c1a;
  font-size: 14px;
}

.refund-amount {
  color: #e74c3c;
  font-size: 20px;
  font-weight: 700;
}

.refund-status-badge {
  padding: 4px 14px;
  border-radius: 9999px;
  font-size: 13px;
  font-weight: 600;
  margin-left: auto;
}

.refund-status-badge.refunding {
  background-color: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
  border: 1px solid rgba(230, 162, 60, 0.3);
}

.refund-status-badge.refunded {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67c23a;
  border: 1px solid rgba(103, 194, 58, 0.3);
}

.refund-status-badge.refund-rejected-badge {
  background-color: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
  border: 1px solid rgba(245, 108, 108, 0.3);
}

.refund-progress {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 1.5rem 0;
  gap: 0;
}

.refund-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #c2c9bb;
  font-size: 13px;
  font-weight: 500;
}

.refund-step.active {
  color: #154212;
}

.refund-step.rejected {
  color: #f56c6c;
}

.refund-step .step-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: #c2c9bb;
  transition: all 0.3s;
}

.refund-step.active .step-dot {
  background-color: #154212;
  box-shadow: 0 0 0 4px rgba(21, 66, 18, 0.15);
}

.refund-step.rejected .step-dot {
  background-color: #f56c6c;
  box-shadow: 0 0 0 4px rgba(245, 108, 108, 0.15);
}

.refund-step-line {
  width: 60px;
  height: 2px;
  background-color: #c2c9bb;
  margin: 0 8px;
  margin-bottom: 24px;
  transition: all 0.3s;
}

.refund-step-line.active {
  background-color: #154212;
}

.refund-actions {
  display: flex;
  justify-content: center;
  margin-top: 1rem;
}

.cancel-refund-btn {
  padding: 10px 24px;
  border: 1px solid #e0e0e0;
  border-radius: 9999px;
  background: white;
  color: #72796e;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.cancel-refund-btn:hover {
  background-color: #f5f5f5;
  border-color: #999;
}

.reapply-refund-btn {
  width: 100%;
  padding: 0.9375rem;
  border-radius: 0.6875rem;
  font-weight: 700;
  font-size: 1.0625rem;
  cursor: pointer;
  transition: all 0.2s;
  background-color: #0F5C2E;
  color: white;
  border: none;
}

.reapply-refund-btn:hover {
  background-color: #0a4220;
}

/* 商品清单 */
.products-section {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  background-color: white;
  padding: 2rem;
  border-radius: 0.75rem;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 1.375rem;
  font-weight: 700;
  letter-spacing: -0.02em;
  color: #051e05;
  padding-bottom: 0.875rem;
  border-bottom: 1px solid rgba(195, 200, 189, 0.2);
}

/* 品牌信息栏 */
.brand-info-bar {
  padding: 1rem 0;
  border-bottom: 1px solid rgba(195, 200, 189, 0.15);
  margin-bottom: 1rem;
}

/* 可点击的品牌栏 */
.brand-info-bar.clickable {
  cursor: pointer;
  transition: all 0.2s;
  border-radius: 8px;
  padding: 1rem 0.75rem;
  margin-bottom: 1rem;
}

.brand-info-bar.clickable:hover {
  background-color: rgba(21, 30, 5, 0.04);
  border-color: rgba(195, 200, 189, 0.3);
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(21, 30, 5, 0.08);
}

.brand-content {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.brand-logo {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  background-color: #efeee9;
  border: 2px solid rgba(195, 200, 189, 0.3);
  transition: all 0.2s;
}

.brand-info-bar.clickable:hover .brand-logo {
  border-color: #051e05;
  box-shadow: 0 0 0 3px rgba(21, 30, 5, 0.15);
}

.brand-name {
  font-size: 1rem;
  font-weight: 600;
  color: #051e05;
  transition: color 0.2s;
}

.brand-info-bar.clickable:hover .brand-name {
  color: #154212;
}

/* 品牌箭头图标 */
.brand-arrow {
  font-size: 1.125rem;
  color: #73796f;
  transition: all 0.2s;
  margin-left: auto;
}

.brand-info-bar.clickable:hover .brand-arrow {
  color: #051e05;
  transform: translateX(4px);
}

.products-list {
  display: flex;
  flex-direction: column;
  gap: 1.35rem;
}

.product-item {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  padding-bottom: 1.35rem;
  border-bottom: 1px solid rgba(195, 200, 189, 0.1);
}

.product-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

@media (min-width: 640px) {
  .product-item {
    flex-direction: row;
    gap: 1.25rem;
  }
}

.product-image {
  width: 5.5rem;
  height: 5.5rem;
  background-color: #efeee9;
  border-radius: 0.5rem;
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
  position: relative;
  transition: all 0.2s;
}

.product-image:hover {
  transform: scale(1.03);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.2s;
}

.product-image:hover img {
  opacity: 0.85;
}

/* 图片悬停遮罩层 */
.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(21, 30, 5, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 0.8125rem;
  font-weight: 600;
  opacity: 0;
  transition: opacity 0.2s;
  pointer-events: none;
}

.product-image:hover .image-overlay {
  opacity: 1;
}

.product-details {
  flex: 1;
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 0.875rem;
}

.product-name {
  font-weight: 700;
  font-size: 1.0625rem;
  color: #1a1c19;
  transition: color 0.2s;
}

/* 可点击的商品名称 */
.clickable-name {
  cursor: pointer;
}

.clickable-name:hover {
  color: #051e05;
  text-decoration: underline;
  text-decoration-color: rgba(21, 30, 5, 0.4);
  text-underline-offset: 3px;
}

/* 整个商品项可点击 */
.clickable-item {
  cursor: pointer;
  transition: all 0.2s;
}

.clickable-item:hover {
  background-color: rgba(244, 244, 239, 0.6);
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transform: translateY(-2px);
}

.clickable-item:hover .product-image {
  transform: scale(1.03);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.clickable-item:hover .product-name {
  color: #051e05;
}

.product-item:hover .product-name {
  color: #051e05;
}

/* 商品单位显示 - 替代原来的规格 */
.product-unit {
  color: #73796f;
  font-size: 0.8125rem;
  margin-top: 0.225rem;
  font-weight: 500;
}

.product-price {
  color: #051e05;
  font-weight: 700;
  margin-top: 0.45rem;
  font-size: 1.0625rem;
}

.product-right {
  text-align: right;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.5rem;
}

.product-qty {
  color: #434840;
  font-size: 0.875rem;
}

.after-sales-btn {
  background: none;
  border: none;
  color: #2e0e1e;
  font-size: 0.8125rem;
  font-weight: 500;
  cursor: pointer;
  transition: text-decoration 0.2s;
  text-decoration: underline;
  padding: 0.25rem 0;
}

.after-sales-btn:hover {
  opacity: 0.75;
}

.refund-applied {
  color: #6b7280;
  font-size: 0.8125rem;
  font-style: italic;
}

/* 右侧边栏 */
.tracking-card {
  background-color: #f4f4ef;
  padding: 1.75rem;
  border-radius: 0.75rem;
  margin-bottom: 2rem;
}

.sidebar-title {
  font-size: 0.85rem;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.04em;
  color: #434840;
  margin-bottom: 1.35rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.sidebar-title .material-symbols-outlined {
  color: #051e05;
}

.timeline {
  position: relative;
  padding-left: 0;
}

.timeline-node {
  position: relative;
  padding-left: 1.75rem;
  margin-bottom: 1.35rem;
}

.timeline-node:last-child {
  margin-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: 0;
  top: 0.115rem;
  width: 0.9375rem;
  height: 0.9375rem;
  border-radius: 9999px;
}

.timeline-dot.active {
  background-color: #051e05;
  border: 2.5px solid white;
  box-shadow: 0 0 0 2px #ccebc2;
}

.timeline-dot.inactive {
  background-color: #c3c8bd;
  border: 2.5px solid #f4f4ef;
}

.timeline-title {
  font-weight: 700;
  color: #051e05;
  font-size: 0.9375rem;
}

.timeline-title-inactive {
  font-weight: 500;
  color: #434840;
  font-size: 0.9375rem;
}

.timeline-desc {
  font-size: 0.75rem;
  color: #434840;
  margin-top: 0.225rem;
}

.timeline-time {
  font-size: 0.6875rem;
  color: #73796f;
  margin-top: 0.225rem;
}

.more-link {
  width: 100%;
  text-align: center;
  font-size: 0.875rem;
  font-weight: 700;
  color: #051e05;
  background: none;
  border: none;
  border-top: 1px solid rgba(195, 200, 189, 0.2);
  padding-top: 0.875rem;
  margin-top: 0.45rem;
  cursor: pointer;
  transition: opacity 0.2s;
}

.more-link:hover {
  opacity: 0.75;
}

/* 费用明细卡片 */
.cost-card {
  background-color: rgba(227, 227, 222, 0.3);
  padding: 1.75rem;
  border-radius: 0.75rem;
  margin-bottom: 1.35rem;
}

.cost-list {
  display: flex;
  flex-direction: column;
  gap: 0.9375rem;
}

.cost-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.875rem;
  color: #434840;
}

.cost-row.discount {
  color: #2e0e1e;
}

.cost-row .free-ship {
  color: #2c8c3e;
}

.cost-total {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  padding-top: 0.9375rem;
  border-top: 1px solid rgba(195, 200, 189, 0.3);
  font-weight: 700;
}

.cost-total span:last-child {
  font-size: 1.75rem;
  font-weight: 800;
  color: #051e05;
}

/* 操作按钮组 */
.action-group {
  display: flex;
  flex-direction: column;
  gap: 0.875rem;
}

.confirm-btn,
.pay-btn {
  width: 100%;
  background-color: #051e05;
  color: white;
  padding: 0.9375rem;
  border-radius: 0.6875rem;
  font-weight: 700;
  font-size: 1.0625rem;
  border: none;
  cursor: pointer;
  transition: transform 0.15s, opacity 0.2s;
}

.confirm-btn:active,
.pay-btn:active {
  transform: scale(0.98);
}

.confirm-btn:hover,
.pay-btn:hover {
  opacity: 0.92;
}

.refund-btn {
  width: 100%;
  background: none;
  border: 1px solid #c3c8bd;
  color: #434840;
  padding: 0.9375rem;
  border-radius: 0.6875rem;
  font-weight: 700;
  font-size: 1.0625rem;
  cursor: pointer;
  transition: background-color 0.2s;
}

.refund-btn:hover {
  background-color: #f4f4ef;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: 1.5rem;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 4px solid rgba(21, 30, 5, 0.1);
  border-left-color: #051e05;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  color: #434840;
  font-size: 1rem;
}

/* 错误状态 */
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: 1.25rem;
}

.error-icon {
  font-size: 64px;
  color: #dc2626;
}

.error-text {
  color: #434840;
  font-size: 1.125rem;
}

.retry-btn {
  background-color: #051e05;
  color: white;
  padding: 0.75rem 2rem;
  border-radius: 0.625rem;
  font-weight: 600;
  border: none;
  cursor: pointer;
  transition: opacity 0.2s;
}

.retry-btn:hover {
  opacity: 0.9;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .order-detail-container {
    padding: 1rem;
  }

  .page-title {
    font-size: 1.375rem;
  }

  .status-section {
    padding: 1.5rem;
  }

  .info-card {
    padding: 1.35rem;
  }

  .products-section {
    padding: 1.5rem;
  }

  .tracking-card,
  .cost-card {
    padding: 1.35rem;
  }

  .product-image {
    width: 4.5rem;
    height: 4.5rem;
  }

  .cost-total span:last-child {
    font-size: 1.5rem;
  }
}

/* 收货信息卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.35rem;
}

/* 地址操作按钮组 */
.address-actions {
  display: flex;
  gap: 0.625rem;
  align-items: center;
}

.modify-address-btn {
  padding: 0.4rem 1rem;
  border-radius: 0.5rem;
  font-weight: 600;
  font-size: 0.8125rem;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
}

.btn-icon {
  font-size: 1rem;
}

/* 新建地址按钮 - 深绿色主题 */
.add-address-btn {
  background-color: #051e05;
  color: white;
}

.add-address-btn:hover {
  background-color: #2d3a28;
  transform: translateY(-1px);
}

/* 修改地址按钮 - 浅绿色主题 */
.edit-address-btn {
  background-color: #d7e3d0;
  color: #5a6656;
}

.edit-address-btn:hover {
  background-color: #c2d3b8;
  transform: translateY(-1px);
}

/* 地址选择器样式 */
.address-selector-content {
  max-height: 400px;
  overflow-y: auto;
}

.address-tip {
  color: #434840;
  font-size: 0.9375rem;
  margin-bottom: 1rem;
  font-weight: 500;
}

.address-list-container {
  display: flex;
  flex-direction: column;
  gap: 0.875rem;
}

.address-item {
  padding: 1rem;
  border: 2px solid rgba(195, 200, 189, 0.2);
  border-radius: 0.625rem;
  cursor: pointer;
  transition: all 0.2s;
  background-color: white;
}

.address-item:hover {
  border-color: #051e05;
  background-color: #f9faf8;
}

.address-item.selected {
  border-color: #051e05;
  background-color: rgba(21, 30, 5, 0.04);
  box-shadow: 0 0 0 3px rgba(21, 30, 5, 0.1);
}

.address-item-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.5rem;
}

.address-name {
  font-weight: 700;
  color: #051e05;
  font-size: 1rem;
}

.address-phone {
  color: #434840;
  font-size: 0.875rem;
}

.default-tag {
  background-color: #051e05;
  color: white;
  padding: 0.15rem 0.5rem;
  border-radius: 9999px;
  font-size: 0.6875rem;
  font-weight: 700;
}

.address-detail {
  color: #434840;
  font-size: 0.875rem;
  line-height: 1.45;
  padding-left: 0.25rem;
}

.no-address {
  text-align: center;
  padding: 2rem;
  color: #6b7280;
}

.no-address p {
  margin-bottom: 1rem;
}

.go-to-address-btn {
  background-color: #051e05;
  color: white;
  padding: 0.65rem 1.5rem;
  border-radius: 0.5rem;
  font-weight: 600;
  border: none;
  cursor: pointer;
  transition: opacity 0.2s;
}

.go-to-address-btn:hover {
  opacity: 0.9;
}

/* 地址头部操作区域 */
.address-header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

/* 地址表单样式 */
.address-form {
  max-width: 100%;
}

.address-form .el-form-item {
  margin-bottom: 20px;
}

.address-form .el-input__wrapper,
.address-form .el-textarea__inner {
  border-radius: 8px;
  border: 1px solid #c2c9bb;
  transition: all 0.3s;
}

.address-form .el-input__wrapper:focus-within,
.address-form .el-textarea__inner:focus {
  border-color: #154212;
  box-shadow: 0 0 0 2px rgba(21, 66, 18, 0.2);
}

.address-form .el-textarea__inner {
  resize: vertical;
  min-height: 120px;
}

.address-form .el-checkbox__label {
  font-size: 0.875rem;
  color: #42493e;
}

.address-form .el-checkbox__input.is-checked .el-checkbox__inner {
  background-color: #154212;
  border-color: #154212;
}

/* 确认和取消按钮宽度调整 - 增加20% */
.el-dialog__footer .el-button {
  min-width: 120px !important;  /* 从100px增加到120px，增加20% */
  width: 120px !important;
  padding: 10px 0;
}

/* 地址弹框样式 - 与Address.vue一致 */
.address-dialog .form-input {
  width: 100%;
}

.address-dialog .form-textarea {
  width: 100%;
}

.dialog-btn {
  min-width: 120px;
  padding: 10px 24px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.9375rem;
  transition: all 0.2s;
}

.cancel-btn {
  background-color: #f5f5f5;
  color: #666;
  border: 1px solid #ddd;
}

.cancel-btn:hover {
  background-color: #ebebeb;
  color: #333;
}

.confirm-btn {
  background-color: #154212;
  color: white;
  border: none;
}

.confirm-btn:hover {
  background-color: #1a2d18;
}

.default-checkbox .el-checkbox__label {
  font-size: 0.875rem;
  color: #42493e;
}

.default-checkbox .el-checkbox__input.is-checked .el-checkbox__inner {
  background-color: #154212;
  border-color: #154212;
}

/* ========== 管理员专用样式 ========== */

/* 管理员操作按钮 */
.admin-refund-btn,
.admin-cancel-btn {
  width: 100%;
  padding: 0.9375rem;
  border-radius: 0.6875rem;
  font-weight: 700;
  font-size: 1.0625rem;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.admin-refund-btn {
  background-color: #dc2626;
  color: white;
}

.admin-refund-btn:hover {
  background-color: #b91c1c;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.3);
}

.admin-cancel-btn {
  background-color: #f59e0b;
  color: white;
}

.admin-cancel-btn:hover {
  background-color: #d97706;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
}

/* 管理员内部备注区域 */
.admin-notes-section {
  background-color: white;
  border-radius: 0.75rem;
  padding: 2rem;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  margin-top: 2rem;
}

.add-note-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.add-note-form :deep(.el-textarea__inner) {
  border-radius: 8px;
  border: 1px solid #c3c8bd;
  font-size: 14px;
  line-height: 1.6;
}

.add-note-form :deep(.el-textarea__inner:focus) {
  border-color: #051e05;
  box-shadow: 0 0 0 2px rgba(21, 30, 5, 0.1);
}

.add-note-btn {
  align-self: flex-end;
  padding: 0.75rem 2rem;
  background-color: #051e05;
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.add-note-btn:hover:not(:disabled) {
  background-color: #154212;
  transform: translateY(-1px);
}

.add-note-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

/* 备注列表 */
.notes-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.note-item {
  background-color: #f9faf8;
  border-left: 3px solid #051e05;
  padding: 1rem 1.25rem;
  border-radius: 6px;
  transition: all 0.2s;
}

.note-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.note-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.note-admin {
  font-weight: 700;
  color: #051e05;
  font-size: 14px;
}

.note-time {
  color: #78716c;
  font-size: 13px;
}

.note-content {
  color: #434840;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 0.75rem;
}

.note-actions {
  text-align: right;
}

.delete-note-btn {
  padding: 0.35rem 1rem;
  background: none;
  border: 1px solid #dc2626;
  color: #dc2626;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.delete-note-btn:hover {
  background-color: #dc2626;
  color: white;
}

.no-notes {
  text-align: center;
  padding: 2rem;
  color: #9ca3af;
  font-size: 14px;
  background-color: #fafafa;
  border-radius: 6px;
}

/* 状态时间线 */
.status-timeline-section {
  background-color: white;
  border-radius: 0.75rem;
  padding: 2rem;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  margin-top: 2rem;
}

.timeline-container {
  position: relative;
  padding-left: 30px;
  margin-top: 1.5rem;
}

.timeline-container::before {
  content: '';
  position: absolute;
  left: 10px;
  top: 0;
  bottom: 0;
  width: 2px;
  background-color: #e5e7eb;
}

.timeline-item {
  position: relative;
  padding-bottom: 2rem;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: -24px;
  top: 4px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background-color: #d1d5db;
  border: 3px solid white;
  box-shadow: 0 0 0 2px #d1d5db;
  z-index: 1;
}

.timeline-dot.active {
  background-color: #051e05;
  box-shadow: 0 0 0 2px #051e05;
}

.timeline-content {
  padding-left: 0.5rem;
}

.timeline-status {
  font-weight: 700;
  color: #051e05;
  font-size: 15px;
  margin-bottom: 0.25rem;
}

.timeline-desc {
  color: #6b7280;
  font-size: 13px;
  margin-bottom: 0.25rem;
}

.timeline-time {
  color: #9ca3af;
  font-size: 12px;
}
</style>
