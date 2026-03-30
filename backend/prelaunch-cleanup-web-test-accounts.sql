-- 上线前数据清理脚本（非管理员且仅网页历史测试账号）
-- 执行前提：不删除 user/role/user_role 三张基础身份表结构，仅清理部分测试数据行。
-- 策略：先备份候选账号及关联 user_role，再删除。
-- 说明：默认仅清理“无 openid 且用户名命中测试特征，且不具备后台角色，且无业务数据关联”的账号。

START TRANSACTION;

-- 1) 备份表（如不存在则创建）
CREATE TABLE IF NOT EXISTS bak_user_prelaunch_20260320 LIKE user;
CREATE TABLE IF NOT EXISTS bak_user_role_prelaunch_20260320 LIKE user_role;
CREATE TABLE IF NOT EXISTS bak_cleanup_candidates_20260320 (
    user_id BIGINT PRIMARY KEY,
    username VARCHAR(255),
    reason VARCHAR(255),
    backup_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2) 生成候选集（临时表）
DROP TEMPORARY TABLE IF EXISTS tmp_cleanup_candidates;
CREATE TEMPORARY TABLE tmp_cleanup_candidates AS
SELECT u.id AS user_id,
       u.username,
       'non-admin-web-test-account' AS reason
FROM user u
WHERE (u.openid IS NULL OR u.openid = '')
  AND (
       u.username LIKE 'test%'
       OR u.username LIKE 'webtest%'
       OR u.username LIKE 'demo%'
       OR u.username LIKE 'temp%'
       OR u.username LIKE 'qa%'
  )
  AND NOT EXISTS (
      SELECT 1
      FROM user_role ur
      JOIN role r ON r.id = ur.role_id
      WHERE ur.user_id = u.id
        AND UPPER(r.code) IN ('SUPER_ADMIN', 'OPS_ADMIN', 'EDITOR', 'ADMIN')
  )
  AND NOT EXISTS (SELECT 1 FROM profile p WHERE p.user_id = u.id)
  AND NOT EXISTS (SELECT 1 FROM service_log sl WHERE sl.user_id = u.id)
  AND NOT EXISTS (SELECT 1 FROM simulation_record sr WHERE sr.user_id = u.id)
  AND NOT EXISTS (SELECT 1 FROM feedback f WHERE f.user_id = u.id);

-- 3) 记录候选清单
INSERT IGNORE INTO bak_cleanup_candidates_20260320 (user_id, username, reason)
SELECT user_id, username, reason FROM tmp_cleanup_candidates;

-- 4) 备份数据
INSERT INTO bak_user_role_prelaunch_20260320 (user_id, role_id)
SELECT ur.user_id, ur.role_id
FROM user_role ur
JOIN tmp_cleanup_candidates t ON t.user_id = ur.user_id
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

INSERT INTO bak_user_prelaunch_20260320
SELECT u.*
FROM user u
JOIN tmp_cleanup_candidates t ON t.user_id = u.id
ON DUPLICATE KEY UPDATE
    openid = VALUES(openid),
    username = VALUES(username),
    password = VALUES(password),
    phone = VALUES(phone),
    name = VALUES(name),
    gender = VALUES(gender),
    age = VALUES(age),
    experience = VALUES(experience),
    avatar = VALUES(avatar),
    status = VALUES(status),
    create_time = VALUES(create_time),
    update_time = VALUES(update_time);

-- 5) 删除数据（先关联后主表）
DELETE ur
FROM user_role ur
JOIN tmp_cleanup_candidates t ON t.user_id = ur.user_id;

DELETE u
FROM user u
JOIN tmp_cleanup_candidates t ON t.user_id = u.id;

COMMIT;

-- 6) 删除结果校验
SELECT COUNT(*) AS cleaned_users
FROM bak_cleanup_candidates_20260320
WHERE DATE(backup_time) = CURRENT_DATE;

-- ------------------------------
-- 回滚脚本（按需手动执行）
-- ------------------------------
-- START TRANSACTION;
--
-- INSERT INTO user
-- SELECT *
-- FROM bak_user_prelaunch_20260320 bu
-- WHERE NOT EXISTS (SELECT 1 FROM user u WHERE u.id = bu.id);
--
-- INSERT INTO user_role (user_id, role_id)
-- SELECT bur.user_id, bur.role_id
-- FROM bak_user_role_prelaunch_20260320 bur
-- WHERE EXISTS (SELECT 1 FROM user u WHERE u.id = bur.user_id)
--   AND NOT EXISTS (
--       SELECT 1 FROM user_role ur
--       WHERE ur.user_id = bur.user_id AND ur.role_id = bur.role_id
--   );
--
-- COMMIT;
