<template>
  <div class="security-page">
    <div class="header">
      <h1 class="title">账号与安全</h1>
      <div class="header-actions">
        <el-icon class="icon"><More /></el-icon>
        <el-icon class="icon"><Sunny /></el-icon>
      </div>
    </div>

    <div class="content">
      <div class="security-item" @click="bindPhone">
        <div class="item-left">
          <span class="item-label">手机号</span>
        </div>
        <div class="item-right">
          <span class="item-value">{{ user.phone || '未绑定' }}</span>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="security-item" @click="bindEmail">
        <div class="item-left">
          <span class="item-label">邮箱号</span>
        </div>
        <div class="item-right">
          <span class="item-value">{{ user.email || '未绑定' }}</span>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="security-item" @click="changePassword">
        <div class="item-left">
          <span class="item-label">修改密码</span>
        </div>
        <div class="item-right">
          <span class="item-desc">定期更换密码可提高账户安全性</span>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="logout-section">
        <el-button type="danger" class="logout-button" @click="confirmLogout">
          <el-icon class="logout-icon"><Warning /></el-icon>
          注销账号
        </el-button>
        <p class="logout-tip">
          注销后您的所有农场数据、订单记录及认证信息将被永久移除且不可恢复。请谨慎操作。
        </p>
      </div>
    </div>

    <!-- 绑定手机对话框 -->
    <el-dialog v-model="phoneDialogVisible" title="绑定手机号" width="90%" max-width="400px">
      <el-form :model="phoneForm" label-width="80px">
        <el-form-item label="手机号">
          <el-input v-model="phoneForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="验证码">
          <div class="verification-code">
            <el-input v-model="phoneForm.code" placeholder="请输入验证码" />
            <el-button 
              type="primary" 
              class="code-button" 
              :disabled="countdown > 0"
              @click="sendCode"
            >
              {{ countdown > 0 ? `${countdown}秒后重发` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="phoneDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPhone">确定</el-button>
      </template>
    </el-dialog>

    <!-- 验证码显示对话框 -->
    <el-dialog 
      v-model="codeDisplayVisible" 
      title="验证码" 
      width="90%" 
      max-width="180px"
      :close-on-click-modal="true"
      @close="closeCodeDialog"
    >
      <div class="code-display-content">
        <div class="code-display-number">{{ generatedCode }}</div>
        <div class="code-display-countdown">{{ codeCountdown }}秒后自动关闭</div>
      </div>
    </el-dialog>

    <!-- 绑定邮箱对话框 -->
    <el-dialog v-model="emailDialogVisible" title="绑定邮箱" width="90%" max-width="400px">
      <el-form :model="emailForm" label-width="80px">
        <el-form-item label="邮箱地址">
          <el-input v-model="emailForm.email" placeholder="请输入邮箱地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="emailDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEmail">确定</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="90%" max-width="400px">
      <el-form :model="passwordForm" label-width="100px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPassword">确定</el-button>
      </template>
    </el-dialog>

    <!-- 注销账号确认对话框 -->
    <el-dialog v-model="logoutConfirmVisible" title="确认注销" width="90%" max-width="400px">
      <div class="logout-confirm-content">
        <el-icon class="warning-icon"><Warning /></el-icon>
        <p class="logout-confirm-text">
          确定要注销您的账号吗？注销后所有数据将被永久删除且不可恢复。
        </p>
        <el-input v-model="logoutForm.confirmText" placeholder="请输入'确认注销'以确认操作" class="confirm-input" />
      </div>
      <template #footer>
        <el-button @click="logoutConfirmVisible = false">取消</el-button>
        <el-button type="danger" @click="submitLogout">确认注销</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { More, Sunny, ArrowRight, Warning } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const user = ref(JSON.parse(localStorage.getItem('system-user') || '{}'))

// 对话框状态
const phoneDialogVisible = ref(false)
const emailDialogVisible = ref(false)
const passwordDialogVisible = ref(false)
const logoutConfirmVisible = ref(false)
const codeDisplayVisible = ref(false) // 验证码显示对话框

// 表单数据
const phoneForm = ref({
  phone: '',
  code: ''
})

const emailForm = ref({
  email: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const logoutForm = ref({
  confirmText: ''
})

// 验证码相关状态
const generatedCode = ref('') // 生成的验证码
const codeCountdown = ref(5) // 验证码显示倒计时（5秒）
const countdown = ref(0) // 发送按钮冷却倒计时（60秒）
let codeTimer = null // 验证码显示定时器
let countdownTimer = null // 冷却倒计时定时器

// 关闭验证码对话框
const closeCodeDialog = () => {
  if (codeTimer) {
    clearInterval(codeTimer)
    codeTimer = null
  }
  codeDisplayVisible.value = false
}

const bindPhone = () => {
  phoneDialogVisible.value = true
}

const bindEmail = () => {
  emailDialogVisible.value = true
}

const changePassword = () => {
  passwordDialogVisible.value = true
}

const confirmLogout = () => {
  logoutConfirmVisible.value = true
}

const sendCode = async () => {
  if (!phoneForm.value.phone) {
    ElMessage.warning('请输入手机号')
    return
  }
  
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(phoneForm.value.phone)) {
    ElMessage.warning('请输入正确的11位手机号')
    return
  }

  if (countdown.value > 0) {
    ElMessage.warning(`请等待${countdown.value}秒后再发送`)
    return
  }

  try {
    const response = await request.post('/api/verification/send', { phone: phoneForm.value.phone })
    if (response.code === '200' || response.code === 200) {
      generatedCode.value = response.data.code
      console.log('🔐 生成的验证码:', generatedCode.value)

      codeDisplayVisible.value = true
      codeCountdown.value = 5

      if (codeTimer) clearInterval(codeTimer)
      codeTimer = setInterval(() => {
        codeCountdown.value--
        if (codeCountdown.value <= 0) {
          clearInterval(codeTimer)
          codeTimer = null
          codeDisplayVisible.value = false
          console.log('⏰ 验证码显示窗口已关闭')
        }
      }, 1000)

      countdown.value = 60
      if (countdownTimer) clearInterval(countdownTimer)
      countdownTimer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(countdownTimer)
          countdownTimer = null
          console.log('✅ 可以重新发送验证码了')
        }
      }, 1000)

      ElMessage.success(`验证码已发送，有效期5分钟`)
    } else {
      ElMessage.error(response.msg || '验证码发送失败')
    }
  } catch (error) {
    ElMessage.error('验证码发送失败，请稍后重试')
  }
}

