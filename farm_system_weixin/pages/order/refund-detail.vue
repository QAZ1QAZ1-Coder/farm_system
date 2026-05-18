<template>
	<view class="container">
		<!-- 顶部导航栏 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<uni-icons type="back" size="28" color="#0f5238"></uni-icons>
			</view>
			<text class="header-title">退款详情</text>
			<view class="header-right">
				<uni-icons type="more" size="28" color="#0f5238"></uni-icons>
			</view>
		</view>
		
		<scroll-view class="content-scroll" scroll-y="true">
			<!-- 退款状态区域 -->
			<view class="status-hero" :class="getStatusClass(refundInfo.refundStatus)">
				<view class="status-icon">
					<uni-icons :type="getStatusIcon(refundInfo.refundStatus)" size="48" color="#ffffff"></uni-icons>
				</view>
				<text class="status-text">{{ getStatusText(refundInfo.refundStatus) }}</text>
				<view class="amount-row">
					<text class="amount-label">退款金额：</text>
					<text class="amount-value">¥{{ refundInfo.amount || '0.00' }}</text>
				</view>
				<text class="status-desc">{{ getStatusDesc(refundInfo.refundStatus) }}</text>
			</view>
			
			<!-- 退款方式 -->
			<view class="refund-method">
				<view class="method-icon">
					<uni-icons type="wallet" size="32" color="#7a5649"></uni-icons>
				</view>
				<view class="method-info">
					<text class="method-label">退回至：</text>
					<text class="method-value">{{ refundInfo.refundMethod || '支付宝' }}</text>
				</view>
				<uni-icons type="arrowright" size="24" color="#707973"></uni-icons>
			</view>
			
			<!-- 退款商品 -->
			<view class="section">
				<view class="section-header">
					<view class="header-dot"></view>
					<text class="section-title">退款商品</text>
				</view>
				<view class="goods-card">
					<image 
						:src="getImageUrl(refundInfo.goodsImg)" 
						mode="aspectFill"
						class="goods-image"
					></image>
					<view class="goods-detail">
						<text class="goods-name">{{ refundInfo.goodsName || '有机番茄' }}</text>
						<text class="goods-spec" v-if="refundInfo.specials">{{ refundInfo.specials }}</text>
						<view class="goods-price-row">
							<text class="goods-price">¥{{ refundInfo.price || '56.00' }}</text>
							<text class="goods-num">数量：{{ refundInfo.num || 1 }}</text>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 服务信息 -->
			<view class="section">
				<view class="section-header">
					<view class="header-dot"></view>
					<text class="section-title">服务信息</text>
				</view>
				<view class="service-info">
					<view class="info-row">
						<text class="info-label">服务单号</text>
						<text class="info-value">{{ refundInfo.serviceNo || 'TK202401201234' }}</text>
					</view>
					<view class="info-row">
						<text class="info-label">申请时间</text>
						<text class="info-value">{{ formatTime(refundInfo.applyTime) }}</text>
					</view>
					<view class="info-row">
						<text class="info-label">退款原因</text>
						<view class="reason-value">
							<text class="reason-main">{{ refundInfo.refundReason || '质量问题' }}</text>
							<text class="reason-detail" v-if="refundInfo.refundDetail">({{ refundInfo.refundDetail }})</text>
						</view>
					</view>
					<view class="info-row">
						<text class="info-label">退款方式</text>
						<text class="info-value">{{ refundInfo.refundType || '退货退款' }}</text>
					</view>
					<view class="info-row" v-if="refundInfo.refundStatus === '已拒绝' && refundInfo.refundRejectReason">
						<text class="info-label">拒绝原因</text>
						<text class="info-value">{{ refundInfo.refundRejectReason }}</text>
					</view>
				</view>
			</view>
			
			<!-- 退款流程 -->
			<view class="section">
				<view class="section-header">
					<view class="header-dot"></view>
					<text class="section-title">退款流程</text>
				</view>
				<view class="timeline">
					<view class="timeline-item" v-for="(step, index) in processSteps" :key="index" :class="{ active: step.status === 'completed' }">
						<view class="timeline-icon" :class="{ active: step.status === 'completed' }">
							<uni-icons v-if="step.status === 'completed'" type="checkmark" size="20" color="#ffffff"></uni-icons>
							<view v-else class="timeline-dot"></view>
						</view>
						<view class="timeline-content">
							<text class="timeline-title">{{ step.title }}</text>
							<text class="timeline-time">{{ step.time }}</text>
							<text class="timeline-desc" v-if="step.desc">{{ step.desc }}</text>
						</view>
					</view>
				</view>
			</view>
			
			<view class="bottom-placeholder"></view>
		</scroll-view>
		
		<!-- 底部操作栏 -->
		<view class="bottom-bar">
			<button class="contact-btn" @click="contactService">
				<uni-icons type="headphones" size="24" color="#ffffff"></uni-icons>
				<text class="contact-text">联系客服</text>
			</button>
		</view>
	</view>
