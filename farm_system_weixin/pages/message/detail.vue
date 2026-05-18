<template>
	<view class="container">
		<!-- 加载中 -->
		<view class="loading-wrap" v-if="loading">
			<uni-load-more status="loading" />
		</view>

		<!-- 消息详情 -->
		<view class="detail-wrap" v-else-if="message">
			<!-- 消息头部 -->
			<view class="detail-header">
				<view class="type-tag" :class="'tag-' + message.type">
					<text class="type-text">{{ message.typeDesc }}</text>
				</view>
				<text class="detail-title">{{ message.title }}</text>
				<view class="detail-meta">
					<text class="meta-time">{{ formatTime(message.createTime) }}</text>
					<text class="meta-sender" v-if="message.senderType">来自：{{ getSenderLabel(message.senderType) }}</text>
				</view>
			</view>

			<!-- 消息正文 -->
			<view class="detail-body">
				<text class="body-text">{{ message.content }}</text>
			</view>

			<!-- 关联信息（仅特定类型显示） -->
		<view class="related-info" v-if="message.relatedId && isShowRelatedInfo(message)" @click="goToRelated">
			<view class="related-left">
				<uni-icons :type="getRelatedIcon(message.relatedType || message.type)" size="20" color="#389e0d"></uni-icons>
				<text class="related-text">{{ getRelatedLabel(message) }}</text>
			</view>
			<uni-icons type="right" size="16" color="#9ca396"></uni-icons>
		</view>

			<!-- 底部操作 -->
			<view class="detail-actions">
				<view class="action-btn delete-btn" @click="handleDelete">
					<uni-icons type="trash" size="18" color="#e74c3c"></uni-icons>
					<text class="action-text delete-text">删除消息</text>
				</view>
			</view>
		</view>

		<!-- 消息不存在 -->
		<view class="empty-state" v-else>
			<uni-icons type="notification" size="64" color="#c8d6c0"></uni-icons>
			<text class="empty-title">消息不存在</text>
			<text class="empty-desc">该消息可能已被删除</text>
		</view>
	</view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMessageDetail, deleteMessage } from '@/api/message.js'

const message = ref(null)
const loading = ref(true)
const messageId = ref(null)

// 页面加载
onLoad((options) => {
	if (options.id) {
		messageId.value = options.id
		loadDetail()
	}
})

// 加载消息详情
const loadDetail = async () => {
	loading.value = true
	try {
		const res = await getMessageDetail(messageId.value)
		if (res.code === '200' && res.data) {
			message.value = res.data
		}
	} catch (e) {
		console.error('加载消息详情失败:', e)
		uni.showToast({ title: '加载失败', icon: 'none' })
	} finally {
		loading.value = false
	}
}

// 删除消息
const handleDelete = () => {
	uni.showModal({
		title: '提示',
		content: '确定删除该消息？',
		success: async (res) => {
			if (res.confirm) {
				try {
					const result = await deleteMessage(messageId.value)
					if (result.code === '200') {
						uni.showToast({ title: '已删除', icon: 'success' })
						setTimeout(() => {
							uni.navigateBack()
						}, 1500)
					}
				} catch (e) {
					uni.showToast({ title: '删除失败', icon: 'none' })
				}
			}
		}
	})
}

// 跳转关联订单
const goToOrder = () => {
	if (message.value && message.value.relatedId) {
		uni.navigateTo({
			url: `/pages/order/detail?id=${message.value.relatedId}`
		})
	}
}

// 获取发送者标签
const getSenderLabel = (senderType) => {
	const labelMap = {
		'SYSTEM': '系统',
		'ADMIN': '管理员',
		'SELLER': '商家',
		'MERCHANT': '商家',
		'USER': '用户'
	}
	return labelMap[senderType] || '系统'
}

// 判断是否显示关联信息
const isShowRelatedInfo = (msg) => {
	const showTypes = ['ORDER', 'DELIVERY', 'INVENTORY', 'AUDIT']
	return showTypes.includes(msg.type) || msg.relatedType === 'ORDER' || msg.relatedType === 'GOODS'
}

// 获取关联图标
const getRelatedIcon = (type) => {
	const iconMap = {
		'ORDER': 'shop',
		'DELIVERY': 'paperplane',
		'INVENTORY': 'box',
		'GOODS': 'gift',
		'AUDIT': 'checkbox'
	}
	return iconMap[type] || 'link'
}

// 获取关联信息标签
const getRelatedLabel = (msg) => {
	if (msg.relatedType === 'GOODS') return `关联商品ID：${msg.relatedId}`
	if (msg.type === 'INVENTORY') return `预警商品ID：${msg.relatedId}`
	if (['ORDER', 'DELIVERY'].includes(msg.type)) return `关联订单号：${msg.relatedId}`
	return `查看详情`
}

