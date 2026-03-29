<template>
  <div class="goods-detail-page">
    <div class="detail-container" v-if="goodsInfo">
      <div class="detail-main">
        <div class="left-section">
          <div class="main-image-box">
            <div class="magnifier-container" @mousemove="handleMouseMove" @mouseleave="hideMagnifier">
              <img 
                :src="currentImage" 
                class="main-image" 
                ref="mainImageRef"
                @load="onImageLoad"
              />
              <div 
                v-show="showMagnifier" 
                class="magnifier-lens"
                :style="lensStyle"
              ></div>
            </div>
            <div 
              v-show="showMagnifier" 
              class="magnifier-result"
              :style="resultStyle"
            >
              <img :src="currentImage" :style="resultImageStyle" />
            </div>
            <div class="image-badge" v-if="goodsInfo.store <= 10 && goodsInfo.store > 0">
              <el-tag type="danger" effect="dark">库存紧张</el-tag>
            </div>
          </div>
          
          <div class="thumbnail-list">
            <div 
              class="thumbnail-item" 
              :class="{ active: currentImageIndex === index }"
              v-for="(img, index) in imageList" 
              :key="index"
              @click="selectImage(index)"
            >
              <img :src="img" />
            </div>
          </div>
        </div>
        
        <div class="right-section">
          <div class="goods-title">
            <h1>{{ goodsInfo.name }}</h1>
            <div class="title-tags">
              <el-tag type="success" effect="plain" v-if="goodsInfo.specials">{{ goodsInfo.specials }}</el-tag>
              <el-tag type="warning" effect="plain">正品保障</el-tag>
              <el-tag type="info" effect="plain">极速发货</el-tag>
            </div>
          </div>
          
          <div class="price-section">
            <div class="price-row">
              <span class="price-label">促销价</span>
              <div class="price-value">
                <span class="currency">¥</span>
                <span class="price-number">{{ goodsInfo.price }}</span>
                <span class="price-unit">/{{ goodsInfo.unit }}</span>
              </div>
            </div>
            <div class="price-benefits">
              <div class="benefit-item">
                <el-icon><Coin /></el-icon>
                <span>积分抵现</span>
              </div>
              <div class="benefit-item">
                <el-icon><Present /></el-icon>
                <span>满99包邮</span>
              </div>
            </div>
          </div>
          
          <div class="info-section">
            <div class="info-row">
              <span class="info-label">运费</span>
              <span class="info-value">
                <el-icon><Location /></el-icon>
                {{ defaultAddress ? defaultAddress.province + defaultAddress.city : '请选择收货地址' }}
                <span class="freight">免运费</span>
              </span>
            </div>
            <div class="info-row">
              <span class="info-label">销量</span>
              <span class="info-value sales">{{ goodsInfo.sold || 0 }} {{ goodsInfo.unit }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">库存</span>
              <span class="info-value" :class="{ 'low-stock': goodsInfo.store <= 10 }">
                {{ goodsInfo.store }} {{ goodsInfo.unit }}
              </span>
            </div>
          </div>
          
          <div class="address-section">
            <div class="info-row">
              <span class="info-label">配送</span>
              <div class="address-info">
                <template v-if="defaultAddress">
                  <div class="address-detail">
                    {{ defaultAddress.province }}{{ defaultAddress.city }}{{ defaultAddress.district }}{{ defaultAddress.detail }}
                    <span class="address-user">（{{ defaultAddress.consignee }} 收）</span>
                  </div>
                  <el-button type="primary" text size="small" @click="showAddressSelectDialog">
                    修改
                  </el-button>
                </template>
                <template v-else>
                  <el-button type="primary" size="small" @click="showAddressDialog">
                    添加收货地址
                  </el-button>
                </template>
              </div>
            </div>
          </div>
          
          <div class="quantity-section">
            <div class="info-row">
              <span class="info-label">数量</span>
              <div class="quantity-wrapper">
                <el-input-number 
                  v-model="buyNum" 
                  :min="1" 
                  :max="goodsInfo.store"
                  size="large"
                />
                <span class="stock-tip">库存 {{ goodsInfo.store }} {{ goodsInfo.unit }}</span>
              </div>
            </div>
          </div>
          
          <div class="action-section">
            <el-button 
              type="primary" 
              size="large" 
              class="buy-now-btn"
              @click="buyNow"
              :disabled="!defaultAddress || goodsInfo.store <= 0"
            >
              <el-icon><ShoppingCart /></el-icon>
              立即购买
            </el-button>
            <el-button 
              type="warning" 
              size="large" 
              class="add-cart-btn"
              @click="addToCart"
              :disabled="!defaultAddress || goodsInfo.store <= 0"
            >
              <el-icon><ShoppingCartFull /></el-icon>
              加入购物车
            </el-button>
          </div>
          
          <div class="service-section">
            <div class="info-row">
              <span class="info-label">服务</span>
              <div class="service-list">
                <div class="service-item">
                  <el-icon><CircleCheck /></el-icon>
                  <span>7天无理由</span>
                </div>
                <div class="service-item">
                  <el-icon><CircleCheck /></el-icon>
                  <span>正品保障</span>
                </div>
                <div class="service-item">
                  <el-icon><CircleCheck /></el-icon>
                  <span>极速退款</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="detail-tabs">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="商品详情" name="detail">
            <div class="detail-content">
              <div class="detail-item" v-if="goodsInfo.descr">
                <h3>商品描述</h3>
                <p>{{ goodsInfo.descr }}</p>
              </div>
              <div class="detail-item" v-if="goodsInfo.specials">
                <h3>商品特色</h3>
                <el-tag type="success" size="large">{{ goodsInfo.specials }}</el-tag>
              </div>
              <div class="detail-images" v-if="goodsInfo.img">
                <h3>商品图片</h3>
                <img :src="goodsInfo.img" class="detail-img" />
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="商品评价" name="comment">
            <div class="comment-section">
              <div class="comment-stats" v-if="commentStats.count > 0">
                <div class="stats-item">
                  <span class="stats-label">好评率</span>
                  <span class="stats-value">{{ commentStats.goodRate }}%</span>
                </div>
                <div class="stats-item">
                  <span class="stats-label">评价数</span>
                  <span class="stats-value">{{ commentStats.count }}</span>
                </div>
              </div>
              
              <div class="comment-list" v-if="commentList.length > 0">
                <div class="comment-item" v-for="item in commentList" :key="item.id">
                  <div class="comment-header">
                    <div class="user-info">
                      <el-avatar :size="40" :src="getImageUrl(item.userAvatar)" />
                      <div class="user-detail">
                        <span class="user-name">{{ item.isAnonymous ? '匿名用户' : item.userName }}</span>
                        <el-rate v-model="item.rating" disabled size="small" />
                      </div>
                    </div>
                    <span class="comment-time">{{ formatTime(item.createTime) }}</span>
                  </div>
                  <div class="comment-content">{{ item.content }}</div>
                  <div class="comment-images" v-if="item.images">
                    <el-image 
                      v-for="(img, index) in item.images.split(',')" 
                      :key="index"
                      :src="getImageUrl(img)"
                      :preview-src-list="item.images.split(',').map(i => getImageUrl(i))"
                      :initial-index="index"
                      fit="cover"
                      class="comment-img"
                    />
                  </div>
                  <div class="admin-reply" v-if="item.adminReply">
                    <div class="reply-header">
                      <el-tag type="success" size="small">商家回复</el-tag>
                      <span class="reply-time">{{ formatTime(item.adminReplyTime) }}</span>
                    </div>
                    <div class="reply-content">{{ item.adminReply }}</div>
                  </div>
                  <div class="append-list" v-if="item.appendList && item.appendList.length > 0">
                    <div class="append-item" v-for="append in item.appendList" :key="append.id">
                      <el-tag type="warning" size="small">追评</el-tag>
                      <span class="append-content">{{ append.content }}</span>
                      <span class="append-time">{{ formatTime(append.createTime) }}</span>
                    </div>
                  </div>
                </div>
              </div>
              
              <el-empty v-else description="暂无评价" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
    
    <el-empty v-else description="商品不存在" />
    
    <el-dialog v-model="addressSelectVisible" title="选择收货地址" width="500px">
      <div class="address-select-list">
        <div 
          v-for="address in addressList" 
          :key="address.id"
          class="address-select-item"
          :class="{ selected: selectedAddressId === address.id }"
          @click="selectedAddressId = address.id"
        >
          <div class="address-content">
            <div class="address-top">
              <span class="consignee">{{ address.consignee }}</span>
              <span class="phone">{{ address.phone }}</span>
              <el-tag v-if="address.isDefault" type="danger" size="small">默认</el-tag>
            </div>
            <div class="address-text">
              {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="addressSelectVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddress">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="addressDialogVisible" title="添加收货地址" width="500px">
      <el-form :model="addressForm" label-width="80px" :rules="addressRules" ref="addressFormRef">
        <el-form-item label="收货人" prop="consignee">
          <el-input v-model="addressForm.consignee" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="addressForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-row :gutter="10">
          <el-col :span="8">
            <el-form-item label="省份" prop="province">
              <el-input v-model="addressForm.province" placeholder="省" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市" prop="city">
              <el-input v-model="addressForm.city" placeholder="市" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区域" prop="district">
              <el-input v-model="addressForm.district" placeholder="区/县" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="addressForm.detail" type="textarea" :rows="2" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="addressForm.isDefault" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { 
  Location, Coin, Present, ShoppingCart, ShoppingCartFull, 
  CircleCheck 
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const addressFormRef = ref()
const mainImageRef = ref()

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  goodsId: null,
  goodsInfo: null,
  buyNum: 1,
  activeTab: 'detail',
  imageList: [],
  currentImageIndex: 0,
  showMagnifier: false,
  lensStyle: {},
  resultStyle: {},
  resultImageStyle: {},
  commentList: [],
  commentStats: { count: 0, goodRate: 100 },
  addressList: [],
  defaultAddress: null,
  addressSelectVisible: false,
  selectedAddressId: null,
  addressDialogVisible: false,
  addressForm: {
    consignee: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: true
  },
  addressRules: {
    consignee: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
    phone: [
      { required: true, message: '请输入手机号码', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
    ],
    province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
    city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
    district: [{ required: true, message: '请输入区域', trigger: 'blur' }],
    detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
  }
})

const goodsInfo = computed(() => data.goodsInfo)
const imageList = computed(() => data.imageList)
const currentImage = computed(() => imageList.value[data.currentImageIndex] || '')
const defaultAddress = computed(() => data.defaultAddress)
const commentList = computed(() => data.commentList)
const commentStats = computed(() => data.commentStats)
const buyNum = computed({
  get: () => data.buyNum,
  set: (val) => { data.buyNum = val }
})
const activeTab = computed({
  get: () => data.activeTab,
  set: (val) => { data.activeTab = val }
})
const addressList = computed(() => data.addressList)
const addressSelectVisible = computed({
  get: () => data.addressSelectVisible,
  set: (val) => { data.addressSelectVisible = val }
})
const selectedAddressId = computed({
  get: () => data.selectedAddressId,
  set: (val) => { data.selectedAddressId = val }
})
const addressDialogVisible = computed({
  get: () => data.addressDialogVisible,
  set: (val) => { data.addressDialogVisible = val }
})
const addressForm = computed(() => data.addressForm)
const showMagnifier = computed(() => data.showMagnifier)
const lensStyle = computed(() => data.lensStyle)
const resultStyle = computed(() => data.resultStyle)
const resultImageStyle = computed(() => data.resultImageStyle)

const loadGoodsDetail = () => {
  if (!data.goodsId) return
  
  request.get(`/goods/selectById/${data.goodsId}`).then(res => {
    if (res.code === '200' && res.data) {
      data.goodsInfo = res.data
      data.imageList = [res.data.img]
    } else {
      ElMessage.error('商品不存在')
    }
  })
}

const loadComments = () => {
  if (!data.goodsId) return
  
  request.get(`/comment/selectByGoodsId/${data.goodsId}`).then(res => {
    if (res.code === '200') {
      data.commentList = res.data || []
      const total = data.commentList.length
      const goodCount = data.commentList.filter(c => c.rating >= 4).length
      data.commentStats = {
        count: total,
        goodRate: total > 0 ? Math.round((goodCount / total) * 100) : 100
      }
    }
  })
}

const loadAddresses = () => {
  request.get(`/address/selectByUserId/${data.user.id}`).then(res => {
    if (res.code === '200') {
      data.addressList = res.data || []
      data.defaultAddress = data.addressList.find(a => a.isDefault) || data.addressList[0] || null
    }
  })
}

const selectImage = (index) => {
  data.currentImageIndex = index
}

const handleMouseMove = (e) => {
  if (!mainImageRef.value) return
  
  const rect = mainImageRef.value.getBoundingClientRect()
  const lensSize = 100
  const resultSize = 300
  const magnifierScale = resultSize / lensSize
  
  let x = e.clientX - rect.left
  let y = e.clientY - rect.top
  
  let lensX = x - lensSize / 2
  let lensY = y - lensSize / 2
  
  lensX = Math.max(0, Math.min(lensX, rect.width - lensSize))
  lensY = Math.max(0, Math.min(lensY, rect.height - lensSize))
  
  data.lensStyle = {
    left: lensX + 'px',
    top: lensY + 'px',
    width: lensSize + 'px',
    height: lensSize + 'px'
  }
  
  const imgWidth = rect.width * magnifierScale
  const imgHeight = rect.height * magnifierScale
  
  const imgX = -lensX * magnifierScale
  const imgY = -lensY * magnifierScale
  
  data.resultStyle = {
    width: resultSize + 'px',
    height: resultSize + 'px'
  }
  
  data.resultImageStyle = {
    width: imgWidth + 'px',
    height: imgHeight + 'px',
    transform: `translate(${imgX}px, ${imgY}px)`
  }
  
  data.showMagnifier = true
}

const hideMagnifier = () => {
  data.showMagnifier = false
}

const onImageLoad = () => {}

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/files/')) return `http://192.168.88.1:9090${url}`
  return `http://192.168.88.1:9090/files/preview/${url}`
}

const formatTime = (time) => {
  if (!time) return ''
  if (typeof time === 'string') return time.replace('T', ' ').substring(0, 16)
  return time
}

const showAddressSelectDialog = () => {
  data.selectedAddressId = data.defaultAddress?.id || null
  data.addressSelectVisible = true
}

const confirmAddress = () => {
  const selected = data.addressList.find(a => a.id === data.selectedAddressId)
  if (selected) {
    data.defaultAddress = selected
    data.addressSelectVisible = false
    ElMessage.success('地址已更换')
  }
}

const showAddressDialog = () => {
  data.addressForm = {
    consignee: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: true
  }
  data.addressDialogVisible = true
  nextTick(() => {
    addressFormRef.value?.clearValidate()
  })
}

const saveAddress = () => {
  addressFormRef.value?.validate((valid) => {
    if (!valid) return
    
    request.post('/address/add', {
      ...data.addressForm,
      userId: data.user.id
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('地址保存成功')
        data.addressDialogVisible = false
        loadAddresses()
      } else {
        ElMessage.error(res.msg || '保存失败')
      }
    })
  })
}

