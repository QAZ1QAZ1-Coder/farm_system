<template>
  <main class="register-container">
    <!-- Background Layer -->
    <div class="background-layer"></div>
    <!-- Main Registration Canvas -->
    <div class="register-wrapper">
      <!-- Left Side: Editorial Content -->
      <div class="editorial-content">
        <div class="brand-tag">
          <span class="material-symbols-outlined">eco</span>
          <span>Digital Orchard</span>
        </div>
        <div class="hero-content">
          <h1 class="hero-title">
            加入 <br/><span class="hero-title-secondary">禾作计划</span>
          </h1>
          <p class="hero-description">
            加入全球领先的数字农业生态系统，共同培育可持续发展的未来果园。我们用科技链接每一寸土地的脉搏。
          </p>
        </div>
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-icon">
              <span class="material-symbols-outlined">verified</span>
            </div>
            <div class="stat-value">98%</div>
            <div class="stat-label">有机标准达成</div>
          </div>
          <div class="stat-card">
            <div class="stat-icon secondary">
              <span class="material-symbols-outlined">potted_plant</span>
            </div>
            <div class="stat-value secondary">24k+</div>
            <div class="stat-label">入驻生态农场</div>
          </div>
        </div>
      </div>
      <!-- Right Side: Registration Card -->
      <div class="register-card-container">
        <!-- Decorative Blooms -->
        <div class="decorative-bloom top-right"></div>
        <div class="decorative-bloom bottom-left"></div>
        <div class="register-card">
          <div class="register-header">
            <div class="mobile-brand-icon">
              <div class="brand-icon-circle">
                <span class="material-symbols-outlined">eco</span>
              </div>
            </div>
            <h2 class="register-title">商家入驻申请</h2>
            <p class="register-subtitle">创建您的专属店铺，开启数字化经营</p>
          </div>
          <form @submit.prevent="register" class="register-form">
            <!-- Contact Person -->
            <div class="form-group">
              <label class="form-label">姓名</label>
              <div class="input-wrapper">
                <span class="input-icon">person</span>
                <input class="form-input" placeholder="输入姓名" type="text" v-model="formData.username" required />
              </div>
            </div>
            <!-- ID Card -->
            <div class="form-group">
              <label class="form-label">身份证号</label>
              <div class="input-wrapper">
                <span class="input-icon">credit_card</span>
                <input class="form-input" placeholder="输入身份证号码" type="text" v-model="formData.idCard" required />
              </div>
            </div>
            <!-- Phone Number -->
            <div class="form-group">
              <label class="form-label">联系方式</label>
              <div class="input-wrapper">
                <span class="input-icon">smartphone</span>
                <input class="form-input" placeholder="输入您的电话号码" type="tel" v-model="formData.phone" @blur="checkPhone" required />
              </div>
              <div v-if="errorMessages.phone" class="error-message">{{ errorMessages.phone }}</div>
              <div v-else-if="isChecking.phone" class="success-message">检查中...</div>
            </div>
            <!-- Verification Code -->
            <div class="form-group">
              <label class="form-label">安全验证</label>
              <div class="code-input-wrapper">
                <div class="input-wrapper code-input">
                  <span class="input-icon">shield_with_heart</span>
                  <input class="form-input" placeholder="请输入验证码" type="text" v-model="formData.verificationCode" required />
                </div>
                <button class="code-button" type="button" @click="sendVerificationCode">
                  {{ countdown > 0 ? `${countdown}s后重新获取` : '获取验证码' }}
                </button>
              </div>
            </div>
            <!-- Email -->
            <div class="form-group">
              <label class="form-label">邮箱</label>
              <div class="input-wrapper">
                <span class="input-icon">mail</span>
                <input class="form-input" placeholder="输入邮箱地址" type="email" v-model="formData.email" @blur="checkEmail" required />
              </div>
              <div v-if="errorMessages.email" class="error-message">{{ errorMessages.email }}</div>
              <div v-else-if="isChecking.email" class="success-message">检查中...</div>
            </div>
            <!-- Shop Name -->
            <div class="form-group">
              <label class="form-label">店铺名称</label>
              <div class="input-wrapper">
                <span class="input-icon">store</span>
                <input class="form-input" placeholder="设置您的品牌名称" type="text" v-model="formData.shopName" @blur="checkShopName" required />
              </div>
              <div v-if="errorMessages.shopName" class="error-message">{{ errorMessages.shopName }}</div>
              <div v-else-if="isChecking.shopName" class="success-message">检查中...</div>
            </div>
            <!-- Shop Logo -->
            <div class="form-group">
              <label class="form-label">店铺LOGO</label>
              <div class="logo-upload-area" @click="logoInputEl?.click()">
                <input type="file" ref="logoInputEl" @change="handleLogoUpload" accept="image/*" class="hidden-input" />
                <div class="logo-upload-content" v-if="!logoPreviewUrl">
                  <span class="material-symbols-outlined">add_photo_alternate</span>
                  <p>添加Logo</p>
                  <span class="upload-hint-small">点击或拖拽图片到此处</span>
                </div>
                <div v-else class="logo-preview">
                  <img :src="logoPreviewUrl" alt="Logo预览" class="logo-preview-image" />
                  <button type="button" class="remove-logo" @click.stop="removeLogo">
                    <span class="material-symbols-outlined">close</span>
                  </button>
                </div>
              </div>
              <p class="upload-hint">建议尺寸 200x200px，支持 JPG、PNG 格式，不大于 2MB。高清图标将有助于提升品牌形象。</p>
            </div>
            <!-- Shop Description -->
            <div class="form-group">
              <label class="form-label">店铺简介（可选）</label>
              <div class="input-wrapper">
                <span class="input-icon">description</span>
                <textarea class="form-textarea" placeholder="介绍您的主营产品或经营理念..." v-model="formData.description" rows="4"></textarea>
              </div>
            </div>
            <!-- Password Fields Row -->
            <div class="password-fields">
              <div class="form-group">
                <label class="form-label">设置密码</label>
                <div class="input-wrapper">
                  <span class="input-icon">lock</span>
                  <input class="form-input" placeholder="••••••••" :type="showPassword ? 'text' : 'password'" v-model="formData.password" required />
                  <button class="password-toggle" type="button" @click="showPassword = !showPassword">
                    <span class="material-symbols-outlined">{{ showPassword ? 'visibility' : 'visibility_off' }}</span>
                  </button>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">重复密码</label>
                <div class="input-wrapper">
                  <span class="input-icon">verified_user</span>
                  <input class="form-input" placeholder="••••••••" :type="showConfirmPassword ? 'text' : 'password'" v-model="formData.confirmPassword" required />
                  <button class="password-toggle" type="button" @click="showConfirmPassword = !showConfirmPassword">
                    <span class="material-symbols-outlined">{{ showConfirmPassword ? 'visibility' : 'visibility_off' }}</span>
                  </button>
                </div>
              </div>
            </div>
            <!-- License Upload -->
            <div class="form-group">
              <label class="form-label">营业执照</label>
              <div class="license-upload-area" @click="triggerLicenseUpload">
                <input type="file" ref="licenseInput" class="hidden-input" accept="image/jpeg,image/png,image/webp,application/pdf" @change="handleLicenseUpload" />
                <div class="license-content" v-if="!licensePreviewUrl && !licenseFile">
                  <span class="material-symbols-outlined">cloud_upload</span>
                  <p class="license-text">点击上传营业执照</p>
                  <p class="license-hint">支持 JPG、PNG、PDF、WebP 等格式</p>
                </div>
                <div v-else-if="licensePreviewUrl" class="license-preview-image-container">
                  <img :src="licensePreviewUrl" alt="营业执照预览" class="license-preview-image" />
                  <button type="button" class="remove-license-image" @click.stop="removeLicense">
                    <span class="material-symbols-outlined">close</span>
                  </button>
                </div>
                <div v-else class="license-preview-content">
                  <span class="material-symbols-outlined">description</span>
                  <span class="license-filename">{{ licenseFile.name }}</span>
                  <button type="button" class="remove-license" @click.stop="removeLicense">
                    <span class="material-symbols-outlined">close</span>
                  </button>
                </div>
              </div>
            </div>
            <!-- Policy Check -->
            <div class="policy-check">
              <input type="checkbox" id="terms" class="policy-checkbox" v-model="formData.terms" required />
              <label for="terms" class="policy-label">
                点击注册即代表您同意我们的 <a href="#" class="policy-link">商户入驻协议</a> 与 <a href="#" class="policy-link">隐私政策</a>。
              </label>
            </div>
            <!-- Submit Section -->
            <div class="submit-section">
              <button class="register-button" type="submit">
                <span>提交入驻申请</span>
                <span class="material-symbols-outlined">arrow_forward</span>
              </button>
              <div class="login-link-container">
                <span class="divider"></span>
                <p class="login-link">
                  已有账号? <a href="/merchant-login" class="login-link-text">立即登录</a>
                </p>
                <span class="divider"></span>
              </div>
            </div>
          </form>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue';
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import router from '@/router';

