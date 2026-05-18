<template>
  <div class="admin-page">
    <div class="page-container">
    <div class="admin-profile-content">
    <!-- Bento Grid -->
    <div class="content-grid">
      <!-- Left Column -->
      <div class="left-column">
        <!-- Profile Card -->
        <div class="profile-card">
          <div class="profile-bg"></div>
          <div class="profile-content">
            <div class="profile-avatar-wrapper">
              <img 
                class="profile-avatar" 
                :alt="adminData.name + ' profile'" 
                :src="adminData.avatar"
              />
              <button class="edit-avatar-btn" @click="handleEditAvatar">
                <span class="material-symbols-outlined">edit</span>
              </button>
            </div>
            <h3 class="profile-name">{{ adminData.name }}</h3>
            <p class="profile-role">{{ adminData.role }}</p>
            <div class="profile-badges">
              <span class="badge primary">活跃状态</span>
              <span class="badge secondary">5级权限</span>
            </div>
            <div class="profile-info-grid">
              <div class="info-row" @click="editField('email')">
                <span class="info-label">邮箱地址</span>
                <div class="info-value-wrapper">
                  <span class="info-value primary-text">{{ adminData.email }}</span>
                  <span class="material-symbols-outlined edit-icon">chevron_right</span>
                </div>
              </div>
              <div class="info-row" @click="editField('phone')">
                <span class="info-label">联系电话</span>
                <div class="info-value-wrapper">
                  <span class="info-value">{{ adminData.phone }}</span>
                  <span class="material-symbols-outlined edit-icon">chevron_right</span>
                </div>
              </div>
              <div class="info-row" @click="handleChangePassword">
                <span class="info-label">修改密码</span>
                <div class="info-value-wrapper">
                  <span class="info-value">点击修改</span>
                  <span class="material-symbols-outlined edit-icon">chevron_right</span>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>


    </div>
  </div>

  <!-- 编辑资料对话框 -->
  <ElDialog
    v-model="dialogVisible"
    title="编辑个人资料"
    width="500px"
  >
    <ElForm :model="formData" label-width="80px">
      <ElFormItem label="联系电话" style="margin-bottom: 10px; margin-top: 10px;">
        <ElInput v-model="formData.phone" placeholder="请输入联系电话" />
      </ElFormItem>
      <ElFormItem label="邮箱地址" style="margin-bottom: 10px; margin-top: 10px;">
        <ElInput v-model="formData.email" placeholder="请输入邮箱地址" />
      </ElFormItem>
    </ElForm>
    <template #footer>
      <span class="dialog-footer">
        <ElButton @click="dialogVisible = false" style="width: 200px;">取消</ElButton>
        <ElButton type="primary" @click="saveProfile" style="width: 200px;">保存</ElButton>
      </span>
    </template>
  </ElDialog>

  <!-- 头像上传对话框 -->
  <ElDialog
    v-model="avatarDialogVisible"
    title="更换头像"
    width="400px"
  >
    <div class="avatar-upload-container">
      <ElUpload
        class="avatar-uploader"
        :action="baseUrl + '/api/files/upload'"
        :headers="{ Authorization: `Bearer ${getToken()}` }"
        :show-file-list="false"
        :on-success="handleAvatarSuccess"
        :on-error="handleAvatarError"
        :before-upload="beforeAvatarUpload"
      >
        <img v-if="adminData.avatar" :src="adminData.avatar" class="avatar" />
        <div v-else class="avatar-uploader-icon">
          <span class="material-symbols-outlined">add_photo_alternate</span>
        </div>
      </ElUpload>
      <p class="avatar-tip">请选择一张图片作为头像</p>
    </div>
  </ElDialog>

  <!-- 修改密码对话框 -->
  <ElDialog
    v-model="passwordDialogVisible"
    title="修改密码"
    width="500px"
  >
    <ElForm :model="passwordForm" label-width="80px">
      <ElFormItem label="旧密码" style="margin-bottom: 10px; margin-top: 10px;">
        <ElInput v-model="passwordForm.oldPassword" type="password" placeholder="请输入旧密码" />
      </ElFormItem>
      <ElFormItem label="新密码" style="margin-bottom: 10px; margin-top: 10px;">
        <ElInput v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" />
      </ElFormItem>
      <ElFormItem label="确认密码" style="margin-bottom: 10px; margin-top: 10px;">
        <ElInput v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码" />
      </ElFormItem>
    </ElForm>
    <template #footer>
      <span class="dialog-footer">
        <ElButton @click="passwordDialogVisible = false" style="width: 200px;">取消</ElButton>
        <ElButton type="primary" @click="savePassword" style="width: 200px;">保存</ElButton>
      </span>
    </template>
  </ElDialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElDialog, ElForm, ElFormItem, ElInput, ElUpload, ElButton } from 'element-plus'
