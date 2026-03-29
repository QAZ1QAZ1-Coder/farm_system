<template>
  <div class="order-detail-page">
    <div class="page-header">
      <el-button @click="goBack" text>
        <el-icon><ArrowLeft /></el-icon>
        返回订单列表
      </el-button>
      <span class="page-title">订单详情</span>
    </div>

    <div class="detail-container" v-if="orderInfo" v-loading="loading">
      <div class="status-card">
        <div class="status-icon">
          <el-icon v-if="orderInfo.status === '待支付'" :size="40" color="#e6a23c"><Clock /></el-icon>
          <el-icon v-else-if="orderInfo.status === '待发货'" :size="40" color="#409eff"><Box /></el-icon>
          <el-icon v-else-if="orderInfo.status === '已发货'" :size="40" color="#67c23a"><Van /></el-icon>
          <el-icon v-else-if="orderInfo.status === '已完成'" :size="40" color="#67c23a"><CircleCheck /></el-icon>
          <el-icon v-else-if="orderInfo.status === '已取消'" :size="40" color="#909399"><CircleClose /></el-icon>
          <el-icon v-else-if="orderInfo.status === '已退款'" :size="40" color="#f56c6c"><RefreshLeft /></el-icon>
        </div>
        <div class="status-info">
          <div class="status-text">{{ orderInfo.status }}</div>
          <div class="status-desc" v-if="orderInfo.status === '待支付'">
            请在{{ formatExpireTime(orderInfo.expireTime) }}前完成支付
          </div>
          <div class="status-desc" v-else-if="orderInfo.status === '待发货'">
            商家正在准备发货，请耐心等待
          </div>
          <div class="status-desc" v-else-if="orderInfo.status === '已发货'">
            商品正在配送中，请注意查收
          </div>
          <div class="status-desc" v-else-if="orderInfo.status === '已完成'">
            订单已完成，感谢您的购买
          </div>
          <div class="status-desc" v-else-if="orderInfo.status === '已取消'">
            订单已取消
          </div>
          <div class="status-desc" v-else-if="orderInfo.status === '已退款'">
            退款已完成
          </div>
        </div>
        <div class="status-actions">
          <template v-if="user.role === 'USER'">
            <el-button v-if="orderInfo.status === '待支付'" type="primary" @click="payOrder">立即支付</el-button>
            <el-button v-if="orderInfo.status === '待支付'" @click="cancelOrder">取消订单</el-button>
            <el-button v-if="orderInfo.status === '已发货'" type="primary" @click="confirmReceipt">确认收货</el-button>
            <el-button v-if="['待发货', '已发货', '已完成'].includes(orderInfo.status) && !orderInfo.refundStatus" type="warning" @click="showRefundDialog">申请退款</el-button>
          </template>
          <template v-if="user.role === 'ADMIN'">
            <el-button v-if="orderInfo.status === '待发货'" type="primary" @click="deliver">发货</el-button>
            <el-button v-if="orderInfo.refundStatus === '待审核'" type="warning" @click="showAuditDialog">审核退款</el-button>
          </template>
        </div>
      </div>

      <div class="info-card">
        <div class="card-title">收货信息</div>
        <div class="address-info">
          <div class="address-row">
            <span class="label">收货人：</span>
            <span class="value">{{ orderInfo.consignee || '-' }}</span>
          </div>
          <div class="address-row">
            <span class="label">联系电话：</span>
            <span class="value">{{ orderInfo.phone || '-' }}</span>
          </div>
          <div class="address-row">
            <span class="label">收货地址：</span>
            <span class="value">{{ getFullAddress(orderInfo) }}</span>
          </div>
        </div>
      </div>

      <div class="info-card">
        <div class="card-title">商品信息</div>
        <div class="goods-info" @click="goToGoodsDetail">
          <el-image 
            :src="orderInfo.goodsImg" 
            style="width: 100px; height: 100px; border-radius: 8px;"
            fit="cover"
          >
            <template #error>
              <div style="width: 100px; height: 100px; background: #f5f5f5; display: flex; align-items: center; justify-content: center;">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
          <div class="goods-detail">
            <div class="goods-name">{{ orderInfo.goodsName }}</div>
            <div class="goods-specials" v-if="orderInfo.specials">{{ orderInfo.specials }}</div>
            <div class="goods-price-row">
              <span class="price">¥{{ orderInfo.price }}</span>
              <span class="unit" v-if="orderInfo.unit">/{{ orderInfo.unit }}</span>
              <span class="num">× {{ orderInfo.num }}</span>
            </div>
          </div>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="info-card">
        <div class="card-title">订单信息</div>
        <div class="order-info">
          <div class="info-row">
            <span class="label">订单编号：</span>
            <span class="value">{{ orderInfo.orderNo }}</span>
            <el-button text type="primary" size="small" @click="copyOrderNo">复制</el-button>
          </div>
          <div class="info-row">
            <span class="label">下单时间：</span>
            <span class="value">{{ orderInfo.time }}</span>
          </div>
          <div class="info-row" v-if="orderInfo.payTime">
            <span class="label">支付时间：</span>
            <span class="value">{{ formatTime(orderInfo.payTime) }}</span>
          </div>
          <div class="info-row" v-if="orderInfo.paymentMethod">
            <span class="label">支付方式：</span>
            <span class="value">{{ getPaymentMethod(orderInfo.paymentMethod) }}</span>
          </div>
          <div class="info-row" v-if="orderInfo.deliveryTime">
            <span class="label">发货时间：</span>
            <span class="value">{{ formatTime(orderInfo.deliveryTime) }}</span>
          </div>
          <div class="info-row" v-if="orderInfo.completeTime">
            <span class="label">完成时间：</span>
            <span class="value">{{ formatTime(orderInfo.completeTime) }}</span>
          </div>
        </div>
      </div>

      <div class="info-card">
        <div class="card-title">费用明细</div>
        <div class="fee-info">
          <div class="fee-row">
            <span class="label">商品金额：</span>
            <span class="value">¥{{ (orderInfo.price * orderInfo.num).toFixed(2) }}</span>
          </div>
          <div class="fee-row">
            <span class="label">运费：</span>
            <span class="value">¥0.00</span>
          </div>
          <div class="fee-row total">
            <span class="label">实付金额：</span>
            <span class="value price">¥{{ orderInfo.total || (orderInfo.price * orderInfo.num).toFixed(2) }}</span>
          </div>
        </div>
      </div>

      <div class="info-card" v-if="orderInfo.refundStatus">
        <div class="card-title">退款信息</div>
        <div class="refund-info">
          <div class="info-row">
            <span class="label">退款状态：</span>
            <el-tag v-if="orderInfo.refundStatus === '待审核'" type="warning">待审核</el-tag>
            <el-tag v-else-if="orderInfo.refundStatus === '已同意'" type="success">已同意</el-tag>
            <el-tag v-else-if="orderInfo.refundStatus === '已拒绝'" type="danger">已拒绝</el-tag>
          </div>
          <div class="info-row" v-if="orderInfo.refundReason">
            <span class="label">退款原因：</span>
            <span class="value">{{ orderInfo.refundReason }}</span>
          </div>
          <div class="info-row" v-if="orderInfo.refundTime">
            <span class="label">申请时间：</span>
            <span class="value">{{ formatTime(orderInfo.refundTime) }}</span>
          </div>
          <div class="info-row" v-if="orderInfo.refundRejectReason">
            <span class="label">拒绝原因：</span>
            <span class="value" style="color: #f56c6c;">{{ orderInfo.refundRejectReason }}</span>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="refundVisible" title="申请退款" width="500px">
      <el-form :model="refundForm" label-width="100px">
        <el-form-item label="退款原因">
          <el-select v-model="refundForm.refundReason" placeholder="请选择退款原因" style="width: 100%">
            <el-option label="不想要了" value="不想要了"></el-option>
            <el-option label="商品与描述不符" value="商品与描述不符"></el-option>
            <el-option label="商品质量问题" value="商品质量问题"></el-option>
            <el-option label="商品损坏" value="商品损坏"></el-option>
            <el-option label="其他原因" value="其他原因"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="退款金额">
          <span style="color: #e74c3c; font-size: 18px; font-weight: bold;">
            ¥{{ (orderInfo.price * orderInfo.num).toFixed(2) }}
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRefund">提交申请</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="auditVisible" title="审核退款" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="退款原因">{{ orderInfo.refundReason }}</el-descriptions-item>
        <el-descriptions-item label="退款金额">
          <span style="color: #e74c3c; font-weight: bold;">¥{{ (orderInfo.price * orderInfo.num).toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatTime(orderInfo.refundTime) }}</el-descriptions-item>
      </el-descriptions>
      <el-form :model="auditForm" label-width="100px" style="margin-top: 20px;">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.refundStatus">
            <el-radio label="已同意">同意退款</el-radio>
            <el-radio label="已拒绝">拒绝退款</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="拒绝原因" v-if="auditForm.refundStatus === '已拒绝'">
          <el-input 
            v-model="auditForm.refundRejectReason" 
            type="textarea" 
            :rows="3"
            placeholder="请输入拒绝原因"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">确认审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Clock, Box, Van, CircleCheck, CircleClose, RefreshLeft, Picture, ArrowRight } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const orderInfo = ref(null)
