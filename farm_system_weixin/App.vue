<script>
	import locationUtil from './utils/location.js'

	const TAB_BAR_PAGES = [
		'pages/index/index',
		'pages/message/index',
		'pages/cart/cart',
		'pages/my/my'
	]

	export default {
		onLaunch: function() {
			console.log('App Launch')
			this.initAppLocation()
		},
		onShow: function() {
			console.log('App Show')
			this.refreshUnreadCount()
		},
		onHide: function() {
			console.log('App Hide')
		},
		methods: {
			async initAppLocation() {
				console.log('【App初始化】开始初始化定位...')
				try {
					if (locationUtil.isCacheValid()) {
						console.log('【App初始化】定位缓存有效，无需重新定位')
						return
					}
					
					await locationUtil.initLocation()
					console.log('【App初始化】定位初始化完成')
				} catch (error) {
					console.error('【App初始化】定位初始化失败:', error)
				}
			},
			
			isTabBarPage() {
				try {
					const pages = getCurrentPages()
					if (pages && pages.length > 0) {
						const currentPage = pages[pages.length - 1]
						const currentRoute = currentPage.route || ''
						return TAB_BAR_PAGES.includes(currentRoute)
					}
				} catch (e) {
					console.warn('获取当前页面路径失败:', e)
				}
				return false
			},
			
			safeSetTabBarBadge(index, text) {
				if (!this.isTabBarPage()) {
					console.log('当前非TabBar页面，跳过设置红点')
					return
				}
				
				try {
					uni.setTabBarBadge({
						index: index,
						text: text,
						success: () => {
							console.log('设置TabBar红点成功:', text)
						},
						fail: (err) => {
							console.warn('设置TabBar红点失败:', err)
						}
					})
				} catch (e) {
					console.error('设置TabBar红点异常:', e)
				}
			},
			
			safeRemoveTabBarBadge(index) {
				if (!this.isTabBarPage()) {
					console.log('当前非TabBar页面，跳过移除红点')
					return
				}
				
				try {
					uni.removeTabBarBadge({
						index: index,
						success: () => {
							console.log('移除TabBar红点成功')
						},
						fail: (err) => {
							console.warn('移除TabBar红点失败:', err)
						}
					})
				} catch (e) {
					console.error('移除TabBar红点异常:', e)
				}
			},
			
			async refreshUnreadCount() {
				const token = uni.getStorageSync('token')
				if (!token) return
				
				try {
					const res = await uni.$request.get('/message/user/unreadCount')
					if (res && res.code === '200') {
						const count = res.data || 0
						if (count > 0) {
							this.safeSetTabBarBadge(1, count > 99 ? '99+' : String(count))
						} else {
							this.safeRemoveTabBarBadge(1)
						}
					}
				} catch (e) {
					console.error('刷新未读数量异常:', e)
				}
			}
		}
	}
</script>

<style>
</style>