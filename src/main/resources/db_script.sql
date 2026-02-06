-- 数据库初始化脚本
-- 包含所有表结构和初始化数据
-- 以后新增表结构请在此文件中维护

-- 创建数据库
CREATE DATABASE IF NOT EXISTS isports CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE isports;

-- ==================== 基础表结构 ====================

-- 创建场地表
CREATE TABLE IF NOT EXISTS court (
    id INT PRIMARY KEY AUTO_INCREMENT,
    shop_id VARCHAR(50) NOT NULL COMMENT '门店',
    shop_name VARCHAR(50) NOT NULL COMMENT '门店名称',
    court_id VARCHAR(50) NOT NULL COMMENT '场地',
    court_name VARCHAR(50) NOT NULL COMMENT '场地名称',
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '场地状态: AVAILABLE(可用), MAINTENANCE(维护中)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场地表';

-- 创建预约表
CREATE TABLE IF NOT EXISTS reservation (
    id INT PRIMARY KEY AUTO_INCREMENT,
    shop_id  VARCHAR(50)  NOT NULL COMMENT '门店ID',
    court_id  VARCHAR(50)  NOT NULL COMMENT '场地ID',
    user_id VARCHAR(50) NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) NOT NULL COMMENT '用户名称',
    user_avatar VARCHAR(255) COMMENT '用户头像',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status VARCHAR(20) NOT NULL DEFAULT 'RESERVED' COMMENT '预约状态: RESERVED(已预约), CANCELLED(已取消)',
    biz_date VARCHAR(255) COMMENT '日期',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 创建预约时间索引，用于提高查询效率
CREATE INDEX idx_reservation_time ON reservation(start_time, end_time);
CREATE INDEX idx_reservation_court_time ON reservation(court_id, start_time, end_time);

-- ==================== 通用数据表 ====================

-- 创建通用数据表
CREATE TABLE IF NOT EXISTS content (
    id INT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(256) NOT NULL COMMENT '配置类型',
    data text COMMENT 'json数据',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通用数据标';

-- ==================== 用户和登录表 ====================

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `openid` VARCHAR(100) NOT NULL COMMENT '微信小程序openid',
    `unionid` VARCHAR(100) COMMENT '微信unionid',
    `nickname` VARCHAR(100) COMMENT '用户昵称',
    `avatar_url` VARCHAR(255) COMMENT '用户头像',
    `gender` TINYINT COMMENT '性别：0未知，1男，2女',
    `phone_number` VARCHAR(20) COMMENT '手机号码',
    `country` VARCHAR(50) COMMENT '国家',
    `province` VARCHAR(50) COMMENT '省份',
    `city` VARCHAR(50) COMMENT '城市',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
CREATE INDEX `idx_openid` ON `user`(`openid`);

-- 创建登录凭证表
CREATE TABLE IF NOT EXISTS `login_token` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `openid` VARCHAR(100) NOT NULL COMMENT '微信小程序openid',
    `token` VARCHAR(255) NOT NULL COMMENT '登录令牌',
    `expire_time` DATETIME NOT NULL COMMENT '过期时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`openid`) REFERENCES `user`(`openid`) ON DELETE CASCADE,
    UNIQUE KEY `uk_token` (`token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录凭证表';

-- 创建索引，提高查询效率
CREATE INDEX `idx_openid` ON `login_token`(`openid`);
CREATE INDEX `idx_expire_time` ON `login_token`(`expire_time`);

-- ==================== 初始化数据 ====================

-- 插入4个场地
INSERT INTO court (shop_id,shop_name,court_id,court_name,status) VALUES
('xhb','旗舰店','1','场地1', 'AVAILABLE'),
('xhb','旗舰店','2','场地2', 'AVAILABLE'),
('xhb','旗舰店','3','场地3', 'AVAILABLE'),
('xhb','旗舰店','4','场地4', 'AVAILABLE');

-- 插入测试数据
INSERT INTO content (type, data) VALUES ('home', '{"banner": [{"id": 1, "title": "Welcome to iSport", "image": "banner1.jpg"}], "featured": [{"id": 1, "title": "Featured Sport", "description": "Check out our featured sport activities"}]}');
INSERT INTO content (type, data) VALUES ('home', '{"news": [{"id": 1, "title": "Latest News", "content": "New sport events coming soon"}], "upcoming": [{"id": 1, "title": "Upcoming Events", "date": "2026-03-01"}]}');
