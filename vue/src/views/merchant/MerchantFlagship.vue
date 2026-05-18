<template>
  <div class="merchant-page">
    <div class="page-container">
    <div class="flagship-store">
    <!-- 1. 品牌展示区域 -->
    <section class="hero-section">
      <div class="hero-background" :style="{ backgroundImage: `url(${merchantInfo.banner || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=beautiful%20farm%20landscape%20with%20green%20fields%20and%20mountains%20in%20background&image_size=landscape_16_9'})` }">
        <!-- 背景图操作覆盖层 -->
        <div class="bg-overlay-buttons">
          <button class="bg-overlay-button" @click="viewBackground">
            <span class="material-symbols-outlined">visibility</span>
          </button>
          <button class="bg-overlay-button edit-btn" @click="editBackground">
            <span class="material-symbols-outlined">edit</span>
          </button>
        </div>
      </div>
      
      <!-- 商家品牌卡片 -->
      <div class="brand-card">
        <div class="brand-info">
          <div class="brand-avatar" @click="editBrandInfo">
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
              <h1 class="brand-name">{{ merchantInfo.shopName || '未设置店铺名称' }}</h1>
              <span class="verified-badge">
                <span class="material-symbols-outlined">verified</span> 官方旗舰店
              </span>
            </div>
            <p class="brand-description">{{ merchantInfo.description || '暂无店铺描述' }}</p>
            <div class="brand-stats">
              <div><p class="stat-label">综合评分</p><p class="stat-value">{{ merchantInfo.rating || '0.0' }}</p></div>
              <div><p class="stat-label">粉丝人数</p><p class="stat-value">{{ formatNumber(merchantInfo.fansCount || 0) }}</p></div>
              <div><p class="stat-label">累计销量</p><p class="stat-value">{{ formatNumber(merchantInfo.totalSales || 0) }}</p></div>
            </div>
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
          <p class="product-count">共 {{ products.length }} 件产品</p>
        </div>
      </div>

      <!-- 商品网格 -->
      <div class="product-grid">
        <div 
          v-for="product in products" 
          :key="product.id" 
          class="product-card"
          @click="editProduct(product)"
        >
          <div class="product-img-wrapper">
            <img 
              class="product-img" 
              :data-src="getImageUrl(product.img)" 
              :alt="product.name"
              @error="handleImageError"
            />
            <span v-if="product.status === 'ON_SALE'" class="product-badge organic">在售</span>
            <span v-else-if="product.status === 'OFF_SALE'" class="product-badge hot">已下架</span>
            <!-- 多图片显示 -->
            <div class="product-image-thumbs" v-if="(product.img1 || product.img2)">
              <img 
                v-if="product.img1" 
                class="product-thumb" 
                :data-src="getImageUrl(product.img1)" 
                :alt="product.name + ' 图片2'"
                @error="handleImageError"
              />
              <img 
                v-if="product.img2" 
                class="product-thumb" 
                :data-src="getImageUrl(product.img2)" 
                :alt="product.name + ' 图片3'"
                @error="handleImageError"
              />
            </div>
          </div>
          <h3 class="product-name">{{ product.name }}</h3>
          <p class="product-descr" v-if="product.descr">{{ product.descr }}</p>
          <p class="product-specials" v-if="product.specials">{{ product.specials }}</p>
          <div class="product-price-row">
            <span class="product-price">¥{{ product.price?.toFixed(2) || '0.00' }}<span class="price-unit-sm">/{{ product.unit || '斤' }}</span></span>
            <button class="add-cart-btn" :data-status="product.status" @click="(e) => { e.stopPropagation(); toggleProductStatus(product); }">
              <span class="material-symbols-outlined">{{ product.status === 'ON_SALE' ? 'remove_shopping_cart' : 'add_shopping_cart' }}</span>
            </button>
          </div>
        </div>
        
        <!-- 空状态 -->
        <div v-if="products.length === 0 && !loading" class="empty-state">
          <span class="material-symbols-outlined empty-icon">inventory_2</span>
          <p class="empty-text">暂无商品数据</p>
          <el-button type="primary" @click="goToAddProduct">添加商品</el-button>
        </div>
      </div>


      </main>
    </div>

    <!-- 编辑品牌信息对话框 -->
    <el-dialog v-model="showBrandDialog" title="编辑品牌信息" width="600px">
      <el-form :model="brandForm" label-width="100px">
        <el-form-item label="店铺名称">
          <el-input v-model="brandForm.shopName" placeholder="请输入店铺名称" />
        </el-form-item>
        <el-form-item label="店铺描述">
          <el-input v-model="brandForm.description" type="textarea" :rows="3" placeholder="请输入店铺描述" />
        </el-form-item>
        <el-form-item label="店铺Logo">
          <el-upload
            class="avatar-uploader"
            :http-request="uploadFile"
            :show-file-list="false"
            :on-success="handleLogoSuccess"
            :before-upload="beforeUpload"
          >
            <img v-if="brandForm.logo" :src="getImageUrl(brandForm.logo)" class="logo-preview" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="背景图片">
          <el-upload
            class="banner-uploader"
            :http-request="uploadFile"
            :show-file-list="false"
            :on-success="handleBannerSuccess"
            :before-upload="beforeUpload"
          >
            <img v-if="brandForm.banner" :src="getImageUrl(brandForm.banner)" class="banner-preview" />
            <el-icon v-else class="banner-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBrandDialog = false">取消</el-button>
        <el-button type="primary" @click="saveBrandInfo">保存</el-button>
      </template>
    </el-dialog>

    <!-- 编辑商品对话框 -->
    <el-dialog v-model="showProductDialog" title="编辑商品" width="700px">
      <el-form :model="productForm" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="productForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品价格">
          <el-input-number v-model="productForm.price" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="商品库存">
          <el-input-number v-model="productForm.store" :min="0" />
        </el-form-item>
        <el-form-item label="商品单位">
          <el-input v-model="productForm.unit" placeholder="如：kg、个、件等" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="productForm.descr" placeholder="请输入商品简介" />
        </el-form-item>
        <el-form-item label="特色">
          <el-input v-model="productForm.specials" placeholder="请输入商品特色" />
        </el-form-item>
        <el-form-item label="商品状态">
          <el-select v-model="productForm.status">
            <el-option label="在售" :value="'ON_SALE'"></el-option>
            <el-option label="下架" :value="'OFF_SALE'"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品图片">
          <el-upload
            :http-request="uploadFile"
            list-type="picture-card"
            :file-list="productImageList"
            :on-success="handleProductImageSuccess"
            :before-upload="beforeUpload"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showProductDialog = false">取消</el-button>
        <el-button type="primary" style="background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%); border: none;" @click="saveProduct">保存</el-button>
      </template>
    </el-dialog>
    </div>
  </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)
