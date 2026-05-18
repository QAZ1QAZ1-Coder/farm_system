<template>
	<view class="container">
		
		
		<scroll-view class="content-scroll" scroll-y="true">
			<!-- 收货地址 -->
			<view class="section-card address-section">
				<view class="section-header-row">
					<view class="section-icon-wrapper primary">
						<uni-icons type="location-filled" size="20" color="#0f5238"></uni-icons>
					</view>
					<view class="section-title-wrapper">
						<text class="section-title">收货地址</text>
						<text class="section-subtitle">我们要把您的商品送到哪里？</text>
					</view>
					<text class="change-btn" @click="showAddressSelect">修改</text>
				</view>
				
				<view class="address-card" v-if="selectedAddress">
					<view class="address-tag-row">
						<text class="address-tag">家</text>
						<text v-if="selectedAddress.isDefault" class="default-tag">默认</text>
					</view>
					<text class="address-name">{{ selectedAddress.consignee }}</text>
					<text class="address-detail">
						{{ selectedAddress.province }}{{ selectedAddress.city }}{{ selectedAddress.district }}{{ selectedAddress.detail }}
					</text>
					<text class="address-phone">{{ selectedAddress.phone }}</text>
				</view>
				<view class="no-address" v-else @click="showAddressSelect">
					<uni-icons type="location" size="40" color="#c7c7c7"></uni-icons>
					<text>请选择收货地址</text>
				</view>
			</view>
			
			<!-- 支付方式 -->
			<view class="section-card payment-section">
				<view class="section-header-row">
					<view class="section-icon-wrapper tertiary">
						<uni-icons type="wallet-filled" size="20" color="#723800"></uni-icons>
					</view>
					<view class="section-title-wrapper">
						<text class="section-title">支付方式</text>
						<text class="section-subtitle">安全且加密的交易环境</text>
					</view>
				</view>
				
				<view class="payment-list">
					<view 
						class="payment-item" 
						:class="{ 'selected': paymentMethod === 'alipay' }"
						@click="selectPayment('alipay')"
					>
						<view class="payment-icon alipay">
							<uni-icons type="wallet" size="20" color="#0f5238"></uni-icons>
						</view>
						<text class="payment-name">支付宝支付</text>
						<view class="payment-radio">
							<view class="radio-inner" v-if="paymentMethod === 'alipay'"></view>
						</view>
					</view>
					
					<view 
						class="payment-item" 
						:class="{ 'selected': paymentMethod === 'wechat' }"
						@click="selectPayment('wechat')"
					>
						<view class="payment-icon wechat">
							<uni-icons type="chatbubble-filled" size="20" color="#07C160"></uni-icons>
						</view>
						<text class="payment-name">微信支付</text>
						<view class="payment-radio">
							<view class="radio-inner" v-if="paymentMethod === 'wechat'"></view>
						</view>
					</view>
					
					<view 
						class="payment-item" 
						:class="{ 'selected': paymentMethod === 'bank' }"
						@click="selectPayment('bank')"
					>
						<view class="payment-icon bank">
							<uni-icons type="creditcard" size="20" color="#723800"></uni-icons>
						</view>
						<text class="payment-name">银行卡支付</text>
						<view class="payment-radio">
							<view class="radio-inner" v-if="paymentMethod === 'bank'"></view>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 订单摘要 -->
			<view class="section-card summary-section">
				<text class="summary-title">订单摘要</text>
				
				<view class="goods-summary-list">
					<view class="summary-item" v-for="(item, index) in goodsList" :key="item.id">
						<image 
							:src="getImageUrl(item.goodsImg)" 
							mode="aspectFill"
							class="summary-item-img"
						></image>
						<view class="summary-item-info">
							<text class="summary-item-name">{{ item.goodsName }}</text>
							<text class="summary-item-spec" v-if="item.goodsSpecials">{{ item.goodsSpecials }}</text>
							<text class="summary-item-price">¥{{ item.price }}</text>
						</view>
					</view>
				</view>
				
				<view class="summary-divider"></view>
				
				<view class="summary-row">
					<text class="summary-label">小计</text>
					<text class="summary-value">¥{{ subtotal }}</text>
				</view>
				<view class="summary-row">
					<text class="summary-label">运费</text>
					<text class="summary-value free">免费 (包邮)</text>
				</view>
				
				<view class="summary-row total">
					<text class="summary-label">总金额</text>
					<text class="total-price">¥{{ totalPrice }}</text>
				</view>
				
				<button class="confirm-btn" @click="confirmPay">
				<text>立即支付</text>
				<uni-icons type="arrow-right" size="16" color="#ffffff"></uni-icons>
			</button>
			
			<view class="network-check-wrapper" v-if="showNetworkCheck">
				<button class="network-check-btn" @click="checkNetwork" size="mini">
					<uni-icons type="info" size="14" color="#666"></uni-icons>
					<text>网络诊断</text>
				</button>
			</view>
			
			<view class="security-badge">
					<uni-icons type="locked" size="12" color="#707973"></uni-icons>
					<text>100% 安全结账保证</text>
				</view>
			</view>
			
			<!-- 新鲜承诺 -->
			<view class="promise-section">
				<uni-icons type="shop" size="20" color="#7a5649"></uni-icons>
				<view class="promise-content">
					<text class="promise-title">我们的新鲜承诺</text>
					<text class="promise-desc">所有产品均在您的发货日期前24小时内，从我们的可持续果园中手工采摘。</text>
				</view>
			</view>
			
			<!-- 底部占位 -->
			<view class="bottom-placeholder"></view>
		</scroll-view>
		
		<!-- 支付超时弹窗 -->
		<view class="modal-overlay" v-if="showTimeoutModal">
			<view class="modal-content">
				<uni-icons type="info-filled" size="60" color="#e07a5f"></uni-icons>
				<text class="modal-title">支付超时</text>
				<text class="modal-desc">订单已超时取消，商品库存已恢复</text>
				<button class="modal-btn" @click="goBack">返回购物车</button>
			</view>
		</view>
		
		<!-- 支付成功弹窗 -->
		<view class="modal-overlay" v-if="showPayModal">
			<view class="modal-content success">
				<!-- 成功动画区域 -->
				<view class="success-area">
					<view class="success-circle">
						<view class="success-inner">
							<uni-icons type="checkmarkempty" size="60" color="#ffffff"></uni-icons>
						</view>
					</view>
					<!-- 装饰植物图标 -->
					<view class="plant-badge">
						<uni-icons type="shop-filled" size="24" color="#723800"></uni-icons>
					</view>
				</view>
				
				<!-- 确认文本 -->
				<view class="success-text">
					<text class="success-title">支付成功</text>
					<text class="success-desc">您的订单已经在准备中，感谢支持有机农业。</text>
				</view>
				
				<!-- 订单详情卡片 -->
				<view class="order-card">
					<view class="order-row border-bottom">
						<text class="order-label">订单编号</text>
						<text class="order-value">{{ orderNo || '生成中...' }}</text>
					</view>
					<view class="order-row">
						<text class="order-label">实付款</text>
						<text class="order-amount">¥{{ totalPrice || '0.00' }}</text>
					</view>
				</view>
				
				<!-- 操作按钮 -->
				<view class="action-buttons">
					<button class="btn-primary" @click="goToOrders">查看订单</button>
					<button class="btn-secondary" @click="goToHome">回到首页</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import BASE_URL from '../../utils/config.js'
