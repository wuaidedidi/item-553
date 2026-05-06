package com.library.service;

import com.library.dto.DashboardStats;
import com.library.entity.BorrowRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Dashboard Service
 */
@Service
public class DashboardService {
    
    @Autowired
    private BookService bookService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private BorrowService borrowService;
    
    /**
     * Get dashboard statistics
     */
    public DashboardStats getStats() {
        DashboardStats stats = new DashboardStats();
        
        stats.setTotalBooks(bookService.countTotalBooks());
        stats.setTotalUsers(userService.countActiveUsers());
        stats.setTotalBorrows(borrowService.countTotalBorrows());
        stats.setActiveBorrows(borrowService.countActiveBorrows());
        stats.setOverdueBorrows(borrowService.countOverdueBorrows());
        stats.setTodayBorrows(borrowService.countTodayBorrows());
        stats.setTodayReturns(borrowService.countTodayReturns());
        stats.setAvailableBooks(bookService.countAvailableBooks());
        
        return stats;
    }
    
    /**
     * Get recent borrow records
     */
    public List<BorrowRecord> getRecentBorrows() {
        return borrowService.getRecentBorrows(10);
    }
}
