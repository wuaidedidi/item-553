package com.library.controller;

import com.library.common.PageResult;
import com.library.common.Result;
import com.library.dto.PasswordChangeRequest;
import com.library.dto.UserDTO;
import com.library.entity.User;
import com.library.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * User Controller
 */
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * Get current user profile
     */
    @GetMapping("/profile")
    public Result<UserDTO> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserDTO user = userService.getUserById(userId);
        return Result.success(user);
    }
    
    /**
     * Update current user profile
     */
    @PutMapping("/profile")
    public Result<UserDTO> updateProfile(HttpServletRequest request, @RequestBody User updateData) {
        Long userId = (Long) request.getAttribute("userId");
        UserDTO user = userService.updateUser(userId, updateData);
        return Result.success("个人资料更新成功", user);
    }
    
    /**
     * Change password
     */
    @PostMapping("/change-password")
    public Result<Void> changePassword(HttpServletRequest request, @Valid @RequestBody PasswordChangeRequest passwordRequest) {
        Long userId = (Long) request.getAttribute("userId");
        userService.changePassword(userId, passwordRequest);
        return Result.success("密码修改成功", null);
    }
    
    /**
     * Get user list (admin only)
     */
    @GetMapping("/list")
    public Result<PageResult<UserDTO>> getUserList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        PageResult<UserDTO> result = userService.getUserList(page, size, keyword);
        return Result.success(result);
    }
    
    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    public Result<UserDTO> getUserById(@PathVariable Long id) {
        UserDTO user = userService.getUserById(id);
        return Result.success(user);
    }
    
    /**
     * Update user (admin only)
     */
    @PutMapping("/{id}")
    public Result<UserDTO> updateUser(@PathVariable Long id, @RequestBody User updateData) {
        UserDTO user = userService.updateUser(id, updateData);
        return Result.success("用户更新成功", user);
    }
    
    /**
     * Delete user (admin only)
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("用户删除成功", null);
    }
}
