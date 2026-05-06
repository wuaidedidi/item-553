package com.library.config;

import com.library.entity.User;
import com.library.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data Initializer - Ensures default users have correct passwords at startup
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    private static final String DEFAULT_PASSWORD = "123456";
    
    @Override
    public void run(String... args) {
        logger.info("Initializing default user passwords...");
        
        // Fix passwords for default users
        fixUserPassword("admin");
        fixUserPassword("librarian");
        fixUserPassword("reader1");
        fixUserPassword("reader2");
        fixUserPassword("zhangsan");
        
        logger.info("Default user passwords initialized successfully.");
    }
    
    private void fixUserPassword(String username) {
        User user = userMapper.findByUsername(username);
        if (user != null) {
            // Always update to ensure password is correct with current PasswordEncoder
            String encodedPassword = passwordEncoder.encode(DEFAULT_PASSWORD);
            user.setPassword(encodedPassword);
            userMapper.updateById(user);
            logger.debug("Password updated for user: {}", username);
        }
    }
}
