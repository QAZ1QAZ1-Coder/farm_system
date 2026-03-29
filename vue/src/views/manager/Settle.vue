<template>
  <div class="settle-container">
    <div class="card address-section" @click="showAddressSelectDialog">
      <div class="address-header">
        <el-icon size="20" color="#39bf23"><Location /></el-icon>
        <span class="address-title">收货地址</span>
        <span class="change-address">更换 ></span>
      </div>
      <div class="address-content" v-if="data.selectedAddress">
        <div class="address-main">
          <span class="consignee">{{ data.selectedAddress.consignee }}</span>
          <span class="phone">{{ data.selectedAddress.phone }}</span>
          <el-tag v-if="data.selectedAddress.isDefault" type="danger" size="small">默认</el-tag>
        </div>
        <div class="address-detail">
          {{ data.selectedAddress.province }}{{ data.selectedAddress.city }}{{ data.selectedAddress.district }}{{ data.selectedAddress.detail }}
        </div>
      </div>
      <div class="no-address" v-else>
        <el-icon size="24"><Warning /></el-icon>
        <span class="no-address-text">请选择收货地址</span>
      </div>
    </div>

    <div class="card goods-section">
      <div class="section-header">
        <span class="section-title">商品信息</span>
        <span class="goods-count">共{{ data.goodsList.length }}件商品</span>
      </div>
      
      <div class="goods-list">
        <div class="goods-item" v-for="item in data.goodsList" :key="item.id">
          <img :src="item.goodsImg || item.img" alt="" class="goods-img">
          <div class="goods-info">
            <div class="goods-name">{{ item.goodsName || item.name }}</div>
            <div class="goods-specs" v-if="item.goodsSpecials || item.specials">
              <el-tag type="success" size="small">{{ item.goodsSpecials || item.specials }}</el-tag>
            </div>
            <div class="goods-bottom">
              <div class="price-section">
                <span class="goods-price">¥{{ item.price }}</span>
                <span class="goods-unit">/{{ item.goodsUnit || item.unit || '斤' }}</span>
              </div>
              <span class="goods-num">x{{ item.num }}</span>
            </div>
          </div>
          <div class="item-total">
            <span class="item-total-price">¥{{ (item.price * item.num).toFixed(2) }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="card order-info-section">
      <div class="info-row">
        <span class="info-label">订单编号</span>
        <span class="info-value">{{ data.orderNo }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">下单时间</span>
        <span class="info-value">{{ data.orderTime }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">支付剩余时间</span>
        <span class="info-value countdown" :class="{ 'timeout': data.remainingTime <= 300 }">
          {{ formatTime(data.remainingTime) }}
        </span>
      </div>
      <div class="info-row total-row">
        <span class="info-label">订单总额</span>
        <span class="info-value total-price">¥{{ data.totalPrice }}</span>
      </div>
    </div>

    <div class="card payment-section">
      <div class="section-header">
        <span class="section-title">选择支付方式</span>
      </div>
      
      <div class="payment-list">
        <div 
          class="payment-item" 
          :class="{ 'selected': data.paymentMethod === 'wechat' }"
          @click="selectPayment('wechat')"
        >
          <div class="payment-icon wechat">
            <el-icon size="24" color="#fff"><ChatDotRound /></el-icon>
          </div>
          <span class="payment-name">微信支付</span>
          <div class="payment-check">
            <el-icon v-if="data.paymentMethod === 'wechat'" size="20" color="#39bf23"><Check /></el-icon>
            <div v-else class="check-circle"></div>
          </div>
        </div>
        
        <div 
          class="payment-item" 
          :class="{ 'selected': data.paymentMethod === 'alipay' }"
          @click="selectPayment('alipay')"
        >
          <div class="payment-icon alipay">
            <span class="alipay-icon">支</span>
          </div>
          <span class="payment-name">支付宝支付</span>
          <div class="payment-check">
            <el-icon v-if="data.paymentMethod === 'alipay'" size="20" color="#39bf23"><Check /></el-icon>
            <div v-else class="check-circle"></div>
          </div>
        </div>
        
        <div 
          class="payment-item" 
          :class="{ 'selected': data.paymentMethod === 'bank' }"
          @click="selectPayment('bank')"
        >
          <div class="payment-icon bank">
            <el-icon size="24" color="#fff"><Wallet /></el-icon>
          </div>
          <span class="payment-name">银行卡支付</span>
          <div class="payment-check">
            <el-icon v-if="data.paymentMethod === 'bank'" size="20" color="#39bf23"><Check /></el-icon>
            <div v-else class="check-circle"></div>
          </div>
        </div>
      </div>
    </div>

    <div class="bottom-bar">
      <div class="price-display">
        <span class="price-label">应付金额:</span>
        <span class="price-value">¥{{ data.totalPrice }}</span>
      </div>
      <div class="btn-group">
        <el-button class="cancel-btn" @click="cancelPay">取消支付</el-button>
        <el-button type="primary" class="pay-btn" @click="confirmPay" :disabled="!data.paymentMethod">
          确认支付
        </el-button>
      </div>
    </div>

    <el-dialog v-model="data.timeoutVisible" title="支付超时" width="400px" center>
      <div class="modal-content">
        <el-icon size="60" color="#ff6b6b"><WarningFilled /></el-icon>
        <div class="modal-title">支付超时</div>
        <div class="modal-desc">订单已超时取消，商品库存已恢复</div>
      </div>
      <template #footer>
        <el-button type="primary" @click="goBack">返回购物</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="data.paySuccessVisible" title="支付成功" width="400px" center>
      <div class="modal-content">
        <el-icon size="60" color="#39bf23"><CircleCheckFilled /></el-icon>
        <div class="modal-title">支付成功</div>
        <div class="modal-desc">订单已提交，请等待发货</div>
      </div>
      <template #footer>
        <el-button type="primary" @click="goToOrders">查看订单</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="data.addressSelectVisible" title="选择收货地址" width="500px">
      <div class="address-list" v-if="data.addressList.length > 0">
        <div 
          v-for="address in data.addressList" 
          :key="address.id"
          :class="['address-select-item', { 'selected': data.selectedTempAddressId === address.id }]"
          @click="selectTempAddress(address.id)"
        >
          <div class="address-info">
            <div class="address-main">
              <span class="consignee">{{ address.consignee }}</span>
              <span class="phone">{{ address.phone }}</span>
              <el-tag v-if="address.isDefault" type="danger" size="small">默认</el-tag>
            </div>
            <div class="address-detail">{{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}</div>
          </div>
        </div>
      </div>
      <div v-else class="no-address-message">
        暂无收货地址
      </div>
      <template #footer>
        <el-button @click="data.addressSelectVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddressChange" :disabled="!data.selectedTempAddressId">确认选择</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location, Warning, ChatDotRound, Check, Wallet, WarningFilled, CircleCheckFilled } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  goodsList: [],
  selectedAddress: null,
  addressList: [],
  addressSelectVisible: false,
  selectedTempAddressId: null,
  orderNo: '',
  orderTime: '',
  totalPrice: '0.00',
  paymentMethod: 'wechat',
  remainingTime: 1800,
  timer: null,
  timeoutVisible: false,
  paySuccessVisible: false,
  orderId: null,
  cartIds: []
})

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const startTimer = () => {
  data.timer = setInterval(() => {
    if (data.remainingTime > 0) {
      data.remainingTime--
    } else {
      clearInterval(data.timer)
      handleTimeout()
    }
  }, 1000)
}

const handleTimeout = () => {
  data.timeoutVisible = true
  if (data.orderId) {
    request.put(`/orders/cancel/${data.orderId}`).then(res => {
      console.log('订单超时取消成功')
    })
  }
}

const selectPayment = (method) => {
  data.paymentMethod = method
}

const showAddressSelectDialog = () => {
  data.selectedTempAddressId = data.selectedAddress ? data.selectedAddress.id : null
  data.addressSelectVisible = true
}

const selectTempAddress = (addressId) => {
  data.selectedTempAddressId = addressId
}

const confirmAddressChange = () => {
  if (!data.selectedTempAddressId) {
    ElMessage.warning('请选择一个地址')
    return
  }
  const selectedAddress = data.addressList.find(item => item.id === data.selectedTempAddressId)
  if (selectedAddress) {
    data.selectedAddress = selectedAddress
    ElMessage.success('地址已更换')
    data.addressSelectVisible = false
  }
}

const loadAddresses = async () => {
  try {
    const res = await request.get(`/address/selectByUserId/${data.user.id}`)
    if (res.code === '200') {
      data.addressList = res.data || []
      const defaultAddr = data.addressList.find(item => 
        item.isDefault === true || 
        item.isDefault === 1 || 
        item.isDefault === 'true' || 
        item.isDefault === '1'
      )
      data.selectedAddress = defaultAddr || data.addressList[0] || null
    }
  } catch (err) {
    console.error('加载地址失败:', err)
  }
}

const cancelPay = () => {
  if (data.orderId) {
    request.put(`/orders/cancel/${data.orderId}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('订单已取消')
        router.push('/buy')
      } else {
        ElMessage.error(res.msg || '取消失败')
      }
    })
  } else {
    router.push('/buy')
  }
}

const confirmPay = () => {
  if (!data.paymentMethod) {
    ElMessage.warning('请选择支付方式')
    return
  }
  
  if (!data.selectedAddress) {
    ElMessage.warning('请选择收货地址')
    return
  }

  const payData = {
    orderId: data.orderId,
    paymentMethod: data.paymentMethod
  }

  request.post('/orders/pay', payData).then(res => {
    if (res.code === '200') {
      clearInterval(data.timer)
      
      if (data.cartIds && data.cartIds.length > 0) {
        const deletePromises = data.cartIds.map(cartId => 
          request.delete(`/cart/delete/${cartId}`)
        )
        Promise.all(deletePromises).then(() => {
          console.log('购物车商品已删除')
        })
      }
      
      data.paySuccessVisible = true
    } else {
      ElMessage.error(res.msg || '支付失败')
    }
  }).catch(err => {
    console.error('支付失败:', err)
    ElMessage.error('支付失败，请重试')
  })
}

const goBack = () => {
  data.timeoutVisible = false
  if (data.cartIds && data.cartIds.length > 0) {
    router.push('/cart')
  } else {
    router.push('/buy')
  }
}

const goToOrders = () => {
  data.paySuccessVisible = false
  router.push('/orders')
}

const generateOrderNo = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const random = Math.floor(Math.random() * 10000).toString().padStart(4, '0')
  return `${year}${month}${day}${random}`
}

const createOrder = () => {
  const orderData = {
    orderNo: data.orderNo,
    time: data.orderTime,
    userId: data.user.id,
    userName: data.user.name,
    status: '待支付',
    addressId: data.selectedAddress.id,
    addressInfo: `${data.selectedAddress.consignee} ${data.selectedAddress.phone} ${data.selectedAddress.province}${data.selectedAddress.city}${data.selectedAddress.district}${data.selectedAddress.detail}`,
    totalPrice: data.totalPrice,
    orderItemList: data.goodsList.map(item => ({
      goodsId: item.goodsId || item.id,
      goodsName: item.goodsName || item.name,
      goodsImg: item.goodsImg || item.img,
      price: item.price,
      num: item.num,
      total: (item.price * item.num).toFixed(2),
      goodsSpecials: item.goodsSpecials || item.specials,
      goodsUnit: item.goodsUnit || item.unit
    }))
  }

  request.post('/orders/addFromDirect', orderData).then(res => {
    if (res.code === '200') {
      data.orderId = res.data
      startTimer()
    } else {
      ElMessage.error(res.msg || '创建订单失败')
      router.push('/buy')
    }
  }).catch(err => {
    console.error('创建订单失败:', err)
    ElMessage.error('创建订单失败')
    router.push('/buy')
  })
}

onMounted(async () => {
  if (route.query.goods) {
    try {
      const goodsData = JSON.parse(decodeURIComponent(route.query.goods))
      data.goodsList = Array.isArray(goodsData) ? goodsData : [goodsData]
      
      const total = data.goodsList.reduce((sum, item) => {
        return sum + (parseFloat(item.price) * parseInt(item.num))
      }, 0)
      data.totalPrice = total.toFixed(2)
    } catch (e) {
      console.error('解析商品数据失败:', e)
      ElMessage.error('商品数据错误')
      router.push('/buy')
      return
    }
  } else {
    ElMessage.warning('没有商品信息')
    router.push('/buy')
    return
  }

  if (route.query.address) {
    try {
      data.selectedAddress = JSON.parse(decodeURIComponent(route.query.address))
    } catch (e) {
      console.error('解析地址数据失败:', e)
    }
  }

  if (route.query.total) {
    data.totalPrice = route.query.total
  }
  
  if (route.query.cartIds) {
    data.cartIds = route.query.cartIds.split(',').map(id => parseInt(id))
  }

  data.orderNo = generateOrderNo()
  data.orderTime = new Date().toLocaleString()

  if (!data.selectedAddress) {
    await loadAddresses()
  }
  
  if (data.selectedAddress) {
    createOrder()
  } else {
    ElMessage.warning('请先设置收货地址')
    router.push('/address')
  }
})

onUnmounted(() => {
  if (data.timer) {
    clearInterval(data.timer)
  }
})
</script>

<style scoped>
.settle-container {
  padding: 20px;
  padding-bottom: 100px;
  max-width: 800px;
  margin: 0 auto;
}

.card {
  background: white;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 15px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.address-section {
  cursor: pointer;
  transition: all 0.3s;
}

.address-section:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.address-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.address-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.change-address {
  margin-left: auto;
  color: #39bf23;
  font-size: 14px;
}

.address-content {
  padding: 10px 0;
}

.address-main {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.consignee {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.phone {
  color: #666;
}

.address-detail {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
}

.no-address {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 20px;
  color: #999;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.goods-count {
  color: #999;
  font-size: 14px;
}

.goods-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.goods-item {
  display: flex;
  gap: 15px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
}

.goods-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.goods-name {
  font-size: 15px;
  font-weight: bold;
  color: #333;
}

.goods-specs {
  margin: 5px 0;
}

.goods-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.price-section {
  display: flex;
  align-items: baseline;
}

.goods-price {
  font-size: 16px;
  color: #ff6b6b;
  font-weight: bold;
}

.goods-unit {
  font-size: 12px;
  color: #999;
}

.goods-num {
  color: #666;
}

.item-total {
  display: flex;
  align-items: center;
}

.item-total-price {
  font-size: 16px;
  color: #ff6b6b;
  font-weight: bold;
}

.order-info-section {
  background: #fff8e6;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  color: #666;
}

.info-value {
  color: #333;
}

.countdown {
  color: #39bf23;
  font-weight: bold;
}

.countdown.timeout {
  color: #ff6b6b;
}

.total-row .info-value {
  font-size: 18px;
  color: #ff6b6b;
  font-weight: bold;
}

.payment-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.payment-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  border: 2px solid #eee;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.payment-item:hover {
  border-color: #39bf23;
}

.payment-item.selected {
  border-color: #39bf23;
  background: #f0fff0;
}

.payment-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.payment-icon.wechat {
  background: #07c160;
}

.payment-icon.alipay {
  background: #1677ff;
}

.payment-icon.bank {
  background: #ff9500;
}

.alipay-icon {
  color: #fff;
  font-size: 20px;
  font-weight: bold;
}

.payment-name {
  flex: 1;
  font-size: 15px;
  color: #333;
}

.payment-check {
  width: 24px;
  height: 24px;
}

.check-circle {
  width: 20px;
  height: 20px;
  border: 2px solid #ddd;
  border-radius: 50%;
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  padding: 15px 20px;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 100;
}

.price-display {
  display: flex;
  align-items: baseline;
  gap: 5px;
}

.price-label {
  color: #666;
}

.price-value {
  font-size: 24px;
  color: #ff6b6b;
  font-weight: bold;
}

.btn-group {
  display: flex;
  gap: 10px;
}

.cancel-btn {
  padding: 12px 20px;
}

.pay-btn {
  padding: 12px 30px;
}

.modal-content {
  text-align: center;
  padding: 20px 0;
}

.modal-title {
  font-size: 20px;
  font-weight: bold;
  margin: 15px 0 10px;
  color: #333;
}

.modal-desc {
  color: #666;
}

.address-list {
  max-height: 400px;
  overflow-y: auto;
}

.address-select-item {
  padding: 15px;
  border: 2px solid #eee;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.address-select-item:hover {
  border-color: #39bf23;
}

.address-select-item.selected {
  border-color: #39bf23;
  background: #f0fff0;
}

.no-address-message {
  text-align: center;
  padding: 30px;
  color: #999;
}
</style>
