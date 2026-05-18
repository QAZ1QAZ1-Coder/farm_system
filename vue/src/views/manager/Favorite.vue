<template>
  <div class="favorite-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">我的收藏</h1>
      <div class="header-right">
        <span class="product-count">共 {{ wishlist.length }} 件商品</span>
      </div>
    </div>

    <!-- 筛选栏（可选） -->
    <div class="filter-bar" v-if="wishlist.length > 0">
      <button :class="['filter-btn', { active: currentFilter === 'all' }]" @click="currentFilter = 'all'">
        全部宝贝
      </button>
      <button :class="['filter-btn', { active: currentFilter === 'onsale' }]" @click="currentFilter = 'onsale'">
        在售商品
      </button>
      <button :class="['filter-btn', { active: currentFilter === 'offsale' }]" @click="currentFilter = 'offsale'">
        已失效
      </button>
    </div>

    <!-- 商品网格列表 -->
    <div v-if="wishlist.length > 0" class="goods-grid">
      <div
        v-for="item in filteredWishlist"
        :key="item.id"
        :class="['goods-card', { 'card-disabled': item.goods?.status === 'OFF_SALE' }]"
        @click="goToDetail(item.goods)"
      >
        <!-- 商品图片 -->
        <div class="card-image-wrapper">
          <img
            :src="getImageUrl(item.goods?.img)"
            :alt="item.goods?.name"
            :class="['card-image', { 'image-disabled': item.goods?.status === 'OFF_SALE' }]"
          />
          <!-- 收藏按钮 -->
          <button
            class="fav-btn"
            @click.stop="removeFromWishlist(item.goodsId)"
            title="取消收藏"
          >
            <span class="material-symbols-outlined">favorite</span>
          </button>
          <!-- 下架标签 -->
          <div v-if="item.goods?.status === 'OFF_SALE'" class="off-sale-tag">已下架</div>
        </div>

        <!-- 商品信息 -->
        <div class="card-info">
          <!-- 商品名称 -->
          <h3 class="goods-name" :title="item.goods?.name">{{ item.goods?.name }}</h3>

          <!-- 简介和特色 -->
          <p v-if="item.goods?.specials" class="goods-desc">{{ item.goods?.specials }}</p>

          <!-- 价格 -->
          <div class="price-row">
            <span v-if="item.goods?.status !== 'OFF_SALE'" class="price">¥{{ Number(item.goods?.price).toFixed(2) }}</span>
            <span v-else class="price-offline">已下架</span>
            <span class="sales-count">{{ item.goods?.sold || 0 }}人付款</span>
          </div>

          <!-- 操作按钮（hover显示） -->
          <div class="action-row">
            <button
              class="add-cart-btn"
              @click.stop="addToCart(item.goods)"
              :disabled="item.goods?.status === 'OFF_SALE'"
            >
              加入购物车
            </button>
            <button
              class="buy-btn"
              @click.stop="buyNow(item.goods)"
              :disabled="item.goods?.status === 'OFF_SALE'"
            >
              立即购买
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state">
      <span class="material-symbols-outlined empty-icon">favorite_border</span>
      <p class="empty-text">暂无收藏商品</p>
      <button class="go-shopping-btn" @click="goToHome">去逛逛</button>
    </div>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive, ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";

const router = useRouter()
const wishlist = ref([])
const merchantInfoMap = ref({})
const currentFilter = ref('all')

// 过滤后的商品列表
const filteredWishlist = computed(() => {
  if (currentFilter.value === 'onsale') {
    return wishlist.value.filter(item => item.goods?.status !== 'OFF_SALE')
  } else if (currentFilter.value === 'offsale') {
    return wishlist.value.filter(item => item.goods?.status === 'OFF_SALE')
  }
  return wishlist.value
})

