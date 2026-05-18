﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
	<view class="container">
		<!-- 主内容区 -->
		<view class="main-content">
			<view class="profile-section" @click="goUserInfo">
				<view class="profile-card">
					<view class="avatar-container">
						<image :src="userInfo.avatar || '/static/images/default-avatar.png'" mode="aspectFill" class="avatar"></image>
						<view class="avatar-edit">
							<uni-icons type="edit" size="16" color="#ffffff"></uni-icons>
						</view>
					</view>
					<view class="profile-info">
						<text class="profile-name">{{ userInfo.name || userInfo.username || '未登录' }}</text>
					</view>
					
				</view>
			</view>

			<view class="orders-section">
				<view class="section-header">
					<text class="section-title">我的订单</text>
					<text class="section-more" @click="goOrders">查看全部订单</text>
				</view>
				<view class="order-stats">
					<view class="order-stat-item" @click="goOrderByStatus('待支付')">
					<view class="order-stat-icon pending">
						<image src="/static/order_status/待付款.png" mode="aspectFill" class="order-stat-image"></image>
						<view v-if="orderCounts.pending > 0" class="order-stat-badge">{{ orderCounts.pending }}</view>
					</view>
					<text class="order-stat-label">待支付</text>
				</view>
				<view class="order-stat-item" @click="goOrderByStatus('待发货')">
					<view class="order-stat-icon shipping">
						<image src="/static/order_status/待发货.png" mode="aspectFill" class="order-stat-image"></image>
						<view v-if="orderCounts.shipping > 0" class="order-stat-badge">{{ orderCounts.shipping }}</view>
					</view>
					<text class="order-stat-label">待发货</text>
				</view>
				<view class="order-stat-item" @click="goOrderByStatus('已发货')">
					<view class="order-stat-icon delivered">
						<image src="/static/order_status/待收货.png" mode="aspectFill" class="order-stat-image"></image>
						<view v-if="orderCounts.delivered > 0" class="order-stat-badge">{{ orderCounts.delivered }}</view>
					</view>
					<text class="order-stat-label">待收货</text>
				</view>
				<view class="order-stat-item" @click="goOrderByStatus('已完成')">
					<view class="order-stat-icon review">
						<image src="/static/order_status/待评价.png" mode="aspectFill" class="order-stat-image"></image>
						<view v-if="orderCounts.review > 0" class="order-stat-badge">{{ orderCounts.review }}</view>
					</view>
					<text class="order-stat-label">待评价</text>
				</view>
				<view class="order-stat-item" @click="goOrderByStatus('已退款')">
					<view class="order-stat-icon refund">
						<image src="/static/order_status/退换货.png" mode="aspectFill" class="order-stat-image"></image>
						<view v-if="orderCounts.refund > 0" class="order-stat-badge">{{ orderCounts.refund }}</view>
					</view>
					<text class="order-stat-label">已退款</text>
				</view>
				</view>
			</view>

			<view class="menu-section">
				<view class="menu-list">
					<view class="menu-item" @click="goFavorites">
						<view class="menu-icon favorite">
							<uni-icons type="star" size="24" color="#f59e0b"></uni-icons>
						</view>
						<text class="menu-title">我的收藏</text>
						<text class="menu-subtitle">查看您收藏的商品</text>
					</view>
					<view class="menu-item" @click="goAddressManage">
						<view class="menu-icon location">
							<uni-icons type="location" size="24" color="#10b981"></uni-icons>
						</view>
						<text class="menu-title">地址管理</text>
						<text class="menu-subtitle">管理您的主要收货地址</text>
					</view>
					<view class="menu-item" @click="goFollowedShops">
						<view class="menu-icon followed">
							<uni-icons type="heart-filled" size="24" color="#e07a5f"></uni-icons>
						</view>
						<text class="menu-title">关注店铺</text>
						<text class="menu-subtitle">查看您关注的店铺</text>
					</view>
					<view class="menu-item" @click="goCommentCenter">
						<view class="menu-icon comment">
							<uni-icons type="chat" size="24" color="#8b5cf6"></uni-icons>
						</view>
						<text class="menu-title">评价中心</text>
						<text class="menu-subtitle">查看和管理您的评价</text>
					</view>
					<view class="menu-item" @click="goSecurity">
						<view class="menu-icon security">
							<uni-icons type="locked" size="24" color="#6b7280"></uni-icons>
						</view>
						<text class="menu-title">安全设置</text>
						<text class="menu-subtitle">密码、验证和授权设备</text>
					</view>
					<view class="menu-item" @click="goAbout">
						<view class="menu-icon about">
							<uni-icons type="info" size="24" color="#10b981"></uni-icons>
						</view>
						<text class="menu-title">果园故事</text>
						<text class="menu-subtitle">我们的使命和有机认证</text>
					</view>
				</view>
			</view>

			<view class="logout-section">
				<button class="logout-btn" @click="logout">
					<uni-icons type="logout" size="18" color="#404943"></uni-icons>
					<text>退出登录</text>
				</button>
			</view>
		</view>
	</view>
