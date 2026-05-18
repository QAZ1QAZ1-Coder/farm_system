﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
	<view class="container">
		<!-- 店铺封禁提示 -->
		<view class="shop-disabled-overlay" v-if="shopDisabled">
			<view class="shop-disabled-card">
				<text class="disabled-icon">⚠</text>
				<text class="disabled-title">该店铺已被平台暂停营业</text>
				<text class="disabled-desc">该店铺因违反平台规定已被暂停营业，暂时无法访问</text>
				<button class="back-home-btn" @click="goHome">返回首页</button>
			</view>
		</view>

		<!-- 商品下架提示 -->
		<view class="shop-disabled-overlay" v-if="goodsOffSale">
			<view class="shop-disabled-card">
				<text class="disabled-icon">📦</text>
				<text class="disabled-title">该商品已下架</text>
				<text class="disabled-desc">该商品已下架，暂时无法购买</text>
				<button class="back-home-btn" @click="goHome">返回首页</button>
			</view>
		</view>

		<!-- 正常内容 -->
		<template v-else-if="!shopDisabled && !goodsOffSale">
		<scroll-view class="content-scroll" scroll-y="true">
			<!-- 商品图片区域 -->
			<view class="image-section">
				<swiper class="main-image-swiper" :current="currentImageIndex" @change="onImageChange">
					<swiper-item v-for="(img, index) in productImages" :key="index">
						<image 
							:src="img" 
							mode="aspectFill"
							class="main-image"
							@tap="previewImage(index)"
						></image>
					</swiper-item>
				</swiper>
				
				<!-- 标签 -->
				<view class="image-tags">
					<view class="tag-badge tag-organic" v-if="product.isOrganic">有机认证</view>
					<view class="tag-badge tag-seasonal" v-if="product.isSeasonal">当季</view>
				</view>
				
				<!-- 缩略图 -->
				<scroll-view class="thumbnail-scroll" scroll-x="true" show-scrollbar="false">
					<view class="thumbnail-list">
						<view 
							class="thumbnail-item" 
							:class="{ active: currentImageIndex === index }"
							v-for="(img, index) in productImages" 
							:key="index"
							@click="selectImage(index)"
						>
							<image :src="img" mode="aspectFill" class="thumbnail-img"></image>
						</view>
					</view>
				</scroll-view>
			</view>
			
			<!-- 商品信息区域 -->
			<view class="info-section">
				<!-- 品牌显示 -->
				<view class="brand-bar" @click="goToMerchantStore(product.merchantId)">
					<image 
						v-if="product.shopLogo"
						:src="getShopLogo(product.shopLogo)" 
						mode="aspectFill"
						class="brand-logo"
					></image>
					<view v-else class="brand-logo-default">
						<uni-icons type="shop-filled" size="18" color="#0f5238"></uni-icons>
					</view>
					<text class="brand-text">{{ product.shopName || '品牌商家' }}</text>
				</view>

				<!-- 商品名称 -->
				<text class="product-name">{{ product.name }}</text>
				
				<!-- 评分和库存 -->
				<view class="product-meta-row">
					<view class="rating-box">
						<uni-icons type="star-filled" size="14" color="#e9c46a"></uni-icons>
						<text class="rating-score">{{ product.rating || '0.0' }}</text>
						<text class="rating-count">({{ product.commentCount || 0 }} 评价)</text>
					</view>
					<view class="divider"></view>
					<view class="stock-info">
						<text class="stock-label">库存:</text>
						<text class="stock-value">{{ product.store || 0 }} {{ product.unit || 'kg' }}</text>
					</view>
					<view class="divider"></view>
					<view class="sold-info">
						<text class="sold-label">已售:</text>
						<text class="sold-value">{{ product.sold || 0 }} 件</text>
					</view>
				</view>
				
				<!-- 价格区域 -->
				<view class="price-box">
					<view class="price-row">
						<text class="price-symbol">¥</text>
						<text class="price-value">{{ product.price || '0.00' }}</text>
						<text class="price-unit">/ {{ product.unit || '公斤' }}</text>
					</view>
					<text class="price-desc" v-if="product.priceDesc">{{ product.priceDesc }}</text>
				</view>
				
				<!-- 简介 -->
				<view class="description-section">
					<text class="section-title">简介</text>
					<text class="description-text">{{ product.descr || '新鲜优质农产品，手工采摘自生态农场，保证品质。' }}</text>
				</view>
				
				<!-- 数量选择 -->
				<view class="quantity-section">
					<view class="quantity-row">
						<view class="quantity-control">
							<view class="quantity-btn minus" @click="decreaseQuantity">
								<uni-icons type="minus" size="16" color="#1a1c19"></uni-icons>
							</view>
							<text class="quantity-value">{{ quantity }}</text>
							<view class="quantity-btn plus" @click="increaseQuantity">
								<uni-icons type="plus" size="16" color="#ffffff"></uni-icons>
							</view>
						</view>
						<text class="quantity-label">选择重量</text>
					</view>
				</view>
				
				<!-- 特色服务 -->
				<view class="benefits-section">
					<view class="benefit-item">
						<view class="benefit-icon icon-shipping">
							<uni-icons type="cart-filled" size="20" color="#0f5238"></uni-icons>
						</view>
						<view class="benefit-text">
							<text class="benefit-title">农场直达</text>
							<text class="benefit-desc">24小时内送达</text>
						</view>
					</view>
					<view class="benefit-item">
						<view class="benefit-icon icon-eco">
							<uni-icons type="auth-filled" size="20" color="#723800"></uni-icons>
						</view>
						<view class="benefit-text">
							<text class="benefit-title">100% 有机</text>
							<text class="benefit-desc">无人工合成蜡</text>
						</view>
					</view>
				</view>
				
				<!-- 商品评价 -->
				<view class="reviews-section">
					<view class="reviews-header">
						<text class="section-title">近期商品评价</text>
						<text class="view-all" @click="goToCommentList">查看全部</text>
					</view>
					
					<view class="review-list" v-if="comments.length > 0">
						<view class="review-item" v-for="comment in comments.slice(0, 2)" :key="comment.id">
							<view class="review-header">
								<view class="reviewer-info">
									<view class="avatar">{{ comment.userName ? comment.userName.charAt(0) : 'U' }}</view>
									<text class="reviewer-name">{{ comment.userName || '匿名用户' }}</text>
								</view>
								<view class="review-rating">
									<uni-icons 
										v-for="n in 5" 
										:key="n"
										type="star-filled" 
										size="12" 
										:color="n <= comment.rating ? '#e9c46a' : '#e0e0e0'"
									></uni-icons>
								</view>
							</view>
							<text class="review-content">{{ comment.content }}</text>
						</view>
					</view>
					
					<view class="no-reviews" v-else>
						<text>暂无评价</text>
					</view>
				</view>
				
				<!-- 底部占位 -->
				<view class="bottom-placeholder"></view>
			</view>
		</scroll-view>
		
		<!-- 底部操作栏 -->
		<view class="action-bar">
			<view class="action-content">
				<view class="action-btn" @click="toggleFavorite">
					<uni-icons :type="isFavorite ? 'star-filled' : 'star'" size="24" :color="isFavorite ? '#e9c46a' : '#999'"></uni-icons>
					<text :class="isFavorite ? 'action-text active' : 'action-text'">收藏</text>
				</view>
				<button class="btn-cart" @click="handleAddToCart">
					<uni-icons type="cart" size="18" color="#0f5238"></uni-icons>
					<text>加入购物车</text>
				</button>
				<button class="btn-buy" @click="handleBuy">
					<text>立即购买</text>
					<text class="buy-price">— ¥{{ totalPrice }}</text>
				</button>
			</view>
		</view>
		</template>
	</view>
