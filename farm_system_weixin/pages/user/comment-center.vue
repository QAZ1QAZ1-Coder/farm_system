<template>
	<view class="container">
		<!-- 加载状-->
		<view v-if="loading" class="loading-state">
			<uni-icons type="spinner" size="48" color="#0f5238" animation="spin"></uni-icons>
			<text class="loading-text">加载..</text>
		</view>
		
		<!-- 内容区域 -->
		<view v-else>
			<!-- 用户信息 -->
			<view class="profile-header">
				<div class="avatar-container">
					<image :src="getAvatarUrl(userInfo.avatar)" mode="aspectFill" class="avatar" @error="onAvatarError"></image>
				</div>
				<text class="user-name">{{ userInfo.username || userInfo.name || '用户' }}</text>
				<text class="user-stats">被浏{{ totalViewCount }} | 获赞 {{ totalLikeCount }}</text>
			</view>
			
			<!-- 评价统计 -->
			<view class="stats-section">
				<view class="stat-item" @click="switchTab('pending')">
					<text class="stat-number">{{ pendingCount }}</text>
					<text class="stat-label">待评价</text>
				</view>
				<view class="stat-divider"></view>
				<view class="stat-item" @click="switchTab('completed')">
					<text class="stat-number">{{ completedCount }}</text>
					<text class="stat-label">全部</text>
				</view>
			</view>
			
			<!-- 评价列表 -->
			<view class="review-list">
				<!-- 已评价列-->
				<view v-if="activeTab === 'completed' && completedComments.length > 0">
					<view class="month-group">
						<view class="month-header">
							<view class="month-indicator"></view>
							<text class="month-text">{{ currentMonth }}</text>
						</view>
						<view class="review-items">
							<view class="review-card" v-for="(comment, index) in completedComments" :key="comment.id">
								<view class="review-content">
									<view class="review-header">
										<image :src="getAvatarUrl(comment.userAvatar)" mode="aspectFill" class="comment-user-avatar" @error="onCommentAvatarError($event, comment)"></image>
										<view class="review-meta">
											<text class="comment-username">{{ comment.userName || '用户' }}</text>
											<view class="meta-row">
												<text class="comment-type">{{ comment.isAnonymous ? '匿名评价' : '公开评价' }}</text>
												<text class="rating-label">商品评分</text>
												<view class="rating-stars">
													<uni-icons 
														v-for="n in 5" 
														:key="n"
														type="star-filled" 
														size="14" 
														:color="n <= (comment.rating || 5) ? '#e9c46a' : '#e0e0e0'"
													></uni-icons>
												</view>
											</view>
										</view>
										<text class="comment-date">{{ formatDate(comment.createTime) }}</text>
										<view class="more-menu" @click="toggleMenu(index)">
											<uni-icons type="more" size="24" color="#707973"></uni-icons>
										</view>
									</view>
									<text class="review-text">{{ comment.content }}</text>
									<view class="goods-info" @click="goToGoodsDetail(comment.goodsId)">
										<image :src="getImageUrl(comment.goodsImg)" mode="aspectFill" class="goods-image"></image>
										<view class="goods-details">
											<text class="goods-name">{{ comment.goodsName }}</text>
											<text class="goods-price">¥{{ comment.price }}</text>
										</view>
										<uni-icons type="right" size="20" color="#c7c7c7"></uni-icons>
									</view>
									<view class="review-footer">
									<view class="view-count">
										<uni-icons type="eye" size="14" color="#c7c7c7"></uni-icons>
										<text>浏览 {{ comment.viewCount || 0 }}次</text>
									</view>
									<view class="interaction-buttons">
										<view class="interaction-btn" @click="toggleLike(comment)">
											<uni-icons 
												:type="comment.isLiked ? 'heart-filled' : 'heart'" 
												size="20" 
												:color="comment.isLiked ? '#e76f51' : '#c7c7c7'"
											></uni-icons>
											<text :class="{ 'liked': comment.isLiked }">
												{{ comment.likeCount || 0 }}
											</text>
										</view>
										<view class="interaction-btn" @click="toggleCommentInput(comment)">
											<uni-icons type="chat" size="20" color="#c7c7c7"></uni-icons>
											<text>{{ comment.commentCount || 0 }}</text>
										</view>
									</view>
								</view>
								
								<!-- 评论输入-->
								<view v-if="showCommentInput === comment.id" class="comment-input-container">
									<textarea 
										v-model="commentReplyMap[comment.id]" 
										placeholder="写下你的评论..."
										class="comment-input"
									></textarea>
									<view class="comment-input-actions">
										<button class="cancel-btn" @click="toggleCommentInput(null)">取消</button>
					<button class="send-btn" @click="sendComment(comment)" :disabled="!commentReplyMap[comment.id] || commentReplyMap[comment.id].trim() === ''">发送</button>
									</view>
								</view>
								
								<!-- 追评列表 -->
								<view v-if="comment.appendList && comment.appendList.length > 0" class="append-list">
									<view v-for="append in comment.appendList" :key="append.id" class="append-item">
										<image :src="getAvatarUrl(append.userAvatar || comment.userAvatar)" mode="aspectFill" class="append-avatar" @error="onAvatarError"></image>
										<view class="append-content">
											<text class="append-author">{{ append.userName || comment.userName || '用户' }}</text>
											<text class="append-text">{{ append.content }}</text>
											<text class="append-time">{{ formatDate(append.createTime) }}</text>
											<view v-if="append.images" class="append-images">
												<image 
													v-for="(img, imgIndex) in append.images.split(',')" 
													:key="imgIndex" 
													:src="getImageUrl(img)" 
													mode="aspectFill" 
													class="append-image"
												></image>
											</view>
										</view>
									</view>
								</view>
								
								<!-- 评论列表 -->
								<view v-if="comment.replyList && comment.replyList.length > 0" class="reply-list">
									<view v-for="reply in comment.replyList" :key="reply.id" class="reply-item">
										<image :src="getAvatarUrl(reply.userAvatar)" mode="aspectFill" class="reply-avatar" @error="onAvatarError"></image>
										<view class="reply-content">
											<text class="reply-author">{{ reply.userName || '用户' }}</text>
											<text class="reply-text">{{ reply.content }}</text>
											<text class="reply-time">{{ formatDate(reply.createTime) }}</text>
										</view>
									</view>
								</view>
								</view>
								
								<!-- 更多菜单 -->
								<view v-if="showMenuIndex === index" class="menu-popup">
									<view class="menu-item" @click="toggleAnonymous(comment)">
										<text>{{ comment.isAnonymous ? '取消匿名' : '设为匿名' }}</text>
									</view>
									<view class="menu-divider"></view>
									<view class="menu-item" @click="toggleMenu(-1)">
										<text>关闭</text>
									</view>
								</view>
							</view>
						</view>
					</view>
				</view>
				
				<!-- 待评价列-->
				<view v-if="activeTab === 'pending' && pendingComments.length > 0">
					<view class="month-group">
						<view class="month-header">
							<view class="month-indicator"></view>
							<text class="month-text">{{ currentMonth }}</text>
						</view>
						<view class="review-items">
							<view class="review-card" v-for="item in pendingComments" :key="item.id" @click="goToComment(item)">
								<view class="review-content">
									<view class="goods-info" @click="goToGoodsDetail(item.goodsId)">
										<image :src="getImageUrl(item.goodsImg)" mode="aspectFill" class="goods-image"></image>
										<view class="goods-details">
											<text class="goods-name">{{ item.goodsName }}</text>
											<text class="goods-price">¥{{ item.price }}</text>
										</view>
										<uni-icons type="right" size="20" color="#c7c7c7"></uni-icons>
									</view>
									<view class="review-footer">
										<view class="view-count">
											<text>待评价</text>
										</view>
										<button class="comment-button" @click.stop="goToComment(item)">
											<text>去评价</text>
										</button>
									</view>
								</view>
							</view>
						</view>
					</view>
				</view>
				
				<!-- 空状态 -->
				<view class="empty-state" v-if="(activeTab === 'pending' && pendingComments.length === 0) || (activeTab === 'completed' && completedComments.length === 0)">
					<uni-icons type="chat" size="80" color="#c7c7c7"></uni-icons>
					<text class="empty-text">{{ activeTab === 'pending' ? '暂无待评价订单' : '暂无评价记录' }}</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import BASE_URL from '../../utils/config.js'
