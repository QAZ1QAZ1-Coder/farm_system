<template>
  <div class="merchant-page">
    <div class="page-container">
      <PageHeader title="店铺信息" description="在这里更新您的品牌信息、业务状态并管理店铺的高级设置。">
      </PageHeader>

    <div class="bento-grid">
      <!-- 左侧栏：店铺标识和经营状态 -->
      <div class="left-column">
        <!-- 店铺标识 -->
        <section class="card">
          <h3 class="card-title">店铺标识</h3>
          <div class="store-logo-container">
            <div class="logo-wrapper">
              <img 
                class="logo-image" 
                :src="merchantAvatar" 
                :alt="merchant.shopName + '的店铺标志'" 
              />
              <button class="upload-overlay" @click="triggerFileInput">
                <span class="material-symbols-outlined">cloud_upload</span>
                <span>更新标志</span>
              </button>
              <input 
                type="file" 
                ref="fileInput" 
                accept="image/*" 
                style="display: none" 
                @change="handleFileUpload"
              />
            </div>
            <p class="upload-hint">推荐尺寸 500x500px<br />支持 JPG, PNG 格式</p>
          </div>
        </section>
      </div>

      <!-- 右侧栏：基本资料和高级设置 -->
      <div class="right-column">
        <!-- VIP会员状态 -->
        <div v-if="isVipMember" class="vip-card">
          <div class="vip-card-glow"></div>
          <div class="vip-header">
            <div class="vip-left">
              <div class="vip-icon">
                <span class="material-symbols-outlined filled">workspace_premium</span>
              </div>
              <div class="vip-info">
                <h4 class="vip-title">VIP 商家</h4>
                <p class="vip-expire">有效期至 {{ vipExpireTime }}</p>
              </div>
            </div>
            <button class="renew-btn" @click="$router.push('/merchant/vip')">
              <span class="material-symbols-outlined">autorenew</span>
              续费
            </button>
          </div>
          <div class="vip-divider"></div>
          <div class="vip-benefits">
            <div class="benefit-item">
              <span class="benefit-icon"><span class="material-symbols-outlined">trending_down</span></span>
              <div class="benefit-content">
                <span class="benefit-label">佣金优惠</span>
                <span class="benefit-value">{{ vipRate }}%</span>
              </div>
            </div>
            <div class="benefit-item">
              <span class="benefit-icon"><span class="material-symbols-outlined">speed</span></span>
              <div class="benefit-content">
                <span class="benefit-label">商品审核</span>
                <span class="benefit-value">优先处理</span>
              </div>
            </div>
            <div class="benefit-item">
              <span class="benefit-icon"><span class="material-symbols-outlined">support_agent</span></span>
              <div class="benefit-content">
                <span class="benefit-label">专属客服</span>
                <span class="benefit-value">1对1支持</span>
              </div>
            </div>
            <div class="benefit-item">
              <span class="benefit-icon"><span class="material-symbols-outlined">insights</span></span>
              <div class="benefit-content">
                <span class="benefit-label">数据报告</span>
                <span class="benefit-value">深度分析</span>
              </div>
            </div>
            <div class="benefit-item">
              <span class="benefit-icon"><span class="material-symbols-outlined">storefront</span></span>
              <div class="benefit-content">
                <span class="benefit-label">店铺展示</span>
                <span class="benefit-value">置顶推荐</span>
              </div>
            </div>
            <div class="benefit-item">
              <span class="benefit-icon"><span class="material-symbols-outlined">local_shipping</span></span>
              <div class="benefit-content">
                <span class="benefit-label">物流通道</span>
                <span class="benefit-value">绿色优先</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 非VIP提示 -->
        <div v-else class="non-vip-card" @click="$router.push('/merchant/vip')">
          <div class="non-vip-left">
            <div class="non-vip-icon">
              <span class="material-symbols-outlined">workspace_premium</span>
            </div>
            <div>
              <h4 class="non-vip-title">升级为 VIP 商家</h4>
              <p class="non-vip-desc">佣金从 8% 降至 6%，享受更多专属权益</p>
            </div>
          </div>
          <button class="upgrade-btn" @click.stop="$router.push('/merchant/vip')">立即开通</button>
        </div>

        <!-- 企业认证状态 -->
        <div class="verify-card">
          <div class="verify-left">
            <div class="verify-icon">
              <span class="material-symbols-outlined filled">verified</span>
            </div>
            <div>
              <h4 class="verify-title">企业认证已通过</h4>
              <p class="verify-desc">您已获得 100% 信任权重，并开启专属物流绿色通道</p>
            </div>
          </div>
          <button class="verify-btn" @click="$router.push('/merchant/vip')">查看权益</button>
        </div>

        <!-- 基本资料表单 -->
        <section class="card">
          <div class="form-header">
            <h3 class="card-title">基本资料</h3>
            <span class="form-subtitle">Merchant profile details provided during registration.</span>
          </div>
          <div class="form-grid">
            <div class="form-field">
              <label class="form-label">店铺名称</label>
              <input 
                class="form-input" 
                type="text" 
                v-model="formData.shopName" 
              />
            </div>
            <div class="form-field">
              <label class="form-label">联系人</label>
              <input 
                class="form-input" 
                type="text" 
                v-model="formData.contactName" 
              />
            </div>
            <div class="form-field">
              <label class="form-label">身份证号</label>
              <input
                class="form-input"
                type="text"
                v-model="formData.idCard"
                placeholder="请输入身份证号码"
              />
            </div>
            <div class="form-field">
              <label class="form-label">联系电话</label>
              <input 
                class="form-input" 
                type="text" 
                v-model="formData.phone" 
              />
            </div>
            <div class="form-field">
              <label class="form-label">电子邮箱</label>
              <input 
                class="form-input" 
                type="email" 
                v-model="formData.email" 
              />
            </div>
            <div class="form-field">
              <label class="form-label">注册日期</label>
              <input 
                class="form-input readonly" 
                type="text" 
                :value="registerDate" 
                readonly 
              />
            </div>
            <div class="form-field full-width">
              <label class="form-label">商家简介</label>
              <textarea 
                class="form-textarea" 
                rows="3" 
                placeholder="请输入店铺详细介绍..." 
                v-model="formData.description"
              ></textarea>
            </div>
          </div>
        </section>


        <!-- 保存按钮 -->
        <div class="save-action">
          <button class="save-btn" @click="saveChanges">
            <span class="material-symbols-outlined">save</span>
            保存所有更改
          </button>
        </div>
      </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { PageHeader } from '@/components/common'
