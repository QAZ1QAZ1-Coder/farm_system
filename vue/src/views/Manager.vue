<template>
  <div class="manager-container">
    <div class="layout-wrapper">
      <AdminSideNav v-if="isAdmin" :collapsed="sidebarCollapsed" @toggle="toggleSidebar" />
      <MerchantSideNav v-else-if="isMerchant" :collapsed="sidebarCollapsed" @toggle="toggleSidebar" />

      <div class="overlay" v-if="showOverlay" @click="closeSidebar"></div>

      <main class="main-content-area" :class="{ 'has-sidebar': isAdmin || isMerchant }">
        <header class="top-header" v-show="!$route.meta.hideHeader">
          <div class="header-left">
            <button class="menu-toggle-btn" @click="toggleSidebar" v-if="isAdmin || isMerchant">
              <span class="material-symbols-outlined">{{ sidebarCollapsed ? 'menu' : 'close' }}</span>
            </button>
            <span class="logo">禾作计划</span>
            <nav class="main-nav" v-if="!isAdmin && !isMerchant">
              <router-link to="/home" class="nav-link">首页</router-link>
              <router-link to="/buy" class="nav-link mall-nav-link">商城</router-link>
              <router-link to="/user-notice" class="nav-link">助农公告</router-link>
            </nav>
            <div class="global-search-wrapper" v-if="!isAdmin && !isMerchant">
              <span class="material-symbols-outlined global-search-icon">search</span>
              <input
                class="global-search-input"
                placeholder="搜索商品、店铺..."
                type="text"
                v-model="globalSearchQuery"
                @keyup.enter="handleGlobalSearch"
              />
            </div>
          </div>

          <div class="header-right">
            <div class="location-info" @click="refreshLocation" v-if="!isAdmin && !isMerchant" :title="'当前位置: ' + locationText">
              <span class="material-symbols-outlined location-icon">location_on</span>
              <span class="location-text">{{ locationText }}</span>
              <span class="material-symbols-outlined refresh-icon" v-if="!isLocating">refresh</span>
              <span class="loading-spinner" v-else></span>
            </div>
            <div class="action-buttons">
              <button v-if="data.user.id || data.merchant.id" class="icon-btn message-btn" @click="goToMessages" :title="'消息中心'">
                <span class="material-symbols-outlined">notifications</span>
                <span v-if="unreadCount > 0" class="unread-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
              </button>
              <button v-if="!isAdmin && !isMerchant && data.user.id" class="icon-btn" @click="goToCart">
                <span class="material-symbols-outlined">shopping_cart</span>
                <span v-if="cartCount > 0" class="unread-badge cart-badge">{{ cartCount > 99 ? '99+' : cartCount }}</span>
              </button>
            </div>
            <div v-if="data.user.id || data.merchant.id" class="user-info" @click="goToUserCenter">
              <img
                class="user-avatar"
                :src="displayAvatar"
                alt=""
                onerror="this.src='https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
              >
              <span class="user-name">{{ displayName }}</span>
            </div>
            <div v-else class="login-btn" @click="goToLogin">
              <span class="material-symbols-outlined">person</span>
              <span class="login-text">登录</span>
            </div>
          </div>
        </header>

        <div class="page-content" :class="{
          'admin-content': isAdmin,
          'merchant-content': isMerchant,
          'user-content': !isAdmin && !isMerchant
        }">
          <router-view @updateUser="updateUser" />
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { reactive, computed, onMounted, onUnmounted, ref, provide, watch } from "vue";
import { useRoute } from 'vue-router';
import router from "@/router";
import { ElMessage } from "element-plus";
import AdminSideNav from '@/components/AdminSideNav.vue'
import MerchantSideNav from '@/components/MerchantSideNav.vue'
import request from '@/utils/request'

const route = useRoute()

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  merchant: JSON.parse(localStorage.getItem('system-merchant') || '{}')
})

const locationText = ref('获取位置中...')
const isLocating = ref(false)
const unreadCount = ref(0)
const cartCount = ref(0)
let refreshInterval = null
let unreadCountInterval = null
let cartCountInterval = null

const sidebarCollapsed = ref(true)
const isMobile = ref(false)
const globalSearchQuery = ref('')

const showOverlay = computed(() => {
  return isMobile.value && !sidebarCollapsed.value && (isAdmin.value || isMerchant.value)
})

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
  if (!isMobile.value) {
    sidebarCollapsed.value = true
  }
}

