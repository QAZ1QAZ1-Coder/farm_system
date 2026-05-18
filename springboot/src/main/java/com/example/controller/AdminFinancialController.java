package com.example.controller;

import com.example.common.Result;
import com.example.entity.Merchant;
import com.example.entity.MerchantWithdraw;
import com.example.mapper.OrdersMapper;
import com.example.mapper.MerchantMapper;
import com.example.service.MerchantWithdrawService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/admin/financial")
public class AdminFinancialController {

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private MerchantMapper merchantMapper;

    @Resource
    private MerchantWithdrawService merchantWithdrawService;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DecimalFormat DF = new DecimalFormat("#,##0.00");

    @GetMapping("/platform")
    public Result getPlatformFinance() {
        try {
            LocalDate today = LocalDate.now();
            String todayStr = today.format(DATE_FMT);
            String tomorrowStr = today.plusDays(1).format(DATE_FMT);

            LocalDate firstDayOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1);
            String weekStart = firstDayOfWeek.format(DATE_FMT);

            LocalDate firstDayOfMonth = today.withDayOfMonth(1);
            String monthStart = firstDayOfMonth.format(DATE_FMT);

            BigDecimal totalRevenue = ordersMapper.sumPaidOrdersBetween(monthStart, tomorrowStr);
            if (totalRevenue == null)
                totalRevenue = BigDecimal.ZERO;

            BigDecimal totalCommission = merchantMapper.sumPlatformFeeBetween(monthStart, tomorrowStr);
            if (totalCommission == null)
                totalCommission = BigDecimal.ZERO;

            BigDecimal vipIncome = merchantMapper.sumVipIncomeBetween(monthStart, tomorrowStr);
            if (vipIncome == null)
                vipIncome = BigDecimal.ZERO;

            BigDecimal totalProfit = totalCommission.add(vipIncome);

            BigDecimal allTimeRevenue = ordersMapper.sumPaidOrdersBetween("2020-01-01", "2099-12-31");
            if (allTimeRevenue == null)
                allTimeRevenue = BigDecimal.ZERO;

            BigDecimal allTimeCommission = merchantMapper.sumPlatformFeeBetween("2020-01-01", "2099-12-31");
            if (allTimeCommission == null)
                allTimeCommission = BigDecimal.ZERO;

            BigDecimal allTimeVipIncome = merchantMapper.sumVipIncomeBetween("2020-01-01", "2099-12-31");
            if (allTimeVipIncome == null)
                allTimeVipIncome = BigDecimal.ZERO;

            BigDecimal todaySales = ordersMapper.sumPaidOrdersBetween(todayStr, tomorrowStr);
            if (todaySales == null)
                todaySales = BigDecimal.ZERO;
            BigDecimal todayCommission = merchantMapper.sumPlatformFeeBetween(todayStr, tomorrowStr);
            if (todayCommission == null)
                todayCommission = BigDecimal.ZERO;

            BigDecimal weekSales = ordersMapper.sumPaidOrdersBetween(weekStart, tomorrowStr);
            if (weekSales == null)
                weekSales = BigDecimal.ZERO;
            BigDecimal weekCommission = merchantMapper.sumPlatformFeeBetween(weekStart, tomorrowStr);
            if (weekCommission == null)
                weekCommission = BigDecimal.ZERO;

            BigDecimal monthSales = ordersMapper.sumPaidOrdersBetween(monthStart, tomorrowStr);
            if (monthSales == null)
                monthSales = BigDecimal.ZERO;
            BigDecimal monthCommission = merchantMapper.sumPlatformFeeBetween(monthStart, tomorrowStr);
            if (monthCommission == null)
                monthCommission = BigDecimal.ZERO;

            Map<String, Object> data = new HashMap<>();
            data.put("totalRevenue", DF.format(allTimeRevenue));
            data.put("totalCommission", DF.format(allTimeCommission));
            data.put("platformFund", DF.format(allTimeVipIncome));
            data.put("merchantSettlement",
                    DF.format(allTimeRevenue.subtract(allTimeCommission).subtract(allTimeVipIncome)));
            data.put("todayCommission", DF.format(todayCommission));
            data.put("weekCommission", DF.format(weekCommission));
            data.put("monthCommission", DF.format(monthCommission));

            return Result.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取平台财务数据失败: " + e.getMessage());
        }
    }

    @GetMapping("/merchants")
    public Result getMerchantFinancialList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String shopName,
            @RequestParam(required = false) String status) {
        try {
            List<Merchant> merchants = merchantMapper.findAll(9999, 0, null, null);

            List<Map<String, Object>> result = new ArrayList<>();
            for (Merchant m : merchants) {
                Map<String, Object> item = buildMerchantFinancialItem(m);
                result.add(item);
            }

            result.sort((a, b) -> {
                Boolean aVip = (Boolean) a.get("isVip");
                Boolean bVip = (Boolean) b.get("isVip");
                BigDecimal aSales = new BigDecimal(a.get("totalSales").toString().replace(",", ""));
                BigDecimal bSales = new BigDecimal(b.get("totalSales").toString().replace(",", ""));

                if (aVip && !bVip)
                    return -1;
                if (!aVip && bVip)
                    return 1;
                return bSales.compareTo(aSales);
            });

            if (shopName != null && !shopName.isEmpty()) {
                result.removeIf(m -> {
                    String name = (String) m.get("shopName");
                    return name == null || !name.contains(shopName);
                });
            }

            if (status != null && !status.isEmpty()) {
                result.removeIf(m -> !status.equals(m.get("status")));
            }

            int total = result.size();
            int fromIndex = (pageNum - 1) * pageSize;
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<Map<String, Object>> pageList = fromIndex < total ? result.subList(fromIndex, toIndex)
                    : new ArrayList<>();

            Map<String, Object> response = new HashMap<>();
            response.put("list", pageList);
            response.put("total", total);

            return Result.success(response);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取商家财务列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/merchant/{id}")
    public Result getMerchantDetail(@PathVariable Integer id) {
        try {
            Merchant m = merchantMapper.findById(id);
            if (m == null) {
                return Result.error("商家不存在");
            }
            Map<String, Object> item = buildMerchantFinancialItem(m);
            return Result.success(item);
        } catch (Exception e) {
            e.printStackTrace();
            return ErrorResult("获取商家详情失败: " + e.getMessage());
        }
    }

    private Map<String, Object> buildMerchantFinancialItem(Merchant m) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", m.getId());
        item.put("shopName", m.getShopName());
        item.put("name", m.getShopName());
        item.put("logo", m.getLogo());

        boolean isDisabled = "DISABLED".equals(m.getStatus());
        item.put("status", isDisabled ? "disabled" : "active");

        boolean isVip = m.getVipStatus() != null && m.getVipStatus() == 1;
        item.put("isVip", isVip);
        item.put("vipExpireTime", m.getVipExpireTime());

        BigDecimal commissionRate = m.getCommissionRate();
        if (commissionRate == null) {
            commissionRate = isVip ? new BigDecimal("0.06") : new BigDecimal("0.08");
        }
        item.put("commissionRate", commissionRate);

        String startDate = "2020-01-01";
        String endDate = "2099-12-31";

        BigDecimal totalSales = ordersMapper.sumSalesBetween(m.getId(), startDate, endDate);
        if (totalSales == null)
            totalSales = BigDecimal.ZERO;
        item.put("totalSales", DF.format(totalSales));

        Integer orderCount = ordersMapper.countMerchantOrdersBetween(m.getId(), startDate, endDate);
        item.put("orderCount", orderCount != null ? orderCount : 0);

        BigDecimal platformFee = totalSales.multiply(commissionRate).setScale(2, RoundingMode.HALF_UP);
        item.put("commission", DF.format(platformFee));

        BigDecimal merchantPendingSettlement = ordersMapper.sumPendingSettlementByMerchantBetween(m.getId(), startDate,
                endDate);
        if (merchantPendingSettlement == null)
            merchantPendingSettlement = BigDecimal.ZERO;

        BigDecimal merchantActualIncome = merchantPendingSettlement
                .multiply(BigDecimal.ONE.subtract(commissionRate)).setScale(2, RoundingMode.HALF_UP);
        item.put("pendingSettlement", DF.format(merchantActualIncome));

        return item;
    }

    private Result ErrorResult(String msg) {
        return Result.error(msg);
    }

    /**
     * 获取所有提现申请列表（管理员审核用）
     */
    @GetMapping("/withdraws")
    public Result getAllWithdrawals(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        try {
            System.out.println("\n=== 管理员查询提现申请 ===");
            System.out.println("页码: " + page + ", 每页: " + size + ", 状态: " + status);

            List<MerchantWithdraw> withdrawList;
            if (status != null && !status.isEmpty()) {
                withdrawList = merchantWithdrawService.getByStatus(status);
            } else {
                withdrawList = merchantWithdrawService.getAll();
            }

            System.out.println("✅ 查询到 " + (withdrawList != null ? withdrawList.size() : 0) + " 条提现记录");

            // 转换为包含商家名称的列表
            List<Map<String, Object>> resultList = new ArrayList<>();
            if (withdrawList != null) {
                for (MerchantWithdraw withdraw : withdrawList) {
                    Map<String, Object> item = new HashMap<>();
                    // 复制基本字段
                    item.put("id", withdraw.getId());
                    item.put("merchantId", withdraw.getMerchantId());
                    item.put("amount", withdraw.getAmount());
                    item.put("withdrawType", withdraw.getWithdrawType());
                    item.put("bankName", withdraw.getBankName());
                    item.put("bankCardNumber", withdraw.getBankCardNumber());
                    item.put("cardHolderName", withdraw.getCardHolderName());
                    item.put("wechatAccount", withdraw.getWechatAccount());
                    item.put("alipayAccount", withdraw.getAlipayAccount());
                    item.put("realName", withdraw.getRealName());
                    item.put("status", withdraw.getStatus());
                    item.put("failReason", withdraw.getFailReason());
                    item.put("applyTime", withdraw.getApplyTime());
                    item.put("processTime", withdraw.getProcessTime());
                    
                    // 查询商家名称
                    if (withdraw.getMerchantId() != null) {
                        Merchant merchant = merchantMapper.findById(withdraw.getMerchantId());
                        if (merchant != null) {
                            item.put("shopName", merchant.getShopName());
                        } else {
                            item.put("shopName", "未知商家");
                        }
                    } else {
                        item.put("shopName", "未知商家");
                    }
                    
                    resultList.add(item);
                }
            }

            return Result.success(resultList);
        } catch (Exception e) {
            System.err.println("❌ 获取提现列表失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("获取提现列表失败: " + e.getMessage());
        }
    }

    /**
     * 管理员审核提现申请
     */
    @PutMapping("/withdraw/audit")
    public Result auditWithdrawal(@RequestBody Map<String, Object> auditData) {
        try {
            Integer id = (Integer) auditData.get("id");
            String status = (String) auditData.get("status");
            String failReason = (String) auditData.get("failReason");

            System.out.println("\n=== 管理员审核提现 ===");
            System.out.println("提现ID: " + id);
            System.out.println("审核结果: " + status);
            if ("rejected".equals(status)) {
                System.out.println("拒绝原因: " + failReason);
            }

            if (id == null || status == null) {
                return Result.error("参数不完整");
            }

            boolean success = merchantWithdrawService.updateStatus(id, status, failReason);

            if (success) {
                System.out.println("✅ 提现审核成功: " + ("approved".equals(status) ? "通过" : "拒绝"));
                return Result.success("审核成功");
            } else {
                System.err.println("❌ 提现审核失败");
                return Result.error("审核失败，请检查提现记录是否存在");
            }
        } catch (Exception e) {
            System.err.println("❌ 提现审核异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("审核失败: " + e.getMessage());
        }
    }

    /**
     * 获取提现统计信息
     */
    @GetMapping("/withdraw/stats")
    public Result getWithdrawStats() {
        try {
            List<MerchantWithdraw> allWithdraws = merchantWithdrawService.getAll();

            int totalCount = allWithdraws != null ? allWithdraws.size() : 0;
            int pendingCount = 0;
            int approvedCount = 0;
            int rejectedCount = 0;
            BigDecimal totalAmount = BigDecimal.ZERO;
            BigDecimal pendingAmount = BigDecimal.ZERO;

            if (allWithdraws != null) {
                for (MerchantWithdraw w : allWithdraws) {
                    if ("pending".equals(w.getStatus())) {
                        pendingCount++;
                        pendingAmount = pendingAmount.add(w.getAmount());
                    } else if ("approved".equals(w.getStatus()) || "success".equals(w.getStatus())) {
                        approvedCount++;
                    } else if ("rejected".equals(w.getStatus()) || "failed".equals(w.getStatus())) {
                        rejectedCount++;
                    }
                    totalAmount = totalAmount.add(w.getAmount());
                }
            }

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalCount", totalCount);
            stats.put("pendingCount", pendingCount);
            stats.put("approvedCount", approvedCount);
            stats.put("rejectedCount", rejectedCount);
            stats.put("totalAmount", totalAmount);
            stats.put("pendingAmount", pendingAmount);

            System.out.println("💰 提现统计: 总计" + totalCount + ", 待审" + pendingCount + ", 通过" + approvedCount + ", 拒绝"
                    + rejectedCount);

            return Result.success(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取统计数据失败: " + e.getMessage());
        }
    }
}
