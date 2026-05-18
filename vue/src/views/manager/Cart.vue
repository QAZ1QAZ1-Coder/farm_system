<template>
  <div class="cart-page">
    <!-- 页面标题区 -->
    <div class="page-header">
      <h1 class="page-title">购物车</h1>
      <p class="page-subtitle">全部商品 {{ totalCount }} 件</p>
    </div>

    <!-- 顶部工具栏：全选 | 搜索 + 删除 -->
    <div :class="['top-toolbar', { 'toolbar-sticky': data.isSticky }]" v-if="data.cartList.length > 0">
      <label class="select-all-label">
        <input type="checkbox" class="checkbox-input" :checked="isAllSelected" @change="toggleSelectAll" />
        <span>全选</span>
      </label>

      <div class="toolbar-right">
        <div class="search-box-small">
          <span class="material-symbols-outlined search-icon">search</span>
          <input
            type="text"
            v-model="data.searchQuery"
            placeholder="搜索商品或店铺..."
            class="search-input"
            @input="handleSearch"
          />
          <button v-if="data.searchQuery" class="clear-search-btn" @click="clearSearch">
            <span class="material-symbols-outlined">close</span>
          </button>
        </div>

        <button class="batch-delete-btn" @click="handleBatchDelete" :disabled="selectedCount === 0">
          <span class="material-symbols-outlined">delete_sweep</span>
          <span>删除 ({{ selectedCount }})</span>
        </button>
      </div>
    </div>

    <!-- 占位符（工具栏吸顶时防止内容跳动） -->
    <div v-if="data.isSticky && data.cartList.length > 0" class="toolbar-placeholder"></div>

    <!-- 主内容区 -->
    <div :class="['cart-main', { 'main-with-sticky': data.isSticky }]">
      <!-- 左侧：购物车列表（自然流式） -->
      <div class="cart-left">
        <!-- 按商家分组显示 -->
        <div v-for="(group, merchantId) in filteredGroupedList" :key="merchantId" class="merchant-group">
          <!-- 商家头部 -->
          <div class="merchant-header">
            <label class="merchant-checkbox" @click.stop>
              <input
                type="checkbox"
                class="checkbox-input checkbox-merchant"
                :checked="isMerchantAllSelected(merchantId)"
                @change="toggleMerchantSelect(merchantId)"
              />
            </label>
            <div class="merchant-brand" @click="goToMerchantPage(merchantId)">
              <img
                v-if="getMerchantLogo(merchantId)"
                :src="getMerchantLogo(merchantId)"
                alt=""
                class="brand-logo"
              />
              <span v-else class="brand-icon">🏪</span>
              <span class="merchant-name">{{ getMerchantName(merchantId) }}</span>
            </div>
            <span class="merchant-badge">旗舰店</span>
            <span class="item-count">{{ group.length }}件商品</span>
          </div>

          <!-- 商品列表 -->
          <div
            v-for="item in group"
            :key="item.id"
            :class="['cart-item', { 'item-disabled': item.goodsStatus === 'OFF_SALE' }]"
          >
            <label class="item-checkbox">
              <input
                type="checkbox"
                class="checkbox-input"
                :checked="item.selected"
                @change="toggleSelect(item)"
                :disabled="item.goodsStatus === 'OFF_SALE'"
              />
            </label>

            <div class="item-image" @click="goToGoodsDetail(item.goodsId)">
              <img :src="getGoodsImg(item.goodsImg)" :alt="item.goodsName" @error="handleImageError" />
              <div v-if="item.goodsStatus === 'OFF_SALE'" class="off-sale-badge">已下架</div>
            </div>

            <div class="item-info">
              <h3 class="item-name" @click="goToGoodsDetail(item.goodsId)">{{ item.goodsName }}</h3>
              <p class="item-specs">{{ item.goodsUnit || '1份' }} | {{ item.goodsSpecials || '优质农产品' }}</p>
              <div class="item-bottom">
                <div class="item-price">
                  <span class="current-price">¥{{ item.price.toFixed(2) }}</span>
                </div>
                <div class="item-actions">
                  <div class="quantity-control">
                    <button
                      class="qty-btn"
                      @click="updateQuantity(item, item.num - 1)"
                      :disabled="item.num <= 1 || item.goodsStatus === 'OFF_SALE'"
                    >
                      −
                    </button>
                    <span class="qty-value">{{ item.num }}</span>
                    <button
                      class="qty-btn"
                      @click="updateQuantity(item, item.num + 1)"
                      :disabled="item.goodsStatus === 'OFF_SALE'"
                    >
                      +
                    </button>
                  </div>
                  <button class="delete-icon" @click="handleDelete(item)" title="删除">
                    <span class="material-symbols-outlined">delete</span>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 空购物车提示 -->
        <div v-if="data.cartList.length === 0" class="empty-cart">
          <span class="material-symbols-outlined empty-icon">shopping_cart</span>
          <p class="empty-text">购物车是空的，快去选购商品吧~</p>
          <button class="go-shopping-btn" @click="goToHome">去逛逛</button>
        </div>

        <!-- 搜索无结果提示 -->
        <div v-if="data.cartList.length > 0 && Object.keys(filteredGroupedList).length === 0" class="empty-cart">
          <span class="material-symbols-outlined empty-icon">search_off</span>
          <p class="empty-text">未找到匹配的商品</p>
          <button class="go-shopping-btn" @click="clearSearch">清除搜索</button>
        </div>
      </div>

      <!-- 右侧：结算明细（固定吸附） -->
      <div :class="['cart-right', { 'right-fixed': data.isSticky }]" v-if="data.cartList.length > 0">
        <div class="order-summary">
          <h2 class="summary-title">结算明细</h2>

          <!-- 选中商品列表 -->
          <div class="selected-goods-list" v-if="selectedItems.length > 0">
            <div class="selected-goods-scroll">
              <div
                v-for="(item, index) in selectedItems.slice(0, 5)"
                :key="index"
                class="selected-good-item"
                @click="goToGoodsDetail(item.goodsId)"
              >
                <img :src="getGoodsImg(item.goodsImg)" alt="" class="good-thumb" />
                <div class="good-info">
                  <p class="good-name">{{ item.goodsName }}</p>
                  <p class="good-meta">{{ item.goodsUnit || '1份' }} × {{ item.num }}</p>
                </div>
                <span class="good-price">¥{{ (item.price * item.num).toFixed(2) }}</span>
              </div>

              <div v-if="selectedItems.length > 5" class="more-items-hint">
                还有 {{ selectedItems.length - 5 }} 件商品...
              </div>
            </div>
          </div>

          <!-- 未选中时提示 -->
          <div class="no-selected-hint" v-else>
            <span class="material-symbols-outlined hint-icon">shopping_bag</span>
            <p>请选择要结算的商品</p>
          </div>

          <div class="summary-divider"></div>

          <div class="summary-row">
            <span class="row-label">商品总价 ({{ selectedCount }}件)</span>
            <span class="row-value">¥{{ totalPrice.toFixed(2) }}</span>
          </div>

          <div class="summary-row">
            <span class="row-label">配送费</span>
            <span class="row-value free-text">免运费</span>
          </div>

          <div class="summary-divider"></div>

          <div class="summary-total">
            <span class="total-label">合计:</span>
            <span class="total-amount">¥{{ totalPrice.toFixed(2) }}</span>
          </div>

          <button
            class="checkout-btn"
            :class="{ 'btn-disabled': selectedCount === 0 }"
            :disabled="selectedCount === 0"
            @click="handleSettle"
          >
            结算({{ selectedCount }})
          </button>

          <div class="guarantee-section">
            <div class="guarantee-item">
              <span class="material-symbols-outlined guarantee-icon">verified</span>
              <span>100% 农场直发保证</span>
            </div>
            <div class="guarantee-item">
              <span class="material-symbols-outlined guarantee-icon">local_shipping</span>
              <span>全程冷链保鲜配送</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { getImageUrl } from '@/utils/image'

