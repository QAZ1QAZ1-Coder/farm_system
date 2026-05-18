<template>
  <div class="login-page">
    <!-- Main Content Canvas -->
    <main class="main-container">
      <!-- Decorative Elements for depth -->
      <div class="decor-1"></div>
      <div class="decor-2"></div>

      <!-- Login Container -->
      <div class="login-container">
        <!-- Organic Card -->
        <div class="organic-card">
          <div class="header-section">
            <h1 class="title">管理员登录</h1>
            <p class="subtitle">欢迎回到管理系统</p>
          </div>

          <!-- Tabs -->
          <div class="tabs-container">
            <button 
              :class="['tab-button', 'tab-active']"
            >
              账号登录
            </button>
          </div>

          <!-- Form -->
          <form @submit.prevent="handleLogin" class="form-container">
            <!-- 账号登录模式 -->
            <div class="field-group">
              <label class="field-label">账号 / 手机号 / 邮箱</label>
              <div class="input-wrapper">
                <span class="input-icon material-symbols-outlined">person</span>
                <input 
                  v-model="formData.account"
                  class="form-input" 
                  placeholder="请输入管理员账号"
                  type="text"
                />
              </div>
            </div>
            <div class="field-group">
              <div class="password-header">
                <label class="field-label">登录密码</label>
                <a class="forgot-link" href="#" @click.prevent="showForgotPasswordModal = true">忘记密码?</a>
              </div>
              <div class="input-wrapper">
                <span class="input-icon material-symbols-outlined">lock</span>
                <input 
                  v-model="formData.password"
                  class="form-input" 
                  placeholder="请输入您的密码"
                  :type="showPassword ? 'text' : 'password'"
                />
                <button 
                  type="button"
                  class="password-toggle material-symbols-outlined"
                  @click="showPassword = !showPassword"
                >
                  {{ showPassword ? 'visibility' : 'visibility_off' }}
                </button>
              </div>
            </div>

            <!-- Submit Button -->
            <button type="submit" class="submit-btn">登录管理账户</button>
          </form>

          <!-- Social Login -->
          <div class="social-section">
            <div class="divider">
              <span class="divider-text">第三方快速登录</span>
            </div>
            <div class="social-icons">
              <button class="social-icon" @click="wechatLogin" title="微信扫码登录（测试号）">
                <span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">chat</span>
              </button>
              <button class="social-icon" @click="phoneLogin" title="手机号登录（模拟）">
                <span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">phone</span>
              </button>
            </div>
          </div>

          <p class="register-link">
            普通用户? <a class="register-link-highlight" href="/login">用户登录</a>
          </p>
        </div>
      </div>
    </main>

    <!-- 手机号登录弹出层 -->
    <div v-if="showPhoneLoginModal" class="modal-overlay" @click="closePhoneLoginModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>手机号登录</h3>
          <button class="modal-close" @click="closePhoneLoginModal">×</button>
        </div>
        <div class="modal-body">
          <div class="field-group">
            <label class="field-label">手机号</label>
            <div class="input-wrapper">
              <span class="input-icon material-symbols-outlined">phone</span>
              <input 
                v-model="phoneLoginForm.phone"
                class="form-input" 
                placeholder="请输入您的手机号"
                type="tel"
                maxlength="11"
              />
            </div>
          </div>
          <div class="field-group">
            <label class="field-label">验证码</label>
            <div class="code-input-wrapper">
              <div class="input-wrapper flex-1">
                <span class="input-icon material-symbols-outlined">verified</span>
                <input 
                  v-model="phoneLoginForm.verificationCode"
                  class="form-input" 
                  placeholder="请输入验证码"
                  type="text"
                  maxlength="6"
                />
              </div>
              <button type="button" class="code-btn" @click="sendPhoneVerificationCode">
                {{ phoneCountdown > 0 ? `${phoneCountdown}s` : '获取验证码' }}
              </button>
            </div>
          </div>
          <button type="button" class="submit-btn" @click="handlePhoneLogin">登录</button>
        </div>
      </div>
    </div>

    <!-- 忘记密码弹出层 -->
    <div v-if="showForgotPasswordModal" class="modal-overlay" @click="closeForgotPasswordModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>忘记密码</h3>
          <button class="modal-close" @click="closeForgotPasswordModal">×</button>
        </div>
        <div class="modal-body">
          <div class="field-group">
            <label class="field-label">手机号</label>
            <div class="input-wrapper">
              <span class="input-icon material-symbols-outlined">phone</span>
              <input 
                v-model="forgotPasswordForm.phone"
                class="form-input" 
                placeholder="请输入您的手机号"
                type="tel"
                maxlength="11"
              />
            </div>
          </div>
          <div class="field-group">
            <label class="field-label">验证码</label>
            <div class="code-input-wrapper">
              <div class="input-wrapper flex-1">
                <span class="input-icon material-symbols-outlined">verified</span>
                <input 
                  v-model="forgotPasswordForm.verificationCode"
                  class="form-input" 
                  placeholder="请输入验证码"
                  type="text"
                  maxlength="6"
                />
              </div>
              <button type="button" class="code-btn" @click="sendForgotPasswordVerificationCode">
                {{ forgotPasswordCountdown > 0 ? `${forgotPasswordCountdown}s` : '获取验证码' }}
              </button>
            </div>
          </div>
          <div class="field-group">
            <label class="field-label">新密码</label>
            <div class="input-wrapper">
              <span class="input-icon material-symbols-outlined">lock</span>
              <input 
                v-model="forgotPasswordForm.newPassword"
                class="form-input" 
                placeholder="请输入新密码"
                :type="showForgotPassword ? 'text' : 'password'"
              />
              <button 
                type="button"
                class="password-toggle material-symbols-outlined"
                @click="showForgotPassword = !showForgotPassword"
              >
                {{ showForgotPassword ? 'visibility' : 'visibility_off' }}
              </button>
            </div>
          </div>
          <div class="field-group">
            <label class="field-label">确认新密码</label>
            <div class="input-wrapper">
              <span class="input-icon material-symbols-outlined">lock</span>
              <input 
                v-model="forgotPasswordForm.confirmPassword"
                class="form-input" 
                placeholder="请确认新密码"
                :type="showForgotPassword ? 'text' : 'password'"
              />
            </div>
          </div>
          <button type="button" class="submit-btn" @click="handleForgotPassword">重置密码</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from "vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import router from "@/router";