import { getImageUrl, getAvatarUrl } from '../../utils/image.js'

export default {
	data() {
		return {
			activeTab: 'completed',
			pendingCount: 0,
			completedCount: 0,
			totalViewCount: 0,
			totalLikeCount: 0,
			userInfo: {
				username: '',
				name: '',
				viewCount: 0,
				likeCount: 0,
				avatar: ''
			},
			pendingComments: [],
			completedComments: [],
			loading: true,
			showMenuIndex: -1,
			showCommentInput: null,
			commentReplyMap: {}
		}
	},
	computed: {
		currentMonth() {
			const date = new Date()
			const month = String(date.getMonth() + 1).padStart(2, '0')
			const nextMonth = String((date.getMonth() + 2) % 12 || 12).padStart(2, '0')
			return `${month}/${nextMonth}月`
		}
	},
	onLoad() {
		this.loadData()
	},

	onShow() {
		// 当页面显示时刷新所有数据，确保待评价和已评价列表都正确更新
		this.refreshAllData()
	},

	methods: {
		async refreshAllData() {
			this.loading = true
			try {
				await this.getUserInfo()
				await this.getCommentStats()
				// 同时加载待评价和已评价列表，确保数据实时更新
				await Promise.all([
					this.getPendingComments(),
					this.getCompletedComments()
				])
			} catch (error) {
				console.error('加载数据失败:', error)
				uni.showToast({ title: '网络错误，请重试', icon: 'none' })
			} finally {
				this.loading = false
			}
		},
		async loadData() {
			this.loading = true
			try {
				await this.getUserInfo()
				await this.getCommentStats()
				if (this.activeTab === 'completed') {
					await this.getCompletedComments()
				} else {
					await this.getPendingComments()
				}
			} catch (error) {
				console.error('加载数据失败:', error)
				uni.showToast({ title: '网络错误，请重试', icon: 'none' })
			} finally {
				this.loading = false
			}
		},

		async getUserInfo() {
			const user = uni.getStorageSync('user') || {}
			if (user.id) {
				try {
					const res = await this.$request.get('/user/info', { id: user.id })
					if (res.code === '200') {
						this.userInfo = res.data || {
							username: user.username || '用户',
							name: user.name || '',
							viewCount: 0,
							likeCount: 0,
							avatar: ''
						}
					} else {
						uni.showToast({ title: '网络错误', icon: 'none' })
						this.userInfo = {
							username: user.username || '用户',
							name: user.name || '',
							viewCount: 0,
							likeCount: 0,
							avatar: ''
						}
					}
				} catch (error) {
					console.error('获取用户信息失败:', error)
					uni.showToast({ title: '网络错误', icon: 'none' })
					this.userInfo = {
						username: user.username || '用户',
						name: user.name || '',
						viewCount: 0,
						likeCount: 0,
						avatar: ''
					}
				}
			} else {
				uni.showToast({ title: '请先登录', icon: 'none' })
				setTimeout(() => {
					uni.navigateBack()
				}, 1500)
			}
		},

		async getCommentStats() {
			const user = uni.getStorageSync('user') || {}
			if (user.id) {
				try {
					const res = await this.$request.get('/comment/stats', { userId: user.id })
					if (res.code === '200') {
						this.pendingCount = res.data.pendingCount || 0
						this.completedCount = res.data.completedCount || 0
						this.totalViewCount = res.data.totalViewCount || 0
						this.totalLikeCount = res.data.totalLikeCount || 0
					}
				} catch (error) {
					console.error('获取评价统计失败:', error)
				}
			}
		},

		async getPendingComments() {
			const user = uni.getStorageSync('user') || {}
			if (user.id) {
				try {
					const res = await this.$request.get('/comment/pending', { userId: user.id })
					if (res.code === '200') {
						this.pendingComments = res.data || []
					}
				} catch (error) {
					console.error('获取待评价列表失败', error)
					this.pendingComments = []
				}
			}
		},

		async getCompletedComments() {
			const user = uni.getStorageSync('user') || {}
			if (user.id) {
				try {
					const res = await this.$request.get('/comment/completed', { userId: user.id })
					if (res.code === '200') {
						this.completedComments = res.data || []
						for (const comment of this.completedComments) {
							if (comment.id) {
								this.incrementViewCount(comment.id)
							}
						}
						this.getCommentStats()
					}
				} catch (error) {
					console.error('获取已评价列表失败', error)
					this.completedComments = []
				}
			}
		},

		getImageUrl,
		getAvatarUrl,

		switchTab(tab) {
			if (tab === 'pending') {
				// 点击待评价标签时，跳转到订单中的待评价页面
				// 使用本地存储传递状态信息，因为 uni.switchTab 不支持传递参数
				uni.setStorageSync('orderActiveStatus', '已完成');
				uni.navigateTo({
					url: '/pages/order/order'
				})
			} else {
				// 点击已评价标签时，切换到已评价列表
				this.activeTab = tab
				this.getCompletedComments()
			}
		},

		async loadPendingAndNavigate() {
			try {
				await this.getPendingComments()
				if (this.pendingComments.length > 0) {
					// 跳转到第一个待评价商品的评价页面
					this.goToComment(this.pendingComments[0])
				} else {
					// 如果没有待评价商品，切换到待评价标签
					this.activeTab = 'pending'
					uni.showToast({ title: '暂无待评价商品', icon: 'none' })
				}
			} catch (error) {
				console.error('加载待评价列表失败', error)
				uni.showToast({ title: '网络错误', icon: 'none' })
			}
		},

		goToGoodsDetail(goodsId) {
			uni.navigateTo({
				url: `/pages/product/detail?id=${goodsId}`
			})
		},

		goToComment(item) {
			if (!item) {
				uni.showToast({ title: '商品信息获取失败', icon: 'none' })
				return
			}
			const orderId = item.orderId || item.id || item.order_id
			const goodsId = item.goodsId || item.goods_id
			uni.navigateTo({
				url: `/pages/comment/publish?orderId=${orderId}&goodsId=${goodsId}&goodsName=${encodeURIComponent(item.goodsName || '')}&goodsImg=${encodeURIComponent(item.goodsImg || '')}&price=${item.price || 0}`
			})
		},

		toggleMenu(index) {
		if (this.showMenuIndex === index) {
			this.showMenuIndex = -1
		} else {
			this.showMenuIndex = index
		}
	},

	toggleAnonymous(comment) {
		try {
			// 这里应该调用后端接口来切换匿名状态
			// 暂时先在前端模拟切换
			comment.isAnonymous = !comment.isAnonymous
			uni.showToast({
				title: comment.isAnonymous ? '已设为匿名' : '已取消匿名',
				icon: 'success'
			})
			this.showMenuIndex = -1
		} catch (error) {
			console.error('切换匿名状态失败', error)
			uni.showToast({
				title: '操作失败',
				icon: 'none'
			})
		}
	},

	formatDate(dateStr) {
			if (!dateStr) return ''
			if (typeof dateStr === 'string' && dateStr.includes('T')) {
				return dateStr.split('T')[0]
			}
			let date
			try {
				date = new Date(dateStr)
				if (isNaN(date.getTime())) {
					if (dateStr && dateStr.includes('/')) {
						const parts = dateStr.split(' ')[0].split('/')
						if (parts.length === 3) {
							date = new Date(parts[0], parts[1] - 1, parts[2])
						}
					}
				}
				if (isNaN(date.getTime())) return dateStr
			} catch (e) {
				return dateStr || ''
			}
			const year = date.getFullYear()
			const month = String(date.getMonth() + 1).padStart(2, '0')
			const day = String(date.getDate()).padStart(2, '0')
			return `${year}-${month}-${day}`
		},

	toggleLike(comment) {
		const user = uni.getStorageSync('user') || {}
		if (!user.id) {
			uni.showToast({ title: '请先登录', icon: 'none' })
			return
		}

		this.$request.post('/comment/toggleLike', {
			commentId: comment.id,
			userId: user.id
		}).then(res => {
			if (res.code === '200' && res.data) {
				comment.isLiked = res.data.isLiked
				comment.likeCount = res.data.likeCount || 0
				this.getCommentStats()
			}
		}).catch(error => {
			console.error('切换点赞状态失败', error)
			uni.showToast({ title: '操作失败', icon: 'none' })
		})
	},

	toggleCommentInput(comment) {
			// 如果传入null，关闭输入框
			if (!comment || !comment.id) {
				this.showCommentInput = null
				return
			}
			if (this.showCommentInput === comment.id) {
				this.showCommentInput = null
			} else {
				this.showCommentInput = comment.id
				// 初始化回复内容
				if (!this.commentReplyMap[comment.id]) {
					this.commentReplyMap[comment.id] = ''
				}
			}
		},

	sendComment(comment) {
			console.log('发送评论按钮被点击', comment)
			const user = uni.getStorageSync('user') || {}
			console.log('用户信息:', user)
			if (!user.id) {
				uni.showToast({ title: '请先登录', icon: 'none' })
				return
			}

			const content = this.commentReplyMap[comment.id]
			console.log('评论内容:', content)
			if (!content || content.trim() === '') {
				uni.showToast({ title: '请输入评论内容', icon: 'none' })
				return
			}

			try {
				// 调用后端API添加评论回复
				console.log('准备发送评论', {
					userId: user.id,
					parentId: comment.id,
					content: content.trim(),
					isAnonymous: false
				})
				this.$request.post('/comment/reply', {
					userId: user.id,
					parentId: comment.id,
					content: content.trim(),
					isAnonymous: false
				}).then(res => {
					if (res.code === '200') {
						this.getCompletedComments()
						this.getCommentStats()
						this.commentReplyMap[comment.id] = ''
						this.showCommentInput = null
						uni.showToast({ title: '评论成功', icon: 'success' })
					} else {
						uni.showToast({ title: res.msg || '评论失败', icon: 'none' })
					}
				}).catch(error => {
					console.error('评论发送失', error)
					uni.showToast({ title: '网络错误', icon: 'none' })
				})
			} catch (error) {
				console.error('发送评论失', error)
				uni.showToast({ title: '操作失败', icon: 'none' })
			}
		},

	incrementViewCount(commentId) {
		this.$request.post('/comment/view', {
			commentId: commentId
		}).then(res => {
			if (res.code === '200') {
				const comment = this.completedComments.find(c => c.id === commentId)
				if (comment) {
					comment.viewCount = (comment.viewCount || 0) + 1
				}
			}
		}).catch(error => {
			console.error('增加浏览量失', error)
		})
	},

	onAvatarError(e) {
		e.detail.src = '/static/images/default-avatar.png'
	},

	onCommentAvatarError(e, comment) {
		e.detail.src = '/static/images/default-avatar.png'
		comment.userAvatar = ''
	}
	}
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background: #fafaf5;
}

