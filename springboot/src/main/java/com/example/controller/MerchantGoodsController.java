package com.example.controller;

import com.example.common.Result;
import com.example.entity.Goods;
import com.example.entity.Message;
import com.example.event.MessageEventPublisher;
import com.example.service.CategoryService;
import com.example.service.GoodsService;
import com.example.service.MessageService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/merchant/goods")
public class MerchantGoodsController {
    @Resource
    private GoodsService goodsService;
    @Resource
    private MessageService messageService;
    @Resource
    private CategoryService categoryService;
    @Resource
    private MessageEventPublisher messageEventPublisher;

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

    @GetMapping("/inventory-warning")
    public Result getInventoryWarning(@RequestAttribute("userId") Integer id) {
        java.util.List<Goods> warningList = goodsService.getLowStockByMerchant(id);
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("list", warningList);
        result.put("total", warningList != null ? warningList.size() : 0);
        return Result.success(result);
    }

    @GetMapping("/counts")
    public Result getGoodsCounts(@RequestAttribute("userId") Integer merchantId) {
        int total = goodsService.countByMerchantId(merchantId);
        int onSale = goodsService.countByMerchantAndStatus(merchantId, "ON_SALE");
        int pendingReview = goodsService.countByMerchantAndStatus(merchantId, "PENDING_REVIEW");
        int offSale = goodsService.countByMerchantAndStatus(merchantId, "OFF_SALE");
        int draft = goodsService.countByMerchantAndStatus(merchantId, "DRAFT");

        java.util.List<Goods> onSaleGoods = goodsService.selectByMerchantIdAndStatus(merchantId, "ON_SALE");
        int selling = 0;
        if (onSaleGoods != null) {
            for (Goods g : onSaleGoods) {
                if (g.getStore() != null && g.getStore() > 0) {
                    selling++;
                }
            }
        }

        java.util.Map<String, Object> counts = new java.util.HashMap<>();
        counts.put("total", total);
        counts.put("onSale", onSale);
        counts.put("pendingReview", pendingReview);
        counts.put("offSale", offSale);
        counts.put("draft", draft);
        counts.put("selling", selling);
        return Result.success(counts);
    }

    @PostMapping("/add")
    public Result add(@RequestAttribute("userId") Integer merchantId, @RequestBody Goods goods) {
        if (goods.getCategoryId() == null) {
            return Result.error("请选择商品分类");
        }
        if (!categoryService.isActiveCategory(goods.getCategoryId())) {
            return Result.error("所选分类不存在或已停用，请重新选择");
        }
        goods.setMerchantId(merchantId);

        String status = goods.getStatus();
        if (status == null || status.isEmpty() || !status.equals("DRAFT")) {
            goods.setStatus("PENDING_REVIEW");
        }

        goodsService.add(goods);

        if ("PENDING_REVIEW".equals(goods.getStatus())) {
            String merchantName = goods.getShopName() != null ? goods.getShopName() : "商家" + merchantId;
            messageEventPublisher.publish(com.example.event.MessageEventType.GOODS_AUDIT, java.util.Map.of(
                    "goodsId", goods.getId(),
                    "goodsName", goods.getName(),
                    "merchantName", merchantName,
                    "merchantId", merchantId));
        }

        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestAttribute("userId") Integer merchantId, @RequestBody Goods goods) {
        Goods existingGoods = goodsService.selectById(goods.getId());
        if (existingGoods == null) {
            return Result.error("商品不存在");
        }
        if (!existingGoods.getMerchantId().equals(merchantId)) {
            return Result.error("无权操作该商品");
        }
        if (goods.getCategoryId() != null && !categoryService.isActiveCategory(goods.getCategoryId())) {
            return Result.error("所选分类不存在或已停用，请重新选择");
        }

        String oldStatus = existingGoods.getStatus();
        goods.setMerchantId(merchantId);
        goodsService.updateById(goods);

        if ("PENDING_REVIEW".equals(goods.getStatus()) && !"PENDING_REVIEW".equals(oldStatus)) {
            String merchantName = existingGoods.getShopName() != null ? existingGoods.getShopName() : "商家" + merchantId;
            messageEventPublisher.publish(com.example.event.MessageEventType.GOODS_MODIFY_AUDIT, java.util.Map.of(
                    "goodsId", goods.getId(),
                    "goodsName", goods.getName() != null ? goods.getName() : existingGoods.getName(),
                    "merchantName", merchantName,
                    "merchantId", merchantId,
                    "modifyType", "基本信息"));
        }

        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id, @RequestAttribute("userId") Integer merchantId) {
        Goods existingGoods = goodsService.selectById(id);
        if (existingGoods == null) {
            return Result.error("商品不存在");
        }
        if (!existingGoods.getMerchantId().equals(merchantId)) {
            return Result.error("无权操作该商品");
        }

        goodsService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id, @RequestAttribute("userId") Integer merchantId) {
        Goods goods = goodsService.selectById(id);
        if (goods != null && !goods.getMerchantId().equals(merchantId)) {
            return Result.error("无权访问该商品");
        }
        return Result.success(goods);
    }
}
