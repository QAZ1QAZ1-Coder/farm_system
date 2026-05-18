<template>
  <div class="edit-profile-page">
    <div class="content">
      <!-- 头像部分 -->
      <div class="avatar-section">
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
            :src="getUserAvatar(profileForm.avatar)"
            onerror="this.src='https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
          />
          <div class="avatar-upload-overlay">
            <el-icon class="camera-icon"><Camera /></el-icon>
          </div>
        </el-upload>
        <div class="avatar-hint">点击更换头像</div>
      </div>

      <!-- 表单部分 -->
      <div class="form-section">
        <!-- 名字 -->
        <div class="form-item" @click="openNameDialog">
          <div class="item-label">名字</div>
          <div class="item-value">
            <span>{{ profileForm.name || '未设置' }}</span>
            <el-icon class="arrow-icon"><ArrowRight /></el-icon>
          </div>
        </div>

        <!-- 简介 -->
        <div class="form-item" @click="openBioDialog">
          <div class="item-label">简介</div>
          <div class="item-value">
            <span>{{ profileForm.bio || '介绍喜好、个性或@你的亲友' }}</span>
            <el-icon class="arrow-icon"><ArrowRight /></el-icon>
          </div>
        </div>

        <!-- 性别 -->
        <div class="form-item" @click="openGenderDialog">
          <div class="item-label">性别</div>
          <div class="item-value">
            <span>{{ getGenderText(profileForm.sex) }}</span>
            <el-icon class="arrow-icon"><ArrowRight /></el-icon>
          </div>
        </div>

        <!-- 生日 -->
        <div class="form-item" @click="openBirthdayDialog">
          <div class="item-label">生日</div>
          <div class="item-value">
            <span>{{ formatBirthday(profileForm.birthday) || '生日当天会收到祝福' }}</span>
            <el-icon class="arrow-icon"><ArrowRight /></el-icon>
          </div>
        </div>

        <!-- 账号 -->
        <div class="form-item">
          <div class="item-label">账号</div>
          <div class="item-value">
            <span>{{ profileForm.username }}</span>
          </div>
        </div>
      </div>

      <!-- 保存按钮 -->
      <div class="save-section">
        <el-button type="primary" class="save-button" @click="saveChanges">保存修改</el-button>
      </div>
    </div>

    <!-- 名字编辑对话框 -->
    <el-dialog v-model="nameDialogVisible" title="修改名字" width="90%" max-width="500px">
      <el-form :model="profileForm" label-width="80px">
        <el-form-item label="名字">
          <el-input v-model="profileForm.name" placeholder="请输入名字" :maxlength="20" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="nameDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="nameDialogVisible = false">确定</el-button>
      </template>
    </el-dialog>

    <!-- 简介编辑对话框 -->
    <el-dialog v-model="bioDialogVisible" title="修改简介" width="90%" max-width="500px">
      <el-form :model="profileForm" label-width="80px">
        <el-form-item label="简介">
          <el-input v-model="profileForm.bio" type="textarea" :rows="4" placeholder="介绍喜好、个性或@你的亲友" :maxlength="100" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bioDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="bioDialogVisible = false">确定</el-button>
      </template>
    </el-dialog>

    <!-- 性别选择对话框 -->
    <el-dialog v-model="genderDialogVisible" title="选择性别" width="90%" max-width="400px">
      <div class="gender-options">
        <div class="gender-option" @click="selectGender('男')">
          <el-radio v-model="profileForm.sex" label="男">男</el-radio>
        </div>
        <div class="gender-option" @click="selectGender('女')">
          <el-radio v-model="profileForm.sex" label="女">女</el-radio>
        </div>
        <div class="gender-option" @click="selectGender('')">
          <el-radio v-model="profileForm.sex" label="">不展示</el-radio>
        </div>
      </div>
      <template #footer>
        <el-button @click="genderDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="genderDialogVisible = false">确定</el-button>
      </template>
    </el-dialog>

    <!-- 生日选择对话框 -->
    <el-dialog v-model="birthdayDialogVisible" title="选择生日" width="90%" max-width="400px">
      <el-form :model="profileForm" label-width="80px">
        <el-form-item label="生日">
          <el-date-picker 
            v-model="profileForm.birthday" 
            type="date" 
            placeholder="选择生日" 
            value-format="YYYY-MM-DD"
            style="width: 100%; max-width: 300px;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="birthdayDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="birthdayDialogVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { ArrowRight, Camera } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 文件上传的接口地址 - 使用代理
