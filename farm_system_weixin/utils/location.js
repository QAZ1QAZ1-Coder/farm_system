/**
 * 定位工具类 - 优化版
 * 使用微信小程序定位API + 腾讯地图逆地理编码
 * 
 * 优化内容：
 * 1. 增加定位缓存（30分钟有效期）
 * 2. 增加请求锁防止重复调用
 * 3. 全局只允许一次定位请求
 * 4. 失败重试限制（最多1次）
 * 5. 详细日志输出
 */

// 腾讯地图KEY - 请替换为您自己申请的KEY
const TENCENT_MAP_KEY = 'NZKBZ-DVWCZ-VNKXN-ZZUQL-WU6L7-LDFHT'

// 定位缓存时间（毫秒）- 30分钟
const LOCATION_CACHE_TIME = 30 * 60 * 1000

// 缓存存储的key
const CACHE_KEY = 'user_location_cache'

// 默认城市（定位失败时使用）
const DEFAULT_CITY = '成都市'

// 最大重试次数
const MAX_RETRY_COUNT = 1

// ==================== 全局状态 ====================

// 请求锁 - 防止重复调用
let isLocating = false

// 当前定位请求的Promise（用于多个调用共享同一个请求）
let currentLocationPromise = null

// 已初始化标记
let isInitialized = false

// 重试计数器
let retryCount = 0

/**
 * 定位结果对象
 * @typedef {Object} LocationResult
 * @property {number} latitude - 纬度
 * @property {number} longitude - 经度
 * @property {string} province - 省份
 * @property {string} city - 城市
 * @property {string} district - 区县
 * @property {string} street - 街道
 * @property {string} address - 完整地址
 * @property {string} simpleAddress - 简化地址（城市+区县）
 * @property {number} timestamp - 缓存时间戳
 */

// ==================== 缓存相关方法 ====================

/**
 * 缓存定位结果到本地存储
 * @param {LocationResult} locationResult - 定位结果
 */
const saveLocationCache = (locationResult) => {
    try {
        const cacheData = {
            ...locationResult,
            timestamp: Date.now()
        }
        uni.setStorageSync(CACHE_KEY, JSON.stringify(cacheData))
        console.log('【定位缓存】已保存定位结果到本地缓存')
        console.log('【定位缓存】缓存内容:', {
            city: cacheData.city,
            district: cacheData.district,
            simpleAddress: cacheData.simpleAddress,
            timestamp: new Date(cacheData.timestamp).toLocaleString()
        })
    } catch (e) {
        console.error('【定位缓存】保存缓存失败:', e)
    }
}

/**
 * 从本地存储获取缓存的定位结果
 * @returns {LocationResult|null} 缓存的定位结果，如果不存在或已过期则返回null
 */
const getLocationCache = () => {
    try {
        const cachedStr = uni.getStorageSync(CACHE_KEY)
        if (!cachedStr) {
            console.log('【定位缓存】本地无缓存数据')
            return null
        }
        
        const cached = JSON.parse(cachedStr)
        const now = Date.now()
        const cacheAge = now - cached.timestamp
        
        // 检查缓存是否过期
        if (cacheAge < LOCATION_CACHE_TIME) {
            const remainingMinutes = Math.floor((LOCATION_CACHE_TIME - cacheAge) / 60000)
            console.log('【定位缓存】使用缓存的定位结果')
            console.log(`【定位缓存】缓存剩余有效期: ${remainingMinutes}分钟`)
            console.log('【定位缓存】缓存地址:', cached.simpleAddress)
            return cached
        } else {
            console.log('【定位缓存】缓存已过期，需要重新定位')
            // 清除过期缓存
            uni.removeStorageSync(CACHE_KEY)
            return null
        }
    } catch (e) {
        console.error('【定位缓存】读取缓存失败:', e)
        return null
    }
}

/**
 * 检查缓存是否有效
 * @returns {boolean} 缓存是否有效
 */
const isCacheValid = () => {
    const cached = getLocationCache()
    return cached !== null
}