</template>

<script>
import BASE_URL from '../../utils/config.js'
import { getImageUrl } from '../../utils/image.js'

export default {
	data() {
		return {
			refundId: null,
			refundInfo: {
				orderNo: '',
				serviceNo: '',
				applyTime: '',
				amount: '',
				goodsName: '',
				goodsImg: '',
				price: '',
				num: 1,
				specials: '',
				refundReason: '',
				refundDetail: '',
				refundStatus: '',
				refundMethod: '',
				refundType: ''
			},
			processSteps: [
				{
					title: '退款处理中',
					time: '2024-01-20 14:00',
					status: 'completed',
					desc: '退款已汇入您的原支付账户，请注意查收支付宝账单。'
				},
				{
					title: '退款处理中',
					time: '2024-01-20 11:30',
					status: 'pending',
					desc: ''
				},
				{
					title: '申请已提交',
					time: '2024-01-20 10:30',
					status: 'pending',
					desc: ''
				}
			]
		}
	},
	
	onLoad(options) {
		this.refundId = options.id
		this.loadRefundDetail()
	},
	
	methods: {
		loadRefundDetail() {
			if (!this.refundId) {
				uni.showToast({ title: '订单ID不能为空', icon: 'none' })
				return
			}
			
			uni.showLoading({ title: '加载中...' })
			
			this.$request.get('/orders/selectById/' + this.refundId).then(res => {
				uni.hideLoading()
				if (res && res.code === '200' && res.data) {
					const order = res.data
					this.refundInfo = {
						orderNo: order.orderNo || '',
						serviceNo: 'TK' + (order.orderNo || ''),
						applyTime: order.refundTime || order.createTime || '',
						amount: order.totalAmount || order.price || '0.00',
						goodsName: order.goodsName || '',
						goodsImg: order.goodsImg || '',
						price: order.price || '0.00',
						num: order.num || 1,
						specials: order.specials || '',
						refundReason: order.refundReason || '',
						refundDetail: '',
						refundStatus: order.refundStatus || '',
						refundRejectReason: order.refundRejectReason || '',
						refundMethod: this.getPaymentMethodName(order.paymentMethod),
						refundType: order.refundType === 'only_refund' ? '仅退款' : '退货退款'
					}
					
					this.processSteps = this.buildProcessSteps(order)
				} else {
					uni.showToast({ title: '加载失败', icon: 'none' })
				}
			}).catch(err => {
				uni.hideLoading()
				console.error('加载退款详情失败:', err)
				uni.showToast({ title: '网络错误', icon: 'none' })
			})
		},
		
		buildProcessSteps(order) {
			const steps = []
			const status = order.refundStatus
			
			if (status === '已同意' || status === '已退款') {
				steps.push({
					title: '退款成功',
					time: this.formatTime(order.refundTime),
					status: 'completed',
					desc: '退款已原路退回至您的支付账户'
				})
				steps.push({
					title: '商家同意退款',
					time: this.formatTime(order.refundTime),
					status: 'completed',
					desc: ''
				})
				steps.push({
					title: '申请已提交',
					time: this.formatTime(order.createTime),
					status: 'completed',
					desc: ''
				})
			} else if (status === '待审核') {
				steps.push({
					title: '等待商家审核',
					time: '',
					status: 'pending',
					desc: '商家正在审核您的申请，请耐心等待'
				})
				steps.push({
					title: '申请已提交',
					time: this.formatTime(order.createTime),
					status: 'completed',
					desc: ''
				})
			} else if (status === '已拒绝') {
				steps.push({
					title: '商家拒绝退款',
					time: this.formatTime(order.refundTime),
					status: 'completed',
					desc: order.refundRejectReason || '如有疑问请联系客服'
				})
				steps.push({
					title: '申请已提交',
					time: this.formatTime(order.createTime),
					status: 'completed',
					desc: ''
				})
			}
			
			return steps
		},
		
		getPaymentMethodName(method) {
			const names = {
				'wechat': '微信支付',
				'alipay': '支付宝',
				'bank': '银行卡'
			}
			return names[method] || '微信支付'
		},
		
		getStatusIcon(status) {
			switch (status) {
				case '待审核': return 'time-filled'
				case '已审核': return 'checkmark-circle-filled'
				case '已退款': return 'checkmark-circle-filled'
				case '已拒绝': return 'close-circle-filled'
				default: return 'info-filled'
			}
		},
		
		getStatusClass(status) {
			switch (status) {
				case '待审核': return 'status-pending'
				case '已审核': return 'status-processing'
				case '已退款': return 'status-success'
				case '已拒绝': return 'status-rejected'
				default: return 'status-pending'
			}
		},
		
		getStatusText(status) {
			switch (status) {
				case '待审核': return '待商家审核'
				case '已审核': return '审核通过'
				case '已退款': return '退款成功'
				case '已拒绝': return '审核拒绝'
				default: return status
			}
		},
		
		getStatusDesc(status) {
			switch (status) {
				case '待审核': return '商家正在审核您的申请，请耐心等待'
				case '已审核': return '审核已通过，正在处理退款'
				case '已退款': return '已原路退回至支付账户'
				case '已拒绝': return '审核未通过，如有疑问请联系客服'
				default: return ''
			}
		},
		
		formatTime(time) {
			if (!time) return ''
			const date = new Date(time)
			return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
		},
		
		contactService() {
			uni.showToast({ title: '客服功能开发中', icon: 'none' })
		},
		
		getImageUrl,
		
		goBack() {
			uni.navigateBack()
		}
	}
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background: #fafaf5;
	display: flex;
	flex-direction: column;
}