const merchantInfo = ref({})
const categories = ref([])
const products = ref([])
const selectedCategory = ref(null)
const sortBy = ref('default')
const sortOrder = ref('desc')
const totalGoodsCount = ref(0) // 总商品数（固定）
const showBrandDialog = ref(false)
const showProductDialog = ref(false)

const brandForm = ref({
  shopName: '',
  description: '',
  logo: '',
  banner: ''
})

const productForm = ref({
  id: null,
  name: '',
  price: 0,
  store: 0,
  unit: '',
  origin: '',
  descr: '',
  status: 1,
  img: '',
  img1: '',
  img2: ''
})

const productImageList = ref([])



const getMerchantInfo = () => {
  const merchantStr = localStorage.getItem('system-merchant')
  if (merchantStr) {
    try {
      return JSON.parse(merchantStr)
    } catch (e) {
      console.error('解析商家信息失败:', e)
      return {}
    }
  }
  return {}
}

const loadMerchantInfo = async () => {
  try {
    const merchant = getMerchantInfo()
    if (!merchant.id) {
      ElMessage.warning('未登录或商家ID不存在')
      return
    }

    // 先从localStorage中初始化基本信息，确保页面有数据显示
    merchantInfo.value = {
      ...merchant,
      role: 'MERCHANT'
    }
    
    console.log('初始商家信息（来自localStorage）:', merchantInfo.value)

    const response = await request.get('/api/merchant/info')
    console.log('商家信息API响应:', response)
    console.log('响应类型:', typeof response)
    console.log('响应code:', response.code)
    console.log('响应data:', response.data)
    
    // 兼容多种响应格式
    const isSuccess = (response.code == '200' || response.code == 200 || response.code === '200')
    
    if (isSuccess && response.data) {
      // 添加role字段，确保路由守卫通过，同时保留token
      const merchantData = {
        ...merchant, // 保留原始merchant中的token
        ...response.data,
        role: 'MERCHANT'
      }
      
      merchantInfo.value = merchantData
      
      // 更新本地存储
      localStorage.setItem('system-merchant', JSON.stringify(merchantData))
      
      console.log('完整的商家信息:', merchantInfo.value)
      console.log('商家信息Logo:', response.data.logo)
      console.log('商家信息Banner:', response.data.banner)
      console.log('商家信息ShopName:', response.data.shopName)
      
      brandForm.value = {
        shopName: response.data.shopName || merchant.shopName || '',
        description: response.data.description || merchant.description || '',
        logo: response.data.logo || merchant.logo || '',
        banner: response.data.banner || merchant.banner || ''
      }
      
      console.log('品牌表单数据:', brandForm.value)
    } else {
      console.warn('API返回非成功状态或无数据，使用localStorage中的信息')
      // 使用localStorage中的数据作为备选
      brandForm.value = {
        shopName: merchant.shopName || '',
        description: merchant.description || '',
        logo: merchant.logo || '',
        banner: merchant.banner || ''
      }
    }
  } catch (error) {
    console.error('加载商家信息失败:', error)
    // 出错时使用localStorage中的数据
    const merchant = getMerchantInfo()
    if (merchant.id) {
      merchantInfo.value = {
        ...merchant,
        role: 'MERCHANT'
      }
      brandForm.value = {
        shopName: merchant.shopName || '',
        description: merchant.description || '',
        logo: merchant.logo || '',
        banner: merchant.banner || ''
      }
      console.log('出错后使用本地数据:', merchantInfo.value)
    }
  }
}

