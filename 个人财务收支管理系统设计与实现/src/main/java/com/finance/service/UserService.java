package com.finance.service;

import com.finance.dao.UserDAO;
import com.finance.model.User;

/**
 * 用户业务逻辑层
 */
public class UserService {
    private UserDAO userDAO = new UserDAO();
    
    /**
     * 用户登录
     */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        if (password == null || password.trim().isEmpty()) {
            return null;
        }
        
        return userDAO.login(username, password);
    }
    
    /**
     * 用户注册
     */
    public boolean register(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return false;
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return false;
        }
        
        // 检查用户名是否已存在
        if (userDAO.usernameExists(user.getUsername())) {
            return false;
        }
        
        return userDAO.register(user);
    }
    
    /**
     * 获取用户信息
     */
    public User getUserById(Integer userId) {
        return userDAO.getUserById(userId);
    }
}