const submitPhone = () => {
  if (!phoneForm.value.phone) {
    ElMessage.warning('请输入手机号')
    return
  }

  // 验证手机号格式
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(phoneForm.value.phone)) {
    ElMessage.warning('请输入正确的11位手机号')
    return
  }

  // 校验验证码
  if (!phoneForm.value.code) {
    ElMessage.warning('请输入验证码')
    return
  }
  
  if (phoneForm.value.code !== generatedCode.value) {
    ElMessage.error('验证码错误，请重新获取')
    return
  }
  
  console.log('✅ 验证码校验通过')

  // 提交绑定手机逻辑 - 只传递需要更新的字段
  console.log('📱 正在保存手机号:', phoneForm.value.phone)
  request.put('/api/user/update', {
    id: user.value.id,
    phone: phoneForm.value.phone
  }).then(res => {
    console.log('✅ 手机号保存响应:', res)
    if (res.code === '200') {
      ElMessage.success('手机号绑定成功')
      phoneDialogVisible.value = false
      
      // 清理定时器
      if (codeTimer) {
        clearInterval(codeTimer)
        codeTimer = null
      }
      if (countdownTimer) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
      
      // 重置表单和状态
      phoneForm.value = { phone: '', code: '' }
      countdown.value = 0
      generatedCode.value = ''
      
      // 更新用户信息 - 保留所有原有数据，只更新phone
      const userData = JSON.parse(localStorage.getItem('system-user') || '{}')
      const updatedData = {
        ...userData,
        phone: phoneForm.value.phone,
        token: userData.token, // 确保Token不被覆盖
        role: userData.role || 'USER' // 确保role不被覆盖
      }
      user.value = updatedData
      localStorage.setItem('system-user', JSON.stringify(updatedData))
      console.log('✅ 已保存手机号到localStorage，role:', updatedData.role)
      
      // 重新加载用户信息，确保页面显示最新数据
      loadUserInfo()
    } else {
      ElMessage.error(res.msg || '绑定失败')
    }
  }).catch(err => {
    console.error('❌ 绑定手机号失败:', err)
    ElMessage.error('绑定失败: ' + (err.message || err))
  })
}

const submitEmail = () => {
  if (!emailForm.value.email) {
    ElMessage.warning('请输入邮箱地址')
    return
  }
  
  // 验证邮箱格式
  const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  if (!emailRegex.test(emailForm.value.email)) {
    ElMessage.warning('请输入正确的邮箱地址')
    return
  }
  
  // 提交绑定邮箱逻辑 - 只传递需要更新的字段
  console.log('📧 正在保存邮箱:', emailForm.value.email)
  request.put('/api/user/update', {
    id: user.value.id,
    email: emailForm.value.email
  }).then(res => {
    console.log('✅ 邮箱保存响应:', res)
    if (res.code === '200') {
      ElMessage.success('邮箱绑定成功')
      emailDialogVisible.value = false
      // 更新用户信息 - 保留所有原有数据，只更新email
      const userData = JSON.parse(localStorage.getItem('system-user') || '{}')
      const updatedData = {
        ...userData,
        email: emailForm.value.email,
        token: userData.token, // 确保Token不被覆盖
        role: userData.role || 'USER' // 确保role不被覆盖
      }
      user.value = updatedData
      localStorage.setItem('system-user', JSON.stringify(updatedData))
      console.log('✅ 已保存邮箱到localStorage，role:', updatedData.role)
      
      // 重新加载用户信息，确保页面显示最新数据
      loadUserInfo()
    } else {
      ElMessage.error(res.msg || '绑定失败')
    }
  }).catch(err => {
    console.error('❌ 绑定邮箱失败:', err)
    ElMessage.error('绑定失败: ' + (err.message || err))
  })
}

