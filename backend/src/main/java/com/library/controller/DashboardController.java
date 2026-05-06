package com.library.controller;

import com.library.common.Result;
import com.library.dto.DashboardStats;
import com.library.entity.BorrowRecord;
import com.library.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dashboard Controller
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    /**
     * Get dashboard statistics
     */
    @GetMapping("/stats")
    public Result<DashboardStats> getStats() {
        DashboardStats stats = dashboardService.getStats();
        return Result.success(stats);
    }
    
    /**
     * Get recent borrow records
     */
    @GetMapping("/recent-borrows")
    public Result<List<BorrowRecord>> getRecentBorrows() {
        List<BorrowRecord> records = dashboardService.getRecentBorrows();
        return Result.success(records);
    }
    
    /**
     * Health check
     */
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", System.currentTimeMillis());
        return Result.success(health);
    }
}
