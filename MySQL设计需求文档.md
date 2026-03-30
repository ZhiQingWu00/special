# 特殊儿童服务志愿者小程序MySQL设计需求文档

## 1. 项目概述

本文档基于《特殊儿童服务志愿者小程序需求文档》和《特殊儿童服务志愿者小程序技术架构文档》，详细描述了小程序的MySQL数据库设计需求，包括数据库配置、表结构设计、关系设计、索引设计等内容，为数据库开发和维护提供依据。

## 2. 数据库设计目标

- 满足小程序的所有功能需求，支持用户管理、档案管理、信息库、情景模拟、服务日志和效果反馈等核心模块
- 设计合理的表结构和关系，确保数据完整性和一致性
- 优化查询性能，提高系统响应速度
- 确保数据安全，保护用户和服务对象的隐私
- 便于系统扩展和维护

## 3. 数据库配置

| 配置项 | 配置值 | 说明 |
|-------|-------|------|
| 数据库类型 | MySQL | 关系型数据库，适合结构化数据存储 |
| 版本 | 8.0.42 | 支持JSON数据类型和其他高级特性 |
| 字符集 | utf8mb4 | 支持所有Unicode字符，包括emoji |
| 排序规则 | utf8mb4_unicode_ci | 大小写不敏感，适合中文环境 |
| 连接池 | HikariCP | 高性能数据库连接池，提高连接复用率 |
| 存储引擎 | InnoDB | 支持事务、外键约束和行级锁 |

## 4. 数据库表结构设计

### 4.1 表关系图

```
+----------------+     +----------------+     +----------------+     +------------------+
|     user       |-----|  user_role     |-----|     role       |     |                  |
+----------------+     +----------------+     +----------------+     |                  |
       |                                                     |     |                  |
       |                                                     |     |                  |
       |                                                     |     |                  |
+----------------+     +----------------+     +----------------+     |                  |
|    profile     |-----| service_log    |     | information    |-----|                  |
+----------------+     +----------------+     +----------------+     |                  |
       |                                                     |     |     feedback     |
       |                                                     |     |                  |
       |                                                     |     |                  |
+----------------+     +----------------+     +----------------+     |                  |
|  scenario      |-----| simulation_record |------------------|     |                  |
+----------------+     +----------------+                         +------------------+
```

### 4.2 详细表结构

#### 4.2.1 用户表（user）

**功能描述**：存储志愿者用户的基本信息

| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 用户ID，自增主键 |
| openid | VARCHAR(50) | UNIQUE | 微信openid，用于微信授权登录 |
| phone | VARCHAR(20) | UNIQUE | 手机号，用于验证码登录 |
| name | VARCHAR(50) | NOT NULL | 志愿者姓名 |
| gender | TINYINT | NOT NULL DEFAULT 0 | 性别（0-未知，1-男，2-女） |
| age | INT | | 年龄 |
| experience | TEXT | | 服务经验描述 |
| avatar | VARCHAR(255) | | 头像URL |
| status | TINYINT | NOT NULL DEFAULT 1 | 状态（0-禁用，1-启用） |
| create_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

#### 4.2.2 角色表（role）

**功能描述**：存储系统角色信息，用于权限管理

| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 角色ID，自增主键 |
| name | VARCHAR(50) | NOT NULL UNIQUE | 角色名称（如：普通志愿者、管理员） |
| code | VARCHAR(50) | NOT NULL UNIQUE | 角色编码（如：VOLUNTEER、ADMIN） |
| description | TEXT | | 角色描述 |
| create_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

#### 4.2.3 用户角色关联表（user_role）

**功能描述**：建立用户和角色的多对多关系

| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| user_id | BIGINT | PRIMARY KEY, FOREIGN KEY REFERENCES user(id) | 用户ID，外键关联user表 |
| role_id | BIGINT | PRIMARY KEY, FOREIGN KEY REFERENCES role(id) | 角色ID，外键关联role表 |

