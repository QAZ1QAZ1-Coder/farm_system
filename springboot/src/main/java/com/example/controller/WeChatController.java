package com.example.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.example.common.Result;
import com.example.config.WeChatConfig;
import com.example.entity.Account;
import com.example.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class WeChatController {

    private static final Logger log = LoggerFactory.getLogger(WeChatController.class);

    @Resource
    private WeChatConfig weChatConfig;

    @Resource
    private UserService userService;

    private final RestTemplate restTemplate;

    public WeChatController() {
        // Configure RestTemplate with appropriate timeouts
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); // 5 seconds connect timeout
        factory.setReadTimeout(10000); // 10 seconds read timeout
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * 微信服务器验证
     */
    @GetMapping("/wechat")
    public String wechatVerify(@RequestParam String signature, @RequestParam String timestamp,
            @RequestParam String nonce, @RequestParam String echostr) {
        try {
            String token = weChatConfig.getToken();
            String[] arr = new String[] { token, timestamp, nonce };
            Arrays.sort(arr);
            StringBuilder content = new StringBuilder();
            for (String s : arr) {
                content.append(s);
            }
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(content.toString().getBytes());
            StringBuilder hexStr = new StringBuilder();
            for (byte b : digest) {
                String hex = Integer.toHexString(b & 0xFF);
                if (hex.length() == 1) {
                    hexStr.append("0");
                }
                hexStr.append(hex);
            }
            String sha1 = hexStr.toString();
            if (sha1.equals(signature)) {
                return echostr;
            }
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "error";
    }

    /**
     * 获取微信授权URL
     */
    @GetMapping("/wechat/authorize")
    public Result getWechatAuthorizeUrl() {
        try {
            String appId = weChatConfig.getAppId();
            String redirectUri = URLEncoder.encode(weChatConfig.getRedirectUri(), "UTF-8");

            String url = String.format(
                    "https://open.weixin.qq.com/connect/oauth2/authorize?appid=%s&redirect_uri=%s&response_type=code&scope=snsapi_userinfo&state=STATE#wechat_redirect",
                    appId, redirectUri);

            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取微信授权URL失败: " + e.getMessage());
        }
    }

    /**
     * 微信小程序登录 - 通过code换取openid
     * 小程序端调用 wx.login() 获取 code，然后调用此接口
     */
    @PostMapping("/wechat/login")
    public Result wechatMiniLogin(@RequestBody Map<String, String> request) {
        try {
            String code = request.get("code");
            log.debug("===== 微信小程序登录请求 ===== 接收到的code: {}", code);
            if (code == null || code.trim().isEmpty()) {
                log.warn("错误: code不能为空");
                return Result.error("code不能为空");
            }

            // 模拟微信登录，因为用户使用的是微信测试号，不是正式的小程序
            // 微信测试号的appId和appSecret不能用于小程序的登录验证
            log.debug("使用模拟登录模式");

            // 生成模拟的openid和sessionKey
            String openid = "mock_openid_" + System.currentTimeMillis();
            String sessionKey = "mock_session_key_" + System.currentTimeMillis();
            log.debug("模拟生成的openid: {}, sessionKey: {}", openid, sessionKey);

            // 检查用户是否已存在
            log.debug("开始处理用户登录/注册");
            Account account = userService.wechatLogin(openid, null, null);
            log.debug("用户处理完成，用户ID: {}", account.getId());

            // 返回结果包含openid、session_key和token
            Map<String, Object> result = new HashMap<>();
            result.put("openid", openid);
            result.put("sessionKey", sessionKey);
            result.put("account", account);
            result.put("token", account.getToken());
            log.debug("登录成功，返回token: {}", account.getToken());

            return Result.success(result);
        } catch (Exception e) {
            log.error("错误: 微信登录失败: {}", e.getMessage(), e);
            return Result.error("微信登录失败: " + e.getMessage());
        }
    }

    /**
     * 微信回调处理
     */
    @GetMapping("/wechat/callback")
    public void wechatCallback(@RequestParam String code, HttpServletResponse response) {
        try {
            String appId = weChatConfig.getAppId();
            String appSecret = weChatConfig.getAppSecret();

            String tokenUrl = String.format(
                    "https://api.weixin.qq.com/sns/oauth2/access_token?appid=%s&secret=%s&code=%s&grant_type=authorization_code",
                    appId, appSecret, code);

            String tokenResponse = restTemplate.getForObject(tokenUrl, String.class);
            log.debug("获取access_token响应: {}", tokenResponse);
            JSONObject tokenJson = JSON.parseObject(tokenResponse);

            if (tokenJson.containsKey("errcode")) {
                String errmsg = tokenJson.getString("errmsg");
                int errcode = tokenJson.getInteger("errcode");
                log.warn("获取access_token失败: errcode={}, errmsg={}", errcode, errmsg);
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().write(getErrorHtml("获取access_token失败: " + errmsg));
                return;
            }

            String accessToken = tokenJson.getString("access_token");
            String openid = tokenJson.getString("openid");

            String userInfoUrl = String.format(
                    "https://api.weixin.qq.com/sns/userinfo?access_token=%s&openid=%s&lang=zh_CN",
                    accessToken, openid);

            // 使用UTF-8编码获取用户信息
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    userInfoUrl,
                    HttpMethod.GET,
                    null,
                    String.class);
            String userResponse = responseEntity.getBody();

            // 确保使用UTF-8解析
            JSONObject userJson = JSON.parseObject(userResponse);

            if (userJson.containsKey("errcode")) {
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().write(getErrorHtml("获取用户信息失败"));
                return;
            }

            // 获取用户信息并确保编码正确
            String nickname = userJson.getString("nickname");
            String avatar = userJson.getString("headimgurl");

            // 修复可能的编码问题
            if (nickname != null) {
                try {
                    nickname = new String(nickname.getBytes("ISO-8859-1"), "UTF-8");
                } catch (Exception e) {
                    // 忽略编码转换错误
                }
            }

            Account account = userService.wechatLogin(openid, nickname, avatar);

            // 清理用户数据中的特殊字符
            if (account.getAvatar() != null) {
                account.setAvatar(account.getAvatar().replaceAll("[`'\"]", ""));
            }
            if (account.getName() != null) {
                account.setName(account.getName().replaceAll("[`'\"]", ""));
            }

            String accountJson = JSON.toJSONString(account);
            String encodedAccount = java.net.URLEncoder.encode(accountJson, "UTF-8");
            String redirectUrl = "http://localhost:3001/login?wechat=" + encodedAccount;
            response.sendRedirect(redirectUrl);

        } catch (Exception e) {
            try {
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().write(getErrorHtml("微信登录失败: " + e.getMessage()));
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    private String getSuccessHtml(String accountJson, String nickname) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset=\"UTF-8\">" +
                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no\">"
                +
                "<title>登录成功</title>" +
                "<style>" +
                "body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; display: flex; justify-content: center; align-items: center; min-height: 100vh; margin: 0; background: linear-gradient(135deg, #07c160, #10b981); }"
                +
                ".container { text-align: center; background: white; padding: 40px; border-radius: 20px; box-shadow: 0 10px 40px rgba(0,0,0,0.2); max-width: 90%; width: 320px; }"
                +
                ".icon { width: 80px; height: 80px; margin-bottom: 20px; }" +
                "h1 { color: #07c160; margin: 0 0 10px 0; font-size: 24px; }" +
                "p { color: #666; margin: 0 0 30px 0; font-size: 14px; }" +
                ".btn { display: block; width: 100%; padding: 14px; background: #07c160; color: white; border: none; border-radius: 10px; font-size: 16px; font-weight: 600; cursor: pointer; text-decoration: none; }"
                +
                ".btn:active { background: #06ad56; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class=\"container\">" +
                "<svg class=\"icon\" viewBox=\"0 0 24 24\" fill=\"#07c160\">" +
                "<path d=\"M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z\"/>"
                +
                "</svg>" +
                "<h1>登录成功</h1>" +
                "<p>欢迎 " + nickname + "，即将跳转回登录页面...</p>" +
                "<a href=\"javascript:void(0)\" class=\"btn\" id=\"backBtn\">返回登录页面</a>" +
                "</div>" +
                "<script>" +
                "localStorage.setItem('system-user', JSON.stringify(" + accountJson + "));" +
                "setTimeout(function() { window.location.href = '/login?wechat=' + encodeURIComponent(JSON.stringify("
                + accountJson + ")); }, 1500);" +
                "document.getElementById('backBtn').addEventListener('click', function(e) { e.preventDefault(); window.location.href = '/login?wechat=' + encodeURIComponent(JSON.stringify("
                + accountJson + ")); });"
                +
                "</script>" +
                "</body>" +
                "</html>";
    }

    private String getErrorHtml(String message) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset=\"UTF-8\">" +
                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no\">"
                +
                "<title>登录失败</title>" +
                "<style>" +
                "body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; display: flex; justify-content: center; align-items: center; min-height: 100vh; margin: 0; background: linear-gradient(135deg, #ef4444, #dc2626); }"
                +
                ".container { text-align: center; background: white; padding: 40px; border-radius: 20px; box-shadow: 0 10px 40px rgba(0,0,0,0.2); max-width: 90%; width: 320px; }"
                +
                ".icon { width: 80px; height: 80px; margin-bottom: 20px; }" +
                "h1 { color: #ef4444; margin: 0 0 10px 0; font-size: 24px; }" +
                "p { color: #666; margin: 0 0 30px 0; font-size: 14px; }" +
                ".btn { display: block; width: 100%; padding: 14px; background: #ef4444; color: white; border: none; border-radius: 10px; font-size: 16px; font-weight: 600; cursor: pointer; text-decoration: none; }"
                +
                ".btn:active { background: #dc2626; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class=\"container\">" +
                "<svg class=\"icon\" viewBox=\"0 0 24 24\" fill=\"#ef4444\">" +
                "<path d=\"M12 2C6.47 2 2 6.47 2 12s4.47 10 10 10 10-4.47 10-10S17.53 2 12 2zm5 13.59L15.59 17 12 13.41 8.41 17 7 15.59 10.59 12 7 8.41 8.41 7 12 10.59 15.59 7 17 8.41 13.41 12 17 15.59z\"/>"
                +
                "</svg>" +
                "<h1>登录失败</h1>" +
                "<p>" + message + "</p>" +
                "<a href=\"\" class=\"btn\" id=\"backBtn\">返回小程序</a>" +
                "</div>" +
                "<script>" +
                "document.getElementById('backBtn').addEventListener('click', function(e) { e.preventDefault(); window.location.href = 'uni-app://localhost/login?success=false'; });"
                +
                "</script>" +
                "</body>" +
                "</html>";
    }

    /**
     * 模拟微信登录（适用于测试号无网页授权权限的情况）
     */
    @GetMapping("/wechat/mock")
    public Result mockWechatLogin() {
        try {
            // 生成模拟的openid
            String openid = "mock_openid_" + System.currentTimeMillis();

            // 模拟用户信息
            String nickname = "微信用户" + (int) (Math.random() * 1000);
            String avatar = "https://wx.qlogo.cn/mmopen/vi_32/Q0j4TwGTf7T1iZXZib8dP0CwUiUbkib10icNkG4xibW9IcZ8eAQ0j4TwGTf7T1iZXZib8dP0CwUiUbkib10icNkG4xibW9IcZ8eAQ==";

            // 调用登录服务
            Account account = userService.wechatLogin(openid, nickname, avatar);

            return Result.success(account);
        } catch (Exception e) {
            return Result.error("模拟微信登录失败: " + e.getMessage());
        }
    }
}