import { showNetworkDiagnosis } from '../../utils/network.js'

	export default {
		data() {
			return {
				goodsList: [],
				selectedAddress: null,
				orderNo: '',
				orderTime: '',
				totalPrice: '0.00',
				paymentMethod: 'alipay',
				remainingTime: 1800,
				timer: null,
				showTimeoutModal: false,
				showPayModal: false,
				showNetworkCheck: false,
				cartIds: []
			}
		},
		computed: {
			subtotal() {
				let total = 0
				this.goodsList.forEach(item => {
					total += parseFloat(item.price) * item.num
				})
				return total.toFixed(2)
			}
		},
		onLoad(options) {
		console.log('settle.vue onLoad options:', options)
		
		const user = uni.getStorageSync('user') || {}
		if (!user.id) {
			uni.showToast({
				title: '请先登录',
				icon: 'none'
			})
			setTimeout(() => {
				uni.redirectTo({
					url: '/pages/login/login'
				})
			}, 1500)
			return
		}
		
		if (options.total) {
			this.totalPrice = options.total
		}

		const settleGoods = uni.getStorageSync('settle_goods')
		const settleAddress = uni.getStorageSync('settle_address')
		const settleCartIds = uni.getStorageSync('settle_cartIds')

		if (settleGoods) {
			try {
				this.goodsList = JSON.parse(settleGoods)
			} catch (e) {
				console.error('解析商品数据失败:', e)
				this.goodsList = []
				uni.showToast({ title: '商品数据异常，请返回重试', icon: 'none' })
			}
			uni.removeStorageSync('settle_goods')
		} else if (options.goodsId) {
			const goodsId = options.goodsId
			const quantity = parseInt(options.quantity) || 1
			console.log('从首页直接购买，goodsId:', goodsId, 'quantity:', quantity)
			
			this.loadGoodsById(goodsId, quantity)
		} else {
			this.goodsList = []
			uni.showToast({ title: '未获取到商品信息，请返回重试', icon: 'none' })
		}
		console.log('最终商品数据:', this.goodsList)
		if (settleAddress) {
			try {
				this.selectedAddress = JSON.parse(settleAddress)
			} catch (e) {
				console.error('解析地址数据失败:', e)
			}
			uni.removeStorageSync('settle_address')
		}
		if (settleCartIds) {
			try {
				this.cartIds = JSON.parse(settleCartIds)
			} catch (e) {
				console.error('解析购物车ID失败:', e)
			}
			uni.removeStorageSync('settle_cartIds')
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
			
			async loadGoodsById(goodsId, quantity) {
				try {
					const res = await this.$request.get(`/goods/selectById/${goodsId}`)
					console.log('获取商品详情响应:', res)
					if (res && res.code === '200') {
						const goodsInfo = res.data
						this.goodsList = [
							{
								id: goodsInfo.id,
								goodsId: goodsInfo.id,
								goodsName: goodsInfo.name,
								goodsImg: goodsInfo.img,
								price: goodsInfo.price || '0',
								num: quantity
							}
						]
						console.log('获取到的商品数据:', this.goodsList)
						let total = 0
						this.goodsList.forEach(item => {
							total += parseFloat(item.price) * item.num
						})
						this.totalPrice = total.toFixed(2)
					} else {
						console.error('获取商品详情失败:', res?.msg)
						this.goodsList = []
						uni.showToast({ title: '获取商品信息失败', icon: 'none' })
					}
				} catch (err) {
					console.error('获取商品详情失败:', err)
					this.goodsList = []
					uni.showToast({ title: '获取商品信息失败', icon: 'none' })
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
			
			// 获取图片URL
			getImageUrl(img) {
				if (!img || img === 'null' || img === 'undefined') return '/static/images/product-default.png'
				const baseUrl = BASE_URL + '/api/files/preview/'
				if (img.startsWith('http://') || img.startsWith('https://')) {
					if (img.includes('/files/preview/') && !img.includes('/api/files/preview/')) {
						return img.replace('/files/preview/', '/api/files/preview/')
					}
					return img
				}
				if (img.startsWith('/api/files/preview/')) return BASE_URL + img
				if (img.startsWith('/files/preview/')) return BASE_URL + '/api' + img
				let fileName = img.replace(/^\/+/, '')
				return baseUrl + fileName
			},
			
			selectPayment(method) {
				this.paymentMethod = method
				if (method === 'bank') {
					uni.navigateTo({
						url: '/pages/bankcard/bind'
					})
				}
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
				
				console.log('=== 开始支付流程 ===')
				console.log('用户信息:', user)
				console.log('支付方式:', this.paymentMethod)
				console.log('收货地址:', this.selectedAddress)
				console.log('商品列表:', this.goodsList)
				
				uni.showLoading({ title: '支付中...', mask: true })
				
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
				
				console.log('订单数据:', orderData)
				
				try {
					let res
					console.log('准备创建订单...')
					
					if (this.cartIds && this.cartIds.length > 0) {
						console.log('调用接口: /orders/addFromCart')
						res = await this.$request.post('/orders/addFromCart', orderData, { timeout: 30000 })
					} else {
						console.log('调用接口: /orders/addFromDirect')
						res = await this.$request.post('/orders/addFromDirect', orderData, { timeout: 30000 })
					}
					
					console.log('创建订单响应:', res)
					
					if (res && res.code === '200') {
						console.log('订单创建成功，准备支付...')
						
						const payRes = await this.$request.post('/orders/pay', {
							orderNo: this.orderNo,
							paymentMethod: this.paymentMethod
						}, { timeout: 60000 })
						
						console.log('支付响应:', payRes)
						
						if (payRes && payRes.code === '200') {
							this.clearTimer()
							uni.hideLoading()
							this.showPayModal = true
							console.log('支付成功！')
						} else {
							uni.hideLoading()
							const errorMsg = payRes?.msg || '支付失败'
							console.error('支付失败:', errorMsg, payRes)
							uni.showToast({ 
								title: errorMsg, 
								icon: 'none',
								duration: 3000
							})
						}
					} else {
						uni.hideLoading()
						const errorMsg = res?.msg || '下单失败'
						console.error('下单失败:', errorMsg, res)
						uni.showToast({ 
							title: errorMsg, 
							icon: 'none',
							duration: 3000
						})
					}
				} catch (error) {
					uni.hideLoading()
					console.error('=== 支付流程异常 ===')
					console.error('错误对象:', error)
					console.error('错误信息:', error.message || error.errMsg || error)
					console.error('错误详情:', JSON.stringify(error))
					
					let showErrorMsg = '下单失败'
					
					if (error.errMsg) {
						if (error.errMsg.includes('timeout')) {
							showErrorMsg = '请求超时，请检查网络后重试'
						} else if (error.errMsg.includes('fail')) {
							showErrorMsg = '网络连接失败，请检查网络设置'
						} else if (error.errMsg.includes('401') || error.errMsg.includes('403')) {
							showErrorMsg = '登录已过期，请重新登录'
						} else if (error.statusCode >= 500) {
							showErrorMsg = '服务器繁忙，请稍后重试'
						} else {
							showErrorMsg = `请求失败: ${error.errMsg}`
						}
					} else if (error.message) {
						showErrorMsg = error.message
					}
					
					console.error('显示错误信息:', showErrorMsg)
					uni.showToast({ 
						title: showErrorMsg, 
						icon: 'none',
						duration: 3000
					})
					
					// 如果是网络相关错误，3秒后显示网络诊断按钮
					if (error.errMsg && (error.errMsg.includes('fail') || error.errMsg.includes('timeout'))) {
						setTimeout(() => {
							this.showNetworkCheck = true
							console.log('已显示网络诊断按钮')
							uni.showToast({
								title: '如仍无法支付，可点击"网络诊断"',
								icon: 'none',
								duration: 2000
							})
						}, 3500)
					}
				}
			},
			
			goBack() {
				this.showTimeoutModal = false
				uni.navigateBack()
			},
			
			goToOrders() {
				this.showPayModal = false
				// 存储支付成功的订单号，用于"我的"页面显示提示
				uni.setStorageSync('paySuccessOrderNo', this.orderNo)
				uni.setStorageSync('paySuccessTime', new Date().getTime())
				
				// 使用 switchTab 跳转到"我的"页面（tabBar页面）
				// 这会清除所有非tabBar页面的页面栈，彻底避免返回支付页面
				uni.switchTab({
					url: '/pages/my/my'
				})
			},
			
			goToHome() {
				this.showPayModal = false
				uni.switchTab({
					url: '/pages/index/index'
				})
			},
			
			async checkNetwork() {
				console.log('用户点击网络诊断')
				await showNetworkDiagnosis()
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: #fafaf5;
	}
	
	/* 内容滚动区域 */
	.content-scroll {
		height: 100vh;
	}
	
	/* 卡片样式 */
	.section-card {
		background: #f4f4ef;
		border-radius: 36rpx;
		padding: 40rpx;
		margin: 30rpx;
	}
	
	/* 区块头部 */
	.section-header-row {
		display: flex;
		align-items: flex-start;
		gap: 20rpx;
		margin-bottom: 30rpx;
	}
	
	.section-icon-wrapper {
		width: 72rpx;
		height: 72rpx;
		border-radius: 24rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}
	
	.section-icon-wrapper.primary {
		background: rgba(15, 82, 56, 0.1);
	}
	
	.section-icon-wrapper.tertiary {
		background: rgba(114, 56, 0, 0.1);
	}
	
	.section-title-wrapper {
		flex: 1;
	}
	
	.section-title {
		display: block;
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1c19;
		margin-bottom: 8rpx;
	}
	
	.section-subtitle {
		font-size: 24rpx;
		color: #707973;
	}
	
	.change-btn {
		font-size: 24rpx;
		color: #0f5238;
		font-weight: 600;
		padding: 8rpx 20rpx;
		background: rgba(15, 82, 56, 0.05);
		border-radius: 24rpx;
	}
	
	/* 地址卡片 */
	.address-card {
		background: #ffffff;
		border-radius: 24rpx;
		padding: 30rpx;
		border: 2rpx solid rgba(191, 201, 193, 0.2);
	}
	
	.address-tag-row {
		display: flex;
		align-items: center;
		gap: 16rpx;
		margin-bottom: 16rpx;
	}
	
	.address-tag {
		font-size: 28rpx;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.default-tag {
		font-size: 20rpx;
		color: #ffffff;
		background: #0f5238;
		padding: 6rpx 16rpx;
		border-radius: 20rpx;
	}
	
	.address-name {
		display: block;
		font-size: 28rpx;
		color: #1a1c19;
		margin-bottom: 12rpx;
	}
	
	.address-detail {
		display: block;
		font-size: 26rpx;
		color: #404943;
		line-height: 1.5;
		margin-bottom: 12rpx;
	}
	
	.address-phone {
		font-size: 24rpx;
		color: #707973;
	}
	
	.no-address {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 60rpx;
		color: #707973;
		font-size: 28rpx;
	}
	
	/* 支付方式 */
	.payment-list {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}
	
	.payment-item {
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding: 30rpx;
		background: #ffffff;
		border-radius: 24rpx;
		border: 4rpx solid transparent;
		transition: all 0.3s;
	}
	
	.payment-item.selected {
		border-color: #0f5238;
	}
	
	.payment-icon {
		width: 48rpx;
		height: 48rpx;
		border-radius: 12rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.payment-name {
		flex: 1;
		font-size: 28rpx;
		font-weight: 600;
		color: #1a1c19;
	}
	
	.payment-radio {
		width: 40rpx;
		height: 40rpx;
		border-radius: 50%;
		border: 4rpx solid #bfc9c1;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.payment-item.selected .payment-radio {
		border-color: #0f5238;
		background: #0f5238;
	}
	
	.radio-inner {
		width: 16rpx;
		height: 16rpx;
		border-radius: 50%;
		background: #ffffff;
	}
	
	/* 订单摘要 */
	.summary-section {
		background: #e3e3de;
		border: 2rpx solid rgba(255, 255, 255, 0.4);
		box-shadow: 0 8rpx 40rpx rgba(15, 82, 56, 0.05);
	}
	
	.summary-title {
		display: block;
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1c19;
		margin-bottom: 30rpx;
	}
	
	.goods-summary-list {
		max-height: 400rpx;
		overflow-y: auto;
	}
	
	.summary-item {
		display: flex;
		gap: 20rpx;
		margin-bottom: 24rpx;
	}
	
	.summary-item-img {
		width: 120rpx;
		height: 120rpx;
		border-radius: 16rpx;
		background: #ffffff;
	}
	
	.summary-item-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}
	
	.summary-item-name {
		font-size: 28rpx;
		font-weight: 600;
		color: #1a1c19;
		margin-bottom: 8rpx;
	}
	
	.summary-item-spec {
		font-size: 22rpx;
		color: #707973;
		margin-bottom: 8rpx;
	}
	
	.summary-item-price {
		font-size: 28rpx;
		font-weight: 700;
		color: #0f5238;
	}
	
	.summary-divider {
		height: 2rpx;
		background: rgba(191, 201, 193, 0.3);
		margin: 30rpx 0;
	}
	
	.summary-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}
	
	.summary-row.total {
		margin-top: 30rpx;
		padding-top: 20rpx;
		border-top: 2rpx solid rgba(191, 201, 193, 0.3);
	}
	
	.summary-label {
		font-size: 26rpx;
		color: #707973;
	}
	
	.summary-row.total .summary-label {
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.summary-value {
		font-size: 26rpx;
		color: #1a1c19;
		font-weight: 500;
	}
	
	.summary-value.free {
		color: #0f5238;
	}
	
	.total-price {
		font-size: 44rpx;
		font-weight: 800;
		color: #0f5238;
	}
	
	.confirm-btn {
			width: 100%;
			margin-top: 40rpx;
			padding: 24rpx 0;
			background: linear-gradient(135deg, #0f5238 0%, #2d6a4f 100%);
			color: #ffffff;
			font-size: 28rpx;
			font-weight: 700;
			border-radius: 20rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			gap: 10rpx;
			box-shadow: 0 6rpx 24rpx rgba(15, 82, 56, 0.2);
		}
	
	.security-badge {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
		margin-top: 24rpx;
		font-size: 22rpx;
		color: #707973;
		letter-spacing: 2rpx;
		text-transform: uppercase;
	}
	
	/* 网络诊断按钮 */
	.network-check-wrapper {
		display: flex;
		justify-content: center;
		margin-top: 20rpx;
		animation: fadeIn 0.3s ease-in;
	}
	
	.network-check-btn {
		display: flex;
		align-items: center;
		gap: 8rpx;
		padding: 12rpx 24rpx;
		background: #f0f0eb;
		border: 1rpx solid #d0d0c8;
		border-radius: 40rpx;
		font-size: 24rpx;
		color: #666;
		line-height: 1.2;
	}
	
	.network-check-btn::after {
		border: none;
	}
	
	@keyframes fadeIn {
		from { opacity: 0; transform: translateY(-10rpx); }
		to { opacity: 1; transform: translateY(0); }
	}
	
	/* 新鲜承诺 */
	.promise-section {
		display: flex;
		gap: 20rpx;
		padding: 30rpx;
		margin: 0 30rpx 30rpx;
		background: #f4f4ef;
		border-radius: 24rpx;
	}
	
	.promise-content {
		flex: 1;
	}
	
	.promise-title {
		display: block;
		font-size: 22rpx;
		font-weight: 700;
		color: #1a1c19;
		margin-bottom: 8rpx;
		text-transform: uppercase;
		letter-spacing: 2rpx;
	}
	
	.promise-desc {
		font-size: 22rpx;
		color: #707973;
		line-height: 1.5;
	}
	
	.bottom-placeholder {
		height: 40rpx;
	}
	
	/* 弹窗 */
.modal-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.6);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 1000;
}

.modal-content {
	background: #ffffff;
	border-radius: 36rpx;
	padding: 60rpx;
	width: 80%;
	text-align: center;
}

.modal-content.success {
	background: #f4f4ef;
	border-radius: 36rpx;
	padding: 60rpx;
	width: 80%;
	text-align: center;
}

.success-area {
	position: relative;
	margin-bottom: 40rpx;
}

.success-circle {
	width: 120rpx;
	height: 120rpx;
	border-radius: 50%;
	background: #0f5238;
	display: flex;
	align-items: center;
	justify-content: center;
	margin: 0 auto 30rpx;
	box-shadow: 0 8rpx 30rpx rgba(15, 82, 56, 0.3);
}

.success-inner {
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	background: rgba(255, 255, 255, 0.2);
	display: flex;
	align-items: center;
	justify-content: center;
}

.plant-badge {
	position: absolute;
	top: 0;
	right: 50%;
	transform: translateX(50%);
	background: #ffffff;
	border-radius: 50%;
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 4rpx 16rpx rgba(15, 82, 56, 0.1);
}

.success-text {
	margin-bottom: 40rpx;
}

.success-title {
	display: block;
	font-size: 40rpx;
	font-weight: 700;
	color: #1a1c19;
	margin-bottom: 20rpx;
}

.success-desc {
	display: block;
	font-size: 28rpx;
	color: #707973;
	margin-bottom: 40rpx;
}

.order-card {
	background: #ffffff;
	border-radius: 24rpx;
	padding: 30rpx;
	margin-bottom: 40rpx;
	box-shadow: 0 4rpx 20rpx rgba(15, 82, 56, 0.05);
}

.order-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 16rpx 0;
}

.order-row.border-bottom {
	border-bottom: 2rpx solid rgba(191, 201, 193, 0.3);
}

.order-label {
	font-size: 26rpx;
	color: #707973;
}

.order-value {
	font-size: 26rpx;
	color: #1a1c19;
	font-weight: 600;
}

.order-amount {
	font-size: 32rpx;
	font-weight: 700;
	color: #0f5238;
}

.action-buttons {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.btn-primary {
	width: 100%;
	padding: 28rpx 0;
	background: linear-gradient(135deg, #0f5238 0%, #2d6a4f 100%);
	color: #ffffff;
	font-size: 30rpx;
	font-weight: 600;
	border-radius: 20rpx;
	border: none;
	box-shadow: 0 6rpx 24rpx rgba(15, 82, 56, 0.2);
}

.btn-secondary {
	width: 100%;
	padding: 28rpx 0;
	background: #ffffff;
	color: #1a1c19;
	font-size: 30rpx;
	font-weight: 600;
	border-radius: 20rpx;
	border: 2rpx solid #bfc9c1;
}

.modal-btn {
	width: 100%;
	padding: 28rpx 0;
	background: #f4f4ef;
	color: #1a1c19;
	font-size: 30rpx;
	font-weight: 600;
	border-radius: 20rpx;
	border: none;
}

.modal-btn.primary {
	background: linear-gradient(135deg, #0f5238 0%, #2d6a4f 100%);
	color: #ffffff;
}
</style>