package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * User Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * Find user by username
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    User findByUsername(String username);
    
    /**
     * Count active users
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE status = 1")
    Long countActiveUsers();
}
