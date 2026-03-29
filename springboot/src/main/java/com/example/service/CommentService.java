package com.example.service;

import com.example.entity.Comment;
import com.example.entity.CommentAppend;
import com.example.entity.Orders;
import com.example.mapper.CommentMapper;
import com.example.mapper.OrdersMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentService {

    @Resource
    private CommentMapper commentMapper;

    @Resource
    private OrdersMapper ordersMapper;

    @Transactional
    public void add(Comment comment) {
        if (comment.getRating() == null) {
            comment.setRating(5);
        }
        if (comment.getIsAnonymous() == null) {
            comment.setIsAnonymous(false);
        }

        if (comment.getOrderId() != null && comment.getGoodsId() != null) {
            int count = commentMapper.countByUserAndGoodsAndOrder(
                    comment.getUserId(), comment.getGoodsId(), comment.getOrderId());
            if (count > 0) {
                throw new RuntimeException("该订单商品已评论，请勿重复评论");
            }

            Orders order = ordersMapper.selectById(comment.getOrderId());
            if (order == null || !"已完成".equals(order.getStatus())) {
                throw new RuntimeException("订单不存在或未完成，无法评论");
            }
        }

        commentMapper.insert(comment);
    }

    public void updateById(Comment comment) {
        commentMapper.updateById(comment);
    }

    @Transactional
    public void deleteById(Integer id, Integer userId) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此评论");
        }
        commentMapper.softDeleteById(id);
    }

    public Comment selectById(Integer id) {
        Comment comment = commentMapper.selectById(id);
        if (comment != null) {
            List<CommentAppend> appendList = commentMapper.selectAppendByCommentId(id);
            comment.setAppendList(appendList);
        }
        return comment;
    }

    public List<Comment> selectAll(Comment comment) {
        List<Comment> list = commentMapper.selectAll(comment);
        for (Comment c : list) {
            if (c.getParentId() == null) {
                List<CommentAppend> appendList = commentMapper.selectAppendByCommentId(c.getId());
                c.setAppendList(appendList);
            }
        }
        return list;
    }

    public PageInfo<Comment> selectPage(Comment comment, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Comment> list = commentMapper.selectAll(comment);
        for (Comment c : list) {
            if (c.getParentId() == null) {
                List<CommentAppend> appendList = commentMapper.selectAppendByCommentId(c.getId());
                c.setAppendList(appendList);
            }
        }
        return PageInfo.of(list);
    }

    public List<Comment> selectByGoodsId(Integer goodsId) {
        List<Comment> list = commentMapper.selectByGoodsId(goodsId);
        for (Comment c : list) {
            List<CommentAppend> appendList = commentMapper.selectAppendByCommentId(c.getId());
            c.setAppendList(appendList);
        }
        return list;
    }

    public List<Comment> selectByUserId(Integer userId) {
        List<Comment> list = commentMapper.selectByUserId(userId);
        for (Comment c : list) {
            List<CommentAppend> appendList = commentMapper.selectAppendByCommentId(c.getId());
            c.setAppendList(appendList);
        }
        return list;
    }

    public List<Comment> selectCanComment(Integer userId) {
        return commentMapper.selectCanComment(userId);
    }

    public Map<String, Object> getGoodsCommentStats(Integer goodsId) {
        Map<String, Object> stats = new HashMap<>();
        int count = commentMapper.countByGoodsId(goodsId);
        Double avgRating = commentMapper.avgRatingByGoodsId(goodsId);

        stats.put("count", count);
        stats.put("avgRating", avgRating != null ? Math.round(avgRating * 10) / 10.0 : 5.0);
        return stats;
    }

    @Transactional
    public void addAppend(CommentAppend append) {
        Comment comment = commentMapper.selectById(append.getCommentId());
        if (comment == null) {
            throw new RuntimeException("原评论不存在");
        }
        if (!comment.getUserId().equals(append.getUserId())) {
            throw new RuntimeException("无权追评此评论");
        }
        commentMapper.insertAppend(append);
    }

    @Transactional
    public void deleteAppend(Integer appendId, Integer userId) {
        List<CommentAppend> appendList = commentMapper.selectAppendByCommentId(null);
        CommentAppend append = null;
        for (CommentAppend a : appendList) {
            if (a.getId().equals(appendId)) {
                append = a;
                break;
            }
        }
        if (append == null) {
            throw new RuntimeException("追评不存在");
        }
        if (!append.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此追评");
        }
        commentMapper.deleteAppendById(appendId);
    }

    @Transactional
    public void adminReply(Integer commentId, String adminReply) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        commentMapper.updateAdminReply(commentId, adminReply);
    }
}