#### 4.2.4 档案表（profile）

**功能描述**：存储特殊儿童（服务对象）的档案信息

| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 档案ID，自增主键 |
| user_id | BIGINT | NOT NULL, FOREIGN KEY REFERENCES user(id) | 关联用户ID，外键关联user表 |
| child_name | VARCHAR(50) | NOT NULL | 孩子姓名 |
| age | INT | NOT NULL | 孩子年龄 |
| disability_type | JSON | NOT NULL | 障碍类型（JSON数组，如：["自闭症", "智力障碍"]） |
| preferences | TEXT | | 喜好描述 |
| sensitive_points | TEXT | | 敏感点描述 |
| communication_methods | TEXT | | 常用沟通方式 |
| other_info | TEXT | | 其他补充信息 |
| create_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

#### 4.2.5 信息库表（information）

**功能描述**：存储特殊儿童特征和应对方法的专业信息

| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 信息ID，自增主键 |
| category | VARCHAR(50) | NOT NULL | 分类（如：自闭症、沟通技巧） |
| title | VARCHAR(255) | NOT NULL | 标题 |
| content | TEXT | NOT NULL | 详细内容，包含特征描述和应对方法 |
| disability_types | JSON | NOT NULL | 关联障碍类型（JSON数组，用于智能推荐） |
| view_count | INT | NOT NULL DEFAULT 0 | 查看次数 |
| like_count | INT | NOT NULL DEFAULT 0 | 点赞次数 |
| create_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

#### 4.2.6 情景模拟表（scenario）

**功能描述**：存储典型服务困境场景和应对方式选项

| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 场景ID，自增主键 |
| title | VARCHAR(255) | NOT NULL | 场景标题 |
| description | TEXT | NOT NULL | 场景描述，以文字或漫画形式呈现 |
| type | VARCHAR(20) | NOT NULL | 场景类型（text-文字，comic-漫画） |
| image_url | VARCHAR(255) | | 漫画图片URL（仅type为comic时使用） |
| options | JSON | NOT NULL | 应对方式选项（JSON数组，如：[{"text": "选项1"}, {"text": "选项2"}]） |
| correct_answer | INT | NOT NULL | 正确答案索引（从0开始） |
| explanation | TEXT | NOT NULL | 专业解读，分析每个选项的优缺点 |
| best_practice | TEXT | NOT NULL | 最佳实践，提供科学依据和理论支持 |
| create_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

#### 4.2.7 模拟记录表（simulation_record）

**功能描述**：存储志愿者的情景模拟历史记录

| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 记录ID，自增主键 |
| user_id | BIGINT | NOT NULL, FOREIGN KEY REFERENCES user(id) | 关联用户ID，外键关联user表 |
| scenario_id | BIGINT | NOT NULL, FOREIGN KEY REFERENCES scenario(id) | 关联场景ID，外键关联scenario表 |
| selected_option | INT | NOT NULL | 志愿者选择的选项索引 |
| is_correct | BOOLEAN | NOT NULL | 是否选择了正确答案 |
| create_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 创建时间 |

#### 4.2.8 服务日志表（service_log）

**功能描述**：存储志愿者的服务记录

| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 日志ID，自增主键 |
| user_id | BIGINT | NOT NULL, FOREIGN KEY REFERENCES user(id) | 关联用户ID，外键关联user表 |
| profile_id | BIGINT | NOT NULL, FOREIGN KEY REFERENCES profile(id) | 关联档案ID，外键关联profile表 |
| service_date | DATE | NOT NULL | 服务日期 |
| activities | TEXT | NOT NULL | 主要活动描述 |
| positive_behaviors | TEXT | | 孩子的积极表现 |
| challenges | TEXT | | 遇到的挑战 |
| reflections | TEXT | | 服务心得 |
| create_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

#### 4.2.9 效果反馈表（feedback）

**功能描述**：存储志愿者对信息库内容的反馈

