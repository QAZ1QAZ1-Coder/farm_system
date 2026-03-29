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
    int countByUserAndGoodsAndOrder(@Param("userId") Integer userId, @Param("goodsId") Integer goodsId, @Param("orderId") Integer orderId);

    int insertAppend(CommentAppend append);

    List<CommentAppend> selectAppendByCommentId(@Param("commentId") Integer commentId);

    @Delete("delete from comment_append where id = #{id}")
    int deleteAppendById(Integer id);

    @Update("update comment set admin_reply = #{adminReply}, admin_reply_time = now() where id = #{id}")
    int updateAdminReply(@Param("id") Integer id, @Param("adminReply") String adminReply);
}
