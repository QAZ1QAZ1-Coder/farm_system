<template>
  <div class="merchant-page">
    <div class="page-container">
      <PageHeader title="会员中心" description="开通会员，享受更低佣金与更多权益。">
        <template #actions>
          <span class="material-symbols-outlined header-icon">workspace_premium</span>
        </template>
      </PageHeader>

      <div v-if="unpaidOrders.length > 0" class="unpaid-orders-section">
        <h3>待支付订单</h3>
        <div class="unpaid-order-list">
          <div v-for="order in unpaidOrders" :key="order.id" class="unpaid-order-card">
            <div class="unpaid-order-info">
              <div class="unpaid-order-type">{{ order.vipType === 'YEAR' ? '年度会员' : '月度会员' }}</div>
              <div class="unpaid-order-amount">¥{{ order.amount }}</div>
            </div>
            <div class="unpaid-order-right">
              <div class="unpaid-countdown" :class="{ urgent: order.remainingSeconds < 300 }">
                <span class="material-symbols-outlined">timer</span>
                <span>{{ formatCountdown(order.remainingSeconds) }}</span>
              </div>
              <button class="saas-btn saas-btn-primary" style="height:36px;padding:0 16px;font-size:13px;" @click="payUnpaidOrder(order)">立即支付</button>
            </div>
          </div>
        </div>
      </div>

      <div class="status-card" :class="{ 'is-vip': vipInfo.vipStatus === 1 }">
        <div class="status-left">
          <div class="status-badge">
            <span class="material-symbols-outlined">{{ vipInfo.vipStatus === 1 ? 'verified' : 'info' }}</span>
            <span>{{ vipInfo.vipStatus === 1 ? '会员商家' : '普通商家' }}</span>
          </div>
          <div class="status-detail">
            <div class="detail-item">
              <span class="label">当前佣金比例</span>
              <span class="value commission">{{ (vipInfo.commissionRate * 100).toFixed(0) }}%</span>
            </div>
            <div v-if="vipInfo.vipStatus === 1 && vipInfo.vipExpireTime" class="detail-item">
              <span class="label">会员到期时间</span>
              <span class="value">{{ formatDate(vipInfo.vipExpireTime) }}</span>
            </div>
          </div>
        </div>
        <div class="status-right" v-if="vipInfo.vipStatus === 1">
          <div class="vip-crown">
            <span class="material-symbols-outlined">emoji_events</span>
          </div>
        </div>
      </div>

      <div class="benefits-section">
        <h3>会员权益</h3>
        <div class="benefits-grid">
          <div class="benefit-item">
            <span class="material-symbols-outlined benefit-icon">percent</span>
            <div class="benefit-text">
              <h4>佣金优惠</h4>
              <p>佣金从 {{ (vipInfo.normalCommissionRate * 100).toFixed(0) }}% 降至 {{ (vipInfo.vipCommissionRate * 100).toFixed(0) }}%</p>
            </div>
          </div>
          <div class="benefit-item">
            <span class="material-symbols-outlined benefit-icon">visibility</span>
            <div class="benefit-text">
              <h4>店铺优先展示</h4>
              <p>会员商家在首页优先展示</p>
            </div>
          </div>
          <div class="benefit-item">
            <span class="material-symbols-outlined benefit-icon">trending_up</span>
            <div class="benefit-text">
              <h4>商品排序靠前</h4>
              <p>会员商品在列表中排序优先</p>
            </div>
          </div>
        </div>
      </div>

      <div class="compare-section">
        <h3>佣金对比</h3>
        <div class="compare-table">
          <div class="compare-row header">
            <span></span>
            <span>普通商家</span>
            <span class="vip-col">会员商家</span>
          </div>
          <div class="compare-row">
            <span>佣金比例</span>
            <span>{{ (vipInfo.normalCommissionRate * 100).toFixed(0) }}%</span>
            <span class="vip-col">{{ (vipInfo.vipCommissionRate * 100).toFixed(0) }}%</span>
          </div>
          <div class="compare-row">
            <span>月销1万佣金</span>
            <span>¥{{ (10000 * vipInfo.normalCommissionRate).toFixed(0) }}</span>
            <span class="vip-col">¥{{ (10000 * vipInfo.vipCommissionRate).toFixed(0) }}</span>
          </div>
          <div class="compare-row">
            <span>月省佣金</span>
            <span>-</span>
            <span class="vip-col save">¥{{ (10000 * (vipInfo.normalCommissionRate - vipInfo.vipCommissionRate)).toFixed(0) }}</span>
          </div>
        </div>
      </div>

      <div v-if="vipInfo.vipStatus !== 1" class="purchase-section">
        <h3>选择会员套餐</h3>
        <div class="plan-cards">
          <div
            class="plan-card"
            :class="{ active: selectedPlan === 'MONTH' }"
            @click="selectedPlan = 'MONTH'"
          >
            <div class="plan-header">
              <span class="material-symbols-outlined plan-icon">calendar_month</span>
              <span class="plan-name">月度会员</span>
            </div>
            <div class="plan-price">
              <span class="currency">¥</span>
              <span class="amount">{{ vipInfo.monthPrice }}</span>
              <span class="period">/月</span>
            </div>
            <div class="plan-features">
              <div class="plan-feature">
                <span class="material-symbols-outlined check-icon">check_circle</span>
                <span>有效期 30 天</span>
              </div>
              <div class="plan-feature">
                <span class="material-symbols-outlined check-icon">check_circle</span>
                <span>佣金降至 {{ (vipInfo.vipCommissionRate * 100).toFixed(0) }}%</span>
              </div>
              <div class="plan-feature">
                <span class="material-symbols-outlined check-icon">check_circle</span>
                <span>店铺优先展示</span>
              </div>
            </div>
            <div class="plan-check">
              <span class="material-symbols-outlined" v-if="selectedPlan === 'MONTH'">check_circle</span>
              <span class="material-symbols-outlined" v-else>radio_button_unchecked</span>
            </div>
          </div>

          <div
            class="plan-card recommend"
            :class="{ active: selectedPlan === 'YEAR' }"
            @click="selectedPlan = 'YEAR'"
          >
            <div class="recommend-tag">推荐开通</div>
            <div class="plan-header">
              <span class="material-symbols-outlined plan-icon">event</span>
              <span class="plan-name">年度会员</span>
            </div>
            <div class="plan-price">
              <span class="currency">¥</span>
              <span class="amount">{{ vipInfo.yearPrice }}</span>
              <span class="period">/年</span>
            </div>
            <div class="plan-save">更优惠，相当于 ¥{{ (vipInfo.yearPrice / 12).toFixed(0) }}/月</div>
            <div class="plan-features">
              <div class="plan-feature">
                <span class="material-symbols-outlined check-icon">check_circle</span>
                <span>有效期 365 天</span>
              </div>
              <div class="plan-feature">
                <span class="material-symbols-outlined check-icon">check_circle</span>
                <span>佣金降至 {{ (vipInfo.vipCommissionRate * 100).toFixed(0) }}%</span>
              </div>
              <div class="plan-feature">
                <span class="material-symbols-outlined check-icon">check_circle</span>
                <span>店铺优先展示</span>
              </div>
              <div class="plan-feature highlight">
                <span class="material-symbols-outlined check-icon">star</span>
                <span>年省 ¥{{ (12 * vipInfo.monthPrice - vipInfo.yearPrice).toFixed(0) }}</span>
              </div>
            </div>
            <div class="plan-check">
              <span class="material-symbols-outlined" v-if="selectedPlan === 'YEAR'">check_circle</span>
              <span class="material-symbols-outlined" v-else>radio_button_unchecked</span>
            </div>
          </div>
        </div>

        <div class="pay-type-section">
          <h4>选择支付方式</h4>
          <div class="pay-type-options">
            <div
              class="pay-type-item"
              :class="{ active: payType === 'WECHAT' }"
              @click="payType = 'WECHAT'"
            >
              <span class="material-symbols-outlined wechat-icon">chat</span>
              <span>微信支付</span>
            </div>
            <div
              class="pay-type-item"
              :class="{ active: payType === 'ALIPAY' }"
              @click="payType = 'ALIPAY'"
            >
              <span class="material-symbols-outlined alipay-icon">account_balance_wallet</span>
              <span>支付宝支付</span>
            </div>
          </div>
        </div>

        <el-button
          type="primary"
          size="large"
          class="purchase-btn"
          :loading="loading"
          @click="createOrder"
        >
          立即开通{{ selectedPlan === 'YEAR' ? '年度' : '月度' }}会员 · ¥{{ selectedPlan === 'YEAR' ? vipInfo.yearPrice : vipInfo.monthPrice }}
        </el-button>
      </div>

      <div v-else class="renew-section">
        <h3>续费会员</h3>
        <p class="renew-tip">您的会员将于 {{ formatDate(vipInfo.vipExpireTime) }} 到期，续费后到期时间将延长</p>
        <div class="plan-cards">
          <div
            class="plan-card"
            :class="{ active: selectedPlan === 'MONTH' }"
            @click="selectedPlan = 'MONTH'"
          >
            <div class="plan-header">
              <span class="material-symbols-outlined plan-icon">calendar_month</span>
              <span class="plan-name">月度会员</span>
            </div>
            <div class="plan-price">
              <span class="currency">¥</span>
              <span class="amount">{{ vipInfo.monthPrice }}</span>
              <span class="period">/月</span>
            </div>
            <div class="plan-features">
              <div class="plan-feature">
                <span class="material-symbols-outlined check-icon">check_circle</span>
                <span>延长 30 天</span>
              </div>
            </div>
            <div class="plan-check">
              <span class="material-symbols-outlined" v-if="selectedPlan === 'MONTH'">check_circle</span>
              <span class="material-symbols-outlined" v-else>radio_button_unchecked</span>
            </div>
          </div>

          <div
            class="plan-card recommend"
            :class="{ active: selectedPlan === 'YEAR' }"
            @click="selectedPlan = 'YEAR'"
          >
            <div class="recommend-tag">推荐开通</div>
            <div class="plan-header">
              <span class="material-symbols-outlined plan-icon">event</span>
              <span class="plan-name">年度会员</span>
            </div>
            <div class="plan-price">
              <span class="currency">¥</span>
              <span class="amount">{{ vipInfo.yearPrice }}</span>
              <span class="period">/年</span>
            </div>
            <div class="plan-save">更优惠，相当于 ¥{{ (vipInfo.yearPrice / 12).toFixed(0) }}/月</div>
            <div class="plan-features">
              <div class="plan-feature">
                <span class="material-symbols-outlined check-icon">check_circle</span>
                <span>延长 365 天</span>
              </div>
            </div>
            <div class="plan-check">
              <span class="material-symbols-outlined" v-if="selectedPlan === 'YEAR'">check_circle</span>
              <span class="material-symbols-outlined" v-else>radio_button_unchecked</span>
            </div>
          </div>
        </div>

        <div class="pay-type-section">
          <h4>选择支付方式</h4>
          <div class="pay-type-options">
            <div
              class="pay-type-item"
              :class="{ active: payType === 'WECHAT' }"
              @click="payType = 'WECHAT'"
            >
              <span class="material-symbols-outlined wechat-icon">chat</span>
              <span>微信支付</span>
            </div>
            <div
              class="pay-type-item"
              :class="{ active: payType === 'ALIPAY' }"
              @click="payType = 'ALIPAY'"
            >
              <span class="material-symbols-outlined alipay-icon">account_balance_wallet</span>
              <span>支付宝支付</span>
            </div>
          </div>
        </div>

        <el-button
          type="primary"
          size="large"
          class="purchase-btn"
          :loading="loading"
          @click="createOrder"
        >
          续费{{ selectedPlan === 'YEAR' ? '年度' : '月度' }}会员 · ¥{{ selectedPlan === 'YEAR' ? vipInfo.yearPrice : vipInfo.monthPrice }}
        </el-button>
      </div>
    </div>

    <el-dialog v-model="payDialogVisible" title="选择支付方式" width="450px" :close-on-click-modal="false">
      <div class="pay-dialog">
        <div class="pay-amount">
          <span class="label">支付金额</span>
          <span class="amount">¥{{ orderInfo.amount }}</span>
        </div>
        <div class="pay-order-no">
          <span class="label">订单号</span>
          <span class="value">{{ orderInfo.orderNo }}</span>
        </div>
        <div class="pay-order-type">
          <span class="label">套餐类型</span>
          <span class="value">{{ orderInfo.vipType === 'YEAR' ? '年度会员' : '月度会员' }}</span>
        </div>
        
        <div class="pay-methods">
          <div class="pay-method-title">选择支付方式</div>
          <div class="pay-method-options">
            <div 
              class="pay-method-item" 
              :class="{ active: selectedPayMethod === 'BALANCE' }"
              @click="selectedPayMethod = 'BALANCE'"
            >
              <span class="material-symbols-outlined">account_balance_wallet</span>
              <div class="method-info">
                <span class="method-name">余额支付</span>
                <span class="method-balance">可用余额: ¥{{ availableBalance }}</span>
              </div>
              <span v-if="balanceInsufficient" class="insufficient-tip">余额不足</span>
            </div>
            <div 
              class="pay-method-item" 
              :class="{ active: selectedPayMethod === 'WECHAT' }"
              @click="selectedPayMethod = 'WECHAT'"
            >
              <span class="material-symbols-outlined">chat</span>
              <span class="method-name">微信支付</span>
            </div>
            <div 
              class="pay-method-item" 
              :class="{ active: selectedPayMethod === 'ALIPAY' }"
              @click="selectedPayMethod = 'ALIPAY'"
            >
              <span class="material-symbols-outlined">payment</span>
              <span class="method-name">支付宝</span>
            </div>
          </div>
        </div>

        <div v-if="selectedPayMethod !== 'BALANCE'" class="pay-qr">
          <div class="qr-placeholder">
            <span class="material-symbols-outlined qr-icon">qr_code_2</span>
            <p>{{ selectedPayMethod === 'WECHAT' ? '微信' : '支付宝' }}支付二维码</p>
          </div>
        </div>

        <el-button
          :type="selectedPayMethod === 'BALANCE' ? 'primary' : 'success'"
          size="large"
          class="pay-confirm-btn"
          :loading="payLoading"
          :disabled="selectedPayMethod === 'BALANCE' && balanceInsufficient"
          @click="confirmPay"
        >
          {{ selectedPayMethod === 'BALANCE' ? `余额支付 ¥${orderInfo.amount}` : '模拟支付成功' }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { PageHeader } from '@/components/common'

const vipInfo = ref({
  vipStatus: 0,
  commissionRate: 0.08,
  vipExpireTime: null,
  monthPrice: 99,
  yearPrice: 999,
  normalCommissionRate: 0.08,
  vipCommissionRate: 0.06,
  isExpired: false
})

const selectedPlan = ref('YEAR')
const payType = ref('WECHAT')
const loading = ref(false)
const payDialogVisible = ref(false)
const payLoading = ref(false)
const orderInfo = ref({})
const selectedPayMethod = ref('BALANCE')
const availableBalance = ref(0)
const unpaidOrders = ref([])
let countdownTimer = null

const balanceInsufficient = computed(() => {
  return availableBalance.value < (orderInfo.value.amount || 0)
})

const formatCountdown = (seconds) => {
  if (seconds <= 0) return '已超时'
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}分${s.toString().padStart(2, '0')}秒`
}

const loadUnpaidOrders = async () => {
  try {
    const res = await request.get('/api/seller/vip/unpaid-orders')
    if (res.code === '200') {
      unpaidOrders.value = res.data || []
    }
  } catch (e) {
    console.error('获取未支付订单失败', e)
  }
}

const startCountdown = () => {
  countdownTimer = setInterval(() => {
    unpaidOrders.value = unpaidOrders.value.map(order => ({
      ...order,
      remainingSeconds: Math.max(0, order.remainingSeconds - 1)
    })).filter(order => order.remainingSeconds > 0)
  }, 1000)
}

const payUnpaidOrder = async (order) => {
  orderInfo.value = {
    orderId: order.id,
    orderNo: order.orderNo,
    amount: order.amount,
    vipType: order.vipType
  }
  await loadBalance()
  payDialogVisible.value = true
}

const loadVipInfo = async () => {
  try {
    const res = await request.get('/api/seller/vip/info')
    if (res.code === '200' && res.data) {
      vipInfo.value = { ...vipInfo.value, ...res.data }
    }
  } catch (e) {
    console.error('获取会员信息失败', e)
  }
}

const loadBalance = async () => {
  try {
    const res = await request.get('/api/merchant/financial/info')
    if (res.code === '200') {
      availableBalance.value = parseFloat(res.data.availableBalance) || 0
    }
  } catch (e) {
    console.error('获取余额失败', e)
  }
}

const createOrder = async () => {
  loading.value = true
  try {
    const res = await request.post('/api/seller/vip/create', {
      payType: payType.value,
      vipType: selectedPlan.value
    })
    if (res.code === '200') {
      orderInfo.value = res.data
      await loadBalance()
      payDialogVisible.value = true
      loadUnpaidOrders()
    } else {
      ElMessage.error(res.msg || '创建订单失败')
    }
  } catch (e) {
    console.error('创建VIP订单失败:', e)
    ElMessage.error(e.message || '创建订单失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const confirmPay = async () => {
  if (selectedPayMethod.value === 'BALANCE' && balanceInsufficient.value) {
    ElMessage.warning('余额不足，请选择其他支付方式')
    return
  }
  
  payLoading.value = true
  try {
    const res = await request.post(`/api/seller/vip/pay/${orderInfo.value.orderId}`, {
      payMethod: selectedPayMethod.value
    })
    if (res.code === '200') {
      ElMessage.success('支付成功，会员已开通！')
      payDialogVisible.value = false
      loadVipInfo()
      loadUnpaidOrders()
    } else {
      ElMessage.error(res.msg || '支付失败')
    }
  } catch (e) {
    ElMessage.error('支付失败')
  } finally {
    payLoading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

onMounted(() => {
  loadVipInfo()
  loadUnpaidOrders()
  startCountdown()
})

onBeforeUnmount(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped>
.merchant-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl);
}

.page-container {
  max-width: 900px;
  margin: 0 auto;
}

.header-icon {
  font-size: 32px;
  color: #F59E0B;
}

.unpaid-orders-section {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
  border: 1px solid #FDE68A;
  box-shadow: 0 2px 8px rgba(251, 191, 36, 0.1);
}

.unpaid-orders-section h3 {
  font-size: var(--font-size-md);
  font-weight: 600;
  color: #92400E;
  margin: 0 0 var(--spacing-md);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.unpaid-order-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  background: #FFFBEB;
  border-radius: var(--radius-md);
  border: 1px solid #FDE68A;
  margin-bottom: 10px;
}

.unpaid-order-card:last-child { margin-bottom: 0; }

.unpaid-order-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.unpaid-order-type {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text-title);
}

.unpaid-order-amount {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: #D97706;
}

.unpaid-order-right {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.unpaid-countdown {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-size-base);
  font-weight: 600;
  color: #D97706;
}

.unpaid-countdown.urgent {
  color: #DC2626;
  animation: pulse 1s infinite;
}

.unpaid-countdown .material-symbols-outlined { font-size: 18px; }

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.status-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  border: 2px solid var(--border-color);
  transition: all 0.3s;
}

.status-card.is-vip {
  border-color: #F59E0B;
  background: linear-gradient(135deg, #FFFBEB 0%, var(--bg-card) 100%);
}

.status-badge {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--color-text-title);
  margin-bottom: 12px;
}

.status-badge .material-symbols-outlined {
  font-size: 24px;
  color: var(--color-text-secondary);
}

.is-vip .status-badge .material-symbols-outlined { color: #F59E0B; }

.status-detail { display: flex; gap: var(--spacing-lg); }

.detail-item { display: flex; flex-direction: column; gap: 4px; }

.detail-item .label { font-size: var(--font-size-xs); color: var(--color-text-muted); }
.detail-item .value { font-size: var(--font-size-md); font-weight: 600; color: var(--color-text-body); }
.detail-item .value.commission { color: var(--color-primary); }

.vip-crown .material-symbols-outlined { font-size: 48px; color: #F59E0B; }

.benefits-section,
.compare-section,
.purchase-section,
.renew-section {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
  border: 1px solid var(--border-color);
}

.benefits-section h3,
.compare-section h3,
.purchase-section h3,
.renew-section h3 {
  font-size: var(--font-size-md);
  color: var(--color-text-title);
  margin: 0 0 var(--spacing-md);
}

.renew-tip {
  color: var(--color-text-secondary);
  font-size: var(--font-size-base);
  margin: 0 0 20px;
}

.benefits-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-md);
}

.benefit-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: var(--spacing-md);
  background: #F9FAFB;
  border-radius: var(--radius-md);
}

.benefit-icon { font-size: 28px; color: #F59E0B; }

.benefit-text h4 { font-size: var(--font-size-base); color: var(--color-text-title); margin: 0 0 4px; }
.benefit-text p { font-size: var(--font-size-xs); color: var(--color-text-secondary); margin: 0; }

.compare-table {
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  overflow: hidden;
}

.compare-row {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  padding: 12px 16px;
  border-bottom: 1px solid var(--border-color);
}

.compare-row:last-child { border-bottom: none; }

.compare-row.header {
  background: #F9FAFB;
  font-weight: 600;
  color: var(--color-text-body);
}

.vip-col { color: #F59E0B; font-weight: 600; }
.compare-row .save { color: #059669; }

.plan-cards {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: var(--spacing-lg);
}

.plan-card {
  position: relative;
  background: var(--bg-card);
  border: 2px solid var(--border-color-light);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  cursor: pointer;
  transition: all 0.25s ease;
  overflow: hidden;
}

.plan-card:hover {
  border-color: #D97706;
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(217, 119, 6, 0.15);
}

.plan-card.active {
  border-color: #F59E0B;
  background: #FFFBEB;
  box-shadow: 0 4px 16px rgba(245, 158, 11, 0.2);
}

.plan-card.recommend { border-color: #FBBF24; }

.plan-card.recommend.active {
  border-color: #F59E0B;
  background: linear-gradient(135deg, #FFFBEB 0%, #FEF3C7 100%);
}

.recommend-tag {
  position: absolute;
  top: 12px;
  right: -28px;
  background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
  color: white;
  font-size: var(--font-size-xs);
  font-weight: 600;
  padding: 4px 32px;
  transform: rotate(45deg);
}

.plan-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-md);
}

.plan-icon { font-size: 24px; color: #F59E0B; }

.plan-name {
  font-size: var(--font-size-md);
  font-weight: 600;
  color: var(--color-text-title);
}

.plan-price {
  display: flex;
  align-items: baseline;
  gap: 2px;
  margin-bottom: 4px;
}

.plan-price .currency { font-size: 20px; font-weight: 700; color: #D97706; }
.plan-price .amount { font-size: 36px; font-weight: 700; color: #D97706; line-height: 1; }
.plan-price .period { font-size: var(--font-size-base); color: #92400E; margin-left: 4px; }

.plan-save {
  font-size: var(--font-size-sm);
  color: #059669;
  font-weight: 500;
  margin-bottom: 12px;
  padding: 4px 8px;
  background: rgba(5, 150, 105, 0.08);
  border-radius: 4px;
  display: inline-block;
}

.plan-features {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
  margin-top: 12px;
}

.plan-feature {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-size-sm);
  color: var(--color-text-body);
}

.plan-feature.highlight { color: #D97706; font-weight: 600; }

.check-icon { font-size: 16px; color: #10B981; }
.plan-feature.highlight .check-icon { color: #F59E0B; }

.plan-check { position: absolute; bottom: 16px; right: 16px; }
.plan-check .material-symbols-outlined { font-size: 24px; color: var(--color-text-muted); }
.plan-card.active .plan-check .material-symbols-outlined { color: #F59E0B; }

.pay-type-section h4 {
  font-size: var(--font-size-base);
  color: var(--color-text-body);
  margin: 0 0 12px;
}

.pay-type-options {
  display: flex;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
}

.pay-type-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-md);
  border: 2px solid var(--border-color-light);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.2s;
  font-size: var(--font-size-base);
  font-weight: 500;
}

.pay-type-item:hover { border-color: var(--color-primary); }

.pay-type-item.active {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.wechat-icon { color: #07C160; }
.alipay-icon { color: #1677FF; }

.purchase-btn {
  width: 100%;
  height: 48px;
  font-size: var(--font-size-md);
  font-weight: 600;
  border-radius: var(--radius-md);
  background: var(--color-primary);
  border: none;
}

.purchase-btn:hover { background: var(--color-primary-hover); }

.pay-dialog { text-align: center; }

.pay-amount,
.pay-order-no,
.pay-order-type {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-color);
}

.pay-amount .label,
.pay-order-no .label,
.pay-order-type .label { color: var(--color-text-secondary); font-size: var(--font-size-base); }

.pay-amount .amount { font-size: var(--font-size-2xl); font-weight: 700; color: #F59E0B; }

.pay-order-no .value,
.pay-order-type .value { font-size: var(--font-size-base); color: var(--color-text-body); }

.pay-methods { margin: 20px 0; text-align: left; }

.pay-method-title {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text-body);
  margin-bottom: 12px;
}

.pay-method-options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.pay-method-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border: 2px solid var(--border-color-light);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.2s;
  background: var(--bg-card);
}

.pay-method-item:hover { border-color: var(--color-primary); background: var(--color-primary-light); }
.pay-method-item.active { border-color: var(--color-primary); background: var(--color-primary-light); }

.pay-method-item .material-symbols-outlined { font-size: 28px; color: var(--color-text-secondary); }
.pay-method-item.active .material-symbols-outlined { color: var(--color-primary); }

.method-info { flex: 1; display: flex; flex-direction: column; gap: 2px; }
.method-name { font-size: var(--font-size-base); font-weight: 600; color: var(--color-text-body); }
.method-balance { font-size: var(--font-size-xs); color: var(--color-text-secondary); }

.insufficient-tip {
  font-size: var(--font-size-xs);
  color: #EF4444;
  background: #FEF2F2;
  padding: 4px 8px;
  border-radius: 4px;
}

.pay-qr { margin: 24px 0; }

.qr-placeholder {
  width: 180px;
  height: 180px;
  margin: 0 auto;
  background: #F9FAFB;
  border: 2px dashed var(--border-color-input);
  border-radius: var(--radius-lg);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
}

.qr-icon { font-size: 64px; color: var(--color-text-muted); }
.qr-placeholder p { color: var(--color-text-muted); font-size: var(--font-size-xs); margin: 0; }

.pay-confirm-btn {
  width: 100%;
  height: 44px;
  font-size: var(--font-size-md);
  font-weight: 600;
  border-radius: var(--radius-md);
}

@media (max-width: 1200px) {
  .merchant-page {
    padding: var(--spacing-lg);
  }
}

@media (max-width: 768px) {
  .merchant-page {
    padding: var(--spacing-md);
  }

  .benefits-grid { grid-template-columns: 1fr; }
  .plan-cards { grid-template-columns: 1fr; }
}
</style>
