<template>
	<view style="padding: 20rpx;">
		<!-- 状态筛选 -->
		<scroll-view scroll-x="true" style="white-space: nowrap; margin-bottom: 20rpx; padding: 10rpx 0;">
			<view style="display: inline-flex;">
				<view 
					v-for="status in statusList" 
					:key="status.value"
					:style="{
						padding: '12rpx 24rpx',
						margin: '0 10rpx',
						borderRadius: '8rpx',
						fontSize: '26rpx',
						backgroundColor: activeStatus === status.value ? '#4CD964' : '#f5f5f5',
						color: activeStatus === status.value ? '#fff' : '#666',
						border: activeStatus === status.value ? '1rpx solid #4CD964' : '1rpx solid #f0f0f0'
					}"
					@click="changeStatus(status.value)"
				>
					{{ status.label }}
				</view>
			</view>
		</scroll-view>
		
		<!-- 退款申请弹窗 -->
		<view v-if="showRefundModal" class="refund-modal" @click.stop="closeRefundModal">
			<view class="refund-modal-content" @click.stop>
				<view class="refund-modal-header">
					<text class="refund-modal-title">申请退款</text>
					<view class="close-btn" @click="closeRefundModal">×</view>
				</view>
				
				<view class="refund-modal-body">
					<view class="refund-info">
						<text class="refund-info-label">退款金额</text>
						<text class="refund-info-value">¥{{ refundForm.totalPrice }}</text>
					</view>
					
					<view class="refund-info">
						<text class="refund-info-label">退款方式</text>
						<text class="refund-info-value">{{ getPaymentMethodName(refundForm.paymentMethod) }}</text>
					</view>
					
					<view class="refund-reason-section">
						<text class="refund-reason-title">退款原因</text>
						<view class="refund-reason-list">
							<view 
								v-for="(reason, index) in refundReasons" 
								:key="index"
								class="refund-reason-item"
								:class="{ 'selected': refundForm.refundReason === reason }"
								@click="selectRefundReason(reason)"
							>
								<view class="reason-radio">
									<view v-if="refundForm.refundReason === reason" class="reason-radio-inner"></view>
								</view>
								<text class="reason-text">{{ reason }}</text>
							</view>
						</view>
					</view>
					
					<view class="refund-detail-section" v-if="refundForm.refundReason === '其他原因'">
						<text class="refund-detail-title">详细说明</text>
						<textarea 
							class="refund-detail-input"
							v-model="refundForm.refundDetail"
							placeholder="请详细描述您的退款原因..."
							maxlength="200"
						></textarea>
					</view>
				</view>
				
				<view class="refund-modal-footer">
					<view class="refund-btn cancel" @click="closeRefundModal">取消</view>
					<view class="refund-btn confirm" @click="submitRefund">提交申请</view>
				</view>
			</view>
		</view>
		
		<!-- 订单列表 -->
		<view>
			<view 
				v-for="item in orderList" 
				:key="item.id" 
				@click="goToOrderDetail(item.id)"
				:style="{
					marginBottom: '20rpx',
					padding: '30rpx',
					background: '#fff',
					borderRadius: '12rpx',
					boxShadow: '0 2rpx 10rpx rgba(0, 0, 0, 0.05)',
					cursor: 'pointer'
				}"
			>
				<!-- 订单头部：订单号和状态在一行 -->
				<view style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; padding-bottom: 20rpx; border-bottom: 1rpx solid #f0f0f0">
					<!-- 订单号 -->
					<view style="flex: 1; overflow: hidden; margin-right: 20rpx;">
						<text style="color: #666; font-size: 26rpx;">
							订单号：{{ item.orderNo }}
						</text>
					</view>
					<!-- 订单状态 -->
					<view style="flex-shrink: 0;">
						<text v-if="item.status === '待支付'" style="color: #e6a23c; font-size: 24rpx; font-weight: bold;">
							{{ item.status }}
						</text>
						<text v-else-if="item.status === '待发货'" style="color: #409eff; font-size: 24rpx; font-weight: bold;">
							{{ item.status }}
						</text>
						<text v-else-if="item.status === '已发货'" style="color: #409eff; font-size: 24rpx; font-weight: bold;">
							待收货
						</text>
						<text v-else-if="item.status === '已完成'" style="color: #67c23a; font-size: 24rpx; font-weight: bold;">
							待评价
						</text>
						<text v-else-if="item.status === '已取消'" style="color: #f56c6c; font-size: 24rpx; font-weight: bold;">
							{{ item.status }}
						</text>
						<text v-else-if="item.status === '已退款'" style="color: #909399; font-size: 24rpx; font-weight: bold;">
							{{ item.status }}
						</text>
						<text v-else style="color: #666; font-size: 24rpx; font-weight: bold;">
							{{ item.status || '未知状态' }}
						</text>
					</view>
				</view>
				
				<!-- 退款状态显示 -->
				<view v-if="item.refundStatus" style="margin-bottom: 15rpx; padding: 15rpx; background: #fff8e6; border-radius: 8rpx;">
					<view style="display: flex; align-items: center; justify-content: space-between;">
						<text style="font-size: 24rpx; color: #e6a23c;">
							退款状态：{{ item.refundStatus }}
						</text>
						<text v-if="item.refundType" style="font-size: 22rpx; color: #999;">
							退回至{{ getPaymentMethodName(item.refundType) }}
						</text>
					</view>
					<text v-if="item.refundReason" style="font-size: 22rpx; color: #999; display: block; margin-top: 8rpx;">
						退款原因：{{ item.refundReason }}
					</text>
					<text v-if="item.refundRejectReason" style="font-size: 22rpx; color: #f56c6c; display: block; margin-top: 8rpx;">
						拒绝原因：{{ item.refundRejectReason }}
					</text>
				</view>
				
				<!-- 商品信息 -->
				<view style="display: flex; align-items: center; margin-bottom: 20rpx;">
					<image
						:src="getImageUrl(item.goodsImg)"
						:style="{
							width: '140rpx',
							height: '140rpx',
							borderRadius: '8rpx',
							marginRight: '20rpx',
							background: '#f5f5f5'
						}"
						mode="aspectFill"
					></image>
					<view style="flex: 1;">
						<text style="font-size: 30rpx; font-weight: bold; color: #333; line-height: 1.4; display: block; margin-bottom: 8rpx;">
							{{ item.goodsName }}
						</text>
						<text v-if="item.specials" style="font-size: 24rpx; color: #999; line-height: 1.3; display: block; margin-bottom: 12rpx;">
							{{ item.specials }}
						</text>
						<view style="display: flex; align-items: baseline;">
							<text style="font-size: 32rpx; font-weight: bold; color: #ff4757;">
								¥{{ item.price }}
							</text>
							<text v-if="item.unit" style="font-size: 24rpx; color: #999; margin: 0 8rpx;">
								/{{ item.unit }}
							</text>
							<text style="font-size: 26rpx; color: #666; margin-left: auto;">
								×{{ item.num }}
							</text>
						</view>
					</view>
				</view>
				
				<!-- 订单统计和时间 -->
				<view style="display: flex; justify-content: space-between; align-items: center; padding-top: 20rpx; border-top: 1rpx solid #f0f0f0;">
					<view style="flex: 1;">
						<text style="font-size: 24rpx; color: #999;">
							{{ formatTime(item.createTime) }}
						</text>
					</view>
					<view style="flex: 1; text-align: right; display: flex; justify-content: flex-end; align-items: center;">
					<text style="font-size: 26rpx; color: #666; margin-right: 10rpx;">
						共{{ item.num }}件商品 合计:
					</text>
					<text style="font-size: 32rpx; font-weight: bold; color: #ff4757;">
						¥{{ calculateOrderTotal(item) }}
					</text>
				</view>
				</view>
				
				<!-- 操作按钮 -->
				<view style="display: flex; justify-content: flex-end; gap: 20rpx; margin-top: 20rpx; padding-top: 20rpx; border-top: 1rpx solid #f0f0f0;">
					<!-- 待支付 -->
					<view v-if="item.status === '待支付'" style="display: flex; gap: 20rpx;">
						<view 
							@click.stop="handleCancel(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#666',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #e0e0e0'
							}"
						>
							取消订单
						</view>
						<view 
							@click.stop="handlePay(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#4CD964',
								color: '#fff',
								fontSize: '26rpx',
								borderRadius: '30rpx'
							}"
						>
							立即支付
						</view>
					</view>
					
					<!-- 待发货 -->
					<view v-if="item.status === '待发货'" style="display: flex; gap: 20rpx;">
						<view 
							v-if="item.refundStatus !== '待审核'"
							@click.stop="openRefundModal(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#e6a23c',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #e6a23c'
							}"
						>
							申请退款
						</view>
						<view 
							v-if="item.refundStatus === '待审核'"
							@click.stop="cancelRefund(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#909399',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #909399'
							}"
						>
							取消退款
						</view>
						<view 
							@click.stop="contactService"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#666',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #e0e0e0'
							}"
						>
							联系客服
						</view>
					</view>
					
					<!-- 待收货 -->
					<view v-if="item.status === '已发货'" style="display: flex; gap: 20rpx;">
						<view 
							@click.stop="handleConfirmReceipt(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#4CD964',
								color: '#fff',
								fontSize: '26rpx',
								borderRadius: '30rpx'
							}"
						>
							确认收货
						</view>
						<view 
							v-if="!item.refundStatus || item.refundStatus === '已拒绝'"
							@click.stop="openRefundModal(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#e6a23c',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #e6a23c'
							}"
						>
							申请退款
						</view>
						<view 
							v-if="item.refundStatus === '待审核'"
							@click.stop="cancelRefund(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#909399',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #909399'
							}"
						>
							取消退款
						</view>
					</view>
					
					<!-- 已完成 -->
					<view v-if="item.status === '已完成'" style="display: flex; gap: 20rpx;">
						<view 
							v-if="!item.refundStatus || item.refundStatus === '已拒绝'"
							@click.stop="openRefundModal(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#e6a23c',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #e6a23c'
							}"
						>
							申请退款
						</view>
						<view 
							v-if="item.refundStatus === '待审核'"
							@click.stop="cancelRefund(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#909399',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #909399'
							}"
						>
							取消退款
						</view>
						<view 
							@click.stop="handleBuyAgain(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#666',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #e0e0e0'
							}"
						>
							再次购买
						</view>
						<view 
							@click.stop="contactService"
							:style="{
								padding: '12rpx 32rpx',
								background: '#4CD964',
								color: '#fff',
								fontSize: '26rpx',
								borderRadius: '30rpx'
							}"
						>
							联系客服
						</view>
					</view>
					
					<!-- 已取消 -->
					<view v-if="item.status === '已取消'" style="display: flex; gap: 20rpx;">
						<view 
							@click.stop="handleDelete(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#666',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #e0e0e0'
							}"
						>
							删除订单
						</view>
						<view 
							@click.stop="handleBuyAgain(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#4CD964',
								color: '#fff',
								fontSize: '26rpx',
								borderRadius: '30rpx'
							}"
						>
							再次购买
						</view>
					</view>
					
					<!-- 已退款 -->
					<view v-if="item.status === '已退款'" style="display: flex; gap: 20rpx;">
						<view 
							@click.stop="handleBuyAgain(item)"
							:style="{
								padding: '12rpx 32rpx',
								background: '#fff',
								color: '#666',
								fontSize: '26rpx',
								borderRadius: '30rpx',
								border: '1rpx solid #e0e0e0'
							}"
						>
							再次购买
						</view>
						<view 
							@click.stop="contactService"
							:style="{
								padding: '12rpx 32rpx',
								background: '#4CD964',
								color: '#fff',
								fontSize: '26rpx',
								borderRadius: '30rpx'
							}"
						>
							联系客服
						</view>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 空状态 -->
		<view v-if="orderList.length === 0 && !loading" style="text-align: center; padding: 120rpx 30rpx;">
			<image src="/static/images/product-default.png" style="width: 300rpx; margin-bottom: 30rpx;" mode="widthFix"></image>
			<text style="display: block; margin-top: 20rpx; font-size: 28rpx; color: #999; margin-bottom: 30rpx;">
				暂无订单
			</text>
			<view 
				@click.stop="goShopping"
				:style="{
					display: 'inline-block',
					background: '#4CD964',
					color: '#fff',
					borderRadius: '30rpx',
					padding: '18rpx 50rpx',
					fontSize: '28rpx'
				}"
			>
				去购物
			</view>
		</view>
		
		<!-- 加载中 -->
		<view v-if="loading && orderList.length === 0" style="text-align: center; padding: 80rpx;">
			<view style="width: 60rpx; height: 60rpx; border: 4rpx solid #f3f3f3; border-top: 4rpx solid #4CD964; border-radius: 50%; animation: spin 1s linear infinite; margin: 0 auto 20rpx;"></view>
			<text style="color: #999; font-size: 28rpx;">加载中...</text>
		</view>
	</view>
