<template>
  <div class="flagship-store">
    <!-- 店铺封禁提示 -->
    <div v-if="shopDisabled" class="shop-disabled-overlay">
      <div class="shop-disabled-card">
        <div class="disabled-icon">⚠</div>
        <h2 class="disabled-title">该店铺已被平台暂停营业</h2>
        <p class="disabled-desc">该店铺因违反平台规定已被暂停营业，暂时无法访问</p>
        <button class="back-home-btn" @click="goHome">返回首页</button>
      </div>
    </div>

    <!-- 正常内容 -->
    <template v-else>
    <!-- 1. 品牌展示区域 -->
    <section class="hero-section">
      <div class="hero-background" :style="{ backgroundImage: `url(${merchantInfo.banner || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=beautiful%20farm%20landscape%20with%20green%20fields%20and%20mountains%20in%20background&image_size=landscape_16_9'})` }">
      </div>
      
      <!-- 商家品牌卡片 -->
      <div class="brand-card">
        <div class="brand-info">
          <div class="brand-avatar" @click="goToShop" style="cursor: pointer;">
            <img 
              v-if="merchantInfo.logo && merchantInfo.logo !== 'null' && merchantInfo.logo !== 'undefined'"
              :src="getImageUrl(merchantInfo.logo)" 
              :alt="merchantInfo.shopName" 
              class="avatar-image"
              @error="handleImageError"
            />
            <img 
              v-else 
              src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" 
              :alt="merchantInfo.shopName" 
              class="avatar-image"
            />
          </div>
          <div>
            <div class="brand-name-row">
              <h1 class="brand-name" @click="goToShop" style="cursor: pointer;">{{ merchantInfo.shopName || '未设置店铺名称' }}</h1>
              <span class="verified-badge">
                <span class="material-symbols-outlined">verified</span> 官方旗舰店
              </span>
            </div>
            <p class="brand-description">{{ merchantInfo.description || '暂无店铺描述' }}</p>
            <div class="brand-stats">
              <div><p class="stat-label">综合评分</p><p class="stat-value">{{ merchantInfo.rating || '0.0' }}</p></div>
              <div><p class="stat-label">粉丝人数</p><p class="stat-value">{{ formatNumber(merchantInfo.fansCount || 0) }}</p></div>
              <div><p class="stat-label">累计销量</p><p class="stat-value">{{ formatNumber(totalSalesCount || 0) }}件</p></div>
            </div>
          </div>
          <div class="brand-actions">
            <button class="follow-store-btn" :class="{ active: isFollowing }" @click="toggleFollow">
              <span class="material-symbols-outlined">{{ isFollowing ? 'favorite' : 'favorite_border' }}</span>
              {{ isFollowing ? '已关注' : '关注店铺' }}
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- 2. 分类和商品区域（左右布局） -->
    <div class="products-section">
      <!-- 左侧边栏 -->
      <aside class="sidebar">
        <!-- 分类筛选标题 -->
        <div class="sidebar-header">
          <h3 class="sidebar-title">分类筛选</h3>
        </div>

        <!-- 全部品类 -->
        <button 
          class="category-item" 
          :class="{ active: selectedCategory === null }"
          @click="selectCategory(null)"
        >
          <span class="category-name">全部品类</span>
          <span class="category-count">{{ totalGoodsCount }}</span>
        </button>

        <!-- 分类列表 -->
        <button 
          v-for="category in categories" 
          :key="category.id"
          class="category-item"
          :class="{ active: selectedCategory === category.id }"
          @click="selectCategory(category.id)"
        >
          <span class="category-name">{{ category.name }}</span>
          <span class="category-count">{{ category.productCount || 0 }}</span>
        </button>
      </aside>

      <!-- 右侧内容区 -->
      <main class="main-content">
      <!-- 排序栏 -->
      <div class="sorting-bar">
        <div class="sorting-options">
          <span class="sort-label">排序:</span>
          <button 
            class="sort-button" 
            :class="{ active: sortBy === 'default' }"
            @click="sortBy = 'default'"
            data-type="default"
          >综合</button>
          <button 
            class="sort-button" 
            :class="{ active: sortBy === 'sales' }"
            @click="sortBy = 'sales'"
            data-type="sales"
          >销量</button>
          <button 
            class="sort-button" 
            :class="{ active: sortBy === 'newest' }"
            @click="sortBy = 'newest'"
            data-type="newest"
          >新品</button>
          <button 
            class="sort-button" 
            :class="{ active: sortBy === 'price' }"
            @click="togglePriceSort"
            data-type="price"
          >
            价格
            <span class="material-symbols-outlined" style="font-size: 14px;">
              {{ sortOrder === 'asc' ? 'arrow_upward' : 'arrow_downward' }}
            </span>
          </button>
        </div>
        <div class="product-info">
          <p class="product-count">显示 {{ startIndex }}-{{ endIndex }} 件产品 (共 {{ totalCount }} 件)</p>
        </div>
      </div>

      <!-- 商品网格 -->
      <div class="product-grid">
        <div 
          v-for="product in products" 
          :key="product.id" 
          class="product-card"
          @click="viewProduct(product)"
        >
          <div class="product-img-wrapper">
            <img 
              class="product-img" 
              :src="getImageUrl(product.img)" 
              :alt="product.name"
              @error="handleImageError"
            />
            <!-- 多图片显示 -->
            <div class="product-image-thumbs" v-if="(product.img1 || product.img2)">
              <img 
                v-if="product.img1" 
                class="product-thumb" 
                :src="getImageUrl(product.img1)" 
                :alt="product.name + ' 图片2'"
                @error="handleImageError"
              />
              <img 
                v-if="product.img2" 
                class="product-thumb" 
                :src="getImageUrl(product.img2)" 
                :alt="product.name + ' 图片3'"
                @error="handleImageError"
              />
            </div>
          </div>
          <h3 class="product-name">{{ product.name }}</h3>
          <p class="product-descr" v-if="product.descr">{{ product.descr }}</p>
          <p class="product-specials" v-if="product.specials">{{ product.specials }}</p>
          <div class="product-price-row">
            <span class="product-price">¥{{ product.price }}<span class="price-unit-sm">/{{ product.unit || '斤' }}</span></span>
            <button class="add-cart-btn" @click="(e) => { e.stopPropagation(); addToCart(product); }">
              <span class="material-symbols-outlined">add_shopping_cart</span>
            </button>
          </div>
        </div>
        
        <!-- 空状态 -->
        <div v-if="products.length === 0 && !loading" class="empty-state">
          <span class="material-symbols-outlined empty-icon">inventory_2</span>
          <p class="empty-text">暂无商品数据</p>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="totalPages > 1">
        <button class="page-button" :disabled="currentPage <= 1" @click="changePage(currentPage - 1)">
          <span class="material-symbols-outlined">chevron_left</span>
        </button>
        <button 
          v-for="page in displayPages" 
          :key="page"
          class="page-button"
          :class="{ active: currentPage === page }"
          @click="changePage(page)"
        >{{ page }}</button>
        <button class="page-button" :disabled="currentPage >= totalPages" @click="changePage(currentPage + 1)">
          <span class="material-symbols-outlined">chevron_right</span>
        </button>
      </div>
      </main>
    </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const goHome = () => {
  router.push('/')
}

