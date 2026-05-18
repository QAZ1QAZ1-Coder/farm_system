package com.example.controller;

import com.example.common.Result;
import com.example.entity.Favorite;
import com.example.service.FavoriteService;
import com.example.service.GoodsService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/favorite")
public class FavoriteController {
    
    @Resource
    private FavoriteService favoriteService;
    
    @Resource
    private GoodsService goodsService;
    
    /**
     * 添加收藏
     */
    @PostMapping("/add")
    public Result add(@RequestBody Map<String, Integer> request, HttpServletRequest httpRequest) {
        Integer goodsId = request.get("goodsId");
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        
        favoriteService.add(userId, goodsId);
        return Result.success();
    }
    
    /**
     * 删除收藏
     */
    @DeleteMapping("/delete/{goodsId}")
    public Result delete(@PathVariable Integer goodsId, HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        
        favoriteService.delete(userId, goodsId);
        return Result.success();
    }
    
    /**
     * 校验收藏是否存在
     */
    @GetMapping("/exists/{goodsId}")
    public Result exists(@PathVariable Integer goodsId, HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        
        boolean exists = favoriteService.exists(userId, goodsId);
        return Result.success(exists);
    }
    
    /**
     * 查询用户的所有收藏
     */
    @GetMapping("/selectByUserId")
    public Result selectByUserId(HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        
        List<Favorite> favorites = favoriteService.selectByUserId(userId);
        // 为每个收藏添加商品信息
        List<Map<String, Object>> result = favorites.stream().map(favorite -> {
            Map<String, Object> map = Map.of(
                "id", favorite.getId(),
                "goodsId", favorite.getGoodsId(),
                "createTime", favorite.getCreateTime(),
                "goods", goodsService.selectById(favorite.getGoodsId())
            );
            return map;
        }).toList();
        
        return Result.success(result);
    }
}