const loadCategories = async () => {
  try {
    const response = await request.get('/api/merchant/category/selectAll')
    console.log('分类API响应:', response)
    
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

// 检查商家是否有效登录（有有效的token）
const isMerchantLoggedIn = () => {
  const merchantData = JSON.parse(localStorage.getItem('system-merchant') || '{}')
  return !!(merchantData.id && merchantData.token && merchantData.token.length > 10)
}

// 加载所有分类的商品数量（基于所有商品，不是当前页）
const loadCategoryGoodsCount = async () => {
  try {
    const response = await request.get('/api/merchant/goods/selectByMerchant', {
      params: { pageNum: 1, pageSize: 1000 }
    })
    
    if ((response.code == '200' || response.code == 200)) {
      const allGoods = response.data?.list || response.data?.records || response.data || []
      console.log('所有商品数据用于统计分类数量:', allGoods.length)
      
      // 统计每个分类的商品数量
      const categoryCountMap = {}
      // 计算累计销量
      let totalSales = 0
      
      allGoods.forEach(goods => {
        if (goods.categoryId && goods.status === 'ON_SALE') {
          categoryCountMap[goods.categoryId] = (categoryCountMap[goods.categoryId] || 0) + 1
        }
        // 累加销量（只统计上架商品的销量）
        if (goods.sold && goods.status === 'ON_SALE') {
          totalSales += goods.sold
        }
      })
      
      // 更新分类的商品数量
      categories.value.forEach(category => {
        category.productCount = categoryCountMap[category.id] || 0
      })
      
      // 更新总商品数量（固定）
      totalGoodsCount.value = allGoods.length
      
      // 更新累计销量
      if (merchantInfo.value) {
        merchantInfo.value.totalSales = totalSales
      }
      
      console.log('分类商品数量统计完成:', categoryCountMap)
      console.log('总商品数量:', totalGoodsCount.value)
      console.log('累计销量:', totalSales)
    }
  } catch (error) {
    console.error('加载分类商品数量失败:', error)
    
    // 检查是否是认证错误（401）
    if (error.response && error.response.status === 401) {
      console.warn('商家未登录或登录已过期，无法加载分类商品数量')
      // 不显示错误提示，继续执行
    }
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
    
    const params = {
      pageNum: 1,
      pageSize: 1000 // 设置一个较大的值，确保加载所有商品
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
    
    const response = await request.get('/api/merchant/goods/selectByMerchant', { params })
    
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
      
      if (data) {
        // 支持多种分页数据格式（PageHelper可能返回list或records）
        if (data.list && Array.isArray(data.list)) {
          goodsList = data.list
          console.log('✅ 从list字段获取商品，数量:', goodsList.length)
        } else if (data.records && Array.isArray(data.records)) {
          goodsList = data.records
          console.log('✅ 从records字段获取商品，数量:', goodsList.length)
        } else if (Array.isArray(data)) {
          goodsList = data
          console.log('✅ 直接获取数组，数量:', goodsList.length)
        } else {
          console.log('❌ 无法识别的数据格式')
        }
      }
      
      // 过滤掉无效的商品（价格为0或没有图片的商品）以及非上架商品
      const validGoods = goodsList.filter(good => {
        return good.price && good.price > 0 && good.img && good.status === 'ON_SALE'
      })
      
      // 更新商品列表
      products.value = validGoods
      
      console.log('最终商品列表长度:', products.value.length)
      
    } else {
      console.error('API返回错误或无数据')
      products.value = []
      if (response) {
        console.error('错误信息:', response.msg || '未知错误')
      }
    }
  } catch (error) {
    console.error('加载商品异常:', error)
    console.error('错误详情:', error.message)
    console.error('错误堆栈:', error.stack)
    
    // 检查是否是认证错误（401）
    if (error.response && error.response.status === 401) {
      console.warn('商家未登录或登录已过期')
      products.value = []
      // 不显示错误提示，让页面正常显示（只是没有商品数据）
    } else {
      // 其他错误
      products.value = []
    }
  } finally {
    loading.value = false
    console.log('=== 商品加载完成 ===')
    // 商品加载完成后设置图片懒加载
    setTimeout(setupLazyLoading, 100)
  }
}

const selectCategory = (categoryId) => {
  selectedCategory.value = categoryId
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

const editBrandInfo = () => {
  brandForm.value = {
    shopName: merchantInfo.value.shopName || '',
    description: merchantInfo.value.description || '',
    logo: merchantInfo.value.logo || '',
    banner: merchantInfo.value.banner || ''
  }
  showBrandDialog.value = true
}

// 查看背景图
const viewBackground = () => {
  if (merchantInfo.value.banner) {
    window.open(merchantInfo.value.banner, '_blank')
  } else {
    ElMessage.info('暂无背景图')
  }
}

// 编辑背景图
const editBackground = () => {
  brandForm.value = {
    shopName: merchantInfo.value.shopName || '',
    description: merchantInfo.value.description || '',
    logo: merchantInfo.value.logo || '',
    banner: merchantInfo.value.banner || ''
  }
  showBrandDialog.value = true
}

const saveBrandInfo = async () => {
  try {
    const merchant = getMerchantInfo()
    const updateData = {
      ...brandForm.value,
      id: merchant.id
    }

    const response = await request.put('/api/merchant/info', updateData)
    console.log('更新商家信息API响应:', response)
    
    if ((response.code == '200' || response.code == 200)) {
      ElMessage.success('品牌信息保存成功')
      showBrandDialog.value = false
      
      localStorage.setItem('system-merchant', JSON.stringify({
        ...merchant, // 保留原始merchant中的token
        ...updateData,
        role: 'MERCHANT'
      }))
      
      loadMerchantInfo()
    } else {
      ElMessage.error(response.msg || '保存失败')
    }
  } catch (error) {
    console.error('保存品牌信息失败:', error)
    ElMessage.error('保存品牌信息失败')
  }
}

const viewProduct = (product) => {
  window.open(`/goods?id=${product.id}`, '_blank')
}

const editProduct = (product) => {
  productForm.value = {
    id: product.id,
    name: product.name || '',
    price: product.price || 0,
    store: product.store || 0,
    unit: product.unit || '',
    descr: product.descr || '',
    specials: product.specials || '',
    status: product.status || 'ON_SALE',
    img: product.img || '',
    img1: product.img1 || '',
    img2: product.img2 || ''
  }
  
  productImageList.value = []
  if (product.img) {
    productImageList.value.push({
      name: '商品图片1',
      url: getImageUrl(product.img)
    })
  }
  if (product.img1) {
    productImageList.value.push({
      name: '商品图片2',
      url: getImageUrl(product.img1)
    })
  }
  if (product.img2) {
    productImageList.value.push({
      name: '商品图片3',
      url: getImageUrl(product.img2)
    })
  }
  
  showProductDialog.value = true
}

const saveProduct = async () => {
  try {
    const response = await request.put('/api/merchant/goods/update', productForm.value)
    console.log('更新商品API响应:', response)
    
    if ((response.code == '200' || response.code == 200)) {
      ElMessage.success('商品保存成功')
      showProductDialog.value = false
      loadProducts()
    } else {
      ElMessage.error(response.msg || '保存失败')
    }
  } catch (error) {
    console.error('保存商品失败:', error)
    ElMessage.error('保存商品失败')
  }
}

const toggleProductStatus = async (product) => {
  try {
    const newStatus = product.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE'
    const statusText = newStatus === 'ON_SALE' ? '上架' : '下架'
    
    await ElMessageBox.confirm(
      `确定要${statusText}该商品吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await request.put('/api/merchant/goods/update', {
      id: product.id,
      status: newStatus
    })
    
    if ((response.code == '200' || response.code == 200)) {
      ElMessage.success(`商品${statusText}成功`)
      product.status = newStatus
    } else {
      ElMessage.error(response.msg || `${statusText}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${statusText}操作失败:`, error)
      ElMessage.error(`操作失败`)
    }
  }
}

const goToAddProduct = () => {
  router.push('/merchant/goods?action=add')
}

const handleLogoSuccess = (response) => {
  // 处理响应数据，确保格式正确
  const res = response.data || response
  if (res.code == '200' || res.code == 200) {
    brandForm.value.logo = res.data
    ElMessage.success('Logo上传成功')
  }
}

const handleBannerSuccess = (response) => {
  // 处理响应数据，确保格式正确
  const res = response.data || response
  if (res.code == '200' || res.code == 200) {
    brandForm.value.banner = res.data
    ElMessage.success('背景图上传成功')
  }
}

const handleProductImageSuccess = (response) => {
  // 处理响应数据，确保格式正确
  const res = response.data || response
  if (res.code == '200' || res.code == 200) {
    // 根据当前已有的图片数量，将新上传的图片存储到对应的字段中
    if (!productForm.value.img) {
      productForm.value.img = res.data
    } else if (!productForm.value.img1) {
      productForm.value.img1 = res.data
    } else if (!productForm.value.img2) {
      productForm.value.img2 = res.data
    } else {
      // 最多支持3张图片
      ElMessage.warning('最多支持上传3张图片')
      return
    }
    ElMessage.success('图片上传成功')
  }
}

// 自定义上传方法，使用request实例
const uploadFile = async (options) => {
  const { file, onSuccess, onError } = options
  try {
    const formData = new FormData()
    formData.append('file', file)
    
    const response = await request.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    onSuccess(response)
  } catch (error) {
    onError(error)
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('上传图片大小不能超过 10MB!')
    return false
  }

  ElMessage.success('图片上传中，系统将自动优化...')
  return true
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

  const BASE_URL = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'
  const logoStr = String(url).trim()

  // 处理完整URL
  if (logoStr.startsWith('http://') || logoStr.startsWith('https://')) {
    if (logoStr.includes('/api/files/')) {
      const filePath = logoStr.substring(logoStr.indexOf('/api/files/'))
      return BASE_URL + filePath
    }
    if (logoStr.includes('/files/')) {
      let filePath = logoStr.substring(logoStr.indexOf('/files/'))
      if (!filePath.startsWith('/api/')) {
        filePath = '/api' + filePath
      }
      return BASE_URL + filePath
    }
    return logoStr
  }

  // 处理相对路径 - 优先检测 /api/files/preview/
  if (logoStr.startsWith('/api/files/preview/')) return BASE_URL + logoStr
  if (logoStr.startsWith('/api/files/')) return BASE_URL + logoStr
  if (logoStr.startsWith('/files/')) return BASE_URL + '/api' + logoStr

  // 默认添加预览路径
  return BASE_URL + '/api/files/preview/' + logoStr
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

// 图片懒加载
const setupLazyLoading = () => {
  const imageObserver = new IntersectionObserver((entries, observer) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const img = entry.target
        const src = img.dataset.src
        if (src) {
          img.src = src
          img.removeAttribute('data-src')
        }
        observer.unobserve(img)
      }
    })
  })

  // 观察所有带有data-src属性的图片
  const lazyImages = document.querySelectorAll('img[data-src]')
  lazyImages.forEach(img => {
    imageObserver.observe(img)
  })
}

const getCategoryIcon = (name) => {
  const iconMap = {
    '蔬菜': 'eco',
    '水果': 'nutrition',
    '粮食': 'grass',
    '蜂蜜': 'hive',
    '干货': 'forest',
    '肉类': 'set_meal',
    '蛋类': 'egg',
    '乳制品': 'water_drop'
  }
  return iconMap[name] || 'category'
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
.merchant-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl);
}

.page-container {
  max-width: var(--content-max-width);
  margin: 0 auto;
}

.flagship-store {
  background: var(--bg-page);
  min-height: calc(100vh - 70px);
  padding-bottom: 40px;
}

/* Hero Section */
.hero-section {
  position: relative;
  width: 100%;
  height: 400px;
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

/* 背景图操作覆盖层 */
.hero-background .hero-overlay {
  position: relative;
}

.hero-background:hover {
  filter: brightness(0.8);
  transform: scale(1.02);
}

.hero-background:hover .bg-overlay-buttons {
  opacity: 1;
}

.bg-overlay-buttons {
  position: absolute;
  top: 2rem;
  right: 2rem;
  display: flex;
  gap: 1rem;
  opacity: 0;
  transition: all 0.3s ease;
  z-index: 25;
}

.bg-overlay-button {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.9);
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #4a6544;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.bg-overlay-button:hover {
  background-color: white;
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

.bg-overlay-button.edit-btn {
  background-color: rgba(74, 101, 68, 0.9);
  color: white;
}

.bg-overlay-button.edit-btn:hover {
  background-color: #4a6544;
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.brand-card {
  position: absolute;
  bottom: 2rem;
  left: 50%;
  transform: translateX(-50%);
  max-width: 1000px;
  width: 80%;
  z-index: 20;
  display: flex;
  flex-direction: column;
  gap: 1rem;
  background-color: rgba(250, 249, 244, 0.95);
  backdrop-filter: blur(16px);
  padding: 1.5rem;
  border-radius: 0.75rem;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

@media (min-width: 768px) {
  .brand-card {
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }
  
  .hero-section {
    height: 450px;
  }
}

.brand-info {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.brand-avatar {
  width: 80px;
  height: 80px;
  min-width: 80px;
  background: linear-gradient(135deg, #154212 0%, #2d4a28 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 4px solid white;
  color: white;
  font-weight: 900;
  font-size: 1.5rem;
  cursor: pointer;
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
  font-size: 1.75rem;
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
  margin-bottom: 0.75rem;
  line-height: 1.5;
}

.brand-stats {
  display: flex;
  gap: 2rem;
}

.stat-label {
  font-size: 0.75rem;
  color: #73796f;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  font-weight: 700;
}

.stat-value {
  font-size: 1.125rem;
  font-weight: 700;
  color: #4a6544;
}

.edit-brand-btn {
  background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%);
  color: white;
  padding: 0.75rem 1.75rem;
  border-radius: 0.5rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(74, 101, 68, 0.3);
}

.edit-brand-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(74, 101, 68, 0.4);
}

.edit-brand-btn:active {
  transform: translateY(0);
}

/* Products Section - 左右布局 */
.products-section {
  max-width: 1400px;
  margin: 0 auto;
  padding: 2.5rem 1.5rem;
  display: flex;
  gap: 2rem;
}

/* 左侧边栏 */
.sidebar {
  width: 200px;
  min-width: 200px;
  background-color: white;
  border-radius: 0.75rem;
  padding: 1.25rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  height: fit-content;
  position: sticky;
  top: 80px;
  z-index: 10;
  max-height: calc(100vh - 100px);
  overflow-y: auto;
}

.sidebar-header {
  margin-bottom: 1rem;
  padding-bottom: 0.75rem;
  border-bottom: 1px solid #e9e8e3;
}

.sidebar-title {
  font-size: 0.85rem;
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
  padding: 0.75rem 0.75rem;
  margin-bottom: 0.375rem;
  border-radius: 0.5rem;
  background-color: transparent;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 0.875rem;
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
  margin-bottom: 2rem;
  gap: 2rem;
  background-color: white;
  padding: 1rem 1.25rem;
  border-radius: 0.75rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  width: 100%;
  min-width: 800px;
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
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 1.5rem 1rem;
  min-height: 300px;
}

.product-card {
  background-color: var(--surface-container-lowest);
  border-radius: 3rem 2rem 3rem 1.5rem;
  padding: 1rem;
  box-shadow: 0 12px 32px -4px rgba(27, 28, 26, 0.06);
  transition: transform 0.3s;
  border: 1px solid rgba(194, 201, 187, 0.1);
  cursor: pointer;
}

.product-card:hover {
  transform: translateY(-8px);
}

.product-img-wrapper {
  height: 12rem;
  border-radius: 2rem 3rem 1.5rem 3rem;
  overflow: hidden;
  margin-bottom: 1rem;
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
  width: 40px;
  height: 40px;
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
  position: absolute;
  top: 0.875rem;
  left: 0.875rem;
  backdrop-filter: blur(8px);
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.3rem 0.875rem;
  border-radius: 9999px;
  z-index: 10;
}

.product-badge.organic {
  background-color: rgba(26, 51, 23, 0.9);
  color: #ccebc2;
}

.product-badge.hot {
  background-color: rgba(215, 227, 208, 0.95);
  color: #5a6656;
}

.product-name {
  font-size: 1.25rem;
  font-weight: bold;
  margin-top: 0.25rem;
}

.product-descr {
  font-size: 0.875rem;
  color: #666;
  margin-bottom: 0.125rem;
  line-height: 1.4;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-specials {
  font-size: 0.875rem;
  color: #4a6544;
  font-weight: 500;
  margin-bottom: 0.25rem;
}

.product-price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 1rem;
}

.product-price {
  font-size: 1.5rem;
  font-weight: 900;
  color: var(--primary);
}

.price-unit-sm {
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--on-surface-variant);
}

.product-card .add-cart-btn {
  width: 3rem !important;
  height: 3rem !important;
  border-radius: 50% !important;
  border: none !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  cursor: pointer !important;
  z-index: 10 !important;
  transition: all 0.3s ease !important;
}

/* 在售状态的按钮样式 */
.product-card .add-cart-btn[data-status="ON_SALE"] {
  background-color: #e53e3e !important;
  color: white !important;
}

/* 下架状态的按钮样式 */
.product-card .add-cart-btn[data-status="OFF_SALE"] {
  background-color: #4a6544 !important;
  color: white !important;
}

/* 悬停效果 */
.product-card .add-cart-btn:hover {
  transform: scale(1.1) !important;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2) !important;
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

/* Upload Styles */
.avatar-uploader, .banner-uploader {
  display: inline-block;
}

.logo-preview {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 50%;
  border: 2px solid #e4e7ed;
}

.banner-preview {
  width: 100%;
  max-height: 200px;
  object-fit: cover;
  border-radius: 8px;
  border: 2px solid #e4e7ed;
}

.avatar-uploader-icon, .banner-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  text-align: center;
  line-height: 100px;
  border: 1px dashed #d9d9d9;
  border-radius: 50%;
}

.banner-uploader-icon {
  width: 100%;
  height: 150px;
  line-height: 150px;
  border-radius: 8px;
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
  
  .edit-brand-btn {
    width: 100%;
    justify-content: center;
  }
  
  .store-nav-container {
    padding: 0 1rem;
    gap: 1.5rem;
    overflow-x: auto;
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