/* 顶部导航栏 */
.header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 25rpx 30rpx;
	background: #fcfdfa;
	position: relative;
}

.header::after {
	content: '';
	position: absolute;
	bottom: 0;
	left: 0;
	width: 100%;
	height: 2rpx;
	background: #f1f1ee;
}

.header-left {
	width: 60rpx;
}

.header-title {
	font-size: 32rpx;
	font-weight: 700;
	color: #0f5238;
}

.header-right {
	width: 60rpx;
	text-align: right;
}

/* 内容滚动区域 */
.content-scroll {
	flex: 1;
	height: calc(100vh - 100rpx);
	background: #fafaf5;
	padding: 20rpx 30rpx;
}

/* 退款状态区域 */
.status-hero {
	border-radius: 36rpx;
	padding: 60rpx 30rpx;
	text-align: center;
	margin-bottom: 24rpx;
	position: relative;
	overflow: hidden;
	box-shadow: 0 8rpx 32rpx rgba(15, 82, 56, 0.08);
}

.status-hero::before {
	content: '';
	position: absolute;
	top: 0;
	right: 0;
	-mr: 80rpx;
	-mt: 80rpx;
	width: 320rpx;
	height: 320rpx;
	background: rgba(168, 231, 197, 0.1);
	border-radius: 50%;
	filter: blur(100rpx);
}

.status-success {
	background: #2d6a4f;
}

.status-pending {
	background: #723800;
}

.status-processing {
	background: #0f5238;
}

.status-rejected {
	background: #707973;
}

.status-icon {
	width: 112rpx;
	height: 112rpx;
	border-radius: 50%;
	background: #ffffff;
	display: flex;
	align-items: center;
	justify-content: center;
	margin: 0 auto 32rpx;
	position: relative;
	z-index: 10;
}

.status-text {
	font-size: 40rpx;
	font-weight: 700;
	color: #a8e7c5;
	margin-bottom: 16rpx;
	position: relative;
	z-index: 10;
}

.amount-row {
	display: flex;
	align-items: baseline;
	justify-content: center;
	gap: 8rpx;
	margin-bottom: 16rpx;
	position: relative;
	z-index: 10;
}

.amount-label {
	font-size: 24rpx;
	color: rgba(168, 231, 197, 0.8);
	font-weight: 500;
}

.amount-value {
	font-size: 48rpx;
	font-weight: 800;
	color: #a8e7c5;
	letter-spacing: -1rpx;
}

.status-desc {
	font-size: 24rpx;
	color: rgba(168, 231, 197, 0.7);
	position: relative;
	z-index: 10;
}

/* 退款方式 */
.refund-method {
	background: #ffffff;
	border-radius: 24rpx;
	padding: 32rpx;
	margin-bottom: 32rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
	border: 2rpx solid rgba(191, 201, 193, 0.1);
}

