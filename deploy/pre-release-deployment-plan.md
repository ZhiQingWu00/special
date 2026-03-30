# 特殊儿童服务志愿者小程序预发布环境部署方案

## 1. 预发布环境概述

### 1.1 环境目的
- 验证新功能在接近生产环境的配置下是否正常工作
- 进行集成测试和回归测试
- 让产品和测试团队进行验收测试
- 发现和修复生产环境可能出现的问题

### 1.2 环境配置
- **环境类型**: 预发布环境 (Pre-release/Staging)
- **服务器数量**: 1台
- **数据库**: 独立的MySQL实例
- **域名**: 预发布环境专用域名 (如 pre.volunteer.example.com)

## 2. 服务器配置

### 2.1 硬件配置
| 配置项 | 规格 |
|--------|------|
| CPU | 4核 |
| 内存 | 8GB |
| 磁盘 | 100GB SSD |
| 网络 | 100Mbps |

### 2.2 软件配置
| 软件 | 版本 |
|------|------|
| 操作系统 | Ubuntu Server 22.04 LTS |
| Nginx | 1.18.0 |
| JDK | OpenJDK 21 |
| Maven | 3.9.6 |
| Node.js | 18.x LTS |
| MySQL | 8.0.42 |
| Git | 2.34.x |

## 3. 部署架构

```
┌───────────────────────────────────────────────────────────────────┐
│                     预发布环境服务器                               │
│                                                                   │
│  ┌───────────┐     ┌──────────────┐     ┌──────────────────┐       │
│  │  Nginx    │     │  Spring Boot  │     │  MySQL Database  │       │
│  │  静态资源  │     │  后端服务     │     │  8.0.42          │       │
│  │  反向代理  │────▶│  8080端口     │────▶│  3306端口        │       │
│  │  80/443端口│     │              │     │                  │       │
│  └───────────┘     └──────────────┘     └──────────────────┘       │
│                                                                   │
│  ┌───────────────────────────────────────────────────────────────┐ │
│  │  部署目录结构                                                 │ │
│  │  ├── /usr/share/nginx/html/volunteer/  # 前端静态资源         │ │
│  │  ├── /opt/volunteer-backend/           # 后端应用             │ │
│  │  ├── /etc/nginx/conf.d/                # Nginx配置            │ │
│  │  └── /var/log/volunteer/               # 应用日志             │ │
│  └───────────────────────────────────────────────────────────────┘ │
└───────────────────────────────────────────────────────────────────┘
```

## 4. 部署流程

### 4.1 代码准备
1. 从Git仓库拉取最新代码
2. 切换到指定的发布分支
3. 确保代码通过所有单元测试

### 4.2 数据库准备
1. 确保预发布数据库已创建
2. 执行数据库迁移脚本（如果有）
3. 初始化测试数据

### 4.3 后端部署
1. 执行后端部署脚本
   ```bash
   cd /opt/volunteer-backend
   bash deploy.sh
   ```
2. 验证后端服务是否正常启动
   ```bash
   curl -s http://localhost:8080/hello
   ```
3. 检查后端日志
   ```bash
   tail -f /var/log/volunteer/volunteer-backend.log
   ```

### 4.4 前端部署
1. 执行前端部署脚本
   ```bash
   cd /opt/volunteer-frontend
   bash deploy.sh
   ```
2. 验证前端资源是否正常访问
   ```bash
   curl -I http://localhost/volunteer/index.html
   ```

### 4.5 Nginx配置
1. 复制Nginx配置文件
   ```bash
   sudo cp /opt/volunteer-frontend/deploy/nginx.conf /etc/nginx/nginx.conf
   ```
2. 测试Nginx配置
   ```bash
   sudo nginx -t
   ```
3. 重启Nginx服务
   ```bash
   sudo systemctl restart nginx
   ```

## 5. 环境变量配置

### 5.1 后端环境变量
| 环境变量 | 预发布环境值 | 说明 |
|----------|--------------|------|
| SPRING_PROFILES_ACTIVE | pre-release | 激活预发布环境配置 |
| DB_HOST | localhost | 数据库主机 |
| DB_PORT | 3306 | 数据库端口 |
| DB_NAME | volunteer_pre | 预发布数据库名 |
| DB_USER | volunteer | 数据库用户名 |
| DB_PASSWORD | 预发布数据库密码 | 数据库密码 |
| JWT_SECRET | 预发布环境JWT密钥 | JWT签名密钥 |

