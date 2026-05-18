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
          <!-- 禁用账号提示横幅 -->
          <div v-if="isDisabled" class="disable-banner">
            <div class="banner-header">
              <span class="banner-icon">⚠️</span>
              <div class="banner-text">
                <h3 class="banner-title">账号已被禁用</h3>
                <p class="banner-reason">{{ disableReason }}</p>
              </div>
            </div>
            <button type="button" class="btn-unlock-request" @click="showUnlockDialog = true">
              <span>📝</span>
              <span>点击申请解封账号</span>
              <span class="btn-arrow">→</span>
            </button>
          </div>

          <div class="header-section">
            <h1 class="title">登录</h1>
            <p class="subtitle">欢迎回到合作计划</p>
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
                  placeholder="请输入您的账号" 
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
            <button type="submit" class="submit-btn">登录账户</button>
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
            还没有账号? <a class="register-link-highlight" href="/register">立即注册</a>
          </p>

          <!-- 商家登录入口 -->
          <div class="merchant-login-section">
            <div class="divider">
              <span class="divider-text">其他登录方式</span>
            </div>
            <p class="merchant-login-link">
              商家用户? <a class="merchant-login-highlight" href="/merchant-login">商家登录</a>
            </p>
          </div>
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

    <!-- 解封申请弹出层 -->
    <div v-if="showUnlockDialog" class="modal-overlay" @click="closeUnlockDialog">
      <div class="modal-content unlock-modal" @click.stop>
        <div class="modal-header">
          <h3>🔓 申请解封账号</h3>
          <button type="button" class="modal-close" @click="closeUnlockDialog">×</button>
        </div>
        <div class="modal-body">
          <!-- 禁用原因显示 -->
          <div class="disable-reason-box">
            <p><strong>禁用原因：</strong></p>
            <p>{{ disableReason }}</p>
          </div>

          <!-- 解封说明 -->
          <div class="unlock-notice">
            <p>💡 请填写以下信息，管理员将在24小时内审核您的解封申请。</p>
          </div>

          <!-- 申请理由 -->
          <div class="field-group">
            <label class="field-label">申请理由 *</label>
            <textarea 
              v-model="unlockForm.reason"
              class="form-textarea"
              placeholder="请详细说明您希望解封的原因（至少10个字）..."
              rows="4"
              maxlength="500"
            ></textarea>
            <span class="char-count">{{ unlockForm.reason.length }}/500</span>
          </div>

          <!-- 联系方式 -->
          <div class="field-group">
            <label class="field-label">联系电话 *</label>
            <div class="input-wrapper">
              <span class="input-icon material-symbols-outlined">phone</span>
              <input 
                v-model="unlockForm.contactPhone"
                class="form-input"
                placeholder="请输入手机号，方便管理员联系您"
                type="text"
              />
            </div>
          </div>

          <!-- 联系邮箱 -->
          <div class="field-group">
            <label class="field-label">联系邮箱 *</label>
            <div class="input-wrapper">
              <span class="input-icon material-symbols-outlined">mail</span>
              <input 
                v-model="unlockForm.contactEmail"
                class="form-input"
                placeholder="请输入邮箱"
                type="email"
              />
            </div>
          </div>

          <!-- 提交按钮 -->
          <div class="unlock-actions">
            <button type="button" class="btn-cancel" @click="closeUnlockDialog">取消</button>
            <button type="button" class="btn-submit-unlock" @click="submitUnlockRequest">
              提交解封申请
            </button>
          </div>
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

// 账号禁用相关变量
const isDisabled = ref(false);
const disableReason = ref('');
const showUnlockDialog = ref(false);

