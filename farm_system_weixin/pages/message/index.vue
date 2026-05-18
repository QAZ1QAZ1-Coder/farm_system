<template>
	<view class="container">
		<!-- 顶部区域 -->
		<view class="header">
			<view class="header-left">
				<text class="header-title">消息中心</text>
				<view class="unread-badge" v-if="unreadCount > 0">
					<text class="unread-text">{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
				</view>
			</view>
			<view class="header-right">
				<!-- 编辑模式：显示取消和删除按钮 -->
				<template v-if="isEditMode">
					<view class="header-btn cancel-btn" @click="cancelEdit">
						<text class="btn-text">取消</text>
					</view>
					<view class="header-btn delete-btn" @click="batchDelete" :class="{ disabled: selectedIds.length === 0 }">
						<uni-icons type="trash" size="16" :color="selectedIds.length > 0 ? '#e74c3c' : '#9ca396'"></uni-icons>
						<text class="btn-text" :style="{ color: selectedIds.length > 0 ? '#e74c3c' : '#9ca396' }">删除({{ selectedIds.length }})</text>
					</view>
				</template>
				<!-- 正常模式：显示全部已读和管理按钮 -->
				<template v-else>
					<view class="header-btn" @click="handleMarkAllRead" v-if="unreadCount > 0">
						<text class="mark-all-btn">全部已读</text>
					</view>
					<view class="header-btn manage-btn" @click="toggleEditMode">
						<uni-icons type="compose" size="18" color="#0f5238"></uni-icons>
						<text class="manage-text">管理</text>
					</view>
				</template>
			</view>
		</view>

		<!-- 消息分类 -->
		<scroll-view class="category-scroll" scroll-x="true" show-scrollbar="false">
			<view class="category-list">
				<view
					class="category-item"
					:class="{ active: currentType === item.value }"
					v-for="item in categories"
					:key="item.value"
					@click="switchCategory(item.value)"
				>
					<text class="category-text">{{ item.label }}</text>
				</view>
			</view>
		</scroll-view>

		<!-- 骨架屏 -->
		<view class="skeleton-wrap" v-if="loading && messageList.length === 0">
			<view class="skeleton-card" v-for="i in 5" :key="i">
				<view class="skeleton-icon"></view>
				<view class="skeleton-content">
					<view class="skeleton-title"></view>
					<view class="skeleton-desc"></view>
					<view class="skeleton-desc short"></view>
				</view>
			</view>
		</view>

		<!-- 消息列表 -->
		<view class="message-list" v-else>
			<!-- 空状态 -->
			<view class="empty-state" v-if="!loading && messageList.length === 0">
				<view class="empty-icon">
					<uni-icons type="notification" size="64" color="#c8d6c0"></uni-icons>
				</view>
				<text class="empty-title">暂无消息</text>
				<text class="empty-desc">您的消息列表空空如也</text>
			</view>

			<!-- 消息卡片 -->
			<view
				class="message-card"
				:class="{ unread: item.isRead === 0, 'edit-mode': isEditMode }"
				v-for="item in messageList"
				:key="item.id"
				@click="isEditMode ? toggleSelect(item) : goToDetail(item)"
			>
				<!-- 编辑模式：显示复选框 -->
				<view class="card-checkbox" v-if="isEditMode" @click.stop="toggleSelect(item)">
					<view class="checkbox" :class="{ checked: selectedIds.includes(item.id) }">
						<uni-icons v-if="selectedIds.includes(item.id)" type="checkmarkempty" size="14" color="#ffffff"></uni-icons>
					</view>
				</view>
				
				<view class="card-icon" :class="getIconClass(item.type)">
					<uni-icons :type="getIconType(item.type)" size="22" :color="getIconColor(item.type)"></uni-icons>
				</view>
				<view class="card-content">
					<view class="card-header">
						<text class="card-title">{{ item.title }}</text>
						<view class="unread-dot" v-if="item.isRead === 0"></view>
					</view>
					<text class="card-desc">{{ item.content }}</text>
					<view class="card-footer">
						<text class="card-type">{{ item.typeDesc }}</text>
						<text class="card-time">{{ formatTime(item.createTime) }}</text>
					</view>
				</view>
			</view>

			<!-- 加载更多 -->
			<view class="load-more" v-if="messageList.length > 0">
				<uni-load-more :status="loadMoreStatus" />
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getMessageList, getUnreadCount, markAllRead, deleteMessage, markMessageRead } from '@/api/message.js'

