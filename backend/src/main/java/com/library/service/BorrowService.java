package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.PageResult;
import com.library.entity.BorrowRecord;
import com.library.entity.Book;
import com.library.mapper.BorrowRecordMapper;
import com.library.mapper.BookMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Borrow Record Service
 */
@Service
public class BorrowService {
    
    private static final Logger logger = LoggerFactory.getLogger(BorrowService.class);
    
    @Autowired
    private BorrowRecordMapper borrowRecordMapper;
    
    @Autowired
    private BookMapper bookMapper;
    
    @Autowired
    private BookService bookService;
    
    /**
     * Get borrow records with pagination
     */
    public PageResult<BorrowRecord> getBorrowRecords(int page, int size, Long userId, Integer status, String keyword) {
        Page<BorrowRecord> pageParam = new Page<>(page, size);
        IPage<BorrowRecord> result = borrowRecordMapper.selectBorrowRecordWithDetails(pageParam, userId, status, keyword);
        return PageResult.of(result);
    }
    
    /**
     * Get user's borrow records
     */
    public PageResult<BorrowRecord> getUserBorrowRecords(Long userId, int page, int size) {
        return getBorrowRecords(page, size, userId, null, null);
    }
    
    /**
     * Get borrow record by ID
     */
    public BorrowRecord getBorrowRecordById(Long id) {
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }
        return record;
    }
    
    /**
     * Create borrow request
     */
    @Transactional
    public BorrowRecord createBorrowRequest(Long userId, Long bookId, String remark) {
        // Check book availability
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        if (book.getAvailableStock() <= 0) {
            throw new RuntimeException("该图书暂无库存可借");
        }
        
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowDate(LocalDateTime.now());
        record.setDueDate(LocalDateTime.now().plusDays(30)); // 30 days loan period
        record.setStatus(0); // Pending
        record.setRemark(remark);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        
        borrowRecordMapper.insert(record);
        logger.info("Borrow request created: userId={}, bookId={}", userId, bookId);
        return record;
    }
    
    /**
     * Approve borrow request
     */
    @Transactional
    public BorrowRecord approveBorrowRequest(Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }
        if (record.getStatus() != 0) {
            throw new RuntimeException("只能审批待处理的借阅申请");
        }
        
        // Decrease book stock
        bookService.updateStock(record.getBookId(), -1);
        
        record.setStatus(1); // Borrowing
        record.setBorrowDate(LocalDateTime.now());
        record.setDueDate(LocalDateTime.now().plusDays(30));
        record.setUpdatedAt(LocalDateTime.now());
        borrowRecordMapper.updateById(record);
        
        logger.info("Borrow request approved: id={}", recordId);
        return record;
    }
    
    /**
     * Reject borrow request
     */
    @Transactional
    public BorrowRecord rejectBorrowRequest(Long recordId, String reason) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }
        if (record.getStatus() != 0) {
            throw new RuntimeException("只能拒绝待处理的借阅申请");
        }
        
        record.setStatus(4); // Rejected
        record.setRemark(reason);
        record.setUpdatedAt(LocalDateTime.now());
        borrowRecordMapper.updateById(record);
        
        logger.info("Borrow request rejected: id={}", recordId);
        return record;
    }
    
    /**
     * Return book
     */
    @Transactional
    public BorrowRecord returnBook(Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }
        if (record.getStatus() != 1 && record.getStatus() != 3) {
            throw new RuntimeException("该图书未在借阅中");
        }
        
        // Increase book stock
        bookService.updateStock(record.getBookId(), 1);
        
        record.setStatus(2); // Returned
        record.setReturnDate(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        borrowRecordMapper.updateById(record);
        
        logger.info("Book returned: id={}", recordId);
        return record;
    }
    
    /**
     * Get recent borrow records
     */
    public List<BorrowRecord> getRecentBorrows(int limit) {
        return borrowRecordMapper.selectRecentBorrows(limit);
    }
    
    /**
     * Count statistics
     */
    public Long countTotalBorrows() {
        return borrowRecordMapper.countTotalBorrows();
    }
    
    public Long countActiveBorrows() {
        return borrowRecordMapper.countActiveBorrows();
    }
    
    public Long countOverdueBorrows() {
        return borrowRecordMapper.countOverdueBorrows();
    }
    
    public Long countTodayBorrows() {
        return borrowRecordMapper.countTodayBorrows();
    }
    
    public Long countTodayReturns() {
        return borrowRecordMapper.countTodayReturns();
    }
}
