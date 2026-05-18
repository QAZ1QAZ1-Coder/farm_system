"use strict";
const common_vendor = require("../common/vendor.js");
const utils_config = require("./config.js");
const checkNetworkStatus = () => {
  return new Promise((resolve) => {
    common_vendor.index.getNetworkType({
      success: (res) => {
        common_vendor.index.__f__("log", "at utils/network.js:13", "当前网络类型:", res.networkType);
        resolve({
          connected: res.networkType !== "none",
          networkType: res.networkType,
          isWifi: res.networkType === "wifi",
          isMobile: ["2g", "3g", "4g", "5g"].includes(res.networkType)
        });
      },
      fail: () => {
        resolve({
          connected: false,
          networkType: "unknown",
          isWifi: false,
          isMobile: false
        });
      }
    });
  });
};
const testServerConnection = () => {
  return new Promise((resolve) => {
    common_vendor.index.__f__("log", "at utils/network.js:38", "开始测试服务器连接...");
    const startTime = Date.now();
    common_vendor.index.request({
      url: `${utils_config.BASE_URL}/api/goods/list`,
      method: "GET",
      data: { pageNum: 1, pageSize: 1 },
      timeout: 5e3,
      success: (res) => {
        const duration = Date.now() - startTime;
        common_vendor.index.__f__("log", "at utils/network.js:48", "服务器响应时间:", duration, "ms");
        resolve({
          success: true,
          statusCode: res.statusCode,
          responseTime: duration,
          message: `服务器正常，响应时间 ${duration}ms`,
          data: res.data
        });
      },
      fail: (err) => {
        const duration = Date.now() - startTime;
        let message = "无法连接到服务器";
        if (err.errMsg.includes("timeout")) {
          message = "服务器响应超时（5秒）";
        } else if (err.errMsg.includes("fail")) {
          if (err.errMsg.includes("net::ERR_CONNECTION_REFUSED")) {
            message = "连接被拒绝，后端服务可能未启动";
          } else if (err.errMsg.includes("net::ERR_INTERNET_DISCONNECTED")) {
            message = "设备未连接互联网";
          } else {
            message = `网络请求失败: ${err.errMsg}`;
          }
        }
        resolve({
          success: false,
          statusCode: null,
          responseTime: duration,
          message,
          error: err
        });
      }
    });
  });
};
const runNetworkDiagnosis = async () => {
  common_vendor.index.__f__("log", "at utils/network.js:90", "=== 开始网络诊断 ===");
  const results = {
    timestamp: (/* @__PURE__ */ new Date()).toLocaleString(),
    baseUrl: utils_config.BASE_URL,
    network: null,
    server: null,
    summary: ""
  };
  results.network = await checkNetworkStatus();
  if (results.network.connected) {
    results.server = await testServerConnection();
    if (results.server.success) {
      results.summary = "✅ 网络连接正常";
    } else {
      results.summary = `❌ 服务器问题: ${results.server.message}`;
    }
  } else {
    results.summary = "❌ 设备未连接网络";
    results.server = {
      success: false,
      message: "跳过（无网络连接）"
    };
  }
  common_vendor.index.__f__("log", "at utils/network.js:120", "=== 网络诊断完成 ===");
  common_vendor.index.__f__("log", "at utils/network.js:121", "诊断结果:", results);
  return results;
};
const showNetworkDiagnosis = async () => {
  common_vendor.index.showLoading({ title: "正在检测网络...", mask: true });
  const diagnosis = await runNetworkDiagnosis();
  common_vendor.index.hideLoading();
  let content = `
基础URL: ${diagnosis.baseUrl}
网络状态: ${diagnosis.network ? diagnosis.network.networkType : "未知"}


`;
  if (diagnosis.server) {
    content += `服务器状态: ${diagnosis.server.success ? "✅ 正常" : "❌ 异常"}
`;
    if (!diagnosis.server.success && diagnosis.server.message) {
      content += `错误信息: ${diagnosis.server.message}
`;
    }
    if (diagnosis.server.responseTime) {
      content += `响应时间: ${diagnosis.server.responseTime}ms
`;
    }
  }
  content += `
${diagnosis.summary}`;
  common_vendor.index.showModal({
    title: "网络诊断报告",
    content,
    showCancel: false,
    confirmText: "我知道了",
    success: (res) => {
      if (res.confirm) {
        common_vendor.index.__f__("log", "at utils/network.js:164", "用户已查看诊断结果");
      }
    }
  });
  return diagnosis;
};
exports.showNetworkDiagnosis = showNetworkDiagnosis;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/network.js.map
