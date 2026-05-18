<template>
  <div class="followed-shops-container">
    <div class="page-header">
      <h1>关注店铺</h1>
    </div>

    <div v-if="loading" class="loading-state">
      <span class="material-symbols-outlined loading-icon">progress_activity</span>
      <p>加载中...</p>
    </div>

    <div v-else-if="shops.length === 0" class="empty-state">
      <span class="material-symbols-outlined empty-icon">storefront</span>
      <h3>暂无关注店铺</h3>
      <p>去发现更多优质商家吧！</p>
      <button class="explore-btn" @click="goToShop">去逛逛</button>
    </div>

    <div v-else class="shops-list">
      <div 
        v-for="shop in shops" 
        :key="shop.id" 
        class="shop-card"
        @click="goToFlagship(shop.merchantId)"
      >
        <div class="shop-header">
          <img 
            :src="getLogoUrl(shop.logo)" 
            :alt="shop.shopName"
            class="shop-logo"
          />
          <div class="shop-info">
            <h3 class="shop-name">{{ shop.shopName }}</h3>
            <p class="shop-desc">{{ shop.description || '暂无店铺简介' }}</p>
            <div class="shop-meta">
              <span class="shop-level">店铺等级：Lv.{{ shop.level || 1 }}</span>
              <span class="shop-time">关注时间：{{ formatDate(shop.createTime) }}</span>
            </div>
          </div>
        </div>
        
        <div class="shop-actions">
          <button class="unfollow-btn" @click.stop="handleUnfollow(shop)">
            <span class="material-symbols-outlined">heart_minus</span>
            取消关注
          </button>
          <button class="visit-btn" @click.stop="goToFlagship(shop.merchantId)">
            <span class="material-symbols-outlined">store</span>
            进店逛逛
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const shops = ref([])

const loadFollowedShops = async () => {
  loading.value = true
  try {
    const response = await request.get('/api/merchant/favorite/list')
    if (response.code == 200 || response.code == '200') {
      shops.value = response.data || []
    }
  } catch (error) {
    console.error('加载关注店铺失败:', error)
    ElMessage.error('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

const handleUnfollow = async (shop) => {
  try {
    await ElMessageBox.confirm(
      `确定要取消关注「${shop.shopName}」吗？`,
      '取消关注',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    
    await request.delete('/api/merchant/favorite/remove', {
      params: { merchantId: shop.merchantId }
    })
    
    shops.value = shops.value.filter(s => s.id !== shop.id)
    ElMessage.success('已取消关注')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消关注失败:', error)
      ElMessage.error('操作失败，请重试')
    }
  }
}

const goToFlagship = (merchantId) => {
  window.location.href = `/flagship/${merchantId}`
}

const goToShop = () => {
  router.push('/buy')
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString()
}

const getLogoUrl = (logo) => {
  if (!logo || logo === 'undefined' || logo === 'null') {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }
  
  const logoStr = String(logo).trim()
  
  if (logoStr.startsWith('http')) {
    if (logoStr.includes('/files/') && !logoStr.includes('/api/files/')) {
      return logoStr.replace('/files/', '/api/files/')
    }
    return logoStr
  }
  
  if (logoStr.startsWith('/files/')) {
    return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${logoStr}`
  }
  
  return `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${logoStr}`
}

onMounted(() => {
  loadFollowedShops()
})
</script>

<style scoped>
.followed-shops-container {
  min-height: 100vh;
  background-color: #f5f5f0;
  padding: 2rem;
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 2rem;
}

.page-header h1 {
  font-size: 1.75rem;
  font-weight: bold;
  color: #154212;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: 1rem;
}

.loading-icon {
  animation: spin 1s linear infinite;
  font-size: 3rem;
  color: #4a6544;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-icon {
  font-size: 4rem;
  color: #ccc;
}

.empty-state h3 {
  font-size: 1.25rem;
  color: #666;
}

.empty-state p {
  color: #999;
}

.explore-btn {
  padding: 0.75rem 2rem;
  background-color: #4a6544;
  color: white;
  border: none;
  border-radius: 9999px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.explore-btn:hover {
  background-color: #3a5534;
  transform: translateY(-2px);
}

.shops-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.shop-card {
  background-color: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 2px 12px rgba(74, 101, 68, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: flex-start;
  gap: 1.5rem;
}

.shop-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(74, 101, 68, 0.15);
}

.shop-header {
  flex: 1;
  display: flex;
  align-items: flex-start;
  gap: 1.5rem;
}

.shop-logo {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  background-color: #f0f0f0;
  border: 2px solid #f0f5f0;
  flex-shrink: 0;
}

.shop-info {
  flex: 1;
}

.shop-name {
  font-size: 1.25rem;
  font-weight: bold;
  color: #154212;
  margin-bottom: 0.5rem;
}

.shop-desc {
  font-size: 0.875rem;
  color: #666;
  line-height: 1.5;
  margin-bottom: 0.75rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.shop-meta {
  display: flex;
  gap: 1.5rem;
  font-size: 0.875rem;
  color: #999;
}

.shop-level {
  color: #15803d;
  font-weight: 500;
}

.shop-actions {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  flex-shrink: 0;
  min-width: 120px;
}

.unfollow-btn,
.visit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.25rem;
  padding: 0.625rem 1.25rem;
  border: none;
  border-radius: 9999px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.875rem;
  width: 100%;
}

.unfollow-btn {
  background-color: #fff5f5;
  color: #dc2626;
}

.unfollow-btn:hover {
  background-color: #fee2e2;
}

.visit-btn {
  background-color: #f0f5f0;
  color: #4a6544;
}

.visit-btn:hover {
  background-color: #4a6544;
  color: white;
}
</style>
