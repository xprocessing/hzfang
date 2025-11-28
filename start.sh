#!/bin/bash

# 房产网站启动脚本

echo "🏠 房产网站启动脚本"
echo "====================="

# 检查Docker和Docker Compose是否安装
if ! command -v docker &> /dev/null; then
    echo "❌ Docker未安装，请先安装Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose未安装，请先安装Docker Compose"
    exit 1
fi

# 选择启动模式
echo "请选择启动模式："
echo "1) 开发模式 (Development)"
echo "2) 生产模式 (Production)"
echo "3) 停止服务"
echo "4) 查看日志"
echo "5) 重启服务"

read -p "请输入选择 (1-5): " choice

case $choice in
    1)
        echo "🚀 启动开发环境..."
        docker-compose -f deploy/docker-compose.yml up -d mysql redis backend
        echo "✅ 开发环境启动完成"
        echo "📱 前端服务: npm run serve (端口: 3000)"
        echo "🖥️  管理端: npm run serve (端口: 3001)"
        echo "🔧 后端API: http://localhost:8080"
        echo "🗄️  数据库: localhost:3306"
        echo "🔴 Redis: localhost:6379"
        ;;
    2)
        echo "🚀 启动生产环境..."
        docker-compose -f deploy/docker-compose.yml up -d
        echo "✅ 生产环境启动完成"
        echo "📱 用户端: http://localhost"
        echo "🖥️  管理端: http://localhost:3001"
        echo "🔧 API: http://localhost:8080/api"
        echo "🌐 代理: http://localhost:8081"
        ;;
    3)
        echo "🛑 停止服务..."
        docker-compose -f deploy/docker-compose.yml down
        echo "✅ 服务已停止"
        ;;
    4)
        echo "📋 查看日志..."
        docker-compose -f deploy/docker-compose.yml logs -f
        ;;
    5)
        echo "🔄 重启服务..."
        docker-compose -f deploy/docker-compose.yml restart
        echo "✅ 服务重启完成"
        ;;
    *)
        echo "❌ 无效选择"
        exit 1
        ;;
esac