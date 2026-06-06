# Bilibili视频平台流程设计文档

## 1. 系统架构设计

### 1.1 总体架构图

```mermaid
graph TD
    A[用户浏览器] -->|HTTP/HTTPS| B[前端应用 Vue 3]
    B -->|API请求| C[后端服务 Spring Boot]
    C -->|数据库操作| D[MySQL]
    C -->|缓存操作| E[Redis]
    C -->|对象存储| F[MinIO]
    C -->|消息队列| G[RocketMQ]
    G -->|视频处理| H[视频转码服务]
    H -->|存储结果| F
```

### 1.2 核心模块划分

| 模块 | 功能描述 | 技术栈 |
|------|----------|--------|
| 前端应用 | 用户交互界面 | Vue 3 + Vue Router + Axios |
| 后端服务 | 业务逻辑处理 | Spring Boot 2.7.18 + MyBatis Plus |
| 数据库 | 持久化存储 | MySQL 8.0 |
| 缓存 | 热点数据存储 | Redis |
| 对象存储 | 视频、图片存储 | MinIO |
| 消息队列 | 异步任务处理 | RocketMQ |
| 视频转码 | 视频格式转换 | FFmpeg |

## 2. 核心业务流程图

### 2.1 用户注册流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant M as MySQL
    participant R as Redis
    
    U->>F: 填写注册信息
    F->>B: POST /api/user/register (用户名,密码,邮箱)
    B->>B: 验证参数合法性
    B->>M: 检查用户名/邮箱是否已存在
    alt 用户名或邮箱已存在
        B->>F: 返回错误信息
    else 用户名和邮箱可用
        B->>B: 密码加密
        B->>M: 插入用户信息
        B->>F: 返回注册成功
    end
```

### 2.2 用户登录流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant M as MySQL
    participant R as Redis
    
    U->>F: 输入用户名/密码
    F->>B: POST /api/user/login (用户名,密码)
    B->>M: 查询用户信息
    alt 用户不存在或密码错误
        B->>F: 返回登录失败
    else 登录成功
        B->>B: 生成JWT Token
        B->>R: 存储用户会话信息
        B->>F: 返回JWT Token和用户信息
        F->>F: 保存Token到本地存储
    end
```

### 2.3 视频上传流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant M as MinIO
    participant Q as RocketMQ
    participant H as 视频转码服务
    
    U->>F: 选择视频文件并填写信息
    F->>B: GET /api/video/upload-token
    B->>M: 获取临时上传凭证
    B->>F: 返回上传凭证和URL
    F->>M: 直接上传视频文件
    F->>B: POST /api/video/info (视频信息,MinIO地址)
    B->>M: 保存视频信息到MySQL
    B->>Q: 发送视频转码消息
    Q->>H: 消费转码消息
    H->>M: 读取原视频文件
    H->>H: 视频转码处理
    H->>M: 保存转码后的视频
    H->>B: 更新视频状态
    B->>M: 更新视频信息
```

### 2.4 视频播放流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant M as MySQL
    participant R as Redis
    participant O as MinIO
    
    U->>F: 点击视频播放
    F->>B: GET /api/video/{id}
    B->>M: 查询视频基本信息
    B->>R: 播放量+1（异步）
    B->>F: 返回视频信息
    F->>O: 直接请求视频文件
    O->>F: 返回视频流
    F->>F: 播放视频
```

### 2.5 视频评论流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant M as MySQL
    
    U->>F: 输入评论内容
    F->>B: POST /api/comment (视频ID,内容)
    B->>B: 验证用户权限
    B->>M: 保存评论信息
    B->>M: 更新视频评论数
    B->>F: 返回评论成功
    F->>F: 刷新评论列表
```

### 2.6 视频点赞流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant M as MySQL
    participant R as Redis
    
    U->>F: 点击点赞按钮
    F->>B: POST /api/like (目标ID,目标类型)
    B->>B: 验证用户权限
    B->>M: 查询是否已点赞
    alt 已点赞
        B->>M: 删除点赞记录
        B->>M: 视频点赞数-1
        B->>R: 更新缓存点赞数
        B->>F: 返回取消点赞成功
    else 未点赞
        B->>M: 新增点赞记录
        B->>M: 视频点赞数+1
        B->>R: 更新缓存点赞数
        B->>F: 返回点赞成功
    end
```

## 3. 系统管理流程

### 3.1 视频审核流程

```mermaid
sequenceDiagram
    participant A as 审核员
    participant F as 管理后台
    participant B as 后端服务
    participant M as MySQL
    
    B->>F: 推送待审核视频列表
    A->>F: 查看待审核视频
    F->>B: GET /api/video/{id}/detail
    B->>M: 查询视频详细信息
    B->>F: 返回视频信息
    A->>F: 审核操作（通过/拒绝）
    F->>B: PUT /api/video/{id}/status (状态,审核意见)
    B->>M: 更新视频状态
    B->>F: 返回审核结果
```

### 3.2 用户管理流程

```mermaid
sequenceDiagram
    participant A as 管理员
    participant F as 管理后台
    participant B as 后端服务
    participant M as MySQL
    
    A->>F: 查询用户列表
    F->>B: GET /api/admin/users (分页参数)
    B->>M: 查询用户数据
    B->>F: 返回用户列表
    A->>F: 选择用户进行操作
    alt 禁用用户
        F->>B: PUT /api/admin/user/{id}/disable
        B->>M: 更新用户状态
    else 修改角色
        F->>B: PUT /api/admin/user/{id}/role (角色ID)
        B->>M: 更新用户角色
    else 删除用户
        F->>B: DELETE /api/admin/user/{id}
        B->>M: 删除用户记录
    end
    B->>F: 返回操作结果
```

