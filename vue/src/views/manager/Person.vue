﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
  <div style="width: 50%">
    <div class="card" style="padding: 30px">
      <el-form :model="form" label-width="100px" style="padding-right: 50px">
        <div style="margin: 20px 0; text-align: center">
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
            <img v-if="form.avatar" :src="getImageUrl(form.avatar)" class="avatar" onerror="this.src='https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </div>
        <el-form-item label="账号">
          <el-input disabled v-model="form.username" autocomplete="off" />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="form.name" autocomplete="off" @blur="checkName" />
          <span v-if="nameError" style="color: #f56c6c; font-size: 12px;">{{ nameError }}</span>
        </el-form-item>

        <!-- 普通用户显示额外字段 -->
        <div v-if="form.role === 'USER'">
          <el-form-item label="性别" prop="sex">
            <el-radio-group v-model="form.sex">
              <el-radio label="男">男</el-radio>
              <el-radio label="女">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="电话" prop="phone">
            <el-input v-model="form.phone" autocomplete="off" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" autocomplete="off" />
          </el-form-item>
        </div>

        <div style="text-align: center">
          <el-button type="primary" @click="save">保存</el-button>
        </div>

        <!-- 普通用户显示快捷入口 -->
        <div v-if="form.role === 'USER'" style="margin-top: 20px;">
          <div style="font-size: 16px; font-weight: bold; margin-bottom: 12px; color: #303133;">快捷入口</div>
          <div style="display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px;">
            <el-button @click="router.push('/favorite')" style="height: auto; padding: 16px 12px; display: flex; flex-direction: column; align-items: center; gap: 8px;">
              <el-icon :size="24" color="#e6a23c"><Star /></el-icon>
              <span style="font-size: 13px;">我的收藏</span>
            </el-button>
            <el-button @click="router.push('/followed-shops')" style="height: auto; padding: 16px 12px; display: flex; flex-direction: column; align-items: center; gap: 8px;">
              <el-icon :size="24" color="#409eff"><Shop /></el-icon>
              <span style="font-size: 13px;">关注店铺</span>
            </el-button>
            <el-button @click="router.push('/commentList')" style="height: auto; padding: 16px 12px; display: flex; flex-direction: column; align-items: center; gap: 8px;">
              <el-icon :size="24" color="#f56c6c"><ChatDotRound /></el-icon>
              <span style="font-size: 13px;">我的评价</span>
            </el-button>
            <el-button @click="router.push('/address')" style="height: auto; padding: 16px 12px; display: flex; flex-direction: column; align-items: center; gap: 8px;">
              <el-icon :size="24" color="#67c23a"><Location /></el-icon>
              <span style="font-size: 13px;">地址管理</span>
            </el-button>
            <el-button @click="router.push('/security')" style="height: auto; padding: 16px 12px; display: flex; flex-direction: column; align-items: center; gap: 8px;">
              <el-icon :size="24" color="#909399"><Lock /></el-icon>
              <span style="font-size: 13px;">安全设置</span>
            </el-button>
            <el-button @click="router.push('/orders')" style="height: auto; padding: 16px 12px; display: flex; flex-direction: column; align-items: center; gap: 8px;">
              <el-icon :size="24" color="#0f5238"><Document /></el-icon>
              <span style="font-size: 13px;">我的订单</span>
            </el-button>
          </div>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue"
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { Plus, Star, Shop, ChatDotRound, Location, Lock, Document } from '@element-plus/icons-vue'
import router from "@/router";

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
  console.log('=== Person.vue 上传前验证 ===')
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
  console.error('=== Person.vue 上传失败 ===')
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

// 跳转到收藏页面
const goToFavorite = () => {
  console.log('点击我的收藏按钮，跳转到收藏页面');
  router.push({ path: '/favorite' });
}

// 使用 reactive 管理表单数据
const form = reactive({
  id: '',
  username: '',
  name: '',
  avatar: '',
  sex: '',
  phone: '',
  email: '',
  role: ''
})

// 名称验证相关
const nameError = ref('')
const originalName = ref('')

// 图片URL处理
const getImageUrl = (avatar) => {
  console.log('处理头像URL, 原始值:', avatar);

  if (!avatar) {
    console.log('头像为空，返回默认头像');
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }

  // 如果已经是完整URL，直接返回
  if (avatar.startsWith('http')) {
    console.log('完整URL:', avatar);
    return avatar
  }

  // 如果是以 /api/files/preview/ 开头的路径，直接拼接基础URL
  if (avatar.startsWith('/api/files/preview/')) {
    const fullUrl = `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}${avatar}`
    console.log('拼接预览路径:', fullUrl);
    return fullUrl
  }

  // 如果是以 /api/files/ 开头的路径，直接拼接基础URL
  if (avatar.startsWith('/api/files/')) {
    const fullUrl = `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}${avatar}`
    console.log('拼接API路径:', fullUrl);
    return fullUrl
  }

  // 如果是以 /files/ 开头的完整路径，直接拼接基础URL
  if (avatar.startsWith('/files/')) {
    const fullUrl = `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api${avatar}`
    console.log('拼接完整路径:', fullUrl);
    return fullUrl
  }

  // 如果是文件名，拼接完整URL
  const fullUrl = `${import.meta.env.VITE_BASE_URL || 'http://localhost:9090'}/api/files/preview/${avatar}`
  console.log('拼接预览URL:', fullUrl);
  return fullUrl
}

