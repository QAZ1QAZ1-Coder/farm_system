package com.example.controller;

import com.example.common.Result;
import com.example.entity.Merchant;
import com.example.entity.MerchantTransaction;
import com.example.entity.MerchantWithdraw;
import com.example.entity.Orders;
import com.example.mapper.OrdersMapper;
import com.example.service.MerchantService;
import com.example.service.MerchantTransactionService;
import com.example.service.MerchantWithdrawService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Date;

@RestController
@RequestMapping("/merchant/financial")
public class MerchantFinancialController {

    private static final Logger log = LoggerFactory.getLogger(MerchantFinancialController.class);

    @Resource
    private MerchantService merchantService;

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private MerchantWithdrawService merchantWithdrawService;

    @Resource
    private MerchantTransactionService merchantTransactionService;

    @GetMapping("/info")
    public Result getFinancialInfo(@RequestAttribute("userId") Integer userId) {
        log.debug("=== MerchantFinancialController.getFinancialInfo 开始 ===");
        try {
            Merchant merchant = merchantService.getMerchantById(userId);
            log.debug("查询到的商家信息: {}",
                    merchant != null ? "id=" + merchant.getId() + ", shopName=" + merchant.getShopName() : "null");

            if (merchant == null) {
                log.warn("商家不存在");
                return Result.error("商家不存在");
            }

            Integer merchantId = merchant.getId();
            log.debug("商家ID: {}", merchantId);

            BigDecimal totalIncome = merchantTransactionService.getTotalIncomeByMerchantId(merchantId);
            BigDecimal totalWithdraw = merchantTransactionService.getTotalWithdrawByMerchantId(merchantId);
            BigDecimal availableBalance = totalIncome.subtract(totalWithdraw);
            log.debug("可用余额: {} (收入: {}, 支出: {})", availableBalance, totalIncome, totalWithdraw);

            Orders pendingOrderQuery = new Orders();
            pendingOrderQuery.setMerchantId(merchantId);
            List<Orders> pendingOrders = ordersMapper.selectAll(pendingOrderQuery);
            BigDecimal pendingSettlement = BigDecimal.ZERO;
            for (Orders order : pendingOrders) {
                if ("待发货".equals(order.getStatus()) || "已发货".equals(order.getStatus())) {
                    if (order.getSellerIncome() != null) {
                        pendingSettlement = pendingSettlement.add(order.getSellerIncome());
                    } else if (order.getTotalAmount() != null) {
                        BigDecimal rate = (merchant.getCommissionRate() != null) ? merchant.getCommissionRate()
                                : new BigDecimal("0.08");
                        BigDecimal income = order.getTotalAmount()
                                .multiply(BigDecimal.ONE.subtract(rate))
                                .setScale(2, RoundingMode.HALF_UP);
                        pendingSettlement = pendingSettlement.add(income);
                    }
                }
            }
            log.debug("待结算金额: {}", pendingSettlement);

            LocalDate today = LocalDate.now();
            LocalDate firstDayOfMonth = today.withDayOfMonth(1);
            LocalDateTime startOfMonth = firstDayOfMonth.atStartOfDay();
            String monthStart = startOfMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String monthEnd = today.plusDays(1).atStartOfDay()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            log.debug("本月时间范围: {} ~ {}", monthStart, monthEnd);

            BigDecimal monthlyIncome = ordersMapper.sumSellerIncomeBetween(merchantId, monthStart, monthEnd);
            if (monthlyIncome == null) {
                monthlyIncome = BigDecimal.ZERO;
            }
            log.debug("本月收入: {}", monthlyIncome);

            LocalDate firstDayOfLastMonth = firstDayOfMonth.minusMonths(1);
            LocalDate lastDayOfLastMonth = firstDayOfMonth.minusDays(1);
            String lastMonthStart = firstDayOfLastMonth.atStartOfDay()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String lastMonthEnd = lastDayOfLastMonth.plusDays(1).atStartOfDay()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            log.debug("上月时间范围: {} ~ {}", lastMonthStart, lastMonthEnd);

            BigDecimal lastMonthIncome = ordersMapper.sumSellerIncomeBetween(merchantId, lastMonthStart, lastMonthEnd);
            if (lastMonthIncome == null) {
                lastMonthIncome = BigDecimal.ZERO;
            }
            log.debug("上月收入: {}", lastMonthIncome);

            int incomeGrowth = 0;
            if (lastMonthIncome.compareTo(BigDecimal.ZERO) > 0) {
                incomeGrowth = monthlyIncome.subtract(lastMonthIncome)
                        .divide(lastMonthIncome, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"))
                        .intValue();
            }
            log.debug("收入增长率: {}%", incomeGrowth);

            Map<String, Object> financialInfo = new HashMap<>();
            DecimalFormat df = new DecimalFormat("#,##0.00");
            financialInfo.put("availableBalance", df.format(availableBalance));
            financialInfo.put("pendingSettlement", df.format(pendingSettlement));
            financialInfo.put("monthlyIncome", df.format(monthlyIncome));
            financialInfo.put("incomeGrowth", incomeGrowth);

            log.debug("返回资金信息: {}", financialInfo);
            log.debug("=== MerchantFinancialController.getFinancialInfo 结束 ===");

            return Result.success(financialInfo);
        } catch (Exception e) {
            log.error("获取资金信息失败: {}", e.getMessage(), e);
            return Result.error("获取资金信息失败: " + e.getMessage());
        }
    }

    @GetMapping("/transactions")
    public Result getTransactions(
            @RequestAttribute("userId") Integer userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            log.debug("=== getTransactions 开始 ===");
            log.debug("筛选参数 - type: {}, status: {}, startDate: {}, endDate: {}", type, status, startDate, endDate);

            Integer merchantId = userId;

            int total = merchantTransactionService.countByMerchantId(merchantId);
            List<MerchantTransaction> transactions = merchantTransactionService.getByMerchantId(merchantId, page,
                    size);

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
            DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

            List<Map<String, Object>> formattedList = new ArrayList<>();
            for (MerchantTransaction tx : transactions) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", tx.getId());
                item.put("type", tx.getType());

                // 根据状态动态更新标题
                String title = tx.getTitle();
                if ("withdraw".equals(tx.getType())) {
                    if ("success".equals(tx.getStatus())) {
                        title = title.replace("（待审核）", "（已到账）");
                    } else if ("cancelled".equals(tx.getStatus())) {
                        title = title.replace("（待审核）", "（已拒绝）");
                    }
                }
                item.put("title", title);

                item.put("subtitle", tx.getSubtitle());
                item.put("amount", decimalFormat.format(tx.getAmount()));
                item.put("status", tx.getStatus());
                String statusText;
                if ("success".equals(tx.getStatus())) {
                    statusText = "已到账";
                } else if ("frozen".equals(tx.getStatus()) || "pending".equals(tx.getStatus())) {
                    statusText = "处理中";
                } else if ("cancelled".equals(tx.getStatus())) {
                    statusText = "已拒绝";
                } else {
                    statusText = tx.getStatus();
                }
                item.put("statusText", statusText);
                item.put("failReason", tx.getFailReason());

                if (tx.getTransactionTime() != null) {
                    item.put("date", dateFormat.format(tx.getTransactionTime()));
                    item.put("time", timeFormat.format(tx.getTransactionTime()));
                }

                item.put("goodsImg", tx.getGoodsImg());
                item.put("orderId", tx.getOrderId());

                String icon = "receipt";
                if ("income".equals(tx.getType())) {
                    icon = "shopping_cart";
                } else if ("withdraw".equals(tx.getType())) {
                    String withdrawType = tx.getWithdrawType();
                    if ("wechat".equals(withdrawType)) {
                        icon = "chat";
                    } else if ("alipay".equals(withdrawType)) {
                        icon = "payment";
                    } else {
                        icon = "account_balance";
                    }
                } else if ("refund".equals(tx.getType())) {
                    icon = "undo";
                }
                item.put("icon", icon);

                formattedList.add(item);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("total", total);
            response.put("list", formattedList);

            log.debug("返回交易记录数: {}", formattedList.size());
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取交易记录失败: {}", e.getMessage(), e);
            return Result.error("获取交易记录失败: " + e.getMessage());
        }
    }