// 消息分类列表
const categories = [
	{ label: '全部', value: '' },
	{ label: '订单物流', value: 'ORDER' },
	{ label: '平台活动', value: 'ACTIVITY' },
	{ label: '系统通知', value: 'SYSTEM' },
	{ label: '助农公告', value: 'NOTICE' }
]

const currentType = ref('')
const messageList = ref([])
const unreadCount = ref(0)
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const hasMore = ref(true)
const loadMoreStatus = ref('more')
const total = ref(0)

// 编辑模式相关
const isEditMode = ref(false)
const selectedIds = ref([])

// 页面加载时获取数据
onMounted(() => {
	loadMessages()
	fetchUnreadCount()
})

// 下拉刷新
onPullDownRefresh(() => {
	pageNum.value = 1
	hasMore.value = true
	messageList.value = []
	loadMessages(true)
	fetchUnreadCount()
})

// 上拉加载更多
onReachBottom(() => {
	if (hasMore.value && !loading.value) {
		loadMessages()
	}
})

// 切换消息分类
const switchCategory = (type) => {
	currentType.value = type
	pageNum.value = 1
	hasMore.value = true
	messageList.value = []
	loadMessages()
}

// 加载消息列表
const loadMessages = async (isRefresh = false) => {
	if (loading.value) return
	loading.value = true
	loadMoreStatus.value = 'loading'

	try {
		const params = {
			pageNum: pageNum.value,
			pageSize: pageSize.value
		}
		if (currentType.value && currentType.value !== '') {
			if (currentType.value === 'ORDER') {
				params.type = 'ORDER,DELIVERY'
			} else {
				params.type = currentType.value
			}
		}
		const res = await getMessageList(params)

		if (res.code === '200' && res.data) {
			const pageData = res.data
			if (pageNum.value === 1) {
				messageList.value = pageData.list || []
				total.value = pageData.total || 0
			} else {
				messageList.value = [...messageList.value, ...(pageData.list || [])]
			}
			hasMore.value = pageData.hasNextPage
			loadMoreStatus.value = hasMore.value ? 'more' : 'noMore'
			if (hasMore.value) {
				pageNum.value++
			}
		}
	} catch (e) {
		console.error('加载消息失败:', e)
		loadMoreStatus.value = 'more'
	} finally {
		loading.value = false
		if (isRefresh) {
			uni.stopPullDownRefresh()
		}
	}
}

// 获取未读消息数量
const fetchUnreadCount = async () => {
	try {
		const res = await getUnreadCount()
		if (res.code === '200') {
			unreadCount.value = res.data || 0
			// 更新TabBar红点
			updateTabBarBadge()
		}
	} catch (e) {
		console.error('获取未读数量失败:', e)
	}
}

// 更新TabBar红点（安全版本）
const updateTabBarBadge = () => {
	const TAB_BAR_PAGES = [
		'pages/index/index',
		'pages/message/index',
		'pages/cart/cart',
		'pages/my/my'
	]
	
	try {
		const pages = getCurrentPages()
		if (!pages || pages.length === 0) {
			console.log('无法获取页面栈，跳过更新红点')
			return
		}
		
		const currentPage = pages[pages.length - 1]
		const currentRoute = currentPage.route || ''
		
		if (!TAB_BAR_PAGES.includes(currentRoute)) {
			console.log('当前非TabBar页面，跳过更新红点:', currentRoute)
			return
		}
		
		if (unreadCount.value > 0) {
			uni.setTabBarBadge({
				index: 1,
				text: unreadCount.value > 99 ? '99+' : String(unreadCount.value),
				success: () => {
					console.log('设置消息红点成功')
				},
				fail: (err) => {
					console.warn('设置消息红点失败:', err)
				}
			})
		} else {
			uni.removeTabBarBadge({
				index: 1,
				success: () => {
					console.log('移除消息红点成功')
				},
				fail: (err) => {
					console.warn('移除消息红点失败:', err)
				}
			})
		}
	} catch (e) {
		console.error('更新TabBar红点异常:', e)
	}
}

