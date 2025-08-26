# 教育平台后端API文档

## 📋 概述

这是一个基于Spring Boot 3.3.5的现代化教育平台后端API，提供完整的教育管理功能。

### 🔧 技术栈
- **框架**: Spring Boot 3.3.5
- **安全**: Spring Security + JWT
- **数据库**: MySQL 8.0 + MyBatis
- **缓存**: Redis 6.0
- **文件存储**: MinIO
- **实时通信**: WebSocket + STOMP

### 🌐 基础信息
- **Base URL**: `http://localhost:8081`
- **认证方式**: JWT Token (Bearer Token)
- **数据格式**: JSON

---

## 🔐 认证相关API

### 用户注册
```http
POST /register
Content-Type: application/json

{
  "username": "student1",
  "password": "123456",
  "confirmPassword": "123456",
  "code": "1234",
  "uuid": "验证码UUID"
}
```

### 获取验证码
```http
GET /captcha
```

### 刷新Token
```http
POST /refreshToken
Content-Type: application/json

{
  "refreshToken": "refresh_token_string"
}
```

---

## 👥 用户管理API (`/user`)

### 获取用户昵称
```http
POST /user/getNickName
Authorization: Bearer <token>
Content-Type: application/json

{
  "username": "student1"
}
```

### 更新用户资料
```http
POST /user/updateProfile
Authorization: Bearer <token>
Content-Type: application/json

{
  "nickname": "新昵称",
  "age": 20,
  "gender": "男",
  "phone": "13800138000",
  "email": "student@example.com"
}
```

### 获取用户资料
```http
POST /user/getProfile
Authorization: Bearer <token>
Content-Type: application/json

{
  "username": "student1"
}
```

---

## 📚 课程管理API (`/course`)

### 创建课程 (教师)
```http
POST /course/createCourse
Authorization: Bearer <token>
Content-Type: multipart/form-data

name: Java程序设计
description: 学习Java编程基础
startTime: 2024-01-15T08:00:00
endTime: 2024-06-15T18:00:00
files: [文件1, 文件2] (可选)
```

### 获取教师课程列表
```http
POST /course/myCourses
Authorization: Bearer <token>
Content-Type: application/json

{
  "teacherName": "teacher1"
}
```

### 获取所有课程 (学生)
```http
POST /course/allCourses
Authorization: Bearer <token>
```

### 学生选课
```http
POST /course/chooseCourse
Authorization: Bearer <token>
Content-Type: application/json

{
  "studentName": "student1",
  "courseName": "Java程序设计"
}
```

### 获取课程详情
```http
POST /course/detail
Authorization: Bearer <token>
Content-Type: application/json

{
  "courseId": 1
}
```

---

## 📝 作业管理API (`/work`)

### 创建作业 (教师)
```http
POST /work/create
Authorization: Bearer <token>
Content-Type: multipart/form-data

title: 第一次作业
description: 完成Java基础练习
courseId: 1
deadline: 2024-02-15T23:59:59
maxScore: 100
files: [附件1, 附件2] (可选)
```

### 更新作业 (教师)
```http
POST /work/update
Authorization: Bearer <token>
Content-Type: multipart/form-data

workId: 1
title: 更新后的作业标题
description: 更新后的作业描述
deadline: 2024-02-20T23:59:59
maxScore: 100
files: [新附件] (可选)
```

### 删除作业 (教师)
```http
POST /work/delete
Authorization: Bearer <token>
Content-Type: application/json

{
  "workId": 1
}
```

### 获取作业详情
```http
POST /work/detail
Authorization: Bearer <token>
Content-Type: application/json

{
  "workId": 1
}
```

### 获取教师作业列表
```http
POST /work/teacher/list
Authorization: Bearer <token>
```

### 获取学生作业列表
```http
POST /work/student/list
Authorization: Bearer <token>
```

