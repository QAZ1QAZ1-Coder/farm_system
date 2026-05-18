<template>
	<view class="container">
		<scroll-view class="content-scroll" scroll-y="true">
			<!-- 账号信息 -->
			<view class="account-section">
				<view class="account-item" @tap="() => userInfo.phone ? changePhone() : bindPhone()">
					<text class="account-label">手机号</text>
					<view class="account-value">
						<text>{{ userInfo.phone || '未绑定' }}</text>
						<uni-icons type="arrowright" size="16" color="#999"></uni-icons>
					</view>
				</view>
				
				<view class="account-item" @tap="() => userInfo.email ? changeEmail() : bindEmail()">
					<text class="account-label">邮箱号</text>
					<view class="account-value">
						<text>{{ userInfo.email || '未绑定' }}</text>
						<uni-icons type="arrowright" size="16" color="#999"></uni-icons>
					</view>
				</view>
				

				
				<view class="account-item" @tap="changePassword">
					<text class="account-label">修改密码</text>
					<view class="account-value">
						<text>定期更换密码可提高账户安全性</text>
						<uni-icons type="arrowright" size="16" color="#999"></uni-icons>
					</view>
				</view>
			</view>
			

			
			<!-- 注销账号 -->
			<view class="delete-section">
				<view class="delete-btn" @tap="confirmDeleteAccount">
					<uni-icons type="close" size="20" color="#ba1a1a"></uni-icons>
					<text class="delete-text">注销账号</text>
				</view>
				<text class="delete-desc">注销后您的所有农场数据、订单记录及认证信息将被永久移除且不可恢复。请谨慎操作。</text>
			</view>
			
			<!-- 底部占位 -->
			<view class="bottom-placeholder"></view>
		</scroll-view>
		
		<!-- 修改密码弹窗 -->
		<view class="modal-overlay" v-if="showPasswordModal" @tap="closePasswordModal">
			<view class="modal-content" @tap.stop>
				<view class="modal-header">
					<text class="modal-title">修改密码</text>
					<text class="modal-close" @tap="closePasswordModal">×</text>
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
					<text class="modal-btn cancel-btn" @tap="closePasswordModal">取消</text>
					<text class="modal-btn confirm-btn" @tap="submitPassword">确认修改</text>
				</view>
			</view>
		</view>
		
		<!-- 修改手机号弹窗 -->
		<view class="modal-overlay" v-if="showPhoneModal" @tap="closePhoneModal">
			<view class="modal-content" @tap.stop>
				<view class="modal-header">
					<text class="modal-title">{{ userInfo.phone ? '修改手机号' : '绑定手机号' }}</text>
					<text class="modal-close" @tap="closePhoneModal">×</text>
				</view>
				<view class="modal-body">
					<view class="input-group" v-if="userInfo.phone">
						<text class="input-label">原手机号</text>
						<input 
							class="input-field" 
							type="number" 
							v-model="phoneForm.oldPhone" 
							placeholder="请输入原手机号"
						/>
					</view>
					<view class="input-group">
						<text class="input-label">{{ userInfo.phone ? '新手机号' : '手机号' }}</text>
						<input 
							class="input-field" 
							type="number" 
							v-model="phoneForm.newPhone" 
							placeholder="请输入{{ userInfo.phone ? '新' : '' }}手机号"
						/>
					</view>
					<view class="input-group">
						<text class="input-label">验证码</text>
						<view style="display: flex; gap: 15rpx;">
							<input 
								class="input-field" 
								type="number" 
								v-model="phoneForm.verificationCode" 
								placeholder="请输入验证码"
								style="flex: 1;"
							/>
							<text class="send-code-btn" @tap="sendVerificationCode">发送验证码</text>
						</view>
					</view>
				</view>
				<view class="modal-footer">
					<text class="modal-btn cancel-btn" @tap="closePhoneModal">取消</text>
					<text class="modal-btn confirm-btn" @tap="submitPhone">{{ userInfo.phone ? '确认修改' : '确认绑定' }}</text>
				</view>
			</view>
		</view>
		

		
		<!-- 修改邮箱弹窗 -->
		<view class="modal-overlay" v-if="showEmailModal" @tap="closeEmailModal">
			<view class="modal-content" @tap.stop>
				<view class="modal-header">
					<text class="modal-title">{{ userInfo.email ? '修改邮箱' : '绑定邮箱' }}</text>
					<text class="modal-close" @tap="closeEmailModal">×</text>
				</view>
				<view class="modal-body">
					<view class="input-group" v-if="userInfo.email">
						<text class="input-label">原邮箱</text>
						<input 
							class="input-field" 
							v-model="emailForm.oldEmail" 
							placeholder="请输入原邮箱"
						/>
					</view>
					<view class="input-group">
						<text class="input-label">{{ userInfo.email ? '新邮箱' : '邮箱' }}</text>
						<input 
							class="input-field" 
							v-model="emailForm.newEmail" 
							placeholder="请输入{{ userInfo.email ? '新' : '' }}邮箱"
						/>
					</view>
					<view class="input-group">
						<text class="input-label">验证码</text>
						<view style="display: flex; gap: 15rpx;">
							<input 
								class="input-field" 
								v-model="emailForm.verificationCode" 
								placeholder="请输入验证码"
								style="flex: 1;"
							/>
							<text class="send-code-btn" @tap="sendEmailVerificationCode">发送验证码</text>
						</view>
					</view>
				</view>
				<view class="modal-footer">
					<text class="modal-btn cancel-btn" @tap="closeEmailModal">取消</text>
					<text class="modal-btn confirm-btn" @tap="submitEmail">{{ userInfo.email ? '确认修改' : '确认绑定' }}</text>
				</view>
			</view>
		</view>
		

	</view>
