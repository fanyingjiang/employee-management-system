-- =====================================================================
-- 员工信息管理系统 建库建表与初始数据脚本
-- 在 MySQL 客户端执行：mysql -u root -p < emp_manage.sql
-- 或 IDEA 中：Database 面板右键 -> Run
-- =====================================================================

CREATE DATABASE IF NOT EXISTS emp_manage DEFAULT CHARACTER SET utf8mb4;
USE emp_manage;

DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS employee;
DROP TABLE IF EXISTS dept;

-- 部门表
CREATE TABLE dept (
    id   INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门';

-- 登录用户表（注册 / 登录）
CREATE TABLE `user` (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    username   VARCHAR(30)  NOT NULL UNIQUE,
    password   CHAR(64)     NOT NULL COMMENT 'SHA-256(明文 + salt) 十六进制',
    salt       VARCHAR(16)  NOT NULL,
    role       VARCHAR(10)  NOT NULL DEFAULT 'employee' COMMENT 'admin/employee',
    emp_no     VARCHAR(20)  DEFAULT NULL COMMENT '普通用户绑定的工号',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录用户';

-- 员工表
CREATE TABLE employee (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    emp_no      VARCHAR(20)   NOT NULL UNIQUE COMMENT '工号',
    name        VARCHAR(30)   NOT NULL,
    gender      CHAR(1)       NOT NULL COMMENT 'M/F',
    phone       VARCHAR(20),
    dept_id     INT,
    emp_type    VARCHAR(10)   NOT NULL COMMENT 'fulltime/parttime',
    base_salary DECIMAL(10,2) DEFAULT 0 COMMENT '全职月薪',
    hourly_rate DECIMAL(8,2)  DEFAULT 0 COMMENT '兼职时薪',
    work_hours  INT           DEFAULT 0 COMMENT '兼职当月工时',
    hire_date   DATE NOT NULL,
    status      VARCHAR(10) NOT NULL DEFAULT 'probation' COMMENT 'probation/regular',
    CONSTRAINT fk_emp_dept FOREIGN KEY (dept_id) REFERENCES dept(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工';

-- ==================== 初始数据 ====================
-- 部门
INSERT INTO dept(name) VALUES ('技术部'),('人事部'),('市场部');

-- 用户：密码都是 admin123，盐值固定便于演示
--   管理员 admin   salt=a1b2c3d4e5f60718  hash=8f307c5c353d9700f188569b48e7fce32ae3dea11f45397ebae7de85503ec264
--   普通用户 zhangwei 盐值 0011223344556677，密码 123456  hash=ae4990b510840d6e55079b70330f5ca57e017bfd624a848c4c9f32f11cfbac19
INSERT INTO `user`(username,password,salt,role,emp_no) VALUES
('admin',    '8f307c5c353d9700f188569b48e7fce32ae3dea11f45397ebae7de85503ec264', 'a1b2c3d4e5f60718', 'admin',    NULL),
('zhangwei', 'ae4990b510840d6e55079b70330f5ca57e017bfd624a848c4c9f32f11cfbac19', '0011223344556677', 'employee', 'E001');

-- 员工（hire_date 用相对天数，保证不管哪天执行都能复现"试用期/已转正"两类）
INSERT INTO employee(emp_no,name,gender,phone,dept_id,emp_type,base_salary,hourly_rate,work_hours,hire_date,status) VALUES
('E001','张伟','M','13800000001',1,'fulltime', 12000.00,0,0,   DATE_SUB(CURDATE(), INTERVAL 600 DAY), 'regular'),
('E002','李娜','F','13800000002',2,'fulltime',  8000.00,0,0,   DATE_SUB(CURDATE(), INTERVAL  60 DAY), 'probation'),
('E003','王强','M','13800000003',3,'parttime',      0.00,50,80, DATE_SUB(CURDATE(), INTERVAL  45 DAY), 'probation'),
('E004','赵敏','F','13800000004',1,'fulltime', 15000.00,0,0,   DATE_SUB(CURDATE(), INTERVAL 900 DAY), 'regular'),
('E005','刘洋','M','13800000005',1,'parttime',      0.00,60,60, DATE_SUB(CURDATE(), INTERVAL  30 DAY), 'probation');
