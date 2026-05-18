<template>
	<view class="container">
		<!-- 搜索栏 -->
		<view class="search-bar">
			<view class="search-box">
				<uni-icons type="search" size="16" color="#707973"></uni-icons>
				<input 
					class="search-input" 
					placeholder="搜索农产品"
					v-model="searchKeyword"
					@input="handleSearchInput"
					@confirm="handleSearch"
				/>
				<text class="clear-btn" v-if="searchKeyword" @click="clearSearch">×</text>
			</view>
		</view>

		<!-- 排序栏 -->
		<view class="sort-bar" v-if="!searchKeyword">
			<view 
				class="sort-item" 
				:class="{ active: sortBy === 'default' }"
				@click="changeSort('default')"
			>
				综合排序
			</view>
			<view 
				class="sort-item" 
				:class="{ active: sortBy === 'sales' }"
				@click="changeSort('sales')"
			>
				销量优先
			</view>
			<view 
				class="sort-item" 
				:class="{ active: sortBy && sortBy.startsWith('price') }"
				@click="togglePriceSort"
			>
				<text>价格</text>
				<view class="sort-arrows">
					<uni-icons 
						type="up" 
						size="10" 
						:color="sortBy === 'priceAsc' ? '#0f5238' : '#999'"
					></uni-icons>
					<uni-icons 
						type="down" 
						size="10" 
						:color="sortBy === 'priceDesc' ? '#0f5238' : '#999'"
					></uni-icons>
				</view>
			</view>
			<view 
				class="sort-item" 
				:class="{ active: sortBy === 'newest' }"
				@click="changeSort('newest')"
			>
				最新上架
			</view>
		</view>
		
		<!-- 商品列表 -->
		<view class="product-list" v-if="products.length > 0">
			<view 
				class="product-card" 
				v-for="product in products" 
				:key="product.id"
			>
				<view class="product-image-wrapper" @click="viewProductDetail(product.id)">
					<image 
							:src="getImageUrl(product.img)" 
							mode="aspectFill"
							class="product-img"
						></image>
					<view class="product-tag" v-if="product.tag">{{ product.tag }}</view>
				</view>
				
				<view class="product-info">
					<view class="product-source">
						<uni-icons type="shop" size="12" color="#0f5238"></uni-icons>
						<text>{{ product.shopName || '绿谷农场直供' }}</text>
					</view>
					
					<view class="product-header">
						<text class="product-name">{{ product.name }}</text>
					</view>
					
					<text class="product-desc">{{ product.descr || '新鲜优质农产品' }}</text>
					
					<view class="product-bottom">
						<view class="price-section">
							<text class="price-symbol">¥</text>
							<text class="product-price">{{ product.price }}</text>
							<text class="price-unit">/ {{ product.unit || '件' }}</text>
						</view>
					</view>
					
					<view class="action-buttons">
						<button class="btn-cart" @click="addToCart(product)">加入菜篮</button>
						<button class="btn-buy" @click="buyNow(product)">立即购买</button>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 空状态 -->
		<view class="empty-state" v-else>
			<uni-icons type="shop" size="60" color="#c7c7c7"></uni-icons>
			<text class="empty-text">暂无商品</text>
		</view>
		
		<!-- 底部占位 -->
		<view class="bottom-placeholder"></view>
	</view>
</template>

