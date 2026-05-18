package com.example.service;

import com.example.entity.MerchantWithdraw;
import com.example.event.MessageEventPublisher;
import com.example.event.MessageEventType;
import com.example.mapper.MerchantMapper;
import com.example.mapper.MerchantWithdrawMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MerchantWithdrawService {

    @Resource
    private MerchantWithdrawMapper merchantWithdrawMapper;

    @Resource
    private MerchantAccountService merchantAccountService;

    @Resource
    private MerchantTransactionService merchantTransactionService;

    @Resource
    private MessageEventPublisher messageEventPublisher;

    @Resource
    private MerchantMapper merchantMapper;

    @Resource
    private com.example.service.AdminMessageService adminMessageService;

    /**
     * 根据商家ID获取提现申请列表
     */
    public List<MerchantWithdraw> getByMerchantId(Integer merchantId) {
        return merchantWithdrawMapper.getByMerchantId(merchantId);
    }

    /**
     * 创建提现申请
     */
    @Transactional
    public boolean create(MerchantWithdraw withdraw) {
        System.out.println("\n=== 开始创建提现申请 ===");
        System.out.println("商家ID: " + withdraw.getMerchantId());
        System.out.println("提现金额: " + withdraw.getAmount());
        System.out.println("提现方式: " + withdraw.getWithdrawType());

        // 1. 使用交易记录计算实际可用余额（与前端显示一致）
        BigDecimal totalIncome = merchantTransactionService.getTotalIncomeByMerchantId(withdraw.getMerchantId());
        BigDecimal totalWithdraw = merchantTransactionService.getTotalWithdrawByMerchantId(withdraw.getMerchantId());
        BigDecimal actualAvailableBalance = totalIncome.subtract(totalWithdraw);

        System.out.println("💰 余额验证:");
        System.out.println("   总收入: " + totalIncome);
        System.out.println("   已提现/冻结: " + totalWithdraw);
        System.out.println("   实际可用: " + actualAvailableBalance);
        System.out.println("   申请金额: " + withdraw.getAmount());

        if (withdraw.getAmount().compareTo(actualAvailableBalance) > 0) {
            System.err.println("❌ 余额不足！可用: " + actualAvailableBalance + ", 申请: " + withdraw.getAmount());
            return false;
        }
        System.out.println("✅ 余额验证通过");

        // 2. 创建提现申请
        withdraw.setStatus("pending");
        boolean createSuccess = merchantWithdrawMapper.create(withdraw) > 0;
        if (!createSuccess) {
            System.err.println("❌ 创建提现记录失败");
            return false;
        }
        System.out.println("✅ 提现记录创建成功, ID=" + withdraw.getId());

        // 3. 创建交易记录（状态为frozen，表示已冻结）
        com.example.entity.MerchantTransaction transaction = new com.example.entity.MerchantTransaction();
        transaction.setMerchantId(withdraw.getMerchantId());
        transaction.setType("withdraw");
        transaction.setAmount(withdraw.getAmount().negate()); // 负数表示扣减
        transaction.setStatus("frozen"); // 冻结状态
        transaction.setWithdrawType(withdraw.getWithdrawType());

        String withdrawType = withdraw.getWithdrawType();
        if ("wechat".equals(withdrawType)) {
            transaction.setTitle("提现到微信（待审核）");
            String account = withdraw.getWechatAccount() != null ? withdraw.getWechatAccount() : "";
            transaction.setSubtitle(
                    "微信号: " + (account.length() > 4 ? "****" + account.substring(account.length() - 4) : account));
        } else if ("alipay".equals(withdrawType)) {
            transaction.setTitle("提现到支付宝（待审核）");
            String account = withdraw.getAlipayAccount() != null ? withdraw.getAlipayAccount() : "";
            transaction.setSubtitle(
                    "支付宝: " + (account.length() > 4 ? "****" + account.substring(account.length() - 4) : account));
        } else {
            transaction.setTitle("提现到银行卡（待审核）");
            String bankName = withdraw.getBankName() != null ? withdraw.getBankName() : "未知银行";
            String cardNumber = withdraw.getBankCardNumber() != null ? withdraw.getBankCardNumber() : "";
            transaction.setSubtitle(bankName + " (****"
                    + (cardNumber.length() > 4 ? cardNumber.substring(cardNumber.length() - 4) : cardNumber) + ")");
        }

        transaction
                .setTransactionTime(withdraw.getApplyTime() != null ? withdraw.getApplyTime() : new java.util.Date());
        merchantTransactionService.create(transaction);

        System.out.println("✅ 冻结交易记录创建成功, ID=" + transaction.getId());

        // 4. 发送消息给商家
        try {
            messageEventPublisher.publish(MessageEventType.WITHDRAWAL_APPLIED, java.util.Map.of(
                    "merchantId", withdraw.getMerchantId(),
                    "amount", withdraw.getAmount().toPlainString()));
            System.out.println("✅ 已发送提现申请通知给商家");
        } catch (Exception e) {
            System.err.println("⚠️ 发送商家通知失败: " + e.getMessage());
        }

        // 5. 发送审核消息给管理员（直接调用服务，确保成功）
        try {
            com.example.entity.Merchant merchant = merchantMapper.findById(withdraw.getMerchantId());
            String merchantName = merchant != null
                    ? (merchant.getShopName() != null ? merchant.getShopName() : merchant.getUsername())
                    : "未知商家";

            // 直接调用AdminMessageService发送消息
            adminMessageService.sendWithdrawalAudit(withdraw.getId(), merchantName,
                    withdraw.getAmount().toPlainString(), withdraw.getMerchantId());
            System.out.println("✅ 已发送提现审核消息给管理员");
        } catch (Exception e) {
            System.err.println("⚠️ 发送管理员审核消息失败: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== ✅ 提现申请完成（金额已冻结）===\n");
        return true;
    }

    /**
     * 更新提现状态
     */
    @Transactional
    public boolean updateStatus(Integer id, String status, String failReason) {
        System.out.println("\n=== 开始处理提现审核 ===");
        System.out.println("提现ID: " + id);
        System.out.println("目标状态: " + status);

        MerchantWithdraw withdraw = merchantWithdrawMapper.getById(id);
        if (withdraw == null) {
            System.err.println("❌ 提现记录不存在: " + id);
            return false;
        }

        boolean updateSuccess = merchantWithdrawMapper.updateStatus(id, status, failReason) > 0;
        if (!updateSuccess) {
            System.err.println("❌ 更新提现状态失败");
            return false;
        }
        System.out.println("✅ 提现记录状态已更新为: " + status);

        if ("approved".equals(status)) {
            try {
                System.out.println("📝 处理审核通过逻辑...");

                // 查找对应的冻结交易记录并更新为success
                List<com.example.entity.MerchantTransaction> frozenTransactions = merchantTransactionService
                        .findByMerchantIdAndType(withdraw.getMerchantId(), "withdraw");

                boolean txUpdated = false;
                for (com.example.entity.MerchantTransaction tx : frozenTransactions) {
                    if (("frozen".equals(tx.getStatus()) || "pending".equals(tx.getStatus())) &&
                            tx.getAmount().abs().compareTo(withdraw.getAmount()) == 0) {
                        merchantTransactionService.updateStatus(tx.getId(), "success");
                        txUpdated = true;
                        System.out.println("✅ 交易记录已更新为成功, TX_ID=" + tx.getId());
                        break;
                    }
                }

                if (!txUpdated) {
                    System.out.println("⚠️ 未找到匹配的冻结交易记录，但继续处理");
                }

                // 发送审核通过消息给商家
                messageEventPublisher.publish(MessageEventType.WITHDRAWAL_APPROVED, java.util.Map.of(
                        "merchantId", withdraw.getMerchantId(),
                        "amount", withdraw.getAmount().toPlainString()));
                System.out.println("✅ 已发送审核通过通知给商家");

            } catch (Exception e) {
                System.err.println("⚠️ 提现通过处理失败: " + e.getMessage());
                e.printStackTrace();
            }
        } else if ("rejected".equals(status) || "failed".equals(status)) {
            try {
                System.out.println("📝 处理审核拒绝/失败逻辑...");

                // 查找对应的冻结交易记录并更新为failed（金额自动返还）
                List<com.example.entity.MerchantTransaction> frozenTransactions = merchantTransactionService
                        .findByMerchantIdAndType(withdraw.getMerchantId(), "withdraw");

                boolean txUpdated = false;
                for (com.example.entity.MerchantTransaction tx : frozenTransactions) {
                    if (("frozen".equals(tx.getStatus()) || "pending".equals(tx.getStatus())) &&
                            tx.getAmount().abs().compareTo(withdraw.getAmount()) == 0) {
                        // 更新状态为cancelled（表示已取消，金额返还），并保存失败原因
                        merchantTransactionService.updateStatusWithReason(tx.getId(), "cancelled", failReason);
                        txUpdated = true;
                        System.out.println("✅ 交易记录已取消（金额返还）, TX_ID=" + tx.getId());
                        break;
                    }
                }

                if (!txUpdated) {
                    System.out.println("⚠️ 未找到匹配的冻结交易记录");
                }

                // 发送审核拒绝消息给商家
                String reason = failReason != null ? failReason : "管理员拒绝";
                messageEventPublisher.publish(MessageEventType.WITHDRAWAL_REJECTED, java.util.Map.of(
                        "merchantId", withdraw.getMerchantId(),
                        "amount", withdraw.getAmount().toPlainString(),
                        "reason", reason));
                System.out.println("✅ 已发送审核拒绝通知给商家, 原因: " + reason);

            } catch (Exception e) {
                System.err.println("⚠️ 提现拒绝处理失败: " + e.getMessage());
                e.printStackTrace();
            }
        }

        System.out.println("=== ✅ 提现审核处理完成 ===\n");
        return true;
    }

    /**
     * 根据ID获取提现申请
     */
    public MerchantWithdraw getById(Integer id) {
        return merchantWithdrawMapper.getById(id);
    }

    /**
     * 获取所有提现申请（管理员用）
     */
    public List<MerchantWithdraw> getAll() {
        return merchantWithdrawMapper.getAll();
    }

    /**
     * 根据状态获取提现申请列表
     */
    public List<MerchantWithdraw> getByStatus(String status) {
        return merchantWithdrawMapper.getByStatus(status);
    }
}
