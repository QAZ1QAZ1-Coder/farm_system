<template>
  <div class="app-container" @update:user="updateUser">
    <main class="main-content">
      <!-- Profile Header Section -->
      <section class="profile-section">
        <div class="profile-card">
          <div class="profile-bg">
            <img 
              alt="fresh organic green vegetables" 
              class="bg-image" 
              src="https://images.unsplash.com/photo-1542838132-92c53300491e?w=800&q=80" 
            />
          </div>
          <div class="profile-overlay"></div>
          <div class="profile-content">
            <div class="avatar-wrapper" @click.stop>
              <el-upload
                :show-file-list="false"
                class="avatar-uploader"
                :action="uploadUrl"
                :headers="uploadHeaders()"
                name="file"
                accept="image/*"
                :on-success="handleFileUpload"
                :on-error="handleUploadError"
                :before-upload="beforeAvatarUpload"
              >
                <img 
                  alt="user avatar" 
                  class="avatar" 
                  :src="getUserAvatar(user.avatar)"
                  @error="handleAvatarError"
                />
                <div class="avatar-upload-overlay">
                  <span class="material-symbols-outlined upload-icon">photo_camera</span>
                </div>
              </el-upload>
              <div class="member-badge" v-if="user.role === 'VIP'">
                <span class="material-symbols-outlined badge-icon">workspace_premium</span>
                <span class="badge-text">VIP Member</span>
              </div>
            </div>
            <div class="user-info" @click="goToEditProfile">
              <h1 class="username">{{ user.name || user.username }}</h1>
            </div>
          </div>
        </div>
      </section>

      <!-- Quick Action Cards Grid - 我的订单 -->
      <section class="orders-section">
        <div class="section-card">
          <h3 class="section-title">
            <span class="material-symbols-outlined title-icon">receipt_long</span>
            我的订单
          </h3>
          <div class="order-grid">
            <div class="order-item" @click="goToOrders('unpaid')">
              <div class="order-icon">
                <span class="material-symbols-outlined">account_balance_wallet</span>
              </div>
              <span class="order-label">待付款</span>
              <span class="order-badge" v-if="orderStats.unpaid > 0">{{ orderStats.unpaid }}</span>
            </div>
            <div class="order-item" @click="goToOrders('unshipped')">
              <div class="order-icon">
                <span class="material-symbols-outlined">local_shipping</span>
              </div>
              <span class="order-label">待发货</span>
              <span class="order-badge" v-if="orderStats.unshipped > 0">{{ orderStats.unshipped }}</span>
            </div>
            <div class="order-item" @click="goToOrders('unreceived')">
              <div class="order-icon">
                <span class="material-symbols-outlined">package_2</span>
              </div>
              <span class="order-label">待收货</span>
              <span class="order-badge" v-if="orderStats.unreceived > 0">{{ orderStats.unreceived }}</span>
            </div>
            <div class="order-item" @click="goToOrders('unevaluated')">
              <div class="order-icon">
                <span class="material-symbols-outlined">rate_review</span>
              </div>
              <span class="order-label">待评价</span>
              <span class="order-badge" v-if="orderStats.unevaluated > 0">{{ orderStats.unevaluated }}</span>
            </div>
            <div class="order-item" @click="goToOrders('refund')">
              <div class="order-icon">
                <span class="material-symbols-outlined">assignment_return</span>
              </div>
              <span class="order-label">退换货</span>
              <span class="order-badge" v-if="orderStats.refund > 0">{{ orderStats.refund }}</span>
            </div>
          </div>
        </div>
      </section>

      <!-- Bento Layout: Account Actions & Functional Links -->
      <section class="functions-section">
        <!-- Account Actions Card -->
        <div class="account-actions-card">
          <button class="action-card switch" @click="switchAccount">
            <div class="action-icon-wrapper">
              <span class="material-symbols-outlined action-icon">switch_account</span>
            </div>
            <span class="action-label">切换账号</span>
          </button>
          <button class="action-card logout" @click="logout">
            <div class="action-icon-wrapper error-bg">
              <span class="material-symbols-outlined action-icon error-color">logout</span>
            </div>
            <span class="action-label error-color">退出账号</span>
          </button>
        </div>

        <!-- Functional Links List -->
        <div class="functional-links-card">
          <h3 class="section-title">
            <span class="material-symbols-outlined title-icon">settings</span>
            功能管理
          </h3>
          <div class="links-list">
            <a href="javascript:void(0)" class="link-item" @click="goToFavorites">
              <div class="link-left">
                <span class="material-symbols-outlined link-icon">favorite</span>
                <span class="link-text">我的收藏</span>
              </div>
              <span class="material-symbols-outlined arrow-icon">chevron_right</span>
            </a>
            <a href="javascript:void(0)" class="link-item" @click="goToFollowedShops">
              <div class="link-left">
                <span class="material-symbols-outlined link-icon">storefront</span>
                <span class="link-text">关注店铺</span>
              </div>
              <span class="material-symbols-outlined arrow-icon">chevron_right</span>
            </a>
            <a href="javascript:void(0)" class="link-item" @click="goToAddress">
              <div class="link-left">
                <span class="material-symbols-outlined link-icon">location_on</span>
                <span class="link-text">地址管理</span>
              </div>
              <span class="material-symbols-outlined arrow-icon">chevron_right</span>
            </a>
            <a href="javascript:void(0)" class="link-item" @click="goToComments">
              <div class="link-left">
                <span class="material-symbols-outlined link-icon">rate_review</span>
                <span class="link-text">评价中心</span>
              </div>
              <span class="material-symbols-outlined arrow-icon">chevron_right</span>
            </a>
            <a href="javascript:void(0)" class="link-item" @click="goToSecurity">
              <div class="link-left">
                <span class="material-symbols-outlined link-icon">security</span>
                <span class="link-text">安全设置</span>
              </div>
              <span class="material-symbols-outlined arrow-icon">chevron_right</span>
            </a>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, defineEmits } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

