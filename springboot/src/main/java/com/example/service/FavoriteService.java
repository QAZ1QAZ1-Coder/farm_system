package com.example.service;

import com.example.entity.Favorite;
import com.example.exception.CustomException;
import com.example.mapper.FavoriteMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteService {
    
    @Resource
    private FavoriteMapper favoriteMapper;
    
    @Resource
    private GoodsService goodsService;
    
    /**
     * 添加收藏
     */
    public void add(Integer userId, Integer goodsId) {
        // 验证商品是否存在
        if (goodsService.selectById(goodsId) == null) {
            throw new CustomException("商品不存在");
        }
        
        // 校验收藏是否已存在
        if (favoriteMapper.selectByUserIdAndGoodsId(userId, goodsId) != null) {
            throw new CustomException("商品已收藏");
        }
        
        // 添加收藏
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setGoodsId(goodsId);
        favoriteMapper.insert(favorite);
    }
    
    /**
     * 删除收藏
     */
    public void delete(Integer userId, Integer goodsId) {
        // 校验收藏是否存在
        if (favoriteMapper.selectByUserIdAndGoodsId(userId, goodsId) == null) {
            throw new CustomException("收藏不存在");
        }
        
        // 删除收藏
        favoriteMapper.deleteByUserIdAndGoodsId(userId, goodsId);
    }
    
    /**
     * 校验收藏是否存在
     */
    public boolean exists(Integer userId, Integer goodsId) {
        return favoriteMapper.selectByUserIdAndGoodsId(userId, goodsId) != null;
    }
    
    /**
     * 查询用户的所有收藏
     */
    public List<Favorite> selectByUserId(Integer userId) {
        return favoriteMapper.selectByUserId(userId);
    }
}