// 加载收藏列表
const loadWishlist = () => {
  const userStr = localStorage.getItem('system-user')
  const user = userStr ? JSON.parse(userStr) : {}

  if (!user.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  request.get('/api/favorite/selectByUserId').then(res => {
    if (res.code === '200' && res.data) {
      wishlist.value = res.data
      loadMerchantInfoForFavorite()
    } else {
      wishlist.value = []
    }
  }).catch(error => {
    console.error('加载收藏失败:', error)
    wishlist.value = []
  })
}

// 取消收藏
const removeFromWishlist = (goodsId) => {
  request.delete(`/api/favorite/delete/${goodsId}`).then(res => {
    if (res.code === '200') {
      ElMessage.success('已取消收藏')
      loadWishlist()
    } else {
      ElMessage.error(res.msg || '取消收藏失败')
    }
  }).catch(error => {
    console.error('取消收藏失败:', error)
    ElMessage.error('取消收藏失败')
  })
}

// 加入购物车
const addToCart = (goods) => {
  const userStr = localStorage.getItem('system-user')
  const user = userStr ? JSON.parse(userStr) : {}

  if (!user.id) {
    ElMessage.warning('请先登录')
    return
  }

  const cartData = {
    userId: user.id,
    goodsId: goods.id,
    num: 1
  }

  request.post('/api/cart/add', cartData).then(res => {
    if (res.code === '200') {
      ElMessage.success('已加入购物车')
    } else {
      ElMessage.error(res.msg || '添加失败')
    }
  })
}

// 立即购买
const buyNow = (goods) => {
  const goodsData = {
    id: goods.id,
    goodsId: goods.id,
    goodsName: goods.name,
    goodsImg: goods.img,
    price: goods.price,
    num: 1,
    merchantId: goods.merchantId,
    goodsSpecials: goods.specials || '',
    goodsUnit: goods.unit || ''
  }

  router.push({
    path: '/settle',
    query: { goods: encodeURIComponent(JSON.stringify(goodsData)) }
  })
}

// 跳转商品详情
const goToDetail = (goods) => {
  if (!goods || !goods.id) return
  router.push({ path: '/goodsDetail', query: { id: goods.id } })
}

// 加载商家信息
const loadMerchantInfoForFavorite = async () => {
  const merchantIds = [...new Set(wishlist.value.map(item => item.goods?.merchantId).filter(id => id))]

  for (const merchantId of merchantIds) {
    if (!merchantInfoMap.value[merchantId]) {
      try {
        const res = await request.get(`/api/merchant/info/${merchantId}`)
        if (res.code === '200' && res.data) {
          merchantInfoMap.value[merchantId] = res.data
        }
      } catch (err) {
        console.error(`加载商家${merchantId}信息失败:`, err)
      }
    }
  }
}

// 获取图片URL
const getImageUrl = (img) => {
  if (!img) {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }
  if (img.startsWith('http')) return img
  if (img.startsWith('/files/')) return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${img}`
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${img}`
}

// 返回首页
const goToHome = () => {
  router.push('/home')
}

onMounted(() => {
  loadWishlist()
})
</script>

<style scoped>
/* 容器 */
.favorite-page {
  min-height: calc(100vh - 70px);
  background-color: #faf9f5;
  padding: 32px;
  max-width: 1400px;
  margin: 0 auto;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-title {
  font-size: 32px;
  font-weight: 800;
  color: #1b1c1a;
  margin: 0;
  font-family: 'Epilogue', sans-serif;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-count {
  color: #666;
  font-size: 15px;
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(21, 66, 18, 0.08);
}

.filter-btn {
  padding: 8px 20px;
  border: none;
  background-color: white;
  color: #666;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.25s ease;
}

.filter-btn:hover {
  background-color: #f5f5f5;
  color: #333;
}

.filter-btn.active {
  background-color: #154212; /* 项目绿色 */
  color: white;
  box-shadow: 0 4px 12px rgba(21, 66, 18, 0.25);
}

/* 商品网格 - 淘宝风格 */
.goods-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px;
  margin-bottom: 40px;
}

@media (min-width: 1200px) {
  .goods-grid {
    grid-template-columns: repeat(5, 1fr); /* 大屏每行5个 */
  }
}

@media (min-width: 992px) and (max-width: 1199px) {
  .goods-grid {
    grid-template-columns: repeat(4, 1fr); /* 中屏每行4个 */
  }
}

@media (min-width: 768px) and (max-width: 991px) {
  .goods-grid {
    grid-template-columns: repeat(3, 1fr); /* 平板每行3个 */
  }
}

@media (max-width: 767px) {
  .goods-grid {
    grid-template-columns: repeat(2, 1fr); /* 手机每行2个 */
  }
}

/* 商品卡片 */
.goods-card {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.06);
  position: relative;
}

.goods-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.12);
  z-index: 10;
}