.loading-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 200rpx 0;
}

.loading-text {
	margin-top: 20rpx;
	font-size: 28rpx;
	color: #0f5238;
}

/* 个人资料头部 */
.profile-header {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 80rpx 0 40rpx;
	background: #fafaf5;
}

.avatar-container {
	position: relative;
	margin-bottom: 16rpx;
}

.avatar {
	width: 160rpx;
	height: 160rpx;
	border-radius: 50%;
	border: 8rpx solid #ffffff;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
}

.user-name {
	font-size: 32rpx;
	font-weight: 800;
	color: #1a1c19;
	margin-bottom: 8rpx;
}

.user-stats {
	font-size: 24rpx;
	color: #707973;
}

/* 统计区域 */
.stats-section {
	display: flex;
	background: #ffffff;
	margin: 0 30rpx -20rpx;
	border-radius: 24rpx;
	box-shadow: 0 8rpx 32rpx rgba(15, 82, 56, 0.06);
	overflow: hidden;
}

.stat-item {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 48rpx 0;
	cursor: pointer;
	transition: all 0.3s ease;
}

.stat-item:active {
	transform: scale(0.98);
}

.stat-number {
	font-size: 48rpx;
	font-weight: 800;
	color: #0f5238;
	margin-bottom: 8rpx;
}