</template>

<script>
import BASE_URL from '../../utils/config.js'
import { getImageUrl } from '../../utils/image.js'

	export default {
		data() {
			return {
				statusList: [
					{ label: '全部', value: '' },
					{ label: '待支付', value: '待支付' },
					{ label: '待发货', value: '待发货' },
					{ label: '待收货', value: '已发货' },
					{ label: '待评价', value: '已完成' },
					{ label: '已取消', value: '已取消' },
					{ label: '已退款', value: '已退款' }
				],
				orderList: [],
				activeStatus: '',
				loading: false,
				orderId: 0,
				showRefundModal: false,
				refundReasons: [
					'不想要了',
					'商品信息描述不符',
					'商品质量问题',
					'商品损坏/少件',
					'发货太慢',
					'快递一直未送达',
					'其他原因'
				],
				refundForm: {
					id: null,
					totalPrice: '0.00',
					paymentMethod: '',
					refundReason: '',
					refundDetail: ''
				}
			}
		},
		onShow() {
			const status = uni.getStorageSync('orderStatus')
			if (status) {
				if (status === '退款') {
					this.activeStatus = '退款'
				} else if (status === '待评价' || status === '已完成') {
					this.activeStatus = '已完成'
				} else if (status === '全部') {
					this.activeStatus = ''
				} else {
					this.activeStatus = status
				}
				uni.removeStorageSync('orderStatus')
			}
			this.load()
		},
		onPullDownRefresh() {
			this.load()
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 500)
		},
		methods: {
			load() {
				this.loading = true
				
				const user = uni.getStorageSync('user')
				if (!user || !user.id) {
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 1500
					})
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/login/login'
						})
					}, 1500)
					this.loading = false
					return
				}
				
				let requestPromise
				
				if (this.activeStatus === '退款') {
					requestPromise = this.$request.get('/orders/selectRefundOrders', { userId: user.id })
				} else if (this.activeStatus === '已完成') {
					requestPromise = this.$request.get('/comment/selectCanComment', { userId: user.id })
				} else {
					let params = {
						userId: user.id,
						pageNum: 1,
						pageSize: 10
					}
					if (this.activeStatus) {
						params.status = this.activeStatus
					}
					requestPromise = this.$request.get('/orders/selectPage', params)
				}
				
				requestPromise.then(res => {
					if (res && res.code === '200') {
						if (this.activeStatus === '退款' || this.activeStatus === '已完成') {
							this.orderList = res.data || []
						} else {
							this.orderList = res.data?.list || []
						}
					} else {
						uni.showToast({
							icon: 'none',
							title: res?.msg || '加载失败'
						})
						this.orderList = []
					}
				}).catch(err => {
					console.error('加载订单失败:', err)
					uni.showToast({
						icon: 'none',
						title: '网络错误'
					})
					this.orderList = []
				}).finally(() => {
					this.loading = false
				})
			},
			
			changeStatus(status) {
				this.activeStatus = status
				this.load()
			},
			
			handlePay(order) {
				if (order.status !== '待支付') {
					uni.showToast({
						title: '该订单无法支付',
						icon: 'none'
					})
					return
				}
				
				uni.showModal({
					title: '确认支付',
					content: `确定要支付订单 ${order.orderNo} 吗？\n金额：¥${order.total}`,
					success: (res) => {
						if (res.confirm) {
							this.$request.post('/orders/paySuccess/' + order.id).then(res => {
								if (res && res.code === '200') {
									uni.showToast({
										icon: 'success',
										title: '支付成功'
									})
									this.load()
								} else {
									uni.showToast({
										icon: 'none',
										title: res.msg || '支付失败'
									})
								}
							}).catch(() => {
								uni.showToast({
									icon: 'none',
									title: '支付失败'
								})
							})
						}
					}
				})
			},
			
			handleCancel(order) {
				if (order.status !== '待支付') {
					uni.showToast({
						title: '该订单无法取消',
						icon: 'none'
					})
					return
				}
				
				uni.showModal({
					title: '确认取消',
					content: `确定要取消订单 ${order.orderNo} 吗？\n取消后商品库存将恢复`,
					success: (res) => {
						if (res.confirm) {
							this.$request.put('/orders/cancel/' + order.id).then(res => {
								if (res && res.code === '200') {
									uni.showToast({
										icon: 'success',
										title: '订单已取消'
									})
									this.load()
								} else {
									uni.showToast({
										icon: 'none',
										title: res.msg || '取消失败'
									})
								}
							}).catch(() => {
								uni.showToast({
									icon: 'none',
									title: '取消失败'
								})
							})
						}
					}
				})
			},
			
			handleConfirmReceipt(order) {
				if (order.status !== '已发货') {
					uni.showToast({
						title: '该订单无法确认收货',
						icon: 'none'
					})
					return
				}
				
				uni.showModal({
					title: '确认收货',
					content: `确定已收到商品吗？\n订单号：${order.orderNo}`,
					success: (res) => {
						if (res.confirm) {
							this.$request.put('/orders/confirmReceipt/' + order.id).then(res => {
								if (res && res.code === '200') {
									uni.showToast({
										icon: 'success',
										title: '确认收货成功'
									})
									this.load()
								} else {
									uni.showToast({
										icon: 'none',
										title: res.msg || '操作失败'
									})
								}
							}).catch(() => {
								uni.showToast({
									icon: 'none',
									title: '操作失败'
								})
							})
						}
					}
				})
			},
			
			openRefundModal(order) {
				this.refundForm = {
					id: order.id,
					totalPrice: order.total,
					paymentMethod: order.paymentMethod || 'wechat',
					orderStatus: order.status,
					refundReason: '',
					refundDetail: ''
				}
				this.showRefundModal = true
			},
			
			closeRefundModal() {
				this.showRefundModal = false
				this.refundForm = {
					id: null,
					totalPrice: '0.00',
					paymentMethod: '',
					refundReason: '',
					refundDetail: ''
				}
			},
			
			selectRefundReason(reason) {
				this.refundForm.refundReason = reason
			},
			
			getPaymentMethodName(method) {
				const names = {
					'wechat': '微信支付',
					'alipay': '支付宝',
					'bank': '银行卡'
				}
				return names[method] || '微信支付'
			},
			
			submitRefund() {
				if (!this.refundForm.refundReason) {
					uni.showToast({
						title: '请选择退款原因',
						icon: 'none'
					})
					return
				}
				
				if (this.refundForm.refundReason === '其他原因' && !this.refundForm.refundDetail) {
					uni.showToast({
						title: '请填写详细说明',
						icon: 'none'
					})
					return
				}
				
				const refundData = {
					id: this.refundForm.id,
					refundReason: this.refundForm.refundReason === '其他原因' 
						? this.refundForm.refundDetail 
						: this.refundForm.refundReason
				}
				
				uni.showLoading({ title: '提交中...' })
				
				this.$request.post('/orders/applyRefund', refundData).then(res => {
					uni.hideLoading()
					if (res && res.code === '200') {
						const orderStatus = this.refundForm.orderStatus
						if (orderStatus === '待发货') {
							uni.showToast({
								icon: 'success',
								title: '退款成功',
								duration: 2000
							})
						} else {
							uni.showToast({
								icon: 'success',
								title: '退款申请已提交，等待商家审核'
							})
						}
						this.closeRefundModal()
						this.load()
					} else {
						uni.showToast({
							icon: 'none',
							title: res.msg || '申请失败'
						})
					}
				}).catch(() => {
					uni.hideLoading()
					uni.showToast({
						icon: 'none',
						title: '申请失败'
					})
				})
			},
			
			cancelRefund(order) {
				uni.showModal({
					title: '取消退款',
					content: '确定要取消退款申请吗？',
					success: (res) => {
						if (res.confirm) {
							this.$request.put('/orders/cancelRefund/' + order.id).then(res => {
								if (res && res.code === '200') {
									uni.showToast({
										icon: 'success',
										title: '已取消退款'
									})
									this.load()
								} else {
									uni.showToast({
										icon: 'none',
										title: res.msg || '操作失败'
									})
								}
							}).catch(() => {
								uni.showToast({
									icon: 'none',
									title: '操作失败'
								})
							})
						}
					}
				})
			},
			
			handleDelete(order) {
				if (order.status !== '已取消') {
					uni.showToast({
						title: '只能删除已取消的订单',
						icon: 'none'
					})
					return
				}
				
				if (!order.id) {
					uni.showToast({
						title: '订单ID不能为空',
						icon: 'none'
					})
					return
				}
				
				uni.showModal({
					title: '删除订单',
					content: `确定要永久删除订单 ${order.orderNo} 吗？`,
					success: (res) => {
						if (res.confirm) {
							this.$request.delete('/orders/delete/' + order.id).then(res => {
								if (res.code === '200') {
									uni.showToast({
										icon: 'success',
										title: '删除成功'
									})
									this.load()
								} else {
									uni.showToast({
										icon: 'none',
										title: res.msg
									})
								}
							}).catch(() => {
								uni.showToast({
									icon: 'none',
									title: '删除失败'
								})
							})
						}
					}
				})
			},
			
			handleBuyAgain(order) {
				if (!order.goodsId) {
					uni.showToast({
						title: '商品信息错误',
						icon: 'none'
					})
					return
				}
				
				uni.navigateTo({
					url: `/pages/product/detail?id=${order.goodsId}`
				})
			},
			
			contactService() {
				uni.showModal({
					title: '联系客服',
					content: '客服电话：11111111\n工作时间：9:00-18:00',
					showCancel: false,
					confirmText: '确定'
				})
			},
			
			goShopping() {
				uni.switchTab({
					url: '/pages/index/index'
				})
			},
			
			formatTime(time) {
				if (!time) return ''
				if (typeof time === 'number') {
					return new Date(time).toLocaleString()
				}
				return time.replace('T', ' ')
			},

			// 计算订单总金额
			calculateOrderTotal(item) {
				// 优先使用totalAmount或total字段
				if (item.totalAmount && parseFloat(item.totalAmount) > 0) {
					return parseFloat(item.totalAmount).toFixed(2)
				}
				if (item.total && parseFloat(item.total) > 0) {
					return parseFloat(item.total).toFixed(2)
				}
				// 如果没有总金额，使用 price * num 计算
				const price = parseFloat(item.price) || 0
				const num = parseInt(item.num) || 1
				const total = price * num
				return total.toFixed(2)
			},

			getImageUrl,
			// 新增：跳转到订单详情
				goToOrderDetail(orderId) {
					if (!orderId) {
						uni.showToast({
							title: '订单ID不能为空',
							icon: 'none'
						})
						return
					}
					
					uni.navigateTo({
						url: `/pages/order/detail?id=${orderId}`
					})
			}
		}
	}
