"use strict";
const common_vendor = require("../common/vendor.js");
const utils_config = require("./config.js");
const getImageUrl = (img, defaultImg = "/static/images/product-default.png") => {
  if (!img || img === "null" || img === "undefined" || img === "") {
    return defaultImg;
  }
  if (img.startsWith("http://") || img.startsWith("https://")) {
    let filePath = img;
    if (img.includes("/api/files/")) {
      filePath = img.substring(img.indexOf("/api/files/"));
      return utils_config.BASE_URL + filePath;
    }
    if (img.includes("/files/")) {
      filePath = img.substring(img.indexOf("/files/"));
      if (!filePath.startsWith("/api/")) {
        filePath = "/api" + filePath;
      }
      return utils_config.BASE_URL + filePath;
    }
    return img;
  }
  if (img.startsWith("/api/files/preview/")) {
    return utils_config.BASE_URL + img;
  }
  if (img.startsWith("/files/preview/")) {
    return utils_config.BASE_URL + "/api" + img;
  }
  if (img.startsWith("/E:\\") || img.startsWith("E:/")) {
    common_vendor.index.__f__("warn", "at utils/image.js:45", "检测到本地绝对路径，请使用相对路径或网络地址:", img);
    return defaultImg;
  }
  const fileName = img.replace(/^\/+/, "");
  common_vendor.index.__f__("log", "at utils/image.js:51", "图片URL:", {
    original: fileName,
    fullUrl: utils_config.BASE_URL + "/api/files/preview/" + fileName
  });
  return utils_config.BASE_URL + "/api/files/preview/" + fileName;
};
const getAvatarUrl = (avatarPath, defaultAvatar = "/static/images/default-avatar.png") => {
  if (!avatarPath || avatarPath === "null" || avatarPath === "undefined" || avatarPath === "") {
    return defaultAvatar;
  }
  if (avatarPath.startsWith("http://") || avatarPath.startsWith("https://")) {
    let filePath = avatarPath;
    if (avatarPath.includes("/api/files/") || avatarPath.includes("/files/")) {
      const pathIndex = Math.max(
        avatarPath.indexOf("/api/files/"),
        avatarPath.indexOf("/files/")
      );
      filePath = avatarPath.substring(pathIndex);
      if (!filePath.startsWith("/api/")) {
        filePath = "/api" + filePath;
      }
      return utils_config.BASE_URL + filePath;
    }
    return avatarPath;
  }
  if (avatarPath.includes("/files/") && !avatarPath.includes("/api/")) {
    return utils_config.BASE_URL + "/api" + avatarPath;
  }
  if (avatarPath.startsWith("/files/avatars/") || avatarPath.startsWith("/files/")) {
    return utils_config.BASE_URL + "/api" + avatarPath;
  }
  const fileName = avatarPath.replace(/^\/+/, "");
  return utils_config.BASE_URL + "/api/files/preview/" + fileName;
};
const getShopLogoUrl = (logoPath) => {
  return getAvatarUrl(logoPath, "/static/images/default-shop.png");
};
const getShopLogo = getShopLogoUrl;
exports.getAvatarUrl = getAvatarUrl;
exports.getImageUrl = getImageUrl;
exports.getShopLogo = getShopLogo;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/image.js.map
