package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.PageResult;
import com.library.entity.Category;
import com.library.mapper.CategoryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Category Service
 */
@Service
public class CategoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    /**
     * Get all active categories
     */
    public List<Category> getAllCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1)
                .orderByAsc(Category::getSortOrder);
        return categoryMapper.selectList(wrapper);
    }
    
    /**
     * Get category list with pagination
     */
    public PageResult<Category> getCategoryList(int page, int size, String keyword) {
        Page<Category> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Category::getName, keyword);
        }
        wrapper.orderByAsc(Category::getSortOrder);
        
        Page<Category> result = categoryMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result);
    }
    
    /**
     * Get category by ID
     */
    public Category getCategoryById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        return category;
    }
    
    /**
     * Create category
     */
    @Transactional
    public Category createCategory(Category category) {
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        categoryMapper.insert(category);
        logger.info("Category created: {}", category.getName());
        return category;
    }
    
    /**
     * Update category
     */
    @Transactional
    public Category updateCategory(Long id, Category updateData) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        
        if (updateData.getName() != null) {
            category.setName(updateData.getName());
        }
        if (updateData.getDescription() != null) {
            category.setDescription(updateData.getDescription());
        }
        if (updateData.getSortOrder() != null) {
            category.setSortOrder(updateData.getSortOrder());
        }
        if (updateData.getStatus() != null) {
            category.setStatus(updateData.getStatus());
        }
        category.setUpdatedAt(LocalDateTime.now());
        
        categoryMapper.updateById(category);
        logger.info("Category updated: {}", category.getName());
        return category;
    }
    
    /**
     * Delete category
     */
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        categoryMapper.deleteById(id);
        logger.info("Category deleted: {}", category.getName());
    }
}