const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

const closeSidebar = () => {
  sidebarCollapsed.value = true
}

provide('sidebarCollapsed', sidebarCollapsed)
provide('toggleSidebar', toggleSidebar)
provide('isMobile', isMobile)

const isAdmin = computed(() => {
  return data.user.role === 'ADMIN'
})
const isMerchant = computed(() => {
  return data.merchant.role === 'MERCHANT'
})

const displayName = computed(() => {
  if (data.merchant.role === 'MERCHANT' && data.merchant.shopName) {
    return data.merchant.shopName
  }
  if (data.user.role === 'ADMIN') {
    return data.user.name || '管理员'
  }
  return data.user.name || ''
})

const displayAvatar = computed(() => {
  if (data.merchant.role === 'MERCHANT' && data.merchant.logo) {
    return getUserAvatar(data.merchant.logo)
  }
  return getUserAvatar(data.user.avatar)
})

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
  
  if (data.merchant?.id && !route.path.startsWith('/merchant')) {
    router.push('/merchant/home')
  }
  initLocation()
  
  if (data.user.id || data.merchant.id) {
    fetchUnreadCount()
    unreadCountInterval = setInterval(fetchUnreadCount, 30000)
    
    if (data.user.id && !isAdmin.value && !isMerchant.value) {
      fetchCartCount()
      cartCountInterval = setInterval(fetchCartCount, 30000)
    }
  } else {
    console.warn('【Manager】组件挂载，但用户/商家ID为空，无法获取未读消息')
  }
  
  window.addEventListener('unreadCountChanged', (event) => {
    const newCount = event.detail
    if (newCount !== undefined && newCount !== unreadCount.value) {
      unreadCount.value = newCount
      console.log('【Manager】同步未读数:', newCount)
    }
  })
  
  refreshInterval = setInterval(() => {
    const newUser = JSON.parse(localStorage.getItem('system-user') || '{}')
    const newMerchant = JSON.parse(localStorage.getItem('system-merchant') || '{}')
    
    if (newUser.avatar !== data.user.avatar || 
        newMerchant.logo !== data.merchant.logo) {
      data.user = { ...newUser }
      data.merchant = { ...newMerchant }
    }
  }, 3000)
})

onUnmounted(() => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
  }
  if (unreadCountInterval) {
    clearInterval(unreadCountInterval)
  }
  if (cartCountInterval) {
    clearInterval(cartCountInterval)
  }
  window.removeEventListener('resize', checkMobile)
})

const initLocation = async () => {
  const cachedLocation = localStorage.getItem('userLocation')
  if (cachedLocation) {
    locationText.value = cachedLocation
  }
  // 尝试获取位置信息，但不强制要求
  try {
    await getCurrentLocation()
  } catch (error) {
    console.log('位置获取失败，使用缓存位置:', locationText.value)
  }
}

const getCurrentLocation = () => {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      locationText.value = '定位不支持'
      reject(new Error('浏览器不支持地理定位'))
      return
    }

    navigator.geolocation.getCurrentPosition(
      async (position) => {
        const { latitude, longitude } = position.coords
        try {
          const address = await reverseGeocode(latitude, longitude)
          locationText.value = address
          localStorage.setItem('userLocation', address)
          resolve(address)
        } catch (error) {
          locationText.value = `${latitude.toFixed(2)}, ${longitude.toFixed(2)}`
          resolve(locationText.value)
        }
      },
      (error) => {
        console.error('获取位置失败:', error)
        let errorMsg = '定位失败'
        switch(error.code) {
          case error.PERMISSION_DENIED:
            errorMsg = '请允许定位权限'
            break
          case error.POSITION_UNAVAILABLE:
            errorMsg = '无法获取位置'
            break
          case error.TIMEOUT:
            errorMsg = '定位超时'
            break
        }
        locationText.value = errorMsg
        reject(error)
      },
      {
        enableHighAccuracy: true,
        timeout: 10000,
        maximumAge: 300000
      }
    )
  })
}