import request from '@/utils/request'
import { getAvatarUrl } from '@/utils/image'

// 响应式数据
const merchant = ref(JSON.parse(localStorage.getItem('system-merchant') || '{}'))
const formData = ref({
  shopName: '',
  contactName: '',
  idCard: '',
  phone: '',
  email: '',
  description: ''
})
const fileInput = ref(null)

// 计算属性
const merchantAvatar = computed(() => {
  console.log('=== 计算商家头像 ===')
  console.log('merchant.value:', merchant.value)
  console.log('merchant.value.logo:', merchant.value?.logo)

  if (!merchant.value || !merchant.value.logo || merchant.value.logo === 'undefined' || merchant.value.logo === 'null' || merchant.value.logo === '') {
    console.log('使用默认头像')
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }

  const avatarUrl = getAvatarUrl(merchant.value.logo)
  console.log('处理后的头像URL:', avatarUrl)
  return avatarUrl
})

const registerDate = computed(() => {
  console.log('=== 计算注册日期 ===')
  console.log('merchant.value:', merchant.value)
  console.log('merchant.value.createTime:', merchant.value.createTime)
  
  if (merchant.value && merchant.value.createTime) {
    try {
      const date = new Date(merchant.value.createTime)
      console.log('创建的Date对象:', date)
      console.log('是否为有效日期:', isNaN(date.getTime()) ? '无效' : '有效')
      if (!isNaN(date.getTime())) {
        const formattedDate = date.toISOString().split('T')[0]
        console.log('格式化后的日期:', formattedDate)
        return formattedDate
      }
    } catch (error) {
      console.error('日期格式化错误:', error)
    }
  }
  console.log('返回空字符串')
  return ''
})

const isVipMember = computed(() => {
  if (!merchant.value) return false
  const vipStatus = merchant.value.vipStatus
  if (vipStatus === 1 || vipStatus === '1') {
    if (merchant.value.vipExpireTime) {
      const expireDate = new Date(merchant.value.vipExpireTime)
      return expireDate > new Date()
    }
    return true
  }
  return false
})