### 5.2 前端环境变量
| 环境变量 | 预发布环境值 | 说明 |
|----------|--------------|------|
| VITE_API_BASE_URL | http://pre.volunteer.example.com/api | API基础URL |
| VITE_APP_TITLE | 特殊儿童服务志愿者小程序（预发布） | 应用标题 |
| VITE_ENV | pre-release | 当前环境标识 |

## 6. 测试策略

### 6.1 测试重点
- 新功能验证
- 集成测试
- 回归测试
- 性能测试
- 安全性测试

### 6.2 测试工具
- **接口测试**: Postman或Swagger UI
- **功能测试**: 人工测试
- **性能测试**: Apache JMeter
- **安全性测试**: OWASP ZAP

### 6.3 测试用例
- 覆盖所有新功能的测试用例
- 核心业务流程的回归测试用例
- 边界条件和异常场景的测试用例

## 7. 回滚策略

### 7.1 自动回滚
- 部署脚本中包含自动回滚逻辑
- 当部署失败时，自动恢复到之前的版本

### 7.2 手动回滚
1. **前端回滚**
   ```bash
   # 删除当前版本
   sudo rm -rf /usr/share/nginx/html/volunteer
   # 恢复备份版本
   sudo mv /usr/share/nginx/html/volunteer_20251217103000 /usr/share/nginx/html/volunteer
   ```

2. **后端回滚**
   ```bash
   # 停止当前服务
   PID=$(ps -ef | grep volunteer-backend | grep -v grep | awk '{print $2}')
   kill -9 $PID
   # 恢复备份JAR文件
   sudo cp /opt/volunteer-backend/volunteer-backend-20251217103000.jar /opt/volunteer-backend/volunteer-backend.jar
   # 重启服务
   sudo nohup java -jar /opt/volunteer-backend/volunteer-backend.jar > /var/log/volunteer/volunteer-backend.log 2>&1 &
   ```

3. **数据库回滚**
   ```bash
   # 恢复数据库备份
   mysql -u volunteer -p volunteer_pre < /opt/volunteer-backend/backup/db_backup_20251217103000.sql
   ```

## 8. 监控和日志

### 8.1 系统监控
- 监控CPU、内存、磁盘和网络使用情况
- 使用Prometheus + Grafana进行可视化监控

### 8.2 应用监控
- 后端服务健康检查: http://pre.volunteer.example.com/health
- API文档访问: http://pre.volunteer.example.com/swagger-ui.html

### 8.3 日志管理
- 后端日志: `/var/log/volunteer/volunteer-backend.log`
- 前端访问日志: `/var/log/nginx/access.log`
- Nginx错误日志: `/var/log/nginx/error.log`

## 9. 安全配置

### 9.1 网络安全
- 配置防火墙，只开放必要端口（80、443、22）
- 禁用root用户直接登录
- 使用SSH密钥认证

### 9.2 应用安全
- 启用HTTPS（可选）
- 设置强密码策略
- 定期更新依赖包，修复安全漏洞
- 配置适当的文件权限

## 10. 部署文档更新

### 10.1 文档版本管理
- 每次部署后更新文档版本
- 记录部署时间、版本号和变更内容

### 10.2 变更记录
| 版本 | 日期 | 变更内容 | 负责人 |
|------|------|----------|--------|
| 1.0 | 2025-12-17 | 初始版本 | 开发团队 |

## 11. 联系方式

| 角色 | 姓名 | 联系方式 |
|------|------|----------|
| 项目负责人 | 张三 | 13800138000 |
| 开发负责人 | 李四 | 13800138001 |
| 测试负责人 | 王五 | 13800138002 |
| 运维负责人 | 赵六 | 13800138003 |

## 12. 附录

### 12.1 常用命令

```bash
# 查看后端服务状态
ps -ef | grep volunteer-backend

# 查看后端日志
tail -f /var/log/volunteer/volunteer-backend.log

# 重启Nginx服务
sudo systemctl restart nginx

# 查看Nginx状态
sudo systemctl status nginx

# 查看数据库连接状态
mysqladmin -u volunteer -p ping

# 执行数据库备份
mysqldump -u volunteer -p volunteer_pre > db_backup_$(date +%Y%m%d%H%M%S).sql
```

### 12.2 注意事项

1. 预发布环境应尽量接近生产环境配置
2. 定期清理日志文件，避免磁盘空间不足
3. 部署前确保代码已通过所有测试
4. 部署过程中尽量减少对用户的影响
5. 部署后进行全面的功能验证
6. 定期备份数据库和重要配置文件
7. 记录所有部署操作和变更

---

**文档版本**: 1.0  
**创建日期**: 2025-12-17  
**更新日期**: 2025-12-17  
**文档作者**: 开发团队  
**审批人**: 项目负责人  