</template>

<script>
	import BASE_URL from '../../utils/config.js'
	import { getImageUrl, getShopLogo } from '../../utils/image.js'
	export default {
		data() {
			return {
				productId: '',
				shopDisabled: false,
				goodsOffSale: false,
				product: {
					store: 0,
					price: 0,
					unit: '公斤',
					isOrganic: false,
					isSeasonal: false
				},
				quantity: 1,
				currentImageIndex: 0,
				isFavorite: false,
				productImages: [],
				comments: []
			}
		},
		computed: {
			totalPrice() {
				const price = parseFloat(this.product.price) || 0
				return (price * this.quantity).toFixed(2)
			}
		},
		onLoad(options) {
			this.productId = options.id
			if (options.quantity) {
				this.quantity = parseInt(options.quantity) || 1
			}
			this.loadProductDetail()
			this.loadComments()
		},
		onPullDownRefresh() {
			this.loadProductDetail()
			this.loadComments()
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 500)
		},
		methods: {
			// 返回上一页
			goBack() {
				uni.navigateBack()
			},

			goHome() {
				uni.switchTab({
					url: '/pages/index/index'
				})
			},

			// 跳转到商家店铺
			goToMerchantStore(merchantId) {
				if (!merchantId) return
				uni.navigateTo({
					url: `/pages/merchant/store?merchantId=${merchantId}`
				})
			},
			
			getShopLogo,
			
			// 切换收藏
			toggleFavorite() {
				this.isFavorite = !this.isFavorite
				
				// 保存收藏状态到本地存储
				this.saveFavoriteStatus()
				
				uni.showToast({
					title: this.isFavorite ? '已收藏' : '取消收藏',
					icon: 'none'
				})
			},
			
			// 保存收藏状态
			saveFavoriteStatus() {
				// 获取现有收藏列表
				let favorites = uni.getStorageSync('favorites') || []
				
				if (this.isFavorite) {
					// 添加到收藏
					const productToAdd = {
						id: this.product.id,
						name: this.product.name,
						price: this.product.price,
						img: this.product.img,
						unit: this.product.unit,
						shopName: this.product.shopName || ''
					}
					
					// 检查是否已存在
					const existingIndex = favorites.findIndex(item => item.id === this.product.id)
					if (existingIndex === -1) {
						favorites.push(productToAdd)
					}
				} else {
					// 从收藏中移除
					favorites = favorites.filter(item => item.id !== this.product.id)
				}
				
				// 保存到本地存储
				uni.setStorageSync('favorites', favorites)
			},
			
			// 加载收藏状态
			loadFavoriteStatus() {
				const favorites = uni.getStorageSync('favorites') || []
				this.isFavorite = favorites.some(item => item.id === this.product.id)
			},
			
			// 分享商品
			shareProduct() {
				uni.showShareMenu({
					withShareTicket: true,
					menus: ['shareAppMessage', 'shareTimeline']
				})
			},
			
			// 图片切换
			onImageChange(e) {
				this.currentImageIndex = e.detail.current
			},
			
			// 选择缩略图
			selectImage(index) {
				this.currentImageIndex = index
			},
			
			// 预览图片
			previewImage(index) {
				uni.previewImage({
					current: this.productImages[index],
					urls: this.productImages
				})
			},
			
			// 减少数量
			decreaseQuantity() {
				if (this.quantity > 1) {
					this.quantity--
				}
			},
			
			// 增加数量
			increaseQuantity() {
				if (this.quantity < (this.product.store || 100)) {
					this.quantity++
				} else {
					uni.showToast({
						title: '库存不足',
						icon: 'none'
					})
				}
			},
			
			// 加载商品详情
			async loadProductDetail() {
				try {
					const res = await this.$request.get(`/goods/selectById/${this.productId}`)
					
					if (res && res.code === '403') {
						if (res.msg && res.msg.includes('下架')) {
							this.goodsOffSale = true
						} else {
							this.shopDisabled = true
						}
						return
					}
					
					if (res && res.code === '200' && res.data) {
						if (res.data.status && res.data.status !== 'ON_SALE') {
							this.goodsOffSale = true
							return
						}
						this.product = {
							...res.data,
							isOrganic: res.data.isOrganic || false,
							isSeasonal: res.data.isSeasonal || false,
							rating: '0.0',
							commentCount: 0
						}
						
						// 设置商品图片（从本地文件夹加载多张图片）
						this.productImages = this.getProductImages(this.product.name, this.product.img)
						
						// 加载收藏状态
						this.loadFavoriteStatus()
					} else {
						uni.showToast({
							title: '商品不存在',
							icon: 'none'
						})
					}
				} catch (error) {
					console.error('加载商品详情失败:', error)
					uni.showToast({
						title: '加载失败',
						icon: 'none'
					})
				}
			},
			
			// 获取商品图片
			getProductImages(productName, mainImg) {
				const images = []
				
				if (mainImg) {
					images.push(getImageUrl(mainImg))
				}
				
				if (this.product.img1) {
					images.push(getImageUrl(this.product.img1))
				}
				
				if (this.product.img2) {
					images.push(getImageUrl(this.product.img2))
				}
				
				if (images.length === 0) {
					images.push('/static/images/product-default.png')
				}
				
				return images
			},
			
			// 加载评价
			async loadComments() {
				try {
					const res = await this.$request.get(`/comment/selectByGoodsId/${this.productId}`)
					if (res && res.code === '200') {
						this.comments = res.data || []
						this.updateProductRating()
					}
				} catch (error) {
					console.error('加载评价失败:', error)
					this.comments = []
					this.updateProductRating()
				}
			},
			
			// 更新商品评分和评价数量
			updateProductRating() {
				if (this.comments.length === 0) {
					this.product.rating = '0.0'
					this.product.commentCount = 0
					return
				}
				
				// 计算平均评分
				const totalRating = this.comments.reduce((sum, comment) => sum + (comment.rating || 0), 0)
				const averageRating = totalRating / this.comments.length
				
				// 更新商品评分和评价数量
				this.product.rating = averageRating.toFixed(1)
				this.product.commentCount = this.comments.length
			},
			
			// 跳转到评价列表
			goToCommentList() {
				uni.navigateTo({
					url: `/pages/comment/list?goodsId=${this.productId}`
				})
			},
			
			// 加入购物车
			async handleAddToCart() {
				if (!this.product.id) {
					uni.showToast({ title: '商品信息加载中', icon: 'none' })
					return
				}
				
				const user = uni.getStorageSync('user') || {}
				if (!user.id) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					setTimeout(() => {
						uni.navigateTo({ url: '/pages/login/login' })
					}, 1500)
					return
				}
				
				if (this.quantity > this.product.store) {
					uni.showToast({ title: '库存不足', icon: 'none' })
					return
				}
				
				const cartData = {
					userId: user.id,
					goodsId: this.product.id,
					num: this.quantity
				}
				
				try {
					const res = await this.$request.post('/cart/add', cartData)
					if (res && res.code === '200') {
						uni.showToast({ title: '已加入购物车', icon: 'success' })
					} else {
						uni.showToast({ title: res.msg || '加入购物车失败', icon: 'none' })
					}
				} catch (error) {
					console.error('加入购物车失败:', error)
					uni.showToast({ title: '加入购物车失败', icon: 'none' })
				}
			},
			
			// 立即购买
			handleBuy() {
				const user = uni.getStorageSync('user') || {}
				if (!user.id) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					setTimeout(() => {
						uni.navigateTo({ url: '/pages/login/login' })
					}, 1500)
					return
				}
				
				if (this.quantity > this.product.store) {
					uni.showToast({ title: '库存不足', icon: 'none' })
					return
				}
				
				const orderData = {
					goodsId: this.product.id,
					goodsName: this.product.name,
					goodsImg: this.product.img,
					price: this.product.price,
					num: this.quantity,
					unit: this.product.unit
				}
				
				uni.navigateTo({
				url: `/pages/settle/settle?goods=${encodeURIComponent(JSON.stringify([orderData]))}`
			})
			}
		}
	}
