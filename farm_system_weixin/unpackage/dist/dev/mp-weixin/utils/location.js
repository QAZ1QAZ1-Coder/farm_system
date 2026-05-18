"use strict";
const common_vendor = require("../common/vendor.js");
const TENCENT_MAP_KEY = "NZKBZ-DVWCZ-VNKXN-ZZUQL-WU6L7-LDFHT";
const LOCATION_CACHE_TIME = 30 * 60 * 1e3;
const CACHE_KEY = "user_location_cache";
const DEFAULT_CITY = "成都市";
const MAX_RETRY_COUNT = 1;
let isLocating = false;
let currentLocationPromise = null;
let isInitialized = false;
let retryCount = 0;
const saveLocationCache = (locationResult) => {
  try {
    const cacheData = {
      ...locationResult,
      timestamp: Date.now()
    };
    common_vendor.index.setStorageSync(CACHE_KEY, JSON.stringify(cacheData));
    common_vendor.index.__f__("log", "at utils/location.js:69", "【定位缓存】已保存定位结果到本地缓存");
    common_vendor.index.__f__("log", "at utils/location.js:70", "【定位缓存】缓存内容:", {
      city: cacheData.city,
      district: cacheData.district,
      simpleAddress: cacheData.simpleAddress,
      timestamp: new Date(cacheData.timestamp).toLocaleString()
    });
  } catch (e) {
    common_vendor.index.__f__("error", "at utils/location.js:77", "【定位缓存】保存缓存失败:", e);
  }
};
const getLocationCache = () => {
  try {
    const cachedStr = common_vendor.index.getStorageSync(CACHE_KEY);
    if (!cachedStr) {
      common_vendor.index.__f__("log", "at utils/location.js:89", "【定位缓存】本地无缓存数据");
      return null;
    }
    const cached = JSON.parse(cachedStr);
    const now = Date.now();
    const cacheAge = now - cached.timestamp;
    if (cacheAge < LOCATION_CACHE_TIME) {
      const remainingMinutes = Math.floor((LOCATION_CACHE_TIME - cacheAge) / 6e4);
      common_vendor.index.__f__("log", "at utils/location.js:100", "【定位缓存】使用缓存的定位结果");
      common_vendor.index.__f__("log", "at utils/location.js:101", `【定位缓存】缓存剩余有效期: ${remainingMinutes}分钟`);
      common_vendor.index.__f__("log", "at utils/location.js:102", "【定位缓存】缓存地址:", cached.simpleAddress);
      return cached;
    } else {
      common_vendor.index.__f__("log", "at utils/location.js:105", "【定位缓存】缓存已过期，需要重新定位");
      common_vendor.index.removeStorageSync(CACHE_KEY);
      return null;
    }
  } catch (e) {
    common_vendor.index.__f__("error", "at utils/location.js:111", "【定位缓存】读取缓存失败:", e);
    return null;
  }
};
const isCacheValid = () => {
  const cached = getLocationCache();
  return cached !== null;
};
const clearLocationCache = () => {
  try {
    common_vendor.index.removeStorageSync(CACHE_KEY);
    common_vendor.index.__f__("log", "at utils/location.js:131", "【定位缓存】缓存已清除");
    isInitialized = false;
    retryCount = 0;
  } catch (e) {
    common_vendor.index.__f__("error", "at utils/location.js:136", "【定位缓存】清除缓存失败:", e);
  }
};
const checkLocationAuth = () => {
  return new Promise((resolve) => {
    common_vendor.index.getSetting({
      success: (res) => {
        if (res.authSetting["scope.userLocation"] === true) {
          common_vendor.index.__f__("log", "at utils/location.js:151", "【定位授权】用户已授权定位权限");
          resolve(true);
        } else if (res.authSetting["scope.userLocation"] === false) {
          common_vendor.index.__f__("log", "at utils/location.js:154", "【定位授权】用户已拒绝定位权限");
          resolve(false);
        } else {
          common_vendor.index.__f__("log", "at utils/location.js:157", "【定位授权】尚未询问定位权限");
          resolve(null);
        }
      },
      fail: (err) => {
        common_vendor.index.__f__("error", "at utils/location.js:162", "【定位授权】获取授权设置失败:", err);
        resolve(null);
      }
    });
  });
};
const requestLocationAuth = () => {
  return new Promise((resolve) => {
    common_vendor.index.__f__("log", "at utils/location.js:175", "【定位授权】正在请求定位权限...");
    common_vendor.index.authorize({
      scope: "scope.userLocation",
      success: () => {
        common_vendor.index.__f__("log", "at utils/location.js:179", "【定位授权】用户同意授权");
        resolve(true);
      },
      fail: (err) => {
        common_vendor.index.__f__("log", "at utils/location.js:183", "【定位授权】用户拒绝授权:", err);
        resolve(false);
      }
    });
  });
};
const openSettingForAuth = () => {
  return new Promise((resolve) => {
    common_vendor.index.showModal({
      title: "定位权限提示",
      content: "需要获取您的位置信息，为您推荐附近的优质农产品",
      confirmText: "去设置",
      cancelText: "取消",
      success: (res) => {
        if (res.confirm) {
          common_vendor.index.__f__("log", "at utils/location.js:203", "【定位授权】打开设置页面...");
          common_vendor.index.openSetting({
            success: (settingRes) => {
              if (settingRes.authSetting["scope.userLocation"]) {
                common_vendor.index.__f__("log", "at utils/location.js:207", "【定位授权】用户在设置中开启了定位权限");
                resolve(true);
              } else {
                common_vendor.index.__f__("log", "at utils/location.js:210", "【定位授权】用户未开启定位权限");
                resolve(false);
              }
            },
            fail: (err) => {
              common_vendor.index.__f__("error", "at utils/location.js:215", "【定位授权】打开设置失败:", err);
              resolve(false);
            }
          });
        } else {
          common_vendor.index.__f__("log", "at utils/location.js:220", "【定位授权】用户取消打开设置");
          resolve(false);
        }
      }
    });
  });
};
const getCurrentLocation = () => {
  return new Promise((resolve, reject) => {
    common_vendor.index.__f__("log", "at utils/location.js:236", "【定位核心】正在获取GPS坐标...");
    common_vendor.index.getLocation({
      type: "gcj02",
      altitude: false,
      isHighAccuracy: false,
      highAccuracyExpireTime: 5e3,
      success: (res) => {
        common_vendor.index.__f__("log", "at utils/location.js:243", "【定位核心】GPS坐标获取成功:", {
          latitude: res.latitude,
          longitude: res.longitude
        });
        resolve({
          latitude: res.latitude,
          longitude: res.longitude
        });
      },
      fail: (err) => {
        common_vendor.index.__f__("error", "at utils/location.js:253", "【定位核心】GPS坐标获取失败:", err);
        reject(err);
      }
    });
  });
};
const reverseGeocode = (latitude, longitude) => {
  return new Promise((resolve, reject) => {
    common_vendor.index.__f__("log", "at utils/location.js:268", "【逆地理编码】正在调用腾讯地图API...");
    common_vendor.index.__f__("log", "at utils/location.js:269", "【逆地理编码】坐标:", `${latitude},${longitude}`);
    const url = "https://apis.map.qq.com/ws/geocoder/v1/";
    common_vendor.index.request({
      url,
      data: {
        location: `${latitude},${longitude}`,
        key: TENCENT_MAP_KEY,
        get_poi: 0,
        output: "json"
      },
      method: "GET",
      timeout: 1e4,
      success: (res) => {
        var _a, _b, _c;
        common_vendor.index.__f__("log", "at utils/location.js:284", "【逆地理编码】API响应状态:", (_a = res.data) == null ? void 0 : _a.status);
        if (res.data && res.data.status === 0) {
          const result = res.data.result;
          const addressComponent = result.address_component;
          const locationResult = {
            latitude,
            longitude,
            province: addressComponent.province || "",
            city: addressComponent.city || "",
            district: addressComponent.district || "",
            street: addressComponent.street || "",
            address: result.formatted_address || "",
            simpleAddress: `${addressComponent.city || ""}${addressComponent.district || ""}`
          };
          common_vendor.index.__f__("log", "at utils/location.js:301", "【逆地理编码】解析成功:", locationResult.simpleAddress);
          resolve(locationResult);
        } else {
          const errorMsg = ((_b = res.data) == null ? void 0 : _b.message) || "逆地理编码失败";
          const errorStatus = (_c = res.data) == null ? void 0 : _c.status;
          common_vendor.index.__f__("error", "at utils/location.js:306", "【逆地理编码】API返回错误:", errorMsg, "状态码:", errorStatus);
          if (errorStatus === 121 || errorStatus === 122) {
            reject(new Error("地图API配额已用尽，请稍后再试"));
          } else {
            reject(new Error(errorMsg));
          }
        }
      },
      fail: (err) => {
        common_vendor.index.__f__("error", "at utils/location.js:317", "【逆地理编码】网络请求失败:", err);
        reject(new Error("网络请求失败"));
      }
    });
  });
};
const getDefaultLocation = () => {
  return {
    latitude: 0,
    longitude: 0,
    province: DEFAULT_CITY,
    city: DEFAULT_CITY,
    district: "",
    street: "",
    address: DEFAULT_CITY,
    simpleAddress: DEFAULT_CITY,
    timestamp: Date.now()
  };
};
const getUserLocation = async (forceRefresh = false) => {
  common_vendor.index.__f__("log", "at utils/location.js:359", "========================================");
  common_vendor.index.__f__("log", "at utils/location.js:360", "【定位服务】开始获取用户位置");
  common_vendor.index.__f__("log", "at utils/location.js:361", "【定位服务】强制刷新:", forceRefresh);
  if (!forceRefresh) {
    const cached = getLocationCache();
    if (cached) {
      common_vendor.index.__f__("log", "at utils/location.js:367", "【定位服务】使用缓存定位，无需调用API");
      common_vendor.index.__f__("log", "at utils/location.js:368", "========================================");
      return cached;
    }
  }
  if (isLocating && currentLocationPromise) {
    common_vendor.index.__f__("log", "at utils/location.js:375", "【定位服务】已有定位请求正在进行，等待结果...");
    common_vendor.index.__f__("log", "at utils/location.js:376", "========================================");
    return currentLocationPromise;
  }
  isLocating = true;
  common_vendor.index.__f__("log", "at utils/location.js:382", "【定位服务】设置请求锁，开始定位流程...");
  currentLocationPromise = (async () => {
    try {
      const authStatus = await checkLocationAuth();
      if (authStatus === false) {
        const authGranted = await openSettingForAuth();
        if (!authGranted) {
          throw new Error("用户拒绝授权定位权限");
        }
      } else if (authStatus === null) {
        const authGranted = await requestLocationAuth();
        if (!authGranted) {
          const settingAuth = await openSettingForAuth();
          if (!settingAuth) {
            throw new Error("用户拒绝授权定位权限");
          }
        }
      }
      const location = await getCurrentLocation();
      const locationResult = await reverseGeocode(location.latitude, location.longitude);
      saveLocationCache(locationResult);
      retryCount = 0;
      isInitialized = true;
      common_vendor.index.__f__("log", "at utils/location.js:421", "【定位服务】定位成功:", locationResult.simpleAddress);
      common_vendor.index.__f__("log", "at utils/location.js:422", "========================================");
      return locationResult;
    } catch (error) {
      common_vendor.index.__f__("error", "at utils/location.js:427", "【定位服务】定位失败:", error.message);
      if (retryCount < MAX_RETRY_COUNT) {
        retryCount++;
        common_vendor.index.__f__("log", "at utils/location.js:432", `【定位服务】准备重试 (${retryCount}/${MAX_RETRY_COUNT})`);
        await new Promise((resolve) => setTimeout(resolve, 1e3));
        try {
          const location = await getCurrentLocation();
          const locationResult = await reverseGeocode(location.latitude, location.longitude);
          saveLocationCache(locationResult);
          retryCount = 0;
          isInitialized = true;
          common_vendor.index.__f__("log", "at utils/location.js:444", "【定位服务】重试成功");
          common_vendor.index.__f__("log", "at utils/location.js:445", "========================================");
          return locationResult;
        } catch (retryError) {
          common_vendor.index.__f__("error", "at utils/location.js:448", "【定位服务】重试失败:", retryError.message);
        }
      }
      common_vendor.index.__f__("log", "at utils/location.js:453", "【定位服务】使用默认城市:", DEFAULT_CITY);
      const defaultLocation = getDefaultLocation();
      saveLocationCache(defaultLocation);
      common_vendor.index.__f__("log", "at utils/location.js:457", "========================================");
      return defaultLocation;
    } finally {
      isLocating = false;
      currentLocationPromise = null;
    }
  })();
  return currentLocationPromise;
};
const getSimpleAddress = async (forceRefresh = false) => {
  try {
    const location = await getUserLocation(forceRefresh);
    return location.simpleAddress || DEFAULT_CITY;
  } catch (error) {
    common_vendor.index.__f__("error", "at utils/location.js:481", "【定位服务】获取简化地址失败:", error);
    return DEFAULT_CITY;
  }
};
const getCityName = async () => {
  try {
    const location = await getUserLocation();
    return location.city || DEFAULT_CITY;
  } catch (error) {
    common_vendor.index.__f__("error", "at utils/location.js:495", "【定位服务】获取城市失败:", error);
    return DEFAULT_CITY;
  }
};
const isLocationInitialized = () => {
  return isInitialized || isCacheValid();
};
const initLocation = async () => {
  common_vendor.index.__f__("log", "at utils/location.js:513", "【定位服务】应用启动，初始化定位...");
  if (isInitialized) {
    common_vendor.index.__f__("log", "at utils/location.js:516", "【定位服务】定位已初始化，跳过");
    return getLocationCache();
  }
  const result = await getUserLocation();
  isInitialized = true;
  return result;
};
const locationUtil = {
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
};
exports.locationUtil = locationUtil;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/location.js.map
