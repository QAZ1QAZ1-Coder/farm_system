<template>
	<view class="register-page">
		
		
		<!-- 主要内容区域 -->
		<view class="main-content">
			<!-- Hero区域 -->
			<view class="hero-section">
				<view class="avatar-container">
					<image 
						class="avatar-img" 
						src="/static/logo.png"
						mode="aspectFit"
					></image>
				</view>
				<text class="hero-title">加入禾作计划</text>
				<text class="hero-subtitle">开启您的有机探索之旅，体验自然的纯粹馈赠</text>
			</view>
			
			<!-- 注册表单 -->
			<view class="form-section">
				<!-- 账号 -->
				<view class="input-group">
					<text class="input-label">账号</text>
					<view class="input-wrapper">
						<uni-icons type="person" size="18" color="#0f5238"></uni-icons>
						<input 
							class="custom-input" 
							v-model="form.username" 
							type="text"
							maxlength="20"
							placeholder="请输入账号名"
							placeholder-class="placeholder-style"
						/>
					</view>
				</view>
				
				<!-- 手机号码 -->
				<view class="input-group">
					<text class="input-label">手机号码</text>
					<view class="input-wrapper">
						<uni-icons type="phone-filled" size="18" color="#0f5238"></uni-icons>
						<input 
							class="custom-input" 
							v-model="form.phone" 
							type="number"
							maxlength="11"
							placeholder="请输入手机号"
							placeholder-class="placeholder-style"
						/>
					</view>
				</view>
				
				<!-- 验证码 -->
				<view class="input-group">
					<text class="input-label">验证码</text>
					<view class="verify-row">
						<view class="input-wrapper verify-input">
							<uni-icons type="checkbox-filled" size="18" color="#0f5238"></uni-icons>
							<input 
								class="custom-input" 
								v-model="form.verifyCode" 
								type="number"
								maxlength="6"
								placeholder="输入验证码"
								placeholder-class="placeholder-style"
							/>
						</view>
						<button 
							class="verify-btn" 
							:disabled="countdown > 0 || !form.phone"
							@click="getVerifyCode"
						>
							{{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
						</button>
					</view>
				</view>
				
				<!-- 设置密码 -->
				<view class="input-group">
					<text class="input-label">设置密码</text>
					<view class="input-wrapper">
						<uni-icons type="locked" size="18" color="#0f5238"></uni-icons>
						<input 
							class="custom-input" 
							v-model="form.password" 
							:type="showPassword ? 'text' : 'password'"
							placeholder="请输入密码"
							placeholder-class="placeholder-style"
						/>
						<uni-icons 
							:type="showPassword ? 'eye' : 'eye-slash'" 
							size="18" 
							color="#707973"
							@click="togglePassword"
						></uni-icons>
					</view>
				</view>
				
				<!-- 确认密码 -->
				<view class="input-group">
					<text class="input-label">确认密码</text>
					<view class="input-wrapper">
						<uni-icons type="locked-filled" size="18" color="#0f5238"></uni-icons>
						<input 
							class="custom-input" 
							v-model="form.passwordConfirm" 
							:type="showPasswordConfirm ? 'text' : 'password'"
							placeholder="请再次输入密码"
							placeholder-class="placeholder-style"
						/>
						<uni-icons 
							:type="showPasswordConfirm ? 'eye' : 'eye-slash'" 
							size="18" 
							color="#707973"
							@click="togglePasswordConfirm"
						></uni-icons>
					</view>
				</view>
				
				<!-- 昵称（隐藏字段，用账号名作为昵称） -->
				<input type="text" v-model="form.name" style="display: none;" />
				
				<!-- 服务条款 -->
				<view class="terms-section">
					<checkbox-group @change="toggleTerms">
						<label class="terms-label">
							<checkbox :checked="agreeTerms" color="#0f5238" style="transform: scale(0.8);" />
							<view class="terms-text">
								<text>我已阅读并同意</text>
								<text class="terms-link" @click.stop="showTerms">《服务条款》</text>
								<text>和</text>
								<text class="terms-link" @click.stop="showPrivacy">《隐私政策》</text>
							</view>
						</label>
					</checkbox-group>
				</view>
				
				<!-- 注册按钮 -->
				<button class="register-btn" @click="register" :loading="loading">
					立即注册
				</button>
				
				<!-- 登录链接 -->
				<view class="login-section">
					<text class="login-text">已有账号？</text>
					<text class="login-link" @click="goLogin">立即登录</text>
				</view>
			</view>
		</view>
		
		<!-- 装饰性背景 -->
		<view class="decoration-blur blur-left"></view>
		<view class="decoration-blur blur-right"></view>
		
		<!-- 注册成功弹窗 -->
		<view class="success-modal" v-if="showSuccessModal">
			<view class="modal-overlay" @click="closeSuccessModal"></view>
			<view class="modal-content">
				<view class="success-icon">
					<uni-icons type="checkmarkempty" size="40" color="#0f5238"></uni-icons>
				</view>
				<text class="success-title">注册成功</text>
				<text class="success-desc">欢迎来到禾作计划，您的自然庄园之旅已开启！</text>
				<button class="explore-btn" @click="goToHome">开启探索</button>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				form: {
					username: '',
					name: '',
					phone: '',
					password: '',
					passwordConfirm: '',
					verifyCode: '',
					role: 'USER'
				},
				showPassword: false,
				showPasswordConfirm: false,
				agreeTerms: false,
				loading: false,
				countdown: 0,
				showSuccessModal: false,
				sentVerifyCode: '',
				verifyCodeTimer: null
			}
		},
		watch: {
			'form.username'(newVal) {
				// 账号名变化时，同步更新昵称
				this.form.name = newVal
			}
		},
		methods: {
			// 返回上一页
			goBack() {
				uni.navigateBack()
			},
			
			// 切换密码显示
			togglePassword() {
				this.showPassword = !this.showPassword
			},
			
			// 切换确认密码显示
			togglePasswordConfirm() {
				this.showPasswordConfirm = !this.showPasswordConfirm
			},
			
			// 切换条款同意状态
			toggleTerms(e) {
				this.agreeTerms = e.detail.value.length > 0
			},
			
			// 显示服务条款
			showTerms() {
				uni.showModal({
					title: '服务条款',
					content: '这里是服务条款内容...',
					showCancel: false
				})
			},
			
			// 显示隐私政策
			showPrivacy() {
				uni.showModal({
					title: '隐私政策',
					content: '这里是隐私政策内容...',
					showCancel: false
				})
			},
			
			// 生成随机验证码
			generateVerifyCode() {
				// 生成6位随机数字验证码
				return Math.floor(100000 + Math.random() * 900000).toString()
			},
			
			// 获取验证码
			getVerifyCode() {
				if (!this.form.phone) {
					uni.showToast({
						title: '请输入手机号',
						icon: 'none'
					})
					return
				}
				
				// 验证手机号格式
				const phoneReg = /^1[3-9]\d{9}$/
				if (!phoneReg.test(this.form.phone)) {
					uni.showToast({
						title: '请输入正确的手机号码',
						icon: 'none'
					})
					return
				}
				
				// 生成随机验证码
				this.sentVerifyCode = this.generateVerifyCode()
				
				// 显示验证码（模拟短信发送）
				uni.showModal({
					title: '模拟短信验证',
					content: `您的验证码是${this.sentVerifyCode}，5分钟内有效。`,
					showCancel: false,
					success: () => {
						uni.showToast({
							title: '验证码已发送',
							icon: 'success'
						})
					}
				})
				
				// 清除之前的定时器
				if (this.verifyCodeTimer) {
					clearInterval(this.verifyCodeTimer)
				}
				
				// 开始倒计时
				this.countdown = 60
				this.verifyCodeTimer = setInterval(() => {
					this.countdown--
					if (this.countdown <= 0) {
						clearInterval(this.verifyCodeTimer)
						this.verifyCodeTimer = null
						// 倒计时结束后清空验证码
						this.sentVerifyCode = ''
					}
				}, 1000)
				
				// 5分钟后验证码过期
				setTimeout(() => {
					this.sentVerifyCode = ''
				}, 5 * 60 * 1000)
			},
			
			// 跳转到登录页面
			goLogin() {
				uni.redirectTo({
					url: '/pages/login/login'
				})
			},
			
			async register() {
				if (!this.form.username) {
					uni.showToast({
						title: '请输入账号名',
						icon: 'none'
					})
					return
				}
				
				if (this.form.username.length < 3) {
					uni.showToast({
						title: '账号名至少3个字符',
						icon: 'none'
					})
					return
				}
				
				if (!this.form.phone) {
					uni.showToast({
						title: '请输入手机号',
						icon: 'none'
					})
					return
				}
				
				const phoneReg = /^1[3-9]\d{9}$/
				if (!phoneReg.test(this.form.phone)) {
					uni.showToast({
						title: '请输入正确的手机号码',
						icon: 'none'
					})
					return
				}
				
				if (!this.form.verifyCode) {
					uni.showToast({
						title: '请输入验证码',
						icon: 'none'
					})
					return
				}
				
				if (this.form.verifyCode !== this.sentVerifyCode) {
					uni.showToast({
						title: '验证码错误，请重新输入',
						icon: 'none'
					})
					return
				}
				
				if (!this.form.password) {
					uni.showToast({
						title: '请输入密码',
						icon: 'none'
					})
					return
				}
				
				if (this.form.password.length < 6) {
					uni.showToast({
						title: '密码长度不能少于6位',
						icon: 'none'
					})
					return
				}
				
				if (this.form.password !== this.form.passwordConfirm) {
					uni.showToast({
						title: '两次输入的密码不一致',
						icon: 'none'
					})
					return
				}
				
				if (!this.agreeTerms) {
					uni.showToast({
						title: '请同意服务条款和隐私政策',
						icon: 'none'
					})
					return
				}
				
				this.loading = true
				uni.showLoading({
					title: '注册中...',
					mask: true
				})
				
				const registerData = {
					username: this.form.username,
					name: this.form.name,
					phone: this.form.phone,
					password: this.form.password,
					role: 'USER'
				}
				
				try {
					const res = await this.$request.post('/register', registerData)
					
					uni.hideLoading()
					this.loading = false
					
					if (res.code === '200' || res.code === 200) {
						this.showSuccessModal = true
					} else {
						uni.showToast({
							icon: 'none',
							title: res.msg || '注册失败'
						})
					}
				} catch (err) {
					uni.hideLoading()
					this.loading = false
					uni.showToast({
						icon: 'none',
						title: '网络错误，请重试'
					})
				}
			},
			
			// 关闭成功弹窗
			closeSuccessModal() {
				this.showSuccessModal = false
			},
			
			// 跳转到首页
			goToHome() {
				this.showSuccessModal = false
				uni.redirectTo({
					url: '/pages/login/login'
				})
			}
		}
	}
