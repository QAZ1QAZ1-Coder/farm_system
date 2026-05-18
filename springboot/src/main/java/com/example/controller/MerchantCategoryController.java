package com.example.controller;

import com.example.common.Result;
import com.example.entity.Category;
import com.example.service.CategoryService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/merchant/category")
public class MerchantCategoryController {

    @Resource
    private CategoryService categoryService;

    @GetMapping("/selectAll")
    public Result selectAll(HttpServletRequest request) {
        Integer merchantId = (Integer) request.getAttribute("userId");
        if (merchantId == null) {
            return Result.error("未登录或无权限");
        }
        List<Category> list = categoryService.selectActiveCategoriesByMerchant(merchantId);
        return Result.success(list);
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Category category = categoryService.selectById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        if (!"active".equals(category.getStatus())) {
            return Result.error("该分类已停用");
        }
        return Result.success(category);
    }

    @GetMapping("/tree")
    public Result selectTree() {
        List<Category> tree = categoryService.selectTree();
        return Result.success(tree);
    }
}
