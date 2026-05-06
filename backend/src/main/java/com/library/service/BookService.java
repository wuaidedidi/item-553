package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.PageResult;
import com.library.entity.Book;
import com.library.mapper.BookMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Book Service
 */
@Service
public class BookService {
    
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    
    @Autowired
    private BookMapper bookMapper;
    
    /**
     * Get book list with pagination
     */
    public PageResult<Book> getBookList(int page, int size, String keyword, Long categoryId) {
        Page<Book> pageParam = new Page<>(page, size);
        IPage<Book> result = bookMapper.selectBookWithCategory(pageParam, keyword, categoryId);
        return PageResult.of(result);
    }
    
    /**
     * Get book by ID
     */
    public Book getBookById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        return book;
    }
    
    /**
     * Create book
     */
    @Transactional
    public Book createBook(Book book) {
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());
        if (book.getStatus() == null) {
            book.setStatus(1);
        }
        if (book.getAvailableStock() == null) {
            book.setAvailableStock(book.getTotalStock());
        }
        bookMapper.insert(book);
        logger.info("Book created: {}", book.getTitle());
        return book;
    }
    
    /**
     * Update book
     */
    @Transactional
    public Book updateBook(Long id, Book updateData) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        
        if (updateData.getIsbn() != null) {
            book.setIsbn(updateData.getIsbn());
        }
        if (updateData.getTitle() != null) {
            book.setTitle(updateData.getTitle());
        }
        if (updateData.getAuthor() != null) {
            book.setAuthor(updateData.getAuthor());
        }
        if (updateData.getPublisher() != null) {
            book.setPublisher(updateData.getPublisher());
        }
        if (updateData.getPublishDate() != null) {
            book.setPublishDate(updateData.getPublishDate());
        }
        if (updateData.getCoverImage() != null) {
            book.setCoverImage(updateData.getCoverImage());
        }
        if (updateData.getDescription() != null) {
            book.setDescription(updateData.getDescription());
        }
        if (updateData.getCategoryId() != null) {
            book.setCategoryId(updateData.getCategoryId());
        }
        if (updateData.getTotalStock() != null) {
            int diff = updateData.getTotalStock() - book.getTotalStock();
            book.setTotalStock(updateData.getTotalStock());
            book.setAvailableStock(book.getAvailableStock() + diff);
        }
        if (updateData.getLocation() != null) {
            book.setLocation(updateData.getLocation());
        }
        if (updateData.getStatus() != null) {
            book.setStatus(updateData.getStatus());
        }
        book.setUpdatedAt(LocalDateTime.now());
        
        bookMapper.updateById(book);
        logger.info("Book updated: {}", book.getTitle());
        return book;
    }
    
    /**
     * Delete book
     */
    @Transactional
    public void deleteBook(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        bookMapper.deleteById(id);
        logger.info("Book deleted: {}", book.getTitle());
    }
    
    /**
     * Count total books
     */
    public Long countTotalBooks() {
        return bookMapper.countTotalBooks();
    }
    
    /**
     * Count available books
     */
    public Long countAvailableBooks() {
        return bookMapper.sumAvailableStock();
    }
    
    /**
     * Update book stock (for borrow/return)
     */
    @Transactional
    public void updateStock(Long bookId, int delta) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        
        int newStock = book.getAvailableStock() + delta;
        if (newStock < 0) {
            throw new RuntimeException("库存不足");
        }
        if (newStock > book.getTotalStock()) {
            newStock = book.getTotalStock();
        }
        
        book.setAvailableStock(newStock);
        book.setUpdatedAt(LocalDateTime.now());
        bookMapper.updateById(book);
    }
}
