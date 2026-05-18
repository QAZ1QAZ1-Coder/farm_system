package com.example.mapper;

import com.example.entity.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CategoryMapper {

    int insert(Category category);

    @Delete("delete from category where id = #{id}")
    int deleteById(Integer id);

    int updateById(Category category);

    @Select("select * from category where id = #{id}")
    Category selectById(Integer id);

    List<Category> selectAll(Category category);

    List<Category> selectActiveCategories();

    /**
     * 商家专用：获取所有启用的分类，并统计该商家的商品数量（包含子分类）
     */
    List<Category> selectActiveCategoriesByMerchant(@Param("merchantId") Integer merchantId);

    @Select("select count(*) from category where status = 'active'")
    int countActive();

    @Select("select count(*) from goods where category_id = #{categoryId}")
    int countGoodsByCategoryId(Integer categoryId);

    @Select("select count(*) from goods where category_id = #{categoryId} and merchant_id = #{merchantId}")
    int countGoodsByCategoryIdAndMerchant(@Param("categoryId") Integer categoryId, @Param("merchantId") Integer merchantId);
}
