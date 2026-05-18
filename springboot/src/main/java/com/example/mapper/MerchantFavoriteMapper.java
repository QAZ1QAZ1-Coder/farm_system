package com.example.mapper;

import com.example.entity.MerchantFavorite;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface MerchantFavoriteMapper {
    void insert(MerchantFavorite merchantFavorite);

    void deleteByUserIdAndMerchantId(Integer userId, Integer merchantId);

    MerchantFavorite selectByUserIdAndMerchantId(Integer userId, Integer merchantId);

    List<MerchantFavorite> selectByUserId(Integer userId);

    int countByMerchantId(Integer merchantId);
}
