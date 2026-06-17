-- =============================================
-- AI智能旅游规划平台 - 完整数据库初始化脚本
-- 版本: 1.0
-- 创建日期: 2026-06-03
-- =============================================

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS tourism_ai_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tourism_ai_db;

-- 2. 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(加密)',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(200) COMMENT '头像URL',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色: USER/ADMIN',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/DISABLED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 3. 景点表
CREATE TABLE IF NOT EXISTS attraction (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '景点名称',
    city VARCHAR(50) NOT NULL COMMENT '所在城市',
    address VARCHAR(200) COMMENT '详细地址',
    latitude DECIMAL(10,6) COMMENT '纬度',
    longitude DECIMAL(10,6) COMMENT '经度',
    category VARCHAR(50) COMMENT '分类: 历史文化/自然风光/美食/娱乐',
    rating DECIMAL(3,1) DEFAULT 0 COMMENT '评分(0-5)',
    ticket_price DECIMAL(10,2) DEFAULT 0 COMMENT '门票价格',
    description TEXT COMMENT '景点描述',
    image_url VARCHAR(500) COMMENT '图片URL',
    visit_duration INT COMMENT '建议游览时长(小时)',
    crowd_level VARCHAR(20) DEFAULT 'NORMAL' COMMENT '拥挤程度: LOW/MEDIUM/HIGH',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

-- 4. 行程历史表
CREATE TABLE IF NOT EXISTS travel_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    destination VARCHAR(100) COMMENT '目的地',
    days INT DEFAULT 1 COMMENT '天数',
    budget DECIMAL(10,2) COMMENT '预算',
    preferences TEXT COMMENT '用户偏好(JSON格式)',
    itinerary TEXT COMMENT '行程详情(JSON或文本)',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态: DRAFT/COMPLETED/ARCHIVED',
    is_violation TINYINT DEFAULT 0 COMMENT '是否违规: 0-否, 1-是',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行程历史表';

-- 5. 收藏表
CREATE TABLE IF NOT EXISTS user_favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    history_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_history (user_id, history_id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (history_id) REFERENCES travel_history(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 6. 数据统计表
CREATE TABLE IF NOT EXISTS statistics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stat_date DATE NOT NULL COMMENT '统计日期',
    destination VARCHAR(50) COMMENT '目的地',
    search_count INT DEFAULT 0 COMMENT '搜索次数',
    plan_count INT DEFAULT 0 COMMENT '规划次数',
    avg_budget DECIMAL(10,2) COMMENT '平均预算',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_date_dest (stat_date, destination)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据统计表';

-- 7. 刷新令牌表
CREATE TABLE IF NOT EXISTS refresh_token (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    token VARCHAR(500) NOT NULL,
    expires_at DATETIME NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    UNIQUE KEY uk_token (token),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='刷新令牌表';

-- 8. 用户反馈表
CREATE TABLE IF NOT EXISTS user_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    username VARCHAR(50) COMMENT '用户名',
    title VARCHAR(200) COMMENT '工单标题',
    type VARCHAR(20) COMMENT '反馈类型: BUG/FEATURE/OTHER',
    content TEXT NOT NULL COMMENT '反馈内容',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING/PROCESSING/PROCESSED/REJECTED',
    reply TEXT COMMENT '回复内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈表';

-- 9. 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) UNIQUE NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_type VARCHAR(50) COMMENT '配置类型: AI/API/SYSTEM',
    description VARCHAR(200) COMMENT '配置描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 10. 用户API配置表
CREATE TABLE IF NOT EXISTS user_api_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    api_key_name VARCHAR(50) NOT NULL COMMENT 'API名称: DEEPSEEK, AMAP, BAIDU等',
    api_key VARCHAR(500) COMMENT 'API密钥',
    api_secret VARCHAR(500) COMMENT 'API密钥（可选）',
    api_url VARCHAR(200) COMMENT 'API地址（可选）',
    is_enabled TINYINT DEFAULT 1 COMMENT '是否启用: 0-禁用, 1-启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_api (user_id, api_key_name),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户API配置表';

-- 11. 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    operation VARCHAR(100) COMMENT '操作描述',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    result VARCHAR(20) COMMENT '操作结果: SUCCESS/FAILED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 12. API调用日志表
CREATE TABLE IF NOT EXISTS api_call_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '用户ID',
    api_type VARCHAR(50) COMMENT 'API类型: DEEPSEEK/MAP/WEATHER',
    endpoint VARCHAR(200) COMMENT '调用端点',
    call_count INT DEFAULT 1 COMMENT '调用次数',
    cost DECIMAL(10,4) COMMENT '消耗费用',
    response_time BIGINT COMMENT '响应时间(ms)',
    status_code INT COMMENT 'HTTP状态码',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_api_type (api_type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API调用日志表';

-- 13. 个人统计表
CREATE TABLE IF NOT EXISTS personal_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    stat_date DATE NOT NULL COMMENT '统计日期',
    plan_count INT DEFAULT 0 COMMENT '规划次数',
    total_budget DECIMAL(12,2) DEFAULT 0 COMMENT '总预算',
    favorite_destination VARCHAR(50) COMMENT '最常去的目的地',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_date (user_id, stat_date),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='个人统计表';

-- 14. 高危地区表
CREATE TABLE IF NOT EXISTS risk_area (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    area_name VARCHAR(100) NOT NULL COMMENT '地区名称',
    risk_level VARCHAR(20) NOT NULL COMMENT '风险等级: LOW/MEDIUM/HIGH/EXTREME',
    remark TEXT COMMENT '备注说明',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_risk_level (risk_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='高危地区表';

-- 15. 旅游资讯表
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

-- 16. 热门城市表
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

-- =============================================
-- 数据初始化
-- =============================================

-- 1. 插入测试用户 (密码: 123456, BCrypt加密后的值)
INSERT INTO sys_user (username, password, email, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@test.com', 'ADMIN'),
('testuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'user@test.com', 'USER')
ON DUPLICATE KEY UPDATE role = VALUES(role);

-- 2. 插入测试景点数据
INSERT INTO attraction (name, city, address, latitude, longitude, category, rating, ticket_price, description, visit_duration) VALUES
('故宫博物院', '北京', '北京市东城区景山前街4号', 39.916345, 116.397155, '历史文化', 4.9, 60.00, '中国明清两代的皇家宫殿,世界文化遗产', 4),
('长城', '北京', '北京市延庆区', 40.431908, 116.570374, '历史文化', 4.8, 45.00, '世界七大奇迹之一,中华民族的象征', 6),
('外滩', '上海', '上海市黄浦区中山东一路', 31.239692, 121.490769, '自然风光', 4.7, 0.00, '上海标志性景点,欣赏黄浦江两岸风光', 2),
('东方明珠', '上海', '上海市浦东新区世纪大道1号', 31.239666, 121.499744, '娱乐', 4.5, 199.00, '上海地标性建筑,可俯瞰全城', 3),
('广州塔', '广州', '广东省广州市海珠区阅江西路', 23.106422, 113.322483, '娱乐', 4.6, 150.00, '广州新地标,又称小蛮腰', 2),
('陈家祠', '广州', '广东省广州市荔湾区中山七八路恩龙里', 23.127778, 113.244722, '历史文化', 4.5, 10.00, '岭南建筑艺术的瑰宝', 2),
('宽窄巷子', '成都', '四川省成都市青羊区长顺上街', 30.669889, 104.056111, '历史文化', 4.6, 0.00, '成都最具特色的老街巷', 3),
('大熊猫基地', '成都', '四川省成都市成华区熊猫大道', 30.734722, 104.145278, '自然风光', 4.8, 55.00, '近距离观赏国宝大熊猫', 4),
('西湖', '杭州', '浙江省杭州市西湖区', 30.248889, 120.137222, '自然风光', 4.9, 0.00, '人间天堂,世界文化遗产', 5),
('兵马俑', '西安', '陕西省西安市临潼区', 34.383333, 109.273056, '历史文化', 4.8, 120.00, '世界第八大奇迹,秦始皇陵陪葬坑', 4)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 3. 插入系统配置数据
INSERT INTO system_config (config_key, config_value, config_type, description) VALUES
('MAX_DIALOG_ROUNDS', '20', 'INT', '最大对话轮数'),
('DAILY_CALL_LIMIT', '100', 'INT', '每日API调用限制'),
('AI_TEMPERATURE', '0.7', 'STRING', 'AI生成温度参数'),
('AI_MAX_TOKENS', '2000', 'INT', 'AI最大生成长度'),
('ALLOW_GUEST_USE', 'false', 'BOOL', '是否允许未登录使用'),
('ai_model', 'deepseek-chat', 'AI', 'AI模型名称'),
('stream_enabled', 'true', 'AI', '是否启用流式输出'),
('theme', 'light', 'SYSTEM', '系统主题: light/dark')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);

-- 4. 插入高危地区测试数据
INSERT INTO risk_area (area_name, risk_level, remark) VALUES
('战乱地区A', 'EXTREME', '禁止前往'),
('自然灾害频发区', 'HIGH', '建议谨慎前往'),
('疫情高发区', 'MEDIUM', '做好防护措施'),
('偏远无人区', 'LOW', '需专业设备保障')
ON DUPLICATE KEY UPDATE risk_level = VALUES(risk_level);

-- 5. 插入旅游资讯测试数据
INSERT INTO news (title, summary, content, image_url, category, keywords, views) VALUES
('2026年最值得去的15个旅游目的地', '随着旅游业的全面复苏，我们为您精选了今年最值得探访的15个旅游胜地...', '&lt;h2&gt;前言&lt;/h2&gt;&lt;p&gt;随着旅游业的全面复苏...&lt;/p&gt;', 'https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=400&h=200&fit=crop', '热门推荐', '旅游,目的地,2026,推荐', 5621),
('夏季避暑攻略：全国最佳清凉胜地', '炎炎夏日，寻找一处清凉之地。从高山到海滨，为您整理了全国各地的避暑胜地...', '&lt;h2&gt;夏季避暑指南&lt;/h2&gt;&lt;p&gt;高温来袭...&lt;/p&gt;', 'https://images.unsplash.com/photo-1519677100203-a0e668c92439?w=400&h=200&fit=crop', '季节推荐', '避暑,夏季,清凉,攻略', 4289)
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 6. 插入热门城市测试数据
INSERT INTO hot_city (city_name, plan_count, recommend_phrase, display_order, is_published) VALUES
('北京', 128, '政治文化中心', 1, 1),
('上海', 96, '东方明珠之都', 2, 1),
('广州', 85, '美食之都', 3, 1),
('成都', 72, '天府之国', 4, 1),
('杭州', 68, '人间天堂', 5, 1)
ON DUPLICATE KEY UPDATE plan_count = VALUES(plan_count);

-- 7. 插入行程历史测试数据
INSERT IGNORE INTO travel_history (user_id, destination, days, budget, preferences, itinerary, status) VALUES
(2, '北京', 3, 3000, '{"tags":["历史文化","美食"]}', '{"day1":{"morning":"故宫","afternoon":"天安门","evening":"王府井"},"day2":{"morning":"长城","afternoon":"颐和园","evening":"南锣鼓巷"},"day3":{"morning":"鸟巢","afternoon":"水立方","evening":"返程"}}', 'COMPLETED'),
(2, '上海', 2, 2500, '{"tags":["购物","美食"]}', '{"day1":{"morning":"外滩","afternoon":"东方明珠","evening":"南京路"},"day2":{"morning":"迪士尼","afternoon":"陆家嘴","evening":"返程"}}', 'COMPLETED'),
(2, '广州', 3, 2000, '{"tags":["美食","自然风光"]}', '{"day1":{"morning":"广州塔","afternoon":"珠江新城","evening":"广州酒家"},"day2":{"morning":"陈家祠","afternoon":"沙面","evening":"上下九"},"day3":{"morning":"长隆","afternoon":"返程"}}', 'CONFIRMED'),
(2, '成都', 4, 3500, '{"tags":["美食","休闲"]}', '{"day1":{"morning":"大熊猫基地","afternoon":"宽窄巷子","evening":"锦里"},"day2":{"morning":"都江堰","afternoon":"青城山","evening":"火锅"},"day3":{"morning":"杜甫草堂","afternoon":"武侯祠","evening":"川剧"},"day4":{"morning":"返程"}}', 'DRAFT'),
(2, '杭州', 3, 2800, '{"tags":["自然风光","文化"]}', '{"day1":{"morning":"西湖","afternoon":"雷峰塔","evening":"河坊街"},"day2":{"morning":"灵隐寺","afternoon":"飞来峰","evening":"龙井村"},"day3":{"morning":"千岛湖","afternoon":"返程"}}', 'COMPLETED'),
(2, '西安', 3, 2200, '{"tags":["历史文化"]}', '{"day1":{"morning":"兵马俑","afternoon":"华清池","evening":"回民街"},"day2":{"morning":"大雁塔","afternoon":"陕西历史博物馆","evening":"大唐不夜城"},"day3":{"morning":"城墙","afternoon":"返程"}}', 'COMPLETED'),
(2, '重庆', 4, 3200, '{"tags":["美食","自然风光"]}', '{"day1":{"morning":"洪崖洞","afternoon":"解放碑","evening":"长江索道"},"day2":{"morning":"武隆天坑","afternoon":"天生三桥","evening":"仙女山"},"day3":{"morning":"磁器口","afternoon":"白公馆","evening":"火锅"},"day4":{"morning":"返程"}}', 'CONFIRMED'),
(2, '三亚', 5, 5000, '{"tags":["海滩","休闲"]}', '{"day1":{"morning":"亚龙湾","afternoon":"天涯海角","evening":"海鲜"},"day2":{"morning":"蜈支洲岛","afternoon":"潜水","evening":"夜市"},"day3":{"morning":"南山寺","afternoon":"海上观音","evening":"素斋"},"day4":{"morning":"热带雨林","afternoon":"漂流","evening":"篝火晚会"},"day5":{"morning":"返程"}}', 'DRAFT'),
(2, '南京', 2, 1500, '{"tags":["历史文化"]}', '{"day1":{"morning":"中山陵","afternoon":"明孝陵","evening":"夫子庙"},"day2":{"morning":"总统府","afternoon":"返程"}}', 'COMPLETED'),
(2, '苏州', 2, 1800, '{"tags":["园林","文化"]}', '{"day1":{"morning":"拙政园","afternoon":"狮子林","evening":"平江路"},"day2":{"morning":"寒山寺","afternoon":"留园","evening":"返程"}}', 'COMPLETED'),
(2, '厦门', 3, 2600, '{"tags":["海岛","休闲"]}', '{"day1":{"morning":"鼓浪屿","afternoon":"日光岩","evening":"海鲜"},"day2":{"morning":"厦门大学","afternoon":"南普陀","evening":"曾厝垵"},"day3":{"morning":"环岛路","afternoon":"返程"}}', 'COMPLETED'),
(2, '张家界', 4, 3800, '{"tags":["自然风光","探险"]}', '{"day1":{"morning":"天门山","afternoon":"玻璃栈道","evening":"市区"},"day2":{"morning":"张家界国家森林公园","afternoon":"金鞭溪","evening":"山上住宿"} "day3":{"morning":"袁家界","afternoon":"乾坤柱","evening":"天子山"} "day4":{"morning":"十里画廊","afternoon":"返程"}}', 'CONFIRMED')
;

-- =============================================
-- 数据库初始化完成！
-- =============================================
-- 测试账号：
-- 管理员：admin / admin123  (或者 123456)
-- 普通用户：testuser / 123456
-- =============================================
