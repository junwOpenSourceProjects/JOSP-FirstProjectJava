# JOSP-FirstProjectJava - 通用增删改查模板项目

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-brightgreen.svg)
![Java](https://img.shields.io/badge/Java-25-blue.svg)
![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.19-blue.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

基于 Spring Boot 4.2.1 + MyBatis-Plus 的通用增删改查后端模板。提供用户登录/注册和一张业务表（`merge_database`，考研成绩合并数据）的分页查询、新增/修改、删除接口，可作为后台管理、RESTful API 服务的起步骨架。

## 技术栈

版本以 `pom.xml` 为准：

| 类别 | 技术 | 版本 |
|------|------|------|
| 核心框架 | Spring Boot | 4.2.1 |
| JDK | Java | 25 |
| ORM | MyBatis-Plus（`mybatis-plus-spring-boot4-starter`） | 3.5.19 |
| 多数据源 | `dynamic-datasource-spring-boot4-starter` | 4.6.0 |
| 数据库 | MySQL（`mysql-connector-j`，版本由 Boot 管理） | 8.0+ |
| 接口文档 | Knife4j（`knife4j-openapi3-boot4-spring-boot-starter`） | 5.0.0 |
| 工具库 | Hutool | 5.8.48 |
| JSON | Fastjson2 | 2.0.67 |
| 密码哈希 | `spring-security-crypto`（BCrypt） | 由 Boot 管理 |
| 代码简化 | Lombok | 1.18.48 |
| 代码生成 | mybatis-plus-generator + Velocity | 3.5.19 / 2.5 |
| 文件上传 | commons-fileupload | 1.6.0 |
| 测试 | `spring-boot-starter-test`（JUnit 5 + Mockito） | 由 Boot 管理 |
| 构建 | Maven | 3.8+ |

## 项目结构

```
src/main/java/wo1261931780/javaFirst/
├── JavaFirstApplication.java          # 启动类
├── config/
│   ├── MybatisPlusConfig.java         # MyBatis-Plus 分页插件
│   └── ShowResult.java                # 统一返回结构 {code, msg, data}
├── controller/
│   ├── LoginController.java           # POST /user/login 登录/注册
│   └── MergeDatabaseController.java   # /MergeDatabase 分页/新增修改/删除
├── service/                           # LoginUserService / MergeDatabaseService / History22ReviewService
├── dao/                               # 3 个 Mapper，XML 批量/upsert 语句位于 resources 同包路径
└── entity/                            # LoginUser / MergeDatabase / History22Review
src/main/resources/
├── application.yml                    # dynamic-datasource 数据源、端口 8081
└── wo1261931780/javaFirst/dao/*.xml   # MyBatis XML（updateBatch / batchInsert / insertOrUpdate 等）
```

## 快速开始

环境：JDK 25、Maven 3.8+、MySQL 8.0+。

1. 创建数据库（默认库名 `postgraduate`，utf8mb4）：

```sql
CREATE DATABASE IF NOT EXISTS postgraduate DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 配置数据源（`src/main/resources/application.yml`）：

```yaml
spring:
  datasource:
    dynamic:
      strict: false
      primary: one
      datasource:
        one:
          url: jdbc:mysql://localhost:3306/postgraduate?useSSL=false&useUnicode=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&allowPublicKeyRetrieval=true&allowMultiQueries=true
          username: root
          password: ${SPRING_DATASOURCE_PASSWORD:}   # 无默认值，通过环境变量提供，勿写死密码
          driver-class-name: com.mysql.cj.jdbc.Driver
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
server:
  port: 8081
```

启动前设置数据库密码：`export SPRING_DATASOURCE_PASSWORD=你的密码`。

3. 编译、运行与测试：

```bash
mvn clean compile
mvn spring-boot:run
mvn -q test
```

4. 访问地址（端口 `8081`）：

| 地址 | 说明 |
|------|------|
| http://localhost:8081 | API 服务 |
| http://localhost:8081/doc.html | Knife4j 在线接口文档 |
| http://localhost:8081/swagger-ui/index.html | Swagger UI |
| http://localhost:8081/v3/api-docs | OpenAPI 3 JSON |

## 主要接口

统一返回 `ShowResult`：`{ "code": 1, "msg": null, "data": ... }`，`code=1` 成功，`code=0` 失败（`msg` 为错误原因）。

| 方法 | 路径 | 说明 | 参数 |
|------|------|------|------|
| POST | `/user/login` | 登录/注册二合一：请求体带 `id` 走登录（BCrypt 校验密码），不带 `id` 走注册（用户名查重、BCrypt 加密、`IdWorker` 生成 id） | JSON：`username`、`password`（必填，明文传入），`id`、`name`、`phone`、`sex`、`idNumber`（可选） |
| GET | `/MergeDatabase` | 分页查询 `merge_database` | query：`pageSize`、`currentPage`（必填） |
| POST | `/MergeDatabase` | 新增或修改一条成绩记录（按主键 `rank` upsert） | JSON：`rank`（主键）、`studentName`、`scorePolite`、`scoreEnglish`、`scoreProfessional1`、`scoreProfessional2`、`scoreTotal`、`scoreTotalPublic`、`scoreTotalProfessional`、`hgyRank`、`kyBoxRank` |
| DELETE | `/MergeDatabase/{id}` | 按 `rank` 删除 | path：`id` |

```bash
# 注册（不带 id）
curl -X POST http://localhost:8081/user/login -H 'Content-Type: application/json' \
  -d '{"username":"newuser","password":"123456","name":"张三"}'

# 分页查询
curl 'http://localhost:8081/MergeDatabase?pageSize=10&currentPage=1'

# 新增/修改
curl -X POST http://localhost:8081/MergeDatabase -H 'Content-Type: application/json' \
  -d '{"rank":1,"studentName":"张三","scoreTotal":415}'

# 删除
curl -X DELETE http://localhost:8081/MergeDatabase/1
```

## 关键坑

1. **数据源必须用 dynamic-datasource 格式**：pom 引入了 `dynamic-datasource-spring-boot4-starter`，只写 `spring.datasource.url` 会报 `dynamic-datasource can not find primary datasource`，应用和 `@SpringBootTest` 都无法启动；必须配置 `spring.datasource.dynamic.datasource.one.*`。
2. **密码不写死**：`application.yml` 使用 `${SPRING_DATASOURCE_PASSWORD:}`，没有默认密码；不设置环境变量连接数据库会失败。
3. **登录与注册共用一个接口**：`POST /user/login` 带 `id` 时先 `getById` 校验用户存在，再校验用户名与 BCrypt 密码；不带 `id` 时注册，用户名已存在返回“用户名已存在”。服务端只保存 BCrypt 哈希，返回前把 password 置空；接口入参是明文密码，生产环境请走 HTTPS。
4. **统一返回码是 1/0**：成功 `code=1`，失败 `code=0`（不是 20000）；失败时 `msg` 为原因，`data` 为空。
5. **`merge_database` 主键是 `rank`**（`IdType.INPUT`）；分页参数名是 `pageSize` / `currentPage`，与其它项目的 `page` / `limit` 不同。
6. **JDK 25 + Spring Boot 4.2.1**：pom 同时包含 `spring-boot-starter-web`、`webflux`、`web-services` 等依赖，改版本时注意 Maven Enforcer 的 `dependencyConvergence` / `requireUpperBoundDeps` 检查。
7. **接口文档 starter 要匹配 Boot 4**：使用 `knife4j-openapi3-boot4-spring-boot-starter` 5.0.0，不要换回旧版 starter。
8. **启动报 “Unable to obtain connection from database”**：检查 MySQL 是否启动、库名是否为 `postgraduate`、`SPRING_DATASOURCE_PASSWORD` 是否正确。

## 测试

`src/test/java` 下包含上下文加载测试 `JavaFirstApplicationTests`，以及 `LoginController`、`MergeDatabaseController`、`MergeDatabaseService`、`LoginUserService` 的 Mockito 单元测试（mock 依赖，不连接真实数据库）：

```bash
mvn -q test
```

## License

MIT License，详见 [LICENSE](LICENSE)。
