package com.isport.common;

import com.isport.model.entity.User;

/**
 * 请求上下文类，用于存储和获取请求相关的用户信息
 * 使用ThreadLocal实现线程隔离，确保每个请求的上下文独立
 */
public class RequestContext {

    // 使用ThreadLocal存储用户信息，确保线程安全
    private static final ThreadLocal<User> userThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<String> traceIdThreadLocal = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void setCurrentUser(User user) {
        userThreadLocal.set(user);
    }

    /**
     * 获取当前用户
     */
    public static User getCurrentUser() {
        return userThreadLocal.get();
    }

    /**
     * 获取用户openid
     */
    public static String getOpenid() {
        User user = userThreadLocal.get();
        return user != null ? user.getOpenid() : null;
    }

    /**
     * 设置trace ID
     */
    public static void setTraceId(String traceId) {
        traceIdThreadLocal.set(traceId);
    }

    /**
     * 获取trace ID
     */
    public static String getTraceId() {
        return traceIdThreadLocal.get();
    }

    /**
     * 清理当前线程的上下文信息
     * 必须在请求结束后调用，避免内存泄漏
     */
    public static void clear() {
        userThreadLocal.remove();
        traceIdThreadLocal.remove();
    }
}