const submitPassword = () => {
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword || !passwordForm.value.confirmPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.warning('两次密码输入不一致')
    return
  }
  // 提交修改密码逻辑
  request.put('/api/updatePassword', {
    id: user.value.id,
    username: user.value.username,
    password: passwordForm.value.oldPassword,
    newPassword: passwordForm.value.newPassword,
    role: user.value.role
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('密码修改成功')
      passwordDialogVisible.value = false
    } else {
      ElMessage.error(res.msg || '修改失败')
    }
  }).catch(err => {
    console.error('修改密码失败:', err)
    ElMessage.error('修改失败')
  })
}

const submitLogout = () => {
  if (logoutForm.value.confirmText !== '确认注销') {
    ElMessage.warning('请输入正确的确认信息')
    return
  }
  // 提交注销账号逻辑
  ElMessageBox.confirm('确定要注销账号吗？此操作不可恢复。', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 执行注销操作
    localStorage.removeItem('system-user')
    ElMessage.success('账号已注销')
    router.push('/login')
  }).catch(() => {
    // 取消操作
  })
  logoutConfirmVisible.value = false
}

onMounted(() => {
  // 加载用户信息
  loadUserInfo()
})

const loadUserInfo = () => {
  if (user.value.id) {
    // 从后端获取最新的用户信息
    request.get(`/api/user/selectById/${user.value.id}`).then(res => {
      if (res.code === '200' && res.data) {
        // 合并数据，保留原有的token和role
        const updatedData = {
          ...user.value,
          ...res.data,
          token: user.value.token,
          role: user.value.role
        }
        user.value = updatedData
        localStorage.setItem('system-user', JSON.stringify(updatedData))
      }
    }).catch(err => {
      console.error('获取用户信息失败:', err)
    })
  }
}
</script>

<style scoped>
.security-page {
  min-height: 100vh;
  background-color: #f8f9fa;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 100;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 16px;
}

.icon {
  font-size: 20px;
  color: #666;
}

.content {
  padding: 20px 0;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background-color: #fff;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.security-item:hover {
  background-color: #f5f7fa;
}

.item-left {
  flex: 1;
}

.item-label {
  font-size: 16px;
  color: #333;
}

.item-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.item-value {
  font-size: 14px;
  color: #999;
}

.item-desc {
  font-size: 12px;
  color: #999;
  text-align: right;
  max-width: 200px;
}

.arrow-icon {
  font-size: 16px;
  color: #999;
}

.logout-section {
  margin-top: 40px;
  padding: 0 20px;
}

.logout-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.logout-icon {
  font-size: 18px;
}

.logout-tip {
  margin-top: 12px;
  font-size: 12px;
  color: #999;
  line-height: 1.5;
  text-align: center;
  padding: 0 20px;
}

.verification-code {
  display: flex;
  gap: 10px;
}

.code-button {
  flex-shrink: 0;
  width: 120px;
}

.logout-confirm-content {
  text-align: center;
  padding: 20px 0;
}

.warning-icon {
  font-size: 48px;
  color: #e6a23c;
  margin-bottom: 16px;
}

.logout-confirm-text {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
  margin-bottom: 20px;
}

.confirm-input {
  margin-top: 20px;
}

/* 验证码显示对话框样式 */
.code-display-content {
  text-align: center;
  padding: 15px 10px;
}

.code-display-number {
  font-size: 32px;
  font-weight: bold;
  letter-spacing: 4px;
  margin-bottom: 12px;
  font-family: 'Courier New', monospace;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: pulse 1s ease-in-out infinite alternate;
}

@keyframes pulse {
  from {
    transform: scale(1);
    opacity: 0.9;
  }
  to {
    transform: scale(1.05);
    opacity: 1;
  }
}

.code-display-countdown {
  font-size: 12px;
  color: #999;
  padding: 6px 14px;
  background-color: #f5f7fa;
  border-radius: 15px;
  display: inline-block;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header {
    padding: 12px 16px;
  }
  
  .security-item {
    padding: 14px 16px;
  }
  
  .logout-section {
    padding: 0 16px;
  }
  
  .item-desc {
    max-width: 150px;
  }
}
</style>