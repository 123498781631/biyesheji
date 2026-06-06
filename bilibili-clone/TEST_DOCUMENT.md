# Bilibili Clone API测试文档

## 1. 测试环境准备

### 1.1 系统要求
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0
- Redis 7.0
- RocketMQ 4.9.4
- MinIO

### 1.2 服务启动

1. **启动本地MySQL**
   - 确保MySQL服务已启动
   - 执行`init-db.sql`脚本初始化数据库

2. **启动Redis、MinIO和RocketMQ**
   ```bash
   docker-compose up -d
   ```

3. **启动应用程序**
   ```bash
   mvn spring-boot:run
   ```

4. **访问Swagger UI**
   - 地址：http://localhost:8081/swagger-ui/index.html
   - 不需要认证即可访问

## 2. Swagger UI使用说明

### 2.1 界面介绍
- **顶部导航栏**：包含Swagger UI版本信息和API文档标题
- **左侧API列表**：按功能模块分类的API端点
- **中间文档区**：当前选中API的详细信息
- **底部操作区**：包含"Try it out"和"Execute"按钮

### 2.2 测试流程
1. 在左侧API列表中选择要测试的API
2. 点击"Try it out"按钮
3. 填写请求参数
4. 点击"Execute"按钮发送请求
5. 查看响应结果

## 3. API测试步骤

### 3.1 用户管理API测试

#### 3.1.1 用户注册
- **API地址**：`POST /api/user/register`
- **请求方法**：POST
- **测试数据**：
  ```json
  {
    "username": "testuser",
    "password": "123456",
    "email": "test@example.com",
    "nickname": "测试用户"
  }
  ```
- **预期结果**：
  - 状态码：200 OK
  - 响应内容：`"注册成功"`

#### 3.1.2 用户登录
- **API地址**：`POST /api/user/login`
- **请求方法**：POST
- **测试数据**：
  - username: testuser
  - password: 123456
- **预期结果**：
  - 状态码：200 OK
  - 响应内容：返回用户信息对象

#### 3.1.3 获取用户信息
- **API地址**：`GET /api/user/{id}`
- **请求方法**：GET
- **测试数据**：
  - id: 1
- **预期结果**：
  - 状态码：200 OK
  - 响应内容：返回用户信息对象

### 3.2 视频管理API测试

#### 3.2.1 上传视频
- **API地址**：`POST /api/video/upload`
- **请求方法**：POST
- **测试数据**：
  ```json
  {
    "userId": 1,
    "title": "测试视频",
    "description": "这是一个测试视频",
    "coverUrl": "http://example.com/cover.jpg",
    "videoUrl": "http://example.com/video.mp4",
    "categoryId": 1,
    "tags": "测试,视频",
    "duration": 60
  }
  ```
- **预期结果**：
  - 状态码：200 OK
  - 响应内容：`"视频上传成功，正在审核中"`

#### 3.2.2 获取推荐视频
- **API地址**：`GET /api/video/recommend`
- **请求方法**：GET
- **测试数据**：
  - page: 1
  - size: 10
- **预期结果**：
  - 状态码：200 OK
  - 响应内容：返回视频列表（可能为空数组）

#### 3.2.3 获取视频详情
- **API地址**：`GET /api/video/{id}`
- **请求方法**：GET
- **测试数据**：
  - id: 1
- **预期结果**：
  - 状态码：200 OK
  - 响应内容：返回视频详情对象

### 3.3 视频推荐API测试

#### 3.3.1 获取热门视频推荐
- **API地址**：`GET /api/recommendation/hot`
- **请求方法**：GET
- **测试数据**：
  - page: 1
  - size: 10
- **预期结果**：
  - 状态码：200 OK
  - 响应内容：返回视频ID列表（可能为空数组）

#### 3.3.2 获取最新视频推荐
- **API地址**：`GET /api/recommendation/latest`
- **请求方法**：GET
- **测试数据**：
  - page: 1
  - size: 10
- **预期结果**：
  - 状态码：200 OK
  - 响应内容：返回视频ID列表（可能为空数组）

#### 3.3.3 获取个性化视频推荐
- **API地址**：`GET /api/recommendation/personalized`
- **请求方法**：GET
- **测试数据**：
  - userId: 1
  - page: 1
  - size: 10
- **预期结果**：
  - 状态码：200 OK
  - 响应内容：返回视频ID列表（可能为空数组）

## 4. 测试数据准备

### 4.1 初始化数据
- 执行`init-db.sql`脚本会自动创建表结构和初始数据
- 初始数据包括：
  - 10个默认分类
  - 3个测试用户

### 4.2 测试用户信息
| 用户名 | 密码    | 邮箱                | 角色  |
|--------|---------|---------------------|-------|
| test1  | 123456  | test1@example.com   | 用户  |
| test2  | 123456  | test2@example.com   | 用户  |
| admin  | admin123| admin@example.com   | 管理员|

