// utils/request.js
import BASE_URL from './config'
const baseURL = BASE_URL + '/api'

let isRedirecting = false

const buildQueryString = (params) => {
    if (!params) return ''
    const parts = []
    for (const key in params) {
        if (params.hasOwnProperty(key) && params[key] !== undefined && params[key] !== null) {
            parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(params[key]))
        }
    }
    return parts.length > 0 ? '?' + parts.join('&') : ''
}

const handleUnauthorized = () => {
    if (isRedirecting) return
    isRedirecting = true
    
    uni.removeStorageSync('user')
    uni.removeStorageSync('token')
    
    uni.showToast({
        title: '登录已过期，请重新登录',
        icon: 'none',
        duration: 2000
    })
    
    setTimeout(() => {
        isRedirecting = false
        uni.redirectTo({
            url: '/pages/login/login'
        })
    }, 1500)
}

const request = (options) => {
    return new Promise((resolve, reject) => {
        const token = uni.getStorageSync('token')

        let url = baseURL + options.url
        
        console.log('=== 发起请求 ===')
        console.log('请求URL:', url)
        console.log('请求方法:', options.method || 'GET')
        console.log('请求数据:', options.data)

        // GET请求时，将data作为查询参数拼接到URL
        if ((options.method === 'GET' || !options.method) && options.data) {
            const queryString = buildQueryString(options.data)
            if (queryString) {
                url += queryString
            }
        }

        // 也支持options.params
        if (options.params) {
            url += buildQueryString(options.params)
        }
        
        uni.request({
            url: url,
            method: options.method || 'GET',
            data: options.data,
            timeout: options.timeout || 15000,
            header: {
                'Content-Type': 'application/json',
                'Authorization': token ? `Bearer ${token}` : '',
                ...options.header
            },
            success: (res) => {
                console.log('=== 请求成功 ===')
                console.log('状态码:', res.statusCode)
                console.log('响应数据:', res.data)
                
                if (res.statusCode === 200) {
                    if (res.data && res.data.code === '401') {
                        handleUnauthorized()
                        reject(res)
                        return
                    }
                    resolve(res.data)
                } else if (res.statusCode === 401) {
                    handleUnauthorized()
                    reject(res)
                } else if (res.statusCode >= 500) {
                    console.error('服务器错误:', res.statusCode, res.data)
                    let errorMsg = '服务器繁忙，请稍后重试'
                    if (res.data && res.data.msg) {
                        errorMsg = `服务器错误: ${res.data.msg}`
                    }
                    uni.showToast({
                        title: errorMsg,
                        icon: 'none',
                        duration: 3000
                    })
                    reject(res)
                } else {
                    console.warn('请求异常:', res.statusCode, res.data)
                    let errorMsg = `请求异常 (${res.statusCode})`
                    if (res.data && res.data.msg) {
                        errorMsg = res.data.msg
                    }
                    uni.showToast({
                        title: errorMsg,
                        icon: 'none',
                        duration: 3000
                    })
                    reject(res)
                }
            },
            fail: (err) => {
                console.error('=== 请求失败 ===')
                console.error('错误对象:', err)
                console.error('错误信息:', err.errMsg)
                
                let errorMsg = '网络错误，请检查网络连接'
                let errorDetail = ''
                
                if (err.errMsg) {
                    errorDetail = err.errMsg
                    
                    if (err.errMsg.includes('timeout')) {
                        errorMsg = '请求超时，请检查网络后重试'
                    } else if (err.errMsg.includes('fail')) {
                        errorMsg = '网络连接失败，请检查网络设置'
                        
                        // 检查具体的失败原因
                        if (err.errMsg.includes('request:fail')) {
                            if (!url.includes('localhost') && !url.includes('127.0.0.1')) {
                                errorMsg += '（可能是域名无法访问）'
                            } else {
                                errorMsg += '（后端服务可能未启动）'
                            }
                        } else if (err.errMsg.includes('net::ERR_CONNECTION_REFUSED')) {
                            errorMsg = '无法连接到服务器，请确认后端已启动'
                        } else if (err.errMsg.includes('net::ERR_INTERNET_DISCONNECTED')) {
                            errorMsg = '网络未连接，请检查网络设置'
                        } else if (err.errMsg.includes('net::ERR_NETWORK_CHANGED')) {
                            errorMsg = '网络发生变化，请重试'
                        } else if (err.errMsg.includes('SSL')) {
                            errorMsg = '安全证书验证失败'
                        }
                    } else if (err.errMsg.includes('abort')) {
                        errorMsg = '请求被取消'
                    }
                }
                
                console.error('显示错误提示:', errorMsg)
                console.error('错误详情:', errorDetail)
                
                uni.showToast({
                    title: errorMsg,
                    icon: 'none',
                    duration: 3000
                })
                
                reject(err)
            },
            complete: () => {
                console.log('=== 请求完成 ===')
            }
        })
    })
}

const requestWithRetry = async (options, retryCount = 0) => {
    const maxRetry = options.maxRetry !== undefined ? options.maxRetry : 2
    const retryDelay = options.retryDelay || 1000
    
    try {
        return await request(options)
    } catch (err) {
        if (retryCount < maxRetry && err.statusCode >= 500) {
            console.log(`请求失败，第${retryCount + 1}次重试...`)
            await new Promise(resolve => setTimeout(resolve, retryDelay))
            return requestWithRetry(options, retryCount + 1)
        }
        throw err
    }
}

// 全局挂载（兼容旧代码）
const requestMethods = {
    get: (url, data, options) => request({ url, method: 'GET', data, ...options }),
    post: (url, data, options) => request({ url, method: 'POST', data, ...options }),
    put: (url, data, options) => request({ url, method: 'PUT', data, ...options }),
    delete: (url, data, options) => request({ url, method: 'DELETE', data, ...options }),
    retry: (url, options) => requestWithRetry({ url, ...options })
}

if (typeof uni !== 'undefined') {
    uni.$request = requestMethods
}

export default {
    install(app) {
        if (app.config && app.config.globalProperties) {
            // Vue3
            app.config.globalProperties.$request = requestMethods
        } else if (app.prototype) {
            // Vue2
            app.prototype.$request = requestMethods
        }
    },
    // 直接导出方法，供非组件代码使用
    get: requestMethods.get,
    post: requestMethods.post,
    put: requestMethods.put,
    delete: requestMethods.delete,
    retry: requestMethods.retry
}