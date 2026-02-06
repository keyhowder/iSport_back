package com.isport.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class RequestLogInterceptor implements HandlerInterceptor {
    
    private static final Logger logger = LoggerFactory.getLogger(RequestLogInterceptor.class);
    private static final String START_TIME_ATTR = "startTime";
    private static final String REQUEST_ID_ATTR = "requestId";
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 记录请求开始时间
        LocalDateTime startTime = LocalDateTime.now();
        request.setAttribute(START_TIME_ATTR, startTime);
        
        // 生成请求ID
        String requestId = generateRequestId();
        request.setAttribute(REQUEST_ID_ATTR, requestId);
        
        // 记录请求信息
        logger.info("Request received [{}]: {} {} from {} with params: {}",
                requestId,
                request.getMethod(),
                request.getRequestURI(),
                request.getRemoteAddr(),
                request.getQueryString());
        
        return true;
    }
    
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 可以在这里记录响应信息
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 计算请求处理时间
        LocalDateTime startTime = (LocalDateTime) request.getAttribute(START_TIME_ATTR);
        LocalDateTime endTime = LocalDateTime.now();
        long duration = ChronoUnit.MILLIS.between(startTime, endTime);
        
        // 获取请求ID
        String requestId = (String) request.getAttribute(REQUEST_ID_ATTR);
        
        // 记录响应信息
        logger.info("Request completed [{}]: {} {} with status {} in {}ms",
                requestId,
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                duration);
        
        // 记录异常信息
        if (ex != null) {
            logger.error("Request failed [{}]: {} {}",
                    requestId,
                    request.getMethod(),
                    request.getRequestURI(),
                    ex);
        }
    }
    
    // 生成请求ID
    private String generateRequestId() {
        return "REQ-" + System.currentTimeMillis() + "-" + (int) (Math.random() * 1000);
    }
}