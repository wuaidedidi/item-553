package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Borrow Record Mapper
 */
@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {
    
    /**
     * Find borrow records with user and book info
     */
    IPage<BorrowRecord> selectBorrowRecordWithDetails(Page<BorrowRecord> page, 
            @Param("userId") Long userId, 
            @Param("status") Integer status,
            @Param("keyword") String keyword);
    
    /**
     * Count total borrow records
     */
    @Select("SELECT COUNT(*) FROM borrow_record")
    Long countTotalBorrows();
    
    /**
     * Count active borrows (status = 1)
     */
    @Select("SELECT COUNT(*) FROM borrow_record WHERE status = 1")
    Long countActiveBorrows();
    
    /**
     * Count overdue borrows
     */
    @Select("SELECT COUNT(*) FROM borrow_record WHERE status = 3")
    Long countOverdueBorrows();
    
    /**
     * Count today's borrows
     */
    @Select("SELECT COUNT(*) FROM borrow_record WHERE DATE(borrow_date) = CURDATE()")
    Long countTodayBorrows();
    
    /**
     * Count today's returns
     */
    @Select("SELECT COUNT(*) FROM borrow_record WHERE DATE(return_date) = CURDATE()")
    Long countTodayReturns();
    
    /**
     * Get recent borrow records
     */
    List<BorrowRecord> selectRecentBorrows(@Param("limit") int limit);
}
