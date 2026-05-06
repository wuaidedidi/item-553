package com.library.dto;

import lombok.Data;

/**
 * Dashboard Statistics DTO
 */
@Data
public class DashboardStats {
    private Long totalBooks;
    private Long totalUsers;
    private Long totalBorrows;
    private Long activeBorrows;
    private Long overdueBorrows;
    private Long todayBorrows;
    private Long todayReturns;
    private Long availableBooks;
}
