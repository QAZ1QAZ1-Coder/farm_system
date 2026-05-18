// utils/errorHandler.js

const ERROR_MESSAGES = {
  400: '请求参数错误',
  401: '登录已过期，请重新登录',
  403: '没有权限访问',
  404: '请求的资源不存在',
  405: '请求方法不允许',
  408: '请求超时',
  500: '服务器内部错误',
  502: '网关错误',
  503: '服务不可用',
  504: '网关超时',
  NETWORK_ERROR: '网络连接失败，请检查网络',
  TIMEOUT: '请求超时，请重试',
  UNKNOWN: '未知错误，请稍后重试'
}

const handleError = (error, showToast = true) => {
  console.error('[错误处理]', error)
  
  let errorMessage = ERROR_MESSAGES.UNKNOWN
  
  if (error.statusCode) {
    errorMessage = ERROR_MESSAGES[error.statusCode] || ERROR_MESSAGES.UNKNOWN
  } else if (error.errMsg) {
    if (error.errMsg.includes('timeout')) {
      errorMessage = ERROR_MESSAGES.TIMEOUT
    } else if (error.errMsg.includes('fail')) {
      errorMessage = ERROR_MESSAGES.NETWORK_ERROR
    }
  } else if (typeof error === 'string') {
    errorMessage = error
  }
  
  if (showToast) {
    uni.showToast({
      title: errorMessage,
      icon: 'none',
      duration: 2000
    })
  }
  
  return errorMessage
}

const handleApiError = (response) => {
  if (!response) {
    return handleError({ errMsg: '响应数据为空' })
  }
  
  if (response.statusCode === 401) {
    uni.removeStorageSync('user')
    uni.removeStorageSync('token')
    
    uni.showToast({
      title: '登录已过期',
      icon: 'none',
      duration: 2000
    })
    
    setTimeout(() => {
      uni.redirectTo({
        url: '/pages/login/login'
      })
    }, 1500)
    
    return '登录已过期'
  }
  
  if (response.statusCode >= 500) {
    return handleError({ statusCode: response.statusCode })
  }
  
  const msg = response.data?.msg || response.data?.message || '请求失败'
  return handleError(msg)
}

const handleBusinessError = (code, message) => {
  const errorMap = {
    '401': '登录已过期',
    '403': '没有权限',
    '404': '资源不存在',
    '500': '服务器错误'
  }
  
  const errorMessage = errorMap[code] || message || '操作失败'
  
  uni.showToast({
    title: errorMessage,
    icon: 'none',
    duration: 2000
  })
  
  return errorMessage
}

const showErrorModal = (title, content, callback) => {
  uni.showModal({
    title: title || '错误',
    content: content || '操作失败，请重试',
    showCancel: false,
    success: () => {
      callback && callback()
    }
  })
}

const showSuccess = (message, duration = 1500) => {
  uni.showToast({
    title: message,
    icon: 'success',
    duration: duration
  })
}

const showInfo = (message, duration = 2000) => {
  uni.showToast({
    title: message,
    icon: 'none',
    duration: duration
  })
}

const showLoading = (title = '加载中...') => {
  uni.showLoading({
    title: title,
    mask: true
  })
}

const hideLoading = () => {
  uni.hideLoading()
}

if (typeof uni !== 'undefined') {
  uni.$error = {
    handle: handleError,
    handleApi: handleApiError,
    handleBusiness: handleBusinessError,
    showModal: showErrorModal,
    showSuccess,
    showInfo,
    showLoading,
    hideLoading
  }
}

export default {
  handleError,
  handleApiError,
  handleBusinessError,
  showErrorModal,
  showSuccess,
  showInfo,
  showLoading,
  hideLoading
}