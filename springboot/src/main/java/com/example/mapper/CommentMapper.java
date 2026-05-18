package com.example.mapper;

import com.example.entity.Comment;
import com.example.entity.CommentAppend;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface CommentMapper {

        int insert(Comment comment);

        int updateById(Comment comment);

        @Delete("delete from comment where id = #{id}")
        int deleteById(Integer id);

        @Update("update comment set status = 'deleted' where id = #{id}")
        int softDeleteById(Integer id);

        @Select("select c.*, u.name as user_name, u.avatar as user_avatar, g.name as goods_name, g.img as goods_img " +
                        "from comment c " +
                        "left join user u on c.user_id = u.id " +
                        "left join goods g on c.goods_id = g.id " +
                        "where c.id = #{id}")
        Comment selectById(Integer id);

        List<Comment> selectAll(Comment comment);

        List<Comment> selectByGoodsId(@Param("goodsId") Integer goodsId);

        List<Comment> selectByUserId(@Param("userId") Integer userId);

        List<Comment> selectCanComment(@Param("userId") Integer userId);

        @Select("select count(*) from comment where goods_id = #{goodsId} and status = 'normal'")
        int countByGoodsId(Integer goodsId);

        @Select("select ifnull(avg(rating), 5) from comment where goods_id = #{goodsId} and status = 'normal'")
        Double avgRatingByGoodsId(Integer goodsId);

        @Select("select count(*) from comment where user_id = #{userId} and goods_id = #{goodsId} and order_id = #{orderId} and status = 'normal'")
        int countByUserAndGoodsAndOrder(@Param("userId") Integer userId, @Param("goodsId") Integer goodsId,
                        @Param("orderId") Integer orderId);

        int insertAppend(CommentAppend append);

        List<CommentAppend> selectAppendByCommentId(@Param("commentId") Integer commentId);

        @Delete("delete from comment_append where id = #{id}")
        int deleteAppendById(Integer id);

        @Update("update comment set admin_reply = #{adminReply}, admin_reply_time = now() where id = #{id}")
        int updateAdminReply(@Param("id") Integer id, @Param("adminReply") String adminReply);

        @Update("update comment set merchant_reply = #{merchantReply}, merchant_reply_time = now() where id = #{id}")
        int updateMerchantReply(@Param("id") Integer id, @Param("merchantReply") String merchantReply);

        @Select("select count(*) from comment where user_id = #{userId} and status = 'normal'")
        int countByUserId(@Param("userId") Integer userId);

        @Select("select count(*) from orders o where o.user_id = #{userId} and o.status = '已完成' and o.time > DATE_SUB(NOW(), INTERVAL 7 DAY) and not exists (select 1 from comment c where c.order_id = o.id and c.goods_id = o.goods_id and c.status = 'normal')")
        int countCanComment(@Param("userId") Integer userId);

        @Select("select c.*, u.name as user_name, u.avatar as user_avatar from comment c left join user u on c.user_id = u.id where c.parent_id = #{commentId} and c.status = 'normal' order by c.create_time asc")
        List<Comment> selectRepliesByCommentId(@Param("commentId") Integer commentId);

        @Select("select count(*) from comment_like where user_id = #{userId} and comment_id = #{commentId}")
        boolean checkUserLiked(@Param("userId") Integer userId, @Param("commentId") Integer commentId);

        @Insert("insert into comment_like (user_id, comment_id, create_time) values (#{userId}, #{commentId}, now())")
        int insertLike(@Param("userId") Integer userId, @Param("commentId") Integer commentId);

        @Delete("delete from comment_like where user_id = #{userId} and comment_id = #{commentId}")
        int deleteLike(@Param("userId") Integer userId, @Param("commentId") Integer commentId);

        @Update("update comment set like_count = like_count + 1 where id = #{commentId}")
        int incrementLikeCount(@Param("commentId") Integer commentId);

        @Update("update comment set like_count = like_count - 1 where id = #{commentId} and like_count > 0")
        int decrementLikeCount(@Param("commentId") Integer commentId);

        @Update("update comment set view_count = view_count + 1 where id = #{commentId}")
        int incrementViewCount(@Param("commentId") Integer commentId);

        @Update("update comment set comment_count = comment_count + 1 where id = #{commentId}")
        int incrementCommentCount(@Param("commentId") Integer commentId);

        @Update("update comment set comment_count = comment_count - 1 where id = #{commentId} and comment_count > 0")
        int decrementCommentCount(@Param("commentId") Integer commentId);

        @Select("SELECT AVG(c.rating) FROM comment c INNER JOIN goods g ON c.goods_id = g.id WHERE g.merchant_id = #{merchantId} AND c.status = 'normal'")
        Double avgRatingByMerchantId(@Param("merchantId") Integer merchantId);
}
