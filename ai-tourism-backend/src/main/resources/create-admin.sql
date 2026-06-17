-- 创建管理员测试账号
-- 密码: admin123 (BCrypt加密后的值)

USE tourism_ai_db;

-- 插入管理员账号
INSERT INTO sys_user (username, password, email, role, created_at, updated_at)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@tourism.com', 'ADMIN', NOW(), NOW())
ON DUPLICATE KEY UPDATE role = 'ADMIN';

-- 验证插入
SELECT id, username, email, role, created_at FROM sys_user WHERE role = 'ADMIN';
