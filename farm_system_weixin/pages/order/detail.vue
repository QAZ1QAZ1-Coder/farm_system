<template>
	<view class="container">
		<scroll-view class="content-scroll" scroll-y="true">
			<!-- 订单状态卡片 -->
			<view class="status-card" :class="getStatusCardClass()">
				<view class="status-header">
					<view class="status-icon">
						<uni-icons :type="getStatusIcon()" size="32" color="#ffffff"></uni-icons>
					</view>
					<view class="status-info">
						<text class="status-title">{{ getStatusTitle() }}</text>
						<text class="status-desc">{{ getStatusDesc() }}</text>
					</view>
				</view>
				
				<!-- 操作按钮 -->
				<view class="status-actions" v-if="orderInfo.status === '已发货' || orderInfo.status === '已完成'">
					<button class="action-btn outline" v-if="orderInfo.status === '已发货'" @click="viewLogistics">
						<uni-icons type="paperplane" size="16" color="#ffffff"></uni-icons>
						<text>追踪物流</text>
					</button>
					<button class="action-btn primary" v-if="orderInfo.status === '已完成'" @click="goToComment">
						<text>评价商品</text>
					</button>
				</view>
			</view>
			
			<!-- 收货地址 -->
			<view class="info-card">
				<view class="card-header">
					<view class="header-icon">
						<uni-icons type="location-filled" size="20" color="#0f5238"></uni-icons>
					</view>
					<text class="card-title">收货地址</text>
					<text class="change-btn" v-if="orderInfo.status === '待发货'" @click="showAddressSelect">修改</text>
				</view>
				<view class="address-content" v-if="orderInfo.addressInfo">
				<view class="address-user">
					<text class="user-name">{{ getConsignee() }}</text>
					<text class="user-phone">{{ maskPhone(getPhone()) }}</text>
				</view>
				<text class="address-detail">{{ getAddressDetail() }}</text>
			</view>
			<view class="address-content" v-else>
				<view class="address-user">
					<text class="user-name">未知</text>
				</view>
				<text class="address-detail">暂无地址信息</text>
			</view>
			</view>
			
			<!-- 商品清单 -->
			<view class="info-card">
				<view class="card-header">
					<view class="header-icon">
						<uni-icons type="list" size="20" color="#0f5238"></uni-icons>
					</view>
					<text class="card-title">商品清单</text>
					<text class="goods-count">共 {{ totalItemsNum() }} 件商品</text>
				</view>
				
				<!-- 物流信息提示 -->
				<view class="logistics-info" v-if="showLogisticsInfo()">
					<view class="logistics-item">
						<uni-icons type="location" size="20" color="#0f5238" class="logistics-icon"></uni-icons>
						<view class="logistics-content">
							<text class="logistics-text">{{ getLogisticsText() }}</text>
							<text class="logistics-time">{{ getLogisticsTime() }}</text>
						</view>
					</view>
				</view>
				
				<view class="goods-list">
					<view 
						class="goods-item" 
						v-for="(item, index) in orderItems" 
						:key="item.id"
						@click="goToGoodsDetail(item.goodsId)"
					>
						<image 
							:src="getImageUrl(item.goodsImg)" 
							mode="aspectFill"
							class="goods-image"
						></image>
						<view class="goods-info">
							<text class="goods-name">{{ item.goodsName || '未知商品' }}</text>
							<text class="goods-spec" v-if="item.specials">{{ item.specials }}</text>
							<view class="goods-price-row">
								<text class="goods-price">¥{{ formatPrice(item.price) }}</text>
								<text class="goods-num">x{{ item.num || 1 }}</text>
							</view>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 订单信息 -->
			<view class="info-card">
				<view class="card-header">
					<view class="header-icon">
						<uni-icons type="info-filled" size="20" color="#0f5238"></uni-icons>
					</view>
					<text class="card-title">订单信息</text>
				</view>
				<view class="info-list">
					<view class="info-item">
						<text class="info-label">订单编号</text>
						<view class="info-value-wrapper">
							<text class="info-value">{{ orderInfo.orderNo || '未知' }}</text>
							<uni-icons type="copy" size="16" color="#707973" @click="copyOrderNo"></uni-icons>
						</view>
					</view>
					<view class="info-item">
						<text class="info-label">下单时间</text>
						<text class="info-value">{{ formatTime(orderInfo.time) }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">支付方式</text>
						<text class="info-value">{{ getPaymentMethodName(orderInfo.paymentMethod) }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">配送方式</text>
						<text class="info-value">极速冷链专送</text>
					</view>
				</view>
			</view>
			
			<!-- 金额明细 -->
			<view class="info-card amount-card">
				<view class="amount-row">
					<text class="amount-label">商品总计</text>
					<text class="amount-value">¥{{ formatPrice(calculateGoodsTotal()) }}</text>
				</view>
				<view class="amount-row">
					<text class="amount-label">运费</text>
					<text class="amount-value">¥0.00</text>
				</view>
				<view class="amount-row" v-if="orderInfo.discount && orderInfo.discount > 0">
					<text class="amount-label">活动优惠</text>
					<text class="amount-value discount">-¥{{ formatPrice(orderInfo.discount) }}</text>
				</view>
				<view class="amount-divider"></view>
				<view class="amount-row total">
					<text class="amount-label">实付款</text>
					<text class="amount-total">¥{{ formatPrice(calculateActualPay()) }}</text>
				</view>
			</view>
			
			
			
			<view class="bottom-placeholder"></view>
		</scroll-view>
		
		<!-- 底部操作栏 -->
		<view class="bottom-bar">
			<!-- 待支付 -->
			<view class="bottom-actions" v-if="orderInfo.status === '待支付'">
				<button class="bottom-btn outline" @click="handleCancel">取消订单</button>
				<button class="bottom-btn primary" @click="handlePay">
						<text>立即支付</text>
						<text class="pay-amount">¥{{ formatPrice(calculateGoodsTotal()) }}</text>
					</button>
			</view>
			
			<!-- 待发货 -->
			<view class="bottom-actions" v-if="orderInfo.status === '待发货'">
				<button 
					class="bottom-btn outline" 
					v-if="orderInfo.refundStatus !== '待审核'"
					@click="openRefundModal"
				>
					申请退款
				</button>
				<button 
					class="bottom-btn outline" 
					v-if="orderInfo.refundStatus === '待审核'"
					@click="cancelRefund"
				>
					取消退款
				</button>
				<button class="bottom-btn outline" @click="contactService">联系客服</button>
			</view>
			
			<!-- 已发货 -->
			<view class="bottom-actions" v-if="orderInfo.status === '已发货'">
				<button class="bottom-btn outline" @click="viewLogistics">查看物流</button>
				<button class="bottom-btn tertiary" @click="handleConfirmReceipt">确认收货</button>
			</view>
			
			<!-- 已完成 -->
			<view class="bottom-actions" v-if="orderInfo.status === '已完成'">
				<button 
					class="bottom-btn outline" 
					v-if="!orderInfo.refundStatus || orderInfo.refundStatus === '已拒绝'"
					@click="openRefundModal"
				>
					申请售后
				</button>
				<button 
					class="bottom-btn outline" 
					v-if="orderInfo.refundStatus === '待审核'"
					@click="cancelRefund"
				>
					取消退款
				</button>
				<button class="bottom-btn primary" @click="goToComment">去评价</button>
			</view>
			
			<!-- 已取消 -->
			<view class="bottom-actions" v-if="orderInfo.status === '已取消'">
				<button class="bottom-btn outline" @click="handleDelete">删除订单</button>
				<button class="bottom-btn primary" @click="handleBuyAgain">再次购买</button>
			</view>
			
			<!-- 已退款 -->
			<view class="bottom-actions" v-if="orderInfo.status === '已退款'">
				<button class="bottom-btn outline" @click="handleBuyAgain">再次购买</button>
				<button class="bottom-btn primary" @click="contactService">联系客服</button>
			</view>
		</view>
		
		<!-- 退款申请弹窗 -->
		<view class="modal-overlay" v-if="showRefundModal" @click="closeRefundModal">
			<view class="refund-modal" @click.stop>
				<view class="modal-header">
					<text class="modal-title">申请退款</text>
					<view class="close-btn" @click="closeRefundModal">
						<uni-icons type="close" size="20" color="#707973"></uni-icons>
					</view>
				</view>
				<view class="modal-body">
					<view class="refund-info-row">
						<text class="info-label">退款金额</text>
						<text class="info-value price">¥{{ refundForm.totalPrice }}</text>
					</view>
					<view class="refund-info-row">
						<text class="info-label">退款方式</text>
						<text class="info-value">{{ getPaymentMethodName(refundForm.paymentMethod) }}</text>
					</view>
					<view class="reason-section">
						<text class="section-label">退款原因</text>
						<view class="reason-list">
							<view 
								class="reason-item" 
								:class="{ 'selected': refundForm.refundReason === reason }"
								v-for="(reason, index) in refundReasons" 
								:key="index"
								@click="selectRefundReason(reason)"
							>
								<view class="reason-radio">
									<view class="radio-inner" v-if="refundForm.refundReason === reason"></view>
								</view>
								<text class="reason-text">{{ reason }}</text>
							</view>
						</view>
					</view>
					<view class="detail-section" v-if="refundForm.refundReason === '其他原因'">
						<text class="section-label">详细说明</text>
						<textarea 
							class="detail-input"
							v-model="refundForm.refundDetail"
							placeholder="请详细描述您的退款原因..."
							maxlength="200"
						></textarea>
					</view>
				</view>
				<view class="modal-footer">
					<button class="btn-cancel" @click="closeRefundModal">取消</button>
					<button class="btn-confirm" @click="submitRefund">提交申请</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import BASE_URL from '../../utils/config.js'
import { getImageUrl } from '../../utils/image.js'

	export default {
		data() {
			return {
				orderId: '',
				orderInfo: {},
				orderItems: [],
				orderLogs: [],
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
		onLoad(options) {
			this.orderId = options.id
			this.loadOrderDetail()
		},
		onShow() {
			if (this.orderId) {
				this.loadOrderDetail()
			}
			
			// 检查是否从地址选择页面返回
			const selectedAddress = uni.getStorageSync('selected_address')
			const fromPage = uni.getStorageSync('from_page')
			if (selectedAddress && fromPage === 'order_detail') {
				// 清除存储的地址信息
				uni.removeStorageSync('selected_address')
				uni.removeStorageSync('from_page')
				// 重新加载订单详情，以显示更新后的地址
				this.loadOrderDetail()
			}
		},
		methods: {
			async loadOrderDetail() {
				if (!this.orderId) return
				
				try {
					const res = await this.$request.get(`/orders/selectById/${this.orderId}`)
					if (res && res.code === '200') {
						this.orderInfo = res.data || {}
						console.log('订单详情数据:', this.orderInfo)
						// 加载同订单号的所有商品
						await this.loadOrderItems()
						// 加载地址信息
						await this.loadAddressInfo()
						this.loadOrderLogs()
					}
				} catch (error) {
					console.error('加载订单详情失败:', error)
					uni.showToast({ title: '加载失败', icon: 'none' })
				}
			},
			
			async loadOrderItems() {
				if (!this.orderInfo.orderNo) {
					console.warn('订单号不存在，使用当前订单信息')
					this.orderItems = [this.orderInfo]
					return
				}
				
				try {
					console.log('加载订单商品, orderNo:', this.orderInfo.orderNo)
					const res = await this.$request.get('/orders/selectAll', {
						orderNo: this.orderInfo.orderNo
					})
					console.log('订单商品响应:', res)
					if (res && res.code === '200') {
						const items = res.data || []
						console.log('订单商品列表:', items)
						if (items.length > 0) {
							this.orderItems = items.map(item => ({
								...item,
								goodsId: item.goodsId || item.goods_id,
								goodsName: item.goodsName || item.goods_name || '未知商品',
								goodsImg: item.goodsImg || item.goods_img || '',
								price: item.price || item.totalAmount || item.total_amount || 0,
								num: item.num || 1,
								specials: item.specials || ''
							}))
						} else {
							this.orderItems = [{
								...this.orderInfo,
								goodsId: this.orderInfo.goodsId || this.orderInfo.goods_id,
								goodsName: this.orderInfo.goodsName || this.orderInfo.goods_name || '未知商品',
								goodsImg: this.orderInfo.goodsImg || this.orderInfo.goods_img || '',
								price: this.orderInfo.price || this.orderInfo.totalAmount || this.orderInfo.total_amount || 0,
								num: this.orderInfo.num || 1
							}]
						}
					} else {
						this.orderItems = [{
							...this.orderInfo,
							goodsId: this.orderInfo.goodsId || this.orderInfo.goods_id,
							goodsName: this.orderInfo.goodsName || this.orderInfo.goods_name || '未知商品',
							goodsImg: this.orderInfo.goodsImg || this.orderInfo.goods_img || '',
							price: this.orderInfo.price || this.orderInfo.totalAmount || this.orderInfo.total_amount || 0,
							num: this.orderInfo.num || 1
						}]
					}
				} catch (error) {
					console.error('加载订单商品失败:', error)
					this.orderItems = [{
						...this.orderInfo,
						goodsId: this.orderInfo.goodsId || this.orderInfo.goods_id,
						goodsName: this.orderInfo.goodsName || this.orderInfo.goods_name || '未知商品',
						goodsImg: this.orderInfo.goodsImg || this.orderInfo.goods_img || '',
						price: this.orderInfo.price || this.orderInfo.totalAmount || this.orderInfo.total_amount || 0,
						num: this.orderInfo.num || 1
					}]
				}
			},
			
			async loadAddressInfo() {
				// 根据订单中的地址ID获取完整地址信息
				const addressId = this.orderInfo.addressId || this.orderInfo.address_id
				if (!addressId) {
					console.log('订单中没有地址ID')
					return
				}
				
				try {
					const res = await this.$request.get(`/address/selectById/${addressId}`)
					if (res && res.code === '200') {
						// 将获取到的地址信息添加到订单信息中
						this.orderInfo.addressInfo = res.data || {}
						console.log('加载地址信息成功:', this.orderInfo.addressInfo)
					}
				} catch (error) {
					console.error('加载地址信息失败:', error)
				}
			},
			
			loadOrderLogs() {
				// 订单日志接口不存在，直接跳过
				console.log('订单日志接口不存在，跳过加载')
				this.orderLogs = []
			},
			
			getStatusCardClass() {
				switch (this.orderInfo.status) {
					case '待支付': return 'status-pending'
					case '待发货': return 'status-processing'
					case '已发货': return 'status-shipped'
					case '已完成': return 'status-completed'
					case '已取消': return 'status-cancelled'
					case '已退款': return 'status-refunded'
					default: return 'status-pending'
				}
			},
			
			getStatusIcon() {
				switch (this.orderInfo.status) {
					case '待支付': return 'clock'
					case '待发货': return 'box'
					case '已发货': return 'paperplane'
					case '已完成': return 'checkmarkempty'
					case '已取消': return 'closeempty'
					case '已退款': return 'refreshempty'
					default: return 'info'
				}
			},
			
			getStatusTitle() {
				if (this.orderInfo.refundStatus && this.orderInfo.refundStatus !== '已拒绝') {
					return this.orderInfo.refundStatus
				}
				switch (this.orderInfo.status) {
					case '待支付': return '等待付款'
					case '待发货': return '待发货'
					case '已发货': return '待收货'
					case '已完成': return '待评价'
					case '已取消': return '已取消'
					case '已退款': return '已退款'
					default: return this.orderInfo.status
				}
			},
			
			getStatusDesc() {
				switch (this.orderInfo.status) {
					case '待支付': return '请在30分钟内完成支付，超时订单将自动取消'
					case '待发货': return '商家正在准备您的商品，请耐心等待'
					case '已发货': return '感谢您在 Terra & Vine 购物，您的包裹已妥投。'
					case '已完成': return '订单已完成，期待您的评价'
					case '已取消': return '订单已取消，商品库存已恢复'
					case '已退款': return '退款已原路返回，请注意查收'
					default: return ''
				}
			},
			
			getConsignee() {
				// 检查地址信息的不同可能存储位置
				const address = this.orderInfo.addressInfo || this.orderInfo.address || this.orderInfo.address_id
				return address?.consignee || address?.name || '未知'
			},
			
			getPhone() {
				const address = this.orderInfo.addressInfo || this.orderInfo.address || this.orderInfo.address_id
				return address?.phone || address?.mobile || ''
			},
			
			maskPhone(phone) {
				if (!phone || phone.length < 11) return phone
				return phone.substring(0, 3) + '****' + phone.substring(7)
			},
			
			getAddressDetail() {
				const address = this.orderInfo.addressInfo || this.orderInfo.address || this.orderInfo.address_id
				if (!address) return '到达购买地址'
				return `${address.province || ''}${address.city || ''}${address.district || ''}${address.detail || ''}${address.address || ''}`
			},
			
			// 物流信息相关方法
			showLogisticsInfo() {
				// 已发货、已完成、已退款状态下显示物流信息
				return this.orderInfo.status === '已发货' || 
					   this.orderInfo.status === '已完成' || 
					   this.orderInfo.status === '已退款' ||
					   (this.orderInfo.refundStatus && this.orderInfo.refundStatus !== '已拒绝')
			},
			
			getLogisticsText() {
				if (this.orderInfo.refundStatus && this.orderInfo.refundStatus !== '已拒绝') {
					return `退款申请已${this.orderInfo.refundStatus}`
				}
				if (this.orderInfo.status === '已退款') {
					return '退款已处理完成，款项将原路返回'
				}
				if (this.orderInfo.status === '已完成') {
					return '包裹已送达，感谢您的购买'
				}
				if (this.orderInfo.status === '已发货') {
					return '包裹已到达：' + (this.orderInfo.logisticsInfo?.location || '配送中心')
				}
				return ''
			},
			
			getLogisticsTime() {
				// 生成当前时间或使用订单时间
				if (this.orderInfo.time) {
					return this.formatTime(this.orderInfo.time)
				}
				return this.formatTime(new Date())
			},
			
			isDefaultAddress() {
				return this.orderInfo.addressInfo?.isDefault || false
			},
			
			formatPrice(price) {
				if (!price) return '0.00'
				return parseFloat(price).toFixed(2)
			},
			
			formatTime(time) {
				if (!time) return ''
				const date = new Date(time)
				const year = date.getFullYear()
				const month = String(date.getMonth() + 1).padStart(2, '0')
				const day = String(date.getDate()).padStart(2, '0')
				const hour = String(date.getHours()).padStart(2, '0')
				const minute = String(date.getMinutes()).padStart(2, '0')
				const second = String(date.getSeconds()).padStart(2, '0')
				return `${year}-${month}-${day} ${hour}:${minute}:${second}`
			},
			
			getPaymentMethodName(method) {
				const map = {
					'wechat': '微信支付',
					'alipay': '支付宝',
					'balance': '余额支付',
					'bank': '银行卡'
				}
				return map[method] || '在线支付'
			},
			
			calculateGoodsTotal() {
				console.log('calculateGoodsTotal - orderInfo:', this.orderInfo)
				console.log('calculateGoodsTotal - orderItems:', this.orderItems)
				
				if (this.orderInfo && this.orderInfo.totalAmount) {
					const amount = parseFloat(this.orderInfo.totalAmount)
					if (!isNaN(amount) && amount > 0) {
						console.log('使用 totalAmount:', amount)
						return amount.toFixed(2)
					}
				}
				if (this.orderInfo && this.orderInfo.totalPrice) {
					const price = parseFloat(this.orderInfo.totalPrice)
					if (!isNaN(price) && price > 0) {
						console.log('使用 totalPrice:', price)
						return price.toFixed(2)
					}
				}
				if (this.orderInfo && this.orderInfo.total) {
					const total = parseFloat(this.orderInfo.total)
					if (!isNaN(total) && total > 0) {
						console.log('使用 total:', total)
						return total.toFixed(2)
					}
				}
				
				let calculatedTotal = 0
				if (this.orderItems && this.orderItems.length > 0) {
					this.orderItems.forEach(item => {
						const itemPrice = parseFloat(item.price) || 0
						const itemNum = parseInt(item.num) || 1
						calculatedTotal += itemPrice * itemNum
						console.log('商品计算:', item.goodsName, '价格:', itemPrice, '数量:', itemNum)
					})
				}
				
				console.log('最终计算结果:', calculatedTotal)
				return calculatedTotal.toFixed(2)
			},
			
			calculateActualPay() {
				const total = parseFloat(this.calculateGoodsTotal()) || 0
				const discount = parseFloat(this.orderInfo.discount) || 0
				return (total - discount).toFixed(2)
			},
			
			totalItemsNum() {
				return this.orderItems.reduce((sum, item) => sum + (parseInt(item.num) || 1), 0)
			},
			
			goBack() {
				uni.navigateBack()
			},
			
			shareOrder() {
				uni.showToast({ title: '分享功能开发中', icon: 'none' })
			},
			
			copyOrderNo() {
				uni.setClipboardData({
					data: this.orderInfo.orderNo || '',
					success: () => {
						uni.showToast({ title: '已复制', icon: 'success' })
					}
				})
			},
			
			goToGoodsDetail(goodsId) {
				uni.navigateTo({
					url: `/pages/product/detail?id=${goodsId}`
				})
			},
			
			handlePay() {
				uni.navigateTo({
					url: `/pages/settle/settle?orderId=${this.orderInfo.id}`
				})
			},
			
			handleCancel() {
				uni.showModal({
					title: '提示',
					content: '确定取消该订单吗？',
					success: (res) => {
						if (res.confirm) {
							this.$request.put('/orders/cancel/' + this.orderInfo.id).then(res => {
								if (res && res.code === '200') {
									uni.showToast({ title: '取消成功', icon: 'success' })
									this.loadOrderDetail()
								} else {
									uni.showToast({ title: res.msg || '取消失败', icon: 'none' })
								}
							})
						}
					}
				})
			},
			
			handleConfirmReceipt() {
				uni.showModal({
					title: '提示',
					content: '确认已收到商品吗？',
					success: (res) => {
						if (res.confirm) {
							this.$request.put('/orders/confirmReceipt/' + this.orderInfo.id).then(res => {
								if (res && res.code === '200') {
									uni.showToast({ title: '确认成功', icon: 'success' })
									this.loadOrderDetail()
								} else {
									uni.showToast({ title: res.msg || '确认失败', icon: 'none' })
								}
							})
						}
					}
				})
			},
			
			goToComment() {
				const goodsInfo = {
					goodsId: this.orderInfo.goodsId,
					goodsName: encodeURIComponent(this.orderInfo.goodsName),
					goodsImg: encodeURIComponent(this.orderInfo.goodsImg || ''),
					price: this.orderInfo.price,
					orderId: this.orderInfo.id
				}
				uni.navigateTo({
					url: `/pages/comment/publish?goodsId=${goodsInfo.goodsId}&goodsName=${goodsInfo.goodsName}&goodsImg=${goodsInfo.goodsImg}&price=${goodsInfo.price}&orderId=${goodsInfo.orderId}`
				})
			},
			
			handleBuyAgain() {
				uni.navigateTo({
					url: `/pages/product/detail?id=${this.orderInfo.goodsId}`
				})
			},
			
			handleDelete() {
				uni.showModal({
					title: '提示',
					content: '确定删除该订单吗？删除后仅从您的列表中移除，商家仍可查看订单数据',
					success: (res) => {
						if (res.confirm) {
							this.$request.delete(`/orders/delete/${this.orderInfo.id}`).then(res => {
								if (res && res.code === '200') {
									uni.showToast({ title: '已删除', icon: 'success' })
									setTimeout(() => {
										uni.navigateBack()
									}, 1000)
								} else {
									uni.showToast({ title: res.msg || '删除失败', icon: 'none' })
								}
							})
						}
					}
				})
			},
			
			contactService() {
				uni.showToast({ title: '客服功能开发中', icon: 'none' })
			},
			
			showAddressSelect() {
				uni.navigateTo({
					url: '/pages/address/address?from=order_detail&orderId=' + this.orderId
				})
			},
			
			viewLogistics() {
				uni.showToast({ title: '查看物流功能开发中', icon: 'none' })
			},
			
			openRefundModal() {
				this.refundForm = {
					id: this.orderInfo.id,
					totalPrice: this.calculateGoodsTotal(),
					paymentMethod: this.orderInfo.paymentMethod || 'wechat',
					refundReason: '',
					refundDetail: ''
				}
				this.showRefundModal = true
			},
			
			closeRefundModal() {
				this.showRefundModal = false
			},
			
			selectRefundReason(reason) {
				this.refundForm.refundReason = reason
			},
			
			submitRefund() {
				if (!this.refundForm.refundReason) {
					uni.showToast({ title: '请选择退款原因', icon: 'none' })
					return
				}
				
				this.$request.post('/orders/applyRefund', this.refundForm).then(res => {
					if (res && res.code === '200') {
						uni.showToast({ title: '申请已提交', icon: 'success' })
						this.closeRefundModal()
						this.loadOrderDetail()
					} else {
						uni.showToast({ title: res.msg || '申请失败', icon: 'none' })
					}
				})
			},
			
			getImageUrl,
			
			cancelRefund() {
				uni.showModal({
					title: '提示',
					content: '确定取消退款申请吗？',
					success: (res) => {
						if (res.confirm) {
							this.$request.put('/orders/cancelRefund/' + this.orderInfo.id).then(res => {
								if (res && res.code === '200') {
									uni.showToast({ title: '已取消', icon: 'success' })
									this.loadOrderDetail()
								} else {
									uni.showToast({ title: res.msg || '取消失败', icon: 'none' })
								}
							}).catch(error => {
								console.error('取消退款失败:', error)
								uni.showToast({ title: '取消退款失败', icon: 'none' })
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
		background: #fafaf5;
	}
	
	/* 内容滚动区域 */
	.content-scroll {
		height: calc(100vh - 160rpx);
	}
	
	/* 状态卡片 */
	.status-card {
		background: #0f5238;
		border-radius: 0 0 36rpx 36rpx;
		padding: 40rpx 30rpx;
		margin-bottom: 30rpx;
	}
	
	.status-card.status-pending { background: #e6a23c; }
	.status-card.status-processing { background: #0f5238; }
	.status-card.status-shipped { background: #0f5238; }
	.status-card.status-completed { background: #0f5238; }
	.status-card.status-cancelled { background: #707973; }
	.status-card.status-refunded { background: #707973; }
	
	.status-header {
		display: flex;
		align-items: center;
		gap: 20rpx;
	}
	
	.status-icon {
		width: 72rpx;
		height: 72rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.2);
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.status-info {
		flex: 1;
	}
	
	.status-title {
		display: block;
		font-size: 36rpx;
		font-weight: 700;
		color: #ffffff;
		margin-bottom: 8rpx;
	}
	
	.status-desc {
		font-size: 24rpx;
		color: rgba(255, 255, 255, 0.8);
		line-height: 1.4;
	}
	
	.status-actions {
		display: flex;
		gap: 20rpx;
		margin-top: 30rpx;
	}
	
	.action-btn {
		flex: 1;
		padding: 20rpx 0;
		border-radius: 32rpx;
		font-size: 26rpx;
		font-weight: 600;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
		border: none;
	}
	
	.action-btn.outline {
		background: rgba(255, 255, 255, 0.2);
		color: #ffffff;
	}
	
	.action-btn.primary {
		background: #ffffff;
		color: #0f5238;
	}
	
	/* 信息卡片 */
	.info-card {
		background: #ffffff;
		border-radius: 24rpx;
		padding: 30rpx;
		margin: 0 30rpx 24rpx;
		box-shadow: 0 4rpx 20rpx rgba(15, 82, 56, 0.05);
	}
	
	.card-header {
		display: flex;
		align-items: center;
		gap: 16rpx;
		margin-bottom: 24rpx;
	}
	
	.header-icon {
		width: 48rpx;
		height: 48rpx;
		border-radius: 12rpx;
		background: rgba(15, 82, 56, 0.1);
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.card-title {
				flex: 1;
				font-size: 30rpx;
				font-weight: 700;
				color: #1a1c19;
			}

			.change-btn {
				font-size: 24rpx;
				color: #0f5238;
				font-weight: 600;
				padding: 8rpx 20rpx;
				background: rgba(15, 82, 56, 0.05);
				border-radius: 24rpx;
			}
	
	.goods-count {
		font-size: 24rpx;
		color: #707973;
	}
	
	/* 地址内容 */
	.address-content {
		padding-left: 64rpx;
	}
	
	.address-user {
		display: flex;
		align-items: center;
		gap: 20rpx;
		margin-bottom: 12rpx;
	}
	
	.user-name {
		font-size: 30rpx;
		font-weight: 600;
		color: #1a1c19;
	}
	
	.user-phone {
		font-size: 26rpx;
		color: #707973;
	}
	
	.address-detail {
		font-size: 26rpx;
		color: #404943;
		line-height: 1.5;
	}
	
	/* 商品列表 */
	.logistics-info {
				padding: 20rpx 0;
				margin-bottom: 20rpx;
				border-bottom: 2rpx solid rgba(191, 201, 193, 0.2);
			}
			
			.logistics-item {
				display: flex;
				align-items: flex-start;
				gap: 16rpx;
				padding-left: 64rpx;
			}
			
			.logistics-icon {
				margin-top: 4rpx;
			}
			
			.logistics-content {
				flex: 1;
			}
			
			.logistics-text {
				display: block;
				font-size: 26rpx;
				color: #1a1c19;
				font-weight: 600;
				margin-bottom: 8rpx;
			}
			
			.logistics-time {
				font-size: 22rpx;
				color: #707973;
			}
			
			.goods-list {
				padding-left: 64rpx;
			}
	
	.goods-item {
		display: flex;
		gap: 20rpx;
	}
	
	.goods-image {
		width: 160rpx;
		height: 160rpx;
		border-radius: 16rpx;
		background: #f4f4ef;
	}
	
	.goods-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}
	
	.goods-name {
		font-size: 30rpx;
		font-weight: 700;
		color: #1a1c19;
		line-height: 1.4;
		margin-bottom: 12rpx;
	}
	
	.goods-spec {
		font-size: 24rpx;
		color: #707973;
		margin-bottom: 16rpx;
	}
	
	.goods-price-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	
	.goods-price {
		font-size: 32rpx;
		font-weight: 700;
		color: #0f5238;
	}
	
	.goods-num {
		font-size: 24rpx;
		color: #707973;
	}
	
	/* 信息列表 */
	.info-list {
		padding-left: 64rpx;
	}
	
	.info-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}
	
	.info-item:last-child {
		margin-bottom: 0;
	}
	
	.info-label {
		font-size: 26rpx;
		color: #707973;
	}
	
	.info-value-wrapper {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}
	
	.info-value {
		font-size: 26rpx;
		color: #1a1c19;
		font-weight: 500;
	}
	
	/* 金额卡片 */
	.amount-card {
		background: #f4f4ef;
	}
	
	.amount-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}
	
	.amount-row.total {
		margin-top: 20rpx;
		padding-top: 20rpx;
		border-top: 2rpx solid rgba(191, 201, 193, 0.3);
		margin-bottom: 0;
	}
	
	.amount-label {
		font-size: 26rpx;
		color: #707973;
	}
	
	.amount-row.total .amount-label {
		font-size: 30rpx;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.amount-value {
		font-size: 26rpx;
		color: #1a1c19;
		font-weight: 500;
	}
	
	.amount-value.discount {
		color: #e07a5f;
	}
	
	.amount-total {
		font-size: 44rpx;
		font-weight: 800;
		color: #0f5238;
	}
	
	/* 客服卡片 */
	.service-card {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 16rpx;
		background: #ffdbcf;
		border-radius: 24rpx;
		padding: 30rpx;
		margin: 0 30rpx 30rpx;
	}
	
	.service-text {
		font-size: 30rpx;
		font-weight: 600;
		color: #2e150b;
	}
	
	.bottom-placeholder {
		height: 40rpx;
	}
	
	/* 底部操作栏 */
	.bottom-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background: #ffffff;
		padding: 20rpx 30rpx;
		border-top: 2rpx solid rgba(191, 201, 193, 0.2);
		z-index: 100;
	}
	
	.bottom-actions {
		display: flex;
		gap: 20rpx;
	}
	
	.bottom-btn {
		flex: 1;
		padding: 24rpx 0;
		border-radius: 32rpx;
		font-size: 28rpx;
		font-weight: 600;
		border: none;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
	}
	
	.bottom-btn.outline {
		background: #f4f4ef;
		color: #707973;
	}
	
	.bottom-btn.primary {
		background: #0f5238;
		color: #ffffff;
	}
	
	.bottom-btn.tertiary {
		background: #723800;
		color: #ffffff;
	}
	
	.pay-amount {
		font-size: 24rpx;
		opacity: 0.9;
	}
	
	/* 弹窗 */
	.modal-overlay {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.6);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 1000;
	}
	
	.refund-modal {
				background: #ffffff;
				border-radius: 36rpx;
				width: 90%;
				max-height: 90vh;
				overflow: hidden;
			}
	
	.modal-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
		border-bottom: 2rpx solid rgba(191, 201, 193, 0.2);
	}
	
	.modal-title {
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1c19;
	}
	
	.close-btn {
		width: 48rpx;
		height: 48rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.modal-body {
				padding: 30rpx;
				max-height: 70vh;
				overflow-y: auto;
			}
	
	.refund-info-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}
	
	.info-label {
		font-size: 26rpx;
		color: #707973;
	}
	
	.info-value {
		font-size: 26rpx;
		color: #1a1c19;
		font-weight: 600;
	}
	
	.info-value.price {
		color: #0f5238;
		font-size: 32rpx;
		font-weight: 700;
	}
	
	.reason-section {
		margin-top: 30rpx;
	}
	
	.section-label {
		display: block;
		font-size: 28rpx;
		font-weight: 600;
		color: #1a1c19;
		margin-bottom: 20rpx;
	}
	
	.reason-list {
		display: flex;
		flex-direction: column;
		gap: 16rpx;
	}
	
	.reason-item {
		display: flex;
		align-items: center;
		gap: 16rpx;
		padding: 20rpx;
		background: #f4f4ef;
		border-radius: 16rpx;
	}
	
	.reason-item.selected {
		background: rgba(15, 82, 56, 0.1);
	}
	
	.reason-radio {
		width: 36rpx;
		height: 36rpx;
		border-radius: 50%;
		border: 4rpx solid #bfc9c1;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.reason-item.selected .reason-radio {
		border-color: #0f5238;
		background: #0f5238;
	}
	
	.radio-inner {
		width: 14rpx;
		height: 14rpx;
		border-radius: 50%;
		background: #ffffff;
	}
	
	.reason-text {
		font-size: 26rpx;
		color: #1a1c19;
	}
	
	.detail-section {
		margin-top: 30rpx;
	}
	
	.detail-input {
		width: 100%;
		height: 160rpx;
		padding: 20rpx;
		background: #f4f4ef;
		border-radius: 16rpx;
		font-size: 26rpx;
		color: #1a1c19;
		box-sizing: border-box;
	}
	
	.modal-footer {
		display: flex;
		gap: 20rpx;
		padding: 20rpx 30rpx 40rpx;
	}
	
	.modal-footer button {
				flex: 1;
				padding: 20rpx 0;
				border-radius: 24rpx;
				font-size: 26rpx;
				font-weight: 600;
				border: none;
				margin: 0;
			}
	
	.btn-cancel {
		background: #f4f4ef;
		color: #707973;
	}
	
	.btn-confirm {
		background: #0f5238;
		color: #ffffff;
	}
</style>