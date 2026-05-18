<template>
  <div class="checkout-container">
    <main class="main-container">
      <!-- Left Column: Address and Order Details -->
      <div class="left-column">
        <!-- Page Title -->
        <section class="title-section">
          <h1 class="page-title">确认订单</h1>
          <p class="page-subtitle">请核对您的配送信息与订单详情，确保您的新鲜农产品能准确送达。</p>
        </section>

        <!-- Shipping Address Section - 横向卡片样式 -->
        <section class="address-section">
          <div class="address-header-row">
            <h2 class="section-title">确认收货地址</h2>
            <div class="header-actions-group">
              <button class="action-link" @click="showAddressDialog">添加地址</button>
              <button class="action-link" @click="goToAddressManage">管理地址</button>
            </div>
          </div>
          
          <div class="address-horizontal-list">
            <div 
              v-for="(address, index) in data.displayedAddresses" 
              :key="address.id"
              :class="['address-horizontal-card', { 'selected': data.selectedAddress?.id === address.id }]"
              @click="selectAddress(address)"
            >
              <div class="addr-top-line">
                <span class="default-tag" v-if="address.isDefault || (index === 0 && !data.addressList.some(a => a.isDefault))">默认</span>
                <span class="addr-full-path">{{ address.province }} {{ address.city }} {{ address.district }}</span>
              </div>
              <div class="addr-detail-line">{{ address.detail }}</div>
              <div class="addr-contact-line">{{ address.consignee }}  {{ address.phone }}</div>
            </div>
          </div>
          
          <button class="expand-btn" @click="toggleShowAllAddresses" v-if="data.addressList.length > 4 && !data.showAllAddresses">
            显示全部地址 <span class="material-symbols-outlined expand-icon">keyboard_arrow_down</span>
          </button>
        </section>

        <!-- Order Confirmation Section - 添加旗舰店信息 -->
        <section class="order-section">
          <h2 class="section-title">确认订单信息</h2>
          <div class="order-table">
            <!-- Table Header -->
            <div class="order-header">
              <div class="col-product">商品详情</div>
              <div class="col-price text-center">单价</div>
              <div class="col-qty text-center">数量</div>
              <div class="col-total text-right">合计</div>
            </div>

            <!-- Brand Info - 品牌信息显示在表格头下方、商品列表上方 -->
            <div class="brand-info-bar" v-if="data.merchantInfo">
              <div class="brand-content">
                <img :src="getImageUrl(data.merchantInfo.logo)" alt="" class="brand-logo" />
                <span class="brand-name">{{ data.merchantInfo.shopName || '旗舰店' }}</span>
              </div>
            </div>

            <!-- Product Items -->
            <div class="order-row" v-for="(item, index) in data.goodsList" :key="item.id || item.goodsId || 'item-' + index">
              <div class="col-product">
                <div class="product-info">
                  <div class="product-image">
                    <img :src="getImageUrl(item.goodsImg || item.img)" :alt="item.goodsName || item.name" @error="handleImageError" />
                  </div>
                  <div>
                    <h4 class="product-title">{{ item.goodsName || item.name }}</h4>
                    <p class="product-spec">产地: {{ item.goodsSpecials || item.specials || '本地直供' }} / 规格: {{ item.goodsUnit || item.unit || '500g' }}</p>
                  </div>
                </div>
              </div>
              <div class="col-price text-center">¥{{ parseFloat(item.price).toFixed(2) }}</div>
              <div class="col-qty text-center">x{{ item.num }}</div>
              <div class="col-total text-right">¥{{ (parseFloat(item.price) * parseInt(item.num)).toFixed(2) }}</div>
            </div>
          </div>
        </section>
      </div>

      <!-- Right Column: Payment Details -->
      <aside class="right-column">
        <div class="sticky-container">
          <!-- Payment Details Card - 包含支付方式选择 -->
          <div class="price-card">
            <h3 class="price-title">付款详情</h3>
            
            <!-- Payment Method Selection in Price Card -->
            <div class="payment-in-details">
              <div class="pay-label">支付方式</div>
              <div class="pay-options-inline">
                <label class="pay-option-mini" :class="{ selected: data.paymentMethod === 'wechat' }">
                  <input type="radio" name="paymentInline" value="wechat" v-model="data.paymentMethod" />
                  <span class="material-symbols-outlined wechat-icon">account_balance_wallet</span>
                  微信支付
                </label>
                <label class="pay-option-mini" :class="{ selected: data.paymentMethod === 'alipay' }">
                  <input type="radio" name="paymentInline" value="alipay" v-model="data.paymentMethod" />
                  <span class="material-symbols-outlined alipay-icon">payments</span>
                  支付宝
                </label>
                <label class="pay-option-mini" :class="{ selected: data.paymentMethod === 'bank' }">
                  <input type="radio" name="paymentInline" value="bank" v-model="data.paymentMethod" />
                  <span class="material-symbols-outlined bank-icon">credit_card</span>
                  银行卡
                </label>
              </div>
            </div>

            <div class="price-divider"></div>

            <div class="price-details">
              <div class="price-row">
                <span>商品小计</span>
                <span>¥{{ data.subtotal.toFixed(2) }}</span>
              </div>
              <div class="price-row" :class="{ 'free-shipping': !data.shipFee || data.shipFee === 0 }">
                <span>{{ data.shipFee > 0 ? '运费' : '免运费' }}</span>
                <span>{{ data.shipFee > 0 ? '¥' + data.shipFee.toFixed(2) : '¥0.00' }}</span>
              </div>
              <div class="price-total">
                <span>应付总额</span>
                <span>¥{{ data.totalPrice.toFixed(2) }}</span>
              </div>
            </div>
            
            <button 
              class="checkout-btn" 
              @click="confirmPay" 
              :disabled="!data.selectedAddress || data.goodsList.length === 0"
            >
              立即下单
            </button>
          </div>
        </div>
      </aside>
    </main>

    <!-- Dialogs -->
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

    <!-- 新增地址弹框 -->
    <el-dialog v-model="data.addressDialogVisible" title="新增地址" width="600px" @close="resetAddressForm">
      <el-form
        ref="addressFormRef"
        :model="data.addressForm"
        :rules="addressRules"
        label-width="100px"
        class="address-form"
      >
        <el-form-item label="收货人" prop="consignee">
          <el-input v-model="data.addressForm.consignee" placeholder="请输入收货人姓名" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="data.addressForm.phone" placeholder="请输入手机号码" />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="省份" prop="province">
              <el-input v-model="data.addressForm.province" placeholder="省" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市" prop="city">
              <el-input v-model="data.addressForm.city" placeholder="市" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区域" prop="district">
              <el-input v-model="data.addressForm.district" placeholder="区/县" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="详细地址" prop="detail">
          <el-input
            v-model="data.addressForm.detail"
            type="textarea"
            :rows="4"
            placeholder="请输入详细地址（街道、门牌号等）"
          />
        </el-form-item>

        <el-form-item label="默认地址">
          <el-checkbox v-model="data.addressForm.isDefault">设为默认收货地址</el-checkbox>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="data.addressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddress">确定</el-button>
      </template>
    </el-dialog>


  </div>
