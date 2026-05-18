package com.example.controller;

import com.example.common.Result;
import com.example.entity.MerchantFavorite;
import com.example.service.MerchantFavoriteService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/merchant/favorite")
public class MerchantFavoriteController {
    
    @Resource
    private MerchantFavoriteService merchantFavoriteService;
    
    @PostMapping("/add")
    public Result add(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        Integer merchantId = Integer.valueOf(request.get("merchantId").toString());
        String shopName = request.get("shopName") != null ? request.get("shopName").toString() : "";
        String logo = request.get("logo") != null ? request.get("logo").toString() : "";
        
        merchantFavoriteService.add(userId, merchantId, shopName, logo);
        return Result.success();
    }
    
    @DeleteMapping("/remove")
    public Result delete(@RequestParam Integer merchantId, HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        merchantFavoriteService.delete(userId, merchantId);
        return Result.success();
    }
    
    @GetMapping("/check")
    public Result check(@RequestParam Integer merchantId, HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        boolean exists = merchantFavoriteService.exists(userId, merchantId);
        return Result.success(exists);
    }
    
    @GetMapping("/list")
    public Result list(HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        List<Map<String, Object>> favorites = merchantFavoriteService.selectByUserId(userId);
        return Result.success(favorites);
    }
}