// 全部标记已读
const handleMarkAllRead = async () => {
	uni.showModal({
		title: '提示',
		content: '确定将所有消息标记为已读？',
		success: async (res) => {
			if (res.confirm) {
				try {
					const result = await markAllRead()
					if (result.code === '200') {
						uni.showToast({ title: '已全部标记为已读', icon: 'success' })
						unreadCount.value = 0
						messageList.value.forEach(item => {
							item.isRead = 1
						})
						updateTabBarBadge()
					}
				} catch (e) {
					uni.showToast({ title: '操作失败', icon: 'none' })
				}
			}
		}
	})
}

// ==================== 编辑模式（批量操作）====================

// 切换编辑模式
const toggleEditMode = () => {
	isEditMode.value = !isEditMode.value
	if (!isEditMode.value) {
		selectedIds.value = []
	}
}

// 取消编辑模式
const cancelEdit = () => {
	isEditMode.value = false
	selectedIds.value = []
}

// 切换选择状态
const toggleSelect = (item) => {
	const index = selectedIds.value.indexOf(item.id)
	if (index > -1) {
		selectedIds.value.splice(index, 1)
	} else {
		selectedIds.value.push(item.id)
	}
}

// 批量删除消息
const batchDelete = () => {
	if (selectedIds.value.length === 0) {
		uni.showToast({ title: '请先选择要删除的消息', icon: 'none' })
		return
	}
	
	uni.showModal({
		title: '确认删除',
		content: `确定删除选中的 ${selectedIds.value.length} 条消息吗？`,
		confirmColor: '#e74c3c',
		success: async (res) => {
			if (res.confirm) {
				try {
					// 逐条删除（或可改为批量删除API）
					for (const id of selectedIds.value) {
						await deleteMessage(id)
					}
					
					// 更新列表
					messageList.value = messageList.value.filter(item => !selectedIds.value.includes(item.id))
					total.value -= selectedIds.value.length
					
					uni.showToast({ 
						title: `已删除 ${selectedIds.value.length} 条消息`, 
						icon: 'success' 
					})
					
					// 退出编辑模式
					cancelEdit()
				} catch (e) {
					console.error('批量删除失败:', e)
					uni.showToast({ title: '删除失败，请重试', icon: 'none' })
				}
			}
		}
	})
}

// 跳转消息详情（同时标记已读）
const goToDetail = async (item) => {
	if (item.isRead === 0) {
		try {
			await markMessageRead(item.id)
			item.isRead = 1
			unreadCount.value = Math.max(0, unreadCount.value - 1)
			updateTabBarBadge()
		} catch (e) {
			console.error('标记已读失败:', e)
		}
	}
	uni.navigateTo({
		url: `/pages/message/detail?id=${item.id}`
	})
}

// 获取消息图标类型
const getIconType = (type) => {
	const iconMap = {
		'ORDER': 'shop',
		'DELIVERY': 'paperplane',
		'ACTIVITY': 'gift',
		'SYSTEM': 'notification',
		'NOTICE': 'flag',
		'INVENTORY': 'box',
		'AUDIT': 'checkbox'
	}
	return iconMap[type] || 'chat'
}

const getIconColor = (type) => {
	const colorMap = {
		'ORDER': '#1565c0',
		'DELIVERY': '#389e0d',
		'ACTIVITY': '#c62828',
		'SYSTEM': '#7b1fa2',
		'NOTICE': '#2e7d32',
		'INVENTORY': '#e65100',
		'AUDIT': '#0277bd'
	}
	return colorMap[type] || '#0f5238'
}