// 解封申请表单
const unlockForm = reactive({
  reason: '',
  contactPhone: '',
  contactEmail: ''
});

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
    role: 'USER'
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
        role: backendData.role,
        token: backendData.token
      };

      if (!userInfo.token) {
        ElMessage.error('登录失败：服务器未返回有效凭证');
        return;
      }

      console.log('转换后的用户信息:', userInfo);

      localStorage.setItem('system-user', JSON.stringify(userInfo));
      if (userInfo.role === 'ADMIN') {
        router.push('/admin/home');
      } else {
        router.push('/home');
      }
    } else {
      // 检测账号是否被禁用
      const errorMsg = res.msg || '';
      if (errorMsg.includes('禁用') || errorMsg.includes('封禁') || errorMsg.includes('disabled')) {
        isDisabled.value = true;
        disableReason.value = errorMsg;
        ElMessage.error('您的账号已被禁用，请申请解封');
      } else {
        ElMessage.error(errorMsg);
      }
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
    code: phoneLoginForm.verificationCode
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
        role: userData.role,
        avatar: userData.avatar,
        token: userData.token
      };
      
      ElMessage.success('登录成功！');
      localStorage.setItem('system-user', JSON.stringify(userInfo));
      
      closePhoneLoginModal();
      
      if (userInfo.role === 'ADMIN') {
        router.push('/admin/home');
      } else {
        router.push('/home');
      }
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
      
      localStorage.setItem('system-user', JSON.stringify(accountData));
      
      ElMessage.success('微信登录成功！');
      
      window.history.replaceState({}, '', '/login');
      setTimeout(() => {
        if (accountData.role === 'ADMIN') {
          router.push('/admin/home');
        } else {
          router.push('/home');
        }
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

// 提交解封申请
const submitUnlockRequest = () => {
  if (!unlockForm.reason || unlockForm.reason.trim().length < 10) {
    ElMessage.warning('请输入至少10个字的申请理由');
    return;
  }
  if (!unlockForm.contactPhone || unlockForm.contactPhone.trim().length < 8) {
    ElMessage.warning('请输入有效的联系电话');
    return;
  }
  if (!unlockForm.contactEmail || unlockForm.contactEmail.trim().length < 6) {
    ElMessage.warning('请输入有效的联系邮箱');
    return;
  }

  const requestData = {
    username: formData.account,
    roleType: 'USER',
    appealReason: unlockForm.reason.trim(),
    contactPhone: unlockForm.contactPhone.trim(),
    contactEmail: unlockForm.contactEmail.trim()
  };

  request.post('/api/appeal/submit', requestData).then(res => {
    if (res.code === '200') {
      ElMessage({
        message: '✅ 您已提交申诉，预计24小时内处理',
        type: 'success',
        duration: 5000,
        showClose: true
      });
      showUnlockDialog.value = false;
      // 隐藏禁用横幅
      isDisabled.value = false;
      // 重置表单
      unlockForm.reason = '';
      unlockForm.contactPhone = '';
      unlockForm.contactEmail = '';
    } else {
      ElMessage.error(res.msg || '提交失败');
    }
  }).catch(error => {
    console.error('提交解封申请错误:', error);
    ElMessage.error('网络错误，请稍后重试');
  });
};

// 关闭解封弹窗
const closeUnlockDialog = () => {
  showUnlockDialog.value = false;
  unlockForm.reason = '';
  unlockForm.contactPhone = '';
  unlockForm.contactEmail = '';
};

// 页面加载时检查微信回调
onMounted(() => {
  localStorage.removeItem('system-merchant');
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
  z-index: 10;
}

/* 隐藏浏览器默认的密码显示图标 */
.form-input[type="password"]::-ms-reveal,
.form-input[type="password"]::-ms-clear {
  display: none;
}

/* 隐藏WebKit浏览器的密码显示图标 */
.form-input[type="password"]::-webkit-contacts-auto-fill-button,
.form-input[type="password"]::-webkit-credentials-auto-fill-button {
  display: none !important;
  visibility: hidden;
  pointer-events: none;
  position: absolute;
  right: 0;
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

/* 商家登录入口 */
.merchant-login-section {
  margin-top: 2rem;
}

.merchant-login-link {
  margin-top: 1.5rem;
  text-align: center;
  font-size: 0.875rem;
  font-weight: 600;
  color: #42493e;
}

.merchant-login-highlight {
  color: #154212;
  font-weight: 900;
  text-decoration: none;
  margin-left: 0.25rem;
}

.merchant-login-highlight:hover {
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

/* 禁用账号提示横幅 */
.disable-banner {
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border: 2px solid #fca5a5;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.15);
  animation: bannerShake 0.6s ease-in-out;
}

@keyframes bannerShake {
  0%, 100% { transform: translateX(0); }
  20% { transform: translateX(-8px); }
  40% { transform: translateX(8px); }
  60% { transform: translateX(-4px); }
  80% { transform: translateX(4px); }
}

.banner-header {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  margin-bottom: 18px;
}

.banner-icon {
  font-size: 28px;
  flex-shrink: 0;
  animation: iconPulse 1.5s ease-in-out infinite;
}

@keyframes iconPulse {
  0%, 100% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.1); opacity: 0.8; }
}

.banner-text {
  flex: 1;
}

.banner-title {
  font-size: 17px;
  font-weight: bold;
  color: #dc2626;
  margin: 0 0 6px 0;
}

.banner-reason {
  font-size: 14px;
  color: #991b1b;
  line-height: 1.5;
  margin: 0;
}

.btn-unlock-request {
  width: 100%;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  border-radius: 12px;
  border: none;
  color: white;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  box-shadow: 0 6px 20px rgba(220, 38, 38, 0.4);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.btn-unlock-request::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transition: left 0.5s;
}

.btn-unlock-request:hover::before {
  left: 100%;
}

.btn-unlock-request:hover {
  transform: translateY(-3px) scale(1.02);
  box-shadow: 0 10px 28px rgba(220, 38, 68, 0.5);
}

.btn-arrow {
  font-size: 20px;
  margin-left: auto;
  animation: arrowMove 1s ease-in-out infinite;
}

@keyframes arrowMove {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(5px); }
}

/* 解封申请弹出层样式 */
.unlock-modal {
  max-width: 500px;
  width: 90%;
}

.disable-reason-box {
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 20px;
  font-size: 14px;
  color: #991b1b;
}

.disable-reason-box p {
  margin: 4px 0;
}

.unlock-notice {
  background: #eff6ff;
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 20px;
  font-size: 14px;
  color: #1e40af;
}

.form-textarea {
  width: 100%;
  min-height: 100px;
  padding: 12px 16px 12px 44px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 15px;
  resize: vertical;
  font-family: inherit;
  transition: all 0.3s;
  box-sizing: border-box;
}

.form-textarea:focus {
  outline: none;
  border-color: #723800;
  box-shadow: 0 0 0 3px rgba(114, 56, 0, 0.1);
}

.char-count {
  display: block;
  text-align: right;
  font-size: 12px;
  color: #9ca3af;
  margin-top: 4px;
}

.unlock-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.btn-cancel {
  flex: 1;
  padding: 14px 24px;
  background: #f3f4f6;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #374151;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel:hover {
  background: #e5e7eb;
}

.btn-submit-unlock {
  flex: 1;
  padding: 14px 24px;
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: bold;
  color: white;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.3);
  transition: all 0.2s;
}

.btn-submit-unlock:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(220, 38, 68, 0.4);
}
</style>