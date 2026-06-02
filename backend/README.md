# 后端启动说明

## 环境要求

- JDK 17+
- Maven 3.9+
- MySQL 8+

## 数据库配置

默认配置文件：

```text
src/main/resources/application.yml
```

默认连接信息：

```yaml
database: hospital_registration
username: root
password: root
```

如果本机 MySQL 密码不是 `root`，请修改 `application.yml` 中的 `spring.datasource.password`。

## 初始化数据库

在 Windows `cmd` 中执行，建议先切换 UTF-8：

```cmd
chcp 65001
```

创建数据库：

```cmd
mysql --default-character-set=utf8mb4 -u root -p
```

进入 MySQL 后执行：

```sql
CREATE DATABASE IF NOT EXISTS hospital_registration
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
exit;
```

在仓库根目录导入表结构和初始数据：

```cmd
mysql --default-character-set=utf8mb4 -u root -p hospital_registration < backend\db\schema.sql
mysql --default-character-set=utf8mb4 -u root -p hospital_registration < backend\db\data.sql
```

初始账号：

```text
患者账号：patient@example.com / 123456
手机号患者账号：13800138000 / 123456
管理员账号：admin@example.com / 123456
```

## 启动后端
以下命令默认在项目根目录执行

```cmd
cd backend
mvn clean package -DskipTests
java -jar target\registration-system-0.0.1-SNAPSHOT.jar
```

启动成功后访问：

```text
http://localhost:8080/api/departments
```

## 测试

```cmd
mvn test
```

## 主要接口模块

- 登录/注册：`/api/auth`
- 就诊人管理：`/api/users/{userId}/patients`
- 科室、医生、号源查询：`/api/departments`、`/api/doctors`
- 预约挂号：`/api/appointments`
- 我的预约记录：`/api/users/{userId}/appointments`
- 管理员排班：`/api/admin/schedules`
- 管理员统计：`/api/admin/stats`
