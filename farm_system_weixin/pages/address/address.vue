<template>
	<view class="container">
		<!-- 主内容区 -->
		<view class="content">
			<!-- 地址列表 -->
			<view class="address-list">
				<!-- 空状态 -->
				<view v-if="addressList.length === 0" class="empty-state">
					<text class="empty-text">暂无收货地址</text>
					<text class="empty-hint">添加收货地址，购物更便捷</text>
				</view>

				<!-- 地址卡片列表 -->
				<view v-else>
					<view 
						v-for="(item, index) in addressList" 
						:key="item.id" 
						class="address-card"
						:class="{ 'default-card': item.isDefault, 'selectable-card': fromSettle }"
						@click="fromSettle ? selectAddress(item) : null"
					>
						<!-- 地址内容 -->
						<view class="address-content">
							<!-- 地址头部 -->
							<view class="address-header">
								<view class="contact-info">
									<text class="consignee">{{ item.consignee }}</text>
									<text class="phone">{{ formatPhone(item.phone) }}</text>
								</view>
								<view v-if="item.isDefault" class="default-tag">
									<text class="default-text">默认</text>
								</view>
							</view>

							<!-- 地址详情 -->
							<view class="address-detail">
								<text class="address-text">{{ item.province }}{{ item.city }}{{ item.district }}{{ item.detail }}</text>
							</view>
						</view>

						<!-- 操作按钮 -->
						<view class="address-actions">
							<text class="action-btn edit-btn" @click.stop="openEditModal(item)">编辑</text>
							<text class="action-btn delete-btn" @click.stop="deleteAddress(item, index)">删除</text>
							<view v-if="!item.isDefault" class="default-action">
								<text class="default-btn" @click.stop="setDefaultAddress(item)">设为默认</text>
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 新增地址按钮 -->
		<view class="add-address-btn">
			<text @click="openAddModal" class="add-btn">+ 新增收货地址</text>
		</view>

		<!-- 编辑/新增地址弹框 -->
		<view v-show="showModal" class="modal-overlay" :class="{ 'active': showModal }" @click="closeModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">{{ isEditing ? '编辑地址' : '新增地址' }}</text>
					<text class="modal-close" @click="closeModal">×</text>
				</view>
				<view class="modal-body">
					<view class="form-item">
						<text class="form-label">收货人</text>
						<input 
							v-model="addressForm.consignee" 
							class="form-input"
							placeholder="请输入收货人姓名"
							placeholder-class="placeholder"
						/>
					</view>
					<view class="form-item">
						<text class="form-label">手机号</text>
						<input 
							v-model="addressForm.phone" 
							class="form-input"
							placeholder="请输入手机号"
							placeholder-class="placeholder"
							type="number"
							maxlength="11"
						/>
					</view>
					<view class="form-item">
						<text class="form-label">所在地区</text>
						<view class="region-inputs">
							<input 
								v-model="addressForm.province" 
								class="form-input region-input"
								placeholder="省份"
								placeholder-class="placeholder"
							/>
							<input 
								v-model="addressForm.city" 
								class="form-input region-input"
								placeholder="城市"
								placeholder-class="placeholder"
							/>
							<input 
								v-model="addressForm.district" 
								class="form-input region-input"
								placeholder="区县"
								placeholder-class="placeholder"
							/>
						</view>
					</view>
					<view class="form-item">
						<text class="form-label">详细地址</text>
						<textarea 
							v-model="addressForm.detail" 
							class="form-textarea"
							placeholder="请输入详细地址信息"
							placeholder-class="placeholder"
							rows="3"
							maxlength="100"
						/>
					</view>
					<view class="form-item default-setting">
						<text class="default-label">设为默认地址</text>
						<switch :checked="addressForm.isDefault" @change="onDefaultChange" color="#0f5238" />
					</view>
				</view>
				<view class="modal-footer">
					<text class="modal-btn cancel-btn" @click="closeModal">取消</text>
					<text class="modal-btn save-btn" @click="saveAddress">保存</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				addressList: [],
				fromDetail: false,
				orderId: '',
				fromOrderDetail: false,
				fromSettle: false,
				showModal: false,
				isEditing: false,
				addressId: null,
				addressForm: {
					consignee: '',
					phone: '',
					province: '',
					city: '',
					district: '',
					detail: '',
					isDefault: false
				}
			}
		},

		onLoad(options) {
			if (options.from === 'detail') {
				this.fromDetail = true
				console.log('从商品详情页跳转过来')
			}
			else if (options.from === 'order_detail') {
				this.fromDetail = true
				this.fromOrderDetail = true
				this.orderId = options.orderId
				console.log('从订单详情页跳转过来，订单ID:', this.orderId)
				
				const orderInfo = uni.getStorageSync('order_for_address')
				if (orderInfo) {
					console.log('有订单信息', orderInfo)
				}
			}
			else if (options.from === 'settle') {
				this.fromDetail = true
				this.fromSettle = true
				console.log('从结算页跳转过来')
			}
			this.loadAddressList()
		},
		onShow() {
			this.calcScrollViewHeight()
		},
		onPullDownRefresh() {
			this.loadAddressList()
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 500)
		},
		onReady() {
			this.calcScrollViewHeight()
		},
		methods: {
			// 计算滚动视图高度
			calcScrollViewHeight() {
				console.log('计算滚动视图高度');
			},
			
			// 格式化手机号
			formatPhone(phone) {
				if (!phone) return ''
				return phone.replace(/(\d{3})(\d{4})(\d{4})/, '$1****$3')
			},
			
			// 选择地址（从结算页跳转过来时使用）
			selectAddress(item) {
				uni.setStorageSync('selected_address', item)
				uni.navigateBack()
			},
			
			// 加载地址列表
			async loadAddressList() {
				try {
					const user = uni.getStorageSync('user')
					if (!user || !user.id) {
						uni.showToast({
							icon: 'none',
							title: '请先登录'
						})
						setTimeout(() => {
							uni.navigateTo({
								url: '/pages/login/login'
							})
						}, 1500)
						return
					}

					uni.showLoading({
						title: '加载中...'
					})

					const res = await this.$request.get(`/address/selectByUserId/${user.id}`)
					
					uni.hideLoading()
					
					if (res.code === '200') {
						this.addressList = res.data || []
						this.calcScrollViewHeight()
					} else {
						uni.showToast({
							icon: 'none',
							title: '加载失败：' + (res.msg || '未知错误')
						})
						this.addressList = []
					}
				} catch (error) {
					console.error('加载地址列表失败:', error)
					uni.hideLoading()
					uni.showToast({
						icon: 'none',
						title: '网络错误，请重试'
					})
					this.addressList = []
				}
			},
			
			// 打开新增弹框
			async openAddModal() {
				this.isEditing = false
				this.addressId = null
				this.resetAddressForm()
				// 检查是否是第一个地址
				try {
					const user = uni.getStorageSync('user')
					if (user && user.id) {
						const res = await this.$request.get(`/address/selectByUserId/${user.id}`)
						if (res.code === '200') {
							const list = res.data || []
							if (list.length === 0) {
								this.addressForm.isDefault = true
							}
						}
					}
				} catch (error) {
					console.error('检查地址数量失败:', error)
				}
				// 所有数据设置完毕后再显示弹框
				this.showModal = true
			},
			
			// 打开编辑弹框
			openEditModal(address) {
				this.isEditing = true
				this.addressId = address.id
				this.addressForm = {
					consignee: address.consignee || '',
					phone: address.phone || '',
					province: address.province || '',
					city: address.city || '',
					district: address.district || '',
					detail: address.detail || '',
					isDefault: address.isDefault || false
				}
				this.showModal = true
			},
			
			// 关闭弹框
			closeModal() {
				this.showModal = false
				// 等待过渡动画完成后再重置表单
				setTimeout(() => {
					this.resetAddressForm()
				}, 300)
			},
			
			// 重置表单
			resetAddressForm() {
				this.addressForm = {
					consignee: '',
					phone: '',
					province: '',
					city: '',
					district: '',
					detail: '',
					isDefault: false
				}
			},

			// 默认地址切换
			onDefaultChange(e) {
				this.addressForm.isDefault = e.detail.value
			},
			
			// 保存地址
			async saveAddress() {
				try {
					// 表单验证
					if (!this.addressForm.consignee) {
						uni.showToast({
							icon: 'none',
							title: '请输入收货人姓名'
						})
						return
					}

					if (!this.addressForm.phone) {
						uni.showToast({
							icon: 'none',
							title: '请输入手机号'
						})
						return
					}

					if (!/^1[3-9]\d{9}$/.test(this.addressForm.phone)) {
						uni.showToast({
							icon: 'none',
							title: '手机号格式不正确'
						})
						return
					}

					if (!this.addressForm.province) {
						uni.showToast({
							icon: 'none',
							title: '请输入省份'
						})
						return
					}

					if (!this.addressForm.city) {
						uni.showToast({
							icon: 'none',
							title: '请输入城市'
						})
						return
					}

					if (!this.addressForm.district) {
						uni.showToast({
							icon: 'none',
							title: '请输入区县'
						})
						return
					}

					if (!this.addressForm.detail) {
						uni.showToast({
							icon: 'none',
							title: '请输入详细地址'
						})
						return
					}

					const user = uni.getStorageSync('user')
					if (!user || !user.id) {
						uni.showToast({
							icon: 'none',
							title: '请先登录'
						})
						return
					}

					const addressData = {
						...this.addressForm,
						userId: user.id
					}

					uni.showLoading({ title: '保存中...' })

					let res
					if (this.isEditing) {
						addressData.id = this.addressId
						res = await this.$request.put('/address/update', addressData)
					} else {
						res = await this.$request.post('/address/add', addressData)
					}

					uni.hideLoading()

					if (res.code === '200') {
						uni.showToast({
							icon: 'success',
							title: '保存成功'
						})
						this.closeModal()
						// 延迟加载地址列表，避免闪烁
						setTimeout(() => {
							this.loadAddressList()
						}, 300)
					} else {
						uni.showToast({
							icon: 'none',
							title: res.msg || '保存失败'
						})
					}
				} catch (error) {
					uni.hideLoading()
					console.error('保存地址失败:', error)
					uni.showToast({
						icon: 'none',
						title: '保存失败，请重试'
					})
				}
			},
			
			// 设置默认地址
			async setDefaultAddress(address) {
				const user = uni.getStorageSync('user')
				if (!user || !user.id) {
					uni.showToast({
						icon: 'none',
						title: '请先登录'
					})
					return
				}
				
				uni.showLoading({
					title: '设置中...'
				})
				
				try {
					const res = await this.$request.put(`/address/setDefault/${address.id}?userId=${user.id}`)
					
					uni.hideLoading()
					
					if (res.code === '200') {
						uni.showToast({
							icon: 'success',
							title: '设置成功'
						})
						// 延迟加载地址列表，避免闪烁
						setTimeout(() => {
							this.loadAddressList()
						}, 300)
					} else {
						uni.showToast({
							icon: 'none',
							title: res.msg || '设置失败'
						})
					}
				} catch (error) {
					uni.hideLoading()
					console.error('设置默认地址失败:', error)
					uni.showToast({
						icon: 'none',
						title: '网络错误，请重试'
					})
				}
			},
			
			// 删除地址
			deleteAddress(address, index) {
				uni.showModal({
					title: '确认删除',
					content: '确定要删除这个地址吗？',
					success: async (res) => {
						if (res.confirm) {
							uni.showLoading({
								title: '删除中...'
							})
							
							try {
								const result = await this.$request.delete('/address/delete/' + address.id)
								
								uni.hideLoading()
								
								if (result.code === '200') {
									uni.showToast({
										icon: 'success',
										title: '删除成功'
									})
									// 延迟加载地址列表，避免闪烁
									setTimeout(() => {
										this.loadAddressList()
									}, 300)
								} else {
									uni.showToast({
										icon: 'none',
										title: result.msg || '删除失败'
									})
								}
							} catch (error) {
								uni.hideLoading()
								console.error('删除地址失败:', error)
								uni.showToast({
									icon: 'none',
									title: '网络错误，请重试'
								})
							}
						}
					}
				})
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #f8f8f8;
	}

	/* 主内容区 */
	.content {
		padding: 16rpx 16rpx 120rpx;
		min-height: calc(100vh - 100rpx);
	}

	/* 地址列表 */
	.address-list {
		width: 100%;
	}

	/* 空状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 150rpx 0;
		background-color: #f8f8f8;
	}

	.empty-text {
		font-size: 28rpx;
		color: #999;
		margin-bottom: 16rpx;
	}

	.empty-hint {
		font-size: 24rpx;
		color: #ccc;
	}

	/* 地址卡片 */
	.address-card {
		background-color: #fff;
		border-radius: 12rpx;
		padding: 28rpx;
		margin-bottom: 16rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
		transition: all 0.3s ease;
	}

	.address-card:active {
		transform: scale(0.98);
		box-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.05);
	}

	/* 默认地址卡片 */
	.default-card {
		border-left: 4rpx solid #0f5238;
		background-color: #f8fff9;
	}

	/* 可选择地址卡片（从结算页跳转时）*/
	.selectable-card {
		cursor: pointer;
		border: 2rpx solid #e0e0e0;
		transition: all 0.2s;
	}

	.selectable-card:active {
		background-color: #f5f5f5;
		border-color: #0f5238;
	}

	/* 地址内容 */
	.address-content {
		margin-bottom: 20rpx;
	}

	/* 地址头部 */
	.address-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 16rpx;
	}

	/* 联系人信息 */
	.contact-info {
		display: flex;
		align-items: center;
		gap: 16rpx;
		flex: 1;
	}

	.consignee {
		font-size: 28rpx;
		font-weight: bold;
		color: #333;
	}

	.phone {
		font-size: 26rpx;
		color: #666;
	}

	/* 默认标签 */
	.default-tag {
		background-color: #0f5238;
		border-radius: 16rpx;
		padding: 6rpx 16rpx;
		margin-left: 16rpx;
	}

	.default-text {
		font-size: 20rpx;
		color: #fff;
		font-weight: 500;
	}

	/* 地址详情 */
	.address-detail {
		margin-bottom: 0;
	}

	.address-text {
		font-size: 26rpx;
		color: #666;
		line-height: 1.5;
		word-break: break-all;
		padding-right: 20rpx;
	}

	/* 操作按钮 */
	.address-actions {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding-top: 20rpx;
		border-top: 1rpx solid #f0f0f0;
		margin-top: 20rpx;
	}

	.action-btn {
		font-size: 24rpx;
		color: #666;
		padding: 8rpx 16rpx;
		border-radius: 4rpx;
		transition: all 0.3s ease;
	}

	.action-btn:active {
		background-color: #f0f0f0;
	}

	.edit-btn {
		margin-right: 32rpx;
	}

	.delete-btn {
		color: #ff4757;
	}

	.default-action {
		flex: 1;
		display: flex;
		justify-content: flex-end;
	}

	.default-btn {
		font-size: 24rpx;
		color: #0f5238;
		padding: 8rpx 16rpx;
		border-radius: 4rpx;
		transition: all 0.3s ease;
	}

	.default-btn:active {
		background-color: #f0f9f4;
	}

	/* 新增地址按钮 */
	.add-address-btn {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: #fff;
		padding: 24rpx 16rpx;
		border-top: 1rpx solid #f0f0f0;
		z-index: 99;
		box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
	}

	.add-btn {
		display: block;
		background-color: #0f5238;
		color: #fff;
		text-align: center;
		padding: 24rpx;
		border-radius: 12rpx;
		font-size: 28rpx;
		font-weight: bold;
		transition: all 0.3s ease;
	}

	.add-btn:active {
		background-color: #0d4630;
		transform: scale(0.98);
	}

	/* 弹框遮罩层 */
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
		z-index: -1;
		opacity: 0;
		transition: all 0.3s ease;
	}

	.modal-overlay.active {
		opacity: 1;
		z-index: 1000;
	}

	/* 弹框内容 */
	.modal-content {
		background-color: #fff;
		border-radius: 16rpx;
		width: 90%;
		max-height: 80vh;
		overflow: hidden;
		transform: translateY(50rpx);
		opacity: 0;
		transition: all 0.3s ease;
	}

	.modal-overlay.active .modal-content {
		transform: translateY(0);
		opacity: 1;
	}

	/* 弹框头部 */
	.modal-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 32rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.modal-title {
		font-size: 32rpx;
		font-weight: bold;
		color: #333;
	}

	.modal-close {
		font-size: 48rpx;
		color: #999;
		padding: 0 16rpx;
		line-height: 1;
	}

	/* 弹框主体 */
	.modal-body {
		padding: 32rpx;
		max-height: 60vh;
		overflow-y: auto;
	}

	/* 表单项 */
	.form-item {
		margin-bottom: 24rpx;
	}

	.form-item:last-child {
		margin-bottom: 0;
	}

	/* 表单标签 */
	.form-label {
		font-size: 26rpx;
		color: #333;
		margin-bottom: 12rpx;
		font-weight: 500;
		display: block;
	}

	/* 表单输入框 */
	.form-input {
		width: 100%;
		height: 80rpx;
		font-size: 28rpx;
		color: #333;
		background-color: #f8f8f8;
		border-radius: 8rpx;
		padding: 0 20rpx;
		box-sizing: border-box;
		border: 1rpx solid transparent;
		transition: all 0.3s ease;
	}

	.form-input:focus {
		background-color: #f0f9f4;
		border-color: #0f5238;
	}

	.placeholder {
		font-size: 28rpx;
		color: #999;
	}

	/* 地区输入框容器 */
	.region-inputs {
		display: flex;
		gap: 16rpx;
		width: 100%;
	}

	.region-input {
		flex: 1;
		height: 80rpx;
	}

	/* 文本域 */
	.form-textarea {
		width: 100%;
		height: 140rpx;
		font-size: 28rpx;
		color: #333;
		background-color: #f8f8f8;
		border-radius: 8rpx;
		padding: 20rpx;
		box-sizing: border-box;
		line-height: 1.5;
		resize: none;
		border: 1rpx solid transparent;
		transition: all 0.3s ease;
	}

	.form-textarea:focus {
		background-color: #f0f9f4;
		border-color: #0f5238;
	}

	/* 默认地址设置 */
	.default-setting {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 16rpx 0;
	}

	.default-label {
		font-size: 28rpx;
		color: #333;
	}

	/* 弹框底部 */
	.modal-footer {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 24rpx 32rpx;
		border-top: 1rpx solid #f0f0f0;
		gap: 24rpx;
	}

	.modal-btn {
		flex: 1;
		text-align: center;
		padding: 24rpx;
		border-radius: 8rpx;
		font-size: 28rpx;
		font-weight: 500;
		transition: all 0.3s ease;
	}

	.cancel-btn {
		background-color: #f0f0f0;
		color: #666;
	}

	.cancel-btn:active {
		background-color: #e0e0e0;
	}

	.save-btn {
		background-color: #0f5238;
		color: #fff;
	}

	.save-btn:active {
		background-color: #0d4630;
	}
</style>