<template>
	<view class="container">
		<!-- 搜索弹窗 -->
		<view class="search-popup" v-if="showSearch">
			<view class="search-header">
				<view class="search-box">
					<uni-icons type="search" size="16" color="#707973"></uni-icons>
					<input class="search-input" placeholder="搜索商品或店铺" v-model="searchKeyword" focus @input="onSearchInput" @confirm="onSearch" />
					<view class="search-clear" v-if="searchKeyword" @click="clearSearchKeyword">
						<uni-icons type="clear" size="16" color="#999"></uni-icons>
					</view>
				</view>
				<text class="cancel-btn" @click="cancelSearch">取消</text>
			</view>
			<view class="search-result-hint" v-if="searchKeyword.trim()">
				<text>找到 {{ filteredCartList.length }} 件商品</text>
			</view>
		</view>
		
		<scroll-view class="content-scroll" scroll-y="true" @scrolltolower="loadMore" :style="{ paddingBottom: cartList.length > 0 ? '180rpx' : '0' }">
			<!-- 购物车标题 -->
			<view class="cart-header">
				<text class="cart-title">我的菜篮</text>
				<view class="cart-header-right">
					<view class="search-trigger" @click="showSearch = true">
						<uni-icons type="search" size="18" color="#0f5238"></uni-icons>
					</view>
					<view class="cart-count">
						<text>{{ cartList.length }} 件商品</text>
					</view>
				</view>
			</view>
			
			<!-- 购物车列表 -->
			<view class="cart-list" v-if="groupedCartList.length > 0">
				<!-- 按商家分组显示 -->
				<view 
					class="merchant-group" 
					v-for="(group, gIndex) in groupedCartList" 
					:key="gIndex"
				>
					<!-- 商家品牌头部 -->
					<view class="merchant-header" @click="goToMerchantStore(group.merchantId)">
						<view class="merchant-checkbox" @click.stop="toggleMerchantSelect(group)">
							<view class="checkbox" :class="{ 'checked': isMerchantAllSelected(group) }">
								<uni-icons v-if="isMerchantAllSelected(group)" type="checkmarkempty" size="14" color="#fff"></uni-icons>
							</view>
						</view>
						<image 
							v-if="group.shopLogo"
							:src="getShopLogo(group.shopLogo)" 
							mode="aspectFill"
							class="merchant-logo"
						></image>
						<view v-else class="merchant-logo-default">
							<uni-icons type="shop-filled" size="18" color="#0f5238"></uni-icons>
						</view>
						<text class="merchant-name">{{ group.shopName || '未知商家' }}</text>
						<uni-icons type="right" size="14" color="#999"></uni-icons>
						<text class="merchant-count">{{ group.items.length }} 件商品</text>
					</view>

					<!-- 商品列表 -->
					<view 
						class="cart-item" 
						:class="{ 'item-disabled': item.goodsStatus && item.goodsStatus !== 'ON_SALE' }"
						v-for="(item, index) in group.items" 
						:key="item.id"
						@click="goToGoodsDetail(item.goodsId)"
					>
						<view class="item-checkbox" @click.stop="toggleSelect(item)">
							<view class="checkbox" :class="{ 'checked': item.selected }">
								<uni-icons v-if="item.selected" type="checkmarkempty" size="14" color="#fff"></uni-icons>
							</view>
						</view>

						<view class="item-image-wrapper">
							<image 
								:src="getImageUrl(item.goodsImg)" 
								mode="aspectFill"
								class="item-image"
								:class="{ 'image-disabled': item.goodsStatus && item.goodsStatus !== 'ON_SALE' }"
								@error="onImageError(index)"
							></image>
							<view v-if="item.goodsStatus && item.goodsStatus !== 'ON_SALE'" class="item-status-mask">
								<text class="status-text">已下架</text>
							</view>
						</view>

						<view class="item-info">
							<view class="item-header">
							<text class="item-name" :class="{ 'text-disabled': item.goodsStatus && item.goodsStatus !== 'ON_SALE' }">{{ item.goodsName }}</text>
							<view class="delete-btn" @click.stop="deleteItem(item)">
								<uni-icons type="trash" size="18" color="#e07a5f"></uni-icons>
							</view>
							</view>
							<text class="item-desc" v-if="item.goodsDescr">{{ item.goodsDescr }}</text>
							<text class="item-desc" v-else>农场直供 · 新鲜优质</text>

							<view class="item-bottom">
								<view class="quantity-control" @click.stop v-if="item.goodsStatus === 'ON_SALE'">
									<view class="qty-btn minus" @click="decreaseNum(item)">
										<uni-icons type="minus" size="14" color="#1a1c19"></uni-icons>
									</view>
									<text class="qty-value">{{ item.num }}</text>
									<view class="qty-btn plus" @click="increaseNum(item)">
										<uni-icons type="plus" size="14" color="#ffffff"></uni-icons>
									</view>
								</view>
								<view v-else class="status-hint">
									<text>商品已下架，无法购买</text>
								</view>
								<text class="item-price">¥{{ (item.price * item.num).toFixed(2) }}</text>
							</view>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 空状态 -->
			<view class="empty-state" v-else-if="!loading">
				<view class="empty-icon">
					<uni-icons type="cart" size="80" color="#c7c7c7"></uni-icons>
				</view>
				<text class="empty-title">购物车是空的</text>
				<text class="empty-desc">快去挑选心仪的商品吧</text>
				<button class="go-shopping-btn" @click="goShopping">去逛逛</button>
			</view>
			
			<!-- 底部占位 - 为固定底部栏留空 -->
			<view class="bottom-placeholder" v-if="cartList.length > 0"></view>
		</scroll-view>

		<!-- 固定底部结算栏 -->
		<view class="fixed-bottom-bar" v-if="cartList.length > 0">
			<view class="bottom-bar-content">
				<view class="bottom-left" @click="toggleSelectAll">
					<view class="checkbox" :class="{ 'checked': isAllSelected }">
						<uni-icons v-if="isAllSelected" type="checkmarkempty" size="14" color="#fff"></uni-icons>
					</view>
					<text class="select-all-text">全选</text>
				</view>
				
				<view class="bottom-right">
					<view class="amount-info" @click="showDetailPopup = true">
						<text class="amount-label">合计:</text>
						<text class="amount-value">¥{{ totalAmount }}</text>
						<text class="detail-hint" v-if="selectedCount > 0">查看明细 ↓</text>
					</view>
					
					<button 
						class="checkout-btn" 
						:class="{ 'disabled': selectedCount === 0 }"
						:disabled="selectedCount === 0"
						@click="handleSettle"
					>
						<text>结算({{ selectedCount }})</text>
					</button>
				</view>
			</view>
		</view>
		
		<!-- 订单明细弹窗 -->
		<view class="popup-mask" v-if="showDetailPopup" @click="showDetailPopup = false">
			<view class="detail-popup" @click.stop>
				<view class="popup-header">
					<text class="popup-title">订单明细</text>
					<view class="popup-close" @click="showDetailPopup = false">
						<uni-icons type="close" size="20" color="#999"></uni-icons>
					</view>
				</view>
				
				<scroll-view class="popup-content" scroll-y="true">
					<view class="detail-list">
						<view class="detail-item" v-for="item in selectedItems" :key="item.id">
							<image :src="getImageUrl(item.goodsImg)" mode="aspectFill" class="detail-img"></image>
							<view class="detail-info">
								<text class="detail-name">{{ item.goodsName }}</text>
								<text class="detail-shop">{{ item.shopName || '商家' }}</text>
							</view>
							<view class="detail-right">
								<text class="detail-quantity">x{{ item.num }}</text>
								<text class="detail-price">¥{{ (item.price * item.num).toFixed(2) }}</text>
							</view>
						</view>
					</view>
				</scroll-view>
				
				<view class="popup-footer">
					<view class="popup-summary">
						<view class="summary-row">
							<text class="summary-label">小计</text>
							<text class="summary-value">¥{{ subtotal }}</text>
						</view>
						<view class="summary-row">
							<text class="summary-label">配送费</text>
							<text class="summary-value free">免运费</text>
						</view>
						<view class="summary-row total-row">
							<text class="summary-label">合计</text>
							<text class="total-value">¥{{ totalAmount }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 加载状态 -->
		<view class="loading-mask" v-if="loading">
			<view class="loading-content">
				<uni-icons type="spinner-cycle" size="40" color="#0f5238"></uni-icons>
				<text>加载中...</text>
			</view>
		</view>
	</view>
</template>

<script>
	import { getImageUrl, getShopLogo } from '../../utils/image.js';
	
	export default {
		data() {
			return {
				cartList: [],
				selectedAddress: null,
				addressList: [],
				loading: false,
				searchKeyword: '',
				showSearch: false,
				couponCode: '',
				showDetailPopup: false
			}
		},
		computed: {
			filteredCartList() {
				if (!this.searchKeyword.trim()) {
					return this.cartList
				}
				const keyword = this.searchKeyword.trim().toLowerCase()
				return this.cartList.filter(item => 
					(item.goodsName && item.goodsName.toLowerCase().includes(keyword)) ||
					(item.shopName && item.shopName.toLowerCase().includes(keyword))
				)
			},
			isAllSelected() {
				return this.cartList.length > 0 && this.cartList.every(item => item.selected)
			},
			selectedCount() {
				return this.cartList.filter(item => item.selected).length
			},
			selectedItems() {
				return this.cartList.filter(item => item.selected)
			},
			subtotal() {
				let total = 0
				this.cartList.forEach(item => {
					if (item.selected) {
						total += parseFloat(item.price) * item.num
					}
				})
				return total.toFixed(2)
			},
			totalAmount() {
				return this.subtotal
			},
			groupedCartList() {
				const list = this.searchKeyword.trim() ? this.filteredCartList : this.cartList
				const groupMap = {}
				list.forEach(item => {
					const key = item.merchantId || 0
					if (!groupMap[key]) {
						groupMap[key] = {
							merchantId: key,
							shopName: item.shopName || '未知商家',
							shopLogo: item.shopLogo || '',
							items: []
						}
					}
					groupMap[key].items.push(item)
				})
				return Object.values(groupMap)
			}
		},
		onLoad() {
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
			this.loadCart()
			this.loadAddress()
		},
		onShow() {
			const user = uni.getStorageSync('user') || {}
			if (!user.id) {
				return
			}
			this.loadCart()
			this.loadAddress()
			this.checkAddressFromStorage()
		},
		onPullDownRefresh() {
			this.loadCart()
			this.loadAddress()
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 500)
		},
		methods: {
			getImageUrl(img) {
				if (!img || img === 'null' || img === 'undefined') {
					return '/static/images/product-default.png'
				}
				return getImageUrl(img)
			},
			
			getShopLogo(logo) {
				if (!logo || logo === 'null' || logo === 'undefined') {
					return '/static/images/default-avatar.png'
				}
				return getShopLogo(logo)
			},
			
			onSearch() {
				if (!this.searchKeyword.trim()) {
					return
				}
			},
			
			onSearchInput() {
			},
			
			clearSearchKeyword() {
				this.searchKeyword = ''
			},
			
			cancelSearch() {
				this.showSearch = false
				this.searchKeyword = ''
			},
			
			async loadCart() {
				const user = uni.getStorageSync('user') || {}
				if (!user.id) {
					this.cartList = []
					return
				}
				
				this.loading = true
				try {
					const res = await this.$request.get(`/cart/selectByUserId/${user.id}`)
					if (res && res.code === '200') {
						this.cartList = (res.data || []).map(item => ({
							...item,
							selected: false
						}))
					}
				} catch (error) {
					console.error('加载购物车失败', error)
					uni.showToast({
						title: '加载失败',
						icon: 'none'
					})
				} finally {
					this.loading = false
				}
			},
			
			async loadAddress() {
				const user = uni.getStorageSync('user') || {}
				if (!user.id) {
					this.selectedAddress = null
					return
				}
				
				try {
					const res = await this.$request.get(`/address/selectByUserId/${user.id}`)
					if (res && res.code === '200') {
						this.addressList = res.data || []
						const defaultAddr = this.addressList.find(item => item.isDefault === true || item.isDefault === 1 || item.isDefault === 'true' || item.isDefault === '1')
						this.selectedAddress = defaultAddr || this.addressList[0] || null
					}
				} catch (error) {
					console.error('加载地址失败:', error)
				}
			},
			
			checkAddressFromStorage() {
				const selectedAddress = uni.getStorageSync('selected_address')
				if (selectedAddress) {
					this.selectedAddress = selectedAddress
					uni.removeStorageSync('selected_address')
				}
			},
			
			async toggleSelect(item) {
				const newSelected = !item.selected
				this.$set(item, 'selected', newSelected)
				try {
					await this.$request.put('/cart/updateSelected', null, {
						params: { id: item.id, selected: newSelected }
					})
				} catch (error) {
					console.error('更新选中状态失败', error)
					this.$set(item, 'selected', !newSelected)
				}
			},
			
			async toggleSelectAll() {
				const user = uni.getStorageSync('user') || {}
				const newStatus = !this.isAllSelected
				
				this.cartList.forEach(item => {
					item.selected = newStatus
				})
				
				try {
					await this.$request.put('/cart/updateAllSelected', null, {
						params: { userId: user.id, selected: newStatus }
					})
				} catch (error) {
					console.error('更新全选状态失败', error)
					this.cartList.forEach(item => {
						item.selected = !newStatus
					})
				}
			},

			isMerchantAllSelected(group) {
				return group.items.length > 0 && group.items.every(item => item.selected)
			},

			async toggleMerchantSelect(group) {
				const newStatus = !this.isMerchantAllSelected(group)

				group.items.forEach(item => {
					item.selected = newStatus
				})

				try {
					for (const item of group.items) {
						await this.$request.put('/cart/updateSelected', null, {
							params: { id: item.id, selected: item.selected }
						})
					}
				} catch (error) {
					console.error('更新商家选中状态失败', error)
				}
			},
			
			async decreaseNum(item) {
				if (item.num > 1) {
					item.num--
					try {
						await this.$request.put('/cart/updateNum', {
							id: item.id,
							num: item.num
						})
					} catch (error) {
						console.error('更新数量失败:', error)
						item.num++
					}
				}
			},
			
			async increaseNum(item) {
			const maxStock = item.goodsStore || 99
			if (item.num < maxStock) {
				item.num++
				try {
					await this.$request.put('/cart/updateNum', {
						id: item.id,
						num: item.num
					})
				} catch (error) {
					console.error('更新数量失败:', error)
					item.num--
				}
			} else {
				uni.showToast({
					title: `库存不足，当前库存：${maxStock}`,
					icon: 'none'
				})
			}
		},
			
			deleteItem(item) {
				uni.showModal({
					title: '确认删除',
					content: `确定要删除"${item.goodsName}"吗？`,
					success: async (res) => {
						if (res.confirm) {
							try {
								await this.$request.delete(`/cart/delete/${item.id}`)
								this.cartList = this.cartList.filter(i => i.id !== item.id)
								uni.showToast({
									title: '已删除',
									icon: 'success'
								})
							} catch (error) {
								console.error('删除失败:', error)
								uni.showToast({
									title: '删除失败',
									icon: 'none'
								})
							}
						}
					}
				})
			},
			
			goToGoodsDetail(goodsId) {
				console.log('点击商品，goodsId:', goodsId)
				if (!goodsId) {
					console.log('goodsId为空')
					uni.showToast({
						title: '商品信息错误',
						icon: 'none'
					})
					return
				}
				console.log('准备跳转到商品详情页，goodsId:', goodsId)
				
				const url = `/pages/product/detail?id=${goodsId}`
				console.log('跳转URL:', url)
				
				try {
					uni.navigateTo({
						url: url,
						success: (res) => {
							console.log('跳转成功:', res)
						},
						fail: (err) => {
							console.error('跳转失败:', err)
							uni.showToast({
								title: '跳转失败，请重试',
								icon: 'none'
							})
						}
					})
				} catch (error) {
					console.error('跳转过程中出现错误', error)
					uni.showToast({
						title: '系统错误，请重试',
						icon: 'none'
					})
				}
			},
			
			handleSettle() {
				if (this.selectedCount === 0) {
					uni.showToast({ title: '请选择商品', icon: 'none' })
					return
				}
				
				const user = uni.getStorageSync('user') || {}
				if (!user.id) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					return
				}
				
				if (!this.selectedAddress) {
					uni.showModal({
						title: '提示',
						content: '请先设置收货地址',
						confirmText: '去设置',
						cancelText: '取消',
						success: (res) => {
							if (res.confirm) {
								uni.navigateTo({
									url: '/pages/address/address?from=cart'
								})
							}
						}
					})
					return
				}
				
				const selectedItems = this.cartList.filter(item => item.selected)
			uni.setStorageSync('settle_goods', JSON.stringify(selectedItems))
			uni.setStorageSync('settle_address', JSON.stringify(this.selectedAddress))
			uni.setStorageSync('settle_cartIds', JSON.stringify(selectedItems.map(i => i.id)))
			uni.navigateTo({ url: `/pages/settle/settle?total=${this.totalAmount}` })
			},
			
			onImageError(index) {
				this.cartList[index].goodsImg = '/static/images/product-default.png'
			},
			
			loadMore() {
			},
			
			goToMerchantStore(merchantId) {
				if (!merchantId) return
				uni.navigateTo({
					url: `/pages/merchant/store?merchantId=${merchantId}`
				})
			},
			
			goShopping() {
				uni.switchTab({
					url: '/pages/index/index'
				})
			}
		}
	}