const getIconClass = (type) => {
	const classMap = {
		'ORDER': 'icon-order',
		'DELIVERY': 'icon-delivery',
		'ACTIVITY': 'icon-activity',
		'SYSTEM': 'icon-system',
		'NOTICE': 'icon-notice',
		'INVENTORY': 'icon-inventory',
		'AUDIT': 'icon-audit'
	}
	return classMap[type] || 'icon-notice'
}

// 格式化时间
const formatTime = (timeStr) => {
	if (!timeStr) return ''
	const date = new Date(timeStr)
	const now = new Date()
	const diff = now - date
	const minute = 60 * 1000
	const hour = 60 * minute
	const day = 24 * hour

	if (diff < minute) return '刚刚'
	if (diff < hour) return Math.floor(diff / minute) + '分钟前'
	if (diff < day) return Math.floor(diff / hour) + '小时前'
	if (diff < 2 * day) return '昨天'
	if (diff < 7 * day) return Math.floor(diff / day) + '天前'

	const y = date.getFullYear()
	const m = String(date.getMonth() + 1).padStart(2, '0')
	const d = String(date.getDate()).padStart(2, '0')
	return `${y}-${m}-${d}`
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f7f2;
	padding-bottom: env(safe-area-inset-bottom);
}

/* 顶部区域 */
.header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 24rpx 32rpx;
	background-color: #ffffff;
	border-bottom: 1rpx solid #eef2ea;
}

