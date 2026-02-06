package com.isport.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    // 处理通用异常
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Response<?> handleException(Exception e) {
        logger.error("Unexpected exception:", e);
        return Response.fail(500, "Internal server error: " + e.getMessage());
    }
    
    // 处理业务异常（自定义异常）
    @ExceptionHandler(BusinessException.class)
    public Response<?> handleBusinessException(BusinessException e) {
        logger.warn("Business exception:", e);
        return Response.fail(e.getCode(), e.getMessage());
    }
    
    // 处理参数验证异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<?> handleValidationException(MethodArgumentNotValidException e) {
        logger.warn("Validation exception:", e);
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");
        return Response.fail(400, message);
    }
    
    // 处理缺失参数异常
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<?> handleMissingParameterException(MissingServletRequestParameterException e) {
        logger.warn("Missing parameter exception:", e);
        return Response.fail(400, "Missing parameter: " + e.getParameterName());
    }
    
    // 处理JSON解析异常
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<?> handleJsonParseException(HttpMessageNotReadableException e) {
        logger.warn("JSON parse exception:", e);
        return Response.fail(400, "Invalid JSON format");
    }
    
    // 处理404异常
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Response<?> handleNotFoundException(NoHandlerFoundException e) {
        logger.warn("Not found exception:", e);
        return Response.fail(404, "Resource not found: " + e.getRequestURL());
    }
}