package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.PageResult;
import com.library.dto.*;
import com.library.entity.User;
import com.library.mapper.UserMapper;
import com.library.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * User Service
 */
@Service
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * User login
     */
    public Map<String, Object> login(LoginRequest request) {
        logger.info("User login attempt: {}", request.getUsername());
        
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (user.getStatus() != 1) {
            throw new RuntimeException("用户账户已被禁用");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", convertToDTO(user));
        
        logger.info("User login successful: {}", request.getUsername());
        return result;
    }
    
    /**
     * User register
     */
    @Transactional
    public UserDTO register(RegisterRequest request) {
        logger.info("User register attempt: {}", request.getUsername());
        
        // Check if username exists
        User existingUser = userMapper.findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(2); // Default role: Reader
        user.setStatus(1); // Active
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        userMapper.insert(user);
        
        logger.info("User register successful: {}", request.getUsername());
        return convertToDTO(user);
    }
    
    /**
     * Get user by ID
     */
    public UserDTO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return convertToDTO(user);
    }
    
    /**
     * Get user list with pagination
     */
    public PageResult<UserDTO> getUserList(int page, int size, String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword)
                    .or().like(User::getEmail, keyword)
                    .or().like(User::getPhone, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        
        Page<User> result = userMapper.selectPage(pageParam, wrapper);
        
        return PageResult.of(
                result.getRecords().stream().map(this::convertToDTO).toList(),
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }
    
    /**
     * Update user
     */
    @Transactional
    public UserDTO updateUser(Long id, User updateData) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (updateData.getEmail() != null) {
            user.setEmail(updateData.getEmail());
        }
        if (updateData.getPhone() != null) {
            user.setPhone(updateData.getPhone());
        }
        if (updateData.getAvatar() != null) {
            user.setAvatar(updateData.getAvatar());
        }
        if (updateData.getRole() != null) {
            user.setRole(updateData.getRole());
        }
        if (updateData.getStatus() != null) {
            user.setStatus(updateData.getStatus());
        }
        user.setUpdatedAt(LocalDateTime.now());
        
        userMapper.updateById(user);
        
        logger.info("User updated: {}", user.getUsername());
        return convertToDTO(user);
    }
    
    /**
     * Change password
     */
    @Transactional
    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        
        logger.info("Password changed for user: {}", user.getUsername());
    }
    
    /**
     * Delete user
     */
    @Transactional
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        userMapper.deleteById(id);
        logger.info("User deleted: {}", user.getUsername());
    }
    
    /**
     * Count active users
     */
    public Long countActiveUsers() {
        return userMapper.countActiveUsers();
    }
    
    /**
     * Convert User to UserDTO
     */
    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);
        
        // Set role name
        switch (user.getRole()) {
            case 0 -> dto.setRoleName("管理员");
            case 1 -> dto.setRoleName("图书管理员");
            case 2 -> dto.setRoleName("读者");
            default -> dto.setRoleName("未知");
        }
        
        // Set status name
        dto.setStatusName(user.getStatus() == 1 ? "正常" : "禁用");
        
        return dto;
    }
}