const buyNow = () => {
  if (!data.defaultAddress) {
    ElMessage.warning('请先添加收货地址')
    return
  }
  
  const orderData = {
    goodsId: data.goodsInfo.id,
    goodsName: data.goodsInfo.name,
    goodsImg: data.goodsInfo.img,
    price: data.goodsInfo.price,
    unit: data.goodsInfo.unit,
    num: data.buyNum,
    total: (data.goodsInfo.price * data.buyNum).toFixed(2),
    addressId: data.defaultAddress.id,
    addressInfo: `${data.defaultAddress.consignee} ${data.defaultAddress.phone} ${data.defaultAddress.province}${data.defaultAddress.city}${data.defaultAddress.district}${data.defaultAddress.detail}`
  }
  
  localStorage.setItem('orderData', JSON.stringify(orderData))
  router.push('/settle')
}

const addToCart = () => {
  if (!data.defaultAddress) {
    ElMessage.warning('请先添加收货地址')
    return
  }
  
  const cartData = {
    userId: data.user.id,
    goodsId: data.goodsInfo.id,
    num: data.buyNum
  }
  
  request.post('/cart/add', cartData).then(res => {
    if (res.code === '200') {
      ElMessage.success('已加入购物车')
    } else {
      ElMessage.error(res.msg || '添加失败')
    }
  })
}

