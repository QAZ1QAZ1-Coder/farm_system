<template>
	<view class="settle-container">
		<view class="address-section" @click="showAddressSelect">
			<view class="address-header">
				<uni-icons type="location" size="20" color="#39bf23"></uni-icons>
				<text class="address-title">收货地址</text>
				<text class="change-address">更换 ></text>
			</view>
			<view class="address-content" v-if="selectedAddress">
				<view class="address-main">
					<text class="consignee">{{ selectedAddress.consignee }}</text>
					<text class="phone">{{ selectedAddress.phone }}</text>
					<view v-if="selectedAddress.isDefault" class="default-tag">默认</view>
				</view>
				<text class="address-detail">
					{{ selectedAddress.province }}{{ selectedAddress.city }}{{ selectedAddress.district }}{{ selectedAddress.detail }}
				</text>
			</view>
			<view class="no-address" v-else>
				<text class="no-address-text">请选择收货地址</text>
			</view>
		</view>
		
		<view class="goods-section">
			<view class="section-header">
				<text class="section-title">商品信息</text>
				<text class="goods-count">共{{ goodsList.length }}件商品</text>
			</view>
			
			<view class="goods-list">
				<view class="goods-item" v-for="(item, index) in goodsList" :key="item.id">
					<image 
						:src="item.goodsImg || '/static/images/product-default.png'" 
						mode="aspectFill"
						class="goods-img"
					></image>
					<view class="goods-info">
						<text class="goods-name">{{ item.goodsName }}</text>
						<view class="goods-specs" v-if="item.goodsSpecials">
							<text class="specs-tag">{{ item.goodsSpecials }}</text>
						</view>
						<view class="goods-bottom">
							<view class="price-section">
								<text class="goods-price">¥{{ item.price }}</text>
								<text class="goods-unit">/{{ item.goodsUnit || '斤' }}</text>
							</view>
							<text class="goods-num">x{{ item.num }}</text>
						</view>
					</view>
					<view class="item-total">
						<text class="item-total-price">¥{{ (item.price * item.num).toFixed(2) }}</text>
					</view>
				</view>
			</view>
		</view>
		
		<view class="order-info-section">
			<view class="info-row">
				<text class="info-label">订单编号</text>
				<text class="info-value">{{ orderNo }}</text>
			</view>
			<view class="info-row">
				<text class="info-label">下单时间</text>
				<text class="info-value">{{ orderTime }}</text>
			</view>
			<view class="info-row">
				<text class="info-label">支付剩余时间</text>
				<text class="info-value countdown" :class="{ 'timeout': remainingTime <= 300 }">
					{{ formatTime(remainingTime) }}
				</text>
			</view>
			<view class="info-row total-row">
				<text class="info-label">订单总额</text>
				<text class="info-value total-price">¥{{ totalPrice }}</text>
			</view>
		</view>
		
		<view class="payment-section">
			<view class="section-header">
				<text class="section-title">选择支付方式</text>
			</view>
			
			<view class="payment-list">
				<view 
					class="payment-item" 
					:class="{ 'selected': paymentMethod === 'wechat' }"
					@click="selectPayment('wechat')"
				>
					<view class="payment-icon wechat">
						<uni-icons type="weixin" size="24" color="#fff"></uni-icons>
					</view>
					<text class="payment-name">微信支付</text>
					<view class="payment-check">
						<uni-icons v-if="paymentMethod === 'wechat'" type="checkmarkempty" size="20" color="#39bf23"></uni-icons>
						<view v-else class="check-circle"></view>
					</view>
				</view>
				
				<view 
					class="payment-item" 
					:class="{ 'selected': paymentMethod === 'alipay' }"
					@click="selectPayment('alipay')"
				>
					<view class="payment-icon alipay">
						<text class="alipay-icon">支</text>
					</view>
					<text class="payment-name">支付宝支付</text>
					<view class="payment-check">
						<uni-icons v-if="paymentMethod === 'alipay'" type="checkmarkempty" size="20" color="#39bf23"></uni-icons>
						<view v-else class="check-circle"></view>
					</view>
				</view>
				
				<view 
					class="payment-item" 
					:class="{ 'selected': paymentMethod === 'bank' }"
					@click="selectPayment('bank')"
				>
					<view class="payment-icon bank">
						<uni-icons type="wallet" size="24" color="#fff"></uni-icons>
					</view>
					<text class="payment-name">银行卡支付</text>
					<view class="payment-check">
						<uni-icons v-if="paymentMethod === 'bank'" type="checkmarkempty" size="20" color="#39bf23"></uni-icons>
						<view v-else class="check-circle"></view>
					</view>
				</view>
			</view>
		</view>
		
		<view class="bottom-bar">
			<view class="price-display">
				<text class="price-label">应付金额:</text>
				<text class="price-value">¥{{ totalPrice }}</text>
			</view>
			<view class="btn-group">
				<button class="cancel-btn" @click="cancelPay">取消支付</button>
				<button class="pay-btn" @click="confirmPay" :disabled="!paymentMethod">
					确认支付
				</button>
			</view>
		</view>
		
		<view class="timeout-modal" v-if="showTimeoutModal">
			<view class="modal-content">
				<uni-icons type="info" size="60" color="#ff6b6b"></uni-icons>
				<text class="modal-title">支付超时</text>
				<text class="modal-desc">订单已超时取消，商品库存已恢复</text>
				<button class="modal-btn" @click="goBack">返回购物车</button>
			</view>
		</view>
		
		<view class="pay-modal" v-if="showPayModal">
			<view class="modal-content pay-content">
				<view class="pay-animation">
					<uni-icons type="checkbox" size="80" color="#39bf23"></uni-icons>
				</view>
				<text class="modal-title">支付成功</text>
				<text class="modal-desc">订单已提交，请等待发货</text>
				<button class="modal-btn primary" @click="goToOrders">查看订单</button>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				goodsList: [],
				selectedAddress: null,
				orderNo: '',
				orderTime: '',
				totalPrice: '0.00',
				paymentMethod: 'wechat',
				remainingTime: 1800,
				timer: null,
				showTimeoutModal: false,
				showPayModal: false,
				cartIds: []
			}
		},
		onLoad(options) {
			if (options.goods) {
				try {
					this.goodsList = JSON.parse(decodeURIComponent(options.goods))
				} catch (e) {
					console.error('解析商品数据失败:', e)
				}
			}
			if (options.address) {
				try {
					this.selectedAddress = JSON.parse(decodeURIComponent(options.address))
				} catch (e) {
					console.error('解析地址数据失败:', e)
				}
			}
			if (options.total) {
				this.totalPrice = options.total
			}
			if (options.cartIds) {
				try {
					this.cartIds = JSON.parse(decodeURIComponent(options.cartIds))
				} catch (e) {
					console.error('解析购物车ID失败:', e)
				}
			}
			
			this.orderNo = this.generateOrderNo()
			this.orderTime = this.formatDateTime(new Date())
			this.startCountdown()
			
			if (!this.selectedAddress) {
				this.loadAddress()
			}
		},
		onShow() {
			this.checkAddressFromStorage()
		},
		onPullDownRefresh() {
			if (!this.selectedAddress) {
				this.loadAddress()
			}
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 500)
		},
		onUnload() {
			this.clearTimer()
		},
		methods: {
			checkAddressFromStorage() {
				const selectedAddress = uni.getStorageSync('selected_address')
				if (selectedAddress) {
					this.selectedAddress = selectedAddress
					uni.removeStorageSync('selected_address')
				}
			},
			
			generateOrderNo() {
				const now = new Date()
				const year = now.getFullYear()
				const month = String(now.getMonth() + 1).padStart(2, '0')
				const day = String(now.getDate()).padStart(2, '0')
				const random = Math.random().toString(36).substring(2, 10).toUpperCase()
				return `${year}${month}${day}${random}`
			},
			
			formatDateTime(date) {
				const year = date.getFullYear()
				const month = String(date.getMonth() + 1).padStart(2, '0')
				const day = String(date.getDate()).padStart(2, '0')
				const hour = String(date.getHours()).padStart(2, '0')
				const minute = String(date.getMinutes()).padStart(2, '0')
				const second = String(date.getSeconds()).padStart(2, '0')
				return `${year}-${month}-${day} ${hour}:${minute}:${second}`
			},
			
			formatTime(seconds) {
				const minutes = Math.floor(seconds / 60)
				const secs = seconds % 60
				return `${String(minutes).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
			},
			
			startCountdown() {
				this.timer = setInterval(() => {
					if (this.remainingTime > 0) {
						this.remainingTime--
					} else {
						this.handleTimeout()
					}
				}, 1000)
			},
			
			clearTimer() {
				if (this.timer) {
					clearInterval(this.timer)
					this.timer = null
				}
			},
			
			async handleTimeout() {
				this.clearTimer()
				this.showTimeoutModal = true
			},
			
			async loadAddress() {
				const user = uni.getStorageSync('user') || {}
				if (!user.id) return
				
				try {
					const res = await this.$request.get(`/address/selectByUserId/${user.id}`)
					if (res && res.code === '200') {
						const addressList = res.data || []
						this.selectedAddress = addressList.find(item => item.isDefault) || addressList[0] || null
					}
				} catch (error) {
					console.error('加载地址失败:', error)
				}
			},
			
			showAddressSelect() {
				uni.navigateTo({
					url: '/pages/address/address?from=settle'
				})
			},
			
			selectPayment(method) {
				this.paymentMethod = method
			},
			
			async confirmPay() {
				if (!this.paymentMethod) {
					uni.showToast({ title: '请选择支付方式', icon: 'none' })
					return
				}
				
				if (!this.selectedAddress) {
					uni.showToast({ title: '请选择收货地址', icon: 'none' })
					return
				}
				
				const user = uni.getStorageSync('user') || {}
				if (!user.id) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					return
				}
				
				uni.showLoading({ title: '支付中...' })
				
				const orderItems = this.goodsList.map(item => ({
					goodsId: item.goodsId,
					num: item.num,
					price: item.price,
					total: (parseFloat(item.price) * item.num).toFixed(2)
				}))
				
				const orderData = {
					userId: user.id,
					addressId: this.selectedAddress.id,
					totalPrice: parseFloat(this.totalPrice),
					orderItemList: orderItems,
					cartIds: this.cartIds,
					orderNo: this.orderNo,
					paymentMethod: this.paymentMethod
				}
				
				try {
					let res
					if (this.cartIds && this.cartIds.length > 0) {
						res = await this.$request.post('/orders/addFromCart', orderData)
					} else {
						res = await this.$request.post('/orders/addFromDirect', orderData)
					}
					
					if (res && res.code === '200') {
						const payRes = await this.$request.post('/orders/pay', {
							orderNo: this.orderNo,
							paymentMethod: this.paymentMethod
						})
						
						if (payRes && payRes.code === '200') {
							this.clearTimer()
							uni.hideLoading()
							this.showPayModal = true
						} else {
							uni.hideLoading()
							uni.showToast({ title: payRes.msg || '支付失败', icon: 'none' })
						}
					} else {
						uni.hideLoading()
						uni.showToast({ title: res.msg || '下单失败', icon: 'none' })
					}
				} catch (error) {
					uni.hideLoading()
					console.error('下单失败:', error)
					uni.showToast({ title: '下单失败', icon: 'none' })
				}
			},
			
			cancelPay() {
				uni.showModal({
					title: '提示',
					content: '确定取消支付吗？',
					success: (res) => {
						if (res.confirm) {
							this.clearTimer()
							uni.showToast({ title: '已取消支付', icon: 'none' })
							setTimeout(() => {
								uni.navigateBack()
							}, 1000)
						}
					}
				})
			},
			
			goBack() {
				this.showTimeoutModal = false
				uni.navigateBack()
			},
			
			goToOrders() {
				this.showPayModal = false
				uni.switchTab({
					url: '/pages/order/order'
				})
			}
		}
	}
</script>

<style scoped>
	.settle-container {
		min-height: 100vh;
		background: #f5f5f5;
		padding-bottom: 120rpx;
	}
	
	.address-section {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}
	
	.address-header {
		display: flex;
		align-items: center;
		margin-bottom: 20rpx;
	}
	
	.address-title {
		flex: 1;
		font-size: 32rpx;
		font-weight: bold;
		margin-left: 10rpx;
	}
	
	.change-address {
		font-size: 28rpx;
		color: #39bf23;
	}
	
	.address-content {
		padding-left: 30rpx;
	}
	
	.address-main {
		display: flex;
		align-items: center;
		margin-bottom: 10rpx;
	}
	
	.consignee {
		font-size: 30rpx;
		font-weight: bold;
		margin-right: 20rpx;
	}
	
	.phone {
		font-size: 28rpx;
		color: #666;
	}
	
	.default-tag {
		background: #39bf23;
		color: #fff;
		font-size: 22rpx;
		padding: 4rpx 12rpx;
		border-radius: 4rpx;
		margin-left: 20rpx;
	}
	
	.address-detail {
		font-size: 26rpx;
		color: #999;
		line-height: 1.5;
	}
	
	.no-address-text {
		color: #999;
		font-size: 28rpx;
	}
	
	.goods-section, .order-info-section, .payment-section {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}
	
	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
		padding-bottom: 20rpx;
		border-bottom: 1rpx solid #eee;
	}
	
	.section-title {
		font-size: 32rpx;
		font-weight: bold;
	}
	
	.goods-count {
		font-size: 26rpx;
		color: #999;
	}
	
	.goods-item {
		display: flex;
		align-items: center;
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f5f5f5;
	}
	
	.goods-img {
		width: 160rpx;
		height: 160rpx;
		border-radius: 10rpx;
		margin-right: 20rpx;
	}
	
	.goods-info {
		flex: 1;
	}
	
	.goods-name {
		font-size: 28rpx;
		font-weight: bold;
		margin-bottom: 10rpx;
		display: block;
	}
	
	.goods-specs {
		margin-bottom: 10rpx;
	}
	
	.specs-tag {
		font-size: 22rpx;
		color: #39bf23;
		background: #f0fff0;
		padding: 4rpx 12rpx;
		border-radius: 4rpx;
	}
	
	.goods-bottom {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	
	.goods-price {
		font-size: 30rpx;
		color: #ff4757;
		font-weight: bold;
	}
	
	.goods-unit {
		font-size: 22rpx;
		color: #999;
	}
	
	.goods-num {
		font-size: 26rpx;
		color: #666;
	}
	
	.item-total {
		margin-left: 20rpx;
	}
	
	.item-total-price {
		font-size: 28rpx;
		color: #ff4757;
		font-weight: bold;
	}
	
	.info-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f5f5f5;
	}
	
	.info-label {
		font-size: 28rpx;
		color: #666;
	}
	
	.info-value {
		font-size: 28rpx;
		color: #333;
	}
	
	.countdown {
		color: #39bf23;
		font-weight: bold;
	}
	
	.countdown.timeout {
		color: #ff4757;
	}
	
	.total-row {
		border-bottom: none;
		padding-top: 30rpx;
	}
	
	.total-price {
		font-size: 36rpx;
		color: #ff4757;
		font-weight: bold;
	}
	
	.payment-list {
		margin-top: 20rpx;
	}
	
	.payment-item {
		display: flex;
		align-items: center;
		padding: 30rpx 20rpx;
		border: 2rpx solid #eee;
		border-radius: 10rpx;
		margin-bottom: 20rpx;
		transition: all 0.3s;
	}
	
	.payment-item.selected {
		border-color: #39bf23;
		background: #f0fff0;
	}
	
	.payment-icon {
		width: 80rpx;
		height: 80rpx;
		border-radius: 10rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 20rpx;
	}
	
	.payment-icon.wechat {
		background: #07c160;
	}
	
	.payment-icon.alipay {
		background: #1677ff;
	}
	
	.alipay-icon {
		color: #fff;
		font-size: 36rpx;
		font-weight: bold;
	}
	
	.payment-icon.bank {
		background: #ff6b6b;
	}
	
	.payment-name {
		flex: 1;
		font-size: 30rpx;
	}
	
	.payment-check {
		width: 40rpx;
		height: 40rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.check-circle {
		width: 36rpx;
		height: 36rpx;
		border: 2rpx solid #ddd;
		border-radius: 50%;
	}
	
	.bottom-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background: #fff;
		padding: 20rpx 30rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.1);
	}
	
	.price-display {
		display: flex;
		align-items: baseline;
	}
	
	.price-label {
		font-size: 26rpx;
		color: #666;
	}
	
	.price-value {
		font-size: 40rpx;
		color: #ff4757;
		font-weight: bold;
		margin-left: 10rpx;
	}
	
	.btn-group {
		display: flex;
		gap: 20rpx;
	}
	
	.cancel-btn {
		padding: 20rpx 40rpx;
		background: #fff;
		border: 2rpx solid #ddd;
		border-radius: 40rpx;
		font-size: 28rpx;
		color: #666;
	}
	
	.pay-btn {
		padding: 20rpx 60rpx;
		background: linear-gradient(to right, #39bf23, #2da31a);
		border-radius: 40rpx;
		font-size: 28rpx;
		color: #fff;
		border: none;
	}
	
	.pay-btn[disabled] {
		background: #ccc;
	}
	
	.timeout-modal, .pay-modal {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(0,0,0,0.5);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 999;
	}
	
	.modal-content {
		width: 80%;
		background: #fff;
		border-radius: 20rpx;
		padding: 60rpx 40rpx;
		text-align: center;
	}
	
	.modal-title {
		font-size: 36rpx;
		font-weight: bold;
		margin: 30rpx 0 20rpx;
		display: block;
	}
	
	.modal-desc {
		font-size: 28rpx;
		color: #999;
		display: block;
		margin-bottom: 40rpx;
	}
	
	.modal-btn {
		width: 100%;
		padding: 24rpx 0;
		background: #f5f5f5;
		border-radius: 40rpx;
		font-size: 30rpx;
		color: #333;
	}
	
	.modal-btn.primary {
		background: linear-gradient(to right, #39bf23, #2da31a);
		color: #fff;
	}
	
	.pay-animation {
		animation: scaleIn 0.5s ease;
	}
	
	@keyframes scaleIn {
		0% { transform: scale(0); }
		50% { transform: scale(1.2); }
		100% { transform: scale(1); }
	}
</style>