const loading = ref(false)
const shopDisabled = ref(false)
const merchantInfo = ref({})
const categories = ref([])
const products = ref([])
const selectedCategory = ref(null)
const sortBy = ref('default')
const sortOrder = ref('desc')
const currentPage = ref(1)
const pageSize = ref(12)
const totalCount = ref(0)
const totalGoodsCount = ref(0) // 总商品数（固定）
const isFollowing = ref(false)
const totalSalesCount = ref(0) // 旗舰店的总销量
const userId = ref(null) // 用户ID

const totalPages = computed(() => Math.ceil(totalCount.value / pageSize.value))
const startIndex = computed(() => (currentPage.value - 1) * pageSize.value + 1)
const endIndex = computed(() => Math.min(currentPage.value * pageSize.value, totalCount.value))

const displayPages = computed(() => {
  const pages = []
  const maxShow = 5
  let start = Math.max(1, currentPage.value - Math.floor(maxShow / 2))
  let end = Math.min(totalPages.value, start + maxShow - 1)
  
  if (end - start < maxShow - 1) {
    start = Math.max(1, end - maxShow + 1)
  }
  
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  
  return pages
})

const loadMerchantInfo = async () => {
  try {
    // 获取当前登录的用户信息
    const userStr = localStorage.getItem('system-user')
    if (userStr) {
      try {
        const user = JSON.parse(userStr)
        userId.value = user.id
      } catch (e) {
        console.error('解析用户信息失败:', e)
      }
    }

    // 从路由参数中获取商家ID
    const merchantIdFromRoute = route.params.merchantId
    
    let response
    if (merchantIdFromRoute) {
      // 如果有商家ID参数，使用该ID获取商家信息
      response = await request.get(`/api/merchant/info/${merchantIdFromRoute}`)
      console.log('根据商家ID获取信息API响应:', response)
    } else {
      // 否则获取默认商家信息（兼容旧逻辑）
      console.log('无商家ID参数，使用默认商家信息')
      merchantInfo.value = {
        shopName: '默认旗舰店',
        description: '欢迎访问我们的旗舰店',
        logo: '',
        rating: '0.0',
        fansCount: 0
      }
      return
    }
    
    if ((response.code == '200' || response.code == 200) && response.data) {
      merchantInfo.value = response.data
      console.log('完整的商家信息:', merchantInfo.value)
      
      // 检查是否已关注
      if (userId.value && merchantInfo.value.id) {
        await checkFollowStatus()
      }
    } else if (response.code == '403' || response.code == 403) {
      shopDisabled.value = true
    }
  } catch (error) {
    console.error('加载商家信息失败:', error)
    // 不显示错误信息，使用默认商家信息
    merchantInfo.value = {
      shopName: '默认旗舰店',
      description: '欢迎访问我们的旗舰店',
      logo: '',
      rating: '0.0',
      fansCount: 0
    }
  }
}

