package com.library.controller;

import com.library.common.PageResult;
import com.library.common.Result;
import com.library.entity.BorrowRecord;
import com.library.service.BorrowService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Borrow Controller
 */
@RestController
@RequestMapping("/borrow")
public class BorrowController {
    
    @Autowired
    private BorrowService borrowService;
    
    /**
     * Get borrow records with pagination (admin/librarian)
     */
    @GetMapping("/list")
    public Result<PageResult<BorrowRecord>> getBorrowRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        PageResult<BorrowRecord> result = borrowService.getBorrowRecords(page, size, userId, status, keyword);
        return Result.success(result);
    }
    
    /**
     * Get current user's borrow records
     */
    @GetMapping("/my")
    public Result<PageResult<BorrowRecord>> getMyBorrowRecords(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<BorrowRecord> result = borrowService.getUserBorrowRecords(userId, page, size);
        return Result.success(result);
    }
    
    /**
     * Get borrow record by ID
     */
    @GetMapping("/{id}")
    public Result<BorrowRecord> getBorrowRecordById(@PathVariable Long id) {
        BorrowRecord record = borrowService.getBorrowRecordById(id);
        return Result.success(record);
    }
    
    /**
     * Create borrow request
     */
    @PostMapping("/request")
    public Result<BorrowRecord> createBorrowRequest(
            HttpServletRequest request,
            @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        Long bookId = Long.parseLong(body.get("bookId").toString());
        String remark = body.get("remark") != null ? body.get("remark").toString() : "";
        
        BorrowRecord record = borrowService.createBorrowRequest(userId, bookId, remark);
        return Result.success("借阅申请提交成功", record);
    }
    
    /**
     * Approve borrow request (admin/librarian)
     */
    @PostMapping("/{id}/approve")
    public Result<BorrowRecord> approveBorrowRequest(@PathVariable Long id) {
        BorrowRecord record = borrowService.approveBorrowRequest(id);
        return Result.success("借阅申请已通过", record);
    }
    
    /**
     * Reject borrow request (admin/librarian)
     */
    @PostMapping("/{id}/reject")
    public Result<BorrowRecord> rejectBorrowRequest(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : "";
        BorrowRecord record = borrowService.rejectBorrowRequest(id, reason);
        return Result.success("借阅申请已拒绝", record);
    }
    
    /**
     * Return book
     */
    @PostMapping("/{id}/return")
    public Result<BorrowRecord> returnBook(@PathVariable Long id) {
        BorrowRecord record = borrowService.returnBook(id);
        return Result.success("图书归还成功", record);
    }
}