/**
 * 清除定位缓存
 */
const clearLocationCache = () => {
    try {
        uni.removeStorageSync(CACHE_KEY)
        console.log('【定位缓存】缓存已清除')
        // 重置状态
        isInitialized = false
        retryCount = 0
    } catch (e) {
        console.error('【定位缓存】清除缓存失败:', e)
    }
}

// ==================== 授权相关方法 ====================

/**
 * 获取用户位置授权状态
 * @returns {Promise<boolean|null>} true=已授权, false=已拒绝, null=未询问
 */
const checkLocationAuth = () => {
    return new Promise((resolve) => {
        uni.getSetting({
            success: (res) => {
                if (res.authSetting['scope.userLocation'] === true) {
                    console.log('【定位授权】用户已授权定位权限')
                    resolve(true)
                } else if (res.authSetting['scope.userLocation'] === false) {
                    console.log('【定位授权】用户已拒绝定位权限')
                    resolve(false)
                } else {
                    console.log('【定位授权】尚未询问定位权限')
                    resolve(null)
                }
            },
            fail: (err) => {
                console.error('【定位授权】获取授权设置失败:', err)
                resolve(null)
            }
        })
    })
}

/**
 * 请求位置授权
 * @returns {Promise<boolean>} 是否授权成功
 */
const requestLocationAuth = () => {
    return new Promise((resolve) => {
        console.log('【定位授权】正在请求定位权限...')
        uni.authorize({
            scope: 'scope.userLocation',
            success: () => {
                console.log('【定位授权】用户同意授权')
                resolve(true)
            },
            fail: (err) => {
                console.log('【定位授权】用户拒绝授权:', err)
                resolve(false)
            }
        })
    })
}

/**
 * 打开设置页面让用户手动授权
 * @returns {Promise<boolean>} 是否授权成功
 */
const openSettingForAuth = () => {
    return new Promise((resolve) => {
        uni.showModal({
            title: '定位权限提示',
            content: '需要获取您的位置信息，为您推荐附近的优质农产品',
            confirmText: '去设置',
            cancelText: '取消',
            success: (res) => {
                if (res.confirm) {
                    console.log('【定位授权】打开设置页面...')
                    uni.openSetting({
                        success: (settingRes) => {
                            if (settingRes.authSetting['scope.userLocation']) {
                                console.log('【定位授权】用户在设置中开启了定位权限')
                                resolve(true)
                            } else {
                                console.log('【定位授权】用户未开启定位权限')
                                resolve(false)
                            }
                        },
                        fail: (err) => {
                            console.error('【定位授权】打开设置失败:', err)
                            resolve(false)
                        }
                    })
                } else {
                    console.log('【定位授权】用户取消打开设置')
                    resolve(false)
                }
            }
        })
    })
}

// ==================== 定位核心方法 ====================

/**
 * 获取当前位置（经纬度）
 * @returns {Promise<{latitude: number, longitude: number}>}
 */
const getCurrentLocation = () => {
    return new Promise((resolve, reject) => {
        console.log('【定位核心】正在获取GPS坐标...')
        uni.getLocation({
            type: 'gcj02',
            altitude: false,
            isHighAccuracy: false,
            highAccuracyExpireTime: 5000,
            success: (res) => {
                console.log('【定位核心】GPS坐标获取成功:', {
                    latitude: res.latitude,
                    longitude: res.longitude
                })
                resolve({
                    latitude: res.latitude,
                    longitude: res.longitude
                })
            },
            fail: (err) => {
                console.error('【定位核心】GPS坐标获取失败:', err)
                reject(err)
            }
        })
    })
}

/**
 * 调用腾讯地图逆地理编码API
 * @param {number} latitude - 纬度
 * @param {number} longitude - 经度
 * @returns {Promise<LocationResult>}
 */
