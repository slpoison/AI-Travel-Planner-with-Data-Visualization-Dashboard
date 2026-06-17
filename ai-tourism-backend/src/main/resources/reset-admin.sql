USE tourism_ai_db;

DELETE FROM sys_user WHERE username = 'admin';

INSERT INTO sys_user (username, password, email, role, created_at, updated_at)
VALUES ('admin', '$2a$10$6B1Z7hXwRk1oY1LqeJy.yOqhT5mKQ9hN8F5vXc8jK3lO0RqS2tU1W', 'admin@tourism.com', 'ADMIN', NOW(), NOW());
