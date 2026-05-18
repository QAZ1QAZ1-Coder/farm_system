package com.example.controller;

import com.example.common.Result;
import com.example.entity.Goods;
import com.example.entity.Merchant;
import com.example.entity.Orders;
import com.example.entity.Category;
import com.example.service.EmailService;
import com.example.service.GoodsService;
import com.example.service.MerchantService;
import com.example.service.OrdersService;
import com.example.utils.JwtTokenUtil;
import cn.hutool.core.io.FileUtil;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/merchant")
public class MerchantController {

    private static final Logger log = LoggerFactory.getLogger(MerchantController.class);

    @Value("${file.upload.path}")
    private String filePath;

    @Value("${fileBaseUrl}")
    private String fileBaseUrl;

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private OrdersService ordersService;

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private com.example.service.CategoryService categoryService;

    @Autowired
    private com.example.service.MerchantFavoriteService merchantFavoriteService;

    @Autowired
    private com.example.service.CommentService commentService;

    @Autowired
    private com.example.mapper.OrdersMapper ordersMapper;

    @Autowired
    private com.example.mapper.MerchantMapper merchantMapper;

    @Autowired
    private com.example.service.VerificationCodeService verificationCodeService;

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        Merchant loginMerchant = merchantService.login(username, password);
        if (loginMerchant != null) {
            if ("PENDING".equals(loginMerchant.getStatus()) || "pending".equals(loginMerchant.getStatus())) {
                return Result.error("您的申请正在审核中，请耐心等待");
            }
            if ("REJECTED".equals(loginMerchant.getStatus()) || "rejected".equals(loginMerchant.getStatus())) {
                return Result.error("您的申请已被拒绝，原因：" + loginMerchant.getRejectReason());
            }
            if ("DISABLED".equals(loginMerchant.getStatus()) || "disabled".equals(loginMerchant.getStatus())) {
                return Result.error("您的账号已被禁用，原因：" + loginMerchant.getDisableReason() + "。如有疑问请联系管理员");
            }
            if (loginMerchant.getVipStatus() != null && loginMerchant.getVipStatus() == 1
                    && loginMerchant.getVipExpireTime() != null
                    && loginMerchant.getVipExpireTime().before(new java.util.Date())) {
                merchantMapper.updateVip(loginMerchant.getId(), 0, new java.math.BigDecimal("0.08"), null);
                loginMerchant.setVipStatus(0);
                loginMerchant.setCommissionRate(new java.math.BigDecimal("0.08"));
            }
            String token = jwtTokenUtil.generateToken(loginMerchant.getId(), loginMerchant.getPhone(), "MERCHANT");
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("id", loginMerchant.getId());
            resultData.put("phone", loginMerchant.getPhone());
            resultData.put("shopName", loginMerchant.getShopName());
            resultData.put("logo", loginMerchant.getLogo());
            resultData.put("role", "MERCHANT");
            resultData.put("token", token);
            resultData.put("vipStatus", loginMerchant.getVipStatus());
            resultData.put("vipExpireTime", loginMerchant.getVipExpireTime());
            resultData.put("commissionRate", loginMerchant.getCommissionRate());
            return Result.success(resultData);
        } else {
            return Result.error("账号或密码错误");
        }
    }

    @PostMapping("/register")
    public Result register(
            @RequestParam("phone") String phone,
            @RequestParam("password") String password,
            @RequestParam("shopName") String shopName,
            @RequestParam("username") String username,
            @RequestParam("idCard") String idCard,
            @RequestParam("email") String email,
            @RequestParam("verificationCode") String verificationCode,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("license") MultipartFile license,
            @RequestParam(value = "logo", required = false) MultipartFile logo) {

        if (verificationCode == null || verificationCode.trim().isEmpty()) {
            return Result.error("验证码不能为空");
        }

        if (!verificationCodeService.verifyCode(phone, verificationCode)) {
            return Result.error("验证码错误或已过期");
        }

        Merchant merchant = new Merchant();
        merchant.setPhone(phone);
        merchant.setPassword(password);
        merchant.setShopName(shopName);
        merchant.setUsername(username);
        merchant.setIdCard(idCard);
        merchant.setEmail(email);
        merchant.setDescription(description);

        if (license != null && !license.isEmpty()) {
            try {
                String licenseFileName = System.currentTimeMillis() + "-license-" + license.getOriginalFilename();
                String licenseRealFilePath = filePath + licenseFileName;
                if (!FileUtil.isDirectory(filePath)) {
                    FileUtil.mkdir(filePath);
                }
                FileUtil.writeBytes(license.getBytes(), licenseRealFilePath);
                String licenseUrl = fileBaseUrl + "/files/preview/" + licenseFileName;
                merchant.setLicense(licenseUrl);
            } catch (IOException e) {
                log.error("营业执照上传错误: {}", e.getMessage(), e);
                return Result.error("营业执照上传失败");
            }
        }

        if (logo != null && !logo.isEmpty()) {
            try {
                String logoFileName = System.currentTimeMillis() + "-logo-" + logo.getOriginalFilename();
                String logoRealFilePath = filePath + logoFileName;
                if (!FileUtil.isDirectory(filePath)) {
                    FileUtil.mkdir(filePath);
                }
                FileUtil.writeBytes(logo.getBytes(), logoRealFilePath);
                String logoUrl = fileBaseUrl + "/files/preview/" + logoFileName;
                merchant.setLogo(logoUrl);
            } catch (IOException e) {
                log.error("Logo上传错误: {}", e.getMessage(), e);
                return Result.error("Logo上传失败");
            }
        }

        boolean result = merchantService.register(merchant);
        if (result) {
            return Result.success("注册成功，您的申请已提交，等待管理员审核");
        } else {
            return Result.error("手机号已存在");
        }
    }

    @GetMapping("/info")
    public Result getInfo(@RequestAttribute("userId") Integer id) {
        Merchant merchant = merchantService.getMerchantById(id);
        if (merchant != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("id", merchant.getId());
            data.put("phone", merchant.getPhone());
            data.put("shopName", merchant.getShopName());
            data.put("description", merchant.getDescription());
            data.put("logo", merchant.getLogo());
            data.put("status", merchant.getStatus());
            data.put("rejectReason", merchant.getRejectReason());
            data.put("username", merchant.getUsername());
            data.put("idCard", merchant.getIdCard());
            data.put("email", merchant.getEmail());
            data.put("createTime", merchant.getCreateTime());

            data.put("vipStatus", merchant.getVipStatus());
            data.put("vipExpireTime", merchant.getVipExpireTime());
            data.put("commissionRate", merchant.getCommissionRate());
            data.put("level", merchant.getLevel());
            data.put("isOpen", "NORMAL".equals(merchant.getStatus()) || "APPROVED".equals(merchant.getStatus()));

            // 统计粉丝数
            int fansCount = merchantFavoriteService.countByMerchantId(id);
            data.put("fansCount", fansCount);

            // 计算综合评分（基于该商家所有商品的评价平均分）
            Double avgRating = commentService.getAvgRatingByMerchantId(id);
            data.put("rating", avgRating != null ? Math.round(avgRating * 10) / 10.0 : 4.5);

            // 统计总销量
            int totalSales = goodsService.getTotalSalesByMerchantId(id);
            data.put("totalSales", totalSales);

            return Result.success(data);
        } else {
            return Result.error("商家不存在");
        }
    }

    @PutMapping("/password")
    public Result updatePassword(@RequestAttribute("userId") Integer id, @RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        boolean result = merchantService.updatePassword(id, oldPassword, newPassword);
        if (result) {
            return Result.success("密码更新成功");
        } else {
            return Result.error("旧密码错误");
        }
    }

    @PutMapping("/info")
    public Result updateInfo(@RequestAttribute("userId") Integer id, @RequestBody Merchant merchant) {
        merchant.setId(id);
        boolean result = merchantService.updateInfo(merchant);
        if (result) {
            return Result.success("信息更新成功");
        } else {
            return Result.error("信息更新失败");
        }
    }

    @GetMapping("/dashboard")
    public Result getDashboard(@RequestAttribute("userId") Integer id) {
        Map<String, Object> dashboardData = new HashMap<>();

        java.time.LocalDate today = java.time.LocalDate.now();
        String todayStart = today.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String tomorrowStart = today.plusDays(1).atStartOfDay()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        Map<String, Object> orderStats = ordersService.getMerchantOrderStatistics(id);
        int lowStockCount = goodsService.countLowStockByMerchant(id);
        int productCount = goodsService.countByMerchantId(id);

        int unshipped = 0;
        int unpaid = 0;
        int unreceived = 0;
        int completed = 0;
        int refund = 0;

        if (orderStats != null) {
            unshipped = convertToInt(orderStats.get("unshipped"));
            unpaid = convertToInt(orderStats.get("unpaid"));
            unreceived = convertToInt(orderStats.get("unreceived"));
            completed = convertToInt(orderStats.get("unevaluated"));
            refund = convertToInt(orderStats.get("refund"));
        }

        BigDecimal todaySales = BigDecimal.ZERO;
        try {
            BigDecimal income = ordersMapper.sumSellerIncomeBetween(id, todayStart, tomorrowStart);
            todaySales = income != null ? income : BigDecimal.ZERO;
        } catch (Exception e) {
            /* ignore */ }

        int todayOrderCount = 0;
        try {
            todayOrderCount = ordersMapper.countMerchantOrdersBetween(id, todayStart, tomorrowStart);
        } catch (Exception e) {
            /* ignore */ }

        dashboardData.put("todayOrderCount", todayOrderCount);
        dashboardData.put("todaySales", todaySales);
        dashboardData.put("productCount", productCount);
        dashboardData.put("pendingShipmentCount", unshipped);
        dashboardData.put("lowStockCount", lowStockCount);
        dashboardData.put("refundCount", refund);

        BigDecimal yesterdaySales = BigDecimal.ZERO;
        try {
            String yesterdayStart = today.minusDays(1).atStartOfDay()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            BigDecimal yIncome = ordersMapper.sumSellerIncomeBetween(id, yesterdayStart, todayStart);
            yesterdaySales = yIncome != null ? yIncome : BigDecimal.ZERO;
        } catch (Exception e) {
            /* ignore */ }

        double salesGrowthRate = 0;
        if (yesterdaySales.compareTo(BigDecimal.ZERO) > 0) {
            salesGrowthRate = todaySales.subtract(yesterdaySales)
                    .divide(yesterdaySales, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")).doubleValue();
        }
        dashboardData.put("salesGrowthRate", salesGrowthRate);

        List<Map<String, Object>> salesTrend = new ArrayList<>();
        try {
            for (int i = 6; i >= 0; i--) {
                java.time.LocalDate date = today.minusDays(i);
                String dayStart = date.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                String dayEnd = date.plusDays(1).atStartOfDay()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                BigDecimal daySales = ordersMapper.sumSellerIncomeBetween(id, dayStart, dayEnd);
                Map<String, Object> item = new HashMap<>();
                item.put("label", date.format(DateTimeFormatter.ofPattern("MM/dd")));
                item.put("value", daySales != null ? daySales : BigDecimal.ZERO);
                salesTrend.add(item);
            }
        } catch (Exception e) {
            /* ignore */ }
        dashboardData.put("salesTrend", salesTrend);

        List<Map<String, Object>> topProducts = new ArrayList<>();
        try {
            topProducts = ordersMapper.selectTopProductsByMerchantId(id, 5);
        } catch (Exception e) {
            /* ignore */ }
        dashboardData.put("topProducts", topProducts);

        Map<String, Object> orderStatusStats = new HashMap<>();
        orderStatusStats.put("待支付", unpaid);
        orderStatusStats.put("待发货", unshipped);
        orderStatusStats.put("已发货", unreceived);
        orderStatusStats.put("已完成", completed);
        orderStatusStats.put("已退款", refund);
        dashboardData.put("orderStatusStats", orderStatusStats);

        Merchant merchant = merchantMapper.findById(id);
        if (merchant != null) {
            dashboardData.put("vipStatus", merchant.getVipStatus());
            dashboardData.put("vipExpireTime", merchant.getVipExpireTime());
            dashboardData.put("commissionRate", merchant.getCommissionRate());
        }

        List<Map<String, Object>> recentActivities = new ArrayList<>();
        try {
            List<Orders> recentOrders = ordersMapper.selectRecentOrdersByMerchantId(id);
            for (Orders order : recentOrders) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("id", order.getId());
                String status = order.getStatus();
                String title;
                String description;
                String type = "info";
                String icon = "receipt_long";

                if ("待支付".equals(status)) {
                    title = "新订单待支付";
                    description = (order.getGoodsName() != null ? order.getGoodsName() : "商品") + " × " + order.getNum();
                    type = "warning";
                    icon = "pending";
                } else if ("待发货".equals(status)) {
                    title = "订单待发货";
                    description = (order.getGoodsName() != null ? order.getGoodsName() : "商品") + " × " + order.getNum();
                    type = "warning";
                    icon = "inventory_2";
                } else if ("已发货".equals(status)) {
                    title = "订单已发货";
                    description = (order.getGoodsName() != null ? order.getGoodsName() : "商品");
                    type = "success";
                    icon = "local_shipping";
                } else if ("已完成".equals(status)) {
                    title = "订单已完成";
                    description = (order.getGoodsName() != null ? order.getGoodsName() : "商品") + " - ¥"
                            + (order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO);
                    type = "success";
                    icon = "check_circle";
                } else if ("已退款".equals(status)) {
                    title = "订单已退款";
                    description = (order.getGoodsName() != null ? order.getGoodsName() : "商品");
                    type = "info";
                    icon = "assignment_return";
                } else {
                    title = "订单 " + (order.getOrderNo() != null ? order.getOrderNo() : order.getId());
                    description = status + " - " + (order.getGoodsName() != null ? order.getGoodsName() : "商品");
                }

                activity.put("title", title);
                activity.put("description", description);
                activity.put("time", order.getTime() != null ? formatTimeAgo(order.getTime().toString()) : "");
                activity.put("type", type);
                activity.put("icon", icon);
                recentActivities.add(activity);
            }
        } catch (Exception e) {
            /* ignore */ }
        dashboardData.put("recentActivities", recentActivities);

        return Result.success(dashboardData);
    }

    private String formatTimeAgo(String timeStr) {
        try {
            String normalized = timeStr.replace("/", "-");
            if (normalized.length() > 19) {
                normalized = normalized.substring(0, 19);
            }
            LocalDateTime orderTime = LocalDateTime.parse(normalized,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            LocalDateTime now = LocalDateTime.now();
            long minutes = java.time.Duration.between(orderTime, now).toMinutes();
            if (minutes < 1)
                return "刚刚";
            if (minutes < 60)
                return minutes + " 分钟前";
            long hours = minutes / 60;
            if (hours < 24)
                return hours + " 小时前";
            long days = hours / 24;
            if (days < 30)
                return days + " 天前";
            return orderTime.format(DateTimeFormatter.ofPattern("MM-dd"));
        } catch (Exception e) {
            return timeStr;
        }
    }

    private int convertToInt(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @PostMapping("/login/phone")
    public Result phoneLogin(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");

        if (code == null || code.trim().isEmpty()) {
            return Result.error("验证码不能为空");
        }

        if (!verificationCodeService.verifyCode(phone, code)) {
            return Result.error("验证码错误或已过期");
        }

        Merchant merchant = merchantService.getMerchantByPhone(phone);
        if (merchant != null) {
            if ("PENDING".equals(merchant.getStatus()) || "pending".equals(merchant.getStatus())) {
                return Result.error("您的申请正在审核中，请耐心等待");
            }
            if ("REJECTED".equals(merchant.getStatus()) || "rejected".equals(merchant.getStatus())) {
                return Result.error("您的申请已被拒绝，原因：" + merchant.getRejectReason());
            }
            if ("DISABLED".equals(merchant.getStatus()) || "disabled".equals(merchant.getStatus())) {
                return Result.error("您的账号已被禁用，原因：" + merchant.getDisableReason() + "。如有疑问请联系管理员");
            }
            String token = jwtTokenUtil.generateToken(merchant.getId(), merchant.getPhone(), "MERCHANT");
            Map<String, Object> data = new HashMap<>();
            data.put("id", merchant.getId());
            data.put("phone", merchant.getPhone());
            data.put("shopName", merchant.getShopName());
            data.put("logo", merchant.getLogo());
            data.put("role", "MERCHANT");
            data.put("token", token);
            return Result.success(data);
        } else {
            return Result.error("商家不存在");
        }
    }

    @GetMapping("/wechat/authorize")
    public Result wechatAuthorize() {
        Map<String, Object> data = new HashMap<>();
        data.put("url",
                "https://open.weixin.qq.com/connect/oauth2/authorize?appid=YOUR_APPID&redirect_uri=YOUR_REDIRECT_URI&response_type=code&scope=snsapi_userinfo&state=STATE#wechat_redirect");
        return Result.success(data);
    }

    @PostMapping("/reset/password")
    public Result resetPassword(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");
        String newPassword = params.get("newPassword");

        if (code == null || code.trim().isEmpty()) {
            return Result.error("验证码不能为空");
        }

        if (!verificationCodeService.verifyCode(phone, code)) {
            return Result.error("验证码错误或已过期");
        }

        boolean result = merchantService.resetPassword(phone, newPassword);
        if (result) {
            return Result.success("密码重置成功");
        } else {
            return Result.error("商家不存在");
        }
    }

    // 管理员API

    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword, @RequestParam(required = false) String status) {
        List<Merchant> merchants = merchantService.list(page, pageSize, keyword, status);
        Map<String, Integer> stats = merchantService.getStats();
        Map<String, Object> data = new HashMap<>();
        data.put("records", merchants);
        data.put("stats", stats);
        data.put("page", page);
        data.put("pageSize", pageSize);
        return Result.success(data);
    }

    @GetMapping("/stats")
    public Result stats() {
        Map<String, Integer> stats = merchantService.getStats();
        return Result.success(stats);
    }

    @PutMapping("/status/{id}")
    public Result updateStatus(@PathVariable Integer id, @RequestBody Map<String, String> params) {
        String status = params.get("status");
        String rejectReason = params.get("rejectReason");
        String disableReason = params.get("disableReason");

        Merchant merchant = merchantService.getMerchantById(id);
        if (merchant == null) {
            return Result.error("商家不存在");
        }

        boolean result = merchantService.updateMerchantStatusWithNotification(id, status, rejectReason, disableReason);
        if (result) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }

    @GetMapping("/{id}")
    public Result getMerchantById(@PathVariable Integer id) {
        Merchant merchant = merchantService.getMerchantById(id);
        if (merchant != null) {
            return Result.success(merchant);
        } else {
            return Result.error("商家不存在");
        }
    }

    /**
     * 根据商家ID获取商家信息（用于前端旗舰店页面）
     */
    @GetMapping("/info/{merchantId}")
    public Result getMerchantInfoById(@PathVariable Integer merchantId) {
        Merchant merchant = merchantService.getMerchantById(merchantId);
        if (merchant != null) {
            // 封禁店铺返回403
            if ("DISABLED".equals(merchant.getStatus())) {
                return Result.error("403", "该店铺已被平台暂停营业");
            }

            Map<String, Object> data = new HashMap<>();
            data.put("id", merchant.getId());
            data.put("phone", merchant.getPhone());
            data.put("shopName", merchant.getShopName());
            data.put("description", merchant.getDescription());
            data.put("logo", merchant.getLogo());
            data.put("status", merchant.getStatus());
            data.put("rejectReason", merchant.getRejectReason());
            data.put("username", merchant.getUsername());
            data.put("idCard", merchant.getIdCard());
            data.put("email", merchant.getEmail());

            // 统计粉丝数
            int fansCount = merchantFavoriteService.countByMerchantId(merchantId);
            data.put("fansCount", fansCount);

            // 计算综合评分（基于该商家所有商品的评价平均分）
            Double avgRating = commentService.getAvgRatingByMerchantId(merchantId);
            data.put("rating", avgRating != null ? Math.round(avgRating * 10) / 10.0 : 4.5);

            // 统计总销量
            int totalSales = goodsService.getTotalSalesByMerchantId(merchantId);
            data.put("totalSales", totalSales);

            return Result.success(data);
        } else {
            return Result.error("商家不存在");
        }
    }

    /**
     * 获取商家分类列表（公共接口，用于前端旗舰店页面）
     */
    @GetMapping("/categories/{merchantId}")
    public Result getMerchantCategories(@PathVariable Integer merchantId) {
        List<Category> categories = categoryService.selectActiveCategories();
        return Result.success(categories);
    }

    @GetMapping("/checkShopName")
    public Result checkShopName(@RequestParam String shopName) {
        boolean exists = merchantService.checkShopNameExists(shopName);
        Map<String, Boolean> data = new HashMap<>();
        data.put("exists", exists);
        return Result.success(data);
    }

    @GetMapping("/checkPhone")
    public Result checkPhone(@RequestParam String phone) {
        boolean exists = merchantService.checkPhoneExists(phone);
        Map<String, Boolean> data = new HashMap<>();
        data.put("exists", exists);
        return Result.success(data);
    }

    @GetMapping("/checkEmail")
    public Result checkEmail(@RequestParam String email) {
        boolean exists = merchantService.checkEmailExists(email);
        Map<String, Boolean> data = new HashMap<>();
        data.put("exists", exists);
        return Result.success(data);
    }

    /**
     * 获取商家订单列表 - 支持分页、搜索、筛选
     */
    @GetMapping("/orders")
    public Result getOrders(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String paymentMethod) {
        try {
            // 从token中获取商家信息
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String phone = jwtTokenUtil.getUsernameFromToken(token);
            Merchant merchant = merchantService.getMerchantByPhone(phone);

            if (merchant == null) {
                return Result.error("商家不存在");
            }

            Integer merchantId = merchant.getId();

            // 使用数据库级别分页查询
            Orders query = new Orders();
            query.setMerchantId(merchantId);

            // 如果有状态筛选，设置到查询条件中（仅支持精确匹配的状态）
            if (status != null && !status.isEmpty()) {
                if ("退款".equals(status)) {
                    query.setRefundStatus("待审核");
                } else {
                    query.setStatus(status);
                }
            }

            // 使用PageHelper进行数据库分页
            com.github.pagehelper.PageInfo<Orders> pageInfo = ordersService.selectPage(query, page, size);
            List<Orders> pageOrders = pageInfo.getList();
            long total = pageInfo.getTotal();

            // 应用其他筛选条件（关键词、日期范围、支付方式）
            List<Orders> filteredOrders = new ArrayList<>();
            for (Orders order : pageOrders) {
                // 关键词筛选
                boolean keywordMatch = true;
                if (keyword != null && !keyword.isEmpty()) {
                    boolean orderNoMatch = order.getOrderNo() != null && order.getOrderNo().contains(keyword);
                    boolean goodsNameMatch = order.getGoodsName() != null && order.getGoodsName().contains(keyword);
                    keywordMatch = orderNoMatch || goodsNameMatch;
                }

                // 日期范围筛选
                boolean dateMatch = true;
                if ((startDate != null && !startDate.isEmpty()) || (endDate != null && !endDate.isEmpty())) {
                    if (order.getTime() != null) {
                        try {
                            java.time.LocalDate orderDate = order.getTime().toLocalDate();

                            if (startDate != null && !startDate.isEmpty()) {
                                java.time.LocalDate start = java.time.LocalDate.parse(startDate);
                                dateMatch = dateMatch && (orderDate.isAfter(start) || orderDate.equals(start));
                            }
                            if (endDate != null && !endDate.isEmpty()) {
                                java.time.LocalDate end = java.time.LocalDate.parse(endDate);
                                dateMatch = dateMatch && (orderDate.isBefore(end) || orderDate.equals(end));
                            }
                        } catch (Exception e) {
                            dateMatch = false;
                        }
                    } else {
                        dateMatch = false;
                    }
                }

                // 支付方式筛选
                boolean paymentMatch = true;
                if (paymentMethod != null && !paymentMethod.isEmpty()) {
                    String orderPayment = order.getPaymentMethod();
                    paymentMatch = paymentMethod.equals(orderPayment);
                }

                if (keywordMatch && dateMatch && paymentMatch) {
                    filteredOrders.add(order);
                }
            }

            // 格式化订单数据
            List<Map<String, Object>> formattedOrders = new ArrayList<>();
            for (Orders order : filteredOrders) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", order.getId());
                item.put("orderNo", order.getOrderNo());
                item.put("goodsId", order.getGoodsId());
                item.put("goodsName", order.getGoodsName());
                item.put("price", order.getPrice());
                item.put("num", order.getNum());
                item.put("totalAmount", order.getTotalAmount() != null ? order.getTotalAmount()
                        : (order.getTotal() != null ? order.getTotal() : BigDecimal.ZERO));
                item.put("shipFee", order.getShipFee() != null ? order.getShipFee() : BigDecimal.ZERO);
                item.put("platformFee", order.getPlatformFee());
                item.put("sellerIncome", order.getSellerIncome());
                item.put("status", order.getStatus());
                item.put("refundStatus", order.getRefundStatus() != null ? order.getRefundStatus() : "无");
                item.put("createTime", order.getTime());
                item.put("userName", order.getUserName());
                item.put("userPhone", order.getPhone());
                item.put("address", order.getFullAddress());

                // 获取商品图片
                if (order.getGoodsId() != null) {
                    try {
                        com.example.entity.Goods goods = goodsService.selectById(order.getGoodsId());
                        if (goods != null && goods.getImg() != null) {
                            item.put("goodsImg", goods.getImg());
                        }
                    } catch (Exception e) {
                        // 忽略图片获取失败
                    }
                }

                formattedOrders.add(item);
            }

            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("total", total);
            response.put("list", formattedOrders);

            return Result.success(response);
        } catch (Exception e) {
            return Result.error("获取订单失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单状态统计
     */
    @GetMapping("/orders/counts")
    public Result getOrderCounts(@RequestHeader("Authorization") String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String phone = jwtTokenUtil.getUsernameFromToken(token);
            Merchant merchant = merchantService.getMerchantByPhone(phone);

            if (merchant == null) {
                return Result.error("商家不存在");
            }

            Integer merchantId = merchant.getId();
            Orders query = new Orders();
            query.setMerchantId(merchantId);
            List<Orders> allOrders = ordersService.selectAll(query);
            log.debug("订单统计 - 商家ID: {}, 总订单数: {}", merchantId, allOrders.size());

            int pending = 0, shipping = 0, shipped = 0, completed = 0, cancelled = 0, refund = 0, refunded = 0;

            for (Orders order : allOrders) {
                String category = classifyOrder(order);
                switch (category) {
                    case "pending":
                        pending++;
                        break;
                    case "shipping":
                        shipping++;
                        break;
                    case "shipped":
                        shipped++;
                        break;
                    case "completed":
                        completed++;
                        break;
                    case "cancelled":
                        cancelled++;
                        break;
                    case "refund":
                        refund++;
                        break;
                    case "refunded":
                        refunded++;
                        break;
                }
            }

            log.debug("统计结果 - 待付款: {}, 待发货: {}, 已发货: {}, 已完成: {}, 已取消: {}, 退款中: {}, 已退款: {}",
                    pending, shipping, shipped, completed, cancelled, refund, refunded);

            Map<String, Object> counts = new HashMap<>();
            counts.put("total", pending + shipping + shipped + completed + cancelled + refunded);
            counts.put("pending", pending);
            counts.put("shipping", shipping);
            counts.put("shipped", shipped);
            counts.put("completed", completed);
            counts.put("refund", refund);
            counts.put("refunded", refunded);
            counts.put("cancelled", cancelled);

            return Result.success(counts);
        } catch (Exception e) {
            log.error("订单统计异常: {}", e.getMessage(), e);
            return Result.error("获取订单统计失败: " + e.getMessage());
        }
    }

    private String classifyOrder(Orders order) {
        String status = (order.getStatus() != null) ? order.getStatus().trim() : "";
        String refundStatus = (order.getRefundStatus() != null) ? order.getRefundStatus().trim() : "";

        boolean isRefundAgreed = "已同意".equals(refundStatus);

        if ("已退款".equals(status) || isRefundAgreed) {
            return "refunded";
        }
        if (refundStatus != null && !refundStatus.isEmpty()
                && !"无".equals(refundStatus)
                && !"已拒绝".equals(refundStatus)
                && !isRefundAgreed) {
            return "refund";
        }
        if ("待付款".equals(status)) {
            return "pending";
        }
        if ("待发货".equals(status)) {
            return "shipping";
        }
        if ("已发货".equals(status)) {
            return "shipped";
        }
        if ("已取消".equals(status)) {
            return "cancelled";
        }
        if ("已完成".equals(status)) {
            return "completed";
        }
        return "unknown";
    }
}