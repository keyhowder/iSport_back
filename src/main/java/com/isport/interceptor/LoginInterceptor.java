package com.isport.interceptor;

import com.isport.common.RequestContext;
import com.isport.service.WechatLoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(LoginInterceptor.class);

    @Autowired
    private WechatLoginService wechatLoginService;

    // 不需要登录的路径
    private static final String[] EXCLUDE_PATHS = {
            "/api/hello",
            "/api/wechat/login",
            "/api/health/check",
            "/api/health/live",
            "/swagger-ui",
            "/v3/api-docs"
    };

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestUri = request.getRequestURI();
        logger.debug("拦截请求: {}", requestUri);

        // 检查是否是不需要登录的路径
        for (String excludePath : EXCLUDE_PATHS) {
            if (requestUri.startsWith(excludePath)) {
                logger.debug("跳过登录校验: {}", requestUri);
                return true;
            }
        }

        // 检查Authorization header
        String authorization = request.getHeader("Authorization");
        if (authorization == null || authorization.isEmpty()) {
            logger.warn("缺少Authorization header: {}", requestUri);
            return handleUnauthorized(response, "缺少认证信息");
        }

        // 提取token
        String token = authorization.replace("Bearer ", "");
        if (token == null || token.isEmpty()) {
            logger.warn("无效的Authorization token: {}", requestUri);
            return handleUnauthorized(response, "无效的认证信息");
        }

        // 验证token
        boolean isValid = wechatLoginService.validateToken(token);
        if (!isValid) {
            logger.warn("无效的登录token: {}", requestUri);
            return handleUnauthorized(response, "登录已过期，请重新登录");
        }

        // 验证成功，将用户信息存储到请求上下文中
        var user = wechatLoginService.getUserByToken(token);
        RequestContext.setCurrentUser(user);
        logger.debug("登录态校验通过: {}, 用户ID: {}", requestUri, user.getId());

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 不需要处理
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清理请求上下文，避免ThreadLocal内存泄漏
        RequestContext.clear();
        logger.debug("清理请求上下文");
    }

    /**
     * 处理未授权请求
     */
    private boolean handleUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = response.getWriter();
        writer.write("{\"code\":401,\"message\":\"" + message + "\",\"data\":null,\"success\":false}");
        writer.flush();
        writer.close();
        return false;
    }
}