// 检查关注状态
const checkFollowStatus = async () => {
  try {
    if (!userId.value || !merchantInfo.value.id) {
      // 未登录或无商家ID时，设置为未关注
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
    // 错误时设置为未关注
    isFollowing.value = false
  }
}

const loadCategories = async () => {
  try {
    const merchantIdFromRoute = route.params.merchantId
    
    let response
    if (merchantIdFromRoute) {
      // 如果有商家ID参数，使用商家分类API
      response = await request.get(`/api/merchant/categories/${merchantIdFromRoute}`)
      console.log('商家分类API响应:', response)
    } else {
      // 否则使用全局分类API（兼容旧逻辑）
      response = await request.get('/api/categories')
      console.log('全局分类API响应:', response)
    }
    
    if ((response.code == '200' || response.code == 200)) {
      categories.value = response.data || []
      console.log('分类数据:', categories.value)
      
      // 加载完分类后，统计每个分类的商品数量
      await loadCategoryGoodsCount()
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    categories.value = []
  }
}

// 加载所有分类的商品数量（基于所有商品，不是当前页）
const loadCategoryGoodsCount = async () => {
  try {
    const merchantIdFromRoute = route.params.merchantId
    if (!merchantIdFromRoute) return
    
    // 获取所有商品（设置一个较大的pageSize）
    const response = await request.get(`/api/goods/byMerchant/${merchantIdFromRoute}`, {
      params: { pageNum: 1, pageSize: 1000 }
    })
    
    if ((response.code == '200' || response.code == 200)) {
      const allGoods = response.data?.list || response.data?.records || response.data || []
      console.log('所有商品数据用于统计分类数量:', allGoods.length)
      
      // 统计每个分类的商品数量
      const categoryCountMap = {}
      // 计算累计销量（基于所有商品的已售数量）
      let totalSales = 0
      
      allGoods.forEach(goods => {
        if (goods.categoryId) {
          categoryCountMap[goods.categoryId] = (categoryCountMap[goods.categoryId] || 0) + 1
        }
        // 累加每个商品的销量（sold字段）
        if (goods.sold && !isNaN(goods.sold)) {
          totalSales += parseInt(goods.sold)
        }
      })
      
      // 更新分类的商品数量
      categories.value.forEach(category => {
        category.productCount = categoryCountMap[category.id] || 0
      })
      
      // 更新总商品数量（固定）
      totalGoodsCount.value = allGoods.length
      
      // 更新总销量（所有商品的累计销量）
      totalSalesCount.value = totalSales
      
      console.log('分类商品数量统计完成:', categoryCountMap)
      console.log('总商品数量:', totalCount.value)
      console.log('累计销量:', totalSales)
    }
  } catch (error) {
    console.error('加载分类商品数量失败:', error)
  }
}

// 计算真实评分
const calculateRealRating = async () => {
  try {
    // 这里可以调用获取评价的API
    // 暂时基于商品销量和店铺信息计算一个合理的评分
    const baseRating = 0
    const salesFactor = merchantInfo.value.totalSales ? Math.min(merchantInfo.value.totalSales / 1000, 5) : 0
    const rating = Math.min(baseRating + salesFactor, 5)
    
    if (merchantInfo.value) {
      merchantInfo.value.rating = rating.toFixed(1)
    }
    
    console.log('计算的真实评分:', rating.toFixed(1))
  } catch (error) {
    console.error('计算评分失败:', error)
  }
}

const loadProducts = async () => {
  try {
    loading.value = true
    
    const merchantIdFromRoute = route.params.merchantId
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }

    if (selectedCategory.value) {
      params.categoryId = selectedCategory.value
    }

    if (sortBy.value !== 'default') {
      // 转换排序参数格式
      if (sortBy.value === 'sales') {
        params.sortBy = 'sales'
      } else if (sortBy.value === 'newest') {
        params.sortBy = 'newest'
      } else if (sortBy.value === 'price') {
        params.sortBy = sortOrder.value === 'asc' ? 'priceAsc' : 'priceDesc'
      }
    }

    console.log('=== 开始加载商品数据 ===')
    console.log('请求参数:', params)
    
    if (!merchantIdFromRoute) {
      console.error('缺少商家ID参数，无法加载商品')
      ElMessage.error('页面参数错误，请从正确的入口访问')
      loading.value = false
      return
    }
    
    const response = await request.get(`/api/goods/byMerchant/${merchantIdFromRoute}`, { params })
    
    console.log('完整响应对象:', response)
    console.log('响应状态码:', response.code)
    console.log('响应消息:', response.msg)
    console.log('响应数据类型:', typeof response.data)
    console.log('响应数据:', JSON.stringify(response.data))
    
    if (response && (response.code == '200' || response.code == 200)) {
      const data = response.data
      console.log('解析后的数据:', data)
      console.log('是否有records属性:', !!data.records)
      console.log('是否为数组:', Array.isArray(data))
      
      let goodsList = []
      let total = 0
      
      if (data) {
        // 支持多种分页数据格式（PageHelper可能返回list或records）
        if (data.list && Array.isArray(data.list)) {
          goodsList = data.list
          total = data.total || goodsList.length
          console.log('✅ 从list字段获取商品，数量:', goodsList.length, ', 总数:', total)
        } else if (data.records && Array.isArray(data.records)) {
          goodsList = data.records
          total = data.total || goodsList.length
          console.log('✅ 从records字段获取商品，数量:', goodsList.length, ', 总数:', total)
        } else if (Array.isArray(data)) {
          goodsList = data
          total = data.length
          console.log('✅ 直接获取数组，数量:', total)
        } else {
          console.log('❌ 无法识别的数据格式')
        }
      }
      
      // 更新商品列表和总数
      products.value = goodsList
      totalCount.value = total
      
      console.log('最终商品列表长度:', products.value.length)
      console.log('最终总商品数:', totalCount.value)
      
    } else {
      console.error('API返回错误或无数据')
      products.value = []
      totalCount.value = 0
      if (response) {
        console.error('错误信息:', response.msg || '未知错误')
      }
    }
  } catch (error) {
    console.error('加载商品异常:', error)
    console.error('错误详情:', error.message)
    console.error('错误堆栈:', error.stack)
    products.value = []
    totalCount.value = 0
  } finally {
    loading.value = false
    console.log('=== 商品加载完成 ===')
  }
}

const selectCategory = (categoryId) => {
  selectedCategory.value = categoryId
  currentPage.value = 1
  loadProducts()
}

const togglePriceSort = () => {
  if (sortBy.value === 'price') {
    sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortBy.value = 'price'
    sortOrder.value = 'asc'
  }
  loadProducts()
}

watch([sortBy, sortOrder], () => {
  loadProducts()
})

const changePage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    loadProducts()
  }
}

