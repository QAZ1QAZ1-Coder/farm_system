package com.example.mapper;

import com.example.entity.GoodsStock;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 操作goodsStock相关数据接口
 */
public interface GoodsStockMapper {

  /**
   * 新增
   */
  int insert(GoodsStock goodsStock);

  /**
   * 删除
   */
  @Delete("delete from goods_stock where id = #{id}")
  int deleteById(Integer id);

  /**
   * 修改
   */
  int updateById(GoodsStock goodsStock);

  /**
   * 根据id查询
   */
  @Select("select * from goods_stock where id = #{id}")
  GoodsStock selectById(Integer id);

  /**
   * 查询所有
   */
  List<GoodsStock> selectAll(GoodsStock goodsStock);

  /**
   * 查询某商品最近一次进货记录
   */
  GoodsStock selectLatestByGoodsId(@org.apache.ibatis.annotations.Param("goodsId") Integer goodsId,
      @org.apache.ibatis.annotations.Param("merchantId") Integer merchantId);

  /**
   * 查询统计数据
   */
  Map<String, Object> selectStatistics(@org.apache.ibatis.annotations.Param("merchantId") Integer merchantId);

}