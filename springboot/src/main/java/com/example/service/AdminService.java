package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.AdminDashboardVO;
import com.example.entity.Orders;
import com.example.exception.CustomException;
import com.example.mapper.AdminMapper;
import com.example.mapper.GoodsMapper;
import com.example.mapper.MerchantMapper;
import com.example.mapper.OrdersMapper;
import com.example.utils.JwtTokenUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员业务处理
 **/
@Service
public class AdminService {

    @Resource
    private AdminMapper adminMapper;

    @Resource
    private JwtTokenUtil jwtTokenUtil;
    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 登录 - 修改为返回包含token的Account
     */
    public Account login(Account account) {
        Admin dbAdmin = adminMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbAdmin)) {
            throw new CustomException("用户不存在");
        }
        if (!passwordEncoder.matches(account.getPassword(), dbAdmin.getPassword())) {
            throw new CustomException("账号或密码错误");
        }

        String token = jwtTokenUtil.generateToken(dbAdmin.getId(), dbAdmin.getUsername(), "ADMIN");

        Account result = new Account();
        result.setId(dbAdmin.getId());
        result.setUsername(dbAdmin.getUsername());
        result.setName(dbAdmin.getName());
        result.setRole("ADMIN");
        result.setToken(token);
        result.setAvatar(dbAdmin.getAvatar());

        return result;
    }

    // 其他方法保持不变...
    /**
     * 新增
     */
    public void add(Admin admin) {
        Admin dbAdmin = adminMapper.selectByUsername(admin.getUsername());
        if (ObjectUtil.isNotNull(dbAdmin)) {
            throw new CustomException("账号已存在");
        }

        Admin dbAdminByName = adminMapper.selectByName(admin.getName());
        if (ObjectUtil.isNotNull(dbAdminByName)) {
            throw new CustomException("名称已存在");
        }

        if (ObjectUtil.isEmpty(admin.getPassword())) {
            admin.setPassword(passwordEncoder.encode("admin"));
        } else {
            admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        }
        if (ObjectUtil.isEmpty(admin.getName())) {
            admin.setName(admin.getUsername());
        }
        admin.setRole("ADMIN");
        adminMapper.insert(admin);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        adminMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Admin admin) {
        adminMapper.updateById(admin);
    }

    /**
     * 根据ID查询
     */
    public Admin selectById(Integer id) {
        return adminMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Admin> selectAll(Admin admin) {
        return adminMapper.selectAll(admin);
    }

    /**
     * 分页查询
     */
    public PageInfo<Admin> selectPage(Admin admin, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Admin> list = adminMapper.selectAll(admin);
        return PageInfo.of(list);
    }

    /**
     * 修改密码
     */
    public void updatePassword(Account account) {
        Admin dbAdmin = adminMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbAdmin)) {
            throw new CustomException("用户不存在");
        }
        if (!passwordEncoder.matches(account.getPassword(), dbAdmin.getPassword())) {
            throw new CustomException("原密码错误");
        }
        dbAdmin.setPassword(passwordEncoder.encode(account.getNewPassword()));
        adminMapper.updateById(dbAdmin);
    }

    /**
     * 修改密码（根据ID）
     */
    public boolean changePassword(Integer id, String oldPassword, String newPassword) {
        Admin dbAdmin = adminMapper.selectById(id);
        if (ObjectUtil.isNull(dbAdmin)) {
            return false;
        }
        if (!passwordEncoder.matches(oldPassword, dbAdmin.getPassword())) {
            return false;
        }
        dbAdmin.setPassword(passwordEncoder.encode(newPassword));
        adminMapper.updateById(dbAdmin);
        return true;
    }

    public AdminDashboardVO getDashboardOverview() {
        AdminDashboardVO vo = new AdminDashboardVO();
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate nextMonthStart = monthStart.plusMonths(1);
        LocalDate lastMonthStart = monthStart.minusMonths(1);

        String monthStartStr = monthStart.toString();
        String nextMonthStartStr = nextMonthStart.toString();
        String lastMonthStartStr = lastMonthStart.toString();

        BigDecimal totalSales = safeDecimal(ordersMapper.sumPaidOrdersBetween(monthStartStr, nextMonthStartStr));
        BigDecimal previousSales = safeDecimal(ordersMapper.sumPaidOrdersBetween(lastMonthStartStr, monthStartStr));
        BigDecimal platformCommission = safeDecimal(
                merchantMapper.sumPlatformFeeBetween(monthStartStr, nextMonthStartStr));
        BigDecimal vipIncome = safeDecimal(merchantMapper.sumVipIncomeBetween(monthStartStr, nextMonthStartStr));
        int vipPaidCount = merchantMapper.countVipPaidBetween(monthStartStr, nextMonthStartStr);
        BigDecimal cancelledRefunded = safeDecimal(
                ordersMapper.sumCancelledRefundedBetween(monthStartStr, nextMonthStartStr));
        Integer currentOrders = safeInt(ordersMapper.countPaidOrdersBetween(monthStartStr, nextMonthStartStr));
        Integer previousOrders = safeInt(ordersMapper.countPaidOrdersBetween(lastMonthStartStr, monthStartStr));
        Integer currentActiveUsers = safeInt(ordersMapper.countActiveUsersBetween(monthStartStr, nextMonthStartStr));
        Integer previousActiveUsers = safeInt(ordersMapper.countActiveUsersBetween(lastMonthStartStr, monthStartStr));

        vo.setTotalSales(totalSales);
        vo.setSalesGrowthRate(calcRate(totalSales.doubleValue(), previousSales.doubleValue()));
        vo.setNewOrders(currentOrders);
        vo.setOrderGrowthRate(calcRate(currentOrders.doubleValue(), previousOrders.doubleValue()));
        vo.setActiveUsers(currentActiveUsers);
        vo.setUserGrowthRate(calcRate(currentActiveUsers.doubleValue(), previousActiveUsers.doubleValue()));

        vo.setPlatformCommission(platformCommission);
        vo.setVipIncome(vipIncome);
        vo.setVipPaidCount(vipPaidCount);
        vo.setTotalProfit(platformCommission.add(vipIncome));
        vo.setCancelledRefunded(cancelledRefunded);

        int totalMerchants = merchantMapper.count();
        vo.setMerchantCount(totalMerchants);
        vo.setPendingMerchants(merchantMapper.countByStatus("PENDING"));
        vo.setApprovedMerchants(merchantMapper.countByStatus("NORMAL"));

        vo.setProductCount(goodsMapper.countAll());
        vo.setPendingProducts(goodsMapper.countByStatus("PENDING_REVIEW"));
        vo.setApprovedProducts(goodsMapper.countByStatus("ON_SALE"));

        if (currentOrders > 0) {
            vo.setAvgOrderValue(totalSales.divide(new BigDecimal(currentOrders), 2, java.math.RoundingMode.HALF_UP));
        } else {
            vo.setAvgOrderValue(BigDecimal.ZERO);
        }

        int completedOrders = safeInt(ordersMapper.countCompletedOrdersBetween(monthStartStr, nextMonthStartStr));
        int totalOrdersInPeriod = currentOrders + completedOrders;
        if (totalOrdersInPeriod > 0) {
            double rate = (double) completedOrders / totalOrdersInPeriod * 100;
            vo.setCompletionRate(String.format("%.1f", rate));
        } else {
            vo.setCompletionRate("0.0");
        }
        vo.setTodayOrders(currentOrders / Math.max(today.getDayOfMonth(), 1));
        vo.setTodaySales(vo.getAvgOrderValue().multiply(new BigDecimal(Math.max(vo.getTodayOrders(), 1))));
        vo.setRefundCount(safeInt(ordersMapper.countRefundOrdersBetween(monthStartStr, nextMonthStartStr)));

        vo.setSalesTrend(buildSalesTrend(today));
        vo.setInventoryHealth(buildInventoryHealth());
        vo.setRecentOrders(buildRecentOrders());
        vo.setDailySalesTrend(buildDailySalesTrend(today));
        vo.setTopProducts(buildTopProducts());
        vo.setOrderStatusStats(ordersMapper.countOrderStatusForAdmin());
        return vo;
    }

    private List<AdminDashboardVO.MonthlySalesItem> buildSalesTrend(LocalDate today) {
        LocalDate startMonth = today.withDayOfMonth(1).minusMonths(5);
        LocalDate endMonth = today.withDayOfMonth(1).plusMonths(1);
        List<Map<String, Object>> rows = ordersMapper.sumSalesGroupByMonth(startMonth.toString(), endMonth.toString());
        Map<String, BigDecimal> monthAmount = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String month = String.valueOf(row.get("month"));
            monthAmount.put(month, new BigDecimal(String.valueOf(row.get("total"))));
        }

        List<AdminDashboardVO.MonthlySalesItem> trend = new ArrayList<>();
        DateTimeFormatter labelFormatter = DateTimeFormatter.ofPattern("M月");
        for (int i = 0; i < 6; i++) {
            LocalDate monthDate = startMonth.plusMonths(i);
            String key = monthDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            AdminDashboardVO.MonthlySalesItem item = new AdminDashboardVO.MonthlySalesItem();
            item.setLabel(monthDate.format(labelFormatter));
            item.setValue(monthAmount.getOrDefault(key, BigDecimal.ZERO));
            trend.add(item);
        }
        return trend;
    }

    private List<AdminDashboardVO.InventoryHealthItem> buildInventoryHealth() {
        List<Map<String, Object>> rows = goodsMapper.selectInventoryHealthTop3();
        List<AdminDashboardVO.InventoryHealthItem> list = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            int store = Integer.parseInt(String.valueOf(row.get("store")));
            int sold = Integer.parseInt(String.valueOf(row.get("sold")));
            int denominator = Math.max(store + sold, 1);
            int percent = (int) Math.round(store * 100.0 / denominator);

            AdminDashboardVO.InventoryHealthItem item = new AdminDashboardVO.InventoryHealthItem();
            item.setName(String.valueOf(row.get("name")));
            item.setPercent(Math.min(Math.max(percent, 0), 100));
            item.setStatus(percent >= 70 ? "储量充足" : (percent >= 40 ? "需关注" : "偏低"));
            list.add(item);
        }
        return list;
    }

    private List<AdminDashboardVO.RecentOrderItem> buildRecentOrders() {
        List<Orders> rows = ordersMapper.selectRecentDashboardOrders();
        List<AdminDashboardVO.RecentOrderItem> list = new ArrayList<>();
        for (Orders row : rows) {
            AdminDashboardVO.RecentOrderItem item = new AdminDashboardVO.RecentOrderItem();
            item.setId(row.getId());
            item.setOrderNo(row.getOrderNo());
            item.setSupplier(row.getUserName());
            item.setProduct(row.getGoodsName());
            item.setStatus(row.getStatus());
            item.setRevenue(row.getTotalAmount() != null ? row.getTotalAmount()
                    : (row.getTotal() != null ? row.getTotal() : BigDecimal.ZERO));
            item.setTime(row.getTime() != null ? row.getTime().toString() : "");
            list.add(item);
        }
        return list;
    }

    private BigDecimal safeDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Integer safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private Double calcRate(double current, double previous) {
        if (previous <= 0) {
            return current > 0 ? 100.0 : 0.0;
        }
        return (current - previous) * 100.0 / previous;
    }

    private List<AdminDashboardVO.DailySalesItem> buildDailySalesTrend(LocalDate today) {
        List<AdminDashboardVO.DailySalesItem> trend = new ArrayList<>();
        DateTimeFormatter labelFmt = DateTimeFormatter.ofPattern("MM/dd");
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dayStart = date.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String dayEnd = date.plusDays(1).atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            BigDecimal daySales = ordersMapper.sumPaidOrdersBetween(dayStart, dayEnd);
            AdminDashboardVO.DailySalesItem item = new AdminDashboardVO.DailySalesItem();
            item.setLabel(date.format(labelFmt));
            item.setValue(daySales != null ? daySales : BigDecimal.ZERO);
            trend.add(item);
        }
        return trend;
    }

    private List<AdminDashboardVO.TopProductItem> buildTopProducts() {
        List<Map<String, Object>> rows = ordersMapper.selectTopProductsForAdmin(5);
        List<AdminDashboardVO.TopProductItem> list = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            AdminDashboardVO.TopProductItem item = new AdminDashboardVO.TopProductItem();
            item.setName(String.valueOf(row.get("name")));
            item.setSalesCount(Integer.parseInt(String.valueOf(row.get("salesCount"))));
            item.setSalesAmount(new BigDecimal(String.valueOf(row.get("salesAmount"))));
            list.add(item);
        }
        return list;
    }
}