-- 查询用户角色分配情况
SELECT u.id as user_id, u.username, u.name as user_name, r.id as role_id, r.name as role_name
FROM user u
LEFT JOIN user_role ur ON u.id = ur.user_id
LEFT JOIN role r ON ur.role_id = r.id;

-- 查询所有角色
SELECT * FROM role;