import { ElMessage } from 'element-plus'
import router from '../router'
import axios from "axios";
import logger from './logger';

const request = axios.create({
    baseURL: import.meta.env.VITE_BASE_URL || 'http://localhost:9090',
    timeout: 30000
})

let isRedirectingToLogin = false;

const PUBLIC_PATHS = [
    '/login', '/api/login',
    '/register', '/api/register',
    '/admin-login', '/api/admin-login',
    '/api/merchant/login', '/api/merchant/register', '/api/merchant/checkPhone', '/api/merchant/checkEmail', '/api/merchant/checkShopName',
    '/api/verification/send',
    '/comment/selectByGoodsId', '/api/comment/selectByGoodsId',
    '/comment/stats/', '/api/comment/stats/',
    '/user/checkUsername', '/api/user/checkUsername',
    '/user/checkPhone', '/api/user/checkPhone',
    '/user/login/wechat', '/api/user/login/wechat',
    '/user/wechat/authorize', '/api/user/wechat/authorize',
    '/user/wechat/callback', '/api/user/wechat/callback',
    '/user/wechat/mock', '/api/user/wechat/mock',
    '/user/reset/password', '/api/user/reset/password',
    '/user/currentUser', '/api/user/currentUser',
    '/home/data', '/api/home/data',
    '/appeal/submit', '/api/appeal/submit',
    '/merchant/categories/',
    '/goods/byMerchant/'
];

const GOODS_PUBLIC_PATHS = ['/goods/', '/api/goods/', '/category/', '/api/categories'];

const isMerchantOnlyApi = (url) =>
    (url.startsWith('/api/merchant/') &&
     !url.startsWith('/api/admin/') &&
     !url.includes('/api/merchant/favorite/')) ||
    url.startsWith('/api/goodsStock/merchant/') ||
    url.startsWith('/api/goodsStockRecord/merchant/') ||
    url.startsWith('/api/seller/vip/') ||
    url.startsWith('/api/comment/merchant/') ||
    url === '/api/comment/merchantReply' ||
    url === '/api/orders/auditRefund' ||
    url.startsWith('/api/goods/delete/') ||      // 删除商品
    url.startsWith('/api/goods/update/') ||      // 更新商品
    url.startsWith('/api/goods/updateStatus/') || // 更新商品状态
    url === '/api/goods/add' ||                  // 添加商品
    url.includes('/api/comment/adminReply') ||
    url.includes('/api/message/merchant/');

const isPublicMerchantInfoApi = (url) =>
    /\/api\/merchant\/info\/\d+/.test(url) ||
    /\/api\/merchant\/categories\/\d+/.test(url);

const isTokenExpired = (token) => {
    if (!token) return true
    try {
        const parts = token.split('.')
        if (parts.length !== 3) {
            return true
        }
        const payload = JSON.parse(atob(parts[1]))
        const exp = payload.exp
        if (!exp) {
            return false
        }
        const now = Math.floor(Date.now() / 1000)
        return now >= exp
    } catch (e) {
        return true
    }
}

const getTokenRemainingTime = (token) => {
    if (!token) return 0
    try {
        const parts = token.split('.')
        if (parts.length !== 3) return 0
        const payload = JSON.parse(atob(parts[1]))
        const exp = payload.exp
        if (!exp) return Infinity
        const now = Math.floor(Date.now() / 1000)
        return exp - now
    } catch (e) {
        return 0
    }
}

let tokenExpiryWarningShown = false

const checkTokenExpiryWarning = (token) => {
    if (tokenExpiryWarningShown) return
    const remainingSeconds = getTokenRemainingTime(token)
    const oneDaySeconds = 24 * 60 * 60
    if (remainingSeconds > 0 && remainingSeconds < oneDaySeconds) {
        tokenExpiryWarningShown = true
        const hours = Math.floor(remainingSeconds / 3600)
        ElMessage.warning(`登录凭证将在${hours}小时后过期，请及时保存工作内容`)
    }
}

const isValidToken = (token) => {
    if (!token) {
        return false
    }
    if (token.length <= 10) {
        return false
    }
    if (isTokenExpired(token)) {
        return false
    }
    return true
}

