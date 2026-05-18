package com.example.service;

import com.example.entity.Goods;
import com.example.entity.GoodsStock;
import com.example.entity.MerchantTransaction;
import com.example.mapper.GoodsMapper;
import com.example.mapper.GoodsStockMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class GoodsStockService {

    @Resource
    private GoodsStockMapper goodsStockMapper;

    @Resource
    private GoodsService goodsService;

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private MerchantTransactionService merchantTransactionService;

    @Transactional
    public GoodsStock createGoodsIfNotExists(GoodsStock goodsStock) {
        Goods query = new Goods();
        query.setName(goodsStock.getGoodsName());
        List<Goods> existingGoods = goodsService.selectAll(query);

        if (existingGoods.isEmpty()) {
            Goods newGoods = new Goods();
            newGoods.setName(goodsStock.getGoodsName());
            newGoods.setStore(0);
            newGoods.setUnit("斤");
            goodsService.add(newGoods);
            goodsStock.setGoodsId(newGoods.getId());
        } else {
            goodsStock.setGoodsId(existingGoods.get(0).getId());
        }

        return goodsStock;
    }

    @Transactional
    public void add(GoodsStock goodsStock) {
        if (goodsStock.getNum() == null) {
            throw new RuntimeException("进货数量不能为空");
        }

        if (goodsStock.getGoodsId() == null) {
            throw new RuntimeException("商品ID不能为空");
        }

        Goods goods = goodsService.selectById(goodsStock.getGoodsId());
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }

        if (goodsStock.getUnitPrice() != null && goodsStock.getNum() != null) {
            goodsStock.setTotalAmount(goodsStock.getUnitPrice()
                    .multiply(new java.math.BigDecimal(goodsStock.getNum())));
        }

        if (goodsStock.getStatus() == null) {
            goodsStock.setStatus("已入库");
        }

        goods.setStore(goods.getStore() + goodsStock.getNum());
        goodsService.updateById(goods);

        goodsStockMapper.insert(goodsStock);
    }

    @Transactional
    public void deleteById(Integer id) {
        GoodsStock goodsStock = goodsStockMapper.selectById(id);
        if (goodsStock != null) {
            Goods goods = goodsService.selectById(goodsStock.getGoodsId());
            if (goods != null) {
                goods.setStore(goods.getStore() - goodsStock.getNum());
                goodsService.updateById(goods);
            }
            goodsStockMapper.deleteById(id);
        }
    }

    @Transactional
    public void updateById(GoodsStock goodsStock) {
        if (goodsStock.getNum() == null) {
            throw new RuntimeException("进货数量不能为空");
        }

        if (goodsStock.getGoodsId() == null) {
            throw new RuntimeException("商品ID不能为空");
        }

        GoodsStock oldGoodsStock = goodsStockMapper.selectById(goodsStock.getId());
        if (oldGoodsStock == null) {
            throw new RuntimeException("进货记录不存在");
        }

        Goods goods = goodsService.selectById(goodsStock.getGoodsId());
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }

        String oldStatus = oldGoodsStock.getStatus();
        String newStatus = goodsStock.getStatus();

        // 处理状态变更为已取消或返还时的库存减扣和金额返还
        if (("已入库".equals(oldStatus) || "待处理".equals(oldStatus)) &&
                ("已取消".equals(newStatus) || "质量问题返还".equals(newStatus))) {
            // 库存减扣
            goods.setStore(goods.getStore() - oldGoodsStock.getNum());
            goodsService.updateById(goods);
            System.out.println("✅ 库存已减扣: " + oldGoodsStock.getNum() + " 件");

            // 创建交易记录返还金额
            if (oldGoodsStock.getTotalAmount() != null
                    && oldGoodsStock.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
                MerchantTransaction transaction = new MerchantTransaction();
                transaction.setMerchantId(oldGoodsStock.getMerchantId());
                transaction.setType("purchase_refund");
                transaction.setAmount(oldGoodsStock.getTotalAmount());
                transaction.setStatus("success");
                transaction.setTitle("进货返还 - " + goods.getName());
                transaction.setRemark("状态变更为" + newStatus + "，金额自动返还");
                merchantTransactionService.create(transaction);
                System.out.println("✅ 金额已返还: ¥" + oldGoodsStock.getTotalAmount());
            }
        } else if (("已取消".equals(oldStatus) || "质量问题返还".equals(oldStatus)) &&
                ("已入库".equals(newStatus) || "待处理".equals(newStatus))) {
            // 状态从返还/取消恢复时，恢复库存
            goods.setStore(goods.getStore() + oldGoodsStock.getNum());
            goodsService.updateById(goods);
            System.out.println("✅ 库存已恢复: " + oldGoodsStock.getNum() + " 件");

            // 创建交易记录扣除返还的金额
            if (oldGoodsStock.getTotalAmount() != null
                    && oldGoodsStock.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
                MerchantTransaction transaction = new MerchantTransaction();
                transaction.setMerchantId(oldGoodsStock.getMerchantId());
                transaction.setType("purchase_refund");
                transaction.setAmount(oldGoodsStock.getTotalAmount().negate());
                transaction.setStatus("success");
                transaction.setTitle("进货恢复 - " + goods.getName());
                transaction.setRemark("状态恢复为" + newStatus + "，扣除之前返还的金额");
                merchantTransactionService.create(transaction);
                System.out.println("✅ 已扣除返还金额: ¥" + oldGoodsStock.getTotalAmount());
            }
        } else {
            // 正常数量变更
            Integer changeNum = goodsStock.getNum() - oldGoodsStock.getNum();
            goods.setStore(goods.getStore() + changeNum);
            goodsService.updateById(goods);
        }

        if (goodsStock.getUnitPrice() != null && goodsStock.getNum() != null) {
            goodsStock.setTotalAmount(goodsStock.getUnitPrice()
                    .multiply(new java.math.BigDecimal(goodsStock.getNum())));
        }

        goodsStockMapper.updateById(goodsStock);
    }

    public GoodsStock selectById(Integer id) {
        return goodsStockMapper.selectById(id);
    }

    public GoodsStock selectLatestByGoodsId(Integer goodsId, Integer merchantId) {
        return goodsStockMapper.selectLatestByGoodsId(goodsId, merchantId);
    }

    public List<GoodsStock> selectAll(GoodsStock goodsStock) {
        return goodsStockMapper.selectAll(goodsStock);
    }

    public PageInfo<GoodsStock> selectPage(GoodsStock goodsStock, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<GoodsStock> list = goodsStockMapper.selectAll(goodsStock);
        return PageInfo.of(list);
    }

    public void adjustStockOnOrderChange(Integer goodsId, Integer quantity, String orderStatus, String previousStatus) {
        if (goodsId == null || quantity == null || quantity <= 0) {
            return;
        }

        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return;
        }

        boolean shouldDeduct = false;
        boolean shouldReturn = false;

        if ("待支付".equals(orderStatus)) {
            shouldDeduct = true;
        } else if ("已取消".equals(orderStatus) && !"已取消".equals(previousStatus)) {
            shouldReturn = true;
        } else if (("已完成".equals(orderStatus) || "已发货".equals(orderStatus)) &&
                !("已完成".equals(previousStatus) || "已发货".equals(previousStatus))) {
            if (!"待支付".equals(previousStatus) && !"已支付".equals(previousStatus)) {
                shouldDeduct = true;
            }
        }

        if (shouldDeduct) {
            deductStock(goods, quantity);
        } else if (shouldReturn) {
            returnStock(goods, quantity);
        }
    }

    private void deductStock(Goods goods, Integer quantity) {
        int currentStock = goods.getStore() != null ? goods.getStore() : 0;
        int newStock = Math.max(0, currentStock - quantity);
        goods.setStore(newStock);
        goodsMapper.updateById(goods);
    }

    private void returnStock(Goods goods, Integer quantity) {
        int currentStock = goods.getStore() != null ? goods.getStore() : 0;
        goods.setStore(currentStock + quantity);
        goodsMapper.updateById(goods);
    }

    public void increaseSales(Integer goodsId, Integer quantity) {
        if (goodsId == null || quantity == null || quantity <= 0) {
            return;
        }

        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return;
        }

        int currentSold = goods.getSold() != null ? goods.getSold() : 0;
        goods.setSold(currentSold + quantity);
        goodsMapper.updateById(goods);
    }

    public Map<String, Object> selectStatistics(Integer merchantId) {
        return goodsStockMapper.selectStatistics(merchantId);
    }
}
