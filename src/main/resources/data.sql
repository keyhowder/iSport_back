CREATE TABLE IF NOT EXISTS content (
    id INT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(256) NOT NULL COMMENT '配置类型',
    data text COMMENT 'json数据'
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通用数据标';


-- 插入测试数据
INSERT INTO content (type, data) VALUES ('home', '{"banner": [{"id": 1, "title": "Welcome to iSport", "image": "banner1.jpg"}], "featured": [{"id": 1, "title": "Featured Sport", "description": "Check out our featured sport activities"}]}');
INSERT INTO content (type, data) VALUES ('home', '{"news": [{"id": 1, "title": "Latest News", "content": "New sport events coming soon"}], "upcoming": [{"id": 1, "title": "Upcoming Events", "date": "2026-03-01"}]}');
