<template>
	<view class="container">
		<!-- 搜索栏 -->
		<view class="search-bar">
			<view class="search-box">
				<uni-icons type="search" size="16" color="#707973"></uni-icons>
				<input
					class="search-input"
					placeholder="搜索店铺..."
					v-model="searchKeyword"
					@input="onSearchInput"
					confirm-type="search"
					@confirm="onSearch"
				/>
				<view class="search-clear" v-if="searchKeyword" @click="clearSearch">
					<uni-icons type="clear" size="16" color="#999"></uni-icons>
				</view>
			</view>
			<text class="search-hint" v-if="searchKeyword.trim()">找到 {{ filteredShops.length }} 个店铺</text>
		</view>

		<!-- 关注的店铺列表 -->
		<view class="shop-list" v-if="filteredShops.length > 0">
			<view 
				class="shop-card" 
				v-for="shop in filteredShops" 
				:key="shop.merchantId"
			>
				<view class="shop-main" @click="goToStore(shop.merchantId)">
					<view class="shop-logo-wrap">
						<image
							v-if="shop.logo && !shop.logoError"
							:src="getLogoUrl(shop.logo)"
							mode="aspectFill"
							class="shop-logo"
							@error="onLogoError(shop)"
						></image>
						<view v-else class="shop-logo-default">
							<uni-icons type="shop-filled" size="32" color="#0f5238"></uni-icons>
						</view>
					</view>
					<view class="shop-info">
						<text class="shop-name">{{ shop.shopName || '未命名店铺' }}</text>
						<text class="shop-desc">{{ shop.description || '暂无简介' }}</text>
						<view class="shop-meta">
							<text class="meta-tag">店铺等级: Lv{{ shop.level || 1 }}</text>
							<text class="meta-divider">|</text>
							<text class="meta-tag">关注时间: {{ formatTime(shop.createTime) }}</text>
						</view>
					</view>
				</view>
				<view class="shop-actions">
					<button 
						class="action-btn unfollow-btn" 
						v-if="!shop.unfollowing"
						@click.stop="unfollowShop(shop)"
					>
						<uni-icons type="heart-filled" size="14" color="#e07a5f"></uni-icons>
						<text>取消关注</text>
					</button>
					<button 
						class="action-btn visit-btn" 
						@click.stop="goToStore(shop.merchantId)"
					>
						<uni-icons type="shop" size="14" color="#0f5238"></uni-icons>
						<text>进店逛逛</text>
					</button>
				</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view class="empty-state" v-else-if="shops.length === 0 && !loading">
			<uni-icons type="heart" size="80" color="#e0e0e0"></uni-icons>
			<text class="empty-text">还没有关注任何店铺</text>
			<text class="empty-hint">去发现喜欢的店铺，关注后在这里查看</text>
		</view>

		<!-- 搜索无结果 -->
		<view class="empty-state" v-else-if="!loading">
			<uni-icons type="search" size="80" color="#e0e0e0"></uni-icons>
			<text class="empty-text">未找到相关店铺</text>
			<text class="empty-hint">换个关键词试试吧</text>
		</view>

		<!-- 加载中 -->
		<view class="loading-state" v-if="loading && shops.length === 0">
			<view class="loading-spinner"></view>
			<text>加载中...</text>
		</view>
	</view>
</template>

