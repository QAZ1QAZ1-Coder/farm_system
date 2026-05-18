package com.example.service;

import com.example.entity.Merchant;
import com.example.entity.MerchantTransaction;
import com.example.entity.WithdrawalRecord;
import com.example.mapper.MerchantMapper;
import com.example.mapper.MerchantTransactionMapper;
import com.example.mapper.OrdersMapper;
import com.example.mapper.WithdrawalRecordMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class FinancialReportService {

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private MerchantMapper merchantMapper;

    @Resource
    private MerchantTransactionMapper merchantTransactionMapper;

    @Resource
    private WithdrawalRecordMapper withdrawalRecordMapper;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    public Map<String, Object> getDailyReport(String dateStr) {
        LocalDate date = dateStr != null ? LocalDate.parse(dateStr, DATE_FMT) : LocalDate.now();
        String start = date.format(DATE_FMT);
        String end = date.plusDays(1).format(DATE_FMT);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("date", start);

        BigDecimal totalSales = ordersMapper.sumPaidOrdersBetween(start, end);
        report.put("totalSales", totalSales != null ? totalSales : BigDecimal.ZERO);

        BigDecimal totalCommission = merchantMapper.sumPlatformFeeBetween(start, end);
        report.put("totalCommission", totalCommission != null ? totalCommission : BigDecimal.ZERO);

        BigDecimal vipIncome = merchantMapper.sumVipIncomeBetween(start, end);
        report.put("vipIncome", vipIncome != null ? vipIncome : BigDecimal.ZERO);

        Integer orderCount = ordersMapper.countPaidOrdersBetween(start, end);
        report.put("orderCount", orderCount != null ? orderCount : 0);

        Integer completedOrders = ordersMapper.countCompletedOrdersBetween(start, end);
        report.put("completedOrders", completedOrders != null ? completedOrders : 0);

        BigDecimal settledAmount = ordersMapper.sumSettledBetween(start, end);
        report.put("settledAmount", settledAmount != null ? settledAmount : BigDecimal.ZERO);

        List<WithdrawalRecord> dayWithdrawals = withdrawalRecordMapper.findAll(null, null, 10000, 0).stream()
                .filter(w -> w.getApplyTime() != null && w.getApplyTime().toString().startsWith(start))
                .toList();
        BigDecimal withdrawalAmount = dayWithdrawals.stream()
                .map(w -> w.getAmount() != null ? w.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.put("withdrawalAmount", withdrawalAmount);

        return report;
    }

    public Map<String, Object> getWeeklyReport(String startDateStr) {
        LocalDate startDate = startDateStr != null ? LocalDate.parse(startDateStr, DATE_FMT)
                : LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1);
        LocalDate endDate = startDate.plusDays(7);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("startDate", startDate.format(DATE_FMT));
        report.put("endDate", endDate.minusDays(1).format(DATE_FMT));

        String start = startDate.format(DATE_FMT);
        String end = endDate.format(DATE_FMT);

        BigDecimal totalSales = ordersMapper.sumPaidOrdersBetween(start, end);
        report.put("totalSales", totalSales != null ? totalSales : BigDecimal.ZERO);

        BigDecimal totalCommission = merchantMapper.sumPlatformFeeBetween(start, end);
        report.put("totalCommission", totalCommission != null ? totalCommission : BigDecimal.ZERO);

        BigDecimal vipIncome = merchantMapper.sumVipIncomeBetween(start, end);
        report.put("vipIncome", vipIncome != null ? vipIncome : BigDecimal.ZERO);

        Integer orderCount = ordersMapper.countPaidOrdersBetween(start, end);
        report.put("orderCount", orderCount != null ? orderCount : 0);

        List<Map<String, Object>> dailyData = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = startDate.plusDays(i);
            Map<String, Object> dayData = getDailyReport(d.format(DATE_FMT));
            dailyData.add(dayData);
        }
        report.put("dailyData", dailyData);

        return report;
    }

    public Map<String, Object> getMonthlyReport(String yearMonth) {
        LocalDate monthStart = yearMonth != null ? LocalDate.parse(yearMonth + "-01", DATE_FMT)
                : LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = monthStart.plusMonths(1);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("month", monthStart.format(MONTH_FMT));

        String start = monthStart.format(DATE_FMT);
        String end = monthEnd.format(DATE_FMT);

        BigDecimal totalSales = ordersMapper.sumPaidOrdersBetween(start, end);
        report.put("totalSales", totalSales != null ? totalSales : BigDecimal.ZERO);

        BigDecimal totalCommission = merchantMapper.sumPlatformFeeBetween(start, end);
        report.put("totalCommission", totalCommission != null ? totalCommission : BigDecimal.ZERO);

        BigDecimal vipIncome = merchantMapper.sumVipIncomeBetween(start, end);
        report.put("vipIncome", vipIncome != null ? vipIncome : BigDecimal.ZERO);

        Integer orderCount = ordersMapper.countPaidOrdersBetween(start, end);
        report.put("orderCount", orderCount != null ? orderCount : 0);

        Integer completedOrders = ordersMapper.countCompletedOrdersBetween(start, end);
        report.put("completedOrders", completedOrders != null ? completedOrders : 0);

        BigDecimal settledAmount = ordersMapper.sumSettledBetween(start, end);
        report.put("settledAmount", settledAmount != null ? settledAmount : BigDecimal.ZERO);

        List<WithdrawalRecord> monthWithdrawals = withdrawalRecordMapper.findAll(null, null, 10000, 0).stream()
                .filter(w -> w.getApplyTime() != null)
                .toList();
        BigDecimal withdrawalAmount = monthWithdrawals.stream()
                .map(w -> w.getAmount() != null ? w.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.put("withdrawalAmount", withdrawalAmount);

        List<Merchant> merchants = merchantMapper.findAll(9999, 0, null, null);
        List<Map<String, Object>> merchantStats = new ArrayList<>();
        for (Merchant m : merchants) {
            Map<String, Object> stat = new LinkedHashMap<>();
            stat.put("merchantId", m.getId());
            stat.put("shopName", m.getShopName());
            stat.put("isVip", m.getVipStatus() != null && m.getVipStatus() == 1);

            BigDecimal merchantSales = ordersMapper.sumSalesBetween(m.getId(), start, end);
            stat.put("sales", merchantSales != null ? merchantSales : BigDecimal.ZERO);

            Integer merchantOrders = ordersMapper.countMerchantOrdersBetween(m.getId(), start, end);
            stat.put("orders", merchantOrders != null ? merchantOrders : 0);

            merchantStats.add(stat);
        }
        report.put("merchantStats", merchantStats);

        return report;
    }

    public void exportTransactions(String startDate, String endDate, Integer merchantId,
            HttpServletResponse response) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("交易明细");

        Row headerRow = sheet.createRow(0);
        String[] headers = { "交易ID", "商家ID", "商家名称", "交易类型", "金额", "状态", "标题", "详情", "交易时间" };
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            cell.setCellStyle(style);
        }

        List<Merchant> merchants = merchantMapper.findAll(9999, 0, null, null);
        Map<Integer, String> merchantNameMap = new HashMap<>();
        for (Merchant m : merchants) {
            merchantNameMap.put(m.getId(), m.getShopName());
        }

        int rowNum = 1;
        for (Merchant m : merchants) {
            if (merchantId != null && !merchantId.equals(m.getId())) {
                continue;
            }
            List<MerchantTransaction> transactions = merchantTransactionMapper.getByMerchantId(m.getId(), 0, 10000);
            for (MerchantTransaction t : transactions) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(t.getId());
                row.createCell(1).setCellValue(t.getMerchantId());
                row.createCell(2).setCellValue(merchantNameMap.getOrDefault(t.getMerchantId(), ""));
                row.createCell(3).setCellValue("income".equals(t.getType()) ? "收入" : "提现");
                row.createCell(4).setCellValue(t.getAmount() != null ? t.getAmount().doubleValue() : 0);
                row.createCell(5).setCellValue(getStatusText(t.getStatus()));
                row.createCell(6).setCellValue(t.getTitle() != null ? t.getTitle() : "");
                row.createCell(7).setCellValue(t.getSubtitle() != null ? t.getSubtitle() : "");
                row.createCell(8).setCellValue(t.getTransactionTime() != null ? t.getTransactionTime().toString() : "");
            }
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("交易明细_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

        OutputStream out = response.getOutputStream();
        workbook.write(out);
        workbook.close();
        out.close();
    }

    public void exportSettlements(String startDate, String endDate, HttpServletResponse response) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("结算明细");

        Row headerRow = sheet.createRow(0);
        String[] headers = { "商家ID", "商家名称", "VIP状态", "总销售额", "订单数", "佣金比例", "平台佣金", "商家收入", "待结算" };
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            cell.setCellStyle(style);
        }

        String start = startDate != null ? startDate : "2020-01-01";
        String end = endDate != null ? endDate : "2099-12-31";

        List<Merchant> merchants = merchantMapper.findAll(9999, 0, null, null);
        int rowNum = 1;
        for (Merchant m : merchants) {
            Row row = sheet.createRow(rowNum++);

            boolean isVip = m.getVipStatus() != null && m.getVipStatus() == 1;
            BigDecimal commissionRate = m.getCommissionRate();
            if (commissionRate == null) {
                commissionRate = isVip ? new BigDecimal("0.06") : new BigDecimal("0.08");
            }

            BigDecimal totalSales = ordersMapper.sumSalesBetween(m.getId(), start, end);
            if (totalSales == null)
                totalSales = BigDecimal.ZERO;

            Integer orderCount = ordersMapper.countMerchantOrdersBetween(m.getId(), start, end);

            BigDecimal platformFee = totalSales.multiply(commissionRate).setScale(2, java.math.RoundingMode.HALF_UP);
            BigDecimal sellerIncome = totalSales.subtract(platformFee);

            BigDecimal pending = ordersMapper.sumPendingSettlementByMerchantBetween(m.getId(), start, end);
            if (pending == null)
                pending = BigDecimal.ZERO;

            row.createCell(0).setCellValue(m.getId());
            row.createCell(1).setCellValue(m.getShopName());
            row.createCell(2).setCellValue(isVip ? "VIP会员" : "普通商家");
            row.createCell(3).setCellValue(totalSales.doubleValue());
            row.createCell(4).setCellValue(orderCount != null ? orderCount : 0);
            row.createCell(5).setCellValue(commissionRate.multiply(new BigDecimal("100")).doubleValue() + "%");
            row.createCell(6).setCellValue(platformFee.doubleValue());
            row.createCell(7).setCellValue(sellerIncome.doubleValue());
            row.createCell(8).setCellValue(pending.doubleValue());
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("结算明细_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

        OutputStream out = response.getOutputStream();
        workbook.write(out);
        workbook.close();
        out.close();
    }

    public void exportWithdrawals(String status, HttpServletResponse response) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("提现记录");

        Row headerRow = sheet.createRow(0);
        String[] headers = { "提现ID", "商家ID", "提现金额", "提现方式", "银行/账号信息", "持卡人/姓名", "状态", "申请时间" };
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            cell.setCellStyle(style);
        }

        List<WithdrawalRecord> withdrawals = withdrawalRecordMapper.findAll(status, null, 10000, 0);
        int rowNum = 1;
        for (WithdrawalRecord w : withdrawals) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(w.getId());
            row.createCell(1).setCellValue(w.getMerchantId());
            row.createCell(2).setCellValue(w.getAmount() != null ? w.getAmount().doubleValue() : 0);

            String withdrawType = w.getWithdrawType() != null ? w.getWithdrawType().toUpperCase() : "";
            String typeText = switch (withdrawType) {
                case "BANK" -> "银行卡";
                case "WECHAT" -> "微信";
                case "ALIPAY" -> "支付宝";
                default -> "未知";
            };
            row.createCell(3).setCellValue(typeText);

            String accountInfo = switch (withdrawType) {
                case "BANK" -> (w.getBankName() != null ? w.getBankName() : "") +
                        (w.getBankCardNumb() != null ? " " + maskCardNumber(w.getBankCardNumb()) : "");
                case "WECHAT" -> w.getWechatAccount() != null ? w.getWechatAccount() : "";
                case "ALIPAY" -> w.getAlipayAccount() != null ? w.getAlipayAccount() : "";
                default -> "";
            };
            row.createCell(4).setCellValue(accountInfo);

            String holderName = switch (withdrawType) {
                case "BANK" -> w.getCardHolderName() != null ? w.getCardHolderName() : "";
                case "WECHAT", "ALIPAY" -> w.getRealName() != null ? w.getRealName() : "";
                default -> "";
            };
            row.createCell(5).setCellValue(holderName);

            row.createCell(6).setCellValue(getWithdrawalStatusText(w.getStatus()));
            row.createCell(7).setCellValue(w.getApplyTime() != null ? w.getApplyTime().toString() : "");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("提现记录_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

        OutputStream out = response.getOutputStream();
        workbook.write(out);
        workbook.close();
        out.close();
    }

    private String getStatusText(String status) {
        if (status == null)
            return "";
        return switch (status) {
            case "pending" -> "处理中";
            case "success" -> "已完成";
            case "failed" -> "失败";
            default -> status;
        };
    }

    private String getWithdrawalStatusText(String status) {
        if (status == null)
            return "";
        return switch (status) {
            case "processing" -> "处理中";
            case "success" -> "已完成";
            case "failed" -> "失败";
            default -> status;
        };
    }

    private String maskCardNumber(String cardNo) {
        if (cardNo == null || cardNo.length() < 8)
            return "****";
        return cardNo.substring(0, 4) + "****" + cardNo.substring(cardNo.length() - 4);
    }
}