const reverseGeocode = (latitude, longitude) => {
  return new Promise((resolve, reject) => {
    const url = `/api/location/reverse?lat=${latitude}&lng=${longitude}`
    
    request.get(url)
      .then(data => {
        console.log('后端逆地理编码响应:', data)
        if (data.code === '200' || data.code === 200) {
          const address = data.data
          if (address && typeof address === 'string' && address.length > 2) {
            resolve(address)
          } else if (address && address.address) {
            resolve(address.address)
          } else if (address && address.city) {
            const district = address.district || address.area || ''
            resolve(district ? `${address.city}${district}` : address.city)
          } else {
            resolve('定位成功')
          }
        } else {
          resolve('定位成功')
        }
      })
      .catch(err => {
        console.error('逆地理编码失败，使用备用方案:', err)
        resolve(`${latitude.toFixed(4)}, ${longitude.toFixed(4)}`)
      })
  })
}

const refreshLocation = async () => {
  if (isLocating.value) return
  
  isLocating.value = true
  locationText.value = '定位中...'
  
  try {
    await getCurrentLocation()
    ElMessage.success({ message: '定位成功', duration: 1500 })
  } catch (error) {
    ElMessage.error({ message: '定位失败', duration: 2000 })
  } finally {
    isLocating.value = false
  }
}

const updateUser = () => {
  data.user = JSON.parse(localStorage.getItem('system-user') || '{}')
  data.merchant = JSON.parse(localStorage.getItem('system-merchant') || '{}')
  fetchUnreadCount()
}

const goToUserCenter = () => {
  if (isAdmin.value) {
    router.push('/admin/profile')
  } else if (isMerchant.value) {
    router.push('/merchant/shop')
  } else {
    router.push('/user')
  }
}

const getUserAvatar = (avatar) => {
  console.log('Manager.vue - 处理头像URL:', avatar)

  if (!avatar || avatar === 'null' || avatar === 'undefined') {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }

  const baseUrl = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'
  const avatarStr = String(avatar).trim()

  // 处理完整URL
  if (avatarStr.startsWith('http://') || avatarStr.startsWith('https://')) {
    // 提取文件路径部分
    if (avatarStr.includes('/api/files/')) {
      const filePath = avatarStr.substring(avatarStr.indexOf('/api/files/'))
      console.log('Manager.vue - 修复URL（提取路径）:', baseUrl + filePath)
      return baseUrl + filePath
    }
    if (avatarStr.includes('/files/')) {
      let filePath = avatarStr.substring(avatarStr.indexOf('/files/'))
      if (!filePath.startsWith('/api/')) {
        filePath = '/api' + filePath
      }
      console.log('Manager.vue - 修复URL（添加/api前缀）:', baseUrl + filePath)
      return baseUrl + filePath
    }
    return avatarStr
  }

  // 处理相对路径 - 优先检测 /api/files/preview/
  if (avatarStr.startsWith('/api/files/preview/')) {
    console.log('Manager.vue - 已有/api/files/preview/前缀:', baseUrl + avatarStr)
    return baseUrl + avatarStr
  }
  if (avatarStr.startsWith('/api/files/')) {
    return `${baseUrl}${avatarStr}`
  }
  
  if (avatarStr.startsWith('/files/')) {
    return `${baseUrl}/api${avatarStr}`
  }

  console.log('Manager.vue - 拼接预览路径:', `${baseUrl}/api/files/preview/${avatarStr}`)
  return `${baseUrl}/api/files/preview/${avatarStr}`
}

const goToCart = () => {
  router.push('/cart')
}

const handleGlobalSearch = () => {
  const query = globalSearchQuery.value.trim()
  console.log('【全局搜索】触发搜索:', query)
  
  // 无论是否有搜索词，都跳转到商城页
  router.push({ path: '/buy', query: { search: query } })
  globalSearchQuery.value = ''
  
  if (query) {
    console.log('【全局搜索】已跳转到商城页面，搜索关键词:', query)
  } else {
    console.log('【全局搜索】已跳转到商城页面，显示全部商品')
  }
}

const goToMessages = () => {
  if (isAdmin.value) {
    router.push('/admin/messages')
  } else if (isMerchant.value) {
    router.push('/merchant/messages')
  } else {
    router.push('/user-messages')
  }
}

