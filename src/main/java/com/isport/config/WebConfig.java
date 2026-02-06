package com.isport.config;

import com.isport.interceptor.LoginInterceptor;
import com.isport.interceptor.ControllerLogInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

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
                .excludePathPatterns("/api/hello", "/api/wechat/login", "/api/health/check", "/api/health/live");
    }
}