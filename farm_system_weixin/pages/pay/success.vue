<template>
	<view class="container">
		<!-- 顶部品牌 -->
		<view class="header">
			<text class="brand-name">Terra & Vine</text>
		</view>
		
		<scroll-view class="content-scroll" scroll-y="true">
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
				<text class="success-desc">您的订单已经在准备中，感谢支持有机农业！</text>
			</view>
			
			<!-- 订单详情卡片 -->
			<view class="order-card">
				<view class="order-row border-bottom">
					<text class="order-label">订单编号</text>
					<text class="order-value">#{{ orderNo || 'TV-20240582' }}</text>
				</view>
				<view class="order-row">
					<text class="order-label">实付款</text>
					<text class="order-amount">¥{{ totalPrice || '284.50' }}</text>
				</view>
			</view>
			
			<!-- 操作按钮 -->
			<view class="action-buttons">
				<button class="btn-primary" @click="goToOrderDetail">查看订单</button>
				<button class="btn-secondary" @click="goToHome">回到首页</button>
			</view>
			
			<!-- 猜你喜欢 -->
			<view class="recommend-section">
				<view class="section-header">
					<text class="section-title">猜你喜欢</text>
					<text class="more-link" @click="goToHome">更多内容</text>
				</view>
				
				<view class="product-grid">
					<view 
						class="product-card" 
						v-for="(item, index) in recommendList" 
						:key="item.id"
						@click="goToProductDetail(item.id)"
					>
						<view class="product-image-wrapper">
							<image 
							:src="getImageUrl(item.img)" 
							mode="aspectFill"
							class="product-image"
							></image>
							<view class="product-tag" v-if="item.tag">{{ item.tag }}</view>
						</view>
						<view class="product-info">
							<text class="product-name">{{ item.name }}</text>
							<view class="product-bottom">
								<text class="product-price">¥{{ item.price }}</text>
								<view class="add-cart-btn" @click.stop="addToCart(item)">
									<uni-icons type="cart" size="16" color="#0f5238"></uni-icons>
								</view>
							</view>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 底部装饰 -->
			<view class="footer-decoration">
				<uni-icons type="shop-filled" size="32" color="#0f5238" style="opacity: 0.3;"></uni-icons>
				<text class="footer-text">The Digital Orchard 2024</text>
			</view>
			
			<view class="bottom-placeholder"></view>
		</scroll-view>
	</view>
</template>