request.interceptors.request.use(config => {
    if (!config.headers['Content-Type'] && !(config.data instanceof FormData)) {
        config.headers['Content-Type'] = 'application/json;charset=utf-8';
    }

    if (isRedirectingToLogin) {
        return Promise.reject(new Error('REDIRECTING_TO_LOGIN'));
    }

    const userStr = localStorage.getItem('system-user');
    const merchantStr = localStorage.getItem('system-merchant');

    let user = {};
    let merchant = {};

    try { user = userStr ? JSON.parse(userStr) : {}; } catch (e) { user = {}; }
    try { merchant = merchantStr ? JSON.parse(merchantStr) : {}; } catch (e) { merchant = {}; }

    const merchantOnly = isMerchantOnlyApi(config.url);

    const isGoodsPublicPath = GOODS_PUBLIC_PATHS.some(path => config.url.includes(path)) && !merchantOnly;

    const isPublicPath = PUBLIC_PATHS.some(path => config.url.includes(path)) || isGoodsPublicPath || isPublicMerchantInfoApi(config.url);

    if (merchantOnly) {
        if (isPublicPath) {
            if (user && user.id && isValidToken(user.token)) {
                config.headers['Authorization'] = 'Bearer ' + user.token;
                checkTokenExpiryWarning(user.token);
            }
            return config;
        }

        logger.log('🔐 [请求拦截] 检测到商家专属API:', config.url)
        logger.log('   商家信息存在:', !!merchantStr)
        
        if (merchant && merchant.id && merchant.token) {
            logger.log('   商家ID:', merchant.id)
            logger.log('   Token长度:', merchant.token.length)
            
            if (isValidToken(merchant.token)) {
                config.headers['Authorization'] = 'Bearer ' + merchant.token;
                checkTokenExpiryWarning(merchant.token);
                logger.log('✅ [请求拦截] 使用商家Token')
            } else {
                logger.warn('⚠️ [请求拦截] 商家Token已过期或无效')
                localStorage.removeItem('system-merchant');
                return Promise.reject(new Error('MERCHANT_TOKEN_EXPIRED'));
            }
        } else {
            logger.warn('⚠️ [请求拦截] 未找到有效的商家登录信息')
            logger.warn('   merchant.id:', merchant?.id)
            logger.warn('   merchant.token:', merchant?.token ? '存在' : '不存在')
            
            if (!merchantStr) {
                return Promise.reject(new Error('NO_MERCHANT_LOGIN'));
            } else {
                return Promise.reject(new Error('INVALID_MERCHANT_TOKEN'));
            }
        }
    } else {
        if (user && user.id && user.token) {
            if (isValidToken(user.token)) {
                config.headers['Authorization'] = 'Bearer ' + user.token;
                checkTokenExpiryWarning(user.token);
            } else {
                localStorage.removeItem('system-user');
                if (!isRedirectingToLogin) {
                    isRedirectingToLogin = true;
                    ElMessage.error('用户登录已过期，请重新登录');
                    router.push("/login");
                    setTimeout(() => { isRedirectingToLogin = false; }, 2000);
                }
                return Promise.reject(new Error('TOKEN_EXPIRED'));
            }
        }
    }
    
    return config;
}, error => {
    return Promise.reject(error);
});

