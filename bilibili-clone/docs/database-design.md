# Bilibili视频平台数据库设计文档

## 1. 项目概述
本项目是一个基于Spring Boot开发的类似Bilibili的视频平台，支持用户注册、登录、视频上传、播放、评论、点赞、收藏等核心功能。

## 2. 数据库架构

### 2.1 技术选型
- **关系型数据库**: MySQL 8.0
- **缓存数据库**: Redis
- **对象存储**: MinIO

### 2.2 数据库连接信息
- **MySQL**: localhost:3306, 用户名: root, 密码: zrx030911
- **Redis**: 默认端口(6379), 无密码
- **MinIO**: localhost:9000, AK: Lp8PG6oFvmMnPuxJVkQi, SK: MUZspDSjYg8FpPUBwNRS4fPjoqNQ0QILnX2CRBUp, Bucket: bysj

## 3. 核心表结构设计

### 3.1 用户表 (user)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 用户ID |
| username | VARCHAR(50) | NOT NULL, UNIQUE | 用户名 |
| password | VARCHAR(100) | NOT NULL | 密码(加密存储) |
| email | VARCHAR(100) | NOT NULL, UNIQUE | 邮箱 |
| phone | VARCHAR(20) | UNIQUE | 手机号 |
| avatar | VARCHAR(255) | | 头像URL |
| nickname | VARCHAR(50) | | 昵称 |
| gender | TINYINT | DEFAULT 0 | 性别(0:未知, 1:男, 2:女) |
| birthdate | DATE | | 生日 |
| bio | TEXT | | 个人简介 |
| status | TINYINT | DEFAULT 1 | 状态(0:禁用, 1:正常, 2:封禁) |
| role | TINYINT | DEFAULT 0 | 角色(0:普通用户, 1:UP主, 2:管理员) |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**: 
- idx_username (username)
- idx_email (email)
- idx_phone (phone)

### 3.2 视频表 (video)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 视频ID |
| user_id | BIGINT | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 上传者ID |
| title | VARCHAR(100) | NOT NULL | 视频标题 |
| description | TEXT | | 视频描述 |
| cover_url | VARCHAR(255) | NOT NULL | 封面图URL |
| video_url | VARCHAR(255) | NOT NULL | 视频文件URL |
| category_id | BIGINT | FOREIGN KEY (category_id) REFERENCES category(id) | 分类ID |
| tags | VARCHAR(255) | | 标签(逗号分隔) |
| duration | INT | NOT NULL | 视频时长(秒) |
| view_count | BIGINT | DEFAULT 0 | 播放量 |
| like_count | BIGINT | DEFAULT 0 | 点赞数 |
| comment_count | BIGINT | DEFAULT 0 | 评论数 |
| favorite_count | BIGINT | DEFAULT 0 | 收藏数 |
| status | TINYINT | DEFAULT 0 | 状态(0:待审核, 1:审核通过, 2:审核失败, 3:下架) |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**: 
- idx_user_id (user_id)
- idx_category_id (category_id)
- idx_status (status)
- idx_created_at (created_at)

### 3.3 分类表 (category)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 分类ID |
| name | VARCHAR(50) | NOT NULL, UNIQUE | 分类名称 |
| description | VARCHAR(255) | | 分类描述 |
| parent_id | BIGINT | FOREIGN KEY (parent_id) REFERENCES category(id) | 父分类ID |
| level | TINYINT | DEFAULT 1 | 分类级别 |
| order_num | INT | DEFAULT 0 | 排序序号 |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**: 
- idx_parent_id (parent_id)
- idx_order_num (order_num)

### 3.4 评论表 (comment)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 评论ID |
| user_id | BIGINT | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 评论者ID |
| video_id | BIGINT | NOT NULL, FOREIGN KEY (video_id) REFERENCES video(id) | 视频ID |
| parent_id | BIGINT | FOREIGN KEY (parent_id) REFERENCES comment(id) | 父评论ID |
| content | TEXT | NOT NULL | 评论内容 |
| like_count | BIGINT | DEFAULT 0 | 点赞数 |
| status | TINYINT | DEFAULT 1 | 状态(0:禁用, 1:正常) |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**: 
- idx_video_id (video_id)
- idx_user_id (user_id)
- idx_parent_id (parent_id)