.stat-label {
	font-size: 24rpx;
	color: #707973;
	text-transform: uppercase;
	letter-spacing: 2rpx;
}

.stat-divider {
	width: 2rpx;
	background: #e8efe9;
	margin: 24rpx 0;
}

/* 评价列表 */
.review-list {
	padding: 40rpx 30rpx 100rpx;
}

.month-group {
	margin-bottom: 60rpx;
}

.month-header {
	display: flex;
	align-items: center;
	margin-bottom: 32rpx;
}

.month-indicator {
	width: 8rpx;
	height: 8rpx;
	border-radius: 50%;
	background: #0f5238;
	margin-right: 12rpx;
}

.month-text {
	font-size: 24rpx;
	font-weight: 700;
	color: #707973;
	text-transform: uppercase;
	letter-spacing: 4rpx;
}

.review-items {
	display: flex;
	flex-direction: column;
	gap: 24rpx;
}

.review-card {
	background: #ffffff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.02);
	overflow: hidden;
	transition: transform 0.2s ease;
}

.review-card:active {
	transform: scale(0.99);
}

.review-content {
	padding: 40rpx;
}

.review-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 24rpx;
}

.comment-user-avatar {
	width: 64rpx;
	height: 64rpx;
	border-radius: 50%;
	margin-right: 16rpx;
	flex-shrink: 0;
}

