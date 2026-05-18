package com.example.mapper;

import com.example.entity.Goods;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 操作goods相关数据接口
 */
public interface GoodsMapper {

  /**
   * 新增
   */
  int insert(Goods goods);

  /**
   * 删除
   */
  @Delete("delete from goods where id = #{id}")
  int deleteById(Integer id);

  /**
   * 修改
   */
  int updateById(Goods goods);

  /**
   * 根据id查询
   */
  Goods selectById(Integer id);

  /**
   * 查询所有
   */
  List<Goods> selectAll(Goods goods);

  List<Map<String, Object>> selectInventoryHealthTop3();

  /**
   * 商家查询自己的商品列表（支持排序）
   */
  List<Goods> selectByMerchant(@Param("goods") Goods goods,
      @Param("sortBy") String sortBy);

  /**
   * 获取商家库存预警商品数量（库存小于等于10的商品）
   */
  @Select("select count(*) from goods where merchant_id = #{merchantId} and store <= 10")
  int countLowStockByMerchant(Integer merchantId);

  /**
   * 获取商家库存预警商品列表（动态阈值）
   */
  List<Goods> selectLowStockByMerchant(@Param("merchantId") Integer merchantId);

  /**
   * 获取商家总销量
   */
  @Select("SELECT COALESCE(SUM(sold), 0) FROM goods WHERE merchant_id = #{merchantId}")
  int getTotalSalesByMerchantId(Integer merchantId);

  @Select("select count(*) from goods")
  int countAll();

  @Select("select count(*) from goods where merchant_id = #{merchantId}")
  int countByMerchantId(Integer merchantId);

  @Select("select count(*) from goods where status = #{status}")
  int countByStatus(String status);

  @Select("select count(*) from goods where merchant_id = #{merchantId} and status = #{status}")
  int countByMerchantAndStatus(@Param("merchantId") Integer merchantId, @Param("status") String status);

  @Select("select * from goods where merchant_id = #{merchantId} and status = #{status}")
  List<Goods> selectByMerchantIdAndStatus(@Param("merchantId") Integer merchantId, @Param("status") String status);

  @Update("UPDATE goods SET store = store - #{num} WHERE id = #{id} AND store >= #{num}")
  int decreaseStock(@Param("id") Integer id, @Param("num") Integer num);

  @Update("UPDATE goods SET store = store + #{num} WHERE id = #{id}")
  int increaseStock(@Param("id") Integer id, @Param("num") Integer num);
}