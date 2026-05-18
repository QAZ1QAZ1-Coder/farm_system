<template>
  <div class="goods-detail-page">
    <!-- 店铺封禁提示 -->
    <div v-if="data.shopDisabled" class="shop-disabled-overlay">
      <div class="shop-disabled-card">
        <div class="disabled-icon">⚠</div>
        <h2 class="disabled-title">该店铺已被平台暂停营业</h2>
        <p class="disabled-desc">该店铺因违反平台规定已被暂停营业，暂时无法访问</p>
        <button class="back-home-btn" @click="$router.push('/')">返回首页</button>
      </div>
    </div>

    <!-- 商品下架提示 -->
    <div v-if="data.goodsOffSale" class="shop-disabled-overlay">
      <div class="shop-disabled-card">
        <div class="disabled-icon">📦</div>
        <h2 class="disabled-title">该商品已下架</h2>
        <p class="disabled-desc">该商品已下架，暂时无法购买</p>
        <button class="back-home-btn" @click="$router.push('/')">返回首页</button>
      </div>
    </div>

    <main class="pb-32 px-4 sm:px-6 md:px-8" v-if="goodsInfo && !data.shopDisabled && !data.goodsOffSale">
      <!-- 商品详情页头部 -->
      <div class="flex items-center justify-between mb-8 pt-6 max-w-7xl mx-auto">
      </div>
      
      <div class="max-w-7xl mx-auto">
        <!-- 旗舰店信息栏 -->
        <div class="store-info-bar bg-white rounded-xl shadow-md p-4 mb-8 flex items-center justify-between">
          <div class="flex items-center gap-4 cursor-pointer" @click="goToFlagshipStore">
            <div class="w-12 h-12 rounded-full overflow-hidden border-2 border-primary">
              <img 
                v-if="merchantInfo.logo && merchantInfo.logo !== 'null' && merchantInfo.logo !== 'undefined'"
                :src="getImageUrl(merchantInfo.logo)" 
                alt="店铺Logo" 
                class="w-full h-full object-cover"
                @error="handleImageError"
              />
              <img 
                v-else
                src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" 
                alt="店铺Logo" 
                class="w-full h-full object-cover"
              />
            </div>
            <div>
              <h3 class="font-bold text-lg text-primary">{{ merchantInfo.shopName || '鑫旗舰店' }}</h3>
              <div class="flex items-center gap-4 mt-1 text-sm text-on-surface-variant">
                <span>店铺等级: <span class="text-primary font-semibold">{{ merchantInfo.level ? 'Lv.' + merchantInfo.level : 'Lv.1' }}</span></span>
                <span>已售: <span class="text-primary font-semibold">{{ totalSalesCount }}件</span></span>
              </div>
            </div>
          </div>
          <button 
            class="follow-store-btn px-6 py-2 rounded-full border-2 border-primary text-primary font-bold hover:bg-primary hover:text-white transition-all"
            :class="{ 'bg-primary text-white border-transparent': isFollowing }"
            @click="toggleFollowStore"
          >
            {{ isFollowing ? '已关注' : '关注店铺' }}
          </button>
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-2 gap-12 mb-16">
          <!-- Product Images Section -->
          <section class="space-y-6">
            <div class="relative aspect-square overflow-hidden rounded-xl bg-black group shadow-md" style="width: 75%;">
              <img 
                :alt="goodsInfo.name" 
                class="w-full h-full object-cover transition-transform duration-700 group-hover:scale-105" 
                :src="getImageUrl(currentImage)"
                @error="handleImageError"
              />
              <div class="absolute top-4 left-4">
                <span class="bg-primary text-on-primary px-4 py-1.5 rounded-full text-xs font-bold font-headline tracking-widest uppercase" v-if="goodsInfo.specials">
                  {{ goodsInfo.specials }}
                </span>
              </div>
            </div>
            <div class="flex gap-4 overflow-x-auto pb-2 scrollbar-hide">
              <div 
                v-for="(img, index) in imageList" 
                :key="index"
                class="w-16 h-16 flex-shrink-0 rounded-lg overflow-hidden border-2 cursor-pointer" 
                :class="currentImageIndex === index ? 'border-primary' : 'border-transparent hover:border-outline-variant transition-all'"
                @click="selectImage(index)"
              >
                <img class="w-full h-full object-cover" :src="getImageUrl(img)" :alt="`${goodsInfo.name} ${index + 1}`" @error="handleImageError" />
              </div>
            </div>
          </section>
          
          <!-- Product Details Section -->
          <section class="space-y-12">
            <div class="space-y-6">
              <h1 class="text-3xl md:text-4xl font-headline font-bold text-primary">{{ goodsInfo.name }}</h1>
              <p class="text-on-surface-variant text-sm leading-relaxed">
                {{ goodsInfo.descr || '暂无描述' }}
              </p>
              <p v-if="goodsInfo.specials" class="text-tertiary font-bold text-sm">
                {{ goodsInfo.specials }}
              </p>
            </div>
            
            <!-- Price Section -->
            <div class="flex items-center justify-between p-6 rounded-xl bg-surface-container-low shadow-sm">
              <div class="flex items-baseline gap-4">
                <div>
                  <span class="text-sm font-bold text-error uppercase tracking-tighter block mb-1">秒杀价</span>
                  <div class="flex items-baseline gap-1">
                    <span class="text-error text-xl font-bold">¥</span>
                    <span class="text-error text-4xl font-bold">{{ goodsInfo.price }}</span>
                  </div>
                </div>
                <div class="text-on-surface-variant/60 line-through text-sm">
                  ¥{{ goodsInfo.originalPrice || (goodsInfo.price * 1.5).toFixed(1) }}
                </div>
              </div>
              <!-- Stock & Sold Info -->
              <div class="flex flex-col items-end gap-2 stock-info-section">
                <div class="stock-item">
                  <span class="text-sm font-semibold text-on-surface-variant">库存:</span>
                  <span class="text-lg font-bold text-primary">{{ formatNumber(goodsInfo.store) }}</span>
                </div>
                <div class="sold-item">
                  <span class="text-sm font-semibold text-on-surface-variant">已售:</span>
                  <span class="text-lg font-bold text-error">{{ formatNumber(goodsInfo.sold) }}</span>
                  <span class="text-xs text-on-surface-variant/60 ml-1">件</span>
                </div>
                <div class="ship-fee-item">
                  <span class="text-sm font-semibold text-on-surface-variant">运费:</span>
                  <span class="text-lg font-bold" :class="goodsInfo.shipFee > 0 ? 'text-primary' : 'text-success'">{{ goodsInfo.shipFee > 0 ? '¥' + goodsInfo.shipFee : '免运费' }}</span>
                </div>
                <div v-if="getSalesPercentage() > 0" class="sales-percentage">
                  <span class="text-xs text-on-surface-variant/60">热销度:</span>
                  <span class="text-xs font-bold text-warning">{{ getSalesPercentage() }}%</span>
                </div>
              </div>
            </div>
            
            <!-- Quantity Picker -->
            <div class="space-y-10">
              <label class="text-sm font-bold text-primary">购买数量</label>
              <div class="inline-flex items-center border border-outline-variant rounded-full pt-10">
                <button 
                  class="w-10 h-10 flex items-center justify-center rounded-full hover:bg-surface-container-low transition-all active:scale-90"
                  @click="decreaseQuantity"
                  :disabled="buyNum <= 1"
                  :class="buyNum <= 1 ? 'opacity-50 cursor-not-allowed' : ''"
                  style="display: flex; align-items: center; justify-content: center;"
                >
                  -
                </button>
                <span class="w-16 text-center font-headline font-bold">{{ buyNum }}</span>
                <button 
                  class="w-10 h-10 flex items-center justify-center rounded-full hover:bg-surface-container-low transition-all active:scale-90"
                  @click="increaseQuantity"
                  :disabled="buyNum >= goodsInfo.store"
                  :class="buyNum >= goodsInfo.store ? 'opacity-50 cursor-not-allowed' : ''"
                  style="display: flex; align-items: center; justify-content: center;"
                >
                  +
                </button>
              </div>
            </div>
            
            <!-- Main Actions (Desktop) -->
            <div class="flex flex-row gap-4 pt-10">
              <button
                class="add-to-cart-btn flex-1 py-3 px-4 rounded-full font-headline font-bold text-sm border-2 border-primary text-primary transition-all active:scale-[0.98]"
                @click="addToCart"
                :disabled="!defaultAddress || goodsInfo.store <= 0"
              >
                加入购物车
              </button>
              <button
                class="flex-1 py-3 px-4 rounded-full font-headline font-bold text-sm bg-primary text-on-primary shadow-[0_10px_25px_-5px_rgba(21,66,18,0.3)] hover:shadow-[0_12px_30px_-8px_rgba(21,66,18,0.4)] transition-all active:scale-[0.98]"
                @click="buyNow"
                :disabled="!defaultAddress || goodsInfo.store <= 0"
              >
                立即购买
              </button>
              <button
                class="favorite-btn w-10 h-10 rounded-full flex items-center justify-center border-2 border-primary hover:bg-primary hover:text-white transition-all duration-300"
                :class="{ 'favorite-btn-loading': data.favoriteLoading }"
                @click="toggleFavorite"
                :disabled="data.favoriteLoading"
              >
                <span
                  v-if="data.isFavorited"
                  class="material-symbols-outlined text-red-500 favorite-icon-active"
                  style="font-variation-settings: 'FILL 1'"
                >favorite</span>
                <span
                  v-else
                  class="material-symbols-outlined favorite-icon-inactive"
                >favorite_border</span>
              </button>
            </div>
          </section>
        </div>
        
        <!-- Recent Product Reviews Section -->
        <section class="space-y-8 pt-12 border-t border-outline-variant/20">
          <div class="flex items-center justify-between">
            <h3 class="font-headline font-bold text-lg text-primary flex items-center gap-2">
              <span class="material-symbols-outlined">rate_review</span>
              最新评价
            </h3>
            <button class="text-primary font-bold hover:underline text-sm">查看全部评价</button>
          </div>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div 
              v-for="comment in commentList" 
              :key="comment.id"
              class="p-6 rounded-xl bg-white border border-outline-variant/20 shadow-sm space-y-6 hover:shadow-md transition-shadow"
            >
              <div class="flex items-center justify-between">
                <div class="flex items-center gap-4">
                  <div class="w-12 h-12 rounded-full overflow-hidden flex items-center justify-center">
                    <img 
                      v-if="!comment.isAnonymous && getUserAvatar(comment.userName, comment.avatar, comment.isAnonymous)" 
                      :src="getUserAvatar(comment.userName, comment.avatar, comment.isAnonymous)" 
                      :alt="comment.userName || '用户头像'" 
                      class="w-full h-full object-cover" 
                    />
                    <div 
                      v-else 
                      class="w-full h-full rounded-full flex items-center justify-center text-white font-bold text-lg"
                      :style="{ backgroundColor: getAnonymousAvatar(comment.userName).color, display: 'flex', alignItems: 'center', justifyContent: 'center' }"
                    >
                      {{ getAnonymousAvatar(comment.userName).initial }}
                    </div>
                  </div>
                  <div>
                    <span class="block font-bold text-sm">{{ comment.userName || '匿名用户' }}</span>
                    <span class="block text-xs text-on-surface-variant/60">{{ formatTime(comment.createTime) }}</span>
                  </div>
                </div>
                <div class="flex text-tertiary">
                  <span class="material-symbols-outlined text-xs" style="font-variation-settings: 'FILL 1';" v-for="i in 5" :key="i">star</span>
                </div>
              </div>
              <p class="text-on-surface-variant text-sm leading-relaxed">{{ comment.content }}</p>
            </div>
            <div v-if="commentList.length === 0" class="col-span-2 text-center py-16">
              <span class="material-symbols-outlined text-4xl text-on-surface-variant/40 mb-4">rate_review</span>
              <p class="text-on-surface-variant text-sm">暂无评价</p>
            </div>
          </div>
        </section>
      </div>
    </main>
    
    <!-- Sticky Bottom Action Bar (Mobile/Tablets) -->
    <div class="fixed bottom-0 left-0 w-full bg-white border-t border-outline-variant/20 p-4 z-50 sm:hidden" v-if="goodsInfo">
      <div class="flex gap-3 max-w-screen-xl mx-auto">
        <button 
          class="flex-1 py-3 px-4 rounded-full font-headline font-bold text-sm border-2 border-primary text-primary transition-all active:scale-[0.98]"
          @click="addToCart"
          :disabled="!defaultAddress || goodsInfo.store <= 0"
        >
          加入购物车
        </button>
        <button 
          class="flex-1 py-3 px-4 rounded-full font-headline font-bold text-sm bg-primary text-on-primary shadow-lg transition-all active:scale-[0.98]"
          @click="buyNow"
          :disabled="!defaultAddress || goodsInfo.store <= 0"
        >
          立即购买
        </button>
      </div>
    </div>
    
    <div v-else class="pt-20 pb-32 flex items-center justify-center">
      <div class="text-center">
        <span class="material-symbols-outlined text-6xl text-on-surface-variant/40">error_outline</span>
        <p class="mt-4 text-on-surface-variant">商品不存在</p>
      </div>
    </div>
    
    <!-- Address Dialogs -->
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
          <el-input v-model="addressForm.phone" placeholder="请输入手机号码" />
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
import { getImageUrl, getAvatarUrl } from '@/utils/image'

