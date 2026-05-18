// utils/format.js
// 统一的格式化工具函数

/**
 * 格式化时间（带时分秒）
 * @param {String|Number|Date} time - 时间
 * @param {String} format - 格式，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {String} 格式化后的时间字符串
 */
export const formatTime = (time, format = 'YYYY-MM-DD HH:mm:ss') => {
  if (!time) return ''
  
  let date
  try {
    if (typeof time === 'number') {
      date = new Date(time)
    } else if (typeof time === 'string') {
      if (time.includes('T')) {
        date = new Date(time)
      } else if (time.includes('/')) {
        const parts = time.split(' ')[0].split('/')
        if (parts.length === 3) {
          date = new Date(parts[0], parts[1] - 1, parts[2])
        } else {
          date = new Date(time)
        }
      } else {
        date = new Date(time)
      }
    } else if (time instanceof Date) {
      date = time
    } else {
      return ''
    }
    
    if (isNaN(date.getTime())) {
      return ''
    }
  } catch (e) {
    console.warn('日期解析失败:', time, e)
    return ''
  }
  
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 格式化日期（不带时分秒）
 * @param {String|Number|Date} dateStr - 日期
 * @returns {String} 格式化后的日期字符串 YYYY-MM-DD
 */
export const formatDate = (dateStr) => {
  return formatTime(dateStr, 'YYYY-MM-DD')
}

/**
 * 格式化时间为简短格式
 * @param {String|Number|Date} time - 时间
 * @returns {String} 格式化后的时间字符串 MM-DD HH:mm
 */
export const formatTimeShort = (time) => {
  return formatTime(time, 'MM-DD HH:mm')
}

/**
 * 格式化相对时间（几分钟前、几小时前等）
 * @param {String|Number|Date} time - 时间
 * @returns {String} 相对时间描述
 */
export const formatRelativeTime = (time) => {
  if (!time) return ''
  
  let date
  try {
    date = new Date(time)
    if (isNaN(date.getTime())) return ''
  } catch (e) {
    return ''
  }
  
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  if (days < 30) return `${Math.floor(days / 7)}周前`
  if (days < 365) return `${Math.floor(days / 30)}个月前`
  return `${Math.floor(days / 365)}年前`
}

/**
 * 格式化价格
 * @param {Number|String} price - 价格
 * @param {Number} decimals - 小数位数，默认2位
 * @returns {String} 格式化后的价格字符串
 */
export const formatPrice = (price, decimals = 2) => {
  if (price === null || price === undefined || price === '') return '0.00'
  
  const num = parseFloat(price)
  if (isNaN(num)) return '0.00'
  
  return num.toFixed(decimals)
}

/**
 * 格式化手机号（隐藏中间4位）
 * @param {String} phone - 手机号
 * @returns {String} 格式化后的手机号
 */
export const formatPhone = (phone) => {
  if (!phone || phone.length < 11) return phone || ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

/**
 * 格式化文件大小
 * @param {Number} bytes - 字节数
 * @returns {String} 格式化后的文件大小
 */
export const formatFileSize = (bytes) => {
  if (!bytes || bytes === 0) return '0 B'
  
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  const k = 1024
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + units[i]
}

if (typeof uni !== 'undefined') {
  uni.$format = {
    time: formatTime,
    date: formatDate,
    timeShort: formatTimeShort,
    relativeTime: formatRelativeTime,
    price: formatPrice,
    phone: formatPhone,
    fileSize: formatFileSize
  }
}

export default {
  formatTime,
  formatDate,
  formatTimeShort,
  formatRelativeTime,
  formatPrice,
  formatPhone,
  formatFileSize
}
