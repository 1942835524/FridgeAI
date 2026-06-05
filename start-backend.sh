#!/bin/bash
# 启动后端脚本 - 自动加载 .env 文件

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

# 加载 .env 文件
if [ -f "$SCRIPT_DIR/.env" ]; then
    export $(grep -v '^#' "$SCRIPT_DIR/.env" | xargs)
    echo "✅ 已加载 .env 配置"
else
    echo "⚠️  未找到 .env 文件，请复制 .env.example 为 .env 并填入配置"
fi

# 启动后端
cd "$SCRIPT_DIR/backend"
mvn spring-boot:run
