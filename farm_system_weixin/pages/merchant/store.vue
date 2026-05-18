<template>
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

		<!-- 正常内容 -->
		<template v-else>
		<!-- 顶部导航栏 -->
		<view class="top-navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
			<view class="nav-btn" @click="goBack">
				<uni-icons type="left" size="20" color="#0f5238"></uni-icons>
			</view>
			<view class="search-wrapper">
				<uni-icons type="search" size="16" color="#707973"></uni-icons>
				<input 
					class="search-input" 
					placeholder="搜索店内新鲜果蔬..."
					type="text"
					v-model="searchKeyword"
					@confirm="handleSearch"
				/>
			</view>
			<view class="nav-btn" @click="showMoreMenu">
				<uni-icons type="more-filled" size="20" color="#0f5238"></uni-icons>
			</view>
		</view>

		<scroll-view 
			class="main-content" 
			scroll-y="true" 
			@scrolltolower="loadMore"
			:style="{ paddingTop: (statusBarHeight + 44) + 'px' }"
		>
			<!-- 背景图区域 -->
			<view class="hero-header">
				<image 
					class="hero-bg" 
					mode="aspectFill"
					:src="getBgImage(merchantInfo.bgImage)"
				></image>
				<view class="hero-overlay"></view>
			</view>

			<!-- 商家信息卡片 -->
			<view class="store-info-wrapper">
				<view class="store-info-card">
					<view class="store-info-row">
						<image 
							class="store-logo" 
							mode="aspectFill"
							:src="getShopLogo(merchantInfo.logo)"
						></image>
						<view class="store-details">
							<view class="store-name-row">
								<text class="store-name">{{ merchantInfo.shopName || '店铺名称' }}</text>
								<text class="store-badge">旗舰店</text>
							</view>
							<view class="store-stats">
								<view class="stat-item">
									<uni-icons type="star-filled" size="14" color="#e9c46a"></uni-icons>
									<text class="stat-value">{{ merchantInfo.rating || '5.0' }}</text>
									<text class="stat-label">评分</text>
								</view>
								<view class="stat-divider"></view>
								<view class="stat-item">
									<text class="stat-value">{{ formatFans(merchantInfo.fansCount) }}</text>
									<text class="stat-label">粉丝</text>
								</view>
							</view>
						</view>
					</view>
					<view class="action-buttons">
						<button class="follow-btn" :class="{ followed: isFollowed }" @click="toggleFollow">
							<uni-icons :type="isFollowed ? 'heart-filled' : 'heart'" size="16" color="#fff"></uni-icons>
							{{ isFollowed ? '已关注' : '关注店铺' }}
						</button>
						<button class="share-btn" @click="shareStore">
							<uni-icons type="redo" size="18" color="#404943"></uni-icons>
						</button>
					</view>
				</view>
			</view>

			<!-- 信任标识 -->
			<view class="trust-signals">
				<view class="trust-item">
					<uni-icons type="checkbox" size="16" color="#0f5238"></uni-icons>
					<text>{{ formatSales(merchantInfo.totalSales) }}+ 回头客推荐</text>
				</view>
				<view class="trust-item">
					<uni-icons type="loop" size="16" color="#0f5238"></uni-icons>
					<text>7天无理由退换</text>
				</view>
			</view>

			<!-- Tab切换 -->
			<view class="tabs-container">
				<view 
					class="tab-btn" 
					:class="{ active: activeTab === 'goods' }"
					@click="switchTab('goods')"
				>
					<text>宝贝</text>
				</view>
				<view 
					class="tab-btn" 
					:class="{ active: activeTab === 'category' }"
					@click="switchTab('category')"
				>
					<text>分类</text>
				</view>
			</view>

			<!-- 排序栏 -->
			<view class="sorting-bar" v-if="activeTab === 'goods'">
				<view class="sorting-options">
					<view 
						class="sort-btn" 
						:class="{ active: sortBy === 'default' }"
						@click="changeSort('default')"
					>
						<text>综合</text>
						<view class="sort-btn-underline"></view>
					</view>
					<view 
						class="sort-btn" 
						:class="{ active: sortBy === 'sales' }"
						@click="changeSort('sales')"
					>
						<text>销量</text>
						<view class="sort-btn-underline"></view>
					</view>
					<view 
						class="sort-btn" 
						:class="{ active: sortBy === 'newest' }"
						@click="changeSort('newest')"
					>
						<text>新品</text>
						<view class="sort-btn-underline"></view>
					</view>
					<view 
						class="sort-btn price-btn" 
						:class="{ active: sortBy === 'priceAsc' || sortBy === 'priceDesc' }"
						@click="togglePriceSort"
					>
						<text>价格</text>
						<uni-icons 
							:type="sortBy === 'priceAsc' ? 'up' : (sortBy === 'priceDesc' ? 'down' : 'bottom')" 
							size="12" 
							color="#404943"
						></uni-icons>
						<view class="sort-btn-underline"></view>
					</view>
				</view>
				<view class="view-toggle" :class="{ 'active': viewMode === 'grid' }" @click="toggleViewMode">
					<view class="grid-icon">
						<view class="grid-dot"></view>
						<view class="grid-dot"></view>
						<view class="grid-dot"></view>
						<view class="grid-dot"></view>
					</view>
				</view>
			</view>

			<!-- 分类左右布局 -->
			<view class="category-layout" v-if="activeTab === 'category'">
				<scroll-view class="category-sidebar" scroll-y="true">
					<view 
						class="sidebar-item" 
						:class="{ active: selectedCategoryId === null }"
						@click="selectCategoryInStore(null)"
					>
						<text class="sidebar-name">全部</text>
					</view>
					<view 
						class="sidebar-item" 
						:class="{ active: selectedCategoryId === cat.id }"
						v-for="(cat, index) in categories" 
						:key="index"
						@click="selectCategoryInStore(cat.id)"
					>
						<text class="sidebar-name">{{ cat.name }}</text>
					</view>
				</scroll-view>
				<scroll-view 
					class="category-content" 
					scroll-y="true" 
					@scrolltolower="loadCategoryMore"
				>
					<view class="category-products-grid">
						<view 
							class="product-card" 
							v-for="product in categoryProducts" 
							:key="product.id"
							@click="goToProductDetail(product.id)"
						>
							<view class="product-img-wrapper">
								<image 
									class="product-img" 
									mode="aspectFill"
									:src="getImageUrl(product.img)"
								></image>
								<view class="product-badge hot" v-if="product.sold > 100">热销推荐</view>
							</view>
							<view class="product-info">
								<text class="product-title">{{ product.name }}</text>
								<text class="product-desc" v-if="product.descr || product.specials">{{ product.descr || product.specials }}</text>
								<view class="product-price-row">
									<text class="price-currency">¥</text>
									<text class="price-value">{{ product.price }}</text>
								</view>
								<view class="product-footer">
									<text class="sales-count">已售 {{ formatSold(product.sold) }}+</text>
									<button class="cart-btn" @click.stop="addToCart(product)">
										<uni-icons type="cart" size="16" color="#fff"></uni-icons>
									</button>
								</view>
							</view>
						</view>
					</view>

					<view class="loading-hint" v-if="categoryLoading && categoryProducts.length > 0">
						<view class="loading-spinner-small"></view>
						<text>加载中...</text>
					</view>

					<view class="no-more-hint" v-if="!categoryLoading && !categoryHasMore && categoryProducts.length > 0">
						<view class="no-more-line"></view>
						<text>没有更多了</text>
						<view class="no-more-line"></view>
					</view>

					<view class="empty-state" v-if="!categoryLoading && categoryProducts.length === 0">
						<uni-icons type="shop" size="80" color="#c7c7c7"></uni-icons>
						<text class="empty-text">该分类暂无商品</text>
					</view>
				</scroll-view>
			</view>

			<!-- 商品网格/列表 -->
			<view 
				class="product-container" 
				:class="{ 'grid-mode': viewMode === 'grid', 'list-mode': viewMode === 'list' }"
				v-if="activeTab === 'goods'"
			>
				<view 
					class="product-card" 
					v-for="product in products" 
					:key="product.id"
					@click="goToProductDetail(product.id)"
				>
					<view class="product-img-wrapper">
						<image 
							class="product-img" 
							mode="aspectFill"
							:src="getImageUrl(product.img)"
						></image>
						<view class="product-badge hot" v-if="product.sold > 100">热销推荐</view>
					</view>
					<view class="product-info">
						<text class="product-title">{{ product.name }}</text>
						<text class="product-desc" v-if="product.descr || product.specials">{{ product.descr || product.specials }}</text>
						<view class="product-price-row">
							<text class="price-currency">¥</text>
							<text class="price-value">{{ product.price }}</text>
						</view>
						<view class="product-footer">
							<text class="sales-count">已售 {{ formatSold(product.sold) }}+</text>
							<button class="cart-btn" @click.stop="addToCart(product)">
								<uni-icons type="cart" size="16" color="#fff"></uni-icons>
							</button>
						</view>
					</view>
				</view>
			</view>

			<!-- 加载状态 -->
			<view class="loading-hint" v-if="loading && products.length > 0">
				<view class="loading-spinner-small"></view>
				<text>加载中...</text>
			</view>

			<!-- 没有更多 -->
			<view class="no-more-hint" v-if="!loading && !hasMore && products.length > 0">
				<view class="no-more-line"></view>
				<text>没有更多了</text>
				<view class="no-more-line"></view>
			</view>

			<!-- 空状态 -->
			<view class="empty-state" v-if="!loading && products.length === 0 && activeTab === 'goods'">
				<uni-icons type="shop" size="80" color="#c7c7c7"></uni-icons>
				<text class="empty-text">暂无商品</text>
			</view>

			<view class="bottom-placeholder"></view>
		</scroll-view>
		</template>
	</view>
