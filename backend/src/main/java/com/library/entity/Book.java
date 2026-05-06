package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Book Entity
 */
@Data
@TableName("book")
public class Book {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String isbn;
    
    private String title;
    
    private String author;
    
    private String publisher;
    
    private LocalDate publishDate;
    
    private String coverImage;
    
    private String description;
    
    private Long categoryId;
    
    private Integer totalStock;
    
    private Integer availableStock;
    
    private String location;
    
    /**
     * Status: 0-Off shelf, 1-On shelf
     */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * Category name (non-database field)
     */
    @TableField(exist = false)
    private String categoryName;
}
