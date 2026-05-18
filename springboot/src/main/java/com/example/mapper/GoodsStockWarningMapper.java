package com.example.mapper;

import com.example.entity.GoodsStockWarning;
import org.apache.ibatis.annotations.*;

public interface GoodsStockWarningMapper {

    @Select("select * from goods_stock_warning where goods_id = #{goodsId}")
    GoodsStockWarning selectByGoodsId(@Param("goodsId") Integer goodsId);

    @Insert("insert into goods_stock_warning(goods_id, merchant_id, warning_sent) values(#{goodsId}, #{merchantId}, #{warningSent})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(GoodsStockWarning warning);

    @Update("update goods_stock_warning set warning_sent = #{warningSent}, update_time = now() where goods_id = #{goodsId}")
    int updateSentStatus(@Param("goodsId") Integer goodsId, @Param("warningSent") Integer warningSent);

    @Delete("delete from goods_stock_warning where goods_id = #{goodsId}")
    int deleteByGoodsId(@Param("goodsId") Integer goodsId);
}
