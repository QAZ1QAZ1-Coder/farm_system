// utils/image.js
// 统一的图片URL处理工具
import BASE_URL from './config.js'

/**
 * 获取完整的图片URL
 * @param {String} img - 图片路径（相对路径、绝对路径或完整URL）
 * @param {String} defaultImg - 默认图片路径（可选）
 * @returns {String} 完整的图片URL
 */
export const getImageUrl = (img, defaultImg = '/static/images/product-default.png') => {
  if (!img || img === 'null' || img === 'undefined' || img === '') {
    return defaultImg
  }

  // 处理完整URL - 替换为当前访问地址
  if (img.startsWith('http://') || img.startsWith('https://')) {
    let filePath = img

    // 提取文件路径部分
    if (img.includes('/api/files/')) {
      filePath = img.substring(img.indexOf('/api/files/'))
      return BASE_URL + filePath
    }
    if (img.includes('/files/')) {
      filePath = img.substring(img.indexOf('/files/'))
      if (!filePath.startsWith('/api/')) {
        filePath = '/api' + filePath
      }
      return BASE_URL + filePath
    }

    return img
  }

  if (img.startsWith('/api/files/preview/')) {
    return BASE_URL + img
  }

  if (img.startsWith('/files/preview/')) {
    return BASE_URL + '/api' + img
  }

  if (img.startsWith('/E:\\') || img.startsWith('E:/')) {
    console.warn('检测到本地绝对路径，请使用相对路径或网络地址:', img)
    return defaultImg
  }

  // 直接返回，不做URL编码
  const fileName = img.replace(/^\/+/, '')
  console.log('图片URL:', {
    original: fileName,
    fullUrl: BASE_URL + '/api/files/preview/' + fileName
  })

  return BASE_URL + '/api/files/preview/' + fileName
}

/**
 * 获取头像URL
 * @param {String} avatarPath - 头像路径
 * @param {String} defaultAvatar - 默认头像路径（可选）
 * @returns {String} 完整的头像URL
 */
export const getAvatarUrl = (avatarPath, defaultAvatar = '/static/images/default-avatar.png') => {
  if (!avatarPath || avatarPath === 'null' || avatarPath === 'undefined' || avatarPath === '') {
    return defaultAvatar
  }

  // 处理完整URL - 替换为当前访问地址
  if (avatarPath.startsWith('http://') || avatarPath.startsWith('https://')) {
    let filePath = avatarPath

    if (avatarPath.includes('/api/files/') || avatarPath.includes('/files/')) {
      const pathIndex = Math.max(
        avatarPath.indexOf('/api/files/'),
        avatarPath.indexOf('/files/')
      )
      filePath = avatarPath.substring(pathIndex)
      if (!filePath.startsWith('/api/')) {
        filePath = '/api' + filePath
      }
      return BASE_URL + filePath
    }

    return avatarPath
  }

  if (avatarPath.includes('/files/') && !avatarPath.includes('/api/')) {
		return BASE_URL + '/api' + avatarPath
	}

  if (avatarPath.startsWith('/files/avatars/') || avatarPath.startsWith('/files/')) {
    return BASE_URL + '/api' + avatarPath
  }

  // 直接返回，不做URL编码
  const fileName = avatarPath.replace(/^\/+/, '')
  return BASE_URL + '/api/files/preview/' + fileName
}

/**
 * 获取商家Logo URL
 * @param {String} logoPath - Logo路径
 * @returns {String} 完整的Logo URL
 */
export const getShopLogoUrl = (logoPath) => {
  return getAvatarUrl(logoPath, '/static/images/default-shop.png')
}

export const getShopLogo = getShopLogoUrl

export default {
  getImageUrl,
  getAvatarUrl,
  getShopLogoUrl
}
