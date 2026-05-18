package com.example.service.impl;

import com.example.entity.Merchant;
import com.example.event.MessageEventPublisher;
import com.example.event.MessageEventType;
import com.example.mapper.MerchantMapper;
import com.example.service.MerchantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MerchantServiceImpl implements MerchantService {

    private static final Logger log = LoggerFactory.getLogger(MerchantServiceImpl.class);

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private MessageEventPublisher messageEventPublisher;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Merchant login(String username, String password) {
        Merchant merchant = merchantMapper.findByPhone(username);
        if (merchant != null && passwordEncoder.matches(password, merchant.getPassword())) {
            return merchant;
        }

        List<Merchant> merchants = merchantMapper.findByUsername(username);
        if (merchants != null && !merchants.isEmpty()) {
            merchant = merchants.get(0);
            if (passwordEncoder.matches(password, merchant.getPassword())) {
                return merchant;
            }
        }

        merchant = merchantMapper.findByEmail(username);
        if (merchant != null && passwordEncoder.matches(password, merchant.getPassword())) {
            return merchant;
        }

        return null;
    }

    @Override
    @Transactional
    public boolean register(Merchant merchant) {
        Merchant existingMerchant = merchantMapper.findByPhone(merchant.getPhone());
        if (existingMerchant != null) {
            return false;
        }

        merchant.setPassword(passwordEncoder.encode(merchant.getPassword()));
        merchant.setStatus("PENDING");
        merchant.setCreateTime(new Date());
        merchant.setUpdateTime(new Date());

        int result = merchantMapper.insert(merchant);
        if (result > 0) {
            try {
                Map<String, Object> params = new HashMap<>();
                params.put("merchantId", merchant.getId());
                params.put("shopName", merchant.getShopName());
                params.put("merchantName", merchant.getUsername());
                messageEventPublisher.publish(MessageEventType.MERCHANT_REGISTER_AUDIT, params);
            } catch (Exception e) {
                log.error("发送商家注册审核消息失败: {}", e.getMessage());
            }
            return true;
        }
        return false;
    }

    @Override
    public Merchant getMerchantById(Integer id) {
        return merchantMapper.findById(id);
    }

    @Override
    @Transactional
    public boolean updatePassword(Integer id, String oldPassword, String newPassword) {
        Merchant merchant = merchantMapper.findById(id);
        if (merchant != null && passwordEncoder.matches(oldPassword, merchant.getPassword())) {
            merchant.setPassword(passwordEncoder.encode(newPassword));
            merchant.setUpdateTime(new Date());
            return merchantMapper.updatePassword(merchant) > 0;
        }
        return false;
    }

    @Override
    @Transactional
    public boolean updateInfo(Merchant merchant) {
        merchant.setUpdateTime(new Date());
        return merchantMapper.updateInfo(merchant) > 0;
    }

    @Override
    public Merchant getMerchantByPhone(String phone) {
        return merchantMapper.findByPhone(phone);
    }

    @Override
    public Merchant findByUsername(String username) {
        List<Merchant> merchants = merchantMapper.findByUsername(username);
        return merchants != null && !merchants.isEmpty() ? merchants.get(0) : null;
    }

    @Override
    @Transactional
    public boolean resetPassword(String phone, String newPassword) {
        Merchant merchant = merchantMapper.findByPhone(phone);
        if (merchant != null) {
            merchant.setPassword(passwordEncoder.encode(newPassword));
            merchant.setUpdateTime(new Date());
            return merchantMapper.updatePassword(merchant) > 0;
        }
        return false;
    }

    @Override
    public List<Merchant> list(int page, int pageSize, String keyword, String status) {
        int offset = (page - 1) * pageSize;
        return merchantMapper.findAll(pageSize, offset, keyword, status);
    }

    @Override
    public Map<String, Integer> getStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", merchantMapper.count());
        stats.put("pending", merchantMapper.countByStatus("PENDING"));
        stats.put("active", merchantMapper.countByStatus("NORMAL"));
        return stats;
    }

    @Override
    @Transactional
    public boolean updateStatus(Integer id, String status, String rejectReason, String disableReason) {
        return merchantMapper.updateStatus(id, status, rejectReason, disableReason) > 0;
    }

    @Override
    public List<Merchant> getPendingMerchants() {
        return merchantMapper.findPendingMerchants();
    }

    @Override
    public int countPending() {
        return merchantMapper.countPending();
    }

    @Override
    public boolean checkShopNameExists(String shopName) {
        return merchantMapper.findByShopName(shopName) != null;
    }

    @Override
    public boolean checkPhoneExists(String phone) {
        return merchantMapper.findByPhone(phone) != null;
    }

    @Override
    public boolean checkEmailExists(String email) {
        return merchantMapper.findByEmail(email) != null;
    }

    @Override
    @Transactional
    public boolean updateMerchantStatusWithNotification(Integer id, String status, String rejectReason,
            String disableReason) {
        Merchant merchant = merchantMapper.findById(id);
        if (merchant == null) {
            return false;
        }

        String oldStatus = merchant.getStatus();
        boolean result = merchantMapper.updateStatus(id, status, rejectReason, disableReason) > 0;
        if (result) {
            log.info("商家状态更新成功 - 商家ID: {}, 新状态: {}, 邮箱: {}", id, status, merchant.getEmail());

            try {
                if ("NORMAL".equals(status)) {
                    if ("DISABLED".equals(oldStatus)) {
                        messageEventPublisher.publish(MessageEventType.MERCHANT_UNBANNED, Map.of(
                                "merchantId", id,
                                "email", merchant.getEmail() != null ? merchant.getEmail() : "",
                                "shopName", merchant.getShopName() != null ? merchant.getShopName() : "",
                                "username", merchant.getUsername() != null ? merchant.getUsername() : ""));
                    } else {
                        messageEventPublisher.publish(MessageEventType.MERCHANT_APPROVED, Map.of(
                                "merchantId", id,
                                "email", merchant.getEmail() != null ? merchant.getEmail() : "",
                                "shopName", merchant.getShopName() != null ? merchant.getShopName() : "",
                                "username", merchant.getUsername() != null ? merchant.getUsername() : ""));
                    }
                } else if ("REJECTED".equals(status)) {
                    messageEventPublisher.publish(MessageEventType.MERCHANT_REJECTED, Map.of(
                            "email", merchant.getEmail() != null ? merchant.getEmail() : "",
                            "shopName", merchant.getShopName() != null ? merchant.getShopName() : "",
                            "username", merchant.getUsername() != null ? merchant.getUsername() : "",
                            "reason", rejectReason != null ? rejectReason : "不符合平台规范"));
                } else if ("DISABLED".equals(status)) {
                    messageEventPublisher.publish(MessageEventType.MERCHANT_BANNED, Map.of(
                            "email", merchant.getEmail() != null ? merchant.getEmail() : "",
                            "shopName", merchant.getShopName() != null ? merchant.getShopName() : "",
                            "username", merchant.getUsername() != null ? merchant.getUsername() : "",
                            "reason", disableReason != null ? disableReason : "违反平台运营规范"));
                }
            } catch (Exception e) {
                log.warn("发送消息事件异常: {}", e.getMessage());
            }
        }
        return result;
    }
}