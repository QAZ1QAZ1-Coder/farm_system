package com.example.service;

import com.example.entity.MerchantTransaction;
import com.example.entity.WithdrawalRecord;
import com.example.event.MessageEventPublisher;
import com.example.event.MessageEventType;
import com.example.mapper.MerchantMapper;
import com.example.mapper.MerchantTransactionMapper;
import com.example.mapper.WithdrawalRecordMapper;
import com.example.exception.CustomException;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WithdrawalService {

    @Resource
    private WithdrawalRecordMapper withdrawalRecordMapper;

    @Resource
    private MerchantMapper merchantMapper;

    @Resource
    private MerchantTransactionMapper merchantTransactionMapper;

    @Resource
    private MessageEventPublisher messageEventPublisher;

    public Map<String, Object> getMerchantBalance(Integer merchantId) {
        BigDecimal totalIncome = merchantTransactionMapper.sumIncomeByMerchantId(merchantId);
        if (totalIncome == null)
            totalIncome = BigDecimal.ZERO;

        BigDecimal withdrawn = withdrawalRecordMapper.sumTotalWithdrawByMerchantId(merchantId);
        if (withdrawn == null)
            withdrawn = BigDecimal.ZERO;

        BigDecimal available = totalIncome.subtract(withdrawn);

        Map<String, Object> result = new HashMap<>();
        result.put("totalIncome", totalIncome);
        result.put("withdrawn", withdrawn);
        result.put("available", available.compareTo(BigDecimal.ZERO) > 0 ? available : BigDecimal.ZERO);
        return result;
    }

    @Transactional
    public Map<String, Object> applyWithdrawal(Integer merchantId, WithdrawalRecord record) {
        if (record.getAmount() == null || record.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CustomException("提现金额必须大于0");
        }

        if (record.getAmount().compareTo(new BigDecimal("10")) < 0) {
            throw new CustomException("最低提现金额为10元");
        }

        String withdrawType = record.getWithdrawType();
        if (withdrawType == null || withdrawType.isEmpty()) {
            throw new CustomException("请选择提现方式");
        }

        switch (withdrawType.toUpperCase()) {
            case "BANK":
                if (record.getBankName() == null || record.getBankName().isEmpty()) {
                    throw new CustomException("请填写银行名称");
                }
                if (record.getBankCardNumb() == null || record.getBankCardNumb().isEmpty()) {
                    throw new CustomException("请填写银行卡号");
                }
                if (record.getCardHolderName() == null || record.getCardHolderName().isEmpty()) {
                    throw new CustomException("请填写持卡人姓名");
                }
                break;
            case "WECHAT":
                if (record.getWechatAccount() == null || record.getWechatAccount().isEmpty()) {
                    throw new CustomException("请填写微信号");
                }
                break;
            case "ALIPAY":
                if (record.getAlipayAccount() == null || record.getAlipayAccount().isEmpty()) {
                    throw new CustomException("请填写支付宝账号");
                }
                break;
            default:
                throw new CustomException("不支持的提现方式");
        }

        Map<String, Object> balance = getMerchantBalance(merchantId);
        BigDecimal available = (BigDecimal) balance.get("available");

        if (record.getAmount().compareTo(available) > 0) {
            throw new CustomException("提现金额超过可用余额，当前可用：¥" + available);
        }

        record.setMerchantId(merchantId);

        withdrawalRecordMapper.insert(record);

        try {
            com.example.entity.Merchant merchant = merchantMapper.findById(merchantId);
            String merchantName = merchant != null
                    ? (merchant.getShopName() != null ? merchant.getShopName() : merchant.getUsername())
                    : "未知商家";

            messageEventPublisher.publish(MessageEventType.WITHDRAWAL_AUDIT, Map.of(
                    "withdrawalId", record.getId(),
                    "merchantName", merchantName,
                    "amount", record.getAmount().toString(),
                    "merchantId", merchantId));
        } catch (Exception e) {
            // 消息发送失败不影响提现流程
        }

        MerchantTransaction transaction = new MerchantTransaction();
        transaction.setMerchantId(merchantId);
        transaction.setType("withdraw");
        transaction.setAmount(record.getAmount());
        transaction.setStatus("success");

        StringBuilder titleBuilder = new StringBuilder("提现-");
        switch (withdrawType.toUpperCase()) {
            case "BANK" -> titleBuilder.append("银行卡");
            case "WECHAT" -> titleBuilder.append("微信");
            case "ALIPAY" -> titleBuilder.append("支付宝");
        }
        transaction.setTitle(titleBuilder.toString());

        StringBuilder subtitleBuilder = new StringBuilder();
        switch (withdrawType.toUpperCase()) {
            case "BANK" -> subtitleBuilder.append(record.getBankName()).append(" ")
                    .append(maskCardNumber(record.getBankCardNumb()));
            case "WECHAT" -> subtitleBuilder.append("微信:").append(maskAccount(record.getWechatAccount()));
            case "ALIPAY" -> subtitleBuilder.append("支付宝:").append(maskAccount(record.getAlipayAccount()));
        }
        transaction.setSubtitle(subtitleBuilder.toString());

        transaction.setTransactionTime(new Date());
        transaction.setCreateTime(new Date());

        merchantTransactionMapper.insert(transaction);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "提现申请已提交成功，预计1-3个工作日到账");
        result.put("withdrawalId", record.getId());
        return result;
    }

    public List<WithdrawalRecord> getMerchantWithdrawals(Integer merchantId) {
        return withdrawalRecordMapper.findByMerchantId(merchantId);
    }

    public WithdrawalRecord getById(Integer id) {
        return withdrawalRecordMapper.findById(id);
    }

    private String maskCardNumber(String cardNo) {
        if (cardNo == null || cardNo.length() < 8)
            return "****";
        return cardNo.substring(0, 4) + "****" + cardNo.substring(cardNo.length() - 4);
    }

    private String maskAccount(String account) {
        if (account == null || account.length() < 4)
            return "****";
        int len = account.length();
        if (len <= 6) {
            return account.substring(0, 2) + "**";
        }
        return account.substring(0, 3) + "***" + account.substring(len - 3);
    }
}
