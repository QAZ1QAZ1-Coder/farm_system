package com.example.config;

import com.example.interceptor.JwtInterceptor;
import com.example.interceptor.RoleInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

        @Resource
        private JwtInterceptor jwtInterceptor;

        @Resource
        private RoleInterceptor roleInterceptor;

        private static final List<String> EXCLUDE_PATHS = Arrays.asList(
                        "/login",
                        "/register",
                        "/",
                        "/error",
                        "/home/data",
                        "/categories",

                        // 开发接口 - 不需要登录
                        "/dev/**",

                        "/goods/list",
                        "/goods/selectById/**",
                        "/goods/selectByMerchantId/**",
                        "/goods/byMerchant/**",
                        "/goods/selectAll",
                        "/goods/selectPage",
                        "/user/currentUser",
                        "/user/selectById/**",
                        "/user/selectAll",
                        "/user/selectPage",
                        "/user/checkUsername/**",
                        "/user/checkPhone/**",
                        "/user/login",
                        "/user/login/wechat",
                        "/user/login/phone",
                        "/user/wechat/authorize",
                        "/user/wechat/callback",
                        "/user/wechat/mock",
                        "/user/reset/password",

                        "/category/**",
                        "/notice/selectAll",
                        "/notice/selectPage",
                        "/notice/selectById/**",
                        "/notice/incrementViews/**",
                        "/files/**",
                        "/files/preview/**",
                        "/files/download/**",

                        "/merchant/login",
                        "/merchant/register",
                        "/merchant/checkShopName",
                        "/merchant/checkPhone",
                        "/merchant/checkEmail",
                        "/merchant/info/*",
                        "/merchant/categories/*",

                        "/location/**",

                        "/appeal/submit",
                        "/appeal/test-email",

                        "/verification/**");

        @Override
        public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(jwtInterceptor)
                                .addPathPatterns("/**")
                                .excludePathPatterns(EXCLUDE_PATHS);

                registry.addInterceptor(roleInterceptor)
                                .addPathPatterns("/admin/**")
                                .addPathPatterns("/seller/vip/**")
                                .addPathPatterns("/merchant/financial/**")
                                .addPathPatterns("/merchant/orders/**")
                                .addPathPatterns("/merchant/dashboard")
                                .addPathPatterns("/merchant/password")
                                .addPathPatterns("/merchant/info")
                                .addPathPatterns("/appeal/admin/**")
                                .addPathPatterns("/goods/add")
                                .addPathPatterns("/goods/update/**")
                                .addPathPatterns("/goods/delete/**")
                                .addPathPatterns("/goods/updateStatus/**");
        }
}