</template>

<script setup>
import { reactive, computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { WarningFilled, CircleCheckFilled } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const addressFormRef = ref()

const getImageUrl = (url) => {
  if (!url) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  if (url.startsWith('http')) return url
  if (url.startsWith('/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${url}`
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${url}`
}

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

const maskPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  goodsList: [],
  addressList: [],
  displayedAddresses: [],
  selectedAddress: null,
  orderNo: '',
  orderTime: '',
  paymentMethod: 'wechat',
  subtotal: 0,
  shipFee: 0,
  totalPrice: 0,
  remainingTime: 1800,
  timer: null,
  timeoutVisible: false,
  paySuccessVisible: false,
  orderId: null,
  cartIds: [],
  showAllAddresses: false,
  merchantInfo: null,
  addressDialogVisible: false,
  addressForm: {
    consignee: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: false
  }
})

// 计算属性：显示的地址列表（最多显示4个或全部）
const updateDisplayedAddresses = () => {
  if (data.showAllAddresses) {
    data.displayedAddresses = [...data.addressList]
  } else {
    data.displayedAddresses = data.addressList.slice(0, 4)
  }
}

const toggleShowAllAddresses = () => {
  data.showAllAddresses = true
  updateDisplayedAddresses()
}

const selectAddress = (address) => {
  data.selectedAddress = address
}

const showAddressDialog = () => {
  data.addressDialogVisible = true
  resetAddressForm()
}

const resetAddressForm = () => {
  data.addressForm = {
    consignee: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: false
  }
}

// 提交新增地址
const submitAddress = () => {
  addressFormRef.value.validate((valid) => {
    if (valid) {
      const user = JSON.parse(localStorage.getItem('system-user') || '{}')
      const addressData = {
        ...data.addressForm,
        userId: user.id
      }

      request.post('/api/address/add', addressData).then(res => {
        if (res.code === '200') {
          ElMessage.success('地址添加成功')
          data.addressDialogVisible = false
          loadAddresses() // 重新加载地址列表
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

const goToAddressManage = () => {
  router.push('/address')
}

const loadAddresses = async () => {
  try {
    const res = await request.get(`/api/address/selectByUserId/${data.user.id}`)
    if (res.code === '200') {
      data.addressList = res.data || []
      
      // 选择默认地址或第一个地址
      const defaultAddr = data.addressList.find(item => 
        item.isDefault === true || 
        item.isDefault === 1 || 
        item.isDefault === 'true' || 
        item.isDefault === '1'
      )
      data.selectedAddress = defaultAddr || data.addressList[0] || null
      


      // 更新显示列表
      updateDisplayedAddresses()
    }
  } catch (err) {
    console.error('加载地址失败:', err)
  }
}

const loadMerchantInfo = async () => {
  try {
    if (data.goodsList.length > 0) {
      const merchantId = data.goodsList[0].merchantId
      console.log('=== 加载商家信息 ===')
      console.log('商品数据:', data.goodsList[0])
      console.log('merchantId:', merchantId)
      
      if (merchantId) {
        const res = await request.get(`/api/merchant/info/${merchantId}`)
        console.log('商家信息API响应:', res)
        if (res.code === '200' && res.data) {
          data.merchantInfo = res.data
          console.log('✅ 商家信息加载成功:', data.merchantInfo.shopName)
        } else {
          console.log('❌ 商家信息API返回异常:', res.msg)
        }
      } else {
        console.log('⚠️ 商品数据中没有merchantId字段')
      }
    }
  } catch (err) {
    console.error('加载商家信息失败:', err)
  }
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
  sessionStorage.removeItem('currentOrderId')
  if (data.orderId) {
    request.put(`/api/orders/cancel/${data.orderId}`).then(res => {
      console.log('订单超时取消成功')
    })
  }
}

const confirmPay = () => {
  if (!data.selectedAddress) {
    ElMessage.warning('请选择收货地址')
    return
  }

  console.log('=== 开始支付流程 ===')
  console.log('订单ID:', data.orderId)
  console.log('订单号:', data.orderNo)
  console.log('支付方式:', data.paymentMethod)

  const payData = {
    orderId: data.orderId,
    paymentMethod: data.paymentMethod
  }

  console.log('支付请求数据:', payData)

  request.post('/api/orders/pay', payData).then(res => {
    console.log('✅ 支付响应成功:', res)
    
    if (res.code === '200') {
      clearInterval(data.timer)
      sessionStorage.removeItem('currentOrderId')
      
      if (data.cartIds && data.cartIds.length > 0) {
        const deletePromises = data.cartIds.map(cartId => 
          request.delete(`/api/cart/delete/${cartId}`)
        )
        Promise.all(deletePromises).then(() => {
          console.log('购物车商品已删除')
        })
      }
      
      data.paySuccessVisible = true
      console.log('💰 支付成功！')
    } else {
      const errorMsg = res.msg || '支付失败'
      console.error('❌ 支付失败（业务错误）:', errorMsg, res)
      ElMessage.error(errorMsg)
    }
  }).catch(err => {
    console.error('=== 支付流程异常 ===')
    console.error('错误对象:', err)
    console.error('错误消息:', err.message)
    console.error('错误代码:', err.code)
    console.error('响应状态:', err.response?.status)
    console.error('响应数据:', err.response?.data)
    
    let showErrorMsg = '支付失败，请重试'
    
    if (err.message?.includes('timeout') || err.code === 'ECONNABORTED') {
      showErrorMsg = '支付请求超时，请检查网络后重试'
    } else if (err.message?.includes('Network Error') || err.message?.includes('Failed to fetch')) {
      showErrorMsg = '网络连接失败，请检查网络设置'
      
      if (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1') {
        showErrorMsg += '（后端服务可能未启动，请确认Spring Boot已运行在9090端口）'
      }
    } else if (err.response?.status === 401) {
      showErrorMsg = '登录已过期，请重新登录'
    } else if (err.response?.status >= 500) {
      const serverError = err.response.data?.msg || err.response.data?.message || '服务器错误'
      showErrorMsg = `服务器异常: ${serverError}`
    } else if (err.message) {
      showErrorMsg = `支付失败: ${err.message}`
    }

    console.error('显示错误信息:', showErrorMsg)
    ElMessage.error(showErrorMsg)
  })
}

const goBack = () => {
  data.timeoutVisible = false
  
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/cart')
  }
}

const goToOrders = () => {
  data.paySuccessVisible = false
  router.push('/orders')
}

const handleImageError = (event) => {
  event.target.src = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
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
  console.log('=== createOrder 开始 ===')
  console.log('用户信息:', data.user)
  console.log('收货地址:', data.selectedAddress)
  console.log('商品列表:', data.goodsList)
  
  const orderData = {
    orderNo: data.orderNo,
    time: data.orderTime,
    userId: data.user.id,
    userName: data.user.name,
    status: '待支付',
    paymentMethod: data.paymentMethod,
    addressId: data.selectedAddress.id,
    addressInfo: `${data.selectedAddress.consignee} ${data.selectedAddress.phone} ${data.selectedAddress.province}${data.selectedAddress.city}${data.selectedAddress.district}${data.selectedAddress.detail}`,
    totalPrice: data.totalPrice.toString(),
    orderItemList: data.goodsList.map(item => ({
      goodsId: item.goodsId || item.id,
      goodsName: item.goodsName || item.name,
      goodsImg: item.goodsImg || item.img,
      price: item.price,
      num: item.num,
      total: (parseFloat(item.price) * parseInt(item.num)).toFixed(2),
      goodsSpecials: item.goodsSpecials || item.specials,
      goodsUnit: item.goodsUnit || item.unit
    }))
  }

  console.log('📤 createOrder 发送订单数据:', orderData)

  request.post('/api/orders/addFromDirect', orderData).then(res => {
    console.log('📥 createOrder 后端返回:', res)
    
    if (res.code === '200') {
      data.orderId = res.data
      sessionStorage.setItem('currentOrderId', res.data.toString())
      sessionStorage.setItem('currentOrderNo', data.orderNo)
      console.log('✅ createOrder 订单创建成功，订单ID:', res.data)
      
      setTimeout(() => {
        sessionStorage.removeItem('currentOrderId')
        sessionStorage.removeItem('currentOrderNo')
      }, 30 * 60 * 1000)
      
      startTimer()
    } else {
      const errorMsg = res.msg || '创建订单失败'
      console.error('❌ createOrder 订单创建失败（业务错误）:', errorMsg, res)
      ElMessage.error(errorMsg)
      router.push('/buy')
    }
  }).catch(err => {
    console.error('❌ createOrder 请求异常 ===')
    console.error('错误对象:', err)
    console.error('错误消息:', err.message)
    console.error('错误代码:', err.code)
    console.error('响应状态:', err.response?.status)
    console.error('响应数据:', err.response?.data)
    
    let showErrorMsg = '创建订单失败'
    
    if (err.message?.includes('timeout') || err.code === 'ECONNABORTED') {
      showErrorMsg = '订单请求超时，请检查网络后重试'
    } else if (err.message?.includes('Network Error') || err.message?.includes('Failed to fetch')) {
      showErrorMsg = '网络连接失败，请检查网络设置'
      
      if (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1') {
        showErrorMsg += '（后端服务可能未启动，请确认Spring Boot已运行在9090端口）'
      }
    } else if (err.response?.status === 401) {
      showErrorMsg = '登录已过期，请重新登录'
    } else if (err.response?.status >= 500) {
      const serverError = err.response.data?.msg || err.response.data?.message || '服务器错误'
      showErrorMsg = `服务器异常: ${serverError}`
    } else if (err.message) {
      showErrorMsg = `创建订单失败: ${err.message}`
    }

    console.error('显示错误信息:', showErrorMsg)
    ElMessage.error(showErrorMsg)
    router.push('/buy')
  })
}

onMounted(async () => {
  // 使用真实数据，从路由参数获取商品信息
  if (route.query.goods) {
    try {
      const goodsData = JSON.parse(decodeURIComponent(route.query.goods))
      if (goodsData.goodsId || goodsData.id) {
        data.goodsList = [goodsData]
      } else if (Array.isArray(goodsData)) {
        data.goodsList = goodsData
      } else {
        data.goodsList = []
      }
      
      // 计算商品小计和运费
      data.subtotal = data.goodsList.reduce((sum, item) => {
        return sum + (parseFloat(item.price) * parseInt(item.num))
      }, 0)
      
      // 计算运费（取所有商品运费之和）
      data.shipFee = data.goodsList.reduce((sum, item) => {
        return sum + (parseFloat(item.shipFee) || 0)
      }, 0)
      
      // 总价 = 小计 + 运费
      data.totalPrice = data.subtotal + data.shipFee
    } catch (e) {
      console.error('解析商品数据失败:', e)
      ElMessage.error('商品数据错误')
      data.goodsList = []
      data.subtotal = 0
      data.totalPrice = 0
    }
  } else {
    ElMessage.warning('没有商品信息')
    data.goodsList = []
    data.subtotal = 0
    data.totalPrice = 0
  }

  // 解析其他路由参数
  if (route.query.address) {
    try {
      data.selectedAddress = JSON.parse(decodeURIComponent(route.query.address))
    } catch (e) {
      console.error('解析地址数据失败:', e)
    }
  }

  if (route.query.cartIds) {
    data.cartIds = route.query.cartIds.split(',').map(id => parseInt(id))
  }

  data.orderNo = generateOrderNo()
  data.orderTime = new Date().toLocaleString()

  // 加载真实数据
  await loadAddresses()
  await loadMerchantInfo()

  // 创建订单
  if (data.selectedAddress && data.goodsList.length > 0) {
    const existingOrderId = sessionStorage.getItem('currentOrderId')
    const existingOrderNo = sessionStorage.getItem('currentOrderNo')

    if (existingOrderId && existingOrderNo === data.orderNo) {
      console.log('已有相同订单号的订单，使用现有订单:', existingOrderId)
      data.orderId = parseInt(existingOrderId)
      startTimer()
    } else {
      console.log('没有有效订单或订单号不同，创建新订单')
      if (existingOrderId) {
        sessionStorage.removeItem('currentOrderId')
        sessionStorage.removeItem('currentOrderNo')
      }
      createOrder()
    }
  } else if (!data.selectedAddress) {
    ElMessage.warning('请先设置收货地址')
  }
})

onUnmounted(() => {
  if (data.timer) {
    clearInterval(data.timer)
  }
})
</script>

<style scoped>
/* Google Fonts 导入 */
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&family=Manrope:wght@400;500;600;700;800&display=swap');

/* 全局样式与重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', sans-serif;
  background-color: #faf9f4;
  color: #1a1c19;
}

h1, h2, h3 {
  font-family: 'Manrope', sans-serif;
}

.material-symbols-outlined {
  font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
  display: inline-block;
  line-height: 1;
}

.material-symbols-outlined.filled {
  font-variation-settings: 'FILL' 1;
}

/* ========== 主内容区 ========== */
.checkout-container {
  min-height: 100vh;
  background-color: #faf9f4;
}

.main-container {
  max-width: 1440px;
  margin: 0 auto;
  padding: 3rem 2rem;
  display: grid;
  grid-template-columns: 1fr;
  gap: 3rem;
}

@media (min-width: 1024px) {
  .main-container {
    grid-template-columns: 8fr 4fr;
    gap: 3rem;
  }
}

/* 左侧列 */
.left-column {
  display: flex;
  flex-direction: column;
  gap: 3rem;
}

/* 标题区域 */
.title-section {
  margin-bottom: 0.5rem;
}

.page-title {
  font-size: 3rem;
  font-weight: 800;
  letter-spacing: -0.025em;
  color: #051e05;
  margin-bottom: 0.5rem;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 2rem;
  }
}

.page-subtitle {
  color: #434840;
  font-size: 1rem;
}

/* ========== 地址区域 - 横向卡片样式 ========== */
.address-section {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.address-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
}

.section-title {
  font-size: 1.125rem;
  font-weight: 700;
  letter-spacing: -0.025em;
  color: #051e05;
}

.header-actions-group {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}

.action-link {
  background: none;
  border: none;
  color: #434840;
  font-size: 0.875rem;
  cursor: pointer;
  transition: color 0.2s;
}

.action-link:hover {
  color: #051e05;
}

/* 横向地址卡片列表 */
.address-horizontal-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1rem;
}

@media (min-width: 1200px) {
  .address-horizontal-list {
    grid-template-columns: repeat(4, 1fr);
  }
}

.address-horizontal-card {
  padding: 1.25rem;
  border-radius: 0.75rem;
  position: relative;
  cursor: pointer;
  transition: all 0.2s ease;
  background-color: white;
  border: 2px solid rgba(195, 200, 189, 0.3);
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  min-height: 110px;
}

.address-horizontal-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 16px rgba(8, 33, 7, 0.08);
  border-color: rgba(195, 200, 189, 0.5);
}

.address-horizontal-card.selected {
  background-color: white;
  border: 2px solid #d46a28;
  box-shadow: 0 12px 24px rgba(212, 106, 40, 0.15);
}

.addr-top-line {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.default-tag {
  font-size: 0.7rem;
  font-weight: 600;
  color: #d46a28;
  background-color: rgba(212, 106, 40, 0.08);
  padding: 0.15rem 0.45rem;
  border-radius: 9999px;
  letter-spacing: 0.02em;
  flex-shrink: 0;
}

.addr-full-path {
  font-size: 0.85rem;
  color: #434840;
  font-weight: 500;
}

.addr-detail-line {
  font-size: 0.95rem;
  font-weight: 700;
  color: #1a1c19;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.addr-contact-line {
  font-size: 0.875rem;
  color: #434840;
}

.expand-btn {
  background: none;
  border: none;
  color: #434840;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 0.25rem;
  padding: 0.5rem 0;
  transition: color 0.2s;
}

.expand-btn:hover {
  color: #051e05;
}

.expand-icon {
  font-size: 1.125rem;
  transition: transform 0.2s;
}

/* ========== 订单确认区域 - 包含旗舰店信息 ========== */
.order-section {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.order-table {
  background-color: white;
  border-radius: 0.75rem;
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(8, 33, 7, 0.04);
}

/* 旗舰店信息栏 */
.store-info-bar {
  padding: 1rem 1.5rem;
  background-color: rgba(218, 218, 213, 0.15);
  border-bottom: 1px solid rgba(195, 200, 189, 0.2);
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.store-brand {
  display: flex;
  align-items: center;
  gap: 0.65rem;
}

.store-logo {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
  background-color: #efeee9;
}

.store-name {
  font-size: 0.95rem;
  font-weight: 700;
  color: #051e05;
}

/* 品牌信息栏 - 显示在商品下方 */
.brand-info-bar {
  padding: 1.25rem 1.5rem;
  background-color: rgba(218, 218, 213, 0.1);
  border-top: 1px solid rgba(195, 200, 189, 0.2);
  display: flex;
  align-items: center;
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
}

.brand-name {
  font-size: 1rem;
  font-weight: 600;
  color: #051e05;
}

/* 表格头 */
.order-header {
  display: grid;
  grid-template-columns: 1fr 80px 80px 100px;
  gap: 1rem;
  padding: 1.5rem;
  background-color: rgba(218, 218, 213, 0.2);
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #434840;
}

.order-row {
  display: grid;
  grid-template-columns: 1fr 80px 80px 100px;
  gap: 1rem;
  padding: 1.5rem;
  align-items: center;
  transition: background-color 0.2s;
}

.order-row:hover {
  background-color: #f4f4ef;
}

@media (max-width: 640px) {
  .order-header,
  .order-row {
    grid-template-columns: 1fr 60px 60px 80px;
    gap: 0.75rem;
  }
}

.col-product {
  grid-column: span 1;
}

.col-price,
.col-qty {
  text-align: center;
}

.col-total {
  text-align: right;
}

.text-center {
  text-align: center;
}

.text-right {
  text-align: right;
}

.product-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.product-image {
  width: 5rem;
  height: 5rem;
  background-color: #efeee9;
  border-radius: 0.5rem;
  overflow: hidden;
  flex-shrink: 0;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-title {
  font-weight: 700;
  color: #051e05;
  margin-bottom: 0.25rem;
  font-size: 0.95rem;
}

.product-spec {
  font-size: 0.75rem;
  color: #434840;
}

/* ========== 右侧边栏 - 付款详情卡片 ========== */
.right-column {
  position: relative;
}

.sticky-container {
  position: sticky;
  top: 7rem;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

/* 价格卡片（包含支付方式和费用明细） */
.price-card {
  background-color: #051e05;
  color: white;
  padding: 2rem;
  border-radius: 0.75rem;
  box-shadow: 0 20px 40px rgba(8, 33, 7, 0.04);
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.price-title {
  font-size: 1.125rem;
  font-weight: 700;
  letter-spacing: -0.025em;
  text-transform: uppercase;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding-bottom: 1rem;
}

/* 支付方式在价格卡片内 */
.payment-in-details {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.pay-label {
  font-size: 0.875rem;
  font-weight: 600;
  opacity: 0.9;
  margin-bottom: 0.25rem;
}

.pay-options-inline {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.pay-option-mini {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  padding: 0.55rem 0.85rem;
  border-radius: 0.5rem;
  border: 1px solid rgba(255, 255, 255, 0.2);
  cursor: pointer;
  transition: all 0.2s;
  font-size: 0.85rem;
  font-weight: 500;
  background-color: transparent;
  color: rgba(255, 255, 255, 0.8);
}

.pay-option-mini:hover {
  background-color: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.35);
}

.pay-option-mini.selected {
  background-color: rgba(204, 235, 194, 0.15);
  border-color: #ccebc2;
  color: white;
  font-weight: 600;
}

.pay-option-mini input[type="radio"] {
  display: none;
}

.wechat-icon {
  color: #4ade80;
  font-size: 1rem;
}

.alipay-icon {
  color: #60a5fa;
  font-size: 1rem;
}

.bank-icon {
  color: #d1d5db;
  font-size: 1rem;
}

.price-divider {
  height: 1px;
  background-color: rgba(255, 255, 255, 0.1);
}

.price-details {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.price-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.875rem;
  opacity: 0.8;
}

.price-row.free-shipping {
  color: #86efac;
}

.price-total {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  padding-top: 1rem;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  font-weight: 700;
  font-size: 1.125rem;
}

.price-total span:last-child {
  font-size: 1.875rem;
  font-weight: 800;
  letter-spacing: -0.025em;
}

.checkout-btn {
  width: 100%;
  padding: 1.25rem;
  background-color: #ccebc2;
  color: #082107;
  font-weight: 700;
  font-size: 1.125rem;
  border: none;
  border-radius: 0.75rem;
  cursor: pointer;
  transition: all 0.2s;
}

.checkout-btn:hover:not(:disabled) {
  transform: scale(1.02);
  background-color: #b8daad;
}

.checkout-btn:active:not(:disabled) {
  transform: scale(0.98);
}

.checkout-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

/* ========== 模态框样式 ========== */
.modal-content {
  text-align: center;
  padding: 24px 0;
}

.modal-title {
  font-size: 20px;
  font-weight: 700;
  margin: 16px 0 12px;
  color: #1a1c19;
  font-family: 'Manrope', sans-serif;
}

.modal-desc {
  color: #434840;
  line-height: 1.6;
}

/* 地址选择对话框 */
.address-list {
  max-height: 400px;
  overflow-y: auto;
}

.address-select-item {
  padding: 16px;
  border: 2px solid #c2c9bb;
  border-radius: 0.75rem;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: white;
}

.address-select-item:hover {
  border-color: #051e05;
  transform: translateY(-2px);
  box-shadow: 0 8px 16px rgba(21, 66, 18, 0.1);
}

.address-select-item.selected {
  border-color: #051e05;
  background-color: rgba(21, 66, 18, 0.05);
}

.address-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.address-main {
  display: flex;
  align-items: center;
  gap: 12px;
}

.consignee {
  font-size: 16px;
  font-weight: 700;
  color: #1a1c19;
}

.phone {
  color: #42493e;
  font-size: 14px;
}

.address-detail {
  color: #42493e;
  font-size: 14px;
  line-height: 1.5;
}

.no-address-message {
  text-align: center;
  padding: 48px;
  color: #72796e;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-container {
    padding: 1.5rem 1rem;
    gap: 2rem;
  }

  .page-title {
    font-size: 2rem;
  }

  .left-column {
    gap: 2rem;
  }

  .address-horizontal-list {
    grid-template-columns: 1fr;
  }

  .sticky-container {
    position: static;
  }

  .product-image {
    width: 4rem;
    height: 4rem;
  }

  .product-title {
    font-size: 0.85rem;
  }

  .price-total span:last-child {
    font-size: 1.5rem;
  }

  .pay-options-inline {
    flex-direction: column;
  }
}

/* ========== 新增地址弹框样式 ========== */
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

/* 弹窗响应式 */
@media (max-width: 768px) {
  .el-dialog {
    width: 95% !important;
    margin: 20px auto !important;
  }

  .address-form .el-row {
    flex-direction: column;
  }

  .address-form .el-col {
    width: 100% !important;
    margin-bottom: 16px;
  }
}

/* 确认和取消按钮宽度调整 */
.el-dialog__footer .el-button {
  min-width: 120px !important;
  width: 120px !important;
  padding: 10px 0;
}

/* 响应式按钮宽度 */
@media (max-width: 768px) {
  .el-dialog__footer .el-button {
    min-width: 100px !important;
    width: 100px !important;
  }
}
</style>
