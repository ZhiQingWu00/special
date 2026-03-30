#!/bin/bash

# 特殊儿童服务志愿者小程序前端部署脚本
# 用于构建和部署前端项目

# 项目根目录
PROJECT_DIR=$(pwd)

# 部署目标目录
DEPLOY_DIR="/usr/share/nginx/html/volunteer"

# 日志文件
LOG_FILE="${PROJECT_DIR}/deploy.log"

# 打印日志函数
log() {
    echo "$(date '+%Y-%m-%d %H:%M:%S') - $1" >> $LOG_FILE
    echo "$(date '+%Y-%m-%d %H:%M:%S') - $1"
}

# 开始部署
log "开始部署前端项目..."

# 1. 安装依赖
log "安装项目依赖..."
npm install >> $LOG_FILE 2>&1
if [ $? -ne 0 ]; then
    log "依赖安装失败，请检查错误信息"
    exit 1
fi
log "依赖安装成功"

# 2. 构建项目
log "构建项目..."
npm run build >> $LOG_FILE 2>&1
if [ $? -ne 0 ]; then
    log "项目构建失败，请检查错误信息"
    exit 1
fi
log "项目构建成功"

# 3. 检查构建产物
if [ ! -d "${PROJECT_DIR}/dist" ]; then
    log "构建产物不存在，请检查构建过程"
    exit 1
fi

# 4. 备份旧版本（如果存在）
if [ -d "${DEPLOY_DIR}" ]; then
    log "备份旧版本..."
    BACKUP_DIR="${DEPLOY_DIR}_$(date '+%Y%m%d%H%M%S')"
    mv "${DEPLOY_DIR}" "${BACKUP_DIR}" >> $LOG_FILE 2>&1
    log "旧版本已备份到 ${BACKUP_DIR}"
fi

# 5. 部署新版本
log "部署新版本..."
mkdir -p "${DEPLOY_DIR}" >> $LOG_FILE 2>&1
cp -r "${PROJECT_DIR}/dist/"* "${DEPLOY_DIR}/" >> $LOG_FILE 2>&1
if [ $? -ne 0 ]; then
    log "部署失败，请检查错误信息"
    # 回滚到旧版本
    if [ -d "${BACKUP_DIR}" ]; then
        log "回滚到旧版本..."
        mv "${BACKUP_DIR}" "${DEPLOY_DIR}" >> $LOG_FILE 2>&1
    fi
    exit 1
fi
log "新版本部署成功"

# 6. 清理临时文件
log "清理临时文件..."
# 可以根据需要添加清理逻辑

# 7. 验证部署
if [ -f "${DEPLOY_DIR}/index.html" ]; then
    log "部署验证成功，index.html 文件存在"
else
    log "部署验证失败，index.html 文件不存在"
    exit 1
fi

# 部署完成
log "前端项目部署完成！"
log "访问地址：http://localhost:80/volunteer"

exit 0