const vipRate = computed(() => {
  if (isVipMember.value) return '6'
  return '8'
})

const vipExpireTime = computed(() => {
  if (!merchant.value || !merchant.value.vipExpireTime) return ''
  try {
    const date = new Date(merchant.value.vipExpireTime)
    if (!isNaN(date.getTime())) {
      return date.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
    }
  } catch (e) {
    console.error('VIP到期时间格式化错误:', e)
  }
  return ''
})

// 生命周期
onMounted(() => {
  loadMerchantData()
})

// 方法
const loadMerchantData = () => {
  if (merchant.value) {
    formData.value = {
      shopName: merchant.value.shopName || '',
      contactName: merchant.value.username || '',
      idCard: merchant.value.idCard || '',
      phone: merchant.value.phone || '',
      email: merchant.value.email || '',
      description: merchant.value.description || ''
    }
    
  }
}

// 仅在用户主动保存时调用API更新数据
const saveChanges = async () => {
  try {
    // 调用API更新商家信息 - 使用后端正确的字段名
    const updateData = {
      shopName: formData.value.shopName,
      username: formData.value.contactName,
      idCard: formData.value.idCard,
      phone: formData.value.phone,
      email: formData.value.email,
      description: formData.value.description,
      logo: merchant.value.logo
    }
    
    console.log('=== 保存商家信息 ===')
    console.log('提交的数据:', updateData)
    console.log('联系人字段:', { username: formData.value.contactName })
    
    const response = await request.put('/api/merchant/info', updateData)
    if (response.code === '200') {
      merchant.value.shopName = formData.value.shopName
      merchant.value.username = formData.value.contactName
      merchant.value.idCard = formData.value.idCard
      merchant.value.phone = formData.value.phone
      merchant.value.email = formData.value.email
      merchant.value.description = formData.value.description
      localStorage.setItem('system-merchant', JSON.stringify(merchant.value))
      
      ElMessage.success('保存成功')
    } else {
      ElMessage.error(response.msg || '保存失败')
    }
  } catch (error) {
    console.error('保存商家信息失败:', error)
    merchant.value.shopName = formData.value.shopName
    merchant.value.username = formData.value.contactName
    merchant.value.idCard = formData.value.idCard
    merchant.value.phone = formData.value.phone
    merchant.value.email = formData.value.email
    merchant.value.description = formData.value.description
    merchant.value.isOpen = isOpen.value
    localStorage.setItem('system-merchant', JSON.stringify(merchant.value))
    ElMessage.warning('服务器连接失败，但已保存到本地')
  }
}

const triggerFileInput = () => {
  fileInput.value?.click()
}

const handleFileUpload = async (event) => {
  const file = event.target.files[0]
  if (file) {
    const uploadFormData = new FormData()
    uploadFormData.append('file', file)

    try {
      ElMessage.info('正在上传图片...')

      const uploadResponse = await request.post('/api/files/upload', uploadFormData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })

      if (uploadResponse.code === '200') {
        const logoUrl = uploadResponse.data

        merchant.value.logo = logoUrl

        ElMessage.info('正在保存店铺信息...')

        const updateData = {
          id: merchant.value.id,
          shopName: formData.value.shopName,
          username: formData.value.contactName,
          phone: formData.value.phone,
          email: formData.value.email,
          description: formData.value.description,
          logo: logoUrl
        }

        const saveResponse = await request.put('/api/merchant/info', updateData)

        if (saveResponse.code === '200') {
          localStorage.setItem('system-merchant', JSON.stringify(merchant.value))
          ElMessage.success('店铺标志更新并保存成功')
        } else {
          ElMessage.warning('图片已上传但保存失败，请手动点击保存')
        }
      }
    } catch (error) {
      ElMessage.error('上传失败，请重试')
      console.error('上传失败:', error)
    }

    if (fileInput.value) {
      fileInput.value.value = ''
    }
  }
}

