# 房产网站部署指南

## 🚀 快速部署

### 方式一：使用Docker（推荐）

1. **安装依赖**
   ```bash
   # 安装Docker和Docker Compose
   curl -fsSL https://get.docker.com -o get-docker.sh
   sudo sh get-docker.sh
   
   # 安装Docker Compose
   sudo curl -L "https://github.com/docker/compose/releases/download/v2.20.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
   sudo chmod +x /usr/local/bin/docker-compose
   ```

2. **启动服务**
   ```bash
   # 克隆项目
   git clone <repository-url>
   cd real-estate
   
   # 给启动脚本执行权限
   chmod +x start.sh
   
   # 启动生产环境
   ./start.sh
   ```

3. **访问服务**
   - 用户端: http://localhost
   - 管理端: http://localhost:3001
   - API文档: http://localhost:8080/doc.html

### 方式二：手动部署

#### 后端部署

1. **环境要求**
   - JDK 8+
   - Maven 3.6+
   - MySQL 8.0+
   - Redis 6+

2. **配置数据库**
   ```sql
   CREATE DATABASE real_estate CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   -- 执行 database/init.sql
   ```

3. **启动后端**
   ```bash
   cd backend
   mvn clean package
   java -jar target/real-estate-backend-1.0.0.jar
   ```

#### 前端部署

1. **用户端**
   ```bash
   cd frontend
   npm install
   npm run build
   # 将dist目录部署到Web服务器
   ```

2. **管理端**
   ```bash
   cd admin
   npm install
   npm run build
   # 将dist目录部署到Web服务器
   ```

## 🔧 配置说明

### 后端配置

修改 `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://your-host:3306/real_estate
    username: your-username
    password: your-password
  
  redis:
    host: your-redis-host
    port: 6379

jwt:
  secret: your-secret-key
  expiration: 86400000

aliyun:
  oss:
    endpoint: your-oss-endpoint
    accessKeyId: your-access-key-id
    accessKeySecret: your-access-key-secret
    bucketName: your-bucket-name
```

### 前端配置

1. **API地址配置**
   - 修改 `frontend/src/utils/request.js` 中的 `baseURL`
   - 修改 `admin/src/utils/request.js` 中的 `baseURL`

2. **地图API配置**
   - 修改 `frontend/src/views/map/index.vue` 中的高德地图Key
   - 在 `backend/src/main/resources/application.yml` 中配置 `amap.key`

## 📱 移动端适配

项目已实现完整的移动端适配：

1. **响应式设计**
   - 使用Vant UI组件库
   - 移动端优先的设计理念
   - Touch事件支持

2. **PWA支持**
   - Service Worker缓存
   - 离线访问支持
   - 添加到主屏幕功能

3. **性能优化**
   - 图片懒加载
   - 路由懒加载
   - 代码分割

## 🔒 安全配置

1. **生产环境配置**
   ```bash
   # 修改默认密码
   # 配置HTTPS
   # 设置防火墙规则
   ```

2. **数据库安全**
   ```sql
   -- 创建专用数据库用户
   CREATE USER 'realestate'@'%' IDENTIFIED BY 'strong-password';
   GRANT SELECT, INSERT, UPDATE, DELETE ON real_estate.* TO 'realestate'@'%';
   FLUSH PRIVILEGES;
   ```

3. **应用安全**
   - 启用HTTPS
   - 配置CORS
   - 设置CSRF保护
   - 启用SQL注入防护

## 📊 监控和日志

1. **应用监控**
   - 健康检查端点: `/actuator/health`
   - 性能指标: `/actuator/metrics`

2. **日志配置**
   - 日志文件位置: `logs/real-estate.log`
   - 日志级别配置在 `application.yml`

## 🚀 性能优化

1. **后端优化**
   - 数据库索引优化
   - Redis缓存配置
   - 连接池调优

2. **前端优化**
   - Gzip压缩
   - 静态资源缓存
   - CDN配置

## 🐛 故障排除

1. **常见问题**
   - 数据库连接失败：检查数据库配置和网络
   - Redis连接失败：检查Redis服务状态
   - 前端打包失败：检查Node.js版本和依赖

2. **日志查看**
   ```bash
   # Docker日志
   docker-compose -f deploy/docker-compose.yml logs [service-name]
   
   # 应用日志
   tail -f logs/real-estate.log
   ```

## 📞 技术支持

如遇问题，请检查：
1. 系统版本兼容性
2. 网络连接状态
3. 配置文件正确性
4. 日志错误信息

---

🏠 **房产网站部署完成！**