</template>

<script>
	import BASE_URL from '../../utils/config.js';
	import { getAvatarUrl } from '../../utils/image.js';
	
	export default {
		data() {
			return {
				userInfo: {},
				orderCounts: {
					pending: 0,
					shipping: 0,
					delivered: 0,
					review: 0,
					refund: 0
				}
			}
		},
		onShow() {
			this.loadUserInfo()
			this.loadOrderCounts()
			
			// 检测是否从支付成功页面过来
			this.checkPaySuccess()
		},
		onPullDownRefresh() {
			this.loadUserInfo()
			this.loadOrderCounts()
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 500)
		},
		methods: {
			loadUserInfo() {
				const user = uni.getStorageSync('user');
				if (user) {
					const avatar = getAvatarUrl(user.avatar);
					this.userInfo = {
						...user,
						avatar: avatar
					}
				} else {
					console.log('用户未登录')
				}
			},

			// 加载订单状态计数
			async loadOrderCounts() {
				const user = uni.getStorageSync('user')
				if (!user || !user.id) return

				try {
					const res = await this.$request.get(`/orders/statistics/${user.id}`)
					if (res && res.code === '200' && res.data) {
						this.orderCounts = {
							pending: res.data.unpaid || 0,
							shipping: res.data.unshipped || 0,
							delivered: res.data.unreceived || 0,
							review: res.data.unevaluated || 0,
							refund: res.data.refund || 0
						}
					}
				} catch (error) {
					console.error('获取订单统计失败:', error)
					this.orderCounts = { pending: 0, shipping: 0, delivered: 0, review: 0, refund: 0 }
				}
			},

			// 跳转到其他页面
			goUserInfo() {
				const user = uni.getStorageSync('user');
				if (!user || !user.id) {
					// 用户未登录，跳转到登录页面
					uni.navigateTo({
						url: '/pages/login/login'
					})
				} else {
					// 用户已登录，跳转到个人信息修改页面
					uni.navigateTo({
						url: '/pages/my/mydetail'
					})
				}
			},

			goAddressManage() {
				const user = uni.getStorageSync('user');
				if (!user || !user.id) {
					// 用户未登录，跳转到登录页面
					uni.navigateTo({
						url: '/pages/login/login'
					})
				} else {
					// 用户已登录，跳转到地址管理页面
					uni.navigateTo({
						url: '/pages/address/address'
					})
				}
			},

			// 检测是否从支付成功页面过来
			checkPaySuccess() {
				const paySuccessOrderNo = uni.getStorageSync('paySuccessOrderNo')
				const paySuccessTime = uni.getStorageSync('paySuccessTime')
				
				if (paySuccessOrderNo && paySuccessTime) {
					// 检查是否在5分钟内（避免过期数据）
					const now = new Date().getTime()
					if (now - paySuccessTime < 5 * 60 * 1000) {
						// 清除存储的标记
						uni.removeStorageSync('paySuccessOrderNo')
						uni.removeStorageSync('paySuccessTime')
						
						// 显示提示并跳转到订单列表
						uni.showToast({
							title: '支付成功！',
							icon: 'success',
							duration: 1500
						})
						
						setTimeout(() => {
							this.goOrders()
						}, 1600)
					} else {
						// 过期数据，清除
						uni.removeStorageSync('paySuccessOrderNo')
						uni.removeStorageSync('paySuccessTime')
					}
				}
			},

			goOrders() {
				uni.setStorageSync('orderStatus', '全部')
				uni.navigateTo({
					url: '/pages/order/order'
				})
			},

			goOrderByStatus(status) {
				uni.setStorageSync('orderStatus', status)
				uni.navigateTo({
					url: '/pages/order/order'
				})
			},

			goCoupons() {
				// 优惠券页面暂未开发
				uni.showToast({
					title: '优惠券功能暂未开放',
					icon: 'none'
				})
			},

			goFollowedShops() {
				const user = uni.getStorageSync('user')
				if (!user || !user.id) {
					uni.navigateTo({ url: '/pages/login/login' })
				} else {
					uni.navigateTo({ url: '/pages/user/followed-shops' })
				}
			},

			goFavorites() {
				const user = uni.getStorageSync('user');
				if (!user || !user.id) {
					// 用户未登录，跳转到登录页面
					uni.navigateTo({
						url: '/pages/login/login'
					})
				} else {
					// 用户已登录，跳转到收藏页面
					uni.navigateTo({
						url: '/pages/user/favorites'
					})
				}
			},

			goCommentCenter() {
				const user = uni.getStorageSync('user');
				if (!user || !user.id) {
					// 用户未登录，跳转到登录页面
					uni.navigateTo({
						url: '/pages/login/login'
					})
				} else {
					// 用户已登录，跳转到评价中心页面
					uni.navigateTo({
						url: '/pages/user/comment-center'
					})
				}
			},

			goSecurity() {
				const user = uni.getStorageSync('user');
				if (!user || !user.id) {
					// 用户未登录，跳转到登录页面
					uni.navigateTo({
						url: '/pages/login/login'
					})
				} else {
					// 用户已登录，跳转到安全设置页面
					uni.navigateTo({
						url: '/pages/user/security'
					})
				}
			},

			goAbout() {
				uni.navigateTo({
					url: '/pages/about/about'
				})
			},

			goHome() {
				uni.switchTab({
					url: '/pages/index/index'
				})
			},

			goCategory() {
				uni.switchTab({
					url: '/pages/category/category'
				})
			},

			goCart() {
				uni.switchTab({
					url: '/pages/cart/cart'
				})
			},

			// 退出登录
			logout() {
				uni.showModal({
					title: '确认退出',
					content: '确定要退出登录吗？',
					success: (res) => {
						if (res.confirm) {
							uni.removeStorageSync('user')
							uni.removeStorageSync('token')
							uni.reLaunch({
								url: '/pages/login/login'
							})
						}
					}
				})
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #fafaf5;
		padding-bottom: 48rpx;
	}

	/* 主内容区 */
	.main-content {
		padding: 0 24rpx;
		max-width: 1200rpx;
		margin: 0 auto;
	}

	/* 个人资料卡片 */
	.profile-section {
		margin-top: 48rpx;
		margin-bottom: 48rpx;
	}

	.profile-card {
		background-color: #ffffff;
		border-radius: 40rpx;
		padding: 32rpx;
		box-shadow: 0 8rpx 32rpx rgba(15, 82, 56, 0.04);
		position: relative;
		overflow: visible;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.avatar-container {
		position: absolute;
		top: -40rpx;
		left: 50%;
		transform: translateX(-50%);
		z-index: 2;
	}

	.avatar {
		width: 128rpx;
		height: 128rpx;
		border-radius: 50%;
		border: 8rpx solid #ffffff;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
	}

	.avatar-edit {
		position: absolute;
		bottom: 0;
		right: 0;
		width: 36rpx;
		height: 36rpx;
		background-color: #0f5238;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.2);
	}

	.profile-info {
		text-align: center;
		margin-top: 60rpx;
		margin-bottom: 24rpx;
		width: 100%;
	}

	.profile-name {
		font-size: 40rpx;
		font-weight: bold;
		color: #1a1c19;
		margin-bottom: 12rpx;
		font-family: 'Plus Jakarta Sans', sans-serif;
	}

	.profile-location {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
		margin-bottom: 20rpx;
	}

	.location-text {
		font-size: 24rpx;
		color: #404943;
	}

	.profile-tags {
		display: flex;
		justify-content: center;
		gap: 16rpx;
		flex-wrap: wrap;
	}

	.tag {
		padding: 8rpx 20rpx;
		border-radius: 50rpx;
		font-size: 20rpx;
		font-weight: bold;
		text-transform: uppercase;
		letter-spacing: 2rpx;
	}

	.tag.gold {
		background-color: #ffdbcf;
		color: #2e150b;
	}

	.tag.green {
		background-color: #b1f0ce;
		color: #0e5138;
	}

	.profile-stats {
		display: flex;
		justify-content: center;
		gap: 32rpx;
		width: 100%;
		margin-top: 24rpx;
	}

	.stat-item {
		text-align: center;
		min-width: 160rpx;
		padding: 24rpx;
		background-color: #f4f4ef;
		border-radius: 24rpx;
	}

	.stat-value {
		display: block;
		font-size: 32rpx;
		font-weight: bold;
		margin-bottom: 4rpx;
		font-family: 'Plus Jakarta Sans', sans-serif;
	}

	.stat-value {
		color: #0f5238;
	}

	.stat-item:nth-child(2) .stat-value {
		color: #723800;
	}

	.stat-label {
		font-size: 20rpx;
		color: #404943;
		text-transform: uppercase;
		letter-spacing: 2rpx;
	}

	/* 我的订单 */
	.orders-section {
		margin-bottom: 48rpx;
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: flex-end;
		margin-bottom: 24rpx;
	}

	.section-title {
		font-size: 32rpx;
		font-weight: bold;
		color: #1a1c19;
		font-family: 'Plus Jakarta Sans', sans-serif;
	}

	.section-more {
		font-size: 24rpx;
		color: #0f5238;
		font-weight: bold;
		text-decoration: underline;
	}

	.order-stats {
		display: flex;
		gap: 24rpx;
		overflow-x: auto;
		padding-bottom: 24rpx;
		scrollbar-width: none;
		-ms-overflow-style: none;
	}

	.order-stats::-webkit-scrollbar {
		display: none;
	}

	.order-stat-item {
		flex: 0 0 144rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 16rpx;
		padding: 16rpx 0;
	}

	.order-stat-icon {
		width: 96rpx;
		height: 96rpx;
		border-radius: 24rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;
		transition: transform 0.2s;
	}

	.order-stat-icon:active {
		transform: scale(0.95);
	}

	.order-stat-icon.pending {
		background-color: transparent;
	}

	.order-stat-icon.shipping {
		background-color: transparent;
	}

	.order-stat-icon.delivered {
		background-color: transparent;
	}

	.order-stat-icon.review {
		background-color: transparent;
	}

	.order-stat-icon.refund {
		background-color: transparent;
	}

	.order-stat-image {
		width: 48rpx;
		height: 48rpx;
		object-fit: contain;
	}

	.order-stat-badge {
		position: absolute;
		top: -8rpx;
		right: -8rpx;
		width: 32rpx;
		height: 32rpx;
		background-color: #723800;
		color: #ffffff;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 16rpx;
		font-weight: bold;
	}

	.order-stat-label {
		font-size: 20rpx;
		color: #404943;
		text-transform: uppercase;
		letter-spacing: 2rpx;
		font-weight: bold;
	}

	/* 功能菜单 */
	.menu-section {
		margin-bottom: 48rpx;
	}

	.menu-list {
		display: flex;
		flex-direction: column;
		gap: 24rpx;
	}

	.menu-item {
		background-color: #ffffff;
		border-radius: 24rpx;
		padding: 32rpx;
		box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.02);
		border: 1rpx solid rgba(191, 201, 193, 0.1);
		display: flex;
		align-items: center;
		gap: 24rpx;
		position: relative;
		width: 100%;
	}

	.menu-item::after {
		content: '>';
		margin-left: auto;
		color: #c0c4c1;
		font-size: 28rpx;
		font-weight: bold;
		flex-shrink: 0;
	}

	.menu-icon {
		width: 64rpx;
		height: 64rpx;
		border-radius: 16rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.menu-icon.location {
		background-color: #f0fdf4;
	}

	.menu-icon.coupon {
		background-color: #fffbeb;
	}

	.menu-icon.security {
		background-color: #f9fafb;
	}

	.menu-icon.favorite {
		background-color: #fffbeb;
	}

	.menu-icon.followed {
		background-color: #fef2f2;
	}

	.menu-icon.comment {
				background-color: #f5f3ff;
			}

			.menu-icon.about {
		background-color: #f0fdf4;
	}

	.menu-title {
		font-size: 28rpx;
		font-weight: bold;
		color: #1a1c19;
		margin-bottom: 4rpx;
	}

	.menu-subtitle {
		font-size: 20rpx;
		color: #404943;
		line-height: 1.4;
	}

	/* 退出登录 */
	.logout-section {
		display: flex;
		justify-content: center;
		margin-bottom: 32rpx;
	}

	.logout-btn {
		display: flex;
		align-items: center;
		gap: 16rpx;
		padding: 24rpx 48rpx;
		background-color: #e8e8e3;
		color: #404943;
		border: none;
		border-radius: 24rpx;
		font-size: 28rpx;
		font-weight: bold;
		transition: all 0.3s;
	}

	.logout-btn:active {
		background-color: #ffdad6;
		color: #93000a;
	}


</style>