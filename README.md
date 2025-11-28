# 房产网站项目

基于Java+Vue+MySQL的房产网站系统，支持楼盘信息展示、地图找房、用户记录等功能。

## 技术栈
- 后端：Spring Boot + MyBatis Plus + MySQL
- 前端：Vue 3 + Element Plus（用户端） + Vant（移动端）
- 管理端：Vue 3 + Element Plus
- 地图：高德地图API
- 其他：Redis缓存、JWT认证

## 项目结构
```
real-estate/
├── backend/          # Spring Boot后端
├── frontend/         # Vue用户端
├── admin/            # Vue管理端
├── database/         # 数据库脚本
└── docs/            # 项目文档
```

## 功能模块
- 楼盘列表与搜索
- 楼盘详情展示
- 地图找房
- 用户记录管理
- 角色权限管理
- 移动端适配

## 快速开始
1. 创建数据库并执行database/init.sql
2. 启动后端服务
3. 启动前端服务
4. 启动管理端服务