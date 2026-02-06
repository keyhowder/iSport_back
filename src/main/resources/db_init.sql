-- 创建数据库
CREATE DATABASE IF NOT EXISTS isports CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE isports;

-- 创建场地表
CREATE TABLE IF NOT EXISTS court (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '场地名称',
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '场地状态: AVAILABLE(可用), MAINTENANCE(维护中)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场地表';

-- 创建预约表
CREATE TABLE IF NOT EXISTS reservation (
    id INT PRIMARY KEY AUTO_INCREMENT,
    court_id INT NOT NULL COMMENT '场地ID',
    user_id VARCHAR(50) NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) NOT NULL COMMENT '用户名称',
    user_avatar VARCHAR(255) COMMENT '用户头像',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status VARCHAR(20) NOT NULL DEFAULT 'RESERVED' COMMENT '预约状态: RESERVED(已预约), CANCELLED(已取消)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (court_id) REFERENCES court(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 创建预约时间索引，用于提高查询效率
CREATE INDEX idx_reservation_time ON reservation(start_time, end_time);
CREATE INDEX idx_reservation_court_time ON reservation(court_id, start_time, end_time);

-- 插入4个场地
INSERT INTO court (name, status) VALUES
('场地1', 'AVAILABLE'),
('场地2', 'AVAILABLE'),
('场地3', 'AVAILABLE'),
('场地4', 'AVAILABLE');
