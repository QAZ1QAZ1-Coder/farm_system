package com.example.controller;

import com.example.common.Result;
import com.example.entity.GoodsStock;
import com.example.service.GoodsStockService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/goodsStock")
public class GoodsStockController {
    @Resource
    private GoodsStockService goodsStockService;

    @PostMapping("/add")
    public Result add(@RequestBody GoodsStock goodsStock) {
        if (goodsStock.getGoodsId() == null && goodsStock.getGoodsName() != null) {
            goodsStock = goodsStockService.createGoodsIfNotExists(goodsStock);
        }
        goodsStockService.add(goodsStock);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        goodsStockService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody GoodsStock goodsStock) {
        if (goodsStock.getGoodsId() == null && goodsStock.getGoodsName() != null) {
            goodsStock = goodsStockService.createGoodsIfNotExists(goodsStock);
        }
        goodsStockService.updateById(goodsStock);
        return Result.success(goodsStock);
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        GoodsStock goodsStock = goodsStockService.selectById(id);
        return Result.success(goodsStock);
    }

    @GetMapping("/selectAll")
    public Result selectAll(GoodsStock goodsStock) {
        List<GoodsStock> list = goodsStockService.selectAll(goodsStock);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(GoodsStock goodsStock,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<GoodsStock> page = goodsStockService.selectPage(goodsStock, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/selectByMerchant")
    public Result selectByMerchant(@RequestAttribute("userId") Integer merchantId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        GoodsStock goodsStock = new GoodsStock();
        goodsStock.setMerchantId(merchantId);
        PageInfo<GoodsStock> page = goodsStockService.selectPage(goodsStock, pageNum, pageSize);
        return Result.success(page);
    }

    @PostMapping("/addByMerchant")
    public Result addByMerchant(@RequestAttribute("userId") Integer merchantId,
            @RequestBody GoodsStock goodsStock) {
        goodsStock.setMerchantId(merchantId);
        if (goodsStock.getGoodsId() == null && goodsStock.getGoodsName() != null) {
            goodsStock = goodsStockService.createGoodsIfNotExists(goodsStock);
        }
        goodsStockService.add(goodsStock);
        return Result.success();
    }

    @GetMapping("/merchant/selectAll")
    public Result merchantSelectAll(@RequestAttribute("userId") Integer merchantId, GoodsStock goodsStock) {
        goodsStock.setMerchantId(merchantId);
        List<GoodsStock> list = goodsStockService.selectAll(goodsStock);
        return Result.success(list);
    }

    @PostMapping("/merchant/add")
    public Result merchantAdd(@RequestAttribute("userId") Integer merchantId, @RequestBody GoodsStock goodsStock) {
        goodsStock.setMerchantId(merchantId);
        if (goodsStock.getUnitPrice() != null && goodsStock.getNum() != null) {
            goodsStock.setTotalAmount(goodsStock.getUnitPrice()
                    .multiply(new java.math.BigDecimal(goodsStock.getNum())));
        }
        if (goodsStock.getGoodsId() == null && goodsStock.getGoodsName() != null) {
            goodsStock = goodsStockService.createGoodsIfNotExists(goodsStock);
        }
        goodsStockService.add(goodsStock);
        return Result.success();
    }

    @PutMapping("/merchant/update")
    public Result merchantUpdateById(@RequestAttribute("userId") Integer merchantId,
            @RequestBody GoodsStock goodsStock) {
        if (goodsStock.getMerchantId() == null) {
            goodsStock.setMerchantId(merchantId);
        }
        if (goodsStock.getUnitPrice() != null && goodsStock.getNum() != null) {
            goodsStock.setTotalAmount(goodsStock.getUnitPrice()
                    .multiply(new java.math.BigDecimal(goodsStock.getNum())));
        }
        goodsStockService.updateById(goodsStock);
        return Result.success();
    }

    @DeleteMapping("/merchant/delete/{id}")
    public Result merchantDeleteById(@PathVariable Integer id) {
        goodsStockService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/merchant/latestByGoodsId")
    public Result merchantLatestByGoodsId(@RequestAttribute("userId") Integer merchantId,
            @RequestParam Integer goodsId) {
        GoodsStock latest = goodsStockService.selectLatestByGoodsId(goodsId, merchantId);
        return Result.success(latest);
    }

    @GetMapping("/merchant/selectPage")
    public Result merchantSelectPage(@RequestAttribute("userId") Integer merchantId,
            GoodsStock goodsStock,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        goodsStock.setMerchantId(merchantId);
        PageInfo<GoodsStock> page = goodsStockService.selectPage(goodsStock, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/merchant/statistics")
    public Result merchantStatistics(@RequestAttribute("userId") Integer merchantId) {
        Map<String, Object> statistics = goodsStockService.selectStatistics(merchantId);
        return Result.success(statistics);
    }
}
