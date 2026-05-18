// utils/auth.js

const AUTH_PAGES = [
  'pages/my/mydetail',
  'pages/order/order',
  'pages/order/detail',
  'pages/cart/cart',
  'pages/settle/settle',
  'pages/address/address',
  'pages/user/favorites',
  'pages/user/comment-center',
  'pages/user/security',
  'pages/user/followed-shops',
  'pages/comment/publish',
  'pages/comment/append',
  'pages/bankcard/bind'
]

const LOGIN_PAGE = '/pages/login/login'
const INDEX_PAGE = '/pages/index/index'

const checkLogin = () => {
  const token = uni.getStorageSync('token')
  const user = uni.getStorageSync('user')
  return !!(token && user && user.id)
}

const getUserInfo = () => {
  try {
    const user = uni.getStorageSync('user')
    return user || null
  } catch (e) {
    return null
  }
}

const requireLogin = (callback) => {
  if (checkLogin()) {
    callback && callback()
  } else {
    uni.showToast({
      title: '请先登录',
      icon: 'none',
      duration: 1500
    })
    
    setTimeout(() => {
      uni.navigateTo({
        url: LOGIN_PAGE
      })
    }, 1500)
  }
}

const logout = () => {
  uni.removeStorageSync('user')
  uni.removeStorageSync('token')
  
  uni.showToast({
    title: '已退出登录',
    icon: 'success',
    duration: 1500
  })
  
  setTimeout(() => {
    uni.reLaunch({
      url: INDEX_PAGE
    })
  }, 1500)
}

const checkPageAuth = (pagePath) => {
  const needAuth = AUTH_PAGES.some(page => pagePath.includes(page))
  
  if (needAuth && !checkLogin()) {
    return false
  }
  
  return true
}

const navigateTo = (url, options = {}) => {
  const fullPath = url.split('?')[0]
  
  if (!checkPageAuth(fullPath)) {
    uni.showToast({
      title: '请先登录',
      icon: 'none',
      duration: 1500
    })
    
    setTimeout(() => {
      uni.navigateTo({
        url: LOGIN_PAGE
      })
    }, 1500)
    
    return
  }
  
  uni.navigateTo({
    url: url,
    ...options
  })
}

const redirectTo = (url, options = {}) => {
  const fullPath = url.split('?')[0]
  
  if (!checkPageAuth(fullPath)) {
    uni.showToast({
      title: '请先登录',
      icon: 'none',
      duration: 1500
    })
    
    setTimeout(() => {
      uni.navigateTo({
        url: LOGIN_PAGE
      })
    }, 1500)
    
    return
  }
  
  uni.redirectTo({
    url: url,
    ...options
  })
}

const switchTab = (url) => {
  uni.switchTab({
    url: url
  })
}

if (typeof uni !== 'undefined') {
  uni.$auth = {
    checkLogin,
    requireLogin,
    logout,
    getUserInfo,
    checkPageAuth,
    navigateTo,
    redirectTo,
    switchTab
  }
}

export default {
  checkLogin,
  requireLogin,
  logout,
  getUserInfo,
  checkPageAuth,
  navigateTo,
  redirectTo,
  switchTab
}