request.interceptors.response.use(
    response => {
        let res = response.data;
        if (response.config.responseType === 'blob') {
            return res;
        }
        if (typeof res === 'string') {
            res = res ? JSON.parse(res) : res;
        }

        logger.log('=== 请求响应成功 ===')
        logger.log('请求URL:', response.config.url)
        logger.log('状态码:', response.status)
        logger.log('响应数据:', res)

        return res;
    },
    error => {
        console.error('=== 请求异常 ===')
        console.error('请求配置:', error.config?.url || '未知')
        console.error('错误对象:', error)

        // 处理商家Token相关错误
        if (error.message === 'MERCHANT_TOKEN_EXPIRED') {
            logger.warn('⚠️ 商家Token已过期')
            ElMessage.error('商家登录已过期，请重新登录');
            router.push("/merchant-login");
            return Promise.reject(error);
        }
        
        if (error.message === 'NO_MERCHANT_LOGIN') {
            logger.warn('⚠️ 未登录商家账号')
            ElMessage.warning('请先登录商家账号');
            router.push("/merchant-login");
            return Promise.reject(error);
        }
        
        if (error.message === 'INVALID_MERCHANT_TOKEN') {
            logger.warn('⚠️ 商家Token无效')
            ElMessage.error('商家登录信息无效，请重新登录');
            localStorage.removeItem('system-merchant');
            router.push("/merchant-login");
            return Promise.reject(error);
        }

        if (error.message === 'REDIRECTING_TO_LOGIN' ||
            error.message === 'NO_TOKEN' ||
            error.message === 'NOT_LOGGED_IN' ||
            error.message === 'NOT_LOGGED_IN_AS_MERCHANT' ||
            isRedirectingToLogin) {
            return Promise.reject(error);
        }

        if (error.response) {
            console.error('服务器响应错误:', error.response.status, error.response.data)

            if (error.response.status === 401) {
                const requestUrl = error.config && error.config.url ? error.config.url : '';
                const isLoginRequest = requestUrl.includes('/login') || requestUrl.includes('/register');
                const isMerchantLoginRequest = requestUrl.includes('/merchant/login') || requestUrl.includes('/merchant/register');
                
                const merchantApi = isMerchantOnlyApi(requestUrl);
                
                logger.error('🔒 [401错误] 请求URL:', requestUrl)
                logger.error('🔒 [401错误] 是否商家API:', merchantApi)

                if (isLoginRequest || isMerchantLoginRequest) {
                    return Promise.reject(error);
                }

                const isGoodsPublicPath = GOODS_PUBLIC_PATHS.some(path => requestUrl.includes(path)) && !merchantApi;
                const isPublicPath = PUBLIC_PATHS.some(path => requestUrl.includes(path)) || isGoodsPublicPath || isPublicMerchantInfoApi(requestUrl);

                if (isPublicPath) {
                    return Promise.reject(error);
                }

                const isPublicMerchantInfo = /\/api\/merchant\/info\/\d+/.test(requestUrl) || /\/api\/merchant\/categories\/\d+/.test(requestUrl);
                if (isPublicMerchantInfo) {
                    return Promise.reject(error);
                }

                let user = {};
                let merchant = {};
                try { user = JSON.parse(localStorage.getItem('system-user') || '{}'); } catch (e) { user = {}; }
                try { merchant = JSON.parse(localStorage.getItem('system-merchant') || '{}'); } catch (e) { merchant = {}; }
                
                logger.error('🔒 [401错误] 用户信息:', user.id ? '存在(ID:' + user.id + ')' : '不存在')
                logger.error('🔒 [401错误] 商家信息:', merchant.id ? '存在(ID:' + merchant.id + ')' : '不存在')
                
                // 如果是商家API，优先处理商家登录状态
                if (merchantApi) {
                    if (merchant && merchant.id) {
                        localStorage.removeItem('system-merchant');
                        if (!isRedirectingToLogin) {
                            isRedirectingToLogin = true;
                            ElMessage.error('商家登录已过期，请重新登录');
                            router.push("/merchant-login");
                            setTimeout(() => { isRedirectingToLogin = false; }, 2000);
                        }
                    } else {
                        if (!isRedirectingToLogin) {
                            isRedirectingToLogin = true;
                            ElMessage.warning('请先登录商家账号');
                            router.push("/merchant-login");
                            setTimeout(() => { isRedirectingToLogin = false; }, 2000);
                        }
                    }
                } else if (user && user.id) {
                    localStorage.removeItem('system-user');
                    if (!isRedirectingToLogin) {
                        isRedirectingToLogin = true;
                        ElMessage.error('用户登录已过期，请重新登录');
                        router.push("/login");
                        setTimeout(() => { isRedirectingToLogin = false; }, 2000);
                    }
                } else if (merchant && merchant.id) {
                    localStorage.removeItem('system-merchant');
                    if (!isRedirectingToLogin) {
                        isRedirectingToLogin = true;
                        ElMessage.error('登录已过期，请重新登录');
                        router.push("/merchant-login");
                        setTimeout(() => { isRedirectingToLogin = false; }, 2000);
                    }
                } else {
                    if (window.location.pathname !== '/login' && window.location.pathname !== '/merchant-login' && window.location.pathname !== '/admin-login') {
                        ElMessage.error('请先登录');
                        const isMerchantPath = window.location.pathname.includes('/merchant/');
                        router.push(isMerchantPath ? "/merchant-login" : "/login");
                    }
                }
            } else if (error.response.status === 403) {
                ElMessage.error('没有权限访问该资源');
            } else if (error.response.status === 500) {
                const serverMsg = error.response.data?.msg || error.response.data?.message || '服务器内部错误'
                logger.error('服务器错误详情:', serverMsg)
                ElMessage.error(`服务器错误: ${serverMsg}`);
            }
        } else if (error.request) {
            logger.error('网络请求失败（无响应）:', error.message)

            let errorMsg = '网络连接失败，请检查网络'
            
            if (error.code === 'ECONNABORTED' || error.message?.includes('timeout')) {
                errorMsg = '请求超时，请检查网络后重试'
            } else if (error.message?.includes('Network Error') || error.message?.includes('Failed to fetch')) {
                errorMsg = '网络连接失败，请检查网络设置'
                
                const url = error.config?.url || ''
                if (url.includes('localhost') || url.includes('127.0.0.1')) {
                    errorMsg += '（后端服务可能未启动）'
                }
            } else if (error.message) {
                errorMsg = `网络错误: ${error.message}`
            }

            logger.error('显示错误提示:', errorMsg)
            ElMessage.error(errorMsg);
        } else {
            logger.error('请求配置错误:', error.message)
            ElMessage.error(`请求错误: ${error.message || '未知错误'}`);
        }
        return Promise.reject(error);
    }
)

export default request;
