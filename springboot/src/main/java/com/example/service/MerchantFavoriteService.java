package com.example.service;

import com.example.entity.MerchantFavorite;
import com.example.exception.CustomException;
import com.example.mapper.MerchantFavoriteMapper;
import com.example.mapper.MerchantMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Service
public class MerchantFavoriteService {

    @Resource
    private MerchantFavoriteMapper merchantFavoriteMapper;

    @Resource
    private MerchantMapper merchantMapper;

    public void add(Integer userId, Integer merchantId, String shopName, String logo) {
        if (merchantMapper.findById(merchantId) == null) {
            throw new CustomException("商家不存在");
        }

        if (merchantFavoriteMapper.selectByUserIdAndMerchantId(userId, merchantId) != null) {
            throw new CustomException("已关注该店铺");
        }

        MerchantFavorite favorite = new MerchantFavorite();
        favorite.setUserId(userId);
        favorite.setMerchantId(merchantId);
        favorite.setShopName(shopName);
        favorite.setLogo(logo);
        favorite.setCreateTime(java.time.LocalDateTime.now());
        merchantFavoriteMapper.insert(favorite);
    }

    public void delete(Integer userId, Integer merchantId) {
        if (merchantFavoriteMapper.selectByUserIdAndMerchantId(userId, merchantId) == null) {
            throw new CustomException("未关注该店铺");
        }
        merchantFavoriteMapper.deleteByUserIdAndMerchantId(userId, merchantId);
    }

    public boolean exists(Integer userId, Integer merchantId) {
        return merchantFavoriteMapper.selectByUserIdAndMerchantId(userId, merchantId) != null;
    }

    public List<Map<String, Object>> selectByUserId(Integer userId) {
        List<MerchantFavorite> favorites = merchantFavoriteMapper.selectByUserId(userId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (MerchantFavorite favorite : favorites) {
            Map<String, Object> shopInfo = new HashMap<>();
            shopInfo.put("id", favorite.getId());
            shopInfo.put("merchantId", favorite.getMerchantId());
            shopInfo.put("createTime", favorite.getCreateTime());

            com.example.entity.Merchant merchant = merchantMapper.findById(favorite.getMerchantId());
            if (merchant != null) {
                shopInfo.put("shopName", merchant.getShopName());
                shopInfo.put("logo", merchant.getLogo() != null ? merchant.getLogo() : favorite.getLogo());
                shopInfo.put("description", merchant.getDescription());
                shopInfo.put("level", merchant.getLevel());
            } else {
                shopInfo.put("shopName", favorite.getShopName());
                shopInfo.put("logo", favorite.getLogo());
                shopInfo.put("description", "");
                shopInfo.put("level", 1);
            }

            result.add(shopInfo);
        }

        return result;
    }

    public int countByMerchantId(Integer merchantId) {
        return merchantFavoriteMapper.countByMerchantId(merchantId);
    }
}
