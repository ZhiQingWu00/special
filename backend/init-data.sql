-- 特殊儿童服务志愿者小程序数据初始化脚本
-- Create Time: 2025-12-17

-- 1. Initialize role data
INSERT IGNORE INTO role (id, name, code, description) VALUES
(1, 'Admin', 'admin', 'System administrator, has all permissions'),
(2, 'Volunteer', 'volunteer', 'Regular volunteer, has basic operation permissions');

-- 2. Initialize administrator user
-- Password: admin123 (encrypted)
INSERT IGNORE INTO user (username, password, name, phone, gender, status) VALUES
('admin', '$2a$10$ZaoVe7EE8CIGtwc8x43O9.5ANHy0yhtdJZY1DKQxJfz1YYX26evLO', 'System Admin', '13800138000', 1, 1);

-- 3. Assign role to administrator
INSERT IGNORE INTO user_role (user_id, role_id) VALUES
(1, 1);

-- 4. Initialize test user
-- Password: 123456 (encrypted)
INSERT IGNORE INTO user (username, password, name, phone, gender, status) VALUES
('test_volunteer', '$2a$10$ZaoVe7EE8CIGtwc8x43O9.5ANHy0yhtdJZY1DKQxJfz1YYX26evLO', 'Test Volunteer', '13800138001', 1, 1);

-- 5. Assign role to test user
INSERT IGNORE INTO user_role (user_id, role_id) VALUES
(2, 2);

-- Script execution completed
SELECT 'Basic data initialization completed' AS message;