// 加载用户信息
const loadUserInfo = async () => {
  try {
    // 获取本地存储的用户信息
    const localUser = JSON.parse(localStorage.getItem('system-user') || '{}')

    console.log('=== Person.vue 加载用户信息 ===')
    console.log('localStorage中的用户数据:', localUser)
    console.log('Token状态:', localUser.token ? '存在' : '缺失')
    if (localUser.token) {
      console.log('Token内容:', localUser.token.substring(0, 30) + '...')
    }

    if (!localUser.id) {
      ElMessage.error('用户未登录')
      return
    }

    let res
    if (localUser.role === 'ADMIN') {
      // 管理员根据ID查询管理员信息
      res = await request.get('/api/admin/selectById/' + localUser.id)
    } else {
      // 普通用户根据ID查询用户信息
      res = await request.get('/api/user/selectById/' + localUser.id)
    }

    if (res.code === '200' && res.data) {
      // 直接使用后端返回的字段名
      const userData = res.data
      console.log('后端返回的用户数据:', userData)
      console.log('头像字段值:', userData.avatar)

      const formattedData = {
        id: userData.id,
        username: userData.username,
        name: userData.name,
        avatar: userData.avatar || '',
        sex: userData.sex || '',
        phone: userData.phone,
        email: userData.email,
        role: userData.role || localUser.role // 保留原有角色
      }

      console.log('格式化后的数据:', formattedData)

      // 将转换后的数据设置到表单中
      Object.assign(form, formattedData)

      // 保存原始名称用于验证
      originalName.value = userData.name || ''

      // 更新本地存储（保留原有的token，不要覆盖）
      const updatedUser = {
        ...localUser,  // 保留原有的所有信息（包括token）
        ...formattedData,
        token: localUser.token  // 确保token不被覆盖
      }
      console.log('✅ Person.vue: 保存到localStorage，Token状态:', updatedUser.token ? '存在' : '缺失')
      console.log('✅ Token内容:', updatedUser.token ? updatedUser.token.substring(0, 30) + '...' : '无')
      localStorage.setItem('system-user', JSON.stringify(updatedUser))
    } else {
      ElMessage.error(res.msg || '获取用户信息失败')
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

const handleFileUpload = (response, file, fileList) => {
  console.log('=== Person.vue 头像上传 ===')
  console.log('上传响应:', response)
  console.log('文件对象:', file)
  console.log('文件列表:', fileList)

  if (response && response.code === '200' && response.data) {
    console.log('✅ 上传成功，返回的头像路径:', response.data)
    form.avatar = response.data
    console.log('✅ form.avatar 已更新:', form.avatar)
    ElMessage.success('头像上传成功')
  } else {
    console.error('❌ 上传失败:', response)
    ElMessage.error(response.msg || '头像上传失败')
  }
}

// 检查名称是否重复
const checkName = async () => {
  const name = form.name
  
  // 如果名称为空
  if (!name || name.trim() === '') {
    nameError.value = '名称不能为空'
    return false
  }
  
  // 如果名称没有变化，不需要检查
  if (name === originalName.value) {
    nameError.value = ''
    return true
  }
  
  // 名称格式验证
  if (name.length < 2 || name.length > 20) {
    nameError.value = '名称长度需在2-20个字符之间'
    return false
  }
  
  try {
    const res = await request.post('/api/user/checkName', {
      name: name,
      id: form.id
    })
    
    if (res.code === '200') {
      if (res.data === true) {
        nameError.value = ''
        return true
      } else {
        nameError.value = '该名称已被使用'
        return false
      }
    } else {
      nameError.value = res.msg || '检查名称失败'
      return false
    }
  } catch (error) {
    console.error('检查名称失败:', error)
    nameError.value = '网络错误，请重试'
    return false
  }
}

const emit = defineEmits(["updateUser"])

// 保存个人信息
const save = async () => {
  if (!form.name) {
    ElMessage.error('请输入名称')
    return
  }

  // 验证名称（如果名称有变化）
  if (form.name !== originalName.value) {
    const nameValid = await checkName()
    if (!nameValid) {
      ElMessage.error(nameError.value || '名称验证失败')
      return
    }
  }

  // 根据角色构建不同的请求数据
  let requestData = {}

  if (form.role === 'ADMIN') {
    // 管理员更新数据
    requestData = {
      id: form.id,
      username: form.username,
      name: form.name,
      avatar: form.avatar,
      role: form.role // 添加 role 字段
    }
  } else {
    // 普通用户更新数据
    requestData = {
      id: form.id,
      username: form.username,
      name: form.name,
      avatar: form.avatar,
      sex: form.sex,
      phone: form.phone,
      email: form.email,
      role: form.role // 添加 role 字段
    }
  }

  // 调试：查看要发送的数据
  console.log('保存数据:', requestData)

  try {
    const apiUrl = form.role === 'ADMIN' ? '/api/admin/update' : '/api/user/update'
    const res = await request.put(apiUrl, requestData)

    if (res.code === '200') {
      ElMessage.success('更新成功')
      // 更新原始名称
      originalName.value = form.name
      // 重新加载用户信息确保数据同步
      await loadUserInfo()
      emit('updateUser')
    } else {
      ElMessage.error(res.msg || '更新失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

// 组件挂载时加载用户信息
onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.avatar-uploader .avatar {
  width: 120px;
  height: 120px;
  display: block;
  border-radius: 50%;
  object-fit: cover;
}

.card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
</style>

<style>
.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 50%;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
  width: 120px;
  height: 120px;
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  text-align: center;
  line-height: 120px;
}
</style>