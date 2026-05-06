package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * Book Mapper
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {
    
    /**
     * Find books with category name
     */
    IPage<Book> selectBookWithCategory(Page<Book> page, @Param("keyword") String keyword, @Param("categoryId") Long categoryId);
    
    /**
     * Count available books
     */
    @Select("SELECT COUNT(*) FROM book WHERE status = 1 AND available_stock > 0")
    Long countAvailableBooks();
    
    /**
     * Count total books
     */
    @Select("SELECT COUNT(*) FROM book WHERE status = 1")
    Long countTotalBooks();
    
    /**
     * Sum of all available stock
     */
    @Select("SELECT COALESCE(SUM(available_stock), 0) FROM book WHERE status = 1")
    Long sumAvailableStock();
}
