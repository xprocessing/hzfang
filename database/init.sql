-- 创建数据库
CREATE DATABASE IF NOT EXISTS real_estate CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE real_estate;

-- 用户表
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `phone` varchar(20) COMMENT '手机号',
  `email` varchar(100) COMMENT '邮箱',
  `avatar` varchar(255) COMMENT '头像URL',
  `role` enum('USER','ADMIN','SUPER_ADMIN') DEFAULT 'USER' COMMENT '角色',
  `status` tinyint DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) COMMENT='用户表';

-- 楼盘表
CREATE TABLE `properties` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(200) NOT NULL COMMENT '楼盘名称',
  `developer` varchar(100) NOT NULL COMMENT '开发商',
  `address` varchar(500) NOT NULL COMMENT '详细地址',
  `city` varchar(50) NOT NULL COMMENT '城市',
  `district` varchar(50) NOT NULL COMMENT '区域',
  `price` decimal(10,2) NOT NULL COMMENT '均价（元/平米）',
  `area_min` int NOT NULL COMMENT '最小面积（平米）',
  `area_max` int NOT NULL COMMENT '最大面积（平米）',
  `property_type` enum('住宅','商业','别墅','公寓','写字楼') NOT NULL COMMENT '物业类型',
  `sale_status` enum('在售','待售','售罄') DEFAULT '在售' COMMENT '销售状态',
  `description` text COMMENT '楼盘描述',
  `features` json COMMENT '特色标签',
  `latitude` decimal(10,6) COMMENT '纬度',
  `longitude` decimal(10,6) COMMENT '经度',
  `main_image` varchar(255) COMMENT '主图URL',
  `image_urls` json COMMENT '图片URL列表',
  `total_units` int DEFAULT 0 COMMENT '总套数',
  `sold_units` int DEFAULT 0 COMMENT '已售套数',
  `completion_date` date COMMENT '交付时间',
  `green_rate` decimal(5,2) COMMENT '绿化率',
  `plot_ratio` decimal(5,2) COMMENT '容积率',
  `property_fee` decimal(8,2) COMMENT '物业费（元/月/平米）',
  `parking_ratio` varchar(50) COMMENT '车位配比',
  `status` tinyint DEFAULT 1 COMMENT '状态：1-上架，0-下架',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_city_district` (`city`, `district`),
  KEY `idx_price` (`price`),
  KEY `idx_property_type` (`property_type`)
) COMMENT='楼盘表';

-- 户型表
CREATE TABLE `floor_plans` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `property_id` bigint NOT NULL COMMENT '楼盘ID',
  `name` varchar(100) NOT NULL COMMENT '户型名称',
  `rooms` int NOT NULL COMMENT '房间数',
  `halls` int NOT NULL COMMENT '厅数',
  `bathrooms` int NOT NULL COMMENT '卫生间数',
  `area` decimal(8,2) NOT NULL COMMENT '面积（平米）',
  `price_total` decimal(12,2) NOT NULL COMMENT '总价（万元）',
  `price_unit` decimal(10,2) NOT NULL COMMENT '单价（元/平米）',
  `orientation` varchar(20) COMMENT '朝向',
  `image_url` varchar(255) COMMENT '户型图URL',
  `description` text COMMENT '户型描述',
  `status` tinyint DEFAULT 1 COMMENT '状态：1-上架，0-下架',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_property_id` (`property_id`)
) COMMENT='户型表';

-- 用户浏览记录表
CREATE TABLE `user_view_records` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `property_id` bigint NOT NULL COMMENT '楼盘ID',
  `view_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
  `duration` int DEFAULT 0 COMMENT '停留时长（秒）',
  `source` varchar(50) COMMENT '来源',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_property_id` (`property_id`),
  KEY `idx_view_time` (`view_time`)
) COMMENT='用户浏览记录表';

-- 用户收藏表
CREATE TABLE `user_favorites` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `property_id` bigint NOT NULL COMMENT '楼盘ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_property` (`user_id`, `property_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_property_id` (`property_id`)
) COMMENT='用户收藏表';

-- 预约看房表
CREATE TABLE `appointments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `property_id` bigint NOT NULL COMMENT '楼盘ID',
  `contact_name` varchar(50) NOT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) NOT NULL COMMENT '联系人电话',
  `appointment_time` datetime NOT NULL COMMENT '预约时间',
  `message` text COMMENT '留言',
  `status` enum('待确认','已确认','已取消','已完成') DEFAULT '待确认' COMMENT '预约状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_property_id` (`property_id`),
  KEY `idx_appointment_time` (`appointment_time`)
) COMMENT='预约看房表';

-- 权限表
CREATE TABLE `permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '权限名称',
  `code` varchar(100) NOT NULL UNIQUE COMMENT '权限编码',
  `description` varchar(255) COMMENT '权限描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) COMMENT='权限表';

-- 角色权限关联表
CREATE TABLE `role_permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role` varchar(50) NOT NULL COMMENT '角色',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role`, `permission_id`)
) COMMENT='角色权限关联表';

-- 插入初始权限数据
INSERT INTO `permissions` (`name`, `code`, `description`) VALUES
('楼盘管理', 'property:manage', '楼盘的增删改查'),
('用户管理', 'user:manage', '用户的增删改查'),
('预约管理', 'appointment:manage', '预约看房管理'),
('统计报表', 'statistics:view', '查看统计数据'),
('系统设置', 'system:setting', '系统配置管理');

-- 分配管理员权限
INSERT INTO `role_permissions` (`role`, `permission_id`) 
SELECT 'ADMIN', `id` FROM `permissions`;

-- 分配超级管理员所有权限
INSERT INTO `role_permissions` (`role`, `permission_id`) 
SELECT 'SUPER_ADMIN', `id` FROM `permissions`;

-- 插入测试数据
INSERT INTO `users` (`username`, `password`, `phone`, `email`, `role`) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '13800000000', 'admin@example.com', 'SUPER_ADMIN'),
('user1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '13800000001', 'user1@example.com', 'USER');

INSERT INTO `properties` (`name`, `developer`, `address`, `city`, `district`, `price`, `area_min`, `area_max`, `property_type`, `description`, `latitude`, `longitude`, `main_image`) VALUES
('万科城市花园', '万科地产', '北京市朝阳区建国路88号', '北京', '朝阳', 68000.00, 85, 145, '住宅', '优质住宅小区，配套完善，交通便利', 39.9042, 116.4074, 'https://example.com/images/property1.jpg'),
('碧桂园凤凰城', '碧桂园集团', '上海市浦东新区陆家嘴环路1000号', '上海', '浦东新区', 75000.00, 95, 168, '住宅', '高端住宅社区，江景房，学区房', 31.2304, 121.4737, 'https://example.com/images/property2.jpg'),
('绿地中央广场', '绿地集团', '广州市天河区珠江新城核心区', '广州', '天河区', 52000.00, 110, 200, '商业', '商业综合体，地铁上盖', 23.1291, 113.2644, 'https://example.com/images/property3.jpg');