const refundVisible = ref(false)
const refundForm = reactive({
  refundReason: ''
})
const auditVisible = ref(false)
const auditForm = reactive({
  refundStatus: '已同意',
  refundRejectReason: ''
})

const user = computed(() => {
  return JSON.parse(localStorage.getItem('system-user') || '{}')
})

const loadOrderDetail = () => {
  const orderId = route.query.id
  if (!orderId) {
    ElMessage.error('订单ID不存在')
    goBack()
    return
  }

  loading.value = true
  request.get(`/orders/selectById/${orderId}`).then(res => {
    if (res.code === '200') {
      orderInfo.value = res.data
    } else {
      ElMessage.error(res.msg || '获取订单详情失败')
      goBack()
    }
  }).catch(err => {
    console.error('获取订单详情失败:', err)
    ElMessage.error('获取订单详情失败')
    goBack()
  }).finally(() => {
    loading.value = false
  })
}

const goBack = () => {
  router.back()
}

const goToGoodsDetail = () => {
  if (orderInfo.value && orderInfo.value.goodsId) {
    router.push({
      path: '/goodsDetail',
      query: { id: orderInfo.value.goodsId }
    })
  }
}

const getFullAddress = (order) => {
  if (!order) return '-'
  return (order.province || '') + (order.city || '') + (order.district || '') + (order.addressDetail || '')
}

