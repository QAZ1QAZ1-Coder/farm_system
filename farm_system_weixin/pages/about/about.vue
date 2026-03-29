<template>
	<view class="about-container">
		<view class="header-section">
			<image class="logo" src="/static/logo.png" mode="aspectFit"></image>
			<text class="app-name">助农·农产品销售系统</text>
			<text class="app-version">版本 1.0.0</text>
		</view>

		<view class="intro-section">
			<view class="section-title">
				<uni-icons type="hand-up" size="20" color="#4CD964"></uni-icons>
				<text>项目介绍</text>
			</view>
			<view class="intro-content">
				<text class="intro-text">
					助农·农产品销售系统是一款专注于农产品销售的电商平台，致力于连接农户与消费者，打破传统农产品销售的地域限制，让新鲜、优质的农产品能够直接送达消费者手中。
				</text>
				<text class="intro-text">
					我们秉承"助农惠农、品质至上"的理念，通过互联网技术帮助农民拓宽销售渠道，增加收入，同时让城市居民能够购买到放心、实惠的农产品，实现农户与消费者的双赢。
				</text>
			</view>
		</view>

		<view class="feature-section">
			<view class="section-title">
				<uni-icons type="star" size="20" color="#4CD964"></uni-icons>
				<text>核心功能</text>
			</view>
			<view class="feature-list">
				<view class="feature-item">
					<view class="feature-icon">
						<uni-icons type="shop" size="24" color="#4CD964"></uni-icons>
					</view>
					<view class="feature-info">
						<text class="feature-title">农产品展示</text>
						<text class="feature-desc">新鲜蔬菜、水果、农副产品等一站式购买</text>
					</view>
				</view>
				<view class="feature-item">
					<view class="feature-icon">
						<uni-icons type="cart" size="24" color="#4CD964"></uni-icons>
					</view>
					<view class="feature-info">
						<text class="feature-title">购物车管理</text>
						<text class="feature-desc">便捷的购物车功能，随时管理心仪商品</text>
					</view>
				</view>
				<view class="feature-item">
					<view class="feature-icon">
						<uni-icons type="wallet" size="24" color="#4CD964"></uni-icons>
					</view>
					<view class="feature-info">
						<text class="feature-title">安全支付</text>
						<text class="feature-desc">支持多种支付方式，交易安全有保障</text>
					</view>
				</view>
				<view class="feature-item">
					<view class="feature-icon">
						<uni-icons type="location" size="24" color="#4CD964"></uni-icons>
					</view>
					<view class="feature-info">
						<text class="feature-title">配送服务</text>
						<text class="feature-desc">完善的物流配送体系，新鲜直达</text>
					</view>
				</view>
			</view>
		</view>

		<view class="advantage-section">
			<view class="section-title">
				<uni-icons type="medal" size="20" color="#4CD964"></uni-icons>
				<text>平台优势</text>
			</view>
			<view class="advantage-grid">
				<view class="advantage-item">
					<view class="advantage-icon">
						<uni-icons type="flag" size="28" color="#fff"></uni-icons>
					</view>
					<text class="advantage-title">源头直采</text>
					<text class="advantage-desc">产地直发，减少中间环节</text>
				</view>
				<view class="advantage-item">
					<view class="advantage-icon quality">
						<uni-icons type="checkbox" size="28" color="#fff"></uni-icons>
					</view>
					<text class="advantage-title">品质保证</text>
					<text class="advantage-desc">严格筛选，确保产品质量</text>
				</view>
				<view class="advantage-item">
					<view class="advantage-icon price">
						<uni-icons type="fire" size="28" color="#fff"></uni-icons>
					</view>
					<text class="advantage-title">价格实惠</text>
					<text class="advantage-desc">农户直销，价格更优惠</text>
				</view>
				<view class="advantage-item">
					<view class="advantage-icon service">
						<uni-icons type="chat" size="28" color="#fff"></uni-icons>
					</view>
					<text class="advantage-title">贴心服务</text>
					<text class="advantage-desc">专业客服，随时为您解答</text>
				</view>
			</view>
		</view>

		<view class="contact-section">
			<view class="section-title">
				<uni-icons type="phone" size="20" color="#4CD964"></uni-icons>
				<text>联系我们</text>
			</view>
			<view class="contact-list">
				<view class="contact-item">
					<uni-icons type="phone-filled" size="20" color="#4CD964"></uni-icons>
					<text class="contact-label">客服热线：</text>
					<text class="contact-value">13541645447</text>
				</view>
				<view class="contact-item">
					<uni-icons type="email-filled" size="20" color="#4CD964"></uni-icons>
					<text class="contact-label">电子邮箱：</text>
					<text class="contact-value">2442429241@qq.com</text>
				</view>
				<view class="contact-item">
					<uni-icons type="location-filled" size="20" color="#4CD964"></uni-icons>
					<text class="contact-label">公司地址：</text>
					<text class="contact-value">四川省成都市</text>
				</view>
				<view class="contact-item">
					<uni-icons type="clock" size="20" color="#4CD964"></uni-icons>
					<text class="contact-label">工作时间：</text>
					<text class="contact-value">周一至周日 9:00-21:00</text>
				</view>
			</view>
		</view>

		<view class="team-section">
			<view class="section-title">
				<uni-icons type="staff" size="20" color="#4CD964"></uni-icons>
				<text>开发团队</text>
			</view>
			<view class="team-content">
				<text class="team-text">
					本系统由JavaEE课程学习小组开发，采用Spring Boot 3 + Vue 3 + 微信小程序技术栈，是一个完整的农产品电商平台解决方案。
				</text>
				<text class="team-text">
					项目涵盖用户管理、商品管理、购物车、订单管理、地址管理等核心功能，旨在为用户提供便捷、安全的农产品购买体验。
				</text>
			</view>
		</view>

		<view class="copyright-section">
			<text class="copyright-text">© 2024-2026 助农·农产品销售系统</text>
			<text class="copyright-text">仅供学习交流使用，无任何商业用途</text>
			<text class="copyright-text">All Rights Reserved</text>
		</view>

		<view class="footer-links">
			<text class="link-item" @click="showUserAgreement">用户协议</text>
			<text class="link-divider">|</text>
			<text class="link-item" @click="showPrivacyPolicy">隐私政策</text>
			<text class="link-divider">|</text>
			<text class="link-item" @click="showDisclaimer">免责声明</text>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {}
		},
		onPullDownRefresh() {
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 500)
		},
		methods: {
			showUserAgreement() {
				uni.showModal({
					title: '用户协议',
					content: '欢迎使用助农·农产品销售系统！在使用本平台前，请您仔细阅读以下协议：\n\n1. 用户应遵守国家相关法律法规，不得利用平台从事违法违规活动。\n\n2. 用户应提供真实、准确的个人信息，并对所提供信息的真实性负责。\n\n3. 用户应妥善保管账户密码，因密码泄露造成的损失由用户自行承担。\n\n4. 平台有权对违规用户进行警告、限制功能或封禁账户等处理。\n\n5. 本协议最终解释权归平台所有。',
					showCancel: false,
					confirmText: '我已阅读'
				})
			},

			showPrivacyPolicy() {
				uni.showModal({
					title: '隐私政策',
					content: '我们高度重视用户隐私保护，承诺：\n\n1. 信息收集：仅收集必要的用户信息（如姓名、手机号、地址等）用于订单配送。\n\n2. 信息使用：用户信息仅用于平台服务，不会出售或非法分享给第三方。\n\n3. 信息安全：采用加密技术保护用户信息安全，防止信息泄露。\n\n4. 用户权利：用户有权查看、修改、删除个人信息。\n\n5. Cookie使用：平台可能使用Cookie技术提升用户体验。\n\n6. 政策更新：隐私政策如有变更，将在平台公示。',
					showCancel: false,
					confirmText: '我已阅读'
				})
			},

			showDisclaimer() {
				uni.showModal({
					title: '免责声明',
					content: '1. 本平台仅供学习交流使用，不构成任何商业建议或承诺。\n\n2. 平台展示的商品信息由商家提供，平台不承担商品质量责任。\n\n3. 因不可抗力（如自然灾害、网络故障等）导致的服务中断，平台不承担责任。\n\n4. 用户因违反平台规则造成的损失，由用户自行承担。\n\n5. 平台保留随时修改或中断服务的权利。\n\n6. 本声明最终解释权归平台所有。',
					showCancel: false,
					confirmText: '我已阅读'
				})
			}
		}
	}