import request from '@/utils/request'

const emit = defineEmits(['updateUser'])
const baseUrl = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'

// 管理员数据
const adminData = ref({
  id: 1,
  name: '张伟',
  username: 'admin',
  initials: 'ZW',
  avatar: 'https://lh3.googleusercontent.com/aida-public/AB6AXuCTS1eidosPSJcM958RCFY5SCyN65LSPlBlkM7jjyqJWDiK9-papqEOLTemuu-5szPZZX1YatZRJTFbMxtGy5S-QBNN6FZSdbo9n21l2VPP5ss1nV21PdHv3Pv4tKS81j4JxFOAROGu_Oq_pTfwVWgSNbvxAb9bwhjRsDfwa6Koy_YGClVmfz6d5ReDfhom0qAyKfztVgkbppUbYR7MYM96pCarhSKYdxV_aYBLbrApiOkVDF14rQbCBT7jyT_kucBfDnbwG7pEtcy0',
  role: '超级管理员',
  email: 'zhang.wei@terraform.pro',
  phone: '+86 138-0000-8888'
})

// 编辑资料对话框可见性
const dialogVisible = ref(false)
// 头像上传对话框可见性
const avatarDialogVisible = ref(false)
// 修改密码对话框可见性
const passwordDialogVisible = ref(false)
// 表单数据
const formData = ref({})
// 密码表单数据
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 获取token
const getToken = () => {
  return localStorage.getItem('token') || ''
}

// 处理编辑资料
const handleEditProfile = () => {
  // 复制当前数据到表单
  formData.value = { ...adminData.value }
  dialogVisible.value = true
}

// 保存资料
const saveProfile = async () => {
  try {
    // 不传password字段，后端动态SQL会跳过空密码更新
    const updateData = {
      id: formData.value.id,
      username: formData.value.username || adminData.value.username,
      name: formData.value.name || adminData.value.name,
      avatar: formData.value.avatar || adminData.value.avatar,
      role: formData.value.role || adminData.value.role,
      phone: formData.value.phone,
      email: formData.value.email
    }
    const response = await request.put('/api/admin/update', updateData)
    if (response.code === '200') {
      // 更新本地数据
      adminData.value.phone = formData.value.phone
      adminData.value.email = formData.value.email
      ElMessage.success('资料更新成功')
      dialogVisible.value = false
      
      // 同步更新localStorage中的用户信息
      const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')
      const updatedUser = {
        ...currentUser,
        phone: formData.value.phone,
        email: formData.value.email
      }
      localStorage.setItem('system-user', JSON.stringify(updatedUser))
      emit('updateUser')
    } else {
      ElMessage.error(response.msg || '资料更新失败')
    }
  } catch (error) {
    console.error('保存资料失败:', error)
    ElMessage.error('保存失败，请重试')
  }
}

// 处理编辑头像
const handleEditAvatar = () => {
  avatarDialogVisible.value = true
}