</script>

<style>
	@keyframes spin {
		0% { transform: rotate(0deg); }
		100% { transform: rotate(360deg); }
	}
	
	.refund-modal {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 999;
	}
	
	.refund-modal-content {
		width: 90%;
		max-width: 650rpx;
		background: #fff;
		border-radius: 20rpx;
		overflow: hidden;
	}
	
	.refund-modal-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}
	
	.refund-modal-title {
		font-size: 32rpx;
		font-weight: bold;
		color: #333;
	}
	
	.close-btn {
		font-size: 48rpx;
		color: #999;
		line-height: 1;
	}
	
	.refund-modal-body {
		padding: 30rpx;
		max-height: 60vh;
		overflow-y: auto;
	}
	
	.refund-info {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f5f5f5;
	}
	
	.refund-info-label {
		font-size: 28rpx;
		color: #666;
	}
	
	.refund-info-value {
		font-size: 28rpx;
		color: #333;
		font-weight: bold;
	}
	
	.refund-reason-section {
		margin-top: 30rpx;
	}
	
	.refund-reason-title {
		font-size: 28rpx;
		color: #333;
		font-weight: bold;
		display: block;
		margin-bottom: 20rpx;
	}
	
	.refund-reason-list {
		display: flex;
		flex-direction: column;
		gap: 15rpx;
	}
	
	.refund-reason-item {
		display: flex;
		align-items: center;
		padding: 20rpx;
		background: #f8f8f8;
		border-radius: 10rpx;
		border: 2rpx solid transparent;
		transition: all 0.3s;
	}
	
	.refund-reason-item.selected {
		background: #f0fff0;
		border-color: #4CD964;
	}
	
	.reason-radio {
		width: 36rpx;
		height: 36rpx;
		border: 2rpx solid #ddd;
		border-radius: 50%;
		margin-right: 20rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.refund-reason-item.selected .reason-radio {
		border-color: #4CD964;
	}
	
	.reason-radio-inner {
		width: 20rpx;
		height: 20rpx;
		background: #4CD964;
		border-radius: 50%;
	}
	
	.reason-text {
		font-size: 28rpx;
		color: #333;
	}
	
	.refund-detail-section {
		margin-top: 30rpx;
	}
	
	.refund-detail-title {
		font-size: 28rpx;
		color: #333;
		font-weight: bold;
		display: block;
		margin-bottom: 20rpx;
	}
	
	.refund-detail-input {
		width: 100%;
		height: 200rpx;
		padding: 20rpx;
		background: #f8f8f8;
		border-radius: 10rpx;
		font-size: 28rpx;
		color: #333;
	}
	
	.refund-modal-footer {
		display: flex;
		gap: 20rpx;
		padding: 30rpx;
		border-top: 1rpx solid #f0f0f0;
	}
	
	.refund-btn {
		flex: 1;
		padding: 24rpx 0;
		text-align: center;
		border-radius: 40rpx;
		font-size: 30rpx;
	}
	
	.refund-btn.cancel {
		background: #f5f5f5;
		color: #666;
	}
	
	.refund-btn.confirm {
		background: #4CD964;
		color: #fff;
	}
</style>