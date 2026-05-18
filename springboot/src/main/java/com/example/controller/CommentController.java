package com.example.controller;

import com.example.common.Result;
import com.example.entity.Comment;
import com.example.entity.CommentAppend;
import com.example.service.CommentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comment")
public class CommentController {

    @Resource
    private CommentService commentService;

    @Resource
    private com.example.mapper.CommentMapper commentMapper;

    @PostMapping("/add")
    public Result add(@RequestBody Comment comment) {
        try {
            commentService.add(comment);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Comment comment) {
        commentService.updateById(comment);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id, @RequestAttribute("userId") Integer userId) {
        try {
            commentService.deleteById(id, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/admin/delete/{id}")
    public Result adminDeleteById(@PathVariable Integer id) {
        try {
            commentService.adminDeleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Comment comment = commentService.selectById(id);
        return Result.success(comment);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Comment comment) {
        List<Comment> list = commentService.selectAll(comment);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Comment comment,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Comment> page = commentService.selectPage(comment, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/selectByGoodsId/{goodsId}")
    public Result selectByGoodsId(@PathVariable Integer goodsId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer userId) {
        List<Comment> list;
        if (type != null && !type.isEmpty()) {
            list = commentService.selectByGoodsIdAndType(goodsId, type, userId);
        } else {
            list = commentService.selectByGoodsId(goodsId, userId);
        }
        return Result.success(list);
    }

    @GetMapping("/selectByUserId/{userId}")
    public Result selectByUserId(@PathVariable Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId) && !"ADMIN".equalsIgnoreCase(role)) {
            return Result.error("无权查看他人评论");
        }

        List<Comment> list = commentService.selectByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/selectCanComment/{userId}")
    public Result selectCanComment(@PathVariable Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId) && !"ADMIN".equalsIgnoreCase(role)) {
            return Result.error("无权查看他人订单");
        }

        List<Comment> list = commentService.selectCanComment(userId);
        return Result.success(list);
    }

    @GetMapping("/selectCanComment")
    public Result selectCanCommentByQuery(@RequestParam Integer userId) {
        List<Comment> list = commentService.selectCanComment(userId);
        return Result.success(list);
    }

    @GetMapping("/stats/{goodsId}")
    public Result getGoodsCommentStats(@PathVariable Integer goodsId) {
        Map<String, Object> stats = commentService.getGoodsCommentStats(goodsId);
        return Result.success(stats);
    }

    @PostMapping("/append")
    public Result addAppend(@RequestBody CommentAppend append) {
        try {
            commentService.addAppend(append);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/append/{appendId}")
    public Result deleteAppend(@PathVariable Integer appendId, @RequestAttribute("userId") Integer userId) {
        try {
            commentService.deleteAppend(appendId, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/adminReply")
    public Result adminReply(@RequestParam Integer commentId, @RequestParam String adminReply) {
        try {
            commentService.adminReply(commentId, adminReply);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/merchantReply")
    public Result merchantReply(@RequestParam Integer commentId,
            @RequestParam String merchantReply,
            HttpServletRequest request) {
        try {
            // 验证商家身份
            String role = (String) request.getAttribute("role");
            Integer merchantId = (Integer) request.getAttribute("userId");

            System.out.println("\n=== 商家回复评论 ===");
            System.out.println("评论ID: " + commentId);
            System.out.println("回复内容: " + merchantReply);
            System.out.println("商家角色: " + role);
            System.out.println("商家ID: " + merchantId);

            if (merchantId == null) {
                System.err.println("❌ 商家未登录");
                return Result.error("请先登录商家账号");
            }

            if (!"MERCHANT".equals(role) && !"merchant".equals(role)) {
                System.err.println("❌ 无权限：角色为 " + role);
                return Result.error("仅商家可回复评论");
            }

            commentService.merchantReply(commentId, merchantReply, merchantId);
            System.out.println("✅ 商家回复成功\n");
            return Result.success();
        } catch (Exception e) {
            System.err.println("❌ 商家回复失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户评价统计（待评价和已评价数量）
     */
    @GetMapping("/stats")
    public Result getCommentStats(@RequestParam Integer userId) {
        try {
            Map<String, Object> stats = commentService.getCommentStats(userId);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取待评价商品列表
     */
    @GetMapping("/pending")
    public Result getPendingComments(@RequestParam Integer userId) {
        try {
            List<Comment> list = commentService.getPendingComments(userId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取已评价商品列表
     */
    @GetMapping("/completed")
    public Result getCompletedComments(@RequestParam Integer userId) {
        try {
            List<Comment> list = commentService.getCompletedComments(userId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 点赞/取消点赞
     */
    @PostMapping("/toggleLike")
    public Result toggleLike(@RequestBody Map<String, Integer> params) {
        try {
            Integer commentId = params.get("commentId");
            Integer userId = params.get("userId");
            commentService.toggleLike(commentId, userId);
            Comment updated = commentService.selectById(commentId);
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("isLiked", commentMapper.checkUserLiked(userId, commentId));
            result.put("likeCount", updated != null ? updated.getLikeCount() : 0);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 增加浏览量
     */
    @PostMapping("/view")
    public Result incrementViewCount(@RequestBody Map<String, Integer> params) {
        try {
            Integer commentId = params.get("commentId");
            commentService.incrementViewCount(commentId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/merchant/selectPage")
    public Result selectByMerchant(@RequestParam(required = false) Integer merchantId,
            Comment comment,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        if (merchantId == null) {
            return Result.error("请先登录");
        }
        comment.setMerchantId(merchantId);
        PageInfo<Comment> page = commentService.selectPage(comment, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/merchant/selectAll")
    public Result selectAllByMerchant(@RequestParam(required = false) Integer merchantId, Comment comment) {
        if (merchantId == null) {
            return Result.error("请先登录");
        }

        System.out.println("\n=== 商家查询评论 ===");
        System.out.println("商家ID: " + merchantId);

        comment.setMerchantId(merchantId);
        List<Comment> list = commentService.selectAll(comment);

        System.out.println("✅ 查询到 " + (list != null ? list.size() : 0) + " 条评论");

        if (list != null && !list.isEmpty()) {
            for (Comment c : list) {
                System.out.println("   评论ID: " + c.getId() +
                        ", 商品: " + c.getGoodsName() +
                        ", 商家ID: " + c.getMerchantId() +
                        ", 用户: " + c.getUserName());
            }
        } else {
            System.out.println("⚠️ 未找到任何评论");
            System.out.println("💡 提示：可能是因为新添加的评论没有关联商家ID");
        }

        return Result.success(list);
    }

    /**
     * 添加评论回复
     */
    @PostMapping("/reply")
    public Result addReply(@RequestBody Comment reply) {
        try {
            commentService.addReply(reply);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除评论回复
     */
    @DeleteMapping("/reply/{replyId}")
    public Result deleteReply(@PathVariable Integer replyId, @RequestAttribute("userId") Integer userId) {
        try {
            commentService.deleteReply(replyId, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