</script>

<style>
/* 店铺封禁提示样式 */
.shop-disabled-overlay {
	display: flex;
	justify-content: center;
	align-items: center;
	min-height: 100vh;
	background-color: #fafaf5;
	padding: 40rpx;
}

.shop-disabled-card {
	display: flex;
	flex-direction: column;
	align-items: center;
	text-align: center;
	background: white;
	border-radius: 24rpx;
	padding: 80rpx 40rpx;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
	width: 100%;
}

.disabled-icon {
	font-size: 100rpx;
	margin-bottom: 30rpx;
	color: #e6a23c;
}

.disabled-title {
	font-size: 36rpx;
	color: #303133;
	margin-bottom: 20rpx;
	font-weight: 600;
}

.disabled-desc {
	font-size: 28rpx;
	color: #909399;
	margin-bottom: 50rpx;
	line-height: 1.6;
}

.back-home-btn {
	padding: 24rpx 80rpx;
	background: linear-gradient(135deg, #42b883, #35a06e);
	color: white;
	border: none;
	border-radius: 16rpx;
	font-size: 32rpx;
}

.container {
	min-height: 100vh;
	background-color: #fafaf5;
	display: flex;
	flex-direction: column;
}
	
	/* 顶部导航栏 */
	.header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 20rpx 30rpx;
		background-color: rgba(250, 250, 245, 0.95);
		border-bottom: 1rpx solid rgba(15, 82, 56, 0.05);
	}
	
	.back-btn {
		width: 60rpx;
		height: 60rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.page-title {
		font-size: 34rpx;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.header-right {
		display: flex;
		gap: 16rpx;
	}
	
	.icon-btn {
		width: 60rpx;
		height: 60rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	/* 内容滚动区域 */
	.content-scroll {
		flex: 1;
		height: 0;
	}
	
	/* 图片区域 */
	.image-section {
		position: relative;
		background-color: #ffffff;
	}
	
	.main-image-swiper {
		width: 100%;
		height: 600rpx;
	}
	
	.main-image {
		width: 100%;
		height: 100%;
		object-fit: cover;
	}
	
	.image-tags {
		position: absolute;
		top: 30rpx;
		left: 30rpx;
		display: flex;
		flex-direction: column;
		gap: 12rpx;
	}
	
	.tag-badge {
		padding: 8rpx 20rpx;
		border-radius: 24rpx;
		font-size: 20rpx;
		font-weight: 700;
		color: #ffffff;
	}
	
	.tag-organic {
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
	}
	
	.tag-seasonal {
		background: linear-gradient(135deg, #e07a5f, #d6684e);
	}
	
	/* 缩略图 */
	.thumbnail-scroll {
		padding: 20rpx 30rpx;
		background-color: #ffffff;
	}
	
	.thumbnail-list {
		display: flex;
		gap: 20rpx;
	}
	
	.thumbnail-item {
		width: 120rpx;
		height: 120rpx;
		border-radius: 16rpx;
		overflow: hidden;
		border: 2rpx solid transparent;
		flex-shrink: 0;
	}
	
	.thumbnail-item.active {
		border-color: #0f5238;
	}
	
	.thumbnail-img {
		width: 100%;
		height: 100%;
		object-fit: cover;
	}
	
	/* 信息区域 */
	.info-section {
		padding: 30rpx;
	}

	/* 品牌栏 */
	.brand-bar {
		display: flex;
		align-items: center;
		padding: 20rpx 24rpx;
		background: linear-gradient(135deg, #f8fdf9 0%, #f0f7f2 100%);
		border-radius: 16rpx;
		margin-bottom: 20rpx;
		border: 1rpx solid #e0ede3;
		gap: 14rpx;
	}

	.brand-logo {
		width: 56rpx;
		height: 56rpx;
		border-radius: 10rpx;
		flex-shrink: 0;
		background-color: #f0f0f0;
	}

	.brand-logo-default {
		width: 56rpx;
		height: 56rpx;
		border-radius: 10rpx;
		flex-shrink: 0;
		background: linear-gradient(135deg, #e8f5ea 0%, #d4edd9 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		border: 1rpx solid #c8e0cf;
	}

	.brand-text {
		font-size: 28rpx;
		font-weight: 700;
		color: #0f5238;
	}
	
	.product-name {
		display: block;
		font-size: 44rpx;
		font-weight: 800;
		color: #1a1c19;
		line-height: 1.3;
		margin-bottom: 24rpx;
	}
	
	/* 评分和库存行 */
	.product-meta-row {
		display: flex;
		align-items: center;
		margin-bottom: 30rpx;
		flex-wrap: wrap;
	}
	
	.rating-box {
		display: flex;
		align-items: center;
		background-color: rgba(15, 82, 56, 0.08);
		padding: 12rpx 20rpx;
		border-radius: 12rpx;
	}
	
	.rating-score {
		font-size: 26rpx;
		font-weight: 700;
		color: #1a1c19;
		margin-left: 8rpx;
	}
	
	.rating-count {
		font-size: 22rpx;
		color: #707973;
		margin-left: 8rpx;
	}
	
	.divider {
		width: 2rpx;
		height: 30rpx;
		background-color: rgba(112, 121, 115, 0.3);
		margin: 0 20rpx;
	}
	
	.stock-info, .sold-info {
		display: flex;
		align-items: center;
	}
	
	.stock-label, .sold-label {
		font-size: 24rpx;
		color: #707973;
	}
	
	.stock-value, .sold-value {
		font-size: 24rpx;
		font-weight: 700;
		color: #0f5238;
		margin-left: 8rpx;
	}
	
	/* 价格区域 */
	.price-box {
		background-color: rgba(15, 82, 56, 0.05);
		padding: 30rpx;
		border-radius: 20rpx;
		margin-bottom: 30rpx;
	}
	
	.price-row {
		display: flex;
		align-items: baseline;
	}
	
	.price-symbol {
		font-size: 36rpx;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.price-value {
		font-size: 56rpx;
		font-weight: 800;
		color: #1a1c19;
	}
	
	.price-unit {
		font-size: 28rpx;
		color: #707973;
		margin-left: 12rpx;
	}
	
	.price-desc {
		display: block;
		font-size: 22rpx;
		color: #707973;
		margin-top: 12rpx;
		font-style: italic;
	}
	
	/* 简介区域 */
	.description-section {
		margin-bottom: 30rpx;
	}
	
	.section-title {
		display: block;
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1c19;
		margin-bottom: 16rpx;
	}
	
	.description-text {
		display: block;
		font-size: 28rpx;
		color: #707973;
		line-height: 1.8;
	}
	
	/* 数量选择 */
	.quantity-section {
		margin-bottom: 30rpx;
	}
	
	.quantity-row {
		display: flex;
		align-items: center;
	}
	
	.quantity-control {
		display: flex;
		align-items: center;
		background-color: #f5f5f5;
		border-radius: 40rpx;
		padding: 8rpx;
	}
	
	.quantity-btn {
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.quantity-btn.minus {
		background-color: #ffffff;
	}
	
	.quantity-btn.plus {
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
	}
	
	.quantity-value {
		width: 80rpx;
		text-align: center;
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.quantity-label {
		font-size: 26rpx;
		color: #707973;
		margin-left: 24rpx;
		font-weight: 600;
	}
	
	/* 特色服务 */
	.benefits-section {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 20rpx;
		margin-bottom: 30rpx;
	}
	
	.benefit-item {
		display: flex;
		align-items: flex-start;
		background-color: #ffffff;
		padding: 24rpx;
		border-radius: 16rpx;
		border: 1rpx solid rgba(15, 82, 56, 0.08);
	}
	
	.benefit-icon {
		width: 56rpx;
		height: 56rpx;
		border-radius: 12rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 16rpx;
	}
	
	.benefit-icon.icon-shipping {
		background-color: rgba(15, 82, 56, 0.1);
	}
	
	.benefit-icon.icon-eco {
		background-color: rgba(114, 56, 0, 0.1);
	}
	
	.benefit-text {
		display: flex;
		flex-direction: column;
	}
	
	.benefit-title {
		font-size: 26rpx;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.benefit-desc {
		font-size: 22rpx;
		color: #707973;
		margin-top: 4rpx;
	}
	
	/* 评价区域 */
	.reviews-section {
		margin-bottom: 30rpx;
	}
	
	.reviews-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}
	
	.view-all {
		font-size: 26rpx;
		color: #0f5238;
		font-weight: 600;
	}
	
	.review-list {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}
	
	.review-item {
		background-color: #ffffff;
		padding: 24rpx;
		border-radius: 16rpx;
		border-left: 6rpx solid rgba(224, 122, 95, 0.3);
	}
	
	.review-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 16rpx;
	}
	
	.reviewer-info {
		display: flex;
		align-items: center;
	}
	
	.avatar {
		width: 48rpx;
		height: 48rpx;
		border-radius: 50%;
		background: linear-gradient(135deg, #fdcdbc, #f5d5d8);
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 22rpx;
		font-weight: 700;
		color: #7a5649;
		margin-right: 12rpx;
	}
	
	.reviewer-name {
		font-size: 26rpx;
		font-weight: 600;
		color: #1a1c19;
	}
	
	.review-rating {
		display: flex;
		gap: 4rpx;
	}
	
	.review-content {
		display: block;
		font-size: 26rpx;
		color: #707973;
		line-height: 1.6;
		font-style: italic;
	}
	
	.no-reviews {
		text-align: center;
		padding: 40rpx;
		color: #707973;
		font-size: 28rpx;
	}
	
	.bottom-placeholder {
		height: 160rpx;
	}
	
	/* 底部操作栏 */
	.action-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: rgba(255, 255, 255, 0.95);
		backdrop-filter: blur(20rpx);
		padding: 20rpx 30rpx 40rpx;
		border-top: 1rpx solid rgba(15, 82, 56, 0.08);
		box-shadow: 0 -8rpx 32rpx rgba(15, 82, 56, 0.06);
	}

	.action-content {
		display: flex;
		gap: 20rpx;
		align-items: center;
	}

	.action-btn {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 10rpx;
		cursor: pointer;
	}

	.action-text {
		font-size: 20rpx;
		color: #999;
		margin-top: 4rpx;
	}

	.action-text.active {
		color: #e9c46a;
	}

	.btn-cart {
		flex: 1;
		height: 88rpx;
		background-color: transparent;
		border: 2rpx solid #0f5238;
		border-radius: 44rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
	}

	.btn-cart text {
		font-size: 28rpx;
		font-weight: 700;
		color: #0f5238;
	}

	.btn-buy {
		flex: 1.5;
		height: 88rpx;
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		border-radius: 44rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
	}

	.btn-buy text {
		font-size: 28rpx;
		font-weight: 700;
		color: #ffffff;
	}

	.btn-buy .buy-price {
		font-size: 26rpx;
		opacity: 0.9;
	}
</style>