const router = useRouter()

const data = reactive({
  cartList: [],
  loading: false,
  merchantInfoMap: {},
  searchQuery: '',
  forceUpdate: 0,
  isSticky: false
})

const getUserInfo = () => {
  const userStr = localStorage.getItem('system-user')
  try {
    return userStr ? JSON.parse(userStr) : {}
  } catch (e) {
    console.error('解析用户信息失败:', e)
    return {}
  }
}

const totalCount = computed(() => {
  return data.cartList.length
})

const groupedCartList = computed(() => {
  const groups = {}
  data.cartList.forEach(item => {
    const merchantId = item.merchantId || 'unknown'
    if (!groups[merchantId]) {
      groups[merchantId] = []
    }
    groups[merchantId].push(item)
  })
  return groups
})

const filteredGroupedList = computed(() => {
  if (!data.searchQuery.trim()) {
    return groupedCartList.value
  }

  const query = data.searchQuery.toLowerCase().trim()
  const filteredGroups = {}

  Object.entries(groupedCartList.value).forEach(([merchantId, items]) => {
    const filteredItems = items.filter(item => {
      const nameMatch = item.goodsName?.toLowerCase().includes(query)
      const shopNameMatch = getMerchantName(merchantId).toLowerCase().includes(query)
      const specsMatch = item.goodsSpecials?.toLowerCase().includes(query)
      return nameMatch || shopNameMatch || specsMatch
    })

    if (filteredItems.length > 0) {
      filteredGroups[merchantId] = filteredItems
    }
  })

  return filteredGroups
})

