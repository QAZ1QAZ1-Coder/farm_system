<template>
	<view class="container">
		<!-- 搜索-->
		<view class="search-bar">
			<view class="search-box">
				<uni-icons type="search" size="16" color="#707973"></uni-icons>
				<input
					class="search-input"
					placeholder="搜索商品或店.."
					v-model="searchKeyword"
					@input="onSearchInput"
					confirm-type="search"
					@confirm="onSearch"
				/>
				<view class="search-clear" v-if="searchKeyword" @click="clearSearch">
					<uni-icons type="clear" size="16" color="#999"></uni-icons>
				</view>
			</view>
			<text class="search-hint" v-if="searchKeyword.trim()">找到 {{ filteredFavorites.length }} 件商品</text>
		</view>

		<!-- 收藏商品列表 -->
		<view class="favorites-list" v-if="filteredFavorites.length > 0">
			<view 
				class="favorite-item" 
				:class="{ 'item-disabled': item.status && item.status !== 'ON_SALE' }"
				v-for="(item, index) in filteredFavorites" 
				:key="item.id"
			>
				<view class="item-image" @click="goToDetail(item.id)">
					<image :src="getImageUrl(item.img)" mode="aspectFill" :class="{ 'image-disabled': item.status && item.status !== 'ON_SALE' }"></image>
					<view v-if="item.status && item.status !== 'ON_SALE'" class="item-status-mask">
						<text class="status-text">已下架</text>
					</view>
				</view>
				<view class="item-info">
					<text class="item-name" :class="{ 'text-disabled': item.status && item.status !== 'ON_SALE' }" @click="goToDetail(item.id)">{{ item.name }}</text>
					<view class="item-price">
						<text class="price-symbol">¥</text>
						<text class="price-value">{{ item.price }}</text>
						<text class="price-unit">/{{ item.unit }}</text>
					</view>
					<view class="item-actions" v-if="item.status === 'ON_SALE'">
						<button class="btn-cart" @click="addToCart(item)">加入购物车</button>
						<button class="btn-buy" @click="buyNow(item)">立即购买</button>
						<view class="btn-remove" @click="removeFavorite(item.id, index)">
							<uni-icons type="close" size="20" color="#999"></uni-icons>
						</view>
					</view>
					<view class="item-actions" v-else>
						<text class="status-hint">商品已下架，无法购买</text>
						<view class="btn-remove" @click="removeFavorite(item.id, index)">
							<uni-icons type="close" size="20" color="#999"></uni-icons>
						</view>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 空状态 -->
		<view class="empty-state" v-else-if="favorites.length === 0">
			<uni-icons type="star" size="80" color="#e0e0e0"></uni-icons>
			<text class="empty-text">暂无收藏商品</text>
			<text class="empty-hint">浏览商品时点击收藏按钮添加到这里</text>
		</view>

		<!-- 搜索无结-->
		<view class="empty-state" v-else>
			<uni-icons type="search" size="80" color="#e0e0e0"></uni-icons>
			<text class="empty-text">未找到相关商品</text>
			<text class="empty-hint">换个关键词试试吧</text>
		</view>
	</view>
</template>

<script>
	import BASE_URL from '../../utils/config.js'
	import { getImageUrl } from '../../utils/image.js'

	export default {
	data() {
			return {
				favorites: [],
				searchKeyword: ''
			}
		},
		computed: {
			filteredFavorites() {
				if (!this.searchKeyword.trim()) {
					return this.favorites
				}
				const keyword = this.searchKeyword.trim().toLowerCase()
				return this.favorites.filter(item =>
					(item.name && item.name.toLowerCase().includes(keyword)) ||
					(item.shopName && item.shopName.toLowerCase().includes(keyword))
				)
			}
		},
	onLoad() {
		this.loadFavorites()
	},
	onPullDownRefresh() {
		this.loadFavorites()
		setTimeout(() => {
			uni.stopPullDownRefresh()
		}, 500)
	},
	methods: {
		onSearchInput() {
		},

		onSearch() {
		},

		clearSearch() {
			this.searchKeyword = ''
		},
		
		
		// 加载收藏列表
		loadFavorites() {
			let list = uni.getStorageSync('favorites') || []
			if (list.length === 0) {
				this.favorites = []
				return
			}
			const needFetch = list.filter(item => !item.shopName || !item.status)
			if (needFetch.length === 0) {
				this.favorites = list
				return
			}
			Promise.all(needFetch.map(item =>
				this.$request.get(`/goods/selectById/${item.id}`).catch(() => null)
			)).then(results => {
				const shopMap = {}
				const statusMap = {}
				results.forEach(res => {
					if (res && res.code === '200' && res.data) {
						if (res.data.shopName) {
							shopMap[res.data.id] = res.data.shopName
						}
						if (res.data.status) {
							statusMap[res.data.id] = res.data.status
						}
					}
				})
				list = list.map(item => ({
					...item,
					shopName: item.shopName || shopMap[item.id] || '',
					status: item.status || statusMap[item.id] || 'ON_SALE'
				}))
				this.favorites = list
				uni.setStorageSync('favorites', list)
			}).catch(() => {
				this.favorites = list
			})
		},
		
		// 跳转到商品详情
		goToDetail(productId) {
			uni.navigateTo({
				url: `/pages/product/detail?id=${productId}`
			})
		},
		
		// 加入购物车
		addToCart(product) {
			const user = uni.getStorageSync('user') || {}
			if (!user.id) {
				uni.showToast({ title: '请先登录', icon: 'none' })
				setTimeout(() => {
					uni.navigateTo({ url: '/pages/login/login' })
				}, 1500)
				return
			}
			
			const cartData = {
				userId: user.id,
				goodsId: product.id,
				num: 1
			}
			
			uni.showLoading({ title: '添加..' })
			this.$request.post('/cart/add', cartData).then(res => {
				uni.hideLoading()
				if (res && res.code === '200') {
					uni.showToast({ title: '已加入购物车', icon: 'success' })
				} else {
					uni.showToast({ title: res.msg || '加入购物车失败', icon: 'none' })
				}
			}).catch(error => {
				uni.hideLoading()
				console.error('加入购物车失败', error)
				uni.showToast({ title: '加入购物车失败', icon: 'none' })
			})
		},
		
		// 立即购买
		buyNow(product) {
			const user = uni.getStorageSync('user') || {}
			if (!user.id) {
				uni.showToast({ title: '请先登录', icon: 'none' })
				setTimeout(() => {
					uni.navigateTo({ url: '/pages/login/login' })
				}, 1500)
				return
			}
			
			const orderData = {
				goodsId: product.id,
				goodsName: product.name,
				goodsImg: product.img,
				price: product.price,
				num: 1,
				unit: product.unit
			}
			
			uni.navigateTo({
				url: `/pages/settle/settle?goods=${encodeURIComponent(JSON.stringify([orderData]))}`
			})
		},
		
		// 移除收藏
		removeFavorite(productId, index) {
			uni.showModal({
				title: '确认移除',
				content: '确定要从收藏中移除该商品吗？',
				confirmText: '确定',
				cancelText: '取消',
				success: (res) => {
					if (res.confirm) {
						// 从本地存储中移除
						let favorites = uni.getStorageSync('favorites') || []
						favorites = favorites.filter(item => item.id !== productId)
						uni.setStorageSync('favorites', favorites)
						
						// 更新页面数据
						this.favorites = favorites
						
						uni.showToast({ title: '已移除', icon: 'success' })
					}
				}
			})
		},
		
		getImageUrl
	}
}
</script>

