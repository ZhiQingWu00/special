-- Web后台角色升级脚本
-- 执行前请确认数据库: special_children_volunteer
USE special_children_volunteer;

-- 1) 新增后台角色（若已存在则更新）
INSERT INTO role (name, code, description)
VALUES
('Super Admin', 'SUPER_ADMIN', 'Top-level platform admin'),
('Ops Admin', 'OPS_ADMIN', 'Operations and user management'),
('Editor', 'EDITOR', 'Content management role')
ON DUPLICATE KEY UPDATE
name = VALUES(name),
description = VALUES(description);

-- 2) 给 admin 账号绑定 SUPER_ADMIN（若 admin 存在）
INSERT IGNORE INTO user_role (user_id, role_id)
SELECT u.id, r.id
FROM user u
JOIN role r ON r.code = 'SUPER_ADMIN'
WHERE u.username = 'admin';

-- 3) 可选：给 test 账号也绑定 OPS_ADMIN 便于联调
-- INSERT IGNORE INTO user_role (user_id, role_id)
-- SELECT u.id, r.id
-- FROM user u
-- JOIN role r ON r.code = 'OPS_ADMIN'
-- WHERE u.username = 'test';

SELECT 'Web admin role migration done' AS message;
