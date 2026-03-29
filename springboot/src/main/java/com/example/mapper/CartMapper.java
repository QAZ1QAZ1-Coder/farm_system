package com.example.mapper;

import com.example.entity.Cart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface CartMapper {

    int insert(Cart cart);

    int updateById(Cart cart);

    @Delete("delete from cart where id = #{id}")
    int deleteById(Integer id);

    @Delete("delete from cart where user_id = #{userId}")
    int deleteByUserId(Integer userId);

    @Select("select id, user_id as userId, goods_id as goodsId, address_id as addressId, num, price, total, selected, create_time as createTime, update_time as updateTime from cart where id = #{id}")
    Cart selectById(Integer id);

    @Select("select id, user_id as userId, goods_id as goodsId, address_id as addressId, num, price, total, selected, create_time as createTime, update_time as updateTime from cart where user_id = #{userId} and goods_id = #{goodsId}")
    Cart selectByUserIdAndGoodsId(@Param("userId") Integer userId, @Param("goodsId") Integer goodsId);

    List<Cart> selectByUserId(Integer userId);

    @Update("update cart set num = #{num}, total = #{total}, update_time = NOW() where id = #{id}")
    int updateNumById(@Param("id") Integer id, @Param("num") Integer num, @Param("total") java.math.BigDecimal total);

    @Update("update cart set selected = #{selected} where id = #{id}")
    int updateSelectedById(@Param("id") Integer id, @Param("selected") Boolean selected);

    @Update("update cart set selected = #{selected} where user_id = #{userId}")
    int updateAllSelected(@Param("userId") Integer userId, @Param("selected") Boolean selected);

    @Update("update cart set address_id = #{addressId} where user_id = #{userId}")
    int updateAddressByUserId(@Param("userId") Integer userId, @Param("addressId") Integer addressId);

    @Delete("delete from cart where user_id = #{userId} and selected = true")
    int deleteSelectedByUserId(Integer userId);

    List<Cart> selectSelectedByUserId(Integer userId);
}
