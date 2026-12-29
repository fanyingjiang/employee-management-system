# 员工信息管理系统

一个基于 **Servlet + JSP + JDBC** 的员工信息管理系统，采用 B/S 架构，后端使用 MySQL。
项目不依赖任何 Web 框架，完整实现了从请求处理、业务逻辑、数据访问到页面渲染的分层结构，适合作为 Java Web 学习与二次开发的参考实现。

![Java](https://img.shields.io/badge/Java-8+-blue)
![Servlet](https://img.shields.io/badge/Servlet-4.0-orange)
![Tomcat](https://img.shields.io/badge/Tomcat-9.x-yellow)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1)
![License](https://img.shields.io/badge/License-MIT-green)

## 功能特性

- **账号体系**：登录、注册；密码使用随机盐 + SHA-256 存储，数据库中不保存明文。
- **员工管理**：列表展示、按工号/姓名搜索、新增、编辑、删除。
- **部门管理**：部门下拉选择，员工列表通过联表查询展示部门名称。
- **工资统计**：总人数、全职/兼职人数、试用期/已转正人数、总工资、人均工资、部门人数分布与工资明细。
- **自动转正**：后台守护线程每 30 秒检查一次，入职满 90 天的试用期员工自动转为已转正。
- **可靠性设计**：删除操作使用事务保证一致性；缓存与数据库采用"先写库、再更新缓存"的策略；应用关闭时序列化备份，数据库不可用时以只读模式浏览备份数据。

## 技术栈

| 分类 | 选型 |
| --- | --- |
| 语言 | Java 8 |
| Web 容器 | Apache Tomcat 9（`javax.servlet` 命名空间） |
| 视图 | JSP、JSTL、EL、原生 HTML/CSS/JS |
| 数据访问 | JDBC（PreparedStatement） |
| 数据库 | MySQL 8.0，字符集 utf8mb4 |
| 驱动 | mysql-connector-j 8.0.33 |
| 构建/IDE | IntelliJ IDEA（Web exploded 部署） |

## 系统架构

![系统架构](docs/architecture.png)

请求处理链路：

```
浏览器 → EncodingFilter → LoginFilter → Servlet → Service（内存缓存 + 锁） → DAO → MySQL
                                          ↓ forward
                                   /WEB-INF/jsp/*.jsp → HTML
```

分层职责：

| 层 | 主要类 | 职责 |
| --- | --- | --- |
| 视图层 | `web/WEB-INF/jsp/*.jsp` | 渲染页面、回显表单、展示提示 |
| 控制层 | `BaseServlet` 及 9 个 Servlet | 接收参数、调用业务、选择跳转 |
| 业务层 | `EmployeeService`、`UserService` | 业务规则、缓存一致性、统计、并发控制 |
| 数据层 | `EmployeeDao`、`UserDao`、`DeptDao` | SQL 执行、结果集映射、异常包装 |
| 实体层 | `Person`/`Employee`/子类、`User`、`Department` | 数据载体、继承与多态 |

## 快速开始

### 1. 环境要求

- JDK 8 及以上
- Apache Tomcat 9.x（Tomcat 10+ 使用 `jakarta.*`，与当前代码不兼容）
- MySQL 8.0

### 2. 初始化数据库

```bash
mysql -u root -p < sql/emp_manage.sql
```

脚本会创建 `emp_manage` 数据库、`dept` / `user` / `employee` 三张表，并写入初始数据（3 个部门、2 个账号、5 名员工）。

### 3. 配置数据库连接

```bash
cp src/db.properties.example src/db.properties
```

编辑 `src/db.properties`，把 `jdbc.password` 改成你本机的 MySQL 密码。该文件已被 `.gitignore` 忽略，不会被提交。

### 4. 运行

**方式一：IntelliJ IDEA**

1. 打开项目，将 `lib/` 下的 jar 加入模块依赖；
2. 配置 Tomcat 9 运行环境，部署工件选择 `Web exploded`，上下文路径设为 `/ems`；
3. 启动 Tomcat。

**方式二：手动编译部署**

```bash
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
cp src/db.properties out/
# 将 out/ 与 web/ 一起部署到 Tomcat 的 webapps/ems 下
```

### 5. 访问

浏览器打开 <http://localhost:8080/ems/>。

| 账号 | 密码 | 角色 | 权限 |
| --- | --- | --- | --- |
| `admin` | `admin123` | 管理员 | 员工管理、工资统计 |
| `zhangwei` | `123456` | 普通员工 | 仅查看本人信息 |

> 首次使用建议先执行一遍注册流程，确认数据库连接正常。

## 目录结构

```
employee-management-system/
├── src/
│   ├── db.properties.example        # 数据库连接模板
│   └── com/ems/
│       ├── entity/                  # 实体与继承体系
│       ├── dao/                     # 数据访问层
│       ├── service/                 # 业务层（缓存 + 锁）
│       ├── servlet/                 # 控制器
│       ├── filter/                  # 编码、登录与权限过滤
│       ├── listener/                # 启动装配与关闭备份
│       ├── thread/                  # 试用期转正线程
│       ├── util/                    # DBUtil、PasswordUtil
│       └── exception/               # 业务异常体系
├── web/
│   ├── index.jsp
│   ├── static/css/style.css
│   └── WEB-INF/
│       ├── web.xml
│       ├── jsp/                     # 登录、列表、表单、统计等页面
│       └── lib/                     # JSTL 与 MySQL 驱动
├── lib/                             # 编译期 Servlet API
├── sql/emp_manage.sql               # 建库建表与初始数据
├── docs/architecture.png
├── LICENSE
└── README.md
```

## 设计说明

### 内存缓存与一致性

`EmployeeService` 在启动时把员工数据读入内存，使用两个结构共同维护：

- `ArrayList<Employee>`：保持顺序，支持按下标替换，便于表格展示；
- `HashMap<String, Employee>`：以工号为键，支持 O(1) 查找与判重。

两者存放的是同一批对象引用。所有写操作遵循"先写数据库，成功后再更新缓存"的顺序；新增与修改在写库后会重新查询一次，确保缓存中的部门名称等联表字段与数据库一致。

### 并发控制

Web 请求线程与后台转正线程共享缓存，所有读写缓存的方法都在同一把锁对象上同步。列表查询返回缓存的浅拷贝，避免遍历期间被其他线程修改。

### 异常处理

DAO 将 `SQLException` 包装为 `BusinessException` 并保留原始异常，Service 只抛出业务语义异常（工号重复、员工不存在、工资非法等），Servlet 统一捕获后交由页面提示，堆栈信息只写入日志。

### 数据备份

应用关闭时通过对象序列化把员工缓存写入 `data/employees.dat`；启动时若数据库不可用，则从该文件恢复数据并进入只读模式，页面顶部会显示相应提示。

## 常见问题

| 问题 | 处理方式 |
| --- | --- |
| 启动报 `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | 将 `web/WEB-INF/lib` 与 `lib` 下的 jar 加入项目依赖 |
| 启动报 `classpath 下找不到 db.properties` | 复制 `db.properties.example` 为 `db.properties`，确认已编译到 `WEB-INF/classes` |
| 页面 404 或样式丢失 | 检查部署上下文是否为 `/ems`，静态资源路径是否随上下文变化 |
| 中文参数乱码 | 确认 `EncodingFilter` 已生效；GET 请求需要 Tomcat 的 `URIEncoding="UTF-8"` |
| Tomcat 10 启动失败 | 项目基于 `javax.servlet`，请使用 Tomcat 9 |

## 许可证

本项目基于 [MIT License](LICENSE) 开源。