</template>

<script>
	import BASE_URL from '../../utils/config.js'
	import { getImageUrl, getShopLogo } from '../../utils/image.js'
	export default {
		data() {
			return {
				statusBarHeight: 20,
				merchantId: null,
				merchantInfo: {},
				shopDisabled: false,
				products: [],
				categories: [],
				activeTab: 'goods',
				sortBy: 'default',
				viewMode: 'grid',
				searchKeyword: '',
				pageNum: 1,
				pageSize: 10,
				hasMore: true,
				loading: false,
				isFollowed: false,
				selectedCategoryId: null,
				categoryProducts: [],
				categoryPageNum: 1,
				categoryHasMore: true,
				categoryLoading: false
			}
		},
		onLoad(options) {
			const systemInfo = uni.getSystemInfoSync()
			this.statusBarHeight = systemInfo.statusBarHeight || 20
			this.merchantId = options.merchantId
			if (this.merchantId) {
				this.loadMerchantInfo()
				this.loadCategories()
				this.loadProducts()
				this.checkFollowStatus()
			}
		},
		onPullDownRefresh() {
			this.resetData()
			this.loadMerchantInfo()
			this.loadCategories()
			this.loadProducts()
			this.checkFollowStatus()
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 500)
		},
		methods: {
			goHome() {
				uni.switchTab({
					url: '/pages/index/index'
				})
			},

			goBack() {
				uni.navigateBack()
			},

			showMoreMenu() {
				uni.showActionSheet({
					itemList: ['分享店铺', '举报店铺'],
					success: (res) => {
						if (res.tapIndex === 0) {
							this.shareStore()
						}
					}
				})
			},

			async loadMerchantInfo() {
				try {
					const res = await this.$request.get(`/merchant/info/${this.merchantId}`)
					if (res && res.code === '403') {
						this.shopDisabled = true
						return
					}
					if (res && res.code === '200') {
						this.merchantInfo = res.data || {}
						uni.setNavigationBarTitle({
							title: this.merchantInfo.shopName || '店铺详情'
						})
					}
				} catch (error) {
					console.error('加载商家信息失败:', error)
				}
			},

			async loadCategories() {
				try {
					const res = await this.$request.get(`/merchant/categories/${this.merchantId}`)
					if (res && res.code === '200') {
						this.categories = res.data || []
					}
				} catch (error) {
					console.error('加载分类失败:', error)
				}
			},

			async loadProducts() {
				if (this.loading) return
				this.loading = true
				
				try {
					const params = {
						pageNum: this.pageNum,
						pageSize: this.pageSize
					}

					if (this.searchKeyword && this.searchKeyword.trim()) {
						params.name = this.searchKeyword.trim()
					}

					if (this.sortBy !== 'default') {
						params.sortBy = this.sortBy
					}

					const res = await this.$request.get(`/goods/byMerchant/${this.merchantId}`, params)
					
					if (res && res.code === '200') {
						const pageData = res.data
						const list = pageData.records || pageData.list || pageData || []
						
						if (this.pageNum === 1) {
							this.products = list
						} else {
							this.products = [...this.products, ...list]
						}
						
						this.hasMore = list.length >= this.pageSize
					}
				} catch (error) {
					console.error('加载商品失败:', error)
				} finally {
					this.loading = false
				}
			},

			loadMore() {
				if (this.hasMore && !this.loading) {
					this.pageNum++
					this.loadProducts()
				}
			},

			resetData() {
				this.pageNum = 1
				this.products = []
				this.hasMore = true
			},

			switchTab(tab) {
				this.activeTab = tab
				if (tab === 'category' && this.categoryProducts.length === 0) {
					this.loadCategoryProducts()
				}
			},

			changeSort(sort) {
				this.sortBy = sort
				this.resetData()
				this.loadProducts()
			},

			togglePriceSort() {
				if (this.sortBy === 'priceAsc') {
					this.sortBy = 'priceDesc'
				} else {
					this.sortBy = 'priceAsc'
				}
				this.resetData()
				this.loadProducts()
			},

			toggleViewMode() {
				this.viewMode = this.viewMode === 'grid' ? 'list' : 'grid'
			},

			handleSearch() {
				this.resetData()
				this.loadProducts()
			},

			selectCategory(categoryId, categoryName) {
				uni.navigateTo({
					url: `/pages/goods/list?merchantId=${this.merchantId}&category=${categoryId}&name=${encodeURIComponent(categoryName)}`
				})
			},

			selectCategoryInStore(categoryId) {
				if (this.selectedCategoryId === categoryId) return
				this.selectedCategoryId = categoryId
				this.categoryPageNum = 1
				this.categoryProducts = []
				this.categoryHasMore = true
				this.loadCategoryProducts()
			},

			async loadCategoryProducts() {
				if (this.categoryLoading) return
				this.categoryLoading = true

				try {
					const params = {
						pageNum: this.categoryPageNum,
						pageSize: this.pageSize
					}

					if (this.selectedCategoryId) {
						params.categoryId = this.selectedCategoryId
					}

					const res = await this.$request.get(`/goods/byMerchant/${this.merchantId}`, params)

					if (res && res.code === '200') {
						const pageData = res.data
						const list = pageData.records || pageData.list || pageData || []

						if (this.categoryPageNum === 1) {
							this.categoryProducts = list
						} else {
							this.categoryProducts = [...this.categoryProducts, ...list]
						}

						this.categoryHasMore = list.length >= this.pageSize
					}
				} catch (error) {
					console.error('加载分类商品失败:', error)
				} finally {
					this.categoryLoading = false
				}
			},

			loadCategoryMore() {
				if (this.categoryHasMore && !this.categoryLoading) {
					this.categoryPageNum++
					this.loadCategoryProducts()
				}
			},

			goToProductDetail(goodsId) {
				uni.navigateTo({
					url: `/pages/product/detail?id=${goodsId}`
				})
			},

			addToCart(product) {
				const user = uni.getStorageSync('user') || {}
				if (!user.id) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					return
				}

				const cartData = {
					userId: user.id,
					goodsId: product.id,
					num: 1,
					price: product.price,
					total: product.price,
					selected: false
				}

				this.$request.post('/cart/add', cartData).then(res => {
					if (res && res.code === '200') {
						uni.showToast({ title: '已加入购物车', icon: 'success' })
					} else {
						uni.showToast({ title: res.msg || '添加失败', icon: 'none' })
					}
				}).catch(err => {
					console.error('添加购物车失败:', err)
					uni.showToast({ title: '添加失败', icon: 'none' })
				})
			},

			async toggleFollow() {
				const token = uni.getStorageSync('token')
				if (!token) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					return
				}

				try {
					if (this.isFollowed) {
						await this.$request.delete('/merchant/favorite/remove', {
							merchantId: this.merchantId
						})
						this.isFollowed = false
						uni.showToast({ title: '已取消关注', icon: 'success' })
					} else {
						await this.$request.post('/merchant/favorite/add', {
							merchantId: this.merchantId,
							shopName: this.merchantInfo.shopName || '',
							logo: this.merchantInfo.logo || ''
						})
						this.isFollowed = true
						uni.showToast({ title: '关注成功', icon: 'success' })
					}
				} catch (error) {
					console.error('操作失败:', error)
					uni.showToast({ title: '操作失败', icon: 'none' })
				}
			},

			async checkFollowStatus() {
				const token = uni.getStorageSync('token')
				if (!token || !this.merchantId) return

				try {
					const res = await this.$request.get('/merchant/favorite/check', {
						merchantId: this.merchantId
					})
					if (res && res.code === '200') {
						this.isFollowed = res.data === true || res.data === 1
					}
				} catch (error) {
					console.error('检查关注状态失败:', error)
				}
			},

			shareStore() {
				uni.showModal({
					title: '分享店铺',
					content: `分享「${this.merchantInfo.shopName || '这家店铺'}」给好友`,
					confirmText: '复制链接',
					success: (res) => {
						if (res.confirm) {
							uni.setClipboardData({
								data: `快来逛逛${this.merchantInfo.shopName || '这家店铺'}吧！`,
								success: () => {
									uni.showToast({ title: '链接已复制', icon: 'success' })
								}
							})
						}
					}
				})
			},

			getImageUrl,
			getShopLogo,

			getBgImage(bgImage) {
				if (!bgImage) return '/static/images/banner1.png'
				if (bgImage.startsWith('http')) return bgImage
				return `${BASE_URL}/api/files/preview/${bgImage}`
			},

			formatFans(count) {
				if (!count) return '0'
				if (count >= 10000) {
					return (count / 10000).toFixed(1) + 'w'
				}
				return count.toString()
			},

			formatSales(sales) {
				if (!sales) return '0'
				if (sales >= 10000) {
					return Math.floor(sales / 10000) + '0w'
				}
				if (sales >= 1000) {
					return Math.floor(sales / 1000) + '000'
				}
				return sales.toString()
			},

			formatSold(sold) {
				if (!sold) return '0'
				if (sold >= 10000) {
					return (sold / 10000).toFixed(1) + 'w'
				}
				return sold.toString()
			}
		}
	}