</template>

<script>
	export default {
		data() {
				return {
					showPasswordModal: false,
					showPhoneModal: false,
					showEmailModal: false,
					passwordForm: {
						oldPassword: '',
						newPassword: '',
						confirmPassword: ''
					},
					phoneForm: {
						oldPhone: '',
						newPhone: '',
						verificationCode: ''
					},
					emailForm: {
						oldEmail: '',
						newEmail: '',
						verificationCode: ''
					},
					userInfo: {
						phone: '',
						email: ''
					}
				}
			},
		onLoad() {
			this.loadUserInfo()
		},
		methods: {
			loadUserInfo() {
				const user = uni.getStorageSync('user') || {}
				this.userInfo = {
					phone: user.phone || '',
					email: user.email || ''
				}
			},
			
			changePassword() {
				this.showPasswordModal = true
			},
			
			bindPhone() {
				// 初始化绑定手机号表单
				this.phoneForm = {
					oldPhone: '',
					newPhone: '',
					verificationCode: ''
				}
				this.showPhoneModal = true
			},
			
			changePhone() {
				// 初始化修改手机号表单，将当前手机号填入旧手机号字段
				this.phoneForm = {
					oldPhone: this.userInfo.phone || '',
					newPhone: '',
					verificationCode: ''
				}
				this.showPhoneModal = true
			},
			
			bindEmail() {
				// 初始化绑定邮箱表单
				this.emailForm = {
					oldEmail: '',
					newEmail: '',
					verificationCode: ''
				}
				this.showEmailModal = true
			},
			
			changeEmail() {
				// 初始化修改邮箱表单，将当前邮箱填入旧邮箱字段
				this.emailForm = {
					oldEmail: this.userInfo.email || '',
					newEmail: '',
					verificationCode: ''
				}
				this.showEmailModal = true
			},
			
			sendVerificationCode() {
				// 模拟发送验证码
				if (!this.phoneForm.newPhone) {
					uni.showToast({ title: '请输入新手机号', icon: 'none' })
					return
				}
				
				uni.showToast({ title: '验证码已发送', icon: 'success' })
			},
			
			async submitPhone() {
				if (this.userInfo.phone && !this.phoneForm.oldPhone) {
					uni.showToast({ title: '请输入原手机号', icon: 'none' })
					return
				}
				if (!this.phoneForm.newPhone) {
					uni.showToast({ title: '请输入手机号', icon: 'none' })
					return
				}
				if (!this.phoneForm.verificationCode) {
					uni.showToast({ title: '请输入验证码', icon: 'none' })
					return
				}
				
				uni.showLoading({ title: this.userInfo.phone ? '修改中...' : '绑定中...' })
				
				try {
					// 调用后端API
					const user = uni.getStorageSync('user') || {}
					const res = await this.$request.put('/user/update', {
						id: user.id,
						phone: this.phoneForm.newPhone,
						email: user.email || '',
						username: user.username,
						name: user.name || '',
						sex: user.sex || '',
						bio: user.bio || '',
						birthday: user.birthday || '',
						account: user.account || '',
						lastUsernameEditTime: user.lastUsernameEditTime || '',
						avatar: user.avatar || '',
						token: user.token || '',
						role: user.role || 'USER'
					})
					
					uni.hideLoading()
					
					if (res && res.code === '200') {
						uni.showToast({ title: this.userInfo.phone ? '手机号修改成功' : '手机号绑定成功', icon: 'success' })
						
						// 更新本地存储和页面数据
						user.phone = this.phoneForm.newPhone
						uni.setStorageSync('user', user)
						this.loadUserInfo()
						this.closePhoneModal()
					} else {
						uni.showToast({ title: res.msg || '操作失败', icon: 'none' })
					}
				} catch (error) {
					uni.hideLoading()
					uni.showToast({ title: this.userInfo.phone ? '修改失败，请重试' : '绑定失败，请重试', icon: 'none' })
				}
			},
			
			closePhoneModal() {
				this.showPhoneModal = false
				this.phoneForm = {
					oldPhone: '',
					newPhone: '',
					verificationCode: ''
				}
			},
			
			sendEmailVerificationCode() {
				// 模拟发送验证码
				if (!this.emailForm.newEmail) {
					uni.showToast({ title: '请输入新邮箱', icon: 'none' })
					return
				}
				
				uni.showToast({ title: '验证码已发送', icon: 'success' })
			},
			
			async submitEmail() {
				if (this.userInfo.email && !this.emailForm.oldEmail) {
					uni.showToast({ title: '请输入原邮箱', icon: 'none' })
					return
				}
				if (!this.emailForm.newEmail) {
					uni.showToast({ title: '请输入邮箱', icon: 'none' })
					return
				}
				if (!this.emailForm.verificationCode) {
					uni.showToast({ title: '请输入验证码', icon: 'none' })
					return
				}
				
				uni.showLoading({ title: this.userInfo.email ? '修改中...' : '绑定中...' })
				
				try {
					// 调用后端API
					const user = uni.getStorageSync('user') || {}
					const res = await this.$request.put('/user/update', {
						id: user.id,
						email: this.emailForm.newEmail,
						phone: user.phone || '',
						username: user.username,
						name: user.name || '',
						sex: user.sex || '',
						bio: user.bio || '',
						birthday: user.birthday || '',
						account: user.account || '',
						lastUsernameEditTime: user.lastUsernameEditTime || '',
						avatar: user.avatar || '',
						token: user.token || '',
						role: user.role || 'USER'
					})
					
					uni.hideLoading()
					
					if (res && res.code === '200') {
						uni.showToast({ title: this.userInfo.email ? '邮箱修改成功' : '邮箱绑定成功', icon: 'success' })
						
						// 更新本地存储和页面数据
						user.email = this.emailForm.newEmail
						uni.setStorageSync('user', user)
						this.loadUserInfo()
						this.closeEmailModal()
					} else {
						uni.showToast({ title: res.msg || '操作失败', icon: 'none' })
					}
				} catch (error) {
					uni.hideLoading()
					uni.showToast({ title: this.userInfo.email ? '修改失败，请重试' : '绑定失败，请重试', icon: 'none' })
				}
			},
			
			closeEmailModal() {
				this.showEmailModal = false
				this.emailForm = {
					oldEmail: '',
					newEmail: '',
					verificationCode: ''
				}
			},
			
			confirmDeleteAccount() {
				// 确认注销账号
				uni.showModal({
					title: '确认注销',
					content: '注销后您的所有农场数据、订单记录及认证信息将被永久移除且不可恢复。确定要继续吗？',
					success: (res) => {
						if (res.confirm) {
							// 执行注销操作
							uni.showToast({
								title: '注销成功',
								icon: 'success'
							})
							// 跳转到登录页面
							setTimeout(() => {
								uni.reLaunch({ url: '/pages/login/login' })
							}, 1500)
						}
					}
				})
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
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #f5f5f5;
		position: relative;
	}
	
	/* 内容滚动区域 */
	.content-scroll {
		padding: 20rpx 0 40rpx;
		height: 100vh;
	}
	
	/* 账号信息区块 */
	.account-section {
		background-color: #ffffff;
		margin-bottom: 20rpx;
	}
	
	.account-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
		transition: all 0.3s ease;
	}
	
	.account-item:last-child {
		border-bottom: none;
	}
	
	.account-item:hover {
		background-color: #f9f9f9;
	}
	
	.account-label {
		font-size: 28rpx;
		color: #333333;
	}
	
	.account-value {
		display: flex;
		align-items: center;
		gap: 10rpx;
	}
	
	.account-value text {
		font-size: 26rpx;
		color: #999999;
	}

	
	/* 最近安全活动 */
	.activity-section {
		background-color: #ffffff;
		margin-bottom: 20rpx;
	}
	
	.activity-header {
		padding: 25rpx 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}
	
	.activity-title {
		font-size: 28rpx;
		font-weight: bold;
		color: #333333;
	}
	
	.activity-list {
		padding: 0 30rpx;
	}
	
	.activity-item {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		padding: 25rpx 0;
		border-bottom: 1rpx solid #f0f0f0;
	}
	
	.activity-item:last-child {
		border-bottom: none;
	}
	
	.activity-info {
		flex: 1;
	}
	
	.activity-action {
		display: block;
		font-size: 26rpx;
		font-weight: 500;
		color: #333333;
		margin-bottom: 6rpx;
	}
	
	.activity-time {
		display: block;
		font-size: 24rpx;
		color: #999999;
	}
	
	.activity-tag {
		font-size: 20rpx;
		padding: 4rpx 12rpx;
		border-radius: 16rpx;
		font-weight: bold;
		text-transform: uppercase;
	}
	
	.activity-tag.current {
		background-color: #ff6b6b;
		color: #ffffff;
	}
	
	.no-activity {
		padding: 40rpx 30rpx;
		text-align: center;
		color: #999999;
		font-size: 24rpx;
	}
	
	/* 注销账号 */
	.delete-section {
		padding: 0 30rpx;
		margin-top: 40rpx;
	}
	
	.delete-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
		background-color: #ffffff;
		border: 2rpx solid #ff6b6b;
		border-radius: 12rpx;
		padding: 24rpx;
		margin-bottom: 16rpx;
		transition: all 0.3s ease;
	}
	
	.delete-btn:hover {
		background-color: rgba(255, 107, 107, 0.05);
	}
	
	.delete-text {
		font-size: 28rpx;
		font-weight: 600;
		color: #ff6b6b;
	}
	
	.delete-desc {
		display: block;
		font-size: 22rpx;
		color: #999999;
		text-align: center;
		line-height: 1.5;
		padding: 0 20rpx;
	}
	
	/* 底部占位 */
	.bottom-placeholder {
		height: 40rpx;
	}
	
	/* 弹窗样式 */
	.modal-overlay {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 1000;
	}
	
	.modal-content {
		background-color: #ffffff;
		border-radius: 20rpx;
		width: 85%;
		max-height: 80vh;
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
	
	.modal-close {
		font-size: 40rpx;
		color: #999;
		padding: 0 10rpx;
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
		background-color: #f5f5f5;
		border-radius: 12rpx;
		padding: 0 25rpx;
		font-size: 28rpx;
		box-sizing: border-box;
	}
	
	.modal-footer {
		display: flex;
		border-top: 1rpx solid #f0f0f0;
	}
	
	.modal-btn {
		flex: 1;
		height: 100rpx;
		line-height: 100rpx;
		text-align: center;
		font-size: 30rpx;
	}
	
	.cancel-btn {
		background-color: #ffffff;
		color: #666;
	}
	
	.confirm-btn {
		background-color: #4CD964;
		color: #ffffff;
	}
	
	/* 发送验证码按钮 */
	.send-code-btn {
		height: 80rpx;
		line-height: 80rpx;
		padding: 0 25rpx;
		background-color: #4CD964;
		color: #ffffff;
		border-radius: 12rpx;
		font-size: 24rpx;
		text-align: center;
		white-space: nowrap;
	}
	
	/* 上传区域 */
	.upload-area {
		width: 100%;
		height: 200rpx;
		background-color: #f5f5f5;
		border-radius: 12rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;
		overflow: hidden;
	}
	
	.upload-image {
		width: 100%;
		height: 100%;
		object-fit: cover;
	}
	
	.upload-placeholder {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 10rpx;
		color: #999999;
		font-size: 24rpx;
	}
</style>