### 发布作业 (教师)
```http
POST /work/publish
Authorization: Bearer <token>
Content-Type: application/json

{
  "workId": 1
}
```

### 结束作业 (教师)
```http
POST /work/end
Authorization: Bearer <token>
Content-Type: application/json

{
  "workId": 1
}
```

---

## 📋 作业提交API (`/submission`)

### 提交作业 (学生)
```http
POST /submission/submit
Authorization: Bearer <token>
Content-Type: multipart/form-data

workId: 1
content: 作业内容
files: [提交文件] (可选)
```

### 更新提交 (学生)
```http
POST /submission/update
Authorization: Bearer <token>
Content-Type: multipart/form-data

submissionId: 1
content: 更新后的作业内容
files: [新文件] (可选)
```

### 获取学生提交详情
```http
POST /submission/student/detail
Authorization: Bearer <token>
Content-Type: application/json

{
  "workId": 1
}
```

### 获取学生所有提交
```http
POST /submission/student/list
Authorization: Bearer <token>
```

### 获取作业的所有提交 (教师)
```http
POST /submission/work/list
Authorization: Bearer <token>
Content-Type: application/json

{
  "workId": 1
}
```

### 批改作业 (教师)
```http
POST /submission/grade
Authorization: Bearer <token>
Content-Type: application/json

{
  "submissionId": 1,
  "score": 95,
  "feedback": "完成得很好，逻辑清晰"
}
```

### 获取待批改作业 (教师)
```http
POST /submission/ungraded
Authorization: Bearer <token>
```

### 检查提交状态 (学生)
```http
POST /submission/status
Authorization: Bearer <token>
Content-Type: application/json

{
  "workId": 1
}
```

---

## 📊 成绩管理API (`/grade`)

### 获取学生成绩 (学生)
```http
POST /grade/student/list
Authorization: Bearer <token>
```

### 获取学生课程成绩 (学生)
```http
POST /grade/student/course
Authorization: Bearer <token>
Content-Type: application/json

{
  "courseId": 1
}
```

### 获取学生平均成绩 (学生)
```http
POST /grade/student/average
Authorization: Bearer <token>
```

### 获取课程成绩统计 (教师)
```http
POST /grade/course/statistics
Authorization: Bearer <token>
Content-Type: application/json

{
  "courseId": 1
}
```

### 获取作业成绩统计 (教师)
```http
POST /grade/work/statistics
Authorization: Bearer <token>
Content-Type: application/json

{
  "workId": 1
}
```

### 导出成绩单 (教师)
```http
POST /grade/export
Authorization: Bearer <token>
Content-Type: application/json

{
  "courseId": 1
}
```

### 获取成绩排名
```http
POST /grade/ranking
Authorization: Bearer <token>
Content-Type: application/json

{
  "courseId": 1
}
```

---

## 🔔 通知管理API (`/notification`)

### 获取用户通知列表
```http
POST /notification/list
Authorization: Bearer <token>
```

### 获取未读通知
```http
POST /notification/unread
Authorization: Bearer <token>
```

### 标记通知为已读
```http
POST /notification/read
Authorization: Bearer <token>
Content-Type: application/json

{
  "notificationId": 1
}
```

### 标记所有通知为已读
```http
POST /notification/readAll
Authorization: Bearer <token>
```

### 删除通知
```http
POST /notification/delete
Authorization: Bearer <token>
Content-Type: application/json

{
  "notificationId": 1
}
```

### 发送系统通知 (管理员)
```http
POST /notification/system/send
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "系统维护通知",
  "content": "系统将于今晚22:00进行维护"
}
```

### 发送课程通知 (教师)
```http
POST /notification/course/send
Authorization: Bearer <token>
Content-Type: application/json

{
  "courseId": 1,
  "title": "课程通知",
  "content": "明天的课程改为线上进行"
}
```

### 获取通知统计
```http
POST /notification/statistics
Authorization: Bearer <token>
```

---