<script>
import BASE_URL from '../../utils/config.js'
import { getImageUrl } from '../../utils/image.js'

	export default {
		data() {
			return {
				pageTitle: '商品列表',
				categoryId: null,
				categoryName: '',
				keyword: '',
				type: '',
				products: [],
				showSearch: false,
				searchKeyword: '',
				sortBy: 'default',
				searchTimer: null,
				loading: false,
				requestId: 0
			}
		},
		onLoad(options) {
			console.log('接收到的参数:', options)
			
			const categoryParam = options.category || options.categoryId
			this.categoryId = categoryParam ? parseInt(categoryParam) : null
			
			this.categoryName = options.name ? decodeURIComponent(options.name) : (options.categoryName ? decodeURIComponent(options.categoryName) : '')
			this.keyword = options.keyword ? decodeURIComponent(options.keyword) : ''
			this.searchKeyword = this.keyword
			this.type = options.type || ''
			
			console.log('解析后的参数:', {
				categoryId: this.categoryId,
				categoryName: this.categoryName,
				keyword: this.keyword,
				type: this.type
			})
			
			if (this.categoryName) {
				this.pageTitle = this.categoryName
				uni.setNavigationBarTitle({
					title: this.categoryName
				})
			} else if (this.keyword) {
				this.pageTitle = '搜索结果'
				uni.setNavigationBarTitle({
					title: '搜索结果'
				})
			} else if (this.type === 'new') {
				this.pageTitle = '新品上架'
				uni.setNavigationBarTitle({
					title: '新品上架'
				})
			}
			
			this.loadProducts()
		},
		onPullDownRefresh() {
			this.loadProducts().finally(() => {
				uni.stopPullDownRefresh()
			})
		},
		onUnload() {
			// 修复内存泄漏：清理定时器
			if (this.searchTimer) {
				clearTimeout(this.searchTimer)
				this.searchTimer = null
			}
			// 重置loading状态
			this.loading = false
			// 增加requestId使所有进行中的请求失效
			this.requestId++
		},
		methods: {
			async loadProducts() {
				// 防止重复请求
				if (this.loading) {
					console.log('请求进行中，跳过重复请求')
					return
				}
				
				// 生成请求ID，用于识别最新的请求
				const currentRequestId = ++this.requestId
				
				this.loading = true
				
				try {
					uni.showLoading({
						title: '加载中...'
					})
					
					const params = {
					pageNum: 1,
					pageSize: 100
				}
				
				console.log('当前状态:', {
					searchKeyword: this.searchKeyword,
					categoryId: this.categoryId,
					sortBy: this.sortBy
				})
				
				if (this.searchKeyword && this.searchKeyword.trim()) {
					params.name = this.searchKeyword.trim()
					console.log('使用搜索关键词:', params.name)
				} else if (this.categoryId) {
					params.categoryId = this.categoryId
					console.log('使用分类ID:', params.categoryId)
				}
					
					if (this.sortBy !== 'default') {
						params.sortBy = this.sortBy
					}
					
					console.log('请求参数:', params, '请求ID:', currentRequestId)
					
					const res = await this.$request.get('/goods/list', params)
					
					// 检查是否是最新的请求
					if (currentRequestId !== this.requestId) {
						console.log('忽略过期的请求响应，当前ID:', this.requestId, '响应ID:', currentRequestId)
						return
					}
					
					uni.hideLoading()
					
					if (res && res.code === '200') {
						let products = res.data?.list || res.data || []

						if (this.type === 'new') {
							products = products.slice(0, 20)
						}

						this.products = products.map((item, index) => ({
							...item,
							tag: this.getTag(index)
						}))

						console.log('加载商品成功:', this.products.length, '个')
					} else {
						console.error('API返回错误:', res)
						this.products = []
					}
				} catch (error) {
					// 检查是否是最新的请求
					if (currentRequestId !== this.requestId) {
						console.log('忽略过期请求的错误')
						return
					}
					
					uni.hideLoading()
					console.error('加载商品失败:', error)
					uni.showToast({
						title: '加载失败',
						icon: 'none'
					})
					this.products = []
				} finally {
					// 只有最新的请求才更新loading状态
					if (currentRequestId === this.requestId) {
						this.loading = false
					}
				}
			},
			
			getTag(index) {
				const tags = ['今日抢鲜', '热销', '特惠', '新品', '推荐']
				return index < 5 ? tags[index % tags.length] : ''
			},
			
			handleSearchInput() {
				if (this.searchTimer) {
					clearTimeout(this.searchTimer)
					this.searchTimer = null
				}
				
				// 保存当前的搜索关键词
				const keywordToSearch = this.searchKeyword
				
				this.searchTimer = setTimeout(() => {
					// 检查搜索关键词是否发生变化
					if (this.searchKeyword === keywordToSearch) {
						this.handleSearch()
					}
					this.searchTimer = null
				}, 500)
			},
			
			handleSearch() {
				if (this.searchTimer) {
					clearTimeout(this.searchTimer)
					this.searchTimer = null
				}
				
				console.log('执行搜索:', this.searchKeyword)
				this.loadProducts()
			},
			
			clearSearch() {
				this.searchKeyword = ''
				// 修复: 不清空categoryId，保留分类筛选
				this.loadProducts()
			},
			
			changeSort(sortType) {
				console.log('切换排序:', sortType)
				this.sortBy = sortType
				this.loadProducts()
			},
			
			togglePriceSort() {
				if (this.sortBy === 'priceAsc') {
					this.changeSort('priceDesc')
				} else {
					this.changeSort('priceAsc')
				}
			},
			
			goBack() {
				uni.navigateBack()
			},
			
			viewProductDetail(productId) {
				if (!productId) {
					uni.showToast({
						title: '商品ID错误',
						icon: 'none'
					})
					return
				}
				
				uni.navigateTo({
					url: `/pages/product/detail?id=${productId}`
				})
			},
			
			addToCart(product) {
				const user = uni.getStorageSync('user')
				if (!user || !user.id) {
					uni.showToast({
						title: '请先登录',
						icon: 'none'
					})
					return
				}
				
				if (!product || !product.id) {
					uni.showToast({
						title: '商品信息错误',
						icon: 'none'
					})
					return
				}
				
				this.$request.post('/cart/add', {
					userId: user.id,
					goodsId: product.id,
					num: 1
				}).then(res => {
					if (res.code === '200') {
						uni.showToast({
							title: '已加入菜篮',
							icon: 'success'
						})
					} else {
						uni.showToast({
							title: res.msg || '添加失败',
							icon: 'none'
						})
					}
				}).catch(err => {
					uni.showToast({
						title: '添加失败',
						icon: 'none'
					})
				})
			},
			
			buyNow(product) {
				const user = uni.getStorageSync('user')
				if (!user || !user.id) {
					uni.showToast({
						title: '请先登录',
						icon: 'none'
					})
					return
				}
				
				if (!product || !product.id) {
					uni.showToast({
						title: '商品信息错误',
						icon: 'none'
					})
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
				
				const jsonData = encodeURIComponent(JSON.stringify([orderData]))
				
				if (jsonData.length > 500) {
					uni.navigateTo({
						url: `/pages/settle/settle?goodsId=${product.id}&quantity=1`
					})
				} else {
					uni.navigateTo({
						url: `/pages/settle/settle?goods=${jsonData}`
					})
				}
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
	
	/* 搜索栏 */
	.search-bar {
		background-color: #ffffff;
		padding: 20rpx 30rpx;
		border-bottom: 1rpx solid rgba(112, 121, 115, 0.1);
		position: sticky;
		top: 0;
		z-index: 10;
	}
	
	.search-box {
		flex: 1;
		display: flex;
		align-items: center;
		background-color: #f5f5f5;
		border-radius: 40rpx;
		padding: 16rpx 30rpx;
	}
	
	.search-input {
		flex: 1;
		margin-left: 16rpx;
		font-size: 28rpx;
		color: #1a1c19;
	}
	
	.clear-btn {
		font-size: 32rpx;
		color: #999;
		margin-left: 16rpx;
		cursor: pointer;
	}
	
	.cancel-btn {
		font-size: 28rpx;
		color: #0f5238;
		margin-left: 20rpx;
		font-weight: 500;
	}
	
	/* 排序栏 */
	.sort-bar {
		display: flex;
		align-items: center;
		background-color: #ffffff;
		padding: 20rpx 30rpx;
		border-bottom: 1rpx solid rgba(112, 121, 115, 0.1);
		gap: 20rpx;
	}
	
	.sort-item {
		display: flex;
		align-items: center;
		font-size: 26rpx;
		color: #707973;
		padding: 10rpx 16rpx;
		border-radius: 8rpx;
		transition: all 0.3s;
	}
	
	.sort-item.active {
		color: #0f5238;
		font-weight: 600;
		background-color: rgba(15, 82, 56, 0.08);
	}
	
	.sort-arrows {
		display: flex;
		flex-direction: column;
		margin-left: 4rpx;
		line-height: 1;
		gap: 0rpx;
	}
	
	/* 商品列表 */
	.product-list {
		padding: 20rpx 30rpx;
	}
	
	.product-card {
		background-color: #ffffff;
		border-radius: 24rpx;
		overflow: hidden;
		margin-bottom: 30rpx;
		box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
	}
	
	.product-image-wrapper {
		position: relative;
		width: 100%;
		height: 400rpx;
	}
	
	.product-img {
		width: 100%;
		height: 100%;
		object-fit: cover;
	}
	
	.product-tag {
		position: absolute;
		top: 20rpx;
		right: 20rpx;
		background: linear-gradient(135deg, #e07a5f, #d6684e);
		color: #ffffff;
		font-size: 22rpx;
		font-weight: 600;
		padding: 8rpx 16rpx;
		border-radius: 8rpx;
	}
	
	.product-info {
		padding: 24rpx;
	}
	
	.product-source {
		display: flex;
		align-items: center;
		margin-bottom: 12rpx;
	}
	
	.product-source text {
		font-size: 24rpx;
		color: #0f5238;
		margin-left: 8rpx;
		font-weight: 500;
	}
	
	.product-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 12rpx;
	}
	
	.product-name {
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1c19;
		flex: 1;
	}
	
	.product-rating {
		display: flex;
		align-items: center;
		background-color: rgba(233, 196, 106, 0.15);
		padding: 6rpx 12rpx;
		border-radius: 8rpx;
	}
	
	.product-rating text {
		font-size: 22rpx;
		color: #e9c46a;
		font-weight: 600;
		margin-left: 6rpx;
	}
	
	.product-desc {
		display: block;
		font-size: 26rpx;
		color: #707973;
		margin-bottom: 20rpx;
		line-height: 1.5;
	}
	
	.product-bottom {
		display: flex;
		align-items: baseline;
		margin-bottom: 20rpx;
	}
	
	.price-section {
		display: flex;
		align-items: baseline;
	}
	
	.price-symbol {
		font-size: 28rpx;
		font-weight: 700;
		color: #0f5238;
	}
	
	.product-price {
		font-size: 44rpx;
		font-weight: 700;
		color: #0f5238;
	}
	
	.price-unit {
		font-size: 24rpx;
		color: #707973;
		margin-left: 8rpx;
	}
	
	.action-buttons {
		display: flex;
		gap: 20rpx;
	}
	
	.btn-cart {
		flex: 1;
		background-color: #fdcdbc;
		color: #7a5649;
		font-size: 28rpx;
		font-weight: 600;
		padding: 24rpx 0;
		border-radius: 16rpx;
		border: none;
	}
	
	.btn-buy {
		flex: 1;
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		color: #ffffff;
		font-size: 28rpx;
		font-weight: 600;
		padding: 24rpx 0;
		border-radius: 16rpx;
		border: none;
	}
	
	/* 空状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 200rpx 0;
	}
	
	.empty-text {
		font-size: 28rpx;
		color: #707973;
		margin-top: 20rpx;
	}
	
	.bottom-placeholder {
		height: 40rpx;
	}
</style>
