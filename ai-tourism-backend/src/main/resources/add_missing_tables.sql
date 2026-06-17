-- 添加缺失的表到已存在的数据库

USE tourism_ai_db;

-- 行程历史表
CREATE TABLE IF NOT EXISTS travel_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    destination VARCHAR(100) COMMENT '目的地',
    days INT DEFAULT 1 COMMENT '天数',
    budget DECIMAL(10,2) COMMENT '预算',
    preferences TEXT COMMENT '用户偏好(JSON格式)',
    itinerary TEXT COMMENT '行程详情(JSON或文本)',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态: DRAFT/COMPLETED/ARCHIVED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行程历史表';

-- 高危地区表
CREATE TABLE IF NOT EXISTS risk_area (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    area_name VARCHAR(100) NOT NULL COMMENT '地区名称',
    risk_level VARCHAR(20) NOT NULL COMMENT '风险等级: LOW/MEDIUM/HIGH/EXTREME',
    remark TEXT COMMENT '备注说明',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_risk_level (risk_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='高危地区表';

-- 旅游资讯表
CREATE TABLE IF NOT EXISTS news (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    summary TEXT COMMENT '摘要',
    content TEXT COMMENT '正文内容(HTML)',
    image_url VARCHAR(500) COMMENT '封面图片',
    category VARCHAR(50) COMMENT '分类',
    keywords VARCHAR(200) COMMENT '关键词(逗号分隔)',
    views INT DEFAULT 0 COMMENT '浏览量',
    publish_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_publish_time (publish_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='旅游资讯表';

-- 热门城市表
CREATE TABLE IF NOT EXISTS hot_city (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    city_name VARCHAR(50) NOT NULL COMMENT '城市名称',
    plan_count INT DEFAULT 0 COMMENT '规划次数',
    recommend_phrase VARCHAR(100) COMMENT '推荐语',
    display_order INT DEFAULT 0 COMMENT '显示顺序',
    is_published TINYINT DEFAULT 0 COMMENT '是否已发布到首页',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_plan_count (plan_count),
    INDEX idx_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='热门城市表';

-- 插入高危地区测试数据
INSERT INTO risk_area (area_name, risk_level, remark) VALUES
('战乱地区A', 'EXTREME', '禁止前往'),
('自然灾害频发区', 'HIGH', '建议谨慎前往'),
('疫情高发区', 'MEDIUM', '做好防护措施'),
('偏远无人区', 'LOW', '需专业设备保障');

-- 插入旅游资讯测试数据
INSERT INTO news (title, summary, content, image_url, category, keywords, views) VALUES
('2026年最值得去的15个旅游目的地', '随着旅游业的全面复苏，我们为您精选了今年最值得探访的15个旅游胜地...', '<h2>前言</h2><p>随着旅游业的全面复苏...</p>', 'https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=400&h=200&fit=crop', '热门推荐', '旅游,目的地,2026,推荐', 5621),
('夏季避暑攻略：全国最佳清凉胜地', '炎炎夏日，寻找一处清凉之地。从高山到海滨，为您整理了全国各地的避暑胜地...', '<h2>夏季避暑指南</h2><p>高温来袭...</p>', 'https://images.unsplash.com/photo-1519677100203-a0e668c92439?w=400&h=200&fit=crop', '季节推荐', '避暑,夏季,清凉,攻略', 4289);

-- 插入热门城市测试数据
INSERT INTO hot_city (city_name, plan_count, recommend_phrase, display_order) VALUES
('北京', 128, '政治文化中心', 1),
('上海', 96, '东方明珠之都', 2),
('广州', 85, '美食之都', 3),
('成都', 72, '天府之国', 4),
('杭州', 68, '人间天堂', 5);