const showPassword = ref(false);
const showConfirmPassword = ref(false);
const countdown = ref(0);
const licenseFile = ref(null);
const licenseInput = ref(null);
const logoInputEl = ref(null);
const logoFileData = ref(null);
const logoPreviewUrl = ref('');
const licensePreviewUrl = ref('');

const formData = reactive({
  shopName: '',
  phone: '',
  username: '',
  idCard: '',
  email: '',
  verificationCode: '',
  password: '',
  confirmPassword: '',
  terms: false,
  logo: '',
  description: ''
});

const errorMessages = reactive({
  shopName: '',
  phone: '',
  email: ''
});

const isChecking = reactive({
  shopName: false,
  phone: false,
  email: false
});

const triggerLicenseUpload = () => {
  licenseInput.value.click();
};

const handleLicenseUpload = (event) => {
  const file = event.target.files[0];
  if (file) {
    licenseFile.value = file;
    // 如果是图片文件，创建预览URL
    if (file.type.startsWith('image/')) {
      licensePreviewUrl.value = URL.createObjectURL(file);
    } else {
      licensePreviewUrl.value = '';
    }
  }
};

const removeLicense = () => {
  licenseFile.value = null;
  licensePreviewUrl.value = '';
  licenseInput.value.value = '';
};

const handleLogoUpload = (event) => {
  const file = event.target.files[0];
  if (file) {
    logoFileData.value = file;
    logoPreviewUrl.value = URL.createObjectURL(file);
    console.log('Logo文件已选择:', file.name, '大小:', file.size, '类型:', file.type);
  }
};

