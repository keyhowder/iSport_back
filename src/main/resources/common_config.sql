-- 配置元数据表：存储配置项的元数据信息
CREATE TABLE IF NOT EXISTS config_metadata (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL COMMENT '配置编码，唯一标识',
    name VARCHAR(100) NOT NULL COMMENT '配置名称',
    description VARCHAR(500) COMMENT '配置描述',
    data_structure JSON NOT NULL COMMENT '配置数据结构定义（JSON Schema）',
    category VARCHAR(50) COMMENT '配置分类',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配置元数据表';

-- 配置实例表：存储具体的配置数据
CREATE TABLE IF NOT EXISTS config_instance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    metadata_code VARCHAR(50) NOT NULL COMMENT '关联的配置元数据编码',
    name VARCHAR(100) NOT NULL COMMENT '配置实例名称',
    description VARCHAR(500) COMMENT '配置实例描述',
    config_data JSON NOT NULL COMMENT '配置数据（JSON格式）',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY fk_metadata_code (metadata_code) REFERENCES config_metadata(code) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配置实例表';

-- 初始化样例数据
INSERT INTO config_metadata (code, name, description, data_structure, category, status) VALUES
('COUPON_TEMPLATE', '优惠券模板', '优惠券模板配置', '{"type": "object", "properties": {"name": {"type": "string"}, "type": {"type": "string"}, "value": {"type": "number"}, "expireDays": {"type": "integer"}}}', '营销配置', 'ACTIVE'),
('COURT_CONFIG', '场地配置', '场地基本信息配置', '{"type": "object", "properties": {"name": {"type": "string"}, "type": {"type": "string"}, "price": {"type": "number"}, "status": {"type": "string"}}}', '场地管理', 'ACTIVE'),
('ANNOUNCEMENT', '公告配置', '系统公告配置', '{"type": "object", "properties": {"title": {"type": "string"}, "content": {"type": "string"}, "startTime": {"type": "string"}, "endTime": {"type": "string"}}}', '系统配置', 'ACTIVE');

INSERT INTO config_instance (metadata_code, name, description, config_data, status) VALUES
('COUPON_TEMPLATE', '10元优惠券', '满100减10元优惠券', '{"name": "10元优惠券", "type": "满减券", "value": 10, "expireDays": 30}', 'ACTIVE'),
('COUPON_TEMPLATE', '20元优惠券', '满200减20元优惠券', '{"name": "20元优惠券", "type": "满减券", "value": 20, "expireDays": 30}', 'ACTIVE'),
('COURT_CONFIG', '网球场1号', '标准网球场', '{"name": "网球场1号", "type": "硬地", "price": 100, "status": "可用"}', 'ACTIVE'),
('COURT_CONFIG', '网球场2号', '标准网球场', '{"name": "网球场2号", "type": "硬地", "price": 100, "status": "可用"}', 'ACTIVE'),
('ANNOUNCEMENT', '系统公告', '系统维护通知', '{"title": "系统维护通知", "content": "系统将于2026年2月10日进行维护", "startTime": "2026-02-09 00:00:00", "endTime": "2026-02-10 23:59:59"}', 'ACTIVE');
