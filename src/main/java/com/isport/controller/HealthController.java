package com.isport.controller;

import com.isport.common.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    
    private static final Logger logger = LoggerFactory.getLogger(HealthController.class);
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // 基本健康检查
    @GetMapping("/check")
    public Response<?> healthCheck() {
        logger.info("Health check requested");
        
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("timestamp", LocalDateTime.now());
        healthInfo.put("service", "iSport Backend");
        
        return Response.success(healthInfo);
    }
    
    // 详细健康检查
    @GetMapping("/detail")
    public Response<?> detailedHealthCheck() {
        logger.info("Detailed health check requested");
        
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("timestamp", LocalDateTime.now());
        healthInfo.put("service", "iSport Backend");
        
        // 检查数据库连接
        try {
            jdbcTemplate.execute("SELECT 1");
            healthInfo.put("database", "UP");
        } catch (Exception e) {
            logger.error("Database health check failed:", e);
            healthInfo.put("database", "DOWN");
            healthInfo.put("database_error", e.getMessage());
        }
        
        // 检查系统信息
        Map<String, Object> systemInfo = new HashMap<>();
        systemInfo.put("java_version", System.getProperty("java.version"));
        systemInfo.put("os_name", System.getProperty("os.name"));
        systemInfo.put("os_version", System.getProperty("os.version"));
        systemInfo.put("available_processors", Runtime.getRuntime().availableProcessors());
        systemInfo.put("free_memory_mb", Runtime.getRuntime().freeMemory() / 1024 / 1024);
        systemInfo.put("total_memory_mb", Runtime.getRuntime().totalMemory() / 1024 / 1024);
        
        healthInfo.put("system", systemInfo);
        
        return Response.success(healthInfo);
    }
    
    // 就绪检查（用于Kubernetes等容器编排）
    @GetMapping("/ready")
    public Response<?> readinessCheck() {
        logger.info("Readiness check requested");
        
        try {
            // 检查数据库连接
            jdbcTemplate.execute("SELECT 1");
            return Response.success("Ready");
        } catch (Exception e) {
            logger.error("Readiness check failed:", e);
            return Response.fail(503, "Not ready: " + e.getMessage());
        }
    }
    
    // 存活检查（用于Kubernetes等容器编排）
    @GetMapping("/live")
    public Response<?> livenessCheck() {
        logger.info("Liveness check requested");
        return Response.success("Alive");
    }
}