const removeLogo = () => {
  console.log('移除Logo');
  logoFileData.value = null;
  logoPreviewUrl.value = '';
  if (logoInputEl.value) {
    logoInputEl.value.value = '';
  }
};

const checkShopName = async () => {
  if (!formData.shopName) {
    errorMessages.shopName = '';
    return;
  }
  
  isChecking.shopName = true;
  try {
    const response = await request.get(`/api/merchant/checkShopName?shopName=${encodeURIComponent(formData.shopName)}`);
    if (response.code === '200') {
      if (response.data.exists) {
        errorMessages.shopName = '该店铺名称已被使用';
      } else {
        errorMessages.shopName = '';
      }
    }
  } catch (error) {
    console.error('检查店铺名称失败:', error);
  } finally {
    isChecking.shopName = false;
  }
};

const checkPhone = async () => {
  if (!formData.phone) {
    errorMessages.phone = '';
    return;
  }
  
  if (!/^1[3-9]\d{9}$/.test(formData.phone)) {
    errorMessages.phone = '手机号格式不正确';
    return;
  }
  
  isChecking.phone = true;
  try {
    const response = await request.get(`/api/merchant/checkPhone?phone=${encodeURIComponent(formData.phone)}`);
    if (response.code === '200') {
      if (response.data.exists) {
        errorMessages.phone = '该手机号已被注册';
      } else {
        errorMessages.phone = '';
      }
    }
  } catch (error) {
    console.error('检查手机号失败:', error);
  } finally {
    isChecking.phone = false;
  }
};

