<template>
	<view class="webview-page">
		<web-view :src="webviewUrl" @load="onLoad" @error="onError"></web-view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			webviewUrl: ''
		}
	},
	onLoad(options) {
		if (options.url) {
			this.webviewUrl = decodeURIComponent(options.url)
		}
	},
	methods: {
		onLoad(e) {
			console.log('WebView loaded', e)
		},
		onError(e) {
			console.error('WebView error', e)
			uni.showToast({
				title: '页面加载失败',
				icon: 'none'
			})
		}
	}
}
</script>

<style>
.webview-page {
	width: 100%;
	height: 100vh;
}
</style>