</script>
<style>
	.container {
		min-height: 100vh;
		background-color: #fafaf5;
		display: flex;
		flex-direction: column;
	}
	
	/* 搜索弹窗 */
	.search-popup {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		background-color: #fafaf5;
		padding: 20rpx 30rpx;
		z-index: 1000;
		border-bottom: 1rpx solid rgba(15, 82, 56, 0.05);
	}
	
	.search-header {
		display: flex;
		align-items: center;
		gap: 20rpx;
	}
	
	.search-box {
		flex: 1;
		display: flex;
		align-items: center;
		background-color: #ffffff;
		border-radius: 40rpx;
		padding: 20rpx 30rpx;
		border: 1rpx solid rgba(112, 121, 115, 0.2);
		position: relative;
	}
	
	.search-input {
		flex: 1;
		margin-left: 16rpx;
		font-size: 28rpx;
		color: #1a1c19;
	}

	.search-clear {
		padding: 4rpx;
	}

	.search-result-hint {
		padding: 16rpx 30rpx;
		font-size: 24rpx;
		color: #707973;
	}
	
	.cancel-btn {
		font-size: 28rpx;
		color: #0f5238;
		font-weight: 600;
	}
	
	/* 内容滚动区域 */
	.content-scroll {
		flex: 1;
		height: calc(100vh - 120rpx);
	}
	
	/* 购物车标题 */
	.cart-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
	}

	.cart-title {
		font-size: 40rpx;
		font-weight: 800;
		color: #1a1c19;
	}

	.cart-header-right {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.search-trigger {
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		background-color: rgba(15, 82, 56, 0.08);
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.cart-count {
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		padding: 8rpx 24rpx;
		border-radius: 24rpx;
	}
	
	.cart-count text {
		font-size: 22rpx;
		font-weight: 700;
		color: #ffffff;
	}
	
	/* 全选栏 */
	.select-all-bar {
		display: flex;
		align-items: center;
		padding: 20rpx 30rpx;
		background-color: rgba(15, 82, 56, 0.03);
		border-radius: 16rpx;
		margin: 0 30rpx 20rpx;
	}
	
	.select-all-left {
		display: flex;
		align-items: center;
	}
	
	.checkbox {
		width: 44rpx;
		height: 44rpx;
		border: 2rpx solid #707973;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		background-color: #ffffff;
		flex-shrink: 0;
	}
	
	.checkbox.checked {
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		border-color: #0f5238;
	}
	
	.select-all-text {
		font-size: 26rpx;
		font-weight: 600;
		color: #1a1c19;
		margin-left: 16rpx;
		text-transform: uppercase;
		letter-spacing: 2rpx;
	}
	
	/* 购物车列表 */
	.cart-list {
		padding: 0 30rpx;
	}

	/* 商家分组 */
	.merchant-group {
		margin-bottom: 30rpx;
	}

	.merchant-header {
		display: flex;
		align-items: center;
		padding: 20rpx 24rpx;
		background: linear-gradient(135deg, #f8fdf9 0%, #eef6f1 100%);
		border-radius: 16rpx 16rpx 0 0;
		border: 1rpx solid #d8ebe0;
		border-bottom: none;
	}

	.merchant-header .merchant-checkbox {
		margin-right: 12rpx;
	}

	.merchant-header .merchant-logo {
		width: 56rpx;
		height: 56rpx;
		border-radius: 10rpx;
		margin-right: 10rpx;
		flex-shrink: 0;
		background-color: #f5f5f5;
	}

	.merchant-header .merchant-logo-default {
		width: 56rpx;
		height: 56rpx;
		border-radius: 10rpx;
		margin-right: 10rpx;
		flex-shrink: 0;
		background: linear-gradient(135deg, #e8f5ea 0%, #d4edd9 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		border: 1rpx solid #c8e0cf;
	}

	.merchant-header .merchant-name {
		flex: 1;
		font-size: 28rpx;
		font-weight: 700;
		color: #0f5238;
		margin-left: 8rpx;
	}

	.merchant-header .merchant-count {
		font-size: 22rpx;
		color: #707973;
		background: rgba(15, 82, 56, 0.08);
		padding: 4rpx 14rpx;
		border-radius: 20rpx;
	}

	.cart-item {
		display: flex;
		align-items: center;
		padding: 24rpx;
		background-color: #ffffff;
		margin-bottom: 2rpx;
		border-left: 1rpx solid #d8ebe0;
		border-right: 1rpx solid #d8ebe0;
		position: relative;
	}
	
	.cart-item:last-child {
		border-radius: 0 0 16rpx 16rpx;
		border-bottom: 1rpx solid #d8ebe0;
	}
	
	.cart-item.item-disabled {
		opacity: 0.6;
		background-color: #f9f9f9;
	}
	
	.item-checkbox {
		margin-right: 16rpx;
	}
	
	.item-image-wrapper {
		width: 130rpx;
		height: 130rpx;
		border-radius: 12rpx;
		overflow: hidden;
		flex-shrink: 0;
		margin-right: 20rpx;
		background-color: #f5f5f5;
		position: relative;
	}
	
	.item-image {
		width: 100%;
		height: 100%;
		object-fit: cover;
	}
	
	.item-image.image-disabled {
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
		border-radius: 12rpx;
	}
	
	.item-status-mask .status-text {
		color: #fff;
		font-size: 24rpx;
		font-weight: bold;
		padding: 8rpx 16rpx;
		background-color: rgba(0, 0, 0, 0.6);
		border-radius: 8rpx;
	}
	
	.text-disabled {
		color: #999 !important;
	}
	
	.status-hint {
		flex: 1;
	}
	
	.status-hint text {
		font-size: 24rpx;
		color: #e07a5f;
	}
	
	.item-info {
		flex: 1;
		display: flex;
		flex-direction: column;
	}
	
	.item-header {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		margin-bottom: 6rpx;
	}
	
	.item-name {
		font-size: 28rpx;
		font-weight: 700;
		color: #1a1c19;
		flex: 1;
		line-height: 1.3;
	}
	
	.delete-btn {
		padding: 10rpx;
		margin-left: 10rpx;
	}
	
	.item-desc {
		font-size: 22rpx;
		color: #707973;
		margin-bottom: 16rpx;
	}
	
	.item-bottom {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	
	.quantity-control {
		display: flex;
		align-items: center;
		background-color: #f5f5f5;
		border-radius: 36rpx;
		padding: 4rpx;
	}
	
	.qty-btn {
		width: 52rpx;
		height: 52rpx;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.qty-btn.minus {
		background-color: #ffffff;
	}
	
	.qty-btn.plus {
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
	}
	
	.qty-value {
		width: 64rpx;
		text-align: center;
		font-size: 28rpx;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.item-price {
		font-size: 30rpx;
		font-weight: 800;
		color: #0f5238;
	}
	
	/* 空状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 200rpx 60rpx;
	}
	
	.empty-icon {
		margin-bottom: 40rpx;
	}
	
	.empty-title {
		font-size: 36rpx;
		font-weight: 700;
		color: #1a1c19;
		margin-bottom: 16rpx;
	}
	
	.empty-desc {
		font-size: 28rpx;
		color: #707973;
		margin-bottom: 40rpx;
	}
	
	.go-shopping-btn {
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		color: #ffffff;
		border: none;
		border-radius: 44rpx;
		padding: 20rpx 80rpx;
		font-size: 26rpx;
		font-weight: 700;
		box-shadow: 0 4rpx 16rpx rgba(15, 82, 56, 0.2);
	}

	.go-shopping-btn:active {
		transform: translateY(2rpx);
		box-shadow: 0 2rpx 8rpx rgba(15, 82, 56, 0.2);
	}
	
	/* 底部占位 */
	.bottom-placeholder {
		height: 160rpx;
	}
	
	/* ========== 固定底部结算栏 ========== */
	.fixed-bottom-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		z-index: 100;
		background: #ffffff;
		box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
	}
	
	.bottom-bar-content {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 16rpx 24rpx;
		padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
	}
	
	.bottom-left {
		display: flex;
		align-items: center;
	}
	
	.bottom-right {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}
	
	.amount-info {
		display: flex;
		align-items: baseline;
		gap: 6rpx;
	}
	
	.amount-label {
		font-size: 26rpx;
		color: #404943;
		font-weight: 500;
	}
	
	.amount-value {
		font-size: 38rpx;
		font-weight: 800;
		color: #e07a5f;
	}
	
	.detail-hint {
		font-size: 22rpx;
		color: #0f5238;
		font-weight: 500;
		margin-left: 8rpx;
	}
	
	.checkout-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		color: #ffffff;
		border: none;
		border-radius: 44rpx;
		padding: 18rpx 36rpx;
		font-size: 26rpx;
		font-weight: 700;
		box-shadow: 0 4rpx 16rpx rgba(15, 82, 56, 0.25);
		line-height: 1.2;
	}

	.checkout-btn:active {
		transform: scale(0.98);
	}

	.checkout-btn.disabled {
		background: #c7c7c7;
		box-shadow: none;
	}
	
	/* ========== 订单明细弹窗 ========== */
	.popup-mask {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.5);
		z-index: 1000;
		display: flex;
		align-items: flex-end;
		justify-content: center;
	}
	
	.detail-popup {
		width: 100%;
		max-height: 75vh;
		background: #ffffff;
		border-radius: 32rpx 32rpx 0 0;
		display: flex;
		flex-direction: column;
		animation: slideUp 0.3s ease;
	}
	
	@keyframes slideUp {
		from {
			transform: translateY(100%);
		}
		to {
			transform: translateY(0);
		}
	}
	
	.popup-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 32rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}
	
	.popup-title {
		font-size: 34rpx;
		font-weight: 800;
		color: #1a1c19;
	}
	
	.popup-close {
		padding: 8rpx;
	}
	
	.popup-content {
		max-height: 45vh;
		padding: 20rpx 32rpx;
	}
	
	.detail-list {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}
	
	.detail-item {
		display: flex;
		align-items: center;
		padding: 16rpx 0;
		border-bottom: 1rpx solid #f5f5f5;
	}
	
	.detail-img {
		width: 100rpx;
		height: 100rpx;
		border-radius: 12rpx;
		margin-right: 20rpx;
		flex-shrink: 0;
	}
	
	.detail-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 6rpx;
	}
	
	.detail-name {
		font-size: 26rpx;
		font-weight: 600;
		color: #1a1c19;
	}
	
	.detail-shop {
		font-size: 22rpx;
		color: #999;
	}
	
	.detail-right {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
		gap: 6rpx;
		min-width: 140rpx;
		flex-shrink: 0;
	}
	
	.detail-quantity {
		font-size: 24rpx;
		color: #707973;
	}
	
	.detail-price {
		font-size: 28rpx;
		font-weight: 700;
		color: #0f5238;
		white-space: nowrap;
	}
	
	.popup-footer {
		padding: 24rpx 32rpx;
		padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
		border-top: 1rpx solid #f0f0f0;
		background: #fafaf5;
	}
	
	.popup-summary .summary-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 12rpx 0;
	}
	
	.popup-summary .summary-label {
		font-size: 26rpx;
		color: #707973;
	}
	
	.popup-summary .summary-value {
		font-size: 26rpx;
		color: #1a1c19;
		font-weight: 500;
	}
	
	.popup-summary .summary-value.free {
		color: #0f5238;
		font-weight: 600;
	}
	
	.popup-summary .total-row {
		border-top: 1rpx dashed #ddd;
		margin-top: 12rpx;
		padding-top: 20rpx;
	}
	
	.popup-summary .total-value {
		font-size: 36rpx;
		font-weight: 800;
		color: #e07a5f;
	}
	
	/* 加载状态 */
	.loading-mask {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(250, 250, 245, 0.8);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 1000;
	}
	
	.loading-content {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 20rpx;
	}
	
	.loading-content text {
		font-size: 28rpx;
		color: #0f5238;
	}
</style>
