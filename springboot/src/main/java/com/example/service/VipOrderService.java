package com.example.service;

import cn.hutool.core.util.IdUtil;
import com.example.entity.Merchant;
import com.example.entity.MerchantTransaction;
import com.example.entity.VipOrder;
import com.example.mapper.MerchantMapper;
import com.example.mapper.VipOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class VipOrderService {

    private static final BigDecimal MONTH_PRICE = new BigDecimal("99.00");
    private static final BigDecimal YEAR_PRICE = new BigDecimal("999.00");
    private static final int MONTH_DAYS = 30;
    private static final int YEAR_DAYS = 365;
    private static final BigDecimal VIP_COMMISSION_RATE = new BigDecimal("0.06");
    private static final BigDecimal NORMAL_COMMISSION_RATE = new BigDecimal("0.08");

    @Autowired
    private VipOrderMapper vipOrderMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private MerchantTransactionService merchantTransactionService;

    @Transactional
    public Map<String, Object> createVipOrder(Integer sellerId, String payType, String vipType) {
        Merchant merchant = merchantMapper.findById(sellerId);
        if (merchant == null) {
            throw new RuntimeException("商家不存在");
        }
        if (!"WECHAT".equals(payType) && !"ALIPAY".equals(payType)) {
            throw new RuntimeException("不支持的支付方式");
        }
        if (!"MONTH".equals(vipType) && !"YEAR".equals(vipType)) {
            throw new RuntimeException("不支持的会员类型");
        }

        BigDecimal amount = "YEAR".equals(vipType) ? YEAR_PRICE : MONTH_PRICE;

        VipOrder vipOrder = new VipOrder();
        vipOrder.setOrderNo("VIP" + IdUtil.fastSimpleUUID());
        vipOrder.setSellerId(sellerId);
        vipOrder.setAmount(amount);
        vipOrder.setPayType(payType);
        vipOrder.setVipType(vipType);
        vipOrder.setStatus("UNPAID");
        vipOrder.setCreateTime(LocalDateTime.now());
        vipOrderMapper.insert(vipOrder);

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", vipOrder.getId());
        result.put("orderNo", vipOrder.getOrderNo());
        result.put("amount", vipOrder.getAmount());
        result.put("payType", vipOrder.getPayType());
        result.put("vipType", vipOrder.getVipType());
        result.put("qrCode", "/api/files/placeholder-qr.png");
        return result;
    }

    @Transactional
    public void simulatePay(Integer vipOrderId, Integer sellerId, String payMethod) {
        VipOrder vipOrder = vipOrderMapper.selectById(vipOrderId);
        if (vipOrder == null) {
            throw new RuntimeException("会员订单不存在");
        }
        if (!vipOrder.getSellerId().equals(sellerId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if ("PAID".equals(vipOrder.getStatus())) {
            throw new RuntimeException("订单已支付，请勿重复支付");
        }

        BigDecimal amount = vipOrder.getAmount();

        if ("BALANCE".equals(payMethod)) {
            BigDecimal availableBalance = getAvailableBalance(sellerId);
            if (availableBalance.compareTo(amount) < 0) {
                throw new RuntimeException("余额不足，请选择其他支付方式");
            }

            MerchantTransaction transaction = new MerchantTransaction();
            transaction.setMerchantId(sellerId);
            transaction.setType("withdraw");
            transaction.setAmount(amount);
            transaction.setStatus("success");
            transaction.setTitle("会员购买");
            transaction.setSubtitle(vipOrder.getVipType().equals("YEAR") ? "年度会员" : "月度会员");
            transaction.setTransactionTime(new Date());
            transaction.setCreateTime(new Date());
            merchantTransactionService.create(transaction);
        }

        vipOrderMapper.updateStatus(vipOrderId, "PAID", LocalDateTime.now());

        int expireDays = "YEAR".equals(vipOrder.getVipType()) ? YEAR_DAYS : MONTH_DAYS;
        Merchant merchant = merchantMapper.findById(sellerId);
        Calendar cal = Calendar.getInstance();
        if (merchant.getVipStatus() != null && merchant.getVipStatus() == 1
                && merchant.getVipExpireTime() != null
                && merchant.getVipExpireTime().after(new Date())) {
            cal.setTime(merchant.getVipExpireTime());
        }
        cal.add(Calendar.DAY_OF_MONTH, expireDays);
        Date expireTime = cal.getTime();

        merchantMapper.updateVip(sellerId, 1, VIP_COMMISSION_RATE, expireTime);
    }

    private BigDecimal getAvailableBalance(Integer sellerId) {
        BigDecimal totalIncome = merchantTransactionService.getTotalIncomeByMerchantId(sellerId);
        BigDecimal totalWithdraw = merchantTransactionService.getTotalWithdrawByMerchantId(sellerId);
        if (totalIncome == null)
            totalIncome = BigDecimal.ZERO;
        if (totalWithdraw == null)
            totalWithdraw = BigDecimal.ZERO;
        return totalIncome.subtract(totalWithdraw);
    }

    public Map<String, Object> getVipInfo(Integer sellerId) {
        Merchant merchant = merchantMapper.findById(sellerId);
        if (merchant == null) {
            throw new RuntimeException("商家不存在");
        }

        boolean isVip = merchant.getVipStatus() != null && merchant.getVipStatus() == 1;
        boolean isExpired = false;
        if (isVip && merchant.getVipExpireTime() != null) {
            isExpired = merchant.getVipExpireTime().before(new Date());
        }

        Map<String, Object> info = new HashMap<>();
        info.put("vipStatus", isVip && !isExpired ? 1 : 0);
        info.put("commissionRate",
                merchant.getCommissionRate() != null ? merchant.getCommissionRate() : NORMAL_COMMISSION_RATE);
        info.put("vipExpireTime", merchant.getVipExpireTime());
        info.put("monthPrice", MONTH_PRICE);
        info.put("yearPrice", YEAR_PRICE);
        info.put("normalCommissionRate", NORMAL_COMMISSION_RATE);
        info.put("vipCommissionRate", VIP_COMMISSION_RATE);
        info.put("isExpired", isExpired);
        return info;
    }

    @Transactional
    public void checkAndExpireVip() {
        merchantMapper.findAllExpiredVip().forEach(merchant -> {
            merchantMapper.updateVip(merchant.getId(), 0, NORMAL_COMMISSION_RATE, null);
        });
    }

    @Transactional
    public int cancelExpiredVipOrders() {
        LocalDateTime expireTime = LocalDateTime.now().minusMinutes(30);
        return vipOrderMapper.cancelExpiredOrders(expireTime);
    }

    public List<VipOrder> getUnpaidOrders(Integer sellerId) {
        return vipOrderMapper.selectUnpaidBySellerId(sellerId);
    }
}
