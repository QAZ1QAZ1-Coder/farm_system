package com.example.service;

import com.example.entity.Comment;
import com.example.entity.CommentAppend;
import com.example.entity.Orders;
import com.example.mapper.CommentMapper;
import com.example.mapper.GoodsMapper;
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

    @Resource
    private GoodsMapper goodsMapper;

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

            if (order.getMerchantId() != null && comment.getMerchantId() == null) {
                comment.setMerchantId(order.getMerchantId());
                System.out.println("✅ [添加评论] 自动设置商家ID: " + order.getMerchantId());
            }
        } else if (comment.getGoodsId() != null && comment.getMerchantId() == null) {
            try {
                com.example.entity.Goods goods = goodsMapper.selectById(comment.getGoodsId());
                if (goods != null && goods.getMerchantId() != null) {
                    comment.setMerchantId(goods.getMerchantId());
                    System.out.println("✅ [添加评论] 从商品信息自动设置商家ID: " + goods.getMerchantId());
                }
            } catch (Exception e) {
                System.err.println("⚠️ [添加评论] 获取商品信息失败: " + e.getMessage());
            }
        }

        System.out.println("📝 [添加评论] 准备插入评论:");
        System.out.println("   用户ID: " + comment.getUserId());
        System.out.println("   商品ID: " + comment.getGoodsId());
        System.out.println("   商家ID: " + comment.getMerchantId());
        System.out.println("   订单ID: " + comment.getOrderId());
        System.out.println("   评分: " + comment.getRating());

        commentMapper.insert(comment);

        System.out.println("✅ [添加评论] 评论插入成功，评论ID: " + comment.getId());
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

    @Transactional
    public void adminDeleteById(Integer id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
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

    public List<Comment> selectByGoodsId(Integer goodsId, Integer userId) {
        List<Comment> list = commentMapper.selectByGoodsId(goodsId);
        for (Comment c : list) {
            List<CommentAppend> appendList = commentMapper.selectAppendByCommentId(c.getId());
            c.setAppendList(appendList);
            // 加载回复列表
            List<Comment> replyList = commentMapper.selectRepliesByCommentId(c.getId());
            c.setReplyList(replyList);
            // 检查当前用户是否已点赞
            if (userId != null) {
                c.setIsLiked(commentMapper.checkUserLiked(userId, c.getId()));
            }
        }
        return list;
    }

    public List<Comment> selectByGoodsIdAndType(Integer goodsId, String type, Integer userId) {
        List<Comment> list = commentMapper.selectByGoodsId(goodsId);
        // 手动过滤评论
        if (type != null && !"all".equals(type)) {
            list.removeIf(comment -> {
                if ("image".equals(type)) {
                    return comment.getImages() == null || comment.getImages().isEmpty();
                } else if ("positive".equals(type)) {
                    return comment.getRating() < 4;
                } else if ("negative".equals(type)) {
                    return comment.getRating() > 2;
                }
                return false;
            });
        }
        for (Comment c : list) {
            List<CommentAppend> appendList = commentMapper.selectAppendByCommentId(c.getId());
            c.setAppendList(appendList);
            // 加载回复列表
            List<Comment> replyList = commentMapper.selectRepliesByCommentId(c.getId());
            c.setReplyList(replyList);
            // 检查当前用户是否已点赞
            if (userId != null) {
                c.setIsLiked(commentMapper.checkUserLiked(userId, c.getId()));
            }
        }
        return list;
    }

    public List<Comment> selectByUserId(Integer userId) {
        List<Comment> list = commentMapper.selectByUserId(userId);
        for (Comment c : list) {
            List<CommentAppend> appendList = commentMapper.selectAppendByCommentId(c.getId());
            c.setAppendList(appendList);
            c.setIsLiked(commentMapper.checkUserLiked(userId, c.getId()));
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

    public Double getAvgRatingByMerchantId(Integer merchantId) {
        return commentMapper.avgRatingByMerchantId(merchantId);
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

    @Transactional
    public void merchantReply(Integer commentId, String merchantReply, Integer merchantId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        // 验证该评论是否属于此商家
        if (comment.getMerchantId() != null && !comment.getMerchantId().equals(merchantId)) {
            System.err.println("❌ 权限不足：评论商家ID=" + comment.getMerchantId() + ", 当前商家ID=" + merchantId);
            throw new RuntimeException("无权回复其他商家的评论");
        }

        System.out.println("✅ [商家回复] 验证通过，开始更新评论");
        commentMapper.updateMerchantReply(commentId, merchantReply);
    }

    /**
     * 获取用户评价统计（待评价和已评价数量）
     */
    public Map<String, Object> getCommentStats(Integer userId) {
        Map<String, Object> stats = new HashMap<>();
        int completedCount = commentMapper.countByUserId(userId);
        int pendingCount = commentMapper.countCanComment(userId);

        int totalViewCount = 0;
        int totalLikeCount = 0;
        List<Comment> userComments = commentMapper.selectByUserId(userId);
        for (Comment c : userComments) {
            totalViewCount += (c.getViewCount() != null ? c.getViewCount() : 0);
            totalLikeCount += (c.getLikeCount() != null ? c.getLikeCount() : 0);
        }

        stats.put("pendingCount", pendingCount);
        stats.put("completedCount", completedCount);
        stats.put("totalViewCount", totalViewCount);
        stats.put("totalLikeCount", totalLikeCount);
        return stats;
    }

    /**
     * 获取待评价商品列表
     */
    public List<Comment> getPendingComments(Integer userId) {
        return commentMapper.selectCanComment(userId);
    }

    /**
     * 获取已评价商品列表
     */
    public List<Comment> getCompletedComments(Integer userId) {
        List<Comment> list = commentMapper.selectByUserId(userId);
        for (Comment c : list) {
            List<CommentAppend> appendList = commentMapper.selectAppendByCommentId(c.getId());
            c.setAppendList(appendList);
            // 加载评论的回复
            List<Comment> replyList = commentMapper.selectRepliesByCommentId(c.getId());
            c.setReplyList(replyList);
            // 检查当前用户是否已点赞
            c.setIsLiked(commentMapper.checkUserLiked(userId, c.getId()));
        }
        return list;
    }

    /**
     * 点赞/取消点赞
     */
    @Transactional
    public void toggleLike(Integer commentId, Integer userId) {
        // 检查是否已点赞
        boolean isLiked = commentMapper.checkUserLiked(userId, commentId);
        if (isLiked) {
            // 取消点赞
            commentMapper.deleteLike(userId, commentId);
            commentMapper.decrementLikeCount(commentId);
        } else {
            // 添加点赞
            commentMapper.insertLike(userId, commentId);
            commentMapper.incrementLikeCount(commentId);
        }
    }

    /**
     * 增加浏览量
     */
    public void incrementViewCount(Integer commentId) {
        commentMapper.incrementViewCount(commentId);
    }

    /**
     * 添加评论回复
     */
    @Transactional
    public void addReply(Comment reply) {
        // 从父评论中获取 goods_id
        Comment parentComment = commentMapper.selectById(reply.getParentId());
        if (parentComment != null) {
            reply.setGoodsId(parentComment.getGoodsId());
            reply.setOrderId(parentComment.getOrderId());
        }
        commentMapper.insert(reply);
        commentMapper.incrementCommentCount(reply.getParentId());
    }

    /**
     * 删除评论回复
     */
    @Transactional
    public void deleteReply(Integer replyId, Integer userId) {
        Comment reply = commentMapper.selectById(replyId);
        if (reply == null) {
            throw new RuntimeException("回复不存在");
        }
        if (!reply.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此回复");
        }
        Integer parentId = reply.getParentId();
        commentMapper.deleteById(replyId);
        commentMapper.decrementCommentCount(parentId);
    }
}
