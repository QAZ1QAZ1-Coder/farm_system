package com.example.interceptor;

import com.alibaba.fastjson2.JSON;
import com.example.common.Result;
import com.example.entity.Merchant;
import com.example.service.MerchantService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Resource
    private MerchantService merchantService;

    private void setCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, token");
        response.setHeader("Access-Control-Max-Age", "3600");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String role = (String) request.getAttribute("role");
        String uri = request.getRequestURI();

        if (uri.startsWith("/seller/vip")) {
            if (!isMerchant(role)) {
                setCorsHeaders(response);
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(JSON.toJSONString(Result.error("仅商家可访问该接口")));
                return false;
            }
            // 商家被封禁后禁止访问VIP功能
            if (isMerchantDisabled(request)) {
                setCorsHeaders(response);
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(JSON.toJSONString(Result.error("403", "您的账号已被禁用，无法进行此操作")));
                return false;
            }
            return true;
        }

        if (uri.startsWith("/merchant/financial") ||
                uri.startsWith("/merchant/orders") ||
                uri.startsWith("/merchant/dashboard") ||
                uri.startsWith("/merchant/info") ||
                uri.startsWith("/merchant/password")) {
            if (!isMerchant(role)) {
                setCorsHeaders(response);
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(JSON.toJSONString(Result.error("仅商家可访问该接口")));
                return false;
            }
            // 商家被封禁后，仅允许修改密码和查看基本信息
            if (isMerchantDisabled(request)) {
                boolean isPasswordChange = uri.startsWith("/merchant/password");
                boolean isInfoGet = uri.startsWith("/merchant/info") && "GET".equalsIgnoreCase(request.getMethod());
                if (!isPasswordChange && !isInfoGet) {
                    setCorsHeaders(response);
                    response.setStatus(403);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(JSON.toJSONString(Result.error("403", "您的账号已被禁用，无法进行此操作")));
                    return false;
                }
            }
            return true;
        }

        if (uri.startsWith("/admin/")) {
            if (!isAdmin(role)) {
                setCorsHeaders(response);
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(JSON.toJSONString(Result.error("仅管理员可访问该接口")));
                return false;
            }
            return true;
        }

        if (uri.startsWith("/appeal/admin/")) {
            if (!isAdmin(role)) {
                setCorsHeaders(response);
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(JSON.toJSONString(Result.error("仅管理员可访问该接口")));
                return false;
            }
            return true;
        }

        // 商家商品管理接口 - 封禁后禁止操作
        if (uri.startsWith("/goods/add") ||
                uri.startsWith("/api/goods/add") ||
                uri.startsWith("/goods/update") ||
                uri.startsWith("/api/goods/update") ||
                uri.startsWith("/goods/delete") ||
                uri.startsWith("/api/goods/delete") ||
                uri.startsWith("/goods/updateStatus") ||
                uri.startsWith("/api/goods/updateStatus")) {
            // 商家被封禁后禁止操作
            if (isMerchant(role) && isMerchantDisabled(request)) {
                setCorsHeaders(response);
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(JSON.toJSONString(Result.error("仅商家可访问该接口")));
                return false;
            }
            if (isMerchantDisabled(request)) {
                setCorsHeaders(response);
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(JSON.toJSONString(Result.error("403", "您的账号已被禁用，无法进行此操作")));
                return false;
            }
            return true;
        }

        return true;
    }

    private boolean isMerchantDisabled(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        if (userId != null && isMerchant(role)) {
            try {
                Merchant merchant = merchantService.getMerchantById(userId);
                return merchant != null && "DISABLED".equals(merchant.getStatus());
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    private boolean isMerchant(String role) {
        return "MERCHANT".equals(role) || "merchant".equals(role);
    }

    private boolean isAdmin(String role) {
        return "ADMIN".equals(role) || "admin".equals(role);
    }
}
