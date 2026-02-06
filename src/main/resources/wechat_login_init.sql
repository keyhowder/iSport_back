-- 微信登录相关表结构

USE isports;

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

-- 创建用户ID索引，提高查询效率
CREATE INDEX `idx_openid` ON `login_token`(`openid`);
CREATE INDEX `idx_expire_time` ON `login_token`(`expire_time`);
