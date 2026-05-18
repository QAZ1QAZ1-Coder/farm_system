﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
	<view class="container">
		<!-- 顶部导航栏 -->
		<view class="header">
			<view class="brand">禾作计划</view>
			<view class="location" @click="refreshLocation">
				<uni-icons type="location" size="16" color="#0f5238"></uni-icons>
				<text class="location-text" v-if="!isLocating">{{ locationText }}</text>
				<text class="location-text" v-else>定位中...</text>
				<uni-icons v-if="!isLocating" type="refresh" size="14" color="#0f5238"></uni-icons>
			</view>
		</view>
		
		<!-- 搜索栏 -->
		<view class="search-bar">
			<view class="search-box">
				<uni-icons type="search" size="16" color="#707973"></uni-icons>
				<input 
					class="search-input" 
					placeholder="搜索农产品"
					placeholder-class="search-placeholder"
					v-model="searchKeyword"
					@confirm="onSearch"
				/>
				<text class="clear-btn" v-if="searchKeyword" @click="clearSearch">×</text>
			</view>
		</view>
		
		<!-- 分类图标区域 -->
		<scroll-view class="category-section" scroll-x="true" show-scrollbar="false">
			<view class="category-container">
				<view 
					class="category-item" 
					v-for="(category, index) in categories" 
					:key="category.id"
					@click="goToCategory(category)"
				>
					<view class="category-icon" :class="'icon-' + (index % 4)">
						<image :src="getCategoryImage(category.name)" mode="aspectFill" class="category-image"></image>
					</view>
					<text class="category-name">{{ category.name }}</text>
				</view>
			</view>
		</scroll-view>
		
		<!-- 新品上架 -->
		<view class="section">
			<view class="section-header">
				<text class="section-title">新品上架</text>
				<text class="view-all" @click="viewAll('new')">查看全部 →</text>
			</view>
			
			<view class="new-products-grid">
				<view class="new-product-card" 
					v-for="product in newProducts" 
					:key="product.id"
					@click="goToDetail(product.id)"
				>
					<view class="new-product-image-wrapper">
						<image 
							:src="getImageUrl(product.goodsImg)" 
							mode="aspectFill"
							class="new-product-image"
						/>
						<view class="new-product-tag">
							<text class="new-product-tag-text">有机农场</text>
						</view>
					</view>
					<view class="new-product-info">
						<text class="new-product-name">{{ product.goodsName }}</text>
						<text class="new-product-descr" v-if="product.descr || product.specials">{{ product.descr || product.specials }}</text>
						<view class="new-product-price-row">
							<text class="new-product-price">¥{{ product.price }}</text>
						</view>
						<view class="new-product-actions">
							<view class="new-product-cart" @click.stop="addToCart(product.id)">
								<image src="/static/tabbar/product.png" mode="aspectFit" style="width: 30rpx; height: 30rpx;"></image>
							</view>
							<view class="new-product-buy" @click.stop="buyNow(product.id)">
								<text class="new-product-buy-text">购买</text>
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 限时抢购 -->
		<view class="section">
			<view class="section-header">
				<text class="section-title">限时抢购</text>
			</view>
			
			<view class="flash-sale-grid">
				<view class="flash-sale-item" 
					v-for="(product, index) in flashSaleProducts" 
					:key="product.id"
					@click="goToDetail(product.id)"
				>
					<view class="flash-sale-image-wrapper">
						<image 
							:src="getImageUrl(product.goodsImg)" 
							mode="aspectFill"
							class="flash-sale-image"
						/>
						<view class="flash-sale-tag" v-if="product.discount">
							<text class="flash-sale-tag-text">{{ product.discount }}折</text>
						</view>
					</view>
					<text class="flash-sale-name">{{ product.goodsName }}</text>
					<view class="flash-sale-price-row">
						<text class="flash-sale-price">¥{{ product.price }}</text>
						<view class="flash-sale-buy" @click.stop="buyNow(product.id)">
							<text class="flash-sale-buy-text">购买</text>
						</view>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 底部占位 -->
		<view class="bottom-placeholder"></view>
	</view>
