<template>
	<view class="container">
		
		<!-- 银行卡绑定表-->
		<scroll-view class="content" scroll-y="true">
			<view class="form-container">
				<!-- 银行卡号 -->
				<view class="form-item">
					<text class="form-label">银行卡号</text>
					<input 
						class="form-input" 
						v-model="bankCard.cardNumber" 
						placeholder="请输入银行卡号"
						maxlength="19"
						@input="formatCardNumber"
					/>
				</view>
				
				<!-- 持卡人姓名 -->
				<view class="form-item">
					<text class="form-label">持卡人姓名</text>
					<input 
						class="form-input" 
						v-model="bankCard.cardholderName" 
						placeholder="请输入持卡人姓名"
					/>
				</view>
				
				<!-- 银行名称 -->
				<view class="form-item">
					<text class="form-label">银行名称</text>
					<view class="form-select" @click="showBankSelect = true">
						<text class="select-text">{{ bankCard.bankName || '请选择银行' }}</text>
						<uni-icons type="down" size="16" color="#999"></uni-icons>
					</view>
				</view>
				
				<!-- 身份证号 -->
				<view class="form-item">
					<text class="form-label">身份证号</text>
					<input 
						class="form-input" 
						v-model="bankCard.idNumber" 
						placeholder="请输入身份证号"
						maxlength="18"
					/>
				</view>
				
				<!-- 手机号码 -->
				<view class="form-item">
					<text class="form-label">手机号码</text>
					<input 
						class="form-input" 
						v-model="bankCard.phone" 
						placeholder="请输入手机号码"
						maxlength="11"
					/>
				</view>
				
				<!-- 验证码 -->
				<view class="form-item">
					<text class="form-label">验证码</text>
					<view class="verify-code-container">
						<input 
							class="form-input verify-code-input" 
							v-model="bankCard.verifyCode" 
							placeholder="请输入验证码"
							maxlength="6"
						/>
						<button class="verify-code-btn" :disabled="countdown > 0" @click="sendVerifyCode">
							{{ countdown > 0 ? `${countdown}s后重新发送` : '获取验证码' }}
						</button>
					</view>
				</view>
				
				<!-- 绑定按钮 -->
				<button class="bind-btn" @click="bindBankCard" :disabled="!canSubmit">
					绑定银行卡
				</button>
				
				<!-- 提示信息 -->
				<view class="tips">
					<text class="tips-text">* 绑定银行卡仅用于支付，我们会严格保护您的信息安全</text>
				</view>
			</view>
		</scroll-view>
		
		<!-- 银行选择弹窗 -->
		<view class="modal-overlay" v-if="showBankSelect" @click="showBankSelect = false">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">选择银行</text>
					<uni-icons type="close" size="24" color="#999" @click="showBankSelect = false"></uni-icons>
				</view>
				<view class="bank-list">
					<view 
						class="bank-item" 
						v-for="bank in banks" 
						:key="bank.id"
						@click="selectBank(bank)"
					>
						<text class="bank-name">{{ bank.name }}</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			bankCard: {
				cardNumber: '',
				cardholderName: '',
				bankName: '',
				idNumber: '',
				phone: '',
				verifyCode: ''
			},
			countdown: 0,
			showBankSelect: false,
			banks: [
				{ id: 1, name: '中国工商银行' },
				{ id: 2, name: '中国建设银行' },
				{ id: 3, name: '中国农业银行' },
				{ id: 4, name: '中国银行' },
				{ id: 5, name: '交通银行' },
				{ id: 6, name: '招商银行' },
				{ id: 7, name: '中信银行' },
				{ id: 8, name: '浦发银行' },
				{ id: 9, name: '兴业银行' },
				{ id: 10, name: '民生银行' }
			]
		}
	},
	computed: {
		canSubmit() {
			return this.bankCard.cardNumber && 
				this.bankCard.cardholderName && 
				this.bankCard.bankName && 
				this.bankCard.idNumber && 
				this.bankCard.phone && 
				this.bankCard.verifyCode
		}
	},
	methods: {
		
		
		formatCardNumber() {
			// 格式化银行卡号，每4位添加一个空格
			let cardNumber = this.bankCard.cardNumber.replace(/\s/g, '')
			cardNumber = cardNumber.replace(/(\d{4})/g, '$1 ').trim()
			this.bankCard.cardNumber = cardNumber
		},
		
		sendVerifyCode() {
			// 模拟发送验证码
			uni.showToast({ title: '验证码已发送', icon: 'success' })
			
			// 开始倒计时
			this.countdown = 60
			const timer = setInterval(() => {
				this.countdown--
				if (this.countdown <= 0) {
					clearInterval(timer)
				}
			}, 1000)
		},
		
		selectBank(bank) {
			this.bankCard.bankName = bank.name
			this.showBankSelect = false
		},
		
		bindBankCard() {
			// 模拟绑定银行卡
			uni.showLoading({ title: '绑定中...' })
			
			setTimeout(() => {
				uni.hideLoading()
				uni.showToast({ 
					title: '银行卡绑定成功', 
					icon: 'success',
					duration: 1500
				})
				
				setTimeout(() => {
					uni.navigateBack()
				}, 1500)
			}, 1000)
		}
	}
}
</script>