### 3.5 点赞表 (like_record)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 点赞ID |
| user_id | BIGINT | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| target_id | BIGINT | NOT NULL | 目标ID |
| target_type | TINYINT | NOT NULL | 目标类型(1:视频, 2:评论) |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**: 
- idx_user_target (user_id, target_id, target_type) UNIQUE
- idx_target (target_id, target_type)

### 3.6 收藏表 (favorite)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 收藏ID |
| user_id | BIGINT | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| video_id | BIGINT | NOT NULL, FOREIGN KEY (video_id) REFERENCES video(id) | 视频ID |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**: 
- idx_user_video (user_id, video_id) UNIQUE
- idx_user_id (user_id)

### 3.7 关注表 (follow)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 关注ID |
| follower_id | BIGINT | NOT NULL, FOREIGN KEY (follower_id) REFERENCES user(id) | 粉丝ID |
| followee_id | BIGINT | NOT NULL, FOREIGN KEY (followee_id) REFERENCES user(id) | 被关注者ID |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**: 
- idx_follower_followee (follower_id, followee_id) UNIQUE
- idx_follower_id (follower_id)
- idx_followee_id (followee_id)

### 3.8 观看历史表 (watch_history)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 历史ID |
| user_id | BIGINT | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| video_id | BIGINT | NOT NULL, FOREIGN KEY (video_id) REFERENCES video(id) | 视频ID |
| watch_progress | INT | DEFAULT 0 | 观看进度(秒) |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**: 
- idx_user_video (user_id, video_id) UNIQUE
- idx_user_id (user_id)

## 4. 表关系图

```mermaid
erDiagram
    USER ||--o{ VIDEO : uploads
    USER ||--o{ COMMENT : posts
    USER ||--o{ LIKE_RECORD : gives
    USER ||--o{ FAVORITE : collects
    USER ||--o{ FOLLOW : follows
    USER ||--o{ WATCH_HISTORY : watches
    VIDEO ||--o{ COMMENT : has
    VIDEO ||--o{ LIKE_RECORD : receives
    VIDEO ||--o{ FAVORITE : is_collected
    COMMENT ||--o{ LIKE_RECORD : receives
    CATEGORY ||--o{ VIDEO : contains
```

## 5. Redis数据结构设计

### 5.1 用户会话缓存
- **键名**: `session:user:{user_id}`
- **类型**: Hash
- **字段**: user_id, username, nickname, avatar, role
- **过期时间**: 7天

### 5.2 视频播放量缓存
- **键名**: `video:view:{video_id}`
- **类型**: String
- **值**: 播放量计数
- **过期时间**: 永久(定期持久化到MySQL)

### 5.3 视频点赞数缓存
- **键名**: `video:like:{video_id}`
- **类型**: String
- **值**: 点赞数计数
- **过期时间**: 永久(定期持久化到MySQL)

### 5.4 热门视频排行榜
- **键名**: `video:hot:daily`
- **类型**: ZSet
- **值**: 视频ID
- **分数**: 播放量 + 点赞数 * 2 + 评论数 * 3
- **过期时间**: 1天

### 5.5 用户关注关系缓存
- **键名**: `user:follows:{user_id}`
- **类型**: Set
- **值**: 关注的用户ID列表
- **过期时间**: 1小时

## 6. MinIO存储路径设计

### 6.1 存储结构
```
bysj/
├── videos/                 # 视频文件存储目录
│   ├── {year}/{month}/{day}/{video_id}.mp4
├── covers/                 # 视频封面存储目录
│   ├── {year}/{month}/{day}/{cover_id}.jpg
└── avatars/                # 用户头像存储目录
    ├── {year}/{month}/{day}/{avatar_id}.jpg
```

### 6.2 示例路径
- 视频文件: `https://localhost:9000/bysj/videos/2025/12/29/1001.mp4`
- 封面图片: `https://localhost:9000/bysj/covers/2025/12/29/1001.jpg`
- 头像图片: `https://localhost:9000/bysj/avatars/2025/12/29/1001.jpg`

## 7. 数据库初始化脚本

### 7.1 创建数据库
```sql
CREATE DATABASE IF NOT EXISTS bilibili_clone CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bilibili_clone;
```