</script>

<style scoped>
	.about-container {
		min-height: 100vh;
		background-color: #f5f5f5;
		padding: 20rpx;
		padding-bottom: 40rpx;
	}

	.header-section {
		background: linear-gradient(135deg, #4CD964 0%, #2ecc71 100%);
		border-radius: 20rpx;
		padding: 60rpx 30rpx;
		text-align: center;
		margin-bottom: 20rpx;
	}

	.logo {
		width: 120rpx;
		height: 120rpx;
		margin-bottom: 20rpx;
	}

	.app-name {
		display: block;
		font-size: 36rpx;
		font-weight: bold;
		color: #fff;
		margin-bottom: 10rpx;
	}

	.app-version {
		display: block;
		font-size: 24rpx;
		color: rgba(255, 255, 255, 0.8);
	}

	.intro-section,
	.feature-section,
	.advantage-section,
	.contact-section,
	.team-section {
		background: #fff;
		border-radius: 16rpx;
		margin-bottom: 20rpx;
		overflow: hidden;
	}

	.section-title {
		display: flex;
		align-items: center;
		padding: 25rpx 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
		font-size: 30rpx;
		font-weight: bold;
		color: #333;
	}

	.section-title text {
		margin-left: 10rpx;
	}

	.intro-content {
		padding: 25rpx 30rpx;
	}

	.intro-text {
		display: block;
		font-size: 28rpx;
		color: #666;
		line-height: 1.8;
		margin-bottom: 20rpx;
		text-indent: 2em;
	}

	.intro-text:last-child {
		margin-bottom: 0;
	}

	.feature-list {
		padding: 20rpx 30rpx;
	}

	.feature-item {
		display: flex;
		align-items: center;
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f5f5f5;
	}

	.feature-item:last-child {
		border-bottom: none;
	}

	.feature-icon {
		width: 80rpx;
		height: 80rpx;
		background: rgba(76, 217, 100, 0.1);
		border-radius: 16rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 20rpx;
	}

	.feature-info {
		flex: 1;
	}

	.feature-title {
		display: block;
		font-size: 30rpx;
		color: #333;
		font-weight: 500;
		margin-bottom: 8rpx;
	}

	.feature-desc {
		display: block;
		font-size: 24rpx;
		color: #999;
	}

	.advantage-grid {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 20rpx;
		padding: 25rpx 30rpx;
	}

	.advantage-item {
		background: #f8f9fa;
		border-radius: 16rpx;
		padding: 30rpx 20rpx;
		text-align: center;
	}

	.advantage-icon {
		width: 80rpx;
		height: 80rpx;
		background: linear-gradient(135deg, #4CD964 0%, #2ecc71 100%);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin: 0 auto 15rpx;
	}

	.advantage-icon.quality {
		background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
	}

	.advantage-icon.price {
		background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
	}

	.advantage-icon.service {
		background: linear-gradient(135deg, #f39c12 0%, #e67e22 100%);
	}

	.advantage-title {
		display: block;
		font-size: 28rpx;
		color: #333;
		font-weight: bold;
		margin-bottom: 8rpx;
	}

	.advantage-desc {
		display: block;
		font-size: 22rpx;
		color: #999;
	}

	.contact-list {
		padding: 20rpx 30rpx;
	}

	.contact-item {
		display: flex;
		align-items: center;
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f5f5f5;
	}

	.contact-item:last-child {
		border-bottom: none;
	}

	.contact-label {
		font-size: 28rpx;
		color: #666;
		margin-left: 15rpx;
	}

	.contact-value {
		font-size: 28rpx;
		color: #333;
	}

	.team-content {
		padding: 25rpx 30rpx;
	}

	.team-text {
		display: block;
		font-size: 28rpx;
		color: #666;
		line-height: 1.8;
		margin-bottom: 20rpx;
		text-indent: 2em;
	}

	.team-text:last-child {
		margin-bottom: 0;
	}

	.copyright-section {
		text-align: center;
		padding: 40rpx 30rpx 20rpx;
	}

	.copyright-text {
		display: block;
		font-size: 24rpx;
		color: #999;
		line-height: 1.8;
	}

	.footer-links {
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 20rpx 0 40rpx;
	}

	.link-item {
		font-size: 26rpx;
		color: #4CD964;
	}

	.link-divider {
		font-size: 26rpx;
		color: #ddd;
		margin: 0 20rpx;
	}
</style>