const viewProduct = (product) => {
  router.push({ path: '/goodsDetail', query: { id: product.id } })
}

const goToShop = () => {
  if (route.params.merchantId) {
    router.push(`/flagship/${route.params.merchantId}`)
  } else {
    router.push('/flagship')
  }
}

const addToCart = async (product) => {
  if (!userId.value) {
    ElMessage.warning('请先登录')
    return
  }
  
  if (product.status !== 'ON_SALE') {
    ElMessage.warning('商品已下架，无法加入购物车')
    return
  }
  
  try {
    const cartData = {
      goodsId: product.id,
      num: 1,
      userId: userId.value
    }
    
    const response = await request.post('/api/cart/add', cartData)
    
    if (response.code === '200' || response.code === 200) {
      ElMessage.success('已加入购物车')
      console.log('添加到购物车成功:', product)
    } else {
      ElMessage.error(response.msg || '加入购物车失败')
    }
  } catch (error) {
    console.error('加入购物车失败:', error)
    ElMessage.error('加入购物车失败，请重试')
  }
}

const toggleFollow = async () => {
  if (!userId.value) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    if (isFollowing.value) {
      // 取消关注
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
      // 关注店铺
      const response = await request.post('/api/merchant/favorite/add', {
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

const formatNumber = (num) => {
  if (num === null || num === undefined || isNaN(num)) return '0'
  if (num >= 10000) return (num / 10000).toFixed(1) + '万'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k+'
  return num.toString()
}

const getImageUrl = (url) => {
  if (!url || url === 'undefined' || url === 'null') {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }

  const logoStr = String(url).trim()
  const baseUrl = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'

  if (logoStr.startsWith('http://') || logoStr.startsWith('https://')) {
    if (logoStr.includes('/files/') && !logoStr.includes('/api/files/')) {
      return logoStr.replace('/files/', '/api/files/')
    }
    return logoStr
  }

  if (logoStr.startsWith('/api/files/')) {
    return `${baseUrl}${logoStr}`
  }

  if (logoStr.startsWith('/files/')) {
    return `${baseUrl}/api${logoStr}`
  }

  return `${baseUrl}/api/files/preview/${logoStr}`
}

// 判断logo是否有效
const isValidLogo = (url) => {
  if (!url || url === 'undefined' || url === 'null' || url.endsWith('/files/favicon.ico')) {
    return false
  }
  return true
}

const handleImageError = (event) => {
  event.target.src = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
}

onMounted(async () => {
  console.log('=== 页面开始初始化 ===')
  
  try {
    console.log('1. 开始加载商家信息...')
    await loadMerchantInfo()
    console.log('2. 商家信息加载完成')
    
    console.log('3. 开始加载分类数据...')
    await loadCategories()
    console.log('4. 分类数据加载完成')
    
    console.log('5. 计算真实评分...')
    await calculateRealRating()
    console.log('6. 评分计算完成')
    
    console.log('7. 开始加载商品数据...')
    await loadProducts()
    console.log('8. 商品数据加载完成')
    
    console.log('=== 页面初始化完成 ===')
  } catch (error) {
    console.error('页面初始化失败:', error)
  }
})
</script>

<style scoped>
.shop-disabled-overlay {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 70px);
  background-color: #faf9f4;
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

.flagship-store {
  background-color: #faf9f4;
  min-height: calc(100vh - 70px);
  padding-bottom: 40px;
}

/* Hero Section */
.hero-section {
  position: relative;
  width: 100%;
  height: 280px;
  overflow: hidden;
  background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%);
}

.hero-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  filter: brightness(0.7);
  transition: all 0.5s ease;
  z-index: 5;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background-color: rgba(74, 101, 68, 0.15);
  z-index: 10;
}

.hero-background:hover {
  filter: brightness(0.8);
  transform: scale(1.02);
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.brand-card {
  position: absolute;
  bottom: 1rem;
  left: 50px;
  max-width: 900px;
  width: 90%;
  z-index: 20;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  background-color: rgba(250, 249, 244, 0.95);
  backdrop-filter: blur(16px);
  padding: 1.25rem;
  border-radius: 0.625rem;
  box-shadow: 0 15px 20px -5px rgba(0, 0, 0, 0.1), 0 8px 8px -5px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

@media (min-width: 768px) {
  .brand-card {
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }
  
  .hero-section {
    height: 320px;
  }
}

.brand-info {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  flex: 1;
}

.brand-avatar {
  width: 60px;
  height: 60px;
  min-width: 60px;
  background: linear-gradient(135deg, #154212 0%, #2d4a28 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 4px solid white;
  color: white;
  font-weight: 900;
  font-size: 1.5rem;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(21, 66, 18, 0.2);
  overflow: hidden;
}

.brand-avatar:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 16px rgba(21, 66, 18, 0.3);
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 700;
  font-size: 1.25rem;
  transition: all 0.3s ease;
}

.brand-name-row {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.25rem;
  flex-wrap: wrap;
}

.brand-name {
  font-size: 1.375rem;
  font-weight: 800;
  color: #051e05;
  letter-spacing: -0.02em;
}

.verified-badge {
  background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%);
  color: white;
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.35rem 0.85rem;
  border-radius: 9999px;
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.verified-badge .material-symbols-outlined {
  font-size: 0.9rem;
}

.brand-description {
  color: #434840;
  font-weight: 500;
  margin-bottom: 0.5rem;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  max-height: 2.8em;
}

.brand-stats {
  display: flex;
  gap: 1.5rem;
}

.stat-label {
  font-size: 0.7rem;
  color: #73796f;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  font-weight: 700;
}

.stat-value {
  font-size: 1rem;
  font-weight: 700;
  color: #4a6544;
}

.brand-actions {
  display: flex;
  gap: 1rem;
}

.follow-store-btn {
  background: white;
  color: #4a6544;
  border: 2px solid #4a6544;
  padding: 0.6rem 1.25rem;
  border-radius: 0.5rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 0.375rem;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(74, 101, 68, 0.1);
  font-size: 0.875rem;
}

.follow-store-btn:hover {
  background: #4a6544 !important;
  color: white !important;
  border-color: #4a6544 !important;
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(74, 101, 68, 0.3);
}

.follow-store-btn.active {
  background: #4a6544 !important;
  color: white !important;
  border-color: #4a6544 !important;
}

/* Products Section - 左右布局 */
.products-section {
  max-width: 100%;
  margin: 0 auto;
  padding: 1.5rem 1rem;
  display: flex;
  gap: 1.25rem;
}

/* 左侧边栏 */
.sidebar {
  width: 160px;
  min-width: 160px;
  background-color: white;
  border-radius: 0.625rem;
  padding: 1rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  height: fit-content;
  position: sticky;
  top: 70px;
}

.sidebar-header {
  margin-bottom: 0.75rem;
  padding-bottom: 0.625rem;
  border-bottom: 1px solid #e9e8e3;
}

.sidebar-title {
  font-size: 0.8rem;
  font-weight: 700;
  color: #434840;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.sidebar .category-item {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.625rem 0.625rem;
  margin-bottom: 0.3rem;
  border-radius: 0.375rem;
  background-color: transparent;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 0.8125rem;
  text-align: left;
  outline: none;
  -webkit-tap-highlight-color: transparent;
}

.sidebar .category-item:hover {
  background-color: #f4f4ef;
  color: #4a6544;
}

.sidebar .category-item.active {
  background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%) !important;
  color: white !important;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(74, 101, 68, 0.2) !important;
  transition: all 0.2s ease;
}

/* 确保分类按钮没有蓝色背景 */
.sidebar .category-item:active {
  background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%) !important;
  color: white !important;
}

/* 移除自定义按钮的默认点击效果 */
button:not(.el-button) {
  -webkit-tap-highlight-color: transparent;
  outline: none;
  border: none;
  background: none;
  cursor: pointer;
}

.category-name {
  font-weight: 500;
}

.category-count {
  font-size: 0.75rem;
  opacity: 0.7;
  background-color: rgba(255, 255, 255, 0.15);
  padding: 0.125rem 0.5rem;
  border-radius: 9999px;
}

.sidebar .category-item.active .category-count {
  opacity: 1;
  background-color: rgba(255, 255, 255, 0.25);
}

/* 右侧内容区 */
.main-content {
  flex: 1;
  min-width: 0;
}

/* Sorting Bar */
.sorting-bar {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
  gap: 1.5rem;
  background-color: white;
  padding: 0.875rem 1rem;
  border-radius: 0.625rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  width: 100%;
  min-width: 600px;
  position: sticky;
  top: 70px;
  z-index: 10;
}

@media (max-width: 768px) {
  .sorting-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
}

.sorting-options {
  display: flex;
  align-items: center;
  gap: 1.75rem;
  font-size: 0.875rem;
  overflow-x: auto;
  padding-bottom: 0.5rem;
  scrollbar-width: none;
  width: 100%;
}

.sorting-options::-webkit-scrollbar {
  display: none;
}

.sort-label {
  color: #c3c8bd;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  font-size: 0.7rem;
  white-space: nowrap;
}

.sort-button {
  background: transparent;
  border: none;
  cursor: pointer;
  font-weight: 500;
  white-space: nowrap;
  color: #000000;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 0.25rem;
  padding: 0.5rem 0.75rem;
  border-radius: 0.5rem;
  outline: none;
}

.sort-button:hover {
  color: #4a6544;
  background-color: rgba(74, 101, 68, 0.05);
}

.sort-button.active {
  font-weight: 700;
  background-color: rgba(74, 101, 68, 0.1);
}

/* 综合和销量按钮为绿色 */
.sort-button[data-type="default"].active,
.sort-button[data-type="sales"].active {
  background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%) !important;
  color: white !important;
  box-shadow: 0 2px 8px rgba(74, 101, 68, 0.2) !important;
}

/* 新品和价格按钮激活状态 */
.sort-button[data-type="newest"].active,
.sort-button[data-type="price"].active {
  background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%) !important;
  color: white !important;
  box-shadow: 0 2px 8px rgba(74, 101, 68, 0.2) !important;
}

