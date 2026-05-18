package com.example.controller;

import com.example.common.Result;
import com.example.entity.Admin;
import com.example.entity.AdminDashboardVO;
import com.example.entity.Merchant;
import com.example.mapper.AdminMapper;
import com.example.mapper.MerchantMapper;
import com.example.service.AdminService;
import com.example.service.MerchantService;
import com.example.utils.JwtTokenUtil;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    @Resource
    private AdminService adminService;
    @Resource
    private AdminMapper adminMapper;
    @Resource
    private JwtTokenUtil jwtTokenUtil;
    @Resource
    private MerchantService merchantService;
    @Resource
    private MerchantMapper merchantMapper;

    @PutMapping("/seller/{id}/vip")
    public Result updateSellerVip(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        Integer vipStatus = (Integer) params.get("vipStatus");
        if (vipStatus == null) {
            return Result.error("请指定会员状态");
        }
        Merchant merchant = merchantService.getMerchantById(id);
        if (merchant == null) {
            return Result.error("商家不存在");
        }
        java.math.BigDecimal commissionRate = vipStatus == 1
                ? new java.math.BigDecimal("0.06")
                : new java.math.BigDecimal("0.08");
        java.util.Date vipExpireTime = null;
        if (vipStatus == 1) {
            String vipType = (String) params.get("vipType");
            int days = "YEAR".equals(vipType) ? 365 : 30;
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.add(java.util.Calendar.DAY_OF_MONTH, days);
            vipExpireTime = cal.getTime();
        }
        merchantMapper.updateVip(id, vipStatus, commissionRate, vipExpireTime);
        return Result.success("会员状态更新成功");
    }

    @PostMapping("/add")
    public Result add(@RequestBody Admin admin) {
        adminService.add(admin);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        adminService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Admin admin) {
        adminService.updateById(admin);
        return Result.success();
    }

    @PostMapping("/checkName")
    public Result checkName(@RequestBody Admin admin) {
        String name = admin.getName();
        Integer excludeId = admin.getId();

        if (name == null || name.trim().isEmpty()) {
            return Result.error("名称不能为空");
        }

        Admin existingAdmin = adminMapper.selectByName(name.trim());

        if (existingAdmin == null) {
            return Result.success(true);
        }

        if (excludeId != null && existingAdmin.getId().equals(excludeId)) {
            return Result.success(true);
        }

        return Result.success(false);
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Admin admin = adminService.selectById(id);
        return Result.success(admin);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Admin admin) {
        List<Admin> list = adminService.selectAll(admin);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Admin admin,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Admin> page = adminService.selectPage(admin, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/currentAdmin")
    public Result getCurrentAdmin(HttpServletRequest request) {
        try {
            log.debug("=== 调试：获取当前管理员 ===");

            String token = request.getHeader("Authorization");
            log.debug("原始Token头: {}", token);

            String username = null;
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                log.debug("提取的Token: {}", token.length() > 10 ? token.substring(0, 10) + "..." : token);

                try {
                    username = jwtTokenUtil.getUsernameFromToken(token);
                    log.debug("✅ 从Token解析的管理员用户名: {}", username);
                } catch (Exception e) {
                    log.warn("❌ Token解析异常: {}", e.getMessage());
                }
            }

            if (username == null) {
                log.warn("❌ 无法获取管理员用户名");
                return Result.error("管理员未登录");
            }

            Admin admin = adminMapper.selectByUsername(username);
            if (admin == null) {
                log.warn("❌ 数据库中没有找到管理员: {}", username);
                return Result.error("管理员不存在");
            }

            log.debug("✅ 成功获取管理员: {}", admin.getName());
            return Result.success(admin);

        } catch (Exception e) {
            log.error("获取管理员信息异常: {}", e.getMessage(), e);
            return Result.error("系统异常: " + e.getMessage());
        }
    }

    @GetMapping("/dashboard")
    public Result dashboard() {
        AdminDashboardVO overview = adminService.getDashboardOverview();
        return Result.success(overview);
    }

    @GetMapping("/merchant/list")
    public Result getMerchantList(@RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize, @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        List<Merchant> merchants = merchantService.list(pageNum, pageSize, keyword, status);
        Map<String, Integer> stats = merchantService.getStats();
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("records", merchants);
        data.put("stats", stats);
        data.put("page", pageNum);
        data.put("pageSize", pageSize);
        return Result.success(data);
    }

    @GetMapping("/merchant/stats")
    public Result getMerchantStats() {
        Map<String, Integer> stats = merchantService.getStats();
        return Result.success(stats);
    }

    @GetMapping("/merchant/pending")
    public Result getPendingMerchants() {
        List<Merchant> merchants = merchantService.getPendingMerchants();
        return Result.success(merchants);
    }

    @PutMapping("/merchant/status/{id}")
    public Result updateMerchantStatus(@PathVariable Integer id, @RequestBody Map<String, String> params) {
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

    @GetMapping("/merchant/{id}")
    public Result getMerchantById(@PathVariable Integer id) {
        Merchant merchant = merchantService.getMerchantById(id);
        if (merchant != null) {
            return Result.success(merchant);
        } else {
            return Result.error("商家不存在");
        }
    }

    @PostMapping("/changePassword")
    public Result changePassword(@RequestBody Map<String, Object> params, @RequestAttribute("userId") Integer userId) {
        String oldPassword = (String) params.get("oldPassword");
        String newPassword = (String) params.get("newPassword");

        boolean result = adminService.changePassword(userId, oldPassword, newPassword);
        if (result) {
            return Result.success("密码修改成功");
        } else {
            return Result.error("密码修改失败，旧密码不正确");
        }
    }
}