| 字段名 | 数据类型 | 约束 | 描述 |
|-------|---------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 反馈ID，自增主键 |
| user_id | BIGINT | NOT NULL, FOREIGN KEY REFERENCES user(id) | 关联用户ID，外键关联user表 |
| information_id | BIGINT | NOT NULL, FOREIGN KEY REFERENCES information(id) | 关联信息ID，外键关联information表 |
| is_useful | BOOLEAN | NOT NULL | 是否有用（true-有用，false-无用） |
| create_time | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | 创建时间 |

## 5. 索引设计

### 5.1 主键索引

所有表的`id`字段均为主键，自动创建主键索引，确保数据唯一性和快速查询。

### 5.2 唯一索引

| 表名 | 字段 | 索引类型 | 说明 |
|-----|-----|---------|------|
| user | openid | UNIQUE | 确保微信openid唯一性 |
| user | phone | UNIQUE | 确保手机号唯一性 |
| role | name | UNIQUE | 确保角色名称唯一性 |
| role | code | UNIQUE | 确保角色编码唯一性 |

### 5.3 普通索引

| 表名 | 字段 | 索引类型 | 说明 |
|-----|-----|---------|------|
| user | name | INDEX | 支持按姓名搜索用户 |
| profile | user_id | INDEX | 加速查询用户的所有档案 |
| profile | child_name | INDEX | 支持按孩子姓名搜索档案 |
| information | category | INDEX | 支持按分类筛选信息 |
| information | disability_types | INDEX | 支持基于障碍类型的智能推荐 |
| simulation_record | user_id | INDEX | 加速查询用户的模拟记录 |
| simulation_record | scenario_id | INDEX | 加速查询场景的所有模拟记录 |
| service_log | user_id | INDEX | 加速查询用户的服务日志 |
| service_log | profile_id | INDEX | 加速查询档案的服务日志 |
| service_log | service_date | INDEX | 支持按日期筛选服务日志 |
| feedback | user_id | INDEX | 加速查询用户的反馈记录 |
| feedback | information_id | INDEX | 加速查询信息的反馈记录 |

### 5.4 联合索引

| 表名 | 字段 | 索引类型 | 说明 |
|-----|-----|---------|------|
| user_role | user_id, role_id | UNIQUE INDEX | 确保用户-角色关联的唯一性 |
| feedback | user_id, information_id | UNIQUE INDEX | 确保用户对同一信息只能反馈一次 |

## 6. 视图设计

### 6.1 志愿者档案视图（v_volunteer_profiles）

**功能**：合并用户和档案信息，方便查看志愿者及其服务对象的关联关系

```sql
CREATE VIEW v_volunteer_profiles AS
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
```

### 6.2 信息库反馈视图（v_information_feedback）

**功能**：统计信息库内容的反馈情况，包括有用率和总反馈数

```sql
CREATE VIEW v_information_feedback AS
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
```

## 7. 存储过程设计

### 7.1 统计志愿者服务时长（sp_calculate_volunteer_hours）

**功能**：统计指定志愿者在特定时间段内的服务时长（按日志数量计算）

```sql
DELIMITER //
CREATE PROCEDURE sp_calculate_volunteer_hours(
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
```

### 7.2 获取智能推荐信息（sp_get_recommended_information）

**功能**：根据档案的障碍类型，推荐相关的信息库内容

```sql
DELIMITER //
CREATE PROCEDURE sp_get_recommended_information(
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
```

## 8. 数据安全设计

### 8.1 数据加密

- 敏感数据（如手机号）在存储前进行加密处理
- 密码（如果有）使用BCrypt等强哈希算法加密存储
- 传输过程中使用HTTPS协议加密

### 8.2 访问控制

- 实现基于角色的访问控制（RBAC）
- 不同角色拥有不同的数据库操作权限
- 严格控制数据库用户的权限，遵循最小权限原则

### 8.3 数据备份

- 定期执行全量备份和增量备份
- 备份数据存储在安全的位置
- 制定数据恢复计划，确保在数据丢失时能够快速恢复