// 跳转关联页面
const goToRelated = () => {
	if (!message.value || !message.value.relatedId) return
	const type = message.value.relatedType || message.value.type
	const id = message.value.relatedId

	if (type === 'ORDER' || ['ORDER', 'DELIVERY'].includes(message.value.type)) {
		uni.navigateTo({ url: `/pages/order/detail?id=${id}` })
	} else if (type === 'GOODS' || message.value.type === 'INVENTORY') {
		uni.navigateTo({ url: `/pages/goods/detail?id=${id}` })
	}
}

// 判断是否为订单相关类型（保留兼容）
const isOrderType = (type) => {
	const orderTypes = ['ORDER', 'DELIVERY']
	return orderTypes.includes(type)
}

// 格式化时间
const formatTime = (timeStr) => {
	if (!timeStr) return ''
	const date = new Date(timeStr)
	const y = date.getFullYear()
	const m = String(date.getMonth() + 1).padStart(2, '0')
	const d = String(date.getDate()).padStart(2, '0')
	const h = String(date.getHours()).padStart(2, '0')
	const min = String(date.getMinutes()).padStart(2, '0')
	return `${y}-${m}-${d} ${h}:${min}`
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f7f2;
}

/* 加载中 */
.loading-wrap {
	padding: 200rpx 0;
}

/* 消息详情 */
.detail-wrap {
	padding: 32rpx;
}

/* 消息头部 */
.detail-header {
	background-color: #ffffff;
	border-radius: 24rpx;
	padding: 36rpx;
	margin-bottom: 24rpx;
	box-shadow: 0 2rpx 12rpx rgba(15, 82, 56, 0.04);
}

.type-tag {
	display: inline-flex;
	padding: 6rpx 20rpx;
	border-radius: 20rpx;
	margin-bottom: 20rpx;
}

.tag-ORDER {
	background-color: #e6f7e9;
}

.tag-NOTICE {
	background-color: #fff7e6;
}

.tag-AUDIT {
	background-color: #e6f7ff;
}

.tag-DELIVERY {
	background-color: #f0f9eb;
}

.tag-ACTIVITY {
	background-color: #fff1f0;
}

.type-text {
	font-size: 24rpx;
	font-weight: 600;
}

.tag-ORDER .type-text {
	color: #389e0d;
}

.tag-NOTICE .type-text {
	color: #d48806;
}

.tag-AUDIT .type-text {
	color: #1890ff;
}

.tag-DELIVERY .type-text {
	color: #389e0d;
}

.tag-ACTIVITY .type-text {
	color: #cf1322;
}

.detail-title {
	font-size: 36rpx;
	font-weight: 700;
	color: #1a1c19;
	line-height: 1.5;
	display: block;
	margin-bottom: 20rpx;
}

.detail-meta {
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}

.meta-time {
	font-size: 26rpx;
	color: #9ca396;
}

.meta-sender {
	font-size: 24rpx;
	color: #9ca396;
}

/* 消息正文 */
.detail-body {
	background-color: #ffffff;
	border-radius: 24rpx;
	padding: 36rpx;
	margin-bottom: 24rpx;
	box-shadow: 0 2rpx 12rpx rgba(15, 82, 56, 0.04);
}

.body-text {
	font-size: 30rpx;
	color: #333333;
	line-height: 1.8;
	word-break: break-all;
}

/* 关联订单 */
.related-info {
	display: flex;
	justify-content: space-between;
	align-items: center;
	background-color: #ffffff;
	border-radius: 24rpx;
	padding: 28rpx 36rpx;
	margin-bottom: 24rpx;
	box-shadow: 0 2rpx 12rpx rgba(15, 82, 56, 0.04);
}

.related-left {
	display: flex;
	align-items: center;
	gap: 12rpx;
}

.related-text {
	font-size: 28rpx;
	color: #389e0d;
	font-weight: 500;
}

/* 底部操作 */
.detail-actions {
	display: flex;
	justify-content: center;
	padding: 40rpx 0;
}

.action-btn {
	display: flex;
	align-items: center;
	gap: 8rpx;
	padding: 20rpx 48rpx;
	border-radius: 40rpx;
	background-color: #ffffff;
	box-shadow: 0 2rpx 12rpx rgba(15, 82, 56, 0.06);
}

.delete-btn:active {
	background-color: #fff1f0;
}

.action-text {
	font-size: 28rpx;
	font-weight: 500;
}

.delete-text {
	color: #e74c3c;
}

/* 空状态 */
.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 200rpx 0;
}

.empty-title {
	font-size: 32rpx;
	color: #5a6656;
	font-weight: 600;
	margin-top: 32rpx;
	margin-bottom: 12rpx;
}

.empty-desc {
	font-size: 26rpx;
	color: #9ca396;
}
</style>