const fetchUnreadCount = async () => {
  try {
    const userStr = localStorage.getItem('system-user')
    const merchantStr = localStorage.getItem('system-merchant')
    const user = userStr ? JSON.parse(userStr) : {}
    const merchant = merchantStr ? JSON.parse(merchantStr) : {}
    
    console.log('【未读消息统计】开始获取，角色信息:', {
      isAdmin: isAdmin.value,
      isMerchant: isMerchant.value,
      userId: data.user?.id,
      merchantId: data.merchant?.id,
      hasUserToken: !!user.token,
      hasMerchantToken: !!merchant.token
    })
    
    if (isAdmin.value) {
      if (!user.id || !user.token) {
        console.warn('【未读消息统计】管理员未登录或token为空，跳过请求')
        return
      }
      const url = '/api/message/admin/unreadCount'
      console.log('【未读消息统计】管理员API:', url)
      const res = await request.get(url)
      console.log('【未读消息统计】API响应:', res)
      
      if (res.code === '200' && res.data !== undefined) {
        const oldCount = unreadCount.value
        unreadCount.value = res.data
        console.log(`【未读消息统计】更新成功: ${oldCount} -> ${res.data}`)
      } else {
        console.warn('【未读消息统计】响应格式异常:', res)
      }
    } else if (isMerchant.value) {
      if (!merchant.id || !merchant.token) {
        console.warn('【未读消息统计】商家未登录或token为空，跳过请求')
        return
      }
      const url = '/api/message/merchant/unreadCount'
      console.log('【未读消息统计】商家API:', url)
      const res = await request.get(url)
      console.log('【未读消息统计】API响应:', res)
      
      if (res.code === '200' && res.data !== undefined) {
        const oldCount = unreadCount.value
        unreadCount.value = res.data
        console.log(`【未读消息统计】更新成功: ${oldCount} -> ${res.data}`)
      } else {
        console.warn('【未读消息统计】响应格式异常:', res)
      }
    } else {
      if (!user.id || !user.token) {
        console.warn('【未读消息统计】用户未登录或token为空，跳过请求')
        return
      }
      const url = '/api/message/user/unreadCount'
      console.log('【未读消息统计】用户API:', url)
      const res = await request.get(url)
      console.log('【未读消息统计】API响应:', res)
      
      if (res.code === '200' && res.data !== undefined) {
        const oldCount = unreadCount.value
        unreadCount.value = res.data
        console.log(`【未读消息统计】更新成功: ${oldCount} -> ${res.data}`)
      } else {
        console.warn('【未读消息统计】响应格式异常:', res)
      }
    }
  } catch (error) {
    if (error.response?.status === 401) {
      console.warn('【未读消息统计】认证失败，token可能已过期，跳过此次获取')
    } else if (error.message !== 'TOKEN_EXPIRED') {
      console.error('【未读消息统计】获取失败:', error)
    }
  }
}