const selectedItems = computed(() => {
  return data.cartList.filter(item => item.selected)
})

const selectedCount = computed(() => {
  return selectedItems.value.length
})

const totalPrice = computed(() => {
  return selectedItems.value.reduce((sum, item) => sum + item.price * item.num, 0)
})

const isAllSelected = computed(() => {
  if (data.cartList.length === 0) return false
  const availableItems = data.cartList.filter(item => item.goodsStatus !== 'OFF_SALE')
  return availableItems.length > 0 && availableItems.every(item => item.selected)
})

const toggleSelectAll = async () => {
  const newValue = !isAllSelected.value
  data.cartList.forEach(item => {
    if (item.goodsStatus !== 'OFF_SALE') {
      item.selected = newValue
    }
  })
  data.forceUpdate++
  await nextTick()
}

const toggleSelect = async (item) => {
  item.selected = !item.selected
  data.forceUpdate++
  await nextTick()
}

const isMerchantAllSelected = (merchantId) => {
  const _ = data.forceUpdate

  const groupItems = data.cartList.filter(item => String(item.merchantId) === String(merchantId))
  if (groupItems.length === 0) return false
  const availableItems = groupItems.filter(item => item.goodsStatus !== 'OFF_SALE')
  return availableItems.length > 0 && availableItems.every(item => item.selected)
}

const toggleMerchantSelect = async (merchantId) => {
  const newValue = !isMerchantAllSelected(merchantId)

  data.cartList.forEach((item) => {
    if (String(item.merchantId) === String(merchantId) && item.goodsStatus !== 'OFF_SALE') {
      item.selected = newValue
    }
  })

  data.forceUpdate++
  await nextTick()
}

// 滚动处理 - 淘宝式吸顶效果
const handleScroll = () => {
  const scrollTop = window.scrollY || document.documentElement.scrollTop

  // 工具栏吸顶：滚动超过100px后触发
  data.isSticky = scrollTop > 100
}

const handleSearch = () => {}

const clearSearch = () => {
  data.searchQuery = ''
}

const getGoodsImg = (img) => {
  return getImageUrl(img) || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20icon&image_size=square'
}

const getMerchantName = (merchantId) => {
  const cartItem = data.cartList.find(item => item.merchantId === merchantId)
  if (cartItem && cartItem.shopName) {
    return cartItem.shopName
  }
  const info = data.merchantInfoMap[merchantId]
  return info ? info.shopName : `商家 ${merchantId}`
}

const getMerchantLogo = (merchantId) => {
  const info = data.merchantInfoMap[merchantId]
  if (info && info.logo) {
    return getImageUrl(info.logo)
  }
  return null
}

const loadMerchantInfoForCart = async () => {
  const merchantIds = [...new Set(data.cartList.map(item => item.merchantId).filter(id => id))]

  for (const merchantId of merchantIds) {
    if (!data.merchantInfoMap[merchantId]) {
      try {
        const res = await request.get(`/api/merchant/info/${merchantId}`)
        if (res.code === '200' && res.data) {
          data.merchantInfoMap[merchantId] = res.data
        }
      } catch (err) {
        console.error(`加载商家${merchantId}信息失败:`, err)
      }
    }
  }
}