</template>

<script>
import locationUtil from '../../utils/location.js'
import { getImageUrl } from '../../utils/image.js'

export default {
	data() {
		return {
			searchKeyword: '',
			locationText: '定位中...',
			isLocating: false,
			categories: [],
		newProducts: [],
		flashSaleProducts: []
		}
	},
	onLoad() {
		this.initLocation()
		this.loadCategories()
		this.loadHomeData()
	},
	
	onPullDownRefresh() {
		this.loadCategories()
		this.loadHomeData()
		setTimeout(() => {
			uni.stopPullDownRefresh()
		}, 800)
	},
	
	methods: {
		/**
		 * 初始化定位
		 * 优先使用缓存，减少API调用
		 */
		async initLocation() {
			// 先检查缓存，如果有缓存直接使用
			const cached = locationUtil.getLocationCache()
			if (cached && cached.simpleAddress) {
				console.log('【首页】使用缓存定位:', cached.simpleAddress)
				this.locationText = cached.simpleAddress
				return
			}
			
			// 没有缓存，获取定位
			try {
				this.isLocating = true
				const simpleAddress = await locationUtil.getSimpleAddress()
				this.locationText = simpleAddress
			} catch (error) {
				console.error('初始化定位失败:', error)
				this.locationText = locationUtil.DEFAULT_CITY || '成都市武侯区'
			} finally {
				this.isLocating = false
			}
		},
		
		/**
		 * 刷新定位（强制刷新）
		 */
		async refreshLocation() {
			if (this.isLocating) {
				console.log('【首页】正在定位中，跳过重复请求')
				return
			}
			
			uni.showLoading({
				title: '定位中...',
				mask: true
			})
			
			this.isLocating = true
			
			try {
				// 强制刷新 = true
				const simpleAddress = await locationUtil.getSimpleAddress(true)
				this.locationText = simpleAddress
				
				uni.showToast({
					title: '定位成功',
					icon: 'success',
					duration: 1500
				})
			} catch (error) {
				console.error('刷新定位失败:', error)
				
				let errorMsg = '定位失败'
				if (error.message && error.message.includes('拒绝授权')) {
					errorMsg = '请开启定位权限'
				} else if (error.errMsg && error.errMsg.includes('auth deny')) {
					errorMsg = '请开启定位权限'
				}
				
				uni.showToast({
					title: errorMsg,
					icon: 'none',
					duration: 2000
				})
				
				this.locationText = '点击重新定位'
			} finally {
				this.isLocating = false
				uni.hideLoading()
			}
		},
		
		async loadHomeData() {
			try {
				const res = await this.$request.get('/goods/list')
				console.log('加载首页商品响应:', res)
				if (res && (res.code === '200' || res.code === 200)) {
					const list = res.data.list || []
					this.newProducts = list.slice(0, 4).map(item => ({
						id: item.id,
						goodsName: item.name,
						price: item.price || '0',
						unit: item.unit || '斤',
						goodsImg: item.img,
						descr: item.descr || '',
						specials: item.specials || '',
						isNew: true
					}))
					this.flashSaleProducts = list.slice(0, 6).map((item, index) => ({
						id: item.id,
						goodsName: item.name,
						price: item.price || '0',
						unit: item.unit || '斤',
						goodsImg: item.img,
						discount: ['5', '6.8', '限时', '立减', '特惠', '买1送1'][index % 6]
					}))
					console.log('新品数据:', this.newProducts)
					console.log('限时抢购数据:', this.flashSaleProducts)
				}
			} catch (err) {
				console.error('加载首页商品失败:', err)
			}
		},
		
		async loadCategories() {
			try {
				const res = await this.$request.get('/category/selectAll')
				console.log('加载分类响应:', res)
				if (res && (res.code === '200' || res.code === 200)) {
					this.categories = res.data || []
					console.log('分类数据:', this.categories)
				}
			} catch (err) {
				console.error('加载分类失败:', err)
			}
		},
		
		getCategoryImage(categoryName) {
			const imageMap = {
				'蔬菜': '/static/category/蔬菜.png',
				'水果': '/static/category/水果.png',
				'农副产品': '/static/category/农副产品.png',
				'菌菇': '/static/category/菌菇.png',
				'水产': '/static/category/水产.png',
				'肉类': '/static/category/肉类.png'
			}
			return imageMap[categoryName] || '/static/images/product-default.png'
		},
		
		getImageUrl,
		
		async addToCart(goodsId) {
			const user = uni.getStorageSync('user') || {}
			if (!user.id) {
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				})
				setTimeout(() => {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}, 1500)
				return
			}
			
			uni.showLoading({ title: '加入中...' })
			
			try {
				const res = await this.$request.post('/cart/add', {
					userId: user.id,
					goodsId: goodsId,
					num: 1
				})
				
				uni.hideLoading()
				
				if (res && res.code === '200') {
					uni.showToast({
						title: '已加入购物车',
						icon: 'success'
					})
				} else {
					uni.showToast({
						title: res?.msg || '加入失败',
						icon: 'none'
					})
				}
			} catch (error) {
				uni.hideLoading()
				console.error('加入购物车失败:', error)
				uni.showToast({
					title: '网络错误',
					icon: 'none'
				})
			}
		},
		
		buyNow(goodsId) {
			const user = uni.getStorageSync('user') || {}
			if (!user.id) {
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				})
				setTimeout(() => {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}, 1500)
				return
			}
			
			uni.navigateTo({
				url: `/pages/settle/settle?goodsId=${goodsId}&quantity=1`
			})
		},
		
		goToCategory(category) {
			uni.navigateTo({
				url: `/pages/goods/list?category=${category.id}&name=${encodeURIComponent(category.name)}`
			})
		},
		
		goToDetail(id) {
			uni.navigateTo({
				url: `/pages/product/detail?id=${id}`
			})
		},
		
		goToShop(id) {
			uni.navigateTo({
				url: `/pages/merchant/store?id=${id}`
			})
		},
		
		viewAll(type) {
			uni.navigateTo({
				url: `/pages/goods/list?type=${type}`
			})
		},
		
		onSearch() {
			if (this.searchKeyword.trim()) {
				const keyword = this.searchKeyword.trim()
				uni.navigateTo({
					url: `/pages/goods/list?keyword=${encodeURIComponent(keyword)}`
				})
			}
		},
		
		// 清空搜索
		clearSearch() {
			this.searchKeyword = ''
		}
	}
}
</script>

