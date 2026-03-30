-- 特殊儿童服务志愿者小程序MySQL设计SQL文件
-- 数据库账号：root，密码：123456

-- 1. 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS special_children_volunteer DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用创建的数据库
USE special_children_volunteer;

-- 2. 创建表结构

-- 2.1 用户表（user）
CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    openid VARCHAR(50) UNIQUE,
    phone VARCHAR(20) UNIQUE,
    name VARCHAR(50) NOT NULL,
    gender TINYINT NOT NULL DEFAULT 0,
    age INT,
    experience TEXT,
    avatar VARCHAR(255),
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.2 角色表（role）
CREATE TABLE IF NOT EXISTS role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    code VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.3 用户角色关联表（user_role）
CREATE TABLE IF NOT EXISTS user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES role(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.4 档案表（profile）
CREATE TABLE IF NOT EXISTS profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    child_name VARCHAR(50) NOT NULL,
    age INT NOT NULL,
    disability_type JSON NOT NULL,
    preferences TEXT,
    sensitive_points TEXT,
    communication_methods TEXT,
    other_info TEXT,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.5 信息库表（information）
CREATE TABLE IF NOT EXISTS information (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    disability_types JSON NOT NULL,
    view_count INT NOT NULL DEFAULT 0,
    like_count INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.6 情景模拟表（scenario）
CREATE TABLE IF NOT EXISTS scenario (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    type VARCHAR(20) NOT NULL,
    image_url VARCHAR(255),
    options JSON NOT NULL,
    correct_answer INT NOT NULL,
    explanation TEXT NOT NULL,
    best_practice TEXT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.7 模拟记录表（simulation_record）
CREATE TABLE IF NOT EXISTS simulation_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    scenario_id BIGINT NOT NULL,
    selected_option INT NOT NULL,
    is_correct BOOLEAN NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (scenario_id) REFERENCES scenario(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.8 服务日志表（service_log）
CREATE TABLE IF NOT EXISTS service_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    profile_id BIGINT NOT NULL,
    service_date DATE NOT NULL,
    activities TEXT NOT NULL,
    positive_behaviors TEXT,
    challenges TEXT,
    reflections TEXT,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (profile_id) REFERENCES profile(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.9 效果反馈表（feedback）
CREATE TABLE IF NOT EXISTS feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    information_id BIGINT NOT NULL,
    is_useful BOOLEAN NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (information_id) REFERENCES information(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. 创建索引

-- 3.1 普通索引
CREATE INDEX idx_user_name ON user(name);
CREATE INDEX idx_profile_user_id ON profile(user_id);
CREATE INDEX idx_profile_child_name ON profile(child_name);
CREATE INDEX idx_information_category ON information(category);
#CREATE INDEX idx_information_disability_types ON information(disability_types(255));
-- 使用JSON_EXTRACT创建函数索引
CREATE INDEX idx_disability_types 
ON information((CAST(JSON_EXTRACT(disability_types, '$') AS CHAR(255))));
CREATE INDEX idx_simulation_record_user_id ON simulation_record(user_id);
CREATE INDEX idx_simulation_record_scenario_id ON simulation_record(scenario_id);
CREATE INDEX idx_service_log_user_id ON service_log(user_id);
CREATE INDEX idx_service_log_profile_id ON service_log(profile_id);
CREATE INDEX idx_service_log_service_date ON service_log(service_date);
CREATE INDEX idx_feedback_user_id ON feedback(user_id);
CREATE INDEX idx_feedback_information_id ON feedback(information_id);

-- 3.2 联合索引
CREATE UNIQUE INDEX idx_user_role_user_role ON user_role(user_id, role_id);
CREATE UNIQUE INDEX idx_feedback_user_information ON feedback(user_id, information_id);

-- 4. 创建视图

-- 4.1 志愿者档案视图（v_volunteer_profiles）
CREATE VIEW IF NOT EXISTS v_volunteer_profiles AS
SELECT 
    u.id AS user_id,
    u.name AS volunteer_name,
    u.phone,
    p.id AS profile_id,
    p.child_name,
    p.age,
    p.disability_type,
    p.create_time AS profile_create_time
FROM user u
JOIN profile p ON u.id = p.user_id;

-- 4.2 信息库反馈视图（v_information_feedback）
CREATE VIEW IF NOT EXISTS v_information_feedback AS
SELECT 
    i.id,
    i.title,
    i.category,
    COUNT(f.id) AS total_feedback,
    SUM(CASE WHEN f.is_useful = true THEN 1 ELSE 0 END) AS useful_count,
    ROUND(SUM(CASE WHEN f.is_useful = true THEN 1 ELSE 0 END) / COUNT(f.id) * 100, 2) AS useful_rate
FROM information i
LEFT JOIN feedback f ON i.id = f.information_id
GROUP BY i.id;

-- 5. 创建存储过程

-- 5.1 统计志愿者服务时长（sp_calculate_volunteer_hours）
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_calculate_volunteer_hours(
    IN p_user_id BIGINT,
    IN p_start_date DATE,
    IN p_end_date DATE,
    OUT p_total_hours INT
)
BEGIN
    SELECT COUNT(*) INTO p_total_hours
    FROM service_log
    WHERE user_id = p_user_id
    AND service_date BETWEEN p_start_date AND p_end_date;
END //
DELIMITER ;

-- 5.2 获取智能推荐信息（sp_get_recommended_information）
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_get_recommended_information(
    IN p_profile_id BIGINT,
    IN p_limit INT
)
BEGIN
    SELECT i.*
    FROM information i
    JOIN profile p ON JSON_OVERLAPS(i.disability_types, p.disability_type)
    WHERE p.id = p_profile_id
    ORDER BY i.view_count DESC, i.create_time DESC
    LIMIT p_limit;
END //
DELIMITER ;

-- 6. 初始化数据

-- 6.1 角色表初始数据
INSERT INTO role (name, code, description) VALUES
('普通志愿者', 'VOLUNTEER', '具有基本服务权限的志愿者'),
('管理员', 'ADMIN', '具有系统管理权限的用户')
ON DUPLICATE KEY UPDATE name = VALUES(name), code = VALUES(code), description = VALUES(description);

-- 6.2 信息库表初始数据（示例）
INSERT INTO information (category, title, content, disability_types) VALUES
('自闭症', '自闭症儿童的沟通技巧', '自闭症儿童通常在沟通方面存在困难，需要采用特殊的沟通方式...', '["自闭症"]'),
('智力障碍', '智力障碍儿童的教育方法', '智力障碍儿童需要根据其能力水平制定个性化的教育计划...', '["智力障碍"]')
ON DUPLICATE KEY UPDATE category = VALUES(category), title = VALUES(title), content = VALUES(content), disability_types = VALUES(disability_types);

-- 6.3 情景模拟表初始数据（示例）
INSERT INTO scenario (title, description, type, options, correct_answer, explanation, best_practice) VALUES
('孩子突然情绪失控', '在服务过程中，孩子突然开始哭闹、摔东西...', 'text', '[{"text": "大声呵斥孩子"}, {"text": "冷静安抚，转移注意力"}, {"text": "离开现场"}]', 1, '选项1会加剧孩子的情绪，选项3会让孩子感到被遗弃，选项2是正确的处理方式...', '当孩子情绪失控时，应保持冷静，使用温和的语气安抚，通过玩具或游戏转移其注意力...')
ON DUPLICATE KEY UPDATE title = VALUES(title), description = VALUES(description), type = VALUES(type), options = VALUES(options), correct_answer = VALUES(correct_answer), explanation = VALUES(explanation), best_practice = VALUES(best_practice);

-- 7. 设置数据库权限（可选）
-- GRANT ALL PRIVILEGES ON special_children_volunteer.* TO 'root'@'localhost' IDENTIFIED BY '123456';
-- FLUSH PRIVILEGES;

-- 8. 优化表（可选）
-- OPTIMIZE TABLE user, role, user_role, profile, information, scenario, simulation_record, service_log, feedback;

-- SQL文件生成完成
-- 使用以下命令导入：
-- mysql -u root -p123456 < mysql_design.sql
