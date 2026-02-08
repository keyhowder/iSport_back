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
            "/api/admin/**",
            "/api/config/**",
            "/swagger-ui",
            "/v3/api-docs"
    };

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestUri = request.getRequestURI();
        logger.info("拦截请求: {}", requestUri);

        // 检查是否是不需要登录的路径
        for (String excludePath : EXCLUDE_PATHS) {
            if (matchPath(requestUri, excludePath)) {
                logger.info("跳过登录校验: {}, 匹配模式: {}", requestUri, excludePath);
                return true;
            } else {
                logger.info("路径不匹配: {}, 模式: {}", requestUri, excludePath);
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

        // 验证token并获取用户信息（只查询一次数据库）
        var user = wechatLoginService.getUserByToken(token);
        if (user == null) {
            logger.warn("无效的登录token: {}", requestUri);
            return handleUnauthorized(response, "登录已过期，请重新登录");
        }

        // 验证成功，将用户信息存储到请求上下文中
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

    /**
     * 路径匹配方法，支持通配符模式
     * @param requestUri 请求路径
     * @param pattern 匹配模式
     * @return 是否匹配
     */
    private boolean matchPath(String requestUri, String pattern) {
        // 如果模式以/**结尾，则检查请求路径是否以模式前缀开头
        if (pattern.endsWith("/**")) {
            String prefix = pattern.substring(0, pattern.length() - 3);
            return requestUri.startsWith(prefix);
        }
        // 否则使用精确匹配
        return requestUri.equals(pattern);
    }
}
