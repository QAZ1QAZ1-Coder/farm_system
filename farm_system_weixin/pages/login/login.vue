<template>
	<view class="login-page">
		<!-- Hero背景区域 -->
		<view class="hero-section">
			<view class="gradient-overlay"></view>
			<view class="hero-bg"></view>
			<!-- Logo和品牌 -->
			<view class="brand-section">
				<view class="logo-container">
					<image 
						class="logo-image" 
						src="/static/logo.png"
						mode="aspectFit"
					></image>
				</view>
				<text class="brand-title">禾作计划</text>
				<text class="brand-subtitle">绿色助农，品质生活</text>
			</view>
		</view>
		
		<!-- 登录表单区域 -->
		<view class="login-container">
			<view class="form-wrapper">
				<!-- 禁用账号提示 -->
				<view v-if="disableReason" class="disable-banner">
					<view class="banner-header">
						<text class="banner-icon">⚠️</text>
						<view class="banner-text">
							<text class="banner-title">账号已被禁用</text>
							<text class="banner-reason">{{ disableReason }}</text>
						</view>
					</view>
					<button class="btn-unlock-request" @tap="showUnlockDialog = true">
						<text class="btn-icon">📝</text>
						<text>点击申请解封账号</text>
						<text class="btn-arrow">→</text>
					</button>
				</view>

				<!-- 欢迎标题 -->
				<view class="welcome-header">
					<text class="welcome-title">{{ disableReason ? '商家登录' : '欢迎回来' }}</text>
					<text class="welcome-subtitle">{{ disableReason ? '欢迎回到商户平台' : '开启您的新鲜农产品探索之旅' }}</text>
				</view>
				
				<!-- 登录表单 -->
				<view class="login-form">
					<!-- 登录方式切换 -->
				<view class="login-type-tabs">
					<view 
						class="tab-item" 
						:class="{ active: loginType === 'password' }"
						@click="switchLoginType('password')"
					>
						<text>密码登录</text>
					</view>
					<view 
						class="tab-item" 
						:class="{ active: loginType === 'phone' }"
						@click="switchLoginType('phone')"
					>
						<text>验证码登录</text>
					</view>
				</view>
				
				<!-- 账号输入 -->
				<view class="input-group">
					<text class="input-label">{{ loginType === 'phone' ? '手机号码' : '账号/手机号/邮箱' }}</text>
					<view class="input-wrapper">
						<uni-icons :type="loginType === 'phone' ? 'phone-filled' : 'person'" size="20" color="#707973"></uni-icons>
						<input 
							class="custom-input" 
							v-model="form.username" 
							:type="loginType === 'phone' ? 'number' : 'text'"
							:maxlength="loginType === 'phone' ? 11 : -1"
							:placeholder="loginType === 'phone' ? '请输入手机号码' : '请输入您的账号、手机号或邮箱'"
							placeholder-class="placeholder-style"
						/>
					</view>
				</view>
				
				<!-- 密码输入（密码登录时显示） -->
				<view class="input-group" v-if="loginType === 'password'">
					<view class="label-row">
						<text class="input-label">登录密码</text>
						<text class="forgot-link" @click="forgotPassword">忘记密码？</text>
					</view>
					<view class="input-wrapper">
						<uni-icons type="locked" size="20" color="#707973"></uni-icons>
						<input 
							class="custom-input" 
							v-model="form.password" 
							type="text"
							:password="!showPassword"
							placeholder="请输入您的密码"
							placeholder-class="placeholder-style"
						/>
						<uni-icons 
							:type="showPassword ? 'eye' : 'eye-slash'" 
							size="20" 
							color="#707973"
							@click="togglePassword"
						></uni-icons>
					</view>
				</view>
				
				<!-- 验证码输入（手机号登录时显示） -->
				<view class="input-group" v-if="loginType === 'phone'">
					<text class="input-label">验证码</text>
					<view class="verify-row">
						<view class="input-wrapper verify-input">
							<uni-icons type="checkbox-filled" size="18" color="#707973"></uni-icons>
							<input 
								class="custom-input" 
								v-model="form.verifyCode" 
								type="number"
								maxlength="6"
								placeholder="请输入验证码"
								placeholder-class="placeholder-style"
							/>
						</view>
						<button 
							class="verify-btn" 
							:disabled="countdown > 0 || !form.username"
							@click="getVerifyCode"
						>
							{{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
						</button>
					</view>
				</view>
					
					<!-- 登录按钮 -->
				<button class="login-btn" @click="login" :loading="loading">
					{{ loginType === 'phone' ? '验证码登录' : '立即登录' }}
				</button>
				</view>
				
				<!-- 分隔线 -->
				<view class="divider">
					<view class="divider-line"></view>
					<text class="divider-text">其他方式登录</text>
					<view class="divider-line"></view>
				</view>
				
				<!-- 其他登录方式 -->
				<view class="social-login">
					<view class="social-btn" @click="wechatLogin">
						<uni-icons type="chat" size="24" color="#07c160"></uni-icons>
						<text class="social-text">微信</text>
					</view>
					<view class="social-btn" @click="phoneLogin">
						<uni-icons type="phone-filled" size="24" color="#707973"></uni-icons>
						<text class="social-text">手机号</text>
					</view>
				</view>
				
				<!-- 注册链接 -->
				<view class="register-section">
					<text class="register-text">还没有账号？</text>
					<text class="register-link" @click="goToRegister">立即注册</text>
				</view>

				<!-- 账号申诉入口 -->
				<view class="appeal-section" @click="showAppealOptions">
					<text class="appeal-icon">🔓</text>
					<text class="appeal-text">账号被封？申请解封</text>
					<uni-icons type="right" size="16" color="#dc2626"></uni-icons>
				</view>
			</view>
		</view>
		
		<!-- 底部条款 -->
		<view class="footer">
			<text class="footer-text">
				登录即代表您同意我们的 <text class="footer-link">服务协议</text> 与 <text class="footer-link">隐私保护指引</text>。我们会妥善保护您的个人信息。
			</text>
		</view>
		
		<!-- 底部装饰线 -->
		<view class="bottom-line"></view>
		
		<!-- 忘记密码弹出层 -->
		<view v-if="showForgotPassword" class="modal-overlay" @click="closeForgotPassword">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">忘记密码</text>
					<text class="modal-close" @click="closeForgotPassword">×</text>
				</view>
				<view class="modal-body">
					<!-- 手机号输入 -->
					<view class="input-group">
						<text class="input-label">手机号</text>
						<view class="input-wrapper">
							<uni-icons type="phone-filled" size="20" color="#707973"></uni-icons>
							<input 
								class="custom-input" 
								v-model="forgotPasswordForm.phone" 
								type="number"
								maxlength="11"
								placeholder="请输入您的手机号"
								placeholder-class="placeholder-style"
							/>
						</view>
					</view>
					
					<!-- 验证码输入 -->
					<view class="input-group">
						<text class="input-label">验证码</text>
						<view class="verify-row">
							<view class="input-wrapper verify-input">
								<uni-icons type="checkbox-filled" size="18" color="#707973"></uni-icons>
								<input 
									class="custom-input" 
									v-model="forgotPasswordForm.verificationCode" 
									type="number"
									maxlength="6"
									placeholder="请输入验证码"
									placeholder-class="placeholder-style"
								/>
							</view>
							<button 
								class="verify-btn" 
								:disabled="forgotPasswordCountdown > 0 || !forgotPasswordForm.phone"
								@click="sendForgotPasswordVerifyCode"
							>
								{{ forgotPasswordCountdown > 0 ? `${forgotPasswordCountdown}s` : '获取验证码' }}
							</button>
						</view>
					</view>
					
					<!-- 新密码输入 -->
					<view class="input-group">
						<text class="input-label">新密码</text>
						<view class="input-wrapper">
							<uni-icons type="locked" size="20" color="#707973"></uni-icons>
							<input 
							class="custom-input" 
							v-model="forgotPasswordForm.newPassword" 
							type="text"
							:password="!showForgotPasswordInput"
							placeholder="请输入新密码"
							placeholder-class="placeholder-style"
						/>
							<uni-icons 
								:type="showForgotPasswordInput ? 'eye' : 'eye-slash'" 
								size="20" 
								color="#707973"
								@click="toggleForgotPasswordInput"
							></uni-icons>
						</view>
					</view>
					
					<!-- 确认新密码输入 -->
					<view class="input-group">
						<text class="input-label">确认新密码</text>
						<view class="input-wrapper">
							<uni-icons type="locked" size="20" color="#707973"></uni-icons>
							<input 
							class="custom-input" 
							v-model="forgotPasswordForm.confirmPassword" 
							type="text"
							password
							placeholder="请确认新密码"
							placeholder-class="placeholder-style"
						/>
						</view>
					</view>
					
					<!-- 重置密码按钮 -->
					<button class="login-btn" @click="handleForgotPassword" :loading="loading">
						重置密码
					</button>
				</view>
			</view>
		</view>
		
		<!-- 解封申请弹窗 -->
		<view v-if="showUnlockDialog" class="unlock-overlay" @tap="closeUnlockDialog">
			<view class="unlock-dialog" @tap.stop>
				<view class="unlock-header">
					<text class="unlock-title">账号已被禁用</text>
					<view class="unlock-close" @tap="closeUnlockDialog">
						<text>✕</text>
					</view>
				</view>
				
				<view class="unlock-body">
					<view class="disable-info">
						<text class="info-icon">⚠️</text>
						<text class="info-text">{{ disableReason }}</text>
					</view>
					
					<view class="form-item">
						<text class="form-label">申请理由（必填）</text>
						<textarea 
							v-model="unlockForm.reason" 
							class="form-textarea"
							placeholder="请详细说明申请解封的原因，如：已整改违规行为、误操作等..."
							:maxlength="200"
							auto-height
						></textarea>
						<text class="form-hint">{{ unlockForm.reason.length }}/200</text>
					</view>
					
					<view class="form-item">
						<text class="form-label">手机号（必填）</text>
						<input 
							v-model="unlockForm.contact" 
							class="form-input"
							type="number"
							maxlength="11"
							placeholder="请输入您的手机号码"
						/>
					</view>
					
					<view class="form-item">
						<text class="form-label">邮箱地址（必填）</text>
						<input 
							v-model="unlockForm.email" 
							class="form-input"
							type="text"
							placeholder="请输入您的邮箱地址，用于接收审核结果通知"
						/>
					</view>
					
					<view class="tips">
						<text class="tips-icon">💡</text>
						<text class="tips-text">管理员将在24小时内审核您的申请，审核结果将发送至您的邮箱</text>
					</view>
				</view>
				
				<view class="unlock-footer">
					<button class="btn-cancel" @tap="closeUnlockDialog">取消</button>
					<button class="btn-submit" @tap="submitUnlockRequest">提交申请</button>
				</view>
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
					password: '',
					verifyCode: '',
					role: 'USER'
				},
				loginType: 'password',
				showPassword: false,
				loading: false,
				countdown: 0,
				sentVerifyCode: '',
				verifyCodeTimer: null,
				wechatAccount: null,
				showForgotPassword: false,
				forgotPasswordForm: {
					phone: '',
					verificationCode: '',
					newPassword: '',
					confirmPassword: ''
				},
				forgotPasswordCountdown: 0,
				showForgotPasswordInput: false,
				forgotPasswordVerifyCode: '',
				forgotPasswordTimer: null,
				showUnlockDialog: false,
				unlockForm: {
					reason: '',
					contact: '',
					email: ''
				},
				disableReason: ''
			}
		},
		onShow() {
			// 检查是否有微信登录成功后的账户信息
			try {
				const wechatAccountStr = uni.getStorageSync('wechat_account')
				if (wechatAccountStr) {
					const wechatAccount = JSON.parse(wechatAccountStr)
					this.wechatAccount = wechatAccount
					// 处理微信登录结果
					this.handleWechatLoginSuccess(wechatAccount)
					// 清空存储
					uni.removeStorageSync('wechat_account')
				}
			} catch (e) {
				console.error('解析微信账户信息失败', e)
			}
		},
		methods: {
			// 切换登录方式
			switchLoginType(type) {
				this.loginType = type
				// 清空输入
				this.form.password = ''
				this.form.verifyCode = ''
				this.form.username = ''
			},
			
			// 切换密码显示
			togglePassword() {
				this.showPassword = !this.showPassword
			},
			
			// 忘记密码
			forgotPassword() {
				this.showForgotPassword = true
			},
			
			// 生成随机验证码
			generateVerifyCode() {
				// 生成6位随机数字验证码
				return Math.floor(100000 + Math.random() * 900000).toString()
			},
			
			// 获取验证码
			getVerifyCode() {
				if (!this.form.username) {
					uni.showToast({
						title: '请输入手机号码',
						icon: 'none'
					})
					return
				}
				
				// 验证手机号格式
				const phoneReg = /^1[3-9]\d{9}$/
				if (!phoneReg.test(this.form.username)) {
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
					title: '模拟短信验证码',
					content: `您的验证码是：${this.sentVerifyCode}，5分钟内有效。`,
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
			
			// 微信登录（小程序方式 - 使用wx.login）
			async wechatLogin() {
				uni.showLoading({
					title: '正在登录...',
					mask: true
				})
				
				uni.login({
					provider: 'weixin',
					success: async (loginRes) => {
						if (loginRes.code) {
							try {
								const res = await this.$request.post('/user/wechat/login', {
									code: loginRes.code
								})
								
								uni.hideLoading()
								
								if (res && (res.code === '200' || res.code === 200) && res.data) {
									const account = res.data.account
									this.handleWechatLoginSuccess(account)
								} else {
									uni.showToast({
										title: res.msg || '微信登录失败',
										icon: 'none'
									})
								}
							} catch (err) {
								uni.hideLoading()
								uni.showToast({
									title: '网络错误，请重试',
									icon: 'none'
								})
							}
						} else {
							uni.hideLoading()
							uni.showToast({
								title: '获取微信授权码失败',
								icon: 'none'
							})
						}
					},
					fail: (err) => {
						uni.hideLoading()
						uni.showToast({
							title: '微信登录失败',
							icon: 'none'
						})
					}
				})
			},
			
			// 处理微信登录成功
			handleWechatLoginSuccess(account) {
				if (!account) {
					return
				}
				
				uni.showLoading({
					title: '登录中...',
					mask: true
				})
				
				// 构建用户对象
				const user = {
					id: account.id || null,
					username: account.username || '',
					name: account.name || '',
					phone: account.phone || '',
					email: account.email || '',
					sex: account.sex || '未知',
					avatar: account.avatar || '',
					role: account.role || 'USER',
					token: account.token || '',
					...account
				}
				
				// 存储用户信息
				uni.setStorageSync('user', user)
				
				if (account.token) {
					uni.setStorageSync('token', account.token)
				} else {
					uni.hideLoading()
					uni.showToast({ icon: 'error', title: '登录失败：服务器未返回有效凭证', duration: 2000 })
					return
				}
				
				setTimeout(() => {
					uni.hideLoading()
					uni.showToast({
						icon: 'success',
						title: '微信登录成功',
						duration: 1500
					})
					
					setTimeout(() => {
						uni.switchTab({
							url: '/pages/index/index'
						})
					}, 1500)
				}, 500)
			},
			
			// 手机号登录（已合并到主登录方法）
			phoneLogin() {
				this.switchLoginType('phone')
			},
			
			// 跳转到注册页面
			goToRegister() {
				uni.navigateTo({
					url: '/pages/register/register'
				})
			},
			
			// 登录
			async login() {
				if (!this.form.username) {
					uni.showToast({
						title: this.loginType === 'phone' ? '请输入手机号码' : '请输入账号',
						icon: 'none'
					})
					return
				}
				
				if (this.loginType === 'phone') {
					const phoneReg = /^1[3-9]\d{9}$/
					if (!phoneReg.test(this.form.username)) {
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
							title: '验证码错误',
							icon: 'none'
						})
						return
					}
				} else {
					if (!this.form.password) {
						uni.showToast({
							title: '请输入密码',
							icon: 'none'
						})
						return
					}
				}
				
				this.loading = true
				uni.showLoading({
					title: '登录中...',
					mask: true
				})
				
				const loginData = {
					username: this.form.username,
					password: this.loginType === 'phone' ? '' : this.form.password,
					role: 'USER',
					loginType: this.loginType
				}
				
				try {
					const res = await this.$request.post('/login', loginData)
					
					uni.hideLoading()
					this.loading = false
					
					if (res.code === '200' || res.code === 200) {
						const loginData = res.data
						
						if (!loginData) {
							uni.showToast({
								icon: 'none',
								title: '登录返回数据异常'
							})
							return
						}
						
						const user = {
							id: loginData.id || null,
							username: loginData.username || '',
							name: loginData.name || '',
							phone: loginData.phone || '',
							email: loginData.email || '',
							sex: loginData.sex || '未知',
							avatar: loginData.avatar || '',
							role: loginData.role || 'USER',
							token: loginData.token || '',
							...loginData
						}
						
						uni.setStorageSync('user', user)
						
						if (loginData.token) {
							uni.setStorageSync('token', loginData.token)
						} else if (res.token) {
							uni.setStorageSync('token', res.token)
						} else {
							uni.showToast({ icon: 'error', title: '登录失败：服务器未返回有效凭证', duration: 2000 })
							return
						}
						
						uni.showToast({
							icon: 'success',
							title: '登录成功',
							duration: 1500
						})
						
						setTimeout(() => {
							uni.switchTab({
								url: '/pages/index/index'
							})
						}, 1500)
					} else {
						const errorMsg = res.msg || '登录失败'
						if (errorMsg.includes('已被禁用') || errorMsg.includes('禁用')) {
							this.disableReason = errorMsg
							uni.showToast({
								icon: 'none',
								title: '账号已被禁用，请申请解封',
								duration: 2000
							})
						} else {
							uni.showToast({
								icon: 'none',
								title: errorMsg
							})
						}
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
			
			// 关闭忘记密码弹出层
			closeForgotPassword() {
				this.showForgotPassword = false
				// 重置表单
				this.forgotPasswordForm = {
					phone: '',
					verificationCode: '',
					newPassword: '',
					confirmPassword: ''
				}
				this.forgotPasswordCountdown = 0
				this.showForgotPasswordInput = false
				this.forgotPasswordVerifyCode = ''
				// 清除定时器
				if (this.forgotPasswordTimer) {
					clearInterval(this.forgotPasswordTimer)
					this.forgotPasswordTimer = null
				}
			},
			
			// 切换忘记密码输入框的密码可见性
			toggleForgotPasswordInput() {
				this.showForgotPasswordInput = !this.showForgotPasswordInput
			},
			
			// 发送忘记密码验证码
			sendForgotPasswordVerifyCode() {
				if (!this.forgotPasswordForm.phone) {
					uni.showToast({
						title: '请输入手机号',
						icon: 'none'
					})
					return
				}
				
				// 验证手机号格式
				const phoneReg = /^1[3-9]\d{9}$/
				if (!phoneReg.test(this.forgotPasswordForm.phone)) {
					uni.showToast({
						title: '请输入正确的手机号码',
						icon: 'none'
					})
					return
				}
				
				// 生成随机验证码
				this.forgotPasswordVerifyCode = this.generateVerifyCode()
				
				// 显示验证码（模拟短信发送）
				uni.showModal({
					title: '模拟短信验证码',
					content: `您的验证码是：${this.forgotPasswordVerifyCode}，5分钟内有效。`,
					showCancel: false,
					success: () => {
						uni.showToast({
							title: '验证码已发送',
							icon: 'success'
						})
					}
				})
				
				// 清除之前的定时器
				if (this.forgotPasswordTimer) {
					clearInterval(this.forgotPasswordTimer)
				}
				
				// 开始倒计时
				this.forgotPasswordCountdown = 60
				this.forgotPasswordTimer = setInterval(() => {
					this.forgotPasswordCountdown--
					if (this.forgotPasswordCountdown <= 0) {
						clearInterval(this.forgotPasswordTimer)
						this.forgotPasswordTimer = null
						// 倒计时结束后清空验证码
						this.forgotPasswordVerifyCode = ''
					}
				}, 1000)
				
				// 5分钟后验证码过期
				setTimeout(() => {
					this.forgotPasswordVerifyCode = ''
				}, 5 * 60 * 1000)
			},
			
			async handleForgotPassword() {
				if (!this.forgotPasswordForm.phone) {
					uni.showToast({
						title: '请输入手机号',
						icon: 'none'
					})
					return
				}
				
				if (!/^1[3-9]\d{9}$/.test(this.forgotPasswordForm.phone)) {
					uni.showToast({
						title: '请输入正确的手机号',
						icon: 'none'
					})
					return
				}
				
				if (!this.forgotPasswordForm.verificationCode) {
					uni.showToast({
						title: '请输入验证码',
						icon: 'none'
					})
					return
				}
				
				if (!this.forgotPasswordForm.newPassword) {
					uni.showToast({
						title: '请输入新密码',
						icon: 'none'
					})
					return
				}
				
				if (!this.forgotPasswordForm.confirmPassword) {
					uni.showToast({
						title: '请确认新密码',
						icon: 'none'
					})
					return
				}
				
				if (this.forgotPasswordForm.newPassword !== this.forgotPasswordForm.confirmPassword) {
					uni.showToast({
						title: '两次输入的密码不一致',
						icon: 'none'
					})
					return
				}
				
				if (this.forgotPasswordForm.verificationCode !== this.forgotPasswordVerifyCode) {
					uni.showToast({
						title: '验证码错误',
						icon: 'none'
					})
					return
				}
				
				this.loading = true
				uni.showLoading({
					title: '正在重置密码...',
					mask: true
				})
				
				const resetData = {
					phone: this.forgotPasswordForm.phone,
					code: this.forgotPasswordForm.verificationCode,
					newPassword: this.forgotPasswordForm.newPassword
				}
				
				try {
					const res = await this.$request.post('/user/reset/password', resetData)
					
					uni.hideLoading()
					this.loading = false
					
					if (res.code === '200' || res.code === 200) {
						uni.showToast({
							icon: 'success',
							title: '密码重置成功',
							duration: 1500
						})
						
						setTimeout(() => {
							this.closeForgotPassword()
						}, 1500)
					} else {
						uni.showToast({
							icon: 'none',
							title: res.msg || '密码重置失败'
						})
					}
				} catch (err) {
					uni.hideLoading()
					this.loading = false
					uni.showToast({
						title: '密码重置失败，请稍后重试',
						icon: 'none'
					})
				}
			},
			
			async submitUnlockRequest() {
				if (!this.unlockForm.reason || this.unlockForm.reason.trim() === '') {
					uni.showToast({
						icon: 'none',
						title: '请输入申请理由'
					})
					return
				}
				
				if (this.unlockForm.reason.trim().length < 10) {
					uni.showToast({
						icon: 'none',
						title: '申请理由至少10个字符'
					})
					return
				}
				
				if (!this.unlockForm.contact || this.unlockForm.contact.trim() === '') {
					uni.showToast({
						icon: 'none',
						title: '请输入手机号'
					})
					return
				}
				
				if (this.unlockForm.contact.trim().length < 11) {
					uni.showToast({
						icon: 'none',
						title: '请输入正确的手机号'
					})
					return
				}
				
				if (!this.unlockForm.email || this.unlockForm.email.trim() === '') {
					uni.showToast({
						icon: 'none',
						title: '请输入邮箱地址'
					})
					return
				}
				
				const emailReg = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
				if (!emailReg.test(this.unlockForm.email.trim())) {
					uni.showToast({
						icon: 'none',
						title: '请输入正确的邮箱格式'
					})
					return
				}
				
				uni.showLoading({
					title: '提交中...',
					mask: true
				})
				
				const unlockData = {
					username: this.form.username,
					roleType: 'USER',
					appealReason: this.unlockForm.reason.trim(),
					contactPhone: this.unlockForm.contact.trim(),
					contactEmail: this.unlockForm.email.trim()
				}
				
				try {
					const res = await this.$request.post('/appeal/submit', unlockData)
					
					uni.hideLoading()
					
					if (res.code === '200' || res.code === 200) {
						uni.showModal({
							title: '申请已提交',
							content: '您的解封申请已成功提交，管理员将在24小时内处理，请耐心等待。',
							showCancel: false,
							confirmText: '我知道了',
							success: () => {
								this.showUnlockDialog = false
								this.unlockForm = {
									reason: '',
									contact: '',
									email: ''
								}
							}
						})
					} else {
						uni.showToast({
							icon: 'none',
							title: res.msg || '提交失败'
						})
					}
				} catch (err) {
					uni.hideLoading()
					uni.showToast({
						icon: 'none',
						title: '网络错误，请重试'
					})
				}
			},
			
			closeUnlockDialog() {
				this.showUnlockDialog = false
				this.unlockForm = {
					reason: '',
					contact: '',
					email: ''
				}
			},

			showAppealOptions() {
				if (!this.form.username || this.form.username.trim() === '') {
					uni.showModal({
						title: '申请解封',
						content: '请先输入您的账号（用户名/手机号），然后点击登录，系统会自动显示解封入口。',
						showCancel: false,
						confirmText: '我知道了'
					})
					return
				}

				this.disableReason = '账号可能已被禁用，如需解封请填写以下信息'
				this.showUnlockDialog = true
			}
		}
	}
</script>

<style>
	.login-page {
		min-height: 100vh;
		background-color: #fafaf5;
		display: flex;
		flex-direction: column;
	}
	
	/* Hero背景区域 */
	.hero-section {
		position: relative;
		height: 250px;
		width: 100%;
		overflow: hidden;
	}
	
	.gradient-overlay {
		position: absolute;
		inset: 0;
		background: linear-gradient(to bottom, transparent, #fafaf5);
		z-index: 10;
	}
	
	.hero-bg {
		position: absolute;
		inset: 0;
		width: 100%;
		height: 100%;
		background: linear-gradient(135deg, #0f5238 0%, #2d6a4f 40%, #52b788 70%, #95d5b2 100%);
	}
	
	/* Logo和品牌 */
	.brand-section {
		position: absolute;
		inset: 0;
		z-index: 20;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: flex-end;
		padding-bottom: 32px;
	}
	
	.logo-container {
		background: rgba(255, 255, 255, 0.2);
		padding: 16px;
		border-radius: 24px;
		margin-bottom: 16px;
		backdrop-filter: blur(10px);
		border: 1px solid rgba(255, 255, 255, 0.3);
	}
	
	.logo-image {
		width: 40px;
		height: 40px;
	}
	
	.brand-title {
		font-size: 28px;
		font-weight: 800;
		color: #ffffff;
		letter-spacing: -0.5px;
	}
	
	.brand-subtitle {
		font-size: 12px;
		color: rgba(255, 255, 255, 0.85);
		margin-top: 4px;
		letter-spacing: 2px;
		text-transform: uppercase;
	}
	
	/* 登录容器 */
	.login-container {
		flex: 1;
		padding: 0 24px;
		margin-top: -16px;
		position: relative;
		z-index: 30;
		margin-bottom: 80px;
	}
	
	/* 禁用账号提示横幅 */
	.disable-banner {
		background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
		border: 2px solid #fca5a5;
		border-radius: 16px;
		padding: 20px;
		margin-bottom: 24px;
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
		margin-top: 2px;
		animation: iconPulse 1.5s ease-in-out infinite;
	}

	@keyframes iconPulse {
		0%, 100% { transform: scale(1); opacity: 1; }
		50% { transform: scale(1.1); opacity: 0.8; }
	}

	.banner-text {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 6px;
	}

	.banner-title {
		font-size: 17px;
		font-weight: bold;
		color: #dc2626;
		letter-spacing: 0.5px;
	}

	.banner-reason {
		font-size: 14px;
		color: #991b1b;
		line-height: 1.5;
		word-break: break-all;
	}

	.btn-unlock-request {
		width: 100%;
		height: 52px;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 10px;
		padding: 0 24px;
		background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
		border-radius: 12px;
		border: none;
		color: white;
		font-size: 16px;
		font-weight: bold;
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

	.btn-unlock-request:active {
		transform: translateY(-1px) scale(0.98);
	}

	.btn-icon {
		font-size: 22px;
		z-index: 1;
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

	.form-wrapper {
		max-width: 400px;
		margin: 0 auto;
	}
	
	/* 欢迎标题 */
	.welcome-header {
		text-align: center;
		margin-bottom: 24px;
	}

	.welcome-title {
		display: block;
		font-size: 20px;
		font-weight: 700;
		color: #1a1c19;
	}

	.welcome-subtitle {
		display: block;
		font-size: 12px;
		color: #404943;
		margin-top: 6px;
	}

	/* 登录表单 */
	.login-form {
		margin-bottom: 20px;
	}

	/* 登录方式切换 */
	.login-type-tabs {
		display: flex;
		justify-content: center;
		margin-bottom: 20px;
		background: rgba(15, 82, 56, 0.05);
		border-radius: 12px;
		padding: 4px;
	}

	.tab-item {
		flex: 1;
		text-align: center;
		padding: 12px 0;
		border-radius: 8px;
		cursor: pointer;
		transition: all 0.3s;
	}

	.tab-item text {
		font-size: 14px;
		color: #707973;
		font-weight: 500;
	}

	.tab-item.active {
		background: #ffffff;
		box-shadow: 0 2px 8px rgba(15, 82, 56, 0.1);
	}

	.tab-item.active text {
		color: #0f5238;
		font-weight: 600;
	}

	/* 验证码行 */
	.verify-row {
		display: flex;
		gap: 12px;
		align-items: center;
	}

	.verify-input {
		flex: 1;
	}

	.verify-btn {
		width: 120px;
		height: 52px;
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		color: #ffffff;
		font-size: 14px;
		font-weight: 600;
		border-radius: 16px;
		border: none;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 0;
	}

	.verify-btn[disabled] {
		background: #c7c7c7;
		opacity: 0.7;
	}

	.input-group {
		margin-bottom: 16px;
	}

	.input-label {
		display: block;
		font-size: 12px;
		font-weight: 600;
		color: #404943;
		margin-left: 4px;
		margin-bottom: 6px;
	}

	.label-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 0 4px;
	}

	.forgot-link {
		font-size: 12px;
		font-weight: 700;
		color: #0f5238;
	}

	.input-wrapper {
		display: flex;
		align-items: center;
		background: #ffffff;
		border-radius: 16px;
		padding: 14px;
		border: 1px solid rgba(112, 121, 115, 0.3);
		transition: all 0.3s;
	}

	.input-wrapper:focus-within {
		border-color: #0f5238;
		border-width: 2px;
	}

	.custom-input {
		flex: 1;
		margin-left: 12px;
		margin-right: 8px;
		font-size: 15px;
		color: #1a1c19;
	}

	.placeholder-style {
		color: #707973;
	}

	/* 登录按钮 */
	.login-btn {
		width: 100%;
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		color: #ffffff;
		font-size: 16px;
		font-weight: 700;
		padding: 14px 0;
		border-radius: 16px;
		border: none;
		margin-top: 20px;
		box-shadow: 0 4px 16px rgba(15, 82, 56, 0.2);
		transition: all 0.2s;
	}
	
	.login-btn:active {
		transform: scale(0.98);
	}
	
	/* 分隔线 */
	.divider {
		display: flex;
		align-items: center;
		padding: 12px 0;
	}

	.divider-line {
		flex: 1;
		height: 1px;
		background: #e3e3de;
	}

	.divider-text {
		flex-shrink: 0;
		margin: 0 12px;
		font-size: 10px;
		color: #707973;
		font-weight: 700;
		text-transform: uppercase;
		letter-spacing: 1px;
	}

	/* 社交登录 */
	.social-login {
		display: grid;
		grid-template-columns: 1fr 1fr;
		gap: 12px;
	}

	.social-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		background: #f4f4ef;
		padding: 10px 0;
		border-radius: 16px;
		transition: all 0.3s;
	}

	.social-btn:active {
		background: #e8e8e3;
	}

	.social-icon {
		width: 24px;
		height: 24px;
		margin-right: 8px;
	}

	.social-text {
		font-size: 14px;
		font-weight: 600;
		color: #404943;
	}

	/* 注册链接 */
	.register-section {
		text-align: center;
		margin-top: 20px;
	}

	.register-text {
		font-size: 14px;
		color: #404943;
	}

	.register-link {
		font-size: 14px;
		color: #723800;
		font-weight: 700;
		text-decoration: underline;
		text-decoration-thickness: 2px;
		text-underline-offset: 4px;
	}

	/* 账号申诉入口 */
	.appeal-section {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8px;
		margin-top: 20px;
		padding: 12px;
		background-color: rgba(220, 38, 38, 0.05);
		border-radius: 8px;
		border: 1px dashed rgba(220, 38, 38, 0.3);
		cursor: pointer;
		transition: all 0.2s ease;
	}

	.appeal-section:hover {
		background-color: rgba(220, 38, 38, 0.1);
		border-color: rgba(220, 38, 38, 0.5);
		transform: translateY(-1px);
	}

	.appeal-icon {
		font-size: 18px;
	}

	.appeal-text {
		font-size: 14px;
		color: #dc2626;
		font-weight: 600;
	}

	/* 底部条款 */
	.footer {
		margin-top: auto;
		padding: 0 32px 24px;
		text-align: center;
	}

	.footer-text {
		font-size: 10px;
		color: #707973;
		line-height: 1.6;
		max-width: 280px;
	}

	.footer-link {
		text-decoration: underline;
	}
	
	/* 底部装饰线 */
	.bottom-line {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		height: 4px;
		background: linear-gradient(to right, transparent, rgba(15, 82, 56, 0.4), transparent);
		pointer-events: none;
	}
	
	/* 忘记密码弹出层 */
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
		background: #ffffff;
		border-radius: 20px;
		width: 90%;
		max-width: 400px;
		padding: 24px;
		box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
	}
	
	.modal-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20px;
	}
	
	.modal-title {
		font-size: 20px;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.modal-close {
		font-size: 24px;
		color: #707973;
		cursor: pointer;
		line-height: 1;
	}
	
	.modal-body {
		width: 100%;
	}
	
	/* 解封申请弹窗样式 */
	.unlock-overlay {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.6);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 9999;
	}
	
	.unlock-dialog {
		width: 90%;
		max-width: 500px;
		background-color: #ffffff;
		border-radius: 16px;
		overflow: hidden;
		animation: slideUp 0.3s ease-out;
	}
	
	@keyframes slideUp {
		from {
			transform: translateY(50px);
			opacity: 0;
		}
		to {
			transform: translateY(0);
			opacity: 1;
		}
	}
	
	.unlock-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 20px 24px;
		border-bottom: 1px solid #f0f0f0;
		background-color: #fafafa;
	}
	
	.unlock-title {
		font-size: 18px;
		font-weight: bold;
		color: #dc2626;
	}
	
	.unlock-close {
		width: 32px;
		height: 32px;
		display: flex;
		align-items: center;
		justify-content: center;
		background-color: #e5e7eb;
		border-radius: 50%;
		color: #6b7280;
		font-size: 18px;
		cursor: pointer;
	}
	
	.unlock-body {
		padding: 24px;
	}
	
	.disable-info {
		display: flex;
		align-items: flex-start;
		gap: 12px;
		padding: 16px;
		background-color: rgba(220, 38, 38, 0.05);
		border-left: 4px solid #dc2626;
		border-radius: 8px;
		margin-bottom: 20px;
	}
	
	.info-icon {
		font-size: 20px;
		flex-shrink: 0;
	}
	
	.info-text {
		font-size: 14px;
		line-height: 1.6;
		color: #991b1b;
		flex: 1;
	}
	
	.form-item {
		margin-bottom: 20px;
		position: relative;
	}
	
	.form-label {
		display: block;
		font-size: 14px;
		font-weight: 600;
		color: #374151;
		margin-bottom: 8px;
	}
	
	.form-textarea {
		width: 100%;
		min-height: 100px;
		padding: 12px;
		border: 1px solid #d1d5db;
		border-radius: 8px;
		font-size: 14px;
		box-sizing: border-box;
		outline: none;
		line-height: 1.5;
		background-color: #ffffff;
	}
	
	.form-textarea:focus {
		border-color: #154212;
		box-shadow: 0 0 0 3px rgba(21, 66, 18, 0.1);
	}
	
	.form-hint {
		display: block;
		text-align: right;
		font-size: 12px;
		color: #9ca3af;
		margin-top: 4px;
	}
	
	.form-input {
		width: 100%;
		padding: 12px 14px;
		border: 1px solid #d1d5db;
		border-radius: 8px;
		font-size: 14px;
		box-sizing: border-box;
		outline: none;
		background-color: #ffffff;
		color: #1f2937;
		transition: all 0.2s ease;
	}
	
	.form-input:focus {
		border-color: #154212;
		box-shadow: 0 0 0 3px rgba(21, 66, 18, 0.1);
	}
	
	.form-input::placeholder {
		color: #9ca3af;
	}
	
	.tips {
		display: flex;
		align-items: center;
		gap: 8px;
		padding: 12px 16px;
		background-color: #fef3c7;
		border-radius: 8px;
	}
	
	.tips-icon {
		font-size: 16px;
	}
	
	.tips-text {
		font-size: 13px;
		color: #92400e;
		line-height: 1.4;
	}
	
	.unlock-footer {
		display: flex;
		gap: 12px;
		padding: 16px 24px;
		border-top: 1px solid #f0f0f0;
		background-color: #fafafa;
	}
	
	.btn-cancel,
	.btn-submit {
		flex: 1;
		padding: 14px 0;
		border-radius: 8px;
		font-size: 15px;
		font-weight: 600;
		border: none;
		cursor: pointer;
		transition: all 0.2s ease;
	}
	
	.btn-cancel {
		background-color: white;
		border: 1px solid #d1d5db;
		color: #374151;
	}
	
	.btn-cancel:hover {
		background-color: #f9fafb;
	}
	
	.btn-submit {
		background: linear-gradient(135deg, #154212 0%, #22c55e 100%);
		color: white;
		box-shadow: 0 4px 12px rgba(21, 66, 18, 0.3);
	}
	
	.btn-submit:hover {
		transform: translateY(-2px);
		box-shadow: 0 6px 16px rgba(21, 66, 18, 0.4);
	}
</style>