.comment-username {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	margin-right: 12rpx;
}

.review-meta {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}

.meta-row {
	display: flex;
	align-items: center;
	gap: 12rpx;
}

.comment-date {
	font-size: 20rpx;
	color: #707973;
	margin: 0 16rpx;
}

.more-menu {
	cursor: pointer;
}

.review-card {
	position: relative;
	background: #ffffff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.02);
	overflow: hidden;
	transition: transform 0.2s ease;
}

.menu-popup {
	position: absolute;
	top: 80rpx;
	right: 20rpx;
	background: #ffffff;
	border-radius: 16rpx;
	box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.1);
	z-index: 100;
	min-width: 200rpx;
}

.menu-item {
	padding: 24rpx;
	text-align: center;
	cursor: pointer;
	font-size: 24rpx;
	color: #1a1c19;
}

.menu-item:active {
	background: #fafaf5;
}

.menu-divider {
	height: 2rpx;
	background: #e8efe9;
	margin: 0 24rpx;
}

.reply-button {
	margin-right: 20rpx;
}

.review-footer {
	display: flex;
	justify-content: space-between;
	align-items: center;
	flex-wrap: wrap;
	gap: 16rpx;
}

.interaction-buttons {
	display: flex;
	align-items: center;
	gap: 24rpx;
}

