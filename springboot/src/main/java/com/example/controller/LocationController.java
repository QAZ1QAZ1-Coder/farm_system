package com.example.controller;

import com.example.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * 定位服务控制器
 * 提供逆地理编码代理服务，解决前端CORS问题
 */
@RestController
@RequestMapping("/location")
public class LocationController {

    private static final Logger log = LoggerFactory.getLogger(LocationController.class);

    @Value("${tencent.map.key}")
    private String tencentMapKey;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 逆地理编码 - 根据经纬度获取地址
     * GET /api/location/reverse?lat=30.44&lng=104.04
     */
    @GetMapping("/reverse")
    public Result reverseGeocode(
            @RequestParam Double lat,
            @RequestParam Double lng) {
        try {
            log.debug("===== 逆地理编码请求 ===== 纬度: {}, 经度: {}", lat, lng);
            
            // 构建腾讯地图API请求URL
            String url = String.format(
                "https://apis.map.qq.com/ws/geocoder/v1/?location=%s,%s&key=%s&get_poi=0",
                lat, lng, tencentMapKey
            );
            
            // 发送请求
            String response = restTemplate.getForObject(url, String.class);
            log.debug("腾讯地图响应: {}", response);
            
            // 解析响应
            JsonNode root = objectMapper.readTree(response);
            int status = root.path("status").asInt();
            
            if (status == 0) {
                JsonNode result = root.path("result");
                JsonNode addressComponent = result.path("address_component");
                
                // 获取城市和区县
                String city = addressComponent.path("city").asText("");
                String district = addressComponent.path("district").asText("");
                String province = addressComponent.path("province").asText("");
                
                // 优先返回城市+区县
                String address;
                if (!city.isEmpty() || !district.isEmpty()) {
                    address = city + district;
                } else if (!province.isEmpty()) {
                    address = province;
                } else {
                    // 使用完整地址
                    address = result.path("formatted_address").asText("定位成功");
                }
                
                log.debug("解析后的地址: {}", address);
                return Result.success(address);
            } else {
                String message = root.path("message").asText("逆地理编码失败");
                log.warn("腾讯地图API错误: {}", message);
                return Result.success("定位成功");
            }
            
        } catch (Exception e) {
            log.error("逆地理编码异常: {}", e.getMessage(), e);
            // 降级处理：返回经纬度
            return Result.success(String.format("%.2f, %.2f", lat, lng));
        }
    }
}