.card-disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.card-disabled:hover {
  transform: none;
  box-shadow: none;
}

/* 图片区域 */
.card-image-wrapper {
  position: relative;
  width: 100%;
  aspect-ratio: 1 / 1;
  overflow: hidden;
  background-color: #f5f5f5;
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.goods-card:hover .card-image {
  transform: scale(1.05);
}

.image-disabled {
  filter: grayscale(80%);
}

/* 收藏按钮 */
.fav-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 32px;
  height: 32px;
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(8px);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.25s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  z-index: 5;
}

.fav-btn .material-symbols-outlined {
  font-size: 18px;
  color: #e74c3c;
  font-variation-settings: 'FILL' 1;
}

.fav-btn:hover {
  transform: scale(1.15);
  background-color: #fff;
  box-shadow: 0 4px 12px rgba(231, 76, 60, 0.35);
}

/* 下架标签 */
.off-sale-tag {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: rgba(0, 0, 0, 0.75);
  color: white;
  padding: 6px 14px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 600;
  z-index: 5;
}

/* 卡片信息区 */
.card-info {
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

/* 商品名称 */
.goods-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  line-height: 1.4;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* 商品简介/特色 */
.goods-desc {
  font-size: 12px;
  color: #999;
  line-height: 1.3;
  margin: 4px 0 0 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 价格行 */
.price-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
  margin-top: 4px;
}

.price {
  font-size: 20px;
  font-weight: 800;
  color: #154212; /* 项目绿色 */
  font-family: 'DIN Alternate', sans-serif;
}

.price-offline {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.sales-count {
  font-size: 12px;
  color: #999;
  white-space: nowrap;
}

/* 操作按钮行 */
.action-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin-top: 8px;
  opacity: 0;
  transform: translateY(8px);
  transition: all 0.25s ease;
}

.goods-card:hover .action-row {
  opacity: 1;
  transform: translateY(0);
}

.add-cart-btn,
.buy-btn {
  padding: 8px 4px;
  border: none;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.add-cart-btn {
  background-color: #f0f7ee;
  color: #154212;
  border: 1px solid #c8e0c3;
}

.add-cart-btn:hover:not(:disabled) {
  background-color: #154212;
  color: white;
  border-color: #154212;
}

.buy-btn {
  background-color: #154212;
  color: white;
}

.buy-btn:hover:not(:disabled) {
  background-color: #2d5a27;
  box-shadow: 0 4px 12px rgba(21, 66, 18, 0.35);
}

.add-cart-btn:disabled,
.buy-btn:disabled {
  background-color: #f5f5f5 !important;
  color: #ccc !important;
  border-color: #eee !important;
  cursor: not-allowed !important;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 40px;
  background-color: white;
  border-radius: 12px;
  border: 1px solid rgba(21, 66, 18, 0.06);
}

.empty-icon {
  font-size: 64px;
  color: #ddd;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
  color: #999;
  margin-bottom: 24px;
}

.go-shopping-btn {
  padding: 12px 32px;
  background-color: #154212;
  color: white;
  border: none;
  border-radius: 9999px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.go-shopping-btn:hover {
  background-color: #2d5a27;
  transform: translateY(-2px);
  box-shadow: 0 8px 16px rgba(21, 66, 18, 0.25);
}

/* Material Icons */
.material-symbols-outlined {
  font-family: 'Material Symbols Outlined';
  font-weight: normal;
  font-style: normal;
  font-size: 24px;
  line-height: 1;
  letter-spacing: normal;
  text-transform: none;
  display: inline-block;
  white-space: nowrap;
  word-wrap: normal;
  direction: ltr;
  font-feature-settings: 'liga';
  -webkit-font-smoothing: antialiased;
}
</style>
