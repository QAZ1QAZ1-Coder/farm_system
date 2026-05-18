package com.example.controller;

import com.example.common.Result;
import com.example.entity.Notice;
import com.example.service.NoticeService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/merchant/notice")
public class MerchantNoticeController {

    @Resource
    private NoticeService noticeService;

    private Integer getCurrentMerchantId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId != null) {
            return Integer.parseInt(userId.toString());
        }
        return null;
    }

    @GetMapping("/selectAll")
    public Result selectAll(HttpServletRequest request) {
        Integer merchantId = getCurrentMerchantId(request);
        if (merchantId == null) {
            return Result.error("未登录");
        }
        Notice notice = new Notice();
        notice.setMerchantId(merchantId);
        List<Notice> list = noticeService.selectAll(notice);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             HttpServletRequest request) {
        Integer merchantId = getCurrentMerchantId(request);
        if (merchantId == null) {
            return Result.error("未登录");
        }
        Notice notice = new Notice();
        notice.setMerchantId(merchantId);
        PageInfo<Notice> page = noticeService.selectPage(notice, pageNum, pageSize);
        return Result.success(page);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Notice notice, HttpServletRequest request) {
        Integer merchantId = getCurrentMerchantId(request);
        if (merchantId == null) {
            return Result.error("未登录");
        }
        notice.setMerchantId(merchantId);
        notice.setPublisherType("MERCHANT");
        notice.setStatus("DRAFT");
        noticeService.add(notice);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Notice notice, HttpServletRequest request) {
        Integer merchantId = getCurrentMerchantId(request);
        if (merchantId == null) {
            return Result.error("未登录");
        }
        Notice existing = noticeService.selectById(notice.getId());
        if (existing == null) {
            return Result.error("公告不存在");
        }
        if (!merchantId.equals(existing.getMerchantId())) {
            return Result.error("无权操作此公告");
        }
        noticeService.updateById(notice);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id, HttpServletRequest request) {
        Integer merchantId = getCurrentMerchantId(request);
        if (merchantId == null) {
            return Result.error("未登录");
        }
        Notice existing = noticeService.selectById(id);
        if (existing == null) {
            return Result.error("公告不存在");
        }
        if (!merchantId.equals(existing.getMerchantId())) {
            return Result.error("无权操作此公告");
        }
        noticeService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/{id}/submit")
    public Result submitForReview(@PathVariable Integer id, HttpServletRequest request) {
        Integer merchantId = getCurrentMerchantId(request);
        if (merchantId == null) {
            return Result.error("未登录");
        }
        Notice existing = noticeService.selectById(id);
        if (existing == null) {
            return Result.error("公告不存在");
        }
        if (!merchantId.equals(existing.getMerchantId())) {
            return Result.error("无权操作此公告");
        }
        existing.setStatus("PENDING_REVIEW");
        noticeService.updateById(existing);
        return Result.success();
    }

    @PutMapping("/{id}/publish")
    public Result publish(@PathVariable Integer id, HttpServletRequest request) {
        Integer merchantId = getCurrentMerchantId(request);
        if (merchantId == null) {
            return Result.error("未登录");
        }
        Notice existing = noticeService.selectById(id);
        if (existing == null) {
            return Result.error("公告不存在");
        }
        if (!merchantId.equals(existing.getMerchantId())) {
            return Result.error("无权操作此公告");
        }
        existing.setStatus("PUBLISHED");
        noticeService.updateById(existing);
        return Result.success();
    }

    @PutMapping("/{id}/unpublish")
    public Result unpublish(@PathVariable Integer id, HttpServletRequest request) {
        Integer merchantId = getCurrentMerchantId(request);
        if (merchantId == null) {
            return Result.error("未登录");
        }
        Notice existing = noticeService.selectById(id);
        if (existing == null) {
            return Result.error("公告不存在");
        }
        if (!merchantId.equals(existing.getMerchantId())) {
            return Result.error("无权操作此公告");
        }
        existing.setStatus("DRAFT");
        noticeService.updateById(existing);
        return Result.success();
    }

    @PostMapping("/incrementViews/{id}")
    public Result incrementViews(@PathVariable Integer id) {
        noticeService.incrementViews(id);
        return Result.success();
    }
}
