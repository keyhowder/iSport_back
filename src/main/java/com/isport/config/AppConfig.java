package com.isport.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {
    
    private final Server server = new Server();
    private final Database database = new Database();
    private final Security security = new Security();
    private final Logging logging = new Logging();
    
    // Getters
    public Server getServer() {
        return server;
    }
    
    public Database getDatabase() {
        return database;
    }
    
    public Security getSecurity() {
        return security;
    }
    
    public Logging getLogging() {
        return logging;
    }
    
    // Nested classes for different configuration sections
    public static class Server {
        private int port = 8080;
        private String contextPath = "/";
        private int maxThreads = 200;
        private int minThreads = 10;
        
        // Getters and Setters
        public int getPort() {
            return port;
        }
        
        public void setPort(int port) {
            this.port = port;
        }
        
        public String getContextPath() {
            return contextPath;
        }
        
        public void setContextPath(String contextPath) {
            this.contextPath = contextPath;
        }
        
        public int getMaxThreads() {
            return maxThreads;
        }
        
        public void setMaxThreads(int maxThreads) {
            this.maxThreads = maxThreads;
        }
        
        public int getMinThreads() {
            return minThreads;
        }
        
        public void setMinThreads(int minThreads) {
            this.minThreads = minThreads;
        }
    }
    
    public static class Database {
        private String url;
        private String username;
        private String password;
        private String driverClassName;
        private int maxPoolSize = 10;
        private int minIdle = 5;
        private int maxIdle = 10;
        private int initialSize = 5;
        
        // Getters and Setters
        public String getUrl() {
            return url;
        }
        
        public void setUrl(String url) {
            this.url = url;
        }
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
        
        public String getDriverClassName() {
            return driverClassName;
        }
        
        public void setDriverClassName(String driverClassName) {
            this.driverClassName = driverClassName;
        }
        
        public int getMaxPoolSize() {
            return maxPoolSize;
        }
        
        public void setMaxPoolSize(int maxPoolSize) {
            this.maxPoolSize = maxPoolSize;
        }
        
        public int getMinIdle() {
            return minIdle;
        }
        
        public void setMinIdle(int minIdle) {
            this.minIdle = minIdle;
        }
        
        public int getMaxIdle() {
            return maxIdle;
        }
        
        public void setMaxIdle(int maxIdle) {
            this.maxIdle = maxIdle;
        }
        
        public int getInitialSize() {
            return initialSize;
        }
        
        public void setInitialSize(int initialSize) {
            this.initialSize = initialSize;
        }
    }
    
    public static class Security {
        private String jwtSecret;
        private long jwtExpiration = 86400000; // 24 hours
        private boolean enableCors = true;
        
        // Getters and Setters
        public String getJwtSecret() {
            return jwtSecret;
        }
        
        public void setJwtSecret(String jwtSecret) {
            this.jwtSecret = jwtSecret;
        }
        
        public long getJwtExpiration() {
            return jwtExpiration;
        }
        
        public void setJwtExpiration(long jwtExpiration) {
            this.jwtExpiration = jwtExpiration;
        }
        
        public boolean isEnableCors() {
            return enableCors;
        }
        
        public void setEnableCors(boolean enableCors) {
            this.enableCors = enableCors;
        }
    }
    
    public static class Logging {
        private String level = "info";
        private boolean enableRequestLogging = true;
        private boolean enableErrorLogging = true;
        
        // Getters and Setters
        public String getLevel() {
            return level;
        }
        
        public void setLevel(String level) {
            this.level = level;
        }
        
        public boolean isEnableRequestLogging() {
            return enableRequestLogging;
        }
        
        public void setEnableRequestLogging(boolean enableRequestLogging) {
            this.enableRequestLogging = enableRequestLogging;
        }
        
        public boolean isEnableErrorLogging() {
            return enableErrorLogging;
        }
        
        public void setEnableErrorLogging(boolean enableErrorLogging) {
            this.enableErrorLogging = enableErrorLogging;
        }
    }
}