### 7.2 创建用户表
```sql
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20) UNIQUE,
    avatar VARCHAR(255),
    nickname VARCHAR(50),
    gender TINYINT DEFAULT 0,
    birthdate DATE,
    bio TEXT,
    status TINYINT DEFAULT 1,
    role TINYINT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 7.3 创建分类表
```sql
CREATE TABLE IF NOT EXISTS category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    parent_id BIGINT,
    level TINYINT DEFAULT 1,
    order_num INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_parent_id (parent_id),
    INDEX idx_order_num (order_num),
    FOREIGN KEY (parent_id) REFERENCES category(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 7.4 创建视频表
```sql
CREATE TABLE IF NOT EXISTS video (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    cover_url VARCHAR(255) NOT NULL,
    video_url VARCHAR(255) NOT NULL,
    category_id BIGINT,
    tags VARCHAR(255),
    duration INT NOT NULL,
    view_count BIGINT DEFAULT 0,
    like_count BIGINT DEFAULT 0,
    comment_count BIGINT DEFAULT 0,
    favorite_count BIGINT DEFAULT 0,
    status TINYINT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (category_id) REFERENCES category(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 7.5 创建评论表
```sql
CREATE TABLE IF NOT EXISTS comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    video_id BIGINT NOT NULL,
    parent_id BIGINT,
    content TEXT NOT NULL,
    like_count BIGINT DEFAULT 0,
    status TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_video_id (video_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (video_id) REFERENCES video(id),
    FOREIGN KEY (parent_id) REFERENCES comment(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 7.6 创建点赞记录表
```sql
CREATE TABLE IF NOT EXISTS like_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    target_id BIGINT NOT NULL,
    target_type TINYINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE INDEX idx_user_target (user_id, target_id, target_type),
    INDEX idx_target (target_id, target_type),
    FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 7.7 创建收藏表
```sql
CREATE TABLE IF NOT EXISTS favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    video_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE INDEX idx_user_video (user_id, video_id),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (video_id) REFERENCES video(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 7.8 创建关注表
```sql
CREATE TABLE IF NOT EXISTS follow (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    follower_id BIGINT NOT NULL,
    followee_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE INDEX idx_follower_followee (follower_id, followee_id),
    INDEX idx_follower_id (follower_id),
    INDEX idx_followee_id (followee_id),
    FOREIGN KEY (follower_id) REFERENCES user(id),
    FOREIGN KEY (followee_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 7.9 创建观看历史表
```sql
CREATE TABLE IF NOT EXISTS watch_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    video_id BIGINT NOT NULL,
    watch_progress INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX idx_user_video (user_id, video_id),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (video_id) REFERENCES video(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 7.10 插入初始数据
```sql
-- 插入默认分类
INSERT INTO category (name, description, level, order_num) VALUES
('动画', '动画相关内容', 1, 1),
('音乐', '音乐相关内容', 1, 2),
('游戏', '游戏相关内容', 1, 3),
('生活', '生活相关内容', 1, 4),
('科技', '科技相关内容', 1, 5),
('娱乐', '娱乐相关内容', 1, 6);
```

## 8. 安全考虑

### 8.1 数据加密
- 密码使用BCrypt算法加密存储
- 敏感数据传输使用HTTPS

### 8.2 SQL注入防护
- 使用MyBatis Plus的参数化查询
- 避免直接拼接SQL语句

### 8.3 权限控制
- 基于角色的访问控制(RBAC)
- 敏感操作需要身份验证和授权

## 9. 性能优化建议

### 9.1 数据库优化
- 合理设计索引，避免过多索引
- 对大表进行分区管理
- 定期优化表结构和索引

### 9.2 缓存策略
- 热点数据缓存到Redis
- 视频播放量、点赞数等实时数据先缓存在Redis，定期持久化到MySQL
- 热门视频排行榜使用Redis ZSet实现

### 9.3 存储优化
- 视频文件存储在MinIO，数据库只存储URL
- 图片文件使用适当的压缩算法
- 考虑使用CDN加速静态资源访问

## 10. 总结
本数据库设计覆盖了Bilibili视频平台的核心功能，包括用户管理、视频管理、评论系统、点赞收藏、关注关系等。设计考虑了性能、扩展性和安全性，使用了MySQL作为主数据库，Redis作为缓存，MinIO作为对象存储，形成了完整的存储架构。