const showPassword = ref(false);
const countdown = ref(0);

// 手机号登录弹出层相关变量
const showPhoneLoginModal = ref(false);
const phoneCountdown = ref(0);

// 忘记密码弹出层相关变量
const showForgotPasswordModal = ref(false);
const forgotPasswordCountdown = ref(0);
const showForgotPassword = ref(false);

const formData = reactive({
  account: '',
  password: '',
  phone: '',
  verificationCode: ''
});

const phoneLoginForm = reactive({
  phone: '',
  verificationCode: ''
});

const forgotPasswordForm = reactive({
  phone: '',
  verificationCode: '',
  newPassword: '',
  confirmPassword: ''
});

// 登录处理
const handleLogin = () => {
  // 账号登录逻辑
  if (!formData.account || !formData.password) {
    ElMessage.warning('请输入账号和密码');
    return;
  }

  const loginData = {
    username: formData.account,
    password: formData.password,
    role: 'ADMIN'
  };

  request.post('/api/login', loginData).then(res => {
    console.log('登录接口返回:', res);

    if (res.code === '200') {
      ElMessage.success("登录成功");

      const backendData = res.data;
      console.log('后端返回的原始数据:', backendData);

      const userInfo = {
        id: backendData.id || backendData.userId || backendData.userid || backendData.user_id,
        username: backendData.username,
        name: backendData.name,
        avatar: backendData.avatar || '',
        sex: backendData.sex || '',
        phone: backendData.phone,
        email: backendData.email,
        role: backendData.role || 'ADMIN',
        token: backendData.token
      };

      if (!userInfo.token) {
        ElMessage.error('登录失败：服务器未返回有效凭证');
        return;
      }

      console.log('转换后的用户信息:', userInfo);

      localStorage.setItem('system-user', JSON.stringify(userInfo));
      router.push('/admin/home');
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 发送验证码
const sendVerificationCode = () => {
  if (countdown.value > 0) return;
  
  if (!formData.phone || !/^1[3-9]\d{9}$/.test(formData.phone)) {
    ElMessage.error('请输入正确的手机号');
    return;
  }

  // 模拟发送验证码
  ElMessage.success('验证码已发送');
  countdown.value = 60;
  const timer = setInterval(() => {
    countdown.value--;
    if (countdown.value <= 0) {
      clearInterval(timer);
    }
  }, 1000);
};

// 发送验证码

// 微信扫码登录（测试号）
const wechatLogin = () => {
  ElMessage.info('正在获取微信授权...');
  
  // 使用标准微信OAuth2.0授权流程
  request.get('/api/user/wechat/authorize').then(res => {
    if (res.code === '200' && res.data && res.data.url) {
      ElMessage.success('正在跳转到微信授权页面...');
      window.location.href = res.data.url;
    } else {
      ElMessage.error('获取微信授权URL失败');
    }
  }).catch(error => {
    ElMessage.error('获取微信授权URL失败');
    console.error('获取微信授权URL错误:', error);
  });
};

// 打开手机号登录弹出层
const phoneLogin = () => {
  showPhoneLoginModal.value = true;
};

// 关闭手机号登录弹出层
const closePhoneLoginModal = () => {
  showPhoneLoginModal.value = false;
  // 重置表单
  phoneLoginForm.phone = '';
  phoneLoginForm.verificationCode = '';
  phoneCountdown.value = 0;
};

// 发送手机号验证码
const sendPhoneVerificationCode = async () => {
  if (phoneCountdown.value > 0) return;
  
  const phone = phoneLoginForm.phone;
  if (!phone) {
    ElMessage.warning('请输入手机号');
    return;
  }

  if (!/^1[3-9]\d{9}$/.test(phone)) {
    ElMessage.warning('请输入正确的手机号');
    return;
  }

  try {
    const response = await request.post('/api/verification/send', { phone });
    if (response.code === '200' || response.code === 200) {
      const code = response.data.code;
      ElMessage({
        message: `您的验证码是：<strong>${code}</strong>`,
        type: 'success',
        duration: 5000,
        dangerouslyUseHTMLString: true
      });
      
      phoneCountdown.value = 60;
      const timer = setInterval(() => {
        phoneCountdown.value--;
        if (phoneCountdown.value <= 0) {
          clearInterval(timer);
        }
      }, 1000);
    } else {
      ElMessage.error(response.msg || '验证码发送失败');
    }
  } catch (error) {
    ElMessage.error('验证码发送失败，请稍后重试');
  }
};

// 处理手机号登录
const handlePhoneLogin = () => {
  if (!phoneLoginForm.phone || !phoneLoginForm.verificationCode) {
    ElMessage.warning('请输入手机号和验证码');
    return;
  }

  // 调用后端手机号登录接口
  ElMessage.info('正在登录...');
  
  const loginData = {
    phone: phoneLoginForm.phone,
    code: phoneLoginForm.verificationCode,
    role: 'ADMIN'
  };
  
  request.post('/api/user/login/phone', loginData).then(res => {
    if (res.code === '200') {
      const userData = res.data;
      
      // 构建用户信息对象
      const userInfo = {
        id: userData.id,
        username: userData.username,
        name: userData.name,
        phone: userData.phone,
        email: userData.email,
        role: userData.role || 'ADMIN',
        avatar: userData.avatar,
        token: userData.token
      };
      
      ElMessage.success('登录成功！');
      localStorage.setItem('system-user', JSON.stringify(userInfo));
      
      // 关闭弹出层
      closePhoneLoginModal();
      
      // 跳转到管理员首页
      router.push('/admin/home');
    } else {
      ElMessage.error(res.msg || '登录失败');
    }
  }).catch(error => {
    console.error('手机号登录错误:', error);
    ElMessage.error('登录失败，请稍后重试');
  });
};

// 处理微信回调（页面加载时检查）
const handleWechatCallback = () => {
  const urlParams = new URLSearchParams(window.location.search);
  const wechatData = urlParams.get('wechat');
  const error = urlParams.get('error');
  
  if (error) {
    ElMessage.error(decodeURIComponent(error));
    return;
  }
  
  if (wechatData) {
    try {
      const accountData = JSON.parse(decodeURIComponent(wechatData));
      console.log('微信登录返回数据:', accountData);
      
      if (!accountData.token) {
        ElMessage.error('微信登录失败：服务器未返回有效凭证');
        return;
      }
      
      accountData.role = 'ADMIN';
      
      localStorage.setItem('system-user', JSON.stringify(accountData));
      
      ElMessage.success('微信登录成功！');
      
      window.history.replaceState({}, '', '/admin-login');
      setTimeout(() => {
        router.push('/admin/home');
      }, 1000);
    } catch (e) {
      ElMessage.error('处理微信登录数据失败');
      console.error('解析微信登录数据错误:', e);
    }
  }
};

// 关闭忘记密码弹出层
const closeForgotPasswordModal = () => {
  showForgotPasswordModal.value = false;
  // 重置表单
  forgotPasswordForm.phone = '';
  forgotPasswordForm.verificationCode = '';
  forgotPasswordForm.newPassword = '';
  forgotPasswordForm.confirmPassword = '';
  forgotPasswordCountdown.value = 0;
  showForgotPassword.value = false;
};

// 发送忘记密码验证码
const sendForgotPasswordVerificationCode = async () => {
  if (forgotPasswordCountdown.value > 0) return;
  
  const phone = forgotPasswordForm.phone;
  if (!phone) {
    ElMessage.warning('请输入手机号');
    return;
  }

  if (!/^1[3-9]\d{9}$/.test(phone)) {
    ElMessage.warning('请输入正确的手机号');
    return;
  }

  try {
    const response = await request.post('/api/verification/send', { phone });
    if (response.code === '200' || response.code === 200) {
      const code = response.data.code;
      ElMessage({
        message: `您的验证码是：<strong>${code}</strong>`,
        type: 'success',
        duration: 5000,
        dangerouslyUseHTMLString: true
      });
      
      forgotPasswordCountdown.value = 60;
      const timer = setInterval(() => {
        forgotPasswordCountdown.value--;
        if (forgotPasswordCountdown.value <= 0) {
          clearInterval(timer);
        }
      }, 1000);
    } else {
      ElMessage.error(response.msg || '验证码发送失败');
    }
  } catch (error) {
    ElMessage.error('验证码发送失败，请稍后重试');
  }
};

// 处理忘记密码
const handleForgotPassword = () => {
  // 表单验证
  if (!forgotPasswordForm.phone) {
    ElMessage.warning('请输入手机号');
    return;
  }
  
  if (!/^1[3-9]\d{9}$/.test(forgotPasswordForm.phone)) {
    ElMessage.warning('请输入正确的手机号');
    return;
  }
  
  if (!forgotPasswordForm.verificationCode) {
    ElMessage.warning('请输入验证码');
    return;
  }
  
  if (!forgotPasswordForm.newPassword) {
    ElMessage.warning('请输入新密码');
    return;
  }
  
  if (!forgotPasswordForm.confirmPassword) {
    ElMessage.warning('请确认新密码');
    return;
  }
  
  if (forgotPasswordForm.newPassword !== forgotPasswordForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致');
    return;
  }
  
  // 调用后端重置密码接口
  ElMessage.info('正在重置密码...');
  
  const resetData = {
    phone: forgotPasswordForm.phone,
    code: forgotPasswordForm.verificationCode,
    newPassword: forgotPasswordForm.newPassword
  };
  
  request.post('/api/user/reset/password', resetData).then(res => {
    if (res.code === '200') {
      ElMessage.success('密码重置成功！');
      
      // 关闭弹出层
      closeForgotPasswordModal();
      
      // 可以选择跳转到登录页或其他页面
    } else {
      ElMessage.error(res.msg || '密码重置失败');
    }
  }).catch(error => {
    console.error('重置密码错误:', error);
    // 处理401错误，提供更友好的提示
    if (error.response && error.response.status === 401) {
      ElMessage.error('验证码错误或已过期，请重新获取验证码');
    } else if (error.message === 'Network Error') {
      ElMessage.error('网络连接失败，请检查网络');
    } else {
      ElMessage.error('密码重置失败，请稍后重试');
    }
  });
};

// 页面加载时检查微信回调
onMounted(() => {
  localStorage.removeItem('system-merchant');
  localStorage.removeItem('system-user');
  handleWechatCallback();
});
</script>

<style scoped>
/* 全局样式重置与基础 */
.login-page {
  min-height: 100vh;
  background-color: #faf9f5;
  font-family: 'Manrope', sans-serif;
  overflow-x: hidden;
}

/* 果园背景 */
.main-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 3rem 0;
  background-image: linear-gradient(rgba(21, 66, 18, 0.05), rgba(255, 255, 255, 0.1)),
    url('../../../vue/public/login3.png');
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  backdrop-filter: blur(2px);
}

/* 装饰性元素 */
.decor-1 {
  position: absolute;
  top: 25%;
  left: 2.5rem;
  width: 12rem;
  height: 12rem;
  background-color: rgba(188, 240, 174, 0.3);
  border-radius: 9999px;
  filter: blur(3rem);
  opacity: 0.5;
  pointer-events: none;
}

.decor-2 {
  position: absolute;
  bottom: 25%;
  right: 2.5rem;
  width: 18rem;
  height: 18rem;
  background-color: rgba(240, 189, 139, 0.3);
  border-radius: 9999px;
  filter: blur(3rem);
  opacity: 0.5;
  pointer-events: none;
}

/* 登录容器 */
.login-container {
  width: 100%;
  max-width: 520px;
  padding: 0 1.5rem;
  position: relative;
  z-index: 10;
}

/* 有机卡片 */
.organic-card {
  border-radius: 4rem 3rem 5rem 3.5rem;
  background-color: rgba(255, 255, 255, 0.9);
  padding: 2.5rem 3.5rem;
  box-shadow: 0 20px 50px -12px rgba(21, 66, 18, 0.15), 0 4px 12px -2px rgba(21, 66, 18, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(12px);
}

/* 头部区域 */
.header-section {
  margin-bottom: 2.5rem;
  text-align: center;
}

.user-badge {
  display: inline-block;
  padding: 0.375rem 1.25rem;
  border-radius: 9999px;
  background-color: #ffca98;
  color: #7a532a;
  font-size: 10px;
  font-weight: 900;
  text-transform: uppercase;
  letter-spacing: 0.2em;
  margin-bottom: 1.5rem;
}

.title {
  font-family: 'Epilogue', sans-serif;
  font-weight: 900;
  font-size: 2.25rem;
  color: #154212;
  letter-spacing: -0.025em;
  margin-bottom: 0.75rem;
}

.subtitle {
  color: #42493e;
  font-weight: 500;
  font-size: 0.875rem;
  opacity: 0.8;
}

/* Tab 样式 */
.tabs-container {
  display: flex;
  padding: 0.25rem;
  background-color: rgba(244, 244, 240, 0.6);
  border-radius: 1.5rem;
  margin-bottom: 2.5rem;
  box-shadow: inset 2px 2px 5px rgba(0, 0, 0, 0.08), inset -2px -2px 5px rgba(255, 255, 255, 0.7);
}

.tab-button {
  flex: 1;
  padding: 0.875rem 0;
  font-size: 0.875rem;
  font-weight: 700;
  border-radius: 0.75rem;
  transition: all 0.3s ease;
  cursor: pointer;
  background: transparent;
  border: none;
}

.tab-active {
  background-color: white;
  color: #154212;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.tab-inactive {
  color: rgba(66, 73, 62, 0.7);
}

.tab-inactive:hover {
  color: #154212;
}

/* 表单样式 */
.form-container {
  display: flex;
  flex-direction: column;
  gap: 1.75rem;
}

.field-group {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.field-label {
  display: block;
  font-size: 0.75rem;
  font-weight: 900;
  color: #42493e;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  padding-left: 0.25rem;
}

.input-wrapper {
  position: relative;
}

.input-icon {
  position: absolute;
  left: 1.25rem;
  top: 50%;
  transform: translateY(-50%);
  color: #c2c9bb;
  transition: color 0.2s;
  font-size: 1.5rem;
}

.input-wrapper:focus-within .input-icon {
  color: #154212;
}

.form-input {
  width: 100%;
  padding: 1.125rem 1.25rem 1.125rem 3.5rem;
  border-radius: 1.5rem;
  background-color: rgba(244, 244, 240, 0.5);
  border: none;
  font-weight: 500;
  transition: all 0.2s;
  box-shadow: inset 3px 3px 8px rgba(0, 0, 0, 0.08), inset -3px -3px 8px rgba(255, 255, 255, 0.9);
}

.form-input:focus {
  outline: none;
  box-shadow: 0 0 0 2px rgba(59, 105, 52, 0.4), inset 3px 3px 8px rgba(0, 0, 0, 0.08), inset -3px -3px 8px rgba(255, 255, 255, 0.9);
}

.form-input::placeholder {
  color: rgba(114, 121, 110, 0.4);
}

.password-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-left: 0.25rem;
}

.forgot-link {
  font-size: 10px;
  color: #154212;
  font-weight: 900;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  text-decoration: none;
}

.forgot-link:hover {
  text-decoration: underline;
}

.password-toggle {
  position: absolute;
  right: 1.25rem;
  top: 50%;
  transform: translateY(-50%);
  color: #c2c9bb;
  background: none;
  border: none;
  cursor: pointer;
  transition: color 0.2s;
  font-size: 1.5rem;
}

.password-toggle:hover {
  color: #1b1c1a;
}

/* 验证码区域 */
.code-input-wrapper {
  display: flex;
  gap: 0.75rem;
  align-items: center;
}

.flex-1 {
  flex: 1;
}

.code-btn {
  padding: 0.75rem 1.25rem;
  background-color: #e9e8e4;
  border: none;
  border-radius: 1rem;
  font-weight: 700;
  font-size: 0.875rem;
  color: #154212;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.code-btn:hover {
  background-color: #dbdad6;
}

/* 提交按钮 */
.submit-btn {
  width: 100%;
  padding: 1.25rem 0;
  border-radius: 9999px;
  background: linear-gradient(to bottom right, #154212, #2d5a27);
  color: white;
  font-family: 'Epilogue', sans-serif;
  font-weight: 900;
  font-size: 1.125rem;
  border: none;
  cursor: pointer;
  box-shadow: 0 15px 35px -5px rgba(21, 66, 18, 0.4);
  transition: all 0.2s;
  margin-top: 1rem;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 20px 45px -5px rgba(21, 66, 18, 0.5);
}

.submit-btn:active {
  transform: translateY(2px) scale(0.98);
}

/* 社交登录区域 */
.social-section {
  margin-top: 3rem;
}

.divider {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 2rem;
}

.divider::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
  background-color: #e9e8e4;
}

.divider-text {
  background-color: rgba(255, 255, 255, 0.9);
  padding: 0 1.25rem;
  font-size: 10px;
  font-weight: 900;
  color: #c2c9bb;
  position: relative;
  z-index: 10;
  text-transform: uppercase;
  letter-spacing: 0.2em;
}

.social-icons {
  display: flex;
  justify-content: center;
  gap: 2rem;
}

.social-icon {
  width: 3.5rem;
  height: 3.5rem;
  border-radius: 1rem;
  background-color: rgba(244, 244, 240, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #42493e;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: inset 3px 3px 8px rgba(0, 0, 0, 0.08), inset -3px -3px 8px rgba(255, 255, 255, 0.9);
}

.social-icon:hover {
  background-color: rgba(21, 66, 18, 0.1);
  color: #154212;
}

.social-icon .material-symbols-outlined {
  font-size: 1.5rem;
}

/* 注册链接 */
.register-link {
  margin-top: 3rem;
  text-align: center;
  font-size: 0.875rem;
  font-weight: 600;
  color: #42493e;
}

.register-link-highlight {
  color: #154212;
  font-weight: 900;
  text-decoration: none;
  margin-left: 0.25rem;
}

.register-link-highlight:hover {
  text-decoration: underline;
}

/* 响应式调整 */
@media (max-width: 640px) {
  .organic-card {
    padding: 1.5rem 2rem;
  }
  
  .title {
    font-size: 1.75rem;
  }
  
  .login-container {
    padding: 0 1rem;
  }
}

/* Material Icons 字体引入需要确保已加载，但用户已通过link引入，此处作为fallback */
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
  -webkit-font-feature-settings: 'liga';
  -webkit-font-smoothing: antialiased;
}

/* 弹出层样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  width: 90%;
  max-width: 400px;
  overflow: hidden;
  animation: modalFadeIn 0.3s ease;
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #e8e8e8;
}

.modal-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: all 0.2s;
}

.modal-close:hover {
  background: #f0f0f0;
  color: #333;
}

.modal-body {
  padding: 24px;
}

.modal-body .field-group {
  margin-bottom: 20px;
}

.modal-body .submit-btn {
  margin-top: 24px;
}
</style>