<style>
	.container {
		min-height: 100vh;
		background-color: #fafaf5;
		padding-bottom: 20rpx;
	}
	
	/* 顶部导航栏 */
	.header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 20rpx 30rpx;
		background-color: #fafaf5;
	}
	
	.brand {
		font-size: 32rpx;
		font-weight: 700;
		color: #0f5238;
	}
	
	.location {
		display: flex;
		align-items: center;
		gap: 8rpx;
	}
	
	.location-text {
		font-size: 26rpx;
		color: #0f5238;
	}
	
	/* 搜索栏 */
	.search-bar {
		background-color: #ffffff;
		padding: 20rpx 30rpx;
		border-bottom: 1rpx solid rgba(112, 121, 115, 0.1);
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

	.search-placeholder {
		color: #707973;
	}

	.clear-btn {
		font-size: 32rpx;
		color: #999;
		margin-left: 16rpx;
		cursor: pointer;
	}

	/* 分类区域 */
	.category-section {
		padding: 30rpx 0;
		background-color: #fafaf5;
		white-space: nowrap;
	}

	.category-container {
		display: inline-flex;
		padding: 0 30rpx;
		gap: 40rpx;
	}

	.category-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		min-width: 120rpx;
	}

	.category-icon {
			width: 80rpx;
			height: 80rpx;
			border-radius: 50%;
			display: flex;
			align-items: center;
			justify-content: center;
			margin-bottom: 12rpx;
		}
		
		.category-image {
			width: 40rpx;
			height: 40rpx;
			object-fit: contain;
			color: #ffffff;
		}

	.icon-0 {
		background: transparent;
	}

	.icon-1 {
		background: transparent;
	}

	.icon-2 {
		background: transparent;
	}

	.icon-3 {
		background: transparent;
	}

	.category-name {
		font-size: 26rpx;
		color: #404943;
		font-weight: 500;
	}

	/* 区块样式 */
	.section {
		margin-top: 30rpx;
		padding: 0 30rpx;
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 24rpx;
	}

	.section-title {
		font-size: 36rpx;
		font-weight: 700;
		color: #1a1c19;
	}

	.view-all {
		font-size: 26rpx;
		color: #0f5238;
		font-weight: 500;
	}

	/* 新品上架网格布局 */
	.new-products-grid {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 24rpx;
		padding-bottom: 20rpx;
	}

	.new-product-card {
		background-color: #ffffff;
		border-radius: 16rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 20rpx rgba(15, 82, 56, 0.05);
	}

	.new-product-image-wrapper {
		position: relative;
	}

	.new-product-image {
		width: 100%;
		height: 280rpx;
		object-fit: cover;
	}

	.new-product-tag {
		position: absolute;
		bottom: 16rpx;
		left: 16rpx;
		background-color: rgba(0, 0, 0, 0.6);
		color: #ffffff;
		font-size: 20rpx;
		padding: 8rpx 16rpx;
		border-radius: 20rpx;
	}

	.new-product-tag-text {
		font-size: 20rpx;
	}

	.new-product-info {
		padding: 20rpx;
	}

	.new-product-name {
		font-size: 28rpx;
		font-weight: 600;
		color: #1a1c19;
		margin-bottom: 12rpx;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}

	.new-product-descr {
		font-size: 22rpx;
		color: #707973;
		margin-bottom: 12rpx;
		display: -webkit-box;
		-webkit-line-clamp: 1;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}

	.new-product-price-row {
		margin-bottom: 16rpx;
	}

	.new-product-price {
		font-size: 32rpx;
		font-weight: 700;
		color: #0f5238;
	}

	.new-product-actions {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.new-product-cart {
			width: 72rpx;
			height: 72rpx;
			background-color: #0f5238;
			border-radius: 50%;
			display: flex;
			align-items: center;
			justify-content: center;
			box-shadow: 0 4rpx 12rpx rgba(15, 82, 56, 0.3);
		}

	.new-product-buy {
		flex: 1;
		background-color: #0f5238;
		color: #ffffff;
		font-size: 26rpx;
		font-weight: 600;
		padding: 12rpx 0;
		border-radius: 25rpx;
		text-align: center;
		margin-left: 16rpx;
	}

	/* 限时抢购网格 */
	.flash-sale-grid {
		display: grid;
		grid-template-columns: repeat(3, 1fr);
		gap: 20rpx;
	}

	.flash-sale-item {
		background-color: #ffffff;
		border-radius: 12rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 20rpx rgba(15, 82, 56, 0.05);
	}

	.flash-sale-image-wrapper {
		position: relative;
	}

	.flash-sale-image {
		width: 100%;
		height: 160rpx;
		object-fit: cover;
	}

	.flash-sale-tag {
		position: absolute;
		top: 12rpx;
		left: 12rpx;
		background-color: #e07a5f;
		color: #ffffff;
		font-size: 18rpx;
		padding: 6rpx 12rpx;
		border-radius: 16rpx;
	}

	.flash-sale-tag-text {
		font-size: 18rpx;
	}

	.flash-sale-name {
		font-size: 24rpx;
		color: #1a1c19;
		margin: 12rpx 12rpx 8rpx;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}

	.flash-sale-price-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin: 0 12rpx 12rpx;
	}

	.flash-sale-price {
		font-size: 26rpx;
		font-weight: 700;
		color: #0f5238;
	}

	.flash-sale-buy {
		background-color: #0f5238;
		color: #ffffff;
		font-size: 20rpx;
		padding: 6rpx 16rpx;
		border-radius: 16rpx;
		text-align: center;
	}

	/* 底部占位 */
	.bottom-placeholder {
		height: 100rpx;
	}
</style>