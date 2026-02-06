package com.isport.common;

import com.isport.model.User;

/**
 * 请求上下文类，用于存储和获取请求相关的用户信息
 * 使用ThreadLocal实现线程隔离，确保每个请求的上下文独立
 */
public class RequestContext {

    // 使用ThreadLocal存储用户信息，确保线程安全
    private static final ThreadLocal<User> userThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<Integer> userIdThreadLocal = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void setCurrentUser(User user) {
        userThreadLocal.set(user);
        if (user != null) {
            userIdThreadLocal.set(user.getId());
        }
    }

    /**
     * 获取当前用户
     */
    public static User getCurrentUser() {
        return userThreadLocal.get();
    }

    /**
     * 获取当前用户ID
     */
    public static Integer getCurrentUserId() {
        return userIdThreadLocal.get();
    }

    /**
     * 清理当前线程的上下文信息
     * 必须在请求结束后调用，避免内存泄漏
     */
    public static void clear() {
        userThreadLocal.remove();
        userIdThreadLocal.remove();
    }
}