<script>
	import BASE_URL from '../../utils/config.js'
	import { getImageUrl } from '../../utils/image.js'

	export default {
		data() {
			return {
				orderNo: '',
				totalPrice: '0.00',
				recommendList: []
			}
		},
		onLoad(options) {
			if (options.orderNo) {
				this.orderNo = options.orderNo
			}
			if (options.total) {
				this.totalPrice = options.total
			}
			this.loadRecommendGoods()
		},
		methods: {
			async loadRecommendGoods() {
				try {
					const res = await this.$request.get('/goods/selectPage', {
						pageNum: 1,
						pageSize: 4
					})
					if (res && res.code === '200') {
						const list = res.data?.list || []
						this.recommendList = list.map((item, index) => ({
							id: item.id,
							name: item.name,
							price: item.price,
							img: item.img,
							tag: index === 0 ? '今日鲜采' : index === 1 ? '纯天然' : ''
						}))
					}
				} catch (error) {
					console.error('加载推荐商品失败:', error)
				}
			},
			
			goToOrderDetail() {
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
				uni.switchTab({
					url: '/pages/index/index'
				})
			},
			
			goToProductDetail(id) {
				uni.navigateTo({
					url: `/pages/product/detail?id=${id}`
				})
			},
			
			addToCart(item) {
			const user = uni.getStorageSync('user') || {}
			if (!user.id) {
				uni.showToast({ title: '请先登录', icon: 'none' })
				return
			}
			
			const cartData = {
				userId: user.id,
				goodsId: item.id,
				num: 1,
				price: item.price
			}
			
			this.$request.post('/cart/add', cartData).then(res => {
				if (res && res.code === '200') {
					uni.showToast({ title: '已加入购物车', icon: 'success' })
				} else {
					uni.showToast({ title: res.msg || '添加失败', icon: 'none' })
				}
			}).catch(() => {
				uni.showToast({ title: '添加失败', icon: 'none' })
			})
		},
		
		getImageUrl
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: #fafaf5;
	}
	
	/* 顶部品牌 */
	.header {
		display: flex;
		justify-content: center;
		align-items: center;
		padding: 40rpx 30rpx;
	}
	
	.brand-name {
		font-size: 36rpx;
		font-weight: 800;
		color: #0f5238;
		letter-spacing: -1rpx;
	}
	
	/* 内容滚动区域 */
	.content-scroll {
		height: calc(100vh - 120rpx);
	}
	
	/* 成功动画区域 */
	.success-area {
		display: flex;
		justify-content: center;
		margin-top: 60rpx;
		margin-bottom: 48rpx;
		position: relative;
	}
	
	.success-circle {
		width: 192rpx;
		height: 192rpx;
		border-radius: 50%;
		background: rgba(15, 82, 56, 0.1);
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.success-inner {
		width: 128rpx;
		height: 128rpx;
		border-radius: 50%;
		background: #0f5238;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 8rpx 30rpx rgba(15, 82, 56, 0.2);
	}
	
	.plant-badge {
		position: absolute;
		top: -16rpx;
		right: calc(50% - 96rpx - 16rpx);
		width: 56rpx;
		height: 56rpx;
		border-radius: 50%;
		background: #ffdcc5;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
	}
	
	/* 成功文本 */
	.success-text {
		text-align: center;
		margin-bottom: 80rpx;
	}
	
	.success-title {
		display: block;
		font-size: 56rpx;
		font-weight: 800;
		color: #1a1c19;
		margin-bottom: 20rpx;
	}
	
	.success-desc {
		display: block;
		font-size: 28rpx;
		color: #707973;
		font-weight: 500;
	}
	
	/* 订单卡片 */
	.order-card {
		background: #f4f4ef;
		border-radius: 36rpx;
		padding: 40rpx;
		margin: 0 30rpx 60rpx;
	}
	
	.order-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 20rpx 0;
	}
	
	.order-row.border-bottom {
		border-bottom: 2rpx solid rgba(191, 201, 193, 0.3);
		padding-bottom: 30rpx;
		margin-bottom: 10rpx;
	}
	
	.order-label {
		font-size: 24rpx;
		color: #707973;
		font-weight: 600;
		text-transform: uppercase;
		letter-spacing: 2rpx;
	}
	
	.order-value {
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.order-amount {
		font-size: 48rpx;
		font-weight: 800;
		color: #0f5238;
	}
	
	/* 操作按钮 */
	.action-buttons {
		padding: 0 30rpx;
		margin-bottom: 80rpx;
	}
	
	.btn-primary {
		width: 100%;
		padding: 32rpx 0;
		background: linear-gradient(135deg, #0f5238 0%, #2d6a4f 100%);
		color: #ffffff;
		font-size: 32rpx;
		font-weight: 700;
		border-radius: 24rpx;
		margin-bottom: 24rpx;
		box-shadow: 0 8rpx 30rpx rgba(15, 82, 56, 0.2);
		border: none;
	}
	
	.btn-secondary {
		width: 100%;
		padding: 32rpx 0;
		background: #ffdbcf;
		color: #2e150b;
		font-size: 32rpx;
		font-weight: 700;
		border-radius: 24rpx;
		border: none;
	}
	
	/* 猜你喜欢 */
	.recommend-section {
		padding: 0 30rpx;
	}
	
	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 30rpx;
	}
	
	.section-title {
		font-size: 36rpx;
		font-weight: 800;
		color: #1a1c19;
		letter-spacing: -1rpx;
	}
	
	.more-link {
		font-size: 24rpx;
		color: #0f5238;
		font-weight: 700;
	}
	
	.product-grid {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 24rpx;
	}
	
	.product-card {
		background: #ffffff;
		border-radius: 24rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 20rpx rgba(15, 82, 56, 0.05);
	}
	
	.product-image-wrapper {
		position: relative;
		width: 100%;
		height: 240rpx;
		overflow: hidden;
	}
	
	.product-image {
		width: 100%;
		height: 100%;
		object-fit: cover;
	}
	
	.product-tag {
		position: absolute;
		top: 16rpx;
		left: 16rpx;
		padding: 6rpx 16rpx;
		background: rgba(255, 255, 255, 0.7);
		backdrop-filter: blur(10rpx);
		border-radius: 20rpx;
		font-size: 20rpx;
		font-weight: 700;
		color: #0f5238;
	}
	
	.product-info {
		padding: 24rpx;
	}
	
	.product-name {
		display: block;
		font-size: 28rpx;
		font-weight: 700;
		color: #1a1c19;
		margin-bottom: 16rpx;
	}
	
	.product-bottom {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	
	.product-price {
		font-size: 32rpx;
		font-weight: 800;
		color: #723800;
	}
	
	.add-cart-btn {
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		background: #b1f0ce;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	/* 底部装饰 */
	.footer-decoration {
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-top: 100rpx;
		opacity: 0.3;
	}
	
	.footer-text {
		font-size: 20rpx;
		color: #707973;
		font-weight: 700;
		letter-spacing: 4rpx;
		text-transform: uppercase;
		margin-top: 16rpx;
	}
	
	.bottom-placeholder {
		height: 60rpx;
	}
</style>