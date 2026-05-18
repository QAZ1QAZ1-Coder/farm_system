// utils/loading.js
// 全局加载状态管理工具

let loadingCount = 0
let loadingTimer = null

/**
 * 显示加载提示
 * @param {String} title - 加载提示文字
 * @param {Boolean} mask - 是否显示透明蒙层，防止触摸穿透
 */
export const showLoading = (title = '加载中...', mask = true) => {
  if (loadingCount === 0) {
    uni.showLoading({
      title: title,
      mask: mask
    })
  }
  loadingCount++
  
  if (loadingTimer) {
    clearTimeout(loadingTimer)
  }
  
  loadingTimer = setTimeout(() => {
    hideLoading()
    console.warn('加载超时，自动关闭')
  }, 30000)
}

/**
 * 隐藏加载提示
 */
export const hideLoading = () => {
  if (loadingCount > 0) {
    loadingCount--
  }
  
  if (loadingCount === 0) {
    uni.hideLoading()
    
    if (loadingTimer) {
      clearTimeout(loadingTimer)
      loadingTimer = null
    }
  }
}

/**
 * 强制隐藏所有加载提示
 */
export const forceHideLoading = () => {
  loadingCount = 0
  uni.hideLoading()
  
  if (loadingTimer) {
    clearTimeout(loadingTimer)
    loadingTimer = null
  }
}

/**
 * 显示成功提示
 * @param {String} title - 提示文字
 * @param {Number} duration - 显示时长（毫秒）
 */
export const showSuccess = (title = '操作成功', duration = 1500) => {
  uni.showToast({
    title: title,
    icon: 'success',
    duration: duration
  })
}

/**
 * 显示错误提示
 * @param {String} title - 提示文字
 * @param {Number} duration - 显示时长（毫秒）
 */
export const showError = (title = '操作失败', duration = 2000) => {
  uni.showToast({
    title: title,
    icon: 'none',
    duration: duration
  })
}

/**
 * 显示普通提示
 * @param {String} title - 提示文字
 * @param {Number} duration - 显示时长（毫秒）
 */
export const showInfo = (title, duration = 2000) => {
  uni.showToast({
    title: title,
    icon: 'none',
    duration: duration
  })
}

/**
 * 显示确认对话框
 * @param {String} title - 标题
 * @param {String} content - 内容
 * @returns {Promise<Boolean>} 用户是否确认
 */
export const showConfirm = (title = '提示', content = '') => {
  return new Promise((resolve) => {
    uni.showModal({
      title: title,
      content: content,
      success: (res) => {
        resolve(res.confirm)
      },
      fail: () => {
        resolve(false)
      }
    })
  })
}

export default {
  showLoading,
  hideLoading,
  forceHideLoading,
  showSuccess,
  showError,
  showInfo,
  showConfirm
}