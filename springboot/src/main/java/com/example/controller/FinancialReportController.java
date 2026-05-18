package com.example.controller;

import com.example.common.Result;
import com.example.service.FinancialReportService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/report")
public class FinancialReportController {

    @Resource
    private FinancialReportService financialReportService;

    @GetMapping("/report/daily")
    public Result getDailyReport(@RequestParam(required = false) String date) {
        try {
            Map<String, Object> report = financialReportService.getDailyReport(date);
            return Result.success(report);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取日报表失败: " + e.getMessage());
        }
    }

    @GetMapping("/report/weekly")
    public Result getWeeklyReport(@RequestParam(required = false) String startDate) {
        try {
            Map<String, Object> report = financialReportService.getWeeklyReport(startDate);
            return Result.success(report);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取周报表失败: " + e.getMessage());
        }
    }

    @GetMapping("/report/monthly")
    public Result getMonthlyReport(@RequestParam(required = false) String yearMonth) {
        try {
            Map<String, Object> report = financialReportService.getMonthlyReport(yearMonth);
            return Result.success(report);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取月报表失败: " + e.getMessage());
        }
    }

    @GetMapping("/export/transactions")
    public void exportTransactions(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer merchantId,
            HttpServletResponse response) {
        try {
            financialReportService.exportTransactions(startDate, endDate, merchantId, response);
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":\"500\",\"msg\":\"导出失败: " + e.getMessage() + "\"}");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    @GetMapping("/export/settlements")
    public void exportSettlements(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletResponse response) {
        try {
            financialReportService.exportSettlements(startDate, endDate, response);
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":\"500\",\"msg\":\"导出失败: " + e.getMessage() + "\"}");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    @GetMapping("/export/withdrawals")
    public void exportWithdrawals(
            @RequestParam(required = false) String status,
            HttpServletResponse response) {
        try {
            financialReportService.exportWithdrawals(status, response);
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":\"500\",\"msg\":\"导出失败: " + e.getMessage() + "\"}");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
