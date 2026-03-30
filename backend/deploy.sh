#!/bin/bash

# 特殊儿童服务志愿者小程序后端部署脚本
# 用于构建和部署后端Spring Boot项目

# 项目根目录
PROJECT_DIR=$(pwd)

# 部署目标目录
DEPLOY_DIR="/opt/volunteer-backend"

# 应用名称
APP_NAME="volunteer-backend"

# 应用端口
APP_PORT=8080

# JAR文件路径
JAR_FILE="${PROJECT_DIR}/target/${APP_NAME}-0.0.1-SNAPSHOT.jar"

# 配置文件路径
CONFIG_FILE="${PROJECT_DIR}/src/main/resources/application.yml"

# 日志文件
LOG_FILE="${PROJECT_DIR}/deploy.log"

# 服务日志目录
APP_LOG_DIR="/var/log/volunteer"

# 打印日志函数
log() {
    echo "$(date '+%Y-%m-%d %H:%M:%S') - $1" >> $LOG_FILE
    echo "$(date '+%Y-%m-%d %H:%M:%S') - $1"
}

# 开始部署
log "开始部署后端项目..."

# 1. 检查Maven是否安装
if ! command -v mvn &> /dev/null; then
    log "Maven未安装，请先安装Maven"
    exit 1
fi

# 2. 清理旧的构建产物
log "清理旧的构建产物..."
mvn clean >> $LOG_FILE 2>&1
log "清理完成"

# 3. 编译和构建项目
log "编译和构建项目..."
mvn package -DskipTests >> $LOG_FILE 2>&1
if [ $? -ne 0 ]; then
    log "项目构建失败，请检查错误信息"
    exit 1
fi
log "项目构建成功"

# 4. 检查JAR文件
if [ ! -f "${JAR_FILE}" ]; then
    log "JAR文件不存在，请检查构建过程"
    exit 1
fi
log "JAR文件存在：${JAR_FILE}"

# 5. 创建部署目录
log "创建部署目录..."
mkdir -p "${DEPLOY_DIR}" >> $LOG_FILE 2>&1
mkdir -p "${APP_LOG_DIR}" >> $LOG_FILE 2>&1

# 6. 停止旧服务（如果运行中）
log "检查旧服务运行状态..."
PID=$(ps -ef | grep "${APP_NAME}" | grep -v grep | awk '{print $2}')
if [ -n "$PID" ]; then
    log "停止旧服务（PID: $PID）..."
    kill -15 $PID >> $LOG_FILE 2>&1
    # 等待服务停止
    sleep 5
    # 强制杀死（如果仍在运行）
    PID=$(ps -ef | grep "${APP_NAME}" | grep -v grep | awk '{print $2}')
    if [ -n "$PID" ]; then
        log "强制停止旧服务（PID: $PID）..."
        kill -9 $PID >> $LOG_FILE 2>&1
        sleep 2
    fi
    log "旧服务已停止"
fi

# 7. 部署新版本
log "部署新版本..."
# 复制JAR文件
sudo cp "${JAR_FILE}" "${DEPLOY_DIR}/${APP_NAME}.jar" >> $LOG_FILE 2>&1
# 复制配置文件
sudo cp "${CONFIG_FILE}" "${DEPLOY_DIR}/application.yml" >> $LOG_FILE 2>&1
log "新版本部署成功"

# 8. 启动新服务
log "启动新服务..."
# 使用nohup后台启动服务
sudo nohup java -jar "${DEPLOY_DIR}/${APP_NAME}.jar" --spring.config.location="${DEPLOY_DIR}/application.yml" > "${APP_LOG_DIR}/${APP_NAME}.log" 2>&1 &
sleep 3

# 9. 检查服务状态
PID=$(ps -ef | grep "${APP_NAME}.jar" | grep -v grep | awk '{print $2}')
if [ -n "$PID" ]; then
    log "新服务启动成功，PID: $PID"
    log "服务日志路径: ${APP_LOG_DIR}/${APP_NAME}.log"
    log "API文档地址: http://localhost:${APP_PORT}/swagger-ui.html"
else
    log "服务启动失败，请检查日志文件: ${APP_LOG_DIR}/${APP_NAME}.log"
    exit 1
fi

# 10. 验证服务
log "验证服务是否正常运行..."
sleep 5
curl -s -o /dev/null -w "%{http_code}" http://localhost:${APP_PORT}/hello > /dev/null
if [ $? -eq 0 ]; then
    log "服务验证成功，HTTP请求返回正常"
else
    log "服务验证失败，HTTP请求异常"
    log "请检查服务日志: ${APP_LOG_DIR}/${APP_NAME}.log"
fi

# 部署完成
log "后端项目部署完成！"
log "服务地址: http://localhost:${APP_PORT}"
log "API文档地址: http://localhost:${APP_PORT}/swagger-ui.html"

exit 0
