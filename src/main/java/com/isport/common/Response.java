package com.isport.common;

import java.time.LocalDateTime;

public class Response<T> {
    private int code;
    private String message;
    private T data;
    private boolean success;
    private LocalDateTime timestamp;
    
    private Response(int code, String message, T data, boolean success) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.success = success;
        this.timestamp = LocalDateTime.now();
    }
    
    // 成功响应
    public static <T> Response<T> success(T data) {
        return new Response<>(200, "success", data, true);
    }
    
    public static <T> Response<T> success(String message, T data) {
        return new Response<>(200, message, data, true);
    }
    
    public static <T> Response<T> success() {
        return new Response<>(200, "success", null, true);
    }
    
    // 失败响应
    public static <T> Response<T> fail(int code, String message) {
        return new Response<>(code, message, null, false);
    }
    
    public static <T> Response<T> fail(String message) {
        return new Response<>(500, message, null, false);
    }
    
    public static <T> Response<T> fail(int code, String message, T data) {
        return new Response<>(code, message, data, false);
    }
    
    // Getters
    public int getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
    
    public T getData() {
        return data;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}