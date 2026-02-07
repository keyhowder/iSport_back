package com.isport.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.isport.common.RequestContext;
import com.isport.common.TraceUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

/**
 * 控制器日志拦截器
 * 用于记录接口请求的摘要和详细信息
 */
@Component
public class ControllerLogInterceptor implements HandlerInterceptor {

    private static final Logger digestLogger = LoggerFactory.getLogger("com.isport.interceptor.ControllerDigestInterceptor");
    private static final Logger detailLogger = LoggerFactory.getLogger("com.isport.interceptor.ControllerDetailInterceptor");
    private static final Logger logger = LoggerFactory.getLogger(ControllerLogInterceptor.class);
    private static final String REQUEST_ID_ATTR = "requestId";

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 记录请求开始时间
        request.setAttribute("startTime", System.currentTimeMillis());

        // 生成请求ID
        String requestId = generateRequestId();
        request.setAttribute(REQUEST_ID_ATTR, requestId);

        // 处理trace ID
        String traceId = TraceUtils.getTraceId(request.getHeader("X-Trace-Id"));
        // 存储到请求上下文
        RequestContext.setTraceId(traceId);
        // 存储到MDC，以便日志输出
        MDC.put("traceId", traceId);
        // 将trace ID添加到响应头，便于后续请求串联
        response.setHeader("X-Trace-Id", traceId);

        // 记录请求信息（从RequestLogInterceptor合并）
        detailLogger.info("Request received [{}]: {} {} from {} with params: {}",
                requestId,
                request.getMethod(),
                request.getRequestURI(),
                request.getRemoteAddr(),
                request.getQueryString());

        // 记录详细请求信息
        detailLogger.info("Request: {} {}", request.getMethod(), request.getRequestURI());
        detailLogger.info("Headers: {}", request.getHeaderNames());

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 读取请求体（仅用于日志记录，不影响实际业务）
        String requestBody = "";
        try {
            if (request instanceof ContentCachingRequestWrapper) {
                ContentCachingRequestWrapper wrapper = (ContentCachingRequestWrapper) request;
                byte[] content = wrapper.getContentAsByteArray();
                if (content.length > 0) {
                    requestBody = new String(content, wrapper.getCharacterEncoding());
                    // 对请求体进行适当精简，避免记录过大的内容
                    String trimmedBody = requestBody.length() > 1000 ? requestBody.substring(0, 1000) + "..." : requestBody;
                    detailLogger.info("Request Body: {}", trimmedBody);
                }
            }
        } catch (UnsupportedEncodingException e) {
            logger.warn("读取请求体失败: {}", e.getMessage());
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 计算请求处理时间
        long startTime = (long) request.getAttribute("startTime");
        long endTime = System.currentTimeMillis();
        long processingTime = endTime - startTime;

        // 获取请求ID
        String requestId = (String) request.getAttribute(REQUEST_ID_ATTR);

        // 获取用户信息（如果已登录）
        String openid = RequestContext.getOpenid();

        // 获取请求路径作为接口名字
        String requestPath = request.getRequestURI();

        // 记录摘要信息（用逗号分隔）
        String digestMessage = String.format("%s,%s,%d,%s,%d",
                request.getMethod(),
                requestPath,
                response.getStatus(),
                openid != null ? openid : "null",
                processingTime
        );
        digestLogger.info(digestMessage);

        // 记录响应信息（从RequestLogInterceptor合并）
        detailLogger.info("Request completed [{}]: {} {} with status {} in {}ms",
                requestId,
                request.getMethod(),
                requestPath,
                response.getStatus(),
                processingTime);

        // 如果有异常，记录异常信息
        if (ex != null) {
            // 从RequestLogInterceptor合并的异常记录
            detailLogger.error("Request failed [{}]: {} {}",
                    requestId,
                    request.getMethod(),
                    requestPath,
                    ex);
        }

        // 清理MDC中的trace ID，避免内存泄漏
        MDC.remove("traceId");
        // 清理请求上下文
        RequestContext.clear();
    }

    // 生成请求ID（从RequestLogInterceptor合并）
    private String generateRequestId() {
        return "REQ-" + System.currentTimeMillis() + "-" + (int) (Math.random() * 1000);
    }
}
