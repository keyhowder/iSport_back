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
    status VARCHAR(20) NOT NULL DEFAULT 'RESERVED' COMMENT '预约状态: RESERVED(已预约), CANCELLED(已取消)',
    biz_date VARCHAR(255) COMMENT '日期',
    biz_hour INT COMMENT '小时',
    biz_time VARCHAR(20) COMMENT '日期时间组合，格式：2025-01-01-00',
    deleted_at DATETIME DEFAULT NULL COMMENT '删除时间（软删除标记）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 添加部分唯一索引，只对有效预约生效
CREATE UNIQUE INDEX uk_reservation_active ON reservation (shop_id, court_id, biz_date, biz_hour, deleted_at) ;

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
INSERT INTO content (type, data) VALUES
     ('home', '{"banner": [{"id": 1, "title": "Welcome to iSport", "image": "banner1.jpg"}], "featured": [{"id": 1, "title": "Featured Sport", "description": "Check out our featured sport activities"}]}');
INSERT INTO content (type, data) VALUES
     ('home', '{"news": [{"id": 1, "title": "Latest News", "content": "New sport events coming soon"}], "upcoming": [{"id": 1, "title": "Upcoming Events", "date": "2026-03-01"}]}');

-- ==================== 卡券相关表 ====================

-- 创建卡券模板表
CREATE TABLE IF NOT EXISTS coupon_template (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '卡券名称',
    type VARCHAR(20) NOT NULL COMMENT '卡券类型: RECHARGE(充值卡), PERIOD(期限卡), TIMES(次卡)',
    face_value DECIMAL(10,2) NOT NULL COMMENT '面值',
    actual_amount DECIMAL(10,2) NOT NULL COMMENT '实际金额',
    give_amount DECIMAL(10,2) DEFAULT 0 COMMENT '赠送金额(仅充值卡)',
    period_days INT DEFAULT 0 COMMENT '有效期天数(仅期限卡)',
    times INT DEFAULT 0 COMMENT '使用次数(仅次卡)',
    description TEXT COMMENT '卡券描述',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE(可用), INACTIVE(不可用)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卡券模板表';

-- 创建用户卡券表
CREATE TABLE IF NOT EXISTS user_coupon (
    id INT PRIMARY KEY AUTO_INCREMENT,
    template_id INT NOT NULL COMMENT '卡券模板ID',
    openid VARCHAR(100) NOT NULL COMMENT '用户openid',
    coupon_no VARCHAR(50) NOT NULL COMMENT '卡券编号',
    type VARCHAR(20) NOT NULL COMMENT '卡券类型: RECHARGE(充值卡), PERIOD(期限卡), TIMES(次卡)',
    status VARCHAR(20) NOT NULL DEFAULT 'UNUSED' COMMENT '状态: UNUSED(未使用), USED(已使用), EXPIRED(已过期)',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    remaining_times INT DEFAULT 0 COMMENT '剩余使用次数(仅次卡)',
    balance DECIMAL(10,2) DEFAULT 0 COMMENT '卡券余额(仅充值卡)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (template_id) REFERENCES coupon_template(id) ON DELETE CASCADE,
    FOREIGN KEY (openid) REFERENCES user(openid) ON DELETE CASCADE,
    UNIQUE KEY uk_coupon_no (coupon_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户卡券表';

-- 创建索引，提高查询效率
CREATE INDEX idx_user_coupon_openid ON user_coupon(openid);
CREATE INDEX idx_user_coupon_template ON user_coupon(template_id);
CREATE INDEX idx_user_coupon_status ON user_coupon(status);
CREATE INDEX idx_user_coupon_end_time ON user_coupon(end_time);

-- ==================== 余额变动记录表 ====================

-- 创建余额变动记录表
CREATE TABLE IF NOT EXISTS coupon_balance_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    coupon_id INT NOT NULL COMMENT '卡券ID',
    openid VARCHAR(100) NOT NULL COMMENT '用户openid',
    type VARCHAR(20) NOT NULL COMMENT '卡券类型：RECHARGE(充值卡), PERIOD(期限卡), TIMES(次卡)',
    amount DECIMAL(10,2) DEFAULT 0 COMMENT '变动金额(仅充值卡)',
    times INT DEFAULT 0 COMMENT '变动次数(仅次卡)',
    before_balance DECIMAL(10,2) DEFAULT 0 COMMENT '变动前余额',
    after_balance DECIMAL(10,2) DEFAULT 0 COMMENT '变动后余额',
    before_times INT DEFAULT 0 COMMENT '变动前次数',
    after_times INT DEFAULT 0 COMMENT '变动后次数',
    description VARCHAR(255) COMMENT '变动描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (coupon_id) REFERENCES user_coupon(id) ON DELETE CASCADE,
    FOREIGN KEY (openid) REFERENCES user(openid) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='余额变动记录表';

-- 创建索引，提高查询效率
CREATE INDEX idx_coupon_balance_log_coupon ON coupon_balance_log(coupon_id);
CREATE INDEX idx_coupon_balance_log_openid ON coupon_balance_log(openid);
CREATE INDEX idx_coupon_balance_log_type ON coupon_balance_log(type);

-- ==================== 卡券初始化数据 ====================

-- 插入充值卡券模板
INSERT INTO coupon_template (name, type, face_value, actual_amount, give_amount, description, status) VALUES
    ('充值100元送20元', 'RECHARGE', 120.00, 100.00, 20.00, '充值100元即可获得120元余额', 'ACTIVE'),
    ('充值200元送50元', 'RECHARGE', 250.00, 200.00, 50.00, '充值200元即可获得250元余额', 'ACTIVE'),
    ('充值500元送150元', 'RECHARGE', 650.00, 500.00, 150.00, '充值500元即可获得650元余额', 'ACTIVE');

-- 插入期限卡券模板
INSERT INTO coupon_template (name, type, face_value, actual_amount, period_days, description, status) VALUES
    ('月卡', 'PERIOD', 300.00, 300.00, 30, '有效期30天，不限次数使用', 'ACTIVE'),
    ('季卡', 'PERIOD', 800.00, 800.00, 90, '有效期90天，不限次数使用', 'ACTIVE'),
    ('年卡', 'PERIOD', 3000.00, 3000.00, 365, '有效期365天，不限次数使用', 'ACTIVE');

-- 插入次卡券模板
INSERT INTO coupon_template (name, type, face_value, actual_amount, times, description, status) VALUES
    ('10次卡', 'TIMES', 200.00, 200.00, 10, '可使用10次', 'ACTIVE'),
    ('20次卡', 'TIMES', 350.00, 350.00, 20, '可使用20次', 'ACTIVE'),
    ('50次卡', 'TIMES', 800.00, 800.00, 50, '可使用50次', 'ACTIVE');