// 从API加载商家信息
const loadMerchantInfo = async () => {
  try {
    console.log('=== 开始加载商家信息 ===')
    const response = await request.get('/api/merchant/info')
    console.log('完整响应:', response)
    console.log('响应数据:', response.data)
    console.log('响应数据是否包含createTime:', response.data && 'createTime' in response.data)
    
    if (response.code === '200' && response.data) {
      // 添加role字段，确保路由守卫通过，同时保留token
      merchant.value = {
        ...merchant.value, // 保留原始merchant中的token
        ...response.data,
        role: 'MERCHANT'
      }
      
      // 更新formData，确保表单显示数据
      formData.value = {
        shopName: response.data.shopName || '',
        contactName: response.data.username || '',
        idCard: response.data.idCard || '',
        phone: response.data.phone || '',
        email: response.data.email || '',
        description: response.data.description || ''
      }
      
      localStorage.setItem('system-merchant', JSON.stringify(merchant.value))
    }
  } catch (error) {
    console.error('加载商家信息失败:', error)
  }
}

// 页面加载时获取商家信息
onMounted(() => {
  console.log('页面加载，开始获取商家信息...')
  loadMerchantInfo()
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

/* 网格布局 */
.bento-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
}

@media (min-width: 1024px) {
  .bento-grid {
    grid-template-columns: 1fr 2fr;
  }
}

.left-column,
.right-column {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 卡片样式 */
.card {
  background-color: var(--surface-container-lowest);
  padding: 32px;
  border-radius: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(195, 200, 189, 0.05);
}

.card-title {
  font-size: 1.125rem;
  font-weight: 700;
  margin-bottom: 24px;
  color: var(--on-surface);
}

/* 店铺标志 */
.store-logo-container {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.logo-wrapper {
  position: relative;
  width: 192px;
  height: 192px;
  background-color: #efeee9;
  border-radius: 9999px;
  overflow: hidden;
  margin-bottom: 24px;
  border: 4px solid white;
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.02);
}

.logo-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-overlay {
  position: absolute;
  inset: 0;
  background-color: rgba(26, 51, 23, 0.4);
  color: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
  border: none;
  cursor: pointer;
  width: 100%;
}

.upload-overlay:hover {
  opacity: 1;
}

.upload-overlay .material-symbols-outlined {
  font-size: 2rem;
}

.upload-overlay span:last-child {
  font-size: 0.75rem;
  font-weight: 700;
  margin-top: 0.5rem;
}

.upload-hint {
  font-size: 0.6875rem;
  text-align: center;
  color: rgba(67, 72, 64, 0.7);
  line-height: 1.4;
}

/* 经营状态 */
.status-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.toggle-switch {
  position: relative;
  display: inline-block;
  width: 48px;
  height: 26px;
  cursor: pointer;
  flex-shrink: 0;
}

.toggle-input {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
  top: 0;
  left: 0;
  margin: 0;
  padding: 0;
  z-index: 1;
  cursor: pointer;
}

/* 认证卡片 */
.verify-card {
  background: linear-gradient(135deg, #154212 0%, #2d5a27 100%);
  padding: 24px;
  border-radius: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  box-shadow: 0 8px 24px rgba(21, 66, 18, 0.15);
}

.verify-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.verify-icon {
  width: 48px;
  height: 48px;
  border-radius: 9999px;
  background-color: rgba(204, 235, 194, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid rgba(204, 235, 194, 0.4);
}

.verify-icon .material-symbols-outlined {
  color: #ccebc2;
  font-size: 1.5rem;
  font-weight: 700;
}

.verify-title {
  color: #ffffff;
  font-weight: 800;
  font-size: 1.125rem;
  line-height: 1.25;
  letter-spacing: 0.02em;
}

.verify-desc {
  color: rgba(204, 235, 194, 0.85);
  font-size: 0.8rem;
  margin-top: 6px;
  font-weight: 500;
}

.verify-btn {
  background-color: rgba(204, 235, 194, 0.2);
  border: 1px solid rgba(204, 235, 194, 0.4);
  color: #ccebc2;
  font-weight: 700;
  font-size: 0.875rem;
  padding: 8px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.verify-btn:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

/* VIP会员卡片 */
.vip-card {
  background: linear-gradient(135deg, #1f5f2c 0%, #2f7d32 100%);
  padding: 28px;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(31, 95, 44, 0.2), 0 2px 8px rgba(0, 0, 0, 0.06);
  position: relative;
  overflow: hidden;
  transition: box-shadow 0.3s ease;
}

.vip-card:hover {
  box-shadow: 0 12px 40px rgba(31, 95, 44, 0.28), 0 4px 12px rgba(0, 0, 0, 0.08);
}

.vip-card-glow {
  position: absolute;
  top: -60%;
  right: -20%;
  width: 240px;
  height: 240px;
  background: radial-gradient(circle, rgba(247, 201, 72, 0.08) 0%, transparent 70%);
  border-radius: 50%;
  pointer-events: none;
}

.vip-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0;
  position: relative;
  z-index: 1;
}

.vip-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.vip-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: linear-gradient(135deg, rgba(247, 201, 72, 0.2) 0%, rgba(247, 201, 72, 0.08) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(247, 201, 72, 0.25);
  flex-shrink: 0;
}

.vip-icon .material-symbols-outlined {
  color: #f7c948;
  font-size: 1.6rem;
  font-weight: 700;
}

.vip-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.vip-title {
  color: #ffffff;
  font-weight: 800;
  font-size: 1.25rem;
  line-height: 1.3;
  letter-spacing: 0.01em;
}

.vip-expire {
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.75rem;
  font-weight: 500;
}

.renew-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  background: rgba(247, 201, 72, 0.12);
  border: 1px solid rgba(247, 201, 72, 0.3);
  color: #f7c948;
  font-weight: 600;
  font-size: 0.8125rem;
  padding: 8px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.renew-btn .material-symbols-outlined {
  font-size: 1rem;
}

.renew-btn:hover {
  background: rgba(247, 201, 72, 0.2);
  border-color: rgba(247, 201, 72, 0.5);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(247, 201, 72, 0.15);
}

.vip-divider {
  height: 1px;
  background: linear-gradient(90deg, transparent 0%, rgba(255, 255, 255, 0.12) 50%, transparent 100%);
  margin: 20px 0;
}

.vip-benefits {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  position: relative;
  z-index: 1;
}

.benefit-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.04);
  transition: all 0.2s ease;
}

.benefit-item:hover {
  background: rgba(255, 255, 255, 0.09);
  border-color: rgba(255, 255, 255, 0.08);
  transform: translateY(-1px);
}

.benefit-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.06);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.benefit-icon .material-symbols-outlined {
  color: rgba(255, 255, 255, 0.7);
  font-size: 1rem;
  font-weight: 600;
}

.benefit-content {
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 0;
}

.benefit-label {
  color: rgba(255, 255, 255, 0.55);
  font-size: 0.6875rem;
  font-weight: 500;
  line-height: 1.2;
}

.benefit-value {
  color: #f7c948;
  font-size: 0.8125rem;
  font-weight: 700;
  line-height: 1.3;
}

@media (max-width: 600px) {
  .vip-benefits {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 非VIP提示卡片 */
.non-vip-card {
  background: linear-gradient(135deg, #f4f7f2 0%, #e8ede3 100%);
  padding: 24px;
  border-radius: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(21, 66, 18, 0.06);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.non-vip-card:hover {
  box-shadow: 0 4px 20px rgba(21, 66, 18, 0.12);
  border-color: rgba(45, 90, 39, 0.25);
  transform: translateY(-2px);
}

.non-vip-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.non-vip-icon {
  width: 48px;
  height: 48px;
  border-radius: 9999px;
  background-color: rgba(45, 90, 39, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid rgba(45, 90, 39, 0.15);
}

.non-vip-icon .material-symbols-outlined {
  color: #2d5a27;
  font-size: 1.5rem;
  font-weight: 700;
}

.non-vip-title {
  color: var(--on-surface);
  font-weight: 700;
  font-size: 1rem;
  line-height: 1.25;
}

.non-vip-desc {
  color: var(--on-surface-variant);
  font-size: 0.8rem;
  margin-top: 4px;
  font-weight: 500;
}

.upgrade-btn {
  background: linear-gradient(135deg, #2d5a27 0%, #3d7a3a 100%);
  border: none;
  color: #ffffff;
  font-weight: 700;
  font-size: 0.875rem;
  padding: 10px 20px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.upgrade-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 16px rgba(45, 90, 39, 0.35);
}

/* 表单 */
.form-header {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 8px;
}

.form-subtitle {
  font-size: 0.6875rem;
  color: rgba(67, 72, 64, 0.6);
  font-style: italic;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
  margin-top: 24px;
}

@media (min-width: 768px) {
  .form-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 24px 32px;
  }
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-field.full-width {
  grid-column: span 2;
}

.form-label {
  font-size: 0.6875rem;
  font-weight: 700;
  color: var(--on-surface-variant);
  text-transform: uppercase;
  letter-spacing: 0.025em;
}

.form-input {
  background: transparent;
  border: none;
  border-bottom: 1px solid rgba(195, 200, 189, 0.3);
  padding: 8px 0;
  font-size: 0.875rem;
  font-weight: 600;
  outline: none;
  transition: border-color 0.2s;
  color: var(--on-surface);
}

.form-input:focus {
  border-bottom-color: var(--primary);
}

.form-input.readonly {
  color: rgba(67, 72, 64, 0.6);
}

.form-textarea {
  width: 100%;
  background-color: rgba(244, 244, 239, 0.5);
  border: none;
  border-radius: 8px;
  padding: 16px;
  font-size: 0.875rem;
  line-height: 1.5;
  font-family: 'Inter', sans-serif;
  resize: vertical;
  outline: none;
  transition: box-shadow 0.2s;
  color: var(--on-surface);
}

.form-textarea:focus {
  box-shadow: 0 0 0 1px var(--primary);
}

/* 高级设置 */
.settings-list {
  display: flex;
  flex-direction: column;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20px 0;
  border-bottom: 1px solid rgba(195, 200, 189, 0.1);
  flex-wrap: wrap;
  gap: 16px;
}

.setting-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.setting-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background-color: #d7e3d0;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
}

.setting-item:hover .setting-icon {
  background-color: #ccebc2;
}

.setting-icon .material-symbols-outlined {
  color: #5a6656;
}

.setting-title {
  font-size: 0.875rem;
  font-weight: 700;
  color: var(--on-surface);
}

.setting-desc {
  font-size: 0.6875rem;
  color: var(--on-surface-variant);
  margin-top: 2px;
}

.setting-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.time-input-group {
  display: flex;
  align-items: center;
  background-color: #f4f4ef;
  border-radius: 8px;
  padding: 4px;
  border: 1px solid rgba(195, 200, 189, 0.2);
}

.time-input {
  width: 64px;
  background: transparent;
  border: none;
  text-align: center;
  font-size: 0.75rem;
  font-weight: 700;
  padding: 4px;
  outline: none;
  color: var(--on-surface);
}

.time-sep {
  color: #c3c8bd;
  font-weight: 700;
  padding: 0 4px;
}

.edit-btn {
  background: none;
  border: none;
  padding: 4px;
  border-radius: 4px;
  cursor: pointer;
  color: var(--primary);
  transition: background-color 0.2s;
}

.edit-btn:hover {
  background-color: rgba(21, 66, 18, 0.1);
}

.edit-btn .material-symbols-outlined {
  font-size: 1.25rem;
}

.weekdays {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 16px;
  margin-bottom: 16px;
}

.weekday {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 0.625rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}

.weekday.active {
  background-color: var(--primary);
  color: white;
}

.weekday.inactive {
  background-color: #d7e3d0;
  color: #5a6656;
}

.setting-link {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;
  text-decoration: none;
  transition: padding 0.2s;
  color: var(--on-surface);
}

.setting-link:hover {
  padding-left: 8px;
  padding-right: 8px;
}

.arrow-icon {
  color: #73796f;
  font-size: 1.25rem;
}

/* 保存按钮 */
.save-action {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
  margin-bottom: 48px;
}

.save-btn {
  background: linear-gradient(135deg, #4a6544 0%, #2d4a28 100%);
  color: white;
  padding: 16px 48px;
  border-radius: 12px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 8px;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 10px 15px -3px rgba(21, 66, 18, 0.2);
  z-index: 10;
  position: relative;
}

.save-btn:active {
  transform: scale(0.98);
}

.save-btn .material-symbols-outlined {
  font-size: 1.25rem;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .merchant-shop-management {
    padding: 24px;
  }
  
  .card {
    padding: 24px;
  }
  
  .form-field.full-width {
    grid-column: span 1;
  }
  
  .verify-card {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .save-action {
    justify-content: center;
  }
}
</style>