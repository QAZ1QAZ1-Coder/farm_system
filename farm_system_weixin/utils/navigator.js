// utils/navigator.js
/**
 * 安全导航工具
 * 解决 navigateTo timeout 和 URL 过长问题
 */

const MAX_URL_LENGTH = 500

/**
 * 解析URL参数（兼容小程序环境）
 */
const parseUrl = (url) => {
    const questionIndex = url.indexOf('?')
    const path = questionIndex > -1 ? url.substring(0, questionIndex) : url
    const queryString = questionIndex > -1 ? url.substring(questionIndex + 1) : ''
    
    const params = {}
    if (queryString) {
        queryString.split('&').forEach(pair => {
            // 修复：正确处理参数值中包含 '=' 的情况
            const equalIndex = pair.indexOf('=')
            if (equalIndex > -1) {
                const key = pair.substring(0, equalIndex)
                const value = pair.substring(equalIndex + 1)
                if (key) {
                    params[decodeURIComponent(key)] = value ? decodeURIComponent(value) : ''
                }
            } else if (pair) {
                // 处理没有 '=' 的参数（布尔标志）
                params[decodeURIComponent(pair)] = ''
            }
        })
    }
    
    return { path, params }
}

/**
 * 构建URL参数
 */
const buildUrl = (path, params) => {
    const query = Object.entries(params)
        .filter(([k, v]) => v !== undefined && v !== null)
        .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(v)}`)
        .join('&')
    
    return query ? `${path}?${query}` : path
}

const safeNavigateTo = (url, options = {}) => {
    if (!url) {
        console.error('导航失败: URL 为空')
        return false
    }
    
    const fullUrl = url.startsWith('/') ? url : `/${url}`
    
    if (fullUrl.length > MAX_URL_LENGTH) {
        console.warn('URL过长，使用替代方案:', fullUrl.length, '字符')

        try {
            const { path, params } = parseUrl(fullUrl)

            // 修复BUG: 先保存goods数据，再删除params.goods
            let goodsData = null
            if (params.goods && typeof params.goods === 'string') {
                try {
                    const parsed = JSON.parse(decodeURIComponent(params.goods))
                    // 修复：检查解析结果是否为数组
                    if (Array.isArray(parsed)) {
                        goodsData = parsed
                    } else {
                        console.warn('goods数据不是数组格式:', parsed)
                    }
                    delete params.goods  // 删除长参数
                } catch (e) {
                    console.error('解析商品数据失败:', e)
                }
            }

            // 如果成功解析了商品数据，使用简化参数
            if (goodsData && goodsData.length > 0) {
                const firstGoods = goodsData[0]
                if (firstGoods && firstGoods.goodsId) {
                    params.goodsId = firstGoods.goodsId
                    params.quantity = firstGoods.num || 1
                }
            }

            const newUrl = buildUrl(path, params)
            console.log('使用简化URL:', newUrl)
            
            uni.navigateTo({
                url: newUrl,
                ...options,
                fail: (err) => {
                    console.error('导航失败:', err)
                    if (options.fail) options.fail(err)
                    
                    if (err.errMsg && err.errMsg.includes('timeout')) {
                        uni.showToast({
                            title: '页面跳转超时',
                            icon: 'none'
                        })
                    }
                }
            })
            
            return true
        } catch (e) {
            console.error('处理长URL失败:', e)
            // 解析失败时，尝试直接跳转（可能会失败，但比完全无法跳转好）
            uni.navigateTo({
                url: fullUrl,
                ...options,
                fail: (err) => {
                    console.error('导航失败:', err)
                    if (options.fail) options.fail(err)
                    
                    uni.showToast({
                        title: '页面跳转失败',
                        icon: 'none'
                    })
                }
            })
            return false
        }
    }
    
    uni.navigateTo({
        url: fullUrl,
        ...options,
        fail: (err) => {
            console.error('导航失败:', err)
            if (options.fail) options.fail(err)
            
            if (err.errMsg && err.errMsg.includes('timeout')) {
                uni.showToast({
                    title: '页面跳转超时，请重试',
                    icon: 'none'
                })
            } else if (err.errMsg && err.errMsg.includes('fail page')) {
                uni.showToast({
                    title: '页面不存在',
                    icon: 'none'
                })
            }
        }
    })
    
    return true
}

const safeRedirectTo = (url, options = {}) => {
    if (!url) {
        console.error('重定向失败: URL 为空')
        return false
    }
    
    const fullUrl = url.startsWith('/') ? url : `/${url}`
    
    uni.redirectTo({
        url: fullUrl,
        ...options,
        fail: (err) => {
            console.error('重定向失败:', err)
            if (options.fail) options.fail(err)
        }
    })
    
    return true
}

const safeSwitchTab = (url, options = {}) => {
    if (!url) {
        console.error('切换Tab失败: URL 为空')
        return false
    }
    
    const fullUrl = url.startsWith('/') ? url : `/${url}`
    
    uni.switchTab({
        url: fullUrl,
        ...options,
        fail: (err) => {
            console.error('切换Tab失败:', err)
            if (options.fail) options.fail(err)
        }
    })
    
    return true
}

const navigateBack = (delta = 1, options = {}) => {
    const pages = getCurrentPages()
    
    if (pages.length <= delta) {
        console.warn('页面栈不足，无法返回')
        uni.switchTab({
            url: '/pages/index/index',
            ...options,
            fail: () => {
                if (options.fail) options.fail({ errMsg: '无法返回首页' })
            }
        })
        return false
    }
    
    uni.navigateBack({
        delta,
        ...options,
        fail: (err) => {
            console.error('返回失败:', err)
            if (options.fail) options.fail(err)
        }
    })
    
    return true
}

export default {
    install(app) {
        if (app.config && app.config.globalProperties) {
            app.config.globalProperties.$navigate = {
                to: safeNavigateTo,
                redirect: safeRedirectTo,
                switchTab: safeSwitchTab,
                back: navigateBack
            }
        } else if (app.prototype) {
            app.prototype.$navigate = {
                to: safeNavigateTo,
                redirect: safeRedirectTo,
                switchTab: safeSwitchTab,
                back: navigateBack
            }
        }
    },
    to: safeNavigateTo,
    redirect: safeRedirectTo,
    switchTab: safeSwitchTab,
    back: navigateBack
}
