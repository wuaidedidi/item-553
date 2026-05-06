package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Borrow Record Entity
 */
@Data
@TableName("borrow_record")
public class BorrowRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long bookId;
    
    private LocalDateTime borrowDate;
    
    private LocalDateTime dueDate;
    
    private LocalDateTime returnDate;
    
    /**
     * Status: 0-Pending, 1-Borrowing, 2-Returned, 3-Overdue, 4-Rejected
     */
    private Integer status;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * User name (non-database field)
     */
    @TableField(exist = false)
    private String username;
    
    /**
     * Book title (non-database field)
     */
    @TableField(exist = false)
    private String bookTitle;
    
    /**
     * Book ISBN (non-database field)
     */
    @TableField(exist = false)
    private String bookIsbn;
}