const route = useRoute()
const router = useRouter()
const addressFormRef = ref()

// 获取当前用户信息
const getUserInfo = () => {
  const userStr = localStorage.getItem('system-user');
  try {
    return userStr ? JSON.parse(userStr) : {};
  } catch (e) {
    console.error('解析用户信息失败:', e);
    return {};
  }
};

const data = reactive({
  goodsId: null,
  goodsInfo: null,
  buyNum: 1,
  imageList: [],
  currentImageIndex: 0,
  commentList: [],
  addressList: [],
  defaultAddress: null,
  addressSelectVisible: false,
  selectedAddressId: null,
  addressDialogVisible: false,
  shopDisabled: false,
  goodsOffSale: false,
  specifications: [],
  selectedSpec: 0,
  isFavorited: false,
  favoriteLoading: false,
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

// 商家信息
const merchantInfo = ref({})
const totalSalesCount = ref(0)
const isFollowing = ref(false)
const userId = ref(null)

const goodsInfo = computed(() => data.goodsInfo)
const imageList = computed(() => data.imageList)
const currentImage = computed(() => imageList.value[data.currentImageIndex] || '')
const defaultAddress = computed(() => data.defaultAddress)
const commentList = computed(() => data.commentList)
const buyNum = computed({
  get: () => data.buyNum,
  set: (val) => { data.buyNum = val }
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

const isFavorited = computed(() => data.isFavorited)
const addressDialogVisible = computed({
  get: () => data.addressDialogVisible,
  set: (val) => { data.addressDialogVisible = val }
})
const addressForm = computed(() => data.addressForm)
const specifications = computed(() => data.specifications)
const selectedSpec = computed({
  get: () => data.selectedSpec,
  set: (val) => { data.selectedSpec = val }
})

// 格式化数字显示
const formatNumber = (num) => {
  if (num === null || num === undefined || isNaN(num)) return '0';
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万';
  } else if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k+';
  }
  return num.toString();
};

// 计算销售百分比（热销度）
const getSalesPercentage = () => {
  if (!goodsInfo.value || !goodsInfo.value.store || !goodsInfo.value.sold) return 0;
  
  const total = goodsInfo.value.store + goodsInfo.value.sold;
  if (total === 0) return 0;
  
  const percentage = Math.round((goodsInfo.value.sold / total) * 100);
  return percentage;
};

const loadGoodsDetail = () => {
  if (!data.goodsId) return
  
  request.get(`/api/goods/selectById/${data.goodsId}`).then(res => {
    console.log('商品详情API响应:', res);
    console.log('response.code:', res.code, 'typeof:', typeof res.code);
    
    // 处理店铺封禁或商品下架
    if (res.code == '403' || res.code == 403) {
      if (res.msg && res.msg.includes('下架')) {
        data.goodsOffSale = true;
      } else {
        data.shopDisabled = true;
      }
      return;
    }
    
    if ((res.code == '200' || res.code == 200) && res.data) {
      // 检查商品状态
      if (res.data.status && res.data.status !== 'ON_SALE') {
        data.goodsOffSale = true;
        return;
      }
      
      data.goodsInfo = res.data
      
      // 确保库存和已售数量有默认值
      if (!data.goodsInfo.store) {
        data.goodsInfo.store = 0;
      }
      if (!data.goodsInfo.sold) {
        data.goodsInfo.sold = 0;
      }
      
      // 构建图片列表，支持多张图片
      data.imageList = []
      if (res.data.img) {
        // 确保显示三张不同的图片：胡萝卜、胡萝卜1、胡萝卜2
        data.imageList.push(res.data.img)
        // 提取基础文件名并生成不同的图片路径
        const imgPath = res.data.img
        const lastDotIndex = imgPath.lastIndexOf('.')
        if (lastDotIndex > 0) {
          const basePath = imgPath.substring(0, lastDotIndex)
          const extension = imgPath.substring(lastDotIndex)
          data.imageList.push(`${basePath}1${extension}`)
          data.imageList.push(`${basePath}2${extension}`)
        } else {
          // 如果没有扩展名，直接添加数字
          data.imageList.push(`${res.data.img}1`)
          data.imageList.push(`${res.data.img}2`)
        }
      }
      
      console.log('商品信息:', {
        id: data.goodsInfo.id,
        name: data.goodsInfo.name,
        store: data.goodsInfo.store,
        sold: data.goodsInfo.sold,
        merchantId: data.goodsInfo.merchantId
      });
      
      // 商品详情加载完成后，加载对应的商家信息
      loadMerchantInfo()
    } else {
      ElMessage.error('商品不存在')
    }
  }).catch(error => {
    console.error('加载商品详情失败:', error);
    ElMessage.error('加载商品信息失败');
  });
}

const loadComments = () => {
  if (!data.goodsId) return
  
  request.get(`/api/comment/selectByGoodsId/${data.goodsId}`).then(res => {
    if (res.code == '200' || res.code == 200) {
      data.commentList = res.data || []
    } else {
      console.error('加载评价失败:', res.msg)
      data.commentList = []
    }
  }).catch(error => {
    console.error('加载评价失败:', error)
    data.commentList = []
  })
}

const loadAddresses = () => {
  const user = getUserInfo();
  if (!user.id) {
    // 未登录时不跳转到登录页面，只在需要使用地址时提示
    data.addressList = []
    data.defaultAddress = null
    return;
  }
  request.get(`/api/address/selectByUserId/${user.id}`).then(res => {
    if (res.code == '200' || res.code == 200) {
      data.addressList = res.data || []
      data.defaultAddress = data.addressList.find(a => a.isDefault) || data.addressList[0] || null
    }
  })
}

const selectImage = (index) => {
  data.currentImageIndex = index
}

const goToFlagshipStore = () => {
  const merchantId = goodsInfo.value?.merchantId
  if (merchantId) {
    window.location.href = `/flagship/${merchantId}`
  } else {
    window.location.href = '/flagship'
  }
}

const loadMerchantInfo = async () => {
  try {
    const merchantId = goodsInfo.value?.merchantId
    
    if (!merchantId) {
      console.warn('商品没有关联的商家ID')
      return
    }
    
    console.log('加载商家信息，merchantId:', merchantId)
    
    const userStr = localStorage.getItem('system-user')
    if (userStr) {
      try {
        const user = JSON.parse(userStr)
        userId.value = user.id
      } catch (e) {
        console.error('解析用户信息失败:', e)
      }
    }
    
    try {
      const response = await request.get(`/api/merchant/info/${merchantId}`)
      
      if ((response.code == '200' || response.code == 200) && response.data) {
        merchantInfo.value = response.data
        
        if (userId.value && merchantInfo.value.id) {
          await checkFollowStatus()
        }
        
        await calculateTotalSales()
        
        console.log('商家信息加载成功:', merchantInfo.value.shopName)
      } else {
        console.error('获取商家信息失败:', response.msg)
      }
    } catch (error) {
      console.error('加载商家信息失败:', error)
      merchantInfo.value = {
        shopName: '默认旗舰店',
        description: '欢迎访问我们的旗舰店',
        logo: '',
        level: 1
      }
    }
  } catch (error) {
    console.error('加载商家信息失败:', error)
  }
}

const checkFollowStatus = async () => {
  try {
    if (!userId.value || !merchantInfo.value.id) {
      isFollowing.value = false
      return
    }
    
    const response = await request.get('/api/merchant/favorite/check', {
      params: {
        merchantId: merchantInfo.value.id
      }
    })
    
    if ((response.code == '200' || response.code == 200)) {
      isFollowing.value = response.data === true || response.data === 'true'
    }
  } catch (error) {
    console.error('检查关注状态失败:', error)
    isFollowing.value = false
  }
}

const calculateTotalSales = async () => {
  try {
    const merchantId = goodsInfo.value?.merchantId
    
    if (!merchantId) {
      console.warn('没有商家ID，无法计算总销量')
      return
    }
    
    const response = await request.get(`/api/goods/byMerchant/${merchantId}`, {
      params: { pageNum: 1, pageSize: 1000 }
    })
    
    if ((response.code == '200' || response.code == 200)) {
      const allGoods = response.data?.list || response.data?.records || response.data || []
      let total = 0
      allGoods.forEach(goods => {
        if (goods.sold && !isNaN(goods.sold)) {
          total += parseInt(goods.sold)
        }
      })
      totalSalesCount.value = total
      console.log('总销量计算完成:', total, '件')
    }
  } catch (error) {
    console.error('计算总销量失败:', error)
  }
}

const toggleFollowStore = async () => {
  if (!userId.value) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    if (isFollowing.value) {
      const response = await request.delete('/api/merchant/favorite/remove', {
        params: {
          merchantId: merchantInfo.value.id
        }
      })
      
      if ((response.code == '200' || response.code == 200)) {
        isFollowing.value = false
        ElMessage.success('取消关注成功')
      } else {
        ElMessage.error(response.msg || '取消关注失败')
      }
    } else {
      const response = await request.post('/api/merchant/favorite/add', {
        userId: userId.value,
        merchantId: merchantInfo.value.id,
        shopName: merchantInfo.value.shopName || '',
        logo: merchantInfo.value.logo || ''
      })
      
      if ((response.code == '200' || response.code == 200)) {
        isFollowing.value = true
        ElMessage.success('关注成功')
      } else {
        ElMessage.error(response.msg || '关注失败')
      }
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败，请重试')
  }
}

const handleImageError = (event) => {
  event.target.src = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
}

const getUserAvatar = (userName, userAvatar, isAnonymous) => {
  if (!isAnonymous && userAvatar) {
    if (userAvatar.startsWith('http')) return userAvatar
    if (userAvatar.startsWith('/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${userAvatar}`
    return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${userAvatar}`
  }
  return ''
}

const getAnonymousAvatar = (userName) => {
  if (!userName) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  // 生成基于用户名的颜色
  const colors = ['#4CAF50', '#2196F3', '#FF9800', '#9C27B0', '#F44336', '#00BCD4', '#FFEB3B', '#795548']
  const hash = userName.split('').reduce((acc, char) => acc + char.charCodeAt(0), 0)
  const color = colors[hash % colors.length]
  const initial = userName.charAt(0).toUpperCase()
  return {
    color,
    initial
  }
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
  const user = getUserInfo();
  if (!user.id) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  
  addressFormRef.value?.validate((valid) => {
    if (!valid) return
    
    request.post('/api/address/add', {
      ...data.addressForm,
      userId: user.id
    }).then(res => {
      if (res.code == '200' || res.code == 200) {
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
  if (!data.goodsInfo) {
    ElMessage.error('没有商品信息')
    return
  }
  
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
    shipFee: data.goodsInfo.shipFee || 0,
    num: data.buyNum,
    total: (data.goodsInfo.price * data.buyNum).toFixed(2),
    merchantId: data.goodsInfo.merchantId,
    addressId: data.defaultAddress.id,
    addressInfo: `${data.defaultAddress.consignee} ${data.defaultAddress.phone} ${data.defaultAddress.province}${data.defaultAddress.city}${data.defaultAddress.district}${data.defaultAddress.detail}`
  }
  
  // 正确传递商品信息到结算页面
  router.push({
    path: '/settle',
    query: {
      goods: encodeURIComponent(JSON.stringify(orderData)),
      total: orderData.total
    }
  })
}

const addToCart = () => {
  const user = getUserInfo();
  if (!user.id) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  
  if (!data.goodsInfo) {
    ElMessage.error('没有商品信息')
    return
  }
  
  if (!data.defaultAddress) {
    ElMessage.warning('请先添加收货地址')
    return
  }
  
  const cartData = {
    userId: user.id,
    goodsId: data.goodsInfo.id,
    num: data.buyNum
  }
  
  request.post('/api/cart/add', cartData).then(res => {
    if (res.code == '200' || res.code == 200) {
      ElMessage.success('已加入购物车')
    } else {
      ElMessage.error(res.msg || '添加失败')
    }
  })
}

const decreaseQuantity = () => {
  if (data.buyNum > 1) {
    data.buyNum--
  }
}

const increaseQuantity = () => {
  if (data.goodsInfo && data.buyNum < data.goodsInfo.store) {
    data.buyNum++
  } else if (!data.goodsInfo) {
    ElMessage.error('没有商品信息')
  }
}

const goToCart = () => {
  router.push('/cart')
}

const loadFavoriteStatus = () => {
  const user = getUserInfo();
  if (!user.id || !data.goodsId) {
    data.isFavorited = false
    return
  }
  
  request.get(`/api/favorite/exists/${data.goodsId}`).then(res => {
    if (res.code == '200' || res.code == 200) {
      data.isFavorited = res.data
    }
  }).catch(error => {
    console.error('加载收藏状态失败:', error)
    data.isFavorited = false
  })
}

const toggleFavorite = () => {
  const user = getUserInfo();

  console.log('=== 收藏功能调试 ===');
  console.log('getUserInfo()返回:', user);
  console.log('用户ID:', user.id);
  console.log('用户Token:', user.token ? '存在' : '不存在');
  if (user.token) {
    console.log('Token值(前20字符):', user.token.substring(0, 20));
  }

  // 强制登录验证
  if (!user.id) {
    ElMessage.warning('请先登录后再收藏商品');
    router.push('/login');
    return;
  }

  if (!data.goodsId) {
    ElMessage.error('没有商品信息');
    return;
  }

  // 防止重复点击
  if (data.favoriteLoading) {
    return;
  }
  data.favoriteLoading = true;

  if (data.isFavorited) {
    request.delete(`/api/favorite/delete/${data.goodsId}`).then(res => {
      data.favoriteLoading = false;
      if (res.code == '200' || res.code == 200) {
        ElMessage.success('已取消收藏');
        data.isFavorited = false;
        console.log('✅ 取消收藏成功，isFavorited:', data.isFavorited);
      } else {
        ElMessage.error(res.msg || '取消收藏失败');
      }
    }).catch(error => {
      data.favoriteLoading = false;
      console.error('取消收藏失败:', error);
      ElMessage.error('取消收藏失败，请检查网络连接');
    })
  } else {
    request.post('/api/favorite/add', { goodsId: data.goodsId }).then(res => {
      data.favoriteLoading = false;
      if (res.code == '200' || res.code == 200) {
        ElMessage.success('已添加到我的收藏');
        data.isFavorited = true;
        console.log('✅ 添加收藏成功，isFavorited:', data.isFavorited);
      } else {
        ElMessage.error(res.msg || '添加收藏失败');
      }
    }).catch(error => {
      data.favoriteLoading = false;
      console.error('添加收藏失败:', error);
      ElMessage.error('添加收藏失败，请检查网络连接');
    })
  }
}

onMounted(() => {
  data.goodsId = route.query.id || route.params.id
  if (data.goodsId) {
    loadGoodsDetail()
    loadComments()
    loadAddresses()
    loadFavoriteStatus()
    loadMerchantInfo()
  }
})
</script>

<style scoped>
/* 店铺封禁提示样式 */
.shop-disabled-overlay {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #faf9f5;
  padding: 40px 20px;
}

.shop-disabled-card {
  text-align: center;
  background: white;
  border-radius: 16px;
  padding: 60px 40px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  max-width: 480px;
  width: 100%;
}

.disabled-icon {
  font-size: 64px;
  margin-bottom: 20px;
  color: #e6a23c;
}

.disabled-title {
  font-size: 22px;
  color: #303133;
  margin-bottom: 12px;
  font-weight: 600;
}

.disabled-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 32px;
  line-height: 1.6;
}

.back-home-btn {
  display: inline-block;
  padding: 12px 40px;
  background: linear-gradient(135deg, #42b883, #35a06e);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.back-home-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(66, 184, 131, 0.4);
}

/* Base Styles */
.goods-detail-page {
  background: #faf9f5;
  min-height: 100vh;
  font-family: 'Manrope', sans-serif;
  color: #1b1c1a;
}

/* Typography */
.font-headline {
  font-family: 'Epilogue', sans-serif;
}

/* Colors */
:deep(.text-primary) {
  color: #154212 !important;
}

:deep(.text-on-primary) {
  color: #ffffff !important;
}

:deep(.text-on-surface-variant) {
  color: #42493e !important;
}

:deep(.text-error) {
  color: #ba1a1a !important;
}

:deep(.text-tertiary) {
  color: #715c00 !important;
}

:deep(.text-warning) {
  color: #f59e0b !important;
}

:deep(.bg-primary) {
  background-color: #154212 !important;
}

:deep(.bg-surface-container-low) {
  background-color: #f4f4f0 !important;
}

:deep(.bg-surface-container-high) {
  background-color: #e9e8e4 !important;
}

:deep(.bg-surface-container-highest) {
  background-color: #e3e2df !important;
}

:deep(.bg-primary-fixed) {
  background-color: #bcf0ae !important;
}

:deep(.border-outline-variant) {
  border-color: #c2c9bb !important;
}

:deep(.border-primary) {
  border-color: #154212 !important;
}

/* Components */
header {
  font-family: 'Epilogue', sans-serif;
}

.material-symbols-outlined {
  font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
}

.inset-shadow-tactile {
  box-shadow: inset 2px 2px 5px rgba(0,0,0,0.05), inset -2px -2px 5px rgba(255,255,255,0.8);
}

.lift-3d {
  box-shadow: 0 10px 20px -5px rgba(21, 66, 18, 0.15);
}

.scrollbar-hide {
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.scrollbar-hide::-webkit-scrollbar {
  display: none;
}

/* Grid Layout */
.grid {
  display: grid;
}

.grid-cols-1 {
  grid-template-columns: repeat(1, minmax(0, 1fr));
}

.lg\:grid-cols-2 {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.md\:grid-cols-2 {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.gap-4 {
  gap: 1rem;
}

.gap-6 {
  gap: 1.5rem;
}

.gap-12 {
  gap: 3rem;
}

.lg\:gap-20 {
  gap: 5rem;
}

/* Spacing */
.mb-4 {
  margin-bottom: 1rem;
}

.mb-10 {
  margin-bottom: 2.5rem;
}

.mb-20 {
  margin-bottom: 5rem;
}

.pt-10 {
  padding-top: 2.5rem;
}

.pt-20 {
  padding-top: 5rem;
}

.pb-32 {
  padding-bottom: 8rem;
}

.p-4 {
  padding: 1rem;
}

.p-6 {
  padding: 1.5rem;
}

.py-3 {
  padding-top: 0.75rem;
  padding-bottom: 0.75rem;
}

.py-4 {
  padding-top: 1rem;
  padding-bottom: 1rem;
}

.py-5 {
  padding-top: 1.25rem;
  padding-bottom: 1.25rem;
}

.px-4 {
  padding-left: 1rem;
  padding-right: 1rem;
}

.px-6 {
  padding-left: 1.5rem;
  padding-right: 1.5rem;
}

.px-8 {
  padding-left: 2rem;
  padding-right: 2rem;
}

/* Flexbox */
.flex {
  display: flex;
}

.flex-col {
  flex-direction: column;
}

.flex-wrap {
  flex-wrap: wrap;
}

.items-center {
  align-items: center;
}

.items-baseline {
  align-items: baseline;
}

.justify-between {
  justify-content: space-between;
}

.flex-1 {
  flex: 1;
}

.flex-shrink-0 {
  flex-shrink: 0;
}

/* Text Styles */
.text-xs {
  font-size: 0.75rem;
}

.text-sm {
  font-size: 0.875rem;
}

.text-lg {
  font-size: 1.125rem;
}

.text-xl {
  font-size: 1.25rem;
}

.text-2xl {
  font-size: 1.5rem;
}

.text-4xl {
  font-size: 2.5rem;
}

.lg\:text-5xl {
  font-size: 3.125rem;
}

.font-bold {
  font-weight: 700;
}

.font-extrabold {
  font-weight: 800;
}

.font-black {
  font-weight: 900;
}

.font-semibold {
  font-weight: 600;
}

.tracking-widest {
  letter-spacing: 0.125em;
}

.tracking-tighter {
  letter-spacing: -0.05em;
}

.uppercase {
  text-transform: uppercase;
}

.text-center {
  text-align: center;
}

.line-through {
  text-decoration: line-through;
}

.decoration-2 {
  text-decoration-thickness: 2px;
}

.leading-relaxed {
  line-height: 1.625;
}

/* Borders */
.border {
  border-width: 1px;
}

.border-2 {
  border-width: 2px;
}

.border-t {
  border-top-width: 1px;
}

.border-transparent {
  border-color: transparent;
}

/* Rounded Corners */
.rounded-lg {
  border-radius: 1rem;
}

.rounded-xl {
  border-radius: 1.5rem;
}

.rounded-full {
  border-radius: 9999px;
}

/* Shadows */
.shadow-sm {
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
}

.shadow-lg {
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
}

/* Transitions */
.transition-all {
  transition-property: all;
  transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1);
  transition-duration: 300ms;
}

/* Hover Effects */
.hover\:bg-white:hover {
  background-color: #ffffff;
}

.hover\:bg-primary:hover {
  background-color: #154212;
}

.hover\:text-white:hover {
  color: #ffffff;
}

.hover\:underline:hover {
  text-decoration: underline;
}

.hover\:-translate-x-1:hover {
  transform: translateX(-0.25rem);
}

.hover\:-translate-y-1:hover {
  transform: translateY(-0.25rem);
}

/* Active States */
.active\:scale-90:active {
  transform: scale(0.9);
}

.active\:scale-95:active {
  transform: scale(0.95);
}

.active\:scale-105:active {
  transform: scale(1.05);
}

.active\:scale-\[0\.98\]:active {
  transform: scale(0.98);
}

/* Display */
.hidden {
  display: none;
}

.block {
  display: block;
}

.inline-flex {
  display: inline-flex;
}

.sm\:flex {
  display: flex;
}

.sm\:hidden {
  display: none;
}

/* Sizing */
.w-full {
  width: 100%;
}

.w-12 {
  width: 3rem;
}

.w-16 {
  width: 4rem;
}

.w-24 {
  width: 6rem;
}

.w-10 {
  width: 2.5rem;
}

.h-full {
  height: 100%;
}

.h-12 {
  height: 3rem;
}

.h-24 {
  height: 6rem;
}

.h-10 {
  height: 2.5rem;
}

.aspect-square {
  aspect-ratio: 1 / 1;
}

/* Positioning */
.fixed {
  position: fixed;
}

.absolute {
  position: absolute;
}

.relative {
  position: relative;
}

.top-0 {
  top: 0;
}

.bottom-0 {
  bottom: 0;
}

.left-0 {
  left: 0;
}

.right-0 {
  right: 0;
}

.top-6 {
  top: 1.5rem;
}

.left-6 {
  left: 1.5rem;
}

/* Z-index */
.z-50 {
  z-index: 50;
}

/* Backdrop */
.backdrop-blur-md {
  backdrop-filter: blur(12px);
}

/* Image Styles */
img {
  max-width: 100%;
  height: auto;
  object-fit: cover;
}

/* Form Elements */
button {
  cursor: pointer;
  font-family: inherit;
  border: none;
  outline: none;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* Custom Classes */
.ring-4 {
  box-shadow: 0 0 0 4px rgba(21, 66, 18, 0.05);
}

.ring-primary\/5 {
  --tw-ring-color: rgba(21, 66, 18, 0.05);
}

.max-w-md {
  max-width: 28rem;
}

.max-w-screen-xl {
  max-width: 1280px;
}

.mx-auto {
  margin-left: auto;
  margin-right: auto;
}

.col-span-2 {
  grid-column: span 2 / span 2;
}

.overflow-x-auto {
  overflow-x: auto;
}

.overflow-hidden {
  overflow: hidden;
}

.object-cover {
  object-fit: cover;
}

/* Address Select Styles */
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
  border-color: #154212;
}

.address-select-item.selected {
  border-color: #154212;
  background: #f4f4f0;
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
  color: #1b1c1a;
}

.phone {
  color: #42493e;
}

.address-text {
  font-size: 13px;
  color: #42493e;
}

/* Stock and Sold Information Styles */
.stock-info-section {
  line-height: 1.6;
}

.stock-item, .sold-item, .ship-fee-item {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.sales-percentage {
  margin-top: 4px;
  opacity: 0.8;
}

/* Responsive */
@media (min-width: 640px) {
  .sm\:flex {
    display: flex;
  }
  .sm\:hidden {
    display: none;
  }
}

@media (min-width: 768px) {
  .md\:grid-cols-2 {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (min-width: 1024px) {
  .lg\:grid-cols-2 {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .lg\:gap-20 {
    gap: 5rem;
  }
  .lg\:text-5xl {
    font-size: 3.125rem;
  }
}

/* 加入购物车按钮 - hover状态修复 */
.add-to-cart-btn {
  color: #154212;
  border-color: #154212;
  background-color: #f0f5f0;
  transition: all 0.3s ease;
}

.add-to-cart-btn:hover {
  background-color: #154212 !important;
  color: #ffffff !important;
  border-color: #154212 !important;
}

.add-to-cart-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.add-to-cart-btn:disabled:hover {
  background-color: transparent !important;
  color: #154212 !important;
}

/* 收藏按钮样式 */
.favorite-btn {
  position: relative;
  cursor: pointer;
  transition: all 0.3s ease;
}

.favorite-btn:hover {
  transform: scale(1.1);
  background-color: rgba(255, 71, 87, 0.1) !important;
}

.favorite-btn-loading {
  opacity: 0.6;
  cursor: not-allowed;
  pointer-events: none;
}

.favorite-icon-active {
  color: #ff4757 !important;
  animation: favoriteHeartbeat 0.6s ease-in-out;
  display: inline-block;
}

.favorite-icon-inactive {
  color: #666;
  transition: color 0.3s ease;
}

.favorite-btn:hover .favorite-icon-inactive {
  color: #ff4757;
}

@keyframes favoriteHeartbeat {
  0% {
    transform: scale(1);
  }
  25% {
    transform: scale(1.3);
  }
  50% {
    transform: scale(0.95);
  }
  75% {
    transform: scale(1.15);
  }
  100% {
    transform: scale(1);
  }
}

/* 关注店铺按钮样式 */
.follow-store-btn {
  transition: all 0.3s ease;
}

.follow-store-btn:hover {
  background-color: #154212 !important;
  color: #ffffff !important;
  border-color: #154212 !important;
}

/* 已关注状态样式 */
.follow-store-btn.bg-primary {
  color: #ffffff !important;
  background-color: #154212 !important;
  border-color: #154212 !important;
}
</style>