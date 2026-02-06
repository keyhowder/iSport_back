package com.isport.common;

import java.util.UUID;

/**
 * Trace追踪工具类
 * 用于生成和管理trace ID，便于日志串联排查
 */
public class TraceUtils {

    /**
     * 生成唯一的trace ID
     * 使用UUID生成，确保全局唯一性
     * 
     * @return 唯一的trace ID
     */
    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 从请求头中获取trace ID
     * 如果请求头中没有，则生成一个新的
     * 
     * @param traceId 请求头中的trace ID
     * @return trace ID
     */
    public static String getTraceId(String traceId) {
        return traceId != null && !traceId.isEmpty() ? traceId : generateTraceId();
    }

    /**
     * 从请求上下文中获取trace ID
     * 如果上下文中没有，则生成一个新的
     * 
     * @return trace ID
     */
    public static String getCurrentTraceId() {
        String traceId = RequestContext.getTraceId();
        return traceId != null && !traceId.isEmpty() ? traceId : generateTraceId();
    }
}
