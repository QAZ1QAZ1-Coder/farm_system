package com.example.mapper;

import com.example.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FavoriteMapper {
    // 添加收藏
    void insert(Favorite favorite);
    
    // 删除收藏
    void deleteByUserIdAndGoodsId(Integer userId, Integer goodsId);
    
    // 校验收藏是否存在
    Favorite selectByUserIdAndGoodsId(Integer userId, Integer goodsId);
    
    // 查询用户的所有收藏
    List<Favorite> selectByUserId(Integer userId);
}