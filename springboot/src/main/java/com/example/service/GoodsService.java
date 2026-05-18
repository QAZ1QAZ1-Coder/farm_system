package com.example.service;

import com.example.entity.Goods;
import com.example.event.MessageEventPublisher;
import com.example.event.MessageEventType;
import com.example.mapper.CategoryMapper;
import com.example.mapper.GoodsMapper;
import com.example.mapper.GoodsStockWarningMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class GoodsService {

    private static final Logger log = LoggerFactory.getLogger(GoodsService.class);

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private MessageEventPublisher messageEventPublisher;

    @Resource
    private GoodsStockWarningMapper stockWarningMapper;

    /**
     * 新增
     */
    public void add(Goods goods) {
        log.debug("插入前商品ID: {}", goods.getId());
        goodsMapper.insert(goods);
        log.debug("插入后商品ID: {}", goods.getId());
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        goodsMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Goods goods) {
        goodsMapper.updateById(goods);
        Goods fullGoods = goodsMapper.selectById(goods.getId());
        if (fullGoods != null) {
            checkAndSendInventoryWarning(fullGoods);
        }
    }

    private void checkAndSendInventoryWarning(Goods goods) {
        if (goods.getMerchantId() == null || goods.getStore() == null || goods.getId() == null) {
            return;
        }
        int threshold = getStockThresholdByCategory(goods.getCategoryName());
        if (goods.getStore() <= threshold) {
            try {
                messageEventPublisher.publish(MessageEventType.INVENTORY_WARNING, Map.of(
                        "merchantId", goods.getMerchantId(),
                        "goodsId", goods.getId(),
                        "goodsName", goods.getName(),
                        "currentStock", goods.getStore(),
                        "threshold", threshold));
                log.info("已发送库存预警消息: {}, 当前库存: {}, 阈值: {}", goods.getName(), goods.getStore(), threshold);
            } catch (Exception e) {
                log.warn("发送库存预警消息失败: {}", e.getMessage());
            }
        } else {
            try {
                var existing = stockWarningMapper.selectByGoodsId(goods.getId());
                if (existing != null) {
                    stockWarningMapper.deleteByGoodsId(goods.getId());
                    log.info("库存已恢复，清除预警记录: {}, 当前库存: {}", goods.getName(), goods.getStore());
                }
            } catch (Exception e) {
                log.warn("清除预警记录失败: {}", e.getMessage());
            }
        }
    }

    private int getStockThresholdByCategory(String categoryName) {
        if (categoryName == null)
            return 30;
        return switch (categoryName) {
            case "蔬菜" -> 48;
            case "水果" -> 36;
            case "肉类" -> 30;
            case "禽蛋类" -> 30;
            case "乳制品" -> 24;
            case "豆制品" -> 24;
            case "粮食" -> 120;
            case "调料" -> 18;
            case "叶菜类", "菌菇类", "菌菇", "农副产品" -> 30;
            case "根茎类" -> 42;
            case "瓜果类" -> 36;
            case "水产品", "水产" -> 21;
            default -> 30;
        };
    }

    /**
     * 根据id查询
     */
    public Goods selectById(Integer id) {
        return goodsMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Goods> selectAll(Goods goods) {
        return goodsMapper.selectAll(goods);
    }

    /**
     * 分页查询
     */
    public PageInfo<Goods> selectPage(Goods goods, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Goods> list = goodsMapper.selectAll(goods);
        return PageInfo.of(list);
    }

    public void updateSold(Integer goodsId, Integer quantity) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods != null) {
            int currentSold = goods.getSold() != null ? goods.getSold() : 0;
            goods.setSold(currentSold + quantity);
            goodsMapper.updateById(goods);
        }
    }

    public void decreaseSold(Integer goodsId, Integer quantity) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods != null) {
            int currentSold = goods.getSold() != null ? goods.getSold() : 0;
            int newSold = currentSold - quantity;
            // 确保已售数量不为负数
            goods.setSold(Math.max(0, newSold));
            goodsMapper.updateById(goods);
        }
    }

    /**
     * 商家查询自己的商品列表（支持排序）
     */
    public PageInfo<Goods> selectByMerchant(Goods goods, Integer pageNum, Integer pageSize, String sortBy) {
        PageHelper.startPage(pageNum, pageSize);
        List<Goods> list = goodsMapper.selectByMerchant(goods, sortBy);
        return PageInfo.of(list);
    }

    /**
     * 获取商家库存预警商品数量（动态阈值：库存低于安全阈值60%）
     */
    public int countLowStockByMerchant(Integer merchantId) {
        List<Goods> lowStockList = goodsMapper.selectLowStockByMerchant(merchantId);
        return lowStockList != null ? lowStockList.size() : 0;
    }

    public int countByMerchantId(Integer merchantId) {
        return goodsMapper.countByMerchantId(merchantId);
    }

    public int countByMerchantAndStatus(Integer merchantId, String status) {
        return goodsMapper.countByMerchantAndStatus(merchantId, status);
    }

    public List<Goods> selectByMerchantIdAndStatus(Integer merchantId, String status) {
        return goodsMapper.selectByMerchantIdAndStatus(merchantId, status);
    }

    /**
     * 获取商家库存预警商品列表（动态阈值：库存低于安全阈值60%）
     */
    public List<Goods> getLowStockByMerchant(Integer merchantId) {
        return goodsMapper.selectLowStockByMerchant(merchantId);
    }

    /**
     * 获取商家总销量
     */
    public int getTotalSalesByMerchantId(Integer merchantId) {
        return goodsMapper.getTotalSalesByMerchantId(merchantId);
    }
}