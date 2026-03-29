package com.example.controller;

import com.example.common.Result;
import com.example.entity.Comment;
import com.example.entity.CommentAppend;
import com.example.service.CommentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comment")
public class CommentController {

    @Resource
    private CommentService commentService;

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
    public Result deleteById(@PathVariable Integer id, @RequestParam Integer userId) {
        try {
            commentService.deleteById(id, userId);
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
    public Result selectByGoodsId(@PathVariable Integer goodsId) {
        List<Comment> list = commentService.selectByGoodsId(goodsId);
        return Result.success(list);
    }

    @GetMapping("/selectByUserId/{userId}")
    public Result selectByUserId(@PathVariable Integer userId) {
        List<Comment> list = commentService.selectByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/selectCanComment/{userId}")
    public Result selectCanComment(@PathVariable Integer userId) {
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
    public Result deleteAppend(@PathVariable Integer appendId, @RequestParam Integer userId) {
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
}