    @PostMapping("/withdraw")
    public Result applyWithdraw(
            @RequestAttribute("userId") Integer userId,
            @RequestBody MerchantWithdraw withdraw) {
        try {
            log.info("=== 收到提现申请 ===");
            log.info("商家ID: {}", userId);
            log.info("提现金额: {}", withdraw.getAmount());
            log.info("提现方式: {}", withdraw.getWithdrawType());
            log.info("申请时间（原始）: {}", withdraw.getApplyTime());

            Integer merchantId = userId;

            if (withdraw.getApplyTime() == null) {
                withdraw.setApplyTime(new Date());
                log.info("申请时间为空，设置为当前时间: {}", withdraw.getApplyTime());
            }

            BigDecimal totalIncome = merchantTransactionService.getTotalIncomeByMerchantId(merchantId);
            BigDecimal totalWithdraw = merchantTransactionService.getTotalWithdrawByMerchantId(merchantId);
            BigDecimal availableBalance = totalIncome.subtract(totalWithdraw);

            log.info("余额验证: 总收入={}, 已提现={}, 可用余额={}", totalIncome, totalWithdraw, availableBalance);

            if (withdraw.getAmount().compareTo(availableBalance) > 0) {
                log.warn("提现失败: 余额不足，可用={}, 申请={}", availableBalance, withdraw.getAmount());
                return Result.error("提现失败，可提现余额不足");
            }

            withdraw.setMerchantId(merchantId);

            boolean success = merchantWithdrawService.create(withdraw);
            if (!success) {
                return Result.error("提现申请失败");
            }

            return Result.success("提现申请成功");
        } catch (Exception e) {
            log.error("提现申请异常: {}", e.getMessage(), e);
            return Result.error("提现申请失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }

    @GetMapping("/withdraws")
    public Result getWithdraws(@RequestAttribute("userId") Integer userId) {
        try {
            Integer merchantId = userId;

            List<MerchantWithdraw> withdraws = merchantWithdrawService.getByMerchantId(merchantId);

            return Result.success(withdraws);
        } catch (Exception e) {
            log.error("获取提现记录失败: {}", e.getMessage(), e);
            return Result.error("获取提现记录失败: " + e.getMessage());
        }
    }

}
