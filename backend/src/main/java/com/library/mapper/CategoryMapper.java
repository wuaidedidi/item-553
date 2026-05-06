package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * Category Mapper
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
    
    /**
     * Count active categories
     */
    @Select("SELECT COUNT(*) FROM book_category WHERE status = 1")
    Long countActiveCategories();
}