.header-left {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.header-title {
	font-size: 36rpx;
	font-weight: 700;
	color: #0f5238;
}

.unread-badge {
	background-color: #e74c3c;
	border-radius: 20rpx;
	padding: 4rpx 16rpx;
	min-width: 36rpx;
	height: 36rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.unread-text {
	color: #ffffff;
	font-size: 22rpx;
	font-weight: 600;
}

.header-right {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.header-btn {
	display: flex;
	align-items: center;
	gap: 6rpx;
	padding: 8rpx 20rpx;
	border-radius: 24rpx;
	transition: all 0.3s;
}

.header-btn:active {
	transform: scale(0.95);
}

.mark-all-btn {
	font-size: 26rpx;
	color: #389e0d;
	font-weight: 500;
	padding: 8rpx 20rpx;
	border-radius: 24rpx;
	background-color: #f0f9eb;
}

.manage-btn {
	background-color: #f5f7f2;
}

.manage-text {
	font-size: 26rpx;
	color: #0f5238;
	font-weight: 500;
}

.cancel-btn {
	background-color: #f5f7f2;
}

.btn-text {
	font-size: 26rpx;
	font-weight: 500;
	color: #5a6656;
}

.delete-btn {
	background-color: #fff1f0;
	border: 1rpx solid #ffccc7;
}

.delete-btn.disabled {
	opacity: 0.5;
}

/* 消息分类 */
.category-scroll {
	background-color: #ffffff;
	white-space: nowrap;
	border-bottom: 1rpx solid #eef2ea;
}

.category-list {
	display: flex;
	padding: 0 16rpx;
	gap: 8rpx;
}

.category-item {
	display: inline-flex;
	padding: 16rpx 28rpx;
	border-radius: 32rpx;
	background-color: #f5f7f2;
	margin: 16rpx 0;
	transition: all 0.3s;
}

.category-item.active {
	background-color: #0f5238;
}

.category-text {
	font-size: 26rpx;
	color: #5a6656;
	font-weight: 500;
}

.category-item.active .category-text {
	color: #ffffff;
	font-weight: 600;
}

/* 骨架屏 */
.skeleton-wrap {
	padding: 24rpx 32rpx;
}

.skeleton-card {
	display: flex;
	gap: 24rpx;
	padding: 28rpx;
	background-color: #ffffff;
	border-radius: 20rpx;
	margin-bottom: 20rpx;
}

.skeleton-icon {
	width: 88rpx;
	height: 88rpx;
	border-radius: 20rpx;
	background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
	background-size: 200% 100%;
	animation: shimmer 1.5s infinite;
}

.skeleton-content {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 16rpx;
}

.skeleton-title {
	height: 32rpx;
	width: 60%;
	border-radius: 8rpx;
	background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
	background-size: 200% 100%;
	animation: shimmer 1.5s infinite;
}

.skeleton-desc {
	height: 26rpx;
	width: 100%;
	border-radius: 8rpx;
	background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
	background-size: 200% 100%;
	animation: shimmer 1.5s infinite;
}

.skeleton-desc.short {
	width: 50%;
}

@keyframes shimmer {
	0% { background-position: -200% 0; }
	100% { background-position: 200% 0; }
}

/* 消息列表 */
.message-list {
	padding: 24rpx 32rpx;
}

/* 空状态 */
.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 160rpx 0;
}

.empty-icon {
	margin-bottom: 32rpx;
}

.empty-title {
	font-size: 32rpx;
	color: #5a6656;
	font-weight: 600;
	margin-bottom: 12rpx;
}

.empty-desc {
	font-size: 26rpx;
	color: #9ca396;
}

/* 消息卡片 */
.message-card {
	display: flex;
	gap: 24rpx;
	padding: 28rpx;
	background-color: #ffffff;
	border-radius: 20rpx;
	margin-bottom: 20rpx;
	transition: all 0.3s;
	box-shadow: 0 2rpx 12rpx rgba(15, 82, 56, 0.04);
}

.message-card:active {
	transform: scale(0.98);
	background-color: #fafcf8;
}

.message-card.unread {
	border-left: 6rpx solid #389e0d;
}

/* 编辑模式下的卡片样式 */
.message-card.edit-mode {
	cursor: pointer;
}

.message-card.edit-mode:active {
	background-color: #f0f9eb;
}

/* 复选框 */
.card-checkbox {
	display: flex;
	align-items: center;
	justify-content: center;
	padding-right: 16rpx;
	flex-shrink: 0;
}

.checkbox {
	width: 40rpx;
	height: 40rpx;
	border-radius: 8rpx;
	border: 2rpx solid #d9d9d9;
	background-color: #ffffff;
	display: flex;
	align-items: center;
	justify-content: center;
	transition: all 0.2s;
}

.checkbox.checked {
	background-color: #0f5238;
	border-color: #0f5238;
}

/* 图标容器 */
.card-icon {
	width: 88rpx;
	height: 88rpx;
	border-radius: 20rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.icon-order {
	background-color: #e6f7e9;
}

.icon-notice {
	background-color: #fff7e6;
}

.icon-audit {
	background-color: #e6f7ff;
}

.icon-inventory {
	background-color: #fff3e0;
}

.icon-delivery {
	background-color: #f0f9eb;
}

.icon-activity {
	background-color: #fff1f0;
}

.icon-system {
	background-color: #f3e5f5;
}

/* 卡片内容 */
.card-content {
	flex: 1;
	min-width: 0;
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}

.card-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 12rpx;
}

.card-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #1a1c19;
	flex: 1;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.unread-dot {
	width: 16rpx;
	height: 16rpx;
	border-radius: 50%;
	background-color: #e74c3c;
	flex-shrink: 0;
}

.card-desc {
	font-size: 26rpx;
	color: #5a6656;
	line-height: 1.5;
	overflow: hidden;
	text-overflow: ellipsis;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
}

.card-footer {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-top: 8rpx;
}

.card-type {
	font-size: 22rpx;
	color: #9ca396;
	background-color: #f5f7f2;
	padding: 4rpx 14rpx;
	border-radius: 8rpx;
}

.card-time {
	font-size: 22rpx;
	color: #9ca396;
}

/* 加载更多 */
.load-more {
	padding: 20rpx 0 40rpx;
}
</style>
