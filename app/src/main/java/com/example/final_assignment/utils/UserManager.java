package com.example.final_assignment.utils;

import com.example.final_assignment.bean.UserBean;

/**
 * 用户会话管理器 - 单例模式
 * 管理当前登录用户信息
 */
public class UserManager {

    private static UserManager instance;
    private UserBean currentUser;

    private UserManager() {}

    public static UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    /**
     * 设置当前登录用户
     */
    public void setCurrentUser(UserBean user) {
        this.currentUser = user;
    }

    /**
     * 获取当前登录用户
     */
    public UserBean getCurrentUser() {
        return currentUser;
    }

    /**
     * 获取当前用户ID
     */
    public int getCurrentUserId() {
        return currentUser != null ? currentUser.getId() : -1;
    }

    /**
     * 获取当前用户名
     */
    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : "";
    }

    /**
     * 是否已登录
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * 登出
     */
    public void logout() {
        currentUser = null;
    }
}