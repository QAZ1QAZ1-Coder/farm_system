package com.example.controller;

import com.example.common.Result;
import com.example.entity.Goods;
import com.example.entity.Merchant;
import com.example.event.MessageEventPublisher;
import com.example.event.MessageEventType;
import com.example.service.GoodsService;
import com.example.service.MerchantService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/goods")
public class GoodsController {
    private static final Logger log = LoggerFactory.getLogger(GoodsController.class);
    @Resource
    private GoodsService goodsService;

    @Resource
    private MerchantService merchantService;

    @Resource
    private MessageEventPublisher messageEventPublisher;

    /**
     * 获取商品列表（小程序专用）- 修复搜索功能
     */
    @GetMapping("/list")
    public Result getGoodsList(@RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Goods query = new Goods();
        query.setStatus("ON_SALE");
        query.setExcludeDisabledMerchant(true);
        if (categoryId != null) {
            query.setCategoryId(categoryId);
        }
        if (name != null && !name.trim().isEmpty()) {
            query.setName(name.trim());
        }
        PageInfo<Goods> page = goodsService.selectPage(query, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/detail/{id}")
    public Result getGoodsDetail(@PathVariable Integer id) {
        Goods goods = goodsService.selectById(id);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        if ("DISABLED".equals(goods.getMerchantStatus())) {
            return Result.error("403", "该店铺已被平台暂停营业");
        }
        if (!"ON_SALE".equals(goods.getStatus())) {
            return Result.error("403", "该商品已下架");
        }
        return Result.success(goods);
    }

    // 以下原有方法保持不变
    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Goods goods, @RequestAttribute("userId") Integer userId,
            @RequestAttribute("role") String role) {
        if (!"MERCHANT".equals(role)) {
            return Result.error("无权添加商品，仅商家可操作");
        }
        goods.setMerchantId(userId);
        goodsService.add(goods);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Integer userId = (Integer) request.getAttribute("userId");

        if ("MERCHANT".equals(role) || "merchant".equals(role)) {
            Goods goods = goodsService.selectById(id);
            if (goods == null) {
                return Result.error("商品不存在");
            }
            if (!goods.getMerchantId().equals(userId)) {
                return Result.error("无权删除其他商家的商品");
            }
        }

        goodsService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Goods goods, @RequestAttribute("userId") Integer userId,
            @RequestAttribute("role") String role) {
        if ("MERCHANT".equals(role)) {
            Goods existing = goodsService.selectById(goods.getId());
            if (existing == null) {
                return Result.error("商品不存在");
            }
            if (!existing.getMerchantId().equals(userId)) {
                return Result.error("无权修改其他商家的商品");
            }
        } else if (!"ADMIN".equals(role)) {
            return Result.error("无权修改商品");
        }

        Goods existingGoods = goodsService.selectById(goods.getId());
        if (existingGoods != null) {
            String oldStatus = existingGoods.getStatus();
            String newStatus = goods.getStatus();

            if (goods.getName() == null)
                goods.setName(existingGoods.getName());
            if (goods.getImg() == null)
                goods.setImg(existingGoods.getImg());
            if (goods.getImg1() == null)
                goods.setImg1(existingGoods.getImg1());
            if (goods.getImg2() == null)
                goods.setImg2(existingGoods.getImg2());
            if (goods.getDescr() == null)
                goods.setDescr(existingGoods.getDescr());
            if (goods.getSpecials() == null)
                goods.setSpecials(existingGoods.getSpecials());
            if (goods.getPrice() == null)
                goods.setPrice(existingGoods.getPrice());
            if (goods.getUnit() == null)
                goods.setUnit(existingGoods.getUnit());
            if (goods.getStore() == null)
                goods.setStore(existingGoods.getStore());
            if (goods.getShipFee() == null)
                goods.setShipFee(existingGoods.getShipFee());
            if (goods.getCategoryId() == null)
                goods.setCategoryId(existingGoods.getCategoryId());
            if (goods.getMerchantId() == null)
                goods.setMerchantId(existingGoods.getMerchantId());
            if (goods.getSold() == null)
                goods.setSold(existingGoods.getSold());
            if (goods.getStatus() == null)
                goods.setStatus(existingGoods.getStatus());

            goodsService.updateById(goods);

            if ("PENDING_REVIEW".equals(oldStatus) &&
                    ("ON_SALE".equals(newStatus) || "REJECTED".equals(newStatus))) {
                try {
                    boolean approved = "ON_SALE".equals(newStatus);
                    String reason = approved ? null : "不符合平台规范";
                    String eventType = approved ? MessageEventType.GOODS_APPROVED : MessageEventType.GOODS_REJECTED;
                    java.util.Map<String, Object> data = new java.util.HashMap<>();
                    data.put("merchantId", existingGoods.getMerchantId());
                    data.put("goodsName", existingGoods.getName());
                    if (!approved)
                        data.put("reason", reason);
                    messageEventPublisher.publish(eventType, data);
                    log.info("✅ 已发送商品审核消息给商家: {}", existingGoods.getName());
                } catch (Exception e) {
                    log.warn("发送商品审核消息失败: {}", e.getMessage());
                }
            }
        } else {
            goodsService.updateById(goods);
        }
        return Result.success();
    }

    /**
     * 根据id查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Goods goods = goodsService.selectById(id);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        if ("DISABLED".equals(goods.getMerchantStatus())) {
            return Result.error("403", "该店铺已被平台暂停营业");
        }
        return Result.success(goods);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Goods goods) {
        if (goods.getStatus() == null || goods.getStatus().isEmpty()) {
            goods.setStatus("ON_SALE");
        }
        goods.setExcludeDisabledMerchant(true);
        List<Goods> list = goodsService.selectAll(goods);
        return Result.success(list);
    }

    /**
     * 获取商品统计数据（按状态分组）
     */
    @GetMapping("/stats")
    public Result getGoodsStats() {
        Goods queryAll = new Goods();
        queryAll.setExcludeDisabledMerchant(true);
        List<Goods> allGoods = goodsService.selectAll(queryAll);

        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        int total = allGoods.size();
        int pending = 0;
        int approved = 0;
        int rejected = 0;
        int offSale = 0;
        int other = 0;

        for (Goods goods : allGoods) {
            String status = goods.getStatus();
            if (status == null || status.trim().isEmpty()) {
                other++;
                continue;
            }

            status = status.trim().toUpperCase();
            switch (status) {
                case "PENDING_REVIEW":
                case "PENDING":
                    pending++;
                    break;
                case "ON_SALE":
                    approved++;
                    break;
                case "REJECTED":
                    rejected++;
                    break;
                case "OFF_SALE":
                    offSale++;
                    break;
                default:
                    other++;
                    break;
            }
        }

        stats.put("total", total);
        stats.put("pending", pending);
        stats.put("approved", approved);
        stats.put("rejected", rejected);
        stats.put("offSale", offSale);
        stats.put("other", other);

        log.info("商品统计数据: 总数={}, 待审核={}, 已通过={}, 已拒绝={}, 已下架={}, 其他={}",
                total, pending, approved, rejected, offSale, other);

        return Result.success(stats);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(required = false) String searchKeyword,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String shopName,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortOrder) {
        Goods goods = new Goods();
        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            goods.setName(searchKeyword.trim());
            goods.setShopName(searchKeyword.trim());
        }
        if (name != null && !name.trim().isEmpty()) {
            goods.setName(name.trim());
        }
        if (shopName != null && !shopName.trim().isEmpty()) {
            goods.setShopName(shopName.trim());
        }
        if (categoryId != null) {
            goods.setCategoryId(categoryId);
        }
        if (status != null && !status.isEmpty()) {
            goods.setStatus(status);
        }
        goods.setExcludeDisabledMerchant(true);
        if (sortBy != null && !sortBy.isEmpty()) {
            goods.setSortBy(sortBy);
        }
        PageInfo<Goods> page = goodsService.selectPage(goods, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 商家查询自己的商品列表
     */
    @GetMapping("/selectByMerchant")
    public Result selectByMerchant(@RequestAttribute("userId") Integer merchantId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Goods goods = new Goods();
        goods.setMerchantId(merchantId);
        if (name != null && !name.trim().isEmpty()) {
            goods.setName(name.trim());
        }
        if (categoryId != null) {
            goods.setCategoryId(categoryId);
        }
        if (status != null && !status.isEmpty()) {
            goods.setStatus(status);
        }

        PageInfo<Goods> page = goodsService.selectByMerchant(goods, pageNum, pageSize, sortBy);
        return Result.success(page);
    }

    /**
     * 根据商家ID获取商品列表（用于前端旗舰店页面）
     */
    @GetMapping("/byMerchant/{merchantId}")
    public Result getGoodsByMerchant(@PathVariable Integer merchantId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 校验商家状态
        Merchant merchant = merchantService.getMerchantById(merchantId);
        if (merchant == null) {
            return Result.error("商家不存在");
        }
        if ("DISABLED".equals(merchant.getStatus())) {
            return Result.error("403", "该店铺已被平台暂停营业");
        }

        Goods goods = new Goods();
        goods.setMerchantId(merchantId);
        goods.setStatus(status != null && !status.isEmpty() ? status : "ON_SALE");
        if (name != null && !name.trim().isEmpty()) {
            goods.setName(name.trim());
        }
        if (categoryId != null) {
            goods.setCategoryId(categoryId);
        }

        PageInfo<Goods> page = goodsService.selectByMerchant(goods, pageNum, pageSize, sortBy);
        return Result.success(page);
    }
}