const formatTime = (time) => {
  if (!time) return '-'
  if (typeof time === 'string') return time
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const formatExpireTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = date - now
  if (diff <= 0) return '已超时'
  const minutes = Math.floor(diff / 60000)
  if (minutes > 60) {
    const hours = Math.floor(minutes / 60)
    return `${hours}小时${minutes % 60}分钟`
  }
  return `${minutes}分钟`
}

const getPaymentMethod = (method) => {
  const methods = {
    'wechat': '微信支付',
    'alipay': '支付宝',
    'bank': '银行卡'
  }
  return methods[method] || method || '-'
}

const copyOrderNo = () => {
  if (orderInfo.value && orderInfo.value.orderNo) {
    navigator.clipboard.writeText(orderInfo.value.orderNo).then(() => {
      ElMessage.success('订单编号已复制')
    }).catch(() => {
      ElMessage.error('复制失败')
    })
  }
}

const payOrder = () => {
  ElMessageBox.confirm('确认支付该订单吗？', '支付确认', { type: 'info' }).then(() => {
    request.post('/orders/pay', {
      orderId: orderInfo.value.id,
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

const cancelOrder = () => {
  ElMessageBox.confirm('确定取消该订单吗？', '取消订单', { type: 'warning' }).then(() => {
    request.put(`/orders/cancel/${orderInfo.value.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('订单已取消')
        loadOrderDetail()
      } else {
        ElMessage.error(res.msg || '取消失败')
      }
    })
  }).catch(() => {})
}

const confirmReceipt = () => {
  ElMessageBox.confirm('确认已收到商品吗？', '确认收货', { type: 'info' }).then(() => {
    request.put(`/orders/confirmReceipt/${orderInfo.value.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('已确认收货')
        loadOrderDetail()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    })
  }).catch(() => {})
}

const deliver = () => {
  ElMessageBox.confirm('确认发货吗？', '发货确认', { type: 'info' }).then(() => {
    request.put(`/orders/deliver/${orderInfo.value.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('发货成功')
        loadOrderDetail()
      } else {
        ElMessage.error(res.msg || '发货失败')
      }
    })
  }).catch(() => {})
}

const showRefundDialog = () => {
  refundForm.refundReason = ''
  refundVisible.value = true
}

const submitRefund = () => {
  if (!refundForm.refundReason) {
    ElMessage.warning('请选择退款原因')
    return
  }

  request.post('/orders/applyRefund', {
    id: orderInfo.value.id,
    refundReason: refundForm.refundReason
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('退款申请已提交')
      refundVisible.value = false
      loadOrderDetail()
    } else {
      ElMessage.error(res.msg || '申请失败')
    }
  })
}

const showAuditDialog = () => {
  auditForm.refundStatus = '已同意'
  auditForm.refundRejectReason = ''
  auditVisible.value = true
}

const submitAudit = () => {
  if (auditForm.refundStatus === '已拒绝' && !auditForm.refundRejectReason) {
    ElMessage.warning('请填写拒绝原因')
    return
  }

  request.put('/orders/auditRefund', {
    id: orderInfo.value.id,
    refundStatus: auditForm.refundStatus,
    refundRejectReason: auditForm.refundRejectReason
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('审核完成')
      auditVisible.value = false
      loadOrderDetail()
    } else {
      ElMessage.error(res.msg || '审核失败')
    }
  })
}

onMounted(() => {
  loadOrderDetail()
})
</script>

<style scoped>
.order-detail-page {
  background: #f5f5f5;
  min-height: calc(100vh - 60px);
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin-left: 20px;
}

.detail-container {
  max-width: 900px;
  margin: 0 auto;
}

.status-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.status-icon {
  margin-right: 20px;
}

.status-info {
  flex: 1;
}

.status-text {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 8px;
}

.status-desc {
  color: #666;
  font-size: 14px;
}

.status-actions {
  display: flex;
  gap: 10px;
}

.info-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 15px;
}

.card-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.address-info, .order-info, .fee-info, .refund-info {
  font-size: 14px;
}

.address-row, .info-row, .fee-row {
  display: flex;
  align-items: center;
  padding: 8px 0;
}

.address-row .label, .info-row .label, .fee-row .label {
  color: #666;
  width: 100px;
  flex-shrink: 0;
}

.address-row .value, .info-row .value, .fee-row .value {
  color: #333;
}

.fee-row.total {
  margin-top: 10px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.fee-row.total .value {
  font-size: 20px;
  font-weight: bold;
}

.goods-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 10px;
  border-radius: 8px;
  transition: background 0.3s;
}

.goods-info:hover {
  background: #f9f9f9;
}

.goods-detail {
  flex: 1;
  margin-left: 15px;
}

.goods-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
}

.goods-specials {
  color: #999;
  font-size: 13px;
  margin-bottom: 8px;
}

.goods-price-row {
  display: flex;
  align-items: baseline;
  gap: 5px;
}

.goods-price-row .price {
  color: #e74c3c;
  font-size: 18px;
  font-weight: bold;
}

.goods-price-row .unit {
  color: #999;
  font-size: 12px;
}

.goods-price-row .num {
  color: #666;
  margin-left: auto;
}

.arrow-icon {
  color: #ccc;
}

.price {
  color: #e74c3c;
}
</style>
