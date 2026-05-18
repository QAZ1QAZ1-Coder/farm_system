package com.example.service;

import com.example.entity.Merchant;

import java.util.List;
import java.util.Map;

public interface MerchantService {
    Merchant login(String username, String password);

    boolean register(Merchant merchant);

    Merchant getMerchantById(Integer id);

    boolean updatePassword(Integer id, String oldPassword, String newPassword);

    boolean updateInfo(Merchant merchant);

    Merchant getMerchantByPhone(String phone);

    Merchant findByUsername(String username);

    boolean resetPassword(String phone, String newPassword);

    // 管理员方法
    List<Merchant> list(int page, int pageSize, String keyword, String status);

    Map<String, Integer> getStats();

    boolean updateStatus(Integer id, String status, String rejectReason, String disableReason);

    List<Merchant> getPendingMerchants();

    int countPending();

    boolean checkShopNameExists(String shopName);

    boolean checkPhoneExists(String phone);

    boolean checkEmailExists(String email);

    boolean updateMerchantStatusWithNotification(Integer id, String status, String rejectReason, String disableReason);
}