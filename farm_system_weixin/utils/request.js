// utils/request.js
const baseURL = 'http://192.168.88.1:9090'

const request = (options) => {
    return new Promise((resolve, reject) => {
        const token = uni.getStorageSync('token')
        
        uni.request({
            url: baseURL + options.url,
            method: options.method || 'GET',
            data: options.data,
            header: {
                'Content-Type': 'application/json',
                'Authorization': token ? `Bearer ${token}` : '',
                ...options.header
            },
            success: (res) => {
                if (res.statusCode === 200) {
                    resolve(res.data)
                } else if (res.statusCode === 401) {
                    uni.showToast({
                        title: '请先登录',
                        icon: 'none'
                    })
                    setTimeout(() => {
                        uni.navigateTo({
                            url: '/pages/login/login'
                        })
                    }, 1500)
                    reject(res)
                } else {
                    reject(res)
                }
            },
            fail: (err) => {
                console.error('请求失败:', err)
                reject(err)
            }
        })
    })
}

export default {
    install(Vue) {
        Vue.prototype.$request = {
            get: (url, data) => request({ url, method: 'GET', data }),
            post: (url, data) => request({ url, method: 'POST', data }),
            put: (url, data) => request({ url, method: 'PUT', data }),
            delete: (url, data) => request({ url, method: 'DELETE', data })
        }
    }
}