</script>

<style>
	.register-page {
		min-height: 100vh;
		background-color: #fafaf5;
		position: relative;
		overflow: hidden;
	}
	
	
	
	/* 主要内容 */
	.main-content {
		padding: 16px 24px 32px;
		position: relative;
		z-index: 10;
	}
	
	/* Hero区域 */
	.hero-section {
		display: flex;
		flex-direction: column;
		align-items: center;
		text-align: center;
		margin-bottom: 24px;
	}
	
	.avatar-container {
		width: 64px;
		height: 64px;
		border-radius: 50%;
		overflow: hidden;
		margin-bottom: 12px;
		box-shadow: 0 4px 12px rgba(15, 82, 56, 0.1);
	}
	
	.avatar-img {
		width: 100%;
		height: 100%;
		object-fit: cover;
	}
	
	.hero-title {
		font-size: 24px;
		font-weight: 800;
		color: #0f5238;
		margin-bottom: 8px;
		letter-spacing: -0.5px;
	}
	
	.hero-subtitle {
		font-size: 12px;
		color: #404943;
		line-height: 1.6;
		max-width: 240px;
	}
	
	/* 表单区域 */
	.form-section {
		width: 100%;
	}
	
	.input-group {
		margin-bottom: 16px;
	}
	
	.input-label {
		display: block;
		font-size: 11px;
		font-weight: 600;
		color: #404943;
		margin-left: 4px;
		margin-bottom: 6px;
		text-transform: uppercase;
		letter-spacing: 0.5px;
	}
	
	.input-wrapper {
		display: flex;
		align-items: center;
		background: #f4f4ef;
		border-radius: 12px;
		padding: 12px 16px;
		transition: all 0.3s;
	}
	
	.input-wrapper:focus-within {
		background: #ffffff;
		box-shadow: 0 0 0 2px rgba(15, 82, 56, 0.2);
	}
	
	.custom-input {
		flex: 1;
		margin-left: 12px;
		margin-right: 8px;
		font-size: 14px;
		color: #1a1c19;
		background: transparent;
	}
	
	.placeholder-style {
		color: #707973;
	}
	
	/* 验证码行 */
	.verify-row {
		display: flex;
		gap: 12px;
	}
	
	.verify-input {
		flex: 1;
	}
	
	.verify-btn {
		white-space: nowrap;
		padding: 0 16px;
		background: #ffdbcf;
		color: #603f33;
		font-size: 12px;
		font-weight: 600;
		border-radius: 12px;
		border: none;
		transition: all 0.2s;
	}
	
	.verify-btn:active {
		opacity: 0.9;
		transform: scale(0.98);
	}
	
	.verify-btn[disabled] {
		background: #e3e3de;
		color: #707973;
	}
	
	/* 服务条款 */
	.terms-section {
		margin-top: 12px;
		margin-bottom: 16px;
	}
	
	.terms-label {
		display: flex;
		align-items: flex-start;
	}
	
	.terms-text {
		font-size: 11px;
		color: #404943;
		line-height: 1.5;
		margin-left: 4px;
	}
	
	.terms-link {
		color: #0f5238;
		font-weight: 700;
	}
	
	/* 注册按钮 */
	.register-btn {
		width: 100%;
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		color: #ffffff;
		font-size: 16px;
		font-weight: 700;
		padding: 14px 0;
		border-radius: 12px;
		border: none;
		box-shadow: 0 4px 16px rgba(15, 82, 56, 0.2);
		transition: all 0.2s;
	}
	
	.register-btn:active {
		transform: scale(0.98);
	}
	
	/* 登录链接 */
	.login-section {
		text-align: center;
		margin-top: 20px;
	}
	
	.login-text {
		font-size: 12px;
		color: #404943;
	}
	
	.login-link {
		font-size: 12px;
		color: #0f5238;
		font-weight: 700;
		text-decoration: underline;
		text-decoration-thickness: 2px;
		text-underline-offset: 3px;
	}
	
	/* 装饰性背景 */
	.decoration-blur {
		position: fixed;
		border-radius: 50%;
		filter: blur(40px);
		pointer-events: none;
		z-index: 1;
	}
	
	.blur-left {
		width: 192px;
		height: 192px;
		background: rgba(15, 82, 56, 0.05);
		bottom: -64px;
		left: -64px;
	}
	
	.blur-right {
		width: 240px;
		height: 240px;
		background: rgba(114, 56, 0, 0.05);
		top: 50%;
		right: -96px;
	}
	
	/* 成功弹窗 */
	.success-modal {
		position: fixed;
		inset: 0;
		z-index: 100;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.modal-overlay {
		position: absolute;
		inset: 0;
		background: rgba(250, 250, 245, 0.8);
		backdrop-filter: blur(4px);
	}
	
	.modal-content {
		position: relative;
		background: #ffffff;
		width: 280px;
		padding: 32px 24px;
		border-radius: 32px;
		box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
		text-align: center;
		border: 1px solid rgba(227, 227, 222, 0.5);
	}
	
	.success-icon {
		width: 64px;
		height: 64px;
		background: rgba(15, 82, 56, 0.1);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin: 0 auto 16px;
	}
	
	.success-title {
		display: block;
		font-size: 20px;
		font-weight: 700;
		color: #0f5238;
		margin-bottom: 8px;
	}
	
	.success-desc {
		display: block;
		font-size: 12px;
		color: #404943;
		margin-bottom: 24px;
		line-height: 1.5;
	}
	
	.explore-btn {
		width: 100%;
		background: #0f5238;
		color: #ffffff;
		font-size: 14px;
		font-weight: 700;
		padding: 12px 0;
		border-radius: 24px;
		border: none;
	}
</style>