// 文件上传的接口地址 - 使用代理
const uploadUrl = '/api/files/upload'

// 上传请求头（携带Token）
const uploadHeaders = () => {
  const userData = JSON.parse(localStorage.getItem('system-user') || '{}')
  const headers = {}
  if (userData.token) {
    headers['Authorization'] = 'Bearer ' + userData.token
  }
  console.log('上传请求头:', headers)
  return headers
}

// 上传前的验证
const beforeAvatarUpload = (file) => {
  console.log('=== User.vue 上传前验证 ===')
  console.log('文件类型:', file.type)
  console.log('文件大小:', file.size)

  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB！')
    return false
  }

  console.log('✅ 文件验证通过')
  return true
}

// 上传失败的处理
const handleUploadError = (error, file, fileList) => {
  console.error('=== User.vue 上传失败 ===')
  console.error('错误:', error)
  console.error('文件:', file)
  console.error('文件列表:', fileList)

  try {
    // 尝试解析错误信息
    const errorObj = JSON.parse(error.message)
    ElMessage.error(errorObj.msg || '头像上传失败')
  } catch (e) {
    ElMessage.error('头像上传失败，请重试')
  }
}

// 头像加载失败处理
const handleAvatarError = (event) => {
  console.log('=== User.vue 头像加载失败 ===')
  console.log('原始头像URL:', event.target.src)
  // 替换为默认头像
  event.target.src = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  console.log('已替换为默认头像')
}

// 定义更新用户信息的事件
const emit = defineEmits(['updateUser'])