// 头像上传成功处理
const handleAvatarSuccess = async (response, file, fileList) => {
  if (response.code === '200' && response.data) {
    try {
      // 更新管理员头像 - 不传password字段
      const updateData = {
        id: adminData.value.id,
        username: adminData.value.username,
        name: adminData.value.name,
        avatar: response.data,
        role: adminData.value.role,
        phone: adminData.value.phone,
        email: adminData.value.email
      }
      const updateResponse = await request.put('/api/admin/update', updateData)
      if (updateResponse.code === '200') {
        // 更新本地数据
        adminData.value.avatar = response.data
        ElMessage.success('头像更新成功')
        avatarDialogVisible.value = false
        
        // 更新localStorage中的用户信息，确保顶部导航栏的头像同步更新
        const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')
        const updatedUser = {
          ...currentUser,
          avatar: response.data
        }
        localStorage.setItem('system-user', JSON.stringify(updatedUser))
      } else {
        ElMessage.error('头像更新失败')
      }
    } catch (error) {
      console.error('更新头像失败:', error)
      ElMessage.error('更新失败，请重试')
    }
  } else {
    ElMessage.error('上传失败')
  }
}

// 头像上传失败处理
const handleAvatarError = (error, file, fileList) => {
  console.error('头像上传失败:', error)
  ElMessage.error('上传失败，请重试')
}

// 头像上传前验证
const beforeAvatarUpload = (file) => {
  const allowedTypes = [
    'image/jpeg',
    'image/png',
    'image/gif',
    'image/webp',
    'image/bmp',
    'image/svg+xml'
  ]
  const isImage = allowedTypes.includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件（支持 JPG、PNG、GIF、WebP、BMP、SVG 格式）!')
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB!')
  }
  return isImage && isLt10M
}

// 编辑字段
const editField = (field) => {
  // 复制当前数据到表单
  formData.value = { ...adminData.value }
  dialogVisible.value = true
  // 可以在这里设置焦点到对应的输入框
}

// 加载管理员数据
const loadAdminData = async () => {
  try {
    // 使用当前登录用户信息，而不是硬编码ID=1
    const response = await request.get('/api/admin/currentAdmin')
    if (response.code === '200' && response.data) {
      // 合并后端数据和默认数据，只保留需要的字段
      const { id, name, username, avatar, role, email, phone } = response.data
      adminData.value = {
        id: id || adminData.value.id,
        name: name || adminData.value.name,
        username: username || adminData.value.username,
        avatar: avatar || adminData.value.avatar,
        role: role || adminData.value.role,
        email: email || adminData.value.email,
        phone: phone || adminData.value.phone,
        initials: name ? name.substring(0, 2).toUpperCase() : adminData.value.initials
      }
      
      // 更新localStorage中的用户信息，确保顶部导航栏的头像同步更新
      const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')
      const updatedUser = {
        ...currentUser,
        name: adminData.value.name,
        avatar: adminData.value.avatar,
        email: adminData.value.email,
        phone: adminData.value.phone
      }
      localStorage.setItem('system-user', JSON.stringify(updatedUser))
    }
  } catch (error) {
    console.error('加载管理员数据失败:', error)
  }
}

// 处理修改密码
const handleChangePassword = () => {
  // 重置密码表单
  passwordForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
  passwordDialogVisible.value = true
}

// 保存密码
const savePassword = async () => {
  try {
    // 验证密码
    if (!passwordForm.value.oldPassword) {
      ElMessage.error('请输入旧密码')
      return
    }
    if (!passwordForm.value.newPassword) {
      ElMessage.error('请输入新密码')
      return
    }
    if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
      ElMessage.error('新密码和确认密码不一致')
      return
    }
    
    // 发送请求 - 使用正确的API路径
    const response = await request.post('/api/admin/changePassword', {
      id: adminData.value.id,
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    
    if (response.code === '200') {
      ElMessage.success('密码修改成功')
      passwordDialogVisible.value = false
    } else {
      ElMessage.error('密码修改失败: ' + (response.msg || '未知错误'))
    }
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('修改失败，请重试')
  }
}

// 处理切换2FA
const handleToggle2FA = () => {
  ElMessage.info('双因素认证功能开发中')
}

// 退出登录
const logout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('user')
    localStorage.removeItem('token')
    window.location.href = '/login'
  }).catch(() => {
    // 用户取消
  })
}