const reverseGeocode = (latitude, longitude) => {
    return new Promise((resolve, reject) => {
        console.log('【逆地理编码】正在调用腾讯地图API...')
        console.log('【逆地理编码】坐标:', `${latitude},${longitude}`)
        
        const url = 'https://apis.map.qq.com/ws/geocoder/v1/'
        
        uni.request({
            url: url,
            data: {
                location: `${latitude},${longitude}`,
                key: TENCENT_MAP_KEY,
                get_poi: 0,
                output: 'json'
            },
            method: 'GET',
            timeout: 10000,
            success: (res) => {
                console.log('【逆地理编码】API响应状态:', res.data?.status)
                
                if (res.data && res.data.status === 0) {
                    const result = res.data.result
                    const addressComponent = result.address_component
                    
                    const locationResult = {
                        latitude: latitude,
                        longitude: longitude,
                        province: addressComponent.province || '',
                        city: addressComponent.city || '',
                        district: addressComponent.district || '',
                        street: addressComponent.street || '',
                        address: result.formatted_address || '',
                        simpleAddress: `${addressComponent.city || ''}${addressComponent.district || ''}`
                    }
                    
                    console.log('【逆地理编码】解析成功:', locationResult.simpleAddress)
                    resolve(locationResult)
                } else {
                    const errorMsg = res.data?.message || '逆地理编码失败'
                    const errorStatus = res.data?.status
                    console.error('【逆地理编码】API返回错误:', errorMsg, '状态码:', errorStatus)
                    
                    // 如果是配额超限错误
                    if (errorStatus === 121 || errorStatus === 122) {
                        reject(new Error('地图API配额已用尽，请稍后再试'))
                    } else {
                        reject(new Error(errorMsg))
                    }
                }
            },
            fail: (err) => {
                console.error('【逆地理编码】网络请求失败:', err)
                reject(new Error('网络请求失败'))
            }
        })
    })
}

/**
 * 获取默认定位结果
 * @returns {LocationResult}
 */
const getDefaultLocation = () => {
    return {
        latitude: 0,
        longitude: 0,
        province: DEFAULT_CITY,
        city: DEFAULT_CITY,
        district: '',
        street: '',
        address: DEFAULT_CITY,
        simpleAddress: DEFAULT_CITY,
        timestamp: Date.now()
    }
}

// ==================== 主入口方法 ====================

/**
 * 获取用户位置（完整流程 - 带缓存和请求锁）
 * 
 * 流程：
 * 1. 检查缓存 -> 有效则直接返回
 * 2. 检查请求锁 -> 正在请求则等待结果
 * 3. 获取授权
 * 4. 获取GPS坐标
 * 5. 调用逆地理编码
 * 6. 缓存结果
 * 
 * @param {boolean} forceRefresh - 是否强制刷新（忽略缓存）
 * @returns {Promise<LocationResult>}
 */