// 上传成功的处理
const handleFileUpload = (response, file, fileList) => {
  console.log('=== User.vue 头像上传 ===')
  console.log('上传响应:', response)
  console.log('文件对象:', file)
  console.log('文件列表:', fileList)

  if (response && response.code === '200' && response.data) {
    const avatarPath = response.data
    console.log('✅ 上传成功，返回的头像路径:', avatarPath)
    
    // 1. 先更新本地状态
    user.avatar = avatarPath
    console.log('✅ user.avatar 已更新:', user.avatar)
    
    // 2. 调用API保存到数据库 - 只传递id和avatar，避免覆盖其他字段
    request.put('/api/user/update', {
      id: user.id,
      avatar: avatarPath
    }).then(res => {
      console.log('=== 保存头像到数据库 ===')
      console.log('保存响应:', res)
      
      if (res.code === '200') {
        console.log('✅ 头像保存到数据库成功')
        
        // 3. 更新localStorage - 保留所有原有数据，只更新avatar
        const userData = JSON.parse(localStorage.getItem('system-user') || '{}')
        const updatedData = {
          ...userData,
          avatar: avatarPath
        }
        localStorage.setItem('system-user', JSON.stringify(updatedData))
        console.log('✅ localStorage已更新，保留了所有原有数据')
        
        // 4. 通知父组件更新用户信息
        emit('updateUser')
        console.log('✅ 已通知父组件更新用户信息')
        
        ElMessage.success('头像上传并保存成功')
      } else {
        console.error('❌ 保存头像到数据库失败:', res)
        ElMessage.error('头像上传成功，但保存失败，请重试')
      }
    }).catch(error => {
      console.error('❌ 保存头像到数据库失败:', error)
      ElMessage.error('头像上传成功，但保存失败，请重试')
    })
  } else {
    console.error('❌ 上传失败:', response)
    ElMessage.error(response.msg || '头像上传失败')
  }
}

// 用户信息
const user = reactive({
  id: null,
  username: '',
  name: '',
  avatar: '',
  role: 'USER',
  points: 0,
  loveValue: 0
})

// 订单统计
const orderStats = reactive({
  unpaid: 0,
  unshipped: 0,
  unreceived: 0,
  unevaluated: 0,
  refund: 0
})

// 获取用户信息
const loadUserInfo = () => {
  const userData = JSON.parse(localStorage.getItem('system-user') || '{}')
  console.log('=== User.vue 加载用户信息 ===')
  console.log('localStorage中的用户数据:', userData)
  console.log('头像字段:', userData.avatar)
  console.log('Token状态:', userData.token ? '存在' : '缺失')
  if (userData.token) {
    console.log('Token内容:', userData.token.substring(0, 30) + '...')
  }

  if (userData.id) {
    Object.assign(user, userData)
    console.log('赋值后的user对象:', user)

    // 从后端获取最新的用户信息
    request.get(`/api/user/selectById/${userData.id}`).then(res => {
      console.log('后端返回数据:', res)
      if (res.code === '200' && res.data) {
        console.log('后端返回的用户信息:', res.data)
        console.log('后端返回的头像:', res.data.avatar)
        console.log('后端返回的Token:', res.data.token || '无')
        console.log('后端返回的角色:', res.data.role)

        // 合并数据时保留原有的token和role（因为后端可能不返回这些）
        const updatedData = {
          ...userData,  // 保留原有的token和其他信息
          ...res.data,  // 后端返回的信息会覆盖
          token: userData.token,  // 确保token不被覆盖
          role: res.data.role || userData.role || 'USER'  // 确保role不被覆盖，默认为USER
        }
        console.log('合并后的数据:', updatedData)
        Object.assign(user, updatedData)
        console.log('更新后的user对象:', user)

        // 保存到localStorage，过滤掉null和空字符串，保留原有有效数据
        const filteredData = { ...updatedData }
        // 遍历后端返回的数据，如果值为null或空字符串，则使用原有数据
        Object.keys(res.data).forEach(key => {
          if (res.data[key] === null || res.data[key] === '' || res.data[key] === undefined) {
            // 如果后端返回的是空值，保留原有数据
            if (userData[key] !== null && userData[key] !== '' && userData[key] !== undefined) {
              filteredData[key] = userData[key]
            }
          }
        })
        localStorage.setItem('system-user', JSON.stringify(filteredData))
        console.log('✅ localStorage已更新（保留原有Token和Role，过滤空值）')
      }
    }).catch(error => {
      console.error('获取用户信息失败:', error)
    })
  } else {
    ElMessage.error('请先登录')
    router.push('/login')
  }
}

// 获取订单统计
const loadOrderStats = () => {
  if (!user.id) return
  console.log('📊 正在获取订单统计，用户ID:', user.id)
  request.get(`/api/orders/statistics/${user.id}`).then(res => {
    console.log('✅ 订单统计响应:', res)
    if (res.code === '200' && res.data) {
      Object.assign(orderStats, res.data)
      console.log('📈 更新后的订单统计:', orderStats)
    }
  }).catch(err => {
    console.error('❌ 获取订单统计失败:', err)
  })
}