const fetchCartCount = async () => {
  try {
    const user = JSON.parse(localStorage.getItem('system-user') || '{}')
    if (!user.id) return
    
    const res = await request.get(`/api/cart/selectByUserId/${user.id}`)
    
    if (res.code === '200' && res.data) {
      const items = Array.isArray(res.data) ? res.data : (res.data.list || [])
      cartCount.value = items.length
    }
  } catch (error) {
    console.error('获取购物车数量失败:', error)
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.manager-container {
  height: 100vh;
  background-color: #f5f7f6;
  width: 100%;
  overflow: hidden;
}

.layout-wrapper {
  display: flex;
  height: 100vh;
  width: 100%;
  overflow: hidden;
}

.overlay {
  display: none;
}

.main-content-area {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100%;
  box-sizing: border-box;
  overflow: hidden;
}

.main-content-area.has-sidebar {
  margin-left: 220px;
}

.top-header {
  height: 64px;
  min-height: 64px;
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(24px);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  border-bottom: 1px solid #eef2ee;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  z-index: 100;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.menu-toggle-btn {
  display: none;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border: none;
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  color: #0f5c2e;
  transition: background-color 0.2s;
}

.menu-toggle-btn:hover {
  background-color: rgba(15, 92, 46, 0.08);
}

.menu-toggle-btn .material-symbols-outlined {
  font-size: 24px;
}

.main-nav {
  display: flex;
  align-items: center;
  gap: 2rem;
}

.nav-link {
  padding: 0.5rem 1rem;
  color: #0f5c2e;
  text-decoration: none;
  font-weight: 500;
  border-radius: 8px;
  transition: all 0.3s ease;
  position: relative;
}

.nav-link:hover {
  background-color: rgba(15, 92, 46, 0.08);
}

.nav-link.router-link-active {
  font-weight: 600;
  background-color: rgba(15, 92, 46, 0.08);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.logo {
  font-size: 1.25rem;
  font-weight: 900;
  color: #0f5c2e;
  font-family: 'Epilogue', sans-serif;
  letter-spacing: -0.025em;
  white-space: nowrap;
}

.location-info {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 20px;
  background-color: rgba(15, 92, 46, 0.06);
  cursor: pointer;
  transition: all 0.3s ease;
  max-width: 200px;
}

.location-info:hover {
  background-color: rgba(15, 92, 46, 0.12);
}

.location-icon {
  font-size: 18px !important;
  color: #0f5c2e;
}

.location-text {
  font-size: 13px;
  font-weight: 500;
  color: #4b5563;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 130px;
}

.refresh-icon {
  font-size: 14px !important;
  color: #6b7280;
  transition: transform 0.3s ease;
}

.location-info:hover .refresh-icon {
  transform: rotate(180deg);
}

.loading-spinner {
  width: 14px;
  height: 14px;
  border: 2px solid rgba(15, 92, 46, 0.2);
  border-top-color: #0f5c2e;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.global-search-wrapper {
  display: none;
  position: relative;
  flex: 2;
  min-width: 600px;
  max-width: 800px;
  margin: 0 1rem;
}

@media (min-width: 768px) {
  .global-search-wrapper {
    display: block;
  }
}

@media (min-width: 1024px) {
  .global-search-wrapper {
    flex: 3;
    max-width: 1000px;
  }
}

.global-search-icon {
  position: absolute;
  left: 1rem;
  top: 50%;
  transform: translateY(-50%);
  color: #9ca3af;
  font-size: 1.4rem;
  pointer-events: none;
}

.global-search-input {
  width: 100%;
  padding: 0.75rem 1.25rem 0.75rem 3rem;
  background-color: #f5f7f6;
  border: 2px solid #e8ebe9;
  border-radius: 24px;
  font-size: 1rem;
  outline: none;
  transition: all 0.25s ease;
  color: #191c1d;
}

.global-search-input::placeholder {
  color: #9ca3af;
  font-size: 0.95rem;
}

.global-search-input:focus {
  background-color: white;
  border-color: #0f5c2e;
  box-shadow: 0 4px 12px rgba(15, 92, 46, 0.12);
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.icon-btn {
  padding: 8px;
  color: #0f5c2e;
  background: transparent;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  transition: background-color 0.2s;
  position: relative;
}

.icon-btn:hover {
  background-color: rgba(15, 92, 46, 0.08);
}

.icon-btn .material-symbols-outlined {
  font-size: 22px;
}

.message-btn {
  position: relative;
}

.unread-badge {
  position: absolute;
  top: 2px;
  right: 2px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  background-color: #ef4444;
  color: white;
  font-size: 11px;
  font-weight: 700;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  border: 2px solid white;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px;
  border-radius: 24px;
  transition: all 0.2s ease;
  background-color: transparent;
  cursor: pointer;
}

.user-info:hover {
  background-color: rgba(15, 92, 46, 0.08);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid rgba(15, 92, 46, 0.2);
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  white-space: nowrap;
}

.login-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border-radius: 24px;
  transition: all 0.2s ease;
  background-color: transparent;
  cursor: pointer;
  border: 2px solid rgba(15, 92, 46, 0.2);
  color: #0f5c2e;
  font-weight: 500;
}

.login-btn:hover {
  background-color: rgba(15, 92, 46, 0.08);
  border-color: rgba(15, 92, 46, 0.3);
}

.login-btn .material-symbols-outlined {
  font-size: 18px;
}

.login-text {
  font-size: 14px;
}

.page-content {
  flex: 1;
  padding: 24px;
  background-color: #f5f7f6;
  overflow-y: auto;
  overflow-x: hidden;
  width: 100%;
  box-sizing: border-box;
}

.admin-content,
.merchant-content,
.user-content {
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}

@media (max-width: 768px) {
  .menu-toggle-btn {
    display: flex;
  }

  .main-content-area {
    margin-left: 0;
  }

  .overlay {
    display: block;
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: rgba(0, 0, 0, 0.5);
    z-index: 998;
    transition: opacity 0.3s ease;
  }

  .page-content {
    padding: 16px;
  }

  .top-header {
    padding: 0 16px;
  }

  .user-name {
    display: none;
  }

  .location-info {
    display: none;
  }

  .logo {
    font-size: 1.1rem;
  }

  .header-left {
    gap: 12px;
  }
}

@media (max-width: 480px) {
  .page-content {
    padding: 12px;
  }

  .top-header {
    padding: 0 12px;
    height: 56px;
  }

  .page-content {
    min-height: calc(100vh - 56px);
  }
}
</style>