const checkEmail = async () => {
  if (!formData.email) {
    errorMessages.email = '';
    return;
  }
  
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(formData.email)) {
    errorMessages.email = '邮箱格式不正确';
    return;
  }
  
  isChecking.email = true;
  try {
    const response = await request.get(`/api/merchant/checkEmail?email=${encodeURIComponent(formData.email)}`);
    if (response.code === '200') {
      if (response.data.exists) {
        errorMessages.email = '该邮箱已被注册';
      } else {
        errorMessages.email = '';
      }
    }
  } catch (error) {
    console.error('检查邮箱失败:', error);
  } finally {
    isChecking.email = false;
  }
};

const sendVerificationCode = async () => {
  if (!formData.phone) {
    ElMessage.error('请输入手机号');
    return;
  }

  if (!/^1[3-9]\d{9}$/.test(formData.phone)) {
    ElMessage.error('手机号格式不正确');
    return;
  }

  if (countdown.value > 0) return;

  try {
    const response = await request.post('/api/verification/send', { phone: formData.phone });
    if (response.code === '200' || response.code === 200) {
      const code = response.data.code;
      ElMessage({
        message: `您的验证码是：<strong>${code}</strong>`,
        type: 'success',
        duration: 5000,
        dangerouslyUseHTMLString: true
      });

      countdown.value = 60;
      const timer = setInterval(() => {
        countdown.value--;
        if (countdown.value <= 0) {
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

const register = () => {
  if (!formData.shopName) {
    ElMessage.error('请输入店铺名称');
    return;
  }

  if (!formData.phone) {
    ElMessage.error('请输入手机号');
    return;
  }

  if (!/^1[3-9]\d{9}$/.test(formData.phone)) {
    ElMessage.error('手机号格式不正确');
    return;
  }

  if (!formData.username) {
    ElMessage.error('请输入联系人');
    return;
  }

  if (!formData.idCard) {
    ElMessage.error('请输入身份证号');
    return;
  }

  if (!formData.email) {
    ElMessage.error('请输入邮箱');
    return;
  }

  if (!formData.verificationCode) {
    ElMessage.error('请输入验证码');
    return;
  }

  if (!formData.password) {
    ElMessage.error('请设置密码');
    return;
  }

  if (formData.password.length < 6 || formData.password.length > 20) {
    ElMessage.error('密码长度应在6-20位之间');
    return;
  }

  if (formData.password !== formData.confirmPassword) {
    ElMessage.error('两次输入密码不一致');
    return;
  }

  if (!licenseFile.value) {
    ElMessage.error('请上传营业执照');
    return;
  }

  if (!formData.terms) {
    ElMessage.error('请阅读并同意服务协议和隐私政策');
    return;
  }

  // 检查是否有错误信息
  if (errorMessages.shopName || errorMessages.phone || errorMessages.email) {
    ElMessage.error('请修复表单中的错误后再提交');
    return;
  }

  const submitData = new FormData();
  submitData.append('phone', formData.phone);
  submitData.append('verificationCode', formData.verificationCode);
  submitData.append('password', formData.password);
  submitData.append('shopName', formData.shopName);
  submitData.append('username', formData.username);
  submitData.append('idCard', formData.idCard);
  submitData.append('email', formData.email);
  submitData.append('description', formData.description);
  submitData.append('license', licenseFile.value);
  
  console.log('Logo文件对象:', logoFileData.value);
  console.log('Logo文件类型:', logoFileData.value ? logoFileData.value.constructor.name : 'null');
  console.log('License文件对象:', licenseFile.value);
  
  if (logoFileData.value && logoFileData.value instanceof File) {
    submitData.append('logo', logoFileData.value);
    console.log('Logo已添加到FormData:', logoFileData.value.name, '大小:', logoFileData.value.size);
  } else {
    console.warn('警告：没有选择Logo文件或Logo不是有效的File对象');
  }

  ElMessage.info('正在提交申请...');

  request.post('/api/merchant/register', submitData).then(res => {
    if (res.code === '200') {
      ElMessage.success('申请已提交，等待审核');
      router.push('/merchant-login');
    } else {
      ElMessage.error(res.msg || '提交失败');
    }
  }).catch(err => {
    console.error('注册错误:', err);
    ElMessage.error('提交失败，请稍后重试');
  });
};
</script>

<style scoped>
/* 注册容器 */
.register-container {
  min-height: 100vh;
  position: relative;
  overflow-x: hidden;
  font-family: 'Manrope', sans-serif;
}

/* 背景层 */
.background-layer {
  position: fixed;
  inset: 0;
  z-index: 0;
  background: linear-gradient(rgba(255, 255, 255, 0.8), rgba(255, 255, 255, 0.9)), url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1200 800" width="1200" height="800"%3E%3Cdefs%3E%3ClinearGradient id="bg-gradient" x1="0%" y1="0%" x2="100%" y2="100%"%3E%3Cstop offset="0%" style="stop-color:%23f0f9e8;stop-opacity:1" /%3E%3Cstop offset="100%" style="stop-color:%23e6f4d8;stop-opacity:1" /%3E%3C/linearGradient%3E%3C/defs%3E%3Crect width="1200" height="800" fill="url(%23bg-gradient)" /%3E%3Cg fill="%23c8e6c9" opacity="0.3"%3E%3Ccircle cx="200" cy="200" r="100" /%3E%3Ccircle cx="1000" cy="600" r="150" /%3E%3Ccircle cx="600" cy="400" r="80" /%3E%3C/g%3E%3C/svg%3E');
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  filter: blur(4px);
}

/* 注册包装器 */
.register-wrapper {
  position: relative;
  z-index: 10;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
}

/* 编辑内容 */
.editorial-content {
  display: none;
  max-width: 500px;
  margin-right: 2rem;
}

/* 品牌标签 */
.brand-tag {
  display: inline-flex;
  align-items: center;
  gap: 0.75rem;
  background-color: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(12px);
  padding: 0.625rem 1.25rem;
  border-radius: 9999px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  margin-bottom: 2.5rem;
}

.brand-tag .material-symbols-outlined {
  color: #154212;
  font-variation-settings: 'FILL' 1;
}

.brand-tag span {
  color: #154212;
  font-weight: bold;
  font-size: 0.75rem;
  letter-spacing: 0.2em;
  text-transform: uppercase;
}

/* 英雄内容 */
.hero-content {
  margin-bottom: 3rem;
}

.hero-title {
  font-family: 'Epilogue', sans-serif;
  font-weight: 900;
  font-size: 4rem;
  line-height: 1;
  color: #154212;
  margin-bottom: 1rem;
  letter-spacing: -0.02em;
}

.hero-title-secondary {
  color: #7d562d;
}

.hero-description {
  font-size: 1.25rem;
  color: #42493e;
  max-width: 24rem;
  line-height: 1.5;
}

/* 统计网格 */
.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
  max-width: 24rem;
}

.stat-card {
  background-color: rgba(255, 255, 255, 0.4);
  backdrop-filter: blur(12px);
  padding: 2rem;
  border-radius: 1.5rem;
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.stat-card:hover {
  background-color: rgba(255, 255, 255, 0.6);
  transform: translateY(-2px);
}

.stat-icon {
  width: 3rem;
  height: 3rem;
  border-radius: 1rem;
  background-color: rgba(21, 66, 18, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 1rem;
  color: #154212;
}

.stat-icon.secondary {
  background-color: rgba(125, 86, 45, 0.1);
  color: #7d562d;
}

.stat-value {
  font-family: 'Epilogue', sans-serif;
  font-weight: 900;
  font-size: 2.5rem;
  margin-bottom: 0.25rem;
  color: #154212;
}

.stat-value.secondary {
  color: #7d562d;
}

.stat-label {
  font-size: 0.875rem;
  font-weight: bold;
  color: rgba(66, 73, 62, 0.8);
  text-transform: uppercase;
  letter-spacing: 0.1em;
}

/* 注册卡片容器 */
.register-card-container {
  position: relative;
  max-width: 36rem;
  width: 100%;
}

/* 装饰性花朵 */
.decorative-bloom {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
}

.decorative-bloom.top-right {
  top: -4rem;
  right: -4rem;
  width: 12rem;
  height: 12rem;
  background-color: rgba(188, 240, 174, 0.3);
  animation: pulse 4s ease-in-out infinite;
}

.decorative-bloom.bottom-left {
  bottom: -4rem;
  left: -4rem;
  width: 16rem;
  height: 16rem;
  background-color: rgba(255, 220, 189, 0.2);
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.3;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.4;
  }
}

/* 注册卡片 */
.register-card {
  padding: 2rem 3.5rem;
  position: relative;
  overflow: hidden;
  background-color: rgba(255, 255, 255, 0.9);
  border-radius: 4rem 3rem 5rem 2rem;
  box-shadow: 0 20px 50px -12px rgba(21, 66, 18, 0.15), 0 4px 12px -2px rgba(21, 66, 18, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
}

/* 注册头部 */
.register-header {
  margin-bottom: 2.5rem;
  text-align: center;
}

.mobile-brand-icon {
  display: flex;
  justify-content: center;
  margin-bottom: 1.5rem;
}

.brand-icon-circle {
  width: 4rem;
  height: 4rem;
  border-radius: 1rem;
  background-color: #154212;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 15px -3px rgba(21, 66, 18, 0.2);
}

.brand-icon-circle .material-symbols-outlined {
  color: white;
  font-size: 2rem;
}

.register-title {
  font-family: 'Epilogue', sans-serif;
  font-weight: 900;
  font-size: 2.5rem;
  color: #154212;
  margin-bottom: 0.75rem;
}

.register-subtitle {
  color: #42493e;
  font-weight: 500;
}

/* 注册表单 */
.register-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

/* 表单组 */
.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-label {
  font-size: 0.625rem;
  font-weight: 900;
  color: rgba(21, 66, 18, 0.6);
  margin-left: 1rem;
  text-transform: uppercase;
  letter-spacing: 0.2em;
}

/* 输入包装器 */
.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.form-input {
  width: 100%;
  padding: 1.25rem 1.5rem 1.25rem 3.5rem;
  border: none;
  border-radius: 1rem;
  background-color: rgba(244, 244, 240, 0.4);
  font-size: 1rem;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: inset 3px 3px 8px rgba(0, 0, 0, 0.08), inset -3px -3px 8px rgba(255, 255, 255, 0.9);
  color: #1b1c1a;
}

.form-input::placeholder {
  color: rgba(114, 121, 110, 0.4);
}

.form-input:focus {
  outline: none;
  box-shadow: inset 3px 3px 8px rgba(0, 0, 0, 0.08), inset -3px -3px 8px rgba(255, 255, 255, 0.9), 0 0 0 2px rgba(21, 66, 18, 0.4);
}

/* 文本域 */
.form-textarea {
  width: 100%;
  padding: 1.25rem 1.5rem 1.25rem 3.5rem;
  border: none;
  border-radius: 1rem;
  background-color: rgba(244, 244, 240, 0.4);
  font-size: 1rem;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: inset 3px 3px 8px rgba(0, 0, 0, 0.08), inset -3px -3px 8px rgba(255, 255, 255, 0.9);
  color: #1b1c1a;
  resize: vertical;
  min-height: 120px;
}

.form-textarea::placeholder {
  color: rgba(114, 121, 110, 0.4);
}

.form-textarea:focus {
  outline: none;
  box-shadow: inset 3px 3px 8px rgba(0, 0, 0, 0.08), inset -3px -3px 8px rgba(255, 255, 255, 0.9), 0 0 0 2px rgba(21, 66, 18, 0.4);
}

.input-icon {
  position: absolute;
  left: 1.25rem;
  color: rgba(114, 121, 110, 0.6);
  font-family: 'Material Symbols Outlined';
  font-size: 1.5rem;
  transition: color 0.3s ease;
}

.input-wrapper:focus-within .input-icon {
  color: #154212;
}

/* 密码切换 */
.password-toggle {
  position: absolute;
  right: 1.25rem;
  border: none;
  background: none;
  color: rgba(114, 121, 110, 0.6);
  font-family: 'Material Symbols Outlined';
  font-size: 1.5rem;
  cursor: pointer;
  transition: color 0.3s ease;
}

.password-toggle:hover {
  color: #1b1c1a;
}

/* 错误信息 */
.error-message {
  color: #ef4444;
  font-size: 0.75rem;
  margin-top: 0.5rem;
  padding: 0 1.25rem;
}

/* 成功信息 */
.success-message {
  color: #22c55e;
  font-size: 0.75rem;
  margin-top: 0.5rem;
  padding: 0 1.25rem;
}

/* 验证码输入 */
.code-input-wrapper {
  display: flex;
  gap: 0.75rem;
}

.code-input {
  flex: 1;
}

.code-button {
  padding: 0 1.5rem;
  border: 1px solid rgba(21, 66, 18, 0.1);
  border-radius: 1rem;
  background-color: white;
  color: #154212;
  font-weight: 700;
  font-size: 0.75rem;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  white-space: nowrap;
  display: flex;
  align-items: center;
  justify-content: center;
}

.code-button:hover {
  background-color: rgba(161, 212, 148, 0.5);
  transform: translateY(-1px);
}

.code-button:active {
  transform: translateY(1px) scale(0.98);
}

/* 密码字段 */
.password-fields {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.25rem;
}

/* LOGO上传区域 */
.logo-upload-area {
  position: relative;
  width: 140px;
  height: 140px;
  border: 2px dashed #c8d6c8;
  border-radius: 16px;
  background-color: #f8faf8;
  cursor: pointer;
  transition: all 0.2s ease-in-out;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.logo-upload-area:hover {
  border-color: #154212;
  background-color: rgba(161, 212, 148, 0.15);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(21, 66, 18, 0.1);
}

.logo-upload-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  color: #7d9175;
  padding: 1rem;
  text-align: center;
}

.logo-upload-content .material-symbols-outlined {
  font-size: 2rem;
  color: #154212;
}

.logo-upload-content p {
  margin: 0;
  font-size: 0.875rem;
  font-weight: 600;
  color: #154212;
}

.upload-hint-small {
  font-size: 0.7rem;
  color: #7d9175;
  font-weight: normal;
}

/* LOGO预览 */
.logo-preview {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 16px;
  overflow: hidden;
  background-color: #f0f4ef;
}

.logo-preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 16px;
}

.remove-logo {
  position: absolute;
  top: 6px;
  right: 6px;
  background-color: rgba(255, 255, 255, 0.95);
  border: none;
  border-radius: 50%;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 1rem;
  color: #dc3545;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  transition: all 0.2s ease;
}

.remove-logo:hover {
  background-color: #dc3545;
  color: white;
  transform: scale(1.1);
}

/* 上传提示 */
.upload-hint {
  margin-top: 0.5rem;
  font-size: 0.75rem;
  color: #6c757d;
  line-height: 1.4;
  padding: 0 1.25rem;
}

/* 营业执照上传 */
.license-upload-area {
  position: relative;
  width: 100%;
  padding: 2rem;
  border: 2px dashed #c8d6c8;
  border-radius: 16px;
  background-color: #f8faf8;
  cursor: pointer;
  transition: all 0.2s ease-in-out;
  text-align: center;
}

.license-upload-area:hover {
  border-color: #154212;
  background-color: rgba(161, 212, 148, 0.15);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(21, 66, 18, 0.1);
}

.license-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.license-content .material-symbols-outlined {
  font-size: 2rem;
  color: #6c757d;
}

.license-text {
  font-size: 0.875rem;
  font-weight: 500;
  color: #333;
  margin: 0;
}

.license-hint {
  font-size: 0.75rem;
  color: #6c757d;
  margin: 0;
}

.license-preview-content {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem;
  background-color: #e8f0e4;
  border-radius: 12px;
}

.license-preview-content .material-symbols-outlined:first-child {
  font-size: 1.5rem;
  color: #154212;
}

/* 营业执照图片预览 */
.license-preview-image-container {
  position: relative;
  width: 100%;
  max-height: 300px;
  border-radius: 12px;
  overflow: hidden;
  background-color: #f0f4ef;
}

.license-preview-image {
  width: 100%;
  height: auto;
  max-height: 300px;
  object-fit: contain;
}

.remove-license-image {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: rgba(255, 255, 255, 0.95);
  border: none;
  border-radius: 50%;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 1rem;
  color: #dc3545;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  transition: all 0.2s ease;
}

.remove-license-image:hover {
  background-color: #dc3545;
  color: white;
  transform: scale(1.1);
}

.license-filename {
  font-size: 0.875rem;
  font-weight: 600;
  color: #154212;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.remove-license {
  background: none;
  border: none;
  cursor: pointer;
  padding: 0.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #dc3545;
  transition: all 0.2s ease;
}

.remove-license:hover {
  background-color: rgba(220, 53, 69, 0.1);
  border-radius: 50%;
  transform: scale(1.1);
}

.hidden-input {
  display: none;
}

/* 政策检查 */
.policy-check {
  margin-top: 2.5rem;
  padding: 1rem;
  background-color: rgba(21, 66, 18, 0.05);
  border-radius: 1rem;
  border: 1px solid rgba(21, 66, 18, 0.1);
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
}

.policy-checkbox {
  width: 1.25rem;
  height: 1.25rem;
  border-radius: 0.375rem;
  border: 1px solid rgba(21, 66, 18, 0.2);
  background-color: white;
  cursor: pointer;
  margin-top: 0.125rem;
}

.policy-checkbox:checked {
  background-color: #154212;
  border-color: #154212;
}

.policy-label {
  font-size: 0.75rem;
  color: rgba(66, 73, 62, 0.8);
  line-height: 1.5;
  font-weight: 500;
  flex: 1;
}

.policy-link {
  color: #154212;
  font-weight: bold;
  text-decoration: none;
}

.policy-link:hover {
  text-decoration: underline;
}

/* 提交部分 */
.submit-section {
  padding-top: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

/* 注册按钮 */
.register-button {
  width: 100%;
  padding: 1.25rem;
  border: none;
  border-radius: 9999px;
  background: linear-gradient(to bottom right, #2e7d32, #1b5e20);
  color: white;
  font-family: 'Epilogue', sans-serif;
  font-weight: 900;
  font-size: 1.125rem;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 15px 30px -5px rgba(46, 125, 50, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.75rem;
}

.register-button:hover {
  box-shadow: 0 20px 40px -5px rgba(46, 125, 50, 0.5);
  transform: translateY(-2px);
}

.register-button:active {
  transform: translateY(2px) scale(0.98);
}

/* 登录链接容器 */
.login-link-container {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
}

.divider {
  flex: 1;
  height: 1px;
  background: linear-gradient(to right, transparent, rgba(194, 201, 187, 0.3), transparent);
}

.login-link {
  font-size: 0.875rem;
  font-weight: 500;
  color: #42493e;
  white-space: nowrap;
}

.login-link-text {
  color: #154212;
  font-weight: 900;
  text-decoration: none;
  margin-left: 0.25rem;
}

.login-link-text:hover {
  text-decoration: underline;
  text-decoration-thickness: 2px;
  text-underline-offset: 4px;
}

/* 响应式设计 */
@media (min-width: 1024px) {
  .editorial-content {
    display: block;
  }
  
  .register-wrapper {
    max-width: 72rem;
    width: 100%;
    margin: 0 auto;
    grid-template-columns: 1fr 1fr;
    display: grid;
    gap: 3rem;
  }
  
  .register-header {
    text-align: left;
  }
  
  .mobile-brand-icon {
    display: none;
  }
}

@media (max-width: 768px) {
  .register-card {
    padding: 2rem;
  }
  
  .password-fields {
    grid-template-columns: 1fr;
  }
  
  .code-input-wrapper {
    flex-direction: column;
  }
  
  .code-button {
    padding: 1.25rem;
  }
  
  .hero-title {
    font-size: 3rem;
  }
}
</style>

<style>
/* 全局样式 */
@import url('https://fonts.googleapis.com/css2?family=Epilogue:wght@400;700;800;900&family=Manrope:wght@400;500;600;700&display=swap');
@import url('https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&display=swap');

.material-symbols-outlined {
  font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
}

body {
  font-family: 'Manrope', sans-serif;
  background-color: #faf9f5;
  color: #1b1c1a;
  overflow-x: hidden;
  min-height: 100vh;
  margin: 0;
  padding: 0;
}

* {
  box-sizing: border-box;
}
</style>