const loadCart = () => {
  const user = getUserInfo()
  if (!user.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  data.loading = true
  request.get(`/api/cart/selectByUserId/${user.id}`).then(res => {
    if (res.code === '200') {
      data.cartList = (res.data || []).map(item => ({
        ...item,
        selected: false
      }))
      loadMerchantInfoForCart()
    } else {
      ElMessage.error(res.msg || '加载购物车失败')
    }
  }).catch(err => {
    console.error('加载购物车失败:', err)
    ElMessage.error('加载购物车失败')
  }).finally(() => {
    data.loading = false
  })
}

const updateQuantity = (row, val) => {
  if (val < 1) return

  if (row.goodsStore && val > row.goodsStore) {
    ElMessage.warning(`库存不足，当前库存：${row.goodsStore}`)
    return
  }

  request.put('/api/cart/updateNum', {
    id: row.id,
    num: val
  }).then(res => {
    if (res.code === '200') {
      row.num = val
      ElMessage.success('数量已更新')
    } else {
      ElMessage.error(res.msg || '更新失败')
      loadCart()
    }
  }).catch(err => {
    console.error('更新数量失败:', err)
    ElMessage.error('更新失败')
    loadCart()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定从购物车中删除该商品吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete(`/api/cart/delete/${row.id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadCart()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    })
  }).catch(() => {})
}

const handleBatchDelete = () => {
  if (selectedCount.value === 0) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }

  ElMessageBox.confirm(`确定要删除选中的 ${selectedCount.value} 件商品吗？`, '批量删除确认', {
    confirmButtonText: `确定删除 (${selectedCount.value})`,
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const deletePromises = selectedItems.value.map(item =>
      request.delete(`/api/cart/delete/${item.id}`)
    )

    Promise.all(deletePromises).then(() => {
      ElMessage.success(`成功删除 ${selectedCount.value} 件商品`)
      loadCart()
    }).catch(err => {
      console.error('批量删除失败:', err)
      ElMessage.error('批量删除失败')
    })
  }).catch(() => {})
}

const handleSettle = () => {
  const user = getUserInfo()
  if (!user.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }

  const goodsList = selectedItems.value.map(item => ({
    goodsId: item.goodsId,
    goodsName: item.goodsName,
    goodsImg: item.goodsImg,
    price: item.price,
    num: item.num,
    shipFee: item.goodsShipFee || 0,
    merchantId: item.merchantId,
    goodsSpecials: item.goodsSpecials,
    goodsUnit: item.goodsUnit,
    cartId: item.id
  }))

  const total = totalPrice.value.toFixed(2)
  const cartIds = selectedItems.value.map(item => item.id)

  router.push({
    path: '/settle',
    query: {
      goods: encodeURIComponent(JSON.stringify(goodsList)),
      total: total,
      cartIds: cartIds.join(',')
    }
  })
}

const goToGoodsDetail = (goodsId) => {
  if (!goodsId) {
    ElMessage.warning('商品信息错误')
    return
  }
  router.push({
    path: '/goodsDetail',
    query: { id: goodsId }
  })
}

const goToMerchantPage = (merchantId) => {
  if (merchantId && merchantId !== 'unknown') {
    router.push({
      path: `/flagship/${merchantId}`
    })
  }
}

const goToHome = () => {
  router.push('/home')
}

const handleImageError = (event) => {
  event.target.src = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
}

onMounted(() => {
  loadCart()
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
/* 容器 */
.cart-page {
  min-height: calc(100vh - 70px);
  background-color: #faf9f5;
  padding: 32px;
  max-width: 1400px;
  margin: 0 auto;
  overflow: visible; /* 确保容器不限制滚动 */
}

/* 页面标题 */
.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 36px;
  font-weight: 800;
  color: #1b1c1a;
  margin: 0 0 8px 0;
  font-family: 'Epilogue', sans-serif;
}

.page-subtitle {
  font-size: 16px;
  color: #666;
  margin: 0;
}

/* 顶部工具栏 */
.top-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  background-color: white;
  border-radius: 12px;
  border: 1px solid rgba(21, 66, 18, 0.08);
  margin-bottom: 24px;
  transition: all 0.25s ease;
  position: relative;
  z-index: 200;
}

/* 吸顶样式 - 淘宝式效果 */
.toolbar-sticky {
  position: fixed;
  top: 60px; /* 导航栏高度 */
  left: 50%;
  transform: translateX(-50%);
  width: min(calc(1400px - 64px), calc(100vw - 64px));
  margin: 0;
  border-radius: 12px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.12);
  animation: toolbarSlideDown 0.28s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes toolbarSlideDown {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-16px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

/* 占位符 - 防止内容跳动 */
.toolbar-placeholder {
  height: 60px;
  margin-bottom: 24px;
}

.select-all-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 600;
  color: #1b1c1a;
  white-space: nowrap;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 搜索框 */
.search-box-small {
  display: flex;
  align-items: center;
  background-color: #f5f7f6;
  border: 1.5px solid rgba(21, 66, 18, 0.1);
  border-radius: 8px;
  padding: 8px 14px;
  flex: 0 0 300px;
  transition: all 0.25s ease;
}

.search-box-small:focus-within {
  border-color: #154212;
  background-color: white;
  box-shadow: 0 2px 12px rgba(21, 66, 18, 0.1);
}

.toolbar-sticky .search-box-small {
  background-color: white;
}

.search-icon {
  font-size: 22px;
  color: #999;
  margin-right: 10px;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 14px;
  color: #1b1c1a;
  background: transparent;
}

.search-input::placeholder {
  color: #aaa;
}

.clear-search-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  transition: color 0.2s;
}

.clear-search-btn:hover {
  color: #ba1a1a;
}

/* 主内容布局 */
.cart-main {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 32px;
  align-items: start;
  position: relative;
  overflow: visible; /* 确保不裁剪内容 */
}

/* 吸顶时的主内容调整 */
.main-with-sticky {
  padding-top: 0;
}

/* 左侧购物车列表 - 自然流式布局 */
.cart-left {
  display: flex;
  flex-direction: column;
  gap: 0;
  background-color: white;
  border-radius: 12px;
  border: 1px solid rgba(21, 66, 18, 0.08);
  /* 不设置固定高度，让内容自然流动 */
}

/* 复选框 */
.checkbox-input {
  width: 20px;
  height: 20px;
  accent-color: #154212;
  cursor: pointer;
  border-radius: 50%;
  -webkit-appearance: none;
  appearance: none;
  border: 2px solid #d1d5db;
  position: relative;
}

.checkbox-input:checked {
  background-color: #154212;
  border-color: #154212;
  background-image: url("data:image/svg+xml,%3csvg viewBox='0 0 16 16' fill='white' xmlns='http://www.w3.org/2000/svg'%3e%3cpath d='M12.207 4.793a1 1 0 010 1.414l-5 5a1 1 0 01-1.414 0l-2-2a1 1 0 011.414-1.414L6.5 9.086l4.293-4.293a1 1 0 011.414 0z'/%3e%3c/svg%3e");
}

/* 品牌选择框 */
.merchant-checkbox {
  cursor: pointer;
  display: flex;
  align-items: center;
  padding: 4px;
  border-radius: 6px;
  transition: background-color 0.2s;
}

.merchant-checkbox:hover {
  background-color: rgba(21, 66, 18, 0.05);
}

.checkbox-merchant {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  -webkit-appearance: none;
  appearance: none;
  border: 2px solid #d1d5db;
}

.checkbox-merchant:checked {
  background-color: #154212;
  border-color: #154212;
  background-image: url("data:image/svg+xml,%3csvg viewBox='0 0 16 16' fill='white' xmlns='http://www.w3.org/2000/svg'%3e%3cpath d='M12.207 4.793a1 1 0 010 1.414l-5 5a1 1 0 01-1.414 0l-2-2a1 1 0 011.414-1.414L6.5 9.086l4.293-4.293a1 1 0 011.414 0z'/%3e%3c/svg%3e");
}

/* 商家分组 */
.merchant-group {
  background-color: white;
  overflow: hidden;
  border-bottom: 1px solid rgba(21, 66, 18, 0.06);
}

.merchant-group:last-child {
  border-bottom: none;
}

/* 商家头部 */
.merchant-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background-color: #fafbfa;
  border-bottom: 1px solid rgba(21, 66, 18, 0.05);
  transition: background-color 0.2s;
}

.merchant-header:hover {
  background-color: #f0f4f0;
}

.merchant-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.brand-logo {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid rgba(21, 66, 18, 0.1);
}

.brand-icon {
  font-size: 24px;
}

.merchant-name {
  font-size: 16px;
  font-weight: 700;
  color: #1b1c1a;
}

.merchant-badge {
  display: inline-block;
  padding: 2px 10px;
  background-color: #154212;
  color: white;
  font-size: 11px;
  font-weight: 600;
  border-radius: 9999px;
  margin-left: auto;
}

.item-count {
  font-size: 13px;
  color: #72796e;
  font-weight: 500;
}

/* 商品项 */
.cart-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border-bottom: 1px solid rgba(21, 66, 18, 0.04);
  transition: background-color 0.2s;
}

.cart-item:last-child {
  border-bottom: none;
}

.cart-item:hover {
  background-color: #fafafa;
}

.item-disabled {
  opacity: 0.5;
  pointer-events: none;
}

.item-checkbox {
  cursor: pointer;
}

/* 商品图片 */
.item-image {
  width: 100px;
  height: 100px;
  border-radius: 10px;
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
  position: relative;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.item-image:hover img {
  transform: scale(1.05);
}

.off-sale-badge {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: rgba(0, 0, 0, 0.75);
  color: white;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
}

/* 商品信息 */
.item-info {
  flex-grow: 1;
  min-width: 0;
}

.item-name {
  font-size: 17px;
  font-weight: 700;
  color: #1b1c1a;
  margin: 0 0 6px 0;
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}

.item-name:hover {
  color: #154212;
}

.item-specs {
  font-size: 13px;
  color: #72796e;
  margin: 0 0 12px 0;
}

.item-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.current-price {
  font-size: 20px;
  font-weight: 800;
  color: #154212;
  font-family: 'Epilogue', sans-serif;
}

/* 操作区域 */
.item-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 数量控制器 */
.quantity-control {
  display: flex;
  align-items: center;
  background-color: #f5f5f5;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  padding: 3px;
}

.qty-btn {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  cursor: pointer;
  font-size: 18px;
  color: #333;
  transition: all 0.2s;
}

.qty-btn:hover:not(:disabled) {
  background-color: #f0f0f0;
  border-color: #ccc;
}

.qty-btn:disabled {
  cursor: not-allowed;
  color: #ccc;
  background-color: #fafafa;
}

.qty-value {
  padding: 0 14px;
  font-weight: 600;
  font-size: 15px;
  color: #1b1c1a;
  min-width: 36px;
  text-align: center;
}

/* 删除按钮 */
.delete-icon {
  background: none;
  border: none;
  cursor: pointer;
  color: #999;
  padding: 6px;
  border-radius: 6px;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.delete-icon:hover {
  color: #ba1a1a;
  background-color: rgba(186, 26, 26, 0.05);
}

.delete-icon .material-symbols-outlined {
  font-size: 20px;
}

/* 批量删除按钮 */
.batch-delete-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background-color: #fff5f5;
  color: #ba1a1a;
  border: 1px solid rgba(186, 26, 26, 0.2);
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  white-space: nowrap;
}

.batch-delete-btn:hover:not(:disabled) {
  background-color: #ba1a1a;
  color: white;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(186, 26, 26, 0.25);
}

.batch-delete-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.batch-delete-btn .material-symbols-outlined {
  font-size: 18px;
}

/* 空购物车 */
.empty-cart {
  text-align: center;
  padding: 80px 40px;
}

.empty-icon {
  font-size: 64px;
  color: #c2c9bb;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
  color: #72796e;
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

/* 右侧结算明细 - 固定吸附 */
.cart-right {
  position: sticky;
  top: 90px;
  transition: all 0.3s ease;
}

/* 右侧固定吸附 */
.right-fixed {
  position: fixed;
  right: calc((100vw - 1400px) / 2 + 32px);
  top: 130px;
  width: 400px;
  z-index: 150;
  animation: rightFadeIn 0.3s ease;
}

@keyframes rightFadeIn {
  from {
    opacity: 0.85;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.order-summary {
  background-color: white;
  border-radius: 12px;
  padding: 28px;
  border: 1px solid rgba(21, 66, 18, 0.08);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  transition: box-shadow 0.3s ease;
}

.right-fixed .order-summary {
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
}

.summary-title {
  font-size: 22px;
  font-weight: 800;
  color: #1b1c1a;
  margin: 0 0 20px 0;
  font-family: 'Epilogue', sans-serif;
}

/* 选中商品列表 */
.selected-goods-list {
  margin-bottom: 16px;
}

.selected-goods-scroll {
  max-height: 240px;
  overflow-y: auto;
  padding-right: 4px;
}

.selected-good-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid rgba(21, 66, 18, 0.06);
  cursor: pointer;
  transition: background-color 0.2s;
}

.selected-good-item:last-child {
  border-bottom: none;
}

.selected-good-item:hover {
  background-color: #f8faf8;
  border-radius: 6px;
}

.good-thumb {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.good-info {
  flex: 1;
  min-width: 0;
}

.good-name {
  font-size: 13px;
  font-weight: 600;
  color: #1b1c1a;
  margin: 0 0 4px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.good-meta {
  font-size: 12px;
  color: #72796e;
  margin: 0;
}

.good-price {
  font-size: 14px;
  font-weight: 700;
  color: #154212;
  white-space: nowrap;
}

.more-items-hint {
  text-align: center;
  padding: 12px;
  font-size: 13px;
  color: #72796e;
  background-color: #f8faf8;
  border-radius: 6px;
  margin-top: 8px;
}

/* 未选中提示 */
.no-selected-hint {
  text-align: center;
  padding: 40px 20px;
  background-color: #f8faf8;
  border-radius: 8px;
  margin-bottom: 16px;
}

.hint-icon {
  font-size: 48px;
  color: #c2c9bb;
  margin-bottom: 12px;
}

.no-selected-hint p {
  font-size: 14px;
  color: #72796e;
  margin: 0;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  font-size: 15px;
}

.row-label {
  color: #42493e;
}

.row-value {
  font-weight: 600;
  color: #1b1c1a;
}

.free-text {
  color: #154212;
  font-weight: 700;
}

.summary-divider {
  height: 1px;
  background-color: rgba(21, 66, 18, 0.1);
  margin: 16px 0;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 20px;
}

.total-label {
  font-size: 17px;
  font-weight: 700;
  color: #1b1c1a;
}

.total-amount {
  font-size: 30px;
  font-weight: 800;
  color: #154212;
  font-family: 'Epilogue', sans-serif;
}

/* 结算按钮 */
.checkout-btn {
  width: 100%;
  padding: 18px 24px;
  background-color: #154212;
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 17px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 20px;
}

.checkout-btn:hover:not(.btn-disabled) {
  background-color: #2d5a27;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(21, 66, 18, 0.35);
}

.checkout-btn.btn-disabled {
  background-color: #ccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 保障信息 */
.guarantee-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 16px;
  background-color: #f8faf8;
  border-radius: 8px;
}

.guarantee-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #42493e;
}

.guarantee-icon {
  font-size: 18px;
  color: #154212;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .cart-main {
    grid-template-columns: 1fr;
  }

  .cart-right {
    position: static !important;
  }

  .right-fixed {
    position: static !important;
    width: auto;
    right: auto;
    top: auto;
  }

  .order-summary {
    margin-top: 16px;
  }

  .toolbar-sticky {
    width: calc(100vw - 32px);
  }

  .right-fixed {
    right: 16px;
  }
}

@media (max-width: 768px) {
  .cart-page {
    padding: 16px;
  }

  .page-title {
    font-size: 28px;
  }

  .top-toolbar {
    flex-direction: column;
    gap: 12px;
  }

  .toolbar-right {
    width: 100%;
    flex-wrap: wrap;
  }

  .search-box-small {
    flex: 1 1 auto;
  }

  .cart-item {
    flex-wrap: wrap;
    gap: 12px;
  }

  .item-image {
    width: 80px;
    height: 80px;
  }

  .item-info {
    flex-basis: calc(100% - 116px);
  }

  .item-bottom {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    width: 100%;
  }

  .item-actions {
    width: 100%;
    justify-content: space-between;
  }
}
</style>