### 8.4 审计日志

- 记录数据库的重要操作，如用户登录、数据修改等
- 定期审计数据库日志，发现异常行为

## 9. 数据库优化策略

### 9.1 表分区

- 对数据量较大的表（如service_log）按时间进行分区
- 提高查询性能，便于数据管理和维护

### 9.2 查询优化

- 避免使用SELECT *，只查询需要的字段
- 使用索引优化查询，避免全表扫描
- 合理使用JOIN，避免复杂的多表关联
- 对复杂查询使用视图或存储过程，提高查询效率

### 9.3 缓存策略

- 使用Redis缓存热点数据，如信息库内容、用户信息等
- 减少数据库查询次数，提高系统响应速度

### 9.4 连接池优化

- 合理配置连接池参数，如最大连接数、最小空闲连接数等
- 避免连接泄漏，确保连接正确关闭

## 10. 数据迁移策略

### 10.1 初始数据导入

- 角色表初始数据：导入系统预设角色（如普通志愿者、管理员）
- 信息库表初始数据：导入专业的特殊儿童特征和应对方法
- 情景模拟表初始数据：导入典型服务困境场景

### 10.2 数据同步

- 设计合理的数据同步机制，确保数据一致性
- 定期检查数据完整性，修复数据异常

## 11. 维护计划

### 11.1 定期维护

- 每周执行一次数据库优化（如索引重建、碎片整理）
- 每月执行一次全量备份
- 每季度执行一次数据库性能评估

### 11.2 监控计划

- 监控数据库连接数、查询响应时间等指标
- 监控慢查询日志，优化慢查询语句
- 监控数据库空间使用情况，及时扩容

## 12. 附录

### 12.1 数据类型说明

| 数据类型 | 说明 | 适用场景 |
|---------|------|----------|
| BIGINT | 8字节整数，范围-9223372036854775808到9223372036854775807 | 主键ID、计数等 |
| INT | 4字节整数，范围-2147483648到2147483647 | 年龄、数量等 |
| TINYINT | 1字节整数，范围-128到127 | 性别、状态等布尔值或枚举值 |
| VARCHAR(n) | 可变长度字符串，最大长度n | 姓名、手机号、标题等 |
| TEXT | 长文本，最大长度65535字节 | 描述、内容等 |
| JSON | JSON数据类型，支持存储JSON格式数据 | 障碍类型、选项等复杂数据结构 |
| DATETIME | 日期时间，格式YYYY-MM-DD HH:MM:SS | 创建时间、更新时间等 |
| DATE | 日期，格式YYYY-MM-DD | 服务日期等 |
| BOOLEAN | 布尔值，true或false | 是否有用、是否正确等 |

### 12.2 约束说明

| 约束类型 | 说明 | 适用场景 |
|---------|------|----------|
| PRIMARY KEY | 主键约束，确保字段唯一性和非空 | 所有表的id字段 |
| FOREIGN KEY | 外键约束，确保引用完整性 | 关联表之间的关系 |
| UNIQUE | 唯一约束，确保字段值唯一 | openid、phone等 |
| NOT NULL | 非空约束，确保字段值不为空 | 必需字段，如姓名、标题等 |
| DEFAULT | 默认值约束，设置字段默认值 | 性别、状态等 |

### 12.3 命名规范

- 表名：小写，下划线分隔（如：user、service_log）
- 字段名：小写，下划线分隔（如：user_id、child_name）
- 主键名：统一使用id
- 时间字段：创建时间使用create_time，更新时间使用update_time
- 外键名：使用关联表名+_id（如：user_id、profile_id）
- 索引名：idx_表名_字段名（如：idx_user_name）
- 视图名：v_视图名（如：v_volunteer_profiles）
- 存储过程名：sp_存储过程名（如：sp_calculate_volunteer_hours）

---

**文档版本**：1.0
**创建日期**：2024-01-01
**最后更新**：2024-01-01
**审核人**：XXX