// 处理头像URL
const getUserAvatar = (avatar) => {
  console.log('=== User.vue 处理头像URL ===')
  console.log('1. 传入的avatar参数:', avatar)

  if (!avatar || avatar === 'null' || avatar === 'undefined') {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }

  const avatarStr = String(avatar).trim()
  
  // 如果已经是完整URL
  if (avatarStr.startsWith('http://') || avatarStr.startsWith('https://')) {
    // 修复缺少 /api 前缀的问题
    if (avatarStr.includes('/files/') && !avatarStr.includes('/api/files/')) {
      const fixedUrl = avatarStr.replace('/files/', '/api/files/')
      console.log('修复URL（添加/api前缀）:', fixedUrl)
      return fixedUrl
    }
    return avatarStr
  }
  
  // 相对路径处理
  const baseUrl = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'
  
  if (avatarStr.startsWith('/api/files/preview/')) return `${baseUrl}${avatarStr}`
  if (avatarStr.startsWith('/api/files/')) return `${baseUrl}${avatarStr}`
  if (avatarStr.startsWith('/files/')) return `${baseUrl}/api${avatarStr}`
  
  // 文件名处理
  return `${baseUrl}/api/files/preview/${avatarStr}`
}

// 跳转到订单页面
const goToOrders = (type) => {
  console.log('📦 点击订单类型:', type)
  
  const typeMap = {
    'unpaid': '待付款',
    'unshipped': '待发货',
    'unreceived': '待收货',
    'unevaluated': '待评价',
    'refund': '退换货'
  }
  
  console.log('🎯 跳转到订单管理 -', typeMap[type] || type)
  router.push({
    path: '/orders',
    query: { type: type }
  })
}

// 切换账号
const switchAccount = () => {
  ElMessageBox.confirm('确定要切换账号吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('system-user')
    router.push('/login')
  }).catch(() => {})
}

// 退出登录
const logout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.post('/api/logout').then(() => {
      ElMessage.success('退出成功')
      localStorage.removeItem('system-user')
      router.push('/login')
    }).catch(() => {
      localStorage.removeItem('system-user')
      router.push('/login')
    })
  }).catch(() => {})
}

// 跳转到收藏页面
const goToFavorites = () => {
  console.log('点击我的收藏，跳转到收藏页面')
  router.push('/favorite')
}

// 跳转到关注店铺
const goToFollowedShops = () => {
  router.push('/followed-shops')
}

// 跳转到地址管理
const goToAddress = () => {
  router.push('/address')
}

// 跳转到评价中心
const goToComments = () => {
  router.push('/userComment')
}

// 跳转到安全设置
const goToSecurity = () => {
  router.push('/security')
}

// 跳转到编辑个人信息
const goToEditProfile = () => {
  router.push('/editProfile')
}

// 页面加载时获取数据
onMounted(() => {
  loadUserInfo()
  loadOrderStats()
})
</script>

<style scoped>
/* 全局样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 容器 */
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f8f9fa;
}

/* 主内容区 */
.main-content {
  flex: 1;
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
  width: 100%;
}

/* 个人资料卡片 */
.profile-section {
  margin-bottom: 24px;
}

.profile-card {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  background: #fff;
}

.profile-bg {
  height: 200px;
  overflow: hidden;
  position: relative;
}

.bg-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.profile-card:hover .bg-image {
  transform: scale(1.05);
}

.profile-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0, 0, 0, 0.2), rgba(0, 0, 0, 0.5));
  z-index: 1;
}

.profile-content {
  position: relative;
  z-index: 2;
  padding: 24px;
  padding-top: 60px;
  display: flex;
  align-items: center;
  gap: 20px;
  color: #fff;
}

.avatar-wrapper {
  position: absolute;
  top: -40px;
  left: 24px;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.avatar-uploader {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  overflow: hidden;
}

.avatar-uploader:hover .avatar {
  transform: scale(1.05);
}

.avatar-upload-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  cursor: pointer;
}

.avatar-uploader:hover .avatar-upload-overlay {
  opacity: 1;
}

.upload-icon {
  font-size: 24px !important;
  color: white;
  transition: transform 0.3s ease;
}

.avatar-upload-overlay:hover .upload-icon {
  transform: scale(1.2);
}