.interaction-btn {
	display: flex;
	align-items: center;
	gap: 8rpx;
	cursor: pointer;
	font-size: 20rpx;
	color: #707973;
	padding: 8rpx 12rpx;
	border-radius: 16rpx;
	transition: all 0.2s ease;
}

.interaction-btn:active {
	background: #fafaf5;
}

.interaction-btn .liked {
	color: #e76f51;
}

.comment-input-container {
	margin-top: 24rpx;
	padding: 24rpx;
	background: #fafaf5;
	border-radius: 16rpx;
}

.comment-input {
	width: 100%;
	min-height: 120rpx;
	padding: 16rpx;
	background: #ffffff;
	border: 2rpx solid #e8efe9;
	border-radius: 12rpx;
	font-size: 24rpx;
	color: #1a1c19;
	resize: none;
	box-sizing: border-box;
}

.comment-input-actions {
	display: flex;
	justify-content: flex-end;
	gap: 16rpx;
	margin-top: 16rpx;
}

.cancel-btn {
	padding: 12rpx 24rpx;
	background: #ffffff;
	color: #707973;
	font-size: 24rpx;
	border: 2rpx solid #e8efe9;
	border-radius: 8rpx;
}

.send-btn {
	padding: 12rpx 24rpx;
	background: #0f5238;
	color: #ffffff;
	font-size: 24rpx;
	border: none;
	border-radius: 8rpx;
}

.send-btn:disabled {
	background: #c7c7c7;
	color: #ffffff;
	cursor: not-allowed;
}

.append-list {
	margin-top: 24rpx;
	padding-top: 24rpx;
	border-top: 2rpx solid #e8efe9;
}

.append-item {
	display: flex;
	gap: 16rpx;
	margin-bottom: 16rpx;
}