.product-info {
  display: flex;
  align-items: center;
}

.product-count {
  font-size: 0.8rem;
  color: #434840;
}

/* Product Grid */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 1rem;
  min-height: 300px;
  width: 100%;
}

.product-card {
  background-color: var(--surface-container-lowest);
  border-radius: 1.5rem 1rem 1.5rem 0.875rem;
  padding: 0.75rem;
  box-shadow: 0 6px 16px -2px rgba(27, 28, 26, 0.06);
  transition: transform 0.3s;
  border: 1px solid rgba(194, 201, 187, 0.1);
  cursor: pointer;
}

.product-card:hover {
  transform: translateY(-4px);
}

.product-img-wrapper {
  height: 10rem;
  border-radius: 1rem 1.5rem 0.75rem 1.5rem;
  overflow: hidden;
  margin-bottom: 0.625rem;
  position: relative;
}

.product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:hover .product-img {
  transform: scale(1.1);
}

/* 多图片显示 */
.product-image-thumbs {
  position: absolute;
  bottom: 0.5rem;
  right: 0.5rem;
  display: flex;
  gap: 0.25rem;
  z-index: 10;
}

.product-thumb {
  width: 32px;
  height: 32px;
  object-fit: cover;
  border-radius: 0.25rem;
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);
  transition: transform 0.3s ease;
}