const getUserLocation = async (forceRefresh = false) => {
    console.log('========================================')
    console.log('【定位服务】开始获取用户位置')
    console.log('【定位服务】强制刷新:', forceRefresh)
    
    // 1. 检查缓存（非强制刷新时）
    if (!forceRefresh) {
        const cached = getLocationCache()
        if (cached) {
            console.log('【定位服务】使用缓存定位，无需调用API')
            console.log('========================================')
            return cached
        }
    }
    
    // 2. 检查请求锁 - 防止重复请求
    if (isLocating && currentLocationPromise) {
        console.log('【定位服务】已有定位请求正在进行，等待结果...')
        console.log('========================================')
        return currentLocationPromise
    }
    
    // 3. 设置请求锁
    isLocating = true
    console.log('【定位服务】设置请求锁，开始定位流程...')
    
    // 创建新的请求Promise
    currentLocationPromise = (async () => {
        try {
            // 4. 检查授权
            const authStatus = await checkLocationAuth()
            
            if (authStatus === false) {
                // 已拒绝，尝试引导用户开启
                const authGranted = await openSettingForAuth()
                if (!authGranted) {
                    throw new Error('用户拒绝授权定位权限')
                }
            } else if (authStatus === null) {
                // 未询问，请求授权
                const authGranted = await requestLocationAuth()
                if (!authGranted) {
                    // 用户拒绝，尝试引导
                    const settingAuth = await openSettingForAuth()
                    if (!settingAuth) {
                        throw new Error('用户拒绝授权定位权限')
                    }
                }
            }
            
            // 5. 获取GPS坐标
            const location = await getCurrentLocation()
            
            // 6. 调用逆地理编码
            const locationResult = await reverseGeocode(location.latitude, location.longitude)
            
            // 7. 缓存结果
            saveLocationCache(locationResult)
            
            // 重置重试计数
            retryCount = 0
            isInitialized = true
            
            console.log('【定位服务】定位成功:', locationResult.simpleAddress)
            console.log('========================================')
            
            return locationResult
            
        } catch (error) {
            console.error('【定位服务】定位失败:', error.message)
            
            // 检查是否需要重试
            if (retryCount < MAX_RETRY_COUNT) {
                retryCount++
                console.log(`【定位服务】准备重试 (${retryCount}/${MAX_RETRY_COUNT})`)
                
                // 延迟1秒后重试
                await new Promise(resolve => setTimeout(resolve, 1000))
                
                // 递归调用（但不再重试）
                try {
                    const location = await getCurrentLocation()
                    const locationResult = await reverseGeocode(location.latitude, location.longitude)
                    saveLocationCache(locationResult)
                    retryCount = 0
                    isInitialized = true
                    console.log('【定位服务】重试成功')
                    console.log('========================================')
                    return locationResult
                } catch (retryError) {
                    console.error('【定位服务】重试失败:', retryError.message)
                }
            }
            
            // 定位失败，返回默认城市
            console.log('【定位服务】使用默认城市:', DEFAULT_CITY)
            const defaultLocation = getDefaultLocation()
            saveLocationCache(defaultLocation)
            
            console.log('========================================')
            return defaultLocation
            
        } finally {
            // 释放请求锁
            isLocating = false
            currentLocationPromise = null
        }
    })()
    
    return currentLocationPromise
}

/**
 * 获取简化地址（仅城市+区县）
 * 优先使用缓存，减少API调用
 * @param {boolean} forceRefresh - 是否强制刷新
 * @returns {Promise<string>}
 */
const getSimpleAddress = async (forceRefresh = false) => {
    try {
        const location = await getUserLocation(forceRefresh)
        return location.simpleAddress || DEFAULT_CITY
    } catch (error) {
        console.error('【定位服务】获取简化地址失败:', error)
        return DEFAULT_CITY
    }
}

/**
 * 获取城市名称
 * @returns {Promise<string>}
 */
const getCityName = async () => {
    try {
        const location = await getUserLocation()
        return location.city || DEFAULT_CITY
    } catch (error) {
        console.error('【定位服务】获取城市失败:', error)
        return DEFAULT_CITY
    }
}

/**
 * 检查定位是否已初始化
 * @returns {boolean}
 */
const isLocationInitialized = () => {
    return isInitialized || isCacheValid()
}

/**
 * 初始化定位（应用启动时调用一次）
 * @returns {Promise<LocationResult>}
 */
const initLocation = async () => {
    console.log('【定位服务】应用启动，初始化定位...')
    
    if (isInitialized) {
        console.log('【定位服务】定位已初始化，跳过')
        return getLocationCache()
    }
    
    const result = await getUserLocation()
    isInitialized = true
    return result
}

// ==================== 导出 ====================

export default {
    // 主要方法
    getUserLocation,
    getSimpleAddress,
    getCityName,
    initLocation,
    
    // 缓存相关
    clearLocationCache,
    isCacheValid,
    getLocationCache,
    
    // 状态检查
    isLocationInitialized,
    
    // 授权相关
    checkLocationAuth,
    requestLocationAuth,
    openSettingForAuth,
    
    // 底层方法（一般不直接调用）
    getCurrentLocation,
    reverseGeocode,
    
    // 常量
    TENCENT_MAP_KEY,
    DEFAULT_CITY,
    CACHE_KEY
}