onMounted(() => {
  data.goodsId = route.query.id || route.params.id
  if (data.goodsId) {
    loadGoodsDetail()
    loadComments()
    loadAddresses()
  }
})
</script>

<style scoped>
.goods-detail-page {
  background: #f5f5f5;
  min-height: calc(100vh - 60px);
  padding: 20px;
}

.detail-container {
  max-width: 1200px;
  margin: 0 auto;
}

.detail-main {
  display: flex;
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.left-section {
  width: 420px;
  flex-shrink: 0;
}

.main-image-box {
  position: relative;
  width: 420px;
  height: 420px;
  border: 1px solid #eee;
  border-radius: 8px;
}

.magnifier-container {
  position: relative;
  width: 100%;
  height: 100%;
  cursor: crosshair;
}

.main-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.magnifier-lens {
  position: absolute;
  border: 2px solid #ff6b6b;
  background: rgba(255, 107, 107, 0.1);
  pointer-events: none;
  border-radius: 2px;
  z-index: 10;
}

.magnifier-result {
  position: absolute;
  left: 440px;
  top: 0;
  border: 1px solid #e0e0e0;
  background-color: #fff;
  background-repeat: no-repeat;
  overflow: hidden;
  z-index: 100;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.magnifier-result img {
  position: absolute;
  left: 0;
  top: 0;
  max-width: none;
}

.image-badge {
  position: absolute;
  top: 10px;
  left: 10px;
}

.thumbnail-list {
  display: flex;
  gap: 10px;
  margin-top: 15px;
  overflow-x: auto;
}

.thumbnail-item {
  width: 60px;
  height: 60px;
  border: 2px solid #eee;
  border-radius: 4px;
  cursor: pointer;
  overflow: hidden;
  flex-shrink: 0;
}

.thumbnail-item.active {
  border-color: #ff6b6b;
}

.thumbnail-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.right-section {
  flex: 1;
  padding-left: 30px;
}

.goods-title h1 {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin: 0 0 10px 0;
  line-height: 1.4;
}

.title-tags {
  display: flex;
  gap: 8px;
}

.price-section {
  background: linear-gradient(135deg, #fff5f5 0%, #fff0f0 100%);
  padding: 15px 20px;
  border-radius: 8px;
  margin: 15px 0;
}

.price-row {
  display: flex;
  align-items: baseline;
  margin-bottom: 10px;
}

.price-label {
  font-size: 14px;
  color: #999;
  margin-right: 15px;
}

.price-value {
  display: flex;
  align-items: baseline;
}

.currency {
  font-size: 18px;
  color: #ff4757;
  font-weight: bold;
}

.price-number {
  font-size: 32px;
  color: #ff4757;
  font-weight: bold;
  line-height: 1;
}

.price-unit {
  font-size: 14px;
  color: #ff4757;
  margin-left: 5px;
}

.price-benefits {
  display: flex;
  gap: 20px;
}

.benefit-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #ff6b6b;
}

.info-section {
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-row {
  display: flex;
  align-items: flex-start;
  margin-bottom: 12px;
}

.info-label {
  width: 60px;
  font-size: 14px;
  color: #999;
  flex-shrink: 0;
}

.info-value {
  font-size: 14px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 5px;
}

.info-value.sales {
  color: #ff6b6b;
}

.info-value.low-stock {
  color: #ff4757;
}

.freight {
  color: #67c23a;
  font-size: 12px;
  margin-left: 10px;
}

.address-section {
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.address-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.address-detail {
  font-size: 14px;
  color: #333;
}

.address-user {
  color: #999;
}

.quantity-section {
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.quantity-wrapper {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stock-tip {
  font-size: 12px;
  color: #999;
}

.action-section {
  padding: 20px 0;
  display: flex;
  gap: 15px;
}

.buy-now-btn,
.add-cart-btn {
  width: 180px;
  height: 50px;
  font-size: 18px;
  border-radius: 25px;
}

.buy-now-btn {
  background: linear-gradient(135deg, #ff6b6b 0%, #ff4757 100%);
  border: none;
}

.add-cart-btn {
  background: linear-gradient(135deg, #ffa502 0%, #ff7f00 100%);
  border: none;
}

.service-section {
  padding: 15px 0;
}

.service-list {
  display: flex;
  gap: 20px;
}

.service-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  color: #67c23a;
}

.detail-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.detail-content {
  padding: 20px 0;
}

.detail-item {
  margin-bottom: 30px;
}

.detail-item h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #ff6b6b;
  display: inline-block;
}

.detail-item p {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
}

.detail-images {
  margin-top: 30px;
}

.detail-images h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #ff6b6b;
  display: inline-block;
}

.detail-img {
  max-width: 100%;
  border-radius: 8px;
}

.comment-section {
  padding: 20px 0;
}

.comment-stats {
  display: flex;
  gap: 40px;
  padding: 20px;
  background: #f9f9f9;
  border-radius: 8px;
  margin-bottom: 20px;
}

.stats-item {
  text-align: center;
}

.stats-label {
  font-size: 14px;
  color: #999;
  display: block;
  margin-bottom: 5px;
}

.stats-value {
  font-size: 24px;
  color: #ff6b6b;
  font-weight: bold;
}

.comment-item {
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  gap: 12px;
}

.user-detail {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.user-name {
  font-size: 14px;
  color: #333;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-content {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  margin-bottom: 12px;
}

.comment-images {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
}

.comment-img {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  cursor: pointer;
}

.admin-reply {
  background: #f0f9eb;
  padding: 12px;
  border-radius: 4px;
  margin-top: 12px;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.reply-time {
  font-size: 12px;
  color: #999;
}

.reply-content {
  font-size: 13px;
  color: #666;
}

.append-list {
  margin-top: 12px;
  padding: 12px;
  background: #fafafa;
  border-radius: 4px;
}

.append-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}

.append-content {
  color: #666;
}

.append-time {
  color: #999;
  font-size: 12px;
}

.address-select-list {
  max-height: 400px;
  overflow-y: auto;
}

.address-select-item {
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.address-select-item:hover {
  border-color: #ff6b6b;
}

.address-select-item.selected {
  border-color: #ff6b6b;
  background: #fff5f5;
}

.address-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.address-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.consignee {
  font-weight: bold;
  color: #333;
}

.phone {
  color: #666;
}

.address-text {
  font-size: 13px;
  color: #666;
}
</style>
