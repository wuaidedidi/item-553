package com.library.controller;

import com.library.common.PageResult;
import com.library.common.Result;
import com.library.entity.Book;
import com.library.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Book Controller
 */
@RestController
@RequestMapping("/book")
public class BookController {
    
    @Autowired
    private BookService bookService;
    
    /**
     * Get book list with pagination
     */
    @GetMapping("/list")
    public Result<PageResult<Book>> getBookList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        PageResult<Book> result = bookService.getBookList(page, size, keyword, categoryId);
        return Result.success(result);
    }
    
    /**
     * Get book by ID
     */
    @GetMapping("/{id}")
    public Result<Book> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        return Result.success(book);
    }
    
    /**
     * Create book
     */
    @PostMapping
    public Result<Book> createBook(@RequestBody Book book) {
        Book created = bookService.createBook(book);
        return Result.success("图书添加成功", created);
    }
    
    /**
     * Update book
     */
    @PutMapping("/{id}")
    public Result<Book> updateBook(@PathVariable Long id, @RequestBody Book book) {
        Book updated = bookService.updateBook(id, book);
        return Result.success("图书更新成功", updated);
    }
    
    /**
     * Delete book
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success("图书删除成功", null);
    }
}