</script>

<style scoped>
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
}

/* 顶部导航栏 */
.top-navbar {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	z-index: 100;
	background-color: rgba(255, 255, 255, 0.95);
	backdrop-filter: blur(12px);
	padding: 10rpx 24rpx;
	display: flex;
	align-items: center;
	gap: 20rpx;
	border-bottom: 1rpx solid #e8e8e3;
}

.nav-btn {
	width: 72rpx;
	height: 72rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
}

.search-wrapper {
	flex: 1;
	position: relative;
	display: flex;
	align-items: center;
	background-color: #f0f0eb;
	border-radius: 40rpx;
	padding: 16rpx 28rpx;
	gap: 12rpx;
}

.search-input {
	flex: 1;
	font-size: 26rpx;
	color: #1a1c19;
}

/* 主内容区 */
.main-content {
	height: 100vh;
}

/* 背景图区域 */
.hero-header {
	position: relative;
	height: 400rpx;
	width: 100%;
	overflow: hidden;
}

.hero-bg {
	width: 100%;
	height: 100%;
}

.hero-overlay {
	position: absolute;
	inset: 0;
	background: linear-gradient(to top, #fafaf5, rgba(250, 250, 245, 0.3), transparent);
}

/* 商家信息卡片 */
.store-info-wrapper {
	padding: 0 30rpx;
	margin-top: -120rpx;
	position: relative;
	z-index: 10;
}

.store-info-card {
	background-color: #ffffff;
	border-radius: 24rpx;
	padding: 32rpx;
	box-shadow: 0 20rpx 40rpx rgba(15, 82, 56, 0.08);
	border: 1rpx solid #e8e8e3;
	display: flex;
	flex-direction: column;
	gap: 28rpx;
}

.store-info-row {
	display: flex;
	align-items: flex-start;
	gap: 24rpx;
}

.store-logo {
	width: 140rpx;
	height: 140rpx;
	border-radius: 24rpx;
	background-color: #0f5238;
	flex-shrink: 0;
	box-shadow: 0 12rpx 24rpx rgba(15, 82, 56, 0.2);
}

.store-details {
	flex: 1;
	padding-top: 8rpx;
}

.store-name-row {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 12rpx;
	margin-bottom: 12rpx;
}

.store-name {
	font-size: 34rpx;
	font-weight: 800;
	color: #0f5238;
	letter-spacing: -1rpx;
}

.store-badge {
	background-color: #b1f0ce;
	color: #0e5138;
	font-size: 20rpx;
	font-weight: 700;
	padding: 6rpx 16rpx;
	border-radius: 8rpx;
	text-transform: uppercase;
	letter-spacing: 2rpx;
	border: 1rpx solid rgba(15, 82, 56, 0.1);
}

.store-stats {
	display: flex;
	align-items: center;
	gap: 24rpx;
	font-size: 26rpx;
	color: #404943;
}

.stat-item {
	display: flex;
	align-items: center;
	gap: 6rpx;
}

.stat-value {
	font-weight: 700;
	color: #1a1c19;
}

.stat-label {
	opacity: 0.6;
	font-size: 22rpx;
}

.stat-divider {
	width: 2rpx;
	height: 28rpx;
	background-color: #bfc9c1;
}

.action-buttons {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.follow-btn {
	flex: 1;
	background-color: #7a5649;
	color: #ffffff;
	padding: 24rpx;
	border-radius: 20rpx;
	font-size: 28rpx;
	font-weight: 700;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 12rpx;
	border: none;
	line-height: 1;
}

.follow-btn.followed {
	background-color: #954b00;
}

.follow-btn::after {
	border: none;
}

.share-btn {
	width: 88rpx;
	height: 88rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border: 2rpx solid #bfc9c1;
	border-radius: 20rpx;
	background: none;
	padding: 0;
	margin: 0;
	line-height: 1;
}

.share-btn::after {
	border: none;
}

/* 信任标识 */
.trust-signals {
	margin-top: 40rpx;
	padding: 0 40rpx;
	display: flex;
	justify-content: space-between;
	align-items: center;
	flex-wrap: wrap;
	gap: 20rpx;
}

.trust-item {
	display: flex;
	align-items: center;
	gap: 10rpx;
	font-size: 24rpx;
	font-weight: 700;
	color: #0f5238;
	letter-spacing: 1rpx;
}

/* Tab切换 */
.tabs-container {
	margin-top: 32rpx;
	padding: 0 30rpx;
	display: flex;
	border-bottom: 2rpx solid #e8e8e3;
}

.tab-btn {
	flex: 1;
	padding: 28rpx 0;
	background: none;
	text-align: center;
}

.tab-btn text {
	font-size: 28rpx;
	font-weight: 500;
	color: #404943;
}

.tab-btn.active text {
	color: #0f5238;
	font-weight: 700;
	border-bottom: 4rpx solid #0f5238;
	padding-bottom: 24rpx;
}

/* 排序栏 */
.sorting-bar {
	margin-top: 32rpx;
	padding: 0 30rpx;
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.sorting-options {
	display: flex;
	gap: 36rpx;
}

.sort-btn {
	background: none;
	padding: 0;
	position: relative;
	margin-right: 8rpx;
}

.sort-btn text {
	font-size: 28rpx;
	font-weight: 500;
	color: #707973;
	transition: all 0.2s ease;
	position: relative;
	display: inline-block;
	padding-bottom: 12rpx;
}

.sort-btn.active text {
	color: #0f5238;
	font-weight: 700;
}

.sort-btn-underline {
	position: absolute;
	bottom: 0rpx;
	left: 50%;
	transform: translateX(-50%);
	width: 0rpx;
	height: 6rpx;
	background-color: #0f5238;
	border-radius: 3rpx;
	transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.sort-btn.active .sort-btn-underline {
	width: 48rpx;
}

.price-btn {
	display: flex;
	align-items: center;
	gap: 4rpx;
}

.view-toggle {
	width: 72rpx;
	height: 72rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 16rpx;
	background-color: #f5f7f6;
	border: 2rpx solid #e8e8e3;
	transition: all 0.2s ease;
}

.view-toggle.active {
	background-color: #e8f5ec;
	border-color: #0f5238;
}

.grid-icon {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 6rpx;
	padding: 8rpx;
}

.grid-dot {
	width: 10rpx;
	height: 10rpx;
	background-color: #404943;
	border-radius: 2rpx;
	transition: background-color 0.2s ease;
}

.view-toggle.active .grid-dot {
	background-color: #0f5238;
}

/* 分类左右布局 */
.category-layout {
	display: flex;
	height: calc(100vh - 200rpx);
}

.category-sidebar {
	width: 180rpx;
	background-color: #f0f0eb;
	flex-shrink: 0;
	height: 100%;
}

.sidebar-item {
	padding: 28rpx 16rpx;
	text-align: center;
	position: relative;
	transition: all 0.2s ease;
}

.sidebar-item::before {
	content: '';
	position: absolute;
	left: 0;
	top: 50%;
	transform: translateY(-50%);
	width: 6rpx;
	height: 0;
	background-color: #0f5238;
	border-radius: 0 3rpx 3rpx 0;
	transition: height 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.sidebar-item.active {
	background-color: #ffffff;
}

.sidebar-item.active::before {
	height: 36rpx;
}

.sidebar-name {
	font-size: 24rpx;
	font-weight: 500;
	color: #707973;
	line-height: 1.4;
}

.sidebar-item.active .sidebar-name {
	color: #0f5238;
	font-weight: 700;
}

.category-content {
	flex: 1;
	height: 100%;
	background-color: #ffffff;
}

.category-products-grid {
	padding: 20rpx;
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 16rpx;
}

/* 商品容器 */
.product-container {
	margin-top: 24rpx;
	padding: 0 24rpx;
	display: grid;
	gap: 20rpx;
}

.product-container.grid-mode {
	grid-template-columns: repeat(2, 1fr);
}

.product-container.list-mode {
	grid-template-columns: 1fr;
}

.product-card {
	background-color: #ffffff;
	border-radius: 20rpx;
	overflow: hidden;
	display: flex;
	flex-direction: column;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.04);
	border: 1rpx solid #e8e8e3;
}

.list-mode .product-card {
	flex-direction: row;
}

.list-mode .product-img-wrapper {
	width: 240rpx;
	flex-shrink: 0;
}

.product-img-wrapper {
	position: relative;
	width: 100%;
	aspect-ratio: 1 / 1;
}

.product-img {
	width: 100%;
	height: 100%;
}

.product-badge {
	position: absolute;
	top: 16rpx;
	left: 16rpx;
	background-color: #0f5238;
	color: #ffffff;
	font-size: 20rpx;
	padding: 6rpx 16rpx;
	font-weight: 700;
	border-radius: 32rpx;
}

.product-info {
	padding: 20rpx;
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 12rpx;
}

.product-brand-tag {
	display: inline-flex;
	align-items: center;
	padding: 4rpx 12rpx;
	background-color: rgba(15, 82, 56, 0.08);
	border-radius: 8rpx;
	margin-bottom: 8rpx;
	gap: 4rpx;
}

.product-brand-name {
	font-size: 20rpx;
	font-weight: 600;
	color: #0f5238;
}

.product-title {
	font-size: 26rpx;
	font-weight: 700;
	line-height: 1.4;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	overflow: hidden;
	color: #1a1c19;
}

.product-desc {
	font-size: 24rpx;
	color: #707973;
	line-height: 1.5;
}

.product-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 8rpx;
}

.tag {
	background-color: rgba(177, 240, 206, 0.5);
	color: #0e5138;
	font-size: 20rpx;
	padding: 6rpx 12rpx;
	border-radius: 8rpx;
	font-weight: 700;
}

.desc-tag {
	background-color: #f0f0eb;
	color: #707973;
	font-size: 20rpx;
	padding: 6rpx 12rpx;
	border-radius: 8rpx;
	font-weight: 500;
	display: -webkit-box;
	-webkit-line-clamp: 1;
	-webkit-box-orient: vertical;
	overflow: hidden;
	max-width: 100%;
}

.product-price-row {
	display: flex;
	align-items: baseline;
	gap: 4rpx;
	color: #0f5238;
	margin-top: auto;
	padding-top: 12rpx;
}

.price-currency {
	font-size: 26rpx;
	font-weight: 700;
}

.price-value {
	font-size: 38rpx;
	font-weight: 800;
	letter-spacing: -1rpx;
}

.product-footer {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-top: 8rpx;
}

.sales-count {
	font-size: 22rpx;
	font-weight: 500;
	color: #404943;
}

.cart-btn {
	width: 80rpx;
	height: 80rpx;
	background-color: #0f5238;
	color: white;
	border: none;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 0;
	margin: 0;
	line-height: 1;
	box-shadow: 0 6rpx 16rpx rgba(15, 82, 56, 0.3);
}

.cart-btn::after {
	border: none;
}

/* 加载提示 */
.loading-hint {
	padding: 40rpx 0;
	display: flex;
	justify-content: center;
	align-items: center;
	gap: 16rpx;
}

.loading-hint text {
	font-size: 24rpx;
	color: #707973;
}

.loading-spinner-small {
	width: 32rpx;
	height: 32rpx;
	border: 3rpx solid #e8efe9;
	border-top: 3rpx solid #0f5238;
	border-radius: 50%;
	animation: spin 1s linear infinite;
}

@keyframes spin {
	to {
		transform: rotate(360deg);
	}
}

.no-more-hint {
	display: flex;
	align-items: center;
	gap: 24rpx;
	width: 80%;
	margin: 40rpx auto;
	padding-bottom: 60rpx;
}

.no-more-line {
	flex: 1;
	height: 1rpx;
	background: linear-gradient(90deg, transparent, #d0d8d2, transparent);
}

.no-more-hint text {
	font-size: 22rpx;
	color: #b0b8b2;
	white-space: nowrap;
}

/* 空状态 */
.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 200rpx 60rpx;
}

.empty-text {
	font-size: 32rpx;
	color: #707973;
	margin-top: 30rpx;
}

.bottom-placeholder {
	height: 60rpx;
}
</style>