// 组件挂载时加载数据
onMounted(() => {
  loadAdminData()
})
</script>

<style scoped>
/* CSS Variables - Custom Admin Theme */
:root {
  --surface: #faf9f4;
  --surface-container-lowest: #ffffff;
  --surface-container-low: #f4f4ef;
  --surface-container: #efeee9;
  --surface-container-high: #e9e8e3;
  --surface-container-highest: #e3e3de;
  --surface-variant: #e3e3de;
  --on-surface: #1a1c19;
  --on-surface-variant: #434840;
  --primary: #051e05;
  --primary-container: #1a3317;
  --on-primary-container: #7f9d78;
  --primary-fixed: #ccebc2;
  --on-primary-fixed: #082107;
  --on-primary-fixed-variant: #334d2e;
  --secondary: #566252;
  --secondary-container: #d7e3d0;
  --on-secondary-container: #5a6656;
  --secondary-fixed: #dae6d2;
  --on-secondary-fixed-variant: #3f4a3b;
  --tertiary: #2e0e1e;
  --tertiary-container: #462233;
  --tertiary-fixed: #ffd8e6;
  --on-tertiary-fixed: #311021;
  --error: #ba1a1a;
  --error-container: #ffdad6;
  --on-error-container: #93000a;
  --outline-variant: #c3c8bd;
  --border-radius-card: 0.75rem;
  --font-headline: 'Manrope', sans-serif;
  --font-body: 'Inter', sans-serif;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: var(--font-body);
  background-color: var(--surface);
  color: var(--on-surface);
}

/* Material Icons */
.material-symbols-outlined {
  font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
  font-size: 20px;
  line-height: 1;
  display: inline-block;
  vertical-align: middle;
}

/* Main Content */
.admin-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl);
}

.page-container {
  max-width: var(--content-max-width);
  margin: 0 auto;
}

.admin-profile-content {
  background: var(--bg-page);
}

/* Content Grid */
.content-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 2rem;
}

@media (min-width: 1024px) {
  .content-grid {
    grid-template-columns: 1fr 2fr;
  }
}