## 4. 数据流程设计

### 4.1 视频数据流程

```mermaid
graph LR
    A[用户上传视频] -->|1. 临时存储| B[MinIO原视频桶]
    B -->|2. 记录信息| C[MySQL视频表]
    C -->|3. 触发转码| D[RocketMQ]
    D -->|4. 转码处理| E[视频转码服务]
    E -->|5. 存储转码结果| F[MinIO转码视频桶]
    F -->|6. 更新状态| C
    C -->|7. 视频播放| G[用户浏览器]
```

### 4.2 用户数据流程

```mermaid
graph LR
    A[用户注册] -->|1. 验证信息| B[后端服务]
    B -->|2. 存储用户| C[MySQL用户表]
    C -->|3. 生成Token| D[JWT Token]
    D -->|4. 保存会话| E[Redis]
    E -->|5. 验证身份| F[后续请求]
    F -->|6. 更新信息| C
```

## 5. 性能优化流程

### 5.1 视频播放优化流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant C as CDN
    participant B as 后端
    participant M as MySQL
    participant R as Redis
    participant O as MinIO
    
    U->>F: 访问视频播放页
    F->>B: GET /api/video/{id}
    B->>R: 查询视频缓存
    alt 缓存命中
        B->>F: 返回缓存视频信息
    else 缓存未命中
        B->>M: 查询视频信息
        B->>R: 缓存视频信息
        B->>F: 返回视频信息
    end
    F->>C: 请求视频资源
    alt CDN命中
        C->>F: 返回视频流
    else CDN未命中
        C->>O: 回源请求视频
        O->>C: 返回视频流
        C->>F: 返回视频流
        C->>C: 缓存视频
    end
    F->>F: 播放视频
```

### 5.2 热点数据缓存流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant R as Redis
    participant M as MySQL
    
    U->>F: 请求热门视频列表
    F->>B: GET /api/video/hot
    B->>R: 查询热门视频缓存
    alt 缓存命中
        B->>F: 返回缓存的热门视频列表
    else 缓存未命中
        B->>M: 查询热门视频
        B->>R: 缓存热门视频（1小时）
        B->>F: 返回热门视频列表
    end
```

## 6. 安全流程设计

### 6.1 身份验证流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant R as Redis
    
    U->>F: 发起API请求
    F->>F: 从本地存储获取Token
    F->>B: 请求头携带Token
    B->>B: 验证Token有效性
    alt Token无效
        B->>F: 返回401未授权
        F->>U: 提示重新登录
    else Token有效
        B->>R: 验证用户会话
        alt 会话不存在
            B->>F: 返回401未授权
            F->>U: 提示重新登录
        else 会话有效
            B->>B: 处理业务逻辑
            B->>F: 返回业务结果
        end
    end
```

### 6.2 SQL注入防护流程

```mermaid
sequenceDiagram
    participant F as 前端
    participant B as 后端
    participant M as MySQL
    
    F->>B: 发送包含参数的请求
    B->>B: 参数验证和清洗
    B->>B: 使用MyBatis Plus参数化查询
    B->>M: 执行参数化SQL
    M->>M: 解析参数化SQL
    M->>M: 执行查询并返回结果
    M->>B: 返回查询结果
    B->>F: 返回业务结果
```

## 7. 错误处理流程

### 7.1 全局错误处理流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant L as 日志系统
    
    U->>F: 触发错误操作
    F->>B: API请求
    B->>B: 业务逻辑执行出错
    B->>L: 记录错误日志
    B->>B: 封装错误信息
    B->>F: 返回错误响应
    F->>F: 解析错误信息
    F->>U: 友好提示错误
```

### 7.2 视频上传错误处理流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant M as MinIO
    participant L as 日志系统
    
    U->>F: 上传视频
    F->>M: 视频文件上传
    alt 上传失败
        M->>F: 返回错误
        F->>U: 提示上传失败
    else 上传成功
        F->>B: 保存视频信息
        alt 保存失败
            B->>L: 记录错误日志
            B->>F: 返回错误
            F->>U: 提示保存失败
        else 保存成功
            B->>F: 返回成功
            F->>U: 提示上传成功
        end
    end
```

## 8. 系统监控流程

### 8.1 日志监控流程

```mermaid
sequenceDiagram
    participant B as 后端服务
    participant L as 日志系统
    participant A as 监控平台
    
    B->>L: 输出业务日志
    B->>L: 输出错误日志
    B->>L: 输出性能指标
    L->>L: 日志收集和聚合
    A->>L: 定时查询日志
    L->>A: 返回日志数据
    A->>A: 日志分析和可视化
    A->>A: 异常检测和告警
```

### 8.2 性能监控流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant B as 后端服务
    participant M as MySQL
    participant R as Redis
    participant A as 监控平台
    
    U->>B: 发送请求
    B->>A: 上报请求开始时间
    B->>M: 数据库操作
    M->>A: 上报数据库性能指标
    B->>R: 缓存操作
    R->>A: 上报缓存性能指标
    B->>U: 返回响应
    B->>A: 上报请求结束时间和响应时间
    A->>A: 计算性能指标
    A->>A: 生成性能报表
    A->>A: 性能异常告警
```

