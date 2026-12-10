# dsh-demo-order

一个**纯演示**用的 Spring Boot + MyBatis 小项目，用来给 DSH 的三个插件做界面截图：
`dsh-ide-window`（代码工作区）、`dsh-data-window`（数据库窗口）、`dsh-git-window`（Git 日志窗口）。

- 包名、表名、数据、连接串全部是编造的示例，**不含任何真实业务信息**。111
- 数据库指向本机 `127.0.0.1:3306/demo_order`（账号 `demo / demo1234`），建表脚本在 `db/schema.sql`。

## 目录

```
src/main/java/com/example/demo
├── controller          订单接口（分页、详情、取消）
├── service             订单服务（接口 + 实现）与报表服务
├── mapper              MyBatis Mapper 接口
├── entity              表实体（@TableName）
├── enums               订单状态
├── support             DTO 转换
├── req / resp          入参与出参
└── resources/mapper    OrderMapper.xml（动态 SQL）
```

## 本地跑起来（可选）

```bash
mysql -u root < db/schema.sql
mvn spring-boot:run
curl 'http://localhost:8080/api/orders/page?page=1&size=10'
```