<style>
	.container {
		min-height: 100vh;
		background-color: #fafaf5;
	}
	

	
	/* 内容区域 */
	.content {
		flex: 1;
	}
	
	.form-container {
		padding: 20px;
	}
	
	/* 表单*/
	.form-item {
		margin-bottom: 20px;
	}
	
	.form-label {
		display: block;
		font-size: 14px;
		font-weight: 500;
		color: #333;
		margin-bottom: 8px;
	}
	
	.form-input {
		width: 100%;
		height: 44px;
		border: 1px solid #e8e8e8;
		border-radius: 8px;
		padding: 0 15px;
		font-size: 14px;
		color: #333;
		background-color: #ffffff;
	}
	
	.form-input:focus {
		border-color: #0f5238;
		outline: none;
	}
	
	/* 银行选择 */
	.form-select {
		width: 100%;
		height: 44px;
		border: 1px solid #e8e8e8;
		border-radius: 8px;
		padding: 0 15px;
		font-size: 14px;
		color: #333;
		background-color: #ffffff;
		display: flex;
		align-items: center;
		justify-content: space-between;
	}
	
	.select-text {
		color: #999;
	}
	
	/* 验证*/
	.verify-code-container {
		display: flex;
		align-items: center;
		gap: 10px;
	}
	
	.verify-code-input {
		flex: 1;
	}
	
	.verify-code-btn {
		width: 120px;
		height: 44px;
		border: 1px solid #0f5238;
		border-radius: 8px;
		background-color: #ffffff;
		color: #0f5238;
		font-size: 14px;
		font-weight: 500;
	}
	
	.verify-code-btn:disabled {
		border-color: #e8e8e8;
		color: #999;
	}
	
	/* 绑定按钮 */
	.bind-btn {
		width: 100%;
		height: 48px;
		background-color: #0f5238;
		color: #ffffff;
		font-size: 16px;
		font-weight: 600;
		border-radius: 8px;
		margin-top: 20px;
	}
	
	.bind-btn:disabled {
		background-color: #e8e8e8;
		color: #999;
	}
	
	/* 提示信息 */
	.tips {
		margin-top: 20px;
		text-align: center;
	}
	
	.tips-text {
		font-size: 12px;
		color: #999;
	}
	
	/* 银行选择弹窗 */
	.modal-overlay {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: flex-end;
		justify-content: center;
		z-index: 1000;
	}
	
	.modal-content {
		width: 100%;
		background-color: #ffffff;
		border-top-left-radius: 16px;
		border-top-right-radius: 16px;
		padding: 20px;
		max-height: 70vh;
		overflow-y: auto;
	}
	
	.modal-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 20px;
	}
	
	.modal-title {
		font-size: 16px;
		font-weight: 600;
		color: #333;
	}
	
	/* 银行列表 */
	.bank-list {
		display: flex;
		flex-direction: column;
		gap: 10px;
	}
	
	.bank-item {
		padding: 15px;
		border: 1px solid #e8e8e8;
		border-radius: 8px;
		background-color: #fafafa;
	}
	
	.bank-name {
		font-size: 14px;
		color: #333;
	}
</style>