## 5. 测试结果验证

### 5.1 状态码验证
- **200 OK**：请求成功
- **400 Bad Request**：请求参数错误
- **401 Unauthorized**：未认证或认证失败
- **404 Not Found**：资源不存在
- **500 Internal Server Error**：服务器内部错误

### 5.2 响应内容验证
- 检查响应数据格式是否符合预期
- 检查响应数据内容是否正确
- 检查业务逻辑是否符合预期

### 5.3 数据库验证
- 检查数据库中是否有新增数据
- 检查数据字段值是否正确
- 检查关联表数据是否正确

## 6. 常见问题和解决方案

### 6.1 数据库连接失败
- **问题**：应用程序无法连接到MySQL数据库
- **解决方案**：
  - 检查MySQL服务是否已启动
  - 检查数据库配置是否正确（用户名、密码、端口）
  - 检查`init-db.sql`脚本是否已执行

### 6.2 Redis连接失败
- **问题**：应用程序无法连接到Redis
- **解决方案**：
  - 检查Redis服务是否已启动
  - 检查Redis配置是否正确
  - 检查Docker容器是否正常运行

### 6.3 RocketMQ连接失败
- **问题**：应用程序无法连接到RocketMQ
- **解决方案**：
  - 检查RocketMQ服务是否已启动
  - 检查RocketMQ配置是否正确
  - 检查Docker容器是否正常运行

### 6.4 Swagger UI访问失败
- **问题**：无法访问Swagger UI界面
- **解决方案**：
  - 检查应用程序是否已启动
  - 检查应用程序端口是否正确（默认8081）
  - 检查Spring Security配置是否允许访问Swagger端点

### 6.5 API返回401 Unauthorized
- **问题**：API请求返回401未授权
- **解决方案**：
  - 检查是否需要认证
  - 检查认证信息是否正确
  - 检查JWT令牌是否有效

## 7. 测试报告模板

### 7.1 单个API测试报告
| API名称 | 请求方法 | 请求地址 | 测试数据 | 预期结果 | 实际结果 | 测试状态 |
|---------|----------|----------|----------|----------|----------|----------|
| 用户注册 | POST     | /api/user/register | {"username": "testuser", "password": "123456", "email": "test@example.com"} | 200 OK, "注册成功" | 200 OK, "注册成功" | ✅ 通过 |

### 7.2 测试总结报告
| 模块名称 | 测试用例数 | 通过数 | 失败数 | 通过率 |
|----------|------------|--------|--------|--------|
| 用户管理 | 4          | 4      | 0      | 100%   |
| 视频管理 | 6          | 5      | 1      | 83.3%  |
| 视频推荐 | 4          | 4      | 0      | 100%   |
| 评论系统 | 3          | 3      | 0      | 100%   |
| 社交系统 | 3          | 3      | 0      | 100%   |
| **总计** | **20**     | **19** | **1**  | **95%**| 

## 8. 最佳实践

### 8.1 测试顺序
1. 先测试基础功能（用户注册、登录）
2. 再测试核心功能（视频上传、推荐）
3. 最后测试高级功能（弹幕、消息通知）

### 8.2 测试数据管理
- 使用独立的测试数据库
- 测试前清空测试数据
- 测试后恢复测试数据
- 使用随机生成的测试数据

### 8.3 测试覆盖
- 测试正常流程
- 测试异常情况
- 测试边界条件
- 测试性能和并发

### 8.4 测试工具
- Swagger UI：手动测试和API文档
- JUnit：单元测试
- Postman：自动化测试
- JMeter：性能测试

## 9. 后续优化建议

1. **完善测试用例**：增加更多的测试场景和边界条件
2. **自动化测试**：使用Postman或JUnit实现自动化测试
3. **性能测试**：测试高并发情况下的系统性能
4. **安全测试**：测试API的安全性和漏洞
5. **集成测试**：测试各个模块之间的集成情况

## 10. 附录

### 10.1 API文档地址
- Swagger UI：http://localhost:8081/swagger-ui/index.html
- OpenAPI文档：http://localhost:8081/v3/api-docs

### 10.2 数据库表结构
- 详见`schema.sql`文件

### 10.3 项目结构
```
├── src/
│   ├── main/
│   │   ├── java/com/bilibili/      # 源代码
│   │   └── resources/              # 配置文件
│   └── test/                       # 测试代码
├── docker-compose.yml             # Docker配置
├── init-db.sql                    # 数据库初始化脚本
├── pom.xml                        # Maven配置
└── README.md                      # 项目说明
```

### 10.4 联系方式
- 项目团队：Bilibili Clone Team
- 邮箱：admin@example.com
- 文档更新日期：2025-5-10z