/* Left Column */
.left-column {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

/* Profile Card */
.profile-card {
  background: white;
  border-radius: 1rem;
  padding: 2rem;
  position: relative;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(21, 66, 18, 0.1);
  border: 1px solid rgba(21, 66, 18, 0.1);
  transition: all 0.3s ease;
}

.profile-card:hover {
  box-shadow: 0 12px 40px rgba(21, 66, 18, 0.15);
  transform: translateY(-2px);
}

.profile-bg {
  position: absolute;
  top: 0;
  right: 0;
  width: 12rem;
  height: 12rem;
  background: linear-gradient(135deg, rgba(21, 66, 18, 0.08) 0%, rgba(21, 66, 18, 0.04) 100%);
  border-radius: 9999px;
  margin-right: -6rem;
  margin-top: -6rem;
}

.profile-content {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.profile-avatar-wrapper {
  position: relative;
  margin-bottom: 1.5rem;
}

.profile-avatar {
  width: 8rem;
  height: 8rem;
  border-radius: 9999px;
  object-fit: cover;
  border: 4px solid white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.profile-avatar:hover {
  transform: scale(1.05);
}

.edit-avatar-btn {
  position: absolute;
  bottom: 0.25rem;
  right: 0.25rem;
  background: linear-gradient(135deg, #154212 0%, #2d4a28 100%);
  color: white;
  padding: 0.5rem;
  border-radius: 9999px;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(21, 66, 18, 0.3);
}

.edit-avatar-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(21, 66, 18, 0.4);
}

.edit-avatar-btn .material-symbols-outlined {
  font-size: 0.875rem;
}

.profile-name {
  font-family: var(--font-headline);
  font-size: 1.5rem;
  font-weight: 800;
  color: var(--on-surface);
  margin-bottom: 0.25rem;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.profile-role {
  color: var(--on-surface-variant);
  font-weight: 500;
  margin-bottom: 1rem;
}

.profile-badges {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 0.5rem;
  margin-bottom: 2rem;
}

.badge {
  padding: 0.25rem 0.75rem;
  font-size: 0.625rem;
  font-weight: bold;
  border-radius: 9999px;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.badge.primary {
  background: linear-gradient(135deg, #154212 0%, #2d4a28 100%);
  color: white;
}

.badge.secondary {
  background: linear-gradient(135deg, #566252 0%, #6c7a66 100%);
  color: white;
}

.profile-info-grid {
  width: 100%;
  padding-top: 1.5rem;
  border-top: 1px solid rgba(21, 66, 18, 0.1);
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.info-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.875rem;
  padding: 0.75rem 0;
  border-bottom: 1px solid rgba(21, 66, 18, 0.05);
  cursor: pointer;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  color: var(--on-surface-variant);
  font-weight: 500;
}

.info-value-wrapper {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.info-value {
  font-weight: 600;
  color: var(--on-surface);
}

.info-value.primary-text {
  color: var(--primary);
  font-weight: 700;
}

.edit-icon {
  color: var(--on-surface-variant);
  font-size: 16px;
  transition: color 0.3s ease;
}

.info-row:hover .edit-icon {
  color: var(--primary);
}

/* Right Column */
.right-column {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

/* Info Card */
.info-card {
  background: white;
  border-radius: 1rem;
  padding: 2rem;
  box-shadow: 0 8px 32px rgba(21, 66, 18, 0.1);
  border: 1px solid rgba(21, 66, 18, 0.1);
  transition: all 0.3s ease;
}

.info-card:hover {
  box-shadow: 0 12px 40px rgba(21, 66, 18, 0.15);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid rgba(21, 66, 18, 0.1);
}

.card-title {
  font-family: var(--font-headline);
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--on-surface);
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.edit-btn {
  background: linear-gradient(135deg, #f8f9f7 0%, #e8f0e4 100%);
  border: 1px solid rgba(21, 66, 18, 0.2);
  color: var(--primary);
  padding: 0.5rem 1rem;
  border-radius: 0.5rem;
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.edit-btn:hover {
  background: linear-gradient(135deg, #154212 0%, #2d4a28 100%);
  color: white;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(21, 66, 18, 0.2);
}

/* Info Grid */
.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}

.info-field {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  padding: 1rem;
  background: rgba(21, 66, 18, 0.02);
  border-radius: 0.75rem;
  border: 1px solid rgba(21, 66, 18, 0.05);
  transition: all 0.3s ease;
}

.info-field:hover {
  background: rgba(21, 66, 18, 0.04);
  border-color: rgba(21, 66, 18, 0.1);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(21, 66, 18, 0.05);
}

.field-label {
  color: var(--on-surface-variant);
  font-weight: 600;
  font-size: 0.875rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.field-value {
  color: var(--on-surface);
  font-weight: 600;
  font-size: 1rem;
  line-height: 1.4;
}

/* Responsive Design */
@media (max-width: 768px) {
  .admin-profile-content {
    padding: 1rem;
  }
  
  .profile-card,
  .info-card {
    padding: 1.5rem;
  }
  
  .profile-avatar {
    width: 6rem;
    height: 6rem;
  }
  
  .profile-name {
    font-size: 1.25rem;
  }
}

/* Avatar Upload Styles */
.avatar-upload-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
  width: 150px;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
}

.avatar-uploader:hover {
  border-color: #154212;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #999;
  width: 150px;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fafafa;
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-tip {
  color: #666;
  font-size: 14px;
  margin-top: 10px;
}

/* Dialog Styles */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>