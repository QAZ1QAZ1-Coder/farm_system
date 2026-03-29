<template>
	<view class="cart-container">
		<view class="search-section">
			<view class="search-box">
				<uni-icons type="search" size="18" color="#999"></uni-icons>
				<input 
					class="search-input" 
					type="text" 
					v-model="searchKeyword" 
					placeholder="搜索商品名称" 
					@input="handleSearch"
					confirm-type="search"
				/>
				<uni-icons v-if="searchKeyword" type="clear" size="18" color="#999" @click="clearSearch"></uni-icons>
			</view>
		</view>
		
		<view class="empty-state" v-if="filteredCartList.length === 0 && !loading">
			<uni-icons type="cart" size="80" color="#ccc"></uni-icons>
			<text class="empty-text" v-if="searchKeyword">未找到相关商品</text>
			<text class="empty-text" v-else>购物车空空如也</text>
			<text class="empty-hint" v-if="!searchKeyword">快去挑选心仪的商品吧</text>
			<button class="go-shopping-btn" @click="goShopping">去逛逛</button>
		</view>
		
		<view class="cart-list" v-else>
			<view class="goods-list">
				<view class="goods-item" v-for="(item, index) in filteredCartList" :key="item.id">
					<view class="checkbox-wrapper" @click="toggleSelect(item)">
						<view class="checkbox" :class="{ 'checked': item.selected }">
							<uni-icons v-if="item.selected" type="checkmarkempty" size="14" color="#fff"></uni-icons>
						</view>
					</view>
					<image 
						:src="item.goodsImg || '/static/images/product-default.png'" 
						mode="aspectFill"
						class="goods-img"
						@error="onImageError(index)"
						@click="goToGoodsDetail(item.goodsId)"
					></image>
					<view class="goods-info" @click="goToGoodsDetail(item.goodsId)">
						<text class="goods-name">{{ item.goodsName }}</text>
						<text class="goods-desc" v-if="item.goodsDescr">{{ item.goodsDescr }}</text>
						<view class="goods-sales">
							<text>已售: {{ item.goodsSold || 0 }}</text>
						</view>
						<view class="goods-bottom">
							<view class="price-section">
								<text class="goods-price">¥{{ item.price }}</text>
								<text class="goods-unit">/{{ item.goodsUnit || '斤' }}</text>
							</view>
							<view class="quantity-controls" @click.stop>
								<button class="qty-btn" :disabled="item.num <= 1" @click="decreaseNum(item)">-</button>
								<input class="qty-input" type="number" :value="item.num" @blur="updateNum(item, $event)" />
								<button class="qty-btn" :disabled="item.num >= item.goodsStore" @click="increaseNum(item)">+</button>
							</view>
						</view>
					</view>
					<view class="delete-btn" @click="deleteItem(item)">
						<uni-icons type="trash" size="20" color="#999"></uni-icons>
					</view>
				</view>
			</view>
		</view>
		
		<view class="settle-bar" v-if="cartList.length > 0">
			<view class="select-all" @click="toggleSelectAll">
				<view class="checkbox" :class="{ 'checked': isAllSelected }">
					<uni-icons v-if="isAllSelected" type="checkmarkempty" size="14" color="#fff"></uni-icons>
				</view>
				<text class="select-all-text">全选</text>
			</view>
			<view class="total-section">
				<text class="total-label">合计:</text>
				<text class="total-price">¥{{ totalPrice }}</text>
			</view>
			<button 
				class="settle-btn" 
				:class="{ 'disabled': selectedCount === 0 }"
				:disabled="selectedCount === 0"
				@click="handleSettle"
			>
				结算({{ selectedCount }})
			</button>
		</view>
		
		<view class="loading" v-if="loading">
			<text>加载中...</text>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				cartList: [],
				selectedAddress: null,
				addressList: [],
				loading: false,
				searchKeyword: ''
			}
		},
		computed: {
			filteredCartList() {
				if (!this.searchKeyword.trim()) {
					return this.cartList
				}
				const keyword = this.searchKeyword.trim().toLowerCase()
				return this.cartList.filter(item => 
					item.goodsName && item.goodsName.toLowerCase().includes(keyword)
				)
			},
			isAllSelected() {
				return this.cartList.length > 0 && this.cartList.every(item => item.selected)
			},
			selectedCount() {
				return this.cartList.filter(item => item.selected).length
			},
			totalPrice() {
				let total = 0
				this.cartList.forEach(item => {
					if (item.selected) {
						total += parseFloat(item.price) * item.num
					}
				})
				return total.toFixed(2)
			}
		},
		onLoad() {
			this.loadCart()
			this.loadAddress()
		},
		onShow() {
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
			handleSearch() {
			},
			
			clearSearch() {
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
							selected: item.selected === true || item.selected === 1 || item.selected === 'true' || item.selected === '1' || item.selected === undefined
						}))
					}
				} catch (error) {
					console.error('加载购物车失败:', error)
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
					console.log('地址数据:', res)
					if (res && res.code === '200') {
						this.addressList = res.data || []
						console.log('地址列表:', this.addressList)
						const defaultAddr = this.addressList.find(item => item.isDefault === true || item.isDefault === 1 || item.isDefault === 'true' || item.isDefault === '1')
						this.selectedAddress = defaultAddr || this.addressList[0] || null
						console.log('选中的地址:', this.selectedAddress)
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
			
			showAddressSelect() {
				const user = uni.getStorageSync('user') || {}
				if (!user.id) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					return
				}
				uni.navigateTo({
					url: '/pages/address/address?from=cart'
				})
			},
			
			async toggleSelect(item) {
				item.selected = !item.selected
				try {
					await this.$request.put('/cart/updateSelected', null, {
						params: { id: item.id, selected: item.selected }
					})
				} catch (error) {
					console.error('更新选中状态失败:', error)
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
					console.error('更新全选状态失败:', error)
				}
			},
			
			async decreaseNum(item) {
				if (item.num > 1) {
					item.num--
					try {
						await this.$request.put('/cart/updateNum', null, {
							params: { id: item.id, num: item.num }
						})
					} catch (error) {
						console.error('更新数量失败:', error)
						item.num++
					}
				}
			},
			
			async increaseNum(item) {
				if (item.num < item.goodsStore) {
					item.num++
					try {
						await this.$request.put('/cart/updateNum', null, {
							params: { id: item.id, num: item.num }
						})
					} catch (error) {
						console.error('更新数量失败:', error)
						item.num--
						uni.showToast({ title: error.msg || '库存不足', icon: 'none' })
					}
				} else {
					uni.showToast({ title: '库存不足', icon: 'none' })
				}
			},
			
			async updateNum(item, e) {
				let num = parseInt(e.detail.value) || 1
				if (num < 1) num = 1
				if (num > item.goodsStore) {
					num = item.goodsStore
					uni.showToast({ title: '库存不足', icon: 'none' })
				}
				
				const oldNum = item.num
				item.num = num
				
				try {
					await this.$request.put('/cart/updateNum', null, {
						params: { id: item.id, num: num }
					})
				} catch (error) {
					console.error('更新数量失败:', error)
					item.num = oldNum
				}
			},
			
			async deleteItem(item) {
				uni.showModal({
					title: '提示',
					content: '确定删除该商品吗？',
					success: async (res) => {
						if (res.confirm) {
							try {
								await this.$request.delete(`/cart/delete/${item.id}`)
								this.cartList = this.cartList.filter(i => i.id !== item.id)
								uni.showToast({ title: '删除成功', icon: 'success' })
							} catch (error) {
								console.error('删除失败:', error)
								uni.showToast({ title: '删除失败', icon: 'none' })
							}
						}
					}
				})
			},
			
			goShopping() {
				uni.switchTab({
					url: '/pages/product/product'
				})
			},
			
			goToGoodsDetail(goodsId) {
				if (!goodsId) {
					uni.showToast({
						title: '商品信息错误',
						icon: 'none'
					})
					return
				}
				uni.navigateTo({
					url: `/pages/product/detail?id=${goodsId}`
				})
			},
			
			handleSettle() {
				console.log('结算时选中的地址:', this.selectedAddress)
				console.log('地址列表:', this.addressList)
				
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
				const cartIds = selectedItems.map(item => item.id)
				
				uni.navigateTo({
					url: `/pages/settle/settle?goods=${encodeURIComponent(JSON.stringify(selectedItems))}&address=${encodeURIComponent(JSON.stringify(this.selectedAddress))}&total=${this.totalPrice}&cartIds=${encodeURIComponent(JSON.stringify(cartIds))}`
				})
			},
			
			onImageError(index) {
				this.cartList[index].goodsImg = '/static/images/product-default.png'
			}
		}
	}