.method-icon {
	width: 80rpx;
	height: 80rpx;
	background: #ffdbcf;
	border-radius: 16rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.method-info {
	flex: 1;
	margin-left: 24rpx;
}

.method-label {
	font-size: 20rpx;
	color: #404943;
	font-weight: 500;
	display: block;
	margin-bottom: 4rpx;
}

.method-value {
	font-size: 28rpx;
	font-weight: 700;
	color: #1a1c19;
}

/* 通用区域样式 */
.section {
	margin-bottom: 32rpx;
}

.section-header {
	display: flex;
	align-items: center;
	gap: 12rpx;
	margin-bottom: 20rpx;
	padding-left: 8rpx;
}

.header-dot {
	width: 8rpx;
	height: 32rpx;
	background: #0f5238;
	border-radius: 4rpx;
}

.section-title {
	font-size: 24rpx;
	font-weight: 700;
	color: #404943;
}

/* 商品卡片 */
.goods-card {
	background: #ffffff;
	border-radius: 24rpx;
	padding: 32rpx;
	display: flex;
	gap: 32rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
	border: 2rpx solid rgba(191, 201, 193, 0.1);
}

.goods-image {
	width: 192rpx;
	height: 192rpx;
	border-radius: 16rpx;
	background: #f4f4ef;
	flex-shrink: 0;
}

.goods-detail {
	flex: 1;
	display: flex;
	flex-direction: column;
	justify-content: space-between;
	padding: 8rpx 0;
}

.goods-name {
	font-size: 32rpx;
	font-weight: 700;
	color: #1a1c19;
	line-height: 1.4;
	margin-bottom: 12rpx;
}

.goods-spec {
	font-size: 24rpx;
	color: #707973;
	margin-bottom: 24rpx;
}

.goods-price-row {
	display: flex;
	justify-content: space-between;
	align-items: flex-end;
}

.goods-price {
	font-size: 32rpx;
	font-weight: 700;
	color: #0f5238;
}

.goods-num {
	font-size: 20rpx;
	color: #707973;
}

/* 服务信息 */
.service-info {
	background: #f4f4ef;
	border-radius: 36rpx;
	padding: 48rpx;
}

.info-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 32rpx;
	padding-bottom: 32rpx;
	border-bottom: 2rpx solid rgba(191, 201, 193, 0.2);
}

.info-row:last-child {
	margin-bottom: 0;
	padding-bottom: 0;
	border-bottom: none;
}

.info-label {
	font-size: 24rpx;
	color: #404943;
}

.info-value {
	font-size: 24rpx;
	color: #1a1c19;
	font-weight: 500;
}

.reason-value {
	display: flex;
	align-items: center;
	gap: 8rpx;
}

.reason-main {
	font-size: 24rpx;
	color: #1a1c19;
	font-weight: 500;
}

.reason-detail {
	font-size: 20rpx;
	color: #7a5649;
}

/* 退款流程 */
.timeline {
	position: relative;
	padding-left: 64rpx;
}

.timeline::before {
	content: '';
	position: absolute;
	left: 24rpx;
	top: 16rpx;
	bottom: 16rpx;
	width: 2rpx;
	background: #e3e3de;
}

.timeline-item {
	position: relative;
	margin-bottom: 64rpx;
}

.timeline-item:last-child {
	margin-bottom: 0;
}

.timeline-icon {
	position: absolute;
	left: -64rpx;
	top: 4rpx;
	width: 48rpx;
	height: 48rpx;
	border-radius: 50%;
	background: #e3e3de;
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 10;
	border: 16rpx solid #fafaf5;
}

.timeline-icon.active {
	background: #0f5238;
}

.timeline-dot {
	width: 16rpx;
	height: 16rpx;
	border-radius: 50%;
	background: #707973;
}

.timeline-content {
	background: #ffffff;
	border-radius: 16rpx;
	padding: 24rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.timeline-title {
	font-size: 26rpx;
	font-weight: 700;
	color: #1a1c19;
	margin-bottom: 8rpx;
	display: block;
}

.timeline-time {
	font-size: 20rpx;
	color: #707973;
	margin-bottom: 16rpx;
	display: block;
}

.timeline-desc {
	font-size: 20rpx;
	color: #707973;
	line-height: 1.5;
	background: #f4f4ef;
	padding: 24rpx;
	border-radius: 16rpx;
	border: 2rpx solid rgba(191, 201, 193, 0.1);
}

/* 底部操作栏 */
.bottom-bar {
	position: fixed;
	bottom: 0;
	left: 0;
	width: 100%;
	background: rgba(250, 250, 245, 0.8);
	backdrop-filter: blur(20rpx);
	padding: 32rpx;
	border-top: 2rpx solid rgba(191, 201, 193, 0.1);
	z-index: 100;
}

.contact-btn {
	width: 100%;
	background: linear-gradient(135deg, #0f5238 0%, #2d6a4f 100%);
	color: #ffffff;
	font-size: 28rpx;
	font-weight: 700;
	border-radius: 24rpx;
	padding: 28rpx 0;
	border: none;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 12rpx;
	box-shadow: 0 8rpx 30rpx rgba(15, 82, 56, 0.2);
}

.contact-text {
	font-size: 28rpx;
	font-weight: 700;
}

.bottom-placeholder {
	height: 160rpx;
}
</style>