const uploadUrl = '/api/files/upload'

// 上传请求头（携带Token）
const uploadHeaders = () => {
  const userData = JSON.parse(localStorage.getItem('system-user') || '{}')
  return {
    Authorization: userData.token ? `Bearer ${userData.token}` : ''
  }
}

// 个人信息表单
const profileForm = reactive({
  id: null,
  username: '',
  name: '',
  avatar: '',
  bio: '',
  sex: '',
  birthday: ''
})

// 对话框状态
const nameDialogVisible = ref(false)
const bioDialogVisible = ref(false)
const genderDialogVisible = ref(false)
const birthdayDialogVisible = ref(false)

const openNameDialog = () => {
  nameDialogVisible.value = true
}

const openBioDialog = () => {
  bioDialogVisible.value = true
}

const openGenderDialog = () => {
  genderDialogVisible.value = true
}

const openBirthdayDialog = () => {
  birthdayDialogVisible.value = true
}

const selectGender = (gender) => {
  profileForm.sex = gender
}

const getGenderText = (sex) => {
  return sex && sex !== '未知' ? sex : ''
}

// 格式化生日显示
const formatBirthday = (birthday) => {
  if (!birthday) return ''
  // 如果已经是 YYYY-MM-DD 格式，直接返回
  if (/^\d{4}-\d{2}-\d{2}$/.test(birthday)) {
    return birthday.replace(/-/g, '/')
  }
  // 如果是 Date 对象或完整日期字符串，转换为 YYYY/MM/DD 格式
  const date = new Date(birthday)
  if (!isNaN(date.getTime())) {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}/${month}/${day}`
  }
  return ''
}

// 处理头像URL
const getUserAvatar = (avatar) => {
  if (!avatar || avatar === 'null' || avatar === 'undefined') {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }
  
  const avatarStr = String(avatar).trim()
  
  // 如果已经是完整URL
  if (avatarStr.startsWith('http://') || avatarStr.startsWith('https://')) {
    // 修复缺少 /api 前缀的问题
    if (avatarStr.includes('/files/') && !avatarStr.includes('/api/files/')) {
      return avatarStr.replace('/files/', '/api/files/')
    }
    return avatarStr
  }
  
  // 相对路径处理
  const baseUrl = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'
  
  if (avatarStr.startsWith('/files/') || avatarStr.startsWith('/api/files/')) {
    const path = avatarStr.startsWith('/api/') ? avatarStr : `/api${avatarStr}`
    return `${baseUrl}${path}`
  }

  // 文件名处理
  return `${baseUrl}/api/files/preview/${avatarStr}`
}

// 头像上传前的验证
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isImage) {
    ElMessage.error('只能上传图片!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB!')
    return false
  }
  return true
}

// 上传成功的处理
const handleFileUpload = (response, file, fileList) => {
  if (response && response.code === '200' && response.data) {
    const avatarPath = response.data
    profileForm.avatar = avatarPath
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error('头像上传失败')
  }
}

// 上传失败的处理
const handleUploadError = (error, file, fileList) => {
  ElMessage.error('头像上传失败，请重试')
}

// 保存修改
const saveChanges = () => {
  // 确保保留role字段和Token
  const userData = JSON.parse(localStorage.getItem('system-user') || '{}')
  
  // 只传递有值的字段，避免覆盖其他字段
  const saveData = {
    id: profileForm.id
  }
  
  // 只添加有值的字段
  if (profileForm.name) saveData.name = profileForm.name
  if (profileForm.avatar) saveData.avatar = profileForm.avatar
  if (profileForm.bio) saveData.bio = profileForm.bio
  if (profileForm.sex) saveData.sex = profileForm.sex
  if (profileForm.birthday) saveData.birthday = profileForm.birthday
  // 保留role
  saveData.role = userData.role || profileForm.role || 'USER'
  
  request.put('/api/user/update', saveData).then(res => {
    if (res.code === '200') {
      ElMessage.success('个人信息修改成功')
      // 更新localStorage - 确保保留原有Token和关键信息
      const updatedData = {
        ...userData,
        ...saveData,
        token: userData.token, // 确保保留原有Token，不被覆盖
        username: userData.username, // 确保保留用户名
        email: userData.email, // 确保保留邮箱
        phone: userData.phone // 确保保留手机号
      }
      localStorage.setItem('system-user', JSON.stringify(updatedData))
      console.log('✅ 已保存用户信息到localStorage，Token已保留:', !!updatedData.token)
      // 返回用户页面
      router.push('/user')
    } else {
      ElMessage.error(res.msg || '修改失败')
    }
  }).catch(err => {
    console.error('修改个人信息失败:', err)
    ElMessage.error('修改失败')
  })
}

onMounted(() => {
  loadUserInfo()
})

const loadUserInfo = () => {
  const userData = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (userData.id) {
    // 从后端获取最新的用户信息
    request.get(`/api/user/selectById/${userData.id}`).then(res => {
      if (res.code === '200' && res.data) {
        // 合并数据，保留localStorage中的role字段和token
        const mergedData = {
          ...res.data,
          role: userData.role || res.data.role || 'USER',
          token: userData.token
        }
        
        // 过滤空值，保留原有有效数据
        Object.keys(res.data).forEach(key => {
          if (res.data[key] === null || res.data[key] === '' || res.data[key] === undefined) {
            if (userData[key] !== null && userData[key] !== '' && userData[key] !== undefined) {
              mergedData[key] = userData[key]
            }
          }
        })
        
        Object.assign(profileForm, mergedData)
      }
    }).catch(err => {
      console.error('获取用户信息失败:', err)
    })
  }
}
</script>

<style scoped>
.edit-profile-page {
  min-height: 100vh;
  background-color: #f8f9fa;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.content {
  padding: 20px 0;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 0;
  background-color: #fff;
  margin-bottom: 10px;
}

.avatar-uploader {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.avatar-upload-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  text-align: center;
  padding: 8px 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.camera-icon {
  font-size: 16px;
  color: white;
}

.avatar-hint {
  margin-top: 12px;
  font-size: 14px;
  color: #666;
}

.form-section {
  background-color: #fff;
  margin-bottom: 10px;
}

.form-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.form-item:hover {
  background-color: #f5f7fa;
}

.form-item:last-child {
  border-bottom: none;
}

.item-label {
  font-size: 16px;
  color: #333;
}

.item-value {
  display: flex;
  align-items: center;
  gap: 8px;
}

.item-value span {
  font-size: 14px;
  color: #999;
}

.arrow-icon {
  font-size: 16px;
  color: #999;
}

.save-section {
  padding: 30px 20px;
}

.save-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  border-radius: 8px;
  background-color: #4caf50;
  border-color: #4caf50;
}

.save-button:hover {
  background-color: #45a049;
  border-color: #45a049;
}

.gender-options {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 20px 0;
}

.gender-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  cursor: pointer;
}

.gender-option span {
  font-size: 16px;
  color: #333;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header {
    padding: 12px 16px;
  }
  
  .form-item {
    padding: 14px 16px;
  }
  
  .save-section {
    padding: 20px 16px;
  }
}

/* 输入框宽度限制 */
.el-dialog__body .el-input,
.el-dialog__body .el-input__inner {
  width: 100% !important;
  max-width: 500px !important;
}

.el-dialog__body .el-date-picker {
  
  width: 100% !important;
  max-width: 220px !important;
}

/* 名字输入框更窄 */
.el-dialog__body .el-form-item:nth-child(1) .el-input,
.el-dialog__body .el-form-item:nth-child(1) .el-input__inner {
  max-width: 150px !important;
}
</style>