package com.example.service;

import com.example.entity.Category;
import com.example.mapper.CategoryMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Resource
    private CategoryMapper categoryMapper;

    public void add(Category category) {
        if (category.getStatus() == null || category.getStatus().isEmpty()) {
            category.setStatus("active");
        }
        if (category.getParentId() == null) {
            category.setParentId(0);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        categoryMapper.insert(category);
    }

    public void deleteById(Integer id) {
        categoryMapper.deleteById(id);
    }

    public void updateById(Category category) {
        categoryMapper.updateById(category);
    }

    public Category selectById(Integer id) {
        return categoryMapper.selectById(id);
    }

    public List<Category> selectAll(Category category) {
        List<Category> list = categoryMapper.selectAll(category);
        list.forEach(c -> c.setProductCount(categoryMapper.countGoodsByCategoryId(c.getId())));
        return list;
    }

    public PageInfo<Category> selectPage(Category category, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Category> list = categoryMapper.selectAll(category);
        list.forEach(c -> c.setProductCount(categoryMapper.countGoodsByCategoryId(c.getId())));
        return PageInfo.of(list);
    }

    public List<Category> selectActiveCategories() {
        return categoryMapper.selectActiveCategories();
    }

    /**
     * 商家专用：获取所有启用的分类，并统计该商家的商品数量（包含子分类）
     */
    public List<Category> selectActiveCategoriesByMerchant(Integer merchantId) {
        List<Category> list = categoryMapper.selectActiveCategoriesByMerchant(merchantId);
        list.forEach(c -> c.setProductCount(categoryMapper.countGoodsByCategoryIdAndMerchant(c.getId(), merchantId)));
        return list;
    }

    public boolean existsById(Integer id) {
        return categoryMapper.selectById(id) != null;
    }

    public boolean isActiveCategory(Integer id) {
        Category category = categoryMapper.selectById(id);
        return category != null && "active".equals(category.getStatus());
    }

    public int countGoodsByCategoryId(Integer categoryId) {
        return categoryMapper.countGoodsByCategoryId(categoryId);
    }

    public List<Category> selectTree() {
        List<Category> all = categoryMapper.selectActiveCategories();
        List<Category> roots = all.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .collect(Collectors.toList());
        for (Category root : roots) {
            root.setChildren(all.stream()
                    .filter(c -> root.getId().equals(c.getParentId()))
                    .collect(Collectors.toList()));
        }
        return roots;
    }
}
