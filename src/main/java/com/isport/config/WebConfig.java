package com.isport.config;

import com.isport.interceptor.LoginInterceptor;
import com.isport.interceptor.ControllerLogInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.util.ContentCachingRequestWrapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

import java.io.IOException;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Autowired
    private LoginInterceptor loginInterceptor;
    
    @Autowired
    private ControllerLogInterceptor controllerLogInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册合并后的控制器日志拦截器，拦截所有请求
        // 该拦截器包含了原RequestLogInterceptor和ControllerLogInterceptor的所有功能
        registry.addInterceptor(controllerLogInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/error"); // 排除错误路径
        
        // 注册登录态校验拦截器
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/hello", "/api/wechat/login", "/api/health/check", "/api/health/live", "/api/admin/**", "/api/config/**");
    }
    
    @Bean
    public FilterRegistrationBean<RequestCachingFilter> requestCachingFilter() {
        FilterRegistrationBean<RequestCachingFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RequestCachingFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(1);
        return registrationBean;
    }
    
    /**
     * 请求缓存过滤器，用于包装请求为ContentCachingRequestWrapper
     * 这样拦截器和控制器都能读取请求体
     */
    public static class RequestCachingFilter extends OncePerRequestFilter {
        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
            // 包装请求为ContentCachingRequestWrapper
            ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
            filterChain.doFilter(wrappedRequest, response);
        }
    }
}