<template>
  <div class="merchant-page">
    <div class="page-container">
    <main class="main-container">
      <div class="content-wrapper">
        <!-- Header Section -->
        <section class="header-section">
          <div class="header-left">
            <h1 class="order-title">订单号: {{ orderDetail.orderNo }}</h1>
            <div class="order-status">
              <span class="status-dot"></span>
              <span>当前状态：</span>
              <span class="status-text">{{ orderDetail.status }}</span>
              <el-tag v-if="orderDetail.refundStatus && orderDetail.refundStatus !== '无'" 
                      :type="orderDetail.refundStatus === '待审核' ? 'warning' : orderDetail.refundStatus === '已同意' ? 'success' : orderDetail.refundStatus === '已拒绝' ? 'danger' : 'info'" 
                      size="small" style="margin-left: 10px;">
                {{ orderDetail.refundStatus }}
              </el-tag>
            </div>
          </div>
          <div class="header-actions">
            <button v-if="orderDetail.status === '待发货' && (!orderDetail.refundStatus || orderDetail.refundStatus === '无' || orderDetail.refundStatus === '已拒绝')" class="btn-primary" @click="handleConfirmDelivery">确认发货</button>
            <button v-if="orderDetail.refundStatus && orderDetail.refundStatus !== '无' && orderDetail.refundStatus !== '已拒绝' && orderDetail.refundStatus !== '已同意'" class="btn-warning" @click="handleRefundAudit">处理售后</button>
          </div>
        </section>

        <!-- Progress Bar 进度条 -->
        <section class="progress-section">
          <div class="progress-track"></div>
          <div class="progress-fill" :style="{ width: progressWidth }"></div>
          <div class="steps-container">
            <div class="step" :class="{ completed: currentStep >= 1 }">
              <div class="step-circle">
                <span v-if="currentStep >= 1" class="material-symbols-outlined">check</span>
              </div>
              <div class="step-info">
                <p class="step-title">订单已提交</p>
                <p class="step-time">{{ formatDateTime(orderDetail.time) }}</p>
              </div>
            </div>
            <div class="step" :class="{ completed: currentStep >= 2, active: currentStep === 2 }">
              <div class="step-circle">
                <span v-if="currentStep >= 2" class="material-symbols-outlined">check</span>
                <div v-else-if="currentStep === 2" class="step-inner-dot"></div>
              </div>
              <div class="step-info">
                <p class="step-title" :class="{ active: currentStep === 2 }">支付成功</p>
                <p class="step-time">{{ formatDateTime(orderDetail.payTime) }}</p>
              </div>
            </div>
            <div class="step" :class="{ completed: currentStep >= 3, active: currentStep === 3 }">
              <div class="step-circle">
                <span v-if="currentStep >= 3" class="material-symbols-outlined">check</span>
                <div v-else-if="currentStep === 3" class="step-inner-dot"></div>
                <span v-else class="material-symbols-outlined">local_shipping</span>
              </div>
              <div class="step-info">
                <p class="step-title" :class="{ active: currentStep === 3 }">等待发货</p>
                <p class="step-time">{{ currentStep === 3 ? '预计今日发货' : '--' }}</p>
              </div>
            </div>
            <div class="step" :class="{ completed: currentStep >= 4, active: currentStep === 4 }">
              <div class="step-circle">
                <span v-if="currentStep >= 4" class="material-symbols-outlined">check</span>
                <div v-else-if="currentStep === 4" class="step-inner-dot"></div>
                <span v-else class="material-symbols-outlined">local_shipping</span>
              </div>
              <div class="step-info">
                <p class="step-title" :class="{ active: currentStep === 4 }">已发货</p>
                <p class="step-time">{{ formatDateTime(orderDetail.deliveryTime) }}</p>
              </div>
            </div>
            <div class="step" :class="{ completed: currentStep >= 5, active: currentStep === 5, refunded: isRefunded }">
              <div class="step-circle">
                <span v-if="isFinalStatus" class="material-symbols-outlined">check</span>
                <div v-else-if="currentStep === 5" class="step-inner-dot"></div>
                <span v-else class="material-symbols-outlined">task_alt</span>
              </div>
              <div class="step-info">
                <p class="step-title" :class="{ active: currentStep === 5 }">{{ isRefunded ? '退款完成' : '交易完成' }}</p>
                <p class="step-time">{{ isRefunded ? formatDateTime(orderDetail.refundTime) : formatDateTime(orderDetail.completeTime) }}</p>
              </div>
            </div>
          </div>
        </section>

        <!-- Product List Table 商品清单表格 -->
        <section class="product-section">
          <div class="product-header">
            <h3 class="product-title">商品清单 ({{ orderDetail.goodsList?.length || 0 }})</h3>
            <span class="product-count">共计 {{ totalNum }} 件商品</span>
          </div>
          <div class="table-wrapper">
            <table class="product-table">
              <thead>
                <tr>
                  <th>商品详情</th>
                  <th>规格</th>
                  <th class="text-right">单价</th>
                  <th class="text-center">数量</th>
                  <th class="text-right">小计</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in orderDetail.goodsList" :key="item.id" class="product-row">
                  <td>
                    <div class="product-cell">
                      <div class="product-img">
                        <img :src="getGoodsImgUrl(item.goodsImg)" :alt="item.goodsName" @error="handleImgError" />
                      </div>
                      <div>
                        <p class="product-name">{{ item.goodsName }}</p>
                      </div>
                    </div>
                  </td>
                  <td>
                    <p>{{ item.unit || '件' }}</p>
                  </td>
                  <td class="text-right">¥ {{ formatMoney(item.price) }}</td>
                  <td class="text-center">{{ item.num }}</td>
                  <td class="text-right price-highlight">¥ {{ formatMoney(item.price * item.num) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <!-- Two-Column Information 双栏信息 -->
        <div class="two-column-layout">
          <!-- Recipient Information 收货人信息 -->
          <div class="info-card">
            <div class="card-header">
              <h3 class="card-title">
                <span class="material-symbols-outlined">person</span>
                收货人信息
              </h3>
              <button v-if="orderDetail.status === '待发货' || orderDetail.status === '待支付'" class="edit-btn" @click="editAddress">修改地址</button>
            </div>
            <div class="card-content">
              <div>
                <p class="info-label">姓名</p>
                <p class="info-value">{{ orderDetail.consignee || '暂无' }}</p>
              </div>
              <div>
                <p class="info-label">联系电话</p>
                <p class="info-value">{{ formatPhone(orderDetail.phone) }}</p>
              </div>
              <div>
                <p class="info-label">收货地址</p>
                <p class="info-address">{{ orderDetail.fullAddress || '暂无' }}</p>
              </div>
              <div v-if="orderDetail.shipNo" class="logistics-section">
                <h4 class="logistics-title">物流信息</h4>
                <div class="logistics-card">
                  <span class="material-symbols-outlined">inventory</span>
                  <div>
                    <p class="logistics-number">{{ orderDetail.shipCompany }} {{ orderDetail.shipNo }}</p>
                    <p class="logistics-status">暂无实时轨迹，等待快递揽收</p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Order Summary 订单摘要 -->
          <div class="info-card">
            <h3 class="card-title">
              <span class="material-symbols-outlined">summarize</span>
              订单摘要
            </h3>
            <div class="card-content">
              <div class="summary-row">
                <span>下单时间</span>
                <span>{{ formatDateTime(orderDetail.time) }}</span>
              </div>
              <div class="summary-row">
                <span>支付方式</span>
                <span class="payment-method">
                  <span class="material-symbols-outlined" :class="getPaymentIcon(orderDetail.paymentMethod)">{{ getPaymentIconName(orderDetail.paymentMethod) }}</span>
                  {{ getPaymentName(orderDetail.paymentMethod) }}
                </span>
              </div>
              <div class="summary-row">
                <span>配送方式</span>
                <span>{{ orderDetail.deliveryMethod || '普通快递' }} ({{ (!orderDetail.shipFee || parseFloat(orderDetail.shipFee) === 0) ? '免运费' : '运费 ¥' + formatMoney(orderDetail.shipFee) }})</span>
              </div>
              <div class="financial-summary">
                <div class="financial-row">
                  <span>商品总额</span>
                  <span>¥ {{ formatMoney(orderDetail.totalAmount) }}</span>
                </div>
                <div class="financial-row">
                  <span>运费金额</span>
                  <span :class="{ 'free-shipping': !orderDetail.shipFee || orderDetail.shipFee === 0 }">+ ¥ {{ formatMoney(orderDetail.shipFee) || '0.00' }}</span>
                </div>
                <div v-if="orderDetail.discount > 0" class="financial-row">
                  <span>优惠券折扣</span>
                  <span class="discount">- ¥ {{ formatMoney(orderDetail.discount) }}</span>
                </div>
                <div class="total-row">
                  <span class="total-label">实收金额</span>
                  <div class="total-amount">
                    <span class="total-sub">含运费及税费</span>
                    <span class="total-price">¥ {{ calculateTotal() }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- 修改地址对话框 -->
    <el-dialog v-model="addressDialogVisible" title="修改收货地址" width="500px" :close-on-click-modal="false">
      <div class="address-form">
        <el-form :model="addressForm" label-width="100px">
          <el-form-item label="收货人" prop="consignee">
            <el-input v-model="addressForm.consignee" placeholder="请输入收货人姓名" />
          </el-form-item>
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="addressForm.phone" placeholder="请输入联系电话" />
          </el-form-item>
          <el-form-item label="所在地区">
            <div class="region-selectors">
              <el-select v-model="addressForm.province" placeholder="请选择省份" @change="onProvinceChange">
                <el-option v-for="province in provinces" :key="province" :label="province" :value="province" />
              </el-select>
              <el-select v-model="addressForm.city" placeholder="请选择城市" :disabled="!addressForm.province">
                <el-option v-for="city in cities" :key="city" :label="city" :value="city" />
              </el-select>
              <el-select v-model="addressForm.district" placeholder="请选择区县" :disabled="!addressForm.city">
                <el-option v-for="district in districts" :key="district" :label="district" :value="district" />
              </el-select>
            </div>
          </el-form-item>
          <el-form-item label="详细地址" prop="addressDetail">
            <el-input type="textarea" v-model="addressForm.addressDetail" placeholder="请输入详细地址" :rows="3" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="addressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存修改</el-button>
      </template>
    </el-dialog>

    <!-- 售后处理对话框 -->
    <el-dialog v-model="refundDialogVisible" title="售后处理" width="600px" :close-on-click-modal="false">
      <div class="refund-info-section">
        <div class="refund-info-card">
          <h4 class="refund-title">退款信息</h4>
          <div class="refund-detail-row">
            <span class="refund-label">退款类型：</span>
            <span class="refund-value">{{ orderDetail.refundType === 'only_refund' ? '仅退款' : '退货退款' }}</span>
          </div>
          <div class="refund-detail-row">
            <span class="refund-label">当前状态：</span>
            <el-tag :type="orderDetail.refundStatus === '待审核' ? 'warning' : 'info'" size="small">{{ orderDetail.refundStatus }}</el-tag>
          </div>
          <div class="refund-detail-row" v-if="orderDetail.refundReason">
            <span class="refund-label">退款原因：</span>
            <span class="refund-value">{{ orderDetail.refundReason }}</span>
          </div>
          <div class="refund-detail-row">
            <span class="refund-label">申请时间：</span>
            <span class="refund-value">{{ formatDateTime(orderDetail.refundTime) }}</span>
          </div>
          <div class="refund-detail-row">
            <span class="refund-label">退款金额：</span>
            <span class="refund-value refund-amount">¥ {{ formatMoney(orderDetail.totalAmount || 0) }}</span>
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
              <span class="option-title">同意{{ orderDetail.refundType === 'only_refund' ? '退款' : '退货退款' }}</span>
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const orderId = route.params.id

const orderDetail = ref({
  goodsList: []
})
const addressDialogVisible = ref(false)
const refundDialogVisible = ref(false)
const refundSubmitting = ref(false)
const addressForm = ref({
  consignee: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  addressDetail: ''
})

const refundAuditForm = ref({
  auditResult: 'agree',
  rejectReason: '',
  rejectRemark: ''
})

const provinces = ['请选择', '广东省', '北京市', '上海市', '浙江省', '江苏省', '四川省', '湖北省', '湖南省', '山东省', '河南省']
const cities = ref([])
const districts = ref([])

const cityMap = {
  '广东省': ['请选择', '深圳市', '广州市', '东莞市', '佛山市', '珠海市', '中山市'],
  '北京市': ['请选择', '东城区', '西城区', '朝阳区', '海淀区', '丰台区', '石景山区'],
  '上海市': ['请选择', '黄浦区', '徐汇区', '长宁区', '静安区', '普陀区', '虹口区'],
  '浙江省': ['请选择', '杭州市', '宁波市', '温州市', '嘉兴市', '湖州市', '绍兴市'],
  '江苏省': ['请选择', '南京市', '苏州市', '无锡市', '常州市', '南通市', '徐州市'],
  '四川省': ['请选择', '成都市', '绵阳市', '自贡市', '攀枝花市', '泸州市'],
  '湖北省': ['请选择', '武汉市', '黄石市', '十堰市', '宜昌市', '襄阳市'],
  '湖南省': ['请选择', '长沙市', '株洲市', '湘潭市', '衡阳市', '邵阳市'],
  '山东省': ['请选择', '济南市', '青岛市', '淄博市', '枣庄市', '东营市'],
  '河南省': ['请选择', '郑州市', '开封市', '洛阳市', '平顶山市', '安阳市']
}

const districtMap = {
  '深圳市': ['请选择', '南山区', '福田区', '宝安区', '龙华区', '罗湖区', '龙岗区'],
  '广州市': ['请选择', '天河区', '越秀区', '海珠区', '白云区', '番禺区'],
  '杭州市': ['请选择', '西湖区', '上城区', '下城区', '江干区', '拱墅区'],
  '南京市': ['请选择', '玄武区', '秦淮区', '鼓楼区', '建邺区', '栖霞区'],
  '成都市': ['请选择', '锦江区', '青羊区', '金牛区', '武侯区', '成华区'],
  '武汉市': ['请选择', '江岸区', '江汉区', '硚口区', '汉阳区', '武昌区']
}

const currentStep = computed(() => {
  const status = (orderDetail.value.status || '').trim()
  const refundStatus = (orderDetail.value.refundStatus || '').trim()
  if ('已退款' === status || '已同意' === refundStatus) return 5
  switch (status) {
    case '待支付': return 1
    case '待发货': return 3
    case '已发货': return 4
    case '已完成': return 5
    case '已取消': return 1
    default: return 1
  }
})

const isRefunded = computed(() => {
  const status = (orderDetail.value.status || '').trim()
  const refundStatus = (orderDetail.value.refundStatus || '').trim()
  return '已退款' === status || '已同意' === refundStatus
})

const isFinalStatus = computed(() => {
  const status = (orderDetail.value.status || '').trim()
  return ['已完成', '已退款', '已取消'].includes(status) || isRefunded.value
})

const progressWidth = computed(() => {
  return `${((currentStep.value - 1) / 4) * 100}%`
})

const totalNum = computed(() => {
  return orderDetail.value.goodsList?.reduce((sum, item) => sum + (item.num || 0), 0) || 0
})

const formatPhone = (phone) => {
  if (!phone) return '--'
  return phone.replace(/(\d{3})(\d{4})(\d{4})/, '$1-****-$3')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '--'
  return dateTime.replace('T', ' ')
}

const DEFAULT_IMG = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA2NCA2NCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHJ4PSI0IiBmaWxsPSIjRjRGNEVGIi8+PHBhdGggZD0iTTMyIDI4QzM0LjIxIDMwIDM2IDMyLjc5IDM2IDM1SDI4QzI4IDMyLjcyIDI5Ljc5IDMwIDMyIDI4WiIgZmlsbD0iI0NDQzU0NiIvPjxjaXJjbGUgY3g9IjMyIiBjeT0iMzgiIHI9IjEiIGZpbGw9IiNDQzM1NDYiLz48L3N2Zz4='

const getGoodsImgUrl = (img) => {
  if (!img) return DEFAULT_IMG
  if (img.startsWith('http')) {
    if (img.includes('placeholder.com') || img.includes('placehold.co') || img.includes('via.placeholder')) {
      return DEFAULT_IMG
    }
    return img
  }
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${img}`
}

const handleImgError = (event) => {
  event.target.src = DEFAULT_IMG
}

const getPaymentName = (method) => {
  const map = {
    'wechat': '微信支付',
    'alipay': '支付宝',
    'bank': '银行卡'
  }
  return map[method] || method || '--'
}

const getPaymentIconName = (method) => {
  const map = {
    'wechat': 'account_balance_wallet',
    'alipay': 'payments',
    'bank': 'credit_card'
  }
  return map[method] || 'account_balance_wallet'
}

const getPaymentIcon = (method) => {
  const map = {
    'wechat': 'wechat-icon',
    'alipay': 'alipay-icon',
    'bank': 'bank-icon'
  }
  return map[method] || ''
}

const formatMoney = (value) => {
  if (value === null || value === undefined || value === '') return '0.00'
  const num = parseFloat(value)
  if (isNaN(num)) return '0.00'
  return num.toFixed(2)
}

const calculateTotal = () => {
  const totalAmount = parseFloat(orderDetail.value.totalAmount) || 0
  const shipFee = parseFloat(orderDetail.value.shipFee) || 0
  const discount = parseFloat(orderDetail.value.discount) || 0
  return (totalAmount + shipFee - discount).toFixed(2)
}

const onProvinceChange = () => {
  cities.value = cityMap[addressForm.value.province] || []
  addressForm.value.city = ''
  districts.value = []
  addressForm.value.district = ''
}

const onCityChange = () => {
  districts.value = districtMap[addressForm.value.city] || []
  addressForm.value.district = ''
}

const getMerchantToken = () => {
  const merchant = JSON.parse(localStorage.getItem('system-merchant') || '{}')
  return merchant.token || ''
}

const fetchOrderDetail = async () => {
  try {
    const token = getMerchantToken()
    const response = await request.get(`/api/merchant/orders/selectById/${orderId}`, {
      headers: { 'Authorization': `Bearer ${token}` }
    })

    if (response.code === '200') {
      const mainOrder = response.data
      orderDetail.value = mainOrder

      const orderNo = mainOrder.orderNo
      if (orderNo) {
        const goodsResponse = await request.get(`/api/merchant/orders/selectByOrderNo/${orderNo}`, {
          headers: { 'Authorization': `Bearer ${token}` }
        })
        if (goodsResponse.code === '200') {
          const goodsList = goodsResponse.data || []
          orderDetail.value.goodsList = goodsList.map(item => ({
            id: item.id,
            goodsId: item.goodsId,
            goodsName: item.goodsName,
            goodsImg: item.goodsImg,
            num: item.num,
            price: parseFloat(item.price) || (item.totalAmount && item.num ? item.totalAmount / item.num : 0),
            unit: item.unit || '件'
          }))
        }
      } else {
        orderDetail.value.goodsList = [mainOrder]
      }

      if (orderDetail.value.consignee) {
        addressForm.value = {
          consignee: orderDetail.value.consignee,
          phone: orderDetail.value.phone || '',
          province: orderDetail.value.province || '',
          city: orderDetail.value.city || '',
          district: orderDetail.value.district || '',
          addressDetail: orderDetail.value.addressDetail || ''
        }
        if (addressForm.value.province) {
          cities.value = cityMap[addressForm.value.province] || []
          if (addressForm.value.city) {
            districts.value = districtMap[addressForm.value.city] || []
          }
        }
      }
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('获取订单详情失败')
  }
}

const handleConfirmDelivery = async () => {
  try {
    const confirmResult = await ElMessageBox.confirm(
      `确认要发货订单 ${orderDetail.value.orderNo} 吗？`,
      '确认发货',
      {
        confirmButtonText: '确认发货',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await request.put(`/api/merchant/orders/deliver/${orderId}`)

    if (response.code === '200') {
      ElMessage.success('发货成功！已通知用户')
      fetchOrderDetail()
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

const handleRefundAudit = () => {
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
      id: orderId,
      refundStatus: refundAuditForm.value.auditResult === 'agree' ? '已同意' : '已拒绝',
      rejectReason: refundAuditForm.value.auditResult === 'reject' ? refundAuditForm.value.rejectReason : null,
      rejectRemark: refundAuditForm.value.auditResult === 'reject' ? refundAuditForm.value.rejectRemark : null
    }

    const response = await request.put('/api/orders/auditRefund', auditData)

    if (response.code === '200') {
      const actionText = refundAuditForm.value.auditResult === 'agree' ? '同意' : '拒绝'
      ElMessage.success(`已${actionText}退款申请`)
      refundDialogVisible.value = false
      fetchOrderDetail()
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

const editAddress = () => {
  addressDialogVisible.value = true
}

const saveAddress = async () => {
  if (!addressForm.value.consignee || !addressForm.value.phone) {
    ElMessage.error('请填写收货人姓名和联系电话')
    return
  }

  try {
    const token = getMerchantToken()
    const response = await request.put('/api/merchant/orders/updateAddress', {
      id: orderId,
      consignee: addressForm.value.consignee,
      phone: addressForm.value.phone,
      province: addressForm.value.province,
      city: addressForm.value.city,
      district: addressForm.value.district,
      addressDetail: addressForm.value.addressDetail,
      fullAddress: `${addressForm.value.province}${addressForm.value.city}${addressForm.value.district}${addressForm.value.addressDetail}`
    }, {
      headers: { 'Authorization': `Bearer ${token}` }
    })

    if (response.code === '200') {
      ElMessage.success('地址修改成功！')
      addressDialogVisible.value = false
      fetchOrderDetail()
    } else {
      ElMessage.error('地址修改失败: ' + response.data.msg)
    }
  } catch (error) {
    console.error('修改地址失败:', error)
    ElMessage.error('网络错误，请重试')
  }
}

onMounted(() => {
  fetchOrderDetail()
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

.main-container {
  flex: 1;
  max-width: 100%;
  min-height: 100vh;
}

.content-wrapper {
  padding: 4rem 1.5rem 4rem;
}

/* Header Section */
.header-section {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 3rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.order-title {
  font-size: 2rem;
  font-weight: 800;
  letter-spacing: -0.025em;
  color: #1a1c19;
  margin-bottom: 0.5rem;
}

.order-status {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #434840;
  font-size: 0.875rem;
}

.status-dot {
  width: 0.5rem;
  height: 0.5rem;
  background-color: #051e05;
  border-radius: 9999px;
}

.status-text {
  font-weight: 700;
  color: #051e05;
}

.header-actions {
  display: flex;
  gap: 0.75rem;
}

.btn-outline {
  padding: 0.625rem 1.5rem;
  background: none;
  border: 1px solid rgba(195, 200, 189, 0.3);
  border-radius: 0.5rem;
  font-size: 0.875rem;
  font-weight: 700;
  cursor: pointer;
  transition: background-color 0.2s;
}

.btn-outline:hover {
  background-color: #f4f4ef;
}

.btn-primary {
  padding: 0.625rem 1.5rem;
  background-color: #051e05;
  color: white;
  border: none;
  border-radius: 0.5rem;
  font-size: 0.875rem;
  font-weight: 700;
  cursor: pointer;
  transition: opacity 0.2s;
  box-shadow: 0 4px 6px -1px rgba(5, 30, 5, 0.1);
}

.btn-primary:active {
  transform: scale(0.98);
}

/* Progress Section */
.progress-section {
  position: relative;
  padding: 2rem 0;
  margin-bottom: 3rem;
}

.progress-track {
  position: absolute;
  top: 2rem;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #e3e3de;
}

.progress-fill {
  position: absolute;
  top: 2rem;
  left: 0;
  height: 2px;
  background-color: #051e05;
  transition: width 0.3s;
}

.steps-container {
  position: relative;
  display: flex;
  justify-content: space-between;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.75rem;
  text-align: center;
  flex: 1;
}

.step-circle {
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 9999px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #e3e3de;
  color: #434840;
  position: relative;
  z-index: 1;
}

.step.completed .step-circle {
  background-color: #051e05;
  color: white;
  box-shadow: 0 4px 6px -1px rgba(5, 30, 5, 0.2);
}

.step.refunded .step-circle {
  background-color: #c45c48;
  color: white;
  box-shadow: 0 4px 6px -1px rgba(196, 92, 72, 0.3);
}

.step.refunded .step-title {
  color: #c45c48;
}

.step.active .step-circle {
  background-color: white;
  border: 4px solid #051e05;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.step-inner-dot {
  width: 0.5rem;
  height: 0.5rem;
  background-color: #051e05;
  border-radius: 9999px;
}

.step-circle .material-symbols-outlined {
  font-size: 1rem;
}

.step-title {
  font-size: 0.875rem;
  font-weight: 700;
  color: #1a1c19;
}

.step-title.active {
  color: #051e05;
}

.step-time {
  font-size: 0.625rem;
  color: #434840;
  margin-top: 0.25rem;
}

.step:not(.completed):not(.active) .step-title {
  opacity: 0.4;
}

/* Product Section */
.product-section {
  background-color: white;
  border-radius: 1rem;
  overflow: hidden;
  margin-bottom: 3rem;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.product-header {
  padding: 1.5rem 2rem;
  background-color: rgba(218, 218, 213, 0.2);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-title {
  font-size: 1.125rem;
  font-weight: 700;
}

.product-count {
  font-size: 0.75rem;
  color: #434840;
}

.table-wrapper {
  overflow-x: auto;
}

.product-table {
  width: 100%;
  text-align: left;
  border-collapse: collapse;
}

.product-table thead tr {
  background-color: rgba(218, 218, 213, 0.4);
}

.product-table th {
  padding: 1rem 2rem;
  font-size: 0.625rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #434840;
}

.product-row {
  border-bottom: 1px solid rgba(195, 200, 189, 0.1);
  transition: background-color 0.2s;
}

.product-row:hover {
  background-color: #efeee9;
}

.product-table td {
  padding: 1.5rem 2rem;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.product-img {
  width: 4rem;
  height: 4rem;
  border-radius: 0.5rem;
  overflow: hidden;
  flex-shrink: 0;
  background-color: #efeee9;
}

.product-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-name {
  font-weight: 700;
  margin-bottom: 0.25rem;
  line-height: 1.3;
}

.text-right {
  text-align: right;
}

.text-center {
  text-align: center;
}

.price-highlight {
  font-weight: 700;
  color: #051e05;
}

/* Two Column Layout */
.two-column-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 2rem;
  margin-bottom: 3rem;
}

@media (min-width: 768px) {
  .two-column-layout {
    grid-template-columns: 1fr 1fr;
  }
}

.info-card {
  background-color: white;
  padding: 2rem;
  border-radius: 1rem;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.card-title {
  font-size: 1.125rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.card-title .material-symbols-outlined {
  color: #051e05;
}

.edit-btn {
  background: none;
  border: none;
  font-size: 0.75rem;
  font-weight: 700;
  color: #051e05;
  cursor: pointer;
  transition: text-decoration 0.2s;
}

.edit-btn:hover {
  text-decoration: underline;
}

.card-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.info-label {
  font-size: 0.625rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #434840;
  margin-bottom: 0.25rem;
}

.info-value {
  font-size: 1rem;
  font-weight: 600;
  color: #1a1c19;
}

.info-address {
  color: #434840;
  line-height: 1.5;
}

.logistics-section {
  margin-top: 0.5rem;
  padding-top: 1.5rem;
  border-top: 1px solid rgba(195, 200, 189, 0.1);
}

.logistics-title {
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #434840;
  margin-bottom: 1rem;
}

.logistics-card {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem;
  background-color: #f4f4ef;
  border-radius: 0.5rem;
  border: 1px solid rgba(5, 30, 5, 0.05);
}

.logistics-card .material-symbols-outlined {
  color: #051e05;
}

.logistics-number {
  font-size: 0.875rem;
  font-weight: 700;
}

.logistics-status {
  font-size: 0.625rem;
  color: #434840;
}

/* Order Summary */
.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.875rem;
}

.summary-row span:first-child {
  color: #434840;
}

.summary-row span:last-child {
  font-weight: 500;
}

.payment-method {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.payment-method .material-symbols-outlined {
  font-size: 1rem;
  color: #2c8c3e;
}

.payment-method .wechat-icon {
  color: #07C160;
}

.payment-method .alipay-icon {
  color: #1677FF;
}

.payment-method .bank-icon {
  color: #F5A623;
}

.financial-summary {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(195, 200, 189, 0.3);
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.financial-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.875rem;
  color: #434840;
}

.free-shipping {
  color: #2c8c3e;
  font-weight: 500;
}

.discount {
  color: #ba1a1a;
  font-weight: 500;
}

.total-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  padding-top: 1rem;
  border-top: 1px dashed rgba(195, 200, 189, 0.3);
}

.total-label {
  font-size: 1rem;
  font-weight: 700;
}

.total-amount {
  text-align: right;
}

.total-sub {
  font-size: 0.625rem;
  color: #434840;
  display: block;
  margin-bottom: 0.25rem;
}

.total-price {
  font-size: 1.625rem;
  font-weight: 800;
  letter-spacing: -0.025em;
  color: #051e05;
}

/* Address Form */
.address-form :deep(.el-form-item) {
  margin-bottom: 10px;
}

.region-selectors {
  display: flex;
  gap: 0.5rem;
}

.region-selectors .el-select {
  flex: 1;
}

.btn-warning {
  background-color: #f59e0b;
  color: white;
  border: none;
  padding: 0.625rem 1.5rem;
  border-radius: 0.375rem;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-warning:hover {
  background-color: #d97706;
}

.refund-info-section {
  margin-bottom: 1rem;
}

.refund-info-card {
  background: #fef3c7;
  border: 1px solid #fde68a;
  border-radius: 0.5rem;
  padding: 1rem;
}

.refund-title {
  margin: 0 0 0.75rem 0;
  font-size: 1rem;
  font-weight: 600;
  color: #92400e;
}

.refund-detail-row {
  display: flex;
  align-items: center;
  margin-bottom: 0.5rem;
}

.refund-label {
  color: #78716c;
  font-size: 0.875rem;
  min-width: 80px;
}

.refund-value {
  color: #1c1917;
  font-size: 0.875rem;
  font-weight: 500;
}

.refund-amount {
  color: #dc2626;
  font-weight: 700;
  font-size: 1.125rem !important;
}

.audit-action-section {
  padding: 0.5rem 0;
}

.audit-title {
  margin: 0 0 1rem 0;
  font-size: 0.95rem;
  font-weight: 600;
  color: #374151;
}

.audit-radio-group {
  width: 100%;
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.audit-radio-group .el-radio {
  display: block;
  margin-bottom: 1rem;
  width: 100%;
  border: 1px solid #e5e7eb;
  border-radius: 0.5rem;
  padding: 1rem;
  transition: all 0.2s;
}

.audit-radio-group .el-radio:hover {
  border-color: #3b82f6;
  background-color: #eff6ff;
}

.audit-radio-group .el-radio.is-checked {
  border-color: #3b82f6;
  background-color: #dbeafe;
}

.audit-option {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 1.25rem;
  border: 2px solid #e5e7eb;
  border-radius: 0.75rem;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
  flex: 1;
}

.audit-option:hover {
  border-color: #93c5fd;
  background: #f0f9ff;
}

.audit-option.active {
  border-color: #3b82f6;
  background: #eff6ff;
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
  border: 2px solid #d1d5db;
  border-radius: 50%;
  position: relative;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.radio-circle.checked {
  border-color: #3b82f6;
  background: #3b82f6;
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
  font-size: 1rem;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.4;
}

.option-desc {
  font-size: 0.85rem;
  color: #6b7280;
  line-height: 1.4;
}

.reject-reason-section {
  margin-top: 1.25rem;
  padding: 1.5rem;
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 0.75rem;
}

.reject-reason-section :deep(.el-form-item) {
  margin-bottom: 1rem;
}

.reject-reason-section :deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

.dialog-footer-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  padding-top: 0.5rem;
}

.cancel-btn,
.confirm-btn {
  min-width: 140px !important;
  height: 44px !important;
  font-size: 1rem !important;
  font-weight: 500 !important;
  border-radius: 0.5rem !important;
}

.cancel-btn {
  background: #f3f4f6;
  border-color: #d1d5db;
  color: #374151;
}

.cancel-btn:hover {
  background: #e5e7eb;
  border-color: #9ca3af;
}

.confirm-btn {
  box-shadow: 0 4px 6px -1px rgba(59, 130, 246, 0.3), 0 2px 4px -1px rgba(59, 130, 246, 0.06);
}
</style>