# 个人财务收支管理系统

一个完整的个人财务收支管理系统，包含数据库设计（MySQL）、Java后端实现和HTML前端界面。

## 📋 项目概述

本系统采用经典的三层架构设计：
- **前端**: HTML5 + CSS3 + JavaScript（原生）
- **后端**: Java Servlet
- **数据库**: MySQL 8.0+

## 🚀 快速开始

### 1. 数据库配置

首先执行数据库建表脚本：

```bash
mysql -u root -p < db/schema.sql
```

或者手动在MySQL中执行 `db/schema.sql` 文件中的所有SQL语句。

### 2. 修改数据库连接

编辑 `src/main/java/com/finance/util/DBUtil.java`，修改数据库连接信息：

```java
private static final String USERNAME = "root";  // 你的MySQL用户名
private static final String PASSWORD = "root";  // 你的MySQL密码
```

### 3. 添加MySQL驱动

下载 `mysql-connector-java-8.0.x.jar` 并放到 `webapp/WEB-INF/lib/` 目录下。

### 4. 编译和部署

#### 方式一：使用IDE（推荐）

1. 在IntelliJ IDEA或Eclipse中导入项目
2. 配置Tomcat服务器
3. 添加MySQL驱动到项目依赖
4. 运行项目

#### 方式二：手动部署到Tomcat

1. 编译Java代码到 `webapp/WEB-INF/classes/` 目录
2. 将整个 `webapp` 目录复制到Tomcat的 `webapps/` 目录
3. 重命名为 `finance-management`
4. 启动Tomcat

### 5. 访问系统

打开浏览器访问：`http://localhost:8080/finance-management/login.html`

**默认测试账号**：
- 用户名：`admin`
- 密码：`123456`

## 📁 项目结构

```
个人财务收支管理系统/
├── db/
│   └── schema.sql                    # 数据库建表脚本
├── src/main/java/com/finance/
│   ├── controller/                   # 控制器层（Servlet）
│   │   ├── UserController.java
│   │   ├── TransactionController.java
│   │   ├── CategoryController.java
│   │   ├── AccountController.java
│   │   └── ReportController.java
│   ├── service/                      # 业务逻辑层
│   │   ├── UserService.java
│   │   ├── TransactionService.java
│   │   ├── CategoryService.java
│   │   ├── AccountService.java
│   │   └── ReportService.java
│   ├── dao/                          # 数据访问层
│   │   ├── UserDAO.java
│   │   ├── TransactionDAO.java
│   │   ├── CategoryDAO.java
│   │   └── AccountDAO.java
│   ├── model/                        # 实体类
│   │   ├── User.java
│   │   ├── Account.java
│   │   ├── Category.java
│   │   └── Transaction.java
│   ├── util/                         # 工具类
│   │   ├── DBUtil.java
│   │   └── JSONUtil.java
│   └── filter/                       # 过滤器
│       └── CharacterEncodingFilter.java
├── webapp/
│   ├── WEB-INF/
│   │   ├── web.xml                   # Web配置文件
│   │   ├── classes/                  # 编译后的class文件
│   │   └── lib/                      # 第三方jar包
│   ├── css/                          # 样式文件
│   │   ├── common.css
│   │   └── index.css
│   ├── js/                           # JavaScript文件
│   │   ├── api.js                    # API调用封装
│   │   ├── common.js                 # 通用工具函数
│   │   └── index.js                  # 主页面逻辑
│   ├── index.html                    # 主页面（单页应用）
│   └── login.html                    # 登录页面
├── 系统架构设计方案.md                # 系统架构设计文档
├── 启动说明.md                       # 详细启动说明
└── README.md                         # 本文件
```

## ✨ 功能特性

### 1. 用户管理
- ✅ 用户注册和登录
- ✅ Session会话管理
- ✅ 密码加密存储（MD5）

### 2. 账户管理
- ✅ 多账户支持（现金、银行卡、支付宝、微信、信用卡）
- ✅ 账户余额自动计算
- ✅ 账户的增删改查

### 3. 分类管理
- ✅ 收支分类管理
- ✅ 自定义图标和颜色
- ✅ 系统默认分类

### 4. 收支记录
- ✅ 交易记录的增删改查
- ✅ 多条件筛选（日期、类型、分类、账户）
- ✅ 自动更新账户余额
- ✅ 交易记录列表展示

### 5. 统计报表
- ✅ 财务概览（总资产、收入、支出、余额）
- ✅ 分类统计
- ✅ 时间范围查询

## 🎨 界面预览

系统采用现代化的UI设计，包含：
- 响应式布局，支持移动端访问
- 美观的卡片式设计
- 直观的数据可视化
- 友好的用户交互体验

## 🔧 技术栈

- **后端**: Java Servlet、JDBC
- **数据库**: MySQL 8.0+
- **前端**: HTML5、CSS3、JavaScript（原生）
- **服务器**: Apache Tomcat

## 📝 API接口

### 用户相关
- `POST /api/user/login` - 用户登录
- `POST /api/user/register` - 用户注册
- `POST /api/user/logout` - 用户登出
- `GET /api/user/info` - 获取用户信息

### 交易记录
- `GET /api/transactions` - 获取交易记录列表
- `POST /api/transactions` - 添加交易记录
- `PUT /api/transactions/{id}` - 更新交易记录
- `DELETE /api/transactions/{id}` - 删除交易记录

### 分类管理
- `GET /api/categories` - 获取分类列表
- `POST /api/categories` - 添加分类
- `PUT /api/categories/{id}` - 更新分类
- `DELETE /api/categories/{id}` - 删除分类

### 账户管理
- `GET /api/accounts` - 获取账户列表
- `POST /api/accounts` - 添加账户
- `PUT /api/accounts/{id}` - 更新账户
- `DELETE /api/accounts/{id}` - 删除账户

### 报表统计
- `GET /api/reports/overview` - 获取财务概览
- `GET /api/reports/income` - 获取收入统计
- `GET /api/reports/expense` - 获取支出统计

## ⚠️ 注意事项

1. **数据库配置**: 确保MySQL服务已启动，并正确配置数据库连接信息
2. **字符编码**: 系统使用UTF-8编码，确保数据库和文件编码一致
3. **密码安全**: 当前版本使用MD5加密，生产环境建议使用BCrypt等更安全的加密方式
4. **MySQL驱动**: 确保已添加MySQL JDBC驱动jar包

## 🐛 常见问题

### 1. 数据库连接失败
- 检查MySQL服务是否启动
- 检查数据库连接配置（用户名、密码、数据库名）
- 检查MySQL驱动jar包是否正确添加

### 2. 页面无法访问
- 检查Tomcat是否正常启动
- 检查项目部署路径是否正确
- 检查web.xml配置是否正确

### 3. 中文乱码
- 确保数据库字符集为utf8mb4
- 确保所有文件使用UTF-8编码
- 检查web.xml中的字符编码过滤器配置

## 📄 许可证

本项目仅供学习和研究使用。

## 👨‍💻 开发说明

本项目是一个完整的个人财务管理系统实现，适合作为：
- Java Web开发学习项目
- 数据库设计实践项目
- 前后端分离开发示例

---

**祝使用愉快！** 💰

