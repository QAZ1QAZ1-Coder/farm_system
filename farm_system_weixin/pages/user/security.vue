<template>
	<view class="security-container">
		<view class="header-section">
			<view class="security-icon">
				<uni-icons type="locked-filled" size="60" color="#4CD964"></uni-icons>
			</view>
			<text class="security-title">账户安全中心</text>
			<text class="security-desc">保护您的账户安全是我们的首要任务</text>
		</view>

		<view class="security-section">
			<view class="section-title">
				<uni-icons type="shield" size="18" color="#4CD964"></uni-icons>
				<text>安全设置</text>
			</view>

			<view class="security-item" @click="changePassword">
				<view class="item-left">
					<view class="item-icon">
						<uni-icons type="locked" size="22" color="#4CD964"></uni-icons>
					</view>
					<view class="item-info">
						<text class="item-title">修改密码</text>
						<text class="item-desc">定期修改密码可以提高账户安全性</text>
					</view>
				</view>
				<uni-icons type="arrowright" size="16" color="#999"></uni-icons>
			</view>
		</view>

		<view class="security-section">
			<view class="section-title">
				<uni-icons type="info" size="18" color="#4CD964"></uni-icons>
				<text>安全提示</text>
			</view>

			<view class="tips-card">
				<view class="tip-item">
					<view class="tip-number">1</view>
					<text class="tip-text">请勿将账户密码告知他人，避免造成财产损失</text>
				</view>
				<view class="tip-item">
					<view class="tip-number">2</view>
					<text class="tip-text">建议定期更换密码，使用字母、数字、符号组合</text>
				</view>
				<view class="tip-item">
					<view class="tip-number">3</view>
					<text class="tip-text">请勿在公共设备上保存登录状态</text>
				</view>
				<view class="tip-item">
					<view class="tip-number">4</view>
					<text class="tip-text">如发现账户异常，请及时修改密码并联系客服</text>
				</view>
			</view>
		</view>

		<view class="security-section">
			<view class="section-title">
				<uni-icons type="staff" size="18" color="#4CD964"></uni-icons>
				<text>登录记录</text>
			</view>

			<view class="login-record">
				<view class="record-item">
					<view class="record-left">
						<uni-icons type="phone" size="18" color="#4CD964"></uni-icons>
						<text class="record-device">微信小程序</text>
					</view>
					<view class="record-right">
						<text class="record-time">最近登录：{{ lastLoginTime }}</text>
					</view>
				</view>
			</view>
		</view>

		<view class="danger-zone">
			<view class="section-title danger-title">
				<uni-icons type="warn" size="18" color="#ff4757"></uni-icons>
				<text>危险操作</text>
			</view>
			<button class="logout-all-btn" @click="logoutAll">
				<uni-icons type="reload" size="16" color="#ff4757"></uni-icons>
				<text>退出所有设备登录</text>
			</button>
		</view>

		<view class="password-modal" v-if="showPasswordModal">
			<view class="modal-mask" @click="closePasswordModal"></view>
			<view class="modal-content">
				<view class="modal-header">
					<text class="modal-title">修改密码</text>
					<uni-icons type="closeempty" size="20" color="#999" @click="closePasswordModal"></uni-icons>
				</view>
				<view class="modal-body">
					<view class="input-group">
						<text class="input-label">原密码</text>
						<input 
							class="input-field" 
							type="password" 
							v-model="passwordForm.oldPassword" 
							placeholder="请输入原密码"
						/>
					</view>
					<view class="input-group">
						<text class="input-label">新密码</text>
						<input 
							class="input-field" 
							type="password" 
							v-model="passwordForm.newPassword" 
							placeholder="请输入新密码"
						/>
					</view>
					<view class="input-group">
						<text class="input-label">确认密码</text>
						<input 
							class="input-field" 
							type="password" 
							v-model="passwordForm.confirmPassword" 
							placeholder="请再次输入新密码"
						/>
					</view>
				</view>
				<view class="modal-footer">
					<button class="cancel-btn" @click="closePasswordModal">取消</button>
					<button class="confirm-btn" @click="submitPassword">确认修改</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				userInfo: {},
				lastLoginTime: '',
				showPasswordModal: false,
				passwordForm: {
					oldPassword: '',
					newPassword: '',
					confirmPassword: ''
				}
			}
		},
		onLoad() {
			this.loadUserInfo()
			this.getLastLoginTime()
		},
		onPullDownRefresh() {
			this.loadUserInfo()
			this.getLastLoginTime()
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 500)
		},
		methods: {
			loadUserInfo() {
				const user = uni.getStorageSync('user')
				if (user) {
					this.userInfo = user
				}
			},

			getLastLoginTime() {
				const now = new Date()
				const year = now.getFullYear()
				const month = String(now.getMonth() + 1).padStart(2, '0')
				const day = String(now.getDate()).padStart(2, '0')
				const hour = String(now.getHours()).padStart(2, '0')
				const minute = String(now.getMinutes()).padStart(2, '0')
				this.lastLoginTime = `${year}-${month}-${day} ${hour}:${minute}`
			},

			changePassword() {
				this.showPasswordModal = true
			},

			closePasswordModal() {
				this.showPasswordModal = false
				this.passwordForm = {
					oldPassword: '',
					newPassword: '',
					confirmPassword: ''
				}
			},

			async submitPassword() {
				if (!this.passwordForm.oldPassword) {
					uni.showToast({ title: '请输入原密码', icon: 'none' })
					return
				}
				if (!this.passwordForm.newPassword) {
					uni.showToast({ title: '请输入新密码', icon: 'none' })
					return
				}
				if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
					uni.showToast({ title: '两次密码输入不一致', icon: 'none' })
					return
				}
				if (this.passwordForm.newPassword.length < 6) {
					uni.showToast({ title: '密码长度不能少于6位', icon: 'none' })
					return
				}

				uni.showLoading({ title: '修改中...' })

				try {
					const user = uni.getStorageSync('user') || {}
					const res = await this.$request.put('/updatePassword', {
						username: user.username,
						password: this.passwordForm.oldPassword,
						newPassword: this.passwordForm.newPassword,
						role: 'USER'
					})

					uni.hideLoading()

					if (res && res.code === '200') {
						uni.showToast({ title: '密码修改成功', icon: 'success' })
						this.closePasswordModal()
					} else {
						uni.showToast({ title: res.msg || '修改失败', icon: 'none' })
					}
				} catch (error) {
					uni.hideLoading()
					console.error('修改密码失败:', error)
					uni.showToast({ title: '修改失败，请重试', icon: 'none' })
				}
			},

			logoutAll() {
				uni.showModal({
					title: '提示',
					content: '确定要退出所有设备的登录吗？',
					success: (res) => {
						if (res.confirm) {
							uni.removeStorageSync('user')
							uni.showToast({ title: '已退出所有设备', icon: 'success' })
							setTimeout(() => {
								uni.reLaunch({ url: '/pages/login/login' })
							}, 1500)
						}
					}
				})
			}
		}
	}