</script>

<style scoped>
	.cart-container {
		background: #f8f8f8;
		min-height: 100vh;
		padding-bottom: 140rpx;
	}
	
	.search-section {
		background: #fff;
		padding: 20rpx 30rpx;
		position: sticky;
		top: 0;
		z-index: 100;
	}
	
	.search-box {
		display: flex;
		align-items: center;
		background: #f5f5f5;
		border-radius: 40rpx;
		padding: 16rpx 24rpx;
	}
	
	.search-input {
		flex: 1;
		margin: 0 16rpx;
		font-size: 28rpx;
		color: #333;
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
		color: #999;
		margin-top: 30rpx;
	}
	
	.empty-hint {
		font-size: 26rpx;
		color: #ccc;
		margin-top: 15rpx;
	}
	
	.go-shopping-btn {
		margin-top: 40rpx;
		background: #4CD964;
		color: #fff;
		border: none;
		border-radius: 40rpx;
		padding: 20rpx 60rpx;
		font-size: 28rpx;
	}
	
	.goods-list {
		background: #fff;
	}
	
	.goods-item {
		display: flex;
		align-items: center;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
		position: relative;
	}
	
	.checkbox-wrapper {
		padding: 10rpx;
		margin-right: 15rpx;
	}
	
	.checkbox {
		width: 40rpx;
		height: 40rpx;
		border: 2rpx solid #ddd;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.checkbox.checked {
		background: #4CD964;
		border-color: #4CD964;
	}
	
	.goods-img {
		width: 160rpx;
		height: 160rpx;
		border-radius: 12rpx;
		margin-right: 25rpx;
	}
	
	.goods-info {
		flex: 1;
		display: flex;
		flex-direction: column;
	}
	
	.goods-name {
		font-size: 28rpx;
		font-weight: bold;
		color: #333;
		margin-bottom: 10rpx;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}
	
	.goods-desc {
		font-size: 24rpx;
		color: #999;
		margin-bottom: 15rpx;
		display: -webkit-box;
		-webkit-line-clamp: 1;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}
	
	.goods-sales {
		font-size: 22rpx;
		color: #67c23a;
		margin-bottom: 10rpx;
	}
	
	.goods-bottom {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	
	.price-section {
		display: flex;
		align-items: baseline;
	}
	
	.goods-price {
		font-size: 32rpx;
		font-weight: bold;
		color: #ff4757;
	}
	
	.goods-unit {
		font-size: 22rpx;
		color: #999;
		margin-left: 5rpx;
	}
	
	.quantity-controls {
		display: flex;
		align-items: center;
	}
	
	.qty-btn {
		width: 50rpx;
		height: 50rpx;
		background: #f0f0f0;
		border: none;
		border-radius: 8rpx;
		font-size: 28rpx;
		color: #333;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 0;
	}
	
	.qty-btn:disabled {
		color: #ccc;
	}
	
	.qty-input {
		width: 70rpx;
		height: 50rpx;
		text-align: center;
		margin: 0 15rpx;
		border: 1rpx solid #f0f0f0;
		border-radius: 8rpx;
		font-size: 26rpx;
	}
	
	.delete-btn {
		position: absolute;
		right: 20rpx;
		top: 20rpx;
		padding: 10rpx;
	}
	
	.settle-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background: #fff;
		padding: 20rpx 30rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.08);
		height: 120rpx;
		box-sizing: border-box;
		border-top: 1rpx solid #f0f0f0;
	}
	
	.select-all {
		display: flex;
		align-items: center;
	}
	
	.select-all-text {
		font-size: 28rpx;
		color: #333;
		margin-left: 15rpx;
	}
	
	.total-section {
		display: flex;
		align-items: baseline;
		flex: 1;
		justify-content: flex-end;
		margin-right: 20rpx;
	}
	
	.total-label {
		font-size: 28rpx;
		color: #333;
		margin-right: 10rpx;
	}
	
	.total-price {
		font-size: 36rpx;
		font-weight: bold;
		color: #ff4757;
	}
	
	.settle-btn {
		background: #4CD964;
		color: #fff;
		border: none;
		border-radius: 40rpx;
		padding: 20rpx 40rpx;
		font-size: 28rpx;
		font-weight: 500;
		min-width: 180rpx;
		height: 80rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.settle-btn.disabled {
		background: #ccc;
	}
	
	.loading {
		text-align: center;
		padding: 40rpx;
		color: #999;
		font-size: 28rpx;
	}
</style>
