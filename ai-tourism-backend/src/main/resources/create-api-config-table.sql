-- 用户API配置表
USE tourism_ai_db;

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
    INDEX idx_user_id (user_id),
    INDEX idx_api_name (api_key_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户API配置表';