</script>

<style scoped>
	.security-container {
		min-height: 100vh;
		background-color: #f5f5f5;
		padding: 20rpx;
		padding-bottom: 40rpx;
	}

	.header-section {
		background: linear-gradient(135deg, #4CD964 0%, #2ecc71 100%);
		border-radius: 20rpx;
		padding: 50rpx 30rpx;
		text-align: center;
		margin-bottom: 20rpx;
	}

	.security-icon {
		margin-bottom: 20rpx;
	}

	.security-title {
		display: block;
		font-size: 36rpx;
		font-weight: bold;
		color: #fff;
		margin-bottom: 10rpx;
	}

	.security-desc {
		display: block;
		font-size: 26rpx;
		color: rgba(255, 255, 255, 0.9);
	}

	.security-section {
		background: #fff;
		border-radius: 16rpx;
		margin-bottom: 20rpx;
		overflow: hidden;
	}

	.section-title {
		display: flex;
		align-items: center;
		padding: 25rpx 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
		font-size: 30rpx;
		font-weight: bold;
		color: #333;
	}

	.section-title text {
		margin-left: 10rpx;
	}

	.security-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 30rpx;
		border-bottom: 1rpx solid #f5f5f5;
	}

	.security-item:last-child {
		border-bottom: none;
	}

	.item-left {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.item-icon {
		width: 60rpx;
		height: 60rpx;
		background: rgba(76, 217, 100, 0.1);
		border-radius: 12rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 20rpx;
	}

	.item-info {
		flex: 1;
	}

	.item-title {
		display: block;
		font-size: 30rpx;
		color: #333;
		margin-bottom: 8rpx;
	}

	.item-desc {
		display: block;
		font-size: 24rpx;
		color: #999;
	}

	.tips-card {
		padding: 20rpx 30rpx;
	}

	.tip-item {
		display: flex;
		align-items: flex-start;
		margin-bottom: 20rpx;
	}

	.tip-item:last-child {
		margin-bottom: 0;
	}

	.tip-number {
		width: 36rpx;
		height: 36rpx;
		background: #4CD964;
		color: #fff;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 22rpx;
		margin-right: 15rpx;
		flex-shrink: 0;
	}

	.tip-text {
		font-size: 26rpx;
		color: #666;
		line-height: 1.6;
		flex: 1;
	}

	.login-record {
		padding: 20rpx 30rpx;
	}

	.record-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.record-left {
		display: flex;
		align-items: center;
	}

	.record-device {
		font-size: 28rpx;
		color: #333;
		margin-left: 15rpx;
	}

	.record-time {
		font-size: 24rpx;
		color: #999;
	}

	.danger-zone {
		background: #fff;
		border-radius: 16rpx;
		margin-bottom: 20rpx;
		overflow: hidden;
	}

	.danger-title {
		color: #ff4757;
	}

	.logout-all-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		margin: 20rpx 30rpx;
		background: #fff;
		border: 2rpx solid #ff4757;
		color: #ff4757;
		border-radius: 12rpx;
		padding: 25rpx;
		font-size: 28rpx;
	}

	.logout-all-btn text {
		margin-left: 10rpx;
	}

	.password-modal {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 999;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.modal-mask {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.5);
	}

	.modal-content {
		position: relative;
		width: 85%;
		background: #fff;
		border-radius: 20rpx;
		overflow: hidden;
	}

	.modal-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.modal-title {
		font-size: 32rpx;
		font-weight: bold;
		color: #333;
	}

	.modal-body {
		padding: 30rpx;
	}

	.input-group {
		margin-bottom: 25rpx;
	}

	.input-label {
		display: block;
		font-size: 28rpx;
		color: #333;
		margin-bottom: 15rpx;
	}

	.input-field {
		width: 100%;
		height: 80rpx;
		background: #f5f5f5;
		border-radius: 12rpx;
		padding: 0 25rpx;
		font-size: 28rpx;
		box-sizing: border-box;
	}

	.code-input-wrapper {
		display: flex;
		align-items: center;
		gap: 20rpx;
	}

	.code-input {
		flex: 1;
	}

	.get-code-btn {
		flex-shrink: 0;
		width: 200rpx;
		height: 80rpx;
		line-height: 80rpx;
		background: #4CD964;
		color: #fff;
		border: none;
		border-radius: 12rpx;
		font-size: 26rpx;
		padding: 0;
	}

	.get-code-btn[disabled] {
		background: #ccc;
	}

	.tips-text {
		padding: 15rpx 0;
	}

	.tips-text text {
		font-size: 24rpx;
		color: #999;
	}

	.modal-footer {
		display: flex;
		border-top: 1rpx solid #f0f0f0;
	}

	.cancel-btn,
	.confirm-btn {
		flex: 1;
		height: 100rpx;
		line-height: 100rpx;
		border: none;
		border-radius: 0;
		font-size: 30rpx;
	}

	.cancel-btn {
		background: #fff;
		color: #666;
	}

	.confirm-btn {
		background: #4CD964;
		color: #fff;
	}
</style>