## 💬 消息/聊天API (`WebSocket`)

### 连接WebSocket
```javascript
// 连接地址
ws://localhost:8081/ws

// 订阅频道
/topic/greetings  // 广播消息
/user/queue/chat  // 私人消息
```

### 发送消息
```javascript
// 发送到 /app/hello
{
  "message": "Hello World"
}

// 发送私聊消息到 /app/chat
{
  "toUsername": "user2",
  "message": "私聊内容",
  "fromUsername": "user1"
}
```

---

## 📁 文件管理API

### 上传头像
```http
POST /avatar/upload
Authorization: Bearer <token>
Content-Type: multipart/form-data

file: [头像文件]
```

### 获取头像
```http
GET /avatar/{username}
```

---

## 📋 响应格式

### 成功响应
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    // 具体数据
  }
}
```

### 错误响应
```json
{
  "code": 400,
  "msg": "错误信息",
  "data": null
}
```

### 常见状态码
- `200`: 成功
- `400`: 请求参数错误
- `401`: 未认证或Token无效
- `403`: 权限不足
- `404`: 资源不存在
- `500`: 服务器内部错误

---

## 🔒 权限控制

### 角色权限
- **Student**: 学生角色
  - 查看课程、选课
  - 提交作业、查看成绩
  - 接收通知、聊天

- **Teacher**: 教师角色
  - 创建课程、管理作业
  - 批改作业、管理成绩
  - 发送通知

- **Admin**: 管理员角色
  - 系统管理
  - 发送系统通知

### 安全注解
```java
@PreAuthorize("hasRole('Student')")  // 学生权限
@PreAuthorize("hasRole('Teacher')")  // 教师权限
@PreAuthorize("hasRole('Admin')")    // 管理员权限
```

---

## 🛠️ 错误处理

### 常见错误及解决方案

1. **JWT Token过期**
   - 错误: `401 Unauthorized`
   - 解决: 使用refresh token刷新

2. **权限不足**
   - 错误: `403 Forbidden`
   - 解决: 检查用户角色权限

3. **文件上传失败**
   - 错误: `500 Internal Server Error`
   - 解决: 检查文件大小和格式

4. **数据库连接失败**
   - 错误: `500 Internal Server Error`
   - 解决: 检查数据库配置和连接

---

## 📝 使用示例

### 完整的作业提交流程

1. **学生登录获取Token**
2. **获取课程作业列表**
3. **查看作业详情**
4. **提交作业**
5. **检查提交状态**
6. **查看批改结果**

### JavaScript示例代码

```javascript
// 1. 登录获取Token (通过Spring Security)
const loginResponse = await fetch('/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    username: 'student1',
    password: '123456'
  })
});

const { token } = await loginResponse.json();

// 2. 获取作业列表
const worksResponse = await fetch('/work/student/list', {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
});

const { data: works } = await worksResponse.json();

// 3. 提交作业
const formData = new FormData();
formData.append('workId', '1');
formData.append('content', '我的作业内容');
formData.append('files', fileInput.files[0]);

const submitResponse = await fetch('/submission/submit', {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${token}`
  },
  body: formData
});

const result = await submitResponse.json();
console.log('提交结果:', result);
```

---

## 🔧 开发环境设置

### 数据库初始化
```sql
-- 运行初始化脚本
source src/main/resources/sql/init.sql
```

### 配置文件
```yaml
# application.yml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/platform_study
    username: spsever
    password: spsever123
  
  data:
    redis:
      host: 127.0.0.1
      port: 6379
```

### 启动服务
```bash
# 使用Maven启动
./mvnw spring-boot:run

# 或者使用IDE直接运行SpSeverApplication.java
```

---

## 📞 技术支持

如有问题，请检查：
1. 数据库连接是否正常
2. Redis服务是否启动
3. JWT配置是否正确
4. 权限注解是否正确配置

**祝您使用愉快！** 🚀