.product-thumb:hover {
  transform: scale(1.1);
}

.product-badge {
  font-size: 0.7rem;
  font-weight: bold;
  color: var(--tertiary);
}

.product-name {
  font-size: 1rem;
  font-weight: bold;
  margin-top: 0.125rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-descr {
  font-size: 0.75rem;
  color: #666;
  margin-bottom: 0.125rem;
  line-height: 1.3;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-specials {
  font-size: 0.75rem;
  color: #4a6544;
  font-weight: 500;
  margin-bottom: 0.125rem;
}

.product-price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.625rem;
}

.product-price {
  font-size: 1.25rem;
  font-weight: 900;
  color: var(--primary);
}

.price-unit-sm {
  font-size: 0.75rem;
  font-weight: 500;
  color: var(--on-surface-variant);
}

.product-card .add-cart-btn {
  width: 36px !important;
  height: 36px !important;
  border-radius: 50% !important;
  background-color: #4a6544 !important;
  color: white !important;
  border: none !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  cursor: pointer !important;
  z-index: 10 !important;
}

/* Empty State */
.empty-state {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
  text-align: center;
}

.empty-icon {
  font-size: 5rem;
  color: #c3c8bd;
  margin-bottom: 1rem;
}

.empty-text {
  font-size: 1.125rem;
  color: #73796f;
  margin-bottom: 1.5rem;
}

/* Pagination */
.pagination {
  margin-top: 3.5rem;
  display: flex;
  justify-content: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.page-button {
  width: 42px;
  height: 42px;
  border-radius: 0.5rem;
  background-color: #f4f4ef;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #1a1c19;
  border: 1px solid transparent;
  cursor: pointer;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  font-weight: 500;
}

.page-button:hover:not(:disabled) {
  background-color: #4a6544;
  color: white;
  border-color: #4a6544;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(74, 101, 68, 0.2);
}

.page-button.active {
  background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%);
  color: white;
  font-weight: 700;
  box-shadow: 0 4px 12px rgba(74, 101, 68, 0.3);
}

.page-button:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

/* Responsive Design */
@media (max-width: 1024px) {
  .flagship-store {
  }
  
  .products-section {
    flex-direction: column;
    padding: 1.5rem 1rem;
  }
  
  .sidebar {
    width: 100%;
    min-width: auto;
    position: static;
    display: flex;
    flex-wrap: wrap;
    gap: 0.5rem;
    padding: 1rem;
  }
  
  .sidebar-header {
    width: 100%;
    border-bottom: none;
    margin-bottom: 0.5rem;
  }
  
  .sidebar .category-item {
    flex: 0 0 auto;
    min-width: 100px;
    font-size: 0.8rem;
    padding: 0.5rem 0.75rem;
  }

  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
    gap: 1.5rem;
  }
  
  .brand-stats {
    gap: 1.25rem;
  }
  
  .stat-value {
    font-size: 1rem;
  }
}

@media (max-width: 768px) {
  .brand-card {
    padding: 1.25rem;
  }
  
  .brand-info {
    flex-direction: column;
    text-align: center;
    gap: 1rem;
  }
  
  .brand-name {
    font-size: 1.375rem;
  }
  
  .brand-stats {
    justify-content: center;
  }
  
  .brand-actions {
    width: 100%;
    justify-content: center;
  }
  
  .products-section {
    padding: 1.25rem 0.875rem;
  }
  
  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
    gap: 1.25rem;
  }
  
  .sorting-options {
    gap: 1rem;
  }

  .sorting-bar {
    background-color: transparent;
    box-shadow: none;
    padding: 0;
  }
  
  .sidebar {
    position: static;
  }
}
</style>