<script>
import BASE_URL from '../../utils/config.js'
export default {
	data() {
		return {
				shops: [],
				loading: false,
				searchKeyword: ''
			}
		},
		computed: {
			filteredShops() {
				if (!this.searchKeyword.trim()) {
					return this.shops
				}
				const keyword = this.searchKeyword.trim().toLowerCase()
				return this.shops.filter(shop =>
					(shop.shopName && shop.shopName.toLowerCase().includes(keyword)) ||
					(shop.description && shop.description.toLowerCase().includes(keyword))
				)
			}
		},
	onLoad() {
		this.loadFollowedShops()
	},
	onPullDownRefresh() {
		this.loadFollowedShops()
		setTimeout(() => {
			uni.stopPullDownRefresh()
		}, 500)
	},
	onShow() {
		if (this.shops.length > 0) {
			this.loadFollowedShops()
		}
	},
	methods: {
		onSearchInput() {
		},

		onSearch() {
		},

		clearSearch() {
			this.searchKeyword = ''
		},

		async loadFollowedShops() {
			const token = uni.getStorageSync('token')
			if (!token) {
				uni.showToast({ title: '请先登录', icon: 'none' })
				setTimeout(() => {
					uni.switchTab({ url: '/pages/my/my' })
				}, 1500)
				return
			}

			this.loading = true
			try {
				const res = await this.$request.get('/merchant/favorite/list')
				if (res && res.code === '200') {
					this.shops = (res.data || []).map(item => ({
						...item,
						unfollowing: false,
						logoError: false
					}))
				}
			} catch (error) {
				console.error('加载关注店铺失败:', error)
			} finally {
				this.loading = false
			}
		},

		unfollowShop(shop) {
			uni.showModal({
				title: '取消关注',
				content: `确定取消关注「${shop.shopName || '该店铺'}」吗？`,
				confirmText: '确定',
				cancelText: '再想想',
				success: async (res) => {
					if (res.confirm) {
						try {
							shop.unfollowing = true
							await this.$request.delete('/merchant/favorite/remove', {
								merchantId: shop.merchantId
							})
							this.shops = this.shops.filter(s => s.merchantId !== shop.merchantId)
							uni.showToast({ title: '已取消关注', icon: 'success' })
						} catch (error) {
							shop.unfollowing = false
							uni.showToast({ title: '操作失败', icon: 'none' })
						}
					}
				}
			})
		},

		onLogoError(shop) {
			this.$set(shop, 'logoError', true)
		},

		goToStore(merchantId) {
			uni.navigateTo({
				url: `/pages/merchant/store?merchantId=${merchantId}`
			})
		},

		getLogoUrl(logo) {
			if (!logo) return ''
			if (logo.startsWith('http')) {
				if (logo.includes('/files/') && !logo.includes('/api/')) {
					logo = logo.replace('9090/', '9090/api/')
				}
				return logo
			}
			return `${BASE_URL}/api/files/preview/${logo}`
		},

		formatTime(time) {
			if (!time) return ''
			const d = new Date(time)
			const m = String(d.getMonth() + 1).padStart(2, '0')
			const day = String(d.getDate()).padStart(2, '0')
			return `${m}/${day}`
		}
	}
}
</script>

<style>
.container {
	min-height: 100vh;
	background-color: #fafaf5;
	padding: 20rpx;
}

/* 搜索栏 */
.search-bar {
	padding: 0 0 16rpx 0;
	position: sticky;
	top: 0;
	z-index: 10;
}

.search-box {
	display: flex;
	align-items: center;
	background-color: #ffffff;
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

.shop-list {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.shop-card {
	background-color: #ffffff;
	border-radius: 20rpx;
	padding: 28rpx;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.shop-main {
	display: flex;
	align-items: flex-start;
	gap: 24rpx;
}

.shop-logo-wrap {
	flex-shrink: 0;
}

.shop-logo {
	width: 96rpx;
	height: 96rpx;
	border-radius: 16rpx;
	background-color: #f5f5f5;
}

.shop-logo-default {
	width: 96rpx;
	height: 96rpx;
	border-radius: 16rpx;
	background: linear-gradient(135deg, #e8f5ea 0%, #d4edd9 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	border: 1rpx solid #c8e0cf;
}

.shop-info {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}

.shop-name {
	font-size: 30rpx;
	font-weight: 700;
	color: #1a1c19;
	line-height: 1.4;
}

.shop-desc {
	font-size: 24rpx;
	color: #707973;
	line-height: 1.6;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	overflow: hidden;
}

.shop-meta {
	display: flex;
	align-items: center;
	gap: 8rpx;
	margin-top: 4rpx;
}

.meta-tag {
	font-size: 22rpx;
	color: #999;
}

.meta-divider {
	font-size: 22rpx;
	color: #ddd;
}

.shop-actions {
	display: flex;
	gap: 16rpx;
	margin-top: 20rpx;
	justify-content: flex-end;
}

.action-btn {
	display: inline-flex;
	align-items: center;
	gap: 6rpx;
	padding: 12rpx 24rpx;
	border-radius: 30rpx;
	font-size: 24rpx;
	font-weight: 600;
	line-height: 1;
	border: none;
}

.unfollow-btn {
	background-color: rgba(224, 122, 95, 0.08);
	color: #e07a5f;
}

.visit-btn {
	background-color: rgba(15, 82, 56, 0.08);
	color: #0f5238;
}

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

.loading-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 200rpx 0;
	gap: 20rpx;
}

.loading-spinner {
	width: 48rpx;
	height: 48rpx;
	border: 4rpx solid #e0ede3;
	border-top-color: #0f5238;
	border-radius: 50%;
	animation: spin 0.8s linear infinite;
}

@keyframes spin {
	to { transform: rotate(360deg); }
}
</style>