<style>
	.container {
		min-height: 100vh;
		background-color: #fafaf5;
	}

	/* 搜索*/
	.search-bar {
		padding: 20rpx 24rpx;
		background-color: #ffffff;
		position: sticky;
		top: 0;
		z-index: 10;
	}

	.search-box {
		display: flex;
		align-items: center;
		background-color: #f5f5f0;
		border-radius: 40rpx;
		padding: 18rpx 28rpx;
		border: 1rpx solid rgba(112, 121, 115, 0.15);
	}

	.search-input {
		flex: 1;
		margin-left: 14rpx;
		font-size: 26rpx;
		color: #1a1c19;
	}

	.search-clear {
		padding: 4rpx;
	}

	.search-hint {
		display: block;
		font-size: 22rpx;
		color: #999;
		padding: 10rpx 8rpx 0;
	}
	

	
	/* 收藏列表 */
	.favorites-list {
		padding: 20rpx;
	}
	
	.favorite-item {
		display: flex;
		background-color: #ffffff;
		border-radius: 20rpx;
		margin-bottom: 20rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
	}
	
	.favorite-item.item-disabled {
		opacity: 0.6;
		background-color: #f9f9f9;
	}
	
	.item-image {
		width: 200rpx;
		height: 200rpx;
		flex-shrink: 0;
		position: relative;
	}
	
	.item-image image {
		width: 100%;
		height: 100%;
		object-fit: cover;
	}
	
	.item-image image.image-disabled {
		filter: grayscale(100%);
		opacity: 0.5;
	}
	
	.item-status-mask {
		position: absolute;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.item-status-mask .status-text {
		color: #fff;
		font-size: 28rpx;
		font-weight: bold;
		padding: 12rpx 24rpx;
		background-color: rgba(0, 0, 0, 0.6);
		border-radius: 12rpx;
	}
	
	.text-disabled {
		color: #999 !important;
	}
	
	.status-hint {
		font-size: 24rpx;
		color: #e07a5f;
		flex: 1;
	}
	
	.item-info {
		flex: 1;
		padding: 20rpx;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}
	
	.item-name {
		font-size: 28rpx;
		font-weight: 600;
		color: #1a1c19;
		line-height: 1.4;
		margin-bottom: 12rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
	}
	
	.item-price {
		display: flex;
		align-items: baseline;
		margin-bottom: 16rpx;
	}
	
	.price-symbol {
		font-size: 24rpx;
		font-weight: 700;
		color: #0f5238;
	}
	
	.price-value {
		font-size: 36rpx;
		font-weight: 800;
		color: #0f5238;
	}
	
	.price-unit {
		font-size: 22rpx;
		color: #707973;
		margin-left: 8rpx;
	}
	
	.item-actions {
		display: flex;
		align-items: center;
	}
	
	.btn-cart {
		flex: 1;
		height: 60rpx;
		background-color: transparent;
		border: 1rpx solid #0f5238;
		border-radius: 30rpx;
		font-size: 24rpx;
		font-weight: 600;
		color: #0f5238;
		margin-right: 12rpx;
	}
	
	.btn-buy {
		flex: 1;
		height: 60rpx;
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		border-radius: 30rpx;
		font-size: 24rpx;
		font-weight: 600;
		color: #ffffff;
	}
	
	.btn-remove {
		margin-left: 16rpx;
		width: 48rpx;
		height: 48rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background-color: #f5f5f5;
		border-radius: 50%;
	}
	
	/* 空状*/
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 200rpx 0;
	}
	
	.empty-text {
		font-size: 32rpx;
		font-weight: 600;
		color: #707973;
		margin-top: 30rpx;
	}
	
	.empty-hint {
		font-size: 24rpx;
		color: #999;
		margin-top: 16rpx;
		text-align: center;
		padding: 0 60rpx;
	}
</style>