.member-badge {
  position: absolute;
  bottom: 0;
  right: 0;
  transform: translate(25%, 25%);
  background: linear-gradient(135deg, #ffd700, #ffed4e);
  color: #333;
  font-size: 10px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  gap: 2px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);
}

.badge-icon {
  font-size: 12px !important;
}

.user-info {
  flex: 1;
}

.username {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 8px;
}

.stats-wrapper {
  display: flex;
  gap: 24px;
  align-items: center;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
}

.stat-value {
  font-weight: 600;
  font-size: 16px;
}

.heart-icon {
  font-size: 16px !important;
  color: #ff4757;
}

/* 订单卡片 */
.orders-section {
  margin-bottom: 24px;
}

.section-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.title-icon {
  font-size: 20px !important;
  color: #2d5a27;
}

.order-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.order-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: transform 0.2s, color 0.2s;
  position: relative;
  padding: 4px;
}

.order-item:hover {
  transform: translateY(-2px);
  color: #2d5a27;
}

.order-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: #f0f7f0;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
  position: relative;
}

.order-item:hover .order-icon {
  background-color: rgba(45, 90, 39, 0.1);
}

.order-icon .material-symbols-outlined {
  font-size: 24px !important;
  color: #2d5a27;
}

.order-label {
  font-size: 12px;
  font-weight: 500;
  text-align: center;
}

.order-badge {
  position: absolute;
  top: -6px;
  right: -6px;
  background-color: #ff4757;
  color: white;
  font-size: 10px;
  font-weight: 700;
  padding: 1px 6px;
  border-radius: 10px;
  min-width: 18px;
  height: 18px;
  line-height: 16px;
  text-align: center;
  box-shadow: 0 2px 4px rgba(255, 71, 87, 0.4);
  z-index: 20;
  border: 2px solid #ffffff;
}

/* 功能管理区域 */
.functions-section {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 16px;
  margin-bottom: 24px;
}

.account-actions-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-card {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border: none;
  text-align: left;
  width: 100%;
}

.action-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.action-icon-wrapper {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0f7f0;
}

.error-bg {
  background-color: rgba(255, 71, 87, 0.1);
}

.action-icon {
  font-size: 20px !important;
  color: #2d5a27;
}

.error-color {
  color: #ff4757;
}

.action-label {
  font-size: 14px;
  font-weight: 500;
  flex: 1;
}

.functional-links-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.links-list {
  display: flex;
  flex-direction: column;
  gap: 1px;
  background-color: #f8f9fa;
  border-radius: 12px;
  overflow: hidden;
}

.link-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #fff;
  text-decoration: none;
  color: #333;
  transition: background-color 0.2s;
  cursor: pointer;
}

.link-item:hover {
  background-color: #f8f9fa;
}

.link-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.link-icon {
  font-size: 20px !important;
  color: #2d5a27;
}

.link-text {
  font-size: 14px;
  font-weight: 500;
}

.arrow-icon {
  font-size: 20px !important;
  color: #999;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-content {
    padding: 16px;
  }
  
  .profile-content {
    flex-direction: column;
    align-items: flex-start;
    text-align: left;
    padding-top: 80px;
  }
  
  .avatar-wrapper {
    left: 50%;
    transform: translateX(-50%);
  }
  
  .functions-section {
    grid-template-columns: 1fr;
  }
  
  .order-grid {
    grid-template-columns: repeat(5, 1fr);
  }
  
  .order-icon {
    width: 40px;
    height: 40px;
  }
  
  .order-icon .material-symbols-outlined {
    font-size: 20px !important;
  }
  
  .order-label {
    font-size: 10px;
  }
}

@media (max-width: 480px) {
  .profile-bg {
    height: 160px;
  }
  
  .profile-content {
    padding: 20px;
  }
  
  .username {
    font-size: 20px;
  }
  
  .stats-wrapper {
    gap: 16px;
  }
  
  .stat-value {
    font-size: 14px;
  }
  
  .stat-label {
    font-size: 12px;
  }
  
  .section-card {
    padding: 16px;
  }
  
  .action-card {
    padding: 12px;
  }
  
  .link-item {
    padding: 12px 16px;
  }
}
</style>