.append-avatar {
	width: 48rpx;
	height: 48rpx;
	border-radius: 50%;
}

.append-content {
	flex: 1;
}

.append-author {
	display: block;
	font-size: 20rpx;
	font-weight: 700;
	color: #1a1c19;
	margin-bottom: 8rpx;
}

.append-text {
	display: block;
	font-size: 22rpx;
	color: #1a1c19;
	margin-bottom: 8rpx;
	line-height: 1.4;
}

.append-time {
	display: block;
	font-size: 18rpx;
	color: #707973;
	margin-bottom: 12rpx;
}

.append-images {
	display: flex;
	gap: 12rpx;
	margin-top: 12rpx;
}

.append-image {
	width: 120rpx;
	height: 120rpx;
	border-radius: 8rpx;
}

.reply-list {
	margin-top: 24rpx;
	padding-top: 24rpx;
	border-top: 2rpx solid #e8efe9;
}

.reply-item {
	display: flex;
	gap: 16rpx;
	margin-bottom: 16rpx;
}

.reply-avatar {
	width: 48rpx;
	height: 48rpx;
	border-radius: 50%;
}

.reply-content {
	flex: 1;
}

.reply-author {
	display: block;
	font-size: 20rpx;
	font-weight: 700;
	color: #1a1c19;
	margin-bottom: 8rpx;
}

.reply-text {
	display: block;
	font-size: 22rpx;
	color: #1a1c19;
	margin-bottom: 8rpx;
	line-height: 1.4;
}

.reply-time {
	display: block;
	font-size: 18rpx;
	color: #707973;
}

.comment-type {
	font-size: 20rpx;
	font-weight: 700;
	color: #0f5238;
	background: rgba(15, 82, 56, 0.1);
	padding: 4rpx 12rpx;
	border-radius: 8rpx;
	text-transform: uppercase;
	letter-spacing: 2rpx;
}

.rating-label {
	font-size: 20rpx;
	font-weight: 700;
	color: #707973;
}

.rating-stars {
	display: flex;
	gap: 4rpx;
}

.review-text {
	font-size: 28rpx;
	color: #1a1c19;
	line-height: 1.6;
	margin-bottom: 32rpx;
}

.goods-info {
	display: flex;
	align-items: center;
	gap: 24rpx;
	background: #fafaf5;
	padding: 24rpx;
	border-radius: 16rpx;
	margin-bottom: 24rpx;
	cursor: pointer;
}

.goods-image {
	width: 128rpx;
	height: 128rpx;
	border-radius: 12rpx;
	flex-shrink: 0;
}

.goods-details {
	flex: 1;
	min-width: 0;
}

.goods-name {
	display: block;
	font-size: 26rpx;
	font-weight: 700;
	color: #1a1c19;
	margin-bottom: 8rpx;
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
}

.goods-price {
	font-size: 24rpx;
	font-weight: 800;
	color: #e07a5f;
}

.review-footer {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.view-count {
	display: flex;
	align-items: center;
	gap: 8rpx;
	font-size: 20rpx;
	font-weight: 700;
	color: rgba(112, 121, 115, 0.6);
	text-transform: uppercase;
	letter-spacing: 2rpx;
}

.reply-button {
	display: flex;
	align-items: center;
	gap: 8rpx;
	font-size: 20rpx;
	font-weight: 700;
	color: #0f5238;
	background: transparent;
	border: 2rpx solid rgba(15, 82, 56, 0.2);
	border-radius: 24rpx;
	padding: 8rpx 24rpx;
	transition: all 0.3s ease;
}

.reply-button:active {
	background: rgba(15, 82, 56, 0.05);
}

.comment-button {
	display: flex;
	align-items: center;
	gap: 8rpx;
	font-size: 20rpx;
	font-weight: 700;
	color: #ffffff;
	background: #0f5238;
	border: none;
	border-radius: 24rpx;
	padding: 8rpx 24rpx;
	transition: all 0.3s ease;
}

.comment-button:active {
	background: #0d4630;
}

/* 空状*/
.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 120rpx 60rpx;
	background: #ffffff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.02);
}

.empty-text {
	margin-top: 24rpx;
	font-size